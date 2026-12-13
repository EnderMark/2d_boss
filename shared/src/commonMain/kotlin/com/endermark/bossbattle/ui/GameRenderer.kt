package com.endermark.bossbattle.ui

import com.endermark.bossbattle.graphics.Canvas
import com.endermark.bossbattle.graphics.Color
import com.endermark.bossbattle.graphics.LinearGradient
import com.endermark.bossbattle.graphics.Paint
import com.endermark.bossbattle.graphics.Path
import com.endermark.bossbattle.graphics.RectF
import com.endermark.bossbattle.graphics.Shader
import com.endermark.bossbattle.model.ArenaTheme
import com.endermark.bossbattle.model.BattleMode
import com.endermark.bossbattle.model.Boss
import com.endermark.bossbattle.model.BossAction
import com.endermark.bossbattle.model.GameState
import com.endermark.bossbattle.model.GameStatus
import com.endermark.bossbattle.model.PickupKind
import com.endermark.bossbattle.model.Player
import com.endermark.bossbattle.model.ProjectileKind
import com.endermark.bossbattle.model.WeaponType
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class GameRenderer {

    private val backgroundPaint = Paint().apply {
        color = 0xFF0D0F1A.toInt()
        style = Paint.Style.FILL
    }

    private val skyGradientPaint = Paint().apply {
        style = Paint.Style.FILL
    }

    private val hanoiSilhouettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1D1328.toInt()
        style = Paint.Style.FILL
    }

    private val hanoiLakePaint = Paint().apply {
        color = 0xFF241933.toInt()
        style = Paint.Style.FILL
    }

    private val hanoiLanternCordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF6D4C41.toInt()
        strokeWidth = 3f
    }

    private val hanoiLanternRedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE53935.toInt()
        style = Paint.Style.FILL
    }

    private val hanoiLanternGoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFD54F.toInt()
        style = Paint.Style.FILL
    }

    private val zurichMountainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1C2C42.toInt()
        style = Paint.Style.FILL
    }

    private val zurichSnowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFCFD8DC.toInt()
        style = Paint.Style.FILL
    }

    private val zurichCityPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF121D2E.toInt()
        style = Paint.Style.FILL
    }

    private val swissCrossWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val studioBuildingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1B1726.toInt()
        style = Paint.Style.FILL
    }

    private val studioBeamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(32, 255, 224, 130)
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF181D33.toInt()
        strokeWidth = 2f
    }

    private val groundFillPaint = Paint().apply {
        color = 0xFF15192B.toInt()
        style = Paint.Style.FILL
    }

    private val hanoiGroundFillPaint = Paint().apply {
        color = 0xFF2B2130.toInt()
        style = Paint.Style.FILL
    }

    private val zurichGroundFillPaint = Paint().apply {
        color = 0xFF1A2433.toInt()
        style = Paint.Style.FILL
    }

    private val studioGroundFillPaint = Paint().apply {
        color = 0xFF26202C.toInt()
        style = Paint.Style.FILL
    }

    private val groundLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF4A5378.toInt()
        strokeWidth = 6f
    }

    private val hanoiGroundLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFD4A373.toInt()
        strokeWidth = 6f
    }

    private val zurichGroundLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF90CAF9.toInt()
        strokeWidth = 6f
    }

    private val studioGroundLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFAB91.toInt()
        strokeWidth = 6f
    }

    private val bossArmorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val bossOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF8A80.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val bossCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val bossTelegraphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 255, 171, 64)
        style = Paint.Style.STROKE
        strokeWidth = 10f
    }

    private val chanHairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF141118.toInt()
        style = Paint.Style.FILL
    }

    private val skinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF5CBA7.toInt()
        style = Paint.Style.FILL
    }

    private val baldShinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(210, 255, 255, 255)
        style = Paint.Style.FILL
    }

    private val darkDetailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1E1E24.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
    }

    private val mouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFB71C1C.toInt()
        style = Paint.Style.FILL
    }

    private val chanHatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE6C27A.toInt()
        style = Paint.Style.FILL
    }

    private val chanHatOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFA67C52.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val chanGoldTrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFD54F.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val speechBubbleBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val speechBubbleBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE53935.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val speechBubbleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1A1A22.toInt()
        textSize = 24f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val droneBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF263238.toInt()
        style = Paint.Style.FILL
    }

    private val droneRotorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF80DEEA.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
    }

    private val droneLedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF1744.toInt()
        style = Paint.Style.FILL
    }

    private val cameraFlashOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(210, 255, 245, 157)
        style = Paint.Style.FILL
    }

    private val cameraFlashInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF29B6F6.toInt()
        style = Paint.Style.FILL
    }

    private val playerLimbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF81D4FA.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }

    private val playerAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE1F5FE.toInt()
        style = Paint.Style.FILL
    }

    private val swordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFECEFF1.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }

    private val shieldFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1565C0.toInt()
        style = Paint.Style.FILL
    }

    private val shieldBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFD54F.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val shieldAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(145, 255, 224, 130)
        style = Paint.Style.STROKE
        strokeWidth = 10f
    }

    private val slashArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF80DEEA.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 16f
        strokeCap = Paint.Cap.ROUND
    }

    private val playerShotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF4FC3F7.toInt()
        style = Paint.Style.FILL
    }

    private val bossShotOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF5252.toInt()
        style = Paint.Style.FILL
    }

    private val bossShotInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFEB3B.toInt()
        style = Paint.Style.FILL
    }

    private val shockwavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF7043.toInt()
        style = Paint.Style.FILL
    }

    private val shockwaveCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFF176.toInt()
        style = Paint.Style.FILL
    }

    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val barBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1E2235.toInt()
        style = Paint.Style.FILL
    }

    private val barTrailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFB74D.toInt()
        style = Paint.Style.FILL
    }

    private val barFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val barBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF4A5378.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val bossNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 36f
        isFakeBoldText = true
    }

    private val hpTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFCFD8DC.toInt()
        textSize = 30f
        textAlign = Paint.Align.RIGHT
        isFakeBoldText = true
    }

    private val phaseBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFAB40.toInt()
        textSize = 26f
        isFakeBoldText = true
    }

    private val playerHpLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF90A4AE.toInt()
        textSize = 28f
        isFakeBoldText = true
    }

    private val heartActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF29B6F6.toInt()
        style = Paint.Style.FILL
    }

    private val heartEmptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF263238.toInt()
        style = Paint.Style.FILL
    }

    private val controlBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1E2540.toInt()
        style = Paint.Style.FILL
    }

    private val controlAccentBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF2A2038.toInt()
        style = Paint.Style.FILL
    }

    private val controlShieldBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1B2D48.toInt()
        style = Paint.Style.FILL
    }

    private val controlBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF5C6BC0.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val controlAttackBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF7043.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val controlShieldBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFD54F.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val controlLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 32f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val overlayScrimPaint = Paint().apply {
        color = Color.argb(170, 10, 12, 22)
        style = Paint.Style.FILL
    }

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 74f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFB0BEC5.toInt()
        textSize = 32f
        textAlign = Paint.Align.CENTER
    }

    private val promptPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFCA28.toInt()
        textSize = 40f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val menuButtonBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF232946.toInt()
        style = Paint.Style.FILL
    }

    private val menuButtonBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF5C6BC0.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val menuButtonTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 34f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val tempRect = RectF()
    private val tempPath = Path()
    private val scratchFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val scratchStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val bambooPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF2E1D21.toInt()
        strokeWidth = 18f
    }

    fun leftButtonRect(hasShield: Boolean): RectF =
        if (hasShield) RectF(32f, 1365f, 178f, 1520f) else RectF(48f, 1360f, 218f, 1520f)

    fun rightButtonRect(hasShield: Boolean): RectF =
        if (hasShield) RectF(196f, 1365f, 342f, 1520f) else RectF(244f, 1360f, 414f, 1520f)

    fun shieldButtonRect(): RectF = RectF(460f, 1365f, 616f, 1520f)

    fun jumpButtonRect(hasShield: Boolean): RectF =
        if (hasShield) RectF(634f, 1365f, 790f, 1520f) else RectF(576f, 1360f, 756f, 1520f)

    fun attackButtonRect(hasShield: Boolean): RectF =
        if (hasShield) RectF(808f, 1365f, 968f, 1520f) else RectF(782f, 1360f, 952f, 1520f)

    fun padCenterX(): Float = 200f
    fun padCenterY(): Float = 1405f
    fun padRadius(): Float = 115f
    fun fireButtonRect(): RectF = RectF(730f, 1320f, 940f, 1495f)
    fun specialButtonRect(): RectF = RectF(730f, 1145f, 940f, 1290f)

    fun isMenuButtonHit(worldX: Float, worldY: Float, state: GameState): Boolean {
        if (state.status == GameStatus.PLAYING) return false
        val rect = menuButtonRect(state.worldWidth, state.worldHeight)
        return rect.contains(worldX, worldY)
    }

    fun render(canvas: Canvas, state: GameState) {
        canvas.drawRect(0f, 0f, canvas.width.toFloat(), canvas.height.toFloat(), backgroundPaint)

        val scale = min(
            canvas.width.toFloat() / state.worldWidth,
            canvas.height.toFloat() / state.worldHeight
        )
        val offsetX = (canvas.width - state.worldWidth * scale) / 2f
        val offsetY = (canvas.height - state.worldHeight * scale) / 2f

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        val isMelee = state.level.mode == BattleMode.MELEE_PLATFORMER
        val isFreeFlight = state.level.mode == BattleMode.FREE_FLIGHT_SHOOTER
        if (state.level.enableBomberman || state.level.enableQix || state.level.enableMrDo || state.level.enableAmidar) {
            when {
                state.level.enableBomberman -> drawBombermanScene(canvas, state)
                state.level.enableQix -> drawQixScene(canvas, state)
                state.level.enableMrDo -> drawMrDoScene(canvas, state)
                state.level.enableAmidar -> drawAmidarScene(canvas, state)
            }
            drawBossHealthBar(canvas, state.boss, state.worldWidth, state.level.multiPhase)
            drawPlayerHud(canvas, state.player, baseY = 178f, showWeaponStatus = false)
            drawFreeFlightControls(canvas, state)
            if (state.phaseFlashTimer > 0f) {
                val flashAlpha = ((state.phaseFlashTimer / 0.6f).coerceIn(0f, 1f) * 190).toInt()
                scratchFillPaint.color = Color.argb(flashAlpha, 255, 245, 200)
                canvas.drawRect(0f, 0f, state.worldWidth, state.worldHeight, scratchFillPaint)
            }
            if (state.status != GameStatus.PLAYING) {
                drawOverlay(canvas, state)
            }
            canvas.restore()
            return
        }
        val useCamera = state.level.enableGiantStatue || (state.level.enableGlassCannon && state.cameraY != 0f)

        if (useCamera) {
            canvas.save()
            canvas.translate(-state.cameraX, -state.cameraY)
        }
        val useShake = (state.level.enableNightmareKing || state.level.enableSamuraiDuel || state.level.enableEventHorizon || state.level.enableNevanDmc3 || state.level.enableNTropy) && state.internal.screenShakeTimer > 0f
        if (useShake) {
            val mag = state.internal.screenShakeIntensity * (state.internal.screenShakeTimer / 0.18f).coerceIn(0f, 1.4f)
            canvas.save()
            canvas.translate(sin(state.elapsedTime * 79f) * mag, cos(state.elapsedTime * 67f) * mag)
        }

        when (state.level.arenaTheme) {
            ArenaTheme.HANOI -> drawHanoiBackground(canvas, state)
            ArenaTheme.HANOI_SPA -> drawHanoiSpaBackground(canvas, state)
            ArenaTheme.OMEGA_FINALE -> drawOmegaFinaleBackground(canvas, state)
            ArenaTheme.DEEP_SPACE -> drawDeepSpaceBackground(canvas, state)
            ArenaTheme.HOLLOW_SANCTUM -> drawHollowSanctumBackground(canvas, state)
            ArenaTheme.CRYSTAL_TERRACE -> drawCrystalTerraceBackground(canvas, state)
            ArenaTheme.ANCIENT_TEMPLE -> drawAncientTempleBackground(canvas, state)
            ArenaTheme.VOLCANIC_FORGE -> drawVolcanicForgeBackground(canvas, state)
            ArenaTheme.SIGRID_STAGE -> drawSigridBackground(canvas, state)
            ArenaTheme.SIGRID_MUSE_CONCERT -> drawSigridMuseConcertBackground(canvas, state)
            ArenaTheme.AURORA_CATHEDRAL -> drawAuroraCathedralBackground(canvas, state)
            ArenaTheme.NIGHTMARE_SANCTUM -> drawNightmareSanctumBackground(canvas, state)
            ArenaTheme.CRIMSON_TORII -> drawCrimsonToriiBackground(canvas, state)
            ArenaTheme.EVENT_HORIZON -> drawEventHorizonBackground(canvas, state)
            ArenaTheme.DMC3_OPERA -> drawDmc3OperaBackground(canvas, state)
            ArenaTheme.TIME_TWISTER -> drawTimeTwisterBackground(canvas, state)
            ArenaTheme.OPERA_CHAMBER -> drawOperaChamberBackground(canvas, state)
            ArenaTheme.ZURICH -> drawZurichBackground(canvas, state)
            ArenaTheme.STUDIO -> drawStudioBackground(canvas, state)
            ArenaTheme.PARIS -> drawParisBackground(canvas, state)
            ArenaTheme.GOOGLE_ZURICH -> drawGoogleCampusBackground(canvas, state)
            else -> drawArenaGrid(canvas, state.worldWidth, if (isMelee) state.groundY else state.worldHeight)
        }
        if (!state.level.enableGiantStatue && !state.level.enableNightmareKing && !state.level.enableSamuraiDuel && !state.level.enableEventHorizon && !state.level.enableNevanDmc3 && !state.level.enableNTropy && (isMelee || (state.level.arenaTheme != ArenaTheme.SPACE && state.level.arenaTheme != ArenaTheme.DEEP_SPACE))) {
            drawGroundArena(canvas, state)
        }

        drawMovingPlatforms(canvas, state)
        if (!useCamera) {
            val secondaryBoss = state.secondaryBoss
            if (state.level.enableBoardOfDirectors && secondaryBoss != null) {
                drawDualBossHealthBars(canvas, state.boss, secondaryBoss, state.worldWidth, state.level.multiPhase)
            } else if (state.level.enableTurretFortress && state.hasActiveTurrets) {
                drawFortressSealedBar(canvas, state)
            } else {
                drawBossHealthBar(canvas, state.boss, state.worldWidth, state.level.multiPhase)
            }
        }
        drawPickups(canvas, state)
        drawLasers(canvas, state)
        drawProjectiles(canvas, state)
        drawMinions(canvas, state)
        drawTurrets(canvas, state)
        drawBarriers(canvas, state)
        drawParticles(canvas, state)

        if (state.level.enableBoardOfDirectors) {
            drawBoardOfDirectors(canvas, state)
        } else if (state.boss.hp > 0 && !state.boss.isVanished) {
            val nearDeath = state.boss.isNearDeath
            if (nearDeath) {
                val shake = sin(state.elapsedTime * 52f) * 6f
                val shakeY = cos(state.elapsedTime * 44f) * 3.5f
                canvas.save()
                canvas.translate(shake, shakeY)
            }
            when (state.level.arenaTheme) {
                ArenaTheme.HANOI -> drawChanBoss(canvas, state.boss, state.elapsedTime)
                ArenaTheme.HANOI_SPA -> drawCaramelBoss(canvas, state.boss, state.elapsedTime)
                ArenaTheme.OMEGA_FINALE -> drawOmegaBoss(canvas, state.boss, state.elapsedTime)
                ArenaTheme.CRYSTAL_TERRACE -> drawCrystalSniperBoss(canvas, state)
                ArenaTheme.ANCIENT_TEMPLE -> drawGiantStatueBoss(canvas, state)
                ArenaTheme.VOLCANIC_FORGE -> drawForgeMasterBoss(canvas, state)
                ArenaTheme.SIGRID_STAGE, ArenaTheme.SIGRID_MUSE_CONCERT -> drawSigridBoss(canvas, state)
                ArenaTheme.AURORA_CATHEDRAL -> drawAuroraValkyrieBoss(canvas, state)
                ArenaTheme.NIGHTMARE_SANCTUM -> drawNightmareKingBoss(canvas, state)
                ArenaTheme.CRIMSON_TORII -> drawKurohaneBoss(canvas, state)
                ArenaTheme.EVENT_HORIZON -> drawSingularityBoss(canvas, state)
                ArenaTheme.DMC3_OPERA -> drawNevanDmc3Boss(canvas, state)
                ArenaTheme.TIME_TWISTER -> drawNTropyBoss(canvas, state)
                ArenaTheme.OPERA_CHAMBER -> drawNevanBoss(canvas, state)
                ArenaTheme.HOLLOW_SANCTUM -> if (state.level.enableStaggerBoss) {
                    drawAshenWardenBoss(canvas, state)
                } else {
                    drawHollowKnightBoss(canvas, state)
                }
                ArenaTheme.DEEP_SPACE -> {
                    when {
                        state.level.enableEclipseBoss -> drawEclipseHeraldBoss(canvas, state)
                        state.level.enablePlayerSpecial -> drawLeviathanBoss(canvas, state)
                        state.level.enableTechLeadLollo -> drawTechLeadLolloBoss(canvas, state)
                        state.level.enableGiantLollo -> drawGiantLolloBoss(canvas, state)
                        state.level.enableTurretFortress -> drawMegaTurretBoss(canvas, state)
                        else -> {
                            drawDreadnoughtBoss(canvas, state.boss, state.elapsedTime, state.hasActiveWeakPoints)
                            if (state.weakPoints.isNotEmpty()) {
                                drawWeakPoints(canvas, state)
                            }
                        }
                    }
                }
                ArenaTheme.ZURICH -> drawLolloZurichBoss(canvas, state.boss, state.elapsedTime)
                ArenaTheme.STUDIO -> drawIvanoneBoss(canvas, state.boss, state.elapsedTime)
                ArenaTheme.PARIS -> drawLouiseBoss(canvas, state.boss, state.elapsedTime)
                ArenaTheme.GOOGLE_ZURICH -> drawMarcoGoogleBoss(canvas, state.boss, state.elapsedTime)
                ArenaTheme.IRON_ARENA -> drawMeleeBoss(canvas, state.boss, state.elapsedTime)
                else -> drawShooterBoss(canvas, state.boss, state.elapsedTime)
            }
            if (nearDeath) {
                drawBossNearDeathAnimation(canvas, state, state.boss, resolveBossVisualKind(state))
                canvas.restore()
            }
        } else if (state.boss.hp <= 0) {
            drawBossDefeatAnimation(canvas, state, state.boss, resolveBossVisualKind(state))
        }

        if (state.player.specialFlashTimer > 0f) {
            val sp = 1f - (state.player.specialFlashTimer / 0.65f).coerceIn(0f, 1f)
            val alpha = ((1f - sp) * 230).toInt()
            scratchStrokePaint.color = Color.argb(alpha, 0, 229, 255)
            scratchStrokePaint.strokeWidth = 14f * (1f - sp * 0.6f)
            canvas.drawCircle(state.player.x, state.player.y, 45f + sp * 420f, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb(alpha, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 8f
            canvas.drawCircle(state.player.x, state.player.y, 25f + sp * 310f, scratchStrokePaint)
        }

        when {
            state.level.enableNightmareKing -> drawHollowKnightHero(canvas, state.player, state.elapsedTime)
            state.level.enableSamuraiDuel -> drawSamuraiHero(canvas, state.player, state.elapsedTime)
            state.level.enableEventHorizon -> drawStarfighterHero(canvas, state.player, state.elapsedTime)
            state.level.enableNevanDmc3 -> drawDanteHero(canvas, state.player, state.elapsedTime)
            state.level.enableNTropy -> drawCrashHero(canvas, state.player, state.elapsedTime)
            isMelee -> drawMeleeCharacter(canvas, state.player, state.elapsedTime, state.level.hasShield, state.level.enablePistol || state.player.statueAmmo > 0)
            isFreeFlight -> drawRotatedPlayerShip(canvas, state.player, state.elapsedTime)
            else -> drawPlayerShip(canvas, state.player, state.elapsedTime)
        }

        if (useShake) {
            canvas.restore()
        }
        if (useCamera) {
            canvas.restore()
            drawBossHealthBar(canvas, state.boss, state.worldWidth, state.level.multiPhase)
        }

        when {
            isMelee -> {
                val hudY = if (state.boss.maxArmor > 0) 204f else 178f
                drawPlayerHud(canvas, state.player, baseY = hudY, showWeaponStatus = state.level.enablePickups)
                if (state.level.enableGiantStatue) {
                    drawStatueHud(canvas, state)
                }
                drawMeleeControls(canvas, state.level.hasShield, state.level.enablePistol || state.player.statueAmmo > 0)
            }
            isFreeFlight -> {
                drawPlayerHud(canvas, state.player, baseY = 178f, showWeaponStatus = false)
                drawFreeFlightControls(canvas, state)
            }
            else -> {
                drawPlayerHud(canvas, state.player, baseY = state.worldHeight - 76f, showWeaponStatus = false)
            }
        }

        if (state.phaseFlashTimer > 0f) {
            val flashAlpha = ((state.phaseFlashTimer / 0.6f).coerceIn(0f, 1f) * 190).toInt()
            scratchFillPaint.color = Color.argb(flashAlpha, 255, 245, 200)
            canvas.drawRect(0f, 0f, state.worldWidth, state.worldHeight, scratchFillPaint)
        }

        if (state.status == GameStatus.PLAYING && state.isIntroDialogActive) {
            drawIntroDialog(canvas, state)
        }

        if (state.status != GameStatus.PLAYING) {
            drawOverlay(canvas, state)
        }

        canvas.restore()
    }

    private fun drawHanoiBackground(canvas: Canvas, state: GameState) {
        skyGradientPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            state.groundY,
            intArrayOf(
                0xFF161029.toInt(),
                0xFF351C3A.toInt(),
                0xFF6B2D3E.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        val lakeTop = state.groundY - 170f
        canvas.drawRect(0f, lakeTop, state.worldWidth, state.groundY, hanoiLakePaint)

        val cx = state.worldWidth * 0.5f
        val baseY = lakeTop + 28f
        canvas.drawRect(cx - 125f, baseY - 20f, cx + 125f, baseY + 18f, hanoiSilhouettePaint)
        canvas.drawRect(cx - 76f, baseY - 110f, cx + 76f, baseY - 20f, hanoiSilhouettePaint)
        canvas.drawRect(cx - 56f, baseY - 178f, cx + 56f, baseY - 110f, hanoiSilhouettePaint)
        tempPath.reset()
        tempPath.moveTo(cx - 88f, baseY - 178f)
        tempPath.lineTo(cx, baseY - 235f)
        tempPath.lineTo(cx + 88f, baseY - 178f)
        tempPath.close()
        canvas.drawPath(tempPath, hanoiSilhouettePaint)

        val cordY = 235f
        canvas.drawLine(0f, cordY, state.worldWidth, cordY, hanoiLanternCordPaint)
        val lanternXs = listOf(120f, 290f, 500f, 710f, 880f)
        for ((index, lx) in lanternXs.withIndex()) {
            val sway = sin(state.elapsedTime * 2.2f + index) * 8f
            val ly = cordY + 46f
            canvas.drawLine(lx, cordY, lx + sway, ly - 24f, hanoiLanternCordPaint)
            tempRect.set(lx + sway - 20f, ly - 24f, lx + sway + 20f, ly + 26f)
            val lanternPaint = if (index % 2 == 0) hanoiLanternRedPaint else hanoiLanternGoldPaint
            canvas.drawOval(tempRect, lanternPaint)
            canvas.drawCircle(lx + sway, ly, 8f, hanoiLanternGoldPaint)
        }
    }

    private fun drawZurichBackground(canvas: Canvas, state: GameState) {
        skyGradientPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            state.groundY,
            intArrayOf(
                0xFF0E1726.toInt(),
                0xFF1B2D45.toInt(),
                0xFF2A4463.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        // Swiss Alps silhouette
        tempPath.reset()
        tempPath.moveTo(0f, state.groundY)
        tempPath.lineTo(0f, state.groundY - 260f)
        tempPath.lineTo(220f, state.groundY - 480f)
        tempPath.lineTo(440f, state.groundY - 300f)
        tempPath.lineTo(680f, state.groundY - 520f)
        tempPath.lineTo(890f, state.groundY - 340f)
        tempPath.lineTo(state.worldWidth, state.groundY - 410f)
        tempPath.lineTo(state.worldWidth, state.groundY)
        tempPath.close()
        canvas.drawPath(tempPath, zurichMountainPaint)

        // Snow caps
        tempPath.reset()
        tempPath.moveTo(220f, state.groundY - 480f)
        tempPath.lineTo(175f, state.groundY - 425f)
        tempPath.lineTo(265f, state.groundY - 425f)
        tempPath.close()
        canvas.drawPath(tempPath, zurichSnowPaint)

        tempPath.reset()
        tempPath.moveTo(680f, state.groundY - 520f)
        tempPath.lineTo(632f, state.groundY - 462f)
        tempPath.lineTo(728f, state.groundY - 462f)
        tempPath.close()
        canvas.drawPath(tempPath, zurichSnowPaint)

        // Grossmunster twin towers silhouette
        canvas.drawRect(380f, state.groundY - 280f, 450f, state.groundY, zurichCityPaint)
        canvas.drawRect(500f, state.groundY - 280f, 570f, state.groundY, zurichCityPaint)
        canvas.drawRect(450f, state.groundY - 190f, 500f, state.groundY, zurichCityPaint)
        canvas.drawCircle(415f, state.groundY - 280f, 35f, zurichCityPaint)
        canvas.drawCircle(535f, state.groundY - 280f, 35f, zurichCityPaint)

        // Swiss flag badge in upper right
        val flagX = 875f
        val flagY = 230f
        tempRect.set(flagX - 36f, flagY - 36f, flagX + 36f, flagY + 36f)
        canvas.drawRoundRect(tempRect, 10f, 10f, hanoiLanternRedPaint)
        canvas.drawRect(flagX - 20f, flagY - 7f, flagX + 20f, flagY + 7f, swissCrossWhitePaint)
        canvas.drawRect(flagX - 7f, flagY - 20f, flagX + 7f, flagY + 20f, swissCrossWhitePaint)
    }

    private fun drawStudioBackground(canvas: Canvas, state: GameState) {
        skyGradientPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            state.groundY,
            intArrayOf(
                0xFF181326.toInt(),
                0xFF3B234A.toInt(),
                0xFF8A463B.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        // Subtle photography spotlight beams
        tempPath.reset()
        tempPath.moveTo(150f, 0f)
        tempPath.lineTo(420f, state.groundY)
        tempPath.lineTo(240f, state.groundY)
        tempPath.close()
        canvas.drawPath(tempPath, studioBeamPaint)

        tempPath.reset()
        tempPath.moveTo(850f, 0f)
        tempPath.lineTo(760f, state.groundY)
        tempPath.lineTo(580f, state.groundY)
        tempPath.close()
        canvas.drawPath(tempPath, studioBeamPaint)

        // Rooftop skyline
        canvas.drawRect(40f, state.groundY - 210f, 210f, state.groundY, studioBuildingPaint)
        canvas.drawRect(250f, state.groundY - 310f, 430f, state.groundY, studioBuildingPaint)
        canvas.drawRect(560f, state.groundY - 260f, 750f, state.groundY, studioBuildingPaint)
        canvas.drawRect(790f, state.groundY - 340f, 960f, state.groundY, studioBuildingPaint)
    }

    private fun drawArenaGrid(canvas: Canvas, width: Float, height: Float) {
        val step = 100f
        var x = step
        while (x < width) {
            canvas.drawLine(x, 0f, x, height, gridPaint)
            x += step
        }
        var y = step
        while (y < height) {
            canvas.drawLine(0f, y, width, y, gridPaint)
            y += step
        }
    }

    private fun drawGroundArena(canvas: Canvas, state: GameState) {
        val fill = when (state.level.arenaTheme) {
            ArenaTheme.HANOI -> hanoiGroundFillPaint
            ArenaTheme.ZURICH -> zurichGroundFillPaint
            ArenaTheme.STUDIO -> studioGroundFillPaint
            else -> groundFillPaint
        }
        val line = when (state.level.arenaTheme) {
            ArenaTheme.HANOI -> hanoiGroundLinePaint
            ArenaTheme.ZURICH -> zurichGroundLinePaint
            ArenaTheme.STUDIO -> studioGroundLinePaint
            else -> groundLinePaint
        }
        canvas.drawRect(0f, state.groundY, state.worldWidth, state.worldHeight, fill)
        canvas.drawLine(0f, state.groundY, state.worldWidth, state.groundY, line)
    }

    private fun drawBossHealthBar(
        canvas: Canvas,
        boss: Boss,
        worldWidth: Float,
        multiPhase: Boolean
    ) {
        val marginX = 52f
        val topY = 92f
        val barHeight = 36f
        val barWidth = worldWidth - marginX * 2f
        val cornerRadius = 14f

        canvas.drawText(boss.name, marginX, topY - 18f, bossNamePaint)
        if (boss.hp > 0) {
            val phaseLabel = when {
                multiPhase -> "FASE ${boss.phase}"
                boss.isEnraged -> "FASE 2"
                else -> null
            }
            if (phaseLabel != null) {
                val nameWidth = bossNamePaint.measureText(boss.name)
                canvas.drawText(phaseLabel, marginX + nameWidth + 20f, topY - 18f, phaseBadgePaint)
            }
        }
        canvas.drawText(
            "${boss.hp} / ${boss.maxHp} HP",
            worldWidth - marginX,
            topY - 18f,
            hpTextPaint
        )

        tempRect.set(marginX, topY, marginX + barWidth, topY + barHeight)
        canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barBgPaint)

        val trailWidth = barWidth * boss.displayedHpRatio
        if (trailWidth > 0f) {
            tempRect.set(marginX, topY, marginX + trailWidth, topY + barHeight)
            canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barTrailPaint)
        }

        val fillWidth = barWidth * boss.hpRatio
        if (fillWidth > 0f) {
            val startColor = if (boss.isEnraged) 0xFFFF5722.toInt() else 0xFFE53935.toInt()
            val endColor = if (boss.isEnraged) 0xFFFFAB00.toInt() else 0xFFFF5252.toInt()
            barFillPaint.shader = LinearGradient(
                marginX,
                topY,
                marginX + barWidth,
                topY,
                startColor,
                endColor,
                Shader.TileMode.CLAMP
            )
            tempRect.set(marginX, topY, marginX + fillWidth, topY + barHeight)
            canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barFillPaint)
            barFillPaint.shader = null
        }

        tempRect.set(marginX, topY, marginX + barWidth, topY + barHeight)
        canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barBorderPaint)

        // Armor bar directly below HP bar (Level 11 Caramel)
        if (boss.maxArmor > 0) {
            val armorTopY = topY + barHeight + 10f
            val armorHeight = 18f
            tempRect.set(marginX, armorTopY, marginX + barWidth, armorTopY + armorHeight)
            canvas.drawRoundRect(tempRect, 9f, 9f, barBgPaint)

            val armorWidth = barWidth * boss.armorRatio
            if (armorWidth > 0f) {
                barFillPaint.shader = LinearGradient(
                    marginX,
                    armorTopY,
                    marginX + barWidth,
                    armorTopY,
                    0xFF26C6DA.toInt(),
                    0xFFFFD54F.toInt(),
                    Shader.TileMode.CLAMP
                )
                tempRect.set(marginX, armorTopY, marginX + armorWidth, armorTopY + armorHeight)
                canvas.drawRoundRect(tempRect, 9f, 9f, barFillPaint)
                barFillPaint.shader = null
            }

            tempRect.set(marginX, armorTopY, marginX + barWidth, armorTopY + armorHeight)
            canvas.drawRoundRect(tempRect, 9f, 9f, barBorderPaint)

            val armorStatus = if (boss.isStunned) {
                "ARMATURA ROTTA! ATTACCA!"
            } else {
                "ARMATURA ${boss.armor}/${boss.maxArmor}"
            }
            canvas.drawText(armorStatus, worldWidth - marginX, armorTopY + 42f, phaseBadgePaint.apply {
                textAlign = Paint.Align.RIGHT
            })
            phaseBadgePaint.textAlign = Paint.Align.LEFT
        }
    }

    private fun drawShooterBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val pulse = 1f + 0.04f * sin(elapsedTime * 5f)
        val r = boss.radius * pulse
        val isHit = boss.hitFlashTimer > 0f

        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            boss.isEnraged -> 0xFFBF360C.toInt()
            else -> 0xFFC62828.toInt()
        }

        tempPath.reset()
        tempPath.moveTo(boss.x, boss.y - r * 0.95f)
        tempPath.lineTo(boss.x + r * 0.85f, boss.y - r * 0.35f)
        tempPath.lineTo(boss.x + r * 0.65f, boss.y + r * 0.75f)
        tempPath.lineTo(boss.x, boss.y + r)
        tempPath.lineTo(boss.x - r * 0.65f, boss.y + r * 0.75f)
        tempPath.lineTo(boss.x - r * 0.85f, boss.y - r * 0.35f)
        tempPath.close()

        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawPath(tempPath, bossOutlinePaint)

        bossCorePaint.color = when {
            isHit -> 0xFFFFF9C4.toInt()
            boss.isEnraged -> 0xFFFFD740.toInt()
            else -> 0xFFFF8A65.toInt()
        }
        canvas.drawCircle(boss.x, boss.y + r * 0.05f, r * 0.36f, bossCorePaint)
    }

    private fun drawMeleeBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val isTelegraphing = boss.action == BossAction.TELEGRAPH_SHOCKWAVE ||
            boss.action == BossAction.TELEGRAPH_CHARGE

        if (isTelegraphing) {
            val auraRadius = r * (1.15f + 0.12f * sin(elapsedTime * 20f))
            canvas.drawCircle(boss.x, boss.y, auraRadius, bossTelegraphPaint)
        }

        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            boss.action == BossAction.CHARGING -> 0xFFFF5722.toInt()
            boss.isEnraged -> 0xFF8D2828.toInt()
            else -> 0xFF546E7A.toInt()
        }

        tempRect.set(boss.x - r * 0.78f, boss.y - r * 0.72f, boss.x + r * 0.78f, boss.y + r * 0.96f)
        canvas.drawRoundRect(tempRect, 24f, 24f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 24f, 24f, bossOutlinePaint)

        tempRect.set(boss.x - r * 0.45f, boss.y - r * 1.05f, boss.x + r * 0.45f, boss.y - r * 0.58f)
        canvas.drawRoundRect(tempRect, 14f, 14f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 14f, 14f, bossOutlinePaint)

        bossCorePaint.color = when {
            isHit -> 0xFFFFF9C4.toInt()
            isTelegraphing || boss.isEnraged -> 0xFFFFD740.toInt()
            else -> 0xFFFF5252.toInt()
        }
        val visorOffsetX = boss.facingDir * r * 0.16f
        tempRect.set(
            boss.x + visorOffsetX - r * 0.24f,
            boss.y - r * 0.88f,
            boss.x + visorOffsetX + r * 0.24f,
            boss.y - r * 0.72f
        )
        canvas.drawRoundRect(tempRect, 8f, 8f, bossCorePaint)

        canvas.drawCircle(boss.x, boss.y + r * 0.12f, r * 0.24f, bossCorePaint)
    }

    private fun drawChanBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val isTelegraphing = boss.action == BossAction.TELEGRAPH_SHOCKWAVE ||
            boss.action == BossAction.TELEGRAPH_CHARGE

        if (isTelegraphing) {
            val auraRadius = r * (1.2f + 0.12f * sin(elapsedTime * 20f))
            canvas.drawCircle(x, y, auraRadius, bossTelegraphPaint)
        }

        tempRect.set(x - r * 0.44f, y - r * 0.82f, x + r * 0.44f, y + r * 0.12f)
        canvas.drawRoundRect(tempRect, 20f, 20f, chanHairPaint)

        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            boss.action == BossAction.CHARGING -> 0xFFFF7043.toInt()
            boss.isEnraged -> 0xFFAD1457.toInt()
            else -> 0xFFC62828.toInt()
        }
        tempPath.reset()
        tempPath.moveTo(x - r * 0.34f, y - r * 0.32f)
        tempPath.lineTo(x + r * 0.34f, y - r * 0.32f)
        tempPath.lineTo(x + r * 0.56f, y + r * 0.98f)
        tempPath.lineTo(x - r * 0.56f, y + r * 0.98f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawLine(x, y - r * 0.30f, x, y + r * 0.94f, chanGoldTrimPaint)

        canvas.drawCircle(x, y - r * 0.58f, r * 0.30f, if (isHit) bossArmorPaint else skinPaint)

        tempPath.reset()
        tempPath.moveTo(x - r * 0.86f, y - r * 0.72f)
        tempPath.lineTo(x, y - r * 1.32f)
        tempPath.lineTo(x + r * 0.86f, y - r * 0.72f)
        tempPath.close()
        canvas.drawPath(tempPath, if (isHit) bossArmorPaint else chanHatPaint)
        canvas.drawPath(tempPath, chanHatOutlinePaint)
    }

    private fun drawLolloZurichBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val isTelegraphing = boss.action == BossAction.TELEGRAPH_SHOCKWAVE ||
            boss.action == BossAction.TELEGRAPH_CHARGE

        if (isTelegraphing) {
            val auraRadius = r * (1.18f + 0.12f * sin(elapsedTime * 20f))
            canvas.drawCircle(x, y, auraRadius, bossTelegraphPaint)
        }

        // Smart Zurich blazer / jacket
        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            boss.isEnraged -> 0xFF37474F.toInt()
            else -> 0xFF263238.toInt()
        }
        tempRect.set(x - r * 0.55f, y - r * 0.28f, x + r * 0.55f, y + r * 0.96f)
        canvas.drawRoundRect(tempRect, 20f, 20f, bossArmorPaint)

        // Red Swiss tie
        tempPath.reset()
        tempPath.moveTo(x - 10f, y - r * 0.25f)
        tempPath.lineTo(x + 10f, y - r * 0.25f)
        tempPath.lineTo(x, y + r * 0.45f)
        tempPath.close()
        canvas.drawPath(tempPath, hanoiLanternRedPaint)

        // Bald round head with shiny specular reflection!
        val headY = y - r * 0.68f
        val headR = r * 0.44f
        canvas.drawCircle(x, headY, headR, if (isHit) bossArmorPaint else skinPaint)
        if (!isHit) {
            canvas.drawCircle(x - headR * 0.28f, headY - headR * 0.35f, headR * 0.22f, baldShinePaint)
            // Angry eyebrows
            val dir = boss.facingDir.toFloat()
            canvas.drawLine(x - 16f, headY - 10f, x - 2f, headY - 2f, darkDetailPaint)
            canvas.drawLine(x + 16f, headY - 10f, x + 2f, headY - 2f, darkDetailPaint)
            // Shouting mouth when complaining/telegraphing
            val mouthR = if (isTelegraphing || boss.action == BossAction.CHARGING) 11f else 6f
            canvas.drawCircle(x + dir * 6f, headY + 14f, mouthR, mouthPaint)
        }
    }

    private fun drawIvanoneBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val isTelegraphing = boss.action == BossAction.TELEGRAPH_SHOCKWAVE ||
            boss.action == BossAction.TELEGRAPH_CHARGE

        if (isTelegraphing) {
            val auraRadius = r * (1.2f + 0.12f * sin(elapsedTime * 20f))
            canvas.drawCircle(x, y, auraRadius, bossTelegraphPaint)
        }

        // Legs (athletic stance)
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFF212121.toInt()
        canvas.drawRoundRect(
            RectF(x - r * 0.38f, y + r * 0.35f, x - r * 0.08f, y + r * 0.98f),
            12f,
            12f,
            bossArmorPaint
        )
        canvas.drawRoundRect(
            RectF(x + r * 0.08f, y + r * 0.35f, x + r * 0.38f, y + r * 0.98f),
            12f,
            12f,
            bossArmorPaint
        )

        // Heroic V-taper muscular torso
        val torsoPaint = if (isHit) bossArmorPaint else skinPaint
        tempPath.reset()
        tempPath.moveTo(x - r * 0.72f, y - r * 0.42f)
        tempPath.lineTo(x + r * 0.72f, y - r * 0.42f)
        tempPath.lineTo(x + r * 0.38f, y + r * 0.40f)
        tempPath.lineTo(x - r * 0.38f, y + r * 0.40f)
        tempPath.close()
        canvas.drawPath(tempPath, torsoPaint)

        // Big muscular shoulders / biceps
        canvas.drawCircle(x - r * 0.68f, y - r * 0.28f, r * 0.26f, torsoPaint)
        canvas.drawCircle(x + r * 0.68f, y - r * 0.28f, r * 0.26f, torsoPaint)

        // Defined chest/abs lines
        if (!isHit) {
            canvas.drawLine(x - 22f, y - r * 0.12f, x + 22f, y - r * 0.12f, darkDetailPaint)
            canvas.drawLine(x, y - r * 0.12f, x, y + r * 0.26f, darkDetailPaint)
        }

        // Head + stylish hair
        val headY = y - r * 0.76f
        canvas.drawCircle(x, headY, r * 0.30f, torsoPaint)
        tempRect.set(x - r * 0.32f, headY - r * 0.36f, x + r * 0.32f, headY - r * 0.06f)
        canvas.drawRoundRect(tempRect, 14f, 14f, chanHairPaint)

        // DSLR Camera held in front when telegraphing camera flash
        if (boss.action == BossAction.TELEGRAPH_CHARGE) {
            val camX = x + boss.facingDir * r * 0.58f
            val camY = y - r * 0.28f
            tempRect.set(camX - 24f, camY - 16f, camX + 24f, camY + 16f)
            canvas.drawRoundRect(tempRect, 8f, 8f, droneBodyPaint)
            canvas.drawCircle(camX + boss.facingDir * 8f, camY, 10f, cameraFlashOuterPaint)
        }
    }

    private fun drawPlayerShip(canvas: Canvas, player: Player, elapsedTime: Float) {
        if (player.isInvulnerable && ((elapsedTime * 16f).toInt() % 2 == 0)) {
            return
        }

        val r = player.radius
        tempPath.reset()
        tempPath.moveTo(player.x, player.y - r * 1.15f)
        tempPath.lineTo(player.x + r, player.y + r * 0.9f)
        tempPath.lineTo(player.x, player.y + r * 0.45f)
        tempPath.lineTo(player.x - r, player.y + r * 0.9f)
        tempPath.close()

        canvas.drawPath(tempPath, playerPaint)
        canvas.drawCircle(player.x, player.y + r * 0.05f, r * 0.28f, playerAccentPaint)
    }

    private fun drawMeleeCharacter(
        canvas: Canvas,
        player: Player,
        elapsedTime: Float,
        hasShield: Boolean,
        enablePistol: Boolean = false
    ) {
        if (player.isInvulnerable && ((elapsedTime * 16f).toInt() % 2 == 0)) {
            return
        }

        val x = player.x
        val y = player.y
        val r = player.radius
        val dir = player.facingDir.toFloat()
        val walkSwing = if (player.onGround && abs(player.vx) > 10f) {
            sin(elapsedTime * 18f) * 14f
        } else {
            0f
        }

        canvas.drawLine(x - 6f, y + r * 0.3f, x - 12f - walkSwing, y + r, playerLimbPaint)
        canvas.drawLine(x + 6f, y + r * 0.3f, x + 12f + walkSwing, y + r, playerLimbPaint)

        tempRect.set(x - 16f, y - r * 0.32f, x + 16f, y + r * 0.38f)
        canvas.drawRoundRect(tempRect, 10f, 10f, playerPaint)

        canvas.drawCircle(x, y - r * 0.68f, 17f, playerAccentPaint)

        if (player.hasDamageBoost) {
            canvas.drawCircle(x, y, r * 1.48f, bossTelegraphPaint)
        } else if (player.hasSpeedBoost) {
            canvas.drawCircle(x, y, r * 1.38f, slashArcPaint.apply { strokeWidth = 6f })
            slashArcPaint.strokeWidth = 16f
        }

        val armStartX = x + dir * 12f
        val armStartY = y - r * 0.1f
        if (enablePistol) {
            val recoil = if (player.isAttacking) -6f * dir else 0f
            val gunBaseX = x + dir * 20f + recoil
            val gunY = y - 10f
            val barrelTipX = gunBaseX + dir * 34f
            bossArmorPaint.color = 0xFF37474F.toInt()
            tempRect.set(
                min(gunBaseX, barrelTipX),
                gunY - 7f,
                kotlin.math.max(gunBaseX, barrelTipX),
                gunY + 5f
            )
            canvas.drawRoundRect(tempRect, 4f, 4f, bossArmorPaint)
            canvas.drawRoundRect(tempRect, 4f, 4f, bossOutlinePaint)
            tempRect.set(gunBaseX - 6f, gunY + 2f, gunBaseX + 6f, gunY + 18f)
            canvas.drawRoundRect(tempRect, 3f, 3f, bossArmorPaint)
            if (player.isAttacking) {
                canvas.drawCircle(barrelTipX + dir * 8f, gunY - 1f, 12f, hanoiLanternGoldPaint)
                canvas.drawCircle(barrelTipX + dir * 8f, gunY - 1f, 6f, swissCrossWhitePaint)
            }
        } else {
            when (player.weapon) {
                WeaponType.HAMMER -> {
                    val tipX = if (player.isAttacking) x + dir * 90f else x + dir * 56f
                    val tipY = if (player.isAttacking) y + 4f else y - 28f
                    canvas.drawLine(armStartX, armStartY, tipX, tipY, swordPaint)
                    tempRect.set(tipX - 20f, tipY - 14f, tipX + 20f, tipY + 14f)
                    canvas.drawRoundRect(tempRect, 6f, 6f, hanoiLanternGoldPaint)
                    canvas.drawRoundRect(tempRect, 6f, 6f, controlAttackBorderPaint)
                }
                WeaponType.KATANA -> {
                    val tipX = if (player.isAttacking) x + dir * 98f else x + dir * 64f
                    val tipY = if (player.isAttacking) y - 8f else y - 34f
                    canvas.drawLine(armStartX, armStartY, tipX, tipY, speechBubbleBorderPaint)
                }
                WeaponType.SPEAR -> {
                    val tipX = if (player.isAttacking) x + dir * 112f else x + dir * 74f
                    val tipY = y - 10f
                    canvas.drawLine(armStartX, armStartY, tipX, tipY, chanGoldTrimPaint)
                    canvas.drawCircle(tipX, tipY, 8f, hanoiLanternGoldPaint)
                }
                WeaponType.SWORD -> {
                    val swordTipX = if (player.isAttacking) x + dir * 82f else x + dir * 48f
                    val swordTipY = if (player.isAttacking) y - 6f else y - 24f
                    canvas.drawLine(armStartX, armStartY, swordTipX, swordTipY, swordPaint)
                }
            }
        }

        if (hasShield) {
            val shieldX = if (player.isBlocking) x + dir * 34f else x - dir * 20f
            val shieldHalfW = if (player.isBlocking) 14f else 10f
            val shieldHalfH = if (player.isBlocking) 34f else 22f
            tempRect.set(
                shieldX - shieldHalfW,
                y - shieldHalfH,
                shieldX + shieldHalfW,
                y + shieldHalfH
            )
            shieldFillPaint.color = if (player.shieldFlashTimer > 0f) {
                0xFFFFF59D.toInt()
            } else {
                0xFF1565C0.toInt()
            }
            canvas.drawRoundRect(tempRect, 10f, 10f, shieldFillPaint)
            canvas.drawRoundRect(tempRect, 10f, 10f, shieldBorderPaint)

            if (player.isBlocking) {
                canvas.drawCircle(x, y - 4f, r * 1.42f, shieldAuraPaint)
            }
        }

        if (!enablePistol && player.isAttacking) {
            val arcRadius = if (player.weapon == WeaponType.HAMMER) 76f else 58f
            val arcCenterX = x + dir * 48f
            tempRect.set(arcCenterX - arcRadius, y - arcRadius, arcCenterX + arcRadius, y + arcRadius)
            val startAngle = if (player.facingDir >= 0) -65f else 115f
            canvas.drawArc(tempRect, startAngle, 130f, false, slashArcPaint)
        }
    }

    private fun drawMeleeControls(canvas: Canvas, hasShield: Boolean, enablePistol: Boolean = false) {
        drawControlButton(canvas, leftButtonRect(hasShield), "◀", style = ControlStyle.NORMAL)
        drawControlButton(canvas, rightButtonRect(hasShield), "▶", style = ControlStyle.NORMAL)
        if (hasShield) {
            drawControlButton(canvas, shieldButtonRect(), "SCUDO", style = ControlStyle.SHIELD)
        }
        drawControlButton(canvas, jumpButtonRect(hasShield), "SALTA", style = ControlStyle.NORMAL)
        drawControlButton(
            canvas,
            attackButtonRect(hasShield),
            if (enablePistol) "SPARA" else "COLPO",
            style = ControlStyle.ATTACK
        )
    }

    private enum class ControlStyle {
        NORMAL,
        SHIELD,
        ATTACK
    }

    private fun drawControlButton(
        canvas: Canvas,
        rect: RectF,
        label: String,
        style: ControlStyle
    ) {
        val bg = when (style) {
            ControlStyle.NORMAL -> controlBgPaint
            ControlStyle.SHIELD -> controlShieldBgPaint
            ControlStyle.ATTACK -> controlAccentBgPaint
        }
        val border = when (style) {
            ControlStyle.NORMAL -> controlBorderPaint
            ControlStyle.SHIELD -> controlShieldBorderPaint
            ControlStyle.ATTACK -> controlAttackBorderPaint
        }
        canvas.drawRoundRect(rect, 24f, 24f, bg)
        canvas.drawRoundRect(rect, 24f, 24f, border)
        canvas.drawText(label, rect.centerX(), rect.centerY() + 11f, controlLabelPaint)
    }

    private fun drawProjectiles(canvas: Canvas, state: GameState) {
        for (projectile in state.projectiles) {
            when (projectile.kind) {
                ProjectileKind.REFLECTABLE_ORB -> {
                    val pulse = 0.88f + 0.14f * sin(state.elapsedTime * 22f)
                    scratchFillPaint.color = if (projectile.fromPlayer) 0xFF00E5FF.toInt() else 0xFFFFD54F.toInt()
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.15f * pulse, scratchFillPaint)
                    scratchFillPaint.color = 0xFF69F0AE.toInt()
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 0.65f, scratchFillPaint)
                    scratchStrokePaint.color = Color.WHITE
                    scratchStrokePaint.strokeWidth = 4f
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.32f * pulse, scratchStrokePaint)
                }
                ProjectileKind.LUNAR_BOMB -> {
                    val pulse = 0.5f + 0.5f * sin(state.elapsedTime * 28f)
                    scratchFillPaint.color = 0xFF3E1025.toInt()
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius, scratchFillPaint)
                    scratchStrokePaint.color = Color.argb((160 + pulse * 95).toInt(), 255, 87, 34)
                    scratchStrokePaint.strokeWidth = 5f
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.05f, scratchStrokePaint)
                    scratchFillPaint.color = 0xFFFFAB40.toInt()
                    canvas.drawCircle(projectile.x, projectile.y - projectile.radius * 0.5f, 6f + pulse * 4f, scratchFillPaint)
                }
                ProjectileKind.FORGE_HAMMER -> {
                    // Spinning blazing molten boomerang warhammer!
                    canvas.save()
                    canvas.translate(projectile.x, projectile.y)
                    canvas.rotate(state.elapsedTime * 680f)
                    // Fiery spin aura ring
                    scratchStrokePaint.color = Color.argb(170, 255, 109, 0)
                    scratchStrokePaint.strokeWidth = 5f
                    canvas.drawCircle(0f, 0f, projectile.radius * 1.18f, scratchStrokePaint)
                    // Iron handle
                    scratchFillPaint.color = 0xFF4E342E.toInt()
                    tempRect.set(-4f, -projectile.radius * 0.9f, 4f, projectile.radius * 0.95f)
                    canvas.drawRoundRect(tempRect, 3f, 3f, scratchFillPaint)
                    // Molten hammer head
                    scratchFillPaint.color = 0xFFFF6D00.toInt()
                    tempRect.set(-projectile.radius * 0.92f, -projectile.radius * 0.95f, projectile.radius * 0.92f, -projectile.radius * 0.25f)
                    canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)
                    scratchStrokePaint.color = 0xFFFFD54F.toInt()
                    scratchStrokePaint.strokeWidth = 3f
                    canvas.drawRoundRect(tempRect, 6f, 6f, scratchStrokePaint)
                    canvas.restore()
                }
                ProjectileKind.MAGMA_SLAG -> {
                    val pulse = 0.88f + 0.14f * sin(state.elapsedTime * 20f)
                    scratchFillPaint.color = 0xFFD84315.toInt()
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.15f * pulse, scratchFillPaint)
                    scratchFillPaint.color = 0xFFFFAB00.toInt()
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 0.62f, scratchFillPaint)
                    scratchStrokePaint.color = 0xFFFFE57F.toInt()
                    scratchStrokePaint.strokeWidth = 3f
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.12f, scratchStrokePaint)
                }
                ProjectileKind.SIGRID_PAN -> {
                    // Spinning cast-iron Flemish frying pan with golden waffle!
                    canvas.save()
                    canvas.translate(projectile.x, projectile.y)
                    canvas.rotate(state.elapsedTime * 580f)
                    // Pan handle
                    scratchFillPaint.color = 0xFF3E2723.toInt()
                    tempRect.set(projectile.radius * 0.65f, -4f, projectile.radius * 1.55f, 4f)
                    canvas.drawRoundRect(tempRect, 3f, 3f, scratchFillPaint)
                    // Cast-iron pan body
                    scratchFillPaint.color = 0xFF263238.toInt()
                    canvas.drawCircle(0f, 0f, projectile.radius, scratchFillPaint)
                    // Golden Belgian waffle inside!
                    scratchFillPaint.color = 0xFFFFCA28.toInt()
                    canvas.drawCircle(0f, 0f, projectile.radius * 0.68f, scratchFillPaint)
                    scratchStrokePaint.color = 0xFFFF8F00.toInt()
                    scratchStrokePaint.strokeWidth = 2.5f
                    canvas.drawLine(-7f, -7f, 7f, -7f, scratchStrokePaint)
                    canvas.drawLine(-7f, 0f, 7f, 0f, scratchStrokePaint)
                    canvas.drawLine(-7f, 7f, 7f, 7f, scratchStrokePaint)
                    canvas.drawLine(-4f, -9f, -4f, 9f, scratchStrokePaint)
                    canvas.drawLine(4f, -9f, 4f, 9f, scratchStrokePaint)
                    canvas.restore()
                }
                ProjectileKind.SIGRID_VOICE_WAVE -> {
                    // Loud voice concentric sonic rings!
                    val pulse = 0.85f + 0.22f * sin(state.elapsedTime * 28f)
                    scratchFillPaint.color = Color.argb(130, 224, 64, 251)
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.15f * pulse, scratchFillPaint)
                    scratchStrokePaint.color = 0xFF00E5FF.toInt()
                    scratchStrokePaint.strokeWidth = 4.5f
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.25f * pulse, scratchStrokePaint)
                    scratchStrokePaint.color = 0xFFFFEA00.toInt()
                    scratchStrokePaint.strokeWidth = 3f
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 0.70f, scratchStrokePaint)
                }
                ProjectileKind.SIGRID_SNOWBALL -> {
                    // Sparkling alpine snowball!
                    scratchFillPaint.color = 0xFFE1F5FE.toInt()
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.08f, scratchFillPaint)
                    scratchFillPaint.color = Color.WHITE
                    canvas.drawCircle(projectile.x - 4f, projectile.y - 4f, projectile.radius * 0.62f, scratchFillPaint)
                    scratchStrokePaint.color = 0xFF4FC3F7.toInt()
                    scratchStrokePaint.strokeWidth = 3f
                    canvas.drawCircle(projectile.x, projectile.y, projectile.radius * 1.08f, scratchStrokePaint)
                }
                ProjectileKind.NEVAN_BAT -> {
                    // Animated flapping black electric bat with glowing violet aura!
                    val flap = sin(state.elapsedTime * 34f + projectile.x * 0.05f) * 9f
                    val pr = projectile.radius
                    scratchFillPaint.color = Color.argb(110, 224, 64, 251)
                    canvas.drawCircle(projectile.x, projectile.y, pr * 1.35f, scratchFillPaint)
                    scratchFillPaint.color = 0xFF1A0A26.toInt()
                    tempPath.reset()
                    tempPath.moveTo(projectile.x, projectile.y - pr * 0.4f)
                    tempPath.lineTo(projectile.x - pr * 1.45f, projectile.y - pr * 0.6f + flap)
                    tempPath.lineTo(projectile.x - pr * 0.65f, projectile.y + pr * 0.45f)
                    tempPath.lineTo(projectile.x, projectile.y + pr * 0.25f)
                    tempPath.lineTo(projectile.x + pr * 0.65f, projectile.y + pr * 0.45f)
                    tempPath.lineTo(projectile.x + pr * 1.45f, projectile.y - pr * 0.6f + flap)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                    scratchStrokePaint.color = 0xFFE040FB.toInt()
                    scratchStrokePaint.strokeWidth = 2.5f
                    canvas.drawPath(tempPath, scratchStrokePaint)
                    // Glowing violet-cyan bat eyes
                    scratchFillPaint.color = 0xFF00E5FF.toInt()
                    canvas.drawCircle(projectile.x - 4f, projectile.y - 2f, 2.5f, scratchFillPaint)
                    canvas.drawCircle(projectile.x + 4f, projectile.y - 2f, 2.5f, scratchFillPaint)
                }
                ProjectileKind.NEVAN_BLADE -> {
                    // Crackling crescent electric scythe wave!
                    val dir = if (projectile.vx >= 0f) 1f else -1f
                    val pr = projectile.radius
                    scratchStrokePaint.color = 0xFFE040FB.toInt()
                    scratchStrokePaint.strokeWidth = 8f
                    tempRect.set(projectile.x - pr * 1.2f, projectile.y - pr * 1.2f, projectile.x + pr * 1.2f, projectile.y + pr * 1.2f)
                    canvas.drawArc(tempRect, if (dir > 0f) -65f else 115f, 130f, false, scratchStrokePaint)
                    scratchStrokePaint.color = 0xFF00E5FF.toInt()
                    scratchStrokePaint.strokeWidth = 3.5f
                    canvas.drawArc(tempRect, if (dir > 0f) -55f else 125f, 110f, false, scratchStrokePaint)
                }
                ProjectileKind.PLAYER_BOLT -> {
                    tempRect.set(
                        projectile.x - projectile.radius * 0.55f,
                        projectile.y - projectile.radius * 1.4f,
                        projectile.x + projectile.radius * 0.55f,
                        projectile.y + projectile.radius * 1.4f
                    )
                    canvas.drawRoundRect(tempRect, 8f, 8f, playerShotPaint)
                }
                ProjectileKind.SHOCKWAVE -> {
                    tempRect.set(
                        projectile.x - projectile.radius * 1.3f,
                        projectile.y - projectile.radius * 0.85f,
                        projectile.x + projectile.radius * 1.3f,
                        projectile.y + projectile.radius
                    )
                    canvas.drawRoundRect(tempRect, 14f, 14f, shockwavePaint)
                    canvas.drawCircle(
                        projectile.x,
                        projectile.y,
                        projectile.radius * 0.45f,
                        shockwaveCorePaint
                    )
                }
                ProjectileKind.LANTERN -> {
                    tempRect.set(
                        projectile.x - projectile.radius * 0.85f,
                        projectile.y - projectile.radius * 1.15f,
                        projectile.x + projectile.radius * 0.85f,
                        projectile.y + projectile.radius * 1.15f
                    )
                    canvas.drawOval(tempRect, hanoiLanternRedPaint)
                    canvas.drawCircle(
                        projectile.x,
                        projectile.y,
                        projectile.radius * 0.45f,
                        hanoiLanternGoldPaint
                    )
                }
                ProjectileKind.COMPLAINT -> {
                    val text = projectile.label ?: "CHE ANSIA!"
                    val halfW = (speechBubbleTextPaint.measureText(text) / 2f + 22f).coerceAtLeast(72f)
                    val halfH = 26f
                    tempRect.set(
                        projectile.x - halfW,
                        projectile.y - halfH,
                        projectile.x + halfW,
                        projectile.y + halfH
                    )
                    canvas.drawRoundRect(tempRect, 16f, 16f, speechBubbleBgPaint)
                    canvas.drawRoundRect(tempRect, 16f, 16f, speechBubbleBorderPaint)
                    canvas.drawText(text, projectile.x, projectile.y + 8f, speechBubbleTextPaint)
                }
                ProjectileKind.DRONE -> {
                    val x = projectile.x
                    val y = projectile.y
                    val rotorJitter = sin(state.elapsedTime * 40f) * 6f
                    // Drone arms & spinning rotors
                    canvas.drawLine(x - 30f, y - 16f, x - 8f, y - 16f + rotorJitter * 0.2f, droneRotorPaint)
                    canvas.drawLine(x + 8f, y - 16f, x + 30f, y - 16f - rotorJitter * 0.2f, droneRotorPaint)
                    tempRect.set(x - 24f, y - 10f, x + 24f, y + 12f)
                    canvas.drawRoundRect(tempRect, 8f, 8f, droneBodyPaint)
                    canvas.drawCircle(x, y + 1f, 6f, droneLedPaint)
                }
                ProjectileKind.CAMERA_FLASH -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius * 1.3f
                    canvas.drawCircle(x, y, r, cameraFlashOuterPaint)
                    canvas.drawLine(x - r * 1.2f, y, x + r * 1.2f, y, cameraFlashInnerPaint)
                    canvas.drawLine(x, y - r * 1.2f, x, y + r * 1.2f, cameraFlashInnerPaint)
                    canvas.drawCircle(x, y, r * 0.55f, cameraFlashInnerPaint)
                }
                ProjectileKind.TAX_FORM -> {
                    val text = projectile.label ?: "TASSE CHF!"
                    val halfW = (speechBubbleTextPaint.measureText(text) / 2f + 22f).coerceAtLeast(82f)
                    val halfH = 28f
                    tempRect.set(
                        projectile.x - halfW,
                        projectile.y - halfH,
                        projectile.x + halfW,
                        projectile.y + halfH
                    )
                    canvas.drawRoundRect(tempRect, 10f, 10f, speechBubbleBgPaint)
                    canvas.drawRoundRect(tempRect, 10f, 10f, controlShieldBorderPaint)
                    canvas.drawText(text, projectile.x, projectile.y + 8f, speechBubbleTextPaint)
                }
                ProjectileKind.WEIRD_TOOTH -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius
                    // Giant weird crooked tooth!
                    tempPath.reset()
                    tempPath.moveTo(x - r * 0.7f, y - r * 0.8f)
                    tempPath.lineTo(x + r * 0.75f, y - r * 0.65f)
                    tempPath.lineTo(x + r * 0.5f, y + r * 0.9f)
                    tempPath.lineTo(x + r * 0.05f, y + r * 0.35f)
                    tempPath.lineTo(x - r * 0.45f, y + r * 0.95f)
                    tempPath.close()
                    canvas.drawPath(tempPath, swissCrossWhitePaint)
                    canvas.drawPath(tempPath, controlShieldBorderPaint)
                }
                ProjectileKind.HEART -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius
                    scratchFillPaint.color = 0xFFEC407A.toInt()
                    canvas.drawCircle(x - r * 0.38f, y - r * 0.2f, r * 0.52f, scratchFillPaint)
                    canvas.drawCircle(x + r * 0.38f, y - r * 0.2f, r * 0.52f, scratchFillPaint)
                    tempPath.reset()
                    tempPath.moveTo(x - r * 0.85f, y - r * 0.05f)
                    tempPath.lineTo(x, y + r * 0.95f)
                    tempPath.lineTo(x + r * 0.85f, y - r * 0.05f)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                    projectile.label?.let { text ->
                        canvas.drawText(text, x, y - r - 10f, phaseBadgePaint)
                    }
                }
                ProjectileKind.SCREAM_WAVE -> {
                    val text = projectile.label ?: "OHHH!"
                    val halfW = (speechBubbleTextPaint.measureText(text) / 2f + 26f).coerceAtLeast(90f)
                    val halfH = 30f
                    tempRect.set(
                        projectile.x - halfW,
                        projectile.y - halfH,
                        projectile.x + halfW,
                        projectile.y + halfH
                    )
                    canvas.drawRoundRect(tempRect, 20f, 20f, shockwaveCorePaint)
                    canvas.drawRoundRect(tempRect, 20f, 20f, speechBubbleBorderPaint)
                    canvas.drawText(text, projectile.x, projectile.y + 8f, speechBubbleTextPaint)
                }
                ProjectileKind.RICE_CHICKEN -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius
                    // Meal-prep bowl with white rice + golden chicken chunks
                    tempRect.set(x - r * 1.15f, y - r * 0.2f, x + r * 1.15f, y + r * 0.95f)
                    canvas.drawRoundRect(tempRect, 14f, 14f, droneBodyPaint)
                    canvas.drawCircle(x - 10f, y - 6f, 13f, swissCrossWhitePaint)
                    canvas.drawCircle(x + 10f, y - 6f, 13f, swissCrossWhitePaint)
                    canvas.drawCircle(x, y - 10f, 10f, hanoiLanternGoldPaint)
                    canvas.drawText("200g", x, y + r * 0.55f, speechBubbleTextPaint)
                }
                ProjectileKind.DATING_FLEX -> {
                    val text = projectile.label ?: "SONO PIENO DI MILIONI!"
                    val halfW = (speechBubbleTextPaint.measureText(text) / 2f + 24f).coerceAtLeast(92f)
                    val halfH = 28f
                    tempRect.set(
                        projectile.x - halfW,
                        projectile.y - halfH,
                        projectile.x + halfW,
                        projectile.y + halfH
                    )
                    canvas.drawRoundRect(tempRect, 18f, 18f, hanoiLanternGoldPaint)
                    canvas.drawRoundRect(tempRect, 18f, 18f, speechBubbleBorderPaint)
                    canvas.drawText(text, projectile.x, projectile.y + 8f, speechBubbleTextPaint)
                }
                ProjectileKind.HOT_STONE -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius
                    tempRect.set(x - r * 1.15f, y - r * 0.85f, x + r * 1.15f, y + r * 0.85f)
                    canvas.drawOval(tempRect, droneBodyPaint)
                    canvas.drawOval(tempRect, shockwavePaint)
                    canvas.drawCircle(x, y, r * 0.42f, shockwaveCorePaint)
                }
                ProjectileKind.COMPUTER -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius
                    // Laptop screen
                    bossArmorPaint.color = 0xFF37474F.toInt()
                    tempRect.set(x - r, y - r * 0.82f, x + r, y + r * 0.25f)
                    canvas.drawRoundRect(tempRect, 6f, 6f, bossArmorPaint)
                    canvas.drawRoundRect(tempRect, 6f, 6f, bossOutlinePaint)
                    // Glowing blue display
                    bossCorePaint.color = 0xFF40C4FF.toInt()
                    tempRect.set(x - r * 0.82f, y - r * 0.65f, x + r * 0.82f, y + r * 0.12f)
                    canvas.drawRect(tempRect, bossCorePaint)
                    // Keyboard base
                    bossArmorPaint.color = 0xFF78909C.toInt()
                    tempRect.set(x - r * 1.18f, y + r * 0.25f, x + r * 1.18f, y + r * 0.60f)
                    canvas.drawRoundRect(tempRect, 5f, 5f, bossArmorPaint)
                    canvas.drawRoundRect(tempRect, 5f, 5f, bossOutlinePaint)
                }
                ProjectileKind.TV -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius
                    // Glowing reflectable aura (gold incoming, cyan when bounced back!)
                    val auraPaint = if (projectile.fromPlayer) controlShieldBorderPaint else controlAttackBorderPaint
                    canvas.drawCircle(x, y, r * 1.18f, auraPaint)
                    // Rabbit-ear antennas
                    canvas.drawLine(x - 6f, y - r * 0.72f, x - r * 0.55f, y - r * 1.25f, bossOutlinePaint)
                    canvas.drawLine(x + 6f, y - r * 0.72f, x + r * 0.55f, y - r * 1.25f, bossOutlinePaint)
                    // TV cabinet
                    bossArmorPaint.color = 0xFF263238.toInt()
                    tempRect.set(x - r * 0.96f, y - r * 0.72f, x + r * 0.96f, y + r * 0.72f)
                    canvas.drawRoundRect(tempRect, 10f, 10f, bossArmorPaint)
                    canvas.drawRoundRect(tempRect, 10f, 10f, bossOutlinePaint)
                    // Screen
                    bossCorePaint.color = if (projectile.fromPlayer) 0xFF00E5FF.toInt() else 0xFF90CAF9.toInt()
                    tempRect.set(x - r * 0.74f, y - r * 0.52f, x + r * 0.52f, y + r * 0.52f)
                    canvas.drawRoundRect(tempRect, 6f, 6f, bossCorePaint)
                    // Knobs
                    canvas.drawCircle(x + r * 0.72f, y - r * 0.2f, 5f, hanoiLanternGoldPaint)
                    canvas.drawCircle(x + r * 0.72f, y + r * 0.2f, 5f, hanoiLanternGoldPaint)
                }
                ProjectileKind.SOFA -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius
                    val auraPaint = if (projectile.fromPlayer) controlShieldBorderPaint else controlAttackBorderPaint
                    canvas.drawCircle(x, y, r * 1.15f, auraPaint)
                    // Sofa backrest
                    bossArmorPaint.color = if (projectile.fromPlayer) 0xFF00ACC1.toInt() else 0xFFC62828.toInt()
                    tempRect.set(x - r * 0.98f, y - r * 0.65f, x + r * 0.98f, y + r * 0.15f)
                    canvas.drawRoundRect(tempRect, 12f, 12f, bossArmorPaint)
                    canvas.drawRoundRect(tempRect, 12f, 12f, bossOutlinePaint)
                    // Seat cushions
                    bossCorePaint.color = if (projectile.fromPlayer) 0xFF26C6DA.toInt() else 0xFFE53935.toInt()
                    tempRect.set(x - r * 0.85f, y - r * 0.05f, x + r * 0.85f, y + r * 0.52f)
                    canvas.drawRoundRect(tempRect, 8f, 8f, bossCorePaint)
                    canvas.drawRoundRect(tempRect, 8f, 8f, bossOutlinePaint)
                    // Armrests
                    tempRect.set(x - r * 1.08f, y - r * 0.22f, x - r * 0.72f, y + r * 0.52f)
                    canvas.drawRoundRect(tempRect, 8f, 8f, bossArmorPaint)
                    canvas.drawRoundRect(tempRect, 8f, 8f, bossOutlinePaint)
                    tempRect.set(x + r * 0.72f, y - r * 0.22f, x + r * 1.08f, y + r * 0.52f)
                    canvas.drawRoundRect(tempRect, 8f, 8f, bossArmorPaint)
                    canvas.drawRoundRect(tempRect, 8f, 8f, bossOutlinePaint)
                }
                ProjectileKind.FART_CLOUD -> {
                    val x = projectile.x
                    val y = projectile.y
                    val r = projectile.radius
                    // Bubbly toxic green fart cloud
                    bossArmorPaint.color = Color.argb(210, 118, 255, 3)
                    canvas.drawCircle(x, y, r * 0.92f, bossArmorPaint)
                    canvas.drawCircle(x - r * 0.52f, y + r * 0.16f, r * 0.62f, bossArmorPaint)
                    canvas.drawCircle(x + r * 0.52f, y + r * 0.16f, r * 0.62f, bossArmorPaint)
                    canvas.drawCircle(x, y - r * 0.42f, r * 0.58f, bossArmorPaint)
                    bossCorePaint.color = Color.argb(190, 178, 255, 89)
                    canvas.drawCircle(x, y, r * 0.55f, bossCorePaint)
                    val label = projectile.label
                    if (label != null) {
                        canvas.drawText(label, x, y + 8f, speechBubbleTextPaint)
                    }
                }
                ProjectileKind.BOSS_ORB -> {
                    if (state.level.enableGlassCannon && state.boss.phase == 4) {
                        val spinDeg = (state.elapsedTime * 720f + projectile.x * 2f) % 360f
                        val r = projectile.radius * 1.45f
                        canvas.save()
                        canvas.translate(projectile.x, projectile.y)
                        canvas.rotate(spinDeg)
                        scratchFillPaint.color = 0xFFE0F7FA.toInt()
                        tempPath.reset()
                        tempPath.moveTo(r * 1.45f, 0f)
                        tempPath.lineTo(-r * 0.4f, -r * 0.45f)
                        tempPath.lineTo(-r * 1.0f, 0f)
                        tempPath.lineTo(-r * 0.4f, r * 0.45f)
                        tempPath.close()
                        canvas.drawPath(tempPath, scratchFillPaint)
                        scratchStrokePaint.color = 0xFF00E5FF.toInt()
                        scratchStrokePaint.strokeWidth = 3f
                        canvas.drawPath(tempPath, scratchStrokePaint)
                        canvas.restore()
                    } else {
                        canvas.drawCircle(projectile.x, projectile.y, projectile.radius, bossShotOuterPaint)
                        canvas.drawCircle(
                            projectile.x,
                            projectile.y,
                            projectile.radius * 0.5f,
                            bossShotInnerPaint
                        )
                    }
                }
            }
        }
    }

    private fun drawGoogleCampusBackground(canvas: Canvas, state: GameState) {
        skyGradientPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            state.groundY,
            intArrayOf(
                0xFF111827.toInt(),
                0xFF1E293B.toInt(),
                0xFF334155.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        // Modern Google glass office building
        canvas.drawRect(140f, state.groundY - 420f, 860f, state.groundY, zurichCityPaint)
        // Four iconic Google color dots
        val dotColors = intArrayOf(
            0xFF4285F4.toInt(),
            0xFFEA4335.toInt(),
            0xFFFBBC05.toInt(),
            0xFF34A853.toInt()
        )
        for (i in dotColors.indices) {
            scratchFillPaint.color = dotColors[i]
            canvas.drawCircle(365f + i * 90f, state.groundY - 335f, 24f, scratchFillPaint)
        }
        canvas.drawText("GOOGLE CAMPUS", 500f, state.groundY - 260f, controlLabelPaint)
    }

    private fun drawMarcoGoogleBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val dir = boss.facingDir.toFloat()
        val isHit = boss.hitFlashTimer > 0f
        val isTelegraphing = boss.action == BossAction.TELEGRAPH_SHOCKWAVE ||
            boss.action == BossAction.TELEGRAPH_CHARGE

        if (isTelegraphing) {
            canvas.drawCircle(x, y, r * (1.28f + 0.1f * sin(elapsedTime * 22f)), bossTelegraphPaint)
        }

        // Marco sitting in the open Porsche cockpit
        val driverY = y - r * 0.42f
        canvas.drawCircle(x - dir * 8f, driverY - 26f, 22f, if (isHit) bossArmorPaint else skinPaint)
        tempRect.set(x - dir * 8f - 22f, driverY - 50f, x - dir * 8f + 22f, driverY - 30f)
        canvas.drawRoundRect(tempRect, 10f, 10f, chanHairPaint)
        // Camera held out the Porsche window
        val camX = x + dir * 42f
        val camY = driverY - 12f
        tempRect.set(camX - 18f, camY - 12f, camX + 18f, camY + 12f)
        canvas.drawRoundRect(tempRect, 6f, 6f, droneBodyPaint)
        canvas.drawCircle(camX + dir * 8f, camY, 8f, cameraFlashOuterPaint)

        // White Porsche 911 coupe body
        bossArmorPaint.color = if (isHit) 0xFFFFF59D.toInt() else Color.WHITE
        tempPath.reset()
        tempPath.moveTo(x - r * 1.25f, y + r * 0.58f)
        tempPath.lineTo(x - r * 1.15f, y + r * 0.02f)
        tempPath.lineTo(x - r * 0.55f, y - r * 0.36f)
        tempPath.lineTo(x + r * 0.45f, y - r * 0.36f)
        tempPath.lineTo(x + r * 1.18f, y + r * 0.08f)
        tempPath.lineTo(x + r * 1.25f, y + r * 0.58f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawPath(tempPath, controlBorderPaint)

        // Glowing headlight
        canvas.drawCircle(x + dir * r * 1.05f, y + r * 0.24f, 11f, hanoiLanternGoldPaint)

        // Sport wheels with red Porsche brake calipers
        val wheelY = y + r * 0.64f
        for (wx in listOf(x - r * 0.72f, x + r * 0.72f)) {
            canvas.drawCircle(wx, wheelY, 28f, chanHairPaint)
            canvas.drawCircle(wx, wheelY, 15f, barBorderPaint)
            canvas.drawCircle(wx, wheelY, 7f, hanoiLanternRedPaint)
        }
    }

    private fun drawParisBackground(canvas: Canvas, state: GameState) {
        skyGradientPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            state.groundY,
            intArrayOf(
                0xFF1D1433.toInt(),
                0xFF4A235A.toInt(),
                0xFF9B4B6B.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        // Eiffel Tower silhouette
        val cx = state.worldWidth * 0.5f
        val baseY = state.groundY
        tempPath.reset()
        tempPath.moveTo(cx - 150f, baseY)
        tempPath.lineTo(cx - 26f, baseY - 520f)
        tempPath.lineTo(cx + 26f, baseY - 520f)
        tempPath.lineTo(cx + 150f, baseY)
        tempPath.lineTo(cx + 80f, baseY)
        tempPath.lineTo(cx, baseY - 140f)
        tempPath.lineTo(cx - 80f, baseY)
        tempPath.close()
        canvas.drawPath(tempPath, hanoiSilhouettePaint)
        canvas.drawLine(cx, baseY - 520f, cx, baseY - 600f, hanoiGroundLinePaint)
    }

    private fun drawLouiseBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val isTelegraphing = boss.action == BossAction.TELEGRAPH_SHOCKWAVE ||
            boss.action == BossAction.TELEGRAPH_CHARGE

        if (isTelegraphing) {
            canvas.drawCircle(x, y, r * (1.2f + 0.12f * sin(elapsedTime * 20f)), bossTelegraphPaint)
        }

        // Flowing chestnut hair
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFF5D4037.toInt()
        tempRect.set(x - r * 0.46f, y - r * 0.85f, x + r * 0.46f, y + r * 0.16f)
        canvas.drawRoundRect(tempRect, 22f, 22f, bossArmorPaint)

        // Chic Parisian dress
        bossCorePaint.color = if (isHit) Color.WHITE else 0xFFAD1457.toInt()
        tempPath.reset()
        tempPath.moveTo(x - r * 0.34f, y - r * 0.28f)
        tempPath.lineTo(x + r * 0.34f, y - r * 0.28f)
        tempPath.lineTo(x + r * 0.56f, y + r * 0.96f)
        tempPath.lineTo(x - r * 0.56f, y + r * 0.96f)
        tempPath.close()
        canvas.drawPath(tempPath, bossCorePaint)

        // Face + bright blue eyes!
        val headY = y - r * 0.60f
        canvas.drawCircle(x, headY, r * 0.32f, if (isHit) bossArmorPaint else skinPaint)
        if (!isHit) {
            canvas.drawCircle(x - 10f, headY - 4f, 5.5f, playerPaint)
            canvas.drawCircle(x + 10f, headY - 4f, 5.5f, playerPaint)
        }

        // Chic red French beret
        tempRect.set(x - r * 0.46f, headY - r * 0.44f, x + r * 0.36f, headY - r * 0.14f)
        canvas.drawOval(tempRect, hanoiLanternRedPaint)
    }

    private fun drawPickups(canvas: Canvas, state: GameState) {
        for (pickup in state.pickups) {
            val bobY = pickup.y + sin(state.elapsedTime * 5f + pickup.x * 0.02f) * 8f
            val bgColor = when (pickup.kind) {
                PickupKind.WEAPON_HAMMER -> 0xFFFF8F00.toInt()
                PickupKind.WEAPON_KATANA -> 0xFFD81B60.toInt()
                PickupKind.WEAPON_SPEAR -> 0xFF00ACC1.toInt()
                PickupKind.HEAL -> 0xFF43A047.toInt()
                PickupKind.SPEED_BOOST -> 0xFF039BE5.toInt()
                PickupKind.POWER_SURGE -> 0xFFF4511E.toInt()
            }
            bossCorePaint.color = bgColor
            canvas.drawCircle(pickup.x, bobY, pickup.radius, bossCorePaint)
            canvas.drawCircle(pickup.x, bobY, pickup.radius, controlShieldBorderPaint)
            canvas.drawText(pickup.kind.label, pickup.x, bobY - pickup.radius - 10f, controlLabelPaint.apply {
                textSize = 22f
            })
            controlLabelPaint.textSize = 32f
        }
    }

    private fun drawHanoiSpaBackground(canvas: Canvas, state: GameState) {
        skyGradientPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            state.groundY,
            intArrayOf(
                0xFF211219.toInt(),
                0xFF4E2428.toInt(),
                0xFF8A4733.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        // Bamboo silhouettes on left and right
        for (bx in listOf(90f, 155f, 845f, 910f)) {
            canvas.drawLine(bx, 220f, bx, state.groundY, bambooPaint)
        }

        // Warm spa lotus emblem & candles
        val cx = state.worldWidth * 0.5f
        canvas.drawCircle(cx, 540f, 120f, studioBeamPaint)
        canvas.drawText("HANOI SPA", cx, 555f, controlLabelPaint)

        for (candleX in listOf(260f, 500f, 740f)) {
            val base = state.groundY
            canvas.drawRect(candleX - 14f, base - 48f, candleX + 14f, base, swissCrossWhitePaint)
            val flicker = sin(state.elapsedTime * 12f + candleX) * 4f
            canvas.drawCircle(candleX + flicker * 0.3f, base - 58f, 10f, hanoiLanternGoldPaint)
        }
    }

    private fun drawCaramelBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val isTelegraphing = boss.action == BossAction.TELEGRAPH_SHOCKWAVE ||
            boss.action == BossAction.TELEGRAPH_CHARGE

        if (isTelegraphing) {
            canvas.drawCircle(x, y, r * (1.25f + 0.12f * sin(elapsedTime * 20f)), bossTelegraphPaint)
        }

        // Golden-cyan hot-stone Armor Shield around Caramel when armor > 0!
        if (boss.hasArmor) {
            scratchStrokePaint.color = Color.argb(180, 38, 198, 218)
            scratchStrokePaint.strokeWidth = 12f
            canvas.drawCircle(x, y, r * 1.32f, scratchStrokePaint)
            canvas.drawCircle(x, y, r * 1.18f, shieldAuraPaint)
        }

        // Dark bun hair + lotus pin
        canvas.drawCircle(x, y - r * 0.96f, r * 0.22f, chanHairPaint)
        canvas.drawCircle(x + 14f, y - r * 1.02f, 10f, hanoiLanternRedPaint)

        // Caramel-gold silk spa tunic
        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            boss.phase == 3 -> 0xFFD84315.toInt()
            boss.phase == 2 -> 0xFFE65100.toInt()
            else -> 0xFFC67C3B.toInt()
        }
        tempPath.reset()
        tempPath.moveTo(x - r * 0.38f, y - r * 0.32f)
        tempPath.lineTo(x + r * 0.38f, y - r * 0.32f)
        tempPath.lineTo(x + r * 0.58f, y + r * 0.98f)
        tempPath.lineTo(x - r * 0.58f, y + r * 0.98f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawLine(x, y - r * 0.30f, x, y + r * 0.94f, chanGoldTrimPaint)

        // Face
        val headY = y - r * 0.62f
        canvas.drawCircle(x, headY, r * 0.32f, if (isHit) bossArmorPaint else skinPaint)

        // Stunned dizzy stars above head when Armor Break triggers!
        if (boss.isStunned) {
            for (i in 0..2) {
                val angle = elapsedTime * 6f + i * 2.1f
                val sx = x + (kotlin.math.cos(angle.toDouble()) * 42f).toFloat()
                val sy = headY - 42f + (sin(angle.toDouble()) * 10f).toFloat()
                canvas.drawCircle(sx, sy, 8f, hanoiLanternGoldPaint)
            }
        }
    }

    private fun drawOmegaFinaleBackground(canvas: Canvas, state: GameState) {
        val phase = state.boss.phase
        val colors = when (phase) {
            1 -> intArrayOf(
                0xFF0B0C22.toInt(),
                0xFF1D1B4B.toInt(),
                0xFF0E4A6B.toInt()
            )
            2 -> intArrayOf(
                0xFF1A080C.toInt(),
                0xFF5C1414.toInt(),
                0xFFB83B18.toInt()
            )
            else -> intArrayOf(
                0xFF140B24.toInt(),
                0xFF4A2B0E.toInt(),
                0xFFC78D1E.toInt()
            )
        }
        skyGradientPaint.shader = LinearGradient(0f, 0f, 0f, state.groundY, colors, null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        val cx = state.worldWidth * 0.5f
        val cy = 540f
        when (phase) {
            1 -> {
                // Scenario 1: Cyber Citadel
                drawArenaGrid(canvas, state.worldWidth, state.groundY)
                canvas.drawRect(60f, state.groundY - 290f, 220f, state.groundY, studioBuildingPaint)
                canvas.drawRect(780f, state.groundY - 340f, 940f, state.groundY, studioBuildingPaint)
                canvas.drawCircle(cx, cy, 130f + sin(state.elapsedTime * 3f) * 10f, controlBorderPaint)
                canvas.drawText("CYBER CITADEL", cx, 360f, controlLabelPaint)
            }
            2 -> {
                // Scenario 2: Vulcano Cosmico
                canvas.drawCircle(cx, cy, 145f, hanoiLanternRedPaint)
                canvas.drawCircle(cx, cy, 118f, studioBuildingPaint)
                tempPath.reset()
                tempPath.moveTo(0f, state.groundY)
                tempPath.lineTo(200f, state.groundY - 340f)
                tempPath.lineTo(420f, state.groundY - 120f)
                tempPath.lineTo(660f, state.groundY - 390f)
                tempPath.lineTo(state.worldWidth, state.groundY - 180f)
                tempPath.lineTo(state.worldWidth, state.groundY)
                tempPath.close()
                canvas.drawPath(tempPath, studioBuildingPaint)
                canvas.drawText("VULCANO COSMICO", cx, 360f, controlLabelPaint)
            }
            else -> {
                // Scenario 3: Singolarita Omega
                for (i in 1..3) {
                    val r = 90f * i + sin(state.elapsedTime * 5f + i) * 14f
                    canvas.drawCircle(cx, cy, r, shieldAuraPaint)
                }
                canvas.drawCircle(cx, cy, 55f, hanoiLanternGoldPaint)
                canvas.drawText("SINGOLARITÀ OMEGA", cx, 360f, controlLabelPaint)
            }
        }
    }

    private fun drawMovingPlatforms(canvas: Canvas, state: GameState) {
        state.platforms.forEachIndexed { idx, platform ->
            if (platform.isBroken) return@forEachIndexed
            val shakeX = if (platform.crumbleTimer > 0f) sin(state.elapsedTime * 70f) * 6f else 0f
            val appearP = if (platform.spawnTimer > 0f) (1f - (platform.spawnTimer / 0.55f).coerceIn(0f, 1f)) else 1f
            val ease = 1f - (1f - appearP) * (1f - appearP)
            val widthScale = if (platform.spawnTimer > 0f) (0.15f + 0.85f * ease) else 1f
            val riseY = if (platform.spawnTimer > 0f) (1f - ease) * 32f else 0f
            val halfW = (platform.width * widthScale) / 2f
            val left = platform.x - halfW + shakeX
            val right = platform.x + halfW + shakeX
            val top = platform.y + riseY
            val bottom = top + platform.height

            if (platform.spawnTimer > 0f) {
                // Luminous materialization light burst while platform is forming!
                val glowAlpha = ((1f - ease) * 210).toInt().coerceIn(0, 220)
                scratchStrokePaint.color = Color.argb(glowAlpha, 128, 222, 234)
                scratchStrokePaint.strokeWidth = 5f
                tempRect.set(left - 18f, top - 14f, right + 18f, bottom + 18f)
                canvas.drawRoundRect(tempRect, 18f, 18f, scratchStrokePaint)
            }

            if (state.level.arenaTheme == ArenaTheme.ANCIENT_TEMPLE) {
                when {
                    platform.isBreakable -> {
                        val crumbleRatio = (platform.crumbleTimer / 0.75f).coerceIn(0f, 1f)
                        scratchFillPaint.color = if (crumbleRatio > 0f) 0xFFBF360C.toInt() else 0xFF8D5524.toInt()
                        tempRect.set(left, top, right, bottom + 6f)
                        canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
                        scratchStrokePaint.color = if (crumbleRatio > 0f) 0xFFFFAB40.toInt() else 0xFFD7A86E.toInt()
                        scratchStrokePaint.strokeWidth = 3.5f
                        canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
                        // Visible cracks across breakable stone
                        scratchStrokePaint.color = 0xFF3E2723.toInt()
                        scratchStrokePaint.strokeWidth = 3f
                        val mid = (left + right) * 0.5f
                        canvas.drawLine(mid - 35f, top + 2f, mid - 12f, bottom + 4f, scratchStrokePaint)
                        canvas.drawLine(mid + 18f, top + 2f, mid + 38f, bottom + 4f, scratchStrokePaint)
                    }
                    platform.vx != 0f -> {
                        // Moving bronze temple gondola with glowing cyan runes
                        scratchFillPaint.color = 0xFF37474F.toInt()
                        tempRect.set(left, top, right, bottom + 5f)
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
                        scratchStrokePaint.color = 0xFF26C6DA.toInt()
                        scratchStrokePaint.strokeWidth = 3.5f
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchStrokePaint)
                        canvas.drawCircle(left + 26f, bottom + 8f, 6f, hanoiLanternGoldPaint)
                        canvas.drawCircle(right - 26f, bottom + 8f, 6f, hanoiLanternGoldPaint)
                    }
                    else -> {
                        // Fixed carved sandstone altar with gold trim
                        scratchFillPaint.color = 0xFF5D4E3C.toInt()
                        tempRect.set(left, top, right, bottom + 10f)
                        canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
                        scratchStrokePaint.color = 0xFFFFD54F.toInt()
                        scratchStrokePaint.strokeWidth = 3.5f
                        canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
                        scratchFillPaint.color = 0xFF3E3429.toInt()
                        canvas.drawRect(left + 18f, bottom + 10f, left + 36f, bottom + 26f, scratchFillPaint)
                        canvas.drawRect(right - 36f, bottom + 10f, right - 18f, bottom + 26f, scratchFillPaint)
                    }
                }
                return@forEachIndexed
            }

            if (state.level.arenaTheme == ArenaTheme.CRYSTAL_TERRACE) {
                val isFadingParkour = state.level.enableGlassCannon &&
                    state.boss.phase == 1 &&
                    idx > 0 &&
                    state.internal.sniperParkourTimer in 0.01f..1.8f
                val flickerAlpha = if (isFadingParkour) {
                    (110 + (120 * (0.5f + 0.5f * sin(state.elapsedTime * 34f)))).toInt()
                } else {
                    (255 * ease).toInt().coerceIn(40, 255)
                }
                // Pretty marble & rose-gold crystal balcony with hanging prism pendants
                scratchFillPaint.color = Color.argb(flickerAlpha, 237, 231, 246)
                tempRect.set(left, top, right, bottom + 6f)
                canvas.drawRoundRect(tempRect, 12f, 12f, scratchFillPaint)
                scratchStrokePaint.color = if (isFadingParkour) {
                    Color.argb(flickerAlpha, 255, 213, 79)
                } else {
                    Color.argb(flickerAlpha, 244, 143, 177)
                }
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawRoundRect(tempRect, 12f, 12f, scratchStrokePaint)
                // Decorative arches & hanging crystals underneath
                scratchFillPaint.color = Color.argb(flickerAlpha, 128, 222, 234)
                for (cx in floatArrayOf(left + 34f * widthScale, platform.x, right - 34f * widthScale)) {
                    tempPath.reset()
                    tempPath.moveTo(cx, bottom + 6f)
                    tempPath.lineTo(cx + 8f, bottom + 18f)
                    tempPath.lineTo(cx, bottom + 30f)
                    tempPath.lineTo(cx - 8f, bottom + 18f)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                }

                // Phase 2 Platform Integrity indicator: cracks + 2 glowing diamonds under Selene's current platform!
                if (state.level.enableGlassCannon && state.boss.phase == 2 && idx == state.internal.sniperPerchIndex && !state.boss.isStunned) {
                    val platHp = state.internal.sniperPlatformHp
                    if (platHp <= 1) {
                        // Glowing orange-gold fracture cracks across the damaged platform!
                        scratchStrokePaint.color = 0xFFFFAB40.toInt()
                        scratchStrokePaint.strokeWidth = 4.5f
                        canvas.drawLine(platform.x - 42f, top + 2f, platform.x - 10f, bottom + 5f, scratchStrokePaint)
                        canvas.drawLine(platform.x + 14f, top + 2f, platform.x + 44f, bottom + 5f, scratchStrokePaint)
                    }
                    // 2 Integrity Diamonds showing remaining reflected hits needed to shatter the platform!
                    for (d in 0..1) {
                        val dx = platform.x + (if (d == 0) -24f else 24f)
                        val dy = bottom + 46f
                        val intact = d < platHp
                        tempPath.reset()
                        tempPath.moveTo(dx, dy - 13f)
                        tempPath.lineTo(dx + 11f, dy)
                        tempPath.lineTo(dx, dy + 13f)
                        tempPath.lineTo(dx - 11f, dy)
                        tempPath.close()
                        scratchFillPaint.color = if (intact) 0xFFFFD54F.toInt() else Color.argb(90, 55, 71, 79)
                        canvas.drawPath(tempPath, scratchFillPaint)
                        scratchStrokePaint.color = if (intact) Color.WHITE else 0xFFFF5252.toInt()
                        scratchStrokePaint.strokeWidth = 3f
                        canvas.drawPath(tempPath, scratchStrokePaint)
                    }
                }
                return@forEachIndexed
            }

            if (state.level.arenaTheme == ArenaTheme.VOLCANIC_FORGE) {
                val alpha = (255 * ease).toInt().coerceIn(40, 255)
                val isCrumbling = platform.isBreakable && platform.crumbleTimer > 0f
                val jitterX = if (isCrumbling) sin(state.elapsedTime * 55f) * 4f else 0f
                // Hanging iron chains above fixed forge platforms
                if (platform.vx == 0f) {
                    scratchStrokePaint.color = Color.argb((alpha * 0.55f).toInt(), 120, 144, 156)
                    scratchStrokePaint.strokeWidth = 4f
                    canvas.drawLine(left + 20f + jitterX, top, left + 20f + jitterX, 180f, scratchStrokePaint)
                    canvas.drawLine(right - 20f + jitterX, top, right - 20f + jitterX, 180f, scratchStrokePaint)
                }
                // Dark forged iron girder deck
                scratchFillPaint.color = if (isCrumbling) {
                    Color.argb(alpha, 140, 45, 22)
                } else if (platform.vx != 0f) {
                    Color.argb(alpha, 55, 65, 78)
                } else {
                    Color.argb(alpha, 46, 36, 34)
                }
                tempRect.set(left + jitterX, top, right + jitterX, bottom + 6f)
                canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
                // Glowing molten copper/gold border
                scratchStrokePaint.color = when {
                    isCrumbling -> Color.argb(alpha, 255, 61, 0)
                    platform.isBreakable -> Color.argb(alpha, 255, 171, 64)
                    platform.vx != 0f -> Color.argb(alpha, 0, 229, 255)
                    else -> Color.argb(alpha, 255, 112, 67)
                }
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
                // Rivet bolts along the iron girder
                scratchFillPaint.color = Color.argb(alpha, 255, 213, 79)
                val midY = (top + bottom + 6f) * 0.5f
                canvas.drawCircle(left + 16f + jitterX, midY, 3.5f, scratchFillPaint)
                canvas.drawCircle(platform.x + jitterX, midY, 3.5f, scratchFillPaint)
                canvas.drawCircle(right - 16f + jitterX, midY, 3.5f, scratchFillPaint)
                return@forEachIndexed
            }

            if (state.level.arenaTheme == ArenaTheme.SIGRID_STAGE) {
                val alpha = (255 * ease).toInt().coerceIn(40, 255)
                val isCrumbling = platform.isBreakable && platform.crumbleTimer > 0f
                val jitterX = if (isCrumbling) sin(state.elapsedTime * 55f) * 4f else 0f
                val phase = state.boss.phase
                when (phase) {
                    1 -> {
                        // Warm Flemish oak kitchen shelf with brass trim!
                        scratchFillPaint.color = Color.argb(alpha, 121, 85, 72)
                        tempRect.set(left, top, right, bottom + 6f)
                        canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
                        scratchStrokePaint.color = Color.argb(alpha, 255, 213, 79)
                        scratchStrokePaint.strokeWidth = 3.5f
                        canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
                    }
                    2 -> {
                        // Neon Main Stage festival speaker deck pulsing to the beat!
                        val beat = 0.5f + 0.5f * sin(state.elapsedTime * 16f)
                        scratchFillPaint.color = Color.argb(alpha, 26, 20, 48)
                        tempRect.set(left, top, right, bottom + 8f)
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
                        scratchStrokePaint.color = if (platform.vx != 0f) {
                            Color.argb(alpha, 0, 229, 255)
                        } else {
                            Color.argb((alpha * (0.7f + beat * 0.3f)).toInt(), 224, 64, 251)
                        }
                        scratchStrokePaint.strokeWidth = 4f
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchStrokePaint)
                    }
                    3 -> {
                        // Snow-topped Alpine ski ramp!
                        scratchFillPaint.color = if (isCrumbling) Color.argb(alpha, 180, 220, 240) else Color.argb(alpha, 225, 245, 254)
                        tempRect.set(left + jitterX, top, right + jitterX, bottom + 6f)
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
                        scratchStrokePaint.color = if (isCrumbling) Color.argb(alpha, 255, 171, 64) else Color.argb(alpha, 41, 182, 246)
                        scratchStrokePaint.strokeWidth = 3.5f
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchStrokePaint)
                    }
                    else -> {
                        // Golden Sunset Afterparty deck!
                        scratchFillPaint.color = Color.argb(alpha, 74, 20, 60)
                        tempRect.set(left, top, right, bottom + 6f)
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
                        scratchStrokePaint.color = Color.argb(alpha, 255, 202, 40)
                        scratchStrokePaint.strokeWidth = 3.5f
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchStrokePaint)
                    }
                }
                return@forEachIndexed
            }

            if (state.level.arenaTheme == ArenaTheme.OPERA_CHAMBER) {
                val alpha = (255 * ease).toInt().coerceIn(40, 255)
                // Dark gothic stone balcony with ornate violet-gold balustrade!
                scratchFillPaint.color = Color.argb(alpha, 34, 20, 48)
                tempRect.set(left, top, right, bottom + 8f)
                canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
                scratchStrokePaint.color = Color.argb(alpha, 224, 64, 251)
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
                // Ornate gothic arches underneath the balcony
                scratchStrokePaint.color = Color.argb((alpha * 0.7f).toInt(), 255, 213, 79)
                scratchStrokePaint.strokeWidth = 2.5f
                canvas.drawLine(left + 16f, bottom + 8f, left + 16f, bottom + 22f, scratchStrokePaint)
                canvas.drawLine(platform.x, bottom + 8f, platform.x, bottom + 22f, scratchStrokePaint)
                canvas.drawLine(right - 16f, bottom + 8f, right - 16f, bottom + 22f, scratchStrokePaint)
                return@forEachIndexed
            }

            tempRect.set(left, top, right, bottom)
            canvas.drawRoundRect(tempRect, 10f, 10f, controlBgPaint)
            val borderPaint = when (state.boss.phase) {
                2 -> controlAttackBorderPaint
                3 -> controlShieldBorderPaint
                else -> controlBorderPaint
            }
            canvas.drawRoundRect(tempRect, 10f, 10f, borderPaint)

            // Glowing underside hover thrusters
            canvas.drawCircle(left + 26f, bottom + 6f, 6f, hanoiLanternGoldPaint)
            canvas.drawCircle(right - 26f, bottom + 6f, 6f, hanoiLanternGoldPaint)
        }
    }

    private fun drawLasers(canvas: Canvas, state: GameState) {
        val warnColor = Color.argb(180, 255, 82, 82)
        val outerBeamColor = Color.argb(190, 255, 23, 68)
        val midBeamColor = Color.argb(230, 255, 213, 79)
        val maxX = if (state.level.enableGiantStatue) 2200f else state.worldWidth
        val verticalEndY = when {
            state.level.enableGiantStatue -> 2050f
            state.level.mode == BattleMode.MELEE_PLATFORMER -> state.groundY
            else -> state.worldHeight
        }

        for (laser in state.lasers) {
            if (laser.telegraphTimer > 0f) {
                val pulse = 4f + 4f * sin(state.elapsedTime * 30f)
                scratchStrokePaint.color = warnColor
                scratchStrokePaint.strokeWidth = pulse.coerceAtLeast(3f)
                if (laser.isHorizontal) {
                    canvas.drawLine(0f, laser.position, maxX, laser.position, scratchStrokePaint)
                } else {
                    canvas.drawLine(laser.position, 0f, laser.position, verticalEndY, scratchStrokePaint)
                }
            } else if (laser.isActive) {
                val halfT = laser.thickness / 2f
                if (laser.isHorizontal) {
                    scratchFillPaint.color = outerBeamColor
                    canvas.drawRect(0f, laser.position - halfT, maxX, laser.position + halfT, scratchFillPaint)
                    scratchFillPaint.color = midBeamColor
                    canvas.drawRect(0f, laser.position - halfT * 0.6f, maxX, laser.position + halfT * 0.6f, scratchFillPaint)
                    canvas.drawRect(0f, laser.position - halfT * 0.25f, maxX, laser.position + halfT * 0.25f, swissCrossWhitePaint)
                } else {
                    scratchFillPaint.color = outerBeamColor
                    canvas.drawRect(laser.position - halfT, 0f, laser.position + halfT, verticalEndY, scratchFillPaint)
                    scratchFillPaint.color = midBeamColor
                    canvas.drawRect(laser.position - halfT * 0.6f, 0f, laser.position + halfT * 0.6f, verticalEndY, scratchFillPaint)
                    canvas.drawRect(laser.position - halfT * 0.25f, 0f, laser.position + halfT * 0.25f, verticalEndY, swissCrossWhitePaint)
                }
            }
        }
    }

    private fun drawOmegaBoss(canvas: Canvas, boss: Boss, elapsedTime: Float) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val isTelegraphing = boss.action == BossAction.TELEGRAPH_SHOCKWAVE ||
            boss.action == BossAction.TELEGRAPH_CHARGE

        if (isTelegraphing) {
            canvas.drawCircle(x, y, r * (1.30f + 0.14f * sin(elapsedTime * 22f)), bossTelegraphPaint)
        }

        // Armor barrier when armor > 0
        if (boss.hasArmor) {
            scratchStrokePaint.color = Color.argb(190, 38, 198, 218)
            scratchStrokePaint.strokeWidth = 12f
            canvas.drawCircle(x, y, r * 1.35f, scratchStrokePaint)
            canvas.drawCircle(x, y, r * 1.20f, shieldAuraPaint)
        }

        // Orbiting cosmic energy nodes
        for (i in 0..3) {
            val angle = elapsedTime * (2.5f + boss.phase) + i * (kotlin.math.PI / 2.0)
            val ox = x + (kotlin.math.cos(angle) * r * 1.12f).toFloat()
            val oy = y + (sin(angle) * r * 0.65f).toFloat()
            canvas.drawCircle(ox, oy, 11f, hanoiLanternGoldPaint)
        }

        // Armored cosmic body
        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            boss.phase == 3 -> 0xFFFFB300.toInt()
            boss.phase == 2 -> 0xFFC62828.toInt()
            else -> 0xFF283593.toInt()
        }
        tempPath.reset()
        tempPath.moveTo(x, y - r * 1.10f)
        tempPath.lineTo(x + r * 0.85f, y - r * 0.35f)
        tempPath.lineTo(x + r * 0.68f, y + r * 0.92f)
        tempPath.lineTo(x - r * 0.68f, y + r * 0.92f)
        tempPath.lineTo(x - r * 0.85f, y - r * 0.35f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawPath(tempPath, controlShieldBorderPaint)

        // Radiant inner core
        bossCorePaint.color = when {
            isHit -> Color.WHITE
            boss.phase == 3 -> Color.WHITE
            boss.phase == 2 -> 0xFFFFAB00.toInt()
            else -> 0xFF00E5FF.toInt()
        }
        canvas.drawCircle(x, y, r * 0.36f, bossCorePaint)

        if (boss.isStunned) {
            for (i in 0..2) {
                val angle = elapsedTime * 6f + i * 2.1f
                val sx = x + (kotlin.math.cos(angle.toDouble()) * 46f).toFloat()
                val sy = y - r - 20f + (sin(angle.toDouble()) * 10f).toFloat()
                canvas.drawCircle(sx, sy, 9f, hanoiLanternGoldPaint)
            }
        }
    }

    private fun drawDeepSpaceBackground(canvas: Canvas, state: GameState) {
        skyGradientPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            state.worldHeight,
            intArrayOf(
                0xFF050712.toInt(),
                0xFF0D1229.toInt(),
                0xFF140E26.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, state.worldWidth, state.worldHeight, skyGradientPaint)
        skyGradientPaint.shader = null

        // Twinkling starfield
        for (i in 0 until 36) {
            val sx = ((i * 197 + 73) % 960 + 20).toFloat()
            val sy = ((i * 313 + 111) % 1520 + 40).toFloat()
            val twinkle = 0.5f + 0.5f * sin(state.elapsedTime * 3.5f + i)
            val starR = if (i % 4 == 0) 3.5f else 2.0f
            particlePaint.color = Color.WHITE
            particlePaint.alpha = (110 + twinkle * 140).toInt()
            canvas.drawCircle(sx, sy, starR, particlePaint)
        }
        particlePaint.alpha = 255
    }

    private fun drawDreadnoughtBoss(
        canvas: Canvas,
        boss: Boss,
        elapsedTime: Float,
        isInvincible: Boolean = false
    ) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f

        // Shimmering invincibility forcefield while weak points are active
        if (isInvincible) {
            scratchStrokePaint.color = Color.argb(170, 0, 229, 255)
            scratchStrokePaint.strokeWidth = 10f
            val pulseR = r * (1.26f + 0.04f * sin(elapsedTime * 8f))
            canvas.drawCircle(x, y, pulseR, scratchStrokePaint)
            canvas.drawCircle(x, y, pulseR * 0.92f, shieldAuraPaint)
        }

        // Twin rear engine thrusters
        val glow = 16f + sin(elapsedTime * 24f) * 5f
        canvas.drawCircle(x - r * 0.48f, y - r * 0.72f, glow, hanoiLanternGoldPaint)
        canvas.drawCircle(x + r * 0.48f, y - r * 0.72f, glow, hanoiLanternGoldPaint)

        // Massive Dreadnought hull
        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            boss.isEnraged -> 0xFF880E4F.toInt()
            else -> 0xFF37474F.toInt()
        }
        tempPath.reset()
        tempPath.moveTo(x, y + r * 1.02f)
        tempPath.lineTo(x + r * 0.96f, y + r * 0.25f)
        tempPath.lineTo(x + r * 0.78f, y - r * 0.76f)
        tempPath.lineTo(x - r * 0.78f, y - r * 0.76f)
        tempPath.lineTo(x - r * 0.96f, y + r * 0.25f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawPath(tempPath, bossOutlinePaint)

        // Side hangar bays & turrets
        tempRect.set(x - r * 1.12f, y - 16f, x - r * 0.72f, y + 32f)
        canvas.drawRoundRect(tempRect, 8f, 8f, controlBgPaint)
        canvas.drawRoundRect(tempRect, 8f, 8f, controlAttackBorderPaint)
        tempRect.set(x + r * 0.72f, y - 16f, x + r * 1.12f, y + 32f)
        canvas.drawRoundRect(tempRect, 8f, 8f, controlBgPaint)
        canvas.drawRoundRect(tempRect, 8f, 8f, controlAttackBorderPaint)

        // Glowing central bridge / reactor core
        bossCorePaint.color = when {
            isHit -> Color.WHITE
            isInvincible -> 0xFF00E5FF.toInt()
            boss.isEnraged -> 0xFFFFAB00.toInt()
            else -> 0xFFFF5252.toInt()
        }
        canvas.drawCircle(x, y + r * 0.08f, r * 0.30f, bossCorePaint)
        canvas.drawCircle(x, y + r * 0.08f, r * 0.14f, swissCrossWhitePaint)
    }

    private fun drawWeakPoints(canvas: Canvas, state: GameState) {
        val boss = state.boss
        var remaining = 0
        for (wp in state.weakPoints) {
            val wx = boss.x + wp.offsetX
            val wy = boss.y + wp.offsetY
            if (wp.isDestroyed) {
                // Charred destroyed socket
                canvas.drawCircle(wx, wy, wp.radius * 0.65f, chanHairPaint)
                continue
            }
            remaining += 1
            val pulse = 1f + 0.12f * sin(state.elapsedTime * 10f)
            bossCorePaint.color = if (wp.hitFlashTimer > 0f) Color.WHITE else 0xFFFF1744.toInt()
            canvas.drawCircle(wx, wy, wp.radius * pulse, bossCorePaint)
            canvas.drawCircle(wx, wy, wp.radius * 0.45f, hanoiLanternGoldPaint)
            canvas.drawCircle(wx, wy, wp.radius * pulse, controlShieldBorderPaint)

            // Mini HP bar above weak point
            val barW = 54f
            val barLeft = wx - barW / 2f
            val barTop = wy - wp.radius - 16f
            tempRect.set(barLeft, barTop, barLeft + barW, barTop + 8f)
            canvas.drawRoundRect(tempRect, 4f, 4f, barBgPaint)
            tempRect.set(barLeft, barTop, barLeft + barW * wp.hpRatio, barTop + 8f)
            canvas.drawRoundRect(tempRect, 4f, 4f, hanoiLanternGoldPaint)
        }

        // Status banner right under boss HP bar
        val statusText = if (remaining > 0) {
            "INVINCIBILE • PUNTI DEBOLI: $remaining/${state.weakPoints.size}"
        } else {
            "VULNERABILE! COLPISCI LA CORAZZATA!"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusText, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawFortressSealedBar(canvas: Canvas, state: GameState) {
        val marginX = 52f
        val topY = 92f
        val barHeight = 36f
        val barWidth = state.worldWidth - marginX * 2f
        val cornerRadius = 14f
        val total = state.turrets.size.coerceAtLeast(1)
        val remaining = state.turrets.count { !it.isDestroyed }
        val ratio = remaining.toFloat() / total.toFloat()

        canvas.drawText("TORRETTE FORTEZZA", marginX, topY - 18f, bossNamePaint)
        canvas.drawText(
            "$remaining / $total ATTIVE",
            state.worldWidth - marginX,
            topY - 18f,
            hpTextPaint
        )

        tempRect.set(marginX, topY, marginX + barWidth, topY + barHeight)
        canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barBgPaint)

        val fillW = barWidth * ratio
        if (fillW > 0f) {
            tempRect.set(marginX, topY, marginX + fillW, topY + barHeight)
            canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, hanoiLanternGoldPaint)
        }
        tempRect.set(marginX, topY, marginX + barWidth, topY + barHeight)
        canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barBorderPaint)

        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("SUPER-TORRETTA SIGILLATA • DISTRUGGI TUTTE LE TORRETTE", state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawTurrets(canvas: Canvas, state: GameState) {
        for (turret in state.turrets) {
            val tx = turret.x
            val ty = turret.y
            val r = turret.radius
            if (turret.isDestroyed) {
                canvas.drawCircle(tx, ty, r * 0.72f, chanHairPaint)
                canvas.drawCircle(tx, ty, r * 0.35f, controlBgPaint)
                continue
            }

            // Armored base plate
            bossArmorPaint.color = if (turret.hitFlashTimer > 0f) Color.WHITE else 0xFF455A64.toInt()
            canvas.drawCircle(tx, ty, r, bossArmorPaint)
            canvas.drawCircle(tx, ty, r, bossOutlinePaint)

            // Rotating gun barrel aiming at player
            canvas.save()
            canvas.translate(tx, ty)
            canvas.rotate((180.0 / kotlin.math.PI * turret.angle.toDouble()).toFloat())
            bossCorePaint.color = if (turret.hitFlashTimer > 0f) Color.WHITE else 0xFFFF5252.toInt()
            tempRect.set(0f, -9f, r * 1.25f, 9f)
            canvas.drawRoundRect(tempRect, 4f, 4f, bossCorePaint)
            canvas.drawRoundRect(tempRect, 4f, 4f, bossOutlinePaint)
            canvas.restore()

            // Glowing sensor core
            bossCorePaint.color = if (turret.hitFlashTimer > 0f) Color.WHITE else 0xFFFFAB00.toInt()
            canvas.drawCircle(tx, ty, r * 0.42f, bossCorePaint)
            canvas.drawCircle(tx, ty, r * 0.18f, swissCrossWhitePaint)

            // Mini HP bar above turret
            val barW = 58f
            val barLeft = tx - barW / 2f
            val barTop = ty - r - 15f
            tempRect.set(barLeft, barTop, barLeft + barW, barTop + 8f)
            canvas.drawRoundRect(tempRect, 4f, 4f, barBgPaint)
            tempRect.set(barLeft, barTop, barLeft + barW * turret.hpRatio, barTop + 8f)
            canvas.drawRoundRect(tempRect, 4f, 4f, hanoiLanternGoldPaint)
        }
    }

    private fun drawMegaTurretBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isSealed = state.hasActiveTurrets
        val isHit = boss.hitFlashTimer > 0f

        // Heavy fortress wall mount behind top boss turret
        bossArmorPaint.color = 0xFF263238.toInt()
        tempRect.set(x - r * 1.65f, y - r * 0.85f, x + r * 1.65f, y + r * 0.30f)
        canvas.drawRoundRect(tempRect, 18f, 18f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 18f, 18f, bossOutlinePaint)

        // Main armored circular turret housing
        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            isSealed -> 0xFF37474F.toInt()
            boss.isEnraged -> 0xFF880E4F.toInt()
            else -> 0xFF4A148C.toInt()
        }
        canvas.drawCircle(x, y, r, bossArmorPaint)
        canvas.drawCircle(x, y, r, bossOutlinePaint)

        if (isSealed) {
            // Sealed blast shutters + shimmering invincibility shield
            scratchStrokePaint.color = Color.argb(175, 0, 229, 255)
            scratchStrokePaint.strokeWidth = 10f
            val pulseR = r * (1.22f + 0.04f * sin(state.elapsedTime * 7f))
            canvas.drawCircle(x, y, pulseR, scratchStrokePaint)
            canvas.drawCircle(x, y, pulseR * 0.92f, shieldAuraPaint)

            // Armored X-lock plates
            canvas.drawLine(x - r * 0.55f, y - r * 0.55f, x + r * 0.55f, y + r * 0.55f, controlShieldBorderPaint)
            canvas.drawLine(x + r * 0.55f, y - r * 0.55f, x - r * 0.55f, y + r * 0.55f, controlShieldBorderPaint)
            bossCorePaint.color = 0xFF00E5FF.toInt()
            canvas.drawCircle(x, y, r * 0.28f, bossCorePaint)
        } else {
            // Unlocked mega-turret: twin heavy barrels tracking player + exposed core
            val aimAngle = atan2((state.player.y - y).toDouble(), (state.player.x - x).toDouble())
            canvas.save()
            canvas.translate(x, y)
            canvas.rotate((180.0 / kotlin.math.PI * aimAngle).toFloat())
            bossCorePaint.color = if (isHit) Color.WHITE else 0xFFFF1744.toInt()
            tempRect.set(12f, -34f, r * 1.32f, -12f)
            canvas.drawRoundRect(tempRect, 6f, 6f, bossCorePaint)
            canvas.drawRoundRect(tempRect, 6f, 6f, bossOutlinePaint)
            tempRect.set(12f, 12f, r * 1.32f, 34f)
            canvas.drawRoundRect(tempRect, 6f, 6f, bossCorePaint)
            canvas.drawRoundRect(tempRect, 6f, 6f, bossOutlinePaint)
            // Center plasma cannon
            tempRect.set(20f, -10f, r * 1.45f, 10f)
            canvas.drawRoundRect(tempRect, 5f, 5f, hanoiLanternGoldPaint)
            canvas.restore()

            bossCorePaint.color = when {
                isHit -> Color.WHITE
                boss.isEnraged -> 0xFFFFAB00.toInt()
                else -> 0xFFFF5252.toInt()
            }
            canvas.drawCircle(x, y, r * 0.36f, bossCorePaint)
            canvas.drawCircle(x, y, r * 0.16f, swissCrossWhitePaint)
        }
    }

    private fun drawGiantLolloBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val ingolfato = state.isLolloIngolfato
        val furious = state.level.enableFuriousLollo

        // Invincibility forcefield while NOT ingolfato
        if (!ingolfato) {
            scratchStrokePaint.color = if (furious) Color.argb(190, 255, 61, 0) else Color.argb(170, 0, 229, 255)
            scratchStrokePaint.strokeWidth = if (furious) 12f else 10f
            val pulseR = r * (1.16f + 0.04f * sin(state.elapsedTime * if (furious) 12f else 7f))
            canvas.drawCircle(x, y, pulseR, scratchStrokePaint)
            canvas.drawCircle(x, y, pulseR * 0.94f, shieldAuraPaint)
        }

        // Animated rage flames on top of bald scalp + steam from ears when Furious!
        if (furious && !ingolfato) {
            for (i in -2..2) {
                val fx = x + i * (r * 0.30f)
                val flicker = sin(state.elapsedTime * 16f + i * 1.4f) * 18f
                bossCorePaint.color = if (i % 2 == 0) 0xFFFF3D00.toInt() else 0xFFFFAB00.toInt()
                tempPath.reset()
                tempPath.moveTo(fx - 26f, y - r * 0.84f)
                tempPath.lineTo(fx, y - r * 1.38f + flicker)
                tempPath.lineTo(fx + 26f, y - r * 0.84f)
                tempPath.close()
                canvas.drawPath(tempPath, bossCorePaint)
            }
            // Steam puffs shooting from both ears
            val puff = 14f + sin(state.elapsedTime * 14f) * 6f
            canvas.drawCircle(x - r * 1.24f, y - r * 0.02f, puff, swissCrossWhitePaint)
            canvas.drawCircle(x + r * 1.24f, y - r * 0.02f, puff, swissCrossWhitePaint)
        }

        // Giant ears
        val skinColor = when {
            isHit -> Color.WHITE
            ingolfato -> 0xFFFFAB91.toInt()
            furious -> 0xFFFF8A65.toInt()
            else -> 0xFFFFCC99.toInt()
        }
        bossArmorPaint.color = skinColor
        canvas.drawCircle(x - r * 0.92f, y + r * 0.05f, r * 0.22f, bossArmorPaint)
        canvas.drawCircle(x - r * 0.92f, y + r * 0.05f, r * 0.22f, bossOutlinePaint)
        canvas.drawCircle(x + r * 0.92f, y + r * 0.05f, r * 0.22f, bossArmorPaint)
        canvas.drawCircle(x + r * 0.92f, y + r * 0.05f, r * 0.22f, bossOutlinePaint)

        // Enormous bald head oval
        tempRect.set(x - r * 0.92f, y - r * 1.04f, x + r * 0.92f, y + r * 0.98f)
        canvas.drawOval(tempRect, bossArmorPaint)
        canvas.drawOval(tempRect, bossOutlinePaint)

        // Shiny bald scalp highlight
        tempRect.set(x - r * 0.45f, y - r * 0.85f, x + r * 0.12f, y - r * 0.48f)
        canvas.drawOval(tempRect, swissCrossWhitePaint)

        // Beard stubble shadow around jaw
        bossCorePaint.color = Color.argb(70, 93, 64, 55)
        tempRect.set(x - r * 0.72f, y + r * 0.22f, x + r * 0.72f, y + r * 0.92f)
        canvas.drawArc(tempRect, 10f, 160f, true, bossCorePaint)

        if (ingolfato) {
            // Dizzy X-eyes + flushed cheeks + spinning stars!
            val eyeY = y - r * 0.12f
            val leftEyeX = x - r * 0.34f
            val rightEyeX = x + r * 0.34f
            val s = 18f
            canvas.drawLine(leftEyeX - s, eyeY - s, leftEyeX + s, eyeY + s, bossOutlinePaint)
            canvas.drawLine(leftEyeX + s, eyeY - s, leftEyeX - s, eyeY + s, bossOutlinePaint)
            canvas.drawLine(rightEyeX - s, eyeY - s, rightEyeX + s, eyeY + s, bossOutlinePaint)
            canvas.drawLine(rightEyeX + s, eyeY - s, rightEyeX - s, eyeY + s, bossOutlinePaint)

            // Puffy flushed cheeks ("ingolfato")
            bossCorePaint.color = Color.argb(140, 229, 57, 53)
            canvas.drawCircle(x - r * 0.48f, y + r * 0.22f, r * 0.22f, bossCorePaint)
            canvas.drawCircle(x + r * 0.48f, y + r * 0.22f, r * 0.22f, bossCorePaint)

            // Stuffed/dizzy mouth
            tempRect.set(x - r * 0.26f, y + r * 0.36f, x + r * 0.26f, y + r * 0.62f)
            canvas.drawOval(tempRect, chanHairPaint)

            // Orbiting golden dizzy stars above bald head
            for (i in 0 until 4) {
                val a = state.elapsedTime * 5.2f + i * 1.57f
                val sx = x + cos(a) * (r * 0.72f)
                val sy = y - r * 1.10f + sin(a) * 18f
                canvas.drawCircle(sx, sy, 10f, hanoiLanternGoldPaint)
            }
        } else {
            // Angry eyebrows & glaring eyes (blazing laser-red when Furious!)
            val eyeY = y - r * 0.12f
            if (furious) {
                bossCorePaint.color = 0xFFFF1744.toInt()
                canvas.drawCircle(x - r * 0.34f, eyeY, 22f, bossCorePaint)
                canvas.drawCircle(x + r * 0.34f, eyeY, 22f, bossCorePaint)
                canvas.drawCircle(x - r * 0.34f, eyeY, 10f, hanoiLanternGoldPaint)
                canvas.drawCircle(x + r * 0.34f, eyeY, 10f, hanoiLanternGoldPaint)
            } else {
                canvas.drawCircle(x - r * 0.34f, eyeY, 18f, swissCrossWhitePaint)
                canvas.drawCircle(x + r * 0.34f, eyeY, 18f, swissCrossWhitePaint)
                canvas.drawCircle(x - r * 0.34f, eyeY + 3f, 8f, chanHairPaint)
                canvas.drawCircle(x + r * 0.34f, eyeY + 3f, 8f, chanHairPaint)
            }

            // Furrowed angry brows
            canvas.drawLine(x - r * 0.56f, eyeY - 26f, x - r * 0.14f, eyeY - 12f, bossOutlinePaint)
            canvas.drawLine(x + r * 0.56f, eyeY - 26f, x + r * 0.14f, eyeY - 12f, bossOutlinePaint)

            // Wide yelling mouth
            bossCorePaint.color = 0xFFB71C1C.toInt()
            tempRect.set(x - r * 0.38f, y + r * 0.30f, x + r * 0.38f, y + r * 0.68f)
            canvas.drawOval(tempRect, bossCorePaint)
            canvas.drawOval(tempRect, bossOutlinePaint)
        }

        // Status banner right under boss HP bar
        val statusText = if (ingolfato) {
            val secs = (state.lolloIngolfatoTimer * 10f).toInt() / 10f
            "INGOLFATO! (${secs}s) • COLPISCI LA TESTA PELATA!"
        } else {
            val tvState = if (state.lolloTvHit) "OK" else "MANCA"
            val sofaState = if (state.lolloSofaHit) "OK" else "MANCA"
            val prefix = if (furious) "INFURIATO" else "INVINCIBILE"
            "$prefix • TV: $tvState • DIVANO: $sofaState"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusText, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawTechLeadLolloBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isHit = boss.hitFlashTimer > 0f
        val isPhase3 = boss.phase >= 3

        // Phase 3 toxic green armor aura (-50% damage taken!)
        if (isPhase3) {
            scratchStrokePaint.color = Color.argb(185, 118, 255, 3)
            scratchStrokePaint.strokeWidth = 11f
            val pulseR = r * (1.22f + 0.04f * sin(state.elapsedTime * 10f))
            canvas.drawCircle(x, y, pulseR, scratchStrokePaint)
        }

        // Crisp white corporate shirt torso below head
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFECEFF1.toInt()
        tempRect.set(x - r * 0.78f, y + r * 0.32f, x + r * 0.78f, y + r * 1.15f)
        canvas.drawRoundRect(tempRect, 22f, 22f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 22f, 22f, bossOutlinePaint)

        // Bright red Tech Lead tie (cravatta!)
        bossCorePaint.color = if (isHit) Color.WHITE else 0xFFD50000.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 14f, y + r * 0.42f)
        tempPath.lineTo(x + 14f, y + r * 0.42f)
        tempPath.lineTo(x + 22f, y + r * 0.96f)
        tempPath.lineTo(x, y + r * 1.18f)
        tempPath.lineTo(x - 22f, y + r * 0.96f)
        tempPath.close()
        canvas.drawPath(tempPath, bossCorePaint)
        canvas.drawPath(tempPath, bossOutlinePaint)
        // Tie knot
        canvas.drawCircle(x, y + r * 0.44f, 13f, bossCorePaint)
        canvas.drawCircle(x, y + r * 0.44f, 13f, bossOutlinePaint)

        // Bald head
        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            isPhase3 -> 0xFFDCE775.toInt()
            else -> 0xFFFFCC99.toInt()
        }
        canvas.drawCircle(x, y - r * 0.10f, r * 0.66f, bossArmorPaint)
        canvas.drawCircle(x, y - r * 0.10f, r * 0.66f, bossOutlinePaint)
        // Bald scalp shine
        tempRect.set(x - r * 0.30f, y - r * 0.60f, x + r * 0.08f, y - r * 0.36f)
        canvas.drawOval(tempRect, swissCrossWhitePaint)

        // Tech Lead glasses
        val eyeY = y - r * 0.14f
        tempRect.set(x - r * 0.42f, eyeY - 14f, x - r * 0.06f, eyeY + 14f)
        canvas.drawRoundRect(tempRect, 6f, 6f, swissCrossWhitePaint)
        canvas.drawRoundRect(tempRect, 6f, 6f, bossOutlinePaint)
        tempRect.set(x + r * 0.06f, eyeY - 14f, x + r * 0.42f, eyeY + 14f)
        canvas.drawRoundRect(tempRect, 6f, 6f, swissCrossWhitePaint)
        canvas.drawRoundRect(tempRect, 6f, 6f, bossOutlinePaint)
        canvas.drawLine(x - r * 0.06f, eyeY, x + r * 0.06f, eyeY, bossOutlinePaint)
        canvas.drawCircle(x - r * 0.24f, eyeY, 6f, chanHairPaint)
        canvas.drawCircle(x + r * 0.24f, eyeY, 6f, chanHairPaint)

        // Mouth
        bossCorePaint.color = 0xFFB71C1C.toInt()
        tempRect.set(x - r * 0.22f, y + r * 0.12f, x + r * 0.22f, y + r * 0.30f)
        canvas.drawOval(tempRect, bossCorePaint)

        // Phase status banner under boss HP bar
        val statusText = when (boss.phase) {
            1 -> "FASE 1 • PROGRAMMATORI KAMIKAZE"
            2 -> "FASE 2 • CODE REVIEW SPIETATA"
            else -> "FASE 3 • -50% DANNI • SCORREGGE TOSSICHE!"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusText, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawDualBossHealthBars(
        canvas: Canvas,
        leftBoss: Boss,
        rightBoss: Boss,
        worldWidth: Float,
        multiPhase: Boolean = false
    ) {
        val marginX = 44f
        val gap = 28f
        val barWidth = (worldWidth - marginX * 2f - gap) / 2f
        val topY = 92f
        val barHeight = 32f
        val cornerRadius = 12f

        fun drawOneBar(boss: Boss, leftX: Float, startCol: Int, endCol: Int) {
            val label = if (boss.hp <= 0) "${boss.name} (KO)" else boss.name
            canvas.drawText(label, leftX, topY - 14f, bossNamePaint)
            canvas.drawText(
                "${boss.hp}/${boss.maxHp}",
                leftX + barWidth,
                topY - 14f,
                hpTextPaint
            )
            tempRect.set(leftX, topY, leftX + barWidth, topY + barHeight)
            canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barBgPaint)

            val trailW = barWidth * boss.displayedHpRatio
            if (trailW > 0f) {
                tempRect.set(leftX, topY, leftX + trailW, topY + barHeight)
                canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barTrailPaint)
            }
            val fillW = barWidth * boss.hpRatio
            if (fillW > 0f) {
                barFillPaint.shader = LinearGradient(
                    leftX, topY, leftX + barWidth, topY,
                    startCol, endCol, Shader.TileMode.CLAMP
                )
                tempRect.set(leftX, topY, leftX + fillW, topY + barHeight)
                canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barFillPaint)
                barFillPaint.shader = null
            }
            tempRect.set(leftX, topY, leftX + barWidth, topY + barHeight)
            canvas.drawRoundRect(tempRect, cornerRadius, cornerRadius, barBorderPaint)
        }

        drawOneBar(leftBoss, marginX, 0xFFE53935.toInt(), 0xFFFF7043.toInt())
        drawOneBar(rightBoss, marginX + barWidth + gap, 0xFF8E24AA.toInt(), 0xFFFFAB00.toInt())

        val currentPhase = kotlin.math.max(leftBoss.phase, rightBoss.phase)
        val statusText = if (multiPhase) {
            when (currentPhase) {
                1 -> "FASE 1/3 • RIUNIONE PRELIMINARE"
                2 -> "FASE 2/3 • RISTRUTTURAZIONE"
                else -> "FASE 3/3 • CONSIGLIO DI CRISI!"
            }
        } else {
            when {
                leftBoss.hp > 0 && rightBoss.hp > 0 -> "BOARD OF DIRECTORS • SINERGIA ATTIVA"
                leftBoss.hp > 0 -> "LOLLO SUPER-CEO! HA PRESO TUTTO IL BOARD!"
                else -> "IVANONE SUPER-CEO! HA PRESO TUTTO IL BOARD!"
            }
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusText, worldWidth - marginX, 158f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawBoardOfDirectors(canvas: Canvas, state: GameState) {
        val lollo = state.boss
        val ivanone = state.secondaryBoss

        // Golden boardroom synergy tether when both directors are alive and visible
        if (lollo.hp > 0 && ivanone != null && ivanone.hp > 0 && !ivanone.isVanished) {
            scratchStrokePaint.color = Color.argb(135, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 8f + 3f * sin(state.elapsedTime * 10f)
            canvas.drawLine(lollo.x, lollo.y, ivanone.x, ivanone.y, scratchStrokePaint)
        }

        if (lollo.hp > 0 && !lollo.isVanished) {
            val nd = lollo.isNearDeath
            if (nd) {
                canvas.save()
                canvas.translate(sin(state.elapsedTime * 52f) * 6f, cos(state.elapsedTime * 44f) * 3.5f)
            }
            // Super-CEO golden aura if Ivanone is KO
            if (ivanone == null || ivanone.hp <= 0) {
                val auraR = lollo.radius * (1.28f + 0.05f * sin(state.elapsedTime * 11f))
                canvas.drawCircle(lollo.x, lollo.y, auraR, controlAttackBorderPaint)
            }
            drawLolloZurichBoss(canvas, lollo, state.elapsedTime)
            if (nd) {
                drawBossNearDeathAnimation(canvas, state, lollo, BOSS_KIND_LOLLO)
                canvas.restore()
            }
        } else if (lollo.hp <= 0) {
            drawBossDefeatAnimation(canvas, state, lollo, BOSS_KIND_LOLLO)
        }

        if (ivanone != null && ivanone.hp > 0 && !ivanone.isVanished) {
            val nd = ivanone.isNearDeath
            if (nd) {
                canvas.save()
                canvas.translate(sin(state.elapsedTime * 50f + 1.1f) * 6f, cos(state.elapsedTime * 42f) * 3.5f)
            }
            // Super-CEO golden aura if Lollo is KO
            if (lollo.hp <= 0) {
                val auraR = ivanone.radius * (1.28f + 0.05f * sin(state.elapsedTime * 11f))
                canvas.drawCircle(ivanone.x, ivanone.y, auraR, controlAttackBorderPaint)
            }
            drawIvanoneBoss(canvas, ivanone, state.elapsedTime)
            if (nd) {
                drawBossNearDeathAnimation(canvas, state, ivanone, BOSS_KIND_IVANONE)
                canvas.restore()
            }
        } else if (ivanone != null && ivanone.hp <= 0) {
            drawBossDefeatAnimation(canvas, state, ivanone, BOSS_KIND_IVANONE)
        }

        if (lollo.hp <= 0 && ivanone != null && ivanone.hp <= 0) {
            val t = min(lollo.defeatTime, ivanone.defeatTime)
            val stampScale = (1.6f - (t * 2.5f).coerceAtMost(0.6f))
            val cx = state.worldWidth * 0.5f
            val cy = 360f
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(-12f)
            canvas.scale(stampScale, stampScale)
            scratchStrokePaint.color = 0xFFE53935.toInt()
            scratchStrokePaint.strokeWidth = 9f
            tempRect.set(-220f, -44f, 220f, 44f)
            canvas.drawRoundRect(tempRect, 14f, 14f, scratchStrokePaint)
            phaseBadgePaint.textAlign = Paint.Align.CENTER
            phaseBadgePaint.color = 0xFFFF5252.toInt()
            canvas.drawText("FALLIMENTO • BOARD SCIOLTO!", 0f, 12f, phaseBadgePaint)
            phaseBadgePaint.textAlign = Paint.Align.LEFT
            phaseBadgePaint.color = 0xFFFFCA28.toInt()
            canvas.restore()
        }
    }

    private fun drawMinions(canvas: Canvas, state: GameState) {
        for (minion in state.minions) {
            val r = minion.radius
            if (state.level.enableTechLeadLollo) {
                // Kamikaze programmer minion (hoodie, glasses, red kamikaze ring)
                val x = minion.x
                val y = minion.y
                canvas.drawCircle(x, y, r * 1.15f, controlAttackBorderPaint)
                bossArmorPaint.color = if (minion.hitFlashTimer > 0f) Color.WHITE else 0xFF263238.toInt()
                canvas.drawCircle(x, y + 6f, r * 0.85f, bossArmorPaint)
                bossArmorPaint.color = if (minion.hitFlashTimer > 0f) Color.WHITE else 0xFFFFCC99.toInt()
                canvas.drawCircle(x, y - 6f, r * 0.52f, bossArmorPaint)
                // Tiny glasses + glowing code screen
                canvas.drawRect(x - 11f, y - 10f, x - 2f, y - 3f, swissCrossWhitePaint)
                canvas.drawRect(x + 2f, y - 10f, x + 11f, y - 3f, swissCrossWhitePaint)
                bossCorePaint.color = 0xFF00E676.toInt()
                canvas.drawRect(x - 10f, y + 8f, x + 10f, y + 18f, bossCorePaint)
                continue
            }

            canvas.save()
            canvas.translate(minion.x, minion.y)
            canvas.rotate((180.0 / kotlin.math.PI * minion.angle.toDouble()).toFloat() + 90f)

            bossArmorPaint.color = if (minion.hitFlashTimer > 0f) Color.WHITE else 0xFFFF7043.toInt()
            tempPath.reset()
            tempPath.moveTo(0f, -r * 1.15f)
            tempPath.lineTo(r * 0.9f, r * 0.85f)
            tempPath.lineTo(0f, r * 0.45f)
            tempPath.lineTo(-r * 0.9f, r * 0.85f)
            tempPath.close()
            canvas.drawPath(tempPath, bossArmorPaint)
            canvas.drawCircle(0f, 0f, r * 0.25f, hanoiLanternGoldPaint)
            canvas.restore()
        }
    }

    private fun drawRotatedPlayerShip(canvas: Canvas, player: Player, elapsedTime: Float) {
        if (player.isInvulnerable && ((elapsedTime * 16f).toInt() % 2 == 0)) {
            return
        }
        val r = player.radius
        canvas.save()
        canvas.translate(player.x, player.y)
        canvas.rotate((180.0 / kotlin.math.PI * player.angle.toDouble()).toFloat() + 90f)

        // Thruster flame when moving
        if (abs(player.vx) > 20f || abs(player.vy) > 20f) {
            val flameLen = r * (0.9f + 0.25f * sin(elapsedTime * 30f))
            canvas.drawCircle(0f, r * 0.85f, flameLen * 0.32f, hanoiLanternGoldPaint)
        }

        tempPath.reset()
        tempPath.moveTo(0f, -r * 1.2f)
        tempPath.lineTo(r, r * 0.9f)
        tempPath.lineTo(0f, r * 0.45f)
        tempPath.lineTo(-r, r * 0.9f)
        tempPath.close()
        canvas.drawPath(tempPath, playerPaint)
        canvas.drawCircle(0f, r * 0.05f, r * 0.28f, playerAccentPaint)
        canvas.restore()
    }

    private fun drawFreeFlightControls(canvas: Canvas, state: GameState) {
        val cx = padCenterX()
        val cy = padCenterY()
        val pr = padRadius()

        // Outer translucent virtual analog pad
        scratchFillPaint.color = Color.argb(120, 30, 37, 64)
        canvas.drawCircle(cx, cy, pr, scratchFillPaint)
        canvas.drawCircle(cx, cy, pr, controlBorderPaint)

        // Inner thumb knob showing current stick offset
        val knobX = cx + state.joystickX * (pr * 0.65f)
        val knobY = cy + state.joystickY * (pr * 0.65f)
        canvas.drawCircle(knobX, knobY, 44f, playerPaint)
        canvas.drawCircle(knobX, knobY, 44f, controlShieldBorderPaint)

        // Fire / Arcade Action button
        val actionLabel = when {
            state.level.enableBomberman -> "BOMBA"
            state.level.enableQix -> "LENTO"
            state.level.enableMrDo -> "PALLA"
            state.level.enableAmidar -> "SALTA"
            else -> "FUOCO"
        }
        drawControlButton(canvas, fireButtonRect(), actionLabel, style = ControlStyle.ATTACK)

        // Special Nova-Burst button + charge bar (Level 24)
        if (state.level.enablePlayerSpecial) {
            val rect = specialButtonRect()
            val charge = state.player.specialCharge.coerceIn(0f, 1f)
            val ready = state.player.isSpecialReady
            val pulse = 0.5f + 0.5f * sin(state.elapsedTime * 10f)
            scratchFillPaint.color = if (ready) {
                Color.argb((160 + pulse * 80).toInt(), 0, 176, 255)
            } else {
                Color.argb(130, 26, 35, 62)
            }
            canvas.drawRoundRect(rect, 24f, 24f, scratchFillPaint)
            // Charge fill bar along bottom of button
            val fillW = (rect.right - rect.left - 16f) * charge
            if (fillW > 0f) {
                scratchFillPaint.color = if (ready) 0xFFFFD54F.toInt() else 0xFF00E5FF.toInt()
                tempRect.set(rect.left + 8f, rect.bottom - 20f, rect.left + 8f + fillW, rect.bottom - 8f)
                canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)
            }
            scratchStrokePaint.color = if (ready) 0xFFFFD54F.toInt() else 0xFF4FC3F7.toInt()
            scratchStrokePaint.strokeWidth = if (ready) 6f else 3.5f
            canvas.drawRoundRect(rect, 24f, 24f, scratchStrokePaint)
            val label = if (ready) "★ NOVA! ★" else "NOVA ${(charge * 100).toInt()}%"
            canvas.drawText(label, rect.centerX(), rect.centerY() + 6f, controlLabelPaint)
        }
    }

    private fun drawParticles(canvas: Canvas, state: GameState) {
        for (particle in state.particles) {
            val alpha = ((particle.life / particle.maxLife).coerceIn(0f, 1f) * 255).toInt()
            particlePaint.color = particle.color
            particlePaint.alpha = alpha
            canvas.drawCircle(particle.x, particle.y, 7f, particlePaint)
        }
    }

    private fun drawPlayerHud(
        canvas: Canvas,
        player: Player,
        baseY: Float,
        showWeaponStatus: Boolean
    ) {
        val startX = 52f
        canvas.drawText("VITA", startX, baseY + 10f, playerHpLabelPaint)

        val pipStartX = startX + 92f
        val pipWidth = 42f
        val pipHeight = 20f
        val pipGap = 14f

        for (i in 0 until player.maxHp) {
            val left = pipStartX + i * (pipWidth + pipGap)
            tempRect.set(left, baseY - pipHeight / 2f, left + pipWidth, baseY + pipHeight / 2f)
            val paint = if (i < player.hp) heartActivePaint else heartEmptyPaint
            canvas.drawRoundRect(tempRect, 6f, 6f, paint)
        }

        if (showWeaponStatus) {
            val weaponInfo = if (player.weaponTimer > 0f) {
                "ARMA: ${player.weapon.displayName} (${player.weaponTimer.toInt() + 1}s)"
            } else {
                "ARMA: ${player.weapon.displayName}"
            }
            val boostInfo = buildString {
                if (player.hasDamageBoost) append(" • FURIA x2")
                if (player.hasSpeedBoost) append(" • VELOCITÀ")
            }
            canvas.drawText(weaponInfo + boostInfo, startX, baseY + 46f, phaseBadgePaint)
        }
    }

    private fun menuButtonRect(worldWidth: Float, worldHeight: Float): RectF {
        val centerX = worldWidth / 2f
        val centerY = worldHeight / 2f
        val width = 380f
        val height = 92f
        return RectF(
            centerX - width / 2f,
            centerY + 180f,
            centerX + width / 2f,
            centerY + 180f + height
        )
    }

    private fun drawOverlay(canvas: Canvas, state: GameState) {
        if (state.status == GameStatus.VICTORY) {
            scratchFillPaint.color = Color.argb(115, 6, 9, 20)
            canvas.drawRect(0f, 0f, state.worldWidth, state.worldHeight, scratchFillPaint)
        } else {
            canvas.drawRect(0f, 0f, state.worldWidth, state.worldHeight, overlayScrimPaint)
        }

        val centerX = state.worldWidth / 2f
        val centerY = state.worldHeight / 2f

        val readyHint = when {
            state.level.enableBomberman -> "${state.boss.name} • Pad / Frecce per muoverti + BOMBA (Spazio)"
            state.level.enableQix -> "${state.boss.name} • Conquista il 75% dell'arena! LENTO (Spazio) = x1.5 danno"
            state.level.enableMrDo -> "${state.boss.name} • Scava tunnel, lancia PALLA (Spazio) e fai cadere le Mele!"
            state.level.enableAmidar -> "${state.boss.name} • Chiudi i rettangoli + 4 angoli Power + SALTA (Spazio)"
            state.level.mode == BattleMode.FREE_FLIGHT_SHOOTER -> "${state.boss.name} • Pad 360° per volare/ruotare + FUOCO"
            state.level.hasShield -> "${state.boss.name} • Spada, scudo e doppio salto"
            state.level.mode == BattleMode.MELEE_PLATFORMER -> "${state.boss.name} • Muovi, salta (x2) e colpisci"
            else -> "${state.boss.name} • Trascina per schivare"
        }

        val (title, subtitle, prompt) = when (state.status) {
            GameStatus.READY -> Triple(
                state.level.title,
                readyHint,
                "Tocca per iniziare"
            )
            GameStatus.VICTORY -> Triple(
                "VITTORIA!",
                "Hai sconfitto ${state.level.bossName}",
                "Tocca per rigiocare"
            )
            GameStatus.DEFEAT -> Triple(
                "SCONFITTA",
                "Il boss ti ha abbattuto",
                "Tocca per riprovare"
            )
            GameStatus.PLAYING -> return
        }

        canvas.drawText(title, centerX, centerY - 60f, titlePaint)
        canvas.drawText(subtitle, centerX, centerY + 12f, subtitlePaint)
        canvas.drawText(prompt, centerX, centerY + 110f, promptPaint)

        val buttonRect = menuButtonRect(state.worldWidth, state.worldHeight)
        canvas.drawRoundRect(buttonRect, 20f, 20f, menuButtonBgPaint)
        canvas.drawRoundRect(buttonRect, 20f, 20f, menuButtonBorderPaint)
        canvas.drawText(
            "MENU LIVELLI",
            buttonRect.centerX(),
            buttonRect.centerY() + 12f,
            menuButtonTextPaint
        )
    }

    private fun resolveBossVisualKind(state: GameState): Int = when (state.level.arenaTheme) {
        ArenaTheme.IRON_ARENA -> BOSS_KIND_IRON
        ArenaTheme.HANOI -> BOSS_KIND_CHAN
        ArenaTheme.ZURICH -> BOSS_KIND_LOLLO
        ArenaTheme.STUDIO -> BOSS_KIND_IVANONE
        ArenaTheme.PARIS -> BOSS_KIND_LOUISE
        ArenaTheme.GOOGLE_ZURICH -> BOSS_KIND_MARCO
        ArenaTheme.HANOI_SPA -> BOSS_KIND_CARAMEL
        ArenaTheme.OMEGA_FINALE -> BOSS_KIND_OMEGA
        ArenaTheme.HOLLOW_SANCTUM -> if (state.level.enableStaggerBoss) BOSS_KIND_ASHEN else BOSS_KIND_HOLLOW
        ArenaTheme.CRYSTAL_TERRACE -> BOSS_KIND_SELENE
        ArenaTheme.ANCIENT_TEMPLE -> BOSS_KIND_STATUE
        ArenaTheme.VOLCANIC_FORGE -> BOSS_KIND_EFESTO
        ArenaTheme.SIGRID_STAGE, ArenaTheme.SIGRID_MUSE_CONCERT -> BOSS_KIND_SIGRID
        ArenaTheme.OPERA_CHAMBER -> BOSS_KIND_NEVAN
        ArenaTheme.DEEP_SPACE -> when {
            state.level.enableEclipseBoss -> BOSS_KIND_ECLIPSE
            state.level.enablePlayerSpecial -> BOSS_KIND_LEVIATHAN
            state.level.enableTechLeadLollo -> BOSS_KIND_TECH_LEAD
            state.level.enableGiantLollo -> BOSS_KIND_GIANT_LOLLO
            state.level.enableTurretFortress -> BOSS_KIND_FORTRESS
            else -> BOSS_KIND_DREADNOUGHT
        }
        else -> BOSS_KIND_SHADOW
    }

    private fun drawCenteredBadge(canvas: Canvas, text: String, x: Float, y: Float, color: Int) {
        val prevColor = phaseBadgePaint.color
        phaseBadgePaint.textAlign = Paint.Align.CENTER
        phaseBadgePaint.color = color
        canvas.drawText(text, x, y, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
        phaseBadgePaint.color = prevColor
    }

    private fun drawXEyes(canvas: Canvas, cx: Float, cy: Float, spacing: Float, size: Float) {
        scratchStrokePaint.color = 0xFF1A1A1A.toInt()
        scratchStrokePaint.strokeWidth = 5f
        for (dir in -1..1 step 2) {
            val ex = cx + dir * spacing
            canvas.drawLine(ex - size, cy - size, ex + size, cy + size, scratchStrokePaint)
            canvas.drawLine(ex + size, cy - size, ex - size, cy + size, scratchStrokePaint)
        }
    }

    private fun drawBossNearDeathAnimation(canvas: Canvas, state: GameState, boss: Boss, kind: Int) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val t = state.elapsedTime
        val pulse = 0.5f + 0.5f * sin(t * 18f)

        when (kind) {
            BOSS_KIND_SHADOW -> {
                // Glowing cyan/red hull cracks + electric arcs
                scratchStrokePaint.color = if (pulse > 0.5f) 0xFF00E5FF.toInt() else 0xFFFF1744.toInt()
                scratchStrokePaint.strokeWidth = 4f
                for (i in 0..2) {
                    val a = i * 2.1f + 0.4f
                    val x1 = x + cos(a) * r * 0.25f
                    val y1 = y + sin(a) * r * 0.25f
                    val xm = x + cos(a + 0.25f) * r * 0.62f + sin(t * 28f + i) * 6f
                    val ym = y + sin(a + 0.25f) * r * 0.62f
                    val x2 = x + cos(a - 0.1f) * r * 0.98f
                    val y2 = y + sin(a - 0.1f) * r * 0.98f
                    canvas.drawLine(x1, y1, xm, ym, scratchStrokePaint)
                    canvas.drawLine(xm, ym, x2, y2, scratchStrokePaint)
                }
            }
            BOSS_KIND_IRON -> {
                // Hissing steam puffs from shoulders + flashing red danger beacon
                scratchFillPaint.color = Color.argb(175, 224, 234, 240)
                for (side in -1..1 step 2) {
                    val puffPhase = (t * 2.4f + if (side > 0) 0.5f else 0f) % 1f
                    canvas.drawCircle(
                        x + side * r * 0.72f + side * puffPhase * 28f,
                        y - r * 0.52f - puffPhase * 46f,
                        10f + puffPhase * 16f,
                        scratchFillPaint
                    )
                }
                scratchFillPaint.color = Color.argb((120 + pulse * 135).toInt(), 255, 23, 68)
                canvas.drawCircle(x, y - r * 0.96f, 14f + pulse * 6f, scratchFillPaint)
            }
            BOSS_KIND_CHAN -> {
                // Sweat drops + wobbling conical hat alert
                scratchFillPaint.color = 0xFF4FC3F7.toInt()
                for (i in 0..2) {
                    val drop = (t * 2.6f + i * 0.33f) % 1f
                    val sx = x + (i - 1) * r * 0.55f
                    val sy = y - r * 0.45f + drop * r * 0.85f
                    canvas.drawCircle(sx, sy, 7f, scratchFillPaint)
                }
                if (pulse > 0.45f) {
                    drawCenteredBadge(canvas, "AIAH!", x, y - r * 1.38f, 0xFFFFEB3B.toInt())
                }
            }
            BOSS_KIND_LOLLO -> {
                // Flushed bald head + flying CHF banknotes escaping his pockets
                scratchFillPaint.color = Color.argb(110, 229, 57, 53)
                canvas.drawCircle(x, y - r * 0.15f, r * 0.62f, scratchFillPaint)
                for (i in 0..2) {
                    val p = (t * 1.9f + i * 0.33f) % 1f
                    val bx = x + (i - 1) * 42f + sin(t * 7f + i) * 18f
                    val by = y - r * 0.2f - p * 90f
                    scratchFillPaint.color = 0xFF43A047.toInt()
                    tempRect.set(bx - 16f, by - 9f, bx + 16f, by + 9f)
                    canvas.drawRect(tempRect, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "I MIEI FRANCHI!", x, y - r * 1.32f, 0xFF69F0AE.toInt())
            }
            BOSS_KIND_IVANONE -> {
                // Sparking camera drone + blinking LOW BAT warning
                scratchStrokePaint.color = 0xFFFFEA00.toInt()
                scratchStrokePaint.strokeWidth = 4f
                val dx = x + sin(t * 18f) * r * 0.55f
                val dy = y - r * 0.95f + cos(t * 22f) * 10f
                canvas.drawLine(dx - 16f, dy - 10f, dx + 14f, dy + 12f, scratchStrokePaint)
                canvas.drawLine(dx + 16f, dy - 12f, dx - 12f, dy + 14f, scratchStrokePaint)
                if (pulse > 0.4f) {
                    drawCenteredBadge(canvas, "LOW BAT!", x, y - r * 1.32f, 0xFFFF1744.toInt())
                }
            }
            BOSS_KIND_LOUISE -> {
                // Falling broken hearts + shimmering pink distress aura
                scratchStrokePaint.color = Color.argb((120 + pulse * 120).toInt(), 244, 143, 177)
                scratchStrokePaint.strokeWidth = 5f
                canvas.drawCircle(x, y, r * (1.12f + pulse * 0.08f), scratchStrokePaint)
                scratchFillPaint.color = 0xFFEC407A.toInt()
                for (i in 0..2) {
                    val p = (t * 1.8f + i * 0.33f) % 1f
                    val hx = x + (i - 1) * 46f
                    val hy = y - r * 0.3f + p * 85f
                    canvas.drawCircle(hx - 6f, hy, 8f, scratchFillPaint)
                    canvas.drawCircle(hx + 6f, hy, 8f, scratchFillPaint)
                }
            }
            BOSS_KIND_MARCO -> {
                // Glitching Google dots + flashing 404/500 error badge
                val errCols = intArrayOf(0xFF4285F4.toInt(), 0xFFEA4335.toInt(), 0xFFFBBC05.toInt(), 0xFF34A853.toInt())
                for (i in 0..3) {
                    scratchFillPaint.color = errCols[i]
                    val gx = x + (i - 1.5f) * 34f + sin(t * 35f + i) * 8f
                    val gy = y - r * 1.05f + cos(t * 29f + i) * 8f
                    canvas.drawCircle(gx, gy, 8f, scratchFillPaint)
                }
                val errText = if (pulse > 0.5f) "ERR 500" else "404!"
                drawCenteredBadge(canvas, errText, x, y - r * 1.32f, 0xFFFF5252.toInt())
            }
            BOSS_KIND_CARAMEL -> {
                // Boiling spa steam puffs + floating lotus petals
                for (i in 0..3) {
                    val p = (t * 2.0f + i * 0.25f) % 1f
                    scratchFillPaint.color = Color.argb(((1f - p) * 190).toInt(), 255, 224, 178)
                    canvas.drawCircle(x + (i - 1.5f) * 34f, y - r * 0.4f - p * 75f, 10f + p * 14f, scratchFillPaint)
                }
                scratchFillPaint.color = 0xFFF48FB1.toInt()
                val px = x + sin(t * 9f) * r * 0.7f
                canvas.drawCircle(px, y - r * 0.9f, 9f, scratchFillPaint)
            }
            BOSS_KIND_OMEGA -> {
                // Destabilized cosmic arcs between orbiting nodes
                scratchStrokePaint.color = if (pulse > 0.5f) 0xFFFFD54F.toInt() else 0xFFE040FB.toInt()
                scratchStrokePaint.strokeWidth = 5f
                for (i in 0..3) {
                    val a1 = t * 9f + i * 1.57f
                    val a2 = a1 + 1.57f
                    canvas.drawLine(
                        x + cos(a1) * r * 1.15f, y + sin(a1) * r * 0.7f,
                        x + cos(a2) * r * 1.15f, y + sin(a2) * r * 0.7f,
                        scratchStrokePaint
                    )
                }
            }
            BOSS_KIND_DREADNOUGHT -> {
                // Burning engines + black smoke plume
                for (side in -1..1 step 2) {
                    val p = (t * 2.5f + if (side > 0) 0.4f else 0f) % 1f
                    scratchFillPaint.color = Color.argb(((1f - p) * 190).toInt(), 55, 71, 79)
                    canvas.drawCircle(x + side * r * 0.5f, y - r * 0.75f - p * 65f, 14f + p * 18f, scratchFillPaint)
                    scratchFillPaint.color = 0xFFFF6D00.toInt()
                    canvas.drawCircle(x + side * r * 0.5f, y - r * 0.65f, 12f + pulse * 10f, scratchFillPaint)
                }
            }
            BOSS_KIND_FORTRESS -> {
                // Critical reactor overload rings
                scratchStrokePaint.color = Color.argb((120 + pulse * 135).toInt(), 255, 23, 68)
                scratchStrokePaint.strokeWidth = 7f
                canvas.drawCircle(x, y, r * (1.1f + pulse * 0.2f), scratchStrokePaint)
                drawCenteredBadge(canvas, "SOVRACCARICO!", x, y + r + 34f, 0xFFFF5252.toInt())
            }
            BOSS_KIND_GIANT_LOLLO -> {
                // Giant steam jets from ears + comic tears
                for (side in -1..1 step 2) {
                    val p = (t * 2.8f + if (side > 0) 0.5f else 0f) % 1f
                    scratchFillPaint.color = Color.argb(((1f - p) * 210).toInt(), 255, 255, 255)
                    canvas.drawCircle(x + side * (r * 1.15f + p * 70f), y - r * 0.05f - p * 35f, 14f + p * 22f, scratchFillPaint)
                    scratchFillPaint.color = 0xFF40C4FF.toInt()
                    canvas.drawCircle(x + side * r * 0.38f, y + r * 0.05f + p * 55f, 10f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "BASTA DIVANI!", x, y - r * 1.24f, 0xFFFFAB40.toInt())
            }
            BOSS_KIND_TECH_LEAD -> {
                // Toxic smoke + flashing MERGE CONFLICT / PROD DOWN alert
                for (i in 0..2) {
                    val p = (t * 2.1f + i * 0.33f) % 1f
                    scratchFillPaint.color = Color.argb(((1f - p) * 180).toInt(), 118, 255, 3)
                    canvas.drawCircle(x + (i - 1) * 42f, y + r * 0.4f - p * 75f, 12f + p * 16f, scratchFillPaint)
                }
                val alert = if (pulse > 0.5f) "PROD DOWN!" else "MERGE CONFLICT!"
                drawCenteredBadge(canvas, alert, x, y - r * 1.22f, 0xFF76FF03.toInt())
            }
            BOSS_KIND_HOLLOW -> {
                // Cracked white mask leaking orange infection & dark void wisps
                scratchStrokePaint.color = 0xFFFF6D00.toInt()
                scratchStrokePaint.strokeWidth = 4f
                canvas.drawLine(x - 16f, y - r * 0.72f, x + 4f, y - r * 0.46f, scratchStrokePaint)
                canvas.drawLine(x + 4f, y - r * 0.46f, x + 22f, y - r * 0.62f, scratchStrokePaint)
                for (i in 0..3) {
                    val p = (t * 2.0f + i * 0.25f) % 1f
                    scratchFillPaint.color = if (i % 2 == 0) {
                        Color.argb(((1f - p) * 200).toInt(), 255, 109, 0)
                    } else {
                        Color.argb(((1f - p) * 180).toInt(), 20, 20, 32)
                    }
                    canvas.drawCircle(x + (i - 1.5f) * 28f, y - r * 0.35f - p * 85f, 10f + p * 8f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "...NON CEDERE...", x, y - r * 1.38f, 0xFFFFAB40.toInt())
            }
            BOSS_KIND_LEVIATHAN -> {
                // Unstable solar corona rings + sparking plasma fins
                scratchStrokePaint.color = if (pulse > 0.5f) 0xFFFFD54F.toInt() else 0xFFFF3D00.toInt()
                scratchStrokePaint.strokeWidth = 6f
                canvas.drawCircle(x, y, r * (1.18f + pulse * 0.14f), scratchStrokePaint)
                for (i in 0..3) {
                    val a = t * 8f + i * 1.57f
                    scratchFillPaint.color = 0xFFFF9100.toInt()
                    canvas.drawCircle(x + cos(a) * r * 1.15f, y + sin(a) * r * 0.75f, 10f, scratchFillPaint)
                }
            }
            BOSS_KIND_ASHEN -> {
                // Glowing ember cracks across heavy plate + rising ash sparks
                scratchStrokePaint.color = 0xFFFFAB00.toInt()
                scratchStrokePaint.strokeWidth = 4.5f
                canvas.drawLine(x - 28f, y - r * 0.35f, x + 6f, y + r * 0.12f, scratchStrokePaint)
                canvas.drawLine(x + 6f, y + r * 0.12f, x + 32f, y - r * 0.15f, scratchStrokePaint)
                for (i in 0..4) {
                    val p = (t * 1.8f + i * 0.2f) % 1f
                    scratchFillPaint.color = Color.argb(((1f - p) * 210).toInt(), 255, 145, 0)
                    canvas.drawCircle(x + (i - 2) * 26f, y + r * 0.1f - p * 110f, 8f * (1f - p * 0.4f), scratchFillPaint)
                }
            }
            BOSS_KIND_ECLIPSE -> {
                // Fracturing violet-gold eclipse corona rays
                scratchStrokePaint.color = if (pulse > 0.5f) 0xFFFFD54F.toInt() else 0xFFE040FB.toInt()
                scratchStrokePaint.strokeWidth = 5f
                for (i in 0..5) {
                    val a = t * 4f + i * 1.047f
                    canvas.drawLine(
                        x + cos(a) * r * 0.8f, y + sin(a) * r * 0.8f,
                        x + cos(a) * r * (1.35f + pulse * 0.2f), y + sin(a) * r * (1.35f + pulse * 0.2f),
                        scratchStrokePaint
                    )
                }
            }
            BOSS_KIND_SELENE -> {
                // Shedding shimmering crystal shards + flickering rose-cyan aura
                scratchStrokePaint.color = Color.argb((120 + pulse * 130).toInt(), 244, 143, 177)
                scratchStrokePaint.strokeWidth = 4.5f
                canvas.drawCircle(x, y, r * (1.1f + pulse * 0.12f), scratchStrokePaint)
                for (i in 0..4) {
                    val p = (t * 2.2f + i * 0.2f) % 1f
                    scratchFillPaint.color = if (i % 2 == 0) 0xFF80DEEA.toInt() else 0xFFF48FB1.toInt()
                    canvas.drawCircle(x + (i - 2) * 26f, y - r * 0.4f + p * 95f, 7f, scratchFillPaint)
                }
            }
            BOSS_KIND_STATUE -> {
                // Glowing solar fractures across ancient stone monolith + falling stone dust
                scratchStrokePaint.color = Color.argb((140 + pulse * 115).toInt(), 255, 193, 7)
                scratchStrokePaint.strokeWidth = 6f
                canvas.drawLine(x - r * 0.55f, y - r * 0.7f, x - r * 0.12f, y + r * 0.1f, scratchStrokePaint)
                canvas.drawLine(x + r * 0.5f, y - r * 0.5f, x + r * 0.1f, y + r * 0.4f, scratchStrokePaint)
                for (i in 0..5) {
                    val p = (t * 1.9f + i * 0.17f) % 1f
                    scratchFillPaint.color = 0xFF8D6E63.toInt()
                    canvas.drawCircle(x + (i - 2.5f) * 44f, y - r * 0.2f + p * 140f, 8f, scratchFillPaint)
                }
            }
        }
    }

    private fun drawBossDefeatAnimation(canvas: Canvas, state: GameState, boss: Boss, kind: Int) {
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val dt = boss.defeatTime.coerceAtLeast(0f)
        val p = (dt / 1.8f).coerceIn(0f, 1f)

        when (kind) {
            BOSS_KIND_SHADOW -> {
                // Shadow core implosion -> cyan/purple supernova shockwave + spinning armor shards
                val ringR = if (dt < 0.45f) r * (1.4f - dt * 2.4f) else r * (0.3f + (dt - 0.45f) * 2.6f)
                val alpha = ((1f - (dt / 2.2f).coerceIn(0f, 1f)) * 230).toInt()
                scratchStrokePaint.color = Color.argb(alpha, 0, 229, 255)
                scratchStrokePaint.strokeWidth = 10f
                canvas.drawCircle(x, y, ringR.coerceAtLeast(6f), scratchStrokePaint)
                scratchStrokePaint.color = Color.argb(alpha, 179, 136, 255)
                scratchStrokePaint.strokeWidth = 6f
                canvas.drawCircle(x, y, (ringR * 0.7f).coerceAtLeast(4f), scratchStrokePaint)
                for (i in 0..5) {
                    val a = i * 1.047f + dt * 2.5f
                    val dist = r * 0.4f + p * 220f
                    scratchFillPaint.color = Color.argb(alpha, 92, 107, 192)
                    canvas.drawCircle(x + cos(a) * dist, y + sin(a) * dist, 14f * (1f - p * 0.5f), scratchFillPaint)
                }
            }
            BOSS_KIND_IRON -> {
                // Heavy mechanical collapse onto the ground + bouncing gears & gray smoke
                val fallAngle = (p * 90f) * boss.facingDir
                canvas.save()
                canvas.translate(x, y + p * r * 0.45f)
                canvas.rotate(fallAngle)
                bossArmorPaint.color = 0xFF546E7A.toInt()
                tempRect.set(-r * 0.7f, -r * 0.8f, r * 0.7f, r * 0.7f)
                canvas.drawRoundRect(tempRect, 18f, 18f, bossArmorPaint)
                canvas.drawRoundRect(tempRect, 18f, 18f, bossOutlinePaint)
                drawXEyes(canvas, 0f, -r * 0.35f, 22f, 10f)
                canvas.restore()
                for (i in 0..4) {
                    val gx = x + (i - 2) * (35f + p * 45f)
                    val gy = y + r * 0.6f - abs(sin(dt * 6f + i)) * 45f * (1f - p * 0.6f)
                    scratchFillPaint.color = 0xFFB0BEC5.toInt()
                    canvas.drawCircle(gx, gy, 11f, scratchFillPaint)
                }
            }
            BOSS_KIND_CHAN -> {
                // Conical hat spins into the sky like a frisbee; Chan faints with X-eyes & orbiting stars
                canvas.save()
                canvas.translate(x, y + p * 35f)
                canvas.rotate(p * 78f)
                bossArmorPaint.color = 0xFFFFCC99.toInt()
                canvas.drawCircle(0f, 0f, r * 0.52f, bossArmorPaint)
                canvas.drawCircle(0f, 0f, r * 0.52f, bossOutlinePaint)
                drawXEyes(canvas, 0f, -6f, 18f, 8f)
                canvas.restore()
                // Spinning conical hat flying upward
                canvas.save()
                canvas.translate(x + p * 90f, y - r * 0.8f - p * 220f)
                canvas.rotate(dt * 420f)
                tempPath.reset()
                tempPath.moveTo(0f, -34f)
                tempPath.lineTo(54f, 18f)
                tempPath.lineTo(-54f, 18f)
                tempPath.close()
                canvas.drawPath(tempPath, chanHatPaint)
                canvas.drawPath(tempPath, chanHatOutlinePaint)
                canvas.restore()
                for (i in 0..3) {
                    val a = dt * 5f + i * 1.57f
                    canvas.drawCircle(x + cos(a) * 58f, y - r * 0.55f + sin(a) * 16f, 8f, hanoiLanternGoldPaint)
                }
            }
            BOSS_KIND_LOLLO -> {
                // Rain of Swiss Francs + Lollo flattened with X-eyes & waving white flag
                canvas.save()
                canvas.translate(x, y + p * 42f)
                canvas.rotate(p * 86f)
                bossArmorPaint.color = 0xFFFFCC99.toInt()
                canvas.drawCircle(0f, 0f, r * 0.56f, bossArmorPaint)
                canvas.drawCircle(0f, 0f, r * 0.56f, bossOutlinePaint)
                drawXEyes(canvas, 0f, -6f, 18f, 8f)
                canvas.restore()
                // White surrender flag waving
                val flagBaseX = x + 36f
                val flagBaseY = y + p * 20f
                scratchStrokePaint.color = 0xFFCFD8DC.toInt()
                scratchStrokePaint.strokeWidth = 5f
                canvas.drawLine(flagBaseX, flagBaseY, flagBaseX, flagBaseY - 78f, scratchStrokePaint)
                val wave = sin(dt * 12f) * 8f
                tempRect.set(flagBaseX, flagBaseY - 78f + wave * 0.3f, flagBaseX + 46f, flagBaseY - 46f + wave)
                canvas.drawRect(tempRect, swissCrossWhitePaint)
                // Banknotes raining down
                for (i in 0..5) {
                    val bx = x + (i - 2.5f) * 44f + sin(dt * 5f + i) * 20f
                    val by = y - 100f + ((dt * 95f + i * 42f) % 210f)
                    scratchFillPaint.color = 0xFF43A047.toInt()
                    tempRect.set(bx - 16f, by - 9f, bx + 16f, by + 9f)
                    canvas.drawRect(tempRect, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "CHF KO!", x, y - r * 1.1f, 0xFF69F0AE.toInt())
            }
            BOSS_KIND_IVANONE -> {
                // Camera drone spirals down smoking + white camera flash + "TAGLIA! STOP!"
                if (dt < 0.35f) {
                    val fa = ((1f - dt / 0.35f) * 200).toInt()
                    scratchFillPaint.color = Color.argb(fa, 255, 255, 255)
                    canvas.drawCircle(x, y, r * (1.2f + dt * 3f), scratchFillPaint)
                }
                canvas.save()
                canvas.translate(x, y + p * 34f)
                canvas.rotate(-p * 75f)
                bossArmorPaint.color = 0xFFFFCC99.toInt()
                canvas.drawCircle(0f, 0f, r * 0.54f, bossArmorPaint)
                canvas.drawCircle(0f, 0f, r * 0.54f, bossOutlinePaint)
                drawXEyes(canvas, 0f, -6f, 18f, 8f)
                canvas.restore()
                // Crashing drone
                val droneX = x + sin(dt * 10f) * 70f + p * 110f
                val droneY = y - r + p * 180f
                canvas.drawCircle(droneX, droneY, 18f, droneBodyPaint)
                scratchFillPaint.color = Color.argb(170, 120, 144, 156)
                canvas.drawCircle(droneX - 18f, droneY - 16f, 14f, scratchFillPaint)
                drawCenteredBadge(canvas, "TAGLIA! STOP!", x, y - r * 1.15f, 0xFFFFD54F.toInt())
            }
            BOSS_KIND_LOUISE -> {
                // Dramatic faint + cascade of pink petals & broken hearts
                canvas.save()
                canvas.translate(x, y + p * 36f)
                canvas.rotate(p * 80f)
                bossArmorPaint.color = 0xFFFFDBCC.toInt()
                canvas.drawCircle(0f, 0f, r * 0.52f, bossArmorPaint)
                canvas.drawCircle(0f, 0f, r * 0.52f, bossOutlinePaint)
                drawXEyes(canvas, 0f, -5f, 16f, 7f)
                canvas.restore()
                for (i in 0..6) {
                    val px = x + (i - 3) * 38f + sin(dt * 4f + i) * 24f
                    val py = y - 110f + ((dt * 85f + i * 35f) % 220f)
                    scratchFillPaint.color = if (i % 2 == 0) 0xFFF48FB1.toInt() else 0xFFEC407A.toInt()
                    canvas.drawCircle(px, py, 10f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "MON DIEU...", x, y - r * 1.15f, 0xFFF48FB1.toInt())
            }
            BOSS_KIND_MARCO -> {
                // Blue Screen of Death "404 NOT FOUND" + 4 Google balls bouncing on the floor
                val bsodW = r * 1.7f
                val bsodH = r * 1.15f
                scratchFillPaint.color = 0xFF1565C0.toInt()
                tempRect.set(x - bsodW / 2f, y - bsodH / 2f, x + bsodW / 2f, y + bsodH / 2f)
                canvas.drawRoundRect(tempRect, 14f, 14f, scratchFillPaint)
                canvas.drawRoundRect(tempRect, 14f, 14f, bossOutlinePaint)
                drawCenteredBadge(canvas, ":( 404", x, y - 8f, 0xFFFFFFFF.toInt())
                drawCenteredBadge(canvas, "NOT FOUND", x, y + 26f, 0xFF90CAF9.toInt())
                val cols = intArrayOf(0xFF4285F4.toInt(), 0xFFEA4335.toInt(), 0xFFFBBC05.toInt(), 0xFF34A853.toInt())
                for (i in 0..3) {
                    scratchFillPaint.color = cols[i]
                    val bx = x + (i - 1.5f) * (46f + p * 35f)
                    val by = y + r * 0.85f - abs(sin(dt * 7f + i * 0.9f)) * 55f * (1f - p * 0.5f)
                    canvas.drawCircle(bx, by, 14f, scratchFillPaint)
                }
            }
            BOSS_KIND_CARAMEL -> {
                // Zen spa cloud dissolution with floating bubbles & lotus petals
                val cloudAlpha = ((1f - (dt / 2.4f).coerceIn(0f, 0.7f)) * 210).toInt()
                for (i in 0..5) {
                    val a = i * 1.047f + dt * 1.2f
                    val dist = 24f + p * 95f
                    scratchFillPaint.color = Color.argb(cloudAlpha, 255, 224, 178)
                    canvas.drawCircle(x + cos(a) * dist, y + sin(a) * dist * 0.7f - p * 35f, 24f, scratchFillPaint)
                    scratchFillPaint.color = Color.argb(cloudAlpha, 244, 143, 177)
                    canvas.drawCircle(x + cos(a + 0.5f) * (dist + 22f), y - 20f - p * 75f, 10f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "RELAX...", x, y - r * 0.9f, 0xFFFFE082.toInt())
            }
            BOSS_KIND_OMEGA -> {
                // Cosmic singularity: black hole pulls nodes in, then golden-violet geometric supernova
                if (dt < 0.7f) {
                    val pull = 1f - (dt / 0.7f)
                    scratchFillPaint.color = 0xFF1A0033.toInt()
                    canvas.drawCircle(x, y, r * (0.25f + (1f - pull) * 0.6f), scratchFillPaint)
                    scratchStrokePaint.color = 0xFFFFD54F.toInt()
                    scratchStrokePaint.strokeWidth = 7f
                    canvas.drawCircle(x, y, r * (0.28f + (1f - pull) * 0.65f), scratchStrokePaint)
                    for (i in 0..3) {
                        val a = dt * 14f + i * 1.57f
                        canvas.drawCircle(x + cos(a) * r * 1.2f * pull, y + sin(a) * r * 1.2f * pull, 12f, hanoiLanternGoldPaint)
                    }
                } else {
                    val exp = (dt - 0.7f)
                    val alpha = ((1f - (exp / 1.8f).coerceIn(0f, 1f)) * 240).toInt()
                    scratchStrokePaint.color = Color.argb(alpha, 255, 213, 79)
                    scratchStrokePaint.strokeWidth = 10f
                    canvas.drawCircle(x, y, 40f + exp * 260f, scratchStrokePaint)
                    scratchStrokePaint.color = Color.argb(alpha, 224, 64, 251)
                    scratchStrokePaint.strokeWidth = 6f
                    canvas.drawCircle(x, y, 20f + exp * 180f, scratchStrokePaint)
                }
            }
            BOSS_KIND_DREADNOUGHT -> {
                // Hull splits in two halves drifting apart + chain explosions
                val drift = p * 95f
                val alpha = ((1f - (dt / 2.6f).coerceIn(0f, 0.75f)) * 255).toInt()
                for (side in -1..1 step 2) {
                    canvas.save()
                    canvas.translate(x + side * drift, y + p * 30f)
                    canvas.rotate(side * p * 38f)
                    scratchFillPaint.color = Color.argb(alpha, 55, 71, 79)
                    tempRect.set(-r * 0.45f, -r * 0.6f, r * 0.45f, r * 0.6f)
                    canvas.drawRoundRect(tempRect, 12f, 12f, scratchFillPaint)
                    canvas.restore()
                }
                for (i in 0..3) {
                    val burst = ((dt * 2.2f - i * 0.25f) % 1f).coerceIn(0f, 1f)
                    val bx = x + (i - 1.5f) * 52f
                    val by = y + sin(i * 2.1f) * 36f
                    scratchFillPaint.color = Color.argb(((1f - burst) * 230).toInt(), 255, 109, 0)
                    canvas.drawCircle(bx, by, 14f + burst * 48f, scratchFillPaint)
                }
            }
            BOSS_KIND_FORTRESS -> {
                // Reactor detonation shockwaves + flying metal debris
                val alpha = ((1f - (dt / 2.0f).coerceIn(0f, 1f)) * 235).toInt()
                scratchFillPaint.color = 0xFF263238.toInt()
                canvas.drawCircle(x, y, r * 0.85f, scratchFillPaint)
                scratchStrokePaint.color = Color.argb(alpha, 255, 82, 82)
                scratchStrokePaint.strokeWidth = 11f
                canvas.drawCircle(x, y, r * (0.6f + p * 2.1f), scratchStrokePaint)
                scratchFillPaint.color = Color.argb(alpha, 255, 213, 79)
                canvas.drawCircle(x, y, r * (0.4f + (1f - p) * 0.5f), scratchFillPaint)
                for (i in 0..5) {
                    val a = i * 1.047f + 0.3f
                    scratchFillPaint.color = 0xFF78909C.toInt()
                    canvas.drawCircle(x + cos(a) * (r + p * 170f), y + sin(a) * (r + p * 170f), 12f, scratchFillPaint)
                }
            }
            BOSS_KIND_GIANT_LOLLO -> {
                // Giant bald head deflates like a balloon spinning away with mini stars & puffs!
                val shrink = (1f - p * 0.75f).coerceAtLeast(0.22f)
                val bx = x + sin(dt * 12f) * 90f * p
                val by = y - p * 110f
                canvas.save()
                canvas.translate(bx, by)
                canvas.rotate(dt * 360f)
                canvas.scale(shrink, shrink)
                bossArmorPaint.color = 0xFFFFAB91.toInt()
                canvas.drawCircle(0f, 0f, r * 0.9f, bossArmorPaint)
                canvas.drawCircle(0f, 0f, r * 0.9f, bossOutlinePaint)
                drawXEyes(canvas, 0f, -r * 0.12f, r * 0.32f, 18f)
                canvas.restore()
                for (i in 0..4) {
                    val a = dt * 6f + i * 1.25f
                    canvas.drawCircle(bx + cos(a) * (70f + p * 90f), by + sin(a) * (70f + p * 90f), 11f, hanoiLanternGoldPaint)
                }
                drawCenteredBadge(canvas, "PFFFFFTTT!!", x, y + r * 0.6f, 0xFFFFAB40.toInt())
            }
            BOSS_KIND_TECH_LEAD -> {
                // Glasses fly off, red tie spins like a helicopter, green comic cloud + "LGTM..."
                canvas.save()
                canvas.translate(x, y + p * 35f)
                canvas.rotate(p * 82f)
                bossArmorPaint.color = 0xFFDCE775.toInt()
                canvas.drawCircle(0f, 0f, r * 0.62f, bossArmorPaint)
                canvas.drawCircle(0f, 0f, r * 0.62f, bossOutlinePaint)
                drawXEyes(canvas, 0f, -6f, 20f, 9f)
                canvas.restore()
                // Spinning helicopter red tie flying upward
                canvas.save()
                canvas.translate(x + sin(dt * 5f) * 40f, y - r * 0.3f - p * 190f)
                canvas.rotate(dt * 540f)
                scratchFillPaint.color = 0xFFD50000.toInt()
                tempRect.set(-14f, -42f, 14f, 42f)
                canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)
                canvas.restore()
                // Comic green cloud puffs
                for (i in 0..3) {
                    val a = i * 1.57f + dt * 2f
                    scratchFillPaint.color = Color.argb(140, 118, 255, 3)
                    canvas.drawCircle(x + cos(a) * (45f + p * 65f), y + sin(a) * 45f, 22f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "LGTM... KO", x, y - r * 1.1f, 0xFF76FF03.toInt())
            }
            BOSS_KIND_HOLLOW -> {
                // Horned white mask splits into two halves on the ground; luminous Shade ascends with white fireflies
                for (side in -1..1 step 2) {
                    canvas.save()
                    canvas.translate(x + side * (22f + p * 48f), state.groundY - 26f)
                    canvas.rotate(side * (25f + p * 55f))
                    scratchFillPaint.color = 0xFFECEFF1.toInt()
                    tempRect.set(-22f, -28f, 22f, 28f)
                    canvas.drawOval(tempRect, scratchFillPaint)
                    canvas.drawOval(tempRect, bossOutlinePaint)
                    canvas.restore()
                }
                // Ascending Shade spirit
                val shadeY = y - 20f - p * 230f
                val shadeAlpha = ((1f - (dt / 2.6f).coerceIn(0f, 0.75f)) * 220).toInt()
                scratchFillPaint.color = Color.argb(shadeAlpha, 28, 32, 48)
                canvas.drawCircle(x + sin(dt * 4f) * 16f, shadeY, 34f, scratchFillPaint)
                scratchFillPaint.color = Color.argb(shadeAlpha, 255, 255, 255)
                canvas.drawCircle(x + sin(dt * 4f) * 16f - 11f, shadeY - 4f, 6f, scratchFillPaint)
                canvas.drawCircle(x + sin(dt * 4f) * 16f + 11f, shadeY - 4f, 6f, scratchFillPaint)
                for (i in 0..6) {
                    val fx = x + sin(dt * 2.5f + i * 1.1f) * (60f + p * 80f)
                    val fy = y - ((dt * 90f + i * 45f) % 280f)
                    scratchFillPaint.color = Color.argb(shadeAlpha, 224, 247, 250)
                    canvas.drawCircle(fx, fy, 5f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "...LIBERATO...", x, shadeY - 52f, 0xFFE0F7FA.toInt())
            }
            BOSS_KIND_LEVIATHAN -> {
                // Double golden-cyan supernova collapse + rotating star rays
                val alpha = ((1f - (dt / 2.2f).coerceIn(0f, 1f)) * 240).toInt()
                scratchStrokePaint.color = Color.argb(alpha, 255, 213, 79)
                scratchStrokePaint.strokeWidth = 12f
                canvas.drawCircle(x, y, 30f + p * 260f, scratchStrokePaint)
                scratchStrokePaint.color = Color.argb(alpha, 0, 229, 255)
                scratchStrokePaint.strokeWidth = 8f
                canvas.drawCircle(x, y, 16f + p * 185f, scratchStrokePaint)
                for (i in 0..7) {
                    val a = dt * 2.4f + i * 0.785f
                    val len = 40f + p * 220f
                    scratchStrokePaint.color = Color.argb(alpha, 255, 171, 0)
                    scratchStrokePaint.strokeWidth = 5f
                    canvas.drawLine(x, y, x + cos(a) * len, y + sin(a) * len, scratchStrokePaint)
                }
                drawCenteredBadge(canvas, "SUPERNOVA COLLASSATA!", x, y - r - 24f, 0xFFFFD54F.toInt())
            }
            BOSS_KIND_ASHEN -> {
                // Heavy armor plates collapse on the floor, helmet rolls aside, ember flame fades into ash
                scratchFillPaint.color = 0xFFCFD8DC.toInt()
                tempRect.set(x - 66f, state.groundY - 40f, x + 42f, state.groundY - 4f)
                canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
                canvas.drawRoundRect(tempRect, 10f, 10f, bossOutlinePaint)
                // Rolling helmet
                canvas.save()
                canvas.translate(x + 48f + p * 85f, state.groundY - 28f)
                canvas.rotate(p * 210f)
                scratchFillPaint.color = 0xFFECEFF1.toInt()
                canvas.drawCircle(0f, 0f, 28f, scratchFillPaint)
                canvas.drawCircle(0f, 0f, 28f, bossOutlinePaint)
                canvas.restore()
                // Fading ember wisps rising from the empty armor
                val alpha = ((1f - (dt / 2.6f).coerceIn(0f, 0.78f)) * 220).toInt()
                for (i in 0..5) {
                    val ax = x + sin(dt * 3f + i * 1.2f) * (35f + p * 50f)
                    val ay = state.groundY - 30f - ((dt * 75f + i * 40f) % 210f)
                    scratchFillPaint.color = Color.argb(alpha, 255, 171, 64)
                    canvas.drawCircle(ax, ay, 7f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "...CENERE ALLA CENERE...", x, y - r * 0.8f, 0xFFFFCC80.toInt())
            }
            BOSS_KIND_ECLIPSE -> {
                // Dark moon splits apart as golden solar crown erupts
                val alpha = ((1f - (dt / 2.4f).coerceIn(0f, 1f)) * 240).toInt()
                scratchFillPaint.color = Color.argb(alpha, 255, 213, 79)
                canvas.drawCircle(x, y, r * (0.35f + p * 0.9f), scratchFillPaint)
                scratchStrokePaint.color = Color.argb(alpha, 224, 64, 251)
                scratchStrokePaint.strokeWidth = 10f
                canvas.drawCircle(x, y, r * (0.65f + p * 1.9f), scratchStrokePaint)
                for (side in -1..1 step 2) {
                    scratchFillPaint.color = Color.argb(alpha, 18, 12, 34)
                    canvas.drawCircle(x + side * (20f + p * 110f), y + p * 25f, r * 0.45f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "...ECLISSI SPEZZATA...", x, y - r - 28f, 0xFFFFD54F.toInt())
            }
            BOSS_KIND_SELENE -> {
                // Crystal bow shatters into floating cyan-pink prisms while Selene kneels gracefully
                val alpha = ((1f - (dt / 2.5f).coerceIn(0f, 0.7f)) * 235).toInt()
                for (i in 0..7) {
                    val a = i * 0.785f + dt * 1.4f
                    val dist = 28f + p * 145f
                    scratchFillPaint.color = if (i % 2 == 0) Color.argb(alpha, 128, 222, 234) else Color.argb(alpha, 244, 143, 177)
                    val px = x + cos(a) * dist
                    val py = y + sin(a) * dist * 0.8f - p * 30f
                    tempPath.reset()
                    tempPath.moveTo(px, py - 12f)
                    tempPath.lineTo(px + 9f, py)
                    tempPath.lineTo(px, py + 12f)
                    tempPath.lineTo(px - 9f, py)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                }
                canvas.save()
                canvas.translate(x, y + p * 26f)
                bossArmorPaint.color = 0xFFFFDBCC.toInt()
                canvas.drawCircle(0f, -10f, r * 0.34f, bossArmorPaint)
                drawXEyes(canvas, 0f, -12f, 11f, 5f)
                canvas.restore()
                drawCenteredBadge(canvas, "...CRISTALLO INFRANTO...", x, y - r - 22f, 0xFFF48FB1.toInt())
            }
            BOSS_KIND_STATUE -> {
                // Colossal stone statue shatters into crumbling sandstone blocks & rising solar beam
                val alpha = ((1f - (dt / 2.5f).coerceIn(0f, 0.7f)) * 240).toInt()
                scratchFillPaint.color = Color.argb(alpha, 255, 213, 79)
                canvas.drawRect(x - 36f * (1f - p * 0.4f), y - r * 2.2f, x + 36f * (1f - p * 0.4f), y + r * 1.4f, scratchFillPaint)
                for (i in 0..9) {
                    val a = i * 0.628f + dt * 0.7f
                    val dist = 40f + p * 210f
                    val bx = x + cos(a) * dist
                    val by = y + sin(a) * dist * 0.7f + p * 120f
                    scratchFillPaint.color = Color.argb(alpha, 121, 102, 82)
                    tempRect.set(bx - 18f, by - 14f, bx + 18f, by + 14f)
                    canvas.drawRoundRect(tempRect, 4f, 4f, scratchFillPaint)
                }
                drawCenteredBadge(canvas, "...COLOSSO IN FRANTUMI...", x, y - r - 30f, 0xFFFFD54F.toInt())
            }
            BOSS_KIND_EFESTO -> {
                // Efesto's molten armor cools and shatters into glowing embers as his hammer falls!
                val alpha = ((1f - (dt / 2.5f).coerceIn(0f, 0.72f)) * 245).toInt()
                scratchFillPaint.color = Color.argb(alpha, 255, 109, 0)
                canvas.drawCircle(x, y, r * (0.6f + p * 0.9f), scratchFillPaint)
                for (i in 0..9) {
                    val a = i * 0.628f + dt * 1.1f
                    val dist = 36f + p * 185f
                    val ex = x + cos(a) * dist
                    val ey = y + sin(a) * dist - p * 45f
                    scratchFillPaint.color = if (i % 2 == 0) Color.argb(alpha, 255, 213, 79) else Color.argb(alpha, 255, 61, 0)
                    canvas.drawCircle(ex, ey, 9f * (1f - p * 0.45f), scratchFillPaint)
                }
                drawCenteredBadge(canvas, "...FORGIA SPENTA...", x, y - r - 28f, 0xFFFFAB40.toInt())
            }
            BOSS_KIND_SIGRID -> {
                // Instead of exploding, Sigrid pulls out a cozy pillow & sleeping bag and goes to sleep!
                val bedY = state.groundY - 28f
                // Cozy lavender-blue sleeping bag
                scratchFillPaint.color = 0xFF5C6BC0.toInt()
                tempRect.set(x - 76f, bedY - 24f, x + 56f, bedY + 24f)
                canvas.drawRoundRect(tempRect, 20f, 20f, scratchFillPaint)
                scratchStrokePaint.color = 0xFFC5CAE9.toInt()
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawRoundRect(tempRect, 20f, 20f, scratchStrokePaint)
                // Fluffy white pillow
                scratchFillPaint.color = 0xFFFFF8E1.toInt()
                tempRect.set(x + 36f, bedY - 26f, x + 84f, bedY + 18f)
                canvas.drawRoundRect(tempRect, 14f, 14f, scratchFillPaint)
                // Sigrid's head + flowing blonde hair resting peacefully on the pillow
                scratchFillPaint.color = 0xFFFFD54F.toInt()
                canvas.drawCircle(x + 62f, bedY - 4f, 25f, scratchFillPaint)
                scratchFillPaint.color = 0xFFFFE0BD.toInt()
                canvas.drawCircle(x + 56f, bedY - 2f, 18f, scratchFillPaint)
                // Closed peaceful sleeping eyes
                scratchStrokePaint.color = 0xFF4E342E.toInt()
                scratchStrokePaint.strokeWidth = 3f
                canvas.drawLine(x + 48f, bedY - 5f, x + 55f, bedY - 5f, scratchStrokePaint)
                canvas.drawLine(x + 59f, bedY - 5f, x + 66f, bedY - 5f, scratchStrokePaint)
                // Floating "Zzz" bubbles!
                for (i in 0..2) {
                    val rise = ((dt * 42f + i * 26f) % 85f)
                    val zx = x + 65f + i * 18f + sin(dt * 3f + i) * 6f
                    val zy = bedY - 36f - rise
                    drawCenteredBadge(canvas, if (i == 2) "Z" else "z", zx, zy, 0xFFB3E5FC.toInt())
                }
                drawCenteredBadge(canvas, "\"OK, I GO TO BED!\"", x, bedY - 125f, 0xFFFFD54F.toInt())
            }
            BOSS_KIND_NEVAN -> {
                // Nevan transforms into her legendary Devil Arm: the Electric Scythe-Guitar!
                val gy = state.groundY - 62f + sin(dt * 4f) * 8f
                val pulse = 0.7f + 0.3f * sin(dt * 12f)
                scratchFillPaint.color = Color.argb((120 * pulse).toInt(), 224, 64, 251)
                canvas.drawCircle(x, gy, 74f, scratchFillPaint)
                canvas.save()
                canvas.translate(x, gy)
                canvas.rotate(-22f)
                // Guitar neck
                scratchFillPaint.color = 0xFF212121.toInt()
                tempRect.set(-6f, -64f, 6f, 36f)
                canvas.drawRoundRect(tempRect, 3f, 3f, scratchFillPaint)
                // Bat-wing electric guitar body
                scratchFillPaint.color = 0xFF6A1B9A.toInt()
                tempPath.reset()
                tempPath.moveTo(0f, -6f)
                tempPath.lineTo(-44f, 22f)
                tempPath.lineTo(-24f, 52f)
                tempPath.lineTo(0f, 36f)
                tempPath.lineTo(24f, 52f)
                tempPath.lineTo(44f, 22f)
                tempPath.close()
                canvas.drawPath(tempPath, scratchFillPaint)
                scratchStrokePaint.color = 0xFF00E5FF.toInt()
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawPath(tempPath, scratchStrokePaint)
                canvas.restore()
                drawCenteredBadge(canvas, "DEVIL ARM OTTENUTA: NEVAN", x, gy - 92f, 0xFFE040FB.toInt())
            }
        }
    }

    private fun drawAncientTempleBackground(canvas: Canvas, state: GameState) {
        val worldW = 2200f
        val worldH = 2050f
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, worldH,
            intArrayOf(0xFF14110E.toInt(), 0xFF2B2118.toInt(), 0xFF473322.toInt(), 0xFF1A0F0A.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, worldW, worldH, skyGradientPaint)
        skyGradientPaint.shader = null

        // Ancient towering temple stone pillars across the scrolling world
        for (px in floatArrayOf(180f, 620f, 1100f, 1580f, 2020f)) {
            scratchFillPaint.color = 0xFF2E241C.toInt()
            canvas.drawRect(px - 42f, 120f, px + 42f, worldH, scratchFillPaint)
            scratchStrokePaint.color = 0xFF5D4632.toInt()
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawLine(px - 16f, 140f, px - 16f, worldH, scratchStrokePaint)
            canvas.drawLine(px + 16f, 140f, px + 16f, worldH, scratchStrokePaint)
        }

        // Glowing golden sun shafts from temple ceiling
        val beamAlpha = (28 + 12 * sin(state.elapsedTime * 1.5f)).toInt()
        scratchFillPaint.color = Color.argb(beamAlpha, 255, 213, 79)
        for (bx in floatArrayOf(400f, 1100f, 1800f)) {
            tempPath.reset()
            tempPath.moveTo(bx - 70f, 0f)
            tempPath.lineTo(bx + 70f, 0f)
            tempPath.lineTo(bx + 180f, worldH)
            tempPath.lineTo(bx - 180f, worldH)
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)
        }

        // Abyss warning mist at the bottom of the temple
        skyGradientPaint.shader = LinearGradient(
            0f, 1740f, 0f, worldH,
            Color.argb(0, 20, 10, 8), Color.argb(235, 18, 6, 6), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 1740f, worldW, worldH, skyGradientPaint)
        skyGradientPaint.shader = null
    }

    private fun drawGiantStatueBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val t = state.elapsedTime
        val isHit = boss.hitFlashTimer > 0f
        val hoverY = sin(t * 1.8f) * 8f

        // Pure visual telegraph aura (NO text)
        when (boss.action) {
            BossAction.TELEGRAPH_SHOCKWAVE -> {
                val pulse = 0.5f + 0.5f * sin(t * 28f)
                scratchStrokePaint.color = Color.argb((110 + pulse * 130).toInt(), 255, 87, 34)
                scratchStrokePaint.strokeWidth = 10f
                canvas.drawCircle(x, y - 40f, r * (1.22f + pulse * 0.12f), scratchStrokePaint)
            }
            BossAction.TELEGRAPH_CHARGE -> {
                val pulse = 0.5f + 0.5f * sin(t * 32f)
                scratchStrokePaint.color = Color.argb((120 + pulse * 130).toInt(), 255, 23, 68)
                scratchStrokePaint.strokeWidth = 12f
                canvas.drawCircle(x, y - 56f, r * (1.15f + pulse * 0.14f), scratchStrokePaint)
            }
            BossAction.TELEGRAPH_DIVE -> {
                val pulse = 0.5f + 0.5f * sin(t * 26f)
                scratchStrokePaint.color = Color.argb((120 + pulse * 120).toInt(), 255, 213, 79)
                scratchStrokePaint.strokeWidth = 10f
                canvas.drawCircle(x, y, r * (1.30f + pulse * 0.10f), scratchStrokePaint)
            }
            else -> Unit
        }

        canvas.save()
        canvas.translate(x, y + hoverY)

        val stoneMain = if (isHit) 0xFFFFF8E1.toInt() else 0xFF6D5D4E.toInt()
        val stoneDark = if (isHit) 0xFFFFECB3.toInt() else 0xFF4A3E33.toInt()
        val goldTrim = 0xFFFFD54F.toInt()

        // Monumental stone torso & pedestal
        scratchFillPaint.color = stoneDark
        tempRect.set(-r * 0.92f, -r * 0.10f, r * 0.92f, r * 1.15f)
        canvas.drawRoundRect(tempRect, 22f, 22f, scratchFillPaint)

        // Carved shoulder blocks
        scratchFillPaint.color = stoneMain
        tempRect.set(-r * 1.25f, -r * 0.35f, -r * 0.68f, r * 0.35f)
        canvas.drawRoundRect(tempRect, 16f, 16f, scratchFillPaint)
        tempRect.set(r * 0.68f, -r * 0.35f, r * 1.25f, r * 0.35f)
        canvas.drawRoundRect(tempRect, 16f, 16f, scratchFillPaint)

        // Floating stone fists on sides
        val fistBob = sin(t * 3.2f) * 18f
        scratchFillPaint.color = stoneMain
        tempRect.set(-r * 1.58f, r * 0.10f + fistBob, -r * 1.12f, r * 0.62f + fistBob)
        canvas.drawRoundRect(tempRect, 18f, 18f, scratchFillPaint)
        tempRect.set(r * 1.12f, r * 0.10f - fistBob, r * 1.58f, r * 0.62f - fistBob)
        canvas.drawRoundRect(tempRect, 18f, 18f, scratchFillPaint)
        scratchStrokePaint.color = goldTrim
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawRoundRect(tempRect, 18f, 18f, scratchStrokePaint)

        // Glowing chest solar core
        val coreColor = when (boss.phase) {
            1 -> 0xFFFFB300.toInt()
            2 -> 0xFFFF7043.toInt()
            else -> 0xFFFF1744.toInt()
        }
        scratchFillPaint.color = coreColor
        canvas.drawCircle(0f, r * 0.32f, 34f + 4f * sin(t * 6f), scratchFillPaint)
        scratchStrokePaint.color = goldTrim
        scratchStrokePaint.strokeWidth = 5f
        canvas.drawCircle(0f, r * 0.32f, 44f, scratchStrokePaint)

        // Giant carved stone head
        scratchFillPaint.color = stoneMain
        tempRect.set(-r * 0.62f, -r * 1.02f, r * 0.62f, -r * 0.04f)
        canvas.drawRoundRect(tempRect, 24f, 24f, scratchFillPaint)
        scratchStrokePaint.color = goldTrim
        scratchStrokePaint.strokeWidth = 5f
        canvas.drawRoundRect(tempRect, 24f, 24f, scratchStrokePaint)

        // Crown headdress
        scratchFillPaint.color = goldTrim
        tempPath.reset()
        tempPath.moveTo(-r * 0.55f, -r * 1.02f)
        tempPath.lineTo(-r * 0.35f, -r * 1.38f)
        tempPath.lineTo(0f, -r * 1.14f)
        tempPath.lineTo(r * 0.35f, -r * 1.38f)
        tempPath.lineTo(r * 0.55f, -r * 1.02f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)

        // Glowing statue eyes
        val eyeColor = if (boss.action != BossAction.PATROL) 0xFFFF1744.toInt() else 0xFFFFD54F.toInt()
        scratchFillPaint.color = eyeColor
        canvas.drawCircle(-r * 0.25f, -r * 0.56f, 16f, scratchFillPaint)
        canvas.drawCircle(r * 0.25f, -r * 0.56f, 16f, scratchFillPaint)
        canvas.drawCircle(-r * 0.25f, -r * 0.56f, 7f, swissCrossWhitePaint)
        canvas.drawCircle(r * 0.25f, -r * 0.56f, 7f, swissCrossWhitePaint)

        canvas.restore()
    }

    private fun drawStatueHud(canvas: Canvas, state: GameState) {
        val ammo = state.player.statueAmmo
        if (ammo > 0) {
            // Blazing Solar Ammo counter badge
            val badgeX = state.worldWidth - 260f
            val badgeY = 178f
            tempRect.set(badgeX, badgeY - 28f, state.worldWidth - 28f, badgeY + 28f)
            scratchFillPaint.color = Color.argb(205, 45, 28, 12)
            canvas.drawRoundRect(tempRect, 14f, 14f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawRoundRect(tempRect, 14f, 14f, scratchStrokePaint)
            phaseBadgePaint.color = 0xFFFFD54F.toInt()
            phaseBadgePaint.textAlign = Paint.Align.CENTER
            canvas.drawText("SOLARE: $ammo/6", (badgeX + state.worldWidth - 28f) * 0.5f, badgeY + 9f, phaseBadgePaint)
            phaseBadgePaint.textAlign = Paint.Align.LEFT
        } else {
            // Directional indicator pointing to the Solar Relic when off-screen!
            val relic = state.pickups.firstOrNull()
            if (relic != null) {
                val screenX = relic.x - state.cameraX
                val screenY = relic.y - state.cameraY
                val onScreen = screenX in 40f..(state.worldWidth - 40f) && screenY in 180f..(state.worldHeight - 260f)
                if (!onScreen) {
                    val cx = state.worldWidth * 0.5f
                    val cy = state.worldHeight * 0.48f
                    val angle = atan2((screenY - cy).toDouble(), (screenX - cx).toDouble()).toFloat()
                    val indX = (cx + cos(angle) * 390f).coerceIn(72f, state.worldWidth - 72f)
                    val indY = (cy + sin(angle) * 480f).coerceIn(240f, state.worldHeight - 310f)
                    val pulse = 0.85f + 0.15f * sin(state.elapsedTime * 10f)
                    canvas.save()
                    canvas.translate(indX, indY)
                    canvas.rotate(angle * 180f / 3.1415927f)
                    scratchFillPaint.color = 0xFFFFD54F.toInt()
                    tempPath.reset()
                    tempPath.moveTo(24f * pulse, 0f)
                    tempPath.lineTo(-14f * pulse, -15f * pulse)
                    tempPath.lineTo(-8f * pulse, 0f)
                    tempPath.lineTo(-14f * pulse, 15f * pulse)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                    canvas.restore()
                }
            }
        }
    }

    private fun drawHollowSanctumBackground(canvas: Canvas, state: GameState) {
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, state.groundY,
            0xFF070A18.toInt(), 0xFF151C38.toInt(), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        // Gothic cathedral pillars & pointed arches
        scratchFillPaint.color = 0xFF0E1328.toInt()
        for (px in floatArrayOf(110f, 340f, 660f, 890f)) {
            tempRect.set(px - 28f, 160f, px + 28f, state.groundY)
            canvas.drawRect(tempRect, scratchFillPaint)
        }
        scratchStrokePaint.color = 0xFF28355E.toInt()
        scratchStrokePaint.strokeWidth = 8f
        tempRect.set(140f, 170f, 860f, 760f)
        canvas.drawArc(tempRect, 180f, 180f, false, scratchStrokePaint)
        tempRect.set(270f, 250f, 730f, 760f)
        canvas.drawArc(tempRect, 180f, 180f, false, scratchStrokePaint)

        // Glowing pale shrine seal in background
        scratchStrokePaint.color = Color.argb(55, 224, 247, 250)
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawCircle(state.worldWidth * 0.5f, 520f, 150f, scratchStrokePaint)
        canvas.drawCircle(state.worldWidth * 0.5f, 520f, 110f, scratchStrokePaint)

        // Floating pale Hollow Knight spores / fireflies
        val t = state.elapsedTime
        for (i in 0..14) {
            val sx = ((i * 79f + sin(t * 0.7f + i) * 45f) % state.worldWidth + state.worldWidth) % state.worldWidth
            val sy = state.groundY - ((t * (24f + (i % 4) * 10f) + i * 95f) % (state.groundY - 140f))
            val a = (80 + 110 * (0.5f + 0.5f * sin(t * 3f + i))).toInt()
            scratchFillPaint.color = Color.argb(a, 225, 245, 254)
            canvas.drawCircle(sx, sy, 3.5f + (i % 3) * 1.5f, scratchFillPaint)
        }
    }

    private fun drawHollowKnightBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val dir = boss.facingDir.toFloat()
        val t = state.elapsedTime
        val isHit = boss.hitFlashTimer > 0f
        val isPhase3 = boss.phase >= 3
        val accentColor = if (isPhase3) 0xFFFF6D00.toInt() else 0xFFE0F7FA.toInt()

        // --- PURE VISUAL TELEGRAPHING (NO TEXT) ---
        when (boss.action) {
            BossAction.TELEGRAPH_CHARGE -> {
                val pulse = 0.5f + 0.5f * sin(t * 36f)
                val alpha = (145 + pulse * 110).toInt()
                scratchStrokePaint.color = Color.argb(alpha, 255, if (isPhase3) 109 else 255, if (isPhase3) 0 else 255)
                scratchStrokePaint.strokeWidth = 7f + pulse * 5f
                val endX = if (dir > 0f) state.worldWidth - 60f else 60f
                canvas.drawLine(x + dir * r * 0.55f, y, endX, y, scratchStrokePaint)
                // Directional chevron arrows along the dash lane
                for (i in 1..3) {
                    val ax = x + dir * (r * 0.9f + i * 95f)
                    if (ax > 70f && ax < state.worldWidth - 70f) {
                        canvas.drawLine(ax - dir * 18f, y - 16f, ax, y, scratchStrokePaint)
                        canvas.drawLine(ax - dir * 18f, y + 16f, ax, y, scratchStrokePaint)
                    }
                }
            }
            BossAction.TELEGRAPH_DIVE -> {
                val pulse = 0.5f + 0.5f * sin(t * 32f)
                scratchFillPaint.color = Color.argb((45 + pulse * 55).toInt(), if (isPhase3) 255 else 178, if (isPhase3) 109 else 235, if (isPhase3) 0 else 242)
                tempRect.set(x - 42f, y + r * 0.4f, x + 42f, state.groundY)
                canvas.drawRect(tempRect, scratchFillPaint)
                scratchStrokePaint.color = accentColor
                scratchStrokePaint.strokeWidth = 5f
                canvas.drawLine(x, y + r * 0.4f, x, state.groundY, scratchStrokePaint)
                // Ground impact ring
                tempRect.set(x - 62f - pulse * 14f, state.groundY - 16f, x + 62f + pulse * 14f, state.groundY + 10f)
                canvas.drawOval(tempRect, scratchStrokePaint)
            }
            BossAction.TELEGRAPH_VOLLEY -> {
                val pulse = 0.5f + 0.5f * sin(t * 28f)
                scratchStrokePaint.color = accentColor
                scratchStrokePaint.strokeWidth = 6f
                canvas.drawCircle(x, y - r * 0.25f, r * (1.12f + pulse * 0.2f), scratchStrokePaint)
                scratchStrokePaint.strokeWidth = 3f
                canvas.drawCircle(x, y - r * 0.25f, r * (0.85f + (1f - pulse) * 0.16f), scratchStrokePaint)
            }
            BossAction.TELEGRAPH_PILLARS -> {
                val pulse = 0.5f + 0.5f * sin(t * 30f)
                scratchStrokePaint.color = Color.argb((150 + pulse * 105).toInt(), 255, 109, 0)
                scratchStrokePaint.strokeWidth = 8f
                canvas.drawLine(40f, state.groundY - 6f, state.worldWidth - 40f, state.groundY - 6f, scratchStrokePaint)
                for (i in 1..4) {
                    val rx = state.worldWidth * i / 5f
                    tempRect.set(rx - 28f, state.groundY - 18f, rx + 28f, state.groundY + 6f)
                    canvas.drawOval(tempRect, scratchStrokePaint)
                }
            }
            else -> Unit
        }

        // Subtle bow during intro dialog or crouch during telegraph
        val crouchY = when {
            state.isIntroDialogActive -> 10f
            boss.action == BossAction.TELEGRAPH_CHARGE || boss.action == BossAction.TELEGRAPH_PILLARS -> 16f
            else -> sin(t * 5f) * 5f
        }
        val cy = y + crouchY

        // Visible cyan-pale armor barrier when Phase 2/3 armor is active!
        if (boss.hasArmor) {
            val armorPulse = 1.28f + 0.05f * sin(t * 10f)
            scratchStrokePaint.color = Color.argb(205, 38, 198, 218)
            scratchStrokePaint.strokeWidth = 11f
            canvas.drawCircle(x, cy, r * armorPulse, scratchStrokePaint)
            canvas.drawCircle(x, cy, r * (armorPulse - 0.12f), shieldAuraPaint)
        }

        // 1. Flowing dark-slate cape with crisp silver trim (high contrast against dark sanctum)
        val wave = sin(t * 11f) * 14f
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFF37474F.toInt()
        tempPath.reset()
        tempPath.moveTo(x - r * 0.52f, cy - r * 0.18f)
        tempPath.lineTo(x + r * 0.52f, cy - r * 0.18f)
        tempPath.lineTo(x + r * 0.86f - dir * 14f + wave * 0.4f, cy + r * 0.94f)
        tempPath.lineTo(x + r * 0.26f, cy + r * 0.74f + wave * 0.2f)
        tempPath.lineTo(x - r * 0.26f, cy + r * 0.96f - wave * 0.2f)
        tempPath.lineTo(x - r * 0.86f - dir * 14f - wave * 0.4f, cy + r * 0.88f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        scratchStrokePaint.color = 0xFFB0BEC5.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // 2. Armored legs / greaves
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFF90A4AE.toInt()
        tempRect.set(x - r * 0.30f, cy + r * 0.48f, x - r * 0.08f, cy + r * 0.96f)
        canvas.drawRoundRect(tempRect, 8f, 8f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 8f, 8f, bossOutlinePaint)
        tempRect.set(x + r * 0.08f, cy + r * 0.48f, x + r * 0.30f, cy + r * 0.96f)
        canvas.drawRoundRect(tempRect, 8f, 8f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 8f, 8f, bossOutlinePaint)

        // 3. Sculpted Pure-Vessel carapace chestplate (pale silver armor!)
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFCFD8DC.toInt()
        tempPath.reset()
        tempPath.moveTo(x - r * 0.44f, cy - r * 0.14f)
        tempPath.lineTo(x + r * 0.44f, cy - r * 0.14f)
        tempPath.lineTo(x + r * 0.32f, cy + r * 0.56f)
        tempPath.lineTo(x, cy + r * 0.68f)
        tempPath.lineTo(x - r * 0.32f, cy + r * 0.56f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawPath(tempPath, bossOutlinePaint)

        // Engraved chestplate ribs + glowing Vessel core emblem
        scratchStrokePaint.color = 0xFF546E7A.toInt()
        scratchStrokePaint.strokeWidth = 3.5f
        canvas.drawLine(x - r * 0.28f, cy + r * 0.06f, x + r * 0.28f, cy + r * 0.06f, scratchStrokePaint)
        canvas.drawLine(x - r * 0.22f, cy + r * 0.24f, x + r * 0.22f, cy + r * 0.24f, scratchStrokePaint)
        scratchFillPaint.color = if (isPhase3) 0xFFFF6D00.toInt() else 0xFF80DEEA.toInt()
        canvas.drawCircle(x, cy + r * 0.15f, 11f, scratchFillPaint)

        // 4. Curved armored shoulder pauldrons (spallacci)
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFECEFF1.toInt()
        for (side in -1..1 step 2) {
            tempPath.reset()
            tempPath.moveTo(x + side * r * 0.28f, cy - r * 0.20f)
            tempPath.lineTo(x + side * r * 0.74f, cy - r * 0.06f)
            tempPath.lineTo(x + side * r * 0.58f, cy + r * 0.26f)
            tempPath.lineTo(x + side * r * 0.30f, cy + r * 0.14f)
            tempPath.close()
            canvas.drawPath(tempPath, bossArmorPaint)
            canvas.drawPath(tempPath, bossOutlinePaint)
        }

        // Armored belt & silver buckle
        scratchFillPaint.color = 0xFF455A64.toInt()
        tempRect.set(x - r * 0.36f, cy + r * 0.42f, x + r * 0.36f, cy + r * 0.56f)
        canvas.drawRoundRect(tempRect, 5f, 5f, scratchFillPaint)
        scratchFillPaint.color = 0xFFECEFF1.toInt()
        tempRect.set(x - 10f, cy + r * 0.40f, x + 10f, cy + r * 0.58f)
        canvas.drawRoundRect(tempRect, 4f, 4f, scratchFillPaint)

        // 5. Iconic white horned Hollow Knight mask
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFF5F7FA.toInt()
        for (side in -1..1 step 2) {
            tempPath.reset()
            tempPath.moveTo(x + side * r * 0.22f, cy - r * 0.58f)
            tempPath.lineTo(x + side * r * 0.52f, cy - r * 1.24f)
            tempPath.lineTo(x + side * r * 0.14f, cy - r * 0.92f)
            tempPath.lineTo(x + side * r * 0.36f, cy - r * 0.55f)
            tempPath.close()
            canvas.drawPath(tempPath, bossArmorPaint)
            canvas.drawPath(tempPath, bossOutlinePaint)
        }
        tempRect.set(x - r * 0.46f, cy - r * 0.78f, x + r * 0.46f, cy - r * 0.08f)
        canvas.drawOval(tempRect, bossArmorPaint)
        canvas.drawOval(tempRect, bossOutlinePaint)

        // Hollow dark eyes (glowing orange Infection in Phase 3!)
        scratchFillPaint.color = if (isPhase3) 0xFFFF6D00.toInt() else 0xFF0A0D16.toInt()
        tempRect.set(x - r * 0.28f, cy - r * 0.54f, x - r * 0.08f, cy - r * 0.28f)
        canvas.drawOval(tempRect, scratchFillPaint)
        tempRect.set(x + r * 0.08f, cy - r * 0.54f, x + r * 0.28f, cy - r * 0.28f)
        canvas.drawOval(tempRect, scratchFillPaint)

        // 6. Pure Nail (aculeo) held at the ready, gleaming when telegraphing/charging
        val nailGlow = boss.action != BossAction.PATROL
        scratchStrokePaint.color = if (nailGlow) accentColor else 0xFFECEFF1.toInt()
        scratchStrokePaint.strokeWidth = if (nailGlow) 11f else 7.5f
        val nailTipX = when (boss.action) {
            BossAction.TELEGRAPH_VOLLEY -> x + dir * 24f
            BossAction.CHARGING -> x + dir * r * 1.55f
            else -> x + dir * r * 1.28f
        }
        val nailTipY = when (boss.action) {
            BossAction.TELEGRAPH_VOLLEY -> cy - r * 1.35f
            BossAction.DIVING -> cy + r * 1.25f
            else -> cy + r * 0.08f
        }
        canvas.drawLine(x + dir * 20f, cy + r * 0.14f, nailTipX, nailTipY, scratchStrokePaint)
        if (nailGlow) {
            scratchFillPaint.color = accentColor
            canvas.drawCircle(nailTipX, nailTipY, 12f, scratchFillPaint)
        }

        // Phase badge under boss bar
        val phaseLabel = when (boss.phase) {
            1 -> "FASE 1/3 • IL GUARDIANO DEL SANCTUM"
            2 -> "FASE 2/3 • LAME DEL VUOTO"
            else -> "FASE 3/3 • INFEZIONE RISVEGLIATA!"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(phaseLabel, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawIntroDialog(canvas: Canvas, state: GameState) {
        val isAshen = state.level.enableStaggerBoss
        val isEclipse = state.level.enableEclipseBoss
        val isSelene = state.level.enableGlassCannon
        val isEfesto = state.level.enableForgeMaster
        val isSigrid = state.level.enableSigrid
        val isSigridMuse = state.level.enableSigridMuse
        val isAurora = state.level.enableAuroraValkyrie
        val isNightmare = state.level.enableNightmareKing
        val isSamurai = state.level.enableSamuraiDuel
        val isEventHorizon = state.level.enableEventHorizon
        val isNevanDmc3 = state.level.enableNevanDmc3
        val isNTropy = state.level.enableNTropy
        val isNevan = state.level.enableNevan
        val total = 4.8f
        val elapsed = (total - state.introDialogTimer).coerceIn(0f, total)
        val page = when {
            elapsed < 1.6f -> 0
            elapsed < 3.2f -> 1
            else -> 2
        }
        val line1 = when {
            isNTropy -> when (page) {
                0 -> "\"Così hai osato sfidare"
                1 -> "\"Schiva le mie sfere e i miei laser:"
                else -> "\"Il tuo tempo è scaduto, Bandicoot!"
            }
            isNevanDmc3 -> when (page) {
                0 -> "\"Oh, guarda chi è venuto"
                1 -> "\"Spezza il mio mantello di pipistrelli"
                else -> "\"Mostrami il tuo stile, Sugar..."
            }
            isEventHorizon -> when (page) {
                0 -> "\"Oltre l'Orizzonte degli Eventi,"
                1 -> "\"Sfida la mia Lente Gravitazionale"
                else -> "\"Spingi i propulsori al limite:"
            }
            isSamurai -> when (page) {
                0 -> "\"Sotto questa luna piena,"
                1 -> "\"Solo acciaio, salto e riflessi:"
                else -> "\"Estrai la katana, ronin!"
            }
            isNightmare -> when (page) {
                0 -> "\"Brucia il padre, nutri il figlio..."
                1 -> "\"Osserva i miei passi, piccolo spettro:"
                else -> "\"Danziamo fino all'ultimo battito"
            }
            isAurora -> when (page) {
                0 -> "\"Sotto le volte dell'Aurora,"
                1 -> "\"Rifletti i miei globi con la spada"
                else -> "\"Che la Sinfonia Celeste"
            }
            isSigridMuse -> when (page) {
                0 -> "\"HEY!! SIAMO IN PRIMA FILA"
                1 -> "\"HYSTERIA, PLUG IN BABY"
                else -> "\"E DOPO L'ULTIMO ENCORE..."
            }
            isNevan -> when (page) {
                0 -> "\"Oh... un ospite così audace"
                1 -> "\"Finché i miei pipistrelli mi coprono"
                else -> "\"Mostrami se sai resistere"
            }
            isSigrid -> when (page) {
                0 -> "\"HEY!! PRONTO A CUCINARE,"
                1 -> "\"BALLARE AL FESTIVAL,"
                else -> "\"E SE MI STUFI TROPPO..."
            }
            isEfesto -> when (page) {
                0 -> "\"Benvenuto nella mia Forgia,"
                1 -> "\"Salta il magma, rompi le valvole"
                else -> "\"Vediamo se il tuo acciaio"
            }
            isSelene -> when (page) {
                0 -> "\"Così lontano, eppure"
                1 -> "\"I miei cristalli ti bloccano:"
                else -> "\"Raggiungimi sulle terrazze"
            }
            isEclipse -> when (page) {
                0 -> "\"Il sole si oscura..."
                1 -> "\"Sostieni il fuoco o la Nova"
                else -> "\"Solo chi spezza il velo"
            }
            isAshen -> when (page) {
                0 -> "\"La forgia si è spenta..."
                1 -> "\"Colpisci rapido o alle spalle:"
                else -> "\"Spezza il mio equilibrio"
            }
            else -> when (page) {
                0 -> "\"Nessuna voce per gridare..."
                1 -> "\"Solleva il tuo aculeo,"
                else -> "\"Mostrami se la tua volontà"
            }
        }
        val line2 = when {
            isNTropy -> when (page) {
                0 -> "il Maestro del Tempo in persona?\""
                1 -> "quando mi stanco, salta sulle pietre e colpisci!\""
                else -> "NOW YOU'RE ON MY TIME!!\""
            }
            isNevanDmc3 -> when (page) {
                0 -> "sul palco dell'Opera di Temen-ni-gru...\""
                1 -> "e salta sui lampadari quando elettrifico il palco!\""
                else -> "LET'S ROCK, BABY!!\""
            }
            isEventHorizon -> when (page) {
                0 -> "neppure la luce può fuggire.\""
                1 -> "e schiva i raggi relativistici!\""
                else -> "la Singolarità ti attende!\""
            }
            isSamurai -> when (page) {
                0 -> "nessuno scudo ti salverà.\""
                1 -> "leggi il bagliore del mio Iaijutsu!\""
                else -> "che il duello abbia inizio!\""
            }
            isNightmare -> when (page) {
                0 -> "il Cuore dell'Incubo si risveglia.\""
                1 -> "ogni colpo ha un ritmo, ogni fiamma un varco.\""
                else -> "del Re Scarlatto!\""
            }
            isAurora -> when (page) {
                0 -> "solo le anime pure sopravvivono.\""
                1 -> "e spezza i Cristalli del Prisma!\""
                else -> "abbia finalmente inizio!\""
            }
            isSigridMuse -> when (page) {
                0 -> "AL CONCERTO DEI MUSE!!\""
                1 -> "E KNIGHTS OF CYDONIA A PALLA!!\""
                else -> "OK, I GO TO BED!!\""
            }
            isNevan -> when (page) {
                0 -> "nella mia Camera dell'Opera?\""
                1 -> "non mi sfiorerai nemmeno!\""
                else -> "ai miei fulmini... Sugar!\""
            }
            isSigrid -> when (page) {
                0 -> "WAFFLE E PADELLE VOLANTI?!\""
                1 -> "E SCIARE GIÙ A TUTTA VELOCITÀ?!\""
                else -> "OK, I GO TO BED!!\""
            }
            isEfesto -> when (page) {
                0 -> "dove il ferro diventa fuoco!\""
                1 -> "e sfrutta ogni mio errore!\""
                else -> "regge il mio Martello!\""
            }
            isSelene -> when (page) {
                0 -> "osi sfidare il mio arco?\""
                1 -> "schiva i tiri e rompili!\""
                else -> "prima che io svanisca!\""
            }
            isEclipse -> when (page) {
                0 -> "nessuna stella sopravvive.\""
                1 -> "per incrinare l'Eclissi.\""
                else -> "vedrà l'alba!\""
            }
            isAshen -> when (page) {
                0 -> "ma il mio martello veglia.\""
                1 -> "non farmi riprendere fiato!\""
                else -> "o cadi sotto la cenere!\""
            }
            else -> when (page) {
                0 -> "nessuna mente da spezzare.\""
                1 -> "piccolo viandante.\""
                else -> "regge l'oscurità del Vuoto!\""
            }
        }
        val accent = when {
            isNTropy -> 0xFF00E5FF.toInt()
            isNevanDmc3 -> 0xFFE040FB.toInt()
            isEventHorizon -> 0xFFFFAB40.toInt()
            isSamurai -> 0xFFFFD54F.toInt()
            isNightmare -> 0xFFFF1744.toInt()
            isAurora -> 0xFF69F0AE.toInt()
            isSigridMuse -> 0xFF00E5FF.toInt()
            isNevan -> 0xFFE040FB.toInt()
            isSigrid -> 0xFFFFD54F.toInt()
            isEfesto -> 0xFFFF6D00.toInt()
            isSelene -> 0xFFF48FB1.toInt()
            isEclipse -> 0xFFE040FB.toInt()
            isAshen -> 0xFFFFAB40.toInt()
            else -> 0xFF80DEEA.toInt()
        }
        val speaker = when {
            isNTropy -> "DR. N. TROPY • MAESTRO DEL TEMPO"
            isNevanDmc3 -> "NEVAN • DEVIL MAY CRY 3"
            isEventHorizon -> "ASTRION • LEVIATANO COSMICO"
            isSamurai -> "KUROHANE • SHOGUN DELL'ECLISSI"
            isNightmare -> "GRIMM • RE SCARLATTO"
            isAurora -> "SERAPHINA • VALCHIRIA DELL'AURORA"
            isSigridMuse -> "SIGRID • CONCERTO DEI MUSE"
            isNevan -> "NEVAN • STREGA DEI FULMINI"
            isSigrid -> "SIGRID • FIAMMINGA INARRESTABILE"
            isEfesto -> "EFESTO, SIGNORE DELLA FORGIA"
            isSelene -> "SELENE, LA CECCHINA"
            isEclipse -> "L'ARALDO DELL'ECLISSI"
            isAshen -> "IL CUSTODE DI CENERE"
            else -> "IL CAVALIERE VUOTO"
        }

        // Subtle focus scrim so the dialog pops cleanly without hiding the arena
        scratchFillPaint.color = Color.argb(95, 4, 6, 16)
        canvas.drawRect(0f, 0f, state.worldWidth, state.worldHeight, scratchFillPaint)

        val boxLeft = 56f
        val boxRight = state.worldWidth - 56f
        val boxTop = 270f
        val boxBottom = 505f

        // Outer gothic card + subtle inner trim
        scratchFillPaint.color = when {
            isNTropy -> Color.argb(244, 6, 14, 34)
            isNevanDmc3 -> Color.argb(244, 18, 5, 26)
            isEventHorizon -> Color.argb(244, 6, 8, 22)
            isSamurai -> Color.argb(244, 16, 8, 12)
            isNightmare -> Color.argb(244, 10, 4, 12)
            else -> Color.argb(238, 12, 16, 32)
        }
        tempRect.set(boxLeft, boxTop, boxRight, boxBottom)
        canvas.drawRoundRect(tempRect, 22f, 22f, scratchFillPaint)
        scratchStrokePaint.color = when {
            isNTropy -> 0xFFFFD54F.toInt()
            isNevanDmc3 -> 0xFFE040FB.toInt()
            isEventHorizon -> 0xFFFFAB40.toInt()
            isSamurai -> 0xFFFFD54F.toInt()
            isNightmare -> 0xFFFF1744.toInt()
            isAurora -> 0xFFA7FFEB.toInt()
            isSelene -> 0xFFFCE4EC.toInt()
            isEclipse -> 0xFFF3E5F5.toInt()
            isAshen -> 0xFFFFE0B2.toInt()
            else -> 0xFFE0F7FA.toInt()
        }
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawRoundRect(tempRect, 22f, 22f, scratchStrokePaint)
        scratchStrokePaint.color = Color.argb(90, if (isNightmare || isSamurai || isEventHorizon) 255 else if (isNevanDmc3 || isEclipse) 224 else if (isSelene) 244 else if (isAshen) 255 else if (isNTropy) 0 else 128, if (isNTropy) 229 else if (isSamurai) 213 else if (isEventHorizon) 171 else if (isNightmare) 23 else if (isSelene) 143 else if (isAshen) 171 else if (isNevanDmc3 || isEclipse) 64 else 222, if (isNTropy) 255 else if (isNevanDmc3 || isEclipse) 251 else if (isSamurai) 79 else if (isEventHorizon) 64 else if (isNightmare) 68 else if (isSelene) 177 else if (isAshen) 64 else 234)
        scratchStrokePaint.strokeWidth = 2f
        tempRect.set(boxLeft + 10f, boxTop + 10f, boxRight - 10f, boxBottom - 10f)
        canvas.drawRoundRect(tempRect, 16f, 16f, scratchStrokePaint)

        // Left portrait medallion
        val px = boxLeft + 88f
        val py = (boxTop + boxBottom) * 0.5f - 6f
        scratchFillPaint.color = if (isNTropy) 0xFF0A1636.toInt() else if (isNevanDmc3) 0xFF1F082E.toInt() else if (isNightmare || isSamurai) 0xFF14050B.toInt() else if (isEventHorizon) 0xFF070818.toInt() else 0xFF1A223B.toInt()
        canvas.drawCircle(px, py, 56f, scratchFillPaint)
        scratchStrokePaint.color = accent
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawCircle(px, py, 56f, scratchStrokePaint)
        if (isNTropy) {
            // Miniature Dr. N. Tropy: turquoise-blue face, twin brass tuning-fork pistons & glowing clock eyes!
            scratchFillPaint.color = 0xFFFFB300.toInt()
            canvas.drawRect(px - 30f, py - 38f, px - 18f, py + 4f, scratchFillPaint)
            canvas.drawRect(px + 18f, py - 38f, px + 30f, py + 4f, scratchFillPaint)
            scratchFillPaint.color = 0xFF26C6DA.toInt()
            canvas.drawCircle(px, py + 4f, 22f, scratchFillPaint)
            scratchFillPaint.color = 0xFF0D1420.toInt()
            canvas.drawCircle(px, py + 22f, 10f, scratchFillPaint)
            scratchFillPaint.color = 0xFFFFD54F.toInt()
            canvas.drawCircle(px - 7f, py + 1f, 4f, scratchFillPaint)
            canvas.drawCircle(px + 7f, py + 1f, 4f, scratchFillPaint)
        } else if (isNevanDmc3) {
            // Miniature DMC3 Nevan: flowing fiery crimson hair, pale gothic face, violet lightning eyes & bat wings
            scratchFillPaint.color = 0xFFD50032.toInt()
            canvas.drawCircle(px, py - 2f, 34f, scratchFillPaint)
            scratchFillPaint.color = 0xFFF3E5F5.toInt()
            canvas.drawCircle(px, py + 4f, 20f, scratchFillPaint)
            scratchFillPaint.color = 0xFFE040FB.toInt()
            canvas.drawCircle(px - 7f, py + 2f, 4f, scratchFillPaint)
            canvas.drawCircle(px + 7f, py + 2f, 4f, scratchFillPaint)
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 2.5f
            canvas.drawLine(px - 34f, py - 20f, px - 22f, py - 6f, scratchStrokePaint)
            canvas.drawLine(px + 34f, py - 20f, px + 22f, py - 6f, scratchStrokePaint)
        } else if (isEventHorizon) {
            // Miniature Gargantua Black Hole + Golden Astrolabe Ring
            scratchStrokePaint.color = 0xFFFFAB40.toInt()
            scratchStrokePaint.strokeWidth = 4f
            tempRect.set(px - 38f, py - 14f, px + 38f, py + 14f)
            canvas.drawOval(tempRect, scratchStrokePaint)
            scratchFillPaint.color = 0xFF030208.toInt()
            canvas.drawCircle(px, py, 20f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFE040FB.toInt()
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawCircle(px, py, 22f, scratchStrokePaint)
        } else if (isSamurai) {
            // Miniature Kurohane: black Kabuto helmet, golden crescent horns, glowing amber eyes
            scratchFillPaint.color = 0xFF1A1418.toInt()
            canvas.drawCircle(px, py + 4f, 26f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 4f
            tempRect.set(px - 28f, py - 38f, px + 28f, py + 6f)
            canvas.drawArc(tempRect, 18f, 144f, false, scratchStrokePaint)
            scratchFillPaint.color = 0xFFFFAB00.toInt()
            canvas.drawCircle(px - 9f, py + 6f, 4f, scratchFillPaint)
            canvas.drawCircle(px + 9f, py + 6f, 4f, scratchFillPaint)
        } else if (isNightmare) {
            // Miniature Nightmare King Grimm: tall crimson-black cloak, bone-white horned mask, glowing crimson eyes
            scratchFillPaint.color = 0xFF8E001C.toInt()
            canvas.drawCircle(px, py + 24f, 28f, scratchFillPaint)
            scratchFillPaint.color = 0xFFF5EFE6.toInt()
            // Swept-back curved horns
            tempPath.reset()
            tempPath.moveTo(px - 14f, py - 4f)
            tempPath.lineTo(px - 30f, py - 38f)
            tempPath.lineTo(px - 8f, py - 18f)
            tempPath.lineTo(px + 8f, py - 18f)
            tempPath.lineTo(px + 30f, py - 38f)
            tempPath.lineTo(px + 14f, py - 4f)
            tempPath.lineTo(px, py + 26f)
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)
            // Slanted crimson eyes + vertical tear streaks
            scratchFillPaint.color = 0xFFFF1744.toInt()
            canvas.drawCircle(px - 8f, py + 2f, 4.5f, scratchFillPaint)
            canvas.drawCircle(px + 8f, py + 2f, 4.5f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFB71C1C.toInt()
            scratchStrokePaint.strokeWidth = 2.5f
            canvas.drawLine(px - 8f, py + 5f, px - 6f, py + 18f, scratchStrokePaint)
            canvas.drawLine(px + 8f, py + 5f, px + 6f, py + 18f, scratchStrokePaint)
        } else if (isAurora) {
            // Miniature Seraphina: golden halo, radiant emerald-cyan wings & winged valkyrie helm
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(px, py - 24f, 18f, scratchStrokePaint)
            scratchFillPaint.color = 0xFF69F0AE.toInt()
            canvas.drawCircle(px - 22f, py + 4f, 14f, scratchFillPaint)
            canvas.drawCircle(px + 22f, py + 4f, 14f, scratchFillPaint)
            scratchFillPaint.color = 0xFFE0F7FA.toInt()
            canvas.drawCircle(px, py + 2f, 22f, scratchFillPaint)
            scratchFillPaint.color = 0xFF00E5FF.toInt()
            canvas.drawCircle(px - 7f, py + 2f, 4.5f, scratchFillPaint)
            canvas.drawCircle(px + 7f, py + 2f, 4.5f, scratchFillPaint)
        } else if (isSigridMuse) {
            // Miniature Sigrid: golden blonde hair + energetic blue eyes + loud shouting smile!
            scratchFillPaint.color = 0xFFFFD54F.toInt()
            canvas.drawCircle(px, py - 4f, 34f, scratchFillPaint)
            scratchFillPaint.color = 0xFFFFDFC4.toInt()
            canvas.drawCircle(px, py + 4f, 23f, scratchFillPaint)
            scratchFillPaint.color = 0xFF1E88E5.toInt()
            canvas.drawCircle(px - 8f, py + 1f, 4.5f, scratchFillPaint)
            canvas.drawCircle(px + 8f, py + 1f, 4.5f, scratchFillPaint)
            scratchFillPaint.color = 0xFFD84315.toInt()
            canvas.drawCircle(px, py + 14f, 6.5f, scratchFillPaint)
        } else if (isSelene) {
            // Miniature Selene: flowing silver-lilac hair + crescent tiara + cute face
            scratchFillPaint.color = 0xFFD1C4E9.toInt()
            canvas.drawCircle(px, py - 2f, 34f, scratchFillPaint)
            scratchFillPaint.color = 0xFFFFE0CC.toInt()
            canvas.drawCircle(px, py + 4f, 22f, scratchFillPaint)
            scratchFillPaint.color = 0xFF80DEEA.toInt()
            canvas.drawCircle(px - 8f, py + 2f, 4f, scratchFillPaint)
            canvas.drawCircle(px + 8f, py + 2f, 4f, scratchFillPaint)
            // Crystal crescent tiara
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            tempRect.set(px - 14f, py - 34f, px + 14f, py - 12f)
            canvas.drawArc(tempRect, 10f, 160f, false, scratchStrokePaint)
        } else if (isEclipse) {
            // Miniature blazing black-gold Eclipse
            scratchFillPaint.color = 0xFFFFD54F.toInt()
            canvas.drawCircle(px, py, 32f, scratchFillPaint)
            scratchFillPaint.color = 0xFF0E091E.toInt()
            canvas.drawCircle(px, py, 25f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFE040FB.toInt()
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawCircle(px, py, 38f, scratchStrokePaint)
        } else {
            scratchFillPaint.color = if (isAshen) 0xFFE0E0E0.toInt() else 0xFFF5F7FA.toInt()
            for (side in -1..1 step 2) {
                tempPath.reset()
                tempPath.moveTo(px + side * 12f, py - 10f)
                tempPath.lineTo(px + side * 28f, py - 42f)
                tempPath.lineTo(px + side * 6f, py - 24f)
                tempPath.close()
                canvas.drawPath(tempPath, scratchFillPaint)
            }
            tempRect.set(px - 24f, py - 16f, px + 24f, py + 24f)
            canvas.drawOval(tempRect, scratchFillPaint)
            scratchFillPaint.color = if (isAshen) 0xFFFF6D00.toInt() else 0xFF0A0D16.toInt()
            canvas.drawCircle(px - 9f, py + 4f, 6f, scratchFillPaint)
            canvas.drawCircle(px + 9f, py + 4f, 6f, scratchFillPaint)
        }

        // Speaker name + 2-line clean dialogue text
        val textCenterX = (boxLeft + 160f + boxRight - 24f) * 0.5f
        drawCenteredBadge(canvas, speaker, textCenterX, boxTop + 52f, accent)
        canvas.drawText(line1, textCenterX, boxTop + 108f, subtitlePaint)
        canvas.drawText(line2, textCenterX, boxTop + 148f, subtitlePaint)

        // Page indicator dots (3 lines) + progress bar
        for (i in 0..2) {
            scratchFillPaint.color = if (i == page) 0xFFE0F7FA.toInt() else 0xFF455A64.toInt()
            canvas.drawCircle(boxLeft + 188f + i * 24f, boxBottom - 34f, if (i == page) 7f else 5f, scratchFillPaint)
        }
        val progress = (elapsed / total).coerceIn(0f, 1f)
        scratchFillPaint.color = 0xFF263238.toInt()
        tempRect.set(boxLeft + 260f, boxBottom - 40f, boxRight - 220f, boxBottom - 28f)
        canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)
        scratchFillPaint.color = 0xFF80DEEA.toInt()
        val barW = (boxRight - 220f) - (boxLeft + 260f)
        tempRect.set(boxLeft + 260f, boxBottom - 40f, boxLeft + 260f + barW * progress, boxBottom - 28f)
        canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)

        // Clear "SALTA ▸" pill button on bottom right
        scratchFillPaint.color = 0xFF263859.toInt()
        tempRect.set(boxRight - 196f, boxBottom - 56f, boxRight - 22f, boxBottom - 16f)
        canvas.drawRoundRect(tempRect, 14f, 14f, scratchFillPaint)
        scratchStrokePaint.color = 0xFF80DEEA.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawRoundRect(tempRect, 14f, 14f, scratchStrokePaint)
        drawCenteredBadge(canvas, "SALTA ▸", boxRight - 109f, boxBottom - 29f, 0xFFE0F7FA.toInt())
    }

    private fun drawLeviathanBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val t = state.elapsedTime
        val isHit = boss.hitFlashTimer > 0f
        val wingFlap = sin(t * 4.5f) * 24f

        // Visible cyan energy armor shield when Phase 2/3 armor is active!
        if (boss.hasArmor) {
            val pulse = 1.0f + 0.04f * sin(t * 10f)
            val rx = r * 1.72f * pulse
            val ry = r * 1.24f * pulse
            scratchFillPaint.color = Color.argb(55, 0, 229, 255)
            tempRect.set(x - rx, y - ry, x + rx, y + ry)
            canvas.drawOval(tempRect, scratchFillPaint)
            scratchStrokePaint.color = Color.argb(215, 38, 198, 218)
            scratchStrokePaint.strokeWidth = 10f
            canvas.drawOval(tempRect, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb(140, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 4f
            tempRect.set(x - rx * 0.92f, y - ry * 0.92f, x + rx * 0.92f, y + ry * 0.92f)
            canvas.drawOval(tempRect, scratchStrokePaint)
        }

        // Cosmic energy wings / fins
        bossArmorPaint.color = when {
            isHit -> Color.WHITE
            boss.phase >= 3 -> 0xFFBF360C.toInt()
            boss.phase == 2 -> 0xFF6A1B9A.toInt()
            else -> 0xFF006064.toInt()
        }
        for (side in -1..1 step 2) {
            tempPath.reset()
            tempPath.moveTo(x + side * r * 0.35f, y - r * 0.3f)
            tempPath.lineTo(x + side * r * 1.65f, y - r * 0.55f + wingFlap)
            tempPath.lineTo(x + side * r * 1.35f, y + r * 0.45f + wingFlap * 0.6f)
            tempPath.lineTo(x + side * r * 0.4f, y + r * 0.35f)
            tempPath.close()
            canvas.drawPath(tempPath, bossArmorPaint)
            canvas.drawPath(tempPath, bossOutlinePaint)
        }

        // Sleek armored leviathan hull
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFF263238.toInt()
        tempPath.reset()
        tempPath.moveTo(x, y + r * 1.05f)
        tempPath.lineTo(x + r * 0.78f, y)
        tempPath.lineTo(x + r * 0.48f, y - r * 0.88f)
        tempPath.lineTo(x - r * 0.48f, y - r * 0.88f)
        tempPath.lineTo(x - r * 0.78f, y)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawPath(tempPath, bossOutlinePaint)

        // Pulsing Supernova star core
        val corePulse = 1f + 0.14f * sin(t * 10f)
        bossCorePaint.color = when {
            isHit -> Color.WHITE
            boss.phase >= 3 -> 0xFFFF3D00.toInt()
            boss.phase == 2 -> 0xFFFFAB00.toInt()
            else -> 0xFF00E5FF.toInt()
        }
        canvas.drawCircle(x, y, r * 0.36f * corePulse, bossCorePaint)
        canvas.drawCircle(x, y, r * 0.16f, swissCrossWhitePaint)

        val statusText = when (boss.phase) {
            1 -> "FASE 1/3 • CARICA LA NOVA CON I COLPI!"
            2 -> "FASE 2/3 • SPIRALE SUPERNOVA!"
            else -> "FASE 3/3 • COLLASSO STELLARE!"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusText, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawAshenWardenBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val dir = boss.facingDir.toFloat()
        val t = state.elapsedTime
        val isHit = boss.hitFlashTimer > 0f
        val isStunned = boss.isStunned
        val amber = 0xFFFFAB40.toInt()

        // --- PURE VISUAL TELEGRAPHING (NO TEXT) ---
        if (!isStunned) {
            when (boss.action) {
                BossAction.TELEGRAPH_SHOCKWAVE -> {
                    // Wide fiery Whirlwind Sweep ring around the boss
                    val pulse = 0.5f + 0.5f * sin(t * 30f)
                    scratchStrokePaint.color = Color.argb((150 + pulse * 105).toInt(), 255, 109, 0)
                    scratchStrokePaint.strokeWidth = 7f + pulse * 4f
                    tempRect.set(x - r * 1.9f, y - r * 0.45f, x + r * 1.9f, y + r * 0.55f)
                    canvas.drawOval(tempRect, scratchStrokePaint)
                }
                BossAction.TELEGRAPH_PILLARS -> {
                    // Ash Meteor Rain: vertical sky beams descending from ceiling
                    val pulse = 0.5f + 0.5f * sin(t * 26f)
                    val count = 4 + boss.phase
                    val spacing = state.worldWidth / (count + 1)
                    scratchStrokePaint.color = Color.argb((110 + pulse * 115).toInt(), 255, 171, 64)
                    scratchStrokePaint.strokeWidth = 5f
                    for (i in 1..count) {
                        val mx = (spacing * i).coerceIn(80f, state.worldWidth - 80f)
                        canvas.drawLine(mx, 120f, mx, state.groundY, scratchStrokePaint)
                    }
                }
                BossAction.TELEGRAPH_DIVE -> {
                    // Grounded Triple Seismic Slam: concentric shock rings around his feet
                    val pulse = 0.5f + 0.5f * sin(t * 32f)
                    scratchStrokePaint.color = Color.argb((155 + pulse * 100).toInt(), 255, 171, 64)
                    scratchStrokePaint.strokeWidth = 7f
                    tempRect.set(x - 110f - pulse * 24f, state.groundY - 22f, x + 110f + pulse * 24f, state.groundY + 12f)
                    canvas.drawOval(tempRect, scratchStrokePaint)
                }
                BossAction.TELEGRAPH_VOLLEY -> {
                    // Chest Furnace Ember Nova: expanding ember rings from torso
                    val pulse = 0.5f + 0.5f * sin(t * 26f)
                    scratchStrokePaint.color = amber
                    scratchStrokePaint.strokeWidth = 6f
                    canvas.drawCircle(x, y + r * 0.1f, r * (1.15f + pulse * 0.22f), scratchStrokePaint)
                    scratchStrokePaint.strokeWidth = 3f
                    canvas.drawCircle(x, y + r * 0.1f, r * (0.85f + (1f - pulse) * 0.16f), scratchStrokePaint)
                }
                else -> Unit
            }
        }

        // Kneeling pose when stunned, heavy crouch during windup
        val offsetY = when {
            isStunned -> 24f
            state.isIntroDialogActive -> 8f
            boss.action == BossAction.TELEGRAPH_CHARGE -> 14f
            else -> sin(t * 3.5f) * 4f
        }
        val cy = y + offsetY

        // Visible cyan armor barrier when Phase 2/3 armor is active
        if (boss.hasArmor) {
            val armorPulse = 1.32f + 0.05f * sin(t * 9f)
            scratchStrokePaint.color = Color.argb(210, 38, 198, 218)
            scratchStrokePaint.strokeWidth = 11f
            canvas.drawCircle(x, cy, r * armorPulse, scratchStrokePaint)
            canvas.drawCircle(x, cy, r * (armorPulse - 0.12f), shieldAuraPaint)
        }

        // Golden vulnerability ring + orbiting stars when STUNNED (2.5x damage!)
        if (isStunned) {
            val pulse = 0.5f + 0.5f * sin(t * 14f)
            scratchStrokePaint.color = Color.argb((170 + pulse * 85).toInt(), 255, 213, 79)
            scratchStrokePaint.strokeWidth = 8f
            canvas.drawCircle(x, cy, r * (1.24f + pulse * 0.06f), scratchStrokePaint)
            for (i in 0..3) {
                val a = t * 5.5f + i * 1.57f
                canvas.drawCircle(x + cos(a) * (r * 0.65f), cy - r * 0.98f + sin(a) * 14f, 9f, hanoiLanternGoldPaint)
            }
        }

        // 1. Broad tattered crimson-ash mantle with silver edge
        val wave = sin(t * 8f) * 10f
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFF4E2A2A.toInt()
        tempPath.reset()
        tempPath.moveTo(x - r * 0.68f, cy - r * 0.24f)
        tempPath.lineTo(x + r * 0.68f, cy - r * 0.24f)
        tempPath.lineTo(x + r * 0.96f - dir * 10f + wave * 0.35f, cy + r * 0.90f)
        tempPath.lineTo(x + r * 0.28f, cy + r * 0.78f)
        tempPath.lineTo(x - r * 0.28f, cy + r * 0.92f)
        tempPath.lineTo(x - r * 0.96f - dir * 10f - wave * 0.35f, cy + r * 0.86f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        scratchStrokePaint.color = 0xFFB0BEC5.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // 2. Heavy armored legs
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFF78909C.toInt()
        tempRect.set(x - r * 0.42f, cy + r * 0.45f, x - r * 0.12f, cy + r * 0.96f)
        canvas.drawRoundRect(tempRect, 10f, 10f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 10f, 10f, bossOutlinePaint)
        tempRect.set(x + r * 0.12f, cy + r * 0.45f, x + r * 0.42f, cy + r * 0.96f)
        canvas.drawRoundRect(tempRect, 10f, 10f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 10f, 10f, bossOutlinePaint)

        // 3. Bulky False-Knight / Ashen pale-steel carapace torso
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFCFD8DC.toInt()
        tempRect.set(x - r * 0.66f, cy - r * 0.22f, x + r * 0.66f, cy + r * 0.62f)
        canvas.drawRoundRect(tempRect, 26f, 26f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 26f, 26f, bossOutlinePaint)

        // Glowing ember furnace grill in chest
        scratchFillPaint.color = if (isStunned) 0xFFFFD54F.toInt() else 0xFFFF6D00.toInt()
        canvas.drawCircle(x, cy + r * 0.16f, r * 0.22f, scratchFillPaint)
        scratchStrokePaint.color = 0xFF37474F.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawLine(x - r * 0.22f, cy + r * 0.16f, x + r * 0.22f, cy + r * 0.16f, scratchStrokePaint)
        canvas.drawLine(x, cy - r * 0.06f, x, cy + r * 0.38f, scratchStrokePaint)

        // 4. Massive curved shoulder pauldrons
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFECEFF1.toInt()
        for (side in -1..1 step 2) {
            tempRect.set(
                x + side * r * 0.36f - r * 0.32f,
                cy - r * 0.32f,
                x + side * r * 0.36f + r * 0.32f,
                cy + r * 0.20f
            )
            canvas.drawOval(tempRect, bossArmorPaint)
            canvas.drawOval(tempRect, bossOutlinePaint)
        }

        // 5. Broad horned ash-white knight helmet
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFF5F7FA.toInt()
        for (side in -1..1 step 2) {
            tempPath.reset()
            tempPath.moveTo(x + side * r * 0.28f, cy - r * 0.56f)
            tempPath.lineTo(x + side * r * 0.68f, cy - r * 1.08f)
            tempPath.lineTo(x + side * r * 0.20f, cy - r * 0.86f)
            tempPath.close()
            canvas.drawPath(tempPath, bossArmorPaint)
            canvas.drawPath(tempPath, bossOutlinePaint)
        }
        tempRect.set(x - r * 0.52f, cy - r * 0.80f, x + r * 0.52f, cy - r * 0.12f)
        canvas.drawRoundRect(tempRect, 24f, 24f, bossArmorPaint)
        canvas.drawRoundRect(tempRect, 24f, 24f, bossOutlinePaint)

        // Helmet visor slit + glowing eyes (or X-eyes when stunned!)
        if (isStunned) {
            drawXEyes(canvas, x, cy - r * 0.44f, r * 0.20f, 8f)
        } else {
            scratchFillPaint.color = 0xFF1A1E2E.toInt()
            tempRect.set(x - r * 0.34f, cy - r * 0.54f, x + r * 0.34f, cy - r * 0.34f)
            canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
            scratchFillPaint.color = if (boss.phase >= 3) 0xFFFF3D00.toInt() else 0xFFFFAB40.toInt()
            canvas.drawCircle(x - r * 0.16f, cy - r * 0.44f, 8f, scratchFillPaint)
            canvas.drawCircle(x + r * 0.16f, cy - r * 0.44f, 8f, scratchFillPaint)
        }

        // 6. Huge heavy iron mace (raised overhead during slam/volley, dropped when stunned!)
        val maceX = when {
            isStunned -> x + dir * r * 0.95f
            boss.action == BossAction.TELEGRAPH_SHOCKWAVE || boss.action == BossAction.TELEGRAPH_VOLLEY -> x - dir * 14f
            else -> x + dir * r * 1.18f
        }
        val maceY = when {
            isStunned -> state.groundY - 22f
            boss.action == BossAction.TELEGRAPH_SHOCKWAVE || boss.action == BossAction.TELEGRAPH_VOLLEY -> cy - r * 1.32f
            else -> cy + r * 0.18f
        }
        scratchStrokePaint.color = 0xFF90A4AE.toInt()
        scratchStrokePaint.strokeWidth = 10f
        canvas.drawLine(x + dir * 24f, cy + r * 0.12f, maceX, maceY, scratchStrokePaint)
        bossArmorPaint.color = if (boss.action != BossAction.PATROL && !isStunned) amber else 0xFF546E7A.toInt()
        canvas.drawCircle(maceX, maceY, 28f, bossArmorPaint)
        canvas.drawCircle(maceX, maceY, 28f, bossOutlinePaint)

        // 7. Continuous decaying posture bar (fills with rapid combos / backstabs, drains if you pause!)
        val barLeft = 52f
        val barW = 220f
        val barY = 148f
        val ratio = if (isStunned) 1f else (boss.staggerCounter.toFloat() / 8f).coerceIn(0f, 1f)
        scratchFillPaint.color = 0xFF263238.toInt()
        tempRect.set(barLeft, barY, barLeft + barW, barY + 14f)
        canvas.drawRoundRect(tempRect, 7f, 7f, scratchFillPaint)
        if (ratio > 0f) {
            scratchFillPaint.color = if (isStunned) 0xFFFFD54F.toInt() else 0xFFFFAB40.toInt()
            tempRect.set(barLeft, barY, barLeft + barW * ratio, barY + 14f)
            canvas.drawRoundRect(tempRect, 7f, 7f, scratchFillPaint)
        }
        scratchStrokePaint.color = 0xFFFFE0B2.toInt()
        scratchStrokePaint.strokeWidth = 2f
        tempRect.set(barLeft, barY, barLeft + barW, barY + 14f)
        canvas.drawRoundRect(tempRect, 7f, 7f, scratchStrokePaint)

        val statusLabel = if (isStunned) {
            "POSTURA SPEZZATA! • CRITICO x2.2!"
        } else {
            "FASE ${boss.phase}/3 • CORAZZA PESANTE"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawEclipseHeraldBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val t = state.elapsedTime
        val isHit = boss.hitFlashTimer > 0f
        val isStunned = boss.isStunned
        val violet = 0xFFE040FB.toInt()
        val gold = 0xFFFFD54F.toInt()

        // --- PURE VISUAL TELEGRAPHING (NO TEXT) ---
        if (!isStunned) {
            val pulse = 0.5f + 0.5f * sin(t * 26f)
            when (boss.action) {
                BossAction.TELEGRAPH_SHOCKWAVE -> {
                    // Star-Cross telegraph rays
                    scratchStrokePaint.color = Color.argb((130 + pulse * 115).toInt(), 255, 213, 79)
                    scratchStrokePaint.strokeWidth = 5f
                    val rays = if (boss.phase >= 3) 8 else 4
                    val off = if (state.internal.eclipseAttackIndex % 2 == 0) 0f else 0.7854f
                    for (i in 0 until rays) {
                        val a = off + i * (6.2832f / rays)
                        canvas.drawLine(x + cos(a) * r, y + sin(a) * r, x + cos(a) * (r * 2.4f), y + sin(a) * (r * 2.4f), scratchStrokePaint)
                    }
                }
                BossAction.TELEGRAPH_PILLARS -> {
                    // Pulsing crosshair ring around boss signaling incoming crossed lasers
                    scratchStrokePaint.color = Color.argb((140 + pulse * 110).toInt(), 255, 82, 82)
                    scratchStrokePaint.strokeWidth = 6f
                    canvas.drawCircle(x, y, r * (1.35f + pulse * 0.15f), scratchStrokePaint)
                    canvas.drawLine(x - r * 1.6f, y, x + r * 1.6f, y, scratchStrokePaint)
                    canvas.drawLine(x, y - r * 1.6f, x, y + r * 1.6f, scratchStrokePaint)
                }
                BossAction.TELEGRAPH_VOLLEY -> {
                    // Aimed violet crescent arc toward player
                    val aimDeg = (atan2((state.player.y - y).toDouble(), (state.player.x - x).toDouble()) * 180.0 / kotlin.math.PI).toFloat()
                    scratchStrokePaint.color = violet
                    scratchStrokePaint.strokeWidth = 7f
                    tempRect.set(x - r * 1.35f, y - r * 1.35f, x + r * 1.35f, y + r * 1.35f)
                    canvas.drawArc(tempRect, aimDeg - 36f, 72f, false, scratchStrokePaint)
                }
                BossAction.TELEGRAPH_CHARGE -> {
                    // Rotating double lunar spiral ring
                    scratchStrokePaint.color = violet
                    scratchStrokePaint.strokeWidth = 5f
                    canvas.drawCircle(x, y, r * (1.28f + pulse * 0.16f), scratchStrokePaint)
                    scratchStrokePaint.color = gold
                    canvas.drawCircle(x, y, r * (1.02f + (1f - pulse) * 0.16f), scratchStrokePaint)
                }
                else -> Unit
            }
        }

        // Visible cyan armor barrier when Phase 2/3 armor is active
        if (boss.hasArmor) {
            val pulse = 1.0f + 0.04f * sin(t * 10f)
            scratchFillPaint.color = Color.argb(50, 0, 229, 255)
            canvas.drawCircle(x, y, r * 1.48f * pulse, scratchFillPaint)
            scratchStrokePaint.color = Color.argb(215, 38, 198, 218)
            scratchStrokePaint.strokeWidth = 10f
            canvas.drawCircle(x, y, r * 1.48f * pulse, scratchStrokePaint)
        }

        // High-voltage electric micro-jitter when stunned!
        val jx = if (isStunned) sin(t * 95f) * 5.5f else 0f
        val jy = if (isStunned) cos(t * 83f) * 4.5f else 0f
        val bx = x + jx
        val by = y + jy

        // Twin rotating crescent eclipse shields (open wide & shorted-out when stunned!)
        val shieldDist = if (isStunned) r * 1.44f else r * 1.08f
        val rotSpeed = if (isStunned) 0.35f else (1.5f + boss.phase * 0.45f)
        for (i in 0..1) {
            val a = t * rotSpeed + i * 3.1416f
            val sx = bx + cos(a) * shieldDist
            val sy = by + sin(a) * shieldDist
            bossArmorPaint.color = if (isHit) Color.WHITE else if (isStunned) 0xFF263238.toInt() else 0xFF4A148C.toInt()
            canvas.drawCircle(sx, sy, r * 0.34f, bossArmorPaint)
            scratchStrokePaint.color = if (isStunned) 0xFF00E5FF.toInt() else gold
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawCircle(sx, sy, r * 0.34f, scratchStrokePaint)
        }

        // Blazing Solar Corona outer ring
        scratchFillPaint.color = when {
            isHit -> Color.WHITE
            isStunned -> 0xFF00B8D4.toInt()
            boss.phase >= 3 -> 0xFFFF3D00.toInt()
            boss.phase == 2 -> 0xFFE040FB.toInt()
            else -> gold
        }
        canvas.drawCircle(bx, by, r * (0.94f + 0.04f * sin(t * 9f)), scratchFillPaint)

        // Dark Moon Eclipse center disk (glows electric-cyan when stunned & overloaded!)
        scratchFillPaint.color = if (isHit) Color.WHITE else if (isStunned) 0xFF0D253F.toInt() else 0xFF0E091E.toInt()
        canvas.drawCircle(bx, by, r * 0.72f, scratchFillPaint)
        scratchStrokePaint.color = if (isStunned) 0xFF00E5FF.toInt() else gold
        scratchStrokePaint.strokeWidth = 5f
        canvas.drawCircle(bx, by, r * 0.72f, scratchStrokePaint)

        // Inner mystic eye / overloaded electric core (NO X-eyes!)
        if (isStunned) {
            val zapPulse = 0.5f + 0.5f * sin(t * 42f)
            scratchFillPaint.color = Color.argb((180 + zapPulse * 75).toInt(), 0, 229, 255)
            canvas.drawCircle(bx, by, r * (0.34f + zapPulse * 0.08f), scratchFillPaint)
            scratchFillPaint.color = Color.WHITE
            canvas.drawCircle(bx, by, r * 0.16f, scratchFillPaint)
            // Horizontal electric static lines across the overloaded eye
            scratchStrokePaint.color = Color.WHITE
            scratchStrokePaint.strokeWidth = 3.5f
            for (lineIdx in -1..1) {
                val ly = by + lineIdx * 13f + sin(t * 60f + lineIdx * 2f) * 3f
                canvas.drawLine(bx - r * 0.44f, ly, bx + r * 0.44f, ly, scratchStrokePaint)
            }
        } else {
            scratchFillPaint.color = if (boss.phase >= 3) 0xFFFF6D00.toInt() else violet
            tempRect.set(bx - r * 0.36f, by - r * 0.14f, bx + r * 0.36f, by + r * 0.14f)
            canvas.drawOval(tempRect, scratchFillPaint)
            canvas.drawCircle(bx, by, r * 0.12f, swissCrossWhitePaint)
        }

        // Non-invulnerable Cracking & Regenerating Eclipse Carapace Armor (replaces stun bar!)
        if (!isStunned) {
            val crackRatio = (boss.staggerCounter.toFloat() / 14f).coerceIn(0f, 1f)
            val integrity = 1f - crackRatio
            val shellR = r * 1.16f
            val isRegenerating = boss.staggerCounter > 0 && boss.staggerDecayTimer <= 0.48f
            val unstableFlicker = if (crackRatio > 0.65f) (0.65f + 0.35f * sin(t * 36f)) else 1f

            // Translucent octagonal energy carapace shell
            val shellAlpha = ((42 + integrity * 46) * unstableFlicker).toInt().coerceIn(20, 120)
            scratchFillPaint.color = Color.argb(shellAlpha, 170, 0, 255)
            tempPath.reset()
            for (i in 0 until 8) {
                val a = i * 0.7854f + t * 0.25f
                val px = bx + cos(a) * shellR
                val py = by + sin(a) * shellR
                if (i == 0) tempPath.moveTo(px, py) else tempPath.lineTo(px, py)
            }
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)

            // Outer carapace rim (shifts from violet-gold to unstable cyan-amber as cracks grow)
            val rimAlpha = ((145 + integrity * 95) * unstableFlicker).toInt().coerceIn(70, 245)
            scratchStrokePaint.color = when {
                crackRatio > 0.72f -> Color.argb(rimAlpha, 0, 229, 255)
                crackRatio > 0.35f -> Color.argb(rimAlpha, 255, 213, 79)
                else -> Color.argb(rimAlpha, 224, 64, 251)
            }
            scratchStrokePaint.strokeWidth = 5f + integrity * 3f
            canvas.drawPath(tempPath, scratchStrokePaint)

            // Progressive jagged glowing cracks across the carapace!
            if (crackRatio > 0.05f) {
                val crackCount = (1 + (crackRatio * 7f).toInt()).coerceIn(1, 8)
                for (i in 0 until crackCount) {
                    val baseA = i * 0.7854f + 0.35f + t * 0.25f
                    val outerX = bx + cos(baseA) * shellR
                    val outerY = by + sin(baseA) * shellR
                    val midA = baseA + if (i % 2 == 0) 0.14f else -0.14f
                    val midR = shellR * (0.76f - crackRatio * 0.14f)
                    val midX = bx + cos(midA) * midR
                    val midY = by + sin(midA) * midR
                    val innerR = shellR * (0.64f - crackRatio * 0.28f).coerceAtLeast(0.28f)
                    val innerX = bx + cos(baseA - 0.08f) * innerR
                    val innerY = by + sin(baseA - 0.08f) * innerR

                    scratchStrokePaint.color = if (crackRatio > 0.65f) 0xFF00E5FF.toInt() else gold
                    scratchStrokePaint.strokeWidth = 3f + crackRatio * 3.5f
                    canvas.drawLine(outerX, outerY, midX, midY, scratchStrokePaint)
                    canvas.drawLine(midX, midY, innerX, innerY, scratchStrokePaint)
                    if (crackRatio > 0.50f) {
                        val branchX = midX + cos(baseA + 0.55f) * (r * 0.22f)
                        val branchY = midY + sin(baseA + 0.55f) * (r * 0.22f)
                        scratchStrokePaint.color = Color.WHITE
                        scratchStrokePaint.strokeWidth = 2.5f
                        canvas.drawLine(midX, midY, branchX, branchY, scratchStrokePaint)
                    }
                }
            }

            // Re-knitting violet regeneration arc when cracks are healing
            if (isRegenerating) {
                val healSweep = (t * 240f) % 360f
                scratchStrokePaint.color = Color.argb(200, 234, 128, 252)
                scratchStrokePaint.strokeWidth = 6f
                tempRect.set(bx - shellR * 1.07f, by - shellR * 1.07f, bx + shellR * 1.07f, by + shellR * 1.07f)
                canvas.drawArc(tempRect, healSweep, 95f, false, scratchStrokePaint)
                canvas.drawArc(tempRect, healSweep + 180f, 95f, false, scratchStrokePaint)
            }
        } else {
            // HIGH-VOLTAGE ELECTRIC OVERLOAD STUN ANIMATION!
            val elecPulse = 0.5f + 0.5f * sin(t * 34f)
            scratchStrokePaint.color = Color.argb((170 + elecPulse * 85).toInt(), 0, 229, 255)
            scratchStrokePaint.strokeWidth = 7f
            canvas.drawCircle(bx, by, r * (1.28f + elecPulse * 0.08f), scratchStrokePaint)
            scratchStrokePaint.color = Color.argb((140 + (1f - elecPulse) * 100).toInt(), 255, 255, 255)
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(bx, by, r * (1.06f + (1f - elecPulse) * 0.06f), scratchStrokePaint)

            // 6 crackling jagged lightning bolts snapping around & across the Eclipse Herald
            for (i in 0 until 6) {
                val step = ((t * 18f).toInt() + i * 3)
                val a0 = i * 1.0472f + sin(step * 1.7f) * 0.4f
                val a1 = a0 + 0.55f + cos(step * 2.3f) * 0.25f
                val p0x = bx + cos(a0) * (r * 0.45f)
                val p0y = by + sin(a0) * (r * 0.45f)
                val p1x = bx + cos((a0 + a1) * 0.5f) * (r * 0.96f) + sin(step * 5.1f) * 14f
                val p1y = by + sin((a0 + a1) * 0.5f) * (r * 0.96f) + cos(step * 4.3f) * 14f
                val p2x = bx + cos(a1) * (r * 1.38f)
                val p2y = by + sin(a1) * (r * 1.38f)

                scratchStrokePaint.color = if (i % 2 == 0) 0xFF00E5FF.toInt() else 0xFFFFD54F.toInt()
                scratchStrokePaint.strokeWidth = 6f
                canvas.drawLine(p0x, p0y, p1x, p1y, scratchStrokePaint)
                canvas.drawLine(p1x, p1y, p2x, p2y, scratchStrokePaint)

                scratchStrokePaint.color = Color.WHITE
                scratchStrokePaint.strokeWidth = 2.5f
                canvas.drawLine(p0x, p0y, p1x, p1y, scratchStrokePaint)
                canvas.drawLine(p1x, p1y, p2x, p2y, scratchStrokePaint)
            }
        }

        val statusLabel = if (isStunned) {
            "SOVRACCARICO! • CRITICO x2.2!"
        } else {
            "FASE ${boss.phase}/3 • CORAZZA D'ECLISSI"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawCrystalTerraceBackground(canvas: Canvas, state: GameState) {
        val skyTop = min(0f, state.cameraY - 220f)
        skyGradientPaint.shader = LinearGradient(
            0f, skyTop, 0f, state.groundY,
            0xFF1A1038.toInt(), 0xFF3E1E56.toInt(), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, skyTop, state.worldWidth, state.groundY, skyGradientPaint)
        skyGradientPaint.shader = null

        // Glowing crescent moon in upper left
        scratchFillPaint.color = 0xFFFFF8E1.toInt()
        canvas.drawCircle(185f, 300f, 64f, scratchFillPaint)
        scratchFillPaint.color = 0xFF211340.toInt()
        canvas.drawCircle(208f, 286f, 54f, scratchFillPaint)

        // Delicate crystal pavilion arches & columns
        scratchStrokePaint.color = Color.argb(85, 244, 143, 177)
        scratchStrokePaint.strokeWidth = 5f
        tempRect.set(120f, 240f, 880f, 940f)
        canvas.drawArc(tempRect, 180f, 180f, false, scratchStrokePaint)
        scratchStrokePaint.color = Color.argb(65, 128, 222, 234)
        scratchStrokePaint.strokeWidth = 4f
        tempRect.set(240f, 360f, 760f, 960f)
        canvas.drawArc(tempRect, 180f, 180f, false, scratchStrokePaint)

        // Hanging twilight garden lanterns
        val t = state.elapsedTime
        for (lx in floatArrayOf(150f, 350f, 650f, 850f)) {
            val sway = sin(t * 1.8f + lx) * 6f
            scratchStrokePaint.color = 0xFFB39DDB.toInt()
            scratchStrokePaint.strokeWidth = 2.5f
            canvas.drawLine(lx, 170f, lx + sway, 245f, scratchStrokePaint)
            scratchFillPaint.color = 0xFFFFE082.toInt()
            canvas.drawCircle(lx + sway, 255f, 11f, scratchFillPaint)
        }

        // Drifting rose & cyan stardust
        for (i in 0..14) {
            val sx = ((i * 73f + sin(t * 0.9f + i) * 38f) % state.worldWidth + state.worldWidth) % state.worldWidth
            val sy = state.groundY - ((t * (20f + (i % 3) * 9f) + i * 88f) % (state.groundY - 160f))
            scratchFillPaint.color = if (i % 2 == 0) Color.argb(145, 244, 143, 177) else Color.argb(145, 128, 222, 234)
            canvas.drawCircle(sx, sy, 3.5f + (i % 2) * 2f, scratchFillPaint)
        }
    }

    private fun drawBarriers(canvas: Canvas, state: GameState) {
        val t = state.elapsedTime
        for (b in state.barriers) {
            if (b.isDestroyed) continue
            if (state.level.enableForgeMaster) {
                val pulse = 0.5f + 0.5f * sin(t * 12f)
                val isHit = b.hitFlashTimer > 0f
                // Glowing cyan energy tether connecting the valve to Efesto's Magma Armor!
                scratchStrokePaint.color = Color.argb((120 + pulse * 90).toInt(), 0, 229, 255)
                scratchStrokePaint.strokeWidth = 5f
                canvas.drawLine(b.x, b.y - 12f, state.boss.x, state.boss.y, scratchStrokePaint)

                // Industrial valve pedestal base
                scratchFillPaint.color = 0xFF37474F.toInt()
                tempRect.set(b.x - 26f, b.y + 12f, b.x + 26f, b.y + 42f)
                canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)

                // Cryo-Steam glowing cyan cylinder core
                scratchFillPaint.color = if (isHit) Color.WHITE else 0xFF00E5FF.toInt()
                canvas.drawCircle(b.x, b.y - 6f, 24f + pulse * 4f, scratchFillPaint)
                scratchStrokePaint.color = Color.WHITE
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawCircle(b.x, b.y - 6f, 30f + pulse * 5f, scratchStrokePaint)

                // Rotating valve wheel spokes
                canvas.save()
                canvas.translate(b.x, b.y - 6f)
                canvas.rotate(t * 95f)
                scratchStrokePaint.color = 0xFF006064.toInt()
                scratchStrokePaint.strokeWidth = 4f
                canvas.drawLine(-20f, 0f, 20f, 0f, scratchStrokePaint)
                canvas.drawLine(0f, -20f, 0f, 20f, scratchStrokePaint)
                canvas.restore()

                drawCenteredBadge(canvas, "VALVOLA", b.x, b.y - 46f, 0xFF00E5FF.toInt())
                continue
            }
            if (state.level.enableAuroraValkyrie) {
                val pulse = 0.5f + 0.5f * sin(t * 10f + b.x * 0.02f)
                val isHit = b.hitFlashTimer > 0f
                // Luminous emerald-cyan energy tether to Seraphina!
                scratchStrokePaint.color = Color.argb((120 + pulse * 100).toInt(), 105, 240, 174)
                scratchStrokePaint.strokeWidth = 6f
                canvas.drawLine(b.x, b.y - 10f, state.boss.x, state.boss.y, scratchStrokePaint)
                scratchStrokePaint.color = Color.argb(180, 255, 255, 255)
                scratchStrokePaint.strokeWidth = 2f
                canvas.drawLine(b.x, b.y - 10f, state.boss.x, state.boss.y, scratchStrokePaint)

                // Soft outer aura
                scratchFillPaint.color = Color.argb((65 + pulse * 55).toInt(), 0, 229, 255)
                canvas.drawCircle(b.x, b.y, 44f + pulse * 8f, scratchFillPaint)

                // Faceted diamond crystal
                tempPath.reset()
                tempPath.moveTo(b.x, b.y - 44f)
                tempPath.lineTo(b.x + 28f, b.y)
                tempPath.lineTo(b.x, b.y + 44f)
                tempPath.lineTo(b.x - 28f, b.y)
                tempPath.close()
                scratchFillPaint.color = if (isHit) Color.WHITE else 0xFF00BFA5.toInt()
                canvas.drawPath(tempPath, scratchFillPaint)
                scratchStrokePaint.color = 0xFFA7FFEB.toInt()
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawPath(tempPath, scratchStrokePaint)

                // Inner bright facet
                tempPath.reset()
                tempPath.moveTo(b.x, b.y - 24f)
                tempPath.lineTo(b.x + 12f, b.y)
                tempPath.lineTo(b.x, b.y + 24f)
                tempPath.lineTo(b.x - 12f, b.y)
                tempPath.close()
                scratchFillPaint.color = Color.argb(185, 224, 247, 250)
                canvas.drawPath(tempPath, scratchFillPaint)

                drawCenteredBadge(canvas, "PRISMA", b.x, b.y - 58f, 0xFF69F0AE.toInt())
                continue
            }
            if (state.level.enableSigrid || state.level.enableSigridMuse) {
                val beat = 0.5f + 0.5f * sin(t * 18f)
                val isHit = b.hitFlashTimer > 0f
                // Neon magenta/cyan sound-wave tether to Sigrid's Shield!
                scratchStrokePaint.color = if (state.level.enableSigridMuse) {
                    Color.argb((125 + beat * 95).toInt(), 0, 229, 255)
                } else {
                    Color.argb((125 + beat * 95).toInt(), 224, 64, 251)
                }
                scratchStrokePaint.strokeWidth = 5f
                canvas.drawLine(b.x, b.y - 12f, state.boss.x, state.boss.y, scratchStrokePaint)

                // Speaker / Amp cabinet
                scratchFillPaint.color = if (isHit) Color.WHITE else 0xFF1A142D.toInt()
                tempRect.set(b.x - 28f, b.y - 40f, b.x + 28f, b.y + 42f)
                canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
                scratchStrokePaint.color = 0xFF00E5FF.toInt()
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawRoundRect(tempRect, 10f, 10f, scratchStrokePaint)

                // Thumping subwoofer + tweeter cones!
                scratchFillPaint.color = 0xFFE040FB.toInt()
                canvas.drawCircle(b.x, b.y + 12f, 16f + beat * 4f, scratchFillPaint)
                scratchFillPaint.color = 0xFF120B24.toInt()
                canvas.drawCircle(b.x, b.y + 12f, 7f, scratchFillPaint)
                scratchFillPaint.color = 0xFFFFEA00.toInt()
                canvas.drawCircle(b.x, b.y - 20f, 9f + beat * 2f, scratchFillPaint)

                drawCenteredBadge(
                    canvas,
                    if (state.level.enableSigridMuse) "AMP MUSE" else "CASSA DJ",
                    b.x,
                    b.y - 54f,
                    if (state.level.enableSigridMuse) 0xFF00E5FF.toInt() else 0xFFE040FB.toInt()
                )
                continue
            }
            val halfW = b.width * 0.5f
            val halfH = b.height * 0.5f
            val spawnP = if (b.spawnTimer > 0f) (1f - (b.spawnTimer / 0.48f).coerceIn(0f, 1f)) else 1f
            val riseEase = 1f - (1f - spawnP) * (1f - spawnP)
            val wallBottom = b.y + halfH
            val wallTop = wallBottom - b.height * riseEase
            val isHit = b.hitFlashTimer > 0f
            val ratio = (b.hp.toFloat() / b.maxHp.toFloat()).coerceIn(0f, 1f)
            val pulse = 0.5f + 0.5f * sin(t * 10f)

            // Impassable floor-to-ceiling Lunar Prism Force-Wall (shoots upward on spawn!)
            scratchFillPaint.color = if (isHit) Color.WHITE else Color.argb((125 + pulse * 45).toInt(), 0, 229, 255)
            tempRect.set(b.x - halfW, wallTop, b.x + halfW, wallBottom)
            canvas.drawRect(tempRect, scratchFillPaint)

            // Inner glowing magenta-violet energy core column
            scratchFillPaint.color = if (isHit) Color.WHITE else Color.argb(175, 224, 64, 251)
            tempRect.set(b.x - halfW * 0.38f, wallTop, b.x + halfW * 0.38f, wallBottom)
            canvas.drawRect(tempRect, scratchFillPaint)

            // Bright upward-rising cap flash while materializing
            if (b.spawnTimer > 0f) {
                scratchFillPaint.color = Color.argb(((1f - riseEase) * 240).toInt(), 255, 255, 255)
                canvas.drawCircle(b.x, wallTop, halfW * 1.4f, scratchFillPaint)
            }

            // Horizontal prism lattice ribs showing it is an impassable barrier
            scratchStrokePaint.color = 0xFFE0F7FA.toInt()
            scratchStrokePaint.strokeWidth = 3f
            var ry = wallTop + 28f
            while (ry < wallBottom) {
                canvas.drawLine(b.x - halfW, ry, b.x + halfW, ry, scratchStrokePaint)
                ry += 44f
            }

            // Outer bright crystal wall borders
            scratchStrokePaint.color = 0xFFFFFFFF.toInt()
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(b.x - halfW, wallTop, b.x - halfW, wallBottom, scratchStrokePaint)
            canvas.drawLine(b.x + halfW, wallTop, b.x + halfW, wallBottom, scratchStrokePaint)

            // Dramatic fracture cracks when damaged
            if (b.hp < b.maxHp) {
                scratchStrokePaint.color = 0xFFFFD54F.toInt()
                scratchStrokePaint.strokeWidth = 4f
                val crackY = wallBottom - 95f
                canvas.drawLine(b.x - halfW, crackY - 35f, b.x + 8f, crackY, scratchStrokePaint)
                canvas.drawLine(b.x + 8f, crackY, b.x - 10f, crackY + 42f, scratchStrokePaint)
            }

            // Barrier HP bar near player eye level
            val barY = wallBottom - 145f
            tempRect.set(b.x - 28f, barY, b.x + 28f, barY + 10f)
            canvas.drawRoundRect(tempRect, 5f, 5f, barBgPaint)
            scratchFillPaint.color = 0xFF00E5FF.toInt()
            tempRect.set(b.x - 28f, barY, b.x - 28f + 56f * ratio, barY + 10f)
            canvas.drawRoundRect(tempRect, 5f, 5f, scratchFillPaint)
        }
    }

    private fun drawCrystalSniperBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val dir = boss.facingDir.toFloat()
        val t = state.elapsedTime
        val isHit = boss.hitFlashTimer > 0f
        val isFalling = state.internal.sniperIsFalling
        val isStunned = boss.isStunned
        val tpTimer = state.internal.sniperTeleportTimer
        val aim = state.internal.sniperAimAngle.toDouble()
        val ca = cos(aim).toFloat()
        val sa = sin(aim).toFloat()

        // --- LUNAR TELEPORT TRANSITION ANIMATION (departure vortex + starlight trail + arrival beam!) ---
        if (tpTimer > 0f) {
            val tpP = (1f - (tpTimer / 0.58f).coerceIn(0f, 1f))
            val alpha = ((1f - tpP) * 235).toInt().coerceIn(0, 240)
            val fx = state.internal.sniperTeleportFromX
            val fy = state.internal.sniperTeleportFromY

            // 1. Shrinking lunar vortex & collapsing light beam at departure spot
            scratchFillPaint.color = Color.argb((alpha * 0.45f).toInt(), 224, 64, 251)
            val departW = r * (1f - tpP) * 0.9f
            canvas.drawRect(fx - departW, fy - 240f, fx + departW, fy + 160f, scratchFillPaint)
            scratchStrokePaint.color = Color.argb(alpha, 128, 222, 234)
            scratchStrokePaint.strokeWidth = 6f * (1f - tpP * 0.5f)
            canvas.drawCircle(fx, fy, r * (1.25f - tpP * 0.9f), scratchStrokePaint)

            // 2. Shimmering starlight streak connecting old & new position
            scratchStrokePaint.color = Color.argb((alpha * 0.8f).toInt(), 244, 143, 177)
            scratchStrokePaint.strokeWidth = 10f * (1f - tpP)
            canvas.drawLine(fx, fy, x, y, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb(alpha, 255, 255, 255)
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawLine(fx, fy, x, y, scratchStrokePaint)

            // 3. Expanding lunar magic circle & light pillar at arrival spot
            scratchFillPaint.color = Color.argb((alpha * 0.42f).toInt(), 128, 222, 234)
            val arriveW = r * (1.1f - tpP * 0.85f)
            canvas.drawRect(x - arriveW, y - 260f, x + arriveW, y + 140f, scratchFillPaint)
            scratchStrokePaint.color = Color.argb(alpha, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 5f
            canvas.drawCircle(x, y, r * (0.45f + tpP * 1.15f), scratchStrokePaint)
        }

        // Phase transition lunar shockwave ring
        if (state.phaseFlashTimer > 0f) {
            val sp = 1f - (state.phaseFlashTimer / 0.65f).coerceIn(0f, 1f)
            val ringAlpha = ((1f - sp) * 220).toInt().coerceIn(0, 220)
            scratchStrokePaint.color = Color.argb(ringAlpha, 224, 64, 251)
            scratchStrokePaint.strokeWidth = 12f * (1f - sp * 0.6f)
            canvas.drawCircle(x, y, r * 0.8f + sp * 460f, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb(ringAlpha, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawCircle(x, y, r * 0.4f + sp * 320f, scratchStrokePaint)
        }

        // --- PURE VISUAL TELEGRAPHING (NO TEXT) ---
        if (!isStunned && !isFalling) {
            if (boss.action == BossAction.TELEGRAPH_CHARGE) {
                val pulse = 0.5f + 0.5f * sin(t * 40f)
                val isReflectPhase = boss.phase == 2 || boss.phase == 3
                scratchStrokePaint.color = if (isReflectPhase) {
                    Color.argb((170 + pulse * 85).toInt(), 255, 213, 79)
                } else {
                    Color.argb((140 + pulse * 100).toInt(), 255, 64, 129)
                }
                scratchStrokePaint.strokeWidth = if (isReflectPhase) 6.5f else 4.5f
                canvas.drawLine(x + ca * 44f, y + sa * 44f, x + ca * 1300f, y + sa * 1300f, scratchStrokePaint)
            } else if (boss.action == BossAction.TELEGRAPH_VOLLEY) {
                val pulse = 0.5f + 0.5f * sin(t * 30f)
                val aimDeg = (aim * 180.0 / kotlin.math.PI).toFloat()
                scratchStrokePaint.color = Color.argb((140 + pulse * 110).toInt(), 244, 143, 177)
                scratchStrokePaint.strokeWidth = 6f
                tempRect.set(x - r * 1.15f, y - r * 1.15f, x + r * 1.15f, y + r * 1.15f)
                canvas.drawArc(tempRect, aimDeg - 32f, 64f, false, scratchStrokePaint)
            } else if (boss.action == BossAction.TELEGRAPH_DIVE) {
                val pulse = 0.5f + 0.5f * sin(t * 32f)
                scratchStrokePaint.color = Color.argb((130 + pulse * 120).toInt(), 255, 112, 67)
                scratchStrokePaint.strokeWidth = 5f
                canvas.drawCircle(x, y, r * (1.05f + pulse * 0.22f), scratchStrokePaint)
            }
        } else if (isFalling) {
            // Falling speed lines & spinning crystal shards!
            scratchStrokePaint.color = Color.argb(180, 128, 222, 234)
            scratchStrokePaint.strokeWidth = 4f
            for (sx in floatArrayOf(-38f, 0f, 38f)) {
                canvas.drawLine(x + sx, y - r * 1.6f, x + sx, y - r * 0.4f, scratchStrokePaint)
            }
        } else {
            // Stunned / Exhausted golden halo
            val pulse = 0.5f + 0.5f * sin(t * 22f)
            scratchStrokePaint.color = Color.argb((150 + pulse * 95).toInt(), 255, 213, 79)
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawCircle(x, y, r * (1.20f + pulse * 0.10f), scratchStrokePaint)
        }

        // Reflected orb impact shockwave burst (Phase 2 platform hit & Phase 3 seal break!)
        val refTimer = state.internal.sniperReflectFeedbackTimer
        if (refTimer > 0f) {
            val rp = 1f - (refTimer / 0.80f).coerceIn(0f, 1f)
            val rAlpha = ((1f - rp) * 240).toInt().coerceIn(0, 240)
            val burstY = if (boss.phase == 2) y + r else y
            scratchStrokePaint.color = Color.argb(rAlpha, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 10f * (1f - rp * 0.6f)
            canvas.drawCircle(x, burstY, 32f + rp * 210f, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb(rAlpha, 0, 229, 255)
            scratchStrokePaint.strokeWidth = 5f
            canvas.drawCircle(x, burstY, 18f + rp * 145f, scratchStrokePaint)
        }

        // Strong hurt damage feedback ring when Selene is struck!
        val hurtTimer = state.internal.sniperHurtTimer
        if (hurtTimer > 0f) {
            val hp = 1f - (hurtTimer / 0.36f).coerceIn(0f, 1f)
            val hAlpha = ((1f - hp) * 235).toInt().coerceIn(0, 235)
            scratchStrokePaint.color = Color.argb(hAlpha, 255, 64, 129)
            scratchStrokePaint.strokeWidth = 9f * (1f - hp * 0.5f)
            canvas.drawCircle(x, y, r * (0.9f + hp * 0.9f), scratchStrokePaint)
        }

        // Phase 3: 5 Lunar Seal Gems arcing above Selene showing 0/5 -> 5/5 reflections!
        if (boss.phase == 3 && !isFalling) {
            val reflects = state.internal.sniperChaseReflects
            for (i in 0 until 5) {
                val a = -2.45f + i * 0.44f
                val gx = x + cos(a) * (r * 1.48f)
                val gy = y + sin(a) * (r * 1.48f)
                val lit = i < reflects
                scratchFillPaint.color = if (lit) 0xFFFFD54F.toInt() else Color.argb(135, 74, 20, 140)
                canvas.drawCircle(gx, gy, if (lit) 12f else 9f, scratchFillPaint)
                scratchStrokePaint.color = if (lit) 0xFF00E5FF.toInt() else 0xFFE040FB.toInt()
                scratchStrokePaint.strokeWidth = if (lit) 3.5f else 2.5f
                canvas.drawCircle(gx, gy, if (lit) 12f else 9f, scratchStrokePaint)
            }
        }

        val floatY = if (isStunned) y + 14f else y + sin(t * 4.5f) * 4f

        canvas.save()
        if (hurtTimer > 0f) {
            // Visible flinch/recoil backward when damaged!
            val recoil = (hurtTimer / 0.36f).coerceIn(0f, 1f)
            canvas.translate(-dir * 18f * recoil, -6f * recoil)
        }
        if (tpTimer > 0f) {
            // Smooth horizontal materialization from beam of lunar light!
            val tpP = (1f - (tpTimer / 0.58f).coerceIn(0f, 1f))
            val scaleX = 0.15f + 0.85f * (1f - (1f - tpP) * (1f - tpP))
            canvas.translate(x, floatY)
            canvas.scale(scaleX, 1f + (1f - scaleX) * 0.35f)
            canvas.translate(-x, -floatY)
        }
        if (isFalling) {
            // Tumbling falling rotation animation!
            canvas.translate(x, floatY)
            canvas.rotate(sin(t * 18f) * 40f + 16f)
            canvas.translate(-x, -floatY)
        } else if (boss.phase == 4 && boss.action == BossAction.DIVING) {
            // Acrobatic 360-degree backflip in mid-air!
            val flipP = (1f - (boss.actionTimer / 0.68f)).coerceIn(0f, 1f)
            canvas.translate(x, floatY)
            canvas.rotate(-dir * flipP * 360f)
            canvas.translate(-x, -floatY)
        }

        // 1. Long flowing silver-lilac hair behind her
        val hairWave = sin(t * 7f) * 10f
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFD1C4E9.toInt()
        tempPath.reset()
        tempPath.moveTo(x - r * 0.28f, floatY - r * 0.55f)
        tempPath.lineTo(x + r * 0.28f, floatY - r * 0.55f)
        tempPath.lineTo(x - dir * r * 0.65f + hairWave, floatY + r * 0.55f)
        tempPath.lineTo(x - dir * r * 0.22f + hairWave * 0.5f, floatY + r * 0.70f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        canvas.drawPath(tempPath, bossOutlinePaint)

        // 2. Elegant violet-indigo & rose-gold dress/cloak
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFF5E35B1.toInt()
        tempPath.reset()
        tempPath.moveTo(x - r * 0.26f, floatY - r * 0.14f)
        tempPath.lineTo(x + r * 0.26f, floatY - r * 0.14f)
        tempPath.lineTo(x + r * 0.56f, floatY + r * 0.92f)
        tempPath.lineTo(x - r * 0.56f, floatY + r * 0.92f)
        tempPath.close()
        canvas.drawPath(tempPath, bossArmorPaint)
        scratchStrokePaint.color = 0xFFF48FB1.toInt()
        scratchStrokePaint.strokeWidth = 3.5f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Rose-gold sash & crystal brooch
        scratchFillPaint.color = 0xFFFFD54F.toInt()
        tempRect.set(x - r * 0.30f, floatY + r * 0.16f, x + r * 0.30f, floatY + r * 0.28f)
        canvas.drawRoundRect(tempRect, 4f, 4f, scratchFillPaint)
        scratchFillPaint.color = 0xFF80DEEA.toInt()
        canvas.drawCircle(x, floatY + r * 0.02f, 9f, scratchFillPaint)

        // 3. Cute face, expressive cyan eyes, and golden crescent tiara
        bossArmorPaint.color = if (isHit) Color.WHITE else 0xFFFFE0CC.toInt()
        canvas.drawCircle(x, floatY - r * 0.42f, r * 0.32f, bossArmorPaint)
        canvas.drawCircle(x, floatY - r * 0.42f, r * 0.32f, bossOutlinePaint)
        scratchFillPaint.color = 0xFF00BCD4.toInt()
        canvas.drawCircle(x + dir * 7f - 6f, floatY - r * 0.44f, 4.5f, scratchFillPaint)
        canvas.drawCircle(x + dir * 7f + 8f, floatY - r * 0.44f, 4.5f, scratchFillPaint)
        // Crescent tiara
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 4f
        tempRect.set(x - 16f, floatY - r * 0.86f, x + 16f, floatY - r * 0.58f)
        canvas.drawArc(tempRect, 15f, 150f, false, scratchStrokePaint)

        // 4. Weapon: Phase 4 Twin Lunar Daggers (+ visual Guard Stance aura!) vs Phase 1-3 Crystal Sniper Bow
        if (boss.phase == 4) {
            val isGuarding = !isStunned && !isFalling && boss.action == BossAction.PATROL && state.internal.sniperGuardOpenTimer <= 0f
            if (isGuarding) {
                // Crisp glowing cyan crossed-dagger Guard Stance shield in front of Selene!
                val gx = x + dir * r * 0.62f
                val gy = floatY + r * 0.04f
                scratchStrokePaint.color = Color.argb(190, 0, 229, 255)
                scratchStrokePaint.strokeWidth = 6f
                canvas.drawLine(gx - 22f, gy - 32f, gx + 22f, gy + 32f, scratchStrokePaint)
                canvas.drawLine(gx + 22f, gy - 32f, gx - 22f, gy + 32f, scratchStrokePaint)
                scratchStrokePaint.color = Color.argb(145, 224, 247, 250)
                scratchStrokePaint.strokeWidth = 3.5f
                tempRect.set(gx - 30f, gy - 44f, gx + 30f, gy + 44f)
                canvas.drawArc(tempRect, if (dir > 0f) -65f else 115f, 130f, false, scratchStrokePaint)
            } else {
                for (side in floatArrayOf(-1f, 1f)) {
                    val dx = x + side * r * 0.56f
                    val dy = floatY + r * 0.10f
                    scratchFillPaint.color = 0xFFE0F7FA.toInt()
                    tempPath.reset()
                    tempPath.moveTo(dx, dy - 8f)
                    tempPath.lineTo(dx + dir * 48f, dy - 16f)
                    tempPath.lineTo(dx + dir * 14f, dy + 8f)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                    scratchStrokePaint.color = 0xFF00E5FF.toInt()
                    scratchStrokePaint.strokeWidth = 3f
                    canvas.drawPath(tempPath, scratchStrokePaint)
                }
            }
        } else {
            canvas.save()
            canvas.translate(x + ca * 14f, floatY + sa * 14f)
            canvas.rotate((aim * 180.0 / kotlin.math.PI).toFloat())
            scratchStrokePaint.color = 0xFF80DEEA.toInt()
            scratchStrokePaint.strokeWidth = 6f
            tempRect.set(-16f, -44f, 38f, 44f)
            canvas.drawArc(tempRect, -75f, 150f, false, scratchStrokePaint)
            scratchStrokePaint.color = 0xFFF48FB1.toInt()
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(-4f, 0f, 52f, 0f, scratchStrokePaint)
            canvas.restore()
        }

        canvas.restore()

        val statusLabel = when (boss.phase) {
            1 -> if (state.internal.sniperParkourTimer > 0f) "FASE 1/4 • PARKOUR!" else "FASE 1/4 • CECCHINO"
            2 -> "FASE 2/4 • RIFLETTI ORO"
            3 -> "FASE 3/4 • RIFLESSI ${state.internal.sniperChaseReflects}/5"
            else -> if (state.internal.sniperGuardOpenTimer > 0f || isStunned) "FASE 4/4 • ESPOSTA!" else "FASE 4/4 • GUARDIA PUGNALI"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 52f, 162f + state.cameraY, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawVolcanicForgeBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val groundY = state.groundY

        // Subterranean volcanic foundry gradient
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(0xFF140706.toInt(), 0xFF280E0A.toInt(), 0xFF47160B.toInt(), 0xFF1E0805.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
        skyGradientPaint.shader = null

        // Giant slowly rotating background clockwork iron gears
        val gears = arrayOf(
            floatArrayOf(w * 0.16f, 430f, 130f, 14f),
            floatArrayOf(w * 0.84f, 470f, 145f, -11f),
            floatArrayOf(w * 0.50f, 340f, 110f, 18f)
        )
        for (g in gears) {
            canvas.save()
            canvas.translate(g[0], g[1])
            canvas.rotate(t * g[3])
            scratchStrokePaint.color = Color.argb(65, 141, 110, 99)
            scratchStrokePaint.strokeWidth = 18f
            canvas.drawCircle(0f, 0f, g[2], scratchStrokePaint)
            scratchStrokePaint.strokeWidth = 8f
            for (i in 0..7) {
                val a = (i * kotlin.math.PI / 4.0).toFloat()
                canvas.drawLine(cos(a) * (g[2] - 28f), sin(a) * (g[2] - 28f), cos(a) * (g[2] + 22f), sin(a) * (g[2] + 22f), scratchStrokePaint)
            }
            canvas.restore()
        }

        // Glowing magma waterfalls pouring behind stone foundry pillars
        for (px in floatArrayOf(w * 0.12f, w * 0.88f)) {
            scratchFillPaint.color = Color.argb(120, 255, 87, 34)
            canvas.drawRect(px - 22f, 220f, px + 22f, groundY, scratchFillPaint)
            scratchFillPaint.color = Color.argb(170, 255, 193, 7)
            canvas.drawRect(px - 8f, 220f, px + 8f, groundY, scratchFillPaint)
            // Dark basalt archway framing
            scratchFillPaint.color = 0xFF231411.toInt()
            canvas.drawRect(px - 46f, 180f, px - 22f, groundY, scratchFillPaint)
            canvas.drawRect(px + 22f, 180f, px + 46f, groundY, scratchFillPaint)
        }

        // Rising ambient volcanic embers
        for (i in 0..17) {
            val ex = ((i * 173f + t * (28f + (i % 4) * 14f)) % w)
            val ey = groundY - (((t * (95f + (i % 5) * 32f) + i * 110f)) % (groundY - 200f))
            val er = 3f + (i % 3) * 1.6f
            scratchFillPaint.color = if (i % 2 == 0) Color.argb(180, 255, 171, 64) else Color.argb(150, 255, 61, 0)
            canvas.drawCircle(ex, ey, er, scratchFillPaint)
        }

        // Floor Magma Surge Telegraph (warning lines rising before magma erupts!)
        if (state.internal.forgeLavaTelegraph > 0f) {
            val pulse = 0.5f + 0.5f * sin(t * 28f)
            scratchFillPaint.color = Color.argb((75 + pulse * 95).toInt(), 255, 109, 0)
            canvas.drawRect(0f, groundY - 26f, w, groundY + 12f, scratchFillPaint)
            scratchStrokePaint.color = Color.argb((160 + pulse * 95).toInt(), 255, 213, 79)
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(0f, groundY - 6f, w, groundY - 6f, scratchStrokePaint)
            drawCenteredBadge(canvas, "ATTENZIONE: COLATA DI MAGMA!", w * 0.5f, groundY - 58f, 0xFFFFAB40.toInt())
        }

        // Active Bubbling Magma Floor (Phase 1 periodic surge & Phase 2 permanent Magma Tide!)
        if (state.internal.forgeLavaActive > 0f) {
            val pulse = 0.5f + 0.5f * sin(t * 10f)
            scratchFillPaint.color = 0xFFE64A19.toInt()
            canvas.drawRect(0f, groundY - 18f, w, groundY + 46f, scratchFillPaint)
            scratchFillPaint.color = Color.argb((185 + pulse * 65).toInt(), 255, 171, 0)
            canvas.drawRect(0f, groundY - 16f, w, groundY - 4f, scratchFillPaint)
            // Animated lava bubbles along the surface
            for (i in 0..9) {
                val bx = (i * 105f + 42f + sin(t * 2f + i) * 16f)
                val br = 8f + 6f * (0.5f + 0.5f * sin(t * 7f + i * 1.4f))
                scratchFillPaint.color = 0xFFFFE57F.toInt()
                canvas.drawCircle(bx, groundY - 14f, br, scratchFillPaint)
            }
        }

        // Golden Seismic Leap / Anvil Smash Target Ring on floor
        if (state.internal.forgeTargetRingTimer > 0f) {
            val rx = state.internal.forgeTargetRingX
            val pulse = 0.5f + 0.5f * sin(t * 26f)
            scratchStrokePaint.color = Color.argb((165 + pulse * 90).toInt(), 255, 213, 79)
            scratchStrokePaint.strokeWidth = 5f
            tempRect.set(rx - 68f, groundY - 18f, rx + 68f, groundY + 14f)
            canvas.drawOval(tempRect, scratchStrokePaint)
            scratchFillPaint.color = Color.argb(85, 255, 61, 0)
            canvas.drawOval(tempRect, scratchFillPaint)
        }
    }

    private fun drawForgeMasterBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val dir = boss.facingDir.toFloat()
        val t = state.elapsedTime
        val isHit = boss.hitFlashTimer > 0f
        val isHurt = state.internal.forgeHurtTimer > 0f
        val isStunned = boss.isStunned
        val isStuck = state.internal.forgeHammerStuckTimer > 0f
        val isOverheated = state.internal.forgeOverheatTimer > 0f
        val hasMagmaArmor = state.internal.forgeArmorActive
        val isComet = state.internal.forgeCometTimer > 0f || boss.action == BossAction.TELEGRAPH_CHARGE
        val isPhase4 = boss.phase == 4

        val bobY = if (isStunned || isStuck) 12f else sin(t * 4.5f) * 5f
        val hurtShakeX = if (isHurt) sin(t * 68f) * 8f else 0f

        canvas.save()
        canvas.translate(x + hurtShakeX, y + bobY)

        // Blazing Comet Aura (Phase 3 dash / telegraph)
        if (isComet) {
            val pulse = 0.85f + 0.18f * sin(t * 32f)
            scratchFillPaint.color = Color.argb(120, 255, 109, 0)
            canvas.drawCircle(0f, 0f, r * 1.45f * pulse, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawCircle(0f, 0f, r * 1.28f * pulse, scratchStrokePaint)
        }

        // Phase 2 Incandescent Magma Armor Shield Ring
        if (hasMagmaArmor) {
            val pulse = 0.5f + 0.5f * sin(t * 14f)
            scratchFillPaint.color = Color.argb((70 + pulse * 40).toInt(), 255, 87, 34)
            canvas.drawCircle(0f, 0f, r * 1.32f, scratchFillPaint)
            scratchStrokePaint.color = Color.argb(230, 255, 171, 64)
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawCircle(0f, 0f, r * 1.24f, scratchStrokePaint)
        }

        // Flowing ember-ash blacksmith cloak
        scratchFillPaint.color = if (isHit) Color.WHITE else if (isPhase4) 0xFF8E1600.toInt() else 0xFF3E1C14.toInt()
        tempPath.reset()
        tempPath.moveTo(-dir * r * 0.25f, -r * 0.35f)
        tempPath.lineTo(-dir * r * 1.05f, r * 0.85f)
        tempPath.lineTo(dir * r * 0.45f, r * 0.85f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)

        // Forged obsidian-and-bronze armored torso
        scratchFillPaint.color = if (isHit) Color.WHITE else if (isPhase4) 0xFF2B1B17.toInt() else 0xFF372C2A.toInt()
        tempRect.set(-r * 0.62f, -r * 0.42f, r * 0.62f, r * 0.72f)
        canvas.drawRoundRect(tempRect, 20f, 20f, scratchFillPaint)
        scratchStrokePaint.color = if (isPhase4) 0xFFFF3D00.toInt() else 0xFFFF8F00.toInt()
        scratchStrokePaint.strokeWidth = 4.5f
        canvas.drawRoundRect(tempRect, 20f, 20f, scratchStrokePaint)

        // Glowing Furnace Chest Core
        val corePulse = 0.88f + 0.16f * sin(t * (if (isPhase4) 16f else 8f))
        scratchFillPaint.color = when {
            isStunned || isOverheated -> 0xFF00E5FF.toInt()
            isPhase4 -> 0xFFFF3D00.toInt()
            else -> 0xFFFFAB00.toInt()
        }
        canvas.drawCircle(0f, r * 0.10f, r * 0.26f * corePulse, scratchFillPaint)
        scratchFillPaint.color = 0xFFFFF8E1.toInt()
        canvas.drawCircle(0f, r * 0.10f, r * 0.12f, scratchFillPaint)

        // Heavy Forged Iron Pauldrons (shoulders)
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFF4E342E.toInt()
        canvas.drawCircle(-r * 0.60f, -r * 0.18f, r * 0.28f, scratchFillPaint)
        canvas.drawCircle(r * 0.60f, -r * 0.18f, r * 0.28f, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFB300.toInt()
        scratchStrokePaint.strokeWidth = 3.5f
        canvas.drawCircle(-r * 0.60f, -r * 0.18f, r * 0.28f, scratchStrokePaint)
        canvas.drawCircle(r * 0.60f, -r * 0.18f, r * 0.28f, scratchStrokePaint)

        // Horned Forge-Helm + Blazing Visor
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFF261C1A.toInt()
        canvas.drawCircle(0f, -r * 0.58f, r * 0.36f, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFA000.toInt()
        scratchStrokePaint.strokeWidth = 3.5f
        canvas.drawCircle(0f, -r * 0.58f, r * 0.36f, scratchStrokePaint)
        // Twin anvil horns on helm
        scratchFillPaint.color = 0xFFFFB300.toInt()
        for (s in floatArrayOf(-1f, 1f)) {
            tempPath.reset()
            tempPath.moveTo(s * r * 0.26f, -r * 0.78f)
            tempPath.lineTo(s * r * 0.56f, -r * 1.10f)
            tempPath.lineTo(s * r * 0.36f, -r * 0.62f)
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)
        }
        // Glowing visor slit
        scratchFillPaint.color = if (isStunned) 0xFF80DEEA.toInt() else 0xFFFFEA00.toInt()
        tempRect.set(-r * 0.22f + dir * 6f, -r * 0.64f, r * 0.22f + dir * 6f, -r * 0.50f)
        canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)

        // Colossal Molten Warhammer (or Twin Hammers in Phase 4!)
        if (isStuck) {
            // Hammer plunged straight down into the forge floor!
            scratchFillPaint.color = 0xFF5D4037.toInt()
            canvas.drawRect(dir * r * 0.36f - 6f, -r * 0.2f, dir * r * 0.36f + 6f, r * 0.85f, scratchFillPaint)
            scratchFillPaint.color = 0xFFFF6D00.toInt()
            tempRect.set(dir * r * 0.36f - 32f, r * 0.45f, dir * r * 0.36f + 32f, r * 0.92f)
            canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFFE57F.toInt()
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
        } else {
            val swingDeg = when (boss.action) {
                BossAction.TELEGRAPH_SHOCKWAVE, BossAction.TELEGRAPH_DIVE, BossAction.TELEGRAPH_VOLLEY -> -48f * dir
                BossAction.TELEGRAPH_PILLARS -> (t * 540f) % 360f
                else -> sin(t * 4f) * 10f
            }
            val handOffsets = if (isPhase4) floatArrayOf(dir * r * 0.72f, -dir * r * 0.68f) else floatArrayOf(dir * r * 0.74f)
            for (hx in handOffsets) {
                canvas.save()
                canvas.translate(hx, r * 0.05f)
                canvas.rotate(swingDeg)
                scratchFillPaint.color = 0xFF5D4037.toInt()
                tempRect.set(-6f, -r * 0.78f, 6f, r * 0.42f)
                canvas.drawRoundRect(tempRect, 4f, 4f, scratchFillPaint)
                scratchFillPaint.color = if (isPhase4) 0xFFFF3D00.toInt() else 0xFFFF6D00.toInt()
                tempRect.set(-34f, -r * 0.96f, 34f, -r * 0.46f)
                canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
                scratchStrokePaint.color = 0xFFFFD54F.toInt()
                scratchStrokePaint.strokeWidth = 3.5f
                canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
                canvas.restore()
            }
        }

        // Steam clouds rising when Overheated or Stunned
        if (isOverheated || isStunned) {
            for (i in 0..3) {
                val sx = (i - 1.5f) * 26f + sin(t * 8f + i) * 8f
                val sy = -r * 0.95f - ((t * 75f + i * 22f) % 55f)
                scratchFillPaint.color = Color.argb(155, 224, 247, 250)
                canvas.drawCircle(sx, sy, 12f, scratchFillPaint)
            }
        }

        canvas.restore()

        // Contextual status callout badge above Efesto
        when {
            isStunned -> drawCenteredBadge(canvas, "STORDITO! (x1.5)", x, y - r - 28f, 0xFF00E5FF.toInt())
            isStuck -> drawCenteredBadge(canvas, "MARTELLO INCASTRATO! (x1.5)", x, y - r - 28f, 0xFFFFD54F.toInt())
            isOverheated -> drawCenteredBadge(canvas, "SURRISCALDATO! (x1.5)", x, y - r - 28f, 0xFF80DEEA.toInt())
            hasMagmaArmor -> drawCenteredBadge(canvas, "ROMPI LE ${state.internal.forgeValvesRemaining} VALVOLE!", x, y - r - 28f, 0xFF00E5FF.toInt())
        }

        val statusLabel = when (boss.phase) {
            1 -> "FASE 1/4 • FORGIA BOLLENTE"
            2 -> if (hasMagmaArmor) "FASE 2/4 • VALVOLE (${state.internal.forgeValvesRemaining}/2)" else "FASE 2/4 • ARMATURA ROTTA!"
            3 -> "FASE 3/4 • RIFLETTI IL NUCLEO"
            else -> "FASE 4/4 • CUORE DELLA FORGIA"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawSigridBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val groundY = state.groundY
        val phase = state.boss.phase

        when (phase) {
            1 -> {
                // Phase 1: Warm Flemish Bistro Kitchen (cream/terracotta wall, hanging copper pans, cozy tiles!)
                skyGradientPaint.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(0xFF3E2723.toInt(), 0xFF5D4037.toInt(), 0xFF8D6E63.toInt(), 0xFF3E2723.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
                skyGradientPaint.shader = null
                // Hanging copper pan rack across upper kitchen
                scratchStrokePaint.color = 0xFFFFB300.toInt()
                scratchStrokePaint.strokeWidth = 6f
                canvas.drawLine(110f, 265f, w - 110f, 265f, scratchStrokePaint)
                for (i in 0..4) {
                    val px = 180f + i * 160f
                    val sway = sin(t * 2.2f + i) * 5f
                    scratchStrokePaint.color = 0xFFFFCA28.toInt()
                    scratchStrokePaint.strokeWidth = 3f
                    canvas.drawLine(px, 265f, px + sway, 325f, scratchStrokePaint)
                    scratchFillPaint.color = 0xFFD87A3A.toInt()
                    canvas.drawCircle(px + sway, 355f, 30f, scratchFillPaint)
                    scratchFillPaint.color = 0xFFFFCC80.toInt()
                    canvas.drawCircle(px + sway - 8f, 347f, 10f, scratchFillPaint)
                }
                // Warm rising kitchen steam wisps
                for (i in 0..11) {
                    val sx = (i * 93f + 45f) % w
                    val sy = groundY - (((t * 58f + i * 95f)) % 640f)
                    scratchFillPaint.color = Color.argb(60, 255, 248, 225)
                    canvas.drawCircle(sx + sin(t * 2f + i) * 14f, sy, 16f, scratchFillPaint)
                }
            }
            2 -> {
                // Phase 2: Main Stage Belgian Festival Night (strobe spotlight beams + confetti!)
                skyGradientPaint.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(0xFF0A0618.toInt(), 0xFF1A0B3B.toInt(), 0xFF311B62.toInt(), 0xFF120826.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
                skyGradientPaint.shader = null
                // Sweeping neon stage spotlights
                val beamColors = intArrayOf(
                    Color.argb(72, 0, 229, 255),
                    Color.argb(72, 224, 64, 251),
                    Color.argb(72, 255, 234, 0)
                )
                for (i in 0..2) {
                    val topX = w * (0.20f + i * 0.30f)
                    val botX = w * 0.5f + sin(t * (1.8f + i * 0.6f) + i * 2f) * 340f
                    scratchFillPaint.color = beamColors[i]
                    tempPath.reset()
                    tempPath.moveTo(topX - 18f, 180f)
                    tempPath.lineTo(topX + 18f, 180f)
                    tempPath.lineTo(botX + 120f, groundY)
                    tempPath.lineTo(botX - 120f, groundY)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                }
                // Falling festival confetti!
                val confColors = intArrayOf(0xFFFF4081.toInt(), 0xFF00E5FF.toInt(), 0xFFFFEA00.toInt(), 0xFF69F0AE.toInt())
                for (i in 0..21) {
                    val cx = ((i * 137f + sin(t * 2.5f + i) * 32f) % w + w) % w
                    val cy = (210f + ((t * (110f + (i % 4) * 28f) + i * 77f) % (groundY - 220f)))
                    scratchFillPaint.color = confColors[i % confColors.size]
                    canvas.drawRect(cx - 5f, cy - 3f, cx + 5f, cy + 3f, scratchFillPaint)
                }
            }
            3 -> {
                // Phase 3: Crisp Alpine Ski Slalom (snowy mountain peaks, pine silhouettes, falling snow!)
                skyGradientPaint.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(0xFF0D2745.toInt(), 0xFF194B7A.toInt(), 0xFF4A90C2.toInt(), 0xFFB3E5FC.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
                skyGradientPaint.shader = null
                // Snow-capped Alpine peaks
                val peaks = arrayOf(
                    floatArrayOf(180f, 470f, 260f),
                    floatArrayOf(520f, 380f, 320f),
                    floatArrayOf(840f, 450f, 260f)
                )
                for (pk in peaks) {
                    scratchFillPaint.color = 0xFF285880.toInt()
                    tempPath.reset()
                    tempPath.moveTo(pk[0], pk[1])
                    tempPath.lineTo(pk[0] + pk[2], groundY)
                    tempPath.lineTo(pk[0] - pk[2], groundY)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                    // Bright snow cap
                    scratchFillPaint.color = 0xFFE1F5FE.toInt()
                    tempPath.reset()
                    tempPath.moveTo(pk[0], pk[1])
                    tempPath.lineTo(pk[0] + pk[2] * 0.34f, pk[1] + (groundY - pk[1]) * 0.34f)
                    tempPath.lineTo(pk[0] - pk[2] * 0.34f, pk[1] + (groundY - pk[1]) * 0.34f)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                }
                // Falling alpine snowflakes
                for (i in 0..23) {
                    val sx = ((i * 119f + t * 48f + sin(t * 2f + i) * 20f) % w + w) % w
                    val sy = 200f + ((t * (120f + (i % 5) * 24f) + i * 64f) % (groundY - 210f))
                    scratchFillPaint.color = Color.argb(215, 255, 255, 255)
                    canvas.drawCircle(sx, sy, 3.2f + (i % 3) * 1.3f, scratchFillPaint)
                }
            }
            else -> {
                // Phase 4: Afterparty Sunset over Alpine Festival!
                skyGradientPaint.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(0xFF1A0D33.toInt(), 0xFF6A1B4D.toInt(), 0xFFD84315.toInt(), 0xFFFFB300.toInt()),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
                skyGradientPaint.shader = null
                // Glowing golden sunset sun behind the horizon
                scratchFillPaint.color = Color.argb(180, 255, 238, 88)
                canvas.drawCircle(w * 0.5f, groundY - 290f, 115f, scratchFillPaint)
                // String of warm festival fairy lights across the sky
                scratchStrokePaint.color = Color.argb(140, 255, 213, 79)
                scratchStrokePaint.strokeWidth = 3f
                canvas.drawLine(40f, 250f, w - 40f, 250f, scratchStrokePaint)
                for (i in 0..8) {
                    val lx = 90f + i * 102f
                    val glow = 0.65f + 0.35f * sin(t * 8f + i * 0.9f)
                    scratchFillPaint.color = if (i % 2 == 0) Color.argb((255 * glow).toInt(), 255, 234, 0) else Color.argb((255 * glow).toInt(), 255, 64, 129)
                    canvas.drawCircle(lx, 258f, 8f, scratchFillPaint)
                }
            }
        }
    }

    private fun drawSigridBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val dir = boss.facingDir.toFloat()
        val t = state.elapsedTime
        val phase = boss.phase
        val isHit = boss.hitFlashTimer > 0f
        val isHurt = state.internal.sigridHurtTimer > 0f
        val isStunned = boss.isStunned
        val isTired = state.internal.sigridTiredTimer > 0f
        val hasFestivalShield = state.internal.sigridFestivalShield
        val isSlalom = state.internal.sigridSlalomTimer > 0f

        val bobY = if (isStunned || isTired) 10f else sin(t * 7f) * 5f
        val hurtShakeX = if (isHurt) sin(t * 68f) * 8f else 0f

        canvas.save()
        canvas.translate(x + hurtShakeX, y + bobY)

        // Phase 2 Neon Festival Shield aura while DJ Speakers are active
        if (hasFestivalShield) {
            val beat = 0.5f + 0.5f * sin(t * 16f)
            scratchFillPaint.color = Color.argb((65 + beat * 45).toInt(), 224, 64, 251)
            canvas.drawCircle(0f, 0f, r * 1.28f, scratchFillPaint)
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 5f
            canvas.drawCircle(0f, 0f, r * 1.22f, scratchStrokePaint)
        }

        // Phase 3 Ski Slalom snow-spray trail
        if (isSlalom) {
            scratchStrokePaint.color = 0xFF80DEEA.toInt()
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawCircle(0f, 0f, r * 1.15f, scratchStrokePaint)
        }

        // Long flowing golden blonde hair (ponytail + back locks!)
        val hairWave = sin(t * 9f) * 8f
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFFFD54F.toInt()
        tempPath.reset()
        tempPath.moveTo(-dir * r * 0.10f, -r * 0.72f)
        tempPath.lineTo(-dir * r * 0.88f, -r * 0.25f + hairWave)
        tempPath.lineTo(-dir * r * 0.72f, r * 0.32f + hairWave)
        tempPath.lineTo(-dir * r * 0.16f, -r * 0.10f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)

        // Slim, athletic legs + Phase 3 Skis!
        scratchStrokePaint.color = if (isHit) Color.WHITE else if (phase == 3) 0xFF1565C0.toInt() else 0xFF263238.toInt()
        scratchStrokePaint.strokeWidth = 11f
        val stride = if (isStunned || isTired) 6f else sin(t * 12f) * 14f
        canvas.drawLine(-10f, r * 0.34f, -14f - stride, r * 0.86f, scratchStrokePaint)
        canvas.drawLine(10f, r * 0.34f, 14f + stride, r * 0.86f, scratchStrokePaint)
        if (phase == 3) {
            // Sleek Alpine Skis under her boots!
            scratchStrokePaint.color = 0xFFFF4081.toInt()
            scratchStrokePaint.strokeWidth = 7f
            canvas.drawLine(-r * 0.72f, r * 0.88f, r * 0.78f, r * 0.84f, scratchStrokePaint)
        }

        // Slim athletic torso (outfit evolves per phase!)
        val outfitColor = when {
            isHit -> Color.WHITE
            phase == 1 -> 0xFFD84315.toInt() // Warm bistro sweater
            phase == 2 -> 0xFFAB47BC.toInt() // Neon festival top
            phase == 3 -> 0xFF00ACC1.toInt() // Alpine ski jacket
            else -> 0xFFFF7043.toInt()       // Athletic sunset sprint top
        }
        scratchFillPaint.color = outfitColor
        tempRect.set(-r * 0.34f, -r * 0.34f, r * 0.34f, r * 0.42f)
        canvas.drawRoundRect(tempRect, 16f, 16f, scratchFillPaint)

        // Phase 1 white Flemish chef apron!
        if (phase == 1 && !isHit) {
            scratchFillPaint.color = 0xFFFFFDE7.toInt()
            tempRect.set(-r * 0.24f, -r * 0.14f, r * 0.24f, r * 0.42f)
            canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
        }

        // Head + bright blonde bangs
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFFFE0BD.toInt()
        canvas.drawCircle(0f, -r * 0.58f, r * 0.31f, scratchFillPaint)
        // Blonde crown hair
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFFFCA28.toInt()
        tempRect.set(-r * 0.33f, -r * 0.90f, r * 0.33f, -r * 0.56f)
        canvas.drawArc(tempRect, 180f, 180f, true, scratchFillPaint)

        // Phase-specific eyewear / expression!
        when {
            isStunned -> {
                drawXEyes(canvas, dir * 5f, -r * 0.58f, 8f, 3.5f)
            }
            phase == 2 -> {
                // Neon Festival Sunglasses!
                scratchFillPaint.color = 0xFF00E5FF.toInt()
                tempRect.set(-r * 0.24f + dir * 5f, -r * 0.66f, r * 0.24f + dir * 5f, -r * 0.52f)
                canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)
                scratchStrokePaint.color = 0xFFE040FB.toInt()
                scratchStrokePaint.strokeWidth = 3f
                canvas.drawRoundRect(tempRect, 6f, 6f, scratchStrokePaint)
            }
            phase == 3 -> {
                // Reflective Alpine Ski Goggles!
                scratchFillPaint.color = 0xFFFFAB00.toInt()
                tempRect.set(-r * 0.25f + dir * 5f, -r * 0.67f, r * 0.25f + dir * 5f, -r * 0.51f)
                canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
                scratchStrokePaint.color = Color.WHITE
                scratchStrokePaint.strokeWidth = 3f
                canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
            }
            else -> {
                // Bright expressive eyes + open shouting mouth when talking loud!
                scratchFillPaint.color = 0xFF1565C0.toInt()
                canvas.drawCircle(-9f + dir * 5f, -r * 0.60f, 4.5f, scratchFillPaint)
                canvas.drawCircle(9f + dir * 5f, -r * 0.60f, 4.5f, scratchFillPaint)
            }
        }
        // Wide expressive mouth when shouting loudly!
        if (state.internal.sigridShoutTimer > 0f && !isStunned) {
            scratchFillPaint.color = 0xFFC62828.toInt()
            canvas.drawCircle(dir * 6f, -r * 0.42f, 7.5f, scratchFillPaint)
        }

        // Phase 1 Frying Pan / Phase 3 Ski Poles in hand!
        if (phase == 1) {
            scratchStrokePaint.color = 0xFF37474F.toInt()
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawLine(dir * r * 0.34f, 0f, dir * r * 0.78f, -r * 0.12f, scratchStrokePaint)
            scratchFillPaint.color = 0xFF263238.toInt()
            canvas.drawCircle(dir * r * 0.86f, -r * 0.14f, 18f, scratchFillPaint)
        } else if (phase == 3) {
            scratchStrokePaint.color = 0xFFE0F7FA.toInt()
            scratchStrokePaint.strokeWidth = 4.5f
            canvas.drawLine(dir * r * 0.34f, -4f, dir * r * 0.64f, r * 0.82f, scratchStrokePaint)
            canvas.drawLine(-dir * r * 0.34f, -4f, -dir * r * 0.56f, r * 0.82f, scratchStrokePaint)
        }

        canvas.restore()

        // Loud Speech Bubble above Sigrid whenever she shouts or escapes ("OK, I GO TO BED!")!
        if (state.internal.sigridShoutTimer > 0f && state.internal.sigridShoutText.isNotEmpty()) {
            drawCenteredBadge(canvas, "\"${state.internal.sigridShoutText}\"", x, y - r - 64f, 0xFFFFD54F.toInt())
        }

        // Contextual status badge
        val isMuse = state.level.enableSigridMuse
        when {
            isStunned -> drawCenteredBadge(canvas, "STORDITA! (x1.5)", x, y - r - 28f, 0xFF00E5FF.toInt())
            isTired -> drawCenteredBadge(canvas, if (isMuse) "SBADIGLIO! (x1.5)" else "SENZA FIATO! (x1.5)", x, y - r - 28f, 0xFF69F0AE.toInt())
            hasFestivalShield -> drawCenteredBadge(
                canvas,
                if (isMuse) "STACCA I ${state.internal.sigridSpeakersRemaining} AMP MUSE!" else "SPEGNI LE ${state.internal.sigridSpeakersRemaining} CASSE DJ!",
                x,
                y - r - 28f,
                if (isMuse) 0xFF00E5FF.toInt() else 0xFFE040FB.toInt()
            )
        }

        val statusLabel = if (isMuse) {
            when (phase) {
                1 -> "FASE 1/4 • HYSTERIA"
                2 -> if (hasFestivalShield) "FASE 2/4 • PLUG IN BABY (${state.internal.sigridSpeakersRemaining}/2 AMP)" else "FASE 2/4 • AMP STACCATI!"
                3 -> "FASE 3/4 • KNIGHTS OF CYDONIA"
                else -> "FASE 4/4 • ENCORE: GO TO BED!"
            }
        } else {
            when (phase) {
                1 -> "FASE 1/4 • CUCINA FIAMMINGA"
                2 -> if (hasFestivalShield) "FASE 2/4 • CASSE DJ (${state.internal.sigridSpeakersRemaining}/2)" else "FASE 2/4 • BEAT INTERROTTO!"
                3 -> "FASE 3/4 • DISCESA SUGLI SCI"
                else -> "FASE 4/4 • AFTERPARTY SPRINT"
            }
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawSigridMuseConcertBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val phase = state.boss.phase
        val groundY = state.groundY

        // 1. Stadium night sky gradient shifting with Muse setlist phase!
        val skyColors = when (phase) {
            1 -> intArrayOf(0xFF08041A.toInt(), 0xFF1A0A3A.toInt(), 0xFF3A0E5C.toInt(), 0xFF120824.toInt()) // Hysteria deep violet
            2 -> intArrayOf(0xFF040B1E.toInt(), 0xFF0B2447.toInt(), 0xFF1E1348.toInt(), 0xFF0A0D20.toInt()) // Plug In Baby electric cyan
            3 -> intArrayOf(0xFF14051A.toInt(), 0xFF3E092C.toInt(), 0xFF5A1628.toInt(), 0xFF140718.toInt()) // Knights of Cydonia crimson/space
            else -> intArrayOf(0xFF1A1E30.toInt(), 0xFF2B314A.toInt(), 0xFF3C4360.toInt(), 0xFF1A1D2E.toInt()) // Encore stadium house lights!
        }
        skyGradientPaint.shader = LinearGradient(0f, 0f, 0f, h, skyColors, null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)

        // 2. Massive Muse Stadium Stage Truss Arch!
        scratchStrokePaint.color = 0xFF37474F.toInt()
        scratchStrokePaint.strokeWidth = 14f
        canvas.drawLine(70f, 220f, w - 70f, 220f, scratchStrokePaint)
        canvas.drawLine(70f, 220f, 70f, groundY, scratchStrokePaint)
        canvas.drawLine(w - 70f, 220f, w - 70f, groundY, scratchStrokePaint)

        // 3. Sweeping Concert Laser Beams from the overhead truss!
        val laserPalette = when (phase) {
            1 -> intArrayOf(0xFFE040FB.toInt(), 0xFF00E5FF.toInt(), 0xFFFF4081.toInt())
            2 -> intArrayOf(0xFF00E5FF.toInt(), 0xFF69F0AE.toInt(), 0xFF7C4DFF.toInt())
            3 -> intArrayOf(0xFFFF1744.toInt(), 0xFFFFEA00.toInt(), 0xFFE040FB.toInt())
            else -> intArrayOf(0xFFFFFFFF.toInt(), 0xFFFFF59D.toInt(), 0xFFB3E5FC.toInt())
        }
        for (i in 0 until 6) {
            val sx = 140f + i * 144f
            val sweep = sin(t * (1.8f + (i % 3) * 0.55f) + i * 1.1f) * 320f
            val col = laserPalette[i % laserPalette.size]
            scratchStrokePaint.color = Color.argb(65, (col ushr 16) and 0xFF, (col ushr 8) and 0xFF, col and 0xFF)
            scratchStrokePaint.strokeWidth = 22f
            canvas.drawLine(sx, 224f, sx + sweep, groundY, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb(145, (col ushr 16) and 0xFF, (col ushr 8) and 0xFF, col and 0xFF)
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(sx, 224f, sx + sweep, groundY, scratchStrokePaint)
            // Truss spotlight bulb
            scratchFillPaint.color = Color.WHITE
            canvas.drawCircle(sx, 224f, 8f, scratchFillPaint)
        }

        // 4. Giant Center LED Jumbo-Tron with "MUSE" logo + Live 12-Bar Audio Equalizer!
        val screenL = w * 0.24f
        val screenR = w * 0.76f
        val screenT = 270f
        val screenB = 515f
        tempRect.set(screenL, screenT, screenR, screenB)
        scratchFillPaint.color = 0xFF090B16.toInt()
        canvas.drawRoundRect(tempRect, 18f, 18f, scratchFillPaint)
        scratchStrokePaint.color = laserPalette[0]
        scratchStrokePaint.strokeWidth = 5f
        canvas.drawRoundRect(tempRect, 18f, 18f, scratchStrokePaint)

        // Animated 12-bar concert equalizer inside LED screen
        val eqCount = 12
        val barW = (screenR - screenL - 48f) / eqCount
        for (i in 0 until eqCount) {
            val amp = 0.25f + 0.75f * abs(sin(t * (6.5f + i * 0.7f) + i * 0.9f))
            val barH = 26f + amp * 125f
            val bx0 = screenL + 24f + i * barW + 4f
            val bx1 = bx0 + barW - 8f
            val c = laserPalette[i % laserPalette.size]
            scratchFillPaint.color = Color.argb(155, (c ushr 16) and 0xFF, (c ushr 8) and 0xFF, c and 0xFF)
            canvas.drawRect(bx0, screenB - 18f - barH, bx1, screenB - 18f, scratchFillPaint)
        }

        // Bold "MUSE" concert banner centered on the jumbo-tron!
        drawCenteredBadge(canvas, "M U S E   L I V E", w * 0.5f, screenT + 56f, Color.WHITE)
        val songTitle = when (phase) {
            1 -> "♪ HYSTERIA ♪"
            2 -> "♪ PLUG IN BABY ♪"
            3 -> "♪ KNIGHTS OF CYDONIA ♪"
            else -> "♪ ENCORE • LIGHTS ON ♪"
        }
        drawCenteredBadge(canvas, songTitle, w * 0.5f, screenT + 102f, laserPalette[1])

        // 5. Cheering Stadium Crowd Silhouettes & Waving Smartphone Flashlights near stage pit!
        scratchFillPaint.color = 0xFF0B0714.toInt()
        canvas.drawRect(0f, groundY - 76f, w, groundY, scratchFillPaint)
        for (i in 0 until 24) {
            val cx = 24f + i * 42f
            val bob = sin(t * 7.5f + i * 0.8f) * 6f
            scratchFillPaint.color = 0xFF150E24.toInt()
            canvas.drawCircle(cx, groundY - 54f + bob, 16f, scratchFillPaint)
            // Smartphone flashlight held up in the crowd!
            if ((i % 3) == 0) {
                val sway = cos(t * 3.2f + i) * 8f
                val glow = 0.55f + 0.45f * sin(t * 10f + i * 1.7f)
                scratchFillPaint.color = Color.argb((110 + glow * 130).toInt(), 255, 255, 220)
                canvas.drawCircle(cx + sway, groundY - 82f + bob, 5f + glow * 3f, scratchFillPaint)
            }
        }
    }

    // ==================== LEVEL 40: CATTEDRALE DELL'AURORA (DELUXE VISUALS) ====================

    private fun drawAuroraCathedralBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val phase = state.boss.phase
        val groundY = state.groundY

        // 1. Deep Arctic Celestial Sky Gradient evolving across the 3 movements!
        val skyColors = when (phase) {
            1 -> intArrayOf(0xFF030714.toInt(), 0xFF071B2E.toInt(), 0xFF0B3242.toInt(), 0xFF091526.toInt())
            2 -> intArrayOf(0xFF04061A.toInt(), 0xFF0C184A.toInt(), 0xFF1A1E5A.toInt(), 0xFF0A0D28.toInt())
            else -> intArrayOf(0xFF100314.toInt(), 0xFF2D0A2A.toInt(), 0xFF471235.toInt(), 0xFF14071A.toInt())
        }
        skyGradientPaint.shader = LinearGradient(0f, 0f, 0f, h, skyColors, null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)

        // 2. Multi-Depth Twinkling Starfield (36 stars)
        for (i in 0 until 36) {
            val sx = ((i * 197 + 73) % 960 + 20).toFloat()
            val sy = ((i * 131 + 41) % 720 + 60).toFloat()
            val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(t * (2.2f + (i % 5) * 0.8f) + i * 1.7f))
            val r = if (i % 5 == 0) 3.4f else if (i % 2 == 0) 2.2f else 1.4f
            scratchFillPaint.color = Color.argb((twinkle * 230).toInt(), 220, 245, 255)
            canvas.drawCircle(sx, sy, r, scratchFillPaint)
        }

        // 3. Real-Time Flowing 3-Layer Aurora Borealis Ribbons!
        val auroraColors = when (phase) {
            1 -> intArrayOf(0xFF00E676.toInt(), 0xFF00E5FF.toInt(), 0xFF7C4DFF.toInt())
            2 -> intArrayOf(0xFF00E5FF.toInt(), 0xFF69F0AE.toInt(), 0xFFE040FB.toInt())
            else -> intArrayOf(0xFFFF4081.toInt(), 0xFFFFD54F.toInt(), 0xFFD500F9.toInt())
        }
        for (band in 0 until 3) {
            val baseY = 235f + band * 95f
            val col = auroraColors[band]
            val cr = (col ushr 16) and 0xFF
            val cg = (col ushr 8) and 0xFF
            val cb = col and 0xFF

            tempPath.reset()
            tempPath.moveTo(0f, baseY + 120f)
            val steps = 14
            for (s in 0..steps) {
                val px = (w * s) / steps
                val wave = sin(t * (0.9f + band * 0.25f) + s * 0.55f + band * 1.8f) * 48f +
                    cos(t * 0.6f + s * 0.9f) * 20f
                tempPath.lineTo(px, baseY + wave)
            }
            for (s in steps downTo 0) {
                val px = (w * s) / steps
                val wave = sin(t * (0.9f + band * 0.25f) + s * 0.55f + band * 1.8f) * 48f + 92f
                tempPath.lineTo(px, baseY + wave)
            }
            tempPath.close()
            scratchFillPaint.color = Color.argb(46 + band * 10, cr, cg, cb)
            canvas.drawPath(tempPath, scratchFillPaint)

            // Crisp luminous upper edge of each aurora curtain
            scratchStrokePaint.color = Color.argb(120, cr, cg, cb)
            scratchStrokePaint.strokeWidth = 3.5f
            for (s in 0 until steps) {
                val x0 = (w * s) / steps
                val x1 = (w * (s + 1)) / steps
                val y0 = baseY + sin(t * (0.9f + band * 0.25f) + s * 0.55f + band * 1.8f) * 48f + cos(t * 0.6f + s * 0.9f) * 20f
                val y1 = baseY + sin(t * (0.9f + band * 0.25f) + (s + 1) * 0.55f + band * 1.8f) * 48f + cos(t * 0.6f + (s + 1) * 0.9f) * 20f
                canvas.drawLine(x0, y0, x1, y1, scratchStrokePaint)
            }
        }

        // 4. Monumental Rotating Gothic Rose Window + Volumetric God-Rays!
        val roseX = w * 0.50f
        val roseY = 470f
        val roseR = 205f
        val rot = t * (if (phase == 3) 0.35f else 0.16f)

        // Diagonal Volumetric God-Rays streaming from the Rose Window to the marble floor
        for (g in -2..2) {
            val rayX0 = roseX + g * 55f
            val rayX1 = roseX + g * 185f + sin(t * 0.7f + g) * 22f
            val c = auroraColors[(g + 2) % 3]
            scratchStrokePaint.color = Color.argb(28, (c ushr 16) and 0xFF, (c ushr 8) and 0xFF, c and 0xFF)
            scratchStrokePaint.strokeWidth = 78f
            canvas.drawLine(rayX0, roseY, rayX1, groundY, scratchStrokePaint)
        }

        // Rose Window outer stone frame & stained-glass aura
        scratchFillPaint.color = Color.argb(115, 10, 16, 36)
        canvas.drawCircle(roseX, roseY, roseR + 12f, scratchFillPaint)
        for (i in 0 until 12) {
            val ang = rot + (i * kotlin.math.PI.toFloat() * 2f) / 12f
            val px = roseX + cos(ang) * (roseR * 0.62f)
            val py = roseY + sin(ang) * (roseR * 0.62f)
            val c = auroraColors[i % 3]
            scratchFillPaint.color = Color.argb(72, (c ushr 16) and 0xFF, (c ushr 8) and 0xFF, c and 0xFF)
            canvas.drawCircle(px, py, 44f, scratchFillPaint)
            scratchStrokePaint.color = Color.argb(165, 255, 232, 160)
            scratchStrokePaint.strokeWidth = 2.5f
            canvas.drawLine(roseX, roseY, roseX + cos(ang) * roseR, roseY + sin(ang) * roseR, scratchStrokePaint)
        }
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 6f
        canvas.drawCircle(roseX, roseY, roseR, scratchStrokePaint)
        scratchStrokePaint.color = Color.argb(170, 224, 247, 250)
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawCircle(roseX, roseY, roseR * 0.56f, scratchStrokePaint)
        scratchFillPaint.color = Color.argb(180, 255, 245, 200)
        canvas.drawCircle(roseX, roseY, 22f + sin(t * 4f) * 3f, scratchFillPaint)

        // 5. Gothic Cathedral Pillars + Pointed Arch + Animated Sacred Braziers!
        scratchFillPaint.color = 0xFF0E1426.toInt()
        canvas.drawRect(0f, 180f, 82f, groundY, scratchFillPaint)
        canvas.drawRect(w - 82f, 180f, w, groundY, scratchFillPaint)
        scratchStrokePaint.color = Color.argb(135, 167, 255, 235)
        scratchStrokePaint.strokeWidth = 3.5f
        canvas.drawLine(82f, 180f, 82f, groundY, scratchStrokePaint)
        canvas.drawLine(w - 82f, 180f, w - 82f, groundY, scratchStrokePaint)

        // Animated Sacred Braziers on left and right pillars
        for (bx in floatArrayOf(118f, w - 118f)) {
            val by = groundY - 54f
            scratchFillPaint.color = 0xFF263238.toInt()
            tempRect.set(bx - 22f, by, bx + 22f, groundY)
            canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)
            val flicker = sin(t * 17f + bx) * 6f
            val fCol = auroraColors[0]
            scratchFillPaint.color = Color.argb(130, (fCol ushr 16) and 0xFF, (fCol ushr 8) and 0xFF, fCol and 0xFF)
            canvas.drawCircle(bx, by - 14f, 24f + flicker * 0.4f, scratchFillPaint)
            scratchFillPaint.color = Color.argb(215, 255, 245, 180)
            canvas.drawCircle(bx, by - 10f + flicker * 0.25f, 12f, scratchFillPaint)
        }

        // 6. Mirrored Marble Floor Reflection Strip (reflects Aurora & Seraphina!)
        val refCol = auroraColors[0]
        scratchFillPaint.color = Color.argb(38, (refCol ushr 16) and 0xFF, (refCol ushr 8) and 0xFF, refCol and 0xFF)
        canvas.drawRect(0f, groundY - 18f, w, groundY, scratchFillPaint)
        scratchFillPaint.color = Color.argb(65, (refCol ushr 16) and 0xFF, (refCol ushr 8) and 0xFF, refCol and 0xFF)
        canvas.drawCircle(state.boss.x, groundY - 6f, 68f, scratchFillPaint)

        // 7. Drifting Celestial Light Petals / Starlight Snow (parallax)
        for (i in 0 until 22) {
            val px = ((i * 97f + t * (18f + (i % 4) * 11f)) % w)
            val py = ((i * 149f + t * (26f + (i % 3) * 14f)) % (groundY - 160f)) + 160f
            val c = auroraColors[i % 3]
            scratchFillPaint.color = Color.argb(150, (c ushr 16) and 0xFF, (c ushr 8) and 0xFF, c and 0xFF)
            canvas.drawCircle(px, py, 3.2f + (i % 3) * 1.1f, scratchFillPaint)
        }
    }

    private fun drawAuroraValkyrieBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val t = state.elapsedTime
        val phase = boss.phase
        val isHit = boss.hitFlashTimer > 0f
        val isStunned = boss.isStunned
        val isTired = state.internal.sigridTiredTimer > 0f
        val hasShield = state.internal.sigridFestivalShield
        val isDashing = state.internal.sigridSlalomTimer > 0f

        val primaryColor = when (phase) {
            1 -> 0xFF69F0AE.toInt() // Emerald Aurora
            2 -> 0xFF00E5FF.toInt() // Electric Prism Cyan
            else -> 0xFFFF4081.toInt() // Celestial Crimson Apotheosis
        }
        val secondaryColor = when (phase) {
            1 -> 0xFF00E5FF.toInt()
            2 -> 0xFFE040FB.toInt()
            else -> 0xFFFFD54F.toInt()
        }

        // 1. Afterimage Ghost Trails during Valkyrie Comet Dash!
        if (isDashing) {
            val dir = if (boss.velocityX >= 0f) 1f else -1f
            for (g in 1..3) {
                val gx = x - dir * g * 34f
                val alpha = 120 - g * 30
                scratchFillPaint.color = Color.argb(alpha, (primaryColor ushr 16) and 0xFF, (primaryColor ushr 8) and 0xFF, primaryColor and 0xFF)
                canvas.drawCircle(gx, y, r * (0.95f - g * 0.12f), scratchFillPaint)
            }
        }

        // 2. Radiant Backlight Aura
        val auraPulse = 1f + sin(t * 7f) * 0.08f
        scratchFillPaint.color = Color.argb(55, (primaryColor ushr 16) and 0xFF, (primaryColor ushr 8) and 0xFF, primaryColor and 0xFF)
        canvas.drawCircle(x, y, r * 1.65f * auraPulse, scratchFillPaint)

        // 3. Six Articulated Prismatic Angelic Wings (3 left, 3 right)!
        val wingFlap = sin(t * (if (isDashing) 18f else 6.5f)) * 18f
        for (side in intArrayOf(-1, 1)) {
            for (wIdx in 0..2) {
                val span = r * (1.85f - wIdx * 0.28f)
                val yOff = -28f + wIdx * 24f
                val tipX = x + side * span
                val tipY = y + yOff - 28f + wingFlap * (1f - wIdx * 0.25f)
                val wCol = if (wIdx % 2 == 0) primaryColor else secondaryColor
                tempPath.reset()
                tempPath.moveTo(x + side * 14f, y + yOff)
                tempPath.lineTo(tipX, tipY)
                tempPath.lineTo(x + side * (span * 0.65f), tipY + 34f)
                tempPath.close()
                scratchFillPaint.color = if (isHit) Color.WHITE else Color.argb(175, (wCol ushr 16) and 0xFF, (wCol ushr 8) and 0xFF, wCol and 0xFF)
                canvas.drawPath(tempPath, scratchFillPaint)
                scratchStrokePaint.color = Color.argb(220, 255, 255, 255)
                scratchStrokePaint.strokeWidth = 2.5f
                canvas.drawPath(tempPath, scratchStrokePaint)
            }
        }

        // 4. Rotating Runic Celestial Halo above head
        val haloY = y - r - 18f
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawCircle(x, haloY, 26f, scratchStrokePaint)
        for (k in 0 until 6) {
            val a = t * 2.4f + (k * kotlin.math.PI.toFloat() * 2f) / 6f
            scratchFillPaint.color = secondaryColor
            canvas.drawCircle(x + cos(a) * 26f, haloY + sin(a) * 10f, 4.5f, scratchFillPaint)
        }

        // 5. Flowing Cloak, Silver-Gold Valkyrie Armor & Winged Helm
        tempPath.reset()
        tempPath.moveTo(x - 24f, y - 10f)
        tempPath.lineTo(x + 24f, y - 10f)
        tempPath.lineTo(x + 38f, y + r * 0.95f)
        tempPath.lineTo(x - 38f, y + r * 0.95f)
        tempPath.close()
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFF1A237E.toInt()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = primaryColor
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Silver-gold torso plate
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFE0F7FA.toInt()
        tempRect.set(x - 22f, y - 16f, x + 22f, y + 36f)
        canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawRoundRect(tempRect, 10f, 10f, scratchStrokePaint)

        // Head & Valkyrie Helm
        val headY = y - 34f
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFF5F7FA.toInt()
        canvas.drawCircle(x, headY, 22f, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawCircle(x, headY, 22f, scratchStrokePaint)
        // Radiant eyes
        scratchFillPaint.color = primaryColor
        canvas.drawCircle(x - 7f, headY, 4.5f, scratchFillPaint)
        canvas.drawCircle(x + 7f, headY, 4.5f, scratchFillPaint)

        // 6. Gungnir — Radiant Aurora Lance!
        val dir = boss.facingDir.toFloat()
        val lx0 = x - dir * 28f
        val ly0 = y + 18f
        val lx1 = x + dir * 94f
        val ly1 = y - 14f
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 6f
        canvas.drawLine(lx0, ly0, lx1, ly1, scratchStrokePaint)
        scratchFillPaint.color = primaryColor
        canvas.drawCircle(lx1, ly1, 13f + sin(t * 14f) * 2.5f, scratchFillPaint)
        scratchFillPaint.color = Color.WHITE
        canvas.drawCircle(lx1, ly1, 6f, scratchFillPaint)

        // 7. Hexagonal Prismatic Shield in Phase 2 when Aurora Crystals are active!
        if (hasShield) {
            scratchStrokePaint.color = Color.argb(190, 105, 240, 174)
            scratchStrokePaint.strokeWidth = 5f
            canvas.drawCircle(x, y, r * 1.38f, scratchStrokePaint)
        }

        // Speech & Status Badges
        if (state.internal.sigridShoutTimer > 0f && state.internal.sigridShoutText.isNotEmpty()) {
            drawCenteredBadge(canvas, "\"${state.internal.sigridShoutText}\"", x, y - r - 66f, 0xFFFFD54F.toInt())
        }
        when {
            isStunned -> drawCenteredBadge(canvas, "STORDITA! (x1.5)", x, y - r - 30f, 0xFF00E5FF.toInt())
            isTired -> drawCenteredBadge(canvas, "VULNERABILE! (x1.5)", x, y - r - 30f, 0xFF69F0AE.toInt())
            hasShield -> drawCenteredBadge(canvas, "SPEZZA I ${state.internal.sigridSpeakersRemaining} PRISMI!", x, y - r - 30f, 0xFF69F0AE.toInt())
        }

        val statusLabel = when (phase) {
            1 -> "FASE 1/3 • ALBA DELL'AURORA"
            2 -> if (hasShield) "FASE 2/3 • SINFONIA PRISMATICA (${state.internal.sigridSpeakersRemaining}/2)" else "FASE 2/3 • PRISMA SPEZZATO!"
            else -> "FASE 3/3 • APOTEOSI CELESTE"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawNightmareSanctumBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val groundY = state.groundY
        val phase = state.boss.phase
        val heartFreq = when (phase) {
            3 -> 5.6f
            2 -> 4.5f
            else -> 3.4f
        }
        // Double-thump heartbeat envelope (lub-dub!)
        val beatCycle = (t * heartFreq * 0.45f) % 1f
        val heartPulse = when {
            beatCycle < 0.14f -> sin(beatCycle / 0.14f * kotlin.math.PI.toFloat())
            beatCycle in 0.22f..0.34f -> sin((beatCycle - 0.22f) / 0.12f * kotlin.math.PI.toFloat()) * 0.72f
            else -> 0f
        }

        // 1. Deep Ink-Black to Blood-Crimson Gothic Nightmare Tent sky
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                0xFF050206.toInt(),
                0xFF14030A.toInt(),
                0xFF280510.toInt(),
                0xFF100308.toInt()
            ),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
        skyGradientPaint.shader = null

        // 2. Pulsing atmospheric Nightmare Heart glow across the sanctum
        val hx = w * 0.5f
        val hy = 460f
        val glowR = 460f + heartPulse * 95f
        scratchFillPaint.color = Color.argb((38 + (heartPulse * 42).toInt()).coerceIn(20, 110), 210, 14, 48)
        canvas.drawCircle(hx, hy, glowR, scratchFillPaint)
        scratchFillPaint.color = Color.argb((26 + (heartPulse * 35).toInt()).coerceIn(15, 90), 255, 23, 68)
        canvas.drawCircle(hx, hy, glowR * 0.62f, scratchFillPaint)

        // 3. Vaulted Gothic Cathedral / Nightmare Tent Ribs & Draped Velvet Curtains
        for (i in 0 until 7) {
            val topX = w * (0.08f + i * 0.14f)
            scratchStrokePaint.color = Color.argb(65, 95, 12, 28)
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawLine(hx, 80f, topX, groundY, scratchStrokePaint)
        }
        // Left & right towering scarlet-black velvet tent drapes
        for (side in intArrayOf(-1, 1)) {
            val edgeX = if (side < 0) 0f else w
            scratchFillPaint.color = 0xFF16040A.toInt()
            tempPath.reset()
            tempPath.moveTo(edgeX, 0f)
            tempPath.lineTo(edgeX - side * 195f, 0f)
            tempPath.lineTo(edgeX - side * 125f, 440f)
            tempPath.lineTo(edgeX - side * 165f, 860f)
            tempPath.lineTo(edgeX - side * 95f, groundY)
            tempPath.lineTo(edgeX, groundY)
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)

            // Crisp crimson-gold curtain trim
            scratchStrokePaint.color = Color.argb(125, 185, 24, 52)
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawLine(edgeX - side * 195f, 0f, edgeX - side * 125f, 440f, scratchStrokePaint)
            canvas.drawLine(edgeX - side * 125f, 440f, edgeX - side * 165f, 860f, scratchStrokePaint)
            canvas.drawLine(edgeX - side * 165f, 860f, edgeX - side * 95f, groundY, scratchStrokePaint)
        }

        // 4. Giant Chained Nightmare Heart (Suspended Centerpiece)
        val heartScale = 1f + heartPulse * 0.11f
        // Diagonal wrought-iron chains holding the heart
        scratchStrokePaint.color = 0xFF2B1A22.toInt()
        scratchStrokePaint.strokeWidth = 7f
        canvas.drawLine(w * 0.16f, 0f, hx - 74f, hy - 55f, scratchStrokePaint)
        canvas.drawLine(w * 0.84f, 0f, hx + 74f, hy - 55f, scratchStrokePaint)
        canvas.drawLine(w * 0.24f, 0f, hx - 52f, hy + 48f, scratchStrokePaint)
        canvas.drawLine(w * 0.76f, 0f, hx + 52f, hy + 48f, scratchStrokePaint)
        // Chain link glints
        scratchStrokePaint.color = Color.argb(140, 220, 180, 190)
        scratchStrokePaint.strokeWidth = 2f
        for (c in 1..6) {
            val f = c / 7f
            val lx1 = w * 0.16f + (hx - 74f - w * 0.16f) * f
            val ly1 = (hy - 55f) * f
            canvas.drawCircle(lx1, ly1, 7f, scratchStrokePaint)
            val rx1 = w * 0.84f + (hx + 74f - w * 0.84f) * f
            canvas.drawCircle(rx1, ly1, 7f, scratchStrokePaint)
        }
        // Expanding heartbeat shockwave ring
        val rippleAlpha = ((1f - beatCycle) * 85f).toInt().coerceIn(0, 85)
        scratchStrokePaint.color = Color.argb(rippleAlpha, 255, 23, 68)
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawCircle(hx, hy, 115f + beatCycle * 220f, scratchStrokePaint)

        // Heart organ silhouette (dark crimson shell + blazing inner veins + bone ribs)
        val hr = 112f * heartScale
        scratchFillPaint.color = 0xFF3E0512.toInt()
        tempPath.reset()
        tempPath.moveTo(hx, hy - hr * 0.78f)
        tempPath.lineTo(hx + hr * 0.76f, hy - hr * 0.42f)
        tempPath.lineTo(hx + hr * 0.88f, hy + hr * 0.18f)
        tempPath.lineTo(hx + hr * 0.34f, hy + hr * 0.88f)
        tempPath.lineTo(hx, hy + hr * 1.12f)
        tempPath.lineTo(hx - hr * 0.34f, hy + hr * 0.88f)
        tempPath.lineTo(hx - hr * 0.88f, hy + hr * 0.18f)
        tempPath.lineTo(hx - hr * 0.76f, hy - hr * 0.42f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)

        // Glowing nightmare veins inside the heart
        scratchFillPaint.color = Color.argb((170 + (heartPulse * 80).toInt()).coerceIn(140, 255), 255, 23, 68)
        canvas.drawCircle(hx, hy + hr * 0.08f, hr * 0.44f, scratchFillPaint)
        scratchFillPaint.color = Color.argb((160 + (heartPulse * 95).toInt()).coerceIn(140, 255), 255, 138, 128)
        canvas.drawCircle(hx, hy + hr * 0.04f, hr * 0.20f, scratchFillPaint)

        // Dark ink gothic cage/ribs embracing the heart
        scratchStrokePaint.color = 0xFF090308.toInt()
        scratchStrokePaint.strokeWidth = 8f
        canvas.drawPath(tempPath, scratchStrokePaint)
        scratchStrokePaint.strokeWidth = 5f
        canvas.drawLine(hx - hr * 0.65f, hy - hr * 0.15f, hx + hr * 0.65f, hy - hr * 0.15f, scratchStrokePaint)
        canvas.drawLine(hx - hr * 0.56f, hy + hr * 0.34f, hx + hr * 0.56f, hy + hr * 0.34f, scratchStrokePaint)
        canvas.drawLine(hx, hy - hr * 0.78f, hx, hy + hr * 1.10f, scratchStrokePaint)

        // 5. Swaying Gothic Hanging Lanterns (Left & Right)
        for (idx in 0 until 2) {
            val baseX = if (idx == 0) w * 0.21f else w * 0.79f
            val sway = sin(t * 1.45f + idx * 2.1f) * 16f
            val lx = baseX + sway
            val ly = 365f + (idx * 24f)
            scratchStrokePaint.color = 0xFF1F1218.toInt()
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(baseX, 0f, lx, ly - 32f, scratchStrokePaint)
            // Soft scarlet lantern halo
            scratchFillPaint.color = Color.argb(48, 255, 40, 75)
            canvas.drawCircle(lx, ly, 76f, scratchFillPaint)
            // Flame core
            scratchFillPaint.color = 0xFFFF1744.toInt()
            canvas.drawCircle(lx, ly + 2f, 16f, scratchFillPaint)
            scratchFillPaint.color = 0xFFFFCDD2.toInt()
            canvas.drawCircle(lx, ly, 7f, scratchFillPaint)
            // Ornate wrought-iron cage
            scratchStrokePaint.color = 0xFF0A040A.toInt()
            scratchStrokePaint.strokeWidth = 4.5f
            tempRect.set(lx - 20f, ly - 26f, lx + 20f, ly + 26f)
            canvas.drawRoundRect(tempRect, 12f, 12f, scratchStrokePaint)
            canvas.drawLine(lx, ly - 38f, lx, ly - 26f, scratchStrokePaint)
            canvas.drawLine(lx, ly + 26f, lx, ly + 42f, scratchStrokePaint)
        }

        // 6. Distant Gothic Archway Silhouette & Audience Shadows (Grimm Troupe)
        scratchFillPaint.color = 0xFF0C0309.toInt()
        for (s in 0 until 9) {
            val sx = w * (0.08f + s * 0.105f)
            val sh = 74f + (s % 3) * 18f
            canvas.drawCircle(sx, groundY - sh, 16f, scratchFillPaint)
            canvas.drawRect(sx - 18f, groundY - sh, sx + 18f, groundY, scratchFillPaint)
            // Faint glowing crimson spectator eyes in the shadows
            scratchFillPaint.color = Color.argb(120, 255, 23, 68)
            canvas.drawCircle(sx - 5f, groundY - sh - 2f, 2.2f, scratchFillPaint)
            canvas.drawCircle(sx + 5f, groundY - sh - 2f, 2.2f, scratchFillPaint)
            scratchFillPaint.color = 0xFF0C0309.toInt()
        }

        // 7. Rising Nightmare Embers & Ash Motes
        for (e in 0 until 28) {
            val seed = e * 73.17f
            val ex = ((seed * 19.3f + sin(t * 0.9f + e) * 36f) % w + w) % w
            val ey = groundY - (((t * (58f + (e % 5) * 18f) + seed * 11f) % (groundY - 120f)))
            val alpha = (95 + ((sin(t * 4f + e) + 1f) * 65f).toInt()).coerceIn(40, 220)
            scratchFillPaint.color = if (e % 3 == 0) Color.argb(alpha, 255, 210, 210) else Color.argb(alpha, 255, 23, 68)
            canvas.drawCircle(ex, ey, if (e % 4 == 0) 4.2f else 2.6f, scratchFillPaint)
        }

        // 8. Carved Obsidian Cathedral Floor + Crimson Heart Reflection
        scratchFillPaint.color = 0xFF0B040A.toInt()
        canvas.drawRect(0f, groundY, w, h, scratchFillPaint)
        // Crimson sheen reflecting the Nightmare Heart on the stone floor
        scratchFillPaint.color = Color.argb((45 + (heartPulse * 35).toInt()).coerceIn(30, 95), 220, 18, 52)
        tempRect.set(w * 0.18f, groundY + 4f, w * 0.82f, groundY + 48f)
        canvas.drawOval(tempRect, scratchFillPaint)
        // Carved stone slab lines
        scratchStrokePaint.color = Color.argb(95, 90, 35, 50)
        scratchStrokePaint.strokeWidth = 2.5f
        for (tile in 0..10) {
            val tx = w * tile / 10f
            canvas.drawLine(tx, groundY, tx + (tx - hx) * 0.18f, h, scratchStrokePaint)
        }
        // Crisp bone-white / crimson beveled floor edge for razor-sharp gameplay readability
        scratchStrokePaint.color = 0xFFD7CCC8.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawLine(0f, groundY, w, groundY, scratchStrokePaint)
        scratchStrokePaint.color = Color.argb(170, 255, 23, 68)
        scratchStrokePaint.strokeWidth = 2f
        canvas.drawLine(0f, groundY + 4f, w, groundY + 4f, scratchStrokePaint)

        // 9. Atmospheric Dark Ink Vignette (frames the stage like Hollow Knight)
        scratchFillPaint.color = Color.argb(115, 3, 1, 5)
        canvas.drawRect(0f, 0f, w, 52f, scratchFillPaint)
        canvas.drawRect(0f, 0f, 34f, h, scratchFillPaint)
        canvas.drawRect(w - 34f, 0f, w, h, scratchFillPaint)
    }

    private fun drawNightmareKingBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val internal = state.internal
        val t = state.elapsedTime
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val nkgState = internal.nkgState
        val facing = if (boss.facingDir >= 0) 1f else -1f

        // 1. Translucent Crimson Dash Afterimages
        val afters = internal.nkgAfterimages
        var idx = 0
        while (idx + 2 < afters.size) {
            val ax = afters[idx]
            val ay = afters[idx + 1]
            val aAlpha = (afters[idx + 2] * 145f).toInt().coerceIn(0, 150)
            if (aAlpha > 8) {
                scratchFillPaint.color = Color.argb(aAlpha, 210, 16, 48)
                tempPath.reset()
                tempPath.moveTo(ax, ay - r * 1.15f)
                tempPath.lineTo(ax + r * 0.62f, ay + r * 0.85f)
                tempPath.lineTo(ax - r * 0.62f, ay + r * 0.85f)
                tempPath.close()
                canvas.drawPath(tempPath, scratchFillPaint)
            }
            idx += 3
        }

        // Vanished between choreographed attacks: show subtle crimson ember swirl
        if (boss.vanishTimer > 0f && nkgState == 0) {
            for (k in 0 until 6) {
                val ang = t * 5f + k * (kotlin.math.PI.toFloat() * 2f / 6f)
                val sx = x + cos(ang) * 26f
                val sy = y + sin(ang) * 42f
                scratchFillPaint.color = Color.argb(90, 255, 23, 68)
                canvas.drawCircle(sx, sy, 4f, scratchFillPaint)
            }
            drawNightmarePhaseLabel(canvas, state)
            return
        }

        // 2. State 12: STAGGER — Dissolved into fluttering crimson nightmare bats!
        if (nkgState == 12 || boss.isStunned) {
            for (b in 0 until 7) {
                val ang = t * 4.4f + b * 0.92f
                val bx = x + cos(ang) * (24f + (b % 3) * 22f)
                val by = y + sin(ang * 1.3f) * (18f + (b % 2) * 18f)
                val flap = sin(t * 22f + b * 1.7f) * 14f
                scratchFillPaint.color = if (b == 0) 0xFFFF1744.toInt() else 0xFF1A050C.toInt()
                tempPath.reset()
                tempPath.moveTo(bx, by)
                tempPath.lineTo(bx - 22f, by - 10f + flap)
                tempPath.lineTo(bx - 12f, by + 8f)
                tempPath.lineTo(bx, by + 4f)
                tempPath.lineTo(bx + 12f, by + 8f)
                tempPath.lineTo(bx + 22f, by - 10f + flap)
                tempPath.close()
                canvas.drawPath(tempPath, scratchFillPaint)
                scratchStrokePaint.color = 0xFFFF1744.toInt()
                scratchStrokePaint.strokeWidth = 2f
                canvas.drawPath(tempPath, scratchStrokePaint)
                scratchFillPaint.color = 0xFFFFCDD2.toInt()
                canvas.drawCircle(bx - 3f, by - 1f, 2f, scratchFillPaint)
                canvas.drawCircle(bx + 3f, by - 1f, 2f, scratchFillPaint)
            }
            drawCenteredBadge(canvas, "STORDITO! (x1.5)", x, y - r - 38f, 0xFFFF1744.toInt())
            drawNightmarePhaseLabel(canvas, state)
            return
        }

        // 3. State 11: PUFFERFISH — Iconic Spiky Pulsing Nightmare Sphere!
        if (nkgState == 11) {
            val pulse = 1f + sin(t * 18f) * 0.09f
            val pr = r * 1.28f * pulse
            // Expanding scarlet shockwave rings
            val ringPhase = (t * 2.2f) % 1f
            scratchStrokePaint.color = Color.argb(((1f - ringPhase) * 160).toInt(), 255, 23, 68)
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawCircle(x, y, pr + ringPhase * 120f, scratchStrokePaint)

            // 12 Jagged nightmare spikes
            scratchFillPaint.color = 0xFF14040A.toInt()
            tempPath.reset()
            val spikes = 12
            for (i in 0 until spikes * 2) {
                val ang = t * 1.8f + i * (kotlin.math.PI.toFloat() / spikes)
                val rad = if (i % 2 == 0) pr * 1.48f else pr * 0.84f
                val px = x + cos(ang) * rad
                val py = y + sin(ang) * rad
                if (i == 0) tempPath.moveTo(px, py) else tempPath.lineTo(px, py)
            }
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFF1744.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawPath(tempPath, scratchStrokePaint)

            // Blazing scarlet nightmare core + Grimm's glaring eyes in the center
            scratchFillPaint.color = 0xFFB71C1C.toInt()
            canvas.drawCircle(x, y, pr * 0.72f, scratchFillPaint)
            scratchFillPaint.color = 0xFFFF1744.toInt()
            canvas.drawCircle(x, y, pr * 0.45f, scratchFillPaint)
            scratchFillPaint.color = 0xFFF5EFE6.toInt()
            canvas.drawCircle(x - 16f, y - 4f, 8f, scratchFillPaint)
            canvas.drawCircle(x + 16f, y - 4f, 8f, scratchFillPaint)
            scratchFillPaint.color = 0xFF0A0308.toInt()
            canvas.drawCircle(x - 16f, y - 4f, 4f, scratchFillPaint)
            canvas.drawCircle(x + 16f, y - 4f, 4f, scratchFillPaint)

            drawCenteredBadge(canvas, "SCARICA DELL'INCUBO!", x, y - pr - 44f, 0xFFFF1744.toInt())
            drawNightmarePhaseLabel(canvas, state)
            return
        }

        // 4. Telegraph Indicators (Hollow Knight-grade Attack Readability!)
        if (nkgState == 5) {
            // DIVE_PREP: glowing 45-degree crimson aim line toward dive impact point
            scratchStrokePaint.color = Color.argb(180, 255, 23, 68)
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(x, y, internal.nkgTargetX, internal.nkgTargetY, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb(190, 255, 210, 210)
            scratchStrokePaint.strokeWidth = 2f
            canvas.drawCircle(internal.nkgTargetX, internal.nkgTargetY, 16f + sin(t * 28f) * 5f, scratchStrokePaint)
        } else if (nkgState == 2) {
            // UPPERCUT_PREP: sharp horizontal crimson glint across Grimm's claw
            val glint = 55f + sin(t * 32f) * 18f
            scratchStrokePaint.color = 0xFFFF1744.toInt()
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(x + facing * 12f - glint, y + 6f, x + facing * 12f + glint, y + 6f, scratchStrokePaint)
            scratchStrokePaint.color = 0xFFFFFFFF.toInt()
            scratchStrokePaint.strokeWidth = 2f
            canvas.drawLine(x + facing * 12f - glint * 0.55f, y + 6f, x + facing * 12f + glint * 0.55f, y + 6f, scratchStrokePaint)
        } else if (nkgState == 8) {
            // BATS_PREP: expanding scarlet aura ring from open cloak
            scratchStrokePaint.color = Color.argb(150, 255, 23, 68)
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawCircle(x, y, r * 1.35f + sin(t * 24f) * 10f, scratchStrokePaint)
        }

        // 5. Nightmare King Grimm Tall Aristocratic Silhouette
        val crouch = if (nkgState == 2 || nkgState == 7) 14f else 0f
        val cloakSpread = when {
            nkgState == 8 || nkgState == 9 || nkgState == 10 -> 1.48f
            internal.nkgCloakOpen > 0.1f -> 1f + internal.nkgCloakOpen * 0.55f
            nkgState == 3 || nkgState == 6 || nkgState == 7 -> 1.25f
            else -> 1f
        }
        val sweepX = when (nkgState) {
            3, 7 -> -facing * 38f
            6 -> -facing * 26f
            else -> sin(t * 3.8f) * 7f
        }
        val hitFlash = boss.hitFlashTimer > 0f

        // 5a. Outer Tattered 6-Point Scarlet-Black Cloak
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF14050B.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 24f, y - 34f + crouch)
        tempPath.lineTo(x + 24f, y - 34f + crouch)
        tempPath.lineTo(x + 62f * cloakSpread + sweepX, y + 48f)
        tempPath.lineTo(x + 42f * cloakSpread + sweepX, y + 86f)
        tempPath.lineTo(x + 18f * cloakSpread + sweepX * 0.7f, y + 68f)
        tempPath.lineTo(x + sweepX * 0.5f, y + 92f)
        tempPath.lineTo(x - 18f * cloakSpread + sweepX * 0.7f, y + 68f)
        tempPath.lineTo(x - 42f * cloakSpread + sweepX, y + 86f)
        tempPath.lineTo(x - 62f * cloakSpread + sweepX, y + 48f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)

        // Inner Crimson Cloak Lining (flares bright scarlet when open!)
        scratchFillPaint.color = if (hitFlash) 0xFFFFCDD2.toInt() else 0xFFB71C1C.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 16f, y - 28f + crouch)
        tempPath.lineTo(x + 16f, y - 28f + crouch)
        tempPath.lineTo(x + 44f * cloakSpread + sweepX * 0.8f, y + 54f)
        tempPath.lineTo(x + sweepX * 0.5f, y + 76f)
        tempPath.lineTo(x - 44f * cloakSpread + sweepX * 0.8f, y + 54f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)

        // Sharp Gothic High Collar
        scratchFillPaint.color = 0xFF8E001C.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 22f, y - 28f + crouch)
        tempPath.lineTo(x - 44f, y - 64f + crouch)
        tempPath.lineTo(x - 12f, y - 42f + crouch)
        tempPath.lineTo(x + 12f, y - 42f + crouch)
        tempPath.lineTo(x + 44f, y - 64f + crouch)
        tempPath.lineTo(x + 22f, y - 28f + crouch)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF060208.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Slender Obsidian-Crimson Ribcage Torso
        scratchFillPaint.color = 0xFF1A060E.toInt()
        tempRect.set(x - 14f, y - 26f + crouch, x + 14f, y + 46f)
        canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFF1744.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        for (rib in 0 until 3) {
            val ry = y - 10f + crouch + rib * 13f
            canvas.drawLine(x - 10f, ry, x + 10f, ry, scratchStrokePaint)
        }

        // 5b. Iconic Bone-White Swept-Horn Mask (Nightmare King Grimm)
        val headY = y - 52f + crouch
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFFF5EFE6.toInt()
        tempPath.reset()
        // Swept-back twin curved horns + tapered aristocratic mask chin
        tempPath.moveTo(x - 18f, headY - 6f)
        tempPath.lineTo(x - 42f, headY - 54f)
        tempPath.lineTo(x - 14f, headY - 26f)
        tempPath.lineTo(x, headY - 30f)
        tempPath.lineTo(x + 14f, headY - 26f)
        tempPath.lineTo(x + 42f, headY - 54f)
        tempPath.lineTo(x + 18f, headY - 6f)
        tempPath.lineTo(x + 14f, headY + 14f)
        tempPath.lineTo(x, headY + 28f)
        tempPath.lineTo(x - 14f, headY + 14f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF060208.toInt()
        scratchStrokePaint.strokeWidth = 3.5f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Slanted Glowing Crimson Eyes + Vertical Tear Streaks
        scratchFillPaint.color = 0xFFFF1744.toInt()
        // Left slanted eye
        tempPath.reset()
        tempPath.moveTo(x - 14f, headY - 3f)
        tempPath.lineTo(x - 4f, headY + 2f)
        tempPath.lineTo(x - 12f, headY + 8f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        // Right slanted eye
        tempPath.reset()
        tempPath.moveTo(x + 14f, headY - 3f)
        tempPath.lineTo(x + 4f, headY + 2f)
        tempPath.lineTo(x + 12f, headY + 8f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        // Vertical crimson markings beneath eyes
        scratchStrokePaint.color = 0xFFB71C1C.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawLine(x - 10f, headY + 7f, x - 7f, headY + 20f, scratchStrokePaint)
        canvas.drawLine(x + 10f, headY + 7f, x + 7f, headY + 20f, scratchStrokePaint)

        // 6. Giant Crimson Crescent Slash Arc (During Dash / Uppercut / Dive / Slide!)
        if (internal.nkgSlashArcTimer > 0f || nkgState == 3 || nkgState == 4 || nkgState == 6 || nkgState == 7) {
            val slashAlpha = if (internal.nkgSlashArcTimer > 0f) {
                (internal.nkgSlashArcTimer * 4.5f).coerceIn(0.35f, 1f)
            } else 0.85f
            val arcR = r * 1.75f
            tempRect.set(x - arcR, y - arcR, x + arcR, y + arcR)
            val startAng = when (nkgState) {
                4 -> -135f
                6 -> if (facing > 0f) 15f else 105f
                else -> if (facing > 0f) -70f else 110f
            }
            // Outer blazing crimson crescent
            scratchStrokePaint.color = Color.argb((slashAlpha * 235).toInt(), 255, 23, 68)
            scratchStrokePaint.strokeWidth = 18f
            canvas.drawArc(tempRect, startAng, 140f, false, scratchStrokePaint)
            // Inner razor-white highlight core
            scratchStrokePaint.color = Color.argb((slashAlpha * 245).toInt(), 255, 240, 240)
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawArc(tempRect, startAng + 10f, 120f, false, scratchStrokePaint)
        }

        drawNightmarePhaseLabel(canvas, state)
    }

    private fun drawNightmarePhaseLabel(canvas: Canvas, state: GameState) {
        val label = when (state.boss.phase) {
            1 -> "FASE 1/3 • RITUALE SCARLATTO"
            2 -> "FASE 2/3 • CUORE DELL'INCUBO"
            else -> "FASE 3/3 • RE DELL'INCUBO"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(label, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawHollowKnightHero(canvas: Canvas, player: Player, t: Float) {
        val x = player.x
        val y = player.y
        val dir = if (player.facingDir >= 0) 1f else -1f
        // Brief invulnerability flicker
        if (player.isInvulnerable && ((t * 24f).toInt() % 2 == 0)) {
            scratchFillPaint.color = Color.argb(75, 224, 247, 250)
            canvas.drawCircle(x, y, player.radius * 1.15f, scratchFillPaint)
        }

        // 1. Flowing Dark Mothwing Cloak (billows opposite velocity!)
        val cloakTrail = (-player.vx * 0.04f).coerceIn(-22f, 22f) - dir * 8f
        val cloakLift = (player.vy * 0.02f).coerceIn(-12f, 12f)
        scratchFillPaint.color = 0xFF263248.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 14f, y - 6f)
        tempPath.lineTo(x + 14f, y - 6f)
        tempPath.lineTo(x + 22f + cloakTrail, y + 32f + cloakLift)
        tempPath.lineTo(x + 7f + cloakTrail * 0.6f, y + 25f + cloakLift)
        tempPath.lineTo(x - 4f + cloakTrail * 0.6f, y + 34f + cloakLift)
        tempPath.lineTo(x - 20f + cloakTrail, y + 28f + cloakLift)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF07090F.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Small dark Void legs
        scratchFillPaint.color = 0xFF080A10.toInt()
        val stride = if (abs(player.vx) > 25f && player.onGround) sin(t * 22f) * 6f else 0f
        canvas.drawCircle(x - 7f + stride, y + 32f, 5.5f, scratchFillPaint)
        canvas.drawCircle(x + 7f - stride, y + 32f, 5.5f, scratchFillPaint)

        // 2. Iconic Bone-White Horned Vessel Mask (The Little Knight!)
        val headY = y - 16f
        scratchFillPaint.color = 0xFFF5EFE6.toInt()
        // Twin curved upward horns
        tempPath.reset()
        tempPath.moveTo(x - 18f, headY - 6f)
        tempPath.lineTo(x - 24f, headY - 34f)
        tempPath.lineTo(x - 12f, headY - 24f)
        tempPath.lineTo(x - 8f, headY - 14f)
        tempPath.lineTo(x + 8f, headY - 14f)
        tempPath.lineTo(x + 12f, headY - 24f)
        tempPath.lineTo(x + 24f, headY - 34f)
        tempPath.lineTo(x + 18f, headY - 6f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        // Rounded Vessel face
        tempRect.set(x - 21f, headY - 16f, x + 21f, headY + 18f)
        canvas.drawRoundRect(tempRect, 16f, 16f, scratchFillPaint)
        // Crisp ink-black outline
        scratchStrokePaint.color = 0xFF06080E.toInt()
        scratchStrokePaint.strokeWidth = 3.2f
        canvas.drawRoundRect(tempRect, 16f, 16f, scratchStrokePaint)

        // Two large Hollow Ink-Black Oval Eyes (shifted slightly toward facing direction)
        val eyeShift = dir * 4f
        scratchFillPaint.color = 0xFF05060A.toInt()
        tempRect.set(x - 12f + eyeShift, headY - 4f, x - 3f + eyeShift, headY + 11f)
        canvas.drawOval(tempRect, scratchFillPaint)
        tempRect.set(x + 3f + eyeShift, headY - 4f, x + 12f + eyeShift, headY + 11f)
        canvas.drawOval(tempRect, scratchFillPaint)

        // 3. Pure Nail (Held at the ready or swept forward!)
        val nailBaseX = x + dir * 14f
        val nailBaseY = y + 4f
        val nailTipX = if (player.isAttacking) x + dir * 82f else x + dir * 48f
        val nailTipY = if (player.isAttacking) y - 10f else y + 12f
        scratchStrokePaint.color = 0xFFCFD8DC.toInt()
        scratchStrokePaint.strokeWidth = 5.5f
        canvas.drawLine(nailBaseX, nailBaseY, nailTipX, nailTipY, scratchStrokePaint)
        scratchStrokePaint.color = 0xFFFFFFFF.toInt()
        scratchStrokePaint.strokeWidth = 2.2f
        canvas.drawLine(nailBaseX, nailBaseY, nailTipX, nailTipY, scratchStrokePaint)

        // 4. Iconic Hollow Knight Sweeping White-Cyan Nail Crescent Slash!
        if (player.isAttacking) {
            val slashCx = x + dir * 34f
            val slashCy = y - 4f
            val arcR = 76f
            tempRect.set(slashCx - arcR, slashCy - arcR * 0.78f, slashCx + arcR, slashCy + arcR * 0.78f)
            val startAngle = if (dir > 0f) -78f else 102f
            // Outer cold cyan glow
            scratchStrokePaint.color = Color.argb(150, 128, 222, 234)
            scratchStrokePaint.strokeWidth = 22f
            canvas.drawArc(tempRect, startAngle, 156f, false, scratchStrokePaint)
            // Razor-sharp bone-white Hollow Knight crescent core
            scratchStrokePaint.color = 0xFFFFFFFF.toInt()
            scratchStrokePaint.strokeWidth = 10f
            canvas.drawArc(tempRect, startAngle + 8f, 140f, false, scratchStrokePaint)
        }

        // 5. Void Shield Aura when blocking
        if (player.isBlocking) {
            scratchStrokePaint.color = Color.argb(190, 224, 247, 250)
            scratchStrokePaint.strokeWidth = 4.5f
            canvas.drawCircle(x, y, player.radius + 14f, scratchStrokePaint)
        }
    }

    private fun drawCrimsonToriiBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val groundY = state.groundY
        val isEclipse = state.boss.phase >= 3

        // 1. Midnight Indigo-to-Crimson Japanese Moonlit Sky
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            if (isEclipse) {
                intArrayOf(0xFF0A0208.toInt(), 0xFF280612.toInt(), 0xFF440B1A.toInt(), 0xFF12040A.toInt())
            } else {
                intArrayOf(0xFF06091A.toInt(), 0xFF121833.toInt(), 0xFF261830.toInt(), 0xFF110D1B.toInt())
            },
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
        skyGradientPaint.shader = null

        // 2. Enormous Luminous Full Moon (turns Blood-Crimson Eclipse in Phase 3!)
        val mx = w * 0.5f
        val my = 490f
        val moonR = 215f
        // Atmospheric moon halos
        scratchFillPaint.color = if (isEclipse) Color.argb(38, 255, 40, 60) else Color.argb(32, 255, 240, 210)
        canvas.drawCircle(mx, my, moonR * 1.65f, scratchFillPaint)
        scratchFillPaint.color = if (isEclipse) Color.argb(56, 255, 65, 80) else Color.argb(48, 255, 246, 224)
        canvas.drawCircle(mx, my, moonR * 1.24f, scratchFillPaint)
        // Moon disc
        scratchFillPaint.color = if (isEclipse) 0xFFD5002A.toInt() else 0xFFFFF6E0.toInt()
        canvas.drawCircle(mx, my, moonR, scratchFillPaint)
        if (isEclipse) {
            // Dark eclipse umbra leaving a blazing crimson ring
            scratchFillPaint.color = 0xFF12030A.toInt()
            canvas.drawCircle(mx, my, moonR * 0.84f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFFAB40.toInt()
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawCircle(mx, my, moonR * 0.86f, scratchStrokePaint)
        } else {
            // Subtle misty lunar craters
            scratchFillPaint.color = Color.argb(24, 180, 165, 145)
            canvas.drawCircle(mx - 62f, my - 45f, 44f, scratchFillPaint)
            canvas.drawCircle(mx + 58f, my + 32f, 56f, scratchFillPaint)
            canvas.drawCircle(mx + 22f, my - 78f, 28f, scratchFillPaint)
        }

        // 3. Drifting Silvery Night Clouds across the Moon
        for (c in 0 until 4) {
            val cx = ((t * (16f + c * 6f) + c * 280f) % (w + 360f)) - 180f
            val cy = 360f + c * 78f
            scratchFillPaint.color = Color.argb(42, 18, 12, 26)
            tempRect.set(cx - 170f, cy - 22f, cx + 170f, cy + 22f)
            canvas.drawRoundRect(tempRect, 22f, 22f, scratchFillPaint)
        }

        // 4. Towering Ancient Silhouetted Torii Gate centered against the Moon!
        val gateW = 340f
        val pillarW = 30f
        val topBarY = 585f
        val midBarY = 665f
        // Pillars (deep vermilion-black)
        scratchFillPaint.color = 0xFF1A070C.toInt()
        canvas.drawRect(mx - gateW * 0.5f, topBarY, mx - gateW * 0.5f + pillarW, groundY, scratchFillPaint)
        canvas.drawRect(mx + gateW * 0.5f - pillarW, topBarY, mx + gateW * 0.5f, groundY, scratchFillPaint)
        // Curved top Kasagi lintel (swept upturned eaves!)
        tempPath.reset()
        tempPath.moveTo(mx - gateW * 0.72f, topBarY - 26f)
        tempPath.lineTo(mx + gateW * 0.72f, topBarY - 26f)
        tempPath.lineTo(mx + gateW * 0.64f, topBarY + 18f)
        tempPath.lineTo(mx - gateW * 0.64f, topBarY + 18f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        // Lower Nuki tie-beam + central plaque
        canvas.drawRect(mx - gateW * 0.58f, midBarY, mx + gateW * 0.58f, midBarY + 24f, scratchFillPaint)
        canvas.drawRect(mx - 18f, topBarY + 16f, mx + 18f, midBarY + 4f, scratchFillPaint)
        // Crisp crimson-gold rim highlight along the Torii gate
        scratchStrokePaint.color = Color.argb(150, 229, 57, 53)
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawLine(mx - gateW * 0.70f, topBarY - 24f, mx + gateW * 0.70f, topBarY - 24f, scratchStrokePaint)
        canvas.drawLine(mx - gateW * 0.5f, topBarY + 18f, mx - gateW * 0.5f, groundY, scratchStrokePaint)
        canvas.drawLine(mx + gateW * 0.5f, topBarY + 18f, mx + gateW * 0.5f, groundY, scratchStrokePaint)

        // 5. Swaying Bamboo Stalks in Depth Parallax on Left & Right
        for (b in 0 until 8) {
            val isLeft = b < 4
            val baseX = if (isLeft) 34f + b * 44f else w - 34f - (b - 4) * 44f
            val sway = sin(t * 1.3f + b * 0.9f) * 18f
            scratchStrokePaint.color = Color.argb(if (b % 2 == 0) 210 else 130, 12, 16, 24)
            scratchStrokePaint.strokeWidth = if (b % 2 == 0) 11f else 7f
            canvas.drawLine(baseX, groundY, baseX + sway, 220f + (b % 3) * 90f, scratchStrokePaint)
        }

        // 6. Drifting Glowing Sakura (Cherry Blossom) Petals blowing across the wind!
        for (p in 0 until 26) {
            val seed = p * 53.7f
            val px = ((w - ((t * (78f + (p % 4) * 24f) + seed * 17f) % (w + 80f))) + 40f)
            val py = ((t * (38f + (p % 3) * 18f) + seed * 23f) % (groundY - 120f)) + 100f
            val flutter = sin(t * 5.2f + p) * 5f
            scratchFillPaint.color = if (p % 3 == 0) Color.argb(200, 255, 210, 225) else Color.argb(175, 255, 128, 171)
            tempRect.set(px - 6f, py - 3.5f + flutter, px + 6f, py + 3.5f + flutter)
            canvas.drawOval(tempRect, scratchFillPaint)
        }

        // 7. Moonlit Wooden Temple Bridge Floor + Shimmering Water Reflection
        scratchFillPaint.color = 0xFF0A0B14.toInt()
        canvas.drawRect(0f, groundY, w, h, scratchFillPaint)
        // Shimmering moon reflection on dark river below the bridge
        scratchFillPaint.color = if (isEclipse) Color.argb(55, 220, 30, 55) else Color.argb(48, 255, 240, 200)
        tempRect.set(w * 0.24f, groundY + 12f, w * 0.76f, groundY + 56f)
        canvas.drawOval(tempRect, scratchFillPaint)
        // Wooden bridge planks
        scratchStrokePaint.color = Color.argb(90, 120, 75, 65)
        scratchStrokePaint.strokeWidth = 2.5f
        for (k in 0..12) {
            val bx = w * k / 12f
            canvas.drawLine(bx, groundY, bx, groundY + 26f, scratchStrokePaint)
        }
        // Crisp ivory-gold moonlit floor edge
        scratchStrokePaint.color = 0xFFFFE0B2.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawLine(0f, groundY, w, groundY, scratchStrokePaint)
        scratchStrokePaint.color = Color.argb(160, 229, 57, 53)
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawLine(0f, groundY + 5f, w, groundY + 5f, scratchStrokePaint)

        // 8. Dark Ink Vignette
        scratchFillPaint.color = Color.argb(95, 4, 5, 12)
        canvas.drawRect(0f, 0f, w, 46f, scratchFillPaint)
        canvas.drawRect(0f, 0f, 26f, h, scratchFillPaint)
        canvas.drawRect(w - 26f, 0f, w, h, scratchFillPaint)
    }

    private fun drawKurohaneBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val internal = state.internal
        val t = state.elapsedTime
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val st = internal.nkgState
        val facing = if (boss.facingDir >= 0) 1f else -1f
        val hitFlash = boss.hitFlashTimer > 0f

        // 1. Golden Blade Afterimages during Iaijutsu Dash / Slam
        val afters = internal.nkgAfterimages
        var idx = 0
        while (idx + 2 < afters.size) {
            val ax = afters[idx]
            val ay = afters[idx + 1]
            val aAlpha = (afters[idx + 2] * 145f).toInt().coerceIn(0, 150)
            if (aAlpha > 8) {
                scratchFillPaint.color = Color.argb(aAlpha, 255, 200, 65)
                tempPath.reset()
                tempPath.moveTo(ax, ay - r * 1.15f)
                tempPath.lineTo(ax + r * 0.60f, ay + r * 0.85f)
                tempPath.lineTo(ax - r * 0.60f, ay + r * 0.85f)
                tempPath.close()
                canvas.drawPath(tempPath, scratchFillPaint)
            }
            idx += 3
        }

        // 2. Telegraphs (Blazing White-Gold Iaijutsu Cross-Glint / Leap Target Line!)
        if (st == 2) {
            // IAIJUTSU SHEATH CROSS-GLINT!
            val gx = x + facing * 22f
            val gy = y + 12f
            val star = 44f + sin(t * 36f) * 16f
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 5f
            canvas.drawLine(gx - star * 1.6f, gy, gx + star * 1.6f, gy, scratchStrokePaint)
            canvas.drawLine(gx, gy - star, gx, gy + star, scratchStrokePaint)
            scratchFillPaint.color = 0xFFFFFFFF.toInt()
            canvas.drawCircle(gx, gy, 10f, scratchFillPaint)
        } else if (st == 6) {
            // SAKURA LEAP DOWNWARD TARGET LINE
            scratchStrokePaint.color = Color.argb(170, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawLine(x, y, internal.nkgTargetX, internal.nkgTargetY + r, scratchStrokePaint)
            canvas.drawCircle(internal.nkgTargetX, internal.nkgTargetY + r - 6f, 18f + sin(t * 24f) * 5f, scratchStrokePaint)
        }

        val crouch = if (st == 2 || st == 12 || boss.isStunned) 18f else 0f
        val capeSweep = when (st) {
            3 -> -facing * 44f
            7 -> 0f
            else -> sin(t * 3.4f) * 10f - facing * 14f
        }

        // 3. Flowing Crimson-Gold Jinbaori Warlord Cape
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF7B1018.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 28f, y - 30f + crouch)
        tempPath.lineTo(x + 28f, y - 30f + crouch)
        tempPath.lineTo(x + 56f + capeSweep, y + 66f)
        tempPath.lineTo(x + capeSweep * 0.5f, y + 80f)
        tempPath.lineTo(x - 56f + capeSweep, y + 66f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // 4. Black-and-Gold O-Yoroi Samurai Armor Torso & Shoulder Plates (Sode)
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF17131A.toInt()
        tempRect.set(x - 26f, y - 28f + crouch, x + 26f, y + 52f)
        canvas.drawRoundRect(tempRect, 12f, 12f, scratchFillPaint)
        // Gold armor lamellar bands
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 3f
        for (band in 0 until 4) {
            val by = y - 10f + crouch + band * 14f
            canvas.drawLine(x - 22f, by, x + 22f, by, scratchStrokePaint)
        }
        // Layered Shoulder Guards (Sode)
        scratchFillPaint.color = 0xFF211A24.toInt()
        tempRect.set(x - 46f, y - 28f + crouch, x - 20f, y + 10f + crouch)
        canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
        canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)
        tempRect.set(x + 20f, y - 28f + crouch, x + 46f, y + 10f + crouch)
        canvas.drawRoundRect(tempRect, 8f, 8f, scratchFillPaint)
        canvas.drawRoundRect(tempRect, 8f, 8f, scratchStrokePaint)

        // 5. Iconic Horned Kabuto Helmet + Golden Crescent Crest (Maedate) + Menpo Mask
        val headY = y - 48f + crouch
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF141118.toInt()
        // Helmet bowl + neck guard (Shikoro)
        tempPath.reset()
        tempPath.moveTo(x - 32f, headY + 12f)
        tempPath.lineTo(x - 24f, headY - 20f)
        tempPath.lineTo(x, headY - 28f)
        tempPath.lineTo(x + 24f, headY - 20f)
        tempPath.lineTo(x + 32f, headY + 12f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Sweeping Golden Crescent Horns (Maedate)
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 6f
        tempRect.set(x - 38f, headY - 62f, x + 38f, headY - 6f)
        canvas.drawArc(tempRect, 18f, 144f, false, scratchStrokePaint)

        // Fierce Glowing Amber Samurai Eyes
        scratchFillPaint.color = 0xFFFFAB00.toInt()
        canvas.drawCircle(x - 9f + facing * 3f, headY - 2f, 4.5f, scratchFillPaint)
        canvas.drawCircle(x + 9f + facing * 3f, headY - 2f, 4.5f, scratchFillPaint)

        // 6. Massive Curved Odachi Blade
        val bladeBaseX = x + facing * 14f
        val bladeBaseY = y + 8f + crouch
        val bladeTipX = if (st == 2) x - facing * 64f else x + facing * 108f
        val bladeTipY = if (st == 2) y + 20f + crouch else y - 28f + crouch
        scratchStrokePaint.color = 0xFFECEFF1.toInt()
        scratchStrokePaint.strokeWidth = 6f
        canvas.drawLine(bladeBaseX, bladeBaseY, bladeTipX, bladeTipY, scratchStrokePaint)
        scratchStrokePaint.color = 0xFFFFFFFF.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawLine(bladeBaseX, bladeBaseY, bladeTipX, bladeTipY, scratchStrokePaint)

        // 7. Sweeping Moon-Gold Iaijutsu Crescent Slash Arc!
        if (internal.nkgSlashArcTimer > 0f || st == 3 || st == 7) {
            val slashAlpha = if (internal.nkgSlashArcTimer > 0f) (internal.nkgSlashArcTimer * 4f).coerceIn(0.4f, 1f) else 0.9f
            val arcR = r * 1.85f
            tempRect.set(x - arcR, y - arcR, x + arcR, y + arcR)
            val startAng = if (facing > 0f) -72f else 108f
            scratchStrokePaint.color = Color.argb((slashAlpha * 235).toInt(), 255, 213, 79)
            scratchStrokePaint.strokeWidth = 18f
            canvas.drawArc(tempRect, startAng, 144f, false, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb((slashAlpha * 250).toInt(), 255, 255, 255)
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawArc(tempRect, startAng + 10f, 124f, false, scratchStrokePaint)
        }

        if (st == 12 || boss.isStunned) {
            drawCenteredBadge(canvas, "POSTURA SPEZZATA! (x1.5)", x, y - r - 44f, 0xFFFFD54F.toInt())
        }

        val label = when (boss.phase) {
            1 -> "FASE 1/3 • VIA DELLA LAMA"
            2 -> "FASE 2/3 • TEMPESTA DI SAKURA"
            else -> "FASE 3/3 • ECLISSI DEL RONIN"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(label, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawSamuraiHero(canvas: Canvas, player: Player, t: Float) {
        val x = player.x
        val y = player.y
        val dir = if (player.facingDir >= 0) 1f else -1f
        if (player.isInvulnerable && ((t * 24f).toInt() % 2 == 0)) {
            scratchFillPaint.color = Color.argb(80, 255, 240, 200)
            canvas.drawCircle(x, y, player.radius * 1.15f, scratchFillPaint)
        }

        // 1. Billowing Indigo Ronin Scarf & Haori Coat
        val trail = (-player.vx * 0.045f).coerceIn(-26f, 26f) - dir * 12f
        val lift = (player.vy * 0.02f).coerceIn(-12f, 12f)
        // Flowing crimson-indigo scarf ribbon
        scratchStrokePaint.color = 0xFFE53935.toInt()
        scratchStrokePaint.strokeWidth = 7f
        canvas.drawLine(x - dir * 6f, y - 6f, x + trail * 1.45f, y + 6f + sin(t * 14f) * 5f + lift, scratchStrokePaint)

        // Indigo Haori + Dark Hakama
        scratchFillPaint.color = 0xFF1E2D4A.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 15f, y - 8f)
        tempPath.lineTo(x + 15f, y - 8f)
        tempPath.lineTo(x + 22f + trail * 0.5f, y + 32f)
        tempPath.lineTo(x - 22f + trail * 0.5f, y + 32f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF090D16.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // 2. Iconic Conical Straw Kasa Hat (Ronin Silhouette!)
        val headY = y - 18f
        scratchFillPaint.color = 0xFF141824.toInt()
        canvas.drawCircle(x, headY + 4f, 12f, scratchFillPaint)
        // Wide conical bamboo Kasa hat
        scratchFillPaint.color = 0xFFE6C88A.toInt()
        tempPath.reset()
        tempPath.moveTo(x, headY - 22f)
        tempPath.lineTo(x + 34f, headY + 3f)
        tempPath.lineTo(x - 34f, headY + 3f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF4E342E.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // 3. Gleaming Curved Katana (No Shield — Pure Blade!)
        val katBaseX = x + dir * 12f
        val katBaseY = y + 6f
        val katTipX = if (player.isAttacking) x + dir * 86f else x + dir * 52f
        val katTipY = if (player.isAttacking) y - 14f else y + 14f
        scratchStrokePaint.color = 0xFFECEFF1.toInt()
        scratchStrokePaint.strokeWidth = 5f
        canvas.drawLine(katBaseX, katBaseY, katTipX, katTipY, scratchStrokePaint)
        scratchStrokePaint.color = 0xFFFFFFFF.toInt()
        scratchStrokePaint.strokeWidth = 2f
        canvas.drawLine(katBaseX, katBaseY, katTipX, katTipY, scratchStrokePaint)

        // 4. Sweeping White-Gold Iaijutsu Crescent Slash Arc!
        if (player.isAttacking) {
            val slashCx = x + dir * 34f
            val slashCy = y - 4f
            val arcR = 78f
            tempRect.set(slashCx - arcR, slashCy - arcR * 0.78f, slashCx + arcR, slashCy + arcR * 0.78f)
            val startAngle = if (dir > 0f) -78f else 102f
            scratchStrokePaint.color = Color.argb(175, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 20f
            canvas.drawArc(tempRect, startAngle, 156f, false, scratchStrokePaint)
            scratchStrokePaint.color = 0xFFFFFFFF.toInt()
            scratchStrokePaint.strokeWidth = 9f
            canvas.drawArc(tempRect, startAngle + 8f, 140f, false, scratchStrokePaint)
        }
    }

    private fun drawEventHorizonBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val phase = state.boss.phase

        // 1. Deep Obsidian Space Opera Gradient
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                0xFF020208.toInt(),
                0xFF09061A.toInt(),
                0xFF140826.toInt(),
                0xFF04030D.toInt()
            ),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
        skyGradientPaint.shader = null

        // 2. Multi-Layer Parallax Starfield (64 twinkling stars)
        for (s in 0 until 64) {
            val seed = s * 91.37f
            val sx = ((seed * 31.7f) % w + w) % w
            val sy = ((seed * 17.3f + t * (14f + (s % 4) * 14f)) % h + h) % h
            val twinkle = (110 + ((sin(t * 3.5f + s) + 1f) * 70f).toInt()).coerceIn(60, 255)
            scratchFillPaint.color = when (s % 5) {
                0 -> Color.argb(twinkle, 255, 224, 178)
                1 -> Color.argb(twinkle, 180, 235, 255)
                2 -> Color.argb(twinkle, 230, 175, 255)
                else -> Color.argb(twinkle, 255, 255, 255)
            }
            canvas.drawCircle(sx, sy, if (s % 7 == 0) 3.2f else 1.8f, scratchFillPaint)
        }

        // 3. Giant Gargantua Black Hole Centerpiece (Interstellar Gravitational Lensing!)
        val bx = w * 0.5f
        val by = h * 0.44f
        val bhR = 138f + if (phase == 3) sin(t * 6f) * 10f else 0f

        // Relativistic Polar Light Jets (vertical cosmic shafts)
        scratchFillPaint.color = Color.argb(if (phase == 3) 48 else 28, 170, 80, 255)
        canvas.drawRect(bx - 28f, 0f, bx + 28f, h, scratchFillPaint)
        scratchFillPaint.color = Color.argb(if (phase == 3) 56 else 32, 255, 190, 100)
        canvas.drawRect(bx - 10f, 0f, bx + 10f, h, scratchFillPaint)

        // Outer Cosmic Accretion Glow
        scratchFillPaint.color = Color.argb(38, 255, 145, 0)
        canvas.drawCircle(bx, by, bhR * 2.55f, scratchFillPaint)
        scratchFillPaint.color = Color.argb(46, 180, 40, 255)
        canvas.drawCircle(bx, by, bhR * 1.90f, scratchFillPaint)

        // Back-half Gravitational Lensing Halo (light bent over & under the black hole!)
        scratchStrokePaint.color = Color.argb(175, 255, 171, 64)
        scratchStrokePaint.strokeWidth = 14f
        canvas.drawCircle(bx, by, bhR * 1.14f, scratchStrokePaint)
        scratchStrokePaint.color = Color.argb(210, 255, 243, 224)
        scratchStrokePaint.strokeWidth = 5f
        canvas.drawCircle(bx, by, bhR * 1.07f, scratchStrokePaint)

        // Event Horizon Void Core (Pure Pitch-Black Singularity)
        scratchFillPaint.color = 0xFF020105.toInt()
        canvas.drawCircle(bx, by, bhR, scratchFillPaint)

        // Sweeping Tilted Accretion Disk Rings in Front of the Black Hole!
        val diskW = bhR * 2.95f
        val diskH = bhR * 0.48f
        scratchStrokePaint.color = Color.argb(135, 224, 64, 251)
        scratchStrokePaint.strokeWidth = 18f
        tempRect.set(bx - diskW, by - diskH, bx + diskW, by + diskH)
        canvas.drawOval(tempRect, scratchStrokePaint)

        scratchStrokePaint.color = Color.argb(220, 255, 171, 64)
        scratchStrokePaint.strokeWidth = 10f
        tempRect.set(bx - diskW * 0.88f, by - diskH * 0.78f, bx + diskW * 0.88f, by + diskH * 0.78f)
        canvas.drawOval(tempRect, scratchStrokePaint)

        scratchStrokePaint.color = Color.argb(230, 255, 248, 225)
        scratchStrokePaint.strokeWidth = 3.5f
        tempRect.set(bx - diskW * 0.78f, by - diskH * 0.62f, bx + diskW * 0.78f, by + diskH * 0.62f)
        canvas.drawOval(tempRect, scratchStrokePaint)

        // Orbiting incandescent matter streaks along the accretion ellipse
        for (m in 0 until 14) {
            val ang = t * (1.2f + (m % 3) * 0.45f) + m * 0.48f
            val ox = bx + cos(ang) * (diskW * (0.68f + (m % 3) * 0.14f))
            val oy = by + sin(ang) * (diskH * (0.68f + (m % 3) * 0.14f))
            scratchFillPaint.color = if (m % 2 == 0) 0xFFFFE082.toInt() else 0xFFE040FB.toInt()
            canvas.drawCircle(ox, oy, 3.8f, scratchFillPaint)
        }
    }

    private fun drawSingularityBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val internal = state.internal
        val t = state.elapsedTime
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val hitFlash = boss.hitFlashTimer > 0f

        // 1. Expanding Gravitational Lensing Pulse Rings (when pulling player!)
        if (internal.nkgState == 3 || internal.nkgCloakOpen > 0.1f) {
            for (k in 0 until 3) {
                val p = ((t * 1.4f + k * 0.33f) % 1f)
                val ringR = r * 1.2f + (1f - p) * 240f // inward pulling rings!
                scratchStrokePaint.color = Color.argb((p * 175).toInt(), 224, 64, 251)
                scratchStrokePaint.strokeWidth = 4f
                canvas.drawCircle(x, y, ringR, scratchStrokePaint)
            }
        }

        // 2. Counter-Rotating Golden Astrolabe / Dyson Rings
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate((t * 48f) % 360f)
        scratchStrokePaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFFFFAB40.toInt()
        scratchStrokePaint.strokeWidth = 5f
        tempRect.set(-r * 1.45f, -r * 0.52f, r * 1.45f, r * 0.52f)
        canvas.drawOval(tempRect, scratchStrokePaint)
        canvas.rotate(-((t * 96f) % 360f))
        scratchStrokePaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFFE040FB.toInt()
        scratchStrokePaint.strokeWidth = 4f
        tempRect.set(-r * 1.32f, -r * 0.46f, r * 1.32f, r * 0.46f)
        canvas.drawOval(tempRect, scratchStrokePaint)
        canvas.restore()

        // 3. Crystalline Biomechanical Wing-Pylons (Left & Right)
        for (side in floatArrayOf(-1f, 1f)) {
            scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF151026.toInt()
            tempPath.reset()
            tempPath.moveTo(x + side * 34f, y - 22f)
            tempPath.lineTo(x + side * 124f, y - 54f + sin(t * 4f) * 8f)
            tempPath.lineTo(x + side * 102f, y + 18f)
            tempPath.lineTo(x + side * 42f, y + 36f)
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFFAB40.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawPath(tempPath, scratchStrokePaint)
            // Glowing violet plasma vein on each wing
            scratchStrokePaint.color = 0xFFE040FB.toInt()
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawLine(x + side * 48f, y - 8f, x + side * 108f, y - 34f + sin(t * 4f) * 6f, scratchStrokePaint)
        }

        // 4. Celestial Crown Shell & Pulsing Event Horizon Core
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF1C1433.toInt()
        canvas.drawCircle(x, y, r * 0.84f, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawCircle(x, y, r * 0.84f, scratchStrokePaint)

        // Incandescent amber photon corona + pitch-black singularity eye
        val corePulse = 1f + sin(t * 9f) * 0.08f
        scratchFillPaint.color = 0xFFFFAB40.toInt()
        canvas.drawCircle(x, y, r * 0.56f * corePulse, scratchFillPaint)
        scratchFillPaint.color = 0xFF04020A.toInt()
        canvas.drawCircle(x, y, r * 0.40f, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFFFFF.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawCircle(x, y, r * 0.42f, scratchStrokePaint)

        val label = when (boss.phase) {
            1 -> "FASE 1/3 • ORBITA DI ACCRESCIMENTO"
            2 -> "FASE 2/3 • LENTE GRAVITAZIONALE"
            else -> "FASE 3/3 • COLLASSO SUPERNOVA"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(label, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawStarfighterHero(canvas: Canvas, player: Player, t: Float) {
        val x = player.x
        val y = player.y
        if (player.isInvulnerable && ((t * 24f).toInt() % 2 == 0)) {
            scratchFillPaint.color = Color.argb(80, 0, 229, 255)
            canvas.drawCircle(x, y, player.radius * 1.25f, scratchFillPaint)
        }

        val angleDeg = (player.angle * 180f / kotlin.math.PI.toFloat()) + 90f
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angleDeg)

        // 1. Twin Cyan Plasma Engine Thruster Plumes (flickering!)
        val thrustLen = 22f + sin(t * 48f) * 8f + (kotlin.math.hypot(player.vx, player.vy) * 0.03f)
        for (side in floatArrayOf(-11f, 11f)) {
            scratchFillPaint.color = Color.argb(180, 0, 229, 255)
            tempPath.reset()
            tempPath.moveTo(side - 6f, 22f)
            tempPath.lineTo(side + 6f, 22f)
            tempPath.lineTo(side, 22f + thrustLen)
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)
            scratchFillPaint.color = 0xFFFFFFFF.toInt()
            canvas.drawCircle(side, 24f, 3.8f, scratchFillPaint)
        }

        // 2. Swept-Forward Metallic Cobalt & White Interceptor Wings
        scratchFillPaint.color = 0xFF1565C0.toInt()
        tempPath.reset()
        tempPath.moveTo(0f, -14f)
        tempPath.lineTo(38f, 14f)
        tempPath.lineTo(32f, 26f)
        tempPath.lineTo(12f, 18f)
        tempPath.lineTo(-12f, 18f)
        tempPath.lineTo(-32f, 26f)
        tempPath.lineTo(-38f, 14f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF80DEEA.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Twin Wing Plasma Cannon Tips
        scratchFillPaint.color = 0xFF00E5FF.toInt()
        canvas.drawRect(-35f, 4f, -29f, 16f, scratchFillPaint)
        canvas.drawRect(29f, 4f, 35f, 16f, scratchFillPaint)

        // 3. Sleek White-Silver Fuselage Nose
        scratchFillPaint.color = 0xFFF5F7FA.toInt()
        tempPath.reset()
        tempPath.moveTo(0f, -40f)
        tempPath.lineTo(15f, 22f)
        tempPath.lineTo(0f, 14f)
        tempPath.lineTo(-15f, 22f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF0D1B2A.toInt()
        scratchStrokePaint.strokeWidth = 2.8f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // 4. Glowing Cyan-Gold Glass Cockpit Canopy
        scratchFillPaint.color = 0xFF00E5FF.toInt()
        tempRect.set(-6f, -18f, 6f, 2f)
        canvas.drawOval(tempRect, scratchFillPaint)
        scratchFillPaint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(-2f, -11f, 2.2f, scratchFillPaint)

        canvas.restore()
    }

    private fun drawDmc3OperaBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val groundY = state.groundY
        val elecLevel = state.internal.nkgCloakOpen // 0f = normal, ~0.5f = telegraph, 1f = ELECTRIFIED FLOOR!

        // 1. Temen-ni-gru Underground Opera Hall (Obsidian -> Deep Royal Violet -> Crimson Gloom)
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                0xFF06020C.toInt(),
                0xFF1A072B.toInt(),
                0xFF2E0B38.toInt(),
                0xFF100419.toInt()
            ),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
        skyGradientPaint.shader = null

        // 2. Giant Gilded Baroque Pipe Organ & Stained Rose Arch in the Center Back
        val cx = w * 0.5f
        val organTopY = 230f
        // Violet stained glass halo behind the pipe organ
        scratchFillPaint.color = Color.argb(48, 224, 64, 251)
        canvas.drawCircle(cx, 520f, 290f, scratchFillPaint)
        scratchFillPaint.color = Color.argb(38, 0, 229, 255)
        canvas.drawCircle(cx, 520f, 195f, scratchFillPaint)
        // Gilded organ pipes (symmetrical gothic cathedral silhouette!)
        for (p in -7..7) {
            val px = cx + p * 24f
            val pipeH = 380f - abs(p) * 32f
            val pyTop = groundY - 220f - pipeH
            scratchFillPaint.color = if (p % 2 == 0) 0xFF3E2723.toInt() else 0xFF4E342E.toInt()
            canvas.drawRect(px - 8f, pyTop, px + 8f, groundY - 120f, scratchFillPaint)
            scratchStrokePaint.color = Color.argb(140, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 2f
            canvas.drawLine(px - 8f, pyTop, px - 8f, groundY - 120f, scratchStrokePaint)
        }
        // Ornate Gothic Proscenium Arch
        scratchStrokePaint.color = Color.argb(165, 255, 213, 79)
        scratchStrokePaint.strokeWidth = 5f
        tempRect.set(w * 0.14f, organTopY, w * 0.86f, groundY + 120f)
        canvas.drawArc(tempRect, 180f, 180f, false, scratchStrokePaint)

        // 3. Grand Crimson Velvet Opera Curtains (Left & Right Proscenium)
        for (side in intArrayOf(-1, 1)) {
            val edgeX = if (side < 0) 0f else w
            scratchFillPaint.color = 0xFF3A0618.toInt()
            tempPath.reset()
            tempPath.moveTo(edgeX, 0f)
            tempPath.lineTo(edgeX - side * 185f, 0f)
            tempPath.lineTo(edgeX - side * 125f, 460f)
            tempPath.lineTo(edgeX - side * 155f, 880f)
            tempPath.lineTo(edgeX - side * 85f, groundY)
            tempPath.lineTo(edgeX, groundY)
            tempPath.close()
            canvas.drawPath(tempPath, scratchFillPaint)
            // Gold braided curtain trim
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawLine(edgeX - side * 185f, 0f, edgeX - side * 125f, 460f, scratchStrokePaint)
            canvas.drawLine(edgeX - side * 125f, 460f, edgeX - side * 155f, 880f, scratchStrokePaint)
            canvas.drawLine(edgeX - side * 155f, 880f, edgeX - side * 85f, groundY, scratchStrokePaint)
        }

        // 4. Floating Electric Violet Sparks & Distant Bat Silhouettes
        for (k in 0 until 24) {
            val seed = k * 67.3f
            val sx = ((seed * 21.1f + sin(t * 1.4f + k) * 32f) % w + w) % w
            val sy = groundY - (((t * (54f + (k % 4) * 18f) + seed * 13f) % (groundY - 140f)))
            val alpha = (95 + ((sin(t * 6f + k) + 1f) * 75f).toInt()).coerceIn(40, 235)
            scratchFillPaint.color = if (k % 2 == 0) Color.argb(alpha, 224, 64, 251) else Color.argb(alpha, 0, 229, 255)
            canvas.drawCircle(sx, sy, if (k % 3 == 0) 3.8f else 2.4f, scratchFillPaint)
        }

        // 5. Marbled Opera Stage Floor (Electrifies with Violet-Cyan Lightning during "NOW YOU'VE BECOME MINE!"!)
        scratchFillPaint.color = 0xFF12081C.toInt()
        canvas.drawRect(0f, groundY, w, h, scratchFillPaint)
        scratchStrokePaint.color = Color.argb(95, 180, 90, 220)
        scratchStrokePaint.strokeWidth = 2.5f
        for (tile in 0..10) {
            val tx = w * tile / 10f
            canvas.drawLine(tx, groundY, tx + (tx - cx) * 0.22f, h, scratchStrokePaint)
        }

        if (elecLevel > 0.1f) {
            val isActive = elecLevel >= 0.85f
            // Electrified stage floor glow + crackling jagged lightning arcs across the entire floor!
            scratchFillPaint.color = if (isActive) Color.argb(115, 0, 229, 255) else Color.argb(55, 224, 64, 251)
            canvas.drawRect(0f, groundY - (if (isActive) 22f else 8f), w, groundY + 34f, scratchFillPaint)

            scratchStrokePaint.color = if (isActive) 0xFF00E5FF.toInt() else 0xFFE040FB.toInt()
            scratchStrokePaint.strokeWidth = if (isActive) 5.5f else 3f
            val segs = 20
            var prevX = 0f
            var prevY = groundY
            for (s in 1..segs) {
                val nx = w * s / segs
                val jitter = sin(t * 48f + s * 2.7f) * (if (isActive) 22f else 8f)
                val ny = groundY - abs(jitter)
                canvas.drawLine(prevX, prevY, nx, ny, scratchStrokePaint)
                prevX = nx
                prevY = ny
            }
            if (isActive) {
                drawCenteredBadge(canvas, "⚡ PALCO ELETTRIFICATO! SALTA! ⚡", cx, groundY - 46f, 0xFF00E5FF.toInt())
            } else {
                drawCenteredBadge(canvas, "⚡ ATTENZIONE AL PALCO! ⚡", cx, groundY - 42f, 0xFFE040FB.toInt())
            }
        }

        // Crisp golden-violet stage edge
        scratchStrokePaint.color = if (elecLevel >= 0.85f) 0xFF00E5FF.toInt() else 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawLine(0f, groundY, w, groundY, scratchStrokePaint)

        // 6. Gothic Opera Vignette
        scratchFillPaint.color = Color.argb(105, 5, 2, 10)
        canvas.drawRect(0f, 0f, w, 48f, scratchFillPaint)
        canvas.drawRect(0f, 0f, 28f, h, scratchFillPaint)
        canvas.drawRect(w - 28f, 0f, w, h, scratchFillPaint)
    }

    private fun drawNevanDmc3Boss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val internal = state.internal
        val t = state.elapsedTime
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val st = internal.nkgState
        val facing = if (boss.facingDir >= 0) 1f else -1f
        val hitFlash = boss.hitFlashTimer > 0f
        val hasBatCloak = boss.armor > 0

        // 1. Translucent Violet Lightning Afterimages during Scythe Dash / Vampire Kiss
        val afters = internal.nkgAfterimages
        var idx = 0
        while (idx + 2 < afters.size) {
            val ax = afters[idx]
            val ay = afters[idx + 1]
            val aAlpha = (afters[idx + 2] * 140f).toInt().coerceIn(0, 145)
            if (aAlpha > 8) {
                scratchFillPaint.color = if (st == 9) Color.argb(aAlpha, 255, 23, 68) else Color.argb(aAlpha, 224, 64, 251)
                canvas.drawCircle(ax, ay, r * 0.72f, scratchFillPaint)
            }
            idx += 3
        }

        // 2. Vampire Kiss Crimson-Magenta Heart Aura (States 8 & 9!)
        if (st == 8 || st == 9) {
            val pulse = 1f + sin(t * 24f) * 0.12f
            scratchStrokePaint.color = 0xFFFF1744.toInt()
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawCircle(x, y, r * 1.42f * pulse, scratchStrokePaint)
            scratchFillPaint.color = Color.argb(65, 255, 23, 68)
            canvas.drawCircle(x, y, r * 1.25f * pulse, scratchFillPaint)
        }

        // 3. Swirling Fiery Crimson-Auburn Hair + Vampiric Silhouette
        val kneel = if (st == 12 || boss.isStunned) 18f else 0f
        // Flowing crimson hair tendrils
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFFD50032.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 24f, y - 58f + kneel)
        tempPath.lineTo(x + 24f, y - 58f + kneel)
        tempPath.lineTo(x + 48f + sin(t * 5f) * 10f, y + 18f + kneel)
        tempPath.lineTo(x + 28f, y + 48f)
        tempPath.lineTo(x - 28f, y + 48f)
        tempPath.lineTo(x - 48f + sin(t * 5f + 1.5f) * 10f, y + 18f + kneel)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)

        // Slender Obsidian-Violet Opera Dress / Torso
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF1D082C.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 16f, y - 22f + kneel)
        tempPath.lineTo(x + 16f, y - 22f + kneel)
        tempPath.lineTo(x + 36f, y + 62f)
        tempPath.lineTo(x - 36f, y + 62f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFFE040FB.toInt()
        scratchStrokePaint.strokeWidth = 2.8f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Pale Gothic Face + Glowing Electric Violet Eyes
        val headY = y - 42f + kneel
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFFF3E5F5.toInt()
        canvas.drawCircle(x, headY, 20f, scratchFillPaint)
        scratchStrokePaint.color = 0xFF12051A.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawCircle(x, headY, 20f, scratchStrokePaint)
        scratchFillPaint.color = 0xFFE040FB.toInt()
        canvas.drawCircle(x - 7f + facing * 2f, headY - 1f, 4f, scratchFillPaint)
        canvas.drawCircle(x + 7f + facing * 2f, headY - 1f, 4f, scratchFillPaint)

        // 4. LIVING ORBITING BAT CLOAK (Shrinks visibly as Dante shreds her armor!)
        if (hasBatCloak && boss.maxArmor > 0) {
            val ratio = (boss.armor.toFloat() / boss.maxArmor.toFloat()).coerceIn(0f, 1f)
            val batCount = kotlin.math.max(2, (ratio * 12f).toInt())
            // Electric violet barrier shimmer
            scratchStrokePaint.color = Color.argb(145, 224, 64, 251)
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawCircle(x, y, r * 1.18f, scratchStrokePaint)
            scratchStrokePaint.color = Color.argb(120, 0, 229, 255)
            scratchStrokePaint.strokeWidth = 2f
            canvas.drawCircle(x, y, r * 1.24f, scratchStrokePaint)

            for (b in 0 until batCount) {
                val ang = t * 3.8f + b * (2f * kotlin.math.PI.toFloat() / batCount)
                val bx = x + cos(ang) * (r * 1.18f)
                val by = y + sin(ang) * (r * 1.05f)
                val flap = sin(t * 22f + b * 1.4f) * 10f
                scratchFillPaint.color = 0xFF1A0626.toInt()
                tempPath.reset()
                tempPath.moveTo(bx, by)
                tempPath.lineTo(bx - 16f, by - 7f + flap)
                tempPath.lineTo(bx - 8f, by + 6f)
                tempPath.lineTo(bx, by + 2f)
                tempPath.lineTo(bx + 8f, by + 6f)
                tempPath.lineTo(bx + 16f, by - 7f + flap)
                tempPath.close()
                canvas.drawPath(tempPath, scratchFillPaint)
                scratchStrokePaint.color = 0xFFE040FB.toInt()
                scratchStrokePaint.strokeWidth = 1.8f
                canvas.drawPath(tempPath, scratchStrokePaint)
            }
        }

        // 5. Electric Scythe Spin Slash Arc (States 6 & 7!)
        if (internal.nkgSlashArcTimer > 0f || st == 7) {
            val arcR = r * 1.65f
            tempRect.set(x - arcR, y - arcR, x + arcR, y + arcR)
            val spinAng = (t * 720f) % 360f
            scratchStrokePaint.color = 0xFFE040FB.toInt()
            scratchStrokePaint.strokeWidth = 14f
            canvas.drawArc(tempRect, spinAng, 130f, false, scratchStrokePaint)
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawArc(tempRect, spinAng + 180f, 130f, false, scratchStrokePaint)
        }

        // 6. Iconic DMC3 Voice Callouts & Shield Status Badges
        if (internal.sigridShoutTimer > 0f && internal.sigridShoutText.isNotEmpty()) {
            drawCenteredBadge(canvas, "\"${internal.sigridShoutText}\"", x, y - r - 64f, 0xFFE040FB.toInt())
        }
        when {
            st == 12 || boss.isStunned -> drawCenteredBadge(canvas, "SCUDO SPEZZATO! ATTACCA! (x1.5)", x, y - r - 28f, 0xFFFFD54F.toInt())
            hasBatCloak -> drawCenteredBadge(canvas, "SCUDO PIPISTRELLI (0 DANNO HP)", x, y - r - 28f, 0xFFE040FB.toInt())
        }

        // 7. DMC3 Style Rank Meter (D -> C -> B -> A -> S -> SS -> SSS!)
        val pts = internal.nkgHitsToStagger
        val (rankLetter, rankWord, rankColor) = when {
            pts >= 19 -> Triple("SSS", "SSSTYLISH!!", 0xFFFF1744.toInt())
            pts >= 15 -> Triple("SS", "SSHOWTIME!", 0xFFFF5252.toInt())
            pts >= 12 -> Triple("S", "STYLISH!", 0xFFFFAB40.toInt())
            pts >= 9 -> Triple("A", "ANARCHIC!", 0xFFFFD54F.toInt())
            pts >= 6 -> Triple("B", "BRUTAL!", 0xFFE040FB.toInt())
            pts >= 3 -> Triple("C", "CRAZY!", 0xFF00E5FF.toInt())
            else -> Triple("D", "DOPE!", 0xFFB0BEC5.toInt())
        }
        val rx = state.worldWidth - 96f
        val ry = 228f
        scratchFillPaint.color = Color.argb(185, 16, 6, 24)
        tempRect.set(rx - 68f, ry - 32f, rx + 52f, ry + 34f)
        canvas.drawRoundRect(tempRect, 14f, 14f, scratchFillPaint)
        scratchStrokePaint.color = rankColor
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawRoundRect(tempRect, 14f, 14f, scratchStrokePaint)
        val prevColor = phaseBadgePaint.color
        val prevSize = phaseBadgePaint.textSize
        phaseBadgePaint.color = rankColor
        phaseBadgePaint.textAlign = Paint.Align.CENTER
        phaseBadgePaint.textSize = 36f
        canvas.drawText(rankLetter, rx - 8f, ry + 2f, phaseBadgePaint)
        phaseBadgePaint.textSize = 15f
        canvas.drawText(rankWord, rx - 8f, ry + 24f, phaseBadgePaint)
        phaseBadgePaint.color = prevColor
        phaseBadgePaint.textSize = prevSize

        // Phase label
        val statusLabel = when (boss.phase) {
            1 -> "FASE 1/3 • PALCO DELL'OPERA"
            2 -> "FASE 2/3 • TEMPESTA ELETTRICA"
            else -> "FASE 3/3 • BACIO VAMPIRESCO"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 184f, 224f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawDanteHero(canvas: Canvas, player: Player, t: Float) {
        val x = player.x
        val y = player.y
        val dir = if (player.facingDir >= 0) 1f else -1f
        if (player.isInvulnerable && ((t * 24f).toInt() % 2 == 0)) {
            scratchFillPaint.color = Color.argb(80, 255, 82, 82)
            canvas.drawCircle(x, y, player.radius * 1.15f, scratchFillPaint)
        }

        // 1. Iconic Flowing Crimson Leather Trench Coat (DMC3 Dante!)
        val trail = (-player.vx * 0.045f).coerceIn(-26f, 26f) - dir * 10f
        val lift = (player.vy * 0.02f).coerceIn(-12f, 12f)
        scratchFillPaint.color = 0xFFC62828.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 15f, y - 8f)
        tempPath.lineTo(x + 15f, y - 8f)
        tempPath.lineTo(x + 25f + trail, y + 34f + lift)
        tempPath.lineTo(x + 6f + trail * 0.5f, y + 26f + lift)
        tempPath.lineTo(x - 6f + trail * 0.5f, y + 26f + lift)
        tempPath.lineTo(x - 25f + trail, y + 34f + lift)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF1A0508.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Dark pants & boots
        scratchFillPaint.color = 0xFF1A1A22.toInt()
        val stride = if (abs(player.vx) > 25f && player.onGround) sin(t * 22f) * 6f else 0f
        canvas.drawCircle(x - 7f + stride, y + 33f, 5.5f, scratchFillPaint)
        canvas.drawCircle(x + 7f - stride, y + 33f, 5.5f, scratchFillPaint)

        // 2. Spiky Silver-White Hair + Determined Face
        val headY = y - 18f
        scratchFillPaint.color = 0xFFFFE0BD.toInt()
        canvas.drawCircle(x, headY + 2f, 13f, scratchFillPaint)
        // Spiky silver DMC3 hair
        scratchFillPaint.color = 0xFFECEFF1.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 18f, headY + 2f)
        tempPath.lineTo(x - 14f, headY - 14f)
        tempPath.lineTo(x - 4f, headY - 10f)
        tempPath.lineTo(x + 2f, headY - 18f)
        tempPath.lineTo(x + 10f, headY - 11f)
        tempPath.lineTo(x + 19f, headY - 6f)
        tempPath.lineTo(x + 14f, headY + 4f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFF263238.toInt()
        scratchStrokePaint.strokeWidth = 2.2f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // 3. Rebellion Greatsword (Wide Silver Claymore!)
        val swBaseX = x + dir * 12f
        val swBaseY = y + 4f
        val swTipX = if (player.isAttacking) x + dir * 88f else x + dir * 56f
        val swTipY = if (player.isAttacking) y - 12f else y + 12f
        scratchStrokePaint.color = 0xFFB0BEC5.toInt()
        scratchStrokePaint.strokeWidth = 7.5f
        canvas.drawLine(swBaseX, swBaseY, swTipX, swTipY, scratchStrokePaint)
        scratchStrokePaint.color = 0xFFFFFFFF.toInt()
        scratchStrokePaint.strokeWidth = 2.8f
        canvas.drawLine(swBaseX, swBaseY, swTipX, swTipY, scratchStrokePaint)

        // 4. Stylish Crimson-Silver Rebellion Slash Arc!
        if (player.isAttacking) {
            val slashCx = x + dir * 36f
            val slashCy = y - 4f
            val arcR = 80f
            tempRect.set(slashCx - arcR, slashCy - arcR * 0.78f, slashCx + arcR, slashCy + arcR * 0.78f)
            val startAngle = if (dir > 0f) -78f else 102f
            scratchStrokePaint.color = Color.argb(185, 255, 23, 68)
            scratchStrokePaint.strokeWidth = 22f
            canvas.drawArc(tempRect, startAngle, 156f, false, scratchStrokePaint)
            scratchStrokePaint.color = 0xFFFFFFFF.toInt()
            scratchStrokePaint.strokeWidth = 9f
            canvas.drawArc(tempRect, startAngle + 8f, 140f, false, scratchStrokePaint)
        }
    }

    private fun drawTimeTwisterBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val groundY = state.groundY
        val phase = state.boss.phase
        val clockSpeed = when (phase) {
            3 -> 2.4f
            2 -> 1.6f
            else -> 1.0f
        }

        // 1. Deep Cosmic Time-Twister Vortex Gradient (Royal Blue -> Indigo -> Bronze Glow)
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                0xFF050A22.toInt(),
                0xFF0E1D4A.toInt(),
                0xFF1A2866.toInt(),
                0xFF070C26.toInt()
            ),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
        skyGradientPaint.shader = null

        val cx = w * 0.5f
        val cy = 530f

        // 2. Swirling Time-Twister Portal Rings
        for (ring in 0 until 4) {
            val p = ((t * 0.35f * clockSpeed + ring * 0.25f) % 1f)
            val rad = 110f + p * 380f
            val alpha = ((1f - p) * 110f).toInt().coerceIn(0, 110)
            scratchStrokePaint.color = if (ring % 2 == 0) Color.argb(alpha, 0, 229, 255) else Color.argb(alpha, 255, 213, 79)
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(cx, cy, rad, scratchStrokePaint)
        }

        // 3. Interlocking Bronze Clockwork Gears on Left & Right Flanks
        for (side in intArrayOf(-1, 1)) {
            val gx = cx + side * 310f
            val gy = 480f + side * 40f
            val gr = 115f
            val dir = if (side < 0) 1f else -1f
            scratchStrokePaint.color = Color.argb(95, 255, 179, 0)
            scratchStrokePaint.strokeWidth = 8f
            canvas.drawCircle(gx, gy, gr, scratchStrokePaint)
            canvas.drawCircle(gx, gy, gr * 0.45f, scratchStrokePaint)
            for (tooth in 0 until 12) {
                val ang = t * 0.65f * clockSpeed * dir + tooth * (2f * kotlin.math.PI.toFloat() / 12f)
                canvas.drawLine(
                    gx + cos(ang) * (gr - 8f),
                    gy + sin(ang) * (gr - 8f),
                    gx + cos(ang) * (gr + 18f),
                    gy + sin(ang) * (gr + 18f),
                    scratchStrokePaint
                )
            }
        }

        // 4. Colossal Roman-Numeral Time-Twister Clock Face in the Center!
        val clockR = 205f
        scratchFillPaint.color = Color.argb(145, 12, 22, 54)
        canvas.drawCircle(cx, cy, clockR, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFB300.toInt()
        scratchStrokePaint.strokeWidth = 8f
        canvas.drawCircle(cx, cy, clockR, scratchStrokePaint)
        scratchStrokePaint.color = Color.argb(140, 0, 229, 255)
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawCircle(cx, cy, clockR - 18f, scratchStrokePaint)
        // 12 Clock Hour Ticks
        for (hTick in 0 until 12) {
            val ang = hTick * (2f * kotlin.math.PI.toFloat() / 12f)
            val inner = if (hTick % 3 == 0) clockR - 36f else clockR - 22f
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = if (hTick % 3 == 0) 5f else 2.5f
            canvas.drawLine(cx + cos(ang) * inner, cy + sin(ang) * inner, cx + cos(ang) * (clockR - 8f), cy + sin(ang) * (clockR - 8f), scratchStrokePaint)
        }
        // Moving Clock Hands!
        val minAng = t * 0.85f * clockSpeed - kotlin.math.PI.toFloat() * 0.5f
        val hourAng = t * 0.18f * clockSpeed - kotlin.math.PI.toFloat() * 0.5f
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 7f
        canvas.drawLine(cx, cy, cx + cos(hourAng) * (clockR * 0.54f), cy + sin(hourAng) * (clockR * 0.54f), scratchStrokePaint)
        scratchStrokePaint.color = 0xFF00E5FF.toInt()
        scratchStrokePaint.strokeWidth = 4.5f
        canvas.drawLine(cx, cy, cx + cos(minAng) * (clockR * 0.78f), cy + sin(minAng) * (clockR * 0.78f), scratchStrokePaint)
        scratchFillPaint.color = 0xFFFFD54F.toInt()
        canvas.drawCircle(cx, cy, 11f, scratchFillPaint)

        // 5. Separated Left & Right Chrono-Platforms + Swirling Time-Vortex Chasm!
        val leftEnd = w * 0.34f
        val rightStart = w * 0.66f

        // Swirling Cyan-Violet Chasm Abyss in the Center (x: leftEnd..rightStart)
        scratchFillPaint.color = 0xFF040718.toInt()
        canvas.drawRect(leftEnd, groundY, rightStart, h, scratchFillPaint)
        for (v in 0 until 5) {
            val vy = groundY + 18f + ((t * 65f + v * 48f) % 210f)
            val alpha = (135 - ((vy - groundY) * 0.5f).toInt()).coerceIn(20, 140)
            scratchStrokePaint.color = if (v % 2 == 0) Color.argb(alpha, 0, 229, 255) else Color.argb(alpha, 224, 64, 251)
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawLine(leftEnd + 8f, vy, rightStart - 8f, vy, scratchStrokePaint)
        }
        // Warning label over the chasm when bridge is NOT materialized
        if (state.internal.nkgState != 12) {
            drawCenteredBadge(canvas, "⏳ ABISSO TEMPORALE ⏳", cx, groundY + 34f, 0xFF00E5FF.toInt())
        } else {
            drawCenteredBadge(canvas, "★ PONTE ATTIVO! SALTA! ★", cx, groundY + 34f, 0xFFFFD54F.toInt())
        }

        // Solid Gilded-Stone Left Platform (Crash) & Right Platform (N. Tropy)
        for ((x1, x2) in arrayOf(0f to leftEnd, rightStart to w)) {
            scratchFillPaint.color = 0xFF1A2242.toInt()
            canvas.drawRect(x1, groundY, x2, h, scratchFillPaint)
            // Gold-bronze bevel trim
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 5f
            canvas.drawLine(x1, groundY, x2, groundY, scratchStrokePaint)
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 2.5f
            canvas.drawLine(x1, groundY + 6f, x2, groundY + 6f, scratchStrokePaint)
        }
    }

    private fun drawNTropyBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val internal = state.internal
        val t = state.elapsedTime
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val isExhausted = (internal.nkgState == 12 || boss.isStunned)
        val hitFlash = boss.hitFlashTimer > 0f
        val lean = if (isExhausted) 16f else 0f

        // 1. Twin Brass Shoulder Exhaust Pistons (Iconic Dr. N. Tropy!) + Animated Steam Puffs!
        for (side in floatArrayOf(-1f, 1f)) {
            val px = x + side * 34f
            val pyTop = y - 82f + lean + sin(t * 9f + side) * 4f
            scratchFillPaint.color = 0xFFFFB300.toInt()
            canvas.drawRect(px - 8f, pyTop, px + 8f, y - 24f + lean, scratchFillPaint)
            scratchStrokePaint.color = 0xFF3E2723.toInt()
            scratchStrokePaint.strokeWidth = 2.5f
            canvas.drawRect(px - 8f, pyTop, px + 8f, y - 24f + lean, scratchStrokePaint)
            // Steam puff rising from pistons!
            val puffY = pyTop - 10f - ((t * 40f + (if (side < 0f) 0f else 18f)) % 36f)
            scratchFillPaint.color = Color.argb(120, 224, 247, 250)
            canvas.drawCircle(px, puffY, 7f, scratchFillPaint)
        }

        // 2. Golden-Bronze Time Armor Torso + Roman Chest Clock!
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF37474F.toInt()
        tempRect.set(x - 28f, y - 34f + lean, x + 28f, y + 54f)
        canvas.drawRoundRect(tempRect, 12f, 12f, scratchFillPaint)
        scratchStrokePaint.color = 0xFFFFB300.toInt()
        scratchStrokePaint.strokeWidth = 3.5f
        canvas.drawRoundRect(tempRect, 12f, 12f, scratchStrokePaint)
        // Glowing Chest Clock Dial
        scratchFillPaint.color = 0xFFFFF8E1.toInt()
        canvas.drawCircle(x, y + 4f + lean, 16f, scratchFillPaint)
        scratchStrokePaint.color = 0xFF0D47A1.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawCircle(x, y + 4f + lean, 16f, scratchStrokePaint)
        canvas.drawLine(x, y + 4f + lean, x + cos(t * 4f) * 11f, y + 4f + lean + sin(t * 4f) * 11f, scratchStrokePaint)

        // 3. Turquoise-Blue Time Master Head + Sleek Black Goatee + Golden Crown Crest!
        val headY = y - 54f + lean
        scratchFillPaint.color = if (hitFlash) 0xFFFFFFFF.toInt() else 0xFF26C6DA.toInt()
        canvas.drawCircle(x, headY, 21f, scratchFillPaint)
        scratchStrokePaint.color = 0xFF004D40.toInt()
        scratchStrokePaint.strokeWidth = 2.5f
        canvas.drawCircle(x, headY, 21f, scratchStrokePaint)
        // Black beard / mustache
        scratchFillPaint.color = 0xFF101820.toInt()
        tempPath.reset()
        tempPath.moveTo(x - 12f, headY + 10f)
        tempPath.lineTo(x + 12f, headY + 10f)
        tempPath.lineTo(x, headY + 26f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        // Glowing yellow eyes
        scratchFillPaint.color = 0xFFFFD54F.toInt()
        canvas.drawCircle(x - 8f, headY - 2f, 4f, scratchFillPaint)
        canvas.drawCircle(x + 6f, headY - 2f, 4f, scratchFillPaint)

        // 4. Giant Golden Tuning Fork (held forward toward Crash!)
        val fx = x - 48f
        val fyTop = y - 54f + lean
        val fyBot = y + 58f
        scratchStrokePaint.color = 0xFFFFD54F.toInt()
        scratchStrokePaint.strokeWidth = 7f
        canvas.drawLine(fx, fyBot, fx, fyTop + 26f, scratchStrokePaint)
        // Twin U-prongs of the Tuning Fork!
        canvas.drawLine(fx - 14f, fyTop + 26f, fx + 14f, fyTop + 26f, scratchStrokePaint)
        canvas.drawLine(fx - 14f, fyTop + 26f, fx - 14f, fyTop - 16f, scratchStrokePaint)
        canvas.drawLine(fx + 14f, fyTop + 26f, fx + 14f, fyTop - 16f, scratchStrokePaint)
        // Crackling energy between prongs when attacking!
        if (!isExhausted) {
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawLine(fx - 12f, fyTop - 8f, fx + 12f, fyTop + 4f, scratchStrokePaint)
        }

        // 5. Chrono-Shield Dome (when NOT exhausted) OR Exhaustion Sweat Drops!
        if (!isExhausted) {
            scratchStrokePaint.color = Color.argb(145, 0, 229, 255)
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawCircle(x, y, r * 1.18f, scratchStrokePaint)
            scratchFillPaint.color = Color.argb(28, 0, 229, 255)
            canvas.drawCircle(x, y, r * 1.18f, scratchFillPaint)
        } else {
            // Panting sweat drops!
            scratchFillPaint.color = 0xFF80DEEA.toInt()
            canvas.drawCircle(x - 24f, headY - 6f + (t * 24f % 14f), 4f, scratchFillPaint)
            canvas.drawCircle(x + 24f, headY - 10f + ((t * 24f + 7f) % 14f), 4f, scratchFillPaint)
        }

        // 6. Callouts & Status Badges
        if (internal.sigridShoutTimer > 0f && internal.sigridShoutText.isNotEmpty()) {
            drawCenteredBadge(canvas, "\"${internal.sigridShoutText}\"", x - 40f, y - r - 66f, 0xFFFFD54F.toInt())
        }
        if (isExhausted) {
            drawCenteredBadge(canvas, "STANCO! ATTACCALO ORA!", x - 30f, y - r - 30f, 0xFFFFD54F.toInt())
        }

        val statusLabel = when (boss.phase) {
            1 -> "FASE 1/3 • VORTICE TEMPORALE"
            2 -> "FASE 2/3 • ACCELERAZIONE"
            else -> "FASE 3/3 • PARADOSSO FINALE"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawCrashHero(canvas: Canvas, player: Player, t: Float) {
        val x = player.x
        val y = player.y
        val dir = if (player.facingDir >= 0) 1f else -1f
        if (player.isInvulnerable && ((t * 24f).toInt() % 2 == 0)) {
            scratchFillPaint.color = Color.argb(80, 255, 213, 79)
            canvas.drawCircle(x, y, player.radius * 1.15f, scratchFillPaint)
        }

        // 1. ICONIC CRASH BANDICOOT SPIN TORNADO ATTACK!
        if (player.isAttacking) {
            // Whirling golden-orange funnel cloud around Crash!
            for (ring in 0 until 4) {
                val ry = y - 24f + ring * 16f
                val rw = 52f - ring * 7f + sin(t * 50f + ring) * 6f
                scratchFillPaint.color = if (ring % 2 == 0) Color.argb(175, 255, 145, 0) else Color.argb(165, 255, 238, 88)
                tempRect.set(x - rw, ry - 9f, x + rw, ry + 9f)
                canvas.drawOval(tempRect, scratchFillPaint)
            }
            scratchStrokePaint.color = 0xFFFFFFFF.toInt()
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawCircle(x, y, 54f, scratchStrokePaint)
            return
        }

        // 2. Red Sneakers & Blue Denim Shorts
        val stride = if (abs(player.vx) > 25f && player.onGround) sin(t * 22f) * 7f else 0f
        scratchFillPaint.color = 0xFFD50000.toInt()
        canvas.drawCircle(x - 9f + stride, y + 32f, 7f, scratchFillPaint)
        canvas.drawCircle(x + 9f - stride, y + 32f, 7f, scratchFillPaint)

        scratchFillPaint.color = 0xFF1565C0.toInt()
        tempRect.set(x - 16f, y + 10f, x + 16f, y + 29f)
        canvas.drawRoundRect(tempRect, 6f, 6f, scratchFillPaint)

        // 3. Vibrant Orange Fur Torso & Cream Belly
        scratchFillPaint.color = 0xFFFF6D00.toInt()
        tempRect.set(x - 17f, y - 10f, x + 17f, y + 14f)
        canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
        scratchFillPaint.color = 0xFFFFE082.toInt()
        canvas.drawCircle(x + dir * 3f, y + 2f, 9f, scratchFillPaint)

        // 4. Crash Bandicoot Head + Cream Muzzle + Spiky Mohawk + Big Cartoon Eyes!
        val headY = y - 20f
        scratchFillPaint.color = 0xFFFF6D00.toInt()
        canvas.drawCircle(x, headY, 18f, scratchFillPaint)
        // Spiky auburn-orange hair tuft
        tempPath.reset()
        tempPath.moveTo(x - 10f, headY - 14f)
        tempPath.lineTo(x - 4f, headY - 30f)
        tempPath.lineTo(x + 2f, headY - 18f)
        tempPath.lineTo(x + 8f, headY - 28f)
        tempPath.lineTo(x + 12f, headY - 12f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        // Cream muzzle & big expressive eyes
        scratchFillPaint.color = 0xFFFFE082.toInt()
        canvas.drawCircle(x + dir * 9f, headY + 5f, 10f, scratchFillPaint)
        scratchFillPaint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(x + dir * 4f, headY - 4f, 6f, scratchFillPaint)
        scratchFillPaint.color = 0xFF1B5E20.toInt()
        canvas.drawCircle(x + dir * 6f, headY - 4f, 2.8f, scratchFillPaint)
        // Black nose tip
        scratchFillPaint.color = 0xFF111111.toInt()
        canvas.drawCircle(x + dir * 16f, headY + 3f, 3.2f, scratchFillPaint)
    }

    private fun drawOperaChamberBackground(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val groundY = state.groundY

        // Gothic underground opera chamber gradient (deep obsidian -> royal purple -> crimson gloom)
        skyGradientPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(0xFF0A0514.toInt(), 0xFF1D0C2E.toInt(), 0xFF32113B.toInt(), 0xFF12061B.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
        skyGradientPaint.shader = null

        // Tall Gothic Opera Columns & Velvet Drapes
        for (cx in floatArrayOf(w * 0.10f, w * 0.90f)) {
            scratchFillPaint.color = 0xFF1A0D24.toInt()
            canvas.drawRect(cx - 34f, 180f, cx + 34f, groundY, scratchFillPaint)
            scratchStrokePaint.color = Color.argb(120, 224, 64, 251)
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawLine(cx - 34f, 180f, cx - 34f, groundY, scratchStrokePaint)
            canvas.drawLine(cx + 34f, 180f, cx + 34f, groundY, scratchStrokePaint)
        }

        // Giant Gothic Rose Window behind the stage
        val roseX = w * 0.50f
        val roseY = 470f
        scratchFillPaint.color = Color.argb(55, 171, 71, 188)
        canvas.drawCircle(roseX, roseY, 155f, scratchFillPaint)
        scratchStrokePaint.color = Color.argb(130, 224, 64, 251)
        scratchStrokePaint.strokeWidth = 5f
        canvas.drawCircle(roseX, roseY, 155f, scratchStrokePaint)
        scratchStrokePaint.strokeWidth = 2.5f
        for (i in 0..7) {
            val a = (i * kotlin.math.PI / 4.0).toFloat()
            canvas.drawLine(roseX, roseY, roseX + cos(a) * 155f, roseY + sin(a) * 155f, scratchStrokePaint)
        }

        // Crackling ambient violet lightning sparks drifting in the opera hall
        for (i in 0..13) {
            val sx = ((i * 157f + t * (24f + (i % 4) * 10f)) % w)
            val sy = 230f + ((i * 89f + sin(t * 3f + i) * 35f) % (groundY - 260f))
            scratchFillPaint.color = if (i % 2 == 0) Color.argb(170, 224, 64, 251) else Color.argb(160, 0, 229, 255)
            canvas.drawCircle(sx, sy, 3.2f, scratchFillPaint)
        }

        // Floor Electrification Telegraph ("DON'T MOVE!")
        if (state.internal.nevanFloorTelegraph > 0f) {
            val pulse = 0.5f + 0.5f * sin(t * 30f)
            scratchFillPaint.color = Color.argb((70 + pulse * 95).toInt(), 224, 64, 251)
            canvas.drawRect(0f, groundY - 24f, w, groundY + 12f, scratchFillPaint)
            scratchStrokePaint.color = Color.argb((170 + pulse * 85).toInt(), 0, 229, 255)
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(0f, groundY - 6f, w, groundY - 6f, scratchStrokePaint)
            drawCenteredBadge(canvas, "PAVIMENTO ELETTRIFICATO! SALTA!", w * 0.5f, groundY - 58f, 0xFFE040FB.toInt())
        }

        // Active Electrified Opera Floor (crackling purple-cyan lightning arcs!)
        if (state.internal.nevanFloorActive > 0f) {
            val pulse = 0.5f + 0.5f * sin(t * 24f)
            scratchFillPaint.color = 0xFF7B1FA2.toInt()
            canvas.drawRect(0f, groundY - 18f, w, groundY + 40f, scratchFillPaint)
            scratchStrokePaint.color = if (pulse > 0.5f) 0xFF00E5FF.toInt() else 0xFFE040FB.toInt()
            scratchStrokePaint.strokeWidth = 5f
            var lx = 0f
            while (lx < w) {
                val nextX = lx + 55f
                val midY = groundY - 14f + sin(t * 36f + lx * 0.1f) * 12f
                canvas.drawLine(lx, groundY - 10f, lx + 27f, midY, scratchStrokePaint)
                canvas.drawLine(lx + 27f, midY, nextX, groundY - 10f, scratchStrokePaint)
                lx = nextX
            }
        }
    }

    private fun drawNevanBoss(canvas: Canvas, state: GameState) {
        val boss = state.boss
        val x = boss.x
        val y = boss.y
        val r = boss.radius
        val dir = boss.facingDir.toFloat()
        val t = state.elapsedTime
        val isHit = boss.hitFlashTimer > 0f
        val isHurt = state.internal.nevanHurtTimer > 0f
        val hasBatCloak = boss.armor > 0
        val isStunned = boss.isStunned
        val isDischarging = state.internal.nevanDischargeTimer > 0f
        val isKissing = state.internal.nevanKissTimer > 0f || boss.action == BossAction.TELEGRAPH_DIVE
        val isSpinning = state.internal.nevanSpinTimer > 0f || boss.action == BossAction.TELEGRAPH_SHOCKWAVE

        val bobY = if (isStunned) 10f else sin(t * 4.5f) * 7f
        val hurtShakeX = if (isHurt) sin(t * 68f) * 8f else 0f

        canvas.save()
        canvas.translate(x + hurtShakeX, y + bobY)

        // Electric Discharge Nova Warning Ring ("ARE YOU READY?!") before Bat Cloak recharge!
        if (isDischarging) {
            val pulse = 0.5f + 0.5f * sin(t * 34f)
            scratchFillPaint.color = Color.argb((65 + pulse * 65).toInt(), 224, 64, 251)
            canvas.drawCircle(0f, 0f, 195f, scratchFillPaint)
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 6f
            canvas.drawCircle(0f, 0f, 195f, scratchStrokePaint)
        }

        // Electric Scythe Spin close-range telegraph/burst ring!
        if (isSpinning) {
            val spinR = if (state.internal.nevanSpinTimer > 0f) 165f else 155f
            scratchStrokePaint.color = Color.argb(220, 224, 64, 251)
            scratchStrokePaint.strokeWidth = if (state.internal.nevanSpinTimer > 0f) 10f else 5f
            canvas.drawCircle(0f, 0f, spinR, scratchStrokePaint)
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(0f, 0f, spinR * 0.85f, scratchStrokePaint)
        }

        // Phase 3 Vampiric Kiss crimson aura ("SUGAR...")!
        if (isKissing) {
            val pulse = 0.85f + 0.18f * sin(t * 28f)
            scratchFillPaint.color = Color.argb(125, 255, 23, 68)
            canvas.drawCircle(0f, 0f, r * 1.38f * pulse, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFF80AB.toInt()
            scratchStrokePaint.strokeWidth = 5.5f
            canvas.drawCircle(0f, 0f, r * 1.25f * pulse, scratchStrokePaint)
        }

        // Flowing long crimson-red hair (iconic DMC3 Nevan!)
        val hairWave = sin(t * 6.5f) * 10f
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFC62828.toInt()
        tempPath.reset()
        tempPath.moveTo(-r * 0.25f, -r * 0.82f)
        tempPath.lineTo(-dir * r * 0.92f, r * 0.45f + hairWave)
        tempPath.lineTo(dir * r * 0.42f, r * 0.55f - hairWave * 0.5f)
        tempPath.lineTo(r * 0.28f, -r * 0.72f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)

        // Elegant dark violet-black gothic silhouette gown
        scratchFillPaint.color = if (isHit) Color.WHITE else if (isKissing) 0xFF880E4F.toInt() else 0xFF2A0F3D.toInt()
        tempPath.reset()
        tempPath.moveTo(-r * 0.26f, -r * 0.34f)
        tempPath.lineTo(r * 0.26f, -r * 0.34f)
        tempPath.lineTo(r * 0.48f, r * 0.88f)
        tempPath.lineTo(-r * 0.48f, r * 0.88f)
        tempPath.close()
        canvas.drawPath(tempPath, scratchFillPaint)
        scratchStrokePaint.color = 0xFFE040FB.toInt()
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawPath(tempPath, scratchStrokePaint)

        // Pale aristocratic face + crimson hair bangs
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFF3E5F5.toInt()
        canvas.drawCircle(0f, -r * 0.58f, r * 0.30f, scratchFillPaint)
        scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFD50000.toInt()
        tempRect.set(-r * 0.32f, -r * 0.90f, r * 0.32f, -r * 0.56f)
        canvas.drawArc(tempRect, 180f, 180f, true, scratchFillPaint)
        // Piercing violet-red eyes
        if (isStunned) {
            drawXEyes(canvas, dir * 4f, -r * 0.58f, 8f, 3.5f)
        } else {
            scratchFillPaint.color = if (isKissing) 0xFFFF1744.toInt() else 0xFFE040FB.toInt()
            canvas.drawCircle(-8f + dir * 4f, -r * 0.58f, 4.5f, scratchFillPaint)
            canvas.drawCircle(8f + dir * 4f, -r * 0.58f, 4.5f, scratchFillPaint)
        }

        // Orbiting Swarm of Electric Bats (Bat Cloak — vanishes as armor drops to 0!)
        if (hasBatCloak) {
            val ratio = (boss.armor.toFloat() / boss.maxArmor.coerceAtLeast(1).toFloat()).coerceIn(0.15f, 1f)
            val batCount = (3 + (ratio * 7f).toInt()).coerceIn(3, 10)
            // Subtle violet barrier shell
            scratchStrokePaint.color = Color.argb((120 + ratio * 110).toInt(), 224, 64, 251)
            scratchStrokePaint.strokeWidth = 4.5f
            canvas.drawCircle(0f, 0f, r * 1.18f, scratchStrokePaint)
            for (i in 0 until batCount) {
                val a = (t * 3.4f + i * (2.0 * kotlin.math.PI / batCount)).toFloat()
                val bx = cos(a) * r * 1.18f
                val by = sin(a) * r * 0.95f
                val flap = sin(t * 28f + i * 1.7f) * 5f
                scratchFillPaint.color = 0xFF140720.toInt()
                tempPath.reset()
                tempPath.moveTo(bx, by - 5f)
                tempPath.lineTo(bx - 16f, by - 7f + flap)
                tempPath.lineTo(bx - 6f, by + 5f)
                tempPath.lineTo(bx + 6f, by + 5f)
                tempPath.lineTo(bx + 16f, by - 7f + flap)
                tempPath.close()
                canvas.drawPath(tempPath, scratchFillPaint)
                scratchStrokePaint.color = 0xFF00E5FF.toInt()
                scratchStrokePaint.strokeWidth = 2f
                canvas.drawPath(tempPath, scratchStrokePaint)
            }
        }

        canvas.restore()

        // DMC3 Vocal-Cue Speech Bubble above Nevan!
        if (state.internal.nevanShoutTimer > 0f && state.internal.nevanShoutText.isNotEmpty()) {
            val shoutColor = if (isKissing) 0xFFFF1744.toInt() else 0xFFE040FB.toInt()
            drawCenteredBadge(canvas, "\"${state.internal.nevanShoutText}\"", x, y - r - 64f, shoutColor)
        }

        // Contextual status badge
        when {
            isDischarging -> drawCenteredBadge(canvas, "ALLONTANATI! ESPLOSIONE!", x, y - r - 28f, 0xFF00E5FF.toInt())
            isKissing -> drawCenteredBadge(canvas, "BACIO VAMPIRESCO! SALTA!", x, y - r - 28f, 0xFFFF1744.toInt())
            isStunned -> drawCenteredBadge(canvas, "ESPOSTA! ATTACCA!", x, y - r - 28f, 0xFFFFD54F.toInt())
            hasBatCloak -> drawCenteredBadge(canvas, "SCUDO PIPISTRELLI (0 DANNO HP)", x, y - r - 28f, 0xFFE040FB.toInt())
        }

        val statusLabel = when (boss.phase) {
            1 -> "FASE 1/3 • TEATRO DEI PIPISTRELLI"
            2 -> "FASE 2/3 • TEMPESTA SULL'OPERA"
            else -> "FASE 3/3 • BACIO VAMPIRESCO"
        }
        phaseBadgePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(statusLabel, state.worldWidth - 52f, 162f, phaseBadgePaint)
        phaseBadgePaint.textAlign = Paint.Align.LEFT
    }

    private fun drawBombermanScene(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val t = state.elapsedTime
        val internal = state.internal
        val theme = state.level.arenaTheme

        // 1. Arena backdrop per Bomberman theme
        val bgTop: Int
        val bgBot: Int
        val floorA: Int
        val floorB: Int
        val pillarFill: Int
        val pillarStroke: Int
        val crateFill: Int
        val crateStroke: Int
        when (theme) {
            ArenaTheme.BOMBER_ICE -> {
                bgTop = 0xFF0A1D33.toInt(); bgBot = 0xFF102A43.toInt()
                floorA = 0xFF173A5E.toInt(); floorB = 0xFF1C4670.toInt()
                pillarFill = 0xFF4FC3F7.toInt(); pillarStroke = 0xFFE1F5FE.toInt()
                crateFill = 0xFF81D4FA.toInt(); crateStroke = 0xFF0288D1.toInt()
            }
            ArenaTheme.BOMBER_CRYPT -> {
                bgTop = 0xFF0A0614.toInt(); bgBot = 0xFF180C2E.toInt()
                floorA = 0xFF1A102B.toInt(); floorB = 0xFF221538.toInt()
                pillarFill = 0xFF4A148C.toInt(); pillarStroke = 0xFFE040FB.toInt()
                crateFill = 0xFF2E1E4A.toInt(); crateStroke = 0xFF69F0AE.toInt()
            }
            else -> { // BOMBER_FACTORY
                bgTop = 0xFF1B1918.toInt(); bgBot = 0xFF2C2623.toInt()
                floorA = 0xFF2F3438.toInt(); floorB = 0xFF394045.toInt()
                pillarFill = 0xFF546E7A.toInt(); pillarStroke = 0xFFCFD8DC.toInt()
                crateFill = 0xFF8D5B32.toInt(); crateStroke = 0xFFFFCA28.toInt()
            }
        }
        skyGradientPaint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(bgTop, bgBot), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, skyGradientPaint)
        skyGradientPaint.shader = null

        val gridLeft = 50f
        val gridTop = 220f
        val tile = 100f

        // Outer metallic arena border frame
        scratchFillPaint.color = pillarFill
        tempRect.set(gridLeft - 14f, gridTop - 14f, gridLeft + 9f * tile + 14f, gridTop + 9f * tile + 14f)
        canvas.drawRoundRect(tempRect, 14f, 14f, scratchFillPaint)
        scratchStrokePaint.color = pillarStroke
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawRoundRect(tempRect, 14f, 14f, scratchStrokePaint)

        // 2. 9x9 Checkerboard Floor, Indestructible Pillars & Destructible Crates
        for (r in 0 until 9) {
            for (c in 0 until 9) {
                val x0 = gridLeft + c * tile
                val y0 = gridTop + r * tile
                scratchFillPaint.color = if ((c + r) % 2 == 0) floorA else floorB
                canvas.drawRect(x0, y0, x0 + tile, y0 + tile, scratchFillPaint)

                val cell = internal.bomberGrid[r * 9 + c]
                if (cell == 1) {
                    // Indestructible pillar with bevel highlight
                    scratchFillPaint.color = pillarFill
                    tempRect.set(x0 + 5f, y0 + 5f, x0 + tile - 5f, y0 + tile - 5f)
                    canvas.drawRoundRect(tempRect, 12f, 12f, scratchFillPaint)
                    scratchStrokePaint.color = pillarStroke
                    scratchStrokePaint.strokeWidth = 3.5f
                    canvas.drawRoundRect(tempRect, 12f, 12f, scratchStrokePaint)
                    scratchFillPaint.color = Color.argb(80, 255, 255, 255)
                    canvas.drawCircle(x0 + 22f, y0 + 22f, 5f, scratchFillPaint)
                    canvas.drawCircle(x0 + tile - 22f, y0 + tile - 22f, 5f, scratchFillPaint)
                } else if (cell == 2) {
                    // Destructible crate with X cross-brace
                    scratchFillPaint.color = crateFill
                    tempRect.set(x0 + 8f, y0 + 8f, x0 + tile - 8f, y0 + tile - 8f)
                    canvas.drawRoundRect(tempRect, 10f, 10f, scratchFillPaint)
                    scratchStrokePaint.color = crateStroke
                    scratchStrokePaint.strokeWidth = 3.5f
                    canvas.drawRoundRect(tempRect, 10f, 10f, scratchStrokePaint)
                    canvas.drawLine(x0 + 16f, y0 + 16f, x0 + tile - 16f, y0 + tile - 16f, scratchStrokePaint)
                    canvas.drawLine(x0 + tile - 16f, y0 + 16f, x0 + 16f, y0 + tile - 16f, scratchStrokePaint)
                }
            }
        }

        // 3. Variant 2 (Cryo-Mech) Row/Col Beam Telegraph & Variant 3 Checkerboard Warning Cells!
        if (internal.bomberTelegraphTimer > 0f) {
            val pulse = 0.5f + 0.5f * sin(t * 28f)
            scratchFillPaint.color = Color.argb((75 + pulse * 100).toInt(), 0, 229, 255)
            if (internal.bomberTelegraphRow in 0..8) {
                val ry = gridTop + internal.bomberTelegraphRow * tile
                canvas.drawRect(gridLeft, ry + 8f, gridLeft + 9f * tile, ry + tile - 8f, scratchFillPaint)
            }
            if (internal.bomberTelegraphCol in 0..8) {
                val cx = gridLeft + internal.bomberTelegraphCol * tile
                canvas.drawRect(cx + 8f, gridTop, cx + tile - 8f, gridTop + 9f * tile, scratchFillPaint)
            }
        }
        if (internal.bomberWarnTimer > 0f && internal.bomberWarnCells.isNotEmpty()) {
            val pulse = 0.5f + 0.5f * sin(t * 28f)
            scratchFillPaint.color = Color.argb((75 + pulse * 105).toInt(), 224, 64, 251)
            for (idx in internal.bomberWarnCells) {
                val x0 = gridLeft + (idx % 9) * tile
                val y0 = gridTop + (idx / 9) * tile
                tempRect.set(x0 + 6f, y0 + 6f, x0 + tile - 6f, y0 + tile - 6f)
                canvas.drawRoundRect(tempRect, 12f, 12f, scratchFillPaint)
            }
        }

        // 4. Bomberman Pickups (B+, F+, Speed, Heal)
        for (pk in internal.bomberPickups) {
            val px = gridLeft + (pk.col + 0.5f) * tile
            val py = gridTop + (pk.row + 0.5f) * tile + sin(t * 6f + pk.col) * 4f
            val color = when (pk.kind) {
                0 -> 0xFF42A5F5.toInt() // Extra Bomb
                1 -> 0xFFFF9800.toInt() // Flame Range
                2 -> 0xFF69F0AE.toInt() // Speed
                else -> 0xFFFF4081.toInt() // Heal
            }
            val label = when (pk.kind) {
                0 -> "B+"
                1 -> "F+"
                2 -> "VEL"
                else -> "+HP"
            }
            scratchFillPaint.color = color
            canvas.drawCircle(px, py, 28f, scratchFillPaint)
            scratchStrokePaint.color = Color.WHITE
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(px, py, 28f, scratchStrokePaint)
            drawCenteredBadge(canvas, label, px, py + 7f, Color.WHITE)
        }

        // 5. Pulsing Bombs with Lit Sparkling Fuses + Crisp Pre-Detonation Outline!
        for (bomb in internal.bomberBombs) {
            if (bomb.fuse < 0.45f) {
                val warnAlpha = (95 + 95 * (0.5f + 0.5f * sin(t * 32f))).toInt()
                scratchStrokePaint.color = if (bomb.fromPlayer) Color.argb(warnAlpha, 255, 213, 79) else Color.argb(warnAlpha, 255, 82, 82)
                scratchStrokePaint.strokeWidth = 3.5f
                val dirs = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
                for (d in dirs) {
                    for (step in 1..bomb.range) {
                        val nc = bomb.col + d[0] * step
                        val nr = bomb.row + d[1] * step
                        if (nc !in 0..8 || nr !in 0..8) break
                        val cell = internal.bomberGrid[nr * 9 + nc]
                        if (cell == 1) break
                        val x0 = gridLeft + nc * tile
                        val y0 = gridTop + nr * tile
                        tempRect.set(x0 + 14f, y0 + 14f, x0 + tile - 14f, y0 + tile - 14f)
                        canvas.drawRoundRect(tempRect, 10f, 10f, scratchStrokePaint)
                        if (cell == 2) break
                    }
                }
            }
            val bx = gridLeft + (bomb.col + 0.5f) * tile
            val by = gridTop + (bomb.row + 0.5f) * tile
            val urgency = (1f - (bomb.fuse / 2.0f).coerceIn(0f, 1f))
            val pulse = 1f + sin(t * (10f + urgency * 24f)) * (0.06f + urgency * 0.08f)
            val br = 30f * pulse
            scratchFillPaint.color = if (bomb.fromPlayer) 0xFF1C2833.toInt() else 0xFFB71C1C.toInt()
            canvas.drawCircle(bx, by + 4f, br, scratchFillPaint)
            scratchStrokePaint.color = if (bomb.fromPlayer) 0xFF00E5FF.toInt() else 0xFFFFAB00.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(bx, by + 4f, br, scratchStrokePaint)
            // Lit fuse spark at top
            scratchStrokePaint.color = 0xFFD7CCC8.toInt()
            scratchStrokePaint.strokeWidth = 4f
            canvas.drawLine(bx, by - br + 4f, bx + 10f, by - br - 10f, scratchStrokePaint)
            scratchFillPaint.color = if (((t * 24f).toInt() % 2) == 0) 0xFFFFEA00.toInt() else 0xFFFF3D00.toInt()
            canvas.drawCircle(bx + 12f, by - br - 12f, 7f + urgency * 5f, scratchFillPaint)
        }

        // 6. Active Cross-Blast Flames!
        for (f in internal.bomberFlames) {
            if (f.timer <= 0f) continue
            val x0 = gridLeft + f.col * tile
            val y0 = gridTop + f.row * tile
            val alpha = ((f.timer / 0.36f).coerceIn(0f, 1f) * 235).toInt()
            scratchFillPaint.color = when {
                f.fromPlayer -> Color.argb(alpha, 255, 171, 0)
                theme == ArenaTheme.BOMBER_ICE -> Color.argb(alpha, 0, 229, 255)
                theme == ArenaTheme.BOMBER_CRYPT -> Color.argb(alpha, 224, 64, 251)
                else -> Color.argb(alpha, 255, 61, 0)
            }
            tempRect.set(x0 + 6f, y0 + 6f, x0 + tile - 6f, y0 + tile - 6f)
            canvas.drawRoundRect(tempRect, 16f, 16f, scratchFillPaint)
            scratchFillPaint.color = Color.argb(alpha, 255, 255, 220)
            tempRect.set(x0 + 22f, y0 + 22f, x0 + tile - 22f, y0 + tile - 22f)
            canvas.drawRoundRect(tempRect, 12f, 12f, scratchFillPaint)
        }

        // 7. Top-Down Bomberman Hero (white-blue helmet + antenna pom-pom + directional visor!)
        val player = state.player
        val blinkHide = player.isInvulnerable && ((t * 20f).toInt() % 2 == 0)
        if (!blinkHide) {
            val px = player.x
            val py = player.y
            scratchFillPaint.color = Color.argb(90, 0, 0, 0)
            canvas.drawCircle(px, py + 8f, 30f, scratchFillPaint)
            // Body & white Bomberman helmet
            scratchFillPaint.color = 0xFF1E88E5.toInt()
            canvas.drawCircle(px, py + 4f, 29f, scratchFillPaint)
            scratchFillPaint.color = Color.WHITE
            canvas.drawCircle(px, py - 2f, 25f, scratchFillPaint)
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawCircle(px, py - 2f, 25f, scratchStrokePaint)
            // Visor facing movement angle
            val fx = cos(player.angle) * 11f
            val fy = sin(player.angle) * 11f
            scratchFillPaint.color = 0xFFFFE0B2.toInt()
            canvas.drawCircle(px + fx, py - 2f + fy, 11f, scratchFillPaint)
            // Classic pink Bomberman pom-pom on top of helmet!
            scratchFillPaint.color = 0xFFFF4081.toInt()
            canvas.drawCircle(px - fx * 0.6f, py - 14f - fy * 0.4f, 8f, scratchFillPaint)
        }

        // 8. Top-Down Boss (3 distinct visual designs!)
        val boss = state.boss
        if (boss.hp > 0) {
            val bx = boss.x
            val by = boss.y
            val isHit = boss.hitFlashTimer > 0f
            val pulse = 1f + sin(t * 7f) * 0.05f
            when (state.level.bomberVariant) {
                1 -> {
                    // RE PYRO-BOMB: giant crowned bomb-king!
                    scratchFillPaint.color = if (isHit) Color.WHITE else 0xFFD84315.toInt()
                    canvas.drawCircle(bx, by, 38f * pulse, scratchFillPaint)
                    scratchStrokePaint.color = 0xFFFFD54F.toInt()
                    scratchStrokePaint.strokeWidth = 4.5f
                    canvas.drawCircle(bx, by, 38f * pulse, scratchStrokePaint)
                    // Golden crown
                    scratchFillPaint.color = 0xFFFFD54F.toInt()
                    tempPath.reset()
                    tempPath.moveTo(bx - 20f, by - 26f)
                    tempPath.lineTo(bx - 16f, by - 46f)
                    tempPath.lineTo(bx - 5f, by - 32f)
                    tempPath.lineTo(bx, by - 48f)
                    tempPath.lineTo(bx + 5f, by - 32f)
                    tempPath.lineTo(bx + 16f, by - 46f)
                    tempPath.lineTo(bx + 20f, by - 26f)
                    tempPath.close()
                    canvas.drawPath(tempPath, scratchFillPaint)
                    // Fierce yellow eyes
                    scratchFillPaint.color = 0xFFFFEA00.toInt()
                    canvas.drawCircle(bx - 12f, by - 4f, 6f, scratchFillPaint)
                    canvas.drawCircle(bx + 12f, by - 4f, 6f, scratchFillPaint)
                }
                2 -> {
                    // CRYO-MECH: armored hexagonal ice robot!
                    scratchFillPaint.color = if (isHit) Color.WHITE else 0xFF0288D1.toInt()
                    tempRect.set(bx - 36f, by - 36f, bx + 36f, by + 36f)
                    canvas.drawRoundRect(tempRect, 14f, 14f, scratchFillPaint)
                    scratchStrokePaint.color = 0xFF80DEEA.toInt()
                    scratchStrokePaint.strokeWidth = 4.5f
                    canvas.drawRoundRect(tempRect, 14f, 14f, scratchStrokePaint)
                    scratchFillPaint.color = 0xFF00E5FF.toInt()
                    canvas.drawCircle(bx, by, 16f * pulse, scratchFillPaint)
                    scratchFillPaint.color = Color.WHITE
                    canvas.drawCircle(bx, by, 7f, scratchFillPaint)
                }
                else -> {
                    // OMBRA DEL LABIRINTO: neon phantom phasing through crates!
                    scratchFillPaint.color = Color.argb(95, 224, 64, 251)
                    canvas.drawCircle(bx, by, 44f * pulse, scratchFillPaint)
                    scratchFillPaint.color = if (isHit) Color.WHITE else 0xFF311B92.toInt()
                    canvas.drawCircle(bx, by, 34f, scratchFillPaint)
                    scratchStrokePaint.color = 0xFF69F0AE.toInt()
                    scratchStrokePaint.strokeWidth = 4f
                    canvas.drawCircle(bx, by, 34f, scratchStrokePaint)
                    scratchFillPaint.color = 0xFF69F0AE.toInt()
                    canvas.drawCircle(bx - 11f, by - 4f, 6f, scratchFillPaint)
                    canvas.drawCircle(bx + 11f, by - 4f, 6f, scratchFillPaint)
                }
            }
        }

        // 9. Particles & Compact Bomberman Power-Up HUD strip below grid!
        drawParticles(canvas, state)
        val statsText = "BOMBE: ${internal.bomberMaxBombs}  •  FIAMMA: ${internal.bomberFlameRange}  •  VEL: +${internal.bomberSpeedLevel}"
        drawCenteredBadge(canvas, statsText, w * 0.5f, gridTop + 9f * tile + 48f, 0xFFFFD54F.toInt())
    }

    // ==================== LEVEL 36: QIX RENDERER ====================

    private fun drawQixScene(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val internal = state.internal
        val t = state.elapsedTime
        val gridLeft = 50f
        val gridTop = 220f
        val cell = 20f

        // Deep retro arcade vector background
        scratchFillPaint.color = 0xFF070914.toInt()
        canvas.drawRect(0f, 0f, w, h, scratchFillPaint)

        // Open arena interior
        scratchFillPaint.color = 0xFF0B1024.toInt()
        canvas.drawRect(gridLeft, gridTop, gridLeft + 45f * cell, gridTop + 45f * cell, scratchFillPaint)

        // Subtle vector scanlines inside open arena
        scratchStrokePaint.color = Color.argb(32, 0, 229, 255)
        scratchStrokePaint.strokeWidth = 1f
        for (i in 0..9) {
            val gx = gridLeft + i * 100f
            val gy = gridTop + i * 100f
            canvas.drawLine(gx, gridTop, gx, gridTop + 900f, scratchStrokePaint)
            canvas.drawLine(gridLeft, gy, gridLeft + 900f, gy, scratchStrokePaint)
        }

        // Claimed territory (cell == 1) & active Stix trail (cell == 2) — batch horizontal runs for 60fps!
        for (r in 0..44) {
            var c = 0
            while (c < 45) {
                val v = internal.qixGrid[r * 45 + c]
                if (v == 0) {
                    c++
                    continue
                }
                val startC = c
                while (c < 45 && internal.qixGrid[r * 45 + c] == v) c++
                val x0 = gridLeft + startC * cell
                val y0 = gridTop + r * cell
                val x1 = gridLeft + c * cell
                val y1 = y0 + cell
                scratchFillPaint.color = when {
                    v == 1 -> if (r == 0 || r == 44 || startC == 0 || c == 45) 0xFF1A3A5C.toInt() else 0xFF132D4F.toInt()
                    internal.qixSlowDraw -> 0xFFFFD54F.toInt()
                    else -> 0xFF00E5FF.toInt()
                }
                canvas.drawRect(x0, y0, x1, y1, scratchFillPaint)
            }
        }

        // Neon outer frame
        scratchStrokePaint.color = 0xFF00E5FF.toInt()
        scratchStrokePaint.strokeWidth = 4f
        canvas.drawRect(gridLeft, gridTop, gridLeft + 900f, gridTop + 900f, scratchStrokePaint)

        // Active Fuse spark if stalling on trail
        if (internal.qixFuseIndex in 0 until internal.qixTrail.size) {
            val fIdx = internal.qixTrail[internal.qixFuseIndex]
            val fx = gridLeft + ((fIdx % 45) + 0.5f) * cell
            val fy = gridTop + ((fIdx / 45) + 0.5f) * cell
            scratchFillPaint.color = if (((t * 24f).toInt() % 2) == 0) 0xFFFFEA00.toInt() else 0xFFFF1744.toInt()
            canvas.drawCircle(fx, fy, 15f, scratchFillPaint)
        }

        // QIX Boss: iconic Taito rainbow ribbon lines!
        val hist = internal.qixHistory
        val colors = intArrayOf(
            0xFFFF1744.toInt(),
            0xFFFF9100.toInt(),
            0xFFFFEA00.toInt(),
            0xFF00E676.toInt(),
            0xFF00E5FF.toInt(),
            0xFFD500F9.toInt(),
            0xFFFF4081.toInt()
        )
        val segs = hist.size / 4
        for (i in 0 until segs) {
            val x1 = hist[i * 4]
            val y1 = hist[i * 4 + 1]
            val x2 = hist[i * 4 + 2]
            val y2 = hist[i * 4 + 3]
            scratchStrokePaint.color = if (state.boss.hitFlashTimer > 0f) Color.WHITE else colors[i % colors.size]
            scratchStrokePaint.strokeWidth = 5f + (i.toFloat() / kotlin.math.max(1, segs)) * 3.5f
            canvas.drawLine(x1, y1, x2, y2, scratchStrokePaint)
        }
        // Core diamond of the Qix
        val bx = state.boss.x
        val by = state.boss.y
        scratchFillPaint.color = if (state.boss.hitFlashTimer > 0f) Color.WHITE else 0xFFE040FB.toInt()
        canvas.drawCircle(bx, by, 14f + sin(t * 16f) * 3f, scratchFillPaint)

        // Sparx patrolling the perimeter
        for (sp in internal.qixSparx) {
            val sx = gridLeft + (sp.col + 0.5f) * cell
            val sy = gridTop + (sp.row + 0.5f) * cell
            scratchFillPaint.color = if (((t * 18f).toInt() % 2) == 0) 0xFFFF3D00.toInt() else 0xFFFFEA00.toInt()
            canvas.drawCircle(sx, sy, 14f, scratchFillPaint)
            scratchStrokePaint.color = Color.WHITE
            scratchStrokePaint.strokeWidth = 2.5f
            canvas.drawCircle(sx, sy, 18f, scratchStrokePaint)
        }

        // Player Diamond Marker
        val p = state.player
        val blinkHide = p.isInvulnerable && ((t * 20f).toInt() % 2 == 0)
        if (!blinkHide) {
            tempPath.reset()
            tempPath.moveTo(p.x, p.y - 18f)
            tempPath.lineTo(p.x + 18f, p.y)
            tempPath.lineTo(p.x, p.y + 18f)
            tempPath.lineTo(p.x - 18f, p.y)
            tempPath.close()
            scratchFillPaint.color = if (internal.qixSlowDraw) 0xFFFFD54F.toInt() else 0xFF00E5FF.toInt()
            canvas.drawPath(tempPath, scratchFillPaint)
            scratchStrokePaint.color = Color.WHITE
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawPath(tempPath, scratchStrokePaint)
        }

        drawParticles(canvas, state)
        val pct = (internal.qixClaimedRatio * 100f).toInt()
        val modeTag = if (internal.qixSlowDraw) "LENTO x1.5" else "NORMALE"
        drawCenteredBadge(canvas, "AREA: $pct% / 75%  •  TAGLIO: $modeTag", w * 0.5f, gridTop + 948f, 0xFF00E5FF.toInt())
    }

    // ==================== LEVEL 37: MR. DO! RENDERER ====================

    private fun drawMrDoScene(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val internal = state.internal
        val t = state.elapsedTime
        val gridLeft = 50f
        val gridTop = 220f
        val tile = 100f

        // Rich underground soil backdrop
        scratchFillPaint.color = 0xFF1A120B.toInt()
        canvas.drawRect(0f, 0f, w, h, scratchFillPaint)

        // Garden frame
        tempRect.set(gridLeft - 8f, gridTop - 8f, gridLeft + 9f * tile + 8f, gridTop + 9f * tile + 8f)
        scratchFillPaint.color = 0xFF2E7D32.toInt()
        canvas.drawRoundRect(tempRect, 18f, 18f, scratchFillPaint)

        // Draw 9x9 dug tunnels (0), rich dirt (1), and cherries (2)
        for (r in 0..8) {
            for (c in 0..8) {
                val x0 = gridLeft + c * tile
                val y0 = gridTop + r * tile
                val cell = internal.mrDoGrid[r * 9 + c]
                if (cell == 0) {
                    // Dug tunnel floor
                    scratchFillPaint.color = 0xFF120E0A.toInt()
                    canvas.drawRect(x0, y0, x0 + tile, y0 + tile, scratchFillPaint)
                } else {
                    // Layered arcade garden dirt
                    scratchFillPaint.color = if ((r + c) % 2 == 0) 0xFF6D4C41.toInt() else 0xFF5D4037.toInt()
                    canvas.drawRect(x0, y0, x0 + tile, y0 + tile, scratchFillPaint)
                    // Small pebble accents
                    scratchFillPaint.color = 0xFF8D6E63.toInt()
                    canvas.drawCircle(x0 + 24f, y0 + 28f, 5f, scratchFillPaint)
                    canvas.drawCircle(x0 + 74f, y0 + 72f, 6f, scratchFillPaint)
                    if (cell == 2) {
                        // Classic bright red pair of Mr. Do! Cherries
                        val cx = x0 + 50f
                        val cy = y0 + 56f
                        scratchStrokePaint.color = 0xFF69F0AE.toInt()
                        scratchStrokePaint.strokeWidth = 4f
                        canvas.drawLine(cx - 14f, cy - 4f, cx + 2f, cy - 26f, scratchStrokePaint)
                        canvas.drawLine(cx + 14f, cy - 2f, cx + 2f, cy - 26f, scratchStrokePaint)
                        scratchFillPaint.color = 0xFFFF1744.toInt()
                        canvas.drawCircle(cx - 15f, cy + 6f, 15f, scratchFillPaint)
                        canvas.drawCircle(cx + 15f, cy + 8f, 15f, scratchFillPaint)
                        scratchFillPaint.color = Color.WHITE
                        canvas.drawCircle(cx - 19f, cy + 1f, 4f, scratchFillPaint)
                        canvas.drawCircle(cx + 11f, cy + 3f, 4f, scratchFillPaint)
                    }
                }
            }
        }

        // Monster Den center marker at (4, 4)
        val denX = gridLeft + 4.5f * tile
        val denY = gridTop + 4.5f * tile
        scratchStrokePaint.color = Color.argb(120, 255, 213, 79)
        scratchStrokePaint.strokeWidth = 3f
        canvas.drawCircle(denX, denY, 32f, scratchStrokePaint)

        // Giant Gravity Apples!
        for (apple in internal.mrDoApples) {
            val wobble = if (apple.state == 1) sin(t * 48f) * 7f else 0f
            val ax = apple.x + wobble
            val ay = apple.y
            scratchFillPaint.color = 0xFFD50000.toInt()
            canvas.drawCircle(ax, ay + 4f, 34f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFF8A80.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(ax, ay + 4f, 34f, scratchStrokePaint)
            // Shine & green leaf
            scratchFillPaint.color = Color.argb(190, 255, 255, 255)
            canvas.drawCircle(ax - 11f, ay - 7f, 8f, scratchFillPaint)
            scratchFillPaint.color = 0xFF69F0AE.toInt()
            canvas.drawCircle(ax + 10f, ay - 28f, 9f, scratchFillPaint)
        }

        // Power Ball
        if (internal.mrDoBallActive) {
            scratchFillPaint.color = 0xFF00E5FF.toInt()
            canvas.drawCircle(internal.mrDoBallX, internal.mrDoBallY, 16f, scratchFillPaint)
            scratchFillPaint.color = Color.WHITE
            canvas.drawCircle(internal.mrDoBallX, internal.mrDoBallY, 8f, scratchFillPaint)
        }

        // Monsters
        for (en in internal.mrDoEnemies) {
            scratchFillPaint.color = if (en.digger) 0xFFFF3D00.toInt() else 0xFFAB47BC.toInt()
            canvas.drawCircle(en.x, en.y, 28f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFFEA00.toInt()
            scratchStrokePaint.strokeWidth = 3f
            canvas.drawCircle(en.x, en.y, 28f, scratchStrokePaint)
            scratchFillPaint.color = Color.WHITE
            canvas.drawCircle(en.x - 9f, en.y - 6f, 6f, scratchFillPaint)
            canvas.drawCircle(en.x + 9f, en.y - 6f, 6f, scratchFillPaint)
        }

        // Boss: RE DIGGER (giant crowned monster!)
        val boss = state.boss
        if (boss.hp > 0) {
            val isHit = boss.hitFlashTimer > 0f
            scratchFillPaint.color = when {
                isHit -> Color.WHITE
                internal.mrDoBossDigger -> 0xFFD50000.toInt()
                else -> 0xFFE65100.toInt()
            }
            canvas.drawCircle(boss.x, boss.y, 38f, scratchFillPaint)
            scratchStrokePaint.color = 0xFFFFD54F.toInt()
            scratchStrokePaint.strokeWidth = 4.5f
            canvas.drawCircle(boss.x, boss.y, 38f, scratchStrokePaint)
            scratchFillPaint.color = 0xFFFFEA00.toInt()
            canvas.drawCircle(boss.x - 13f, boss.y - 7f, 8f, scratchFillPaint)
            canvas.drawCircle(boss.x + 13f, boss.y - 7f, 8f, scratchFillPaint)
        }

        // Player: Mr. Do! (classic white clown hat + red nose)
        val p = state.player
        val blinkHide = p.isInvulnerable && ((t * 20f).toInt() % 2 == 0)
        if (!blinkHide) {
            scratchFillPaint.color = Color.WHITE
            canvas.drawCircle(p.x, p.y, 28f, scratchFillPaint)
            scratchStrokePaint.color = 0xFF00E5FF.toInt()
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(p.x, p.y, 28f, scratchStrokePaint)
            val fx = cos(p.angle) * 11f
            val fy = sin(p.angle) * 11f
            scratchFillPaint.color = 0xFFFF1744.toInt()
            canvas.drawCircle(p.x + fx, p.y + fy, 9f, scratchFillPaint)
        }

        drawParticles(canvas, state)
        val ballStatus = if (internal.mrDoBallActive) "IN VOLO" else "PRONTA"
        drawCenteredBadge(
            canvas,
            "CILIEGIE: ${internal.mrDoCherriesLeft}  •  MELE: ${internal.mrDoApples.size}  •  PALLA: $ballStatus",
            w * 0.5f,
            gridTop + 948f,
            0xFFFFD54F.toInt()
        )
    }

    // ==================== LEVEL 38: AMIDAR RENDERER ====================

    private fun drawAmidarScene(canvas: Canvas, state: GameState) {
        val w = state.worldWidth
        val h = state.worldHeight
        val internal = state.internal
        val t = state.elapsedTime

        // Classic Konami Amidar dark navy circuit background
        scratchFillPaint.color = 0xFF080C1C.toInt()
        canvas.drawRect(0f, 0f, w, h, scratchFillPaint)

        fun gxToX(gx: Float) = 80f + gx * 140f
        fun gyToY(gy: Float) = 240f + gy * 170f

        // 1. Filled rectangles (6x5 = 30 boxes) + corner star markers
        for (r in 0..4) {
            for (c in 0..5) {
                val x0 = gxToX(c.toFloat())
                val y0 = gyToY(r.toFloat())
                val x1 = gxToX((c + 1).toFloat())
                val y1 = gyToY((r + 1).toFloat())
                val filled = internal.amidarBoxes[r * 6 + c] == 1
                val isCorner = (c == 0 || c == 5) && (r == 0 || r == 4)
                if (filled) {
                    scratchFillPaint.color = if (isCorner) 0xFF4A148C.toInt() else 0xFF0D47A1.toInt()
                    canvas.drawRect(x0 + 6f, y0 + 6f, x1 - 6f, y1 - 6f, scratchFillPaint)
                    scratchFillPaint.color = Color.argb(70, 0, 229, 255)
                    canvas.drawRect(x0 + 18f, y0 + 18f, x1 - 18f, y1 - 18f, scratchFillPaint)
                } else if (isCorner) {
                    drawCenteredBadge(canvas, "★", (x0 + x1) * 0.5f, (y0 + y1) * 0.5f + 8f, 0xFFFFD54F.toInt())
                }
            }
        }

        // 2. Grid lines (unpainted vs painted neon gold/cyan!)
        for (r in 0..5) {
            for (c in 0..5) {
                val painted = internal.amidarHSegs[r * 6 + c] == 1
                scratchStrokePaint.color = if (painted) 0xFFFFEA00.toInt() else 0xFF283593.toInt()
                scratchStrokePaint.strokeWidth = if (painted) 9f else 5f
                canvas.drawLine(gxToX(c.toFloat()), gyToY(r.toFloat()), gxToX((c + 1).toFloat()), gyToY(r.toFloat()), scratchStrokePaint)
            }
        }
        for (r in 0..4) {
            for (c in 0..6) {
                val painted = internal.amidarVSegs[r * 7 + c] == 1
                scratchStrokePaint.color = if (painted) 0xFFFFEA00.toInt() else 0xFF283593.toInt()
                scratchStrokePaint.strokeWidth = if (painted) 9f else 5f
                canvas.drawLine(gxToX(c.toFloat()), gyToY(r.toFloat()), gxToX(c.toFloat()), gyToY((r + 1).toFloat()), scratchStrokePaint)
            }
        }

        // 3. Enemies & Boss (Tracer Rex) — jump vertically when JUMP is active!
        val jumpLift = if (internal.amidarJumpTimer > 0f) abs(sin(t * 14f)) * 42f else 0f
        val powerMode = internal.amidarPowerTimer > 0f
        for (en in internal.amidarEnemies) {
            val ex = gxToX(en.gx)
            val ey = gyToY(en.gy) - jumpLift
            if (jumpLift > 2f) {
                scratchFillPaint.color = Color.argb(90, 0, 0, 0)
                canvas.drawCircle(ex, gyToY(en.gy) + 10f, 22f, scratchFillPaint)
            }
            val radius = if (en.isBoss) 36f else 26f
            scratchFillPaint.color = when {
                en.stunnedTimer > 0f -> 0xFF455A64.toInt()
                powerMode -> if (((t * 14f).toInt() % 2) == 0) 0xFF00E5FF.toInt() else 0xFF2962FF.toInt()
                en.isBoss -> if (state.boss.hitFlashTimer > 0f) Color.WHITE else 0xFFD50000.toInt()
                else -> 0xFFFF6D00.toInt()
            }
            canvas.drawCircle(ex, ey, radius, scratchFillPaint)
            scratchStrokePaint.color = if (en.isBoss) 0xFFFFD54F.toInt() else Color.WHITE
            scratchStrokePaint.strokeWidth = if (en.isBoss) 4.5f else 3f
            canvas.drawCircle(ex, ey, radius, scratchStrokePaint)
            scratchFillPaint.color = Color.WHITE
            canvas.drawCircle(ex - 9f, ey - 5f, 5.5f, scratchFillPaint)
            canvas.drawCircle(ex + 9f, ey - 5f, 5.5f, scratchFillPaint)
        }

        // 4. Player (Amidar Painter / Gorilla)
        val p = state.player
        val blinkHide = p.isInvulnerable && ((t * 20f).toInt() % 2 == 0)
        if (!blinkHide) {
            scratchFillPaint.color = if (powerMode) 0xFFFFEA00.toInt() else 0xFF00E676.toInt()
            canvas.drawCircle(p.x, p.y, 28f, scratchFillPaint)
            scratchStrokePaint.color = Color.WHITE
            scratchStrokePaint.strokeWidth = 3.5f
            canvas.drawCircle(p.x, p.y, 28f, scratchStrokePaint)
            val fx = cos(p.angle) * 10f
            val fy = sin(p.angle) * 10f
            scratchFillPaint.color = 0xFF1A237E.toInt()
            canvas.drawCircle(p.x + fx, p.y + fy, 8f, scratchFillPaint)
        }

        drawParticles(canvas, state)
        val powerTag = if (powerMode) "  •  POWER ${internal.amidarPowerTimer.toInt() + 1}s!" else ""
        drawCenteredBadge(
            canvas,
            "CASE: ${internal.amidarBoxesFilled}/30  •  SALTI: ${internal.amidarJumpsLeft}$powerTag",
            w * 0.5f,
            1148f,
            if (powerMode) 0xFF00E5FF.toInt() else 0xFFFFEA00.toInt()
        )
    }

    companion object {
        private const val BOSS_KIND_SHADOW = 0
        private const val BOSS_KIND_IRON = 1
        private const val BOSS_KIND_CHAN = 2
        private const val BOSS_KIND_LOLLO = 3
        private const val BOSS_KIND_IVANONE = 4
        private const val BOSS_KIND_LOUISE = 5
        private const val BOSS_KIND_MARCO = 6
        private const val BOSS_KIND_CARAMEL = 7
        private const val BOSS_KIND_OMEGA = 8
        private const val BOSS_KIND_DREADNOUGHT = 9
        private const val BOSS_KIND_FORTRESS = 10
        private const val BOSS_KIND_GIANT_LOLLO = 11
        private const val BOSS_KIND_TECH_LEAD = 12
        private const val BOSS_KIND_HOLLOW = 13
        private const val BOSS_KIND_LEVIATHAN = 14
        private const val BOSS_KIND_ASHEN = 15
        private const val BOSS_KIND_ECLIPSE = 16
        private const val BOSS_KIND_SELENE = 17
        private const val BOSS_KIND_STATUE = 18
        private const val BOSS_KIND_EFESTO = 19
        private const val BOSS_KIND_SIGRID = 20
        private const val BOSS_KIND_NEVAN = 21
    }
}
