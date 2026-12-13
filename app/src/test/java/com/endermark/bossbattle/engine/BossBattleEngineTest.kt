package com.endermark.bossbattle.engine

import com.endermark.bossbattle.model.ArenaTheme
import com.endermark.bossbattle.model.BattleMode
import com.endermark.bossbattle.model.Boss
import com.endermark.bossbattle.model.BossAction
import com.endermark.bossbattle.model.BossLevel
import com.endermark.bossbattle.model.GameStatus
import com.endermark.bossbattle.model.LevelCatalog
import com.endermark.bossbattle.model.Player
import com.endermark.bossbattle.model.Projectile
import com.endermark.bossbattle.model.ProjectileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BossBattleEngineTest {

    @Test
    fun levelCatalogContainsAllThirtyFiveLevels() {
        assertEquals(45, LevelCatalog.levels.size)
        assertFalse(LevelCatalog.levels.any { it.bossName.contains("ALESSIO") || it.bossName.contains("DAISY") || it.bossName.contains("ANDREA") })

        val level15 = LevelCatalog.findById(15)
        assertEquals("DREADNOUGHT STELLARE", level15.bossName)
        assertEquals(BattleMode.FREE_FLIGHT_SHOOTER, level15.mode)
        assertTrue(level15.enableMinions)
        assertFalse(level15.enableWeakPoints)

        val level16 = LevelCatalog.findById(16)
        assertEquals("CORAZZATA AEGIS", level16.bossName)
        assertEquals(BattleMode.FREE_FLIGHT_SHOOTER, level16.mode)
        assertFalse(level16.enableMinions)
        assertTrue(level16.enableWeakPoints)

        val level17 = LevelCatalog.findById(17)
        assertEquals("BASTIONE ORBITALE", level17.bossName)
        assertEquals(BattleMode.FREE_FLIGHT_SHOOTER, level17.mode)
        assertTrue(level17.enableTurretFortress)

        val level18 = LevelCatalog.findById(18)
        assertEquals("LOLLO ZURICH GIGANTE", level18.bossName)
        assertTrue(level18.enableGiantLollo)
        assertFalse(level18.enableFuriousLollo)

        val level19 = LevelCatalog.findById(19)
        assertEquals("LOLLO GIGANTE INFURIATO", level19.bossName)
        assertTrue(level19.enableGiantLollo)
        assertTrue(level19.enableFuriousLollo)
        assertTrue(level19.enableLasers)

        val level20 = LevelCatalog.findById(20)
        assertEquals("LOLLO TECH LEAD", level20.bossName)
        assertTrue(level20.multiPhase)
        assertTrue(level20.enableMinions)
        assertTrue(level20.enableTechLeadLollo)

        val level21 = LevelCatalog.findById(21)
        assertEquals("BOARD OF DIRECTORS", level21.bossName)
        assertEquals(BattleMode.FREE_FLIGHT_SHOOTER, level21.mode)
        assertTrue(level21.enableBoardOfDirectors)

        val level22 = LevelCatalog.findById(22)
        assertEquals("BOARD OF DIRECTORS", level22.bossName)
        assertEquals(BattleMode.MELEE_PLATFORMER, level22.mode)
        assertTrue(level22.enableBoardOfDirectors)
        assertTrue(level22.enablePistol)
        assertTrue(level22.enablePlatforms)
        assertTrue(level22.multiPhase)
        assertEquals(LevelCatalog.LEVEL_1, LevelCatalog.findById(999))
    }

    @Test
    fun engineInitializesBossFromSelectedLevel() {
        val customLevel = BossLevel(
            id = 9,
            title = "LIVELLO 9",
            bossName = "TITANO DI FUOCO",
            subtitle = "Test",
            mode = BattleMode.SHOOTER,
            arenaTheme = ArenaTheme.SPACE,
            bossMaxHp = 150,
            bossBaseSpeed = 300f,
            bossAttackInterval = 0.8f,
            bossEnragedAttackInterval = 0.6f,
            bossProjectileSpeed = 580f,
            bossEnragedProjectileSpeed = 680f
        )

        val engine = BossBattleEngine(level = customLevel)

        assertEquals(customLevel, engine.state.level)
        assertEquals("TITANO DI FUOCO", engine.state.boss.name)
        assertEquals(150, engine.state.boss.hp)
        assertEquals(150, engine.state.boss.maxHp)
    }

    @Test
    fun bossTakesDamageAndHealthBarRatioDecreases() {
        val engine = BossBattleEngine()
        engine.startGame()

        val boss = engine.state.boss
        val initialHp = boss.hp

        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 10
            )
        )

        engine.update(0.016f)

        assertEquals(initialHp - 10, boss.hp)
        assertEquals(0.9f, boss.hpRatio, 0.001f)
        assertEquals(GameStatus.PLAYING, engine.state.status)
    }

    @Test
    fun bossDefeatTriggersVictoryState() {
        val engine = BossBattleEngine()
        engine.startGame()

        val boss = engine.state.boss
        boss.hp = 5

        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 5
            )
        )

        engine.update(0.016f)

        assertEquals(0, boss.hp)
        assertEquals(0f, boss.hpRatio, 0.001f)
        assertEquals(GameStatus.VICTORY, engine.state.status)
    }

    @Test
    fun playerTakesDamageRespectingInvulnerabilityAndLosesAtZeroHp() {
        val engine = BossBattleEngine()
        engine.startGame()

        val player = engine.state.player
        player.hp = 1

        engine.state.projectiles.add(
            Projectile(
                x = player.x,
                y = player.y,
                vx = 0f,
                vy = 0f,
                radius = 18f,
                fromPlayer = false,
                damage = 1
            )
        )

        engine.update(0.016f)

        assertEquals(0, player.hp)
        assertEquals(GameStatus.DEFEAT, engine.state.status)
    }

    @Test
    fun resetRestoresFullBossAndPlayerHealth() {
        val engine = BossBattleEngine()
        engine.startGame()
        engine.state.boss.hp = 20
        engine.state.player.hp = 1

        engine.resetBattle(GameStatus.PLAYING)

        assertEquals(Boss.MAX_HP, engine.state.boss.hp)
        assertEquals(1f, engine.state.boss.hpRatio, 0.001f)
        assertEquals(Player.MAX_HP, engine.state.player.hp)
        assertTrue(engine.state.projectiles.isEmpty())
    }

    @Test
    fun levelTwoSupportsLeftRightJumpAndDoubleJumpOnly() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_2)
        engine.startGame()

        val startX = engine.state.player.x
        engine.setMoveInput(1)
        engine.update(0.05f)
        assertTrue(engine.state.player.x > startX)
        assertEquals(1, engine.state.player.facingDir)

        val afterRightX = engine.state.player.x
        engine.setMoveInput(-1)
        engine.update(0.05f)
        assertTrue(engine.state.player.x < afterRightX)
        assertEquals(-1, engine.state.player.facingDir)

        assertTrue(engine.triggerJump())
        engine.update(0.05f)
        assertFalse(engine.state.player.onGround)
        assertTrue(engine.triggerJump())
        assertFalse(engine.triggerJump())
    }

    @Test
    fun levelThreeShieldBlocksChanProjectilesWithZeroDamage() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_3)
        engine.startGame()

        val player = engine.state.player
        val initialHp = player.hp

        engine.setBlocking(true)
        assertTrue(player.isBlocking)
        assertFalse(engine.triggerMeleeAttack())

        engine.state.projectiles.add(
            Projectile(
                x = player.x,
                y = player.y,
                vx = 0f,
                vy = 0f,
                radius = 20f,
                fromPlayer = false,
                damage = 1,
                kind = ProjectileKind.LANTERN
            )
        )

        engine.update(0.016f)

        assertEquals(initialHp, player.hp)
        assertTrue(player.shieldFlashTimer > 0f)
        assertTrue(engine.state.projectiles.isEmpty())

        engine.setBlocking(false)
        assertFalse(player.isBlocking)
        assertTrue(engine.triggerMeleeAttack())
    }

    @Test
    fun levelFourLolloZurichFiresItalianComplaintsAndPlayerHasNoShield() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_4)
        engine.startGame()

        // Shield is disabled on Level 4
        engine.setBlocking(true)
        assertFalse(engine.state.player.isBlocking)

        // Trigger verbal complaint attack
        engine.state.boss.action = BossAction.TELEGRAPH_SHOCKWAVE
        engine.state.boss.actionTimer = 0.01f
        engine.update(0.02f)

        val complaints = engine.state.projectiles.filter { it.kind == ProjectileKind.COMPLAINT }
        assertTrue(complaints.isNotEmpty())
        assertNotNull(complaints.first().label)
        assertTrue(BossBattleEngine.LOLLO_COMPLAINTS.contains(complaints.first().label))
    }

    @Test
    fun levelFiveIvanoneUsesDroneCameraAndVanishesEasily() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_5)
        engine.startGame()

        // Trigger drone attack
        engine.state.boss.action = BossAction.TELEGRAPH_SHOCKWAVE
        engine.state.boss.actionTimer = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.DRONE })

        // Trigger camera flash attack -> spawns CAMERA_FLASH and vanishes!
        engine.state.projectiles.clear()
        engine.state.boss.action = BossAction.TELEGRAPH_CHARGE
        engine.state.boss.actionTimer = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.CAMERA_FLASH })
        assertTrue(engine.state.boss.isVanished)

        // Reappears after vanishTimer expires
        repeat(20) { engine.update(0.05f) }
        assertFalse(engine.state.boss.isVanished)
    }

    @Test
    fun levelSixLouiseSeducesWithHeartsAndAvoidsClosePlayer() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_6)
        engine.startGame()

        // Seduction hearts attack
        engine.state.boss.action = BossAction.TELEGRAPH_SHOCKWAVE
        engine.state.boss.actionTimer = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.HEART })

        // Avoids player when player gets close
        engine.state.player.x = 400f
        engine.state.boss.x = 480f
        engine.state.boss.action = BossAction.PATROL
        engine.state.boss.attackCooldown = 5f
        val beforeX = engine.state.boss.x
        engine.update(0.05f)
        assertTrue(engine.state.boss.x > beforeX)
    }

    @Test
    fun levelSevenMarcoDiGoogleCameraDatingAndSoundEvents() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_7)
        engine.startGame()

        assertTrue(engine.triggerJump())
        assertTrue(engine.triggerMeleeAttack())

        engine.state.boss.action = BossAction.TELEGRAPH_SHOCKWAVE
        engine.state.boss.actionTimer = 0.01f
        engine.update(0.02f)

        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.CAMERA_FLASH })
        val flex = engine.state.projectiles.firstOrNull { it.kind == ProjectileKind.DATING_FLEX }
        assertNotNull(flex)
        assertEquals("SONO PIENO DI MILIONI!", flex?.label)

        val sounds = engine.drainSoundEvents()
        assertTrue(sounds.contains(com.endermark.bossbattle.model.GameSoundEvent.JUMP))
        assertTrue(sounds.contains(com.endermark.bossbattle.model.GameSoundEvent.ATTACK))
        assertTrue(sounds.contains(com.endermark.bossbattle.model.GameSoundEvent.CAMERA_SHUTTER))
        assertTrue(engine.drainSoundEvents().isEmpty())
    }

    @Test
    fun levelEightCaramelArmorPhasesAndPickups() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_8)
        engine.startGame()

        val boss = engine.state.boss
        val player = engine.state.player
        assertEquals(80, boss.armor)
        assertEquals(1, boss.phase)

        // Collect a Hammer pickup placed on the player
        engine.state.pickups.add(
            com.endermark.bossbattle.model.ArenaPickup(
                x = player.x,
                y = player.y,
                kind = com.endermark.bossbattle.model.PickupKind.WEAPON_HAMMER
            )
        )
        engine.update(0.016f)
        assertEquals(com.endermark.bossbattle.model.WeaponType.HAMMER, player.weapon)
        assertTrue(engine.drainSoundEvents().contains(com.endermark.bossbattle.model.GameSoundEvent.PICKUP))

        // Attack Caramel's armor with Hammer until Armor Break triggers stun
        boss.x = player.x + boss.radius + 30f
        player.facingDir = 1
        repeat(4) {
            player.meleeCooldown = 0f
            engine.triggerMeleeAttack()
            engine.update(0.016f)
        }
        assertEquals(0, boss.armor)
        assertTrue(boss.isStunned)
        assertTrue(engine.drainSoundEvents().contains(com.endermark.bossbattle.model.GameSoundEvent.ARMOR_BREAK))

        // Drop HP below 66% to verify Phase 2 transition and armor re-forge
        boss.hp = 175
        player.meleeCooldown = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(2, boss.phase)
        assertEquals(50, boss.armor)
    }

    @Test
    fun arcadeRemixLevelsFireThemedAttacks() {
        // Level 12: Lollo Zurich in Shooter mode fires Italian complaints
        val lollo = BossBattleEngine(level = LevelCatalog.LEVEL_9)
        lollo.startGame()
        lollo.state.boss.attackCooldown = 0.01f
        lollo.update(0.02f)
        assertTrue(lollo.state.projectiles.any { it.kind == ProjectileKind.COMPLAINT })

        // Level 18: Marco di Google in Shooter mode fires camera flashes & dating flex
        val marco = BossBattleEngine(level = LevelCatalog.LEVEL_12)
        marco.startGame()
        marco.state.boss.attackCooldown = 0.01f
        marco.update(0.02f)
        assertTrue(marco.state.projectiles.any { it.kind == ProjectileKind.CAMERA_FLASH })
        assertTrue(marco.state.projectiles.any { it.kind == ProjectileKind.DATING_FLEX })

        // Level 19: Caramel in Shooter mode fires hot stones and has armor
        val caramel = BossBattleEngine(level = LevelCatalog.LEVEL_13)
        caramel.startGame()
        assertEquals(70, caramel.state.boss.armor)
        caramel.state.boss.attackCooldown = 0.01f
        caramel.update(0.02f)
        assertTrue(caramel.state.projectiles.any { it.kind == ProjectileKind.HOT_STONE })
    }

    @Test
    fun levelTwentyOmegaFinalePlatformsLasersAndPhases() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_14)
        engine.startGame()

        // Moving platforms initialized and moving
        assertEquals(2, engine.state.platforms.size)
        val firstPlat = engine.state.platforms.first()
        val initialPlatX = firstPlat.x
        engine.update(0.05f)
        assertTrue(firstPlat.x != initialPlatX)

        // Player lands on moving platform and resets jumps
        val player = engine.state.player
        player.x = firstPlat.x
        player.y = firstPlat.y - player.radius - 2f
        player.vy = 180f
        player.jumpsRemaining = 0
        engine.update(0.05f)
        assertTrue(player.onGround)
        assertEquals(Player.MAX_JUMPS, player.jumpsRemaining)

        // Omega spawns telegraphed laser beam -> activates and emits LASER_FIRE
        engine.state.boss.action = BossAction.TELEGRAPH_SHOCKWAVE
        engine.state.boss.actionTimer = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.lasers.isNotEmpty())
        val laser = engine.state.lasers.first()
        assertFalse(laser.isActive)

        repeat(20) { engine.update(0.05f) }
        assertTrue(engine.drainSoundEvents().contains(com.endermark.bossbattle.model.GameSoundEvent.LASER_FIRE))

        // Phase 3 transition adds 3rd platform and reforges armor
        engine.state.boss.armor = 0
        engine.state.boss.phase = 2
        engine.state.boss.hp = 120
        engine.state.boss.x = player.x + engine.state.boss.radius + 25f
        player.y = engine.state.boss.y
        player.facingDir = 1
        player.meleeCooldown = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(3, engine.state.boss.phase)
        assertEquals(60, engine.state.boss.armor)
        assertEquals(3, engine.state.platforms.size)
        assertTrue(engine.state.phaseFlashTimer > 0f)
    }

    @Test
    fun levelTwentyOneFreeFlightPadAndMinions() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_15)
        engine.startGame()

        val player = engine.state.player
        val startX = player.x
        val startY = player.y

        // Move diagonally up-right and rotate with pad + fire
        engine.setJoystickInput(1f, -1f)
        engine.setFiring(true)
        engine.update(0.05f)
        assertTrue(player.x > startX)
        assertTrue(player.y < startY)
        assertTrue(engine.state.projectiles.any { it.fromPlayer && it.vx > 0f && it.vy < 0f })

        // Advance time until Dreadnought spawns a minion ship (50% slower spawn rate -> 5.2s)
        engine.setFiring(false)
        repeat(120) { engine.update(0.05f) }
        assertTrue(engine.state.minions.isNotEmpty())

        // Player bolt destroys minion ship
        val minion = engine.state.minions.first()
        minion.hp = 5
        engine.state.projectiles.add(
            Projectile(
                x = minion.x,
                y = minion.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 8
            )
        )
        val countBefore = engine.state.minions.size
        engine.update(0.016f)
        assertEquals(countBefore - 1, engine.state.minions.size)
    }

    @Test
    fun levelTwentyTwoInvincibleUntilThreeWeakPointsDestroyed() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_16)
        engine.startGame()

        val boss = engine.state.boss
        assertEquals(3, engine.state.weakPoints.size)
        assertTrue(engine.state.hasActiveWeakPoints)

        // Advance time: NO minions should ever spawn on Level 22
        repeat(150) { engine.update(0.05f) }
        assertTrue(engine.state.minions.isEmpty())

        // Direct hull hit deals 0 damage while weak points are alive
        val initialHp = boss.hp
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 20
            )
        )
        engine.update(0.016f)
        assertEquals(initialHp, boss.hp)

        // Destroy all 3 weak points (REAR, LEFT, RIGHT)
        for (wp in engine.state.weakPoints) {
            engine.state.projectiles.add(
                Projectile(
                    x = boss.x + wp.offsetX,
                    y = boss.y + wp.offsetY,
                    vx = 0f,
                    vy = 0f,
                    radius = 12f,
                    fromPlayer = true,
                    damage = wp.maxHp
                )
            )
            engine.update(0.016f)
            assertTrue(wp.isDestroyed)
        }
        assertFalse(engine.state.hasActiveWeakPoints)

        // Now direct hull hit damages the boss!
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 20
            )
        )
        engine.update(0.016f)
        assertEquals(initialHp - 20, boss.hp)
    }

    @Test
    fun levelTwentyThreePerimeterTurretsUnlockTopMegaTurret() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_17)
        engine.startGame()

        val boss = engine.state.boss
        assertEquals(8, engine.state.turrets.size)
        assertTrue(engine.state.hasActiveTurrets)

        // Advance time: perimeter turrets fire at player, no minions spawn
        repeat(40) { engine.update(0.05f) }
        assertTrue(engine.state.minions.isEmpty())
        assertTrue(engine.state.projectiles.any { !it.fromPlayer })

        // Top mega-turret is locked/invincible while perimeter turrets remain
        val initialHp = boss.hp
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 25
            )
        )
        engine.update(0.016f)
        assertEquals(initialHp, boss.hp)

        // Destroy all 8 perimeter turrets
        for (turret in engine.state.turrets) {
            engine.state.projectiles.add(
                Projectile(
                    x = turret.x,
                    y = turret.y,
                    vx = 0f,
                    vy = 0f,
                    radius = 12f,
                    fromPlayer = true,
                    damage = turret.maxHp
                )
            )
            engine.update(0.016f)
            assertTrue(turret.isDestroyed)
        }
        assertFalse(engine.state.hasActiveTurrets)

        // Top mega-turret is now unlocked, takes damage, and fires back
        engine.state.projectiles.clear()
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 25
            )
        )
        engine.update(0.016f)
        assertEquals(initialHp - 25, boss.hp)

        boss.attackCooldown = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.count { !it.fromPlayer } >= 5)
    }

    @Test
    fun levelTwentyFourGiantLolloIngolfatoByTvAndSofa() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_18)
        engine.startGame()

        val boss = engine.state.boss
        assertFalse(engine.state.isLolloIngolfato)

        // Attack cycle produces TV, SOFA, and COMPUTER
        boss.attackCooldown = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.TV })
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.COMPUTER })

        boss.attackCooldown = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.SOFA })

        // Normal player bolt deals 0 damage while NOT ingolfato
        val initialHp = boss.hp
        engine.state.projectiles.clear()
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 20
            )
        )
        engine.update(0.016f)
        assertEquals(initialHp, boss.hp)

        // Shooting a hostile TV reflects it back toward Lollo
        val tv = Projectile(
            x = boss.x,
            y = boss.y + 320f,
            vx = 0f,
            vy = 300f,
            radius = 34f,
            fromPlayer = false,
            damage = 1,
            kind = ProjectileKind.TV
        )
        val bolt = Projectile(
            x = tv.x,
            y = tv.y,
            vx = 0f,
            vy = -500f,
            radius = 12f,
            fromPlayer = true,
            damage = 8,
            kind = ProjectileKind.PLAYER_BOLT
        )
        engine.state.projectiles.add(tv)
        engine.state.projectiles.add(bolt)
        engine.update(0.016f)
        assertTrue(tv.fromPlayer)
        assertTrue(tv.vy < 0f)

        // Bounce TV into Lollo -> lolloTvHit = true, not ingolfato yet
        tv.x = boss.x
        tv.y = boss.y
        engine.update(0.016f)
        assertTrue(engine.state.lolloTvHit)
        assertFalse(engine.state.isLolloIngolfato)

        // Bounce SOFA into Lollo -> triggers INGOLFATO!
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = -500f,
                radius = 38f,
                fromPlayer = true,
                damage = 1,
                kind = ProjectileKind.SOFA
            )
        )
        engine.update(0.016f)
        assertTrue(engine.state.isLolloIngolfato)

        // Now player bolt damages Giant Lollo!
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 20
            )
        )
        engine.update(0.016f)
        assertEquals(initialHp - 20, boss.hp)
    }

    @Test
    fun levelTwentyFiveFuriousLolloHalfIngolfatoLasersAndRageBurst() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_19)
        engine.startGame()

        val boss = engine.state.boss
        // Advance time until Furious Lollo spawns a laser beam (> 2.6s)
        repeat(60) { engine.update(0.05f) }
        assertTrue(engine.state.lasers.isNotEmpty())

        // Bounce TV + SOFA into Furious Lollo -> triggers half-duration INGOLFATO (3.25s) & clears lasers
        engine.state.projectiles.clear()
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = -500f,
                radius = 34f,
                fromPlayer = true,
                damage = 1,
                kind = ProjectileKind.TV
            )
        )
        engine.state.projectiles.add(
            Projectile(
                x = boss.x,
                y = boss.y,
                vx = 0f,
                vy = -500f,
                radius = 38f,
                fromPlayer = true,
                damage = 1,
                kind = ProjectileKind.SOFA
            )
        )
        engine.update(0.016f)
        assertTrue(engine.state.isLolloIngolfato)
        assertTrue(engine.state.lolloIngolfatoTimer in 3.0f..3.3f)
        assertTrue(engine.state.lasers.isEmpty())

        // Advance past 3.25s: ingolfato ends and Furious Lollo unleashes 8-way rage burst!
        engine.state.projectiles.clear()
        repeat(70) { engine.update(0.05f) }
        assertFalse(engine.state.isLolloIngolfato)
        assertTrue(engine.state.projectiles.count { !it.fromPlayer } >= 8)
    }

    @Test
    fun levelTwentySixTechLeadLolloThreePhasesKamikazeAndFarts() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_20)
        engine.startGame()

        val boss = engine.state.boss
        val player = engine.state.player
        assertEquals(1, boss.phase)

        // Advance time until kamikaze programmer spawns and chases player
        repeat(120) { engine.update(0.05f) }
        assertTrue(engine.state.minions.isNotEmpty())
        val kamikaze = engine.state.minions.first()
        val distBefore = kotlin.math.hypot(player.x - kamikaze.x, player.y - kamikaze.y)
        engine.update(0.05f)
        val distAfter = kotlin.math.hypot(player.x - kamikaze.x, player.y - kamikaze.y)
        assertTrue(distAfter < distBefore)

        // Kamikaze explodes on contact with player
        player.invulnerableTimer = 0f
        kamikaze.x = player.x
        kamikaze.y = player.y
        val minionsBefore = engine.state.minions.size
        val hpBefore = player.hp
        engine.update(0.016f)
        assertEquals(minionsBefore - 1, engine.state.minions.size)
        assertEquals(hpBefore - 1, player.hp)

        // Drop HP to trigger Phase 2 (<= 66%) and Phase 3 (<= 33%), no armor reforged
        boss.hp = (boss.maxHp * 0.65f).toInt()
        engine.state.projectiles.add(
            Projectile(x = boss.x, y = boss.y, vx = 0f, vy = 0f, radius = 12f, fromPlayer = true, damage = 10)
        )
        engine.update(0.016f)
        assertEquals(2, boss.phase)
        assertEquals(0, boss.armor)

        boss.hp = (boss.maxHp * 0.32f).toInt()
        engine.state.projectiles.add(
            Projectile(x = boss.x, y = boss.y, vx = 0f, vy = 0f, radius = 12f, fromPlayer = true, damage = 10)
        )
        engine.update(0.016f)
        assertEquals(3, boss.phase)
        assertEquals(0, boss.armor)

        // Phase 3: takes ONLY HALF damage (20 -> 10) and shoots FART_CLOUDs!
        val phase3Hp = boss.hp
        engine.state.projectiles.clear()
        engine.state.projectiles.add(
            Projectile(x = boss.x, y = boss.y, vx = 0f, vy = 0f, radius = 12f, fromPlayer = true, damage = 20)
        )
        engine.update(0.016f)
        assertEquals(phase3Hp - 10, boss.hp)

        boss.attackCooldown = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.FART_CLOUD })
    }

    @Test
    fun levelTwentySevenBoardOfDirectorsDualHealthBarsAndSuperCeo() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_21)
        engine.startGame()

        val lollo = engine.state.boss
        val ivanone = engine.state.secondaryBoss
        assertNotNull(ivanone)
        assertEquals("LOLLO ZURICH", lollo.name)
        assertEquals("IVANONE", ivanone!!.name)
        assertEquals(220, lollo.hp)
        assertEquals(220, ivanone.hp)

        // Both directors fire their signature attacks
        lollo.attackCooldown = 0.01f
        ivanone.attackCooldown = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.COMPLAINT })
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.CAMERA_FLASH })

        // Defeating Lollo alone does NOT trigger victory; Ivanone enters Super-CEO mode (phase 2 + heal)
        lollo.hp = 10
        ivanone.hp = 150
        engine.state.projectiles.clear()
        engine.state.projectiles.add(
            Projectile(x = lollo.x, y = lollo.y, vx = 0f, vy = 0f, radius = 12f, fromPlayer = true, damage = 20)
        )
        engine.update(0.016f)
        assertEquals(0, lollo.hp)
        assertEquals(GameStatus.PLAYING, engine.state.status)
        assertEquals(2, ivanone.phase)
        assertEquals(180, ivanone.hp)

        // Defeating Ivanone too triggers VICTORY!
        ivanone.hp = 10
        engine.state.projectiles.add(
            Projectile(x = ivanone.x, y = ivanone.y, vx = 0f, vy = 0f, radius = 12f, fromPlayer = true, damage = 20)
        )
        engine.update(0.016f)
        assertEquals(0, ivanone.hp)
        assertEquals(GameStatus.VICTORY, engine.state.status)
    }

    @Test
    fun levelTwentyEightBoardPlatformerPistolAndThreePhases() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_22)
        engine.startGame()

        val lollo = engine.state.boss
        val ivanone = engine.state.secondaryBoss
        assertNotNull(ivanone)
        assertTrue(engine.state.platforms.isNotEmpty())
        assertEquals(1, lollo.phase)
        assertEquals(1, ivanone!!.phase)

        // Platformer character fires horizontal pistol bullet with triggerMeleeAttack()
        engine.state.player.facingDir = 1
        assertTrue(engine.triggerMeleeAttack())
        val bullet = engine.state.projectiles.firstOrNull { it.fromPlayer && it.kind == ProjectileKind.PLAYER_BOLT }
        assertNotNull(bullet)
        assertTrue(bullet!!.vx > 0f)
        assertEquals(0f, bullet.vy, 0.01f)

        // Drop combined Board HP below 66% -> Phase 2 (shockwaves unlocked!)
        lollo.hp = 150
        ivanone.hp = 150
        engine.update(0.016f)
        assertEquals(2, lollo.phase)
        assertEquals(2, ivanone.phase)

        lollo.attackCooldown = 0.01f
        engine.update(0.02f)
        assertTrue(engine.state.projectiles.any { it.kind == ProjectileKind.SHOCKWAVE })

        // Drop combined Board HP below 33% -> Phase 3!
        lollo.hp = 70
        ivanone.hp = 70
        engine.update(0.016f)
        assertEquals(3, lollo.phase)
        assertEquals(3, ivanone.phase)
    }

    @Test
    fun efestoLevel30FourPhasesAndMechanicsWork() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_30)
        engine.startGame()
        // Skip intro dialog
        engine.state.introDialogTimer = 0f

        assertEquals(1, engine.state.boss.phase)
        assertEquals(400, engine.state.boss.maxHp)
        assertEquals(3, engine.state.platforms.size)

        // Zero contact damage when touching Efesto
        engine.state.player.x = engine.state.boss.x
        engine.state.player.y = engine.state.boss.y
        val hpBefore = engine.state.player.hp
        engine.update(0.016f)
        assertEquals(hpBefore, engine.state.player.hp)

        // Push to Phase 2 (<= 75% HP): Magma Tide + Magma Armor + 2 Cyan Cooling Valves!
        engine.state.boss.hp = 301
        engine.state.player.x = engine.state.boss.x - 50f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(2, engine.state.boss.phase)
        assertTrue(engine.state.internal.forgeArmorActive)
        assertEquals(2, engine.state.internal.forgeValvesRemaining)
        assertTrue(engine.state.internal.forgeLavaActive > 0f)
        assertEquals(5, engine.state.platforms.size)

        // Slash both Cooling Valves -> shatters Magma Armor and stuns Efesto!
        engine.state.internal.forgeTransitionTimer = 0f
        for (valve in engine.state.barriers.toList()) {
            engine.state.player.x = valve.x - 36f
            engine.state.player.y = valve.y
            engine.state.player.facingDir = 1
            engine.state.player.meleeCooldown = 0f
            engine.state.player.meleeTimer = 0f
            engine.triggerMeleeAttack()
            engine.update(0.016f)
        }
        assertFalse(engine.state.internal.forgeArmorActive)
        assertTrue(engine.state.boss.isStunned)

        // Push to Phase 3 (<= 50% HP): 5 multi-tier bridges, magma recedes!
        engine.state.boss.hp = 201
        engine.state.player.x = engine.state.boss.x - 40f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.state.player.meleeCooldown = 0f
        engine.state.player.meleeTimer = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(3, engine.state.boss.phase)
        assertEquals(0f, engine.state.internal.forgeLavaActive)
        assertEquals(5, engine.state.platforms.size)

        // Push to Phase 4 (<= 25% HP): 2 tactical side platforms!
        engine.state.internal.forgeTransitionTimer = 0f
        engine.state.boss.hp = 101
        engine.state.player.x = engine.state.boss.x - 40f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.state.player.meleeCooldown = 0f
        engine.state.player.meleeTimer = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(4, engine.state.boss.phase)
        assertEquals(2, engine.state.platforms.size)
    }

    @Test
    fun sigridLevel31FourPhasesAndPerPhaseMusicWork() {
        // Verify 4 distinct soundtracks across Sigrid's 4 phases!
        val tracks = (1..4).map { com.endermark.bossbattle.audio.BossSoundtracks.forLevel(31, it) }
        assertEquals(4, tracks.map { it.stepMs }.toSet().size)

        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_31)
        engine.startGame()
        engine.state.introDialogTimer = 0f

        assertEquals(1, engine.state.boss.phase)
        assertEquals(380, engine.state.boss.maxHp)
        assertEquals(3, engine.state.platforms.size)

        // Zero contact damage
        engine.state.player.x = engine.state.boss.x
        engine.state.player.y = engine.state.boss.y
        val hpBefore = engine.state.player.hp
        engine.update(0.016f)
        assertEquals(hpBefore, engine.state.player.hp)

        // Push to Phase 2 (<= 75% HP): Main Stage Festival + 2 DJ Speakers + "OK, I GO TO BED!"
        engine.state.boss.hp = 286
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(2, engine.state.boss.phase)
        assertEquals("OK, I GO TO BED!", engine.state.internal.sigridShoutText)
        assertTrue(engine.state.internal.sigridFestivalShield)
        assertEquals(2, engine.state.internal.sigridSpeakersRemaining)
        assertEquals(4, engine.state.platforms.size)

        // Slash both DJ Speakers -> shatters Festival Shield & stuns Sigrid!
        engine.state.internal.sigridTransitionTimer = 0f
        for (speaker in engine.state.barriers.toList()) {
            engine.state.player.x = speaker.x - 36f
            engine.state.player.y = speaker.y
            engine.state.player.facingDir = 1
            engine.state.player.meleeCooldown = 0f
            engine.state.player.meleeTimer = 0f
            engine.triggerMeleeAttack()
            engine.update(0.016f)
        }
        assertFalse(engine.state.internal.sigridFestivalShield)
        assertTrue(engine.state.boss.isStunned)
        assertEquals("NOOO THE BEAT!!", engine.state.internal.sigridShoutText)

        // Push to Phase 3 (<= 50% HP): Alpine Ski Slalom (5 snow ramps)
        engine.state.boss.hp = 191
        engine.state.player.x = engine.state.boss.x - 40f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.state.player.meleeCooldown = 0f
        engine.state.player.meleeTimer = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(3, engine.state.boss.phase)
        assertEquals("OK, I GO TO BED!", engine.state.internal.sigridShoutText)
        assertEquals(5, engine.state.platforms.size)

        // Push to Phase 4 (<= 25% HP): Afterparty Sprint Finale (2 tactical side platforms)
        engine.state.internal.sigridTransitionTimer = 0f
        engine.state.boss.hp = 96
        engine.state.player.x = engine.state.boss.x - 40f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.state.player.meleeCooldown = 0f
        engine.state.player.meleeTimer = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(4, engine.state.boss.phase)
        assertEquals("OK, I GO TO BED!", engine.state.internal.sigridShoutText)
        assertEquals(2, engine.state.platforms.size)
    }

    @Test
    fun nevanLevel32Dmc3MechanicsWork() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_32)
        engine.startGame()
        engine.state.introDialogTimer = 0f

        assertEquals(1, engine.state.boss.phase)
        assertEquals(380, engine.state.boss.maxHp)
        assertEquals(48, engine.state.boss.armor)
        assertEquals(3, engine.state.platforms.size)

        // While Bat Cloak (armor > 0) is active: 0 HP damage to Nevan!
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(380, engine.state.boss.hp) // Strictly 0 HP damage!
        assertTrue(engine.state.boss.armor < 48) // Bat Cloak took the hit!

        // Break Bat Cloak -> Nevan drops exposed & stunned -> takes full HP damage!
        engine.state.boss.armor = 10
        engine.state.player.meleeCooldown = 0f
        engine.state.player.meleeTimer = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(0, engine.state.boss.armor)
        assertTrue(engine.state.boss.isStunned)
        assertEquals(380, engine.state.boss.hp)

        // Now hit exposed Nevan -> HP drops!
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.state.player.meleeCooldown = 0f
        engine.state.player.meleeTimer = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertTrue(engine.state.boss.hp < 380)

        // Push to Phase 2 (<= 65% HP): Floor Electrification telegraph activates & Bat Cloak restores!
        engine.state.boss.hp = 248
        engine.state.boss.armor = 0
        engine.state.player.meleeCooldown = 0f
        engine.state.player.meleeTimer = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(2, engine.state.boss.phase)
        assertTrue(engine.state.internal.nevanFloorTelegraph > 0f)
        assertEquals(48, engine.state.boss.armor)

        // Push to Phase 3 (<= 35% HP): Vampiric Kiss phase!
        engine.state.internal.nevanTransitionTimer = 0f
        engine.state.boss.hp = 134
        engine.state.boss.armor = 0
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.state.player.meleeCooldown = 0f
        engine.state.player.meleeTimer = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(3, engine.state.boss.phase)
        assertEquals("SUGAR...", engine.state.internal.nevanShoutText)

        // Simulate Vampiric Kiss grab -> steals 1 HP from player & heals Nevan +35 HP!
        engine.state.internal.nevanTransitionTimer = 0f
        engine.state.internal.nevanKissTimer = 0.4f
        engine.state.internal.nevanKissHit = false
        engine.state.internal.nevanKissVx = 0f
        engine.state.internal.nevanKissVy = 0f
        engine.state.player.invulnerableTimer = 0f
        engine.state.player.x = engine.state.boss.x
        engine.state.player.y = engine.state.boss.y
        val playerHpBefore = engine.state.player.hp
        val nevanHpBefore = engine.state.boss.hp
        engine.update(0.016f)
        assertEquals(playerHpBefore - 1, engine.state.player.hp)
        assertEquals(nevanHpBefore + 35, engine.state.boss.hp)
    }

    @Test
    fun bombermanLevels33To35Work() {
        for (level in listOf(LevelCatalog.LEVEL_33, LevelCatalog.LEVEL_34, LevelCatalog.LEVEL_35)) {
            val engine = BossBattleEngine(level = level)
            engine.startGame()
            assertTrue(level.enableBomberman)
            assertTrue(engine.state.internal.bomberGrid.any { it == 1 }) // Pillars
            assertTrue(engine.state.internal.bomberGrid.any { it == 2 }) // Destructible crates

            // Place player bomb via firing input
            engine.setFiring(true)
            engine.update(0.016f)
            engine.setFiring(false)
            assertEquals(1, engine.state.internal.bomberBombs.count { it.fromPlayer })

            // Move boss onto bomb blast cell and detonate -> boss takes damage!
            val bomb = engine.state.internal.bomberBombs.first { it.fromPlayer }
            engine.state.boss.x = 50f + (bomb.col + 0.5f) * 100f
            engine.state.boss.y = 220f + (bomb.row + 0.5f) * 100f
            engine.state.player.x = 50f + 8.5f * 100f
            engine.state.player.y = 220f + 8.5f * 100f
            bomb.fuse = 0.01f
            val hpBefore = engine.state.boss.hp
            engine.update(0.02f)
            assertTrue(engine.state.internal.bomberFlames.isNotEmpty())
            assertTrue(engine.state.boss.hp < hpBefore)

            // Verify flames disappear cleanly within 0.5s!
            engine.state.boss.attackCooldown = 99f
            repeat(35) { engine.update(0.016f) }
            assertTrue(engine.state.internal.bomberFlames.isEmpty())
        }
    }

    @Test
    fun arcadeLevels36To38QixMrDoAmidarWork() {
        // Level 36: QIX — launch into arena, carve a rectangle, claim territory & damage Qix!
        val qix = BossBattleEngine(level = LevelCatalog.LEVEL_36)
        qix.startGame()
        assertTrue(LevelCatalog.LEVEL_36.enableQix)
        val qixHp0 = qix.state.boss.hp
        qix.state.boss.x = 50f + 10.5f * 20f
        qix.state.boss.y = 220f + 10.5f * 20f
        qix.setJoystickInput(0f, -1f)
        repeat(20) { qix.update(0.016f) } // draw up into arena
        assertTrue(qix.state.internal.qixDrawing)
        qix.setJoystickInput(1f, 0f)
        repeat(80) { qix.update(0.016f) } // reconnect to right border -> flood fill!
        assertFalse(qix.state.internal.qixDrawing)
        assertTrue(qix.state.internal.qixClaimedRatio > 0.05f)
        assertTrue(qix.state.boss.hp < qixHp0)

        // Level 37: MR. DO! — dig cherries, throw Power Ball, drop falling apple on boss!
        val mrDo = BossBattleEngine(level = LevelCatalog.LEVEL_37)
        mrDo.startGame()
        assertTrue(LevelCatalog.LEVEL_37.enableMrDo)
        assertTrue(mrDo.state.internal.mrDoCherriesLeft > 0)
        assertTrue(mrDo.state.internal.mrDoApples.isNotEmpty())
        mrDo.setFiring(true)
        mrDo.update(0.016f)
        mrDo.setFiring(false)
        assertTrue(mrDo.state.internal.mrDoBallActive)

        // Level 38: AMIDAR — paint all 4 edges of a box to fill it & damage boss, plus JUMP!
        val amidar = BossBattleEngine(level = LevelCatalog.LEVEL_38)
        amidar.startGame()
        assertTrue(LevelCatalog.LEVEL_38.enableAmidar)
        val amidarHp0 = amidar.state.boss.hp
        // Paint box (0,4): top, left, right, then walk bottom edge to close it!
        amidar.state.internal.amidarHSegs[4 * 6 + 0] = 1
        amidar.state.internal.amidarVSegs[4 * 7 + 0] = 1
        amidar.state.internal.amidarVSegs[4 * 7 + 1] = 1
        amidar.setJoystickInput(1f, 0f)
        repeat(25) { amidar.update(0.016f) }
        assertTrue(amidar.state.internal.amidarBoxesFilled >= 1)
        assertTrue(amidar.state.boss.hp < amidarHp0)
        // Test JUMP button
        amidar.setFiring(true)
        amidar.update(0.016f)
        amidar.setFiring(false)
        assertTrue(amidar.state.internal.amidarJumpTimer > 0f)
        assertEquals(2, amidar.state.internal.amidarJumpsLeft)
    }

    @Test
    fun sigridMuseConcertLevel39FourPhasesWork() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_39)
        engine.startGame()
        engine.state.introDialogTimer = 0f
        assertTrue(LevelCatalog.LEVEL_39.enableSigridMuse)
        assertEquals(1, engine.state.boss.phase)
        assertEquals(3, engine.state.platforms.size)

        // Drop HP to trigger Phase 2 (Plug In Baby: 2 Muse Amps + Lasers!)
        engine.state.boss.hp = (engine.state.boss.maxHp * 0.70f).toInt()
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(2, engine.state.boss.phase)
        assertTrue(engine.state.internal.sigridFestivalShield)
        assertEquals(2, engine.state.barriers.size)

        // Drop HP to trigger Phase 3 (Knights of Cydonia)
        engine.state.boss.hp = (engine.state.boss.maxHp * 0.42f).toInt()
        engine.state.internal.sigridTransitionTimer = 0f
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.meleeCooldown = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(3, engine.state.boss.phase)

        // Drop HP to trigger Phase 4 (Encore: OK, I GO TO BED!)
        engine.state.boss.hp = (engine.state.boss.maxHp * 0.14f).toInt()
        engine.state.internal.sigridTransitionTimer = 0f
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.meleeCooldown = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(4, engine.state.boss.phase)
        assertTrue(engine.state.internal.sigridShoutText.contains("GO TO BED"))
    }

    @Test
    fun auroraValkyrieLevel40ThreePhasesWork() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_40)
        engine.startGame()
        engine.state.introDialogTimer = 0f
        assertTrue(LevelCatalog.LEVEL_40.enableAuroraValkyrie)
        assertEquals(1, engine.state.boss.phase)
        assertEquals(3, engine.state.platforms.size)

        // Phase 2: Prismatic Symphony (2 Aurora Crystals + Shield!)
        engine.update(0.016f)
        engine.state.boss.hp = (engine.state.boss.maxHp * 0.64f).toInt()
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.vy = 0f
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(2, engine.state.boss.phase)
        assertTrue(engine.state.internal.sigridFestivalShield)
        assertEquals(2, engine.state.barriers.size)

        // Phase 3: Celestial Apotheosis
        engine.state.boss.hp = (engine.state.boss.maxHp * 0.30f).toInt()
        engine.state.internal.sigridTransitionTimer = 0f
        engine.update(0.016f)
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.vy = 0f
        engine.state.player.meleeCooldown = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals(3, engine.state.boss.phase)
    }

    @Test
    fun nightmareKingLevel41ChoreographyAndHitstopWork() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_41)
        engine.startGame()
        engine.state.introDialogTimer = 0f
        assertTrue(LevelCatalog.LEVEL_41.enableNightmareKing)
        assertEquals(ArenaTheme.NIGHTMARE_SANCTUM, LevelCatalog.LEVEL_41.arenaTheme)
        assertEquals(1, engine.state.boss.phase)
        assertEquals(0, engine.state.platforms.size)

        // Step past initial bow so Grimm is active and ready
        repeat(6) { engine.update(0.05f) }
        val hpBefore = engine.state.boss.hp
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.vy = 0f
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertTrue("Grimm should take damage from Nail slash", engine.state.boss.hp < hpBefore)
        assertTrue("Hitstop freeze-frame should trigger on hit", engine.state.internal.hitstopTimer > 0f)
        assertTrue("Screen shake should trigger on hit", engine.state.internal.screenShakeTimer > 0f)

        // Advance through hitstop and trigger Pufferfish at 75% HP
        engine.state.internal.hitstopTimer = 0f
        engine.state.boss.hp = (engine.state.boss.maxHp * 0.72f).toInt()
        engine.state.internal.nkgState = 0
        engine.state.internal.nkgStateTimer = 0f
        engine.update(0.05f)
        assertEquals(11, engine.state.internal.nkgState) // PUFFERFISH!
    }

    @Test
    fun samuraiDuelLevel42NoShieldAndPostureWork() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_42)
        engine.startGame()
        engine.state.introDialogTimer = 0f
        assertTrue(LevelCatalog.LEVEL_42.enableSamuraiDuel)
        assertFalse("Level 42 must NOT have shield", LevelCatalog.LEVEL_42.hasShield)
        assertEquals(ArenaTheme.CRIMSON_TORII, LevelCatalog.LEVEL_42.arenaTheme)

        // Trying to block must have no effect!
        engine.setBlocking(true)
        assertFalse(engine.state.player.isBlocking)

        // Hit Kurohane and verify hitstop + screen shake
        repeat(6) { engine.update(0.05f) }
        val hpBefore = engine.state.boss.hp
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.vy = 0f
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertTrue(engine.state.boss.hp < hpBefore)
        assertTrue(engine.state.internal.hitstopTimer > 0f)
        assertTrue(engine.state.internal.screenShakeTimer > 0f)
    }

    @Test
    fun eventHorizonLevel43SpaceshipPhasesWork() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_43)
        engine.startGame()
        engine.state.introDialogTimer = 0f
        assertTrue(LevelCatalog.LEVEL_43.enableEventHorizon)
        assertEquals(BattleMode.FREE_FLIGHT_SHOOTER, LevelCatalog.LEVEL_43.mode)
        assertEquals(ArenaTheme.EVENT_HORIZON, LevelCatalog.LEVEL_43.arenaTheme)

        // Twin wing plasma cannons fire 2 bolts!
        engine.setFiring(true)
        engine.update(0.016f)
        assertEquals(2, engine.state.projectiles.count { it.fromPlayer })

        // Transition to Phase 2 at <= 66% HP spawns 2 Singularity Satellites
        engine.state.boss.hp = (engine.state.boss.maxHp * 0.65f).toInt()
        engine.state.projectiles.add(
            Projectile(
                x = engine.state.boss.x,
                y = engine.state.boss.y,
                vx = 0f,
                vy = 0f,
                radius = 12f,
                fromPlayer = true,
                damage = 10
            )
        )
        engine.update(0.016f)
        assertEquals(2, engine.state.boss.phase)
        assertEquals(2, engine.state.turrets.size)
    }

    @Test
    fun nevanDmc3Level44ZeroDamageShieldAndMovesWork() {
        assertFalse("Level 41 Grimm must NOT have shield", LevelCatalog.LEVEL_41.hasShield)
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_44)
        engine.startGame()
        engine.state.introDialogTimer = 0f
        assertTrue(LevelCatalog.LEVEL_44.enableNevanDmc3)
        assertFalse("Level 44 Nevan DMC3 must NOT have shield", LevelCatalog.LEVEL_44.hasShield)
        assertEquals(ArenaTheme.DMC3_OPERA, LevelCatalog.LEVEL_44.arenaTheme)
        assertEquals(2, engine.state.platforms.size)
        assertTrue(engine.state.boss.armor > 0)

        // While Bat Cloak is up, Nevan takes ZERO HP damage and armor decreases!
        val hpBefore = engine.state.boss.hp
        val armorBefore = engine.state.boss.armor
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.vy = 0f
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals("Nevan must take 0 HP damage while bat cloak is up", hpBefore, engine.state.boss.hp)
        assertTrue("Bat cloak armor must decrease on hit", engine.state.boss.armor < armorBefore)
        assertTrue("Hitstop should trigger on bat cloak hit", engine.state.internal.hitstopTimer > 0f)
        assertTrue("Style rank points should increase", engine.state.internal.nkgHitsToStagger > 0)
    }

    @Test
    fun nTropyLevel45BridgeAndExhaustionWork() {
        val engine = BossBattleEngine(level = LevelCatalog.LEVEL_45)
        engine.startGame()
        engine.state.introDialogTimer = 0f
        assertTrue(LevelCatalog.LEVEL_45.enableNTropy)
        assertFalse(LevelCatalog.LEVEL_45.hasShield)
        assertEquals(ArenaTheme.TIME_TWISTER, LevelCatalog.LEVEL_45.arenaTheme)
        assertEquals("Bridge must start absent", 0, engine.state.platforms.size)

        // While N. Tropy is NOT exhausted, his Chrono-Shield blocks damage!
        val hpBefore = engine.state.boss.hp
        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.vy = 0f
        engine.state.player.facingDir = 1
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertEquals("N. Tropy must take 0 damage while Chrono-Shield is active", hpBefore, engine.state.boss.hp)

        // Trigger exhaustion -> 3 golden stepping stones materialize across the chasm & he takes Spin damage!
        engine.state.internal.nkgState = 0
        engine.state.internal.nkgAttackCount = 3
        engine.state.internal.nkgStateTimer = 0f
        engine.update(0.016f)
        assertEquals(12, engine.state.internal.nkgState)
        assertEquals(3, engine.state.platforms.size)

        engine.state.player.x = engine.state.boss.x - 45f
        engine.state.player.y = engine.state.boss.y
        engine.state.player.vy = 0f
        engine.state.player.meleeCooldown = 0f
        engine.triggerMeleeAttack()
        engine.update(0.016f)
        assertTrue("Exhausted N. Tropy should take Spin Attack damage", engine.state.boss.hp < hpBefore)
        assertTrue("Hitstop should trigger on Spin Attack hit", engine.state.internal.hitstopTimer > 0f)
    }
}




