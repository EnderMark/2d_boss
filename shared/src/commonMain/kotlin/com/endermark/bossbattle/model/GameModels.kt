package com.endermark.bossbattle.model

enum class GameStatus {
    READY,
    PLAYING,
    VICTORY,
    DEFEAT
}

enum class BossAction {
    PATROL,
    TELEGRAPH_SHOCKWAVE,
    TELEGRAPH_CHARGE,
    CHARGING,
    TELEGRAPH_DIVE,
    DIVING,
    TELEGRAPH_VOLLEY,
    TELEGRAPH_PILLARS
}

enum class ProjectileKind {
    PLAYER_BOLT,
    BOSS_ORB,
    SHOCKWAVE,
    LANTERN,
    COMPLAINT,
    DRONE,
    CAMERA_FLASH,
    TAX_FORM,
    WEIRD_TOOTH,
    HEART,
    SCREAM_WAVE,
    RICE_CHICKEN,
    DATING_FLEX,
    HOT_STONE,
    COMPUTER,
    SOFA,
    TV,
    FART_CLOUD,
    REFLECTABLE_ORB,
    LUNAR_BOMB,
    FORGE_HAMMER,
    MAGMA_SLAG,
    SIGRID_PAN,
    SIGRID_VOICE_WAVE,
    SIGRID_SNOWBALL,
    NEVAN_BAT,
    NEVAN_BLADE
}

enum class WeaponType(val displayName: String) {
    SWORD("SPADA"),
    HAMMER("MARTELLO"),
    KATANA("KATANA"),
    SPEAR("LANCIA")
}

enum class PickupKind(val label: String) {
    WEAPON_HAMMER("MARTELLO"),
    WEAPON_KATANA("KATANA"),
    WEAPON_SPEAR("LANCIA"),
    HEAL("+1 VITA"),
    SPEED_BOOST("VELOCITÀ"),
    POWER_SURGE("FURIA x2")
}

enum class GameSoundEvent {
    JUMP,
    DOUBLE_JUMP,
    ATTACK,
    PLAYER_SHOT,
    BOSS_HIT,
    PLAYER_HIT,
    SHIELD_BLOCK,
    BOSS_ATTACK,
    BOSS_CHARGE,
    BOSS_VANISH,
    CAMERA_SHUTTER,
    PICKUP,
    ARMOR_BREAK,
    LASER_FIRE,
    VICTORY,
    DEFEAT
}

class ArenaPickup(
    val x: Float,
    val y: Float,
    val radius: Float = 32f,
    val kind: PickupKind,
    var life: Float = 11f
)

class MovingPlatform(
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float = 22f,
    var vx: Float,
    val minX: Float,
    val maxX: Float,
    val isBreakable: Boolean = false,
    var crumbleTimer: Float = 0f,
    var respawnTimer: Float = 0f,
    var spawnTimer: Float = 0f
) {
    val isBroken: Boolean
        get() = respawnTimer > 0f
}

class LaserBeam(
    val isHorizontal: Boolean,
    val position: Float,
    val thickness: Float = 44f,
    var telegraphTimer: Float = 0.78f,
    var activeTimer: Float = 0.55f,
    var firedSound: Boolean = false
) {
    val isActive: Boolean
        get() = telegraphTimer <= 0f && activeTimer > 0f
}

class MinionShip(
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    val radius: Float = 26f,
    var hp: Int = MAX_HP,
    val maxHp: Int = MAX_HP,
    var angle: Float = 1.5708f,
    var fireCooldown: Float = 1.5f,
    var hitFlashTimer: Float = 0f
) {
    companion object {
        const val MAX_HP = 15
    }
}

class BossWeakPoint(
    val id: String,
    val offsetX: Float,
    val offsetY: Float,
    val radius: Float = 28f,
    var hp: Int = MAX_HP,
    val maxHp: Int = MAX_HP,
    var hitFlashTimer: Float = 0f
) {
    val isDestroyed: Boolean
        get() = hp <= 0

    val hpRatio: Float
        get() = (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)

    companion object {
        const val MAX_HP = 40
    }
}

class ArenaTurret(
    val id: Int,
    val x: Float,
    val y: Float,
    val radius: Float = 32f,
    var hp: Int = MAX_HP,
    val maxHp: Int = MAX_HP,
    var angle: Float = 0f,
    var fireCooldown: Float = 1.6f,
    var hitFlashTimer: Float = 0f
) {
    val isDestroyed: Boolean
        get() = hp <= 0

    val hpRatio: Float
        get() = (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)

    companion object {
        const val MAX_HP = 32
    }
}

class Player(
    var x: Float,
    var y: Float,
    val radius: Float = 36f,
    var hp: Int = MAX_HP,
    val maxHp: Int = MAX_HP,
    var invulnerableTimer: Float = 0f,
    var fireCooldown: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angle: Float = -1.5708f,
    var onGround: Boolean = true,
    var jumpsRemaining: Int = MAX_JUMPS,
    var facingDir: Int = 1,
    var meleeTimer: Float = 0f,
    var meleeCooldown: Float = 0f,
    var meleeHitApplied: Boolean = false,
    var isBlocking: Boolean = false,
    var shieldFlashTimer: Float = 0f,
    var weapon: WeaponType = WeaponType.SWORD,
    var weaponTimer: Float = 0f,
    var speedBoostTimer: Float = 0f,
    var damageBoostTimer: Float = 0f,
    var specialCharge: Float = 0f,
    var specialFlashTimer: Float = 0f,
    var statueAmmo: Int = 0
) {
    val isInvulnerable: Boolean
        get() = invulnerableTimer > 0f

    val isAttacking: Boolean
        get() = meleeTimer > 0f

    val hasSpeedBoost: Boolean
        get() = speedBoostTimer > 0f

    val hasDamageBoost: Boolean
        get() = damageBoostTimer > 0f

    val isSpecialReady: Boolean
        get() = specialCharge >= 1f

    companion object {
        const val MAX_HP = 5
        const val MAX_JUMPS = 2
    }
}

class Boss(
    val name: String = "GUARDIANO D'OMBRA",
    var x: Float,
    var y: Float,
    val radius: Float = 88f,
    var hp: Int = MAX_HP,
    val maxHp: Int = MAX_HP,
    var displayedHp: Float = MAX_HP.toFloat(),
    var armor: Int = 0,
    var maxArmor: Int = 0,
    var phase: Int = 1,
    var stunTimer: Float = 0f,
    var velocityX: Float = 240f,
    var attackCooldown: Float = 1.0f,
    var hitFlashTimer: Float = 0f,
    var action: BossAction = BossAction.PATROL,
    var actionTimer: Float = 0f,
    var facingDir: Int = -1,
    var vanishTimer: Float = 0f,
    var hitsSinceVanish: Int = 0,
    var defeatTime: Float = 0f,
    var staggerCounter: Int = 0,
    var staggerDecayTimer: Float = 0f
) {
    val hpRatio: Float
        get() = (hp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)

    val displayedHpRatio: Float
        get() = (displayedHp / maxHp.toFloat()).coerceIn(0f, 1f)

    val armorRatio: Float
        get() = if (maxArmor > 0) (armor.toFloat() / maxArmor.toFloat()).coerceIn(0f, 1f) else 0f

    val hasArmor: Boolean
        get() = armor > 0

    val isStunned: Boolean
        get() = stunTimer > 0f

    val isEnraged: Boolean
        get() = hp <= maxHp / 2 || phase >= 2

    val isNearDeath: Boolean
        get() = hp > 0 && hpRatio <= 0.25f

    val isVanished: Boolean
        get() = vanishTimer > 0f

    companion object {
        const val MAX_HP = 100
    }
}

class Projectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    var fromPlayer: Boolean,
    val damage: Int,
    val kind: ProjectileKind = if (fromPlayer) ProjectileKind.PLAYER_BOLT else ProjectileKind.BOSS_ORB,
    val label: String? = null
) {
    val isShockwave: Boolean
        get() = kind == ProjectileKind.SHOCKWAVE

    val isReflectableFurniture: Boolean
        get() = kind == ProjectileKind.TV || kind == ProjectileKind.SOFA
}

class HitParticle(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    var life: Float,
    val maxLife: Float,
    val color: Int
)

class EngineInternalState(
    var targetPlayerX: Float = 500f,
    var moveInput: Int = 0,
    var isFiring: Boolean = false,
    var minionSpawnTimer: Float = 5.2f,
    var nextMeleeBossAttackIsCharge: Boolean = false,
    var complaintIndex: Int = 0,
    var pickupSpawnTimer: Float = 2.5f,
    var pickupSequenceIndex: Int = 0,
    var giantLolloAttackIndex: Int = 0,
    var furiousLaserTimer: Float = 2.6f,
    var furiousLaserToggle: Boolean = false,
    var hollowAttackIndex: Int = 0,
    var hollowDiveTargetX: Float = 500f,
    var leviathanAttackIndex: Int = 0,
    var wardenSlamCount: Int = 0,
    var eclipseAttackIndex: Int = 0,
    var sniperPerchIndex: Int = 0,
    var sniperHitsOnPerch: Int = 0,
    var sniperAimAngle: Float = 3.1416f,
    var sniperPhaseTimer: Float = 0f,
    var sniperParkourTimer: Float = 0f,
    var sniperPlatformHp: Int = 2,
    var sniperFallVy: Float = 0f,
    var sniperIsFalling: Boolean = false,
    var sniperLeapTimer: Float = 0f,
    var sniperLeapStartX: Float = 500f,
    var sniperLeapStartY: Float = 560f,
    var sniperLeapEndX: Float = 500f,
    var sniperLeapEndY: Float = 560f,
    var sniperChaseReflects: Int = 0,
    var sniperExhausted: Boolean = false,
    var sniperParryCounter: Int = 0,
    var sniperDashCooldown: Float = 0f,
    var sniperTeleportTimer: Float = 0f,
    var sniperTeleportFromX: Float = 500f,
    var sniperTeleportFromY: Float = 580f,
    var sniperExposedTimer: Float = 0f,
    var sniperHurtTimer: Float = 0f,
    var sniperTransitionTimer: Float = 0f,
    var sniperBombPatternIndex: Int = 0,
    var sniperReflectFeedbackTimer: Float = 0f,
    var sniperGuardOpenTimer: Float = 0f,
    var statueRelicIndex: Int = 0,
    var statueSafeX: Float = 1100f,
    var statueSafeY: Float = 1320f,
    var statueAttackIndex: Int = 0,
    var forgeLavaTelegraph: Float = 0f,
    var forgeLavaActive: Float = 0f,
    var forgeAttackIndex: Int = 0,
    var forgeHammerStuckTimer: Float = 0f,
    var forgeArmorActive: Boolean = false,
    var forgeValvesRemaining: Int = 0,
    var forgeLeapTimer: Float = 0f,
    var forgeLeapStartX: Float = 500f,
    var forgeLeapStartY: Float = 1100f,
    var forgeLeapEndX: Float = 500f,
    var forgeLeapEndY: Float = 1100f,
    var forgeCometTimer: Float = 0f,
    var forgeCometVx: Float = 0f,
    var forgeCometVy: Float = 0f,
    var forgeHurtTimer: Float = 0f,
    var forgeTransitionTimer: Float = 0f,
    var forgeOverheatTimer: Float = 0f,
    var forgeTargetRingX: Float = 500f,
    var forgeTargetRingTimer: Float = 0f,
    var forgePerchIndex: Int = 0,
    var forgeHitsWhileStunned: Int = 0,
    var forgeLavaCycleTimer: Float = 4.2f,
    var sigridAttackIndex: Int = 0,
    var sigridHurtTimer: Float = 0f,
    var sigridTransitionTimer: Float = 0f,
    var sigridShoutText: String = "",
    var sigridShoutTimer: Float = 0f,
    var sigridLeapTimer: Float = 0f,
    var sigridLeapStartX: Float = 500f,
    var sigridLeapStartY: Float = 1100f,
    var sigridLeapEndX: Float = 500f,
    var sigridLeapEndY: Float = 1100f,
    var sigridSlalomTimer: Float = 0f,
    var sigridSlalomVx: Float = 0f,
    var sigridSlalomVy: Float = 0f,
    var sigridFestivalShield: Boolean = false,
    var sigridSpeakersRemaining: Int = 0,
    var sigridTiredTimer: Float = 0f,
    var sigridHitsWhileStunned: Int = 0,
    var sigridPerchIndex: Int = 0,
    var nevanAttackIndex: Int = 0,
    var nevanHurtTimer: Float = 0f,
    var nevanTransitionTimer: Float = 0f,
    var nevanShoutText: String = "",
    var nevanShoutTimer: Float = 0f,
    var nevanFloorTelegraph: Float = 0f,
    var nevanFloorActive: Float = 0f,
    var nevanFloorCycleTimer: Float = 5.0f,
    var nevanExposedTimer: Float = 0f,
    var nevanDischargeTimer: Float = 0f,
    var nevanKissTimer: Float = 0f,
    var nevanKissVx: Float = 0f,
    var nevanKissVy: Float = 0f,
    var nevanKissHit: Boolean = false,
    var nevanSpinTimer: Float = 0f,
    var nevanTeleportFlash: Float = 0f,
    val bomberGrid: IntArray = IntArray(81),
    val bomberBombs: MutableList<BomberBomb> = mutableListOf(),
    val bomberFlames: MutableList<BomberFlame> = mutableListOf(),
    val bomberPickups: MutableList<BomberPickup> = mutableListOf(),
    val bomberWarnCells: MutableList<Int> = mutableListOf(),
    var bomberMaxBombs: Int = 2,
    var bomberFlameRange: Int = 2,
    var bomberSpeedLevel: Int = 0,
    var bomberPlaceCooldown: Float = 0f,
    var bomberBossDirX: Int = 0,
    var bomberBossDirY: Int = 1,
    var bomberBossMoveTimer: Float = 0f,
    var bomberBossAttackIndex: Int = 0,
    var bomberTelegraphRow: Int = -1,
    var bomberTelegraphCol: Int = -1,
    var bomberTelegraphTimer: Float = 0f,
    var bomberWarnTimer: Float = 0f,
    var bomberBossInvulnTimer: Float = 0f,
    var bomberFireWasDown: Boolean = false,
    // QIX (Level 36)
    val qixGrid: IntArray = IntArray(45 * 45),
    val qixTrail: MutableList<Int> = mutableListOf(),
    val qixSparx: MutableList<QixSparx> = mutableListOf(),
    val qixHistory: MutableList<Float> = mutableListOf(),
    var qixCol: Int = 22,
    var qixRow: Int = 44,
    var qixStartCol: Int = 22,
    var qixStartRow: Int = 44,
    var qixMoveAcc: Float = 0f,
    var qixDrawing: Boolean = false,
    var qixSlowDraw: Boolean = false,
    var qixClaimedRatio: Float = 0f,
    var qixStallTimer: Float = 0f,
    var qixFuseIndex: Int = -1,
    var qixVx: Float = 210f,
    var qixVy: Float = 175f,
    var qixAngle: Float = 0f,
    var qixDirTimer: Float = 0f,
    var qixHistoryTimer: Float = 0f,
    // MR. DO! (Level 37)
    val mrDoGrid: IntArray = IntArray(81),
    val mrDoApples: MutableList<MrDoApple> = mutableListOf(),
    val mrDoEnemies: MutableList<MrDoEnemy> = mutableListOf(),
    var mrDoBallActive: Boolean = false,
    var mrDoBallX: Float = 0f,
    var mrDoBallY: Float = 0f,
    var mrDoBallVx: Float = 0f,
    var mrDoBallVy: Float = 0f,
    var mrDoBallBounces: Int = 0,
    var mrDoBallCooldown: Float = 0f,
    var mrDoFireWasDown: Boolean = false,
    var mrDoCherriesLeft: Int = 0,
    var mrDoBossDigger: Boolean = false,
    var mrDoBossDirX: Int = 0,
    var mrDoBossDirY: Int = 1,
    var mrDoBossDirTimer: Float = 0f,
    var mrDoBossInvuln: Float = 0f,
    var mrDoSpawnTimer: Float = 0f,
    // AMIDAR (Level 38)
    val amidarHSegs: IntArray = IntArray(36),
    val amidarVSegs: IntArray = IntArray(35),
    val amidarBoxes: IntArray = IntArray(30),
    val amidarEnemies: MutableList<AmidarEnemy> = mutableListOf(),
    var amidarPlayerGx: Float = 0f,
    var amidarPlayerGy: Float = 5f,
    var amidarPlayerDirX: Int = 0,
    var amidarPlayerDirY: Int = 0,
    var amidarJumpsLeft: Int = 3,
    var amidarJumpTimer: Float = 0f,
    var amidarFireWasDown: Boolean = false,
    var amidarPowerTimer: Float = 0f,
    var amidarCornersClaimed: Boolean = false,
    var amidarBoxesFilled: Int = 0,
    var amidarBossInvuln: Float = 0f,
    // NIGHTMARE KING (Level 41) + Cinematic Hitstop & Screen Shake
    var hitstopTimer: Float = 0f,
    var screenShakeTimer: Float = 0f,
    var screenShakeIntensity: Float = 0f,
    var nkgState: Int = 0,
    var nkgStateTimer: Float = 0f,
    var nkgSubStep: Int = 0,
    var nkgAttackCount: Int = 0,
    var nkgHitsToStagger: Int = 0,
    var nkgPufferThreshold: Int = 3,
    var nkgTargetX: Float = 500f,
    var nkgTargetY: Float = 1100f,
    var nkgCloakOpen: Float = 0f,
    var nkgSlashArcTimer: Float = 0f,
    val nkgAfterimages: MutableList<Float> = mutableListOf()
)

class BomberBomb(
    var col: Int,
    var row: Int,
    var fuse: Float,
    val range: Int,
    val fromPlayer: Boolean
)

class BomberFlame(
    val col: Int,
    val row: Int,
    var timer: Float = 0.42f,
    val fromPlayer: Boolean
)

class BomberPickup(
    val col: Int,
    val row: Int,
    val kind: Int // 0=EXTRA_BOMB, 1=FLAME_UP, 2=SPEED, 3=HEAL
)

class QixSparx(
    var col: Int,
    var row: Int,
    var dirCol: Int,
    var dirRow: Int,
    var moveAcc: Float = 0f,
    var speed: Float = 14f
)

class MrDoApple(
    var x: Float,
    var y: Float,
    var state: Int = 0, // 0=resting, 1=wobbling, 2=falling
    var timer: Float = 0f,
    var fallDist: Float = 0f
)

class MrDoEnemy(
    var x: Float,
    var y: Float,
    var dirX: Int = 1,
    var dirY: Int = 0,
    var digger: Boolean = false,
    var dirTimer: Float = 0f
)

class AmidarEnemy(
    var gx: Float,
    var gy: Float,
    var dirX: Int,
    var dirY: Int,
    var speed: Float,
    val isBoss: Boolean = false,
    var stunnedTimer: Float = 0f
)

class CrystalBarrier(
    val x: Float,
    val y: Float,
    val width: Float = 38f,
    val height: Float = 124f,
    var hp: Int = 20,
    val maxHp: Int = 20,
    var hitFlashTimer: Float = 0f,
    var spawnTimer: Float = 0.45f
) {
    val isDestroyed: Boolean
        get() = hp <= 0
}

class FrameInput(
    val targetPlayerX: Float? = null,
    val moveInput: Int? = null,
    val joystickX: Float? = null,
    val joystickY: Float? = null,
    val firing: Boolean? = null,
    val blocking: Boolean? = null,
    val jumpPressed: Boolean = false,
    val attackPressed: Boolean = false,
    val specialPressed: Boolean = false,
    val tapOrRestart: Boolean = false
)

class StepResult(
    val state: GameState,
    val soundEvents: List<GameSoundEvent>
)

class GameState(
    val level: BossLevel,
    val worldWidth: Float,
    val worldHeight: Float,
    var status: GameStatus,
    val player: Player,
    val boss: Boss,
    var secondaryBoss: Boss? = null,
    val projectiles: MutableList<Projectile> = mutableListOf(),
    val particles: MutableList<HitParticle> = mutableListOf(),
    val pickups: MutableList<ArenaPickup> = mutableListOf(),
    val platforms: MutableList<MovingPlatform> = mutableListOf(),
    val lasers: MutableList<LaserBeam> = mutableListOf(),
    val minions: MutableList<MinionShip> = mutableListOf(),
    val weakPoints: MutableList<BossWeakPoint> = mutableListOf(),
    val turrets: MutableList<ArenaTurret> = mutableListOf(),
    val barriers: MutableList<CrystalBarrier> = mutableListOf(),
    var joystickX: Float = 0f,
    var joystickY: Float = 0f,
    var elapsedTime: Float = 0f,
    var endStateCooldown: Float = 0f,
    var phaseFlashTimer: Float = 0f,
    var lolloTvHit: Boolean = false,
    var lolloSofaHit: Boolean = false,
    var lolloIngolfatoTimer: Float = 0f,
    var introDialogTimer: Float = 0f,
    var cameraX: Float = 0f,
    var cameraY: Float = 0f,
    val groundY: Float = 1260f,
    val internal: EngineInternalState = EngineInternalState(targetPlayerX = worldWidth / 2f)
) {
    val hasActiveWeakPoints: Boolean
        get() = weakPoints.any { !it.isDestroyed }

    val hasActiveTurrets: Boolean
        get() = turrets.any { !it.isDestroyed }

    val isLolloIngolfato: Boolean
        get() = lolloIngolfatoTimer > 0f

    val isIntroDialogActive: Boolean
        get() = introDialogTimer > 0f
}
