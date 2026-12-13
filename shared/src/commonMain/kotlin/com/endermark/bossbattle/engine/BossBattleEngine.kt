package com.endermark.bossbattle.engine

import com.endermark.bossbattle.model.AmidarEnemy
import com.endermark.bossbattle.model.ArenaPickup
import com.endermark.bossbattle.model.ArenaTheme
import com.endermark.bossbattle.model.ArenaTurret
import com.endermark.bossbattle.model.BattleMode
import com.endermark.bossbattle.model.BomberBomb
import com.endermark.bossbattle.model.BomberFlame
import com.endermark.bossbattle.model.BomberPickup
import com.endermark.bossbattle.model.Boss
import com.endermark.bossbattle.model.BossAction
import com.endermark.bossbattle.model.BossLevel
import com.endermark.bossbattle.model.BossWeakPoint
import com.endermark.bossbattle.model.CrystalBarrier
import com.endermark.bossbattle.model.GameSoundEvent
import com.endermark.bossbattle.model.GameState
import com.endermark.bossbattle.model.GameStatus
import com.endermark.bossbattle.model.HitParticle
import com.endermark.bossbattle.model.LaserBeam
import com.endermark.bossbattle.model.LevelCatalog
import com.endermark.bossbattle.model.MinionShip
import com.endermark.bossbattle.model.MovingPlatform
import com.endermark.bossbattle.model.MrDoApple
import com.endermark.bossbattle.model.MrDoEnemy
import com.endermark.bossbattle.model.PickupKind
import com.endermark.bossbattle.model.Player
import com.endermark.bossbattle.model.Projectile
import com.endermark.bossbattle.model.ProjectileKind
import com.endermark.bossbattle.model.QixSparx
import com.endermark.bossbattle.model.WeaponType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin

class BossBattleEngine(
    val level: BossLevel = LevelCatalog.LEVEL_1,
    worldWidth: Float = DEFAULT_WORLD_WIDTH,
    worldHeight: Float = DEFAULT_WORLD_HEIGHT,
    initialState: GameState? = null
) {
    val state: GameState = initialState ?: createInitialState(level, worldWidth, worldHeight)

    private var targetPlayerX: Float
        get() = state.internal.targetPlayerX
        set(v) { state.internal.targetPlayerX = v }
    
    
    private var minionSpawnTimer: Float
        get() = state.internal.minionSpawnTimer
        set(v) { state.internal.minionSpawnTimer = v }
    private var nextMeleeBossAttackIsCharge: Boolean
        get() = state.internal.nextMeleeBossAttackIsCharge
        set(v) { state.internal.nextMeleeBossAttackIsCharge = v }
    private var complaintIndex: Int
        get() = state.internal.complaintIndex
        set(v) { state.internal.complaintIndex = v }
    private var pickupSpawnTimer: Float
        get() = state.internal.pickupSpawnTimer
        set(v) { state.internal.pickupSpawnTimer = v }
    private var pickupSequenceIndex: Int
        get() = state.internal.pickupSequenceIndex
        set(v) { state.internal.pickupSequenceIndex = v }
    private var giantLolloAttackIndex: Int
        get() = state.internal.giantLolloAttackIndex
        set(v) { state.internal.giantLolloAttackIndex = v }
    private var furiousLaserTimer: Float
        get() = state.internal.furiousLaserTimer
        set(v) { state.internal.furiousLaserTimer = v }
    private var furiousLaserToggle: Boolean
        get() = state.internal.furiousLaserToggle
        set(v) { state.internal.furiousLaserToggle = v }
    private val pendingSoundEvents: MutableList<GameSoundEvent> = mutableListOf()

    fun drainSoundEvents(): List<GameSoundEvent> {
        if (pendingSoundEvents.isEmpty()) return emptyList()
        val copy = pendingSoundEvents.toList()
        pendingSoundEvents.clear()
        return copy
    }

    private fun emitSound(event: GameSoundEvent) {
        pendingSoundEvents.add(event)
    }

    fun startGame() {
        resetBattle(GameStatus.PLAYING)
    }

    fun handleTapOrRestart() {
        when (state.status) {
            GameStatus.READY -> startGame()
            GameStatus.VICTORY, GameStatus.DEFEAT -> {
                if (state.endStateCooldown <= 0f) {
                    startGame()
                }
            }
            GameStatus.PLAYING -> Unit
        }
    }

    fun setPlayerTargetX(worldX: Float) {
        val margin = state.player.radius + ARENA_PADDING
        targetPlayerX = worldX.coerceIn(margin, state.worldWidth - margin)
    }

    fun setMoveInput(direction: Int) {
        state.internal.moveInput = direction.coerceIn(-1, 1)
    }

    fun setJoystickInput(dx: Float, dy: Float) {
        val mag = hypot(dx, dy)
        if (mag > 1f) {
            state.joystickX = dx / mag
            state.joystickY = dy / mag
        } else {
            state.joystickX = dx
            state.joystickY = dy
        }
    }

    fun setFiring(firing: Boolean) {
        state.internal.isFiring = firing
    }

    fun setBlocking(blocking: Boolean) {
        state.player.isBlocking = level.hasShield && blocking && state.status == GameStatus.PLAYING
    }

    fun triggerJump(): Boolean {
        if (state.status != GameStatus.PLAYING || level.mode != BattleMode.MELEE_PLATFORMER) {
            return false
        }
        val player = state.player
        if (player.jumpsRemaining <= 0) {
            return false
        }
        val isFirstJump = player.jumpsRemaining == Player.MAX_JUMPS
        val boost = if (player.hasSpeedBoost) 1.12f else 1f
        player.vy = (if (isFirstJump) JUMP_VELOCITY else DOUBLE_JUMP_VELOCITY) * boost
        player.onGround = false
        player.jumpsRemaining -= 1
        emitSound(if (isFirstJump) GameSoundEvent.JUMP else GameSoundEvent.DOUBLE_JUMP)
        spawnHitParticles(
            x = player.x,
            y = player.y + player.radius,
            color = if (isFirstJump) COLOR_JUMP_DUST else COLOR_DOUBLE_JUMP_SPARK,
            count = if (isFirstJump) 5 else 8
        )
        return true
    }

    fun triggerSpecialAttack(): Boolean {
        if (state.status != GameStatus.PLAYING || !level.enablePlayerSpecial) {
            return false
        }
        val player = state.player
        if (!player.isSpecialReady) {
            return false
        }
        player.specialCharge = 0f
        player.specialFlashTimer = 0.65f
        player.invulnerableTimer = max(player.invulnerableTimer, 0.7f)
        emitSound(GameSoundEvent.LASER_FIRE)
        emitSound(GameSoundEvent.BOSS_CHARGE)

        // Nova-Burst clears nearby enemy projectiles!
        val clearRadiusSq = 440f * 440f
        val iter = state.projectiles.iterator()
        while (iter.hasNext()) {
            val pr = iter.next()
            if (!pr.fromPlayer) {
                val dx = pr.x - player.x
                val dy = pr.y - player.y
                if (dx * dx + dy * dy <= clearRadiusSq) {
                    spawnHitParticles(pr.x, pr.y, color = COLOR_SHIELD_BLOCK_SPARK, count = 4)
                    iter.remove()
                }
            }
        }

        // 12-way Supernova plasma burst!
        for (i in 0 until 12) {
            val a = i * (2.0 * kotlin.math.PI / 12.0) + player.angle.toDouble()
            val ca = cos(a).toFloat()
            val sa = sin(a).toFloat()
            state.projectiles.add(
                Projectile(
                    x = player.x + ca * (player.radius + 12f),
                    y = player.y + sa * (player.radius + 12f),
                    vx = ca * 960f,
                    vy = sa * 960f,
                    radius = 18f,
                    fromPlayer = true,
                    damage = 18,
                    kind = ProjectileKind.PLAYER_BOLT
                )
            )
        }
        spawnHitParticles(player.x, player.y, color = COLOR_VICTORY_SPARK, count = 20)
        return true
    }

    fun triggerMeleeAttack(): Boolean {
        if (state.status != GameStatus.PLAYING) {
            return false
        }
        if (state.isIntroDialogActive) {
            state.introDialogTimer = 0f
            return true
        }
        if (level.mode != BattleMode.MELEE_PLATFORMER) {
            return false
        }
        val player = state.player
        if (player.meleeCooldown > 0f || player.isBlocking) {
            return false
        }
        if (level.enableGiantStatue && player.statueAmmo > 0) {
            player.meleeTimer = 0.14f
            player.meleeCooldown = 0.24f
            player.meleeHitApplied = true
            player.statueAmmo -= 1
            emitSound(GameSoundEvent.PLAYER_SHOT)
            val boss = state.boss
            val angle = atan2((boss.y - player.y).toDouble(), (boss.x - player.x).toDouble())
            val ca = cos(angle).toFloat()
            val sa = sin(angle).toFloat()
            player.facingDir = if (boss.x >= player.x) 1 else -1
            state.projectiles.add(
                Projectile(
                    x = player.x + ca * (player.radius + 14f),
                    y = player.y + sa * (player.radius + 14f),
                    vx = ca * 1080f,
                    vy = sa * 1080f,
                    radius = 18f,
                    fromPlayer = true,
                    damage = 15,
                    kind = ProjectileKind.PLAYER_BOLT
                )
            )
            spawnHitParticles(player.x + ca * 30f, player.y + sa * 30f, COLOR_VICTORY_SPARK, 8)
            if (player.statueAmmo == 0 && boss.hp > 0) {
                spawnNextStatueRelic()
            }
            return true
        }
        if (level.enablePistol) {
            player.meleeTimer = 0.12f
            player.meleeCooldown = 0.26f
            player.meleeHitApplied = true
            emitSound(GameSoundEvent.PLAYER_SHOT)
            val dmg = if (player.hasDamageBoost) 20 else 10
            state.projectiles.add(
                Projectile(
                    x = player.x + player.facingDir * 42f,
                    y = player.y - 8f,
                    vx = player.facingDir * 940f,
                    vy = 0f,
                    radius = 12f,
                    fromPlayer = true,
                    damage = dmg,
                    kind = ProjectileKind.PLAYER_BOLT
                )
            )
            return true
        }

        player.meleeTimer = MELEE_DURATION
        player.meleeCooldown = when (player.weapon) {
            WeaponType.KATANA -> 0.18f
            WeaponType.SPEAR -> 0.28f
            WeaponType.HAMMER -> 0.42f
            WeaponType.SWORD -> MELEE_COOLDOWN
        }
        player.meleeHitApplied = false
        emitSound(GameSoundEvent.ATTACK)

        // Spear also fires a horizontal piercing energy wave!
        if (player.weapon == WeaponType.SPEAR) {
            val dmg = if (player.hasDamageBoost) 24 else 12
            state.projectiles.add(
                Projectile(
                    x = player.x + player.facingDir * 44f,
                    y = player.y - 6f,
                    vx = player.facingDir * 860f,
                    vy = 0f,
                    radius = 16f,
                    fromPlayer = true,
                    damage = dmg,
                    kind = ProjectileKind.PLAYER_BOLT
                )
            )
        }
        return true
    }

    fun resetBattle(status: GameStatus = GameStatus.READY) {
        state.status = status
        state.elapsedTime = 0f
        state.endStateCooldown = 0f
        state.projectiles.clear()
        state.particles.clear()
        state.pickups.clear()
        state.platforms.clear()
        state.lasers.clear()
        state.minions.clear()
        state.weakPoints.clear()
        state.turrets.clear()
        state.barriers.clear()
        state.joystickX = 0f
        state.joystickY = 0f
        state.phaseFlashTimer = 0f
        state.lolloTvHit = false
        state.lolloSofaHit = false
        state.lolloIngolfatoTimer = 0f
        state.introDialogTimer = if (!level.startInFinalPhase && (level.enableHollowKnight || level.enableStaggerBoss || level.enableEclipseBoss || level.enableGlassCannon || level.enableForgeMaster || level.enableSigrid || level.enableNevan || level.enableSigridMuse || level.enableAuroraValkyrie || level.enableNightmareKing || level.enableSamuraiDuel || level.enableEventHorizon || level.enableNevanDmc3 || level.enableNTropy)) 4.8f else 0f
        state.cameraX = 0f
        state.cameraY = 0f
        pendingSoundEvents.clear()
        state.internal.moveInput = 0
        state.internal.isFiring = false
        minionSpawnTimer = MINION_FIRST_SPAWN_DELAY
        nextMeleeBossAttackIsCharge = false
        complaintIndex = 0
        pickupSpawnTimer = PICKUP_FIRST_SPAWN_DELAY
        pickupSequenceIndex = 0
        giantLolloAttackIndex = 0
        furiousLaserTimer = FURIOUS_LASER_FIRST_DELAY
        furiousLaserToggle = false
        state.internal.hollowAttackIndex = 0
        state.internal.hollowDiveTargetX = state.worldWidth * 0.5f
        state.internal.leviathanAttackIndex = 0
        state.internal.wardenSlamCount = 0
        state.internal.eclipseAttackIndex = 0
        state.internal.sniperPerchIndex = 0
        state.internal.sniperHitsOnPerch = 0
        state.internal.sniperAimAngle = 3.1416f
        state.internal.sniperPhaseTimer = 5.0f
        state.internal.sniperParkourTimer = 0f
        state.internal.sniperPlatformHp = 2
        state.internal.sniperFallVy = 0f
        state.internal.sniperIsFalling = false
        state.internal.sniperLeapTimer = 0f
        state.internal.sniperChaseReflects = 0
        state.internal.sniperExhausted = false
        state.internal.sniperParryCounter = 0
        state.internal.sniperDashCooldown = 0f
        state.internal.sniperTeleportTimer = 0f
        state.internal.sniperExposedTimer = 0f
        state.internal.sniperHurtTimer = 0f
        state.internal.sniperTransitionTimer = 0f
        state.internal.sniperBombPatternIndex = 0
        state.internal.sniperReflectFeedbackTimer = 0f
        state.internal.sniperGuardOpenTimer = 0f
        state.internal.statueRelicIndex = 0
        state.internal.statueSafeX = 1100f
        state.internal.statueSafeY = 1620f
        state.internal.statueAttackIndex = 0
        state.internal.forgeLavaTelegraph = 0f
        state.internal.forgeLavaActive = 0f
        state.internal.forgeAttackIndex = 0
        state.internal.forgeHammerStuckTimer = 0f
        state.internal.forgeArmorActive = false
        state.internal.forgeValvesRemaining = 0
        state.internal.forgeLeapTimer = 0f
        state.internal.forgeCometTimer = 0f
        state.internal.forgeHurtTimer = 0f
        state.internal.forgeTransitionTimer = 0f
        state.internal.forgeOverheatTimer = 0f
        state.internal.forgeTargetRingTimer = 0f
        state.internal.forgePerchIndex = 0
        state.internal.forgeHitsWhileStunned = 0
        state.internal.forgeLavaCycleTimer = 4.2f
        state.internal.sigridAttackIndex = 0
        state.internal.sigridHurtTimer = 0f
        state.internal.sigridTransitionTimer = 0f
        state.internal.sigridShoutText = ""
        state.internal.sigridShoutTimer = 0f
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridFestivalShield = false
        state.internal.sigridSpeakersRemaining = 0
        state.internal.sigridTiredTimer = 0f
        state.internal.sigridHitsWhileStunned = 0
        state.internal.sigridPerchIndex = 0
        state.internal.nevanAttackIndex = 0
        state.internal.nevanHurtTimer = 0f
        state.internal.nevanTransitionTimer = 0f
        state.internal.nevanShoutText = ""
        state.internal.nevanShoutTimer = 0f
        state.internal.nevanFloorTelegraph = 0f
        state.internal.nevanFloorActive = 0f
        state.internal.nevanFloorCycleTimer = 5.0f
        state.internal.nevanExposedTimer = 0f
        state.internal.nevanDischargeTimer = 0f
        state.internal.nevanKissTimer = 0f
        state.internal.nevanKissHit = false
        state.internal.nevanSpinTimer = 0f
        state.internal.nevanTeleportFlash = 0f
        state.player.specialCharge = if (level.enablePlayerSpecial) 0.5f else 0f
        state.player.specialFlashTimer = 0f
        state.player.statueAmmo = 0
        state.boss.staggerCounter = 0
        state.boss.staggerDecayTimer = 0f

        if (level.enablePlatforms) {
            populateInitialPlatforms()
        }
        if (level.enableWeakPoints) {
            populateWeakPoints()
        }
        if (level.enableTurretFortress) {
            populateTurrets()
        }

        if (level.mode == BattleMode.MELEE_PLATFORMER) {
            state.player.apply {
                x = if (level.enableGiantStatue) 1100f else state.worldWidth * 0.24f
                y = if (level.enableGiantStatue) 1620f - radius else state.groundY - radius
                hp = maxHp
                invulnerableTimer = 0f
                fireCooldown = 0f
                vx = 0f
                vy = 0f
                onGround = true
                jumpsRemaining = Player.MAX_JUMPS
                facingDir = 1
                meleeTimer = 0f
                meleeCooldown = 0f
                meleeHitApplied = false
                isBlocking = false
                shieldFlashTimer = 0f
                weapon = WeaponType.SWORD
                weaponTimer = 0f
                speedBoostTimer = 0f
                damageBoostTimer = 0f
                statueAmmo = 0
            }
            state.boss.apply {
                x = if (level.enableGiantStatue) 1100f else state.worldWidth * 0.76f
                y = if (level.enableGiantStatue) 920f else state.groundY - radius
                hp = maxHp
                displayedHp = maxHp.toFloat()
                armor = level.bossMaxArmor
                maxArmor = level.bossMaxArmor
                phase = 1
                stunTimer = 0f
                velocityX = -level.bossBaseSpeed
                attackCooldown = if (level.enableGiantStatue) 1.5f else 1.2f
                hitFlashTimer = 0f
                action = BossAction.PATROL
                actionTimer = 0f
                facingDir = -1
                vanishTimer = 0f
                hitsSinceVanish = 0
                defeatTime = 0f
            }
            if (level.enableGlassCannon) {
                if (level.startInFinalPhase) {
                    state.boss.phase = 4
                    state.boss.x = state.worldWidth * 0.76f
                    state.boss.y = state.groundY - state.boss.radius
                    state.boss.attackCooldown = 0.85f
                    state.internal.sniperExhausted = true
                    state.internal.sniperIsFalling = false
                    state.internal.sniperParryCounter = 0
                    state.internal.sniperDashCooldown = 0.8f
                } else {
                    enterSelenePhase1(0)
                }
            }
            if (level.enableForgeMaster) {
                enterForgePhase1()
            }
            if (level.enableSigrid) {
                enterSigridPhase1()
            }
            if (level.enableSigridMuse) {
                enterSigridMusePhase1()
            }
            if (level.enableAuroraValkyrie) {
                enterAuroraPhase1()
            }
            if (level.enableNightmareKing) {
                enterNightmareKing()
            }
            if (level.enableSamuraiDuel) {
                enterSamuraiDuel()
            }
            if (level.enableNevanDmc3) {
                enterNevanDmc3()
            }
            if (level.enableNTropy) {
                enterNTropy()
            }
            if (level.enableNevan) {
                enterNevanPhase1()
            }
            if (level.enableGiantStatue) {
                state.cameraX = (state.player.x - state.worldWidth * 0.5f).coerceIn(0f, STATUE_WORLD_WIDTH - state.worldWidth)
                state.cameraY = (state.player.y - state.worldHeight * 0.58f).coerceIn(0f, STATUE_WORLD_HEIGHT - state.worldHeight)
                spawnNextStatueRelic()
            }
            if (level.enableBoardOfDirectors) {
                state.secondaryBoss = Boss(
                    name = "IVANONE",
                    x = state.worldWidth * 0.78f,
                    y = 785f,
                    radius = 68f,
                    hp = level.bossMaxHp,
                    maxHp = level.bossMaxHp,
                    displayedHp = level.bossMaxHp.toFloat(),
                    phase = 1,
                    velocityX = -level.bossBaseSpeed * 0.9f,
                    attackCooldown = 2.1f
                )
            } else {
                state.secondaryBoss = null
            }
        } else {
            state.player.apply {
                x = state.worldWidth / 2f
                y = if (level.enableTurretFortress) {
                    state.worldHeight * 0.54f
                } else {
                    state.worldHeight - PLAYER_BOTTOM_OFFSET
                }
                hp = maxHp
                invulnerableTimer = 0f
                fireCooldown = if (level.mode == BattleMode.FREE_FLIGHT_SHOOTER) 0f else 0.15f
                vx = 0f
                vy = 0f
                angle = -1.5708f
                onGround = true
                jumpsRemaining = Player.MAX_JUMPS
                facingDir = 1
                meleeTimer = 0f
                meleeCooldown = 0f
                meleeHitApplied = false
                isBlocking = false
                shieldFlashTimer = 0f
                weapon = WeaponType.SWORD
                weaponTimer = 0f
                speedBoostTimer = 0f
                damageBoostTimer = 0f
                statueAmmo = 0
            }
            state.boss.apply {
                x = if (level.enableBoardOfDirectors) state.worldWidth * 0.28f else state.worldWidth / 2f
                y = when {
                    level.enableTurretFortress -> FORTRESS_BOSS_Y
                    level.enableBoardOfDirectors -> 390f
                    else -> BOSS_TOP_OFFSET
                }
                hp = maxHp
                displayedHp = maxHp.toFloat()
                armor = level.bossMaxArmor
                maxArmor = level.bossMaxArmor
                phase = 1
                stunTimer = 0f
                velocityX = level.bossBaseSpeed
                attackCooldown = 0.9f
                hitFlashTimer = 0f
                action = BossAction.PATROL
                actionTimer = 0f
                facingDir = 1
                vanishTimer = 0f
                hitsSinceVanish = 0
                defeatTime = 0f
            }
            if (level.enableBomberman) {
                initBombermanArena()
            } else if (level.enableQix) {
                initQixArena()
            } else if (level.enableMrDo) {
                initMrDoArena()
            } else if (level.enableAmidar) {
                initAmidarArena()
            } else if (level.enableEventHorizon) {
                enterEventHorizon()
            }
            if (level.enableBoardOfDirectors) {
                state.secondaryBoss = Boss(
                    name = "IVANONE",
                    x = state.worldWidth * 0.72f,
                    y = 390f,
                    radius = 80f,
                    hp = level.bossMaxHp,
                    maxHp = level.bossMaxHp,
                    displayedHp = level.bossMaxHp.toFloat(),
                    phase = 1,
                    attackCooldown = 1.35f
                )
            } else {
                state.secondaryBoss = null
            }
        }
        targetPlayerX = state.player.x
    }

    fun update(dtSeconds: Float) {
        val dt = dtSeconds.coerceIn(0f, MAX_DT)
        state.elapsedTime += dt
        if (state.phaseFlashTimer > 0f) {
            state.phaseFlashTimer = max(0f, state.phaseFlashTimer - dt)
        }
        updateParticles(dt)
        updateDisplayedBossHp(dt)
        if (state.boss.hp <= 0) {
            state.boss.defeatTime += dt
        }
        state.secondaryBoss?.let { sec ->
            if (sec.hp <= 0) {
                sec.defeatTime += dt
            }
        }

        if (state.status != GameStatus.PLAYING) {
            if (state.endStateCooldown > 0f) {
                state.endStateCooldown = max(0f, state.endStateCooldown - dt)
            }
            return
        }

        if (state.introDialogTimer > 0f) {
            state.introDialogTimer = max(0f, state.introDialogTimer - dt)
            return
        }

        if (level.enableNightmareKing || level.enableSamuraiDuel || level.enableEventHorizon || level.enableNevanDmc3 || level.enableNTropy) {
            if (state.internal.screenShakeTimer > 0f) {
                state.internal.screenShakeTimer = max(0f, state.internal.screenShakeTimer - dt)
            }
            if (state.internal.hitstopTimer > 0f) {
                state.internal.hitstopTimer = max(0f, state.internal.hitstopTimer - dt)
                return
            }
        }

        if (level.enableBomberman) {
            updateBombermanFrame(dt)
            return
        }
        if (level.enableQix) {
            updateQixFrame(dt)
            return
        }
        if (level.enableMrDo) {
            updateMrDoFrame(dt)
            return
        }
        if (level.enableAmidar) {
            updateAmidarFrame(dt)
            return
        }

        if (level.enablePlatforms) {
            updatePlatforms(dt)
        }
        when (level.mode) {
            BattleMode.MELEE_PLATFORMER -> {
                updateMeleePlayer(dt)
                updateMeleeBoss(dt)
            }
            BattleMode.FREE_FLIGHT_SHOOTER -> {
                updateFreeFlightPlayer(dt)
                updateFreeFlightBoss(dt)
                updateMinions(dt)
                updateTurrets(dt)
            }
            BattleMode.SHOOTER -> {
                updateShooterPlayer(dt)
                updateShooterBoss(dt)
            }
        }
        if (level.enablePickups || level.enableGiantStatue) {
            updatePickups(dt)
        }
        if (level.enableLasers) {
            updateLasers(dt)
        }
        updateProjectiles(dt)
        resolveCollisions()
    }

    private fun updateShooterPlayer(dt: Float) {
        val player = state.player
        val dx = targetPlayerX - player.x
        val maxStep = PLAYER_MOVE_SPEED * dt
        player.x = if (abs(dx) <= maxStep) {
            targetPlayerX
        } else {
            player.x + sign(dx) * maxStep
        }

        val margin = player.radius + ARENA_PADDING
        player.x = player.x.coerceIn(margin, state.worldWidth - margin)

        if (player.invulnerableTimer > 0f) {
            player.invulnerableTimer = max(0f, player.invulnerableTimer - dt)
        }

        player.fireCooldown -= dt
        if (player.fireCooldown <= 0f) {
            spawnPlayerShot()
            player.fireCooldown = PLAYER_FIRE_INTERVAL
        }
    }

    private fun updateFreeFlightPlayer(dt: Float) {
        val player = state.player
        val jx = state.joystickX
        val jy = state.joystickY
        val mag = hypot(jx, jy)
        if (mag > 0.12f) {
            player.angle = atan2(jy.toDouble(), jx.toDouble()).toFloat()
            player.vx = jx * FREE_FLIGHT_PLAYER_SPEED
            player.vy = jy * FREE_FLIGHT_PLAYER_SPEED
        } else {
            player.vx = 0f
            player.vy = 0f
        }

        player.x += player.vx * dt
        player.y += player.vy * dt

        val marginX = player.radius + ARENA_PADDING
        val minY = 200f + player.radius
        val maxY = state.worldHeight - player.radius - ARENA_PADDING
        player.x = player.x.coerceIn(marginX, state.worldWidth - marginX)
        player.y = player.y.coerceIn(minY, maxY)

        if (player.invulnerableTimer > 0f) {
            player.invulnerableTimer = max(0f, player.invulnerableTimer - dt)
        }
        if (player.specialFlashTimer > 0f) {
            player.specialFlashTimer = max(0f, player.specialFlashTimer - dt)
        }
        if (level.enablePlayerSpecial && player.specialCharge < 1f) {
            player.specialCharge = min(1f, player.specialCharge + dt * 0.045f)
        }

        if (player.fireCooldown > 0f) {
            player.fireCooldown = max(0f, player.fireCooldown - dt)
        }
        if (state.internal.isFiring && player.fireCooldown <= 0f) {
            emitSound(GameSoundEvent.PLAYER_SHOT)
            val cosA = cos(player.angle.toDouble()).toFloat()
            val sinA = sin(player.angle.toDouble()).toFloat()
            if (level.enableEventHorizon) {
                // Twin wing-mounted plasma cannons for the Starfighter!
                val perpX = -sinA * 14f
                val perpY = cosA * 14f
                for (side in floatArrayOf(-1f, 1f)) {
                    state.projectiles.add(
                        Projectile(
                            x = player.x + cosA * (player.radius + 8f) + perpX * side,
                            y = player.y + sinA * (player.radius + 8f) + perpY * side,
                            vx = cosA * (FREE_FLIGHT_BOLT_SPEED * 1.15f),
                            vy = sinA * (FREE_FLIGHT_BOLT_SPEED * 1.15f),
                            radius = 10f,
                            fromPlayer = true,
                            damage = 5,
                            kind = ProjectileKind.PLAYER_BOLT
                        )
                    )
                }
            } else {
                state.projectiles.add(
                    Projectile(
                        x = player.x + cosA * (player.radius + 10f),
                        y = player.y + sinA * (player.radius + 10f),
                        vx = cosA * FREE_FLIGHT_BOLT_SPEED,
                        vy = sinA * FREE_FLIGHT_BOLT_SPEED,
                        radius = 12f,
                        fromPlayer = true,
                        damage = 8,
                        kind = ProjectileKind.PLAYER_BOLT
                    )
                )
            }
            player.fireCooldown = FREE_FLIGHT_FIRE_INTERVAL
        }
    }

    private fun updateFreeFlightBoss(dt: Float) {
        val boss = state.boss
        if (boss.hitFlashTimer > 0f) {
            boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        }
        for (wp in state.weakPoints) {
            if (wp.hitFlashTimer > 0f) {
                wp.hitFlashTimer = max(0f, wp.hitFlashTimer - dt)
            }
        }
        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            return
        }

        if (level.enableEventHorizon) {
            updateEventHorizonBoss(dt)
            return
        }

        if (level.enableEclipseBoss) {
            updateEclipseHeraldBoss(dt)
            return
        }

        if (level.enablePlayerSpecial) {
            updateLeviathanBoss(dt)
            return
        }

        if (level.enableBoardOfDirectors) {
            updateBoardOfDirectors(dt)
            return
        }

        if (level.enableTurretFortress) {
            // Top fortress mega-turret stays anchored at top center
            boss.x = state.worldWidth * 0.5f
            boss.y = FORTRESS_BOSS_Y
            if (state.hasActiveTurrets) {
                return
            }
            boss.attackCooldown -= dt
            if (boss.attackCooldown <= 0f) {
                spawnMegaTurretSalvo()
                boss.attackCooldown = if (boss.isEnraged) {
                    level.bossEnragedAttackInterval
                } else {
                    level.bossAttackInterval
                }
            }
            return
        }

        if (level.enableGiantLollo) {
            if (state.lolloIngolfatoTimer > 0f) {
                state.lolloIngolfatoTimer = max(0f, state.lolloIngolfatoTimer - dt)
                boss.x = (boss.x + sin(state.elapsedTime * 18f) * 38f * dt)
                    .coerceIn(boss.radius + ARENA_PADDING, state.worldWidth - boss.radius - ARENA_PADDING)
                if (level.enableFuriousLollo && state.lolloIngolfatoTimer <= 0f) {
                    spawnFuriousLolloRageBurst()
                }
                return
            }
            val baseSpeedScale = if (level.enableFuriousLollo) 1.28f else 1.0f
            val speedScale = baseSpeedScale * if (boss.isEnraged) 1.25f else 1.0f
            val t = state.elapsedTime * speedScale
            val targetX = state.worldWidth * 0.5f + sin(t * 0.65f) * 265f
            val targetY = 435f + sin(t * 1.25f) * 95f
            boss.x += (targetX - boss.x) * (3.1f * dt).coerceAtMost(1f)
            boss.y += (targetY - boss.y) * (3.1f * dt).coerceAtMost(1f)

            boss.attackCooldown -= dt
            if (boss.attackCooldown <= 0f) {
                spawnGiantLolloSalvo()
                boss.attackCooldown = if (boss.isEnraged) {
                    level.bossEnragedAttackInterval
                } else {
                    level.bossAttackInterval
                }
            }

            if (level.enableFuriousLollo) {
                furiousLaserTimer -= dt
                if (furiousLaserTimer <= 0f) {
                    spawnFuriousLolloLasers()
                    furiousLaserTimer = if (boss.isEnraged) {
                        FURIOUS_LASER_ENRAGED_INTERVAL
                    } else {
                        FURIOUS_LASER_INTERVAL
                    }
                }
            }
            return
        }

        // Smooth orbital figure-8 flight across upper-central space
        val speedScale = when {
            level.enableTechLeadLollo && boss.phase >= 3 -> 1.48f
            boss.isEnraged -> 1.35f
            else -> 1.0f
        }
        val t = state.elapsedTime * speedScale
        val targetX = state.worldWidth * 0.5f + sin(t * 0.75f) * 290f
        val targetY = 440f + sin(t * 1.5f) * 115f
        boss.x += (targetX - boss.x) * (3.2f * dt).coerceAtMost(1f)
        boss.y += (targetY - boss.y) * (3.2f * dt).coerceAtMost(1f)

        boss.attackCooldown -= dt
        if (boss.attackCooldown <= 0f) {
            if (level.enableTechLeadLollo) {
                spawnTechLeadSalvo()
            } else {
                spawnDreadnoughtSalvo()
            }
            boss.attackCooldown = when {
                level.enableTechLeadLollo && boss.phase >= 3 -> level.bossEnragedAttackInterval * 0.85f
                boss.isEnraged -> level.bossEnragedAttackInterval
                else -> level.bossAttackInterval
            }
        }

        if (level.enableMinions) {
            minionSpawnTimer -= dt
            val maxMinions = if (level.enableTechLeadLollo && boss.phase >= 2) 4 else MAX_ACTIVE_MINIONS
            if (minionSpawnTimer <= 0f && state.minions.size < maxMinions) {
                spawnMinionShip()
                minionSpawnTimer = when {
                    level.enableTechLeadLollo && boss.phase >= 3 -> 3.6f
                    level.enableTechLeadLollo && boss.phase == 2 -> 4.6f
                    level.enableTechLeadLollo -> 5.6f
                    boss.isEnraged -> MINION_ENRAGED_SPAWN_INTERVAL
                    else -> MINION_SPAWN_INTERVAL
                }
            }
        }
    }

    private fun spawnTechLeadSalvo() {
        val boss = state.boss
        val player = state.player
        emitSound(GameSoundEvent.BOSS_ATTACK)
        val speed = if (boss.phase >= 2) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())

        when (boss.phase) {
            1 -> {
                for (offset in listOf(-0.22, 0.22)) {
                    val angle = baseAngle + offset
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + (cos(angle) * boss.radius * 0.7f).toFloat(),
                            y = boss.y + (sin(angle) * boss.radius * 0.7f).toFloat(),
                            vx = (cos(angle) * speed).toFloat(),
                            vy = (sin(angle) * speed).toFloat(),
                            radius = 24f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.COMPUTER,
                            label = "PC"
                        )
                    )
                }
            }
            2 -> {
                val label = TECH_LEAD_QUOTES[complaintIndex % TECH_LEAD_QUOTES.size]
                complaintIndex += 1
                state.projectiles.add(
                    Projectile(
                        x = boss.x + (cos(baseAngle) * boss.radius * 0.7f).toFloat(),
                        y = boss.y + (sin(baseAngle) * boss.radius * 0.7f).toFloat(),
                        vx = (cos(baseAngle) * speed * 0.92f).toFloat(),
                        vy = (sin(baseAngle) * speed * 0.92f).toFloat(),
                        radius = 28f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.COMPLAINT,
                        label = label
                    )
                )
                for (offset in listOf(-0.34, 0.34)) {
                    val angle = baseAngle + offset
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + (cos(angle) * boss.radius * 0.7f).toFloat(),
                            y = boss.y + (sin(angle) * boss.radius * 0.7f).toFloat(),
                            vx = (cos(angle) * speed).toFloat(),
                            vy = (sin(angle) * speed).toFloat(),
                            radius = 24f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.COMPUTER,
                            label = "PC"
                        )
                    )
                }
            }
            else -> {
                // Phase 3: Fart clouds + flying computers!
                val fartLabels = listOf("PRRRRT!", "PFFFT!", "CHE PUZZA!")
                for ((idx, offset) in listOf(-0.30, 0.0, 0.30).withIndex()) {
                    val angle = baseAngle + offset
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + (cos(angle) * boss.radius * 0.7f).toFloat(),
                            y = boss.y + (sin(angle) * boss.radius * 0.7f).toFloat(),
                            vx = (cos(angle) * speed * 0.85f).toFloat(),
                            vy = (sin(angle) * speed * 0.85f).toFloat(),
                            radius = 34f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.FART_CLOUD,
                            label = fartLabels[idx % fartLabels.size]
                        )
                    )
                }
            }
        }
    }

    private fun updateBoardOfDirectors(dt: Float) {
        val lollo = state.boss
        val ivanone = state.secondaryBoss
        val t = state.elapsedTime

        // Update Lollo Zurich (left/upper orbital arc; wider & faster if Ivanone is KO)
        if (lollo.hp > 0) {
            val isSuperCeo = ivanone == null || ivanone.hp <= 0
            val speedScale = if (isSuperCeo) 1.38f else 1.0f
            val centerX = if (isSuperCeo) state.worldWidth * 0.5f else state.worldWidth * 0.30f
            val ampX = if (isSuperCeo) 280f else 155f
            val targetX = centerX + sin(t * 0.9f * speedScale) * ampX
            val targetY = 395f + sin(t * 1.6f * speedScale) * 90f
            lollo.x += (targetX - lollo.x) * (3.2f * dt).coerceAtMost(1f)
            lollo.y += (targetY - lollo.y) * (3.2f * dt).coerceAtMost(1f)

            lollo.attackCooldown -= dt
            if (lollo.attackCooldown <= 0f) {
                spawnBoardLolloSalvo(isSuperCeo)
                lollo.attackCooldown = if (isSuperCeo || lollo.isEnraged) {
                    level.bossEnragedAttackInterval
                } else {
                    level.bossAttackInterval
                }
            }
        }

        // Update Ivanone (right/upper mirrored arc + periodic vanish teleport!)
        if (ivanone != null && ivanone.hp > 0) {
            if (ivanone.hitFlashTimer > 0f) {
                ivanone.hitFlashTimer = max(0f, ivanone.hitFlashTimer - dt)
            }
            if (ivanone.vanishTimer > 0f) {
                ivanone.vanishTimer = max(0f, ivanone.vanishTimer - dt)
                if (ivanone.vanishTimer <= 0f) {
                    ivanone.x = if (ivanone.x > state.worldWidth * 0.5f) {
                        state.worldWidth * 0.28f
                    } else {
                        state.worldWidth * 0.72f
                    }
                    ivanone.y = 410f
                    emitSound(GameSoundEvent.BOSS_VANISH)
                    spawnHitParticles(ivanone.x, ivanone.y, COLOR_VANISH_SMOKE, 16)
                }
                return
            }

            val isSuperCeo = lollo.hp <= 0
            val speedScale = if (isSuperCeo) 1.38f else 1.0f
            val centerX = if (isSuperCeo) state.worldWidth * 0.5f else state.worldWidth * 0.70f
            val ampX = if (isSuperCeo) 280f else 155f
            val targetX = centerX - sin(t * 0.9f * speedScale) * ampX
            val targetY = 395f - sin(t * 1.6f * speedScale) * 90f
            ivanone.x += (targetX - ivanone.x) * (3.2f * dt).coerceAtMost(1f)
            ivanone.y += (targetY - ivanone.y) * (3.2f * dt).coerceAtMost(1f)

            ivanone.attackCooldown -= dt
            if (ivanone.attackCooldown <= 0f) {
                spawnBoardIvanoneSalvo(isSuperCeo)
                ivanone.attackCooldown = if (isSuperCeo || ivanone.isEnraged) {
                    level.bossEnragedAttackInterval
                } else {
                    level.bossAttackInterval
                }
            }
        }
    }

    private fun spawnBoardLolloSalvo(isSuperCeo: Boolean) {
        val lollo = state.boss
        val player = state.player
        emitSound(GameSoundEvent.BOSS_ATTACK)
        val speed = if (isSuperCeo) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2((player.y - lollo.y).toDouble(), (player.x - lollo.x).toDouble())
        val label = BOARD_LOLLO_QUOTES[complaintIndex % BOARD_LOLLO_QUOTES.size]
        complaintIndex += 1

        state.projectiles.add(
            Projectile(
                x = lollo.x,
                y = lollo.y + 20f,
                vx = (cos(baseAngle) * speed * 0.92f).toFloat(),
                vy = (sin(baseAngle) * speed * 0.92f).toFloat(),
                radius = 28f,
                fromPlayer = false,
                damage = 1,
                kind = ProjectileKind.COMPLAINT,
                label = label
            )
        )
        val sideOffsets = if (isSuperCeo) listOf(-0.34, 0.34) else listOf(0.26)
        for (offset in sideOffsets) {
            val angle = baseAngle + offset
            state.projectiles.add(
                Projectile(
                    x = lollo.x,
                    y = lollo.y + 18f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 24f,
                    fromPlayer = false,
                    damage = 1,
                    kind = if (isSuperCeo && offset < 0) ProjectileKind.DRONE else ProjectileKind.COMPUTER,
                    label = if (isSuperCeo && offset < 0) null else "PC"
                )
            )
        }
    }

    private fun spawnBoardIvanoneSalvo(isSuperCeo: Boolean) {
        val ivanone = state.secondaryBoss ?: return
        val player = state.player
        emitSound(GameSoundEvent.CAMERA_SHUTTER)
        val speed = if (isSuperCeo) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2((player.y - ivanone.y).toDouble(), (player.x - ivanone.x).toDouble())

        state.projectiles.add(
            Projectile(
                x = ivanone.x,
                y = ivanone.y + 20f,
                vx = (cos(baseAngle) * speed).toFloat(),
                vy = (sin(baseAngle) * speed).toFloat(),
                radius = 26f,
                fromPlayer = false,
                damage = 1,
                kind = ProjectileKind.CAMERA_FLASH
            )
        )
        val sideOffsets = if (isSuperCeo) listOf(-0.32, 0.32) else listOf(-0.26)
        for (offset in sideOffsets) {
            val angle = baseAngle + offset
            state.projectiles.add(
                Projectile(
                    x = ivanone.x,
                    y = ivanone.y + 18f,
                    vx = (cos(angle) * speed * 0.95f).toFloat(),
                    vy = (sin(angle) * speed * 0.95f).toFloat(),
                    radius = 24f,
                    fromPlayer = false,
                    damage = 1,
                    kind = if (isSuperCeo && offset > 0) ProjectileKind.COMPUTER else ProjectileKind.DRONE
                )
            )
        }
    }

    private fun spawnGiantLolloSalvo() {
        val boss = state.boss
        val player = state.player
        emitSound(GameSoundEvent.BOSS_ATTACK)
        val speed = if (boss.isEnraged) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
        val step = giantLolloAttackIndex % 3
        giantLolloAttackIndex += 1

        when (step) {
            0 -> {
                // Aimed TV (reflectable!) + flanking Computer
                state.projectiles.add(
                    Projectile(
                        x = boss.x + (cos(baseAngle) * boss.radius * 0.72f).toFloat(),
                        y = boss.y + (sin(baseAngle) * boss.radius * 0.72f).toFloat(),
                        vx = (cos(baseAngle) * speed * 0.82f).toFloat(),
                        vy = (sin(baseAngle) * speed * 0.82f).toFloat(),
                        radius = 34f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.TV,
                        label = "TV"
                    )
                )
                val sideAngle = baseAngle + 0.34
                state.projectiles.add(
                    Projectile(
                        x = boss.x + (cos(sideAngle) * boss.radius * 0.72f).toFloat(),
                        y = boss.y + (sin(sideAngle) * boss.radius * 0.72f).toFloat(),
                        vx = (cos(sideAngle) * speed).toFloat(),
                        vy = (sin(sideAngle) * speed).toFloat(),
                        radius = 26f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.COMPUTER,
                        label = "PC"
                    )
                )
            }
            1 -> {
                // Aimed Sofa (reflectable!) + flanking Computer
                state.projectiles.add(
                    Projectile(
                        x = boss.x + (cos(baseAngle) * boss.radius * 0.72f).toFloat(),
                        y = boss.y + (sin(baseAngle) * boss.radius * 0.72f).toFloat(),
                        vx = (cos(baseAngle) * speed * 0.80f).toFloat(),
                        vy = (sin(baseAngle) * speed * 0.80f).toFloat(),
                        radius = 38f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.SOFA,
                        label = "DIVANO"
                    )
                )
                val sideAngle = baseAngle - 0.34
                state.projectiles.add(
                    Projectile(
                        x = boss.x + (cos(sideAngle) * boss.radius * 0.72f).toFloat(),
                        y = boss.y + (sin(sideAngle) * boss.radius * 0.72f).toFloat(),
                        vx = (cos(sideAngle) * speed).toFloat(),
                        vy = (sin(sideAngle) * speed).toFloat(),
                        radius = 26f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.COMPUTER,
                        label = "PC"
                    )
                )
            }
            else -> {
                // Spread of flying Computers (denser when Furious!)
                val offsets = when {
                    level.enableFuriousLollo && boss.isEnraged -> listOf(-0.48, -0.16, 0.16, 0.48)
                    level.enableFuriousLollo || boss.isEnraged -> listOf(-0.36, 0.0, 0.36)
                    else -> listOf(-0.24, 0.24)
                }
                for (offset in offsets) {
                    val angle = baseAngle + offset
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + (cos(angle) * boss.radius * 0.72f).toFloat(),
                            y = boss.y + (sin(angle) * boss.radius * 0.72f).toFloat(),
                            vx = (cos(angle) * speed * 1.05f).toFloat(),
                            vy = (sin(angle) * speed * 1.05f).toFloat(),
                            radius = 26f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.COMPUTER,
                            label = "PC"
                        )
                    )
                }
            }
        }
    }

    private fun spawnFuriousLolloLasers() {
        val player = state.player
        val boss = state.boss
        furiousLaserToggle = !furiousLaserToggle
        val telegraph = if (boss.isEnraged) 0.80f else 0.95f
        val active = 0.52f
        val clampedY = player.y.coerceIn(260f, state.worldHeight - 240f)
        val clampedX = player.x.coerceIn(110f, state.worldWidth - 110f)

        if (boss.isEnraged) {
            // Cross laser (horizontal + vertical) when below 50% HP!
            state.lasers.add(
                LaserBeam(
                    isHorizontal = true,
                    position = clampedY,
                    thickness = 42f,
                    telegraphTimer = telegraph,
                    activeTimer = active
                )
            )
            state.lasers.add(
                LaserBeam(
                    isHorizontal = false,
                    position = clampedX,
                    thickness = 42f,
                    telegraphTimer = telegraph,
                    activeTimer = active
                )
            )
        } else {
            state.lasers.add(
                LaserBeam(
                    isHorizontal = furiousLaserToggle,
                    position = if (furiousLaserToggle) clampedY else clampedX,
                    thickness = 44f,
                    telegraphTimer = telegraph,
                    activeTimer = active
                )
            )
        }
    }

    private fun spawnFuriousLolloRageBurst() {
        val boss = state.boss
        state.phaseFlashTimer = 0.45f
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, COLOR_BOSS_HIT_SPARK, 28)
        val count = 8
        val speed = level.bossProjectileSpeed * 0.92f
        for (i in 0 until count) {
            val angle = (2.0 * PI * i) / count
            state.projectiles.add(
                Projectile(
                    x = boss.x + (cos(angle) * boss.radius * 0.85f).toFloat(),
                    y = boss.y + (sin(angle) * boss.radius * 0.85f).toFloat(),
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 20f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.BOSS_ORB
                )
            )
        }
    }

    private fun spawnMegaTurretSalvo() {
        val boss = state.boss
        val player = state.player
        emitSound(GameSoundEvent.BOSS_ATTACK)
        val speed = if (boss.isEnraged) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
        val offsets = if (boss.isEnraged) {
            listOf(-0.48, -0.32, -0.16, 0.0, 0.16, 0.32, 0.48)
        } else {
            listOf(-0.32, -0.16, 0.0, 0.16, 0.32)
        }
        for (offset in offsets) {
            val angle = baseAngle + offset
            state.projectiles.add(
                Projectile(
                    x = boss.x + (cos(angle) * boss.radius * 0.8f).toFloat(),
                    y = boss.y + (sin(angle) * boss.radius * 0.8f).toFloat(),
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 18f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.BOSS_ORB
                )
            )
        }
    }

    private fun updateTurrets(dt: Float) {
        if (state.turrets.isEmpty()) return
        val player = state.player
        for (turret in state.turrets) {
            if (turret.isDestroyed) continue
            if (turret.hitFlashTimer > 0f) {
                turret.hitFlashTimer = max(0f, turret.hitFlashTimer - dt)
            }
            turret.angle = atan2((player.y - turret.y).toDouble(), (player.x - turret.x).toDouble()).toFloat()
            turret.fireCooldown -= dt
            if (turret.fireCooldown <= 0f) {
                val cosA = cos(turret.angle.toDouble()).toFloat()
                val sinA = sin(turret.angle.toDouble()).toFloat()
                state.projectiles.add(
                    Projectile(
                        x = turret.x + cosA * (turret.radius + 8f),
                        y = turret.y + sinA * (turret.radius + 8f),
                        vx = cosA * TURRET_BOLT_SPEED,
                        vy = sinA * TURRET_BOLT_SPEED,
                        radius = 13f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.BOSS_ORB
                    )
                )
                turret.fireCooldown = TURRET_FIRE_INTERVAL
            }
        }
    }

    private fun spawnDreadnoughtSalvo() {
        val boss = state.boss
        val player = state.player
        emitSound(GameSoundEvent.BOSS_ATTACK)
        val speed = if (boss.isEnraged) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
        val angles = if (boss.isEnraged) {
            listOf(baseAngle - 0.36, baseAngle - 0.18, baseAngle, baseAngle + 0.18, baseAngle + 0.36)
        } else {
            listOf(baseAngle - 0.22, baseAngle, baseAngle + 0.22)
        }
        for (angle in angles) {
            state.projectiles.add(
                Projectile(
                    x = boss.x + (cos(angle) * boss.radius * 0.7f).toFloat(),
                    y = boss.y + (sin(angle) * boss.radius * 0.7f).toFloat(),
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 18f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.BOSS_ORB
                )
            )
        }
    }

    private fun spawnMinionShip() {
        val boss = state.boss
        val side = if (state.minions.size % 2 == 0) -1f else 1f
        val mx = (boss.x + side * (boss.radius + 32f)).coerceIn(80f, state.worldWidth - 80f)
        val my = (boss.y + 40f).coerceIn(240f, state.worldHeight - 240f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(mx, my, COLOR_DOUBLE_JUMP_SPARK, 10)
        state.minions.add(
            MinionShip(
                x = mx,
                y = my,
                fireCooldown = 1.2f
            )
        )
    }

    private fun updateMinions(dt: Float) {
        val player = state.player
        for (minion in state.minions) {
            if (minion.hitFlashTimer > 0f) {
                minion.hitFlashTimer = max(0f, minion.hitFlashTimer - dt)
            }
            val dx = player.x - minion.x
            val dy = player.y - minion.y
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            minion.angle = atan2(dy.toDouble(), dx.toDouble()).toFloat()

            if (level.enableTechLeadLollo) {
                // Kamikaze programmer minions rush straight at the player!
                val kamikazeSpeed = if (state.boss.phase >= 3) 295f else 255f
                minion.vx = (dx / dist) * kamikazeSpeed
                minion.vy = (dy / dist) * kamikazeSpeed
                minion.x = (minion.x + minion.vx * dt).coerceIn(minion.radius + 20f, state.worldWidth - minion.radius - 20f)
                minion.y = (minion.y + minion.vy * dt).coerceIn(210f, state.worldHeight - minion.radius - 20f)
                continue
            }

            // Approach player smoothly and orbit at mid-range
            val speed = MINION_SPEED
            if (dist > 170f) {
                minion.vx = (dx / dist) * speed
                minion.vy = (dy / dist) * speed
            } else {
                // Orbit tangentially
                minion.vx = (-dy / dist) * speed * 0.75f
                minion.vy = (dx / dist) * speed * 0.75f
            }
            minion.x = (minion.x + minion.vx * dt).coerceIn(minion.radius + 20f, state.worldWidth - minion.radius - 20f)
            minion.y = (minion.y + minion.vy * dt).coerceIn(210f, state.worldHeight - minion.radius - 20f)

            minion.fireCooldown -= dt
            if (minion.fireCooldown <= 0f) {
                state.projectiles.add(
                    Projectile(
                        x = minion.x + cos(minion.angle.toDouble()).toFloat() * (minion.radius + 6f),
                        y = minion.y + sin(minion.angle.toDouble()).toFloat() * (minion.radius + 6f),
                        vx = cos(minion.angle.toDouble()).toFloat() * MINION_BOLT_SPEED,
                        vy = sin(minion.angle.toDouble()).toFloat() * MINION_BOLT_SPEED,
                        radius = 12f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.BOSS_ORB
                    )
                )
                minion.fireCooldown = MINION_FIRE_INTERVAL
            }
        }
    }

    private fun updateMeleePlayer(dt: Float) {
        val player = state.player
        val shieldFactor = if (player.isBlocking) SHIELD_MOVE_MULTIPLIER else 1f
        val speedFactor = if (player.hasSpeedBoost) SPEED_BOOST_MULTIPLIER else 1f
        player.vx = state.internal.moveInput * PLATFORMER_MOVE_SPEED * shieldFactor * speedFactor
        if (state.internal.moveInput != 0) {
            player.facingDir = state.internal.moveInput
        }

        val prevBottom = player.y + player.radius
        player.vy += GRAVITY * dt
        player.x += player.vx * dt
        player.y += player.vy * dt

        val margin = player.radius + ARENA_PADDING
        var landedOnPlatform = false

        // One-way landing on moving platforms when falling
        if (player.vy >= 0f && state.platforms.isNotEmpty()) {
            val newBottom = player.y + player.radius
            for (platform in state.platforms) {
                if (platform.isBroken) continue
                val halfW = platform.width / 2f
                val withinX = player.x + player.radius * 0.5f >= platform.x - halfW &&
                    player.x - player.radius * 0.5f <= platform.x + halfW
                if (withinX && prevBottom <= platform.y + 14f && newBottom >= platform.y) {
                    player.y = platform.y - player.radius
                    player.x += platform.vx * dt
                    player.vy = 0f
                    player.onGround = true
                    player.jumpsRemaining = Player.MAX_JUMPS
                    landedOnPlatform = true
                    if (platform.isBreakable && platform.crumbleTimer <= 0f) {
                        platform.crumbleTimer = 0.01f
                    } else if (level.enableGiantStatue && !platform.isBreakable && platform.vx == 0f) {
                        state.internal.statueSafeX = platform.x
                        state.internal.statueSafeY = platform.y
                    }
                    break
                }
            }
        }

        val maxWorldX = if (level.enableGiantStatue) STATUE_WORLD_WIDTH else state.worldWidth
        player.x = player.x.coerceIn(margin, maxWorldX - margin)

        // Strictly impassable collision against active CrystalBarriers (skip for Efesto Cooling Valves & Sigrid DJ Speakers!)
        if (state.barriers.isNotEmpty() && !level.enableForgeMaster && !level.enableSigrid && !level.enableSigridMuse && !level.enableAuroraValkyrie) {
            for (b in state.barriers) {
                if (b.isDestroyed) continue
                val halfW = b.width * 0.5f + player.radius * 0.85f
                val halfH = b.height * 0.5f + player.radius * 0.85f
                val dx = player.x - b.x
                val dy = player.y - b.y
                if (abs(dx) < halfW && abs(dy) < halfH) {
                    player.x = if (dx >= 0f) b.x + halfW else b.x - halfW
                    player.vx = 0f
                }
            }
            player.x = player.x.coerceIn(margin, maxWorldX - margin)
        }

        if (!landedOnPlatform) {
            if (level.enableGiantStatue) {
                player.onGround = false
                if (player.y > STATUE_WORLD_HEIGHT + 40f) {
                    player.x = state.internal.statueSafeX
                    player.y = state.internal.statueSafeY - player.radius - 10f
                    player.vx = 0f
                    player.vy = 0f
                    player.onGround = false
                    player.jumpsRemaining = Player.MAX_JUMPS
                    applyDamageToPlayer(1)
                    if (state.status == GameStatus.PLAYING) {
                        player.invulnerableTimer = max(player.invulnerableTimer, 1.5f)
                        spawnHitParticles(player.x, player.y, COLOR_PLAYER_HIT_SPARK, 12)
                    }
                }
            } else if (level.enableGlassCannon && state.boss.phase == 3 && state.cameraY < -80f) {
                player.onGround = false
                if (player.y > state.cameraY + state.worldHeight + 40f) {
                    // Fell below the scrolling chase camera -> lose 1 HP & respawn on lowest visible platform!
                    val safePlatform = state.platforms
                        .filter { !it.isBroken && it.y <= state.cameraY + state.worldHeight - 160f }
                        .maxByOrNull { it.y }
                        ?: state.platforms.lastOrNull()
                    if (safePlatform != null) {
                        player.x = safePlatform.x
                        player.y = safePlatform.y - player.radius - 8f
                    } else {
                        player.x = state.worldWidth * 0.5f
                        player.y = state.cameraY + state.worldHeight * 0.5f
                    }
                    player.vx = 0f
                    player.vy = 0f
                    player.jumpsRemaining = Player.MAX_JUMPS
                    applyDamageToPlayer(1)
                    if (state.status == GameStatus.PLAYING) {
                        player.invulnerableTimer = max(player.invulnerableTimer, 1.5f)
                        spawnHitParticles(player.x, player.y, COLOR_PLAYER_HIT_SPARK, 12)
                    }
                }
            } else {
                val floorY = state.groundY - player.radius
                if (player.y >= floorY) {
                    val isMagmaFloor = level.enableForgeMaster && state.internal.forgeLavaActive > 0f
                    val isElectricFloor = level.enableNevan && state.internal.nevanFloorActive > 0f
                    if (isMagmaFloor || isElectricFloor) {
                        // Touching active magma or electrified opera floor bounces player high into the air with full jumps!
                        player.y = floorY - 6f
                        player.vy = -860f
                        player.onGround = false
                        player.jumpsRemaining = Player.MAX_JUMPS
                        spawnHitParticles(player.x, state.groundY, if (isElectricFloor) 0xFFE040FB.toInt() else 0xFFFF6D00.toInt(), 16)
                        if (!player.isInvulnerable) {
                            applyDamageToPlayer(1)
                            if (state.status == GameStatus.PLAYING) {
                                player.invulnerableTimer = max(player.invulnerableTimer, 1.35f)
                            }
                        }
                    } else {
                        player.y = floorY
                        player.vy = 0f
                        player.onGround = true
                        player.jumpsRemaining = Player.MAX_JUMPS
                    }
                } else {
                    player.onGround = false
                }
            }
        }

        if (level.enableGiantStatue) {
            val targetCamX = (player.x - state.worldWidth * 0.5f).coerceIn(0f, STATUE_WORLD_WIDTH - state.worldWidth)
            val targetCamY = (player.y - state.worldHeight * 0.54f).coerceIn(0f, STATUE_WORLD_HEIGHT - state.worldHeight)
            val camAlpha = (dt * 7.5f).coerceIn(0f, 1f)
            state.cameraX += (targetCamX - state.cameraX) * camAlpha
            state.cameraY += (targetCamY - state.cameraY) * camAlpha
        } else if (level.enableGlassCannon && state.boss.phase == 3) {
            // Vertical scrolling chase camera follows Selene upward!
            val desiredCamY = min(state.cameraY, min(state.boss.y - 360f, player.y - 680f)).coerceAtMost(0f)
            state.cameraX = 0f
            state.cameraY += (desiredCamY - state.cameraY) * (dt * 3.8f).coerceIn(0f, 1f)
        } else if (level.enableGlassCannon && state.cameraY != 0f) {
            state.cameraY += (0f - state.cameraY) * (dt * 6f).coerceIn(0f, 1f)
            if (abs(state.cameraY) < 1f) state.cameraY = 0f
        }

        if (player.invulnerableTimer > 0f) {
            player.invulnerableTimer = max(0f, player.invulnerableTimer - dt)
        }
        if (player.meleeTimer > 0f) {
            player.meleeTimer = max(0f, player.meleeTimer - dt)
        }
        if (player.meleeCooldown > 0f) {
            player.meleeCooldown = max(0f, player.meleeCooldown - dt)
        }
        if (player.shieldFlashTimer > 0f) {
            player.shieldFlashTimer = max(0f, player.shieldFlashTimer - dt)
        }
        if (player.weaponTimer > 0f) {
            player.weaponTimer = max(0f, player.weaponTimer - dt)
            if (player.weaponTimer <= 0f) {
                player.weapon = WeaponType.SWORD
            }
        }
        if (player.speedBoostTimer > 0f) {
            player.speedBoostTimer = max(0f, player.speedBoostTimer - dt)
        }
        if (player.damageBoostTimer > 0f) {
            player.damageBoostTimer = max(0f, player.damageBoostTimer - dt)
        }
    }

    private fun updateShooterBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        if (boss.hitFlashTimer > 0f) {
            boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        }

        // Armor Break stun window (Level 19 Caramel)
        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            return
        }

        val minX = boss.radius + ARENA_PADDING
        val maxX = state.worldWidth - boss.radius - ARENA_PADDING

        // Vanish & reappear across the top (Level 13 Ivanone)
        if (boss.vanishTimer > 0f) {
            boss.vanishTimer = max(0f, boss.vanishTimer - dt)
            if (boss.vanishTimer <= 0f) {
                boss.x = if (player.x < state.worldWidth / 2f) {
                    (state.worldWidth * 0.78f).coerceIn(minX, maxX)
                } else {
                    (state.worldWidth * 0.22f).coerceIn(minX, maxX)
                }
                boss.attackCooldown = 0.55f
                spawnHitParticles(boss.x, boss.y, COLOR_VANISH_SMOKE, 12)
            }
            return
        }

        val speedMultiplier = if (boss.isEnraged) BOSS_ENRAGED_SPEED_MULTIPLIER else 1f
        if (level.arenaTheme == ArenaTheme.PARIS && abs(player.x - boss.x) < 120f) {
            // Louise dodges away from player's vertical line of fire!
            val awayDir = if (player.x >= boss.x) -1f else 1f
            boss.velocityX = awayDir * abs(boss.velocityX)
        }
        boss.x += boss.velocityX * speedMultiplier * dt
        boss.facingDir = if (boss.velocityX >= 0f) 1 else -1

        if (boss.x <= minX) {
            boss.x = minX
            boss.velocityX = abs(boss.velocityX)
        } else if (boss.x >= maxX) {
            boss.x = maxX
            boss.velocityX = -abs(boss.velocityX)
        }

        boss.attackCooldown -= dt
        if (boss.attackCooldown <= 0f) {
            spawnThemedShooterBossAttack()
            boss.attackCooldown = if (boss.isEnraged) {
                level.bossEnragedAttackInterval
            } else {
                level.bossAttackInterval
            }
        }
    }

    private fun spawnThemedShooterBossAttack() {
        when (level.arenaTheme) {
            ArenaTheme.ZURICH -> {
                emitSound(GameSoundEvent.BOSS_ATTACK)
                spawnLolloComplaintAttack()
            }
            ArenaTheme.STUDIO -> {
                if (nextMeleeBossAttackIsCharge) {
                    emitSound(GameSoundEvent.CAMERA_SHUTTER)
                    spawnIvanoneCameraAttack()
                    triggerBossVanish()
                } else {
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    spawnIvanoneShooterDroneAttack()
                }
                nextMeleeBossAttackIsCharge = !nextMeleeBossAttackIsCharge
            }
            ArenaTheme.PARIS -> {
                emitSound(GameSoundEvent.BOSS_ATTACK)
                spawnLouiseSeductionAttack()
            }
            ArenaTheme.GOOGLE_ZURICH -> {
                spawnMarcoPorscheAttack()
            }
            ArenaTheme.HANOI_SPA -> {
                emitSound(GameSoundEvent.BOSS_ATTACK)
                spawnCaramelSpaAttack()
            }
            else -> spawnBossAttack()
        }
    }

    private fun spawnIvanoneShooterDroneAttack() {
        val boss = state.boss
        val player = state.player
        val speed = if (boss.isEnraged) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val angles = if (boss.isEnraged) {
            listOf(baseAngle - 0.20, baseAngle, baseAngle + 0.20)
        } else {
            listOf(baseAngle - 0.12, baseAngle + 0.12)
        }
        spawnHitParticles(boss.x, boss.y + 20f, COLOR_PLAYER_HIT_SPARK, 8)
        for (angle in angles) {
            state.projectiles.add(
                Projectile(
                    x = boss.x,
                    y = boss.y + boss.radius * 0.5f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 22f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.DRONE
                )
            )
        }
    }

    private fun updatePlatformBoardOfDirectors(dt: Float) {
        val lollo = state.boss
        val ivanone = state.secondaryBoss
        val player = state.player

        // Synchronize 3 phases based on combined Board HP (Phase 1 > 66%, Phase 2 33-66%, Phase 3 <= 33%)
        val totalMax = (lollo.maxHp + (ivanone?.maxHp ?: 0)).coerceAtLeast(1)
        val totalHp = lollo.hp + (ivanone?.hp ?: 0)
        val combinedRatio = totalHp.toFloat() / totalMax.toFloat()
        val currentPhase = max(lollo.phase, ivanone?.phase ?: 1)
        val targetPhase = when {
            combinedRatio <= 0.33f -> 3
            combinedRatio <= 0.66f -> 2
            else -> 1
        }
        if (targetPhase > currentPhase) {
            lollo.phase = targetPhase
            if (ivanone != null) ivanone.phase = targetPhase
            state.phaseFlashTimer = if (targetPhase >= 3) 0.60f else 0.45f
            emitSound(GameSoundEvent.BOSS_CHARGE)
            spawnHitParticles(lollo.x, lollo.y, COLOR_SHIELD_BLOCK_SPARK, 18)
            if (ivanone != null && ivanone.hp > 0) {
                spawnHitParticles(ivanone.x, ivanone.y, COLOR_SHIELD_BLOCK_SPARK, 18)
            }
        }
        val phase = max(lollo.phase, ivanone?.phase ?: 1)
        val phaseInterval = when (phase) {
            1 -> level.bossAttackInterval
            2 -> (level.bossAttackInterval + level.bossEnragedAttackInterval) * 0.5f
            else -> level.bossEnragedAttackInterval
        }
        val projSpeed = when (phase) {
            1 -> level.bossProjectileSpeed
            2 -> (level.bossProjectileSpeed + level.bossEnragedProjectileSpeed) * 0.5f
            else -> level.bossEnragedProjectileSpeed
        }

        // Lollo Zurich patrols smoothly on the ground
        if (lollo.hp > 0) {
            val minX = lollo.radius + ARENA_PADDING
            val maxX = state.worldWidth - lollo.radius - ARENA_PADDING
            lollo.y = state.groundY - lollo.radius
            val speedMult = if (phase >= 3 || (ivanone != null && ivanone.hp <= 0)) 1.30f else if (phase == 2) 1.12f else 1.0f
            lollo.x += lollo.velocityX * speedMult * dt
            if (lollo.x <= minX) {
                lollo.x = minX
                lollo.velocityX = abs(level.bossBaseSpeed)
            } else if (lollo.x >= maxX) {
                lollo.x = maxX
                lollo.velocityX = -abs(level.bossBaseSpeed)
            }
            lollo.facingDir = if (player.x >= lollo.x) 1 else -1

            lollo.attackCooldown -= dt
            if (lollo.attackCooldown <= 0f) {
                emitSound(GameSoundEvent.BOSS_ATTACK)
                val baseAngle = atan2((player.y - lollo.y).toDouble(), (player.x - lollo.x).toDouble())
                val label = BOARD_LOLLO_QUOTES[complaintIndex % BOARD_LOLLO_QUOTES.size]
                complaintIndex += 1
                state.projectiles.add(
                    Projectile(
                        x = lollo.x,
                        y = lollo.y - 16f,
                        vx = (cos(baseAngle) * projSpeed * 0.92f).toFloat(),
                        vy = (sin(baseAngle) * projSpeed * 0.92f).toFloat(),
                        radius = 26f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.COMPLAINT,
                        label = label
                    )
                )
                if (phase >= 2) {
                    // Ground shockwave that player jumps over onto platforms!
                    state.projectiles.add(
                        Projectile(
                            x = lollo.x,
                            y = state.groundY - 26f,
                            vx = lollo.facingDir * projSpeed * 0.85f,
                            vy = 0f,
                            radius = 26f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.SHOCKWAVE
                        )
                    )
                }
                if (phase >= 3) {
                    state.projectiles.add(
                        Projectile(
                            x = lollo.x,
                            y = lollo.y - 24f,
                            vx = (cos(baseAngle - 0.22) * projSpeed).toFloat(),
                            vy = (sin(baseAngle - 0.22) * projSpeed).toFloat(),
                            radius = 22f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.COMPUTER,
                            label = "PC"
                        )
                    )
                }
                lollo.attackCooldown = phaseInterval
            }
        }

        // Ivanone patrols upper platform lane and vanishes every 4 hits
        if (ivanone != null && ivanone.hp > 0) {
            if (ivanone.hitFlashTimer > 0f) {
                ivanone.hitFlashTimer = max(0f, ivanone.hitFlashTimer - dt)
            }
            val minX = ivanone.radius + ARENA_PADDING
            val maxX = state.worldWidth - ivanone.radius - ARENA_PADDING
            if (ivanone.vanishTimer > 0f) {
                ivanone.vanishTimer = max(0f, ivanone.vanishTimer - dt)
                if (ivanone.vanishTimer <= 0f) {
                    ivanone.x = if (player.x < state.worldWidth * 0.5f) {
                        (state.worldWidth * 0.80f).coerceIn(minX, maxX)
                    } else {
                        (state.worldWidth * 0.20f).coerceIn(minX, maxX)
                    }
                    ivanone.y = 785f
                    emitSound(GameSoundEvent.BOSS_VANISH)
                    spawnHitParticles(ivanone.x, ivanone.y, COLOR_VANISH_SMOKE, 16)
                }
                return
            }

            ivanone.y = 785f + sin(state.elapsedTime * 1.8f) * 26f
            val speedMult = if (phase >= 3 || lollo.hp <= 0) 1.30f else if (phase == 2) 1.12f else 1.0f
            ivanone.x += ivanone.velocityX * speedMult * dt
            if (ivanone.x <= minX) {
                ivanone.x = minX
                ivanone.velocityX = abs(level.bossBaseSpeed * 0.9f)
            } else if (ivanone.x >= maxX) {
                ivanone.x = maxX
                ivanone.velocityX = -abs(level.bossBaseSpeed * 0.9f)
            }
            ivanone.facingDir = if (player.x >= ivanone.x) 1 else -1

            ivanone.attackCooldown -= dt
            if (ivanone.attackCooldown <= 0f) {
                emitSound(GameSoundEvent.CAMERA_SHUTTER)
                val baseAngle = atan2((player.y - ivanone.y).toDouble(), (player.x - ivanone.x).toDouble())
                state.projectiles.add(
                    Projectile(
                        x = ivanone.x,
                        y = ivanone.y,
                        vx = (cos(baseAngle) * projSpeed).toFloat(),
                        vy = (sin(baseAngle) * projSpeed).toFloat(),
                        radius = 24f,
                        fromPlayer = false,
                        damage = 1,
                        kind = ProjectileKind.CAMERA_FLASH
                    )
                )
                if (phase >= 2) {
                    val offsets = if (phase >= 3) listOf(-0.28, 0.28) else listOf(-0.24)
                    for (offset in offsets) {
                        val a = baseAngle + offset
                        state.projectiles.add(
                            Projectile(
                                x = ivanone.x,
                                y = ivanone.y,
                                vx = (cos(a) * projSpeed * 0.92f).toFloat(),
                                vy = (sin(a) * projSpeed * 0.92f).toFloat(),
                                radius = 22f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.DRONE
                            )
                        )
                    }
                }
                ivanone.attackCooldown = phaseInterval * 1.08f
            }
        }
    }

    private fun updateMeleeBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        if (boss.hitFlashTimer > 0f) {
            boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        }
        if (level.enableHollowKnight) {
            updateHollowKnightBoss(dt)
            return
        }
        if (level.enableStaggerBoss) {
            updateAshenWardenBoss(dt)
            return
        }
        if (level.enableGlassCannon) {
            updateGlassCannonBoss(dt)
            return
        }
        if (level.enableForgeMaster) {
            updateForgeMasterBoss(dt)
            return
        }
        if (level.enableSigrid) {
            updateSigridBoss(dt)
            return
        }
        if (level.enableSigridMuse) {
            updateSigridMuseBoss(dt)
            return
        }
        if (level.enableAuroraValkyrie) {
            updateAuroraValkyrieBoss(dt)
            return
        }
        if (level.enableNightmareKing) {
            updateNightmareKingBoss(dt)
            return
        }
        if (level.enableSamuraiDuel) {
            updateSamuraiDuelBoss(dt)
            return
        }
        if (level.enableNevanDmc3) {
            updateNevanDmc3Boss(dt)
            return
        }
        if (level.enableNTropy) {
            updateNTropyBoss(dt)
            return
        }
        if (level.enableNevan) {
            updateNevanBoss(dt)
            return
        }
        if (level.enableGiantStatue) {
            updateGiantStatueBoss(dt)
            return
        }
        if (level.enableBoardOfDirectors) {
            updatePlatformBoardOfDirectors(dt)
            return
        }

        val minX = boss.radius + ARENA_PADDING
        val maxX = state.worldWidth - boss.radius - ARENA_PADDING
        boss.y = state.groundY - boss.radius

        // Armor Break stun window: boss cannot move or attack while stunned!
        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            return
        }

        // Ivanone vanish / reappear handling
        if (boss.vanishTimer > 0f) {
            boss.vanishTimer = max(0f, boss.vanishTimer - dt)
            if (boss.vanishTimer <= 0f) {
                boss.x = if (player.x < state.worldWidth / 2f) {
                    (state.worldWidth * 0.80f).coerceIn(minX, maxX)
                } else {
                    (state.worldWidth * 0.20f).coerceIn(minX, maxX)
                }
                boss.facingDir = if (player.x >= boss.x) 1 else -1
                boss.action = BossAction.PATROL
                boss.attackCooldown = if (boss.isEnraged) 0.55f else 0.75f
                spawnHitParticles(boss.x, boss.y, COLOR_VANISH_SMOKE, 12)
            }
            return
        }

        when (boss.action) {
            BossAction.PATROL -> {
                val dx = player.x - boss.x
                if (abs(dx) > 12f) {
                    boss.facingDir = if (dx >= 0f) 1 else -1
                }
                val speed = level.bossBaseSpeed * if (boss.isEnraged) 1.35f else 1f
                when (level.arenaTheme) {
                    // Louise: seduces from mid-range, then avoids/retreats when you get close!
                    ArenaTheme.PARIS -> {
                        val avoidDist = boss.radius + player.radius + 145f
                        if (abs(dx) < avoidDist) {
                            val awayDir = if (dx >= 0f) -1 else 1
                            boss.x += awayDir * speed * 1.15f * dt
                        } else if (abs(dx) > avoidDist + 120f) {
                            boss.x += boss.facingDir * speed * 0.7f * dt
                        }
                    }
                    else -> {
                        if (abs(dx) > boss.radius + player.radius + 55f) {
                            boss.x += boss.facingDir * speed * dt
                        }
                    }
                }
                boss.x = boss.x.coerceIn(minX, maxX)

                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    if (nextMeleeBossAttackIsCharge) {
                        boss.action = BossAction.TELEGRAPH_CHARGE
                        boss.actionTimer = if (boss.isEnraged) 0.36f else 0.48f
                    } else {
                        boss.action = BossAction.TELEGRAPH_SHOCKWAVE
                        boss.actionTimer = if (boss.isEnraged) 0.34f else 0.44f
                    }
                    nextMeleeBossAttackIsCharge = !nextMeleeBossAttackIsCharge
                }
            }

            BossAction.TELEGRAPH_SHOCKWAVE -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    when (level.arenaTheme) {
                        ArenaTheme.HANOI -> {
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            spawnChanLanternAttack()
                        }
                        ArenaTheme.ZURICH -> {
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            spawnLolloComplaintAttack()
                        }
                        ArenaTheme.STUDIO -> {
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            spawnIvanoneDroneAttack()
                        }
                        ArenaTheme.PARIS -> {
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            spawnLouiseSeductionAttack()
                        }
                        ArenaTheme.GOOGLE_ZURICH -> spawnMarcoPorscheAttack()
                        ArenaTheme.HANOI_SPA -> {
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            spawnCaramelSpaAttack()
                        }
                        ArenaTheme.OMEGA_FINALE -> {
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            spawnOmegaOrbAndLaserAttack()
                        }
                        else -> {
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            spawnGroundShockwaves()
                        }
                    }
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (boss.isEnraged) {
                        level.bossEnragedAttackInterval
                    } else {
                        level.bossAttackInterval
                    }
                }
            }

            BossAction.TELEGRAPH_CHARGE -> {
                boss.facingDir = if (player.x >= boss.x) 1 else -1
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    when (level.arenaTheme) {
                        ArenaTheme.STUDIO -> {
                            emitSound(GameSoundEvent.CAMERA_SHUTTER)
                            spawnIvanoneCameraAttack()
                            triggerBossVanish()
                        }
                        ArenaTheme.PARIS -> {
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                            spawnLouiseTeaseHeart()
                            val awayDir = if (player.x >= boss.x) -1 else 1
                            val nearEdge = (awayDir < 0 && boss.x < state.worldWidth * 0.30f) ||
                                (awayDir > 0 && boss.x > state.worldWidth * 0.70f)
                            boss.facingDir = if (nearEdge) -awayDir else awayDir
                            boss.action = BossAction.CHARGING
                            boss.actionTimer = 0.52f
                        }
                        else -> {
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                            boss.action = BossAction.CHARGING
                            boss.actionTimer = 0.65f
                        }
                    }
                }
            }

            BossAction.CHARGING -> {
                val baseCharge = when (level.arenaTheme) {
                    ArenaTheme.HANOI -> CHAN_CHARGE_SPEED
                    ArenaTheme.PARIS -> LOUISE_EVADE_SPEED
                    ArenaTheme.GOOGLE_ZURICH -> MARCO_PORSCHE_SPEED
                    else -> BOSS_CHARGE_SPEED
                }
                val enragedCharge = when (level.arenaTheme) {
                    ArenaTheme.HANOI -> CHAN_ENRAGED_CHARGE_SPEED
                    ArenaTheme.PARIS -> LOUISE_ENRAGED_EVADE_SPEED
                    ArenaTheme.GOOGLE_ZURICH -> MARCO_ENRAGED_PORSCHE_SPEED
                    else -> BOSS_ENRAGED_CHARGE_SPEED
                }
                val chargeSpeed = if (boss.isEnraged) enragedCharge else baseCharge
                boss.x += boss.facingDir * chargeSpeed * dt
                if (boss.x <= minX || boss.x >= maxX) {
                    boss.x = boss.x.coerceIn(minX, maxX)
                    boss.actionTimer = 0f
                    spawnHitParticles(boss.x, state.groundY - 24f, COLOR_BOSS_HIT_SPARK, 8)
                }
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (boss.isEnraged) {
                        level.bossEnragedAttackInterval
                    } else {
                        level.bossAttackInterval
                    }
                }
            }
            else -> {
                boss.action = BossAction.PATROL
            }
        }
    }

    private fun triggerBossVanish() {
        val boss = state.boss
        boss.vanishTimer = if (boss.isEnraged) IVANONE_ENRAGED_VANISH_DURATION else IVANONE_VANISH_DURATION
        boss.action = BossAction.PATROL
        boss.hitsSinceVanish = 0
        emitSound(GameSoundEvent.BOSS_VANISH)
        spawnHitParticles(boss.x, boss.y, COLOR_VANISH_SMOKE, 14)
    }

    private fun updateProjectiles(dt: Float) {
        val boundW = if (level.enableGiantStatue) STATUE_WORLD_WIDTH else state.worldWidth
        val minY = if (level.enableGlassCannon && state.boss.phase == 3) state.cameraY - 420f else 0f
        val maxY = when {
            level.enableGiantStatue -> STATUE_WORLD_HEIGHT
            level.enableGlassCannon && state.boss.phase == 3 -> state.cameraY + state.worldHeight + 280f
            else -> state.worldHeight
        }
        val toAdd = mutableListOf<Projectile>()
        val iterator = state.projectiles.iterator()
        while (iterator.hasNext()) {
            val projectile = iterator.next()
            if (projectile.kind == ProjectileKind.LUNAR_BOMB) {
                projectile.vy += 880f * dt
            } else if (projectile.kind == ProjectileKind.MAGMA_SLAG || projectile.kind == ProjectileKind.SIGRID_SNOWBALL) {
                projectile.vy += 760f * dt
            } else if (projectile.kind == ProjectileKind.SIGRID_PAN) {
                projectile.vy += 650f * dt
            } else if (projectile.kind == ProjectileKind.FORGE_HAMMER) {
                val dxBack = state.boss.x - projectile.x
                projectile.vx += dxBack * 1.35f * dt
                projectile.vy += (state.boss.y - projectile.y) * 0.35f * dt
            }
            projectile.x += projectile.vx * dt
            projectile.y += projectile.vy * dt

            if ((projectile.kind == ProjectileKind.MAGMA_SLAG || projectile.kind == ProjectileKind.SIGRID_SNOWBALL) &&
                projectile.y >= state.groundY - projectile.radius
            ) {
                if (projectile.vy > 180f) {
                    projectile.y = state.groundY - projectile.radius
                    projectile.vy = -projectile.vy * 0.68f
                    val bounceColor = if (projectile.kind == ProjectileKind.SIGRID_SNOWBALL) 0xFFE0F7FA.toInt() else 0xFFFF6D00.toInt()
                    spawnHitParticles(projectile.x, state.groundY, color = bounceColor, count = 8)
                }
            }

            if (projectile.kind == ProjectileKind.LUNAR_BOMB) {
                val detonateY = if (level.enableGlassCannon && state.boss.phase == 3) {
                    state.cameraY + state.worldHeight - 160f
                } else {
                    state.groundY - 14f
                }
                if (projectile.y >= detonateY) {
                    iterator.remove()
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    spawnHitParticles(projectile.x, detonateY, color = COLOR_VICTORY_SPARK, count = 16)
                    for (i in 0 until 6) {
                        val a = i * (2.0 * PI / 6.0) - PI / 2.0
                        toAdd.add(
                            Projectile(
                                x = projectile.x,
                                y = detonateY - 10f,
                                vx = (cos(a) * 380.0).toFloat(),
                                vy = (sin(a) * 380.0).toFloat(),
                                radius = 12f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    continue
                }
            }

            val outOfBounds = projectile.x < -projectile.radius * 3f ||
                projectile.x > boundW + projectile.radius * 3f ||
                projectile.y < minY - projectile.radius * 3f ||
                projectile.y > maxY + projectile.radius * 3f
            if (outOfBounds) {
                iterator.remove()
            }
        }
        if (toAdd.isNotEmpty()) {
            state.projectiles.addAll(toAdd)
        }
    }

    private fun resolveCollisions() {
        val boss = state.boss
        val player = state.player

        if (level.mode == BattleMode.MELEE_PLATFORMER && !boss.isVanished && !level.enableGiantStatue) {
            // Player melee swing vs Boss
            if (player.isAttacking && !player.meleeHitApplied) {
                val reach = when (player.weapon) {
                    WeaponType.SPEAR -> 96f
                    WeaponType.HAMMER -> 78f
                    WeaponType.KATANA -> 78f
                    WeaponType.SWORD -> MELEE_REACH_OFFSET
                }
                val hitRadius = when (player.weapon) {
                    WeaponType.HAMMER -> 104f
                    WeaponType.KATANA -> 88f
                    else -> MELEE_HIT_RADIUS
                }
                val strikeX = player.x + player.facingDir * reach
                val strikeY = player.y
                if (level.enableGlassCannon || level.enableForgeMaster || level.enableSigrid || level.enableSigridMuse || level.enableAuroraValkyrie) {
                    // Melee swing reflects special glowing REFLECTABLE_ORB shots back at the boss!
                    for (pr in state.projectiles) {
                        if (pr.fromPlayer || pr.kind != ProjectileKind.REFLECTABLE_ORB) continue
                        if (circlesCollide(strikeX, strikeY, hitRadius + 28f, pr.x, pr.y, pr.radius + 12f)) {
                            pr.fromPlayer = true
                            val angleBack = atan2((boss.y - pr.y).toDouble(), (boss.x - pr.x).toDouble())
                            pr.vx = (cos(angleBack) * 1020.0).toFloat()
                            pr.vy = (sin(angleBack) * 1020.0).toFloat()
                            emitSound(GameSoundEvent.SHIELD_BLOCK)
                            spawnHitParticles(pr.x, pr.y, color = COLOR_SHIELD_BLOCK_SPARK, count = 16)
                        }
                    }
                }
                var hitBarrier = false
                for (barrier in state.barriers) {
                    if (barrier.isDestroyed) continue
                    if (abs(strikeX - barrier.x) <= barrier.width * 0.5f + hitRadius * 0.7f &&
                        abs(strikeY - barrier.y) <= barrier.height * 0.5f + hitRadius * 0.6f
                    ) {
                        player.meleeHitApplied = true
                        hitBarrier = true
                        barrier.hp = max(0, barrier.hp - MELEE_DAMAGE)
                        barrier.hitFlashTimer = 0.14f
                        if (barrier.isDestroyed) {
                            emitSound(GameSoundEvent.ARMOR_BREAK)
                            spawnHitParticles(barrier.x, barrier.y, color = COLOR_ARMOR_SPARK, count = 18)
                            if (level.enableGlassCannon && boss.phase == 1 && state.internal.sniperExposedTimer <= 0f) {
                                state.internal.sniperExposedTimer = 2.6f
                            } else if (level.enableForgeMaster) {
                                handleForgeValveDestroyed(barrier.x, barrier.y)
                            } else if (level.enableSigrid) {
                                handleSigridSpeakerDestroyed(barrier.x, barrier.y)
                            } else if (level.enableSigridMuse) {
                                handleSigridMuseAmpDestroyed(barrier.x, barrier.y)
                            } else if (level.enableAuroraValkyrie) {
                                handleAuroraCrystalDestroyed(barrier.x, barrier.y)
                            }
                        } else {
                            emitSound(GameSoundEvent.SHIELD_BLOCK)
                            spawnHitParticles(barrier.x, barrier.y, color = COLOR_ARMOR_SPARK, count = 8)
                        }
                        break
                    }
                }
                if (!hitBarrier && circlesCollide(strikeX, strikeY, hitRadius, boss.x, boss.y, boss.radius)) {
                    player.meleeHitApplied = true
                    val baseDmg = when (player.weapon) {
                        WeaponType.KATANA -> 18
                        WeaponType.HAMMER -> 14
                        WeaponType.SPEAR -> 14
                        WeaponType.SWORD -> MELEE_DAMAGE
                    }
                    val dmg = if (player.hasDamageBoost) baseDmg * 2 else baseDmg
                    val armorBonus = if (player.weapon == WeaponType.HAMMER) 2 else 1
                    applyDamageToBoss(dmg, strikeX, strikeY, armorMultiplier = armorBonus)
                    if (state.status != GameStatus.PLAYING) {
                        return
                    }
                }
            }

            // Boss body contact vs Player (skip if boss is stunned, Selene, Efesto, Sigrid, Nevan, Seraphina, or Nightmare King!)
            if (!level.enableGlassCannon && !level.enableForgeMaster && !level.enableSigrid && !level.enableSigridMuse && !level.enableAuroraValkyrie && !level.enableNightmareKing && !level.enableSamuraiDuel && !level.enableNevanDmc3 && !level.enableNTropy && !level.enableNevan && !boss.isVanished && !boss.isStunned && !player.isInvulnerable && circlesCollide(
                    player.x, player.y, player.radius * 0.9f,
                    boss.x, boss.y, boss.radius * 0.85f
                )
            ) {
                val pushDir = if (player.x < boss.x) -1 else 1
                player.x = (player.x + pushDir * 64f).coerceIn(
                    player.radius + ARENA_PADDING,
                    state.worldWidth - player.radius - ARENA_PADDING
                )
                if (player.isBlocking) {
                    player.shieldFlashTimer = SHIELD_FLASH_DURATION
                    player.invulnerableTimer = 0.25f
                    emitSound(GameSoundEvent.SHIELD_BLOCK)
                    if (boss.action == BossAction.CHARGING) {
                        boss.action = BossAction.PATROL
                        boss.attackCooldown = level.bossAttackInterval
                    }
                    spawnHitParticles(
                        player.x - pushDir * player.radius,
                        player.y,
                        COLOR_SHIELD_BLOCK_SPARK,
                        10
                    )
                } else {
                    player.vy = -420f
                    player.onGround = false
                    applyDamageToPlayer(1)
                    if (state.status != GameStatus.PLAYING) {
                        return
                    }
                }
            }
        }

        // Level 24 Giant Lollo: player bolts bounce TV and Sofa back at Lollo's giant bald head!
        if (level.enableGiantLollo) {
            val boltsToRemove = mutableListOf<Projectile>()
            for (bolt in state.projectiles) {
                if (!bolt.fromPlayer || bolt.kind != ProjectileKind.PLAYER_BOLT) continue
                for (furniture in state.projectiles) {
                    if (furniture.fromPlayer || !furniture.isReflectableFurniture) continue
                    if (circlesCollide(bolt.x, bolt.y, bolt.radius, furniture.x, furniture.y, furniture.radius)) {
                        boltsToRemove.add(bolt)
                        furniture.fromPlayer = true
                        val angleToBoss = atan2((boss.y - furniture.y).toDouble(), (boss.x - furniture.x).toDouble())
                        furniture.vx = (cos(angleToBoss) * REFLECTED_FURNITURE_SPEED).toFloat()
                        furniture.vy = (sin(angleToBoss) * REFLECTED_FURNITURE_SPEED).toFloat()
                        emitSound(GameSoundEvent.SHIELD_BLOCK)
                        spawnHitParticles(furniture.x, furniture.y, COLOR_SHIELD_BLOCK_SPARK, 12)
                        break
                    }
                }
            }
            if (boltsToRemove.isNotEmpty()) {
                state.projectiles.removeAll(boltsToRemove)
            }
        }

        val iterator = state.projectiles.iterator()
        while (iterator.hasNext()) {
            val projectile = iterator.next()
            if (projectile.fromPlayer) {
                var hitMinion = false
                val minionIter = state.minions.iterator()
                while (minionIter.hasNext()) {
                    val minion = minionIter.next()
                    if (circlesCollide(
                            projectile.x, projectile.y, projectile.radius,
                            minion.x, minion.y, minion.radius
                        )
                    ) {
                        hitMinion = true
                        iterator.remove()
                        minion.hp -= projectile.damage
                        minion.hitFlashTimer = 0.08f
                        if (minion.hp <= 0) {
                            minionIter.remove()
                            emitSound(GameSoundEvent.BOSS_HIT)
                            spawnHitParticles(minion.x, minion.y, COLOR_VICTORY_SPARK, 14)
                        } else {
                            emitSound(GameSoundEvent.BOSS_HIT)
                            spawnHitParticles(projectile.x, projectile.y, COLOR_BOSS_HIT_SPARK, 6)
                        }
                        break
                    }
                }
                if (hitMinion) continue

                // Check destructible weak points (Level 22 Aegis Dreadnought)
                var hitWeakPoint = false
                for (wp in state.weakPoints) {
                    if (wp.isDestroyed) continue
                    val wpX = boss.x + wp.offsetX
                    val wpY = boss.y + wp.offsetY
                    if (circlesCollide(projectile.x, projectile.y, projectile.radius, wpX, wpY, wp.radius)) {
                        hitWeakPoint = true
                        iterator.remove()
                        wp.hp = max(0, wp.hp - projectile.damage)
                        wp.hitFlashTimer = 0.09f
                        if (wp.isDestroyed) {
                            emitSound(GameSoundEvent.ARMOR_BREAK)
                            spawnHitParticles(wpX, wpY, COLOR_VICTORY_SPARK, 18)
                            if (!state.hasActiveWeakPoints) {
                                state.phaseFlashTimer = 0.50f
                                boss.stunTimer = 1.4f
                                spawnHitParticles(boss.x, boss.y, COLOR_SHIELD_BLOCK_SPARK, 24)
                            }
                        } else {
                            emitSound(GameSoundEvent.BOSS_HIT)
                            spawnHitParticles(projectile.x, projectile.y, COLOR_BOSS_HIT_SPARK, 8)
                        }
                        break
                    }
                }
                if (hitWeakPoint) continue

                // Check perimeter turrets (Level 23 Turret Fortress)
                var hitTurret = false
                for (turret in state.turrets) {
                    if (turret.isDestroyed) continue
                    if (circlesCollide(projectile.x, projectile.y, projectile.radius, turret.x, turret.y, turret.radius)) {
                        hitTurret = true
                        iterator.remove()
                        turret.hp = max(0, turret.hp - projectile.damage)
                        turret.hitFlashTimer = 0.09f
                        if (turret.isDestroyed) {
                            emitSound(GameSoundEvent.ARMOR_BREAK)
                            spawnHitParticles(turret.x, turret.y, COLOR_VICTORY_SPARK, 16)
                            if (!state.hasActiveTurrets) {
                                state.phaseFlashTimer = 0.60f
                                boss.attackCooldown = 0.9f
                                emitSound(GameSoundEvent.BOSS_CHARGE)
                                spawnHitParticles(boss.x, boss.y, COLOR_SHIELD_BLOCK_SPARK, 26)
                            }
                        } else {
                            emitSound(GameSoundEvent.BOSS_HIT)
                            spawnHitParticles(projectile.x, projectile.y, COLOR_BOSS_HIT_SPARK, 7)
                        }
                        break
                    }
                }
                if (hitTurret) continue

                // Check secondary boss (Level 27 Board of Directors: Ivanone)
                val secBoss = state.secondaryBoss
                if (secBoss != null && secBoss.hp > 0 && !secBoss.isVanished && circlesCollide(
                        projectile.x, projectile.y, projectile.radius,
                        secBoss.x, secBoss.y, secBoss.radius
                    )
                ) {
                    iterator.remove()
                    applyDamageToBoardMember(
                        target = secBoss,
                        partner = boss,
                        damage = projectile.damage,
                        hitX = projectile.x,
                        hitY = projectile.y,
                        canVanish = true
                    )
                    if (state.status != GameStatus.PLAYING) {
                        return
                    }
                    continue
                }

                if (boss.hp > 0 && !boss.isVanished && circlesCollide(
                        projectile.x, projectile.y, projectile.radius,
                        boss.x, boss.y, boss.radius
                    )
                ) {
                    iterator.remove()
                    if (level.enableBoardOfDirectors) {
                        applyDamageToBoardMember(
                            target = boss,
                            partner = state.secondaryBoss,
                            damage = projectile.damage,
                            hitX = projectile.x,
                            hitY = projectile.y,
                            canVanish = false
                        )
                        if (state.status != GameStatus.PLAYING) {
                            return
                        }
                    } else if (level.enableGlassCannon) {
                        handleSeleneReflectedHit(projectile.x, projectile.y)
                        if (state.status != GameStatus.PLAYING) {
                            return
                        }
                    } else if (level.enableForgeMaster) {
                        handleForgeReflectedHit(projectile.x, projectile.y)
                        if (state.status != GameStatus.PLAYING) {
                            return
                        }
                    } else if (level.enableSigrid || level.enableSigridMuse || level.enableAuroraValkyrie) {
                        handleSigridReflectedHit(projectile.x, projectile.y)
                        if (state.status != GameStatus.PLAYING) {
                            return
                        }
                    } else if (level.enableGiantLollo && projectile.isReflectableFurniture) {
                        if (projectile.kind == ProjectileKind.TV) {
                            state.lolloTvHit = true
                        } else if (projectile.kind == ProjectileKind.SOFA) {
                            state.lolloSofaHit = true
                        }
                        boss.hitFlashTimer = 0.14f
                        emitSound(GameSoundEvent.ARMOR_BREAK)
                        spawnHitParticles(projectile.x, projectile.y, COLOR_VICTORY_SPARK, 20)
                        if (state.lolloTvHit && state.lolloSofaHit) {
                            state.lolloIngolfatoTimer = if (level.enableFuriousLollo) {
                                FURIOUS_LOLLO_INGOLFATO_DURATION
                            } else {
                                LOLLO_INGOLFATO_DURATION
                            }
                            state.lolloTvHit = false
                            state.lolloSofaHit = false
                            state.lasers.clear()
                            state.phaseFlashTimer = 0.55f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                            spawnHitParticles(boss.x, boss.y, COLOR_SHIELD_BLOCK_SPARK, 28)
                        }
                    } else {
                        val isBossProtected = state.hasActiveWeakPoints ||
                            (level.enableTurretFortress && state.hasActiveTurrets) ||
                            (level.enableGiantLollo && !state.isLolloIngolfato)
                        if (isBossProtected) {
                            emitSound(GameSoundEvent.SHIELD_BLOCK)
                            spawnHitParticles(projectile.x, projectile.y, COLOR_ARMOR_SPARK, 8)
                        } else {
                            applyDamageToBoss(projectile.damage, projectile.x, projectile.y)
                            if (state.status != GameStatus.PLAYING) {
                                return
                            }
                        }
                    }
                }
            } else {
                if (circlesCollide(
                        projectile.x, projectile.y, projectile.radius,
                        player.x, player.y, player.radius
                    )
                ) {
                    if (player.isBlocking) {
                        iterator.remove()
                        player.shieldFlashTimer = SHIELD_FLASH_DURATION
                        emitSound(GameSoundEvent.SHIELD_BLOCK)
                        spawnHitParticles(
                            projectile.x,
                            projectile.y,
                            COLOR_SHIELD_BLOCK_SPARK,
                            9
                        )
                    } else if (!player.isInvulnerable) {
                        iterator.remove()
                        applyDamageToPlayer(projectile.damage)
                        if (state.status != GameStatus.PLAYING) {
                            return
                        }
                    }
                }
            }
        }

        // Free-flight body contact with bosses, minion ships, or live perimeter turrets
        if (level.mode == BattleMode.FREE_FLIGHT_SHOOTER && !player.isInvulnerable) {
            val secBoss = state.secondaryBoss
            if (boss.hp > 0 && !boss.isVanished &&
                circlesCollide(player.x, player.y, player.radius * 0.85f, boss.x, boss.y, boss.radius * 0.85f)
            ) {
                applyDamageToPlayer(1)
                if (state.status != GameStatus.PLAYING) return
            } else if (secBoss != null && secBoss.hp > 0 && !secBoss.isVanished &&
                circlesCollide(player.x, player.y, player.radius * 0.85f, secBoss.x, secBoss.y, secBoss.radius * 0.85f)
            ) {
                applyDamageToPlayer(1)
                if (state.status != GameStatus.PLAYING) return
            } else {
                var hitBody = false
                val bodyMinionIter = state.minions.iterator()
                while (bodyMinionIter.hasNext()) {
                    val minion = bodyMinionIter.next()
                    if (circlesCollide(player.x, player.y, player.radius * 0.85f, minion.x, minion.y, minion.radius * 0.85f)) {
                        if (level.enableTechLeadLollo) {
                            bodyMinionIter.remove()
                            emitSound(GameSoundEvent.ARMOR_BREAK)
                            spawnHitParticles(minion.x, minion.y, COLOR_BOSS_HIT_SPARK, 18)
                        }
                        applyDamageToPlayer(1)
                        if (state.status != GameStatus.PLAYING) return
                        hitBody = true
                        break
                    }
                }
                if (!hitBody) {
                    for (turret in state.turrets) {
                        if (turret.isDestroyed) continue
                        if (circlesCollide(player.x, player.y, player.radius * 0.85f, turret.x, turret.y, turret.radius * 0.85f)) {
                            applyDamageToPlayer(1)
                            if (state.status != GameStatus.PLAYING) return
                            break
                        }
                    }
                }
            }
        }
        // Active Laser Beam collision vs Player
        if (state.lasers.isNotEmpty() && !player.isInvulnerable) {
            for (laser in state.lasers) {
                if (!laser.isActive) continue
                val hit = if (laser.isHorizontal) {
                    abs(player.y - laser.position) <= player.radius * 0.75f + laser.thickness * 0.45f
                } else {
                    abs(player.x - laser.position) <= player.radius * 0.75f + laser.thickness * 0.45f
                }
                if (hit) {
                    applyDamageToPlayer(1)
                    if (state.status != GameStatus.PLAYING) {
                        return
                    }
                    break
                }
            }
        }
    }

    private fun applyDamageToBoardMember(
        target: Boss,
        partner: Boss?,
        damage: Int,
        hitX: Float,
        hitY: Float,
        canVanish: Boolean
    ) {
        target.hitFlashTimer = BOSS_HIT_FLASH_DURATION
        target.hp = max(0, target.hp - damage)
        spawnHitParticles(hitX, hitY, color = COLOR_BOSS_HIT_SPARK, count = 8)

        if (target.hp <= 0) {
            target.vanishTimer = 0f
            spawnHitParticles(target.x, target.y, color = COLOR_VICTORY_SPARK, count = 24)
            if (partner == null || partner.hp <= 0) {
                state.status = GameStatus.VICTORY
                state.endStateCooldown = END_STATE_COOLDOWN
                state.projectiles.clear()
                state.pickups.clear()
                state.lasers.clear()
                emitSound(GameSoundEvent.VICTORY)
            } else {
                // Surviving Board member absorbs the other seat -> SUPER-CEO MODE!
                partner.phase = max(partner.phase, 2)
                partner.hp = min(partner.maxHp, partner.hp + 30)
                partner.displayedHp = max(partner.displayedHp, partner.hp.toFloat())
                state.phaseFlashTimer = 0.65f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                spawnHitParticles(partner.x, partner.y, color = COLOR_SHIELD_BLOCK_SPARK, count = 26)
            }
            return
        }

        emitSound(GameSoundEvent.BOSS_HIT)
        if (canVanish) {
            target.hitsSinceVanish += 1
            if (target.hitsSinceVanish >= 4) {
                target.hitsSinceVanish = 0
                target.vanishTimer = 0.65f
                emitSound(GameSoundEvent.BOSS_VANISH)
                spawnHitParticles(target.x, target.y, COLOR_VANISH_SMOKE, 14)
            }
        }
    }

    private fun updateHollowKnightBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val minX = boss.radius + ARENA_PADDING
        val maxX = state.worldWidth - boss.radius - ARENA_PADDING
        val groundBossY = state.groundY - boss.radius
        val phase = boss.phase

        when (boss.action) {
            BossAction.PATROL -> {
                boss.y = groundBossY
                val dx = player.x - boss.x
                if (abs(dx) > 12f) {
                    boss.facingDir = if (dx >= 0f) 1 else -1
                }
                val speed = level.bossBaseSpeed * (1f + (phase - 1) * 0.22f)
                if (abs(dx) > 210f) {
                    boss.x = (boss.x + boss.facingDir * speed * dt).coerceIn(minX, maxX)
                }
                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val moveCount = if (phase >= 2) 4 else 3
                    val move = state.internal.hollowAttackIndex % moveCount
                    state.internal.hollowAttackIndex += 1
                    when (move) {
                        0 -> {
                            boss.action = BossAction.TELEGRAPH_CHARGE
                            boss.actionTimer = if (phase >= 3) 0.48f else 0.62f
                            boss.facingDir = if (player.x >= boss.x) 1 else -1
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                        }
                        1 -> {
                            boss.action = BossAction.TELEGRAPH_DIVE
                            boss.actionTimer = if (phase >= 3) 0.52f else 0.65f
                            state.internal.hollowDiveTargetX = player.x.coerceIn(minX, maxX)
                            emitSound(GameSoundEvent.JUMP)
                        }
                        2 -> {
                            boss.action = BossAction.TELEGRAPH_VOLLEY
                            boss.actionTimer = if (phase >= 3) 0.46f else 0.58f
                            boss.facingDir = if (player.x >= boss.x) 1 else -1
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                        }
                        else -> {
                            boss.action = BossAction.TELEGRAPH_PILLARS
                            boss.actionTimer = 0.55f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                    }
                }
            }

            BossAction.TELEGRAPH_CHARGE -> {
                boss.y = groundBossY
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    boss.action = BossAction.CHARGING
                    boss.actionTimer = 0.52f
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                }
            }

            BossAction.CHARGING -> {
                boss.y = groundBossY
                val dashSpeed = 940f + (phase - 1) * 140f
                boss.x = (boss.x + boss.facingDir * dashSpeed * dt).coerceIn(minX, maxX)
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f || boss.x <= minX + 4f || boss.x >= maxX - 4f) {
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 3) 0.85f else if (phase == 2) 1.15f else 1.45f
                }
            }

            BossAction.TELEGRAPH_DIVE -> {
                // Leap high above target X and hover menacingly before slamming down
                val hoverY = state.groundY - 460f
                boss.x += (state.internal.hollowDiveTargetX - boss.x) * (dt * 7.5f).coerceAtMost(1f)
                boss.y += (hoverY - boss.y) * (dt * 9.5f).coerceAtMost(1f)
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    boss.action = BossAction.DIVING
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                }
            }

            BossAction.DIVING -> {
                boss.y += 1550f * dt
                if (boss.y >= groundBossY) {
                    boss.y = groundBossY
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    spawnHitParticles(boss.x, state.groundY - 12f, color = COLOR_BOSS_HIT_SPARK, count = 16)
                    val waveSpeed = 480f + (phase - 1) * 85f
                    for (dir in -1..1 step 2) {
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + dir * 48f,
                                y = state.groundY - 26f,
                                vx = dir * waveSpeed,
                                vy = 0f,
                                radius = 24f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.SHOCKWAVE
                            )
                        )
                    }
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 3) 0.90f else if (phase == 2) 1.20f else 1.50f
                }
            }

            BossAction.TELEGRAPH_VOLLEY -> {
                boss.y = groundBossY
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val count = when (phase) {
                        1 -> 3
                        2 -> 5
                        else -> 7
                    }
                    val baseAngle = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                    val speed = if (phase >= 2) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
                    val spread = 0.24
                    for (i in 0 until count) {
                        val a = baseAngle + (i - (count - 1) / 2.0) * spread
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + boss.facingDir * 36f,
                                y = boss.y - 24f,
                                vx = (cos(a) * speed).toFloat(),
                                vy = (sin(a) * speed).toFloat(),
                                radius = 17f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 3) 0.95f else if (phase == 2) 1.25f else 1.55f
                }
            }

            BossAction.TELEGRAPH_PILLARS -> {
                boss.y = groundBossY
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val pillarCount = if (phase >= 3) 4 else 3
                    val spacing = state.worldWidth / (pillarCount + 1)
                    for (i in 1..pillarCount) {
                        val px = (spacing * i + sin(state.elapsedTime + i) * 40f).coerceIn(110f, state.worldWidth - 110f)
                        state.lasers.add(
                            LaserBeam(
                                isHorizontal = false,
                                position = px,
                                thickness = 56f,
                                telegraphTimer = 0.85f,
                                activeTimer = 0.65f
                            )
                        )
                    }
                    emitSound(GameSoundEvent.LASER_FIRE)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 3) 1.15f else 1.45f
                }
            }

            BossAction.TELEGRAPH_SHOCKWAVE -> {
                boss.action = BossAction.PATROL
            }
        }
    }

    private fun updateLeviathanBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val phase = boss.phase

        // Graceful figure-8 cosmic flight across upper/mid space
        val speedScale = 1f + (phase - 1) * 0.25f
        val t = state.elapsedTime * 0.85f * speedScale
        val targetX = state.worldWidth * 0.5f + sin(t) * (state.worldWidth * 0.32f)
        val targetY = 420f + sin(t * 2f) * 140f
        boss.x += (targetX - boss.x) * (dt * 3.5f).coerceAtMost(1f)
        boss.y += (targetY - boss.y) * (dt * 3.5f).coerceAtMost(1f)

        boss.attackCooldown -= dt
        if (boss.attackCooldown <= 0f) {
            val pattern = state.internal.leviathanAttackIndex % 3
            state.internal.leviathanAttackIndex += 1
            val projSpeed = if (phase >= 2) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
            when (pattern) {
                0 -> {
                    // Aimed plasma fan
                    val aim = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                    val count = 3 + phase * 2
                    for (i in 0 until count) {
                        val a = aim + (i - (count - 1) / 2.0) * 0.20
                        state.projectiles.add(
                            Projectile(
                                x = boss.x,
                                y = boss.y,
                                vx = (cos(a) * projSpeed).toFloat(),
                                vy = (sin(a) * projSpeed).toFloat(),
                                radius = 16f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
                1 -> {
                    // 10-way Supernova spiral ring (great moment for player's Nova-Burst Special!)
                    val count = 8 + phase * 2
                    val spinOffset = state.elapsedTime * 1.4
                    for (i in 0 until count) {
                        val a = spinOffset + i * (2.0 * kotlin.math.PI / count)
                        state.projectiles.add(
                            Projectile(
                                x = boss.x,
                                y = boss.y,
                                vx = (cos(a) * (projSpeed * 0.82f)).toFloat(),
                                vy = (sin(a) * (projSpeed * 0.82f)).toFloat(),
                                radius = 15f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                }
                else -> {
                    // Crossed cosmic laser beams (horizontal + vertical in Phase 2+)
                    state.lasers.add(
                        LaserBeam(
                            isHorizontal = true,
                            position = player.y.coerceIn(280f, state.worldHeight - 280f),
                            thickness = 46f,
                            telegraphTimer = 1.10f,
                            activeTimer = 0.55f
                        )
                    )
                    if (phase >= 2) {
                        state.lasers.add(
                            LaserBeam(
                                isHorizontal = false,
                                position = player.x.coerceIn(140f, state.worldWidth - 140f),
                                thickness = 46f,
                                telegraphTimer = 1.10f,
                                activeTimer = 0.55f
                            )
                        )
                    }
                    emitSound(GameSoundEvent.LASER_FIRE)
                }
            }
            boss.attackCooldown = when (phase) {
                1 -> level.bossAttackInterval
                2 -> level.bossEnragedAttackInterval
                else -> level.bossEnragedAttackInterval * 0.88f
            }
        }
    }

    private fun updateAshenWardenBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val minX = boss.radius + ARENA_PADDING
        val maxX = state.worldWidth - boss.radius - ARENA_PADDING
        val groundBossY = state.groundY - boss.radius
        val phase = boss.phase
        boss.y = groundBossY

        // Stagger posture decays if player stops sustaining pressure!
        if (boss.staggerCounter > 0 && !boss.isStunned) {
            boss.staggerDecayTimer -= dt
            if (boss.staggerDecayTimer <= 0f) {
                boss.staggerCounter = max(0, boss.staggerCounter - 1)
                boss.staggerDecayTimer = 0.65f
            }
        }

        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            return
        }

        when (boss.action) {
            BossAction.PATROL -> {
                val dx = player.x - boss.x
                if (abs(dx) > 28f) {
                    boss.facingDir = if (dx >= 0f) 1 else -1
                }
                val speed = level.bossBaseSpeed * (1f + (phase - 1) * 0.14f)
                if (abs(dx) > 200f) {
                    boss.x = (boss.x + boss.facingDir * speed * dt).coerceIn(minX, maxX)
                }
                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val moveCount = if (phase >= 2) 4 else 3
                    val move = state.internal.hollowAttackIndex % moveCount
                    state.internal.hollowAttackIndex += 1
                    when (move) {
                        0 -> {
                            // Move 1: Fiery Whirlwind Mace Sweep
                            boss.action = BossAction.TELEGRAPH_SHOCKWAVE
                            boss.actionTimer = if (phase >= 3) 0.78f else 0.92f
                            boss.facingDir = if (player.x >= boss.x) 1 else -1
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                        }
                        1 -> {
                            // Move 2: Ash Meteor Rain from the ceiling
                            boss.action = BossAction.TELEGRAPH_PILLARS
                            boss.actionTimer = 0.95f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        2 -> {
                            // Move 3: Grounded Triple Seismic Slam (1... 2... 3 -> mace stuck recovery!)
                            boss.action = BossAction.TELEGRAPH_DIVE
                            boss.actionTimer = 0.72f
                            state.internal.wardenSlamCount = 0
                            boss.facingDir = if (player.x >= boss.x) 1 else -1
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                        }
                        else -> {
                            // Move 4 (Phase 2-3): Chest Furnace Ember Nova
                            boss.action = BossAction.TELEGRAPH_VOLLEY
                            boss.actionTimer = 0.88f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                    }
                }
            }

            BossAction.TELEGRAPH_SHOCKWAVE -> {
                // Fiery Whirlwind Sweep: sweeps wide around himself + twin slow ground flames
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 18)
                    val sweepSpeed = 320f + (phase - 1) * 50f
                    for (dir in -1..1 step 2) {
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + dir * 70f,
                                y = state.groundY - 30f,
                                vx = dir * sweepSpeed,
                                vy = 0f,
                                radius = 26f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.SHOCKWAVE
                            )
                        )
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + dir * 56f,
                                y = boss.y - 10f,
                                vx = dir * (sweepSpeed * 0.78f),
                                vy = -110f,
                                radius = 17f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 2) level.bossEnragedAttackInterval else level.bossAttackInterval
                }
            }

            BossAction.TELEGRAPH_PILLARS -> {
                // Ash Meteor Rain: summons staggered slow meteors falling from above!
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val count = 4 + phase
                    val spacing = state.worldWidth / (count + 1)
                    val fallSpeed = 270f + (phase - 1) * 45f
                    for (i in 1..count) {
                        val mx = (spacing * i + sin(state.elapsedTime * 2f + i) * 35f).coerceIn(80f, state.worldWidth - 80f)
                        state.projectiles.add(
                            Projectile(
                                x = mx,
                                y = 140f - (i % 2) * 90f,
                                vx = 0f,
                                vy = fallSpeed,
                                radius = 22f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.HOT_STONE
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 2) level.bossEnragedAttackInterval else level.bossAttackInterval
                }
            }

            BossAction.TELEGRAPH_DIVE -> {
                // Grounded Triple Seismic Slam (3 rhythmic slams, then mace sticks briefly!)
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val slamIdx = state.internal.wardenSlamCount
                    state.internal.wardenSlamCount += 1
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    spawnHitParticles(boss.x + boss.facingDir * 58f, state.groundY - 10f, color = COLOR_BOSS_HIT_SPARK, count = 14)
                    val speed = 300f + slamIdx * 55f + (phase - 1) * 35f
                    for (dir in -1..1 step 2) {
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + dir * 50f,
                                y = state.groundY - 26f,
                                vx = dir * speed,
                                vy = 0f,
                                radius = 24f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.SHOCKWAVE
                            )
                        )
                    }
                    val totalSlams = if (phase >= 2) 3 else 2
                    if (state.internal.wardenSlamCount >= totalSlams) {
                        boss.action = BossAction.PATROL
                        // Brief recovery window after the final slam (great chance to flank & stagger!)
                        boss.attackCooldown = level.bossAttackInterval + 0.45f
                    } else {
                        boss.actionTimer = 0.62f
                    }
                }
            }

            BossAction.TELEGRAPH_VOLLEY -> {
                // Chest Furnace Ember Nova: slow radial ring of embers!
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val count = if (phase >= 3) 10 else 8
                    val speed = if (phase >= 3) level.bossEnragedProjectileSpeed * 0.78f else level.bossProjectileSpeed * 0.80f
                    for (i in 0 until count) {
                        val a = i * (2.0 * kotlin.math.PI / count) + 0.2
                        state.projectiles.add(
                            Projectile(
                                x = boss.x,
                                y = boss.y,
                                vx = (cos(a) * speed).toFloat(),
                                vy = (sin(a) * speed).toFloat(),
                                radius = 17f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 2) level.bossEnragedAttackInterval else level.bossAttackInterval
                }
            }

            else -> {
                boss.action = BossAction.PATROL
            }
        }
    }

    private fun updateEclipseHeraldBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val phase = boss.phase

        // Eclipse stagger decays if player stops sustained fire
        if (boss.staggerCounter > 0 && !boss.isStunned) {
            boss.staggerDecayTimer -= dt
            if (boss.staggerDecayTimer <= 0f) {
                boss.staggerCounter = max(0, boss.staggerCounter - 1)
                boss.staggerDecayTimer = 0.45f
            }
        }

        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            return
        }

        // Slow, stately orbital drift across upper-mid cosmos
        val t = state.elapsedTime * (0.55f + (phase - 1) * 0.12f)
        val targetX = state.worldWidth * 0.5f + sin(t) * (state.worldWidth * 0.28f)
        val targetY = 420f + cos(t * 1.5f) * 115f
        boss.x += (targetX - boss.x) * (dt * 2.6f).coerceAtMost(1f)
        boss.y += (targetY - boss.y) * (dt * 2.6f).coerceAtMost(1f)

        when (boss.action) {
            BossAction.PATROL -> {
                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val moveCount = if (phase >= 2) 4 else 3
                    val move = state.internal.eclipseAttackIndex % moveCount
                    state.internal.eclipseAttackIndex += 1
                    when (move) {
                        0 -> {
                            boss.action = BossAction.TELEGRAPH_SHOCKWAVE
                            boss.actionTimer = 0.95f
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                        }
                        1 -> {
                            boss.action = BossAction.TELEGRAPH_PILLARS
                            boss.actionTimer = 0.90f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        2 -> {
                            boss.action = BossAction.TELEGRAPH_VOLLEY
                            boss.actionTimer = 1.05f
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                        }
                        else -> {
                            boss.action = BossAction.TELEGRAPH_CHARGE
                            boss.actionTimer = 0.95f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                    }
                }
            }

            BossAction.TELEGRAPH_SHOCKWAVE -> {
                // Cardinal + Diagonal Star Cross (slow geometric waves)
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val speed = if (phase >= 2) level.bossEnragedProjectileSpeed * 0.85f else level.bossProjectileSpeed
                    val rays = if (phase >= 3) 8 else 4
                    val offset = if (state.internal.eclipseAttackIndex % 2 == 0) 0.0 else kotlin.math.PI / 4.0
                    for (i in 0 until rays) {
                        val a = offset + i * (2.0 * kotlin.math.PI / rays)
                        for (ring in 0..1) {
                            val sp = speed * (0.78f + ring * 0.28f)
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x,
                                    y = boss.y,
                                    vx = (cos(a) * sp).toFloat(),
                                    vy = (sin(a) * sp).toFloat(),
                                    radius = 16f,
                                    fromPlayer = false,
                                    damage = 1,
                                    kind = ProjectileKind.BOSS_ORB
                                )
                            )
                        }
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 2) level.bossEnragedAttackInterval else level.bossAttackInterval
                }
            }

            BossAction.TELEGRAPH_PILLARS -> {
                // Crossed / Parallel Eclipse Lasers with generous 1.25s telegraph!
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    state.lasers.add(
                        LaserBeam(
                            isHorizontal = true,
                            position = player.y.coerceIn(280f, state.worldHeight - 280f),
                            thickness = 46f,
                            telegraphTimer = 1.25f,
                            activeTimer = 0.55f
                        )
                    )
                    state.lasers.add(
                        LaserBeam(
                            isHorizontal = false,
                            position = player.x.coerceIn(140f, state.worldWidth - 140f),
                            thickness = 46f,
                            telegraphTimer = 1.25f,
                            activeTimer = 0.55f
                        )
                    )
                    emitSound(GameSoundEvent.LASER_FIRE)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = (if (phase >= 2) level.bossEnragedAttackInterval else level.bossAttackInterval) + 0.35f
                }
            }

            BossAction.TELEGRAPH_VOLLEY -> {
                // Aimed Crescent Salvo + Flanking Orbs
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val aim = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                    val speed = if (phase >= 2) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
                    val count = 3 + phase
                    for (i in 0 until count) {
                        val a = aim + (i - (count - 1) / 2.0) * 0.24
                        state.projectiles.add(
                            Projectile(
                                x = boss.x,
                                y = boss.y,
                                vx = (cos(a) * speed).toFloat(),
                                vy = (sin(a) * speed).toFloat(),
                                radius = 16f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (phase >= 2) level.bossEnragedAttackInterval else level.bossAttackInterval
                }
            }

            BossAction.TELEGRAPH_CHARGE -> {
                // Hypnotic Slow Twin Lunar Spiral (Phase 2-3)
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val count = if (phase >= 3) 14 else 10
                    val speed = level.bossProjectileSpeed * 0.78f
                    val spin = state.elapsedTime * 1.1
                    for (i in 0 until count) {
                        val a = spin + i * (2.0 * kotlin.math.PI / count)
                        state.projectiles.add(
                            Projectile(
                                x = boss.x,
                                y = boss.y,
                                vx = (cos(a) * speed).toFloat(),
                                vy = (sin(a) * speed).toFloat(),
                                radius = 15f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = level.bossEnragedAttackInterval + 0.25f
                }
            }

            else -> {
                boss.action = BossAction.PATROL
            }
        }
    }

    private fun enterSelenePhase1(sideIndex: Int, animateTeleport: Boolean = false) {
        val boss = state.boss
        if (animateTeleport) {
            state.internal.sniperTeleportFromX = boss.x
            state.internal.sniperTeleportFromY = boss.y
            state.internal.sniperTeleportTimer = 0.55f
        }
        boss.phase = 1
        state.cameraX = 0f
        state.cameraY = 0f
        state.platforms.clear()
        state.barriers.clear()
        val isRight = (sideIndex % 2 == 0)
        val perchX = if (isRight) 790f else 210f
        val perchY = 580f
        // Selene's high balcony (only platform present during barrage!)
        state.platforms.add(
            MovingPlatform(
                x = perchX,
                y = perchY,
                width = 260f,
                vx = 0f,
                minX = perchX,
                maxX = perchX,
                spawnTimer = if (animateTeleport) 0.48f else 0.35f
            )
        )
        state.internal.sniperPerchIndex = sideIndex % 2
        state.internal.sniperHitsOnPerch = 0
        state.internal.sniperPhaseTimer = 4.5f // Barrage duration before parkour platforms materialize
        state.internal.sniperParkourTimer = 0f
        state.internal.sniperExposedTimer = 0f
        state.internal.sniperIsFalling = false
        state.internal.sniperLeapTimer = 0f
        boss.x = perchX
        boss.y = perchY - boss.radius
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.attackCooldown = 0.85f

        // Impassable floor-to-ceiling crystal prism wall guarding the inner side of her balcony!
        val barrierX = if (isRight) perchX - 102f else perchX + 102f
        val wallHeight = 680f
        state.barriers.add(
            CrystalBarrier(
                x = barrierX,
                y = perchY - wallHeight * 0.5f,
                width = 44f,
                height = wallHeight,
                hp = 30,
                maxHp = 30,
                spawnTimer = 0.48f
            )
        )
    }

    private fun spawnPhase1ParkourPlatforms() {
        val isRight = state.internal.sniperPerchIndex == 0
        // Timed stepping-stone crystal platforms cascading upward with staggered spawn animation!
        val coords = if (isRight) {
            listOf(
                Triple(240f, 1080f, 200f),
                Triple(490f, 910f, 190f),
                Triple(340f, 740f, 190f),
                Triple(560f, 620f, 170f)
            )
        } else {
            listOf(
                Triple(760f, 1080f, 200f),
                Triple(510f, 910f, 190f),
                Triple(660f, 740f, 190f),
                Triple(440f, 620f, 170f)
            )
        }
        coords.forEachIndexed { idx, (px, py, pw) ->
            state.platforms.add(
                MovingPlatform(
                    x = px,
                    y = py,
                    width = pw,
                    vx = 0f,
                    minX = px,
                    maxX = px,
                    spawnTimer = 0.44f + idx * 0.10f
                )
            )
            spawnHitParticles(px, py, color = COLOR_ARMOR_SPARK, count = 8)
        }
        state.internal.sniperParkourTimer = 7.8f
        emitSound(GameSoundEvent.BOSS_CHARGE)
    }

    private fun enterSelenePhase2() {
        val boss = state.boss
        state.internal.sniperTeleportFromX = boss.x
        state.internal.sniperTeleportFromY = boss.y
        state.internal.sniperTeleportTimer = 0.62f
        state.internal.sniperTransitionTimer = 0.95f
        boss.phase = 2
        state.phaseFlashTimer = 0.55f
        state.cameraY = 0f
        state.projectiles.clear()
        state.barriers.clear()
        state.platforms.clear()
        // Gently push player down if they were up on Phase 1's high balcony so they land cleanly on the floor!
        if (state.player.y < 860f) {
            state.player.y = max(state.player.y, 700f)
            state.player.vy = max(state.player.vy, 280f)
            state.player.onGround = false
            spawnHitParticles(state.player.x, state.player.y, COLOR_ARMOR_SPARK, 12)
        }
        // 3 high unreachable platforms materializing with staggered glow
        state.platforms.add(MovingPlatform(x = 210f, y = 550f, width = 210f, vx = 0f, minX = 210f, maxX = 210f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = 500f, y = 470f, width = 220f, vx = 0f, minX = 500f, maxX = 500f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = 790f, y = 550f, width = 210f, vx = 0f, minX = 790f, maxX = 790f, spawnTimer = 0.65f))
        state.internal.sniperPerchIndex = 1
        state.internal.sniperPlatformHp = 2
        state.internal.sniperHitsOnPerch = 0
        state.internal.sniperIsFalling = false
        state.internal.sniperLeapTimer = 0f
        state.internal.hollowAttackIndex = 0
        boss.x = 500f
        boss.y = 470f - boss.radius
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.attackCooldown = 0.9f
        emitSound(GameSoundEvent.BOSS_VANISH)
        spawnHitParticles(boss.x, boss.y, COLOR_LOUISE_PINK, 22)
    }

    private fun enterSelenePhase3() {
        val boss = state.boss
        state.internal.sniperTeleportFromX = boss.x
        state.internal.sniperTeleportFromY = boss.y
        state.internal.sniperTeleportTimer = 0.62f
        state.internal.sniperTransitionTimer = 0.85f
        boss.phase = 3
        state.phaseFlashTimer = 0.60f
        state.projectiles.clear()
        state.barriers.clear()
        state.platforms.clear()
        state.cameraX = 0f
        state.cameraY = 0f
        // Build vertical climbing tower of 18 staggered crystal platforms going upward!
        val xs = floatArrayOf(240f, 540f, 780f, 480f, 220f, 520f, 760f)
        for (i in 0 until 18) {
            val py = 1090f - i * 175f
            val px = xs[i % xs.size]
            state.platforms.add(
                MovingPlatform(
                    x = px,
                    y = py,
                    width = 220f,
                    vx = 0f,
                    minX = px,
                    maxX = px,
                    spawnTimer = if (i < 6) 0.40f + i * 0.08f else 0f
                )
            )
        }
        state.internal.sniperPerchIndex = 3
        state.internal.sniperChaseReflects = 0
        state.internal.sniperExhausted = false
        state.internal.sniperHitsOnPerch = 0
        state.internal.sniperIsFalling = false
        state.internal.sniperLeapTimer = 0f
        state.internal.hollowAttackIndex = 0
        val startPerch = state.platforms[3]
        boss.x = startPerch.x
        boss.y = startPerch.y - boss.radius
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.attackCooldown = 0.85f
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, COLOR_ARMOR_SPARK, 24)
    }

    private fun enterSelenePhase4() {
        val boss = state.boss
        boss.phase = 4
        state.phaseFlashTimer = 0.65f
        state.internal.sniperTransitionTimer = 0.75f
        state.projectiles.clear()
        state.barriers.clear()
        state.platforms.clear()
        state.cameraX = 0f
        state.cameraY = 0f
        state.player.y = min(state.player.y, state.groundY - state.player.radius).coerceAtLeast(300f)
        state.internal.sniperExhausted = true
        state.internal.sniperHitsOnPerch = 0
        state.internal.sniperParryCounter = 0
        state.internal.sniperDashCooldown = 1.0f
        state.internal.sniperLeapTimer = 0f
        // Dramatic fall onto the arena floor!
        state.internal.sniperIsFalling = true
        state.internal.sniperFallVy = -140f
        boss.y = min(boss.y, 460f)
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.attackCooldown = 0.9f
        emitSound(GameSoundEvent.ARMOR_BREAK)
        spawnHitParticles(boss.x, boss.y, COLOR_LOUISE_PINK, 28)
    }

    private fun handleSeleneReflectedHit(hitX: Float, hitY: Float) {
        val boss = state.boss
        boss.hitFlashTimer = 0.28f
        state.internal.sniperHurtTimer = 0.40f
        state.internal.sniperReflectFeedbackTimer = 0.80f
        when (boss.phase) {
            2 -> {
                // Reflected golden orb damages Selene's current platform!
                state.internal.sniperPlatformHp -= 1
                emitSound(GameSoundEvent.ARMOR_BREAK)
                spawnHitParticles(boss.x, boss.y + boss.radius, COLOR_VICTORY_SPARK, 26)
                if (state.internal.sniperPlatformHp <= 0) {
                    // Shatter her platform -> REAL FALLING ANIMATION to the floor -> stunned for up to 4 hits!
                    val perch = state.platforms.getOrNull(state.internal.sniperPerchIndex)
                    if (perch != null) {
                        perch.respawnTimer = 9.0f
                    }
                    state.internal.sniperIsFalling = true
                    state.internal.sniperFallVy = -220f
                    state.internal.sniperLeapTimer = 0f
                    state.internal.sniperHitsOnPerch = 0
                    boss.action = BossAction.PATROL
                    spawnHitParticles(boss.x, boss.y + boss.radius, COLOR_ARMOR_SPARK, 30)
                }
            }
            3 -> {
                // Reflected golden orb gives brief mini-stun; after 5 she collapses exhausted!
                state.internal.sniperChaseReflects += 1
                emitSound(GameSoundEvent.ARMOR_BREAK)
                spawnHitParticles(hitX, hitY, COLOR_VICTORY_SPARK, 24)
                boss.action = BossAction.PATROL
                if (state.internal.sniperChaseReflects >= 5) {
                    state.internal.sniperExhausted = true
                    boss.stunTimer = 5.0f
                    state.internal.sniperHitsOnPerch = 0
                    spawnHitParticles(boss.x, boss.y, COLOR_SHIELD_BLOCK_SPARK, 32)
                } else {
                    boss.stunTimer = 0.85f
                }
            }
            else -> {
                applyDamageToBoss(14, hitX, hitY)
            }
        }
    }

    private fun startSeleneLeapTo(targetIdx: Int) {
        val target = state.platforms.getOrNull(targetIdx) ?: return
        val boss = state.boss
        state.internal.sniperPerchIndex = targetIdx
        state.internal.sniperLeapStartX = boss.x
        state.internal.sniperLeapStartY = boss.y
        state.internal.sniperLeapEndX = target.x
        state.internal.sniperLeapEndY = target.y - boss.radius
        state.internal.sniperLeapTimer = 0.42f
        emitSound(GameSoundEvent.JUMP)
    }

    private fun updateGlassCannonBoss(dt: Float) {
        val boss = state.boss
        val player = state.player

        for (b in state.barriers) {
            if (b.hitFlashTimer > 0f) {
                b.hitFlashTimer = max(0f, b.hitFlashTimer - dt)
            }
            if (b.spawnTimer > 0f) {
                b.spawnTimer = max(0f, b.spawnTimer - dt)
            }
        }

        if (state.internal.sniperTeleportTimer > 0f) {
            state.internal.sniperTeleportTimer = max(0f, state.internal.sniperTeleportTimer - dt)
        }
        if (state.internal.sniperHurtTimer > 0f) {
            state.internal.sniperHurtTimer = max(0f, state.internal.sniperHurtTimer - dt)
        }
        if (state.internal.sniperReflectFeedbackTimer > 0f) {
            state.internal.sniperReflectFeedbackTimer = max(0f, state.internal.sniperReflectFeedbackTimer - dt)
        }
        if (state.internal.sniperGuardOpenTimer > 0f) {
            state.internal.sniperGuardOpenTimer = max(0f, state.internal.sniperGuardOpenTimer - dt)
        }

        // REAL FALLING ANIMATION when knocked off a shattered platform or entering Phase 4!
        if (state.internal.sniperIsFalling) {
            state.internal.sniperFallVy += 1950f * dt
            boss.y += state.internal.sniperFallVy * dt
            val floorY = state.groundY - boss.radius
            if (boss.y >= floorY) {
                boss.y = floorY
                state.internal.sniperIsFalling = false
                state.internal.sniperFallVy = 0f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                spawnHitParticles(boss.x, state.groundY - 12f, COLOR_JUMP_DUST, 22)
                if (boss.phase == 2) {
                    boss.stunTimer = 4.5f
                    state.internal.sniperHitsOnPerch = 0
                }
            }
            return
        }

        // Clean phase transition breath before resuming attacks
        if (state.internal.sniperTransitionTimer > 0f) {
            state.internal.sniperTransitionTimer = max(0f, state.internal.sniperTransitionTimer - dt)
            return
        }

        // Parabolic leap animation between platforms
        if (state.internal.sniperLeapTimer > 0f) {
            state.internal.sniperLeapTimer = max(0f, state.internal.sniperLeapTimer - dt)
            val p = 1f - (state.internal.sniperLeapTimer / 0.42f).coerceIn(0f, 1f)
            boss.x = state.internal.sniperLeapStartX + (state.internal.sniperLeapEndX - state.internal.sniperLeapStartX) * p
            val linY = state.internal.sniperLeapStartY + (state.internal.sniperLeapEndY - state.internal.sniperLeapStartY) * p
            boss.y = linY - sin(p * PI.toFloat()) * 115f
            return
        }

        // Stunned / Exhausted window
        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            if (boss.stunTimer <= 0f) {
                if (boss.phase == 2) {
                    // Rebuild shattered platform and leap back up!
                    state.platforms.forEach { it.respawnTimer = 0f }
                    state.internal.sniperPlatformHp = 2
                    val nextIdx = (state.internal.sniperPerchIndex + 1) % state.platforms.size
                    startSeleneLeapTo(nextIdx)
                } else if (boss.phase == 3 && state.internal.sniperExhausted) {
                    state.internal.sniperExhausted = false
                    state.internal.sniperChaseReflects = 0
                }
            }
            return
        }

        boss.facingDir = if (player.x >= boss.x) 1 else -1
        val targetAim = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble()).toFloat()
        if (boss.action == BossAction.PATROL) {
            state.internal.sniperAimAngle = targetAim
        }

        when (boss.phase) {
            1 -> updateSelenePhase1(dt, targetAim)
            2 -> updateSelenePhase2(dt, targetAim)
            3 -> updateSelenePhase3(dt, targetAim)
            else -> updateSelenePhase4(dt, targetAim)
        }
    }

    private fun updateSelenePhase1(dt: Float, targetAim: Float) {
        val boss = state.boss
        // Hidden post-barrier timer: once her barrier shatters, Selene flees after a short hidden window!
        if (state.internal.sniperExposedTimer > 0f) {
            state.internal.sniperExposedTimer -= dt
            if (state.internal.sniperExposedTimer <= 0f) {
                spawnHitParticles(boss.x, boss.y, COLOR_LOUISE_PINK, 20)
                emitSound(GameSoundEvent.BOSS_VANISH)
                enterSelenePhase1(state.internal.sniperPerchIndex + 1, animateTeleport = true)
                return
            }
        }
        // Timed Parkour window management
        if (state.internal.sniperParkourTimer > 0f) {
            state.internal.sniperParkourTimer -= dt
            if (state.internal.sniperParkourTimer <= 0f) {
                // Parkour window expired -> vanish, drop player, move to opposite balcony!
                spawnHitParticles(boss.x, boss.y, COLOR_LOUISE_PINK, 18)
                emitSound(GameSoundEvent.BOSS_VANISH)
                enterSelenePhase1(state.internal.sniperPerchIndex + 1, animateTeleport = true)
                return
            }
        } else {
            state.internal.sniperPhaseTimer -= dt
            if (state.internal.sniperPhaseTimer <= 0f) {
                spawnPhase1ParkourPlatforms()
            }
        }

        when (boss.action) {
            BossAction.PATROL -> {
                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val move = state.internal.hollowAttackIndex % 3
                    state.internal.hollowAttackIndex += 1
                    state.internal.sniperAimAngle = targetAim
                    boss.action = when (move) {
                        0 -> BossAction.TELEGRAPH_CHARGE
                        1 -> BossAction.TELEGRAPH_VOLLEY
                        else -> BossAction.TELEGRAPH_DIVE
                    }
                    boss.actionTimer = 0.65f
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            BossAction.TELEGRAPH_CHARGE -> {
                if (boss.actionTimer > 0.25f) state.internal.sniperAimAngle = targetAim
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val a = state.internal.sniperAimAngle.toDouble()
                    for (off in floatArrayOf(-0.08f, 0f, 0.08f)) {
                        val oa = a + off
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + (cos(oa) * 40.0).toFloat(),
                                y = boss.y + (sin(oa) * 40.0).toFloat(),
                                vx = (cos(oa) * 650.0).toFloat(),
                                vy = (sin(oa) * 650.0).toFloat(),
                                radius = 15f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.LASER_FIRE)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 1.20f
                }
            }
            BossAction.TELEGRAPH_VOLLEY -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val aim = state.internal.sniperAimAngle.toDouble()
                    for (i in 0 until 5) {
                        val a = aim + (i - 2) * 0.20
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + (cos(a) * 36.0).toFloat(),
                                y = boss.y + (sin(a) * 36.0).toFloat(),
                                vx = (cos(a) * 510.0).toFloat(),
                                vy = (sin(a) * 510.0).toFloat(),
                                radius = 14f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 1.25f
                }
            }
            BossAction.TELEGRAPH_DIVE -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val aim = state.internal.sniperAimAngle.toDouble()
                    for (k in 0..1) {
                        val sp = 560.0 + k * 140.0
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + (cos(aim) * 38.0).toFloat(),
                                y = boss.y + (sin(aim) * 38.0).toFloat(),
                                vx = (cos(aim) * sp).toFloat(),
                                vy = (sin(aim) * sp).toFloat(),
                                radius = 15f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 1.10f
                }
            }
            else -> boss.action = BossAction.PATROL
        }
    }

    private fun updateSelenePhase2(dt: Float, targetAim: Float) {
        val boss = state.boss
        val perch = state.platforms.getOrNull(state.internal.sniperPerchIndex)
        if (perch != null && !perch.isBroken) {
            boss.x = perch.x
            boss.y = perch.y - boss.radius
        }

        when (boss.action) {
            BossAction.PATROL -> {
                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val idx = state.internal.hollowAttackIndex
                    state.internal.hollowAttackIndex += 1
                    state.internal.sniperAimAngle = targetAim
                    when (idx % 3) {
                        0 -> {
                            // Explosive Lunar Bombs!
                            boss.action = BossAction.TELEGRAPH_DIVE
                            boss.actionTimer = 0.58f
                        }
                        1 -> {
                            // Fast Crystal Fan + hop to another high platform
                            boss.action = BossAction.TELEGRAPH_VOLLEY
                            boss.actionTimer = 0.56f
                        }
                        else -> {
                            // GOLDEN REFLECTABLE ORB (reflect to damage her platform!)
                            boss.action = BossAction.TELEGRAPH_CHARGE
                            boss.actionTimer = 0.72f
                        }
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            BossAction.TELEGRAPH_DIVE -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val dx = state.player.x - boss.x
                    val pattern = state.internal.sniperBombPatternIndex % 3
                    state.internal.sniperBombPatternIndex += 1
                    when (pattern) {
                        0 -> {
                            // Pattern A: High Mortar Arcs spanning wide across the arena
                            val spreads = floatArrayOf(-240f, 0f, 240f)
                            val vys = floatArrayOf(-340f, -210f, -340f)
                            for (i in 0..2) {
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x, y = boss.y + 8f,
                                        vx = (dx * 0.55f + spreads[i]).coerceIn(-420f, 420f),
                                        vy = vys[i], radius = 20f, fromPlayer = false, damage = 1,
                                        kind = ProjectileKind.LUNAR_BOMB
                                    )
                                )
                            }
                        }
                        1 -> {
                            // Pattern B: Fast Low Carpet Sweep across the player's side
                            val dirSign = if (dx >= 0f) 1f else -1f
                            for (i in 0..2) {
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x, y = boss.y + 12f,
                                        vx = (dirSign * (130f + i * 145f)).coerceIn(-440f, 440f),
                                        vy = -50f - i * 35f, radius = 19f, fromPlayer = false, damage = 1,
                                        kind = ProjectileKind.LUNAR_BOMB
                                    )
                                )
                            }
                        }
                        else -> {
                            // Pattern C: Targeted Converging Cluster + Center Trap
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x, y = boss.y + 10f,
                                    vx = (dx * 0.92f).coerceIn(-400f, 400f),
                                    vy = -120f, radius = 22f, fromPlayer = false, damage = 1,
                                    kind = ProjectileKind.LUNAR_BOMB
                                )
                            )
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x, y = boss.y + 10f,
                                    vx = (dx * 0.92f + state.player.vx * 0.5f).coerceIn(-420f, 420f),
                                    vy = -260f, radius = 18f, fromPlayer = false, damage = 1,
                                    kind = ProjectileKind.LUNAR_BOMB
                                )
                            )
                        }
                    }
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 1.05f
                    val nextIdx = (state.internal.sniperPerchIndex + 1) % state.platforms.size
                    startSeleneLeapTo(nextIdx)
                }
            }
            BossAction.TELEGRAPH_VOLLEY -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val aim = state.internal.sniperAimAngle.toDouble()
                    for (i in 0 until 5) {
                        val a = aim + (i - 2) * 0.20
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + (cos(a) * 36.0).toFloat(),
                                y = boss.y + (sin(a) * 36.0).toFloat(),
                                vx = (cos(a) * 560.0).toFloat(),
                                vy = (sin(a) * 560.0).toFloat(),
                                radius = 14f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 1.00f
                }
            }
            BossAction.TELEGRAPH_CHARGE -> {
                if (boss.actionTimer > 0.25f) state.internal.sniperAimAngle = targetAim
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val a = state.internal.sniperAimAngle.toDouble()
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + (cos(a) * 44.0).toFloat(),
                            y = boss.y + (sin(a) * 44.0).toFloat(),
                            vx = (cos(a) * 520.0).toFloat(),
                            vy = (sin(a) * 520.0).toFloat(),
                            radius = 22f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.REFLECTABLE_ORB
                        )
                    )
                    emitSound(GameSoundEvent.LASER_FIRE)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 1.25f
                }
            }
            else -> boss.action = BossAction.PATROL
        }
    }

    private fun updateSelenePhase3(dt: Float, targetAim: Float) {
        val boss = state.boss
        val player = state.player

        // Keep extending tower platforms upward infinitely during the chase!
        val topPlatform = state.platforms.lastOrNull()
        if (topPlatform != null && boss.y - topPlatform.y < 900f) {
            val xs = floatArrayOf(240f, 540f, 780f, 480f, 220f, 520f, 760f)
            val nextY = topPlatform.y - 175f
            val nextX = xs[state.platforms.size % xs.size]
            state.platforms.add(MovingPlatform(x = nextX, y = nextY, width = 220f, vx = 0f, minX = nextX, maxX = nextX))
        }

        // Ascend to next higher platform whenever player gets close OR periodically
        val distToPlayer = hypot(player.x - boss.x, player.y - boss.y)
        if (!state.internal.sniperExhausted && distToPlayer < 260f && state.internal.sniperPerchIndex + 1 < state.platforms.size) {
            startSeleneLeapTo(state.internal.sniperPerchIndex + 1)
            return
        }

        when (boss.action) {
            BossAction.PATROL -> {
                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val idx = state.internal.hollowAttackIndex
                    state.internal.hollowAttackIndex += 1
                    state.internal.sniperAimAngle = targetAim
                    when (idx % 3) {
                        0 -> {
                            // Toss a mini-bomb + hop up 1 platform
                            boss.action = BossAction.TELEGRAPH_DIVE
                            boss.actionTimer = 0.50f
                        }
                        1 -> {
                            // Crystal volley downward
                            boss.action = BossAction.TELEGRAPH_VOLLEY
                            boss.actionTimer = 0.48f
                        }
                        else -> {
                            // GOLDEN REFLECTABLE ORB (5 hits -> exhausted!)
                            boss.action = BossAction.TELEGRAPH_CHARGE
                            boss.actionTimer = 0.62f
                        }
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            BossAction.TELEGRAPH_DIVE -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val dx = (player.x - boss.x).coerceIn(-260f, 260f)
                    state.projectiles.add(
                        Projectile(
                            x = boss.x,
                            y = boss.y + 12f,
                            vx = dx * 0.6f,
                            vy = -90f,
                            radius = 18f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.LUNAR_BOMB
                        )
                    )
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 1.05f
                    if (state.internal.sniperPerchIndex + 1 < state.platforms.size) {
                        startSeleneLeapTo(state.internal.sniperPerchIndex + 1)
                    }
                }
            }
            BossAction.TELEGRAPH_VOLLEY -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val aim = state.internal.sniperAimAngle.toDouble()
                    for (i in -1..1) {
                        val a = aim + i * 0.22
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + (cos(a) * 34.0).toFloat(),
                                y = boss.y + (sin(a) * 34.0).toFloat(),
                                vx = (cos(a) * 500.0).toFloat(),
                                vy = (sin(a) * 500.0).toFloat(),
                                radius = 14f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 0.95f
                }
            }
            BossAction.TELEGRAPH_CHARGE -> {
                if (boss.actionTimer > 0.22f) state.internal.sniperAimAngle = targetAim
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val a = state.internal.sniperAimAngle.toDouble()
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + (cos(a) * 40.0).toFloat(),
                            y = boss.y + (sin(a) * 40.0).toFloat(),
                            vx = (cos(a) * 490.0).toFloat(),
                            vy = (sin(a) * 490.0).toFloat(),
                            radius = 22f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.REFLECTABLE_ORB
                        )
                    )
                    emitSound(GameSoundEvent.LASER_FIRE)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 1.05f
                }
            }
            else -> boss.action = BossAction.PATROL
        }
    }

    private fun updateSelenePhase4(dt: Float, targetAim: Float) {
        val boss = state.boss
        val player = state.player
        val minX = boss.radius + ARENA_PADDING
        val maxX = state.worldWidth - boss.radius - ARENA_PADDING
        val floorY = state.groundY - boss.radius

        if (state.internal.sniperDashCooldown > 0f) {
            state.internal.sniperDashCooldown = max(0f, state.internal.sniperDashCooldown - dt)
        }

        val dx = player.x - boss.x
        when (boss.action) {
            BossAction.PATROL -> {
                boss.y = floorY
                // Balanced agile spacing
                val desiredDist = 250f
                val dist = abs(dx)
                if (dist > desiredDist + 55f) {
                    boss.x = (boss.x + sign(dx) * 260f * dt).coerceIn(minX, maxX)
                } else if (dist < 130f && state.internal.sniperGuardOpenTimer <= 0f) {
                    val awayDir = if (dx >= 0f) -1f else 1f
                    boss.x = (boss.x + awayDir * 190f * dt).coerceIn(minX, maxX)
                }

                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val move = state.internal.hollowAttackIndex % 4
                    state.internal.hollowAttackIndex += 1
                    state.internal.sniperAimAngle = targetAim
                    when (move) {
                        0 -> {
                            // Move 1: 3-Dagger Aimed Fan
                            boss.action = BossAction.TELEGRAPH_VOLLEY
                            boss.actionTimer = 0.44f
                        }
                        1 -> {
                            // Move 2: Dagger Lunge + Ground Crescent Slash Wave
                            boss.facingDir = if (dx >= 0f) 1 else -1
                            boss.action = BossAction.TELEGRAPH_CHARGE
                            boss.actionTimer = 0.50f
                        }
                        2 -> {
                            // Move 3: Acrobatic Backflip + 4-Dagger Downward Fan
                            boss.action = BossAction.TELEGRAPH_DIVE
                            boss.actionTimer = 0.42f
                        }
                        else -> {
                            // Move 4: Shadow Blink behind player -> fair telegraph -> 3-dagger throw!
                            boss.action = BossAction.TELEGRAPH_PILLARS
                            boss.actionTimer = 0.40f
                        }
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            BossAction.TELEGRAPH_VOLLEY -> {
                boss.y = floorY
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val aim = state.internal.sniperAimAngle.toDouble()
                    for (i in -1..1) {
                        val a = aim + i * 0.18
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + (cos(a) * 34.0).toFloat(),
                                y = boss.y + (sin(a) * 34.0).toFloat(),
                                vx = (cos(a) * 610.0).toFloat(),
                                vy = (sin(a) * 610.0).toFloat(),
                                radius = 14f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.ATTACK)
                    state.internal.sniperGuardOpenTimer = 0.78f
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 0.92f
                }
            }
            BossAction.TELEGRAPH_CHARGE -> {
                boss.y = floorY
                boss.facingDir = if (player.x >= boss.x) 1 else -1
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    // Clean jumpable ground Crescent Slash Wave!
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + boss.facingDir * 44f,
                            y = state.groundY - 34f,
                            vx = boss.facingDir * 680f,
                            vy = 0f,
                            radius = 28f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.SHOCKWAVE
                        )
                    )
                    boss.action = BossAction.CHARGING
                    boss.actionTimer = 0.34f
                    boss.attackCooldown = 0.98f
                }
            }
            BossAction.CHARGING -> {
                boss.y = floorY
                boss.x = (boss.x + boss.facingDir * 820f * dt).coerceIn(minX, maxX)
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    state.internal.sniperGuardOpenTimer = 0.85f
                    boss.action = BossAction.PATROL
                }
            }
            BossAction.TELEGRAPH_DIVE -> {
                boss.y = floorY
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    val awayDir = if (dx >= 0f) -1 else 1
                    val nearWall = (awayDir < 0 && boss.x < 240f) || (awayDir > 0 && boss.x > state.worldWidth - 240f)
                    val targetDir = if (nearWall) -awayDir else awayDir
                    state.internal.sniperLeapStartX = boss.x
                    state.internal.sniperLeapEndX = (boss.x + targetDir * 270f).coerceIn(minX + 40f, maxX - 40f)
                    state.internal.sniperLeapStartY = floorY
                    state.internal.sniperLeapEndY = floorY
                    state.internal.sniperHitsOnPerch = 0
                    boss.action = BossAction.DIVING
                    boss.actionTimer = 0.66f
                    emitSound(GameSoundEvent.JUMP)
                }
            }
            BossAction.DIVING -> {
                boss.actionTimer -= dt
                val p = (1f - (boss.actionTimer / 0.66f)).coerceIn(0f, 1f)
                boss.x = state.internal.sniperLeapStartX + (state.internal.sniperLeapEndX - state.internal.sniperLeapStartX) * p
                boss.y = floorY - sin(p * PI.toFloat()) * 305f
                if (p >= 0.46f && state.internal.sniperHitsOnPerch == 0) {
                    state.internal.sniperHitsOnPerch = 1
                    val aim = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                    for (i in 0 until 4) {
                        val a = aim + (i - 1.5) * 0.20
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + (cos(a) * 32.0).toFloat(),
                                y = boss.y + (sin(a) * 32.0).toFloat(),
                                vx = (cos(a) * 560.0).toFloat(),
                                vy = (sin(a) * 560.0).toFloat(),
                                radius = 14f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.ATTACK)
                }
                if (boss.actionTimer <= 0f) {
                    boss.y = floorY
                    state.internal.sniperGuardOpenTimer = 0.80f
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = 0.94f
                }
            }
            BossAction.TELEGRAPH_PILLARS -> {
                // Fair Shadow Blink: teleport to safe 290px distance, THEN give a clean telegraph before throwing!
                boss.y = floorY
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    state.internal.sniperTeleportFromX = boss.x
                    state.internal.sniperTeleportFromY = boss.y
                    state.internal.sniperTeleportTimer = 0.42f
                    val behindX = (player.x - player.facingDir * 290f).coerceIn(minX + 30f, maxX - 30f)
                    boss.x = behindX
                    boss.facingDir = if (player.x >= boss.x) 1 else -1
                    state.internal.sniperAimAngle = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble()).toFloat()
                    emitSound(GameSoundEvent.BOSS_VANISH)
                    spawnHitParticles(boss.x, boss.y, COLOR_LOUISE_PINK, 16)
                    // Transition into readable dagger telegraph instead of instant firing!
                    boss.action = BossAction.TELEGRAPH_VOLLEY
                    boss.actionTimer = 0.38f
                }
            }
            else -> {
                boss.y = floorY
                boss.action = BossAction.PATROL
            }
        }
    }

    private fun applyDamageToBoss(
        damage: Int,
        hitX: Float,
        hitY: Float,
        armorMultiplier: Int = 1
    ) {
        val boss = state.boss
        boss.hitFlashTimer = BOSS_HIT_FLASH_DURATION

        // Armor absorbs incoming damage first; breaking it stuns the boss!
        if (boss.armor > 0) {
            val armorDamage = damage * armorMultiplier
            boss.armor = max(0, boss.armor - armorDamage)
            spawnHitParticles(hitX, hitY, color = if (level.enableNevan || level.enableNevanDmc3) 0xFFE040FB.toInt() else COLOR_ARMOR_SPARK, count = if (level.enableNevanDmc3) 12 else 10)
            if (level.enableNevanDmc3) {
                val internal = state.internal
                internal.hitstopTimer = 0.036f
                internal.screenShakeTimer = 0.11f
                internal.screenShakeIntensity = 8f
                internal.nkgHitsToStagger = (internal.nkgHitsToStagger + 1).coerceAtMost(21) // DMC Style Rank climbs!
            }
            if (boss.armor == 0) {
                if (level.enableNevanDmc3) {
                    // Bat Cloak shattered -> Nevan falls exposed to the opera stage for 3.5s!
                    val internal = state.internal
                    boss.stunTimer = 3.5f
                    internal.nkgState = 12
                    internal.nkgStateTimer = 3.5f
                    internal.hitstopTimer = 0.068f
                    internal.screenShakeTimer = 0.28f
                    internal.screenShakeIntensity = 18f
                    state.lasers.clear()
                    boss.y = state.groundY - boss.radius
                    nevanShout("AAAH!! MY BATS!!", 1.9f)
                } else if (level.enableNevan) {
                    // Bat Cloak shattered -> Nevan drops exposed for 3.6s (full damage window)!
                    boss.stunTimer = 3.6f
                    state.internal.nevanExposedTimer = 3.6f
                    state.internal.nevanDischargeTimer = 0f
                    state.internal.nevanSpinTimer = 0f
                    boss.y = state.groundY - boss.radius
                    nevanShout("AAAH!! MY BATS!!", 1.8f)
                } else {
                    boss.stunTimer = ARMOR_BREAK_STUN_DURATION
                }
                boss.action = BossAction.PATROL
                emitSound(GameSoundEvent.ARMOR_BREAK)
                spawnHitParticles(boss.x, boss.y, color = if (level.enableNevan || level.enableNevanDmc3) 0xFFE040FB.toInt() else COLOR_SHIELD_BLOCK_SPARK, count = if (level.enableNevanDmc3) 26 else 24)
            } else {
                emitSound(GameSoundEvent.SHIELD_BLOCK)
            }
            return
        }

        // Level 45 N. Tropy (Crash 3): Tuning Fork Shield blocks all damage until he is EXHAUSTED!
        if (level.enableNTropy && state.internal.nkgState != 12) {
            emitSound(GameSoundEvent.SHIELD_BLOCK)
            spawnHitParticles(hitX, hitY, color = 0xFF00E5FF.toInt(), count = 14)
            return
        }

        // Level 27 Selene Phase 3: cannot be damaged by melee until exhausted (5 reflected orbs)!
        if (level.enableGlassCannon && boss.phase == 3 && !state.internal.sniperExhausted) {
            emitSound(GameSoundEvent.BOSS_VANISH)
            spawnHitParticles(hitX, hitY, color = COLOR_LOUISE_PINK, count = 12)
            if (state.internal.sniperPerchIndex + 1 < state.platforms.size) {
                startSeleneLeapTo(state.internal.sniperPerchIndex + 1)
            }
            return
        }

        // Level 27/29 Selene Phase 4: fair 2-hit Guard Break (no cheap instant counter-dagger!)
        // 1st hit on Guard is parried with short step-back; 2nd hit shatters her guard for 1.35s!
        if (level.enableGlassCannon && boss.phase == 4 && !boss.isStunned && state.internal.sniperGuardOpenTimer <= 0f) {
            state.internal.sniperParryCounter += 1
            if (state.internal.sniperParryCounter < 2) {
                emitSound(GameSoundEvent.SHIELD_BLOCK)
                spawnHitParticles(hitX, hitY, color = COLOR_SHIELD_BLOCK_SPARK, count = 16)
                val awayDir = if (state.player.x >= boss.x) -1 else 1
                boss.x = (boss.x + awayDir * 90f).coerceIn(boss.radius + ARENA_PADDING, state.worldWidth - boss.radius - ARENA_PADDING)
                return
            } else {
                state.internal.sniperParryCounter = 0
                state.internal.sniperGuardOpenTimer = 1.35f
                boss.stunTimer = 0.55f
                boss.action = BossAction.PATROL
                emitSound(GameSoundEvent.ARMOR_BREAK)
                spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 22)
            }
        }

        val isStaggerType = level.enableStaggerBoss || level.enableEclipseBoss
        val isForgeVulnerable = level.enableForgeMaster && (boss.isStunned || state.internal.forgeHammerStuckTimer > 0f || state.internal.forgeOverheatTimer > 0f)
        val isSigridAny = level.enableSigrid || level.enableSigridMuse || level.enableAuroraValkyrie
        val isSigridVulnerable = isSigridAny && (boss.isStunned || state.internal.sigridTiredTimer > 0f)
        val effectiveDamage = when {
            level.enableForgeMaster && state.internal.forgeArmorActive -> max(2, (damage * 7) / 20) // 35% chip while Magma Armor is active -> slash Cyan Valves!
            isSigridAny && state.internal.sigridFestivalShield -> max(2, (damage * 7) / 20) // 35% chip while DJ Speakers / Muse Amps are blasting!
            isForgeVulnerable || isSigridVulnerable -> (damage * 3) / 2 // 1.5x crit when stunned, stuck, overheated, or out of breath!
            level.enableTechLeadLollo && boss.phase >= 3 -> max(1, damage / 2)
            isStaggerType && boss.isStunned -> (damage * 11) / 5 // 2.2x crit while stunned!
            level.enableStaggerBoss -> max(1, (damage * 3) / 4) // -25% heavy plate reduction
            level.enableEclipseBoss -> max(1, (damage * 13) / 20) // -35% eclipse veil reduction
            else -> damage
        }
        boss.hp = max(0, boss.hp - effectiveDamage)
        if (level.enablePlayerSpecial && state.player.specialCharge < 1f) {
            state.player.specialCharge = min(1f, state.player.specialCharge + 0.06f)
        }
        if (level.enableStaggerBoss && !boss.isStunned && boss.hp > 0) {
            val isBackstab = (state.player.x - boss.x) * boss.facingDir < 0f
            boss.staggerCounter += if (isBackstab) 2 else 1
            boss.staggerDecayTimer = 2.4f
            if (boss.staggerCounter >= STAGGER_HITS_THRESHOLD) {
                boss.staggerCounter = 0
                boss.staggerDecayTimer = 0f
                boss.stunTimer = STAGGER_STUN_DURATION
                boss.action = BossAction.PATROL
                emitSound(GameSoundEvent.ARMOR_BREAK)
                spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 24)
            }
        } else if (level.enableEclipseBoss && !boss.isStunned && boss.hp > 0) {
            // Sustained rapid-fire or Nova-Burst bolts (+2 stagger each) shatter the Eclipse!
            boss.staggerCounter += if (damage >= 15) 2 else 1
            boss.staggerDecayTimer = 1.85f
            if (boss.staggerCounter >= ECLIPSE_STAGGER_THRESHOLD) {
                boss.staggerCounter = 0
                boss.staggerDecayTimer = 0f
                boss.stunTimer = ECLIPSE_STUN_DURATION
                boss.action = BossAction.PATROL
                emitSound(GameSoundEvent.ARMOR_BREAK)
                spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 26)
            }
        }
        val sparkColor = when {
            (level.enableForgeMaster && state.internal.forgeArmorActive) ||
                (isSigridAny && state.internal.sigridFestivalShield) -> 0xFF00E5FF.toInt()
            isForgeVulnerable || isSigridVulnerable || (isStaggerType && boss.isStunned) -> COLOR_VICTORY_SPARK
            else -> COLOR_BOSS_HIT_SPARK
        }
        spawnHitParticles(hitX, hitY, color = sparkColor, count = if (isForgeVulnerable || isSigridVulnerable || (isStaggerType && boss.isStunned)) 14 else 8)

        if (boss.hp <= 0) {
            state.status = GameStatus.VICTORY
            state.endStateCooldown = END_STATE_COOLDOWN
            state.projectiles.clear()
            state.pickups.clear()
            state.lasers.clear()
            state.barriers.clear()
            emitSound(GameSoundEvent.VICTORY)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 24)
            return
        }

        val isShieldedHit = (level.enableForgeMaster && state.internal.forgeArmorActive) ||
            (isSigridAny && state.internal.sigridFestivalShield)
        emitSound(if (isShieldedHit) GameSoundEvent.SHIELD_BLOCK else GameSoundEvent.BOSS_HIT)

        // Multi-phase transitions
        if (level.enableGlassCannon) {
            // Strong hit feedback & interrupt Selene's attack in Phases 1-3 (in Phase 4 she counter-escapes after 2 hits!)
            boss.hitFlashTimer = 0.24f
            state.internal.sniperHurtTimer = 0.36f
            spawnHitParticles(hitX, hitY, color = COLOR_LOUISE_PINK, count = 16)
            if (boss.phase != 4) {
                boss.action = BossAction.PATROL
                boss.attackCooldown = max(boss.attackCooldown, 1.0f)
            }
            when {
                boss.phase == 1 && boss.hpRatio <= 0.75f -> {
                    enterSelenePhase2()
                    return
                }
                boss.phase == 2 && boss.hpRatio <= 0.50f -> {
                    enterSelenePhase3()
                    return
                }
                boss.phase == 3 && boss.hpRatio <= 0.25f -> {
                    enterSelenePhase4()
                    return
                }
            }
            // Phase-specific flee / recovery after punish hits (Phase 1 uses hidden post-barrier timer!)
            state.internal.sniperHitsOnPerch += 1
            when (boss.phase) {
                2 -> if (boss.isStunned && state.internal.sniperHitsOnPerch >= 4) {
                    boss.stunTimer = 0f
                    state.platforms.forEach { it.respawnTimer = 0f }
                    state.internal.sniperPlatformHp = 2
                    val nextIdx = (state.internal.sniperPerchIndex + 1) % state.platforms.size
                    startSeleneLeapTo(nextIdx)
                }
                3 -> if (state.internal.sniperExhausted && state.internal.sniperHitsOnPerch >= 4) {
                    boss.stunTimer = 0f
                    state.internal.sniperExhausted = false
                    state.internal.sniperChaseReflects = 0
                    if (state.internal.sniperPerchIndex + 1 < state.platforms.size) {
                        startSeleneLeapTo(state.internal.sniperPerchIndex + 1)
                    }
                }
                4 -> if (state.internal.sniperHitsOnPerch >= 3) {
                    // Anti-stunlock! Counter-backflip away & raise guard after 3 punish hits!
                    state.internal.sniperHitsOnPerch = 0
                    state.internal.sniperGuardOpenTimer = 0f
                    boss.stunTimer = 0f
                    boss.action = BossAction.TELEGRAPH_DIVE
                    boss.actionTimer = 0.16f
                }
            }
        } else if (level.enableForgeMaster) {
            boss.hitFlashTimer = 0.22f
            state.internal.forgeHurtTimer = 0.28f
            spawnHitParticles(hitX, hitY, color = if (isForgeVulnerable) COLOR_VICTORY_SPARK else 0xFFFF6D00.toInt(), count = 14)
            when {
                boss.phase == 1 && boss.hpRatio <= 0.75f -> {
                    enterForgePhase2()
                    return
                }
                boss.phase == 2 && boss.hpRatio <= 0.50f -> {
                    enterForgePhase3()
                    return
                }
                boss.phase == 3 && boss.hpRatio <= 0.25f -> {
                    enterForgePhase4()
                    return
                }
            }
            if (boss.isStunned) {
                state.internal.forgeHitsWhileStunned += 1
                if (boss.phase == 2 && state.internal.forgeHitsWhileStunned >= 5) {
                    // Recover magma armor and respawn valves after a huge 5-hit punish combo!
                    boss.stunTimer = 0f
                    state.internal.forgeHitsWhileStunned = 0
                    spawnForgePhase2Valves()
                }
            }
        } else if (level.enableSigrid) {
            boss.hitFlashTimer = 0.22f
            state.internal.sigridHurtTimer = 0.28f
            spawnHitParticles(hitX, hitY, color = if (isSigridVulnerable) COLOR_VICTORY_SPARK else 0xFFFFD54F.toInt(), count = 14)
            when {
                boss.phase == 1 && boss.hpRatio <= 0.75f -> {
                    enterSigridPhase2()
                    return
                }
                boss.phase == 2 && boss.hpRatio <= 0.50f -> {
                    enterSigridPhase3()
                    return
                }
                boss.phase == 3 && boss.hpRatio <= 0.25f -> {
                    enterSigridPhase4()
                    return
                }
            }
            if (boss.isStunned) {
                state.internal.sigridHitsWhileStunned += 1
                if (boss.phase == 2 && state.internal.sigridHitsWhileStunned >= 5) {
                    boss.stunTimer = 0f
                    state.internal.sigridHitsWhileStunned = 0
                    sigridShout("OK, I GO TO BED!", 1.4f)
                    spawnSigridFestivalSpeakers()
                    startSigridLeapTo(state.worldWidth * 0.50f, 650f)
                }
            }
        } else if (level.enableSigridMuse) {
            boss.hitFlashTimer = 0.22f
            state.internal.sigridHurtTimer = 0.28f
            spawnHitParticles(hitX, hitY, color = if (isSigridVulnerable) COLOR_VICTORY_SPARK else 0xFFE040FB.toInt(), count = 14)
            when {
                boss.phase == 1 && boss.hpRatio <= 0.72f -> {
                    enterSigridMusePhase2()
                    return
                }
                boss.phase == 2 && boss.hpRatio <= 0.44f -> {
                    enterSigridMusePhase3()
                    return
                }
                boss.phase == 3 && boss.hpRatio <= 0.16f -> {
                    enterSigridMusePhase4()
                    return
                }
            }
            if (boss.isStunned) {
                state.internal.sigridHitsWhileStunned += 1
                if (boss.phase == 2 && state.internal.sigridHitsWhileStunned >= 5) {
                    boss.stunTimer = 0f
                    state.internal.sigridHitsWhileStunned = 0
                    sigridShout("PLUG IT BACK IN!!", 1.5f)
                    spawnSigridMuseAmps()
                    startSigridLeapTo(state.worldWidth * 0.50f, 650f)
                }
            }
        } else if (level.enableAuroraValkyrie) {
            boss.hitFlashTimer = 0.22f
            state.internal.sigridHurtTimer = 0.26f
            spawnHitParticles(hitX, hitY, color = if (isSigridVulnerable) COLOR_VICTORY_SPARK else 0xFF69F0AE.toInt(), count = 16)
            when {
                boss.phase == 1 && boss.hpRatio <= 0.66f -> {
                    enterAuroraPhase2()
                    return
                }
                boss.phase == 2 && boss.hpRatio <= 0.33f -> {
                    enterAuroraPhase3()
                    return
                }
            }
            if (boss.isStunned) {
                state.internal.sigridHitsWhileStunned += 1
                if (boss.phase == 2 && state.internal.sigridHitsWhileStunned >= 5) {
                    boss.stunTimer = 0f
                    state.internal.sigridHitsWhileStunned = 0
                    sigridShout("I CRISTALLI RISORGONO!", 1.5f)
                    spawnAuroraCrystals()
                    startSigridLeapTo(state.worldWidth * 0.50f, 650f)
                }
            }
        } else if (level.enableNightmareKing) {
            // Hollow Knight Impact Weight: crisp Hitstop freeze-frame + directional Screen Shake!
            val internal = state.internal
            boss.hitFlashTimer = 0.16f
            internal.hitstopTimer = 0.052f
            internal.screenShakeTimer = 0.14f
            internal.screenShakeIntensity = 11f
            spawnHitParticles(hitX, hitY, color = 0xFFFF1744.toInt(), count = 18)
            spawnHitParticles(hitX, hitY, color = 0xFFFFFFFF.toInt(), count = 8)

            // Phase transitions at 66% and 33% HP (music intensifies!)
            if (boss.phase == 1 && boss.hpRatio <= 0.66f) {
                boss.phase = 2
                state.phaseFlashTimer = 0.55f
                internal.screenShakeTimer = 0.28f
                internal.screenShakeIntensity = 16f
                emitSound(GameSoundEvent.BOSS_CHARGE)
            } else if (boss.phase == 2 && boss.hpRatio <= 0.33f) {
                boss.phase = 3
                state.phaseFlashTimer = 0.65f
                internal.screenShakeTimer = 0.34f
                internal.screenShakeIntensity = 20f
                emitSound(GameSoundEvent.BOSS_CHARGE)
            }

            // Stagger every 10 hits (unless already staggered or in Pufferfish)!
            if (!boss.isStunned && internal.nkgState != 11) {
                internal.nkgHitsToStagger += 1
                if (internal.nkgHitsToStagger >= 10) {
                    internal.nkgHitsToStagger = 0
                    boss.stunTimer = 2.65f
                    internal.nkgState = 12
                    internal.nkgStateTimer = 2.65f
                    internal.nkgCloakOpen = 0f
                    state.lasers.clear()
                    boss.y = state.groundY - boss.radius
                    internal.screenShakeTimer = 0.24f
                    internal.screenShakeIntensity = 15f
                    emitSound(GameSoundEvent.ARMOR_BREAK)
                    spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 28)
                }
            }
        } else if (level.enableSamuraiDuel) {
            // Sekiro / Samurai Duel impact weight: crisp Hitstop + golden katana sparks + Posture Break!
            val internal = state.internal
            boss.hitFlashTimer = 0.15f
            internal.hitstopTimer = 0.050f
            internal.screenShakeTimer = 0.14f
            internal.screenShakeIntensity = 11f
            spawnHitParticles(hitX, hitY, color = 0xFFFFD54F.toInt(), count = 16)
            spawnHitParticles(hitX, hitY, color = 0xFFFF5252.toInt(), count = 8)

            if (boss.phase == 1 && boss.hpRatio <= 0.66f) {
                boss.phase = 2
                state.phaseFlashTimer = 0.55f
                internal.screenShakeTimer = 0.28f
                internal.screenShakeIntensity = 16f
                emitSound(GameSoundEvent.BOSS_CHARGE)
            } else if (boss.phase == 2 && boss.hpRatio <= 0.33f) {
                boss.phase = 3
                state.phaseFlashTimer = 0.65f
                internal.screenShakeTimer = 0.34f
                internal.screenShakeIntensity = 20f
                emitSound(GameSoundEvent.BOSS_CHARGE)
            }

            // Posture Break every 10 hits!
            if (!boss.isStunned) {
                internal.nkgHitsToStagger += 1
                if (internal.nkgHitsToStagger >= 10) {
                    internal.nkgHitsToStagger = 0
                    boss.stunTimer = 2.60f
                    internal.nkgState = 12
                    internal.nkgStateTimer = 2.60f
                    state.lasers.clear()
                    boss.y = state.groundY - boss.radius
                    internal.screenShakeTimer = 0.25f
                    internal.screenShakeIntensity = 16f
                    emitSound(GameSoundEvent.ARMOR_BREAK)
                    spawnHitParticles(boss.x, boss.y, color = 0xFFFFD54F.toInt(), count = 30)
                }
            }
        } else if (level.enableEventHorizon) {
            // Space Opera plasma impact: crisp micro-shake + amber-violet singularity sparks!
            val internal = state.internal
            boss.hitFlashTimer = 0.10f
            internal.screenShakeTimer = 0.07f
            internal.screenShakeIntensity = 5f
            spawnHitParticles(hitX, hitY, color = 0xFFFFAB40.toInt(), count = 8)
            spawnHitParticles(hitX, hitY, color = 0xFFE040FB.toInt(), count = 5)

            if (boss.phase == 1 && boss.hpRatio <= 0.66f) {
                boss.phase = 2
                state.phaseFlashTimer = 0.60f
                internal.screenShakeTimer = 0.30f
                internal.screenShakeIntensity = 16f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                spawnEventHorizonSatellites()
            } else if (boss.phase == 2 && boss.hpRatio <= 0.33f) {
                boss.phase = 3
                state.phaseFlashTimer = 0.70f
                internal.screenShakeTimer = 0.38f
                internal.screenShakeIntensity = 20f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                spawnEventHorizonSatellites()
            }
        } else if (level.enableNevanDmc3) {
            // Exposed Nevan DMC3 hit: heavy Rebellion hitstop + crimson/violet sparks + Style Rank!
            val internal = state.internal
            boss.hitFlashTimer = 0.16f
            internal.hitstopTimer = 0.052f
            internal.screenShakeTimer = 0.14f
            internal.screenShakeIntensity = 12f
            internal.nkgHitsToStagger = (internal.nkgHitsToStagger + 2).coerceAtMost(21)
            spawnHitParticles(hitX, hitY, color = 0xFFFF1744.toInt(), count = 14)
            spawnHitParticles(hitX, hitY, color = 0xFFE040FB.toInt(), count = 10)

            if (boss.phase == 1 && boss.hpRatio <= 0.66f) {
                boss.phase = 2
                state.phaseFlashTimer = 0.60f
                internal.screenShakeTimer = 0.28f
                internal.screenShakeIntensity = 16f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                nevanShout("GET READY, SUGAR!!", 1.8f)
            } else if (boss.phase == 2 && boss.hpRatio <= 0.33f) {
                boss.phase = 3
                state.phaseFlashTimer = 0.70f
                internal.screenShakeTimer = 0.34f
                internal.screenShakeIntensity = 20f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                nevanShout("LET'S ROCK, BABY!!", 1.9f)
            }
        } else if (level.enableNTropy) {
            val internal = state.internal
            boss.hitFlashTimer = 0.16f
            internal.hitstopTimer = 0.055f
            internal.screenShakeTimer = 0.16f
            internal.screenShakeIntensity = 13f
            spawnHitParticles(hitX, hitY, color = 0xFFFFD54F.toInt(), count = 18)
            spawnHitParticles(hitX, hitY, color = 0xFF00E5FF.toInt(), count = 10)
            internal.nkgHitsToStagger += 1

            // Phase transitions at 66% and 33% HP!
            if (boss.phase == 1 && boss.hpRatio <= 0.66f) {
                boss.phase = 2
                state.phaseFlashTimer = 0.60f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                nevanShout("BASTA!! ACCELERO IL TEMPO!!", 1.8f)
                // Warp Crash safely back to Left Platform & collapse bridge for Phase 2!
                state.platforms.clear()
                state.player.x = 175f
                state.player.y = state.groundY - state.player.radius - 40f
                state.player.vx = 0f
                state.player.vy = 0f
                boss.stunTimer = 0f
                internal.nkgState = 0
                internal.nkgStateTimer = 0.85f
                internal.nkgHitsToStagger = 0
            } else if (boss.phase == 2 && boss.hpRatio <= 0.33f) {
                boss.phase = 3
                state.phaseFlashTimer = 0.70f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                nevanShout("IMPOSSIBILE!! MASSIMA POTENZA!!", 1.9f)
                state.platforms.clear()
                state.player.x = 175f
                state.player.y = state.groundY - state.player.radius - 40f
                state.player.vx = 0f
                state.player.vy = 0f
                boss.stunTimer = 0f
                internal.nkgState = 0
                internal.nkgStateTimer = 0.85f
                internal.nkgHitsToStagger = 0
            }
        } else if (level.enableNevan) {
            boss.hitFlashTimer = 0.22f
            state.internal.nevanHurtTimer = 0.28f
            spawnHitParticles(hitX, hitY, color = 0xFFE040FB.toInt(), count = 14)
            when {
                boss.phase == 1 && boss.hpRatio <= 0.65f -> {
                    enterNevanPhase2()
                    return
                }
                boss.phase == 2 && boss.hpRatio <= 0.35f -> {
                    enterNevanPhase3()
                    return
                }
            }
        } else if (level.multiPhase) {
            val isOmega = level.arenaTheme == ArenaTheme.OMEGA_FINALE
            if (boss.phase == 1 && boss.hpRatio <= 0.66f) {
                boss.phase = 2
                if (!level.enableTechLeadLollo && !level.enableGlassCannon && !level.enableGiantStatue) {
                    val newArmor = if (isOmega) 70 else 50
                    boss.armor = newArmor
                    boss.maxArmor = newArmor
                } else {
                    state.phaseFlashTimer = 0.45f
                }
                boss.stunTimer = 0f
                if (isOmega) {
                    state.phaseFlashTimer = 0.5f
                    state.lasers.clear()
                }
                emitSound(GameSoundEvent.BOSS_CHARGE)
                spawnHitParticles(boss.x, boss.y, color = COLOR_ARMOR_SPARK, count = 18)
            } else if (boss.phase == 2 && boss.hpRatio <= 0.33f) {
                boss.phase = 3
                if (!level.enableTechLeadLollo && !level.enableGlassCannon && !level.enableGiantStatue) {
                    val newArmor = if (isOmega) 60 else 40
                    boss.armor = newArmor
                    boss.maxArmor = newArmor
                } else {
                    state.phaseFlashTimer = 0.60f
                }
                boss.stunTimer = 0f
                if (isOmega) {
                    state.phaseFlashTimer = 0.6f
                    state.lasers.clear()
                    if (state.platforms.size < 3) {
                        state.platforms.add(
                            MovingPlatform(
                                x = state.worldWidth * 0.5f,
                                y = 700f,
                                width = 210f,
                                vx = 180f,
                                minX = 180f,
                                maxX = state.worldWidth - 180f
                            )
                        )
                    }
                }
                emitSound(GameSoundEvent.BOSS_CHARGE)
                spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 20)
            }
        }

        // Ivanone vanishes easily (every 2 melee hits, or every 5 rapid shooter bolts)!
        if (level.arenaTheme == ArenaTheme.STUDIO) {
            val threshold = if (level.mode == BattleMode.SHOOTER) {
                IVANONE_SHOOTER_HITS_BEFORE_VANISH
            } else {
                IVANONE_HITS_BEFORE_VANISH
            }
            boss.hitsSinceVanish += 1
            if (boss.hitsSinceVanish >= threshold) {
                triggerBossVanish()
            }
        }
    }

    private fun applyDamageToPlayer(damage: Int) {
        val player = state.player
        player.hp = max(0, player.hp - damage)
        player.invulnerableTimer = PLAYER_INVULNERABLE_DURATION
        spawnHitParticles(player.x, player.y, color = COLOR_PLAYER_HIT_SPARK, count = 12)

        if (player.hp <= 0) {
            state.status = GameStatus.DEFEAT
            state.endStateCooldown = END_STATE_COOLDOWN
            state.projectiles.clear()
            emitSound(GameSoundEvent.DEFEAT)
        } else {
            emitSound(GameSoundEvent.PLAYER_HIT)
        }
    }

    private fun spawnPlayerShot() {
        val player = state.player
        emitSound(GameSoundEvent.PLAYER_SHOT)
        state.projectiles.add(
            Projectile(
                x = player.x,
                y = player.y - player.radius - 8f,
                vx = 0f,
                vy = -PLAYER_PROJECTILE_SPEED,
                radius = 12f,
                fromPlayer = true,
                damage = PLAYER_SHOT_DAMAGE,
                kind = ProjectileKind.PLAYER_BOLT
            )
        )
    }

    private fun spawnBossAttack() {
        val boss = state.boss
        val player = state.player
        emitSound(GameSoundEvent.BOSS_ATTACK)
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()

        val angles = if (boss.isEnraged) {
            listOf(baseAngle - SPREAD_ANGLE_RAD, baseAngle, baseAngle + SPREAD_ANGLE_RAD)
        } else {
            listOf(baseAngle)
        }

        val speed = if (boss.isEnraged) {
            level.bossEnragedProjectileSpeed
        } else {
            level.bossProjectileSpeed
        }
        for (angle in angles) {
            state.projectiles.add(
                Projectile(
                    x = boss.x,
                    y = boss.y + boss.radius * 0.65f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 18f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.BOSS_ORB
                )
            )
        }
    }

    private fun spawnChanLanternAttack() {
        val boss = state.boss
        val player = state.player
        val speed = if (boss.isEnraged) {
            level.bossEnragedProjectileSpeed
        } else {
            level.bossProjectileSpeed
        }
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val angles = if (boss.isEnraged) {
            listOf(baseAngle - 0.22, baseAngle, baseAngle + 0.22)
        } else {
            listOf(baseAngle - 0.12, baseAngle + 0.08)
        }

        spawnHitParticles(boss.x, boss.y - 12f, COLOR_SHIELD_BLOCK_SPARK, 8)
        for (angle in angles) {
            state.projectiles.add(
                Projectile(
                    x = boss.x + boss.facingDir * (boss.radius * 0.4f),
                    y = boss.y - 10f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 20f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.LANTERN
                )
            )
        }
    }

    private fun spawnLolloComplaintAttack() {
        val boss = state.boss
        val player = state.player
        val speed = if (boss.isEnraged) {
            level.bossEnragedProjectileSpeed
        } else {
            level.bossProjectileSpeed
        }
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val angles = if (boss.isEnraged) {
            listOf(baseAngle - 0.20, baseAngle, baseAngle + 0.16)
        } else {
            listOf(baseAngle, baseAngle - 0.14)
        }

        spawnHitParticles(boss.x, boss.y - 30f, COLOR_VICTORY_SPARK, 8)
        for (angle in angles) {
            val text = LOLLO_COMPLAINTS[complaintIndex % LOLLO_COMPLAINTS.size]
            complaintIndex += 1
            state.projectiles.add(
                Projectile(
                    x = boss.x + boss.facingDir * (boss.radius * 0.45f),
                    y = boss.y - 24f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 24f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.COMPLAINT,
                    label = text
                )
            )
        }
    }

    private fun spawnIvanoneDroneAttack() {
        val boss = state.boss
        val speed = if (boss.isEnraged) {
            level.bossEnragedProjectileSpeed
        } else {
            level.bossProjectileSpeed
        }
        val dir = boss.facingDir.toFloat()
        val heights = if (boss.isEnraged) {
            listOf(state.groundY - 56f, state.groundY - 190f)
        } else {
            listOf(state.groundY - 90f)
        }
        spawnHitParticles(boss.x, boss.y - 30f, COLOR_PLAYER_HIT_SPARK, 8)
        for (yPos in heights) {
            state.projectiles.add(
                Projectile(
                    x = boss.x + dir * (boss.radius * 0.5f),
                    y = yPos,
                    vx = dir * speed,
                    vy = 0f,
                    radius = 24f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.DRONE
                )
            )
        }
    }

    private fun spawnIvanoneCameraAttack() {
        val boss = state.boss
        val player = state.player
        val speed = if (boss.isEnraged) {
            level.bossEnragedProjectileSpeed * 1.15f
        } else {
            level.bossProjectileSpeed * 1.15f
        }
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val angles = if (boss.isEnraged) {
            listOf(baseAngle - 0.16, baseAngle, baseAngle + 0.16)
        } else {
            listOf(baseAngle)
        }
        spawnHitParticles(boss.x + boss.facingDir * 30f, boss.y - 16f, COLOR_SHIELD_BLOCK_SPARK, 12)
        for (angle in angles) {
            state.projectiles.add(
                Projectile(
                    x = boss.x + boss.facingDir * (boss.radius * 0.55f),
                    y = boss.y - 12f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 24f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.CAMERA_FLASH
                )
            )
        }
    }

    private fun spawnLouiseSeductionAttack() {
        val boss = state.boss
        val player = state.player
        val speed = if (boss.isEnraged) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val angles = if (boss.isEnraged) {
            listOf(baseAngle - 0.22, baseAngle, baseAngle + 0.22)
        } else {
            listOf(baseAngle - 0.10, baseAngle + 0.10)
        }
        spawnHitParticles(boss.x, boss.y - 20f, COLOR_LOUISE_PINK, 10)
        for (angle in angles) {
            val line = LOUISE_LINES[complaintIndex % LOUISE_LINES.size]
            complaintIndex += 1
            state.projectiles.add(
                Projectile(
                    x = boss.x + boss.facingDir * (boss.radius * 0.4f),
                    y = boss.y - 18f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 22f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.HEART,
                    label = line
                )
            )
        }
    }

    private fun spawnLouiseTeaseHeart() {
        val boss = state.boss
        val player = state.player
        val angle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val speed = level.bossProjectileSpeed * 0.85f
        spawnHitParticles(boss.x, boss.y - 14f, COLOR_LOUISE_PINK, 8)
        state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y - 16f,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed).toFloat(),
                radius = 22f,
                fromPlayer = false,
                damage = 1,
                kind = ProjectileKind.HEART,
                label = "Non, merci~"
            )
        )
    }

    private fun spawnMarcoPorscheAttack() {
        val boss = state.boss
        val player = state.player
        val speed = if (boss.isEnraged) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val line = MARCO_DATING_LINES[complaintIndex % MARCO_DATING_LINES.size]
        complaintIndex += 1

        emitSound(GameSoundEvent.CAMERA_SHUTTER)
        spawnHitParticles(boss.x + boss.facingDir * 30f, boss.y - 26f, COLOR_SHIELD_BLOCK_SPARK, 12)

        // Camera flash shot from the white Porsche window
        val flashAngles = if (boss.isEnraged) listOf(baseAngle - 0.14, baseAngle + 0.14) else listOf(baseAngle)
        for (angle in flashAngles) {
            state.projectiles.add(
                Projectile(
                    x = boss.x + boss.facingDir * (boss.radius * 0.5f),
                    y = boss.y - 22f,
                    vx = (cos(angle) * speed * 1.1f).toFloat(),
                    vy = (sin(angle) * speed * 1.1f).toFloat(),
                    radius = 24f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.CAMERA_FLASH
                )
            )
        }

        // Dating / "sono pieno di milioni" flex bubble
        val flexAngle = baseAngle - 0.18
        state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y - 44f,
                vx = (cos(flexAngle) * speed * 0.88f).toFloat(),
                vy = (sin(flexAngle) * speed * 0.88f).toFloat(),
                radius = 24f,
                fromPlayer = false,
                damage = 1,
                kind = ProjectileKind.DATING_FLEX,
                label = line
            )
        )
    }

    private fun updatePickups(dt: Float) {
        if (!level.enableGiantStatue) {
            pickupSpawnTimer -= dt
            if (pickupSpawnTimer <= 0f && state.pickups.size < MAX_ACTIVE_PICKUPS) {
                spawnNextPickup()
                pickupSpawnTimer = PICKUP_SPAWN_INTERVAL
            }
        }

        val player = state.player
        val iterator = state.pickups.iterator()
        while (iterator.hasNext()) {
            val pickup = iterator.next()
            if (!level.enableGiantStatue) {
                pickup.life -= dt
                if (pickup.life <= 0f) {
                    iterator.remove()
                    continue
                }
            }
            if (circlesCollide(player.x, player.y, player.radius + 10f, pickup.x, pickup.y, pickup.radius)) {
                applyPickup(pickup)
                iterator.remove()
            }
        }
    }

    private fun spawnNextPickup() {
        val sequence = listOf(
            PickupKind.WEAPON_HAMMER,
            PickupKind.POWER_SURGE,
            PickupKind.WEAPON_KATANA,
            PickupKind.HEAL,
            PickupKind.WEAPON_SPEAR,
            PickupKind.SPEED_BOOST
        )
        val kind = sequence[pickupSequenceIndex % sequence.size]
        val xs = listOf(220f, 500f, 780f, 340f, 660f)
        val ys = listOf(state.groundY - 52f, state.groundY - 190f, state.groundY - 52f)
        val x = xs[pickupSequenceIndex % xs.size]
        val y = ys[pickupSequenceIndex % ys.size]
        pickupSequenceIndex += 1

        state.pickups.add(ArenaPickup(x = x, y = y, kind = kind))
    }

    private fun spawnNextStatueRelic() {
        state.pickups.clear()
        val spots = listOf(
            Pair(1900f, 1420f), // Far-Right Sanctuary Ledge
            Pair(320f, 980f),   // Upper-Left Altar
            Pair(300f, 1420f),  // Far-Left Sanctuary Ledge
            Pair(1880f, 980f),  // Upper-Right Altar
            Pair(1100f, 600f)   // Summit Crown
        )
        val spot = spots[state.internal.statueRelicIndex % spots.size]
        state.internal.statueRelicIndex += 1
        state.pickups.add(
            ArenaPickup(
                x = spot.first,
                y = spot.second,
                radius = 38f,
                kind = PickupKind.POWER_SURGE,
                life = 9999f
            )
        )
        spawnHitParticles(spot.first, spot.second, COLOR_VICTORY_SPARK, 14)
    }

    private fun updateGiantStatueBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        boss.x = 1100f
        boss.y = 920f
        boss.facingDir = if (player.x >= boss.x) 1 else -1

        when (boss.action) {
            BossAction.PATROL -> {
                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val idx = state.internal.statueAttackIndex
                    state.internal.statueAttackIndex += 1
                    val patternCount = if (boss.phase >= 2) 3 else 2
                    val pattern = idx % patternCount
                    when (pattern) {
                        0 -> {
                            // Aimed Stone Boulder Volley
                            boss.action = BossAction.TELEGRAPH_SHOCKWAVE
                            boss.actionTimer = when (boss.phase) {
                                1 -> 0.72f
                                2 -> 0.58f
                                else -> 0.46f
                            }
                        }
                        1 -> {
                            // Sweeping Eye Laser(s)
                            boss.action = BossAction.TELEGRAPH_CHARGE
                            boss.actionTimer = when (boss.phase) {
                                1 -> 0.65f
                                2 -> 0.52f
                                else -> 0.42f
                            }
                        }
                        else -> {
                            // Temple Rubble Rain (Phase 2+)
                            boss.action = BossAction.TELEGRAPH_DIVE
                            boss.actionTimer = if (boss.phase >= 3) 0.48f else 0.62f
                        }
                    }
                }
            }

            BossAction.TELEGRAPH_SHOCKWAVE -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    val speed = when (boss.phase) {
                        1 -> level.bossProjectileSpeed
                        2 -> level.bossEnragedProjectileSpeed
                        else -> level.bossEnragedProjectileSpeed * 1.12f
                    }
                    val baseAngle = atan2((player.y - (boss.y - 40f)).toDouble(), (player.x - boss.x).toDouble())
                    val offsets = when (boss.phase) {
                        1 -> listOf(-0.14, 0.14)
                        2 -> listOf(-0.22, 0.0, 0.22)
                        else -> listOf(-0.30, -0.10, 0.10, 0.30)
                    }
                    for (off in offsets) {
                        val a = baseAngle + off
                        state.projectiles.add(
                            Projectile(
                                x = boss.x,
                                y = boss.y - 40f,
                                vx = (cos(a) * speed).toFloat(),
                                vy = (sin(a) * speed).toFloat(),
                                radius = 24f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.HOT_STONE
                            )
                        )
                    }
                    spawnHitParticles(boss.x, boss.y - 40f, COLOR_VICTORY_SPARK, 12)
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = when (boss.phase) {
                        1 -> level.bossAttackInterval
                        2 -> level.bossEnragedAttackInterval
                        else -> 1.15f
                    }
                }
            }

            BossAction.TELEGRAPH_CHARGE -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    val telegraph = when (boss.phase) {
                        1 -> 0.95f
                        2 -> 0.85f
                        else -> 0.72f
                    }
                    state.lasers.add(
                        LaserBeam(
                            isHorizontal = true,
                            position = player.y.coerceIn(580f, 1660f),
                            thickness = 46f,
                            telegraphTimer = telegraph,
                            activeTimer = 0.54f
                        )
                    )
                    if (boss.phase >= 2) {
                        state.lasers.add(
                            LaserBeam(
                                isHorizontal = false,
                                position = player.x.coerceIn(160f, STATUE_WORLD_WIDTH - 160f),
                                thickness = 46f,
                                telegraphTimer = telegraph + 0.12f,
                                activeTimer = 0.54f
                            )
                        )
                    }
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = when (boss.phase) {
                        1 -> level.bossAttackInterval
                        2 -> level.bossEnragedAttackInterval
                        else -> 1.20f
                    }
                }
            }

            BossAction.TELEGRAPH_DIVE -> {
                boss.actionTimer -= dt
                if (boss.actionTimer <= 0f) {
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    val count = if (boss.phase >= 3) 6 else 4
                    val fallSpeed = if (boss.phase >= 3) 480f else 410f
                    for (i in 0 until count) {
                        val spread = (i - (count - 1) / 2f) * 210f
                        val rx = (player.x + spread).coerceIn(120f, STATUE_WORLD_WIDTH - 120f)
                        val ry = max(120f, player.y - 680f - (i % 2) * 90f)
                        state.projectiles.add(
                            Projectile(
                                x = rx,
                                y = ry,
                                vx = 0f,
                                vy = fallSpeed,
                                radius = 24f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.HOT_STONE
                            )
                        )
                    }
                    boss.action = BossAction.PATROL
                    boss.attackCooldown = if (boss.phase >= 3) 1.20f else level.bossEnragedAttackInterval
                }
            }

            else -> {
                boss.action = BossAction.PATROL
            }
        }
    }

    private fun applyPickup(pickup: ArenaPickup) {
        val player = state.player
        emitSound(GameSoundEvent.PICKUP)
        if (level.enableGiantStatue) {
            player.statueAmmo = STATUE_RELIC_AMMO
            spawnHitParticles(pickup.x, pickup.y, COLOR_VICTORY_SPARK, 22)
            return
        }
        spawnHitParticles(pickup.x, pickup.y, COLOR_PICKUP_SPARK, 12)
        when (pickup.kind) {
            PickupKind.WEAPON_HAMMER -> {
                player.weapon = WeaponType.HAMMER
                player.weaponTimer = WEAPON_DURATION
            }
            PickupKind.WEAPON_KATANA -> {
                player.weapon = WeaponType.KATANA
                player.weaponTimer = WEAPON_DURATION
            }
            PickupKind.WEAPON_SPEAR -> {
                player.weapon = WeaponType.SPEAR
                player.weaponTimer = WEAPON_DURATION
            }
            PickupKind.HEAL -> {
                player.hp = min(player.maxHp, player.hp + 1)
            }
            PickupKind.SPEED_BOOST -> {
                player.speedBoostTimer = POWERUP_DURATION
            }
            PickupKind.POWER_SURGE -> {
                player.damageBoostTimer = POWERUP_DURATION
            }
        }
    }

    private fun spawnCaramelSpaAttack() {
        val boss = state.boss
        val player = state.player
        val speed = if (boss.phase >= 2) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val angles = when (boss.phase) {
            1 -> listOf(baseAngle - 0.12, baseAngle + 0.12)
            2 -> listOf(baseAngle - 0.22, baseAngle, baseAngle + 0.22)
            else -> listOf(baseAngle - 0.26, baseAngle, baseAngle + 0.26)
        }
        spawnHitParticles(boss.x, boss.y - 20f, COLOR_VICTORY_SPARK, 10)
        for (angle in angles) {
            state.projectiles.add(
                Projectile(
                    x = boss.x + boss.facingDir * (boss.radius * 0.45f),
                    y = boss.y - 16f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 22f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.HOT_STONE
                )
            )
        }
        if (boss.phase >= 3 && level.mode == BattleMode.MELEE_PLATFORMER) {
            spawnGroundShockwaves()
        }
    }

    private fun populateWeakPoints() {
        val r = state.boss.radius
        state.weakPoints.clear()
        // 1 weak point behind (rear reactor) + 2 weak points on the sides
        state.weakPoints.add(
            BossWeakPoint(
                id = "REAR",
                offsetX = 0f,
                offsetY = -r * 0.92f
            )
        )
        state.weakPoints.add(
            BossWeakPoint(
                id = "LEFT",
                offsetX = -r * 1.08f,
                offsetY = 10f
            )
        )
        state.weakPoints.add(
            BossWeakPoint(
                id = "RIGHT",
                offsetX = r * 1.08f,
                offsetY = 10f
            )
        )
    }

    private fun populateTurrets() {
        val w = state.worldWidth
        state.turrets.clear()
        // 8 perimeter turrets surrounding the player across the entire arena
        val positions = listOf(
            Pair(115f, 340f),
            Pair(w - 115f, 340f),
            Pair(72f, 620f),
            Pair(w - 72f, 620f),
            Pair(72f, 960f),
            Pair(w - 72f, 960f),
            Pair(295f, 1290f),
            Pair(w - 295f, 1290f)
        )
        positions.forEachIndexed { idx, (tx, ty) ->
            state.turrets.add(
                ArenaTurret(
                    id = idx + 1,
                    x = tx,
                    y = ty,
                    fireCooldown = 1.1f + (idx % 4) * 0.55f
                )
            )
        }
    }

    // =========================================================================
    // LEVEL 30: EFESTO — IL SIGNORE DELLA FORGIA (4-Phase Volcanic Forge Boss)
    // =========================================================================

    private fun enterForgePhase1() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 1
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.25f
        boss.x = w * 0.74f
        boss.y = state.groundY - boss.radius
        boss.facingDir = -1
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.internal.forgeLavaTelegraph = 0f
        state.internal.forgeLavaActive = 0f
        state.internal.forgeLavaCycleTimer = 4.2f
        state.internal.forgeAttackIndex = 0
        state.internal.forgeHammerStuckTimer = 0f
        state.internal.forgeArmorActive = false
        state.internal.forgeValvesRemaining = 0
        state.internal.forgeLeapTimer = 0f
        state.internal.forgeCometTimer = 0f
        state.internal.forgeOverheatTimer = 0f
        state.internal.forgeTargetRingTimer = 0f
        state.internal.forgeHitsWhileStunned = 0

        state.platforms.clear()
        // 3 suspended forge iron platforms above the magma floor
        state.platforms.add(MovingPlatform(x = w * 0.22f, y = 1045f, width = 210f, vx = 0f, minX = w * 0.22f, maxX = w * 0.22f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 875f, width = 220f, vx = 0f, minX = w * 0.50f, maxX = w * 0.50f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.78f, y = 1045f, width = 210f, vx = 0f, minX = w * 0.78f, maxX = w * 0.78f, spawnTimer = 0.45f))
    }

    private fun enterForgePhase2() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 2
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.35f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.65f
        state.internal.forgeTransitionTimer = 1.15f
        state.internal.forgeHammerStuckTimer = 0f
        state.internal.forgeLavaTelegraph = 0f
        state.internal.forgeLavaActive = 999f // Permanent Magma Tide during Phase 2!
        state.internal.forgeAttackIndex = 0
        state.internal.forgeLeapTimer = 0f
        state.internal.forgeCometTimer = 0f
        state.internal.forgeTargetRingTimer = 0f
        state.internal.forgeHitsWhileStunned = 0

        state.platforms.clear()
        // 0: Central Forge Anvil (fixed)
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 965f, width = 230f, vx = 0f, minX = w * 0.50f, maxX = w * 0.50f, spawnTimer = 0.45f))
        // 1 & 2: Lower Moving Conveyor Iron Platforms above magma
        state.platforms.add(MovingPlatform(x = w * 0.24f, y = 1105f, width = 200f, vx = 105f, minX = 145f, maxX = 385f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.76f, y = 1105f, width = 200f, vx = -105f, minX = 615f, maxX = 855f, spawnTimer = 0.45f))
        // 3 & 4: Upper Valve Catwalks
        state.platforms.add(MovingPlatform(x = w * 0.20f, y = 805f, width = 195f, vx = 0f, minX = w * 0.20f, maxX = w * 0.20f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.80f, y = 805f, width = 195f, vx = 0f, minX = w * 0.80f, maxX = w * 0.80f, spawnTimer = 0.55f))

        // Lift player cleanly onto a safe platform so they never get hit by the rising magma transition!
        if (state.player.y > 1060f) {
            state.player.y = 980f
            state.player.vy = -380f
            state.player.onGround = false
            state.player.jumpsRemaining = Player.MAX_JUMPS
        }
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.4f)

        boss.x = w * 0.50f
        boss.y = 660f
        spawnForgePhase2Valves()
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFFFF6D00.toInt(), count = 26)
    }

    private fun spawnForgePhase2Valves() {
        val w = state.worldWidth
        state.barriers.clear()
        state.internal.forgeArmorActive = true
        state.internal.forgeValvesRemaining = 2
        // Two interactive Cyan Cooling Valves perched on the upper left & right catwalks!
        state.barriers.add(CrystalBarrier(x = w * 0.20f, y = 742f, width = 56f, height = 84f, hp = 1, maxHp = 1, spawnTimer = 0.45f))
        state.barriers.add(CrystalBarrier(x = w * 0.80f, y = 742f, width = 56f, height = 84f, hp = 1, maxHp = 1, spawnTimer = 0.45f))
    }

    private fun handleForgeValveDestroyed(vx: Float, vy: Float) {
        val boss = state.boss
        state.internal.forgeValvesRemaining = state.barriers.count { !it.isDestroyed }
        spawnHitParticles(vx, vy, color = 0xFF00E5FF.toInt(), count = 24)
        if (state.internal.forgeValvesRemaining <= 0) {
            // Both Cooling Valves shattered -> Cryo-Steam Blast cracks Magma Armor & stuns Efesto!
            state.internal.forgeArmorActive = false
            state.internal.forgeHitsWhileStunned = 0
            state.lasers.clear()
            state.projectiles.clear()
            boss.stunTimer = 4.2f
            boss.action = BossAction.PATROL
            boss.x = state.worldWidth * 0.50f
            boss.y = 965f - boss.radius
            state.phaseFlashTimer = 0.40f
            emitSound(GameSoundEvent.ARMOR_BREAK)
            spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 30)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 18)
        } else {
            boss.hitFlashTimer = 0.18f
            spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 14)
        }
    }

    private fun enterForgePhase3() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 3
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.25f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.65f
        state.internal.forgeTransitionTimer = 1.15f
        state.internal.forgeArmorActive = false
        state.internal.forgeValvesRemaining = 0
        state.internal.forgeLavaTelegraph = 0f
        state.internal.forgeLavaActive = 0f
        state.internal.forgeAttackIndex = 0
        state.internal.forgeLeapTimer = 0f
        state.internal.forgeCometTimer = 0f
        state.internal.forgeTargetRingTimer = 0f

        state.platforms.clear()
        // 5 multi-tier forge bridges (fixed center + crumbling outer bridges for thrilling aerial mobility!)
        state.platforms.add(MovingPlatform(x = w * 0.22f, y = 1065f, width = 195f, vx = 0f, minX = w * 0.22f, maxX = w * 0.22f, isBreakable = true, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.78f, y = 1065f, width = 195f, vx = 0f, minX = w * 0.78f, maxX = w * 0.78f, isBreakable = true, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 895f, width = 225f, vx = 0f, minX = w * 0.50f, maxX = w * 0.50f, spawnTimer = 0.50f))
        state.platforms.add(MovingPlatform(x = w * 0.19f, y = 740f, width = 180f, vx = 0f, minX = w * 0.19f, maxX = w * 0.19f, isBreakable = true, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.81f, y = 740f, width = 180f, vx = 0f, minX = w * 0.81f, maxX = w * 0.81f, isBreakable = true, spawnTimer = 0.55f))

        boss.x = w * 0.50f
        boss.y = 630f
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.2f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFFFFAB40.toInt(), count = 26)
    }

    private fun handleForgeReflectedHit(hitX: Float, hitY: Float) {
        val boss = state.boss
        // Deflected Unstable Plasma-Core slams into Efesto -> huge implosion + 3.2s stun on center anvil!
        state.internal.forgeCometTimer = 0f
        state.internal.forgeLeapTimer = 0f
        boss.stunTimer = 3.2f
        boss.action = BossAction.PATROL
        boss.x = state.worldWidth * 0.50f
        boss.y = 895f - boss.radius
        state.phaseFlashTimer = 0.35f
        emitSound(GameSoundEvent.ARMOR_BREAK)
        spawnHitParticles(hitX, hitY, color = 0xFF00E5FF.toInt(), count = 26)
        spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 20)
        applyDamageToBoss(24, hitX, hitY)
    }

    private fun enterForgePhase4() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 4
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.05f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.70f
        state.internal.forgeTransitionTimer = 1.15f
        state.internal.forgeArmorActive = false
        state.internal.forgeLavaTelegraph = 0f
        state.internal.forgeLavaActive = 0f
        state.internal.forgeAttackIndex = 0
        state.internal.forgeLeapTimer = 0f
        state.internal.forgeCometTimer = 0f
        state.internal.forgeOverheatTimer = 0f
        state.internal.forgeTargetRingTimer = 0f

        state.platforms.clear()
        // 2 low tactical side platforms for heroic aerial dodges & jump-slashes!
        state.platforms.add(MovingPlatform(x = w * 0.20f, y = 1075f, width = 195f, vx = 0f, minX = w * 0.20f, maxX = w * 0.20f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.80f, y = 1075f, width = 195f, vx = 0f, minX = w * 0.80f, maxX = w * 0.80f, spawnTimer = 0.45f))

        boss.x = if (state.player.x < w * 0.5f) w * 0.78f else w * 0.22f
        boss.y = state.groundY - boss.radius
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.25f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFFFF3D00.toInt(), count = 30)
    }

    private fun startForgeLeapTo(targetX: Float, targetY: Float, duration: Float = 0.52f) {
        val boss = state.boss
        state.internal.forgeLeapStartX = boss.x
        state.internal.forgeLeapStartY = boss.y
        state.internal.forgeLeapEndX = targetX.coerceIn(boss.radius + ARENA_PADDING, state.worldWidth - boss.radius - ARENA_PADDING)
        state.internal.forgeLeapEndY = targetY
        state.internal.forgeLeapTimer = duration
        emitSound(GameSoundEvent.JUMP)
    }

    private fun updateForgeMasterBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val w = state.worldWidth
        val minX = boss.radius + ARENA_PADDING
        val maxX = w - boss.radius - ARENA_PADDING

        if (internal.forgeHurtTimer > 0f) {
            internal.forgeHurtTimer = max(0f, internal.forgeHurtTimer - dt)
        }
        if (internal.forgeTransitionTimer > 0f) {
            internal.forgeTransitionTimer = max(0f, internal.forgeTransitionTimer - dt)
            return
        }
        if (internal.forgeTargetRingTimer > 0f) {
            internal.forgeTargetRingTimer = max(0f, internal.forgeTargetRingTimer - dt)
        }

        // Tick Cooling Valve spawn / hit flash timers
        for (b in state.barriers) {
            if (b.hitFlashTimer > 0f) b.hitFlashTimer = max(0f, b.hitFlashTimer - dt)
            if (b.spawnTimer > 0f) b.spawnTimer = max(0f, b.spawnTimer - dt)
        }

        // Parabolic leap animation
        if (internal.forgeLeapTimer > 0f) {
            val totalDur = 0.52f
            internal.forgeLeapTimer = max(0f, internal.forgeLeapTimer - dt)
            val p = (1f - internal.forgeLeapTimer / totalDur).coerceIn(0f, 1f)
            val arcLift = sin(p * PI.toFloat()) * 210f
            boss.x = internal.forgeLeapStartX + (internal.forgeLeapEndX - internal.forgeLeapStartX) * p
            boss.y = internal.forgeLeapStartY + (internal.forgeLeapEndY - internal.forgeLeapStartY) * p - arcLift
            boss.facingDir = if (player.x >= boss.x) 1 else -1
            if (internal.forgeLeapTimer <= 0f) {
                boss.x = internal.forgeLeapEndX
                boss.y = internal.forgeLeapEndY
                // Landing shockwave if this was a Seismic Leap / Anvil Smash
                if (boss.action == BossAction.DIVING) {
                    boss.action = BossAction.PATROL
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    spawnHitParticles(boss.x, state.groundY, color = 0xFFFFAB40.toInt(), count = 20)
                    for (dir in intArrayOf(-1, 1)) {
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + dir * 40f,
                                y = state.groundY - 22f,
                                vx = dir * (if (boss.phase == 4) 560f else 480f),
                                vy = 0f,
                                radius = 24f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.SHOCKWAVE
                            )
                        )
                    }
                    if (boss.phase == 1) {
                        // Hammer gets stuck in the forge floor -> 2.15s punish window!
                        internal.forgeHammerStuckTimer = 2.15f
                        boss.attackCooldown = 1.25f
                    } else {
                        boss.attackCooldown = 0.96f
                    }
                }
            }
            return
        }

        // Stunned state (Phase 2 valves shattered or Phase 3 plasma-core deflected)
        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            if (boss.stunTimer <= 0f && boss.phase == 2 && !internal.forgeArmorActive) {
                // Re-ignite Magma Armor & respawn Cooling Valves!
                internal.forgeHitsWhileStunned = 0
                spawnForgePhase2Valves()
                startForgeLeapTo(w * 0.50f, 660f)
            }
            return
        }

        // Phase 1: Hammer Stuck in Forge Floor (prime 1.5x crit punish window!)
        if (internal.forgeHammerStuckTimer > 0f) {
            internal.forgeHammerStuckTimer = max(0f, internal.forgeHammerStuckTimer - dt)
            if (internal.forgeHammerStuckTimer <= 0f) {
                spawnHitParticles(boss.x, state.groundY - 12f, color = 0xFFFF6D00.toInt(), count = 12)
            }
            return
        }

        // Phase 4: Brief Steam-Vent Overheat punish window after Whirlwind!
        if (internal.forgeOverheatTimer > 0f) {
            internal.forgeOverheatTimer = max(0f, internal.forgeOverheatTimer - dt)
            return
        }

        boss.facingDir = if (player.x >= boss.x) 1 else -1

        when (boss.phase) {
            1 -> {
                // Periodic Floor Magma Surge Cycle
                if (internal.forgeLavaActive > 0f) {
                    internal.forgeLavaActive = max(0f, internal.forgeLavaActive - dt)
                    if (internal.forgeLavaActive <= 0f) {
                        internal.forgeLavaCycleTimer = 4.6f
                    }
                } else if (internal.forgeLavaTelegraph > 0f) {
                    internal.forgeLavaTelegraph = max(0f, internal.forgeLavaTelegraph - dt)
                    if (internal.forgeLavaTelegraph <= 0f) {
                        internal.forgeLavaActive = 2.4f
                        emitSound(GameSoundEvent.BOSS_CHARGE)
                    }
                } else {
                    internal.forgeLavaCycleTimer -= dt
                    if (internal.forgeLavaCycleTimer <= 0f) {
                        internal.forgeLavaTelegraph = 1.35f
                    }
                }

                // Boss ground/platform patrol & 3-attack forge cycle
                if (boss.action == BossAction.PATROL) {
                    val desiredX = if (abs(player.x - boss.x) > 260f) player.x else boss.x
                    val moveDir = when {
                        desiredX > boss.x + 18f -> 1f
                        desiredX < boss.x - 18f -> -1f
                        else -> 0f
                    }
                    boss.x = (boss.x + moveDir * level.bossBaseSpeed * 0.72f * dt).coerceIn(minX, maxX)
                    boss.y = state.groundY - boss.radius

                    boss.attackCooldown -= dt
                    if (boss.attackCooldown <= 0f) {
                        val pattern = internal.forgeAttackIndex % 3
                        internal.forgeAttackIndex += 1
                        when (pattern) {
                            0 -> {
                                boss.action = BossAction.TELEGRAPH_VOLLEY
                                boss.actionTimer = 0.45f
                            }
                            1 -> {
                                boss.action = BossAction.TELEGRAPH_SHOCKWAVE
                                boss.actionTimer = 0.48f
                            }
                            else -> {
                                // Superheated Anvil Smash -> leaps at player & gets hammer stuck!
                                boss.action = BossAction.TELEGRAPH_DIVE
                                boss.actionTimer = 0.58f
                                internal.forgeTargetRingX = player.x.coerceIn(minX, maxX)
                                internal.forgeTargetRingTimer = 0.85f
                            }
                        }
                    }
                } else {
                    boss.actionTimer -= dt
                    if (boss.actionTimer <= 0f) {
                        when (boss.action) {
                            BossAction.TELEGRAPH_VOLLEY -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.35f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                val baseDir = if (player.x >= boss.x) 1f else -1f
                                for (i in 0..2) {
                                    state.projectiles.add(
                                        Projectile(
                                            x = boss.x + baseDir * 44f,
                                            y = boss.y - 26f,
                                            vx = baseDir * (280f + i * 115f),
                                            vy = -460f - i * 55f,
                                            radius = 16f,
                                            fromPlayer = false,
                                            damage = 1,
                                            kind = ProjectileKind.MAGMA_SLAG
                                        )
                                    )
                                }
                            }
                            BossAction.TELEGRAPH_SHOCKWAVE -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.30f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                spawnHitParticles(boss.x, state.groundY, color = 0xFFFF6D00.toInt(), count = 14)
                                for (dir in intArrayOf(-1, 1)) {
                                    state.projectiles.add(
                                        Projectile(
                                            x = boss.x + dir * 42f,
                                            y = state.groundY - 22f,
                                            vx = dir * 460f,
                                            vy = 0f,
                                            radius = 22f,
                                            fromPlayer = false,
                                            damage = 1,
                                            kind = ProjectileKind.SHOCKWAVE
                                        )
                                    )
                                }
                            }
                            BossAction.TELEGRAPH_DIVE -> {
                                boss.action = BossAction.DIVING
                                startForgeLeapTo(internal.forgeTargetRingX, state.groundY - boss.radius, duration = 0.52f)
                            }
                            else -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.1f
                            }
                        }
                    }
                }
            }

            2 -> {
                // Phase 2: Hovering Forgemaster above permanent Magma Tide while Magma Armor is active!
                val hoverY = 640f + sin(state.elapsedTime * 2.4f) * 26f
                boss.y += (hoverY - boss.y) * (dt * 4.5f).coerceIn(0f, 1f)
                val targetX = w * 0.50f + sin(state.elapsedTime * 0.95f) * 220f
                boss.x += (targetX - boss.x) * (dt * 2.8f).coerceIn(0f, 1f)

                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val pattern = internal.forgeAttackIndex % 2
                    internal.forgeAttackIndex += 1
                    if (pattern == 0) {
                        // Sweeping Horizontal Forge Laser at player's platform height
                        val beamY = player.y.coerceIn(760f, 1080f)
                        state.lasers.add(
                            LaserBeam(
                                isHorizontal = true,
                                position = beamY,
                                thickness = 38f,
                                telegraphTimer = 0.88f,
                                activeTimer = 0.48f
                            )
                        )
                        boss.attackCooldown = 1.65f
                    } else {
                        // Twin bouncing Magma Slag orbs
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                        val angle = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                        for (offset in doubleArrayOf(-0.22, 0.22)) {
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x,
                                    y = boss.y + 20f,
                                    vx = (cos(angle + offset) * 410.0).toFloat(),
                                    vy = (sin(angle + offset) * 320.0 - 120.0).toFloat(),
                                    radius = 16f,
                                    fromPlayer = false,
                                    damage = 1,
                                    kind = ProjectileKind.MAGMA_SLAG
                                )
                            )
                        }
                        boss.attackCooldown = 1.45f
                    }
                }
            }

            3 -> {
                // Phase 3: Fiery Comet Dash + Reflectable Unstable Plasma-Core!
                if (internal.forgeCometTimer > 0f) {
                    internal.forgeCometTimer = max(0f, internal.forgeCometTimer - dt)
                    boss.x = (boss.x + internal.forgeCometVx * dt).coerceIn(minX, maxX)
                    boss.y = (boss.y + internal.forgeCometVy * dt).coerceIn(560f, state.groundY - boss.radius)
                    if (((state.elapsedTime * 30f).toInt() % 2) == 0) {
                        spawnHitParticles(boss.x, boss.y, color = 0xFFFF6D00.toInt(), count = 3)
                    }
                    if (internal.forgeCometTimer <= 0f) {
                        boss.action = BossAction.PATROL
                        boss.attackCooldown = 1.15f
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                        spawnHitParticles(boss.x, boss.y, color = 0xFFFFAB40.toInt(), count = 14)
                    }
                    return
                }

                if (boss.action == BossAction.PATROL) {
                    val hoverY = 635f + sin(state.elapsedTime * 3.0f) * 24f
                    boss.y += (hoverY - boss.y) * (dt * 3.5f).coerceIn(0f, 1f)
                    boss.attackCooldown -= dt
                    if (boss.attackCooldown <= 0f) {
                        val pattern = internal.forgeAttackIndex % 3
                        internal.forgeAttackIndex += 1
                        if (pattern < 2) {
                            // Fiery Comet Dash telegraph
                            boss.action = BossAction.TELEGRAPH_CHARGE
                            boss.actionTimer = 0.55f
                            val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            internal.forgeCometVx = (cos(ang) * 920.0).toFloat()
                            internal.forgeCometVy = (sin(ang) * 920.0).toFloat()
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        } else {
                            // Unstable Plasma-Core (REFLECTABLE_ORB -> 1 deflection stuns Efesto!)
                            boss.action = BossAction.TELEGRAPH_VOLLEY
                            boss.actionTimer = 0.55f
                        }
                    }
                } else {
                    boss.actionTimer -= dt
                    if (boss.actionTimer <= 0f) {
                        when (boss.action) {
                            BossAction.TELEGRAPH_CHARGE -> {
                                boss.action = BossAction.CHARGING
                                internal.forgeCometTimer = 0.52f
                            }
                            BossAction.TELEGRAPH_VOLLEY -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.55f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x,
                                        y = boss.y + 16f,
                                        vx = (cos(ang) * 450.0).toFloat(),
                                        vy = (sin(ang) * 450.0).toFloat(),
                                        radius = 24f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = ProjectileKind.REFLECTABLE_ORB
                                    )
                                )
                            }
                            else -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.0f
                            }
                        }
                    }
                }
            }

            else -> {
                // Phase 4: "CUORE DELLA FORGIA" — Heroic, readable, high-energy twin-hammer duel!
                boss.y = state.groundY - boss.radius
                if (boss.action == BossAction.PATROL) {
                    val dist = abs(player.x - boss.x)
                    val moveDir = when {
                        dist > 260f -> if (player.x > boss.x) 1f else -1f
                        dist < 130f -> if (player.x > boss.x) -1f else 1f
                        else -> 0f
                    }
                    boss.x = (boss.x + moveDir * level.bossBaseSpeed * 0.92f * dt).coerceIn(minX, maxX)

                    boss.attackCooldown -= dt
                    if (boss.attackCooldown <= 0f) {
                        val pattern = internal.forgeAttackIndex % 3
                        internal.forgeAttackIndex += 1
                        when (pattern) {
                            0 -> {
                                // Twin Boomerang Hammers
                                boss.action = BossAction.TELEGRAPH_VOLLEY
                                boss.actionTimer = 0.44f
                            }
                            1 -> {
                                // Seismic Leap with golden floor target ring
                                boss.action = BossAction.TELEGRAPH_DIVE
                                boss.actionTimer = 0.54f
                                internal.forgeTargetRingX = player.x.coerceIn(minX, maxX)
                                internal.forgeTargetRingTimer = 0.85f
                            }
                            else -> {
                                // Forge Whirlwind -> followed by 1.05s steam-vent Overheat punish window!
                                boss.action = BossAction.TELEGRAPH_PILLARS
                                boss.actionTimer = 0.46f
                            }
                        }
                    }
                } else {
                    boss.actionTimer -= dt
                    if (boss.actionTimer <= 0f) {
                        when (boss.action) {
                            BossAction.TELEGRAPH_VOLLEY -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.05f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                val dir = if (player.x >= boss.x) 1f else -1f
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x + dir * 42f,
                                        y = boss.y - 36f,
                                        vx = dir * 610f,
                                        vy = -65f,
                                        radius = 20f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = ProjectileKind.FORGE_HAMMER
                                    )
                                )
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x + dir * 42f,
                                        y = boss.y + 18f,
                                        vx = dir * 560f,
                                        vy = 20f,
                                        radius = 20f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = ProjectileKind.FORGE_HAMMER
                                    )
                                )
                            }
                            BossAction.TELEGRAPH_DIVE -> {
                                boss.action = BossAction.DIVING
                                startForgeLeapTo(internal.forgeTargetRingX, state.groundY - boss.radius, duration = 0.50f)
                            }
                            BossAction.TELEGRAPH_PILLARS -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 0.92f
                                internal.forgeOverheatTimer = 1.05f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                spawnHitParticles(boss.x, boss.y, color = 0xFFFFAB40.toInt(), count = 20)
                                for (angDeg in floatArrayOf(-150f, -115f, -65f, -30f)) {
                                    val rad = angDeg * (PI / 180.0)
                                    state.projectiles.add(
                                        Projectile(
                                            x = boss.x,
                                            y = boss.y - 16f,
                                            vx = (cos(rad) * 470.0).toFloat(),
                                            vy = (sin(rad) * 470.0).toFloat(),
                                            radius = 14f,
                                            fromPlayer = false,
                                            damage = 1,
                                            kind = ProjectileKind.BOSS_ORB
                                        )
                                    )
                                }
                            }
                            else -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 0.95f
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // LEVEL 31: SIGRID — 4-Phase Flemish Boss (Kitchen, Festival, Skiing, Sprint)
    // =========================================================================

    private fun sigridShout(text: String, duration: Float = 1.5f) {
        state.internal.sigridShoutText = text
        state.internal.sigridShoutTimer = duration
    }

    private fun enterSigridPhase1() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 1
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.15f
        boss.x = w * 0.76f
        boss.y = state.groundY - boss.radius
        boss.facingDir = -1
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.internal.sigridAttackIndex = 0
        state.internal.sigridHurtTimer = 0f
        state.internal.sigridTransitionTimer = 0f
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridFestivalShield = false
        state.internal.sigridSpeakersRemaining = 0
        state.internal.sigridTiredTimer = 0f
        state.internal.sigridHitsWhileStunned = 0
        state.internal.sigridPerchIndex = 0
        sigridShout("TIME TO COOK!!", 1.8f)

        state.platforms.clear()
        // 3 Flemish kitchen shelves/counters
        state.platforms.add(MovingPlatform(x = w * 0.22f, y = 1045f, width = 210f, vx = 0f, minX = w * 0.22f, maxX = w * 0.22f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 875f, width = 220f, vx = 0f, minX = w * 0.50f, maxX = w * 0.50f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.78f, y = 1045f, width = 210f, vx = 0f, minX = w * 0.78f, maxX = w * 0.78f, spawnTimer = 0.45f))
    }

    private fun enterSigridPhase2() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 2
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.25f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.65f
        state.internal.sigridTransitionTimer = 1.15f
        state.internal.sigridAttackIndex = 0
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridTiredTimer = 0f
        state.internal.sigridHitsWhileStunned = 0
        sigridShout("OK, I GO TO BED!", 1.8f)

        state.platforms.clear()
        // 4 Main Stage speaker platforms: 2 moving bass decks + 2 upper DJ booths
        state.platforms.add(MovingPlatform(x = w * 0.28f, y = 1085f, width = 200f, vx = 115f, minX = 150f, maxX = 410f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.72f, y = 1085f, width = 200f, vx = -115f, minX = 590f, maxX = 850f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.20f, y = 835f, width = 195f, vx = 0f, minX = w * 0.20f, maxX = w * 0.20f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.80f, y = 835f, width = 195f, vx = 0f, minX = w * 0.80f, maxX = w * 0.80f, spawnTimer = 0.55f))

        boss.x = w * 0.50f
        boss.y = 655f
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.3f)
        spawnSigridFestivalSpeakers()
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 26)
    }

    private fun spawnSigridFestivalSpeakers() {
        val w = state.worldWidth
        state.barriers.clear()
        state.internal.sigridFestivalShield = true
        state.internal.sigridSpeakersRemaining = 2
        // 2 DJ Speakers perched on the upper left & right booths!
        state.barriers.add(CrystalBarrier(x = w * 0.20f, y = 772f, width = 58f, height = 86f, hp = 1, maxHp = 1, spawnTimer = 0.45f))
        state.barriers.add(CrystalBarrier(x = w * 0.80f, y = 772f, width = 58f, height = 86f, hp = 1, maxHp = 1, spawnTimer = 0.45f))
    }

    private fun handleSigridSpeakerDestroyed(sx: Float, sy: Float) {
        val boss = state.boss
        state.internal.sigridSpeakersRemaining = state.barriers.count { !it.isDestroyed }
        spawnHitParticles(sx, sy, color = 0xFFE040FB.toInt(), count = 24)
        if (state.internal.sigridSpeakersRemaining <= 0) {
            state.internal.sigridFestivalShield = false
            state.internal.sigridHitsWhileStunned = 0
            state.lasers.clear()
            state.projectiles.clear()
            boss.stunTimer = 3.5f
            boss.action = BossAction.PATROL
            boss.x = state.worldWidth * 0.50f
            boss.y = state.groundY - boss.radius
            state.phaseFlashTimer = 0.40f
            sigridShout("NOOO THE BEAT!!", 2.2f)
            emitSound(GameSoundEvent.ARMOR_BREAK)
            spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 28)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 18)
        } else {
            boss.hitFlashTimer = 0.18f
            sigridShout("HEY!! TURN IT UP!!", 1.2f)
            spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 14)
        }
    }

    private fun enterSigridPhase3() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 3
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.15f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.65f
        state.internal.sigridTransitionTimer = 1.15f
        state.internal.sigridFestivalShield = false
        state.internal.sigridSpeakersRemaining = 0
        state.internal.sigridAttackIndex = 0
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridTiredTimer = 0f
        sigridShout("OK, I GO TO BED!", 1.8f)

        state.platforms.clear()
        // 5 Alpine ski ramps (fixed center + crumbling outer snow platforms!)
        state.platforms.add(MovingPlatform(x = w * 0.22f, y = 1065f, width = 195f, vx = 0f, minX = w * 0.22f, maxX = w * 0.22f, isBreakable = true, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.78f, y = 1065f, width = 195f, vx = 0f, minX = w * 0.78f, maxX = w * 0.78f, isBreakable = true, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 895f, width = 225f, vx = 0f, minX = w * 0.50f, maxX = w * 0.50f, spawnTimer = 0.50f))
        state.platforms.add(MovingPlatform(x = w * 0.19f, y = 740f, width = 180f, vx = 0f, minX = w * 0.19f, maxX = w * 0.19f, isBreakable = true, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.81f, y = 740f, width = 180f, vx = 0f, minX = w * 0.81f, maxX = w * 0.81f, isBreakable = true, spawnTimer = 0.55f))

        boss.x = w * 0.50f
        boss.y = 635f
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.25f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFF80DEEA.toInt(), count = 26)
    }

    private fun handleSigridReflectedHit(hitX: Float, hitY: Float) {
        val boss = state.boss
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridLeapTimer = 0f
        boss.action = BossAction.PATROL
        state.phaseFlashTimer = 0.35f
        if (boss.phase == 1) {
            boss.stunTimer = 2.5f
            boss.y = state.groundY - boss.radius
            sigridShout(if (level.enableAuroraValkyrie) "IMPOSSIBILE!! LA MIA LUCE!!" else "OH NO, MY WAFFLES!!", 2.4f)
        } else {
            boss.stunTimer = 3.0f
            boss.x = state.worldWidth * 0.50f
            boss.y = 895f - boss.radius
            sigridShout("OK, I GO TO BED... IN THE SNOW!", 2.6f)
        }
        emitSound(GameSoundEvent.ARMOR_BREAK)
        spawnHitParticles(hitX, hitY, color = COLOR_VICTORY_SPARK, count = 24)
        applyDamageToBoss(22, hitX, hitY)
    }

    private fun enterSigridPhase4() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 4
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 0.98f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.70f
        state.internal.sigridTransitionTimer = 1.15f
        state.internal.sigridFestivalShield = false
        state.internal.sigridAttackIndex = 0
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridTiredTimer = 0f
        sigridShout("OK, I GO TO BED!", 1.8f)

        state.platforms.clear()
        // 2 low side platforms for agile aerial dodges in Afterparty Sprint Finale!
        state.platforms.add(MovingPlatform(x = w * 0.20f, y = 1075f, width = 195f, vx = 0f, minX = w * 0.20f, maxX = w * 0.20f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.80f, y = 1075f, width = 195f, vx = 0f, minX = w * 0.80f, maxX = w * 0.80f, spawnTimer = 0.45f))

        boss.x = if (state.player.x < w * 0.5f) w * 0.78f else w * 0.22f
        boss.y = state.groundY - boss.radius
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.25f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFFFFD54F.toInt(), count = 28)
    }

    private fun startSigridLeapTo(targetX: Float, targetY: Float, duration: Float = 0.48f) {
        val boss = state.boss
        state.internal.sigridLeapStartX = boss.x
        state.internal.sigridLeapStartY = boss.y
        state.internal.sigridLeapEndX = targetX.coerceIn(boss.radius + ARENA_PADDING, state.worldWidth - boss.radius - ARENA_PADDING)
        state.internal.sigridLeapEndY = targetY
        state.internal.sigridLeapTimer = duration
        emitSound(GameSoundEvent.JUMP)
    }

    private fun updateSigridBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val w = state.worldWidth
        val minX = boss.radius + ARENA_PADDING
        val maxX = w - boss.radius - ARENA_PADDING

        if (internal.sigridHurtTimer > 0f) {
            internal.sigridHurtTimer = max(0f, internal.sigridHurtTimer - dt)
        }
        if (internal.sigridShoutTimer > 0f) {
            internal.sigridShoutTimer = max(0f, internal.sigridShoutTimer - dt)
        }
        if (internal.sigridTransitionTimer > 0f) {
            internal.sigridTransitionTimer = max(0f, internal.sigridTransitionTimer - dt)
            return
        }

        for (b in state.barriers) {
            if (b.hitFlashTimer > 0f) b.hitFlashTimer = max(0f, b.hitFlashTimer - dt)
            if (b.spawnTimer > 0f) b.spawnTimer = max(0f, b.spawnTimer - dt)
        }

        // Athletic parabolic leap
        if (internal.sigridLeapTimer > 0f) {
            val totalDur = 0.48f
            internal.sigridLeapTimer = max(0f, internal.sigridLeapTimer - dt)
            val p = (1f - internal.sigridLeapTimer / totalDur).coerceIn(0f, 1f)
            val arcLift = sin(p * PI.toFloat()) * 195f
            boss.x = internal.sigridLeapStartX + (internal.sigridLeapEndX - internal.sigridLeapStartX) * p
            boss.y = internal.sigridLeapStartY + (internal.sigridLeapEndY - internal.sigridLeapStartY) * p - arcLift
            boss.facingDir = if (player.x >= boss.x) 1 else -1
            if (internal.sigridLeapTimer <= 0f) {
                boss.x = internal.sigridLeapEndX
                boss.y = internal.sigridLeapEndY
                if (boss.phase == 4 && boss.action == BossAction.DIVING) {
                    // Finished Fake Flee lunge -> out of breath punish window!
                    boss.action = BossAction.PATROL
                    internal.sigridTiredTimer = 1.25f
                    boss.attackCooldown = 0.95f
                    sigridShout("WAIT... OK I'M TIRED!", 1.25f)
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    val dir = if (player.x >= boss.x) 1f else -1f
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + dir * 36f,
                            y = boss.y - 10f,
                            vx = dir * 520f,
                            vy = -120f,
                            radius = 18f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.SIGRID_PAN
                        )
                    )
                }
            }
            return
        }

        // Stunned state (Golden Pan, DJ Speakers shattered, or Giant Golden Snowball!)
        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            if (boss.stunTimer <= 0f && boss.phase == 2 && !internal.sigridFestivalShield) {
                internal.sigridHitsWhileStunned = 0
                sigridShout("BACK TO THE STAGE!!", 1.3f)
                spawnSigridFestivalSpeakers()
                startSigridLeapTo(w * 0.50f, 655f)
            }
            return
        }

        // Phase 4: Out-of-breath punish window after Fake Flee!
        if (internal.sigridTiredTimer > 0f) {
            internal.sigridTiredTimer = max(0f, internal.sigridTiredTimer - dt)
            return
        }

        boss.facingDir = if (player.x >= boss.x) 1 else -1

        when (boss.phase) {
            1 -> {
                // Phase 1: LA CUCINA FIAMMINGA — agile shelf leaps, frying pans, loud shout waves & reflectable Golden Pan!
                if (boss.action == BossAction.PATROL) {
                    val moveDir = when {
                        abs(player.x - boss.x) > 300f -> if (player.x > boss.x) 1f else -1f
                        abs(player.x - boss.x) < 150f -> if (player.x > boss.x) -1f else 1f
                        else -> 0f
                    }
                    boss.x = (boss.x + moveDir * level.bossBaseSpeed * 0.80f * dt).coerceIn(minX, maxX)
                    if (boss.y > state.groundY - boss.radius) {
                        boss.y = state.groundY - boss.radius
                    }

                    boss.attackCooldown -= dt
                    if (boss.attackCooldown <= 0f) {
                        val pattern = internal.sigridAttackIndex % 3
                        internal.sigridAttackIndex += 1
                        when (pattern) {
                            0 -> {
                                boss.action = BossAction.TELEGRAPH_VOLLEY
                                boss.actionTimer = 0.42f
                                sigridShout("HOT WAFFLES!!", 1.0f)
                            }
                            1 -> {
                                boss.action = BossAction.TELEGRAPH_SHOCKWAVE
                                boss.actionTimer = 0.46f
                                sigridShout("HEY!! LISTEN!!", 1.2f)
                            }
                            else -> {
                                // Reflectable Golden Pan!
                                boss.action = BossAction.TELEGRAPH_PILLARS
                                boss.actionTimer = 0.52f
                                sigridShout("CATCH MY GOLDEN PAN!!", 1.3f)
                            }
                        }
                    }
                } else {
                    boss.actionTimer -= dt
                    if (boss.actionTimer <= 0f) {
                        when (boss.action) {
                            BossAction.TELEGRAPH_VOLLEY -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.25f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                val baseDir = if (player.x >= boss.x) 1f else -1f
                                for (i in 0..2) {
                                    state.projectiles.add(
                                        Projectile(
                                            x = boss.x + baseDir * 38f,
                                            y = boss.y - 24f,
                                            vx = baseDir * (290f + i * 115f),
                                            vy = -420f - i * 45f,
                                            radius = 18f,
                                            fromPlayer = false,
                                            damage = 1,
                                            kind = ProjectileKind.SIGRID_PAN
                                        )
                                    )
                                }
                            }
                            BossAction.TELEGRAPH_SHOCKWAVE -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.25f
                                emitSound(GameSoundEvent.BOSS_CHARGE)
                                for (dir in intArrayOf(-1, 1)) {
                                    state.projectiles.add(
                                        Projectile(
                                            x = boss.x + dir * 40f,
                                            y = state.groundY - 26f,
                                            vx = dir * 490f,
                                            vy = 0f,
                                            radius = 24f,
                                            fromPlayer = false,
                                            damage = 1,
                                            kind = ProjectileKind.SIGRID_VOICE_WAVE
                                        )
                                    )
                                }
                                // Agile hop onto a kitchen shelf after shouting!
                                if (state.platforms.isNotEmpty()) {
                                    val nextPlat = state.platforms[internal.sigridPerchIndex % state.platforms.size]
                                    internal.sigridPerchIndex += 1
                                    startSigridLeapTo(nextPlat.x, nextPlat.y - boss.radius)
                                }
                            }
                            BossAction.TELEGRAPH_PILLARS -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.45f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x,
                                        y = boss.y,
                                        vx = (cos(ang) * 440.0).toFloat(),
                                        vy = (sin(ang) * 440.0).toFloat(),
                                        radius = 23f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = ProjectileKind.REFLECTABLE_ORB
                                    )
                                )
                            }
                            else -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.1f
                            }
                        }
                    }
                }
            }

            2 -> {
                // Phase 2: MAIN STAGE FESTIVAL — hyped on high stage with lasers & bass waves while 2 DJ Speakers play!
                val hoverY = 645f + sin(state.elapsedTime * 3.2f) * 22f
                boss.y += (hoverY - boss.y) * (dt * 4.5f).coerceIn(0f, 1f)
                val targetX = w * 0.50f + sin(state.elapsedTime * 1.15f) * 230f
                boss.x += (targetX - boss.x) * (dt * 3.0f).coerceIn(0f, 1f)

                boss.attackCooldown -= dt
                if (boss.attackCooldown <= 0f) {
                    val pattern = internal.sigridAttackIndex % 2
                    internal.sigridAttackIndex += 1
                    if (pattern == 0) {
                        // Stage strobe laser at player's height
                        val beamY = player.y.coerceIn(790f, 1140f)
                        state.lasers.add(
                            LaserBeam(
                                isHorizontal = true,
                                position = beamY,
                                thickness = 36f,
                                telegraphTimer = 0.85f,
                                activeTimer = 0.45f
                            )
                        )
                        sigridShout("DROP THE BASS!!", 1.1f)
                        boss.attackCooldown = 1.55f
                    } else {
                        // Loud Festival Sound-Wave fan!
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                        sigridShout("WOOOOO!!", 1.0f)
                        val angle = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                        for (offset in doubleArrayOf(-0.24, 0.0, 0.24)) {
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x,
                                    y = boss.y + 18f,
                                    vx = (cos(angle + offset) * 450.0).toFloat(),
                                    vy = (sin(angle + offset) * 450.0).toFloat(),
                                    radius = 18f,
                                    fromPlayer = false,
                                    damage = 1,
                                    kind = ProjectileKind.SIGRID_VOICE_WAVE
                                )
                            )
                        }
                        boss.attackCooldown = 1.40f
                    }
                }
            }

            3 -> {
                // Phase 3: DISCESA LIBERA ALPINA — high-speed ski slalom dashes, snowballs & Giant Golden Snowball!
                if (internal.sigridSlalomTimer > 0f) {
                    internal.sigridSlalomTimer = max(0f, internal.sigridSlalomTimer - dt)
                    boss.x = (boss.x + internal.sigridSlalomVx * dt).coerceIn(minX, maxX)
                    boss.y = (boss.y + internal.sigridSlalomVy * dt).coerceIn(560f, state.groundY - boss.radius)
                    if (((state.elapsedTime * 30f).toInt() % 2) == 0) {
                        spawnHitParticles(boss.x, boss.y + boss.radius * 0.6f, color = 0xFFE0F7FA.toInt(), count = 3)
                    }
                    if (internal.sigridSlalomTimer <= 0f) {
                        boss.action = BossAction.PATROL
                        boss.attackCooldown = 1.10f
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                        // Toss 2 bouncing snowballs on ski carve stop!
                        val dir = if (player.x >= boss.x) 1f else -1f
                        for (i in 0..1) {
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x,
                                    y = boss.y,
                                    vx = dir * (310f + i * 160f),
                                    vy = -380f - i * 60f,
                                    radius = 17f,
                                    fromPlayer = false,
                                    damage = 1,
                                    kind = ProjectileKind.SIGRID_SNOWBALL
                                )
                            )
                        }
                    }
                    return
                }

                if (boss.action == BossAction.PATROL) {
                    val hoverY = 640f + sin(state.elapsedTime * 2.8f) * 24f
                    boss.y += (hoverY - boss.y) * (dt * 3.6f).coerceIn(0f, 1f)
                    boss.attackCooldown -= dt
                    if (boss.attackCooldown <= 0f) {
                        val pattern = internal.sigridAttackIndex % 3
                        internal.sigridAttackIndex += 1
                        if (pattern < 2) {
                            // Ski Slalom dash telegraph!
                            boss.action = BossAction.TELEGRAPH_CHARGE
                            boss.actionTimer = 0.52f
                            val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            internal.sigridSlalomVx = (cos(ang) * 900.0).toFloat()
                            internal.sigridSlalomVy = (sin(ang) * 900.0).toFloat()
                            sigridShout("SKI TIME!!", 1.0f)
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        } else {
                            // Giant Golden Snowball (REFLECTABLE_ORB -> 1 deflection flips her into the snow!)
                            boss.action = BossAction.TELEGRAPH_VOLLEY
                            boss.actionTimer = 0.52f
                            sigridShout("AVALANCHE!!", 1.2f)
                        }
                    }
                } else {
                    boss.actionTimer -= dt
                    if (boss.actionTimer <= 0f) {
                        when (boss.action) {
                            BossAction.TELEGRAPH_CHARGE -> {
                                boss.action = BossAction.CHARGING
                                internal.sigridSlalomTimer = 0.50f
                            }
                            BossAction.TELEGRAPH_VOLLEY -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.50f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x,
                                        y = boss.y + 14f,
                                        vx = (cos(ang) * 445.0).toFloat(),
                                        vy = (sin(ang) * 445.0).toFloat(),
                                        radius = 24f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = ProjectileKind.REFLECTABLE_ORB
                                    )
                                )
                            }
                            else -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 1.0f
                            }
                        }
                    }
                }
            }

            else -> {
                // Phase 4: AFTERPARTY & SPRINT FINALE — athletic, fast, readable 3-step rhythm!
                boss.y = state.groundY - boss.radius
                if (boss.action == BossAction.PATROL) {
                    val dist = abs(player.x - boss.x)
                    val moveDir = when {
                        dist > 250f -> if (player.x > boss.x) 1f else -1f
                        dist < 130f -> if (player.x > boss.x) -1f else 1f
                        else -> 0f
                    }
                    boss.x = (boss.x + moveDir * level.bossBaseSpeed * 0.96f * dt).coerceIn(minX, maxX)

                    boss.attackCooldown -= dt
                    if (boss.attackCooldown <= 0f) {
                        val pattern = internal.sigridAttackIndex % 3
                        internal.sigridAttackIndex += 1
                        when (pattern) {
                            0 -> {
                                // Sprint & crossed pan + snowball combo
                                boss.action = BossAction.TELEGRAPH_VOLLEY
                                boss.actionTimer = 0.40f
                                sigridShout("SO FAST!!", 0.9f)
                            }
                            1 -> {
                                // Festival Shout ground sound-waves
                                boss.action = BossAction.TELEGRAPH_SHOCKWAVE
                                boss.actionTimer = 0.45f
                                sigridShout("LET'S GOOO!!", 1.2f)
                            }
                            else -> {
                                // Fake Flee ("OK, I GO TO BED!") -> leaps back & gets tired!
                                boss.action = BossAction.TELEGRAPH_DIVE
                                boss.actionTimer = 0.48f
                                sigridShout("OK, I GO TO BED!", 1.3f)
                            }
                        }
                    }
                } else {
                    boss.actionTimer -= dt
                    if (boss.actionTimer <= 0f) {
                        when (boss.action) {
                            BossAction.TELEGRAPH_VOLLEY -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 0.98f
                                emitSound(GameSoundEvent.BOSS_ATTACK)
                                val dir = if (player.x >= boss.x) 1f else -1f
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x + dir * 40f,
                                        y = boss.y - 32f,
                                        vx = dir * 560f,
                                        vy = -310f,
                                        radius = 18f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = ProjectileKind.SIGRID_PAN
                                    )
                                )
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x + dir * 40f,
                                        y = boss.y + 8f,
                                        vx = dir * 480f,
                                        vy = -210f,
                                        radius = 17f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = ProjectileKind.SIGRID_SNOWBALL
                                    )
                                )
                            }
                            BossAction.TELEGRAPH_SHOCKWAVE -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 0.96f
                                emitSound(GameSoundEvent.BOSS_CHARGE)
                                for (dir in intArrayOf(-1, 1)) {
                                    state.projectiles.add(
                                        Projectile(
                                            x = boss.x + dir * 42f,
                                            y = state.groundY - 26f,
                                            vx = dir * 560f,
                                            vy = 0f,
                                            radius = 25f,
                                            fromPlayer = false,
                                            damage = 1,
                                            kind = ProjectileKind.SIGRID_VOICE_WAVE
                                        )
                                    )
                                }
                            }
                            BossAction.TELEGRAPH_DIVE -> {
                                boss.action = BossAction.DIVING
                                val targetX = if (boss.x < w * 0.5f) w * 0.78f else w * 0.22f
                                startSigridLeapTo(targetX, state.groundY - boss.radius, duration = 0.48f)
                            }
                            else -> {
                                boss.action = BossAction.PATROL
                                boss.attackCooldown = 0.92f
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // LEVEL 32: NEVAN (Devil May Cry 3 Inspired — Opera Chamber Lightning Witch)
    // =========================================================================

    private fun nevanShout(text: String, duration: Float = 1.6f) {
        state.internal.nevanShoutText = text
        state.internal.nevanShoutTimer = duration
    }

    private fun nevanTeleportTo(targetX: Float, targetY: Float) {
        val boss = state.boss
        val minX = boss.radius + ARENA_PADDING
        val maxX = state.worldWidth - boss.radius - ARENA_PADDING
        spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 18)
        boss.x = targetX.coerceIn(minX, maxX)
        boss.y = targetY
        state.internal.nevanTeleportFlash = 0.32f
        emitSound(GameSoundEvent.BOSS_VANISH)
        spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 16)
    }

    private fun setupNevanBalconies() {
        val w = state.worldWidth
        state.platforms.clear()
        // 3 Gothic Opera Balconies (essential to dodge Floor Electrification & Vampiric Kiss!)
        state.platforms.add(MovingPlatform(x = w * 0.21f, y = 1045f, width = 215f, vx = 0f, minX = w * 0.21f, maxX = w * 0.21f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 875f, width = 225f, vx = 0f, minX = w * 0.50f, maxX = w * 0.50f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.79f, y = 1045f, width = 215f, vx = 0f, minX = w * 0.79f, maxX = w * 0.79f, spawnTimer = 0.45f))
    }

    private fun enterNevanPhase1() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 1
        boss.armor = level.bossMaxArmor
        boss.maxArmor = level.bossMaxArmor
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.25f
        boss.x = w * 0.76f
        boss.y = state.groundY - boss.radius - 32f
        boss.facingDir = -1
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.internal.nevanAttackIndex = 0
        state.internal.nevanHurtTimer = 0f
        state.internal.nevanTransitionTimer = 0f
        state.internal.nevanFloorTelegraph = 0f
        state.internal.nevanFloorActive = 0f
        state.internal.nevanFloorCycleTimer = 5.0f
        state.internal.nevanExposedTimer = 0f
        state.internal.nevanDischargeTimer = 0f
        state.internal.nevanKissTimer = 0f
        state.internal.nevanKissHit = false
        state.internal.nevanSpinTimer = 0f
        state.internal.nevanTeleportFlash = 0f
        nevanShout("GET READY!", 1.6f)
        setupNevanBalconies()
    }

    private fun enterNevanPhase2() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 2
        boss.armor = level.bossMaxArmor
        boss.maxArmor = level.bossMaxArmor
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.25f
        state.projectiles.clear()
        state.lasers.clear()
        state.phaseFlashTimer = 0.65f
        state.internal.nevanTransitionTimer = 1.05f
        state.internal.nevanExposedTimer = 0f
        state.internal.nevanDischargeTimer = 0f
        state.internal.nevanKissTimer = 0f
        state.internal.nevanSpinTimer = 0f
        state.internal.nevanAttackIndex = 0
        state.internal.nevanFloorTelegraph = 1.35f // Immediately introduces Floor Electrification!
        state.internal.nevanFloorActive = 0f
        nevanShout("DON'T MOVE!", 1.8f)
        nevanTeleportTo(w * 0.50f, state.groundY - boss.radius - 110f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
    }

    private fun enterNevanPhase3() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 3
        boss.armor = level.bossMaxArmor
        boss.maxArmor = level.bossMaxArmor
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.10f
        state.projectiles.clear()
        state.lasers.clear()
        state.phaseFlashTimer = 0.70f
        state.internal.nevanTransitionTimer = 1.05f
        state.internal.nevanExposedTimer = 0f
        state.internal.nevanDischargeTimer = 0f
        state.internal.nevanKissTimer = 0f
        state.internal.nevanSpinTimer = 0f
        state.internal.nevanAttackIndex = 0
        state.internal.nevanFloorTelegraph = 0f
        state.internal.nevanFloorActive = 0f
        state.internal.nevanFloorCycleTimer = 4.6f
        nevanShout("SUGAR...", 2.0f)
        nevanTeleportTo(w * 0.78f, state.groundY - boss.radius - 32f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
    }

    private fun updateNevanBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val w = state.worldWidth
        val minX = boss.radius + ARENA_PADDING
        val maxX = w - boss.radius - ARENA_PADDING

        if (internal.nevanHurtTimer > 0f) internal.nevanHurtTimer = max(0f, internal.nevanHurtTimer - dt)
        if (internal.nevanShoutTimer > 0f) internal.nevanShoutTimer = max(0f, internal.nevanShoutTimer - dt)
        if (internal.nevanTeleportFlash > 0f) internal.nevanTeleportFlash = max(0f, internal.nevanTeleportFlash - dt)
        if (internal.nevanSpinTimer > 0f) internal.nevanSpinTimer = max(0f, internal.nevanSpinTimer - dt)

        if (internal.nevanTransitionTimer > 0f) {
            internal.nevanTransitionTimer = max(0f, internal.nevanTransitionTimer - dt)
            return
        }

        // Phases 2 & 3: Periodic Floor Electrification ("DON'T MOVE!")
        if (boss.phase >= 2 && !boss.isStunned && internal.nevanKissTimer <= 0f) {
            if (internal.nevanFloorActive > 0f) {
                internal.nevanFloorActive = max(0f, internal.nevanFloorActive - dt)
                if (internal.nevanFloorActive <= 0f) {
                    internal.nevanFloorCycleTimer = if (boss.phase == 3) 4.8f else 5.6f
                }
            } else if (internal.nevanFloorTelegraph > 0f) {
                internal.nevanFloorTelegraph = max(0f, internal.nevanFloorTelegraph - dt)
                if (internal.nevanFloorTelegraph <= 0f) {
                    internal.nevanFloorActive = 2.2f
                    emitSound(GameSoundEvent.LASER_FIRE)
                }
            } else {
                internal.nevanFloorCycleTimer -= dt
                if (internal.nevanFloorCycleTimer <= 0f) {
                    internal.nevanFloorTelegraph = 1.30f
                    nevanShout("DON'T MOVE!", 1.3f)
                }
            }
        }

        // Phase 3 Signature Move: Vampiric Kiss Rush ("SUGAR...")!
        if (internal.nevanKissTimer > 0f) {
            internal.nevanKissTimer = max(0f, internal.nevanKissTimer - dt)
            boss.x = (boss.x + internal.nevanKissVx * dt).coerceIn(minX, maxX)
            boss.y = (boss.y + internal.nevanKissVy * dt).coerceIn(680f, state.groundY - boss.radius)
            spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 2)
            // Check grab collision during the Vampiric Kiss Rush!
            if (!internal.nevanKissHit && !player.isInvulnerable &&
                circlesCollide(player.x, player.y, player.radius * 0.95f, boss.x, boss.y, boss.radius * 0.85f)
            ) {
                internal.nevanKissHit = true
                internal.nevanKissTimer = 0f
                // Steal 1 HP from player and heal Nevan +35 HP (classic DMC3 Vampiric Kiss!)
                applyDamageToPlayer(1)
                boss.hp = min(boss.maxHp, boss.hp + 35)
                boss.displayedHp = boss.hp.toFloat()
                boss.armor = boss.maxArmor
                nevanShout("MMMH... DELICIOUS!", 1.8f)
                spawnHitParticles(player.x, player.y, color = 0xFFFF1744.toInt(), count = 26)
                if (state.status == GameStatus.PLAYING) {
                    val pushDir = if (player.x < boss.x) -1 else 1
                    player.vx = pushDir * 360f
                    player.vy = -480f
                    player.onGround = false
                    nevanTeleportTo(if (player.x < w * 0.5f) w * 0.78f else w * 0.22f, state.groundY - boss.radius - 32f)
                }
                boss.action = BossAction.PATROL
                boss.attackCooldown = 1.25f
                return
            }
            if (internal.nevanKissTimer <= 0f) {
                // Player dodged the Vampiric Kiss -> Nevan skids exposed without bats for 1.8s!
                boss.action = BossAction.PATROL
                boss.stunTimer = 1.8f
                internal.nevanExposedTimer = 1.8f
                boss.y = state.groundY - boss.radius
                nevanShout("HMPH... NEXT TIME!", 1.4f)
            }
            return
        }

        // Electric Discharge Nova telegraph ("ARE YOU READY?!") before re-summoning Bat Cloak!
        if (internal.nevanDischargeTimer > 0f) {
            internal.nevanDischargeTimer = max(0f, internal.nevanDischargeTimer - dt)
            if (internal.nevanDischargeTimer <= 0f) {
                emitSound(GameSoundEvent.LASER_FIRE)
                spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 30)
                spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 16)
                // Punishes players who stayed too close (classic DMC3 Bat Cloak recharge blast!)
                if (!player.isInvulnerable && circlesCollide(player.x, player.y, player.radius, boss.x, boss.y, 195f)) {
                    val pushDir = if (player.x < boss.x) -1 else 1
                    player.vx = pushDir * 440f
                    player.vy = -500f
                    player.onGround = false
                    applyDamageToPlayer(1)
                }
                boss.armor = boss.maxArmor
                boss.action = BossAction.PATROL
                boss.attackCooldown = if (boss.phase == 3) 0.95f else 1.15f
                nevanTeleportTo(if (player.x < w * 0.5f) w * 0.78f else w * 0.22f, state.groundY - boss.radius - 36f)
            }
            return
        }

        // Exposed / Stunned window after Bat Cloak breaks (or missed Vampiric Kiss)
        if (boss.stunTimer > 0f) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            internal.nevanExposedTimer = boss.stunTimer
            if (boss.stunTimer <= 0f) {
                // Charge Electric Discharge Nova before re-summoning Bat Cloak!
                internal.nevanDischargeTimer = 0.85f
                nevanShout("ARE YOU READY?!", 1.1f)
                emitSound(GameSoundEvent.BOSS_CHARGE)
            }
            return
        }

        boss.facingDir = if (player.x >= boss.x) 1 else -1
        // Smooth floating hover above ground
        val hoverY = state.groundY - boss.radius - 34f + sin(state.elapsedTime * 3.0f) * 14f
        boss.y += (hoverY - boss.y) * (dt * 4.0f).coerceIn(0f, 1f)

        if (boss.action == BossAction.PATROL) {
            boss.attackCooldown -= dt
            if (boss.attackCooldown <= 0f) {
                val patternCount = if (boss.phase == 3) 5 else 4
                val pattern = internal.nevanAttackIndex % patternCount
                internal.nevanAttackIndex += 1
                when (pattern) {
                    0 -> {
                        // DMC3 Bat Swarm ("GET READY!")
                        boss.action = BossAction.TELEGRAPH_VOLLEY
                        boss.actionTimer = 0.44f
                        nevanShout("GET READY!", 1.1f)
                    }
                    1 -> {
                        // DMC3 Lightning Bolt Pillars ("HOW'S THIS?!")
                        boss.action = BossAction.TELEGRAPH_PILLARS
                        boss.actionTimer = 0.48f
                        nevanShout("HOW'S THIS?!", 1.1f)
                    }
                    2 -> {
                        // DMC3 Electric Scythe Spin ("TIME TO PLAY!") — teleports near player & spins!
                        val side = if (player.x < w * 0.5f) 1f else -1f
                        nevanTeleportTo(player.x + side * 145f, state.groundY - boss.radius - 20f)
                        boss.action = BossAction.TELEGRAPH_SHOCKWAVE
                        boss.actionTimer = 0.54f
                        nevanShout("TIME TO PLAY!", 1.2f)
                    }
                    3 -> {
                        // DMC3 Lightning Wall / Sweeping Beam ("NOW YOU WILL BECOME TIRED!")
                        boss.action = BossAction.TELEGRAPH_CHARGE
                        boss.actionTimer = 0.46f
                        nevanShout("NOW YOU WILL BECOME TIRED!", 1.4f)
                    }
                    else -> {
                        // Phase 3 DMC3 Vampiric Kiss Rush ("SUGAR...") — drops Bat Cloak & rushes!
                        boss.armor = 0
                        boss.action = BossAction.TELEGRAPH_DIVE
                        boss.actionTimer = 0.58f
                        nevanShout("SUGAR...", 1.5f)
                        emitSound(GameSoundEvent.BOSS_CHARGE)
                    }
                }
            }
        } else {
            boss.actionTimer -= dt
            if (boss.actionTimer <= 0f) {
                when (boss.action) {
                    BossAction.TELEGRAPH_VOLLEY -> {
                        // Fire fan/stream of electric bats (NEVAN_BAT)
                        boss.action = BossAction.PATROL
                        boss.attackCooldown = if (boss.phase == 3) 1.05f else 1.25f
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                        val aim = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                        val batCount = if (boss.phase >= 2) 5 else 3
                        val half = (batCount - 1) / 2.0
                        for (i in 0 until batCount) {
                            val a = aim + (i - half) * 0.19
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x + (cos(a) * 34.0).toFloat(),
                                    y = boss.y + (sin(a) * 34.0).toFloat(),
                                    vx = (cos(a) * (if (boss.phase == 3) 560.0 else 480.0)).toFloat(),
                                    vy = (sin(a) * (if (boss.phase == 3) 560.0 else 480.0)).toFloat(),
                                    radius = 16f,
                                    fromPlayer = false,
                                    damage = 1,
                                    kind = ProjectileKind.NEVAN_BAT
                                )
                            )
                        }
                    }
                    BossAction.TELEGRAPH_PILLARS -> {
                        // Vertical Lightning Bolt Pillars from ceiling!
                        boss.action = BossAction.PATROL
                        boss.attackCooldown = if (boss.phase == 3) 1.15f else 1.35f
                        val pillarXs = if (boss.phase >= 2) {
                            floatArrayOf(player.x.coerceIn(110f, w - 110f), (player.x - 230f).coerceIn(90f, w - 90f), (player.x + 230f).coerceIn(90f, w - 90f))
                        } else {
                            floatArrayOf(player.x.coerceIn(110f, w - 110f), (w - player.x).coerceIn(110f, w - 110f))
                        }
                        pillarXs.forEachIndexed { idx, px ->
                            state.lasers.add(
                                LaserBeam(
                                    isHorizontal = false,
                                    position = px,
                                    thickness = 40f,
                                    telegraphTimer = 0.78f + idx * 0.14f,
                                    activeTimer = 0.44f
                                )
                            )
                        }
                    }
                    BossAction.TELEGRAPH_SHOCKWAVE -> {
                        // Electric Scythe Spin close-range burst + twin low electric blades!
                        boss.action = BossAction.PATROL
                        boss.attackCooldown = if (boss.phase == 3) 1.05f else 1.25f
                        internal.nevanSpinTimer = 0.35f
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                        spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 22)
                        if (!player.isInvulnerable && circlesCollide(player.x, player.y, player.radius, boss.x, boss.y, 165f)) {
                            applyDamageToPlayer(1)
                        }
                        for (dir in intArrayOf(-1, 1)) {
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x + dir * 42f,
                                    y = state.groundY - 26f,
                                    vx = dir * (if (boss.phase == 3) 560f else 480f),
                                    vy = 0f,
                                    radius = 22f,
                                    fromPlayer = false,
                                    damage = 1,
                                    kind = ProjectileKind.NEVAN_BLADE
                                )
                            )
                        }
                    }
                    BossAction.TELEGRAPH_CHARGE -> {
                        // Horizontal Lightning Wall beam + teleport across opera chamber!
                        boss.action = BossAction.PATROL
                        boss.attackCooldown = if (boss.phase == 3) 1.15f else 1.35f
                        val beamY = player.y.coerceIn(820f, state.groundY - 38f)
                        state.lasers.add(
                            LaserBeam(
                                isHorizontal = true,
                                position = beamY,
                                thickness = 38f,
                                telegraphTimer = 0.85f,
                                activeTimer = 0.46f
                            )
                        )
                        val oppositeX = if (boss.x < w * 0.5f) w * 0.78f else w * 0.22f
                        nevanTeleportTo(oppositeX, state.groundY - boss.radius - 34f)
                    }
                    BossAction.TELEGRAPH_DIVE -> {
                        // Launch Vampiric Kiss Rush straight at the player!
                        boss.action = BossAction.DIVING
                        internal.nevanKissHit = false
                        internal.nevanKissTimer = 0.52f
                        val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                        internal.nevanKissVx = (cos(ang) * 940.0).toFloat()
                        internal.nevanKissVy = (sin(ang) * 940.0).toFloat()
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                    }
                    else -> {
                        boss.action = BossAction.PATROL
                        boss.attackCooldown = 1.1f
                    }
                }
            }
        }
    }

    // =========================================================================
    // LEVELS 33-35: TOP-DOWN BOMBERMAN MODE (9x9 Grid, Chain Reactions, 3 Bosses)
    // =========================================================================

    private fun bomberCellX(col: Int): Float = 50f + (col + 0.5f) * 100f
    private fun bomberCellY(row: Int): Float = 220f + (row + 0.5f) * 100f
    private fun bomberToCol(x: Float): Int = ((x - 50f) / 100f).toInt().coerceIn(0, 8)
    private fun bomberToRow(y: Float): Int = ((y - 220f) / 100f).toInt().coerceIn(0, 8)
    private fun bomberIdx(col: Int, row: Int): Int = row * 9 + col

    private fun initBombermanArena() {
        val internal = state.internal
        internal.bomberBombs.clear()
        internal.bomberFlames.clear()
        internal.bomberPickups.clear()
        internal.bomberWarnCells.clear()
        internal.bomberMaxBombs = 2
        internal.bomberFlameRange = 2
        internal.bomberSpeedLevel = 0
        internal.bomberPlaceCooldown = 0f
        internal.bomberBossDirX = -1
        internal.bomberBossDirY = 0
        internal.bomberBossMoveTimer = 0f
        internal.bomberBossAttackIndex = 0
        internal.bomberTelegraphRow = -1
        internal.bomberTelegraphCol = -1
        internal.bomberTelegraphTimer = 0f
        internal.bomberWarnTimer = 0f
        internal.bomberBossInvulnTimer = 0f
        internal.bomberFireWasDown = false

        for (i in 0 until 81) internal.bomberGrid[i] = 0

        // Classic Bomberman indestructible pillars at even intersections (leaving center (4,4) open!)
        for (r in 0 until 9) {
            for (c in 0 until 9) {
                if (c % 2 == 1 && r % 2 == 1 && !(c == 4 && r == 4)) {
                    internal.bomberGrid[bomberIdx(c, r)] = 1
                }
            }
        }

        // Deterministic destructible crates (keeping player spawn bottom-left & boss spawn top-right clear!)
        val seed = level.bomberVariant * 17 + 5
        for (r in 0 until 9) {
            for (c in 0 until 9) {
                val idx = bomberIdx(c, r)
                if (internal.bomberGrid[idx] != 0) continue
                val nearPlayer = (c <= 2 && r >= 6)
                val nearBoss = (c >= 6 && r <= 2) || (c == 4 && r == 4)
                if (nearPlayer || nearBoss) continue
                if (((c * 7 + r * 13 + seed) % 5) < 3) {
                    internal.bomberGrid[idx] = 2
                }
            }
        }

        state.player.x = bomberCellX(0)
        state.player.y = bomberCellY(8)
        state.player.vx = 0f
        state.player.vy = 0f
        state.boss.x = bomberCellX(8)
        state.boss.y = bomberCellY(0)
        state.boss.attackCooldown = 1.8f
    }

    private fun bomberIsSolidFor(col: Int, row: Int, passCrates: Boolean): Boolean {
        if (col !in 0..8 || row !in 0..8) return true
        val cell = state.internal.bomberGrid[bomberIdx(col, row)]
        if (cell == 1) return true
        if (cell == 2 && !passCrates) return true
        return false
    }

    private fun bomberCellHasBlockingBomb(col: Int, row: Int, curX: Float, curY: Float, half: Float): Boolean {
        val bomb = state.internal.bomberBombs.firstOrNull { it.col == col && it.row == row } ?: return false
        // Walk-off rule: if entity is ALREADY overlapping this bomb's cell, allow walking OUT of it!
        val bLeft = 50f + bomb.col * 100f
        val bRight = bLeft + 100f
        val bTop = 220f + bomb.row * 100f
        val bBottom = bTop + 100f
        val alreadyInside = (curX + half > bLeft + 4f && curX - half < bRight - 4f && curY + half > bTop + 4f && curY - half < bBottom - 4f)
        return !alreadyInside
    }

    private fun bomberCanStandAt(
        nx: Float,
        ny: Float,
        half: Float,
        passCrates: Boolean,
        curX: Float = nx,
        curY: Float = ny,
        checkBombs: Boolean = true
    ): Boolean {
        val left = nx - half
        val right = nx + half
        val top = ny - half
        val bottom = ny + half
        if (left < 52f || right > 948f || top < 222f || bottom > 1118f) return false
        val c0 = bomberToCol(left)
        val c1 = bomberToCol(right)
        val r0 = bomberToRow(top)
        val r1 = bomberToRow(bottom)
        for (r in r0..r1) {
            for (c in c0..c1) {
                if (bomberIsSolidFor(c, r, passCrates)) return false
                if (checkBombs && bomberCellHasBlockingBomb(c, r, curX, curY, half)) return false
            }
        }
        return true
    }

    private fun updateBombermanFrame(dt: Float) {
        val player = state.player
        val boss = state.boss
        val internal = state.internal

        if (player.invulnerableTimer > 0f) player.invulnerableTimer = max(0f, player.invulnerableTimer - dt)
        if (boss.hitFlashTimer > 0f) boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        if (internal.bomberPlaceCooldown > 0f) internal.bomberPlaceCooldown = max(0f, internal.bomberPlaceCooldown - dt)
        if (internal.bomberBossInvulnTimer > 0f) internal.bomberBossInvulnTimer = max(0f, internal.bomberBossInvulnTimer - dt)

        // 1. Butter-Smooth 2D Top-Down Bomberman Movement (normalized vector, independent X/Y slide + corner-assist)
        val jx = state.joystickX
        val jy = state.joystickY
        val mag = hypot(jx, jy)
        val speed = 320f + internal.bomberSpeedLevel * 45f
        val half = 22f
        if (mag > 0.12f) {
            val scale = min(1f, mag) / mag
            val dx = jx * scale * speed * dt
            val dy = jy * scale * speed * dt
            val startX = player.x
            val startY = player.y

            if (abs(dx) > 0.01f) {
                val dir = if (dx > 0f) 1 else -1
                val step = abs(dx)
                val targetX = player.x + dx
                if (bomberCanStandAt(targetX, player.y, half, false, player.x, player.y)) {
                    player.x = targetX
                } else {
                    // Flush wall clamp first
                    val curCol = bomberToCol(player.x)
                    val curRow = bomberToRow(player.y)
                    val wallEdgeX = if (dir > 0) 50f + (curCol + 1) * 100f - half - 1f else 50f + curCol * 100f + half + 1f
                    val clamped = if (dir > 0) min(targetX, wallEdgeX) else max(targetX, wallEdgeX)
                    if (abs(clamped - player.x) > 0.2f && bomberCanStandAt(clamped, player.y, half, false, player.x, player.y)) {
                        player.x = clamped
                    } else if (abs(dy) < step * 0.6f) {
                        // Corner-assist: slide smoothly into the nearest open row when pressing mostly horizontally
                        val aheadCol = curCol + dir
                        var bestRow = -1
                        var bestDist = 48f
                        for (r in max(0, curRow - 1)..min(8, curRow + 1)) {
                            val rowOpen = !bomberIsSolidFor(curCol, r, false) &&
                                !bomberIsSolidFor(aheadCol, r, false) &&
                                !bomberCellHasBlockingBomb(aheadCol, r, player.x, player.y, half)
                            if (rowOpen) {
                                val d = abs(bomberCellY(r) - player.y)
                                if (d < bestDist) {
                                    bestDist = d
                                    bestRow = r
                                }
                            }
                        }
                        if (bestRow >= 0 && bestDist > 1f) {
                            val slide = (bomberCellY(bestRow) - player.y).coerceIn(-step, step)
                            if (bomberCanStandAt(player.x, player.y + slide, half, false, player.x, player.y)) {
                                player.y += slide
                            }
                        }
                    }
                }
            }

            if (abs(dy) > 0.01f) {
                val dir = if (dy > 0f) 1 else -1
                val step = abs(dy)
                val targetY = player.y + dy
                if (bomberCanStandAt(player.x, targetY, half, false, player.x, player.y)) {
                    player.y = targetY
                } else {
                    val curCol = bomberToCol(player.x)
                    val curRow = bomberToRow(player.y)
                    val wallEdgeY = if (dir > 0) 220f + (curRow + 1) * 100f - half - 1f else 220f + curRow * 100f + half + 1f
                    val clamped = if (dir > 0) min(targetY, wallEdgeY) else max(targetY, wallEdgeY)
                    if (abs(clamped - player.y) > 0.2f && bomberCanStandAt(player.x, clamped, half, false, player.x, player.y)) {
                        player.y = clamped
                    } else if (abs(dx) < step * 0.6f) {
                        // Corner-assist: slide smoothly into the nearest open column when pressing mostly vertically
                        val aheadRow = curRow + dir
                        var bestCol = -1
                        var bestDist = 48f
                        for (c in max(0, curCol - 1)..min(8, curCol + 1)) {
                            val colOpen = !bomberIsSolidFor(c, curRow, false) &&
                                !bomberIsSolidFor(c, aheadRow, false) &&
                                !bomberCellHasBlockingBomb(c, aheadRow, player.x, player.y, half)
                            if (colOpen) {
                                val d = abs(bomberCellX(c) - player.x)
                                if (d < bestDist) {
                                    bestDist = d
                                    bestCol = c
                                }
                            }
                        }
                        if (bestCol >= 0 && bestDist > 1f) {
                            val slide = (bomberCellX(bestCol) - player.x).coerceIn(-step, step)
                            if (bomberCanStandAt(player.x + slide, player.y, half, false, player.x, player.y)) {
                                player.x += slide
                            }
                        }
                    }
                }
            }

            val movedX = player.x - startX
            val movedY = player.y - startY
            if (abs(movedX) > 0.05f || abs(movedY) > 0.05f) {
                player.angle = atan2(movedY, movedX)
            } else {
                player.angle = atan2(jy, jx)
            }
        }

        val pCol = bomberToCol(player.x)
        val pRow = bomberToRow(player.y)

        // 2. Edge-Triggered Single-Tap Bomb Placement (1 tap = 1 crisp bomb!)
        val fireJustPressed = state.internal.isFiring && !internal.bomberFireWasDown
        internal.bomberFireWasDown = state.internal.isFiring
        if (fireJustPressed && internal.bomberPlaceCooldown <= 0f) {
            val activePlayerBombs = internal.bomberBombs.count { it.fromPlayer }
            val cellHasBomb = internal.bomberBombs.any { it.col == pCol && it.row == pRow }
            if (activePlayerBombs < internal.bomberMaxBombs && !cellHasBomb) {
                internal.bomberBombs.add(
                    BomberBomb(
                        col = pCol,
                        row = pRow,
                        fuse = 2.0f,
                        range = internal.bomberFlameRange,
                        fromPlayer = true
                    )
                )
                internal.bomberPlaceCooldown = 0.14f
                emitSound(GameSoundEvent.PLAYER_SHOT)
            }
        }

        // 3. Collect Bomberman Pickups!
        val pickupIt = internal.bomberPickups.iterator()
        while (pickupIt.hasNext()) {
            val pk = pickupIt.next()
            if (pk.col == pCol && pk.row == pRow) {
                pickupIt.remove()
                emitSound(GameSoundEvent.PICKUP)
                spawnHitParticles(bomberCellX(pk.col), bomberCellY(pk.row), color = COLOR_VICTORY_SPARK, count = 14)
                when (pk.kind) {
                    0 -> internal.bomberMaxBombs = min(5, internal.bomberMaxBombs + 1)
                    1 -> internal.bomberFlameRange = min(5, internal.bomberFlameRange + 1)
                    2 -> internal.bomberSpeedLevel = min(3, internal.bomberSpeedLevel + 1)
                    3 -> player.hp = min(player.maxHp, player.hp + 1)
                }
            }
        }

        // 4. Tick & Remove Expired Flames FIRST (guaranteed cleanup every single frame!)
        for (f in internal.bomberFlames) {
            f.timer -= dt
        }
        internal.bomberFlames.removeAll { it.timer <= 0f }

        // 5. Tick Bomb Fuses & Detonate!
        val exploding = mutableListOf<BomberBomb>()
        for (bomb in internal.bomberBombs) {
            bomb.fuse -= dt
            if (bomb.fuse <= 0f) {
                exploding.add(bomb)
            }
        }
        if (exploding.isNotEmpty()) {
            internal.bomberBombs.removeAll { it.fuse <= 0f }
            for (b in exploding) {
                detonateBomberBomb(b)
            }
        }

        // 6. Update Boss AI (3 distinct variants for Levels 33, 34, 35!)
        updateBombermanBoss(dt)

        // 7. Resolve Active Flame Hits (accurate box overlap!)
        for (f in internal.bomberFlames) {
            val fx = bomberCellX(f.col)
            val fy = bomberCellY(f.row)
            if (!player.isInvulnerable && abs(player.x - fx) < 40f && abs(player.y - fy) < 40f) {
                applyDamageToPlayer(1)
                if (state.status != GameStatus.PLAYING) return
                player.invulnerableTimer = 1.35f
            }
            if (f.fromPlayer && internal.bomberBossInvulnTimer <= 0f && abs(boss.x - fx) < 58f && abs(boss.y - fy) < 58f) {
                damageBombermanBoss(28)
                if (state.status != GameStatus.PLAYING) return
            }
        }
    }

    private fun addBomberFlame(col: Int, row: Int, duration: Float, fromPlayer: Boolean) {
        val existing = state.internal.bomberFlames.firstOrNull { it.col == col && it.row == row && it.fromPlayer == fromPlayer }
        if (existing != null) {
            existing.timer = max(existing.timer, duration)
        } else {
            state.internal.bomberFlames.add(BomberFlame(col, row, duration, fromPlayer))
        }
    }

    private fun detonateBomberBomb(bomb: BomberBomb) {
        val internal = state.internal
        emitSound(GameSoundEvent.BOSS_ATTACK)
        val cx = bomberCellX(bomb.col)
        val cy = bomberCellY(bomb.row)
        spawnHitParticles(cx, cy, color = if (bomb.fromPlayer) 0xFFFFAB00.toInt() else 0xFFFF3D00.toInt(), count = 16)
        addBomberFlame(bomb.col, bomb.row, 0.36f, bomb.fromPlayer)

        val dirs = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
        for (d in dirs) {
            for (step in 1..bomb.range) {
                val nc = bomb.col + d[0] * step
                val nr = bomb.row + d[1] * step
                if (nc !in 0..8 || nr !in 0..8) break
                val idx = bomberIdx(nc, nr)
                val cell = internal.bomberGrid[idx]
                if (cell == 1) break // Solid pillar blocks blast
                addBomberFlame(nc, nr, 0.36f, bomb.fromPlayer)
                // Chain reaction on other bombs!
                for (other in internal.bomberBombs) {
                    if (other.col == nc && other.row == nr && other.fuse > 0.06f) {
                        other.fuse = 0.06f
                    }
                }
                if (cell == 2) {
                    // Destroy crate & deterministically drop a useful Bomberman power-up!
                    internal.bomberGrid[idx] = 0
                    spawnHitParticles(bomberCellX(nc), bomberCellY(nr), color = 0xFFFFD54F.toInt(), count = 10)
                    val roll = (nc * 11 + nr * 7 + level.id) % 10
                    if (roll < 4 && internal.bomberPickups.none { it.col == nc && it.row == nr }) {
                        internal.bomberPickups.add(BomberPickup(nc, nr, roll % 4))
                    }
                    break
                }
            }
        }
    }

    private fun damageBombermanBoss(amount: Int) {
        val boss = state.boss
        val internal = state.internal
        boss.hp = max(0, boss.hp - amount)
        boss.hitFlashTimer = 0.28f
        internal.bomberBossInvulnTimer = 0.65f
        emitSound(GameSoundEvent.BOSS_HIT)
        spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 20)

        if (boss.hp <= 0) {
            state.status = GameStatus.VICTORY
            state.endStateCooldown = END_STATE_COOLDOWN
            internal.bomberBombs.clear()
            internal.bomberFlames.clear()
            internal.bomberWarnCells.clear()
            emitSound(GameSoundEvent.VICTORY)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 30)
            return
        }

        // Phase transitions per variant
        if (boss.phase == 1 && boss.hpRatio <= 0.55f) {
            boss.phase = 2
            state.phaseFlashTimer = 0.55f
            emitSound(GameSoundEvent.BOSS_CHARGE)
            if (level.bomberVariant == 2) {
                // Cryo-Mech freezes 4 new ice crates around the arena in Phase 2!
                val spots = arrayOf(intArrayOf(4, 2), intArrayOf(4, 6), intArrayOf(2, 4), intArrayOf(6, 4))
                val pCol = bomberToCol(state.player.x)
                val pRow = bomberToRow(state.player.y)
                for (s in spots) {
                    if (internal.bomberGrid[bomberIdx(s[0], s[1])] == 0 && !(s[0] == pCol && s[1] == pRow)) {
                        internal.bomberGrid[bomberIdx(s[0], s[1])] = 2
                    }
                }
            }
        } else if (level.bomberVariant == 3 && boss.phase == 2 && boss.hpRatio <= 0.30f) {
            boss.phase = 3
            state.phaseFlashTimer = 0.65f
            emitSound(GameSoundEvent.BOSS_CHARGE)
        }

        // Variant 3 (Ombra del Labirinto) teleports to an open far corner when damaged!
        if (level.bomberVariant == 3) {
            val candidates = arrayOf(intArrayOf(0, 0), intArrayOf(8, 0), intArrayOf(8, 8), intArrayOf(4, 4))
            val best = candidates.maxByOrNull { abs(bomberCellX(it[0]) - state.player.x) + abs(bomberCellY(it[1]) - state.player.y) }
            if (best != null) {
                spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 16)
                boss.x = bomberCellX(best[0])
                boss.y = bomberCellY(best[1])
                emitSound(GameSoundEvent.BOSS_VANISH)
            }
        }
    }

    private fun updateBombermanBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val passCrates = (level.bomberVariant == 3)
        val speed = level.bossBaseSpeed * (if (boss.phase >= 2) 1.20f else 1.0f)
        val step = speed * dt

        // Smooth corridor movement (turns ONLY at cell centers or when hitting an obstacle — never snaps mid-tile!)
        internal.bomberBossMoveTimer = max(0f, internal.bomberBossMoveTimer - dt)
        val stepX = internal.bomberBossDirX * step
        val stepY = internal.bomberBossDirY * step
        val moved = (stepX != 0f || stepY != 0f) &&
            bomberCanStandAt(boss.x + stepX, boss.y + stepY, 32f, passCrates, boss.x, boss.y, checkBombs = true)
        if (moved) {
            boss.x += stepX
            boss.y += stepY
        }

        val bCol = bomberToCol(boss.x)
        val bRow = bomberToRow(boss.y)
        val centerX = bomberCellX(bCol)
        val centerY = bomberCellY(bRow)
        val nearCenter = abs(boss.x - centerX) <= step + 3f && abs(boss.y - centerY) <= step + 3f

        if (!moved || (nearCenter && internal.bomberBossMoveTimer <= 0f)) {
            if (nearCenter) {
                boss.x = centerX
                boss.y = centerY
            }
            internal.bomberBossMoveTimer = if (level.bomberVariant == 2) 1.25f else 0.75f
            val dirs = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
            val valid = dirs.filter {
                !bomberIsSolidFor(bCol + it[0], bRow + it[1], passCrates) &&
                    !bomberCellHasBlockingBomb(bCol + it[0], bRow + it[1], boss.x, boss.y, 32f)
            }
            if (valid.isNotEmpty()) {
                val chosen = if ((internal.bomberBossAttackIndex % 2) == 0) {
                    valid.minByOrNull {
                        abs(bomberCellX(bCol + it[0]) - player.x) + abs(bomberCellY(bRow + it[1]) - player.y)
                    } ?: valid[0]
                } else {
                    valid[(internal.bomberBossAttackIndex + bCol + bRow) % valid.size]
                }
                internal.bomberBossDirX = chosen[0]
                internal.bomberBossDirY = chosen[1]
            } else {
                internal.bomberBossDirX = 0
                internal.bomberBossDirY = 0
            }
        }

        // Variant 2 (Cryo-Mech): Row/Column Ice Beam telegraph -> fire!
        if (internal.bomberTelegraphTimer > 0f) {
            internal.bomberTelegraphTimer -= dt
            if (internal.bomberTelegraphTimer <= 0f) {
                emitSound(GameSoundEvent.LASER_FIRE)
                if (internal.bomberTelegraphRow in 0..8) {
                    for (c in 0..8) {
                        if (internal.bomberGrid[bomberIdx(c, internal.bomberTelegraphRow)] != 1) {
                            internal.bomberFlames.add(BomberFlame(c, internal.bomberTelegraphRow, 0.48f, fromPlayer = false))
                        }
                    }
                }
                if (internal.bomberTelegraphCol in 0..8) {
                    for (r in 0..8) {
                        if (internal.bomberGrid[bomberIdx(internal.bomberTelegraphCol, r)] != 1) {
                            internal.bomberFlames.add(BomberFlame(internal.bomberTelegraphCol, r, 0.48f, fromPlayer = false))
                        }
                    }
                }
                internal.bomberTelegraphRow = -1
                internal.bomberTelegraphCol = -1
            }
        }

        // Variant 3 (Ombra del Labirinto): Checkerboard Neon Warning Cells -> erupt!
        if (internal.bomberWarnTimer > 0f) {
            internal.bomberWarnTimer -= dt
            if (internal.bomberWarnTimer <= 0f) {
                emitSound(GameSoundEvent.BOSS_ATTACK)
                for (cellIdx in internal.bomberWarnCells) {
                    internal.bomberFlames.add(BomberFlame(cellIdx % 9, cellIdx / 9, 0.46f, fromPlayer = false))
                }
                internal.bomberWarnCells.clear()
            }
        }

        // Boss Attack Cooldown per Variant
        boss.attackCooldown -= dt
        if (boss.attackCooldown <= 0f) {
            internal.bomberBossAttackIndex += 1
            boss.attackCooldown = if (boss.phase >= 2) level.bossEnragedAttackInterval else level.bossAttackInterval
            when (level.bomberVariant) {
                1 -> {
                    // Re Pyro-Bomb: drops Red Boss Bombs (range 2 -> 3 in Phase 2!)
                    val range = if (boss.phase >= 2) 3 else 2
                    if (internal.bomberBombs.none { it.col == bCol && it.row == bRow }) {
                        internal.bomberBombs.add(BomberBomb(bCol, bRow, 2.15f, range, fromPlayer = false))
                        emitSound(GameSoundEvent.BOSS_CHARGE)
                    }
                }
                2 -> {
                    // Cryo-Mech: alternates Ice Mines & Row/Col Cryo Beams!
                    if (internal.bomberBossAttackIndex % 2 == 0) {
                        internal.bomberTelegraphRow = bRow
                        internal.bomberTelegraphCol = if (boss.phase >= 2) bCol else -1
                        internal.bomberTelegraphTimer = 0.95f
                        emitSound(GameSoundEvent.BOSS_CHARGE)
                    } else if (internal.bomberBombs.none { it.col == bCol && it.row == bRow }) {
                        internal.bomberBombs.add(BomberBomb(bCol, bRow, 2.10f, 3, fromPlayer = false))
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                    }
                }
                else -> {
                    // Ombra del Labirinto: Spectral Bombs + Checkerboard Neon Explosions in Phase 2/3!
                    if (boss.phase >= 2 && internal.bomberBossAttackIndex % 2 == 0) {
                        internal.bomberWarnCells.clear()
                        val parity = internal.bomberBossAttackIndex % 2
                        for (r in 0..8) {
                            for (c in 0..8) {
                                if (internal.bomberGrid[bomberIdx(c, r)] != 1 && ((c + r) % 2 == parity) && ((c * 3 + r) % 3 == 0)) {
                                    internal.bomberWarnCells.add(bomberIdx(c, r))
                                }
                            }
                        }
                        internal.bomberWarnTimer = 1.20f
                        emitSound(GameSoundEvent.BOSS_CHARGE)
                    } else if (internal.bomberBombs.none { it.col == bCol && it.row == bRow }) {
                        internal.bomberBombs.add(BomberBomb(bCol, bRow, 1.95f, if (boss.phase == 3) 4 else 3, fromPlayer = false))
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                    }
                }
            }
        }
    }

    // ==================== LEVEL 36: QIX (ARCADE TERRITORY CONQUEST) ====================

    private fun qixIdx(col: Int, row: Int): Int = row * 45 + col
    private fun qixCellX(col: Int): Float = 50f + (col + 0.5f) * 20f
    private fun qixCellY(row: Int): Float = 220f + (row + 0.5f) * 20f
    private fun qixToCol(x: Float): Int = ((x - 50f) / 20f).toInt().coerceIn(0, 44)
    private fun qixToRow(y: Float): Int = ((y - 220f) / 20f).toInt().coerceIn(0, 44)

    private fun qixIsPerimeter(col: Int, row: Int): Boolean {
        val grid = state.internal.qixGrid
        if (col !in 0..44 || row !in 0..44) return false
        if (grid[qixIdx(col, row)] != 1) return false
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dc == 0 && dr == 0) continue
                val nc = col + dc
                val nr = row + dr
                if (nc in 0..44 && nr in 0..44 && grid[qixIdx(nc, nr)] == 0) return true
            }
        }
        return false
    }

    private fun initQixArena() {
        val internal = state.internal
        internal.qixTrail.clear()
        internal.qixSparx.clear()
        internal.qixHistory.clear()
        for (r in 0..44) {
            for (c in 0..44) {
                internal.qixGrid[qixIdx(c, r)] = if (c == 0 || c == 44 || r == 0 || r == 44) 1 else 0
            }
        }
        internal.qixCol = 22
        internal.qixRow = 44
        internal.qixStartCol = 22
        internal.qixStartRow = 44
        internal.qixMoveAcc = 0f
        internal.qixDrawing = false
        internal.qixSlowDraw = false
        internal.qixClaimedRatio = 0f
        internal.qixStallTimer = 0f
        internal.qixFuseIndex = -1
        internal.qixVx = 215f
        internal.qixVy = 170f
        internal.qixAngle = 0f
        internal.qixDirTimer = 1.1f
        internal.qixHistoryTimer = 0f

        state.player.x = qixCellX(22)
        state.player.y = qixCellY(44)
        state.player.vx = 0f
        state.player.vy = 0f
        state.boss.x = qixCellX(22)
        state.boss.y = qixCellY(18)

        // Two Sparx patrolling clockwise & counter-clockwise from top center
        internal.qixSparx.add(QixSparx(col = 22, row = 0, dirCol = 1, dirRow = 0, speed = 13.5f))
        internal.qixSparx.add(QixSparx(col = 22, row = 0, dirCol = -1, dirRow = 0, speed = 13.5f))
    }

    private fun qixAbortTrail(damagePlayer: Boolean) {
        val internal = state.internal
        for (idx in internal.qixTrail) {
            if (internal.qixGrid[idx] == 2) {
                internal.qixGrid[idx] = 0
            }
        }
        internal.qixTrail.clear()
        internal.qixDrawing = false
        internal.qixStallTimer = 0f
        internal.qixFuseIndex = -1
        internal.qixCol = internal.qixStartCol
        internal.qixRow = internal.qixStartRow
        state.player.x = qixCellX(internal.qixCol)
        state.player.y = qixCellY(internal.qixRow)
        if (damagePlayer && !state.player.isInvulnerable) {
            applyDamageToPlayer(1)
            if (state.status == GameStatus.PLAYING) {
                state.player.invulnerableTimer = 1.35f
            }
        }
    }

    private fun qixFinishClaim() {
        val internal = state.internal
        val boss = state.boss
        // 1. Convert trail cells (2) into claimed border (1)
        val trailCount = internal.qixTrail.size
        for (idx in internal.qixTrail) {
            internal.qixGrid[idx] = 1
        }
        internal.qixTrail.clear()
        internal.qixDrawing = false
        internal.qixStallTimer = 0f
        internal.qixFuseIndex = -1

        // 2. Flood-fill BFS from the Qix's current open cell to find cells STILL owned by Qix
        val visited = BooleanArray(45 * 45)
        val queue = IntArray(45 * 45)
        var qHead = 0
        var qTail = 0
        val startC = qixToCol(boss.x)
        val startR = qixToRow(boss.y)

        fun enqueueIfOpen(c: Int, r: Int) {
            if (c !in 1..43 || r !in 1..43) return
            val i = qixIdx(c, r)
            if (!visited[i] && internal.qixGrid[i] == 0) {
                visited[i] = true
                queue[qTail++] = i
            }
        }

        enqueueIfOpen(startC, startR)
        // If Qix is on a newly claimed cell, search nearest open cell
        if (qTail == 0) {
            var found = false
            for (rad in 1..44) {
                if (found) break
                for (dr in -rad..rad) {
                    if (found) break
                    for (dc in -rad..rad) {
                        val nc = startC + dc
                        val nr = startR + dr
                        if (nc in 1..43 && nr in 1..43 && internal.qixGrid[qixIdx(nc, nr)] == 0) {
                            enqueueIfOpen(nc, nr)
                            boss.x = qixCellX(nc)
                            boss.y = qixCellY(nr)
                            found = true
                            break
                        }
                    }
                }
            }
        }

        while (qHead < qTail) {
            val cur = queue[qHead++]
            val cc = cur % 45
            val cr = cur / 45
            enqueueIfOpen(cc + 1, cr)
            enqueueIfOpen(cc - 1, cr)
            enqueueIfOpen(cc, cr + 1)
            enqueueIfOpen(cc, cr - 1)
        }

        // 3. Fill all unreachable open cells as claimed (1)!
        var newlyFilled = 0
        var totalClaimedInterior = 0
        for (r in 1..43) {
            for (c in 1..43) {
                val i = qixIdx(c, r)
                if (internal.qixGrid[i] == 0 && !visited[i]) {
                    internal.qixGrid[i] = 1
                    newlyFilled++
                }
                if (internal.qixGrid[i] == 1) {
                    totalClaimedInterior++
                }
            }
        }

        val totalInterior = 43f * 43f
        val newRatio = (totalClaimedInterior / totalInterior).coerceIn(0f, 1f)
        val deltaRatio = max(0f, newRatio - internal.qixClaimedRatio)
        internal.qixClaimedRatio = newRatio

        // Slow draw awards 1.5x damage to Qix (classic Risk/Reward!)
        val mult = if (internal.qixSlowDraw) 1.5f else 1.0f
        val dmg = max(if (newlyFilled + trailCount > 0) 2 else 0, ((deltaRatio / 0.75f) * boss.maxHp * mult).toInt())
        if (dmg > 0) {
            boss.hp = max(0, boss.hp - dmg)
            boss.hitFlashTimer = 0.28f
            emitSound(GameSoundEvent.BOSS_HIT)
            spawnHitParticles(state.player.x, state.player.y, color = if (internal.qixSlowDraw) COLOR_VICTORY_SPARK else 0xFF00E5FF.toInt(), count = 18)
        }

        if (boss.phase == 1 && (boss.hpRatio <= 0.55f || newRatio >= 0.40f)) {
            boss.phase = 2
            state.phaseFlashTimer = 0.55f
            emitSound(GameSoundEvent.BOSS_CHARGE)
            if (internal.qixSparx.size < 3) {
                internal.qixSparx.add(QixSparx(col = 0, row = 22, dirCol = 0, dirRow = 1, speed = 16.5f))
            }
        }

        if (boss.hp <= 0 || newRatio >= 0.75f) {
            boss.hp = 0
            state.status = GameStatus.VICTORY
            state.endStateCooldown = END_STATE_COOLDOWN
            emitSound(GameSoundEvent.VICTORY)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 34)
        }
    }

    private fun updateQixFrame(dt: Float) {
        val player = state.player
        val boss = state.boss
        val internal = state.internal
        if (player.invulnerableTimer > 0f) player.invulnerableTimer = max(0f, player.invulnerableTimer - dt)
        if (boss.hitFlashTimer > 0f) boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)

        // Action button = SLOW DRAW (golden trail, 1.5x damage!)
        internal.qixSlowDraw = internal.isFiring

        // 1. Grid-accurate 4-way movement on safe perimeter & into open arena
        val jx = state.joystickX
        val jy = state.joystickY
        val hasInput = abs(jx) > 0.18f || abs(jy) > 0.18f
        var moveDirC = 0
        var moveDirR = 0
        if (hasInput) {
            if (abs(jx) >= abs(jy)) {
                moveDirC = if (jx > 0f) 1 else -1
            } else {
                moveDirR = if (jy > 0f) 1 else -1
            }
        }

        val cellsPerSec = if (internal.qixDrawing && internal.qixSlowDraw) 13.5f else 22.5f
        var movedThisFrame = false
        if (hasInput) {
            internal.qixMoveAcc += cellsPerSec * dt
            while (internal.qixMoveAcc >= 1f) {
                val nc = internal.qixCol + moveDirC
                val nr = internal.qixRow + moveDirR
                if (nc !in 0..44 || nr !in 0..44) {
                    internal.qixMoveAcc = 0f
                    break
                }
                val cell = internal.qixGrid[qixIdx(nc, nr)]
                if (!internal.qixDrawing) {
                    if (cell == 1 && qixIsPerimeter(nc, nr)) {
                        internal.qixCol = nc
                        internal.qixRow = nr
                        internal.qixMoveAcc -= 1f
                        movedThisFrame = true
                    } else if (cell == 0) {
                        // Launch into open space & begin Stix trail!
                        internal.qixDrawing = true
                        internal.qixStartCol = internal.qixCol
                        internal.qixStartRow = internal.qixRow
                        internal.qixTrail.clear()
                        internal.qixStallTimer = 0f
                        internal.qixFuseIndex = -1
                        internal.qixCol = nc
                        internal.qixRow = nr
                        val idx = qixIdx(nc, nr)
                        internal.qixGrid[idx] = 2
                        internal.qixTrail.add(idx)
                        internal.qixMoveAcc -= 1f
                        movedThisFrame = true
                        emitSound(GameSoundEvent.PLAYER_SHOT)
                    } else {
                        internal.qixMoveAcc = 0f
                        break
                    }
                } else {
                    if (cell == 0) {
                        internal.qixCol = nc
                        internal.qixRow = nr
                        val idx = qixIdx(nc, nr)
                        internal.qixGrid[idx] = 2
                        internal.qixTrail.add(idx)
                        internal.qixMoveAcc -= 1f
                        movedThisFrame = true
                    } else if (cell == 1) {
                        // Reconnected to safe territory -> claim enclosed area!
                        internal.qixCol = nc
                        internal.qixRow = nr
                        internal.qixMoveAcc = 0f
                        movedThisFrame = true
                        qixFinishClaim()
                        if (state.status != GameStatus.PLAYING) return
                        break
                    } else {
                        // Cannot cross own trail (cell == 2)
                        internal.qixMoveAcc = 0f
                        break
                    }
                }
            }
        } else {
            internal.qixMoveAcc = 0f
        }

        player.x = qixCellX(internal.qixCol)
        player.y = qixCellY(internal.qixRow)

        // 2. Classic Qix Fuse: stalling while drawing ignites a fuse along the trail!
        if (internal.qixDrawing) {
            if (movedThisFrame) {
                internal.qixStallTimer = 0f
                internal.qixFuseIndex = -1
            } else {
                internal.qixStallTimer += dt
                if (internal.qixStallTimer >= 0.65f && internal.qixTrail.isNotEmpty()) {
                    val fuseStep = ((internal.qixStallTimer - 0.65f) * 14f).toInt()
                    internal.qixFuseIndex = min(internal.qixTrail.size - 1, fuseStep)
                    if (fuseStep >= internal.qixTrail.size) {
                        spawnHitParticles(player.x, player.y, color = 0xFFFF3D00.toInt(), count = 16)
                        qixAbortTrail(damagePlayer = true)
                        if (state.status != GameStatus.PLAYING) return
                    }
                }
            }
        }

        // 3. Qix Boss erratic bouncing movement inside open space (cell == 0)
        val qixSpeed = level.bossBaseSpeed * (if (boss.phase >= 2) 1.28f else 1.0f)
        internal.qixDirTimer -= dt
        if (internal.qixDirTimer <= 0f) {
            internal.qixDirTimer = if (boss.phase >= 2) 0.75f else 1.10f
            val turn = sin(state.elapsedTime * 5.7f + boss.x * 0.01f) * 1.15f
            val curAng = atan2(internal.qixVy, internal.qixVx) + turn
            internal.qixVx = cos(curAng) * qixSpeed
            internal.qixVy = sin(curAng) * qixSpeed
        }
        internal.qixAngle += dt * (if (boss.phase >= 2) 5.2f else 3.4f)

        val nx = boss.x + internal.qixVx * dt
        val ny = boss.y + internal.qixVy * dt
        val nColX = qixToCol(nx)
        val curR = qixToRow(boss.y)
        if (nColX !in 1..43 || internal.qixGrid[qixIdx(nColX, curR)] == 1) {
            internal.qixVx = -internal.qixVx
        } else {
            boss.x = nx
        }
        val curC = qixToCol(boss.x)
        val nRowY = qixToRow(ny)
        if (nRowY !in 1..43 || internal.qixGrid[qixIdx(curC, nRowY)] == 1) {
            internal.qixVy = -internal.qixVy
        } else {
            boss.y = ny
        }

        // Record Qix neon ribbon history (6 line segments: x1,y1,x2,y2 per entry = 24 floats)
        internal.qixHistoryTimer -= dt
        if (internal.qixHistoryTimer <= 0f) {
            internal.qixHistoryTimer = 0.045f
            val span = if (boss.phase >= 2) 64f else 54f
            val x1 = boss.x + cos(internal.qixAngle) * span
            val y1 = boss.y + sin(internal.qixAngle) * span
            val x2 = boss.x - cos(internal.qixAngle * 0.8f) * span
            val y2 = boss.y - sin(internal.qixAngle * 0.8f) * span
            internal.qixHistory.add(x1)
            internal.qixHistory.add(y1)
            internal.qixHistory.add(x2)
            internal.qixHistory.add(y2)
            while (internal.qixHistory.size > 28) {
                internal.qixHistory.removeAt(0)
            }
        }

        // Check if Qix hits active Stix trail or drawing player!
        if (internal.qixDrawing) {
            val hitDistSq = 36f * 36f
            var hitTrail = false
            for (idx in internal.qixTrail) {
                val tx = qixCellX(idx % 45)
                val ty = qixCellY(idx / 45)
                val dx = boss.x - tx
                val dy = boss.y - ty
                if (dx * dx + dy * dy < hitDistSq) {
                    hitTrail = true
                    break
                }
            }
            if (hitTrail) {
                spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 20)
                qixAbortTrail(damagePlayer = true)
                if (state.status != GameStatus.PLAYING) return
            }
        }

        // 4. Sparx patrolling along safe perimeter
        for (sp in internal.qixSparx) {
            sp.moveAcc += sp.speed * (if (boss.phase >= 2) 1.2f else 1.0f) * dt
            while (sp.moveAcc >= 1f) {
                sp.moveAcc -= 1f
                // Try continuing forward, then turning left/right, then reversing along perimeter
                val candidates = arrayOf(
                    intArrayOf(sp.dirCol, sp.dirRow),
                    intArrayOf(-sp.dirRow, sp.dirCol),
                    intArrayOf(sp.dirRow, -sp.dirCol),
                    intArrayOf(-sp.dirCol, -sp.dirRow)
                )
                for (cand in candidates) {
                    val tc = sp.col + cand[0]
                    val tr = sp.row + cand[1]
                    if (qixIsPerimeter(tc, tr)) {
                        sp.col = tc
                        sp.row = tr
                        sp.dirCol = cand[0]
                        sp.dirRow = cand[1]
                        break
                    }
                }
            }
            if (!internal.qixDrawing && !player.isInvulnerable) {
                val sx = qixCellX(sp.col)
                val sy = qixCellY(sp.row)
                if (hypot(player.x - sx, player.y - sy) < 26f) {
                    applyDamageToPlayer(1)
                    if (state.status != GameStatus.PLAYING) return
                    player.invulnerableTimer = 1.35f
                }
            }
        }
    }

    // ==================== LEVEL 37: MR. DO! (TUNNEL DIGGER + FALLING APPLES + POWER BALL) ====================

    private fun mrDoIdx(col: Int, row: Int): Int = row * 9 + col
    private fun mrDoCellX(col: Int): Float = 50f + (col + 0.5f) * 100f
    private fun mrDoCellY(row: Int): Float = 220f + (row + 0.5f) * 100f
    private fun mrDoToCol(x: Float): Int = ((x - 50f) / 100f).toInt().coerceIn(0, 8)
    private fun mrDoToRow(y: Float): Int = ((y - 220f) / 100f).toInt().coerceIn(0, 8)

    private fun initMrDoArena() {
        val internal = state.internal
        internal.mrDoApples.clear()
        internal.mrDoEnemies.clear()
        internal.mrDoBallActive = false
        internal.mrDoBallCooldown = 0f
        internal.mrDoFireWasDown = false
        internal.mrDoBossDigger = false
        internal.mrDoBossDirX = 0
        internal.mrDoBossDirY = 1
        internal.mrDoBossDirTimer = 0f
        internal.mrDoBossInvuln = 0f
        internal.mrDoSpawnTimer = 4.5f

        // Fill 9x9 garden with dirt (1), carve central vertical shaft + monster den, plant cherries (2)!
        var cherries = 0
        for (r in 0..8) {
            for (c in 0..8) {
                val isCentralShaft = (c == 4 && r in 1..8) || (r == 4 && c in 3..5)
                val isCherry = !isCentralShaft && (
                    (c in 0..1 && r in 2..3) ||
                    (c in 7..8 && r in 2..3) ||
                    (c in 0..1 && r in 6..7) ||
                    (c in 7..8 && r in 6..7) ||
                    (c in 2..3 && r == 0) ||
                    (c in 5..6 && r == 0)
                )
                internal.mrDoGrid[mrDoIdx(c, r)] = when {
                    isCentralShaft -> 0
                    isCherry -> { cherries++; 2 }
                    else -> 1
                }
            }
        }
        internal.mrDoCherriesLeft = cherries

        // 6 Giant Gravity Apples resting on dirt!
        val appleCoords = arrayOf(
            intArrayOf(1, 1), intArrayOf(7, 1),
            intArrayOf(2, 3), intArrayOf(6, 3),
            intArrayOf(2, 6), intArrayOf(6, 6)
        )
        for (ac in appleCoords) {
            internal.mrDoGrid[mrDoIdx(ac[0], ac[1])] = 0
            internal.mrDoApples.add(MrDoApple(x = mrDoCellX(ac[0]), y = mrDoCellY(ac[1])))
        }

        // Player (Mr. Do) starts at bottom of central tunnel
        state.player.x = mrDoCellX(4)
        state.player.y = mrDoCellY(8)
        state.player.angle = (-PI / 2.0).toFloat()
        // Boss (Re Digger) starts at top of central tunnel
        state.boss.x = mrDoCellX(4)
        state.boss.y = mrDoCellY(1)
        // 2 initial patrolling monsters in the den
        internal.mrDoEnemies.add(MrDoEnemy(x = mrDoCellX(3), y = mrDoCellY(4), dirX = 1, dirY = 0))
        internal.mrDoEnemies.add(MrDoEnemy(x = mrDoCellX(5), y = mrDoCellY(4), dirX = -1, dirY = 0))
    }

    private fun mrDoDamageBoss(amount: Int) {
        val boss = state.boss
        val internal = state.internal
        boss.hp = max(0, boss.hp - amount)
        boss.hitFlashTimer = 0.28f
        internal.mrDoBossInvuln = 0.45f
        emitSound(GameSoundEvent.BOSS_HIT)
        spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 20)
        if (boss.hp <= 0) {
            state.status = GameStatus.VICTORY
            state.endStateCooldown = END_STATE_COOLDOWN
            emitSound(GameSoundEvent.VICTORY)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 32)
            return
        }
        if (boss.phase == 1 && boss.hpRatio <= 0.55f) {
            boss.phase = 2
            internal.mrDoBossDigger = true
            state.phaseFlashTimer = 0.55f
            emitSound(GameSoundEvent.BOSS_CHARGE)
        }
    }

    private fun updateMrDoFrame(dt: Float) {
        val player = state.player
        val boss = state.boss
        val internal = state.internal
        if (player.invulnerableTimer > 0f) player.invulnerableTimer = max(0f, player.invulnerableTimer - dt)
        if (boss.hitFlashTimer > 0f) boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        if (internal.mrDoBallCooldown > 0f) internal.mrDoBallCooldown = max(0f, internal.mrDoBallCooldown - dt)
        if (internal.mrDoBossInvuln > 0f) internal.mrDoBossInvuln = max(0f, internal.mrDoBossInvuln - dt)

        // 1. Smooth 2D Digger Movement (digs dirt & collects cherries!)
        val jx = state.joystickX
        val jy = state.joystickY
        val mag = hypot(jx, jy)
        if (mag > 0.14f) {
            val scale = min(1f, mag) / mag
            val speed = 305f
            val nx = (player.x + jx * scale * speed * dt).coerceIn(82f, 918f)
            val ny = (player.y + jy * scale * speed * dt).coerceIn(252f, 1088f)

            // Check resting apples (push horizontally if possible, otherwise block)
            var blocked = false
            for (apple in internal.mrDoApples) {
                if (apple.state == 0 && hypot(nx - apple.x, ny - apple.y) < 58f) {
                    if (abs(jx) > abs(jy)) {
                        val pushDir = if (jx > 0f) 1f else -1f
                        val pushedX = (apple.x + pushDir * 140f * dt).coerceIn(95f, 905f)
                        val ac = mrDoToCol(pushedX + pushDir * 35f)
                        val ar = mrDoToRow(apple.y)
                        if (internal.mrDoGrid[mrDoIdx(ac, ar)] == 0) {
                            apple.x = pushedX
                        } else {
                            blocked = true
                        }
                    } else {
                        blocked = true
                    }
                }
            }
            if (!blocked) {
                player.x = nx
                player.y = ny
            }
            player.angle = atan2(jy, jx)
        }

        // Dig cell under Mr. Do & collect cherries!
        val pCol = mrDoToCol(player.x)
        val pRow = mrDoToRow(player.y)
        val pCell = internal.mrDoGrid[mrDoIdx(pCol, pRow)]
        if (pCell != 0) {
            internal.mrDoGrid[mrDoIdx(pCol, pRow)] = 0
            if (pCell == 2) {
                internal.mrDoCherriesLeft = max(0, internal.mrDoCherriesLeft - 1)
                emitSound(GameSoundEvent.PICKUP)
                spawnHitParticles(mrDoCellX(pCol), mrDoCellY(pRow), color = 0xFFFF1744.toInt(), count = 12)
                mrDoDamageBoss(5)
                if (state.status != GameStatus.PLAYING) return
            }
        }

        // 2. Power Ball Throw (edge-triggered)
        val fireJustPressed = internal.isFiring && !internal.mrDoFireWasDown
        internal.mrDoFireWasDown = internal.isFiring
        if (fireJustPressed && !internal.mrDoBallActive && internal.mrDoBallCooldown <= 0f) {
            internal.mrDoBallActive = true
            internal.mrDoBallX = player.x + cos(player.angle) * 28f
            internal.mrDoBallY = player.y + sin(player.angle) * 28f
            val bSpeed = 580f
            internal.mrDoBallVx = cos(player.angle) * bSpeed
            internal.mrDoBallVy = sin(player.angle) * bSpeed
            internal.mrDoBallBounces = 0
            emitSound(GameSoundEvent.PLAYER_SHOT)
        }

        // Update Power Ball
        if (internal.mrDoBallActive) {
            val nextX = internal.mrDoBallX + internal.mrDoBallVx * dt
            val nextY = internal.mrDoBallY + internal.mrDoBallVy * dt
            val cX = mrDoToCol(nextX)
            val rCur = mrDoToRow(internal.mrDoBallY)
            if (nextX < 62f || nextX > 938f || internal.mrDoGrid[mrDoIdx(cX, rCur)] != 0) {
                internal.mrDoBallVx = -internal.mrDoBallVx
                internal.mrDoBallBounces++
            } else {
                internal.mrDoBallX = nextX
            }
            val cCur = mrDoToCol(internal.mrDoBallX)
            val rY = mrDoToRow(nextY)
            if (nextY < 232f || nextY > 1108f || internal.mrDoGrid[mrDoIdx(cCur, rY)] != 0) {
                internal.mrDoBallVy = -internal.mrDoBallVy
                internal.mrDoBallBounces++
            } else {
                internal.mrDoBallY = nextY
            }

            // Ball hits monsters
            val eIt = internal.mrDoEnemies.iterator()
            while (eIt.hasNext()) {
                val en = eIt.next()
                if (hypot(internal.mrDoBallX - en.x, internal.mrDoBallY - en.y) < 42f) {
                    eIt.remove()
                    spawnHitParticles(en.x, en.y, color = 0xFF00E5FF.toInt(), count = 14)
                    emitSound(GameSoundEvent.BOSS_HIT)
                    internal.mrDoBallActive = false
                    internal.mrDoBallCooldown = 0.25f
                    break
                }
            }
            // Ball hits Boss!
            if (internal.mrDoBallActive && internal.mrDoBossInvuln <= 0f &&
                hypot(internal.mrDoBallX - boss.x, internal.mrDoBallY - boss.y) < 56f
            ) {
                internal.mrDoBallActive = false
                internal.mrDoBallCooldown = 0.35f
                mrDoDamageBoss(22)
                if (state.status != GameStatus.PLAYING) return
            }
            if (internal.mrDoBallBounces >= 5) {
                internal.mrDoBallActive = false
                internal.mrDoBallCooldown = 0.25f
            }
        }

        // 3. Falling Apples Physics (crush monsters & Boss for MASSIVE damage!)
        val appleIt = internal.mrDoApples.iterator()
        while (appleIt.hasNext()) {
            val apple = appleIt.next()
            val ac = mrDoToCol(apple.x)
            val ar = mrDoToRow(apple.y)
            val belowRow = ar + 1
            val belowEmpty = belowRow <= 8 && internal.mrDoGrid[mrDoIdx(ac, belowRow)] == 0
            when (apple.state) {
                0 -> {
                    // Start wobbling if cell directly underneath is dug out and Mr. Do isn't right under it
                    val playerUnder = abs(player.x - apple.x) < 42f && player.y > apple.y && player.y < apple.y + 85f
                    if (belowEmpty && !playerUnder) {
                        apple.state = 1
                        apple.timer = 0.55f
                    }
                }
                1 -> {
                    apple.timer -= dt
                    if (apple.timer <= 0f) {
                        apple.state = 2
                        apple.fallDist = 0f
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                    }
                }
                2 -> {
                    val fallStep = 470f * dt
                    val nextY = apple.y + fallStep
                    val nextBottomRow = mrDoToRow(nextY + 34f)
                    val hitFloor = nextY + 34f >= 1112f || (nextBottomRow <= 8 && internal.mrDoGrid[mrDoIdx(ac, nextBottomRow)] != 0 && apple.fallDist > 70f)
                    if (!hitFloor) {
                        apple.y = nextY
                        apple.fallDist += fallStep
                        internal.mrDoGrid[mrDoIdx(ac, mrDoToRow(apple.y))] = 0

                        // Crush monsters!
                        val mIt = internal.mrDoEnemies.iterator()
                        while (mIt.hasNext()) {
                            val en = mIt.next()
                            if (hypot(apple.x - en.x, apple.y - en.y) < 52f) {
                                mIt.remove()
                                spawnHitParticles(en.x, en.y, color = 0xFFFF5252.toInt(), count = 18)
                                emitSound(GameSoundEvent.BOSS_HIT)
                            }
                        }
                        // Crush Boss for 60 MASSIVE DAMAGE!
                        if (internal.mrDoBossInvuln <= 0f && hypot(apple.x - boss.x, apple.y - boss.y) < 66f) {
                            spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 26)
                            mrDoDamageBoss(60)
                            if (state.status != GameStatus.PLAYING) return
                        }
                        // Watch out: falling apple can also bonk Mr. Do!
                        if (!player.isInvulnerable && hypot(apple.x - player.x, apple.y - player.y) < 42f) {
                            applyDamageToPlayer(1)
                            if (state.status != GameStatus.PLAYING) return
                            player.invulnerableTimer = 1.35f
                        }
                    } else {
                        if (apple.fallDist > 120f) {
                            spawnHitParticles(apple.x, apple.y, color = 0xFFFF5252.toInt(), count = 14)
                            appleIt.remove()
                        } else {
                            apple.state = 0
                        }
                    }
                }
            }
        }

        // 4. Boss (Re Digger) & Patrolling Monsters
        val bossSpeed = level.bossBaseSpeed * (if (boss.phase >= 2) 1.22f else 1.0f)
        internal.mrDoBossDirTimer -= dt
        val bStepX = internal.mrDoBossDirX * bossSpeed * dt
        val bStepY = internal.mrDoBossDirY * bossSpeed * dt
        val bNextX = (boss.x + bStepX).coerceIn(85f, 915f)
        val bNextY = (boss.y + bStepY).coerceIn(255f, 1085f)
        val bNextCell = internal.mrDoGrid[mrDoIdx(mrDoToCol(bNextX), mrDoToRow(bNextY))]
        val bossCanMove = (bNextCell == 0 || internal.mrDoBossDigger) && (bNextX != boss.x || bNextY != boss.y)
        if (bossCanMove) {
            boss.x = bNextX
            boss.y = bNextY
            if (internal.mrDoBossDigger) {
                val idx = mrDoIdx(mrDoToCol(boss.x), mrDoToRow(boss.y))
                if (internal.mrDoGrid[idx] == 1) internal.mrDoGrid[idx] = 0
            }
        }
        val bCol = mrDoToCol(boss.x)
        val bRow = mrDoToRow(boss.y)
        val nearCenter = abs(boss.x - mrDoCellX(bCol)) < 12f && abs(boss.y - mrDoCellY(bRow)) < 12f
        if (!bossCanMove || (nearCenter && internal.mrDoBossDirTimer <= 0f)) {
            internal.mrDoBossDirTimer = 0.65f
            val dirs = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
            val valid = dirs.filter {
                val nc = bCol + it[0]
                val nr = bRow + it[1]
                nc in 0..8 && nr in 0..8 && (internal.mrDoBossDigger || internal.mrDoGrid[mrDoIdx(nc, nr)] == 0)
            }
            if (valid.isNotEmpty()) {
                val best = valid.minByOrNull {
                    abs(mrDoCellX(bCol + it[0]) - player.x) + abs(mrDoCellY(bRow + it[1]) - player.y)
                } ?: valid[0]
                internal.mrDoBossDirX = best[0]
                internal.mrDoBossDirY = best[1]
            }
        }
        if (!player.isInvulnerable && hypot(player.x - boss.x, player.y - boss.y) < 52f) {
            applyDamageToPlayer(1)
            if (state.status != GameStatus.PLAYING) return
            player.invulnerableTimer = 1.35f
        }

        // Spawn reinforcements from den
        internal.mrDoSpawnTimer -= dt
        if (internal.mrDoSpawnTimer <= 0f && internal.mrDoEnemies.size < (if (boss.phase >= 2) 4 else 3)) {
            internal.mrDoSpawnTimer = if (boss.phase >= 2) 4.5f else 6.0f
            internal.mrDoEnemies.add(MrDoEnemy(x = mrDoCellX(4), y = mrDoCellY(4), dirX = 0, dirY = 1, digger = boss.phase >= 2))
        }

        for (en in internal.mrDoEnemies) {
            val eSpeed = if (en.digger) 145f else 130f
            en.dirTimer -= dt
            val ex = (en.x + en.dirX * eSpeed * dt).coerceIn(85f, 915f)
            val ey = (en.y + en.dirY * eSpeed * dt).coerceIn(255f, 1085f)
            val ec = mrDoToCol(ex)
            val er = mrDoToRow(ey)
            val canGo = (internal.mrDoGrid[mrDoIdx(ec, er)] == 0 || en.digger) && (ex != en.x || ey != en.y)
            if (canGo) {
                en.x = ex
                en.y = ey
                if (en.digger && internal.mrDoGrid[mrDoIdx(ec, er)] == 1) {
                    internal.mrDoGrid[mrDoIdx(ec, er)] = 0
                }
            }
            val curC = mrDoToCol(en.x)
            val curR = mrDoToRow(en.y)
            if (!canGo || (en.dirTimer <= 0f && abs(en.x - mrDoCellX(curC)) < 12f && abs(en.y - mrDoCellY(curR)) < 12f)) {
                en.dirTimer = 0.85f
                val dirs = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
                val valid = dirs.filter {
                    val nc = curC + it[0]
                    val nr = curR + it[1]
                    nc in 0..8 && nr in 0..8 && (en.digger || internal.mrDoGrid[mrDoIdx(nc, nr)] == 0)
                }
                if (valid.isNotEmpty()) {
                    val best = valid.minByOrNull {
                        abs(mrDoCellX(curC + it[0]) - player.x) + abs(mrDoCellY(curR + it[1]) - player.y)
                    } ?: valid[0]
                    en.dirX = best[0]
                    en.dirY = best[1]
                }
            }
            if (!player.isInvulnerable && hypot(player.x - en.x, player.y - en.y) < 42f) {
                applyDamageToPlayer(1)
                if (state.status != GameStatus.PLAYING) return
                player.invulnerableTimer = 1.35f
            }
        }
    }

    // ==================== LEVEL 38: AMIDAR (GRID PAINTER + 4-CORNER POWER + JUMP) ====================

    private fun amidarX(gx: Float): Float = 80f + gx * 140f
    private fun amidarY(gy: Float): Float = 240f + gy * 170f

    private fun initAmidarArena() {
        val internal = state.internal
        internal.amidarHSegs.fill(0)
        internal.amidarVSegs.fill(0)
        internal.amidarBoxes.fill(0)
        internal.amidarEnemies.clear()
        internal.amidarPlayerGx = 0f
        internal.amidarPlayerGy = 5f
        internal.amidarPlayerDirX = 0
        internal.amidarPlayerDirY = 0
        internal.amidarJumpsLeft = 3
        internal.amidarJumpTimer = 0f
        internal.amidarFireWasDown = false
        internal.amidarPowerTimer = 0f
        internal.amidarCornersClaimed = false
        internal.amidarBoxesFilled = 0
        internal.amidarBossInvuln = 0f

        state.player.x = amidarX(0f)
        state.player.y = amidarY(5f)
        state.boss.x = amidarX(6f)
        state.boss.y = amidarY(0f)

        // Boss (Tracer Rex) + 3 classic Amidar grid patrollers
        internal.amidarEnemies.add(AmidarEnemy(gx = 6f, gy = 0f, dirX = -1, dirY = 0, speed = 1.85f, isBoss = true))
        internal.amidarEnemies.add(AmidarEnemy(gx = 0f, gy = 0f, dirX = 1, dirY = 0, speed = 1.45f, isBoss = false))
        internal.amidarEnemies.add(AmidarEnemy(gx = 6f, gy = 5f, dirX = 0, dirY = -1, speed = 1.45f, isBoss = false))
        internal.amidarEnemies.add(AmidarEnemy(gx = 3f, gy = 2f, dirX = 1, dirY = 0, speed = 1.50f, isBoss = false))
    }

    private fun amidarDamageBoss(amount: Int) {
        val boss = state.boss
        val internal = state.internal
        boss.hp = max(0, boss.hp - amount)
        boss.hitFlashTimer = 0.25f
        internal.amidarBossInvuln = 0.55f
        emitSound(GameSoundEvent.BOSS_HIT)
        spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 18)
        if (boss.hp <= 0) {
            state.status = GameStatus.VICTORY
            state.endStateCooldown = END_STATE_COOLDOWN
            emitSound(GameSoundEvent.VICTORY)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 34)
            return
        }
        if (boss.phase == 1 && boss.hpRatio <= 0.55f) {
            boss.phase = 2
            state.phaseFlashTimer = 0.55f
            emitSound(GameSoundEvent.BOSS_CHARGE)
            if (internal.amidarEnemies.size < 5) {
                internal.amidarEnemies.add(AmidarEnemy(gx = 3f, gy = 0f, dirX = 0, dirY = 1, speed = 1.75f, isBoss = false))
            }
        }
    }

    private fun amidarCheckCompletedBoxes() {
        val internal = state.internal
        var newlyCompleted = 0
        for (r in 0..4) {
            for (c in 0..5) {
                val bIdx = r * 6 + c
                if (internal.amidarBoxes[bIdx] == 0) {
                    val top = internal.amidarHSegs[r * 6 + c] == 1
                    val bottom = internal.amidarHSegs[(r + 1) * 6 + c] == 1
                    val left = internal.amidarVSegs[r * 7 + c] == 1
                    val right = internal.amidarVSegs[r * 7 + (c + 1)] == 1
                    if (top && bottom && left && right) {
                        internal.amidarBoxes[bIdx] = 1
                        internal.amidarBoxesFilled++
                        newlyCompleted++
                        spawnHitParticles(amidarX(c + 0.5f), amidarY(r + 0.5f), color = 0xFFFFEA00.toInt(), count = 16)
                        if (internal.amidarBoxesFilled % 5 == 0) {
                            internal.amidarJumpsLeft = min(3, internal.amidarJumpsLeft + 1)
                        }
                    }
                }
            }
        }
        if (newlyCompleted > 0) {
            emitSound(GameSoundEvent.PICKUP)
            // Classic Amidar 4-Corner Power-Up!
            if (!internal.amidarCornersClaimed &&
                internal.amidarBoxes[0] == 1 &&
                internal.amidarBoxes[5] == 1 &&
                internal.amidarBoxes[24] == 1 &&
                internal.amidarBoxes[29] == 1
            ) {
                internal.amidarCornersClaimed = true
                internal.amidarPowerTimer = 7.5f
                emitSound(GameSoundEvent.BOSS_CHARGE)
            }
            amidarDamageBoss(newlyCompleted * 12)
            if (state.status == GameStatus.PLAYING && internal.amidarBoxesFilled >= 30) {
                amidarDamageBoss(state.boss.hp)
            }
        }
    }

    private fun updateAmidarFrame(dt: Float) {
        val player = state.player
        val boss = state.boss
        val internal = state.internal
        if (player.invulnerableTimer > 0f) player.invulnerableTimer = max(0f, player.invulnerableTimer - dt)
        if (boss.hitFlashTimer > 0f) boss.hitFlashTimer = max(0f, boss.hitFlashTimer - dt)
        if (internal.amidarJumpTimer > 0f) internal.amidarJumpTimer = max(0f, internal.amidarJumpTimer - dt)
        if (internal.amidarPowerTimer > 0f) internal.amidarPowerTimer = max(0f, internal.amidarPowerTimer - dt)
        if (internal.amidarBossInvuln > 0f) internal.amidarBossInvuln = max(0f, internal.amidarBossInvuln - dt)

        // 1. Amidar JUMP button (makes all enemies jump harmlessly in the air for 1.8s!)
        val fireJustPressed = internal.isFiring && !internal.amidarFireWasDown
        internal.amidarFireWasDown = internal.isFiring
        if (fireJustPressed && internal.amidarJumpsLeft > 0 && internal.amidarJumpTimer <= 0f) {
            internal.amidarJumpsLeft--
            internal.amidarJumpTimer = 1.85f
            emitSound(GameSoundEvent.JUMP)
        }

        // 2. Smooth Grid-Rail Movement with generous intersection turn-assist!
        val jx = state.joystickX
        val jy = state.joystickY
        val hasX = abs(jx) > 0.16f
        val hasY = abs(jy) > 0.16f
        val speed = 2.65f * dt
        val prevGx = internal.amidarPlayerGx
        val prevGy = internal.amidarPlayerGy

        val nearestGx = kotlin.math.round(internal.amidarPlayerGx).coerceIn(0f, 6f)
        val nearestGy = kotlin.math.round(internal.amidarPlayerGy).coerceIn(0f, 5f)
        val nearVLine = abs(internal.amidarPlayerGx - nearestGx) < 0.28f
        val nearHLine = abs(internal.amidarPlayerGy - nearestGy) < 0.28f

        var moveAxis = 0 // 1 = X, 2 = Y
        if (hasX && hasY) {
            moveAxis = if (abs(jx) >= abs(jy)) 1 else 2
        } else if (hasX) {
            moveAxis = 1
        } else if (hasY) {
            moveAxis = 2
        }

        if (moveAxis == 1) {
            if (nearHLine) {
                internal.amidarPlayerGy = nearestGy
                val dir = if (jx > 0f) 1 else -1
                internal.amidarPlayerGx = (internal.amidarPlayerGx + dir * speed).coerceIn(0f, 6f)
                player.angle = if (dir > 0) 0f else PI.toFloat()
            } else {
                // Slide smoothly toward nearest horizontal line so turning feels effortless!
                val pull = (nearestGy - internal.amidarPlayerGy).coerceIn(-speed, speed)
                internal.amidarPlayerGy = (internal.amidarPlayerGy + pull).coerceIn(0f, 5f)
            }
        } else if (moveAxis == 2) {
            if (nearVLine) {
                internal.amidarPlayerGx = nearestGx
                val dir = if (jy > 0f) 1 else -1
                internal.amidarPlayerGy = (internal.amidarPlayerGy + dir * speed).coerceIn(0f, 5f)
                player.angle = if (dir > 0) (PI / 2.0).toFloat() else (-PI / 2.0).toFloat()
            } else {
                val pull = (nearestGx - internal.amidarPlayerGx).coerceIn(-speed, speed)
                internal.amidarPlayerGx = (internal.amidarPlayerGx + pull).coerceIn(0f, 6f)
            }
        }

        // Paint traversed horizontal or vertical segments when crossing their midpoint!
        var painted = false
        if (abs(internal.amidarPlayerGy - kotlin.math.round(internal.amidarPlayerGy)) < 0.05f &&
            abs(internal.amidarPlayerGx - prevGx) > 0.001f
        ) {
            val row = kotlin.math.round(internal.amidarPlayerGy).toInt().coerceIn(0, 5)
            val lo = min(prevGx, internal.amidarPlayerGx)
            val hi = max(prevGx, internal.amidarPlayerGx)
            for (segCol in 0..5) {
                val center = segCol + 0.5f
                if (lo <= center && hi >= center && internal.amidarHSegs[row * 6 + segCol] == 0) {
                    internal.amidarHSegs[row * 6 + segCol] = 1
                    painted = true
                }
            }
        }
        if (abs(internal.amidarPlayerGx - kotlin.math.round(internal.amidarPlayerGx)) < 0.05f &&
            abs(internal.amidarPlayerGy - prevGy) > 0.001f
        ) {
            val col = kotlin.math.round(internal.amidarPlayerGx).toInt().coerceIn(0, 6)
            val lo = min(prevGy, internal.amidarPlayerGy)
            val hi = max(prevGy, internal.amidarPlayerGy)
            for (segRow in 0..4) {
                val center = segRow + 0.5f
                if (lo <= center && hi >= center && internal.amidarVSegs[segRow * 7 + col] == 0) {
                    internal.amidarVSegs[segRow * 7 + col] = 1
                    painted = true
                }
            }
        }
        if (painted) {
            amidarCheckCompletedBoxes()
            if (state.status != GameStatus.PLAYING) return
        }

        player.x = amidarX(internal.amidarPlayerGx)
        player.y = amidarY(internal.amidarPlayerGy)

        // 3. Move Amidar Boss (Tracer Rex) & Grid Patrollers smoothly between integer intersections!
        val speedMult = if (boss.phase >= 2) 1.22f else 1.0f
        for (en in internal.amidarEnemies) {
            if (en.stunnedTimer > 0f) {
                en.stunnedTimer = max(0f, en.stunnedTimer - dt)
                if (en.isBoss) {
                    boss.x = amidarX(en.gx)
                    boss.y = amidarY(en.gy)
                }
                continue
            }
            val step = en.speed * speedMult * (if (internal.amidarPowerTimer > 0f) 0.72f else 1.0f) * dt
            val prevEX = en.gx
            val prevEY = en.gy
            val nextGx = (prevEX + en.dirX * step).coerceIn(0f, 6f)
            val nextGy = (prevEY + en.dirY * step).coerceIn(0f, 5f)

            var reachedNode = false
            var nodeC = kotlin.math.round(nextGx).toInt().coerceIn(0, 6)
            var nodeR = kotlin.math.round(nextGy).toInt().coerceIn(0, 5)

            if (en.dirX > 0) {
                val targetC = (kotlin.math.floor(prevEX + 0.001f).toInt() + 1).coerceAtMost(6)
                if (nextGx >= targetC.toFloat()) {
                    reachedNode = true
                    nodeC = targetC
                    nodeR = kotlin.math.round(prevEY).toInt().coerceIn(0, 5)
                }
            } else if (en.dirX < 0) {
                val targetC = (kotlin.math.ceil(prevEX - 0.001f).toInt() - 1).coerceAtLeast(0)
                if (nextGx <= targetC.toFloat()) {
                    reachedNode = true
                    nodeC = targetC
                    nodeR = kotlin.math.round(prevEY).toInt().coerceIn(0, 5)
                }
            } else if (en.dirY > 0) {
                val targetR = (kotlin.math.floor(prevEY + 0.001f).toInt() + 1).coerceAtMost(5)
                if (nextGy >= targetR.toFloat()) {
                    reachedNode = true
                    nodeC = kotlin.math.round(prevEX).toInt().coerceIn(0, 6)
                    nodeR = targetR
                }
            } else if (en.dirY < 0) {
                val targetR = (kotlin.math.ceil(prevEY - 0.001f).toInt() - 1).coerceAtLeast(0)
                if (nextGy <= targetR.toFloat()) {
                    reachedNode = true
                    nodeC = kotlin.math.round(prevEX).toInt().coerceIn(0, 6)
                    nodeR = targetR
                }
            }

            if (reachedNode) {
                en.gx = nodeC.toFloat()
                en.gy = nodeR.toFloat()
                val dirs = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
                val valid = dirs.filter { d ->
                    val nc = nodeC + d[0]
                    val nr = nodeR + d[1]
                    nc in 0..6 && nr in 0..5 && !(d[0] == -en.dirX && d[1] == -en.dirY)
                }.ifEmpty {
                    dirs.filter { d -> (nodeC + d[0]) in 0..6 && (nodeR + d[1]) in 0..5 }
                }
                if (valid.isNotEmpty()) {
                    val chosen = if (en.isBoss) {
                        // Boss chases player (or flees during Power mode!)
                        if (internal.amidarPowerTimer > 0f) {
                            valid.maxByOrNull { abs((nodeC + it[0]) - internal.amidarPlayerGx) + abs((nodeR + it[1]) - internal.amidarPlayerGy) } ?: valid[0]
                        } else {
                            valid.minByOrNull { abs((nodeC + it[0]) - internal.amidarPlayerGx) + abs((nodeR + it[1]) - internal.amidarPlayerGy) } ?: valid[0]
                        }
                    } else {
                        // Classic Amidar deterministic turn pattern at intersections
                        valid[(nodeC * 3 + nodeR * 5 + (state.elapsedTime * 2f).toInt()) % valid.size]
                    }
                    en.dirX = chosen[0]
                    en.dirY = chosen[1]
                }
            } else {
                en.gx = nextGx
                en.gy = nextGy
            }

            val ex = amidarX(en.gx)
            val ey = amidarY(en.gy)
            if (en.isBoss) {
                boss.x = ex
                boss.y = ey
            }

            // Collision with player (harmless while JUMP is active!)
            if (internal.amidarJumpTimer <= 0f && hypot(player.x - ex, player.y - ey) < (if (en.isBoss) 52f else 42f)) {
                if (internal.amidarPowerTimer > 0f) {
                    en.stunnedTimer = 3.0f
                    spawnHitParticles(ex, ey, color = 0xFF00E5FF.toInt(), count = 18)
                    if (en.isBoss && internal.amidarBossInvuln <= 0f) {
                        amidarDamageBoss(35)
                        if (state.status != GameStatus.PLAYING) return
                    } else {
                        emitSound(GameSoundEvent.BOSS_HIT)
                    }
                } else if (!player.isInvulnerable) {
                    applyDamageToPlayer(1)
                    if (state.status != GameStatus.PLAYING) return
                    player.invulnerableTimer = 1.35f
                }
            }
        }
    }

    // ==================== LEVEL 39: SIGRID AL CONCERTO DEI MUSE ====================

    private fun enterSigridMusePhase1() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 1
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.05f
        boss.x = w * 0.76f
        boss.y = state.groundY - boss.radius
        boss.facingDir = -1
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.internal.sigridAttackIndex = 0
        state.internal.sigridHurtTimer = 0f
        state.internal.sigridTransitionTimer = 0f
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridFestivalShield = false
        state.internal.sigridSpeakersRemaining = 0
        state.internal.sigridTiredTimer = 0f
        state.internal.sigridHitsWhileStunned = 0
        state.internal.sigridPerchIndex = 0
        sigridShout("PLAY HYSTERIA!!", 2.0f)

        state.platforms.clear()
        // 3 Stage Amp decks (left, center high, right)
        state.platforms.add(MovingPlatform(x = w * 0.22f, y = 1055f, width = 210f, vx = 0f, minX = w * 0.22f, maxX = w * 0.22f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 875f, width = 225f, vx = 0f, minX = w * 0.50f, maxX = w * 0.50f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.78f, y = 1055f, width = 210f, vx = 0f, minX = w * 0.78f, maxX = w * 0.78f, spawnTimer = 0.45f))
    }

    private fun spawnSigridMuseAmps() {
        val w = state.worldWidth
        state.barriers.clear()
        state.internal.sigridFestivalShield = true
        state.internal.sigridSpeakersRemaining = 2
        state.barriers.add(CrystalBarrier(x = w * 0.20f, y = 768f, width = 60f, height = 88f, hp = 1, maxHp = 1, spawnTimer = 0.45f))
        state.barriers.add(CrystalBarrier(x = w * 0.80f, y = 768f, width = 60f, height = 88f, hp = 1, maxHp = 1, spawnTimer = 0.45f))
    }

    private fun handleSigridMuseAmpDestroyed(ax: Float, ay: Float) {
        val boss = state.boss
        state.internal.sigridSpeakersRemaining = state.barriers.count { !it.isDestroyed }
        spawnHitParticles(ax, ay, color = 0xFF00E5FF.toInt(), count = 24)
        if (state.internal.sigridSpeakersRemaining <= 0) {
            state.internal.sigridFestivalShield = false
            state.internal.sigridHitsWhileStunned = 0
            state.lasers.clear()
            state.projectiles.clear()
            boss.stunTimer = 3.8f
            boss.action = BossAction.PATROL
            boss.x = state.worldWidth * 0.50f
            boss.y = state.groundY - boss.radius
            state.phaseFlashTimer = 0.42f
            sigridShout("WHO UNPLUGGED MATT?!", 2.2f)
            emitSound(GameSoundEvent.ARMOR_BREAK)
            spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 28)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 18)
        } else {
            boss.hitFlashTimer = 0.18f
            sigridShout("LOUDER!! MORE FUZZ!!", 1.3f)
            spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 14)
        }
    }

    private fun enterSigridMusePhase2() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 2
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.15f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.65f
        state.internal.sigridTransitionTimer = 1.10f
        state.internal.sigridAttackIndex = 0
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridTiredTimer = 0f
        state.internal.sigridHitsWhileStunned = 0
        sigridShout("PLUG IN BABY!!", 2.0f)

        state.platforms.clear()
        state.platforms.add(MovingPlatform(x = w * 0.28f, y = 1080f, width = 200f, vx = 120f, minX = 150f, maxX = 415f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.72f, y = 1080f, width = 200f, vx = -120f, minX = 585f, maxX = 850f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.20f, y = 832f, width = 195f, vx = 0f, minX = w * 0.20f, maxX = w * 0.20f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.80f, y = 832f, width = 195f, vx = 0f, minX = w * 0.80f, maxX = w * 0.80f, spawnTimer = 0.55f))

        boss.x = w * 0.50f
        boss.y = 655f
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.3f)
        spawnSigridMuseAmps()
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 26)
    }

    private fun enterSigridMusePhase3() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 3
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.05f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.65f
        state.internal.sigridTransitionTimer = 1.05f
        state.internal.sigridFestivalShield = false
        state.internal.sigridSpeakersRemaining = 0
        state.internal.sigridAttackIndex = 0
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridTiredTimer = 0f
        sigridShout("KNIGHTS OF CYDONIA!!", 2.1f)

        state.platforms.clear()
        // Galloping laser-stage platforms
        state.platforms.add(MovingPlatform(x = w * 0.26f, y = 1060f, width = 200f, vx = 160f, minX = 140f, maxX = 430f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.74f, y = 1060f, width = 200f, vx = -160f, minX = 570f, maxX = 860f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 845f, width = 230f, vx = 135f, minX = 270f, maxX = 730f, spawnTimer = 0.55f))

        boss.x = w * 0.50f
        boss.y = 740f
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.25f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 28)
    }

    private fun enterSigridMusePhase4() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 4
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.0f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.70f
        state.internal.sigridTransitionTimer = 1.05f
        state.internal.sigridFestivalShield = false
        state.internal.sigridSpeakersRemaining = 0
        state.internal.sigridAttackIndex = 0
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridTiredTimer = 0f
        sigridShout("OK, I GO TO BED!!", 2.3f)

        state.platforms.clear()
        state.platforms.add(MovingPlatform(x = w * 0.20f, y = 1065f, width = 205f, vx = 0f, minX = w * 0.20f, maxX = w * 0.20f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 885f, width = 220f, vx = 130f, minX = 280f, maxX = 720f, spawnTimer = 0.50f))
        state.platforms.add(MovingPlatform(x = w * 0.80f, y = 1065f, width = 205f, vx = 0f, minX = w * 0.80f, maxX = w * 0.80f, spawnTimer = 0.45f))

        boss.x = w * 0.80f
        boss.y = state.groundY - boss.radius
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.25f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 28)
    }

    private fun updateSigridMuseBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val w = state.worldWidth
        val internal = state.internal

        if (internal.sigridHurtTimer > 0f) internal.sigridHurtTimer = max(0f, internal.sigridHurtTimer - dt)
        if (internal.sigridShoutTimer > 0f) internal.sigridShoutTimer = max(0f, internal.sigridShoutTimer - dt)

        // Phase transition freeze
        if (internal.sigridTransitionTimer > 0f) {
            internal.sigridTransitionTimer = max(0f, internal.sigridTransitionTimer - dt)
            return
        }

        // Stunned window (e.g. Muse Amps unplugged in Phase 2!)
        if (boss.isStunned) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            boss.y = min(state.groundY - boss.radius, boss.y + 420f * dt)
            if (!boss.isStunned && boss.phase == 2) {
                sigridShout("PLUG IT BACK IN!!", 1.5f)
                spawnSigridMuseAmps()
                startSigridLeapTo(w * 0.50f, 650f)
            }
            return
        }

        // Parabolic acrobatic leap between stage platforms
        if (internal.sigridLeapTimer > 0f) {
            internal.sigridLeapTimer = max(0f, internal.sigridLeapTimer - dt)
            val progress = (1f - (internal.sigridLeapTimer / 0.48f)).coerceIn(0f, 1f)
            boss.x = internal.sigridLeapStartX + (internal.sigridLeapEndX - internal.sigridLeapStartX) * progress
            val baseY = internal.sigridLeapStartY + (internal.sigridLeapEndY - internal.sigridLeapStartY) * progress
            boss.y = baseY - sin(progress * PI.toFloat()) * 170f
            boss.facingDir = if (player.x >= boss.x) 1 else -1
            if (internal.sigridLeapTimer <= 0f) {
                boss.x = internal.sigridLeapEndX
                boss.y = internal.sigridLeapEndY
                if (boss.phase == 3) {
                    // Stage Dive radial shockwave!
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 18)
                    for (dir in intArrayOf(-1, 1)) {
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + dir * 24f,
                                y = boss.y + 20f,
                                vx = dir * 470f,
                                vy = 0f,
                                radius = 15f,
                                fromPlayer = false,
                                damage = 1
                            )
                        )
                    }
                }
            }
            return
        }

        // Tired / yawn window in Phase 4 ("TOO LOUD... BED TIME!")
        if (internal.sigridTiredTimer > 0f) {
            internal.sigridTiredTimer = max(0f, internal.sigridTiredTimer - dt)
            boss.y = min(state.groundY - boss.radius, boss.y + 400f * dt)
            boss.facingDir = if (player.x >= boss.x) 1 else -1
            return
        }

        // Crowd-surfing / Mosh-pit comet dash
        if (internal.sigridSlalomTimer > 0f) {
            internal.sigridSlalomTimer = max(0f, internal.sigridSlalomTimer - dt)
            boss.x = (boss.x + boss.velocityX * dt).coerceIn(boss.radius + ARENA_PADDING, w - boss.radius - ARENA_PADDING)
            if (boss.x <= boss.radius + ARENA_PADDING + 2f || boss.x >= w - boss.radius - ARENA_PADDING - 2f) {
                boss.velocityX = -boss.velocityX
            }
            boss.facingDir = if (boss.velocityX >= 0f) 1 else -1
            if (((state.elapsedTime * 18f).toInt() % 3) == 0 && state.projectiles.size < 18) {
                state.projectiles.add(
                    Projectile(
                        x = boss.x,
                        y = boss.y,
                        vx = -boss.facingDir * 90f,
                        vy = 230f,
                        radius = 12f,
                        fromPlayer = false,
                        damage = 1
                    )
                )
            }
            if (!player.isInvulnerable && circlesCollide(player.x, player.y, player.radius * 0.85f, boss.x, boss.y, boss.radius * 0.85f)) {
                applyDamageToPlayer(1)
                if (state.status != GameStatus.PLAYING) return
                player.invulnerableTimer = 1.2f
            }
            return
        }

        boss.facingDir = if (player.x >= boss.x) 1 else -1
        boss.attackCooldown -= dt

        when (boss.phase) {
            1 -> {
                // PHASE 1: HYSTERIA — driving bass waves, LED bracelet fans & crowd-surfing leaps!
                val targetX = if (player.x < w * 0.5f) w * 0.78f else w * 0.22f
                val dx = targetX - boss.x
                boss.x += dx.coerceIn(-210f * dt, 210f * dt)
                boss.y = state.groundY - boss.radius
                if (boss.attackCooldown <= 0f) {
                    val idx = internal.sigridAttackIndex++ % 3
                    when (idx) {
                        0 -> {
                            // Hysteria bassline double shockwave + reflectable golden mic orb!
                            sigridShout("PLAY HYSTERIA!!", 1.5f)
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            val dir = if (player.x >= boss.x) 1f else -1f
                            for (i in 0..1) {
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x + dir * (28f + i * 32f),
                                        y = state.groundY - 38f,
                                        vx = dir * (430f + i * 75f),
                                        vy = 0f,
                                        radius = 16f,
                                        fromPlayer = false,
                                        damage = 1
                                    )
                                )
                            }
                            val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x,
                                    y = boss.y - 16f,
                                    vx = (cos(ang) * 390.0).toFloat(),
                                    vy = (sin(ang) * 390.0).toFloat(),
                                    radius = 18f,
                                    fromPlayer = false,
                                    damage = 1,
                                    kind = ProjectileKind.REFLECTABLE_ORB
                                )
                            )
                            boss.attackCooldown = 1.55f
                        }
                        1 -> {
                            // LED Wristband 4-way concert fan!
                            sigridShout("WOOHOO!! LOUDER!!", 1.4f)
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            val baseAng = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            for (k in -1..2) {
                                val a = baseAng + (k - 0.5) * 0.28
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x,
                                        y = boss.y - 10f,
                                        vx = (cos(a) * 440.0).toFloat(),
                                        vy = (sin(a) * 440.0).toFloat(),
                                        radius = 13f,
                                        fromPlayer = false,
                                        damage = 1
                                    )
                                )
                            }
                            boss.attackCooldown = 1.45f
                        }
                        else -> {
                            // Leap across to opposite amp deck
                            val perchX = if (boss.x > w * 0.5f) w * 0.22f else w * 0.78f
                            startSigridLeapTo(perchX, 1055f - boss.radius)
                            boss.attackCooldown = 1.35f
                        }
                    }
                }
            }
            2 -> {
                // PHASE 2: PLUG IN BABY — Hovering on center rig + Muse Concert Laser Show while 2 Amps shield her!
                boss.x = w * 0.50f + sin(state.elapsedTime * 1.9f) * 145f
                boss.y = 650f + sin(state.elapsedTime * 3.2f) * 18f
                if (boss.attackCooldown <= 0f) {
                    val idx = internal.sigridAttackIndex++ % 3
                    when (idx) {
                        0 -> {
                            // Vertical Muse Concert Laser Show (telegraphed!)
                            sigridShout("PLUG IN BABY!!", 1.5f)
                            emitSound(GameSoundEvent.LASER_FIRE)
                            val x1 = (player.x).coerceIn(130f, w - 130f)
                            val x2 = if (x1 > w * 0.5f) x1 - 290f else x1 + 290f
                            state.lasers.add(LaserBeam(isHorizontal = false, position = x1, thickness = 46f, telegraphTimer = 0.85f, activeTimer = 0.55f))
                            state.lasers.add(LaserBeam(isHorizontal = false, position = x2.coerceIn(120f, w - 120f), thickness = 46f, telegraphTimer = 0.85f, activeTimer = 0.55f))
                            boss.attackCooldown = 1.85f
                        }
                        1 -> {
                            // Fuzz guitar note spiral + reflectable orb
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            val baseAng = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            for (k in -1..1) {
                                val a = baseAng + k * 0.32
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x,
                                        y = boss.y + 18f,
                                        vx = (cos(a) * 450.0).toFloat(),
                                        vy = (sin(a) * 450.0).toFloat(),
                                        radius = 14f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = if (k == 0) ProjectileKind.REFLECTABLE_ORB else ProjectileKind.BOSS_ORB
                                    )
                                )
                            }
                            boss.attackCooldown = 1.55f
                        }
                        else -> {
                            // Triple stage laser sweep
                            sigridShout("MATT BELLAMY!!", 1.4f)
                            emitSound(GameSoundEvent.LASER_FIRE)
                            for (lx in floatArrayOf(w * 0.25f, w * 0.50f, w * 0.75f)) {
                                state.lasers.add(LaserBeam(isHorizontal = false, position = lx, thickness = 42f, telegraphTimer = 0.90f, activeTimer = 0.50f))
                            }
                            boss.attackCooldown = 1.90f
                        }
                    }
                }
            }
            3 -> {
                // PHASE 3: KNIGHTS OF CYDONIA — Galloping Lasers, Mosh-Pit Comet Dash & Stage Dive!
                if (boss.attackCooldown <= 0f) {
                    val idx = internal.sigridAttackIndex++ % 3
                    when (idx) {
                        0 -> {
                            // Mosh Pit Comet Dash across the arena!
                            sigridShout("NO ONE'S GONNA TAKE ME ALIVE!!", 1.8f)
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                            boss.y = state.groundY - boss.radius
                            boss.velocityX = (if (player.x >= boss.x) 1f else -1f) * 620f
                            internal.sigridSlalomTimer = 1.15f
                            boss.attackCooldown = 1.25f
                        }
                        1 -> {
                            // Knights Laser Barrage + star rain!
                            emitSound(GameSoundEvent.LASER_FIRE)
                            state.lasers.add(LaserBeam(isHorizontal = false, position = player.x.coerceIn(120f, w - 120f), thickness = 46f, telegraphTimer = 0.78f, activeTimer = 0.50f))
                            for (i in 0..3) {
                                state.projectiles.add(
                                    Projectile(
                                        x = 140f + i * 240f,
                                        y = 260f,
                                        vx = sin((i + state.elapsedTime).toDouble()).toFloat() * 70f,
                                        vy = 420f,
                                        radius = 14f,
                                        fromPlayer = false,
                                        damage = 1
                                    )
                                )
                            }
                            boss.attackCooldown = 1.50f
                        }
                        else -> {
                            // Stage Dive onto player's side!
                            sigridShout("STAGE DIVE!!", 1.3f)
                            startSigridLeapTo(player.x.coerceIn(160f, w - 160f), state.groundY - boss.radius)
                            boss.attackCooldown = 1.30f
                        }
                    }
                } else {
                    boss.x += ((if (player.x < w * 0.5f) w * 0.75f else w * 0.25f) - boss.x).coerceIn(-250f * dt, 250f * dt)
                    boss.y = min(state.groundY - boss.radius, boss.y + 380f * dt)
                }
            }
            else -> {
                // PHASE 4: ENCORE — "OK, I GO TO BED!!" Sprinting away between platforms & yawning!
                if (boss.attackCooldown <= 0f) {
                    val idx = internal.sigridAttackIndex++ % 3
                    when (idx) {
                        0 -> {
                            sigridShout("OK, I GO TO BED!!", 1.7f)
                            val awayX = if (player.x < w * 0.5f) w * 0.80f else w * 0.20f
                            startSigridLeapTo(awayX, 1065f - boss.radius)
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            for (k in -1..1) {
                                val a = ang + k * 0.28
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x,
                                        y = boss.y,
                                        vx = (cos(a) * 460.0).toFloat(),
                                        vy = (sin(a) * 460.0).toFloat(),
                                        radius = 14f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = if (k == 0) ProjectileKind.REFLECTABLE_ORB else ProjectileKind.BOSS_ORB
                                    )
                                )
                            }
                            boss.attackCooldown = 1.25f
                        }
                        1 -> {
                            // Quick sprint across floor
                            boss.y = state.groundY - boss.radius
                            boss.velocityX = (if (player.x < w * 0.5f) 1f else -1f) * 580f
                            internal.sigridSlalomTimer = 0.85f
                            boss.attackCooldown = 1.10f
                        }
                        else -> {
                            // Sudden yawn / tired opening (1.5x crit!)
                            sigridShout("TOO LOUD... BED TIME!!", 2.2f)
                            internal.sigridTiredTimer = 2.35f
                            boss.attackCooldown = 1.20f
                        }
                    }
                } else {
                    boss.y = min(state.groundY - boss.radius, boss.y + 400f * dt)
                }
            }
        }
    }

    // ==================== LEVEL 40: SERAPHINA • CATTEDRALE DELL'AURORA ====================

    private fun enterAuroraPhase1() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 1
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.05f
        boss.x = w * 0.76f
        boss.y = 860f
        boss.facingDir = -1
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.internal.sigridAttackIndex = 0
        state.internal.sigridHurtTimer = 0f
        state.internal.sigridTransitionTimer = 0f
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridFestivalShield = false
        state.internal.sigridSpeakersRemaining = 0
        state.internal.sigridTiredTimer = 0f
        state.internal.sigridHitsWhileStunned = 0
        sigridShout("ALBA DELL'AURORA!", 2.0f)

        state.platforms.clear()
        // 3 Marble Sanctuary platforms
        state.platforms.add(MovingPlatform(x = w * 0.22f, y = 1055f, width = 215f, vx = 0f, minX = w * 0.22f, maxX = w * 0.22f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 875f, width = 230f, vx = 0f, minX = w * 0.50f, maxX = w * 0.50f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.78f, y = 1055f, width = 215f, vx = 0f, minX = w * 0.78f, maxX = w * 0.78f, spawnTimer = 0.45f))
    }

    private fun spawnAuroraCrystals() {
        val w = state.worldWidth
        state.barriers.clear()
        state.internal.sigridFestivalShield = true
        state.internal.sigridSpeakersRemaining = 2
        state.barriers.add(CrystalBarrier(x = w * 0.20f, y = 768f, width = 58f, height = 88f, hp = 1, maxHp = 1, spawnTimer = 0.45f))
        state.barriers.add(CrystalBarrier(x = w * 0.80f, y = 768f, width = 58f, height = 88f, hp = 1, maxHp = 1, spawnTimer = 0.45f))
    }

    private fun handleAuroraCrystalDestroyed(cx: Float, cy: Float) {
        val boss = state.boss
        state.internal.sigridSpeakersRemaining = state.barriers.count { !it.isDestroyed }
        spawnHitParticles(cx, cy, color = 0xFF69F0AE.toInt(), count = 26)
        if (state.internal.sigridSpeakersRemaining <= 0) {
            state.internal.sigridFestivalShield = false
            state.internal.sigridHitsWhileStunned = 0
            state.lasers.clear()
            state.projectiles.clear()
            boss.stunTimer = 3.8f
            boss.action = BossAction.PATROL
            boss.x = state.worldWidth * 0.50f
            boss.y = state.groundY - boss.radius
            state.phaseFlashTimer = 0.50f
            sigridShout("LUCE SPEZZATA!", 2.2f)
            emitSound(GameSoundEvent.ARMOR_BREAK)
            spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 30)
            spawnHitParticles(boss.x, boss.y, color = COLOR_VICTORY_SPARK, count = 22)
        } else {
            boss.hitFlashTimer = 0.20f
            sigridShout("IL PRISMA VACILLA...", 1.3f)
            spawnHitParticles(boss.x, boss.y, color = 0xFF69F0AE.toInt(), count = 16)
        }
    }

    private fun enterAuroraPhase2() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 2
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.15f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.70f
        state.internal.sigridTransitionTimer = 1.15f
        state.internal.sigridAttackIndex = 0
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridTiredTimer = 0f
        state.internal.sigridHitsWhileStunned = 0
        sigridShout("SINFONIA PRISMATICA!", 2.1f)

        state.platforms.clear()
        state.platforms.add(MovingPlatform(x = w * 0.28f, y = 1080f, width = 200f, vx = 115f, minX = 150f, maxX = 415f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.72f, y = 1080f, width = 200f, vx = -115f, minX = 585f, maxX = 850f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.20f, y = 832f, width = 195f, vx = 0f, minX = w * 0.20f, maxX = w * 0.20f, spawnTimer = 0.55f))
        state.platforms.add(MovingPlatform(x = w * 0.80f, y = 832f, width = 195f, vx = 0f, minX = w * 0.80f, maxX = w * 0.80f, spawnTimer = 0.55f))

        boss.x = w * 0.50f
        boss.y = 650f
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.3f)
        spawnAuroraCrystals()
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFF00E5FF.toInt(), count = 30)
    }

    private fun enterAuroraPhase3() {
        val boss = state.boss
        val w = state.worldWidth
        boss.phase = 3
        boss.stunTimer = 0f
        boss.action = BossAction.PATROL
        boss.actionTimer = 0f
        boss.attackCooldown = 1.05f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.phaseFlashTimer = 0.75f
        state.internal.sigridTransitionTimer = 1.15f
        state.internal.sigridFestivalShield = false
        state.internal.sigridSpeakersRemaining = 0
        state.internal.sigridAttackIndex = 0
        state.internal.sigridLeapTimer = 0f
        state.internal.sigridSlalomTimer = 0f
        state.internal.sigridTiredTimer = 0f
        sigridShout("APOTEOSI CELESTE!", 2.2f)

        state.platforms.clear()
        state.platforms.add(MovingPlatform(x = w * 0.24f, y = 1060f, width = 205f, vx = 145f, minX = 140f, maxX = 425f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.76f, y = 1060f, width = 205f, vx = -145f, minX = 575f, maxX = 860f, spawnTimer = 0.45f))
        state.platforms.add(MovingPlatform(x = w * 0.50f, y = 845f, width = 230f, vx = 130f, minX = 270f, maxX = 730f, spawnTimer = 0.55f))

        boss.x = w * 0.50f
        boss.y = 700f
        state.player.invulnerableTimer = max(state.player.invulnerableTimer, 1.3f)
        emitSound(GameSoundEvent.BOSS_CHARGE)
        spawnHitParticles(boss.x, boss.y, color = 0xFFFF4081.toInt(), count = 34)
    }

    private fun updateAuroraValkyrieBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val w = state.worldWidth
        val internal = state.internal

        if (internal.sigridHurtTimer > 0f) internal.sigridHurtTimer = max(0f, internal.sigridHurtTimer - dt)
        if (internal.sigridShoutTimer > 0f) internal.sigridShoutTimer = max(0f, internal.sigridShoutTimer - dt)

        if (internal.sigridTransitionTimer > 0f) {
            internal.sigridTransitionTimer = max(0f, internal.sigridTransitionTimer - dt)
            return
        }

        if (boss.isStunned) {
            boss.stunTimer = max(0f, boss.stunTimer - dt)
            boss.y = min(state.groundY - boss.radius, boss.y + 420f * dt)
            if (!boss.isStunned && boss.phase == 2) {
                sigridShout("I CRISTALLI RISORGONO!", 1.5f)
                spawnAuroraCrystals()
                startSigridLeapTo(w * 0.50f, 650f)
            }
            return
        }

        if (internal.sigridLeapTimer > 0f) {
            internal.sigridLeapTimer = max(0f, internal.sigridLeapTimer - dt)
            val progress = (1f - (internal.sigridLeapTimer / 0.48f)).coerceIn(0f, 1f)
            boss.x = internal.sigridLeapStartX + (internal.sigridLeapEndX - internal.sigridLeapStartX) * progress
            val baseY = internal.sigridLeapStartY + (internal.sigridLeapEndY - internal.sigridLeapStartY) * progress
            boss.y = baseY - sin(progress * PI.toFloat()) * 165f
            boss.facingDir = if (player.x >= boss.x) 1 else -1
            if (internal.sigridLeapTimer <= 0f) {
                boss.x = internal.sigridLeapEndX
                boss.y = internal.sigridLeapEndY
                emitSound(GameSoundEvent.BOSS_ATTACK)
                spawnHitParticles(boss.x, boss.y, color = 0xFF69F0AE.toInt(), count = 18)
                for (dir in intArrayOf(-1, 1)) {
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + dir * 24f,
                            y = boss.y + 18f,
                            vx = dir * 450f,
                            vy = 0f,
                            radius = 15f,
                            fromPlayer = false,
                            damage = 1
                        )
                    )
                }
            }
            return
        }

        if (internal.sigridTiredTimer > 0f) {
            internal.sigridTiredTimer = max(0f, internal.sigridTiredTimer - dt)
            boss.y = min(state.groundY - boss.radius, boss.y + 380f * dt)
            boss.facingDir = if (player.x >= boss.x) 1 else -1
            return
        }

        // Valkyrie Lance Comet Dash with glowing feather trail!
        if (internal.sigridSlalomTimer > 0f) {
            internal.sigridSlalomTimer = max(0f, internal.sigridSlalomTimer - dt)
            boss.x = (boss.x + boss.velocityX * dt).coerceIn(boss.radius + ARENA_PADDING, w - boss.radius - ARENA_PADDING)
            if (boss.x <= boss.radius + ARENA_PADDING + 2f || boss.x >= w - boss.radius - ARENA_PADDING - 2f) {
                boss.velocityX = -boss.velocityX
            }
            boss.facingDir = if (boss.velocityX >= 0f) 1 else -1
            if (((state.elapsedTime * 20f).toInt() % 3) == 0 && state.projectiles.size < 18) {
                state.projectiles.add(
                    Projectile(
                        x = boss.x,
                        y = boss.y,
                        vx = -boss.facingDir * 70f,
                        vy = 220f,
                        radius = 12f,
                        fromPlayer = false,
                        damage = 1
                    )
                )
            }
            if (!player.isInvulnerable && circlesCollide(player.x, player.y, player.radius * 0.85f, boss.x, boss.y, boss.radius * 0.85f)) {
                applyDamageToPlayer(1)
                if (state.status != GameStatus.PLAYING) return
                player.invulnerableTimer = 1.2f
            }
            return
        }

        boss.facingDir = if (player.x >= boss.x) 1 else -1
        boss.attackCooldown -= dt

        when (boss.phase) {
            1 -> {
                // PHASE 1: DAWN OF THE AURORA — graceful hover, feather fan + reflectable prism orb + lance dash!
                val targetX = if (player.x < w * 0.5f) w * 0.76f else w * 0.24f
                boss.x += (targetX - boss.x).coerceIn(-215f * dt, 215f * dt)
                boss.y = (state.groundY - boss.radius - 60f) + sin(state.elapsedTime * 2.8f) * 24f
                if (boss.attackCooldown <= 0f) {
                    val idx = internal.sigridAttackIndex++ % 3
                    when (idx) {
                        0 -> {
                            // Aurora Feather Fan + Reflectable Prism Orb!
                            sigridShout("PIUME DELL'AURORA!", 1.4f)
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            val baseAng = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            for (k in -1..1) {
                                val a = baseAng + k * 0.30
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x,
                                        y = boss.y,
                                        vx = (cos(a) * 440.0).toFloat(),
                                        vy = (sin(a) * 440.0).toFloat(),
                                        radius = if (k == 0) 18f else 13f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = if (k == 0) ProjectileKind.REFLECTABLE_ORB else ProjectileKind.BOSS_ORB
                                    )
                                )
                            }
                            boss.attackCooldown = 1.50f
                        }
                        1 -> {
                            // Valkyrie Lance Dash across the marble floor!
                            sigridShout("LANCIA PRISMATICA!", 1.4f)
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                            boss.y = state.groundY - boss.radius
                            boss.velocityX = (if (player.x >= boss.x) 1f else -1f) * 580f
                            internal.sigridSlalomTimer = 0.95f
                            boss.attackCooldown = 1.35f
                        }
                        else -> {
                            // Graceful leap to opposite sanctuary platform with shockwave!
                            val destX = if (boss.x > w * 0.5f) w * 0.22f else w * 0.78f
                            startSigridLeapTo(destX, 1055f - boss.radius)
                            boss.attackCooldown = 1.35f
                        }
                    }
                }
            }
            2 -> {
                // PHASE 2: PRISMATIC SYMPHONY — 2 Aurora Crystals shield her while Rose-Window Lasers sweep!
                boss.x = w * 0.50f + sin(state.elapsedTime * 1.85f) * 150f
                boss.y = 645f + sin(state.elapsedTime * 3.0f) * 20f
                if (boss.attackCooldown <= 0f) {
                    val idx = internal.sigridAttackIndex++ % 3
                    when (idx) {
                        0 -> {
                            // Twin Cathedral Rose-Window Vertical Lasers
                            sigridShout("RAGGI DEL ROSONE!", 1.5f)
                            emitSound(GameSoundEvent.LASER_FIRE)
                            val x1 = player.x.coerceIn(130f, w - 130f)
                            val x2 = (if (x1 > w * 0.5f) x1 - 300f else x1 + 300f).coerceIn(120f, w - 120f)
                            state.lasers.add(LaserBeam(isHorizontal = false, position = x1, thickness = 46f, telegraphTimer = 0.85f, activeTimer = 0.55f))
                            state.lasers.add(LaserBeam(isHorizontal = false, position = x2, thickness = 46f, telegraphTimer = 0.85f, activeTimer = 0.55f))
                            boss.attackCooldown = 1.80f
                        }
                        1 -> {
                            // Prismatic Volley + Reflectable Orb
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            val baseAng = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            for (k in -1..1) {
                                val a = baseAng + k * 0.28
                                state.projectiles.add(
                                    Projectile(
                                        x = boss.x,
                                        y = boss.y + 16f,
                                        vx = (cos(a) * 465.0).toFloat(),
                                        vy = (sin(a) * 465.0).toFloat(),
                                        radius = 15f,
                                        fromPlayer = false,
                                        damage = 1,
                                        kind = if (k == 0) ProjectileKind.REFLECTABLE_ORB else ProjectileKind.BOSS_ORB
                                    )
                                )
                            }
                            boss.attackCooldown = 1.50f
                        }
                        else -> {
                            // Horizontal Sweeping Cathedral Beam (jump onto platforms!)
                            sigridShout("LUCE ETERNA!", 1.4f)
                            emitSound(GameSoundEvent.LASER_FIRE)
                            state.lasers.add(LaserBeam(isHorizontal = true, position = state.groundY - 58f, thickness = 44f, telegraphTimer = 0.90f, activeTimer = 0.55f))
                            boss.attackCooldown = 1.85f
                        }
                    }
                }
            }
            else -> {
                // PHASE 3: CELESTIAL APOTHEOSIS — Cross of Aurora lasers, Double Valkyrie Dash & Judgment Window!
                if (boss.attackCooldown <= 0f) {
                    val idx = internal.sigridAttackIndex++ % 4
                    when (idx) {
                        0 -> {
                            // Cross of the Aurora (vertical + horizontal telegraphed beams!)
                            sigridShout("CROCE DELL'AURORA!", 1.6f)
                            emitSound(GameSoundEvent.LASER_FIRE)
                            state.lasers.add(LaserBeam(isHorizontal = false, position = player.x.coerceIn(130f, w - 130f), thickness = 46f, telegraphTimer = 0.85f, activeTimer = 0.52f))
                            state.lasers.add(LaserBeam(isHorizontal = true, position = state.groundY - 62f, thickness = 42f, telegraphTimer = 0.95f, activeTimer = 0.52f))
                            boss.attackCooldown = 1.80f
                        }
                        1 -> {
                            // High-speed Valkyrie Comet Dash!
                            sigridShout("VOLO DELLA VALCHIRIA!", 1.5f)
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                            boss.y = state.groundY - boss.radius
                            boss.velocityX = (if (player.x >= boss.x) 1f else -1f) * 650f
                            internal.sigridSlalomTimer = 1.10f
                            boss.attackCooldown = 1.25f
                        }
                        2 -> {
                            // Starlight Rain + Reflectable Prism Orb!
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                            for (i in 0..3) {
                                state.projectiles.add(
                                    Projectile(
                                        x = 135f + i * 240f,
                                        y = 250f,
                                        vx = sin((i + state.elapsedTime).toDouble()).toFloat() * 65f,
                                        vy = 435f,
                                        radius = 14f,
                                        fromPlayer = false,
                                        damage = 1
                                    )
                                )
                            }
                            val ang = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble())
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x,
                                    y = boss.y,
                                    vx = (cos(ang) * 440.0).toFloat(),
                                    vy = (sin(ang) * 440.0).toFloat(),
                                    radius = 18f,
                                    fromPlayer = false,
                                    damage = 1,
                                    kind = ProjectileKind.REFLECTABLE_ORB
                                )
                            )
                            boss.attackCooldown = 1.45f
                        }
                        else -> {
                            // Exhausted landing after Apotheosis flurry (1.5x crit window!)
                            sigridShout("RESPIRO CELESTE...", 2.0f)
                            internal.sigridTiredTimer = 2.25f
                            boss.attackCooldown = 1.25f
                        }
                    }
                } else {
                    boss.x += ((if (player.x < w * 0.5f) w * 0.74f else w * 0.26f) - boss.x).coerceIn(-250f * dt, 250f * dt)
                    boss.y = (760f + sin(state.elapsedTime * 3.5f) * 26f)
                }
            }
        }
    }

    // ==================== LEVEL 41: RE SCARLATTO (HOLLOW KNIGHT / NKG STYLE) ====================

    private fun enterNightmareKing() {
        val boss = state.boss
        val internal = state.internal
        val w = state.worldWidth
        boss.phase = 1
        boss.stunTimer = 0f
        boss.vanishTimer = 0f
        boss.x = w * 0.74f
        boss.y = state.groundY - boss.radius
        boss.facingDir = -1
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.platforms.clear()

        internal.hitstopTimer = 0f
        internal.screenShakeTimer = 0f
        internal.screenShakeIntensity = 0f
        internal.nkgState = 1 // Brief initial bow -> first attack!
        internal.nkgStateTimer = 0.75f
        internal.nkgSubStep = 0
        internal.nkgAttackCount = 0
        internal.nkgHitsToStagger = 0
        internal.nkgPufferThreshold = 3 // Triggers Pufferfish at 75%, 50%, 25% HP!
        internal.nkgCloakOpen = 0f
        internal.nkgSlashArcTimer = 0f
        internal.nkgAfterimages.clear()
    }

    private fun nkgPushAfterimage(x: Float, y: Float) {
        val list = state.internal.nkgAfterimages
        list.add(x)
        list.add(y)
        list.add(0.85f)
        while (list.size > 18) { // max 6 afterimages (3 floats each)
            list.removeAt(0)
            list.removeAt(0)
            list.removeAt(0)
        }
    }

    private fun updateNightmareKingBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val w = state.worldWidth
        val floorY = state.groundY - boss.radius
        val speedMult = when (boss.phase) {
            1 -> 1.0f
            2 -> 1.12f
            else -> 1.24f
        }

        // Fade afterimage ghosts
        var i = 0
        while (i + 2 < internal.nkgAfterimages.size) {
            internal.nkgAfterimages[i + 2] = internal.nkgAfterimages[i + 2] - dt * 3.2f
            if (internal.nkgAfterimages[i + 2] <= 0f) {
                internal.nkgAfterimages.removeAt(i)
                internal.nkgAfterimages.removeAt(i)
                internal.nkgAfterimages.removeAt(i)
            } else {
                i += 3
            }
        }
        if (internal.nkgSlashArcTimer > 0f) {
            internal.nkgSlashArcTimer = max(0f, internal.nkgSlashArcTimer - dt)
        }

        // Check Pufferfish HP thresholds (75%, 50%, 25%) when ready for next move!
        fun checkStartPufferfish(): Boolean {
            val trigger = (internal.nkgPufferThreshold == 3 && boss.hpRatio <= 0.75f) ||
                (internal.nkgPufferThreshold == 2 && boss.hpRatio <= 0.50f) ||
                (internal.nkgPufferThreshold == 1 && boss.hpRatio <= 0.25f)
            if (trigger) {
                internal.nkgPufferThreshold -= 1
                internal.nkgState = 11 // PUFFERFISH
                internal.nkgStateTimer = 3.2f
                internal.nkgSubStep = 0
                internal.nkgCloakOpen = 1f
                boss.vanishTimer = 0f
                boss.x = w * 0.50f
                boss.y = 780f
                internal.screenShakeTimer = 0.30f
                internal.screenShakeIntensity = 14f
                emitSound(GameSoundEvent.BOSS_CHARGE)
                spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 32)
                return true
            }
            return false
        }

        fun teleportOut(delay: Float = 0.32f) {
            spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 20)
            emitSound(GameSoundEvent.BOSS_VANISH)
            boss.vanishTimer = delay
            internal.nkgState = 0
            internal.nkgStateTimer = delay
            internal.nkgCloakOpen = 0f
        }

        fun checkBodyHit(damageRadiusScale: Float = 0.88f): Boolean {
            if (!player.isInvulnerable && circlesCollide(player.x, player.y, player.radius * 0.85f, boss.x, boss.y, boss.radius * damageRadiusScale)) {
                applyDamageToPlayer(1)
                if (state.status == GameStatus.PLAYING) {
                    player.invulnerableTimer = 1.25f
                    internal.hitstopTimer = 0.06f
                    internal.screenShakeTimer = 0.22f
                    internal.screenShakeIntensity = 16f
                }
                return true
            }
            return false
        }

        internal.nkgStateTimer -= dt

        when (internal.nkgState) {
            0 -> {
                // TELEPORT_OUT: vanished in crimson flames, preparing next telegraphed move!
                boss.vanishTimer = max(0f, internal.nkgStateTimer)
                if (internal.nkgStateTimer <= 0f) {
                    boss.vanishTimer = 0f
                    if (checkStartPufferfish()) return
                    val move = internal.nkgAttackCount++ % 4
                    when (move) {
                        0 -> {
                            // MOVE 1: UPPERCUT SLASH + 5 FIREBALLS
                            val side = if (player.x > w * 0.5f) -1f else 1f
                            boss.x = (player.x + side * 260f).coerceIn(130f, w - 130f)
                            boss.y = floorY
                            boss.facingDir = if (player.x >= boss.x) 1 else -1
                            internal.nkgState = 2 // UPPERCUT_PREP
                            internal.nkgStateTimer = 0.42f / speedMult
                            internal.nkgCloakOpen = 0.5f
                            emitSound(GameSoundEvent.BOSS_VANISH)
                            spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 18)
                        }
                        1 -> {
                            // MOVE 2: DIVE DASH (45° aerial plunge + fiery ground slide!)
                            val side = if (player.x > w * 0.5f) -1f else 1f
                            boss.x = (player.x + side * 290f).coerceIn(140f, w - 140f)
                            boss.y = 700f
                            boss.facingDir = if (player.x >= boss.x) 1 else -1
                            internal.nkgTargetX = player.x.coerceIn(140f, w - 140f)
                            internal.nkgState = 5 // DIVE_PREP
                            internal.nkgStateTimer = 0.44f / speedMult
                            internal.nkgCloakOpen = 0.7f
                            emitSound(GameSoundEvent.BOSS_VANISH)
                            spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 18)
                        }
                        2 -> {
                            // MOVE 3: FIRE BATS (4 crimson bats at alternating heights!)
                            boss.x = if (player.x > w * 0.5f) 150f else w - 150f
                            boss.y = floorY
                            boss.facingDir = if (player.x >= boss.x) 1 else -1
                            internal.nkgState = 8 // BATS_PREP
                            internal.nkgStateTimer = 0.38f / speedMult
                            internal.nkgSubStep = 0
                            internal.nkgCloakOpen = 1f
                            emitSound(GameSoundEvent.BOSS_VANISH)
                            spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 18)
                        }
                        else -> {
                            // MOVE 4: FLAME PILLARS (4 sequential crimson pillars erupting under player!)
                            boss.x = w * 0.50f + (if (player.x > w * 0.5f) -140f else 140f)
                            boss.y = 780f
                            boss.facingDir = if (player.x >= boss.x) 1 else -1
                            internal.nkgState = 10 // PILLARS_CAST
                            internal.nkgStateTimer = 0.35f
                            internal.nkgSubStep = 0
                            internal.nkgCloakOpen = 1f
                            emitSound(GameSoundEvent.BOSS_VANISH)
                            spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 20)
                        }
                    }
                }
            }
            1 -> {
                // INITIAL BOW before first teleport!
                boss.y = floorY
                boss.facingDir = if (player.x >= boss.x) 1 else -1
                if (internal.nkgStateTimer <= 0f) {
                    teleportOut(0.28f)
                }
            }
            2 -> {
                // UPPERCUT_PREP (clear crouch telegraph!)
                boss.y = floorY
                boss.facingDir = if (player.x >= boss.x) 1 else -1
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 3 // UPPERCUT_DASH
                    internal.nkgStateTimer = 0.24f
                    internal.nkgSlashArcTimer = 0.28f
                    boss.velocityX = boss.facingDir * 860f * speedMult
                    emitSound(GameSoundEvent.ATTACK)
                }
            }
            3 -> {
                // UPPERCUT_DASH (horizontal crimson slash!)
                nkgPushAfterimage(boss.x, boss.y)
                boss.x = (boss.x + boss.velocityX * dt).coerceIn(110f, w - 110f)
                boss.y = floorY
                if (checkBodyHit(0.95f)) return
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 4 // UPPERCUT_RISE
                    internal.nkgStateTimer = 0.28f
                    internal.nkgSlashArcTimer = 0.25f
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            4 -> {
                // UPPERCUT_RISE (vertical uppercut -> explodes into 5 raining fireballs!)
                nkgPushAfterimage(boss.x, boss.y)
                boss.y = max(560f, boss.y - 1250f * dt)
                if (checkBodyHit(0.85f)) return
                if (internal.nkgStateTimer <= 0f) {
                    // Explode into 5 parabolic fireballs!
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    internal.screenShakeTimer = 0.16f
                    internal.screenShakeIntensity = 10f
                    for (k in -2..2) {
                        state.projectiles.add(
                            Projectile(
                                x = boss.x,
                                y = boss.y,
                                vx = k * 195f,
                                vy = 260f + abs(k) * 55f,
                                radius = 16f,
                                fromPlayer = false,
                                damage = 1
                            )
                        )
                    }
                    teleportOut(0.45f / speedMult)
                }
            }
            5 -> {
                // DIVE_PREP (aerial hover pointing crimson claws toward player!)
                boss.facingDir = if (internal.nkgTargetX >= boss.x) 1 else -1
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 6 // DIVE_DESCEND
                    internal.nkgStateTimer = 0.28f
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                }
            }
            6 -> {
                // DIVE_DESCEND (45° plunge to floor!)
                nkgPushAfterimage(boss.x, boss.y)
                val dx = internal.nkgTargetX - boss.x
                val dy = floorY - boss.y
                val dist = hypot(dx, dy).coerceAtLeast(1f)
                val plungeSpeed = 1350f * speedMult
                boss.x = (boss.x + (dx / dist) * plungeSpeed * dt).coerceIn(110f, w - 110f)
                boss.y = min(floorY, boss.y + (dy / dist) * plungeSpeed * dt)
                if (checkBodyHit(0.9f)) return
                if (boss.y >= floorY - 2f || internal.nkgStateTimer <= 0f) {
                    boss.y = floorY
                    internal.nkgState = 7 // DIVE_SLIDE
                    internal.nkgStateTimer = 0.34f
                    internal.nkgSlashArcTimer = 0.28f
                    boss.velocityX = boss.facingDir * 780f * speedMult
                    internal.screenShakeTimer = 0.14f
                    internal.screenShakeIntensity = 10f
                    emitSound(GameSoundEvent.ATTACK)
                }
            }
            7 -> {
                // DIVE_SLIDE (fiery floor dash leaving rising embers!)
                nkgPushAfterimage(boss.x, boss.y)
                boss.x = (boss.x + boss.velocityX * dt).coerceIn(110f, w - 110f)
                boss.y = floorY
                if (((state.elapsedTime * 22f).toInt() % 3) == 0 && state.projectiles.size < 14) {
                    state.projectiles.add(
                        Projectile(
                            x = boss.x,
                            y = floorY + 20f,
                            vx = 0f,
                            vy = -120f,
                            radius = 12f,
                            fromPlayer = false,
                            damage = 1
                        )
                    )
                }
                if (checkBodyHit(0.9f)) return
                if (internal.nkgStateTimer <= 0f) {
                    teleportOut(0.45f / speedMult)
                }
            }
            8 -> {
                // BATS_PREP -> open scarlet cloak!
                boss.y = floorY
                boss.facingDir = if (player.x >= boss.x) 1 else -1
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 9 // BATS_CAST
                    internal.nkgStateTimer = 0.05f
                    internal.nkgSubStep = 0
                }
            }
            9 -> {
                // BATS_CAST: fires 4 crimson fire bats at alternating low/high altitudes (punish window!)
                boss.y = floorY
                if (internal.nkgStateTimer <= 0f) {
                    if (internal.nkgSubStep < 4) {
                        val isLow = (internal.nkgSubStep % 2 == 0)
                        val batY = if (isLow) state.groundY - 46f else state.groundY - 155f
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + boss.facingDir * 36f,
                                y = batY,
                                vx = boss.facingDir * (540f * speedMult),
                                vy = 0f,
                                radius = 17f,
                                fromPlayer = false,
                                damage = 1
                            )
                        )
                        internal.nkgSubStep += 1
                        internal.nkgStateTimer = 0.28f / speedMult
                    } else {
                        teleportOut(0.42f / speedMult)
                    }
                }
            }
            10 -> {
                // PILLARS_CAST: hovers exposed while summoning 4 sequential flame pillars under player!
                boss.x += sin(state.elapsedTime * 2.5f) * 45f * dt
                boss.y = 775f + sin(state.elapsedTime * 3.8f) * 16f
                boss.facingDir = if (player.x >= boss.x) 1 else -1
                if (internal.nkgStateTimer <= 0f) {
                    if (internal.nkgSubStep < 4) {
                        val px = player.x.coerceIn(110f, w - 110f)
                        emitSound(GameSoundEvent.LASER_FIRE)
                        state.lasers.add(
                            LaserBeam(
                                isHorizontal = false,
                                position = px,
                                thickness = 58f,
                                telegraphTimer = 0.68f / speedMult,
                                activeTimer = 0.45f
                            )
                        )
                        internal.nkgSubStep += 1
                        internal.nkgStateTimer = 0.58f / speedMult
                    } else {
                        teleportOut(0.55f / speedMult)
                    }
                }
            }
            11 -> {
                // PUFFERFISH (75%, 50%, 25% HP): swells at center firing rhythmic fireball rings to jump over!
                boss.x = w * 0.50f
                boss.y = 780f
                if (internal.nkgStateTimer <= 0f) {
                    teleportOut(0.50f)
                } else {
                    val pulseInterval = 0.56f / speedMult
                    val expectedShots = ((3.2f - internal.nkgStateTimer) / pulseInterval).toInt()
                    if (expectedShots > internal.nkgSubStep) {
                        internal.nkgSubStep = expectedShots
                        emitSound(GameSoundEvent.BOSS_ATTACK)
                        internal.screenShakeTimer = 0.10f
                        internal.screenShakeIntensity = 7f
                        val highRow = (expectedShots % 2 == 1)
                        val yLow = state.groundY - 46f
                        val yMid = state.groundY - 148f
                        for (dir in floatArrayOf(-1f, 1f)) {
                            state.projectiles.add(
                                Projectile(
                                    x = boss.x + dir * 48f,
                                    y = if (highRow) yMid else yLow,
                                    vx = dir * 430f,
                                    vy = 0f,
                                    radius = 17f,
                                    fromPlayer = false,
                                    damage = 1
                                )
                            )
                        }
                    }
                }
            }
            12 -> {
                // STAGGERED (every 10 hits — kneels vulnerable for 2.65s!)
                boss.y = floorY
                boss.stunTimer = max(0f, internal.nkgStateTimer)
                if (internal.nkgStateTimer <= 0f) {
                    boss.stunTimer = 0f
                    teleportOut(0.32f)
                }
            }
        }
    }

    // =========================================================================
    // LEVEL 42: KUROHANE — MOONLIT SAMURAI DUEL (NO SHIELD!)
    // Pure timing, spacing & double-jump choreography with Hitstop & Screen Shake
    // =========================================================================
    private fun enterSamuraiDuel() {
        val boss = state.boss
        val internal = state.internal
        boss.phase = 1
        boss.x = state.worldWidth * 0.74f
        boss.y = state.groundY - boss.radius
        boss.facingDir = -1
        boss.vanishTimer = 0f
        boss.stunTimer = 0f
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.platforms.clear()

        internal.hitstopTimer = 0f
        internal.screenShakeTimer = 0f
        internal.screenShakeIntensity = 0f
        internal.nkgState = 1 // Opening Katana Salute
        internal.nkgStateTimer = 0.70f
        internal.nkgSubStep = 0
        internal.nkgAttackCount = 0
        internal.nkgHitsToStagger = 0
        internal.nkgCloakOpen = 0f
        internal.nkgSlashArcTimer = 0f
        internal.nkgAfterimages.clear()
    }

    private fun updateSamuraiDuelBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val w = state.worldWidth
        val floorY = state.groundY - boss.radius
        val phase = boss.phase
        val speedMult = when (phase) {
            3 -> 1.24f
            2 -> 1.12f
            else -> 1.0f
        }

        // Fade golden blade afterimages
        var i = 0
        while (i + 2 < internal.nkgAfterimages.size) {
            internal.nkgAfterimages[i + 2] -= dt * 3.8f
            if (internal.nkgAfterimages[i + 2] <= 0f) {
                internal.nkgAfterimages.removeAt(i)
                internal.nkgAfterimages.removeAt(i)
                internal.nkgAfterimages.removeAt(i)
            } else {
                i += 3
            }
        }
        if (internal.nkgSlashArcTimer > 0f) {
            internal.nkgSlashArcTimer = max(0f, internal.nkgSlashArcTimer - dt)
        }

        fun checkBladeHit(radiusScale: Float = 0.86f): Boolean {
            if (!player.isInvulnerable && circlesCollide(player.x, player.y, player.radius * 0.84f, boss.x, boss.y, boss.radius * radiusScale)) {
                applyDamageToPlayer(1)
                if (state.status == GameStatus.PLAYING) {
                    player.invulnerableTimer = 1.25f
                    internal.hitstopTimer = 0.058f
                    internal.screenShakeTimer = 0.22f
                    internal.screenShakeIntensity = 15f
                }
                return true
            }
            return false
        }

        fun returnToStance(delay: Float = 0.55f) {
            internal.nkgState = 0
            internal.nkgStateTimer = delay / speedMult
            internal.nkgSubStep = 0
            boss.y = floorY
        }

        internal.nkgStateTimer -= dt

        when (internal.nkgState) {
            0 -> {
                // DUELING STANCE: agile footwork facing the player, then picks next move!
                boss.y = floorY
                boss.facingDir = if (player.x < boss.x) -1 else 1
                val desiredDist = 290f
                val dx = player.x - boss.x
                if (abs(dx) < 180f) {
                    boss.x = (boss.x - sign(dx) * 260f * dt).coerceIn(100f, w - 100f)
                } else if (abs(dx) > desiredDist + 90f) {
                    boss.x = (boss.x + sign(dx) * 230f * dt).coerceIn(100f, w - 100f)
                }
                if (internal.nkgStateTimer <= 0f) {
                    val moveCount = if (phase >= 2) 4 else 3
                    val pick = internal.nkgAttackCount % moveCount
                    internal.nkgAttackCount += 1
                    internal.nkgSubStep = 0
                    when (pick) {
                        0 -> {
                            // IAIJUTSU FLASH-DRAW
                            boss.facingDir = if (player.x < boss.x) -1 else 1
                            internal.nkgState = 2
                            internal.nkgStateTimer = 0.48f / speedMult
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        1 -> {
                            // MOON CRESCENT WAVES
                            boss.facingDir = if (player.x < boss.x) -1 else 1
                            internal.nkgState = 4
                            internal.nkgStateTimer = 0.36f / speedMult
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        2 -> {
                            // SAKURA GALE LEAP & SLAM
                            internal.nkgState = 6
                            internal.nkgStateTimer = 0.52f / speedMult
                            internal.nkgTargetX = player.x.coerceIn(140f, w - 140f)
                            internal.nkgTargetY = floorY
                            emitSound(GameSoundEvent.JUMP)
                        }
                        else -> {
                            // PHASE 2/3: SKY BLADE RAIN (3 vertical sword beams!)
                            internal.nkgState = 8
                            internal.nkgStateTimer = 0.30f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                    }
                }
            }
            1 -> {
                // Opening Katana Salute
                boss.y = floorY
                boss.facingDir = if (player.x < boss.x) -1 else 1
                if (internal.nkgStateTimer <= 0f) {
                    returnToStance(0.30f)
                }
            }
            2 -> {
                // IAIJUTSU_PREP: crouching with blazing golden sheath glint!
                boss.y = floorY
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 3
                    internal.nkgStateTimer = 0.28f
                    internal.nkgSlashArcTimer = 0.32f
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            3 -> {
                // IAIJUTSU_DASH: blazing horizontal katana flash across the bridge!
                nkgPushAfterimage(boss.x, boss.y)
                boss.x = (boss.x + boss.facingDir * 1420f * speedMult * dt).coerceIn(90f, w - 90f)
                boss.y = floorY
                checkBladeHit(0.92f)
                if (internal.nkgStateTimer <= 0f) {
                    // Phase 2+: follow-up reverse Iaijutsu draw!
                    if (phase >= 2 && internal.nkgSubStep == 0) {
                        internal.nkgSubStep = 1
                        boss.facingDir = if (player.x < boss.x) -1 else 1
                        internal.nkgState = 2
                        internal.nkgStateTimer = 0.34f / speedMult
                        emitSound(GameSoundEvent.BOSS_CHARGE)
                    } else {
                        returnToStance(0.55f)
                    }
                }
            }
            4 -> {
                // MOON_WAVES_PREP
                boss.y = floorY
                boss.facingDir = if (player.x < boss.x) -1 else 1
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 5
                    internal.nkgStateTimer = 0.05f
                    internal.nkgSubStep = 0
                }
            }
            5 -> {
                // MOON_WAVES_CAST: 3 alternating low/mid crescent energy waves!
                boss.y = floorY
                if (internal.nkgStateTimer <= 0f) {
                    val dir = if (boss.facingDir >= 0) 1f else -1f
                    val isHigh = (internal.nkgSubStep % 2 == 1)
                    val waveY = if (isHigh) state.groundY - 125f else state.groundY - 40f
                    state.projectiles.add(
                        Projectile(
                            x = boss.x + dir * 48f,
                            y = waveY,
                            vx = dir * (560f * speedMult),
                            vy = 0f,
                            radius = 19f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.BOSS_ORB
                        )
                    )
                    internal.nkgSlashArcTimer = 0.22f
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    internal.nkgSubStep += 1
                    if (internal.nkgSubStep >= (if (phase == 3) 4 else 3)) {
                        returnToStance(0.58f)
                    } else {
                        internal.nkgStateTimer = 0.30f / speedMult
                    }
                }
            }
            6 -> {
                // SAKURA_LEAP_PREP: leaps high above the bridge, aiming down at player!
                val targetY = 740f
                boss.x += (internal.nkgTargetX - boss.x) * min(1f, dt * 6f)
                boss.y += (targetY - boss.y) * min(1f, dt * 7f)
                internal.nkgTargetX = player.x.coerceIn(130f, w - 130f)
                internal.nkgTargetY = floorY
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 7
                    internal.nkgStateTimer = 0.32f
                    internal.nkgSlashArcTimer = 0.34f
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            7 -> {
                // SAKURA_SLAM: plummets straight down & unleashes twin bridge shockwaves!
                nkgPushAfterimage(boss.x, boss.y)
                boss.y = min(floorY, boss.y + 1850f * speedMult * dt)
                checkBladeHit(0.95f)
                if (boss.y >= floorY - 2f || internal.nkgStateTimer <= 0f) {
                    boss.y = floorY
                    internal.screenShakeTimer = 0.24f
                    internal.screenShakeIntensity = 15f
                    emitSound(GameSoundEvent.LASER_FIRE)
                    spawnHitParticles(boss.x, state.groundY - 8f, color = 0xFFFFD54F.toInt(), count = 24)
                    // Twin ground shockwaves traveling left and right — jump over them!
                    for (dir in floatArrayOf(-1f, 1f)) {
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + dir * 42f,
                                y = state.groundY - 32f,
                                vx = dir * (510f * speedMult),
                                vy = 0f,
                                radius = 20f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    returnToStance(0.62f)
                }
            }
            8 -> {
                // SKY_BLADE_RAIN (Phase 2 & 3): summons 3 vertical glowing moon-blade lasers!
                boss.y = floorY
                if (internal.nkgStateTimer <= 0f) {
                    val beamX = player.x.coerceIn(110f, w - 110f)
                    state.lasers.add(
                        LaserBeam(
                            isHorizontal = false,
                            position = beamX,
                            thickness = 58f,
                            telegraphTimer = 0.56f / speedMult,
                            activeTimer = 0.34f
                        )
                    )
                    emitSound(GameSoundEvent.LASER_FIRE)
                    internal.nkgSubStep += 1
                    if (internal.nkgSubStep >= (if (phase == 3) 4 else 3)) {
                        returnToStance(0.65f)
                    } else {
                        internal.nkgStateTimer = 0.48f / speedMult
                    }
                }
            }
            12 -> {
                // POSTURE BROKEN! Kneels vulnerable for 2.60s (x1.5 damage)
                boss.y = floorY
                boss.stunTimer = max(0f, internal.nkgStateTimer)
                if (internal.nkgStateTimer <= 0f) {
                    boss.stunTimer = 0f
                    returnToStance(0.35f)
                }
            }
        }
    }

    // =========================================================================
    // LEVEL 43: ASTRION — EVENT HORIZON LEVIATHAN (SPACESHIP / FREE FLIGHT!)
    // Gargantua Black Hole, Astrolabe Spirals, Relativistic Beams & Gravity Pulse
    // =========================================================================
    private fun enterEventHorizon() {
        val boss = state.boss
        val internal = state.internal
        boss.phase = 1
        boss.x = state.worldWidth * 0.5f
        boss.y = 430f
        boss.vanishTimer = 0f
        boss.stunTimer = 0f
        state.projectiles.clear()
        state.lasers.clear()
        state.turrets.clear()
        state.minions.clear()

        internal.hitstopTimer = 0f
        internal.screenShakeTimer = 0f
        internal.screenShakeIntensity = 0f
        internal.nkgState = 0
        internal.nkgStateTimer = 0.85f
        internal.nkgSubStep = 0
        internal.nkgAttackCount = 0
        internal.nkgCloakOpen = 0f
        internal.nkgAfterimages.clear()
    }

    private fun spawnEventHorizonSatellites() {
        if (state.turrets.count { !it.isDestroyed } >= 2) return
        state.turrets.clear()
        val w = state.worldWidth
        state.turrets.add(ArenaTurret(id = 1, x = w * 0.16f, y = 480f, hp = 36, maxHp = 36, fireCooldown = 1.6f))
        state.turrets.add(ArenaTurret(id = 2, x = w * 0.84f, y = 480f, hp = 36, maxHp = 36, fireCooldown = 2.0f))
    }

    private fun updateEventHorizonBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val phase = boss.phase
        val speedMult = when (phase) {
            3 -> 1.25f
            2 -> 1.12f
            else -> 1.0f
        }

        // Smooth celestial figure-8 orbital glide around the upper Black Hole horizon
        val orbitX = w * 0.5f + sin(t * 0.85f * speedMult) * (w * 0.28f)
        val orbitY = 420f + sin(t * 1.70f * speedMult) * 95f
        boss.x += (orbitX - boss.x) * min(1f, dt * 3.5f)
        boss.y += (orbitY - boss.y) * min(1f, dt * 3.5f)

        internal.nkgStateTimer -= dt

        when (internal.nkgState) {
            0 -> {
                // ORBITAL DRIFT -> select next choreographed space-opera pattern!
                internal.nkgCloakOpen = max(0f, internal.nkgCloakOpen - dt * 2f)
                if (internal.nkgStateTimer <= 0f) {
                    val pick = internal.nkgAttackCount % 4
                    internal.nkgAttackCount += 1
                    internal.nkgSubStep = 0
                    when (pick) {
                        0 -> {
                            // ASTROLABE SPIRAL
                            internal.nkgState = 1
                            internal.nkgStateTimer = 0.05f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        1 -> {
                            // RELATIVISTIC LASER BEAMS
                            internal.nkgState = 2
                            internal.nkgStateTimer = 0.10f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        2 -> {
                            // GRAVITATIONAL LENSING PULSE + RADIAL RINGS
                            internal.nkgState = 3
                            internal.nkgStateTimer = 1.65f
                            internal.nkgCloakOpen = 1f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        else -> {
                            // AIMED STARLIGHT VOLLEY
                            internal.nkgState = 4
                            internal.nkgStateTimer = 0.05f
                            emitSound(GameSoundEvent.BOSS_ATTACK)
                        }
                    }
                }
            }
            1 -> {
                // ASTROLABE SPIRAL: clean geometric rotating golden-violet plasma spiral!
                if (internal.nkgStateTimer <= 0f) {
                    val arms = if (phase == 3) 4 else 3
                    val baseAngle = internal.nkgSubStep * 0.34f
                    val spd = 340f * speedMult
                    for (a in 0 until arms) {
                        val ang = baseAngle + a * (2f * kotlin.math.PI.toFloat() / arms)
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + cos(ang) * 56f,
                                y = boss.y + sin(ang) * 56f,
                                vx = cos(ang) * spd,
                                vy = sin(ang) * spd,
                                radius = 14f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    internal.nkgSubStep += 1
                    if (internal.nkgSubStep >= 10) {
                        internal.nkgState = 0
                        internal.nkgStateTimer = 0.95f / speedMult
                    } else {
                        internal.nkgStateTimer = 0.18f / speedMult
                    }
                }
            }
            2 -> {
                // RELATIVISTIC BEAMS: telegraphed cross-grid lasers!
                if (internal.nkgStateTimer <= 0f) {
                    val isHoriz = (internal.nkgSubStep % 2 == 1)
                    val pos = if (isHoriz) player.y.coerceIn(320f, h - 180f) else player.x.coerceIn(120f, w - 120f)
                    state.lasers.add(
                        LaserBeam(
                            isHorizontal = isHoriz,
                            position = pos,
                            thickness = 54f,
                            telegraphTimer = 0.72f / speedMult,
                            activeTimer = 0.42f
                        )
                    )
                    emitSound(GameSoundEvent.LASER_FIRE)
                    internal.nkgSubStep += 1
                    val beamCount = if (phase >= 2) 3 else 2
                    if (internal.nkgSubStep >= beamCount) {
                        internal.nkgState = 0
                        internal.nkgStateTimer = 1.15f / speedMult
                    } else {
                        internal.nkgStateTimer = 0.55f / speedMult
                    }
                }
            }
            3 -> {
                // GRAVITATIONAL LENSING PULSE: gentle pull toward Black Hole + expanding ring!
                val pullDx = boss.x - player.x
                val pullDy = boss.y - player.y
                val dist = max(60f, hypot(pullDx, pullDy))
                val pullStrength = if (phase == 3) 145f else 110f
                player.x = (player.x + (pullDx / dist) * pullStrength * dt).coerceIn(player.radius + ARENA_PADDING, w - player.radius - ARENA_PADDING)
                player.y = (player.y + (pullDy / dist) * pullStrength * dt).coerceIn(220f, h - player.radius - ARENA_PADDING)

                if (internal.nkgSubStep == 0 && internal.nkgStateTimer <= 1.25f) {
                    internal.nkgSubStep = 1
                    val count = if (phase == 3) 12 else 9
                    for (k in 0 until count) {
                        val ang = k * (2f * kotlin.math.PI.toFloat() / count) + t
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + cos(ang) * 60f,
                                y = boss.y + sin(ang) * 60f,
                                vx = cos(ang) * (310f * speedMult),
                                vy = sin(ang) * (310f * speedMult),
                                radius = 15f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgCloakOpen = 0f
                    internal.nkgState = 0
                    internal.nkgStateTimer = 0.85f / speedMult
                }
            }
            4 -> {
                // AIMED STARLIGHT VOLLEY: 3 aimed 5-way fans!
                if (internal.nkgStateTimer <= 0f) {
                    val aim = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble()).toFloat()
                    val spread = if (phase >= 2) 2 else 1
                    for (s in -spread..spread) {
                        val ang = aim + s * 0.22f
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + cos(ang) * 58f,
                                y = boss.y + sin(ang) * 58f,
                                vx = cos(ang) * (460f * speedMult),
                                vy = sin(ang) * (460f * speedMult),
                                radius = 14f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.BOSS_ORB
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    internal.nkgSubStep += 1
                    if (internal.nkgSubStep >= 3) {
                        internal.nkgState = 0
                        internal.nkgStateTimer = 0.90f / speedMult
                    } else {
                        internal.nkgStateTimer = 0.36f / speedMult
                    }
                }
            }
        }
    }

    // =========================================================================
    // LEVEL 44: NEVAN (DEVIL MAY CRY 3 REMAKE)
    // Authentic Bat Cloak (0 HP dmg), Electrified Opera Floor, Bat Volleys,
    // Lightning Pillars, Scythe Spin Dash & Phase 3 Vampire Kiss Drain/Heal!
    // =========================================================================
    private fun enterNevanDmc3() {
        val boss = state.boss
        val internal = state.internal
        val w = state.worldWidth
        boss.phase = 1
        boss.x = w * 0.72f
        boss.y = state.groundY - 145f
        boss.facingDir = -1
        boss.vanishTimer = 0f
        boss.stunTimer = 0f
        boss.maxArmor = 48
        boss.armor = 48
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        // Two floating ornate opera chandelier ledges to evade her Electrified Stage Floor!
        state.platforms.clear()
        state.platforms.add(
            MovingPlatform(
                x = w * 0.22f,
                y = state.groundY - 195f,
                width = 185f,
                height = 22f,
                vx = 0f,
                minX = w * 0.22f,
                maxX = w * 0.22f
            )
        )
        state.platforms.add(
            MovingPlatform(
                x = w * 0.78f,
                y = state.groundY - 195f,
                width = 185f,
                height = 22f,
                vx = 0f,
                minX = w * 0.78f,
                maxX = w * 0.78f
            )
        )

        internal.hitstopTimer = 0f
        internal.screenShakeTimer = 0f
        internal.screenShakeIntensity = 0f
        internal.nkgState = 1 // Opening opera bow / float
        internal.nkgStateTimer = 0.65f
        internal.nkgSubStep = 0
        internal.nkgAttackCount = 0
        internal.nkgHitsToStagger = 0 // Used as DMC Style Rank points (0..21: D..SSS)
        internal.nkgCloakOpen = 0f // > 0 when Stage Floor is electrified!
        internal.nkgSlashArcTimer = 0f
        internal.nkgAfterimages.clear()
    }

    private fun updateNevanDmc3Boss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val w = state.worldWidth
        val t = state.elapsedTime
        val floorY = state.groundY - boss.radius
        val hoverY = state.groundY - 150f + sin(t * 2.8f) * 18f
        val phase = boss.phase
        val speedMult = when (phase) {
            3 -> 1.24f
            2 -> 1.12f
            else -> 1.0f
        }

        // Fade violet lightning afterimages
        var i = 0
        while (i + 2 < internal.nkgAfterimages.size) {
            internal.nkgAfterimages[i + 2] -= dt * 3.6f
            if (internal.nkgAfterimages[i + 2] <= 0f) {
                internal.nkgAfterimages.removeAt(i)
                internal.nkgAfterimages.removeAt(i)
                internal.nkgAfterimages.removeAt(i)
            } else {
                i += 3
            }
        }
        if (internal.nkgSlashArcTimer > 0f) {
            internal.nkgSlashArcTimer = max(0f, internal.nkgSlashArcTimer - dt)
        }

        fun returnToOperaFloat(delay: Float = 0.65f) {
            internal.nkgState = 0
            internal.nkgStateTimer = delay / speedMult
            internal.nkgSubStep = 0
            internal.nkgCloakOpen = 0f
        }

        internal.nkgStateTimer -= dt

        when (internal.nkgState) {
            0 -> {
                // OPERA FLOAT: gracefully glides across the stage, then selects next DMC3 move!
                val targetX = if (player.x < w * 0.5f) w * 0.74f else w * 0.26f
                boss.x += (targetX - boss.x) * min(1f, dt * 2.2f)
                boss.y += (hoverY - boss.y) * min(1f, dt * 4.5f)
                boss.facingDir = if (player.x < boss.x) -1 else 1

                if (internal.nkgStateTimer <= 0f) {
                    val moveCount = when (phase) {
                        3 -> 5
                        2 -> 4
                        else -> 3
                    }
                    val pick = internal.nkgAttackCount % moveCount
                    internal.nkgAttackCount += 1
                    internal.nkgSubStep = 0
                    when (pick) {
                        0 -> {
                            // "HOW'S THIS?!" — Electric Bat Volley!
                            nevanShout("HOW'S THIS?!", 1.3f)
                            internal.nkgState = 2
                            internal.nkgStateTimer = 0.35f / speedMult
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        1 -> {
                            // "SUGAR!" — Vertical Lightning Pillars tracking Dante!
                            nevanShout("SUGAR!", 1.3f)
                            internal.nkgState = 3
                            internal.nkgStateTimer = 0.25f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        2 -> {
                            // "NOW YOU'VE BECOME MINE!" — Electrified Opera Stage Floor!
                            nevanShout("NOW YOU'VE BECOME MINE!", 1.7f)
                            internal.nkgState = 4
                            internal.nkgStateTimer = 0.85f / speedMult // Telegraph before shock!
                            internal.nkgCloakOpen = 0.45f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        3 -> {
                            // "GET READY!" — Spinning Scythe-Blade Dash!
                            nevanShout("GET READY!", 1.3f)
                            boss.facingDir = if (player.x < boss.x) -1 else 1
                            internal.nkgState = 6
                            internal.nkgStateTimer = 0.44f / speedMult
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                        else -> {
                            // PHASE 3: "LET'S ROCK!" — VAMPIRE KISS GRAB (drains Dante & heals Nevan!)
                            nevanShout("BACIO VAMPIRESCO! SCHIVA!", 1.7f)
                            boss.facingDir = if (player.x < boss.x) -1 else 1
                            internal.nkgState = 8
                            internal.nkgStateTimer = 0.48f / speedMult
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                    }
                }
            }
            1 -> {
                // Opening Opera Float
                boss.y += (hoverY - boss.y) * min(1f, dt * 4f)
                if (internal.nkgStateTimer <= 0f) {
                    returnToOperaFloat(0.35f)
                }
            }
            2 -> {
                // BAT VOLLEY ("HOW'S THIS?!"): 3–4 bursts of angled electric bats!
                boss.y += (hoverY - boss.y) * min(1f, dt * 4f)
                boss.facingDir = if (player.x < boss.x) -1 else 1
                if (internal.nkgStateTimer <= 0f) {
                    val aim = atan2((player.y - boss.y).toDouble(), (player.x - boss.x).toDouble()).toFloat()
                    for (offset in floatArrayOf(-0.20f, 0f, 0.20f)) {
                        val ang = aim + offset
                        state.projectiles.add(
                            Projectile(
                                x = boss.x + cos(ang) * 44f,
                                y = boss.y + sin(ang) * 44f,
                                vx = cos(ang) * (460f * speedMult),
                                vy = sin(ang) * (460f * speedMult),
                                radius = 16f,
                                fromPlayer = false,
                                damage = 1,
                                kind = ProjectileKind.NEVAN_BAT
                            )
                        )
                    }
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    internal.nkgSubStep += 1
                    if (internal.nkgSubStep >= (if (phase == 3) 4 else 3)) {
                        returnToOperaFloat(0.75f)
                    } else {
                        internal.nkgStateTimer = 0.42f / speedMult
                    }
                }
            }
            3 -> {
                // LIGHTNING PILLARS ("SUGAR!"): 3–4 vertical crackling lightning strikes!
                boss.y += ((state.groundY - 240f) - boss.y) * min(1f, dt * 5f)
                if (internal.nkgStateTimer <= 0f) {
                    val strikeX = player.x.coerceIn(95f, w - 95f)
                    state.lasers.add(
                        LaserBeam(
                            isHorizontal = false,
                            position = strikeX,
                            thickness = 60f,
                            telegraphTimer = 0.62f / speedMult,
                            activeTimer = 0.34f
                        )
                    )
                    emitSound(GameSoundEvent.LASER_FIRE)
                    internal.nkgSubStep += 1
                    if (internal.nkgSubStep >= (if (phase >= 2) 4 else 3)) {
                        returnToOperaFloat(0.80f)
                    } else {
                        internal.nkgStateTimer = 0.48f / speedMult
                    }
                }
            }
            4 -> {
                // ELECTRIFIED FLOOR TELEGRAPH ("NOW YOU'VE BECOME MINE!"): floats high center!
                boss.x += (w * 0.5f - boss.x) * min(1f, dt * 5f)
                boss.y += ((state.groundY - 310f) - boss.y) * min(1f, dt * 5f)
                internal.nkgCloakOpen = 0.5f // telegraph shimmer
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 5
                    internal.nkgStateTimer = 1.65f
                    internal.nkgCloakOpen = 1.0f // ACTIVE ELECTRIFIED FLOOR!
                    internal.screenShakeTimer = 0.25f
                    internal.screenShakeIntensity = 12f
                    emitSound(GameSoundEvent.LASER_FIRE)
                }
            }
            5 -> {
                // ELECTRIFIED FLOOR ACTIVE: stay on the chandelier ledges or jump!
                boss.x += (w * 0.5f - boss.x) * min(1f, dt * 4f)
                boss.y += ((state.groundY - 310f) - boss.y) * min(1f, dt * 4f)
                internal.nkgCloakOpen = 1.0f
                if (player.onGround && player.y >= state.groundY - player.radius - 10f && !player.isInvulnerable) {
                    applyDamageToPlayer(1)
                    if (state.status == GameStatus.PLAYING) {
                        player.invulnerableTimer = 1.25f
                        internal.nkgHitsToStagger = max(0, internal.nkgHitsToStagger - 4)
                        internal.screenShakeTimer = 0.20f
                        internal.screenShakeIntensity = 14f
                    }
                }
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgCloakOpen = 0f
                    returnToOperaFloat(0.75f)
                }
            }
            6 -> {
                // SCYTHE SPIN PREP ("GET READY!"): drops to stage height & winds up!
                boss.y += (floorY - boss.y) * min(1f, dt * 7f)
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 7
                    internal.nkgStateTimer = 0.36f
                    internal.nkgSlashArcTimer = 0.40f
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            7 -> {
                // SCYTHE SPIN DASH: blazing electric scythe spin across the opera stage!
                nkgPushAfterimage(boss.x, boss.y)
                boss.x = (boss.x + boss.facingDir * 1240f * speedMult * dt).coerceIn(90f, w - 90f)
                boss.y = floorY
                if (!player.isInvulnerable && circlesCollide(player.x, player.y, player.radius * 0.85f, boss.x, boss.y, boss.radius * 0.92f)) {
                    applyDamageToPlayer(1)
                    if (state.status == GameStatus.PLAYING) {
                        player.invulnerableTimer = 1.25f
                        internal.nkgHitsToStagger = max(0, internal.nkgHitsToStagger - 4)
                        internal.hitstopTimer = 0.055f
                        internal.screenShakeTimer = 0.22f
                        internal.screenShakeIntensity = 15f
                    }
                }
                if (internal.nkgStateTimer <= 0f) {
                    returnToOperaFloat(0.70f)
                }
            }
            8 -> {
                // VAMPIRE KISS PREP (Phase 3): glowing magenta heart aura, locks onto Dante!
                boss.y += (floorY - boss.y) * min(1f, dt * 7f)
                boss.facingDir = if (player.x < boss.x) -1 else 1
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 9
                    internal.nkgStateTimer = 0.62f
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                }
            }
            9 -> {
                // VAMPIRE KISS GLIDE: if she catches Dante, drains 1 HP and HEALS +24 HP!
                nkgPushAfterimage(boss.x, boss.y)
                val dir = if (player.x < boss.x) -1f else 1f
                boss.x = (boss.x + dir * 720f * dt).coerceIn(90f, w - 90f)
                boss.y = floorY
                if (!player.isInvulnerable && circlesCollide(player.x, player.y, player.radius * 0.85f, boss.x, boss.y, boss.radius * 0.88f)) {
                    applyDamageToPlayer(1)
                    boss.hp = min(boss.maxHp, boss.hp + 24)
                    nevanShout("DELICIOUS, SUGAR!! (+24 HP)", 1.8f)
                    spawnHitParticles(boss.x, boss.y, color = 0xFFFF1744.toInt(), count = 28)
                    if (state.status == GameStatus.PLAYING) {
                        player.invulnerableTimer = 1.4f
                        internal.nkgHitsToStagger = max(0, internal.nkgHitsToStagger - 6)
                        internal.hitstopTimer = 0.065f
                        internal.screenShakeTimer = 0.26f
                        internal.screenShakeIntensity = 16f
                    }
                    returnToOperaFloat(0.85f)
                } else if (internal.nkgStateTimer <= 0f) {
                    returnToOperaFloat(0.85f)
                }
            }
            12 -> {
                // EXPOSED / CLOAK SHATTERED: falls on stage vulnerable for 3.5s, then reforms Bat Cloak!
                boss.y = floorY
                boss.stunTimer = max(0f, internal.nkgStateTimer)
                if (internal.nkgStateTimer <= 0f) {
                    boss.stunTimer = 0f
                    // Reform Bat Cloak with dramatic DMC3 shockwave!
                    val newArmor = when (phase) {
                        3 -> 64
                        2 -> 56
                        else -> 48
                    }
                    boss.maxArmor = newArmor
                    boss.armor = newArmor
                    nevanShout("GET READY!!", 1.4f)
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    spawnHitParticles(boss.x, boss.y, color = 0xFFE040FB.toInt(), count = 26)
                    // Phase 3 signature: reforming cloak immediately threatens Vampire Kiss!
                    if (phase == 3) {
                        internal.nkgState = 8
                        internal.nkgStateTimer = 0.55f
                    } else {
                        returnToOperaFloat(0.50f)
                    }
                }
            }
        }
    }

    // =========================================================================
    // LEVEL 45: DR. N. TROPY (CRASH BANDICOOT 3: WARPED)
    // Time-Twister Chasm, Homing Chrono-Orbs, Sweeping Tuning-Fork Lasers,
    // Exhaustion ("PANT... PANT...") + 3 Materializing Golden Stepping Stones!
    // =========================================================================
    private fun enterNTropy() {
        val boss = state.boss
        val internal = state.internal
        val w = state.worldWidth
        boss.phase = 1
        boss.x = w * 0.83f
        boss.y = state.groundY - boss.radius
        boss.facingDir = -1
        boss.vanishTimer = 0f
        boss.stunTimer = 0f
        boss.armor = 0
        boss.maxArmor = 0
        state.player.x = 175f
        state.player.y = state.groundY - state.player.radius
        state.player.facingDir = 1
        state.projectiles.clear()
        state.lasers.clear()
        state.barriers.clear()
        state.platforms.clear()

        internal.hitstopTimer = 0f
        internal.screenShakeTimer = 0f
        internal.screenShakeIntensity = 0f
        internal.nkgState = 1 // Opening clockwork pose
        internal.nkgStateTimer = 0.70f
        internal.nkgSubStep = 0
        internal.nkgAttackCount = 0
        internal.nkgHitsToStagger = 0
        internal.nkgCloakOpen = 0f
        internal.nkgSlashArcTimer = 0f
        internal.nkgAfterimages.clear()
    }

    private fun spawnNTropyBridgePlatforms() {
        val w = state.worldWidth
        state.platforms.clear()
        // 3 iconic golden clockwork stepping stones spanning the Time-Vortex Chasm!
        val specs = arrayOf(
            Triple(w * 0.40f, state.groundY - 46f, 102f),
            Triple(w * 0.50f, state.groundY - 76f, 102f),
            Triple(w * 0.60f, state.groundY - 46f, 102f)
        )
        for ((px, py, pw) in specs) {
            state.platforms.add(
                MovingPlatform(
                    x = px,
                    y = py,
                    width = pw,
                    height = 20f,
                    vx = 0f,
                    minX = px,
                    maxX = px
                )
            )
        }
    }

    private fun updateNTropyBoss(dt: Float) {
        val boss = state.boss
        val player = state.player
        val internal = state.internal
        val w = state.worldWidth
        val floorY = state.groundY - boss.radius
        val phase = boss.phase
        val speedMult = when (phase) {
            3 -> 1.25f
            2 -> 1.12f
            else -> 1.0f
        }

        // Keep N. Tropy anchored on the Right Chrono-Platform facing Crash!
        boss.x = w * 0.83f
        boss.y = floorY
        boss.facingDir = -1

        // TIME-VORTEX CHASM HAZARD (x in 335..665 at groundY):
        // Falling into the chasm between the Left & Right platforms zaps Crash and warps him back!
        if (player.onGround && player.y >= state.groundY - player.radius - 8f && player.x in (w * 0.34f)..(w * 0.66f)) {
            if (!player.isInvulnerable) {
                applyDamageToPlayer(1)
                if (state.status == GameStatus.PLAYING) {
                    player.invulnerableTimer = 1.25f
                    internal.screenShakeTimer = 0.22f
                    internal.screenShakeIntensity = 14f
                }
            }
            spawnHitParticles(player.x, state.groundY - 12f, color = 0xFF00E5FF.toInt(), count = 18)
            player.x = 175f
            player.y = state.groundY - player.radius - 55f
            player.vx = 0f
            player.vy = -160f
        }

        internal.nkgStateTimer -= dt

        when (internal.nkgState) {
            0 -> {
                // CHOOSING NEXT ATTACK VOLLEY OR ENTERING EXHAUSTION!
                val volleysNeeded = when (phase) {
                    3 -> 5
                    2 -> 4
                    else -> 3
                }
                if (internal.nkgStateTimer <= 0f) {
                    if (internal.nkgAttackCount >= volleysNeeded) {
                        // ICONIC CRASH 3 EXHAUSTION -> 3 GOLDEN STEPPING STONES MATERIALIZE!
                        internal.nkgAttackCount = 0
                        internal.nkgState = 12
                        internal.nkgStateTimer = 5.4f
                        internal.nkgSubStep = 0
                        boss.stunTimer = 5.4f
                        spawnNTropyBridgePlatforms()
                        nevanShout("PANT... PANT... ORA!!", 2.2f)
                        emitSound(GameSoundEvent.ARMOR_BREAK)
                        spawnHitParticles(w * 0.50f, state.groundY - 60f, color = 0xFFFFD54F.toInt(), count = 26)
                    } else {
                        val isLaser = (internal.nkgAttackCount % 2 == 1)
                        internal.nkgAttackCount += 1
                        internal.nkgSubStep = 0
                        if (isLaser) {
                            // TUNING FORK HORIZONTAL LASER BEAM (jump over it!)
                            nevanShout("NOW YOU'RE ON MY TIME!", 1.3f)
                            internal.nkgState = 3
                            internal.nkgStateTimer = 0.22f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        } else {
                            // HOMING CHRONO-FIREBALLS!
                            nevanShout("TIME TO PAY!", 1.2f)
                            internal.nkgState = 2
                            internal.nkgStateTimer = 0.25f
                            emitSound(GameSoundEvent.BOSS_CHARGE)
                        }
                    }
                }
            }
            1 -> {
                // Opening Time-Twister Stance
                if (internal.nkgStateTimer <= 0f) {
                    internal.nkgState = 0
                    internal.nkgStateTimer = 0.35f
                }
            }
            2 -> {
                // HOMING CHRONO-ORBS: fires 2-3 glowing energy orbs across the chasm toward Crash!
                if (internal.nkgStateTimer <= 0f) {
                    val aim = atan2((player.y - (boss.y - 18f)).toDouble(), (player.x - (boss.x - 42f)).toDouble()).toFloat()
                    val spd = 430f * speedMult
                    state.projectiles.add(
                        Projectile(
                            x = boss.x - 46f,
                            y = boss.y - 18f,
                            vx = cos(aim) * spd,
                            vy = sin(aim) * spd,
                            radius = 18f,
                            fromPlayer = false,
                            damage = 1,
                            kind = ProjectileKind.BOSS_ORB
                        )
                    )
                    emitSound(GameSoundEvent.BOSS_ATTACK)
                    internal.nkgSubStep += 1
                    val orbCount = if (phase >= 2) 3 else 2
                    if (internal.nkgSubStep >= orbCount) {
                        internal.nkgState = 0
                        internal.nkgStateTimer = 0.85f / speedMult
                    } else {
                        internal.nkgStateTimer = 0.48f / speedMult
                    }
                }
            }
            3 -> {
                // HORIZONTAL TUNING FORK LASER BEAM: low beam across Crash's platform -> JUMP OVER IT!
                if (internal.nkgStateTimer <= 0f) {
                    val highBeam = (phase == 3 && internal.nkgSubStep == 1)
                    val beamY = if (highBeam) state.groundY - 135f else state.groundY - 40f
                    state.lasers.add(
                        LaserBeam(
                            isHorizontal = true,
                            position = beamY,
                            thickness = 46f,
                            telegraphTimer = 0.68f / speedMult,
                            activeTimer = 0.40f
                        )
                    )
                    emitSound(GameSoundEvent.LASER_FIRE)
                    internal.nkgSubStep += 1
                    val beamCount = if (phase >= 2) 2 else 1
                    if (internal.nkgSubStep >= beamCount) {
                        internal.nkgState = 0
                        internal.nkgStateTimer = 0.95f / speedMult
                    } else {
                        internal.nkgStateTimer = 0.62f / speedMult
                    }
                }
            }
            12 -> {
                // EXHAUSTED! Bridge of 3 golden stepping stones is active -> jump across & SPIN ATTACK him!
                boss.stunTimer = max(0f, internal.nkgStateTimer)
                if (internal.nkgStateTimer <= 0f) {
                    boss.stunTimer = 0f
                    state.platforms.clear()
                    nevanShout("TEMPO SCADUTO!!", 1.4f)
                    emitSound(GameSoundEvent.BOSS_CHARGE)
                    // Safely warp Crash back to the Left Platform before resuming attacks!
                    if (player.x > w * 0.32f) {
                        spawnHitParticles(player.x, player.y, color = 0xFF00E5FF.toInt(), count = 16)
                        player.x = 175f
                        player.y = state.groundY - player.radius - 40f
                        player.vx = 0f
                        player.vy = 0f
                    }
                    internal.nkgState = 0
                    internal.nkgStateTimer = 0.75f
                }
            }
        }
    }

    private fun populateInitialPlatforms() {
        state.platforms.clear()
        if (level.enableGlassCannon || level.enableForgeMaster || level.enableSigrid || level.enableSigridMuse || level.enableAuroraValkyrie || level.enableNightmareKing || level.enableSamuraiDuel || level.enableNevanDmc3 || level.enableNTropy || level.enableNevan) {
            // Dynamic platforms are managed per-phase by enterSelenePhase/enterForgePhase/enterSigridPhase/enterSigridMusePhase/enterAuroraPhase/enterNevanPhase!
            return
        }
        if (level.enableGiantStatue) {
            // 12 temple platforms across 2200x2050 world: fixed, moving, and breakable!
            // Tier 1 (Bottom Sanctuary)
            state.platforms.add(MovingPlatform(x = 1100f, y = 1620f, width = 320f, vx = 0f, minX = 1100f, maxX = 1100f))
            state.platforms.add(MovingPlatform(x = 680f, y = 1560f, width = 200f, vx = 0f, minX = 680f, maxX = 680f, isBreakable = true))
            state.platforms.add(MovingPlatform(x = 1520f, y = 1560f, width = 200f, vx = 0f, minX = 1520f, maxX = 1520f, isBreakable = true))
            state.platforms.add(MovingPlatform(x = 300f, y = 1480f, width = 240f, vx = 0f, minX = 300f, maxX = 300f))
            state.platforms.add(MovingPlatform(x = 1900f, y = 1480f, width = 240f, vx = 0f, minX = 1900f, maxX = 1900f))
            // Tier 2 (Mid Moving Gondolas)
            state.platforms.add(MovingPlatform(x = 560f, y = 1320f, width = 210f, vx = 140f, minX = 360f, maxX = 880f))
            state.platforms.add(MovingPlatform(x = 1640f, y = 1320f, width = 210f, vx = -140f, minX = 1320f, maxX = 1840f))
            // Tier 3 (Upper Breakable & Fixed Altars)
            state.platforms.add(MovingPlatform(x = 1100f, y = 1120f, width = 210f, vx = 0f, minX = 1100f, maxX = 1100f, isBreakable = true))
            state.platforms.add(MovingPlatform(x = 320f, y = 1040f, width = 240f, vx = 0f, minX = 320f, maxX = 320f))
            state.platforms.add(MovingPlatform(x = 1880f, y = 1040f, width = 240f, vx = 0f, minX = 1880f, maxX = 1880f))
            // Tier 4 (Crown Skyway)
            state.platforms.add(MovingPlatform(x = 850f, y = 830f, width = 220f, vx = 165f, minX = 560f, maxX = 1640f))
            state.platforms.add(MovingPlatform(x = 1100f, y = 660f, width = 220f, vx = 0f, minX = 1100f, maxX = 1100f, isBreakable = true))
            return
        }
        state.platforms.add(
            MovingPlatform(
                x = state.worldWidth * 0.32f,
                y = 1045f,
                width = 230f,
                vx = 135f,
                minX = 165f,
                maxX = state.worldWidth - 165f
            )
        )
        state.platforms.add(
            MovingPlatform(
                x = state.worldWidth * 0.68f,
                y = 855f,
                width = 220f,
                vx = -155f,
                minX = 165f,
                maxX = state.worldWidth - 165f
            )
        )
    }

    private fun updatePlatforms(dt: Float) {
        val phaseSpeedBoost = when (state.boss.phase) {
            1 -> 1.0f
            2 -> 1.25f
            else -> 1.45f
        }
        for (platform in state.platforms) {
            if (platform.spawnTimer > 0f) {
                platform.spawnTimer = max(0f, platform.spawnTimer - dt)
            }
            if (platform.isBreakable) {
                if (platform.respawnTimer > 0f) {
                    platform.respawnTimer = max(0f, platform.respawnTimer - dt)
                    continue
                }
                if (platform.crumbleTimer > 0f) {
                    platform.crumbleTimer += dt
                    if (platform.crumbleTimer >= 0.75f) {
                        platform.crumbleTimer = 0f
                        platform.respawnTimer = 3.2f
                        spawnHitParticles(platform.x, platform.y, COLOR_JUMP_DUST, 12)
                        continue
                    }
                }
            }
            platform.x += platform.vx * phaseSpeedBoost * dt
            if (platform.x <= platform.minX) {
                platform.x = platform.minX
                platform.vx = abs(platform.vx)
            } else if (platform.x >= platform.maxX) {
                platform.x = platform.maxX
                platform.vx = -abs(platform.vx)
            }
        }
    }

    private fun updateLasers(dt: Float) {
        val iterator = state.lasers.iterator()
        while (iterator.hasNext()) {
            val laser = iterator.next()
            if (laser.telegraphTimer > 0f) {
                laser.telegraphTimer = max(0f, laser.telegraphTimer - dt)
                if (laser.telegraphTimer <= 0f && !laser.firedSound) {
                    laser.firedSound = true
                    emitSound(GameSoundEvent.LASER_FIRE)
                }
            } else {
                laser.activeTimer -= dt
                if (laser.activeTimer <= 0f) {
                    iterator.remove()
                }
            }
        }
    }

    private fun spawnOmegaOrbAndLaserAttack() {
        val boss = state.boss
        val player = state.player
        val speed = if (boss.phase >= 2) level.bossEnragedProjectileSpeed else level.bossProjectileSpeed
        val baseAngle = atan2(player.y - boss.y, player.x - boss.x).toDouble()
        val orbAngles = when (boss.phase) {
            1 -> listOf(baseAngle - 0.16, baseAngle + 0.16)
            2 -> listOf(baseAngle - 0.24, baseAngle, baseAngle + 0.24)
            else -> listOf(baseAngle - 0.30, baseAngle - 0.10, baseAngle + 0.10, baseAngle + 0.30)
        }
        for (angle in orbAngles) {
            state.projectiles.add(
                Projectile(
                    x = boss.x,
                    y = boss.y - 12f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = 20f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.BOSS_ORB
                )
            )
        }

        // Telegraphed Laser Beams escalating per phase!
        state.lasers.add(
            LaserBeam(
                isHorizontal = true,
                position = state.groundY - 46f,
                thickness = 46f,
                telegraphTimer = if (boss.phase >= 3) 0.65f else 0.80f,
                activeTimer = 0.52f
            )
        )
        if (boss.phase >= 2) {
            state.lasers.add(
                LaserBeam(
                    isHorizontal = false,
                    position = player.x.coerceIn(120f, state.worldWidth - 120f),
                    thickness = 44f,
                    telegraphTimer = 0.78f,
                    activeTimer = 0.50f
                )
            )
        }
        if (boss.phase >= 3) {
            val secondX = (state.worldWidth - player.x).coerceIn(140f, state.worldWidth - 140f)
            state.lasers.add(
                LaserBeam(
                    isHorizontal = false,
                    position = secondX,
                    thickness = 42f,
                    telegraphTimer = 0.72f,
                    activeTimer = 0.50f
                )
            )
        }
    }

    private fun spawnGroundShockwaves() {
        val boss = state.boss
        val speed = if (boss.isEnraged) {
            level.bossEnragedProjectileSpeed
        } else {
            level.bossProjectileSpeed
        }
        val shockwaveY = state.groundY - 26f
        spawnHitParticles(boss.x, state.groundY - 10f, COLOR_VICTORY_SPARK, 10)
        for (dir in listOf(-1f, 1f)) {
            state.projectiles.add(
                Projectile(
                    x = boss.x + dir * (boss.radius * 0.5f),
                    y = shockwaveY,
                    vx = dir * speed,
                    vy = 0f,
                    radius = 24f,
                    fromPlayer = false,
                    damage = 1,
                    kind = ProjectileKind.SHOCKWAVE
                )
            )
        }
    }

    private fun spawnHitParticles(x: Float, y: Float, color: Int, count: Int) {
        for (i in 0 until count) {
            val angle = (2.0 * PI * i) / count
            val speed = 140f + (i % 3) * 75f
            state.particles.add(
                HitParticle(
                    x = x,
                    y = y,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    life = 0.35f,
                    maxLife = 0.35f,
                    color = color
                )
            )
        }
    }

    private fun updateParticles(dt: Float) {
        val iterator = state.particles.iterator()
        while (iterator.hasNext()) {
            val particle = iterator.next()
            particle.x += particle.vx * dt
            particle.y += particle.vy * dt
            particle.life -= dt
            if (particle.life <= 0f) {
                iterator.remove()
            }
        }
    }

    private fun updateDisplayedBossHp(dt: Float) {
        val boss = state.boss
        val target = boss.hp.toFloat()
        if (boss.displayedHp > target) {
            boss.displayedHp = max(target, boss.displayedHp - BOSS_HP_TRAIL_SPEED * dt)
        } else {
            boss.displayedHp = target
        }
        val sec = state.secondaryBoss
        if (sec != null) {
            val secTarget = sec.hp.toFloat()
            if (sec.displayedHp > secTarget) {
                sec.displayedHp = max(secTarget, sec.displayedHp - BOSS_HP_TRAIL_SPEED * dt)
            } else {
                sec.displayedHp = secTarget
            }
        }
    }

    private fun circlesCollide(
        x1: Float,
        y1: Float,
        r1: Float,
        x2: Float,
        y2: Float,
        r2: Float
    ): Boolean {
        return hypot(x2 - x1, y2 - y1) <= (r1 + r2)
    }

    private fun createInitialState(
        level: BossLevel,
        worldWidth: Float,
        worldHeight: Float
    ): GameState {
        val isMelee = level.mode == BattleMode.MELEE_PLATFORMER
        val playerRadius = 36f
        val bossRadius = when {
            level.enableGiantStatue -> 155f
            level.enableGiantLollo -> 128f
            level.enableBoardOfDirectors && isMelee -> 66f
            level.enableBoardOfDirectors -> 78f
            level.arenaTheme == ArenaTheme.HANOI -> 64f
            level.arenaTheme == ArenaTheme.HANOI_SPA -> 68f
            level.arenaTheme == ArenaTheme.OMEGA_FINALE -> 82f
            level.arenaTheme == ArenaTheme.DEEP_SPACE -> 104f
            level.arenaTheme == ArenaTheme.ZURICH -> 66f
            level.arenaTheme == ArenaTheme.STUDIO -> 74f
            level.arenaTheme == ArenaTheme.ZURICH_TAX -> 68f
            level.arenaTheme == ArenaTheme.PARIS -> 62f
            level.arenaTheme == ArenaTheme.UBS_ALPS -> 64f
            level.arenaTheme == ArenaTheme.GYM_DEV -> 58f
            level.arenaTheme == ArenaTheme.GOOGLE_ZURICH -> 82f
            level.arenaTheme == ArenaTheme.IRON_ARENA -> 84f
            else -> 88f
        }
        return GameState(
            level = level,
            worldWidth = worldWidth,
            worldHeight = worldHeight,
            status = GameStatus.READY,
            player = Player(
                x = if (isMelee) worldWidth * 0.24f else worldWidth / 2f,
                y = if (isMelee) DEFAULT_GROUND_Y - playerRadius else worldHeight - PLAYER_BOTTOM_OFFSET,
                radius = playerRadius
            ),
            boss = Boss(
                name = if (level.enableBoardOfDirectors) "LOLLO ZURICH" else level.bossName,
                x = when {
                    isMelee -> worldWidth * 0.76f
                    level.enableBoardOfDirectors -> worldWidth * 0.28f
                    else -> worldWidth / 2f
                },
                y = when {
                    isMelee -> DEFAULT_GROUND_Y - bossRadius
                    level.enableBoardOfDirectors -> 390f
                    else -> BOSS_TOP_OFFSET
                },
                radius = bossRadius,
                hp = level.bossMaxHp,
                maxHp = level.bossMaxHp,
                displayedHp = level.bossMaxHp.toFloat(),
                armor = level.bossMaxArmor,
                maxArmor = level.bossMaxArmor,
                phase = 1,
                velocityX = if (isMelee) -level.bossBaseSpeed else level.bossBaseSpeed
            ),
            secondaryBoss = if (level.enableBoardOfDirectors) {
                Boss(
                    name = "IVANONE",
                    x = if (isMelee) worldWidth * 0.78f else worldWidth * 0.72f,
                    y = if (isMelee) 785f else 390f,
                    radius = if (isMelee) 68f else 80f,
                    hp = level.bossMaxHp,
                    maxHp = level.bossMaxHp,
                    displayedHp = level.bossMaxHp.toFloat(),
                    phase = 1,
                    velocityX = if (isMelee) -level.bossBaseSpeed * 0.9f else 0f,
                    attackCooldown = if (isMelee) 2.1f else 1.35f
                )
            } else {
                null
            },
            groundY = DEFAULT_GROUND_Y
        )
    }

    companion object {
        const val DEFAULT_WORLD_WIDTH = 1000f
        const val DEFAULT_WORLD_HEIGHT = 1600f
        const val DEFAULT_GROUND_Y = 1260f

        private const val MAX_DT = 0.05f
        private const val ARENA_PADDING = 36f
        private const val PLAYER_BOTTOM_OFFSET = 220f
        private const val BOSS_TOP_OFFSET = 360f

        private const val PLAYER_MOVE_SPEED = 1500f
        private const val PLAYER_FIRE_INTERVAL = 0.24f
        private const val PLAYER_PROJECTILE_SPEED = 1150f
        private const val PLAYER_SHOT_DAMAGE = 5
        private const val PLAYER_INVULNERABLE_DURATION = 1.0f

        private const val FREE_FLIGHT_PLAYER_SPEED = 520f
        private const val FREE_FLIGHT_BOLT_SPEED = 1050f
        private const val FREE_FLIGHT_FIRE_INTERVAL = 0.20f
        private const val MAX_ACTIVE_MINIONS = 3
        private const val MINION_FIRST_SPAWN_DELAY = 5.2f
        private const val MINION_SPAWN_INTERVAL = 8.4f
        private const val MINION_ENRAGED_SPAWN_INTERVAL = 5.8f
        private const val MINION_SPEED = 205f
        private const val MINION_BOLT_SPEED = 400f
        private const val MINION_FIRE_INTERVAL = 1.95f
        private const val FORTRESS_BOSS_Y = 285f
        private const val TURRET_FIRE_INTERVAL = 2.8f
        private const val TURRET_BOLT_SPEED = 360f
        private const val LOLLO_INGOLFATO_DURATION = 6.5f
        private const val FURIOUS_LOLLO_INGOLFATO_DURATION = 3.25f
        private const val FURIOUS_LASER_FIRST_DELAY = 2.6f
        private const val FURIOUS_LASER_INTERVAL = 3.4f
        private const val FURIOUS_LASER_ENRAGED_INTERVAL = 2.4f
        private const val REFLECTED_FURNITURE_SPEED = 780f

        private const val PLATFORMER_MOVE_SPEED = 460f
        private const val SHIELD_MOVE_MULTIPLIER = 0.55f
        private const val SPEED_BOOST_MULTIPLIER = 1.45f
        private const val SHIELD_FLASH_DURATION = 0.18f
        private const val GRAVITY = 2600f
        private const val JUMP_VELOCITY = -1020f
        private const val DOUBLE_JUMP_VELOCITY = -920f
        private const val MELEE_DURATION = 0.20f
        private const val MELEE_COOLDOWN = 0.34f
        private const val MELEE_REACH_OFFSET = 64f
        private const val MELEE_HIT_RADIUS = 76f
        private const val MELEE_DAMAGE = 10

        private const val MAX_ACTIVE_PICKUPS = 2
        private const val PICKUP_FIRST_SPAWN_DELAY = 2.5f
        private const val PICKUP_SPAWN_INTERVAL = 5.2f
        private const val WEAPON_DURATION = 11.0f
        private const val POWERUP_DURATION = 8.5f
        private const val ARMOR_BREAK_STUN_DURATION = 1.8f

        private const val BOSS_ENRAGED_SPEED_MULTIPLIER = 1.45f
        private const val BOSS_CHARGE_SPEED = 740f
        private const val BOSS_ENRAGED_CHARGE_SPEED = 900f
        private const val CHAN_CHARGE_SPEED = 820f
        private const val CHAN_ENRAGED_CHARGE_SPEED = 980f
        private const val LOUISE_EVADE_SPEED = 860f
        private const val LOUISE_ENRAGED_EVADE_SPEED = 1020f
        private const val MARCO_PORSCHE_SPEED = 900f
        private const val MARCO_ENRAGED_PORSCHE_SPEED = 1080f
        private const val BOSS_HIT_FLASH_DURATION = 0.08f
        private const val BOSS_HP_TRAIL_SPEED = 32f
        private const val SPREAD_ANGLE_RAD = 0.28

        private const val IVANONE_HITS_BEFORE_VANISH = 2
        private const val IVANONE_SHOOTER_HITS_BEFORE_VANISH = 5
        private const val IVANONE_VANISH_DURATION = 0.72f
        private const val IVANONE_ENRAGED_VANISH_DURATION = 0.55f

        private const val END_STATE_COOLDOWN = 0.4f

        val LOLLO_COMPLAINTS = listOf(
            "CHE FREDDO!",
            "TROPPO CARO!",
            "SEMPRE PIOGGIA!",
            "ZERO SOLE!",
            "CAFFÈ PESSIMO!",
            "TUTTO CHIUSO!",
            "CHE ANSIA!",
            "QUANTO COSTA?!"
        )

        val LOUISE_LINES = listOf(
            "Viens ici~",
            "Mon chéri~",
            "Regarde-moi...",
            "Trop mignon~"
        )

        val MARCO_DATING_LINES = listOf(
            "SONO PIENO DI MILIONI!",
            "VUOI UN GIRO IN PORSCHE?",
            "LAVORO A GOOGLE!",
            "SONO PIENO DI MILIONI!!",
            "MATCH SU HINGE?",
            "CENA STELLATA? PAGO IO!"
        )

        val TECH_LEAD_QUOTES = listOf(
            "RIFAI LA PR!",
            "NON SCALA!",
            "STANDUP ALLE 8!",
            "DOV'È IL DESIGN DOC?",
            "LGTM... SCHERZAVO!"
        )

        val BOARD_LOLLO_QUOTES = listOf(
            "APPROVATO DAL BOARD!",
            "TAGLIAMO IL BUDGET!",
            "FA FREDDO A ZURIGO!",
            "SINERGIA MASSIMA!",
            "LICENZIATO!"
        )

        const val COLOR_BOSS_HIT_SPARK = 0xFFFFD54F.toInt()
        const val COLOR_VICTORY_SPARK = 0xFFFF7043.toInt()
        const val COLOR_PLAYER_HIT_SPARK = 0xFF4FC3F7.toInt()
        const val COLOR_JUMP_DUST = 0xFFB0BEC5.toInt()
        const val COLOR_DOUBLE_JUMP_SPARK = 0xFF80DEEA.toInt()
        const val COLOR_SHIELD_BLOCK_SPARK = 0xFFFFE082.toInt()
        const val COLOR_VANISH_SMOKE = 0xFFCFD8DC.toInt()
        const val COLOR_LOUISE_PINK = 0xFFF48FB1.toInt()
        const val COLOR_ARMOR_SPARK = 0xFF80DEEA.toInt()
        const val COLOR_PICKUP_SPARK = 0xFF69F0AE.toInt()
        const val STAGGER_HITS_THRESHOLD = 8
        const val STAGGER_STUN_DURATION = 2.6f
        const val ECLIPSE_STAGGER_THRESHOLD = 14
        const val ECLIPSE_STUN_DURATION = 3.0f
        const val STATUE_WORLD_WIDTH = 2200f
        const val STATUE_WORLD_HEIGHT = 2050f
        const val STATUE_RELIC_AMMO = 6
    }
}
