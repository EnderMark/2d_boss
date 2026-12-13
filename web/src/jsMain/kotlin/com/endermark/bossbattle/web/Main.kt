package com.endermark.bossbattle.web

import com.endermark.bossbattle.engine.BossBattleEngine
import com.endermark.bossbattle.model.BattleMode
import com.endermark.bossbattle.model.BossLevel
import com.endermark.bossbattle.model.GameStatus
import com.endermark.bossbattle.model.LevelCatalog
import com.endermark.bossbattle.ui.GameRenderer
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLDivElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.events.KeyboardEvent
import org.w3c.dom.pointerevents.PointerEvent
import kotlin.math.min

fun main() {
    window.onload = { initApp() }
}

private fun initApp() {
    val menuScreen = document.getElementById("menuScreen") as HTMLDivElement
    val gameScreen = document.getElementById("gameScreen") as HTMLDivElement
    val levelGrid = document.getElementById("levelGrid") as HTMLDivElement
    val canvas = document.getElementById("gameCanvas") as HTMLCanvasElement
    val ctx = canvas.getContext("2d") as CanvasRenderingContext2D
    val backBtn = document.getElementById("backBtn") as HTMLButtonElement
    val muteBtn = document.getElementById("muteBtn") as HTMLButtonElement
    val volSlider = document.getElementById("volSlider") as HTMLInputElement
    val musicToggle = document.getElementById("musicToggle") as HTMLInputElement
    val sfxToggle = document.getElementById("sfxToggle") as HTMLInputElement

    // Uses the EXACT SAME shared GameRenderer as Android!
    val renderer = GameRenderer()
    val sound = WebSoundManager()
    var engine: BossBattleEngine? = null
    var lastTimeMs = 0.0
    var muted = false

    class PointerEntry(val id: Int, var x: Float, var y: Float)
    val activePointers = ArrayList<PointerEntry>()
    var joyPointerId: Int? = null
    var firePointerId: Int? = null
    var fireTapPending = false
    val keysDown = ArrayList<String>()

    fun findPointer(id: Int): PointerEntry? {
        for (i in 0 until activePointers.size) {
            val p = activePointers[i]
            if (p.id == id) return p
        }
        return null
    }

    fun upsertPointer(id: Int, x: Float, y: Float) {
        val existing = findPointer(id)
        if (existing != null) {
            existing.x = x
            existing.y = y
        } else {
            activePointers.add(PointerEntry(id, x, y))
        }
    }

    fun removePointer(id: Int) {
        for (i in activePointers.size - 1 downTo 0) {
            if (activePointers[i].id == id) activePointers.removeAt(i)
        }
    }

    fun resizeCanvas() {
        val dpr = window.devicePixelRatio.coerceIn(1.0, 2.0)
        canvas.width = (window.innerWidth * dpr).toInt()
        canvas.height = (window.innerHeight * dpr).toInt()
    }
    resizeCanvas()
    window.addEventListener("resize", { resizeCanvas() })

    var worldX = 0f
    var worldY = 0f
    fun computeWorld(clientX: Double, clientY: Double) {
        val dpr = window.devicePixelRatio.coerceIn(1.0, 2.0)
        val cx = clientX * dpr
        val cy = clientY * dpr
        val w = BossBattleEngine.DEFAULT_WORLD_WIDTH.toDouble()
        val h = BossBattleEngine.DEFAULT_WORLD_HEIGHT.toDouble()
        val scale = min(canvas.width / w, canvas.height / h)
        val offsetX = (canvas.width - w * scale) / 2.0
        val offsetY = (canvas.height - h * scale) / 2.0
        worldX = ((cx - offsetX) / scale).toFloat()
        worldY = ((cy - offsetY) / scale).toFloat()
    }

    fun applyInputs() {
        val eng = engine ?: return
        val lvl = eng.level
        when (lvl.mode) {
            BattleMode.MELEE_PLATFORMER -> {
                var dir = 0
                if (keysDown.contains("ArrowLeft") || keysDown.contains("KeyA")) dir -= 1
                if (keysDown.contains("ArrowRight") || keysDown.contains("KeyD")) dir += 1
                var blocking = keysDown.contains("ShiftLeft") || keysDown.contains("ShiftRight")
                val leftRect = renderer.leftButtonRect(lvl.hasShield)
                val rightRect = renderer.rightButtonRect(lvl.hasShield)
                val shieldRect = renderer.shieldButtonRect()
                for (i in 0 until activePointers.size) {
                    val p = activePointers[i]
                    if (leftRect.contains(p.x, p.y)) dir -= 1
                    if (rightRect.contains(p.x, p.y)) dir += 1
                    if (lvl.hasShield && shieldRect.contains(p.x, p.y)) blocking = true
                }
                eng.setMoveInput(dir.coerceIn(-1, 1))
                eng.setBlocking(blocking)
            }
            BattleMode.FREE_FLIGHT_SHOOTER -> {
                var jx = 0f
                var jy = 0f
                if (keysDown.contains("ArrowLeft") || keysDown.contains("KeyA")) jx -= 1f
                if (keysDown.contains("ArrowRight") || keysDown.contains("KeyD")) jx += 1f
                if (keysDown.contains("ArrowUp") || keysDown.contains("KeyW")) jy -= 1f
                if (keysDown.contains("ArrowDown") || keysDown.contains("KeyS")) jy += 1f
                val jp = joyPointerId?.let { findPointer(it) }
                if (jp != null) {
                    jx = (jp.x - renderer.padCenterX()) / renderer.padRadius()
                    jy = (jp.y - renderer.padCenterY()) / renderer.padRadius()
                }
                eng.setJoystickInput(jx, jy)
                val firing = firePointerId != null || fireTapPending ||
                    keysDown.contains("Space") || keysDown.contains("KeyZ") ||
                    keysDown.contains("KeyJ") || keysDown.contains("Enter")
                eng.setFiring(firing)
            }
            BattleMode.SHOOTER -> {
                if (keysDown.contains("ArrowLeft") || keysDown.contains("KeyA")) {
                    eng.setPlayerTargetX(eng.state.player.x - 45f)
                }
                if (keysDown.contains("ArrowRight") || keysDown.contains("KeyD")) {
                    eng.setPlayerTargetX(eng.state.player.x + 45f)
                }
            }
        }
    }

    fun startLevel(level: BossLevel) {
        sound.unlock()
        activePointers.clear()
        joyPointerId = null
        firePointerId = null
        keysDown.clear()
        engine = BossBattleEngine(level = level)
        menuScreen.style.display = "none"
        gameScreen.style.display = "block"
        resizeCanvas()
        sound.startMusic(level.id)
    }

    fun returnToMenu() {
        engine = null
        sound.stopMusic()
        activePointers.clear()
        joyPointerId = null
        firePointerId = null
        keysDown.clear()
        gameScreen.style.display = "none"
        menuScreen.style.display = "flex"
    }

    for (level in LevelCatalog.levels) {
        val card = document.createElement("button") as HTMLButtonElement
        card.className = "level-card"
        val badge = when {
            level.enableNTropy -> "⏱ CRASH 3 • TEMPO ⏱"
            level.enableNevanDmc3 -> "⚡ DMC3 • OPERA GOTICA ⚡"
            level.enableEventHorizon -> "🚀 SPAZIO • BUCO NERO 🚀"
            level.enableSamuraiDuel -> "⚔ SAMURAI • NO SCUDO ⚔"
            level.enableNightmareKing -> "⚔ HOLLOW • INCUBO ⚔"
            level.enableAuroraValkyrie -> "★ DELUXE • AURORA ★"
            level.enableSigridMuse -> "MUSE LIVE • 4 FASI"
            level.enableAmidar -> "AMIDAR • GRIGLIA"
            level.enableMrDo -> "MR. DO! • DIGGER"
            level.enableQix -> "QIX • ARCADE"
            level.enableBomberman -> "BOMBERMAN"
            level.enableNevan -> "DMC3 • OPERA"
            level.enableSigrid -> "4 FASI • MUSICA"
            level.enableForgeMaster -> "4 FASI • FORGIA"
            level.enableEclipseBoss -> "ECLISSI • STAGGER"
            level.enablePlayerSpecial -> "SPAZIO + NOVA"
            level.mode == BattleMode.FREE_FLIGHT_SHOOTER -> "SPAZIO 360°"
            level.enableStaggerBoss -> "HOLLOW • STAGGER"
            level.enableHollowKnight -> "HOLLOW KNIGHT"
            level.startInFinalPhase -> "BONUS • FASE 4"
            level.enableGlassCannon -> "GLASS CANNON"
            level.enableGiantStatue -> "SCROLLING 2D"
            level.enablePistol -> "PLATFORM PISTOLA"
            level.mode == BattleMode.MELEE_PLATFORMER -> "PLATFORM"
            else -> "ARCADE"
        }
        card.innerHTML = """
            <div class="level-top">
              <span class="level-title">${level.title}</span>
              <span class="mode-badge">$badge</span>
            </div>
            <div class="boss-name">${level.bossName}</div>
            <div class="level-sub">${level.subtitle}</div>
        """.trimIndent()
        card.onclick = { startLevel(level) }
        levelGrid.appendChild(card)
    }

    volSlider.oninput = {
        sound.volume = (volSlider.value.toDoubleOrNull() ?: 80.0) / 100.0
    }
    musicToggle.onchange = { sound.musicEnabled = musicToggle.checked }
    sfxToggle.onchange = { sound.sfxEnabled = sfxToggle.checked }
    backBtn.onclick = { returnToMenu() }
    muteBtn.onclick = {
        muted = !muted
        sound.musicEnabled = !muted && musicToggle.checked
        sound.sfxEnabled = !muted && sfxToggle.checked
        muteBtn.textContent = if (muted) "🔇 MUTO" else "🔊 AUDIO"
    }

    canvas.addEventListener("pointerdown", { ev ->
        val pe = ev as PointerEvent
        pe.preventDefault()
        sound.unlock()
        val eng = engine ?: return@addEventListener
        computeWorld(pe.clientX.toDouble(), pe.clientY.toDouble())
        val wx = worldX
        val wy = worldY
        if (eng.state.status != GameStatus.PLAYING) {
            if (renderer.isMenuButtonHit(wx, wy, eng.state)) {
                returnToMenu()
            } else {
                eng.handleTapOrRestart()
            }
            return@addEventListener
        }
        if (eng.state.isIntroDialogActive) {
            eng.state.introDialogTimer = 0f
            return@addEventListener
        }
        upsertPointer(pe.pointerId, wx, wy)
        when (eng.level.mode) {
            BattleMode.SHOOTER -> eng.setPlayerTargetX(wx)
            BattleMode.MELEE_PLATFORMER -> {
                if (renderer.jumpButtonRect(eng.level.hasShield).contains(wx, wy)) eng.triggerJump()
                if (renderer.attackButtonRect(eng.level.hasShield).contains(wx, wy)) eng.triggerMeleeAttack()
            }
            BattleMode.FREE_FLIGHT_SHOOTER -> {
                if (eng.level.enablePlayerSpecial && renderer.specialButtonRect().contains(wx, wy)) {
                    eng.triggerSpecialAttack()
                } else if (renderer.fireButtonRect().contains(wx, wy)) {
                    firePointerId = pe.pointerId
                    fireTapPending = true
                } else if (wx < 560f || joyPointerId == null) {
                    joyPointerId = pe.pointerId
                }
            }
        }
        applyInputs()
    })

    canvas.addEventListener("pointermove", { ev ->
        val pe = ev as PointerEvent
        if (findPointer(pe.pointerId) == null) return@addEventListener
        pe.preventDefault()
        val eng = engine ?: return@addEventListener
        computeWorld(pe.clientX.toDouble(), pe.clientY.toDouble())
        val wx = worldX
        val wy = worldY
        upsertPointer(pe.pointerId, wx, wy)
        if (eng.level.mode == BattleMode.SHOOTER) {
            eng.setPlayerTargetX(wx)
        }
        applyInputs()
    })

    val releasePointer: (org.w3c.dom.events.Event) -> Unit = { ev ->
        val pe = ev as PointerEvent
        removePointer(pe.pointerId)
        if (joyPointerId == pe.pointerId) joyPointerId = null
        if (firePointerId == pe.pointerId) firePointerId = null
        applyInputs()
    }
    canvas.addEventListener("pointerup", releasePointer)
    canvas.addEventListener("pointercancel", releasePointer)

    window.addEventListener("keydown", { ev ->
        val ke = ev as KeyboardEvent
        val eng = engine ?: return@addEventListener
        if (ke.code == "Escape") {
            returnToMenu()
            return@addEventListener
        }
        when (ke.code) {
            "ArrowUp", "ArrowDown", "ArrowLeft", "ArrowRight", "Space" -> ke.preventDefault()
        }
        sound.unlock()
        if (eng.state.status != GameStatus.PLAYING) {
            if (ke.code == "Space" || ke.code == "Enter") eng.handleTapOrRestart()
            return@addEventListener
        }
        val firstPress = !keysDown.contains(ke.code)
        if (firstPress) keysDown.add(ke.code)
        if (firstPress && eng.level.mode == BattleMode.MELEE_PLATFORMER) {
            if (ke.code == "Space" || ke.code == "ArrowUp" || ke.code == "KeyW") eng.triggerJump()
            if (ke.code == "KeyZ" || ke.code == "KeyJ" || ke.code == "Enter") eng.triggerMeleeAttack()
        }
        if (firstPress && eng.level.mode == BattleMode.FREE_FLIGHT_SHOOTER) {
            if (ke.code == "Space" || ke.code == "KeyZ" || ke.code == "KeyJ" || ke.code == "Enter") {
                fireTapPending = true
            }
        }
        if (firstPress && eng.level.enablePlayerSpecial) {
            if (ke.code == "KeyX" || ke.code == "KeyE" || ke.code == "ShiftLeft" || ke.code == "ShiftRight") {
                eng.triggerSpecialAttack()
            }
        }
        applyInputs()
    })

    window.addEventListener("keyup", { ev ->
        val ke = ev as KeyboardEvent
        keysDown.remove(ke.code)
        applyInputs()
    })

    fun frame(nowMs: Double) {
        val dt = if (lastTimeMs == 0.0) 0.016f else ((nowMs - lastTimeMs) / 1000.0).toFloat().coerceIn(0f, 0.05f)
        lastTimeMs = nowMs
        val eng = engine
        if (eng != null) {
            applyInputs()
            eng.update(dt)
            fireTapPending = false
            if (eng.level.enableSigrid || eng.level.enableNevan || eng.level.enableSigridMuse || eng.level.enableAuroraValkyrie || eng.level.enableNightmareKing || eng.level.enableSamuraiDuel || eng.level.enableEventHorizon || eng.level.enableNevanDmc3 || eng.level.enableNTropy) {
                sound.setPhase(eng.state.boss.phase)
            }
            for (evt in eng.drainSoundEvents()) {
                sound.play(evt)
            }
            renderer.render(HtmlCanvasAdapter(ctx, canvas.width, canvas.height), eng.state)
        }
        window.requestAnimationFrame(::frame)
    }
    window.requestAnimationFrame(::frame)
}
