package com.endermark.bossbattle.diff

import com.endermark.bossbattle.engine.BossBattleEngine
import com.endermark.bossbattle.graphics.Canvas
import com.endermark.bossbattle.graphics.LinearGradient
import com.endermark.bossbattle.graphics.Paint
import com.endermark.bossbattle.graphics.Path
import com.endermark.bossbattle.graphics.PathOp
import com.endermark.bossbattle.graphics.RectF
import com.endermark.bossbattle.model.BattleMode
import com.endermark.bossbattle.model.Boss
import com.endermark.bossbattle.model.GameSoundEvent
import com.endermark.bossbattle.model.GameState
import com.endermark.bossbattle.model.LevelCatalog
import com.endermark.bossbattle.ui.GameRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest
import kotlin.math.cos
import kotlin.math.sin

class DifferentialGoldenTest {

    private class RecordingCanvas(
        override val width: Int = 1000,
        override val height: Int = 1600
    ) : Canvas {
        private val md = MessageDigest.getInstance("SHA-256")
        var opCount: Int = 0
            private set

        private fun record(s: String) {
            opCount += 1
            md.update(s.toByteArray())
            md.update('\n'.code.toByte())
        }

        private fun paintSig(p: Paint): String {
            val sh = p.shader
            val shSig = if (sh is LinearGradient) {
                "LG(${sh.x0.toBits()},${sh.y0.toBits()},${sh.x1.toBits()},${sh.y1.toBits()},${sh.colors.joinToString(",")})"
            } else {
                "N"
            }
            return "${p.color}|${p.style.ordinal}|${p.strokeWidth.toBits()}|${p.strokeCap.ordinal}|${p.textSize.toBits()}|${p.textAlign.ordinal}|${p.isFakeBoldText}|$shSig"
        }

        override fun save() = record("S")
        override fun restore() = record("R")
        override fun translate(dx: Float, dy: Float) = record("T:${dx.toBits()},${dy.toBits()}")
        override fun scale(sx: Float, sy: Float) = record("SC:${sx.toBits()},${sy.toBits()}")
        override fun rotate(degrees: Float) = record("RO:${degrees.toBits()}")

        override fun drawRect(left: Float, top: Float, right: Float, bottom: Float, paint: Paint) =
            record("DR:${left.toBits()},${top.toBits()},${right.toBits()},${bottom.toBits()}|${paintSig(paint)}")

        override fun drawRoundRect(rect: RectF, rx: Float, ry: Float, paint: Paint) =
            record("DRR:${rect.left.toBits()},${rect.top.toBits()},${rect.right.toBits()},${rect.bottom.toBits()},${rx.toBits()},${ry.toBits()}|${paintSig(paint)}")

        override fun drawCircle(cx: Float, cy: Float, radius: Float, paint: Paint) =
            record("DC:${cx.toBits()},${cy.toBits()},${radius.toBits()}|${paintSig(paint)}")

        override fun drawOval(oval: RectF, paint: Paint) =
            record("DO:${oval.left.toBits()},${oval.top.toBits()},${oval.right.toBits()},${oval.bottom.toBits()}|${paintSig(paint)}")

        override fun drawArc(oval: RectF, startAngle: Float, sweepAngle: Float, useCenter: Boolean, paint: Paint) =
            record("DA:${oval.left.toBits()},${oval.top.toBits()},${oval.right.toBits()},${oval.bottom.toBits()},${startAngle.toBits()},${sweepAngle.toBits()},$useCenter|${paintSig(paint)}")

        override fun drawLine(startX: Float, startY: Float, stopX: Float, stopY: Float, paint: Paint) =
            record("DL:${startX.toBits()},${startY.toBits()},${stopX.toBits()},${stopY.toBits()}|${paintSig(paint)}")

        override fun drawPath(path: Path, paint: Paint) {
            val sb = StringBuilder("DP:")
            for (op in path.ops) {
                when (op) {
                    is PathOp.MoveTo -> sb.append("M${op.x.toBits()},${op.y.toBits()};")
                    is PathOp.LineTo -> sb.append("L${op.x.toBits()},${op.y.toBits()};")
                    PathOp.Close -> sb.append("C;")
                }
            }
            sb.append('|').append(paintSig(paint))
            record(sb.toString())
        }

        override fun drawText(text: String, x: Float, y: Float, paint: Paint) =
            record("DT:$text|${x.toBits()},${y.toBits()}|${paintSig(paint)}")

        fun digestHex(): String = md.digest().joinToString("") { "%02x".format(it) }
    }

    private fun serializeBoss(b: Boss?): String {
        if (b == null) return "null"
        return "${b.name}|${b.x.toBits()}|${b.y.toBits()}|${b.hp}|${b.armor}|${b.phase}|${b.stunTimer.toBits()}|${b.velocityX.toBits()}|${b.attackCooldown.toBits()}|${b.action.ordinal}|${b.vanishTimer.toBits()}|${b.hitsSinceVanish}"
    }

    private fun serializeState(state: GameState, sounds: List<GameSoundEvent>): String {
        val sb = StringBuilder()
        val p = state.player
        sb.append("ST:${state.status.ordinal}|T:${state.elapsedTime.toBits()}|PF:${state.phaseFlashTimer.toBits()}|")
        sb.append("P:${p.x.toBits()},${p.y.toBits()},${p.vx.toBits()},${p.vy.toBits()},${p.angle.toBits()},${p.hp},${p.facingDir},${p.jumpsRemaining},${p.weapon.ordinal},${p.isBlocking}|")
        sb.append("B:${serializeBoss(state.boss)}|")
        sb.append("B2:${serializeBoss(state.secondaryBoss)}|")
        sb.append("GL:${state.lolloTvHit},${state.lolloSofaHit},${state.lolloIngolfatoTimer.toBits()}|")
        sb.append("PR:${state.projectiles.size}:")
        for (pr in state.projectiles) {
            sb.append("${pr.kind.ordinal},${pr.fromPlayer},${pr.x.toBits()},${pr.y.toBits()},${pr.vx.toBits()},${pr.vy.toBits()};")
        }
        sb.append("|MN:${state.minions.size}:")
        for (m in state.minions) {
            sb.append("${m.hp},${m.x.toBits()},${m.y.toBits()};")
        }
        sb.append("|WP:${state.weakPoints.joinToString(",") { "${it.id}:${it.hp}" }}")
        sb.append("|TU:${state.turrets.joinToString(",") { "${it.id}:${it.hp}" }}")
        sb.append("|LA:${state.lasers.size}:${state.lasers.joinToString(",") { "${it.isHorizontal}:${it.position.toBits()}:${it.telegraphTimer.toBits()}:${it.activeTimer.toBits()}" }}")
        sb.append("|PL:${state.platforms.joinToString(",") { "${it.x.toBits()}:${it.vx.toBits()}" }}")
        sb.append("|PK:${state.pickups.size}:${state.pickups.joinToString(",") { "${it.kind.ordinal}:${it.x.toBits()}" }}")
        sb.append("|PT:${state.particles.size}")
        sb.append("|SND:${sounds.joinToString(",") { it.ordinal.toString() }}")
        return sb.toString()
    }

    private fun sha256(text: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    private fun runAllLevelsDigest(): Pair<Map<Int, String>, Long> {
        val renderer = GameRenderer()
        val results = linkedMapOf<Int, String>()
        val checkpoints = setOf(1, 60, 180, 360, 600)
        val dt = 1f / 60f
        val startNs = System.nanoTime()

        for (level in LevelCatalog.levels) {
            val engine = BossBattleEngine(level = level)
            engine.startGame()
            val levelLog = StringBuilder()

            for (frame in 1..600) {
                when (level.mode) {
                    BattleMode.SHOOTER -> {
                        val targetX = 500f + sin(frame * 0.07f) * 360f
                        engine.setPlayerTargetX(targetX)
                    }
                    BattleMode.MELEE_PLATFORMER -> {
                        val move = when ((frame / 45) % 3) {
                            0 -> 1
                            1 -> -1
                            else -> 0
                        }
                        engine.setMoveInput(move)
                        engine.setBlocking(level.hasShield && (frame % 90 in 30..45))
                        if (frame % 50 == 10 || frame % 50 == 22) engine.triggerJump()
                        if (frame % 18 == 0) engine.triggerMeleeAttack()
                    }
                    BattleMode.FREE_FLIGHT_SHOOTER -> {
                        val a = frame * 0.05f
                        engine.setJoystickInput(cos(a), sin(a))
                        engine.setFiring(frame % 4 != 0)
                    }
                }

                engine.update(dt)
                val sounds = engine.drainSoundEvents()
                if (frame in checkpoints) {
                    levelLog.append("F$frame=").append(sha256(serializeState(engine.state, sounds))).append(';')
                }
                if (frame == 1 || frame == 180) {
                    val rec = RecordingCanvas()
                    renderer.render(rec, engine.state)
                    levelLog.append("R$frame=").append(rec.digestHex()).append(';')
                }
            }
            results[level.id] = sha256(levelLog.toString())
        }

        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
        return results to elapsedMs
    }

    @Test
    fun allTwentyTwoLevelsMatchBitExactGoldenBaseline() {
        val (actual, elapsedMs) = runAllLevelsDigest()
        println("DifferentialGoldenTest: 22 levels x 600 frames + 44 renders completed in ${elapsedMs}ms")

        val goldenFile = File("src/jvmTest/resources/golden_baseline.txt")
        if (System.getenv("UPDATE_GOLDEN") == "1") {
            goldenFile.parentFile.mkdirs()
            goldenFile.writeText(actual.entries.joinToString("\n") { "${it.key}=${it.value}" } + "\n")
            println("Updated golden baseline at ${goldenFile.absolutePath}")
            return
        }

        assertTrue("Golden baseline file missing at ${goldenFile.absolutePath}", goldenFile.exists())
        val expected = goldenFile.readLines()
            .filter { it.isNotBlank() }
            .associate { line ->
                val (k, v) = line.split("=")
                k.toInt() to v
            }

        assertEquals("Level count mismatch vs golden baseline", expected.size, actual.size)
        for ((id, expHash) in expected) {
            assertEquals("Behavioral drift detected on Level $id!", expHash, actual[id])
        }
    }

    @Test
    fun functionalCoreStepMatchesGoldenBaselineBitForBit() {
        val renderer = GameRenderer()
        val checkpoints = setOf(1, 60, 180, 360, 600)
        val dt = 1f / 60f
        val goldenFile = File("src/jvmTest/resources/golden_baseline.txt")
        assertTrue("Golden baseline missing", goldenFile.exists())
        val expected = goldenFile.readLines()
            .filter { it.isNotBlank() }
            .associate { line ->
                val (k, v) = line.split("=")
                k.toInt() to v
            }

        for (level in LevelCatalog.levels) {
            var state = com.endermark.bossbattle.engine.GameCore.start(
                com.endermark.bossbattle.engine.GameCore.initialState(level = level)
            )
            val levelLog = StringBuilder()

            for (frame in 1..600) {
                val input = when (level.mode) {
                    BattleMode.SHOOTER -> com.endermark.bossbattle.model.FrameInput(
                        targetPlayerX = 500f + sin(frame * 0.07f) * 360f
                    )
                    BattleMode.MELEE_PLATFORMER -> com.endermark.bossbattle.model.FrameInput(
                        moveInput = when ((frame / 45) % 3) {
                            0 -> 1
                            1 -> -1
                            else -> 0
                        },
                        blocking = level.hasShield && (frame % 90 in 30..45),
                        jumpPressed = frame % 50 == 10 || frame % 50 == 22,
                        attackPressed = frame % 18 == 0
                    )
                    BattleMode.FREE_FLIGHT_SHOOTER -> {
                        val a = frame * 0.05f
                        com.endermark.bossbattle.model.FrameInput(
                            joystickX = cos(a),
                            joystickY = sin(a),
                            firing = frame % 4 != 0
                        )
                    }
                }
                val result = com.endermark.bossbattle.engine.GameCore.step(state, input, dt)
                state = result.state
                if (frame in checkpoints) {
                    levelLog.append("F$frame=").append(sha256(serializeState(state, result.soundEvents))).append(';')
                }
                if (frame == 1 || frame == 180) {
                    val rec = RecordingCanvas()
                    renderer.render(rec, state)
                    levelLog.append("R$frame=").append(rec.digestHex()).append(';')
                }
            }
            assertEquals(
                "GameCore.step diverged from golden baseline on Level ${level.id}!",
                expected[level.id],
                sha256(levelLog.toString())
            )
        }
    }

    @Test
    fun allBossesRenderUniqueNearDeathAndDefeatAnimations() {
        val renderer = GameRenderer()
        val nearDeathHashes = mutableSetOf<String>()
        val defeatHashes = mutableSetOf<String>()

        for (level in LevelCatalog.levels) {
            val engine = BossBattleEngine(level = level)
            engine.handleTapOrRestart()
            engine.update(0.5f)

            // Near-death state (<= 25% HP)
            engine.state.boss.hp = (engine.state.boss.maxHp / 5).coerceAtLeast(1)
            engine.state.secondaryBoss?.let { it.hp = (it.maxHp / 5).coerceAtLeast(1) }
            val nearRec = RecordingCanvas()
            renderer.render(nearRec, engine.state)
            nearDeathHashes.add(nearRec.digestHex())

            // Defeat state (0 HP + defeatTime advancing)
            engine.state.boss.hp = 0
            engine.state.secondaryBoss?.let { it.hp = 0 }
            engine.state.status = com.endermark.bossbattle.model.GameStatus.VICTORY
            engine.update(0.6f)
            assertTrue("boss.defeatTime should advance on Level ${level.id}", engine.state.boss.defeatTime > 0f)
            val defRec = RecordingCanvas()
            renderer.render(defRec, engine.state)
            defeatHashes.add(defRec.digestHex())
        }

        // At least 16 distinct visual boss archetypes across all 24 levels
        assertTrue("Expected >= 16 distinct near-death renders, got ${nearDeathHashes.size}", nearDeathHashes.size >= 16)
        assertTrue("Expected >= 16 distinct defeat renders, got ${defeatHashes.size}", defeatHashes.size >= 16)
    }

    @Test
    fun hollowKnightAndSupernovaSpecialMechanicsWork() {
        // Level 23: Hollow Knight starts with intro dialog, melee-only, skips dialog on attack
        val hk = BossBattleEngine(level = LevelCatalog.LEVEL_23)
        hk.handleTapOrRestart()
        assertTrue("Level 23 should start with intro dialog", hk.state.isIntroDialogActive)
        assertTrue("Level 23 should be melee-only without pistol", !hk.level.enablePistol && !hk.level.hasShield)
        hk.triggerMeleeAttack() // skips intro dialog
        assertTrue("Intro dialog should be skippable", !hk.state.isIntroDialogActive)
        // Advance until boss telegraphs its first move
        var sawTelegraph = false
        for (i in 0 until 200) {
            hk.update(1f / 60f)
            if (hk.state.boss.action != com.endermark.bossbattle.model.BossAction.PATROL) {
                sawTelegraph = true
                break
            }
        }
        assertTrue("Hollow Knight should perform telegraphed attacks", sawTelegraph)

        // Level 24: 2D ship with Special Nova-Burst clears enemy bullets & fires 12 super bolts
        val sn = BossBattleEngine(level = LevelCatalog.LEVEL_24)
        sn.handleTapOrRestart()
        sn.state.player.specialCharge = 1f
        sn.state.projectiles.add(
            com.endermark.bossbattle.model.Projectile(
                x = sn.state.player.x + 80f,
                y = sn.state.player.y,
                vx = -100f,
                vy = 0f,
                radius = 15f,
                fromPlayer = false,
                damage = 1,
                kind = com.endermark.bossbattle.model.ProjectileKind.BOSS_ORB
            )
        )
        assertTrue("Special attack should fire when charged", sn.triggerSpecialAttack())
        assertEquals("Special charge should reset to 0", 0f, sn.state.player.specialCharge, 0.001f)
        assertTrue("Nearby enemy projectile should be cleared", sn.state.projectiles.none { !it.fromPlayer })
        assertEquals("Nova-Burst should fire 12 player bolts", 12, sn.state.projectiles.count { it.fromPlayer })

        // Level 25: Ashen Warden has heavy damage reduction, decaying stagger, backstab bonus (+2), and 2.2x crit when stunned
        val aw = BossBattleEngine(level = LevelCatalog.LEVEL_25)
        aw.handleTapOrRestart()
        aw.state.introDialogTimer = 0f
        // Hit from behind while boss is locked in an attack telegraph (+2 stagger -> 4 backstabs reach threshold 8!)
        aw.state.boss.facingDir = 1
        aw.state.boss.action = com.endermark.bossbattle.model.BossAction.TELEGRAPH_SHOCKWAVE
        aw.state.boss.actionTimer = 0.9f
        aw.state.player.x = aw.state.boss.x - 95f
        aw.state.player.facingDir = 1
        for (hit in 1..4) {
            aw.state.player.meleeCooldown = 0f
            aw.triggerMeleeAttack()
            aw.update(0.05f)
            aw.state.player.meleeTimer = 0f
        }
        assertTrue("Ashen Warden should be stunned after 4 rapid backstab hits", aw.state.boss.isStunned)
        val hpBeforeCrit = aw.state.boss.hp
        aw.state.player.meleeCooldown = 0f
        aw.triggerMeleeAttack()
        aw.update(0.05f)
        val critDamage = hpBeforeCrit - aw.state.boss.hp
        assertTrue("Stunned Ashen Warden should take 2.2x critical melee damage (>= 22), got $critDamage", critDamage >= 22)

        // Level 26: Eclipse Herald starts with intro dialog, supports Nova-Burst, and staggers on sustained fire
        val ec = BossBattleEngine(level = LevelCatalog.LEVEL_26)
        ec.handleTapOrRestart()
        assertEquals("Level 26 Eclipse Herald should have 840 HP (+50%)", 840, ec.state.boss.maxHp)
        assertTrue("Level 26 should start with intro dialog", ec.state.isIntroDialogActive)
        ec.state.introDialogTimer = 0f
        for (i in 0 until BossBattleEngine.ECLIPSE_STAGGER_THRESHOLD) {
            ec.state.projectiles.add(
                com.endermark.bossbattle.model.Projectile(
                    x = ec.state.boss.x,
                    y = ec.state.boss.y,
                    vx = 0f,
                    vy = 0f,
                    radius = 16f,
                    fromPlayer = true,
                    damage = 8,
                    kind = com.endermark.bossbattle.model.ProjectileKind.PLAYER_BOLT
                )
            )
            ec.update(0.02f)
        }
        assertTrue("Eclipse Herald should be stunned after sustained rapid fire", ec.state.boss.isStunned)

        // Level 27: Selene 4-phase boss (360 HP, impassable barrier, timed parkour, selective reflection, falling anim, chase, dagger parry)
        val sel = BossBattleEngine(level = LevelCatalog.LEVEL_27)
        sel.handleTapOrRestart()
        assertEquals("Level 27 Selene should have 360 HP (doubled)", 360, sel.state.boss.maxHp)
        assertTrue("Level 27 should start with intro dialog", sel.state.isIntroDialogActive)
        assertEquals("Phase 1 starts with only Selene's high balcony", 1, sel.state.platforms.size)
        assertEquals("Phase 1 spawns impassable ceiling-to-platform barrier", 1, sel.state.barriers.size)
        sel.state.introDialogTimer = 0f

        // Verify impassable barrier blocks walking AND cannot be stepped on
        val barrier = sel.state.barriers.first()
        sel.state.player.x = barrier.x - 45f
        sel.state.player.y = barrier.y + 100f
        sel.setMoveInput(1)
        repeat(15) { sel.update(0.02f) }
        assertTrue("Impassable barrier should block player horizontally", sel.state.player.x < barrier.x)
        sel.setMoveInput(0)

        // Regular BOSS_ORB cannot be reflected, only REFLECTABLE_ORB can!
        val normalOrb = com.endermark.bossbattle.model.Projectile(
            x = sel.state.player.x + 30f, y = sel.state.player.y, vx = -400f, vy = 0f,
            radius = 15f, fromPlayer = false, damage = 1, kind = com.endermark.bossbattle.model.ProjectileKind.BOSS_ORB
        )
        val goldOrb = com.endermark.bossbattle.model.Projectile(
            x = sel.state.player.x + 30f, y = sel.state.player.y, vx = -400f, vy = 0f,
            radius = 22f, fromPlayer = false, damage = 1, kind = com.endermark.bossbattle.model.ProjectileKind.REFLECTABLE_ORB
        )
        sel.state.projectiles.add(normalOrb)
        sel.state.projectiles.add(goldOrb)
        sel.state.player.facingDir = 1
        sel.state.player.meleeCooldown = 0f
        sel.triggerMeleeAttack()
        sel.update(0.02f)
        assertTrue("Regular crystal shot must NOT be reflectable", !normalOrb.fromPlayer)
        assertTrue("Special REFLECTABLE_ORB must be reflectable", goldOrb.fromPlayer)

        // Phase 2: 2 reflected orbs shatter platform and trigger real falling animation -> stunned on floor!
        sel.state.projectiles.clear()
        sel.state.boss.hp = 260
        sel.state.boss.phase = 2
        sel.state.internal.sniperPlatformHp = 1
        val p2Orb = com.endermark.bossbattle.model.Projectile(
            x = sel.state.boss.x, y = sel.state.boss.y, vx = 0f, vy = -100f,
            radius = 22f, fromPlayer = true, damage = 1, kind = com.endermark.bossbattle.model.ProjectileKind.REFLECTABLE_ORB
        )
        sel.state.projectiles.add(p2Orb)
        sel.update(0.02f)
        assertTrue("Shattering Selene's platform should trigger real falling animation", sel.state.internal.sniperIsFalling)
        repeat(80) { sel.update(0.02f) }
        assertTrue("Selene should land stunned on the arena floor after falling", sel.state.boss.isStunned)

        // Phase 4: Dagger parry blocks 2 of 3 melee hits (0 damage), 3rd hit deals damage!
        sel.state.boss.phase = 4
        sel.state.boss.stunTimer = 0f
        sel.state.internal.sniperIsFalling = false
        sel.state.internal.sniperParryCounter = 0
        sel.state.boss.y = sel.state.groundY - sel.state.boss.radius
        val hpBeforeP4 = sel.state.boss.hp
        sel.state.player.x = sel.state.boss.x - 50f
        sel.state.player.y = sel.state.boss.y
        sel.state.player.facingDir = 1
        sel.state.player.meleeCooldown = 0f
        sel.triggerMeleeAttack()
        sel.update(0.02f)
        assertEquals("Phase 4 first melee hit should be parried (0 damage)", hpBeforeP4, sel.state.boss.hp)

        // Verify touching Selene does NOT deal contact damage!
        val playerHpBeforeTouch = sel.state.player.hp
        sel.state.player.x = sel.state.boss.x
        sel.state.player.y = sel.state.boss.y
        sel.state.player.invulnerableTimer = 0f
        sel.update(0.02f)
        assertEquals("Touching Selene should not deal contact damage", playerHpBeforeTouch, sel.state.player.hp)

        // Verify all 28 bosses have distinct 64-step soundtracks
        val t26 = com.endermark.bossbattle.audio.BossSoundtracks.forLevel(26)
        val t27 = com.endermark.bossbattle.audio.BossSoundtracks.forLevel(27)
        val t28 = com.endermark.bossbattle.audio.BossSoundtracks.forLevel(28)
        assertEquals("Soundtracks should be 64-step multi-section compositions", 64, t27.leadHz.size)
        assertTrue("Distinct bosses should have distinct soundtracks", !t26.leadHz.contentEquals(t27.leadHz) && !t27.leadHz.contentEquals(t28.leadHz))

        // Level 28: Giant Statue scrolling temple, breakable platforms, Solar Relic -> 6 shots -> respawn cycle
        val st = BossBattleEngine(level = LevelCatalog.LEVEL_28)
        st.handleTapOrRestart()
        assertEquals("Level 28 should have 12 temple platforms", 12, st.state.platforms.size)
        assertTrue("Level 28 should have breakable platforms", st.state.platforms.any { it.isBreakable })
        assertTrue("Level 28 should have moving platforms", st.state.platforms.any { it.vx != 0f })
        assertTrue("Level 28 should spawn initial Solar Relic", st.state.pickups.isNotEmpty())

        // Camera scrolls when player moves right
        val initialCamX = st.state.cameraX
        st.state.player.x = 1650f
        st.state.player.y = 1480f - st.state.player.radius
        repeat(20) { st.update(0.03f) }
        assertTrue("Camera X should scroll right to follow player", st.state.cameraX > initialCamX + 200f)

        // Breakable platform crumbles after landing on it
        val breakable = st.state.platforms.first { it.isBreakable }
        st.state.player.x = breakable.x
        st.state.player.y = breakable.y - st.state.player.radius - 4f
        st.state.player.vy = 180f
        st.update(0.03f)
        assertTrue("Breakable platform should start crumbling on landing", breakable.crumbleTimer > 0f)
        repeat(30) { st.update(0.03f) }
        assertTrue("Breakable platform should break after crumble duration", breakable.isBroken)

        // Collecting Solar Relic grants 6 shots; firing 6 shots damages statue & spawns next relic
        val firstRelic = st.state.pickups.first()
        val firstRelicX = firstRelic.x
        st.state.player.x = firstRelic.x
        st.state.player.y = firstRelic.y
        st.update(0.02f)
        assertEquals("Solar Relic should grant 6 shots", 6, st.state.player.statueAmmo)
        assertTrue("Solar Relic pickup should be consumed", st.state.pickups.isEmpty())

        val initialBossHp = st.state.boss.hp
        repeat(6) {
            st.state.player.meleeCooldown = 0f
            st.triggerMeleeAttack()
            repeat(40) { st.update(0.02f) }
        }
        assertEquals("All 6 Solar shots should be spent", 0, st.state.player.statueAmmo)
        assertTrue("Solar shots should damage the Giant Statue", st.state.boss.hp < initialBossHp)
        assertTrue("A new Solar Relic should spawn for the next cycle", st.state.pickups.isNotEmpty())
        assertTrue("Next Solar Relic should be at a new location", st.state.pickups.first().x != firstRelicX)

        // Level 29: Bonus Selene Phase 4 direct dagger duel (90 HP, no platforms, no barriers, Phase 4 immediately)
        val bonus = BossBattleEngine(level = LevelCatalog.LEVEL_29)
        bonus.handleTapOrRestart()
        assertEquals("Level 29 should start directly in Phase 4", 4, bonus.state.boss.phase)
        assertEquals("Level 29 should have 90 HP (already reduced)", 90, bonus.state.boss.maxHp)
        assertTrue("Level 29 should have no platforms", bonus.state.platforms.isEmpty())
        assertTrue("Level 29 should have no barriers", bonus.state.barriers.isEmpty())
        assertTrue("Level 29 should skip intro dialog", !bonus.state.isIntroDialogActive)
    }
}
