package com.endermark.bossbattle.web

import com.endermark.bossbattle.audio.BossSoundtracks
import com.endermark.bossbattle.audio.BossTrack
import com.endermark.bossbattle.audio.WaveKind
import com.endermark.bossbattle.model.GameSoundEvent
import kotlinx.browser.window

class WebSoundManager {
    var volume: Double = 0.8
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopMusic() else if (isPlayingLevel) startMusic(currentLevelId)
        }
    var sfxEnabled: Boolean = true

    private var ctx: dynamic = null
    private var masterGain: dynamic = null
    private var reverbInput: dynamic = null
    private var noiseBuffer: dynamic = null
    private var musicTimerId: Int? = null
    private var musicStep: Int = 0
    private var isPlayingLevel: Boolean = false
    private var currentLevelId: Int = 1
    private var currentPhase: Int = 1
    private var currentTrack: BossTrack = BossSoundtracks.forLevel(1)

    private fun waveName(kind: WaveKind): String = when (kind) {
        WaveKind.SQUARE -> "square"
        WaveKind.SAW -> "sawtooth"
        WaveKind.TRIANGLE -> "triangle"
        WaveKind.SINE -> "sine"
    }

    fun unlock() {
        if (ctx == null) {
            ctx = js("new (window.AudioContext || window.webkitAudioContext)()")
            setupAudioGraph()
        }
        if (ctx != null && ctx.state == "suspended") {
            ctx.resume()
        }
    }

    private fun setupAudioGraph() {
        val c = ctx ?: return
        try {
            val master = c.createGain()
            master.gain.value = 1.0
            master.connect(c.destination)
            masterGain = master

            // Warm Cathedral Echo / Reverb bus (dual-tap filtered feedback delay)
            val revIn = c.createGain()
            revIn.gain.value = 0.42
            val delay1 = c.createDelay(1.0)
            delay1.delayTime.value = 0.23
            val delay2 = c.createDelay(1.0)
            delay2.delayTime.value = 0.37
            val lp = c.createBiquadFilter()
            lp.type = "lowpass"
            lp.frequency.value = 2400.0
            val fb = c.createGain()
            fb.gain.value = 0.36

            revIn.connect(delay1)
            revIn.connect(delay2)
            delay1.connect(lp)
            delay2.connect(lp)
            lp.connect(master)
            lp.connect(fb)
            fb.connect(delay1)
            reverbInput = revIn

            // Pre-generate 0.5s white-noise buffer for cinematic snares, hi-hats, sword whooshes & blasts
            val sr = (c.sampleRate as Double).toInt().coerceAtLeast(22050)
            val len = sr / 2
            val buf = c.createBuffer(1, len, sr)
            val data = buf.getChannelData(0)
            var seed = 1337
            for (i in 0 until len) {
                seed = (seed * 16807) % 2147483647
                data[i] = (seed.toDouble() / 1073741823.5) - 1.0
            }
            noiseBuffer = buf
        } catch (_: Throwable) {
        }
    }

    fun setPhase(phase: Int) {
        if (!isPlayingLevel || phase == currentPhase) return
        startMusic(currentLevelId, phase)
    }

    fun startMusic(levelId: Int = currentLevelId, phase: Int = 1) {
        stopMusic()
        currentLevelId = levelId
        currentPhase = phase
        currentTrack = BossSoundtracks.forLevel(levelId, phase)
        musicStep = 0
        isPlayingLevel = true
        if (!musicEnabled) return
        unlock()
        if (levelId == 40) {
            startAuroraSymphony(phase)
            return
        }
        if (levelId == 41) {
            startNightmareKingSymphony(phase)
            return
        }
        val track = currentTrack
        val leadType = waveName(track.leadWave)
        val bassType = waveName(track.bassWave)
        val durSec = (track.stepMs / 1000.0) * 0.92
        musicTimerId = window.setInterval({
            if (!musicEnabled || volume <= 0.01) return@setInterval
            val idx = musicStep % track.leadHz.size
            val leadFreq = track.leadHz[idx]
            val bassFreq = track.bassHz[idx]
            val arpFreq = track.arpHz[idx]
            val drum = track.drumMask[idx % track.drumMask.size]
            musicStep += 1
            if (leadFreq > 0.0) {
                playTone(leadFreq, durSec, leadType, 0.075 * volume)
            }
            if (bassFreq > 0.0) {
                playTone(bassFreq, durSec * 1.15, bassType, 0.095 * volume)
            }
            if (arpFreq > 0.0) {
                playTone(arpFreq, durSec * 0.75, "triangle", 0.045 * volume)
            }
            if (drum == 1 || drum == 3) {
                playSweep(135.0, 42.0, 0.07, "sine", 0.08 * volume)
            }
        }, track.stepMs)
    }

    private fun startAuroraSymphony(phase: Int) {
        val track = currentTrack
        val stepMs = track.stepMs
        val durSec = (stepMs / 1000.0) * 0.95
        // Symphonic chord progressions per movement (Hz triads: root, 3rd, 5th)
        val chords: Array<DoubleArray> = when (phase) {
            1 -> arrayOf( // Movement I: Dm -> Bb -> Gm -> A (Celestial Cathedral)
                doubleArrayOf(293.66, 349.23, 440.00),
                doubleArrayOf(233.08, 293.66, 349.23),
                doubleArrayOf(196.00, 233.08, 293.66),
                doubleArrayOf(220.00, 277.18, 329.63)
            )
            2 -> arrayOf( // Movement II: Em -> C -> Am -> B (Prismatic Storm)
                doubleArrayOf(329.63, 392.00, 493.88),
                doubleArrayOf(261.63, 329.63, 392.00),
                doubleArrayOf(220.00, 261.63, 329.63),
                doubleArrayOf(246.94, 311.13, 369.99)
            )
            else -> arrayOf( // Movement III: F#m -> D -> Bm -> C# (Celestial Apotheosis)
                doubleArrayOf(369.99, 440.00, 554.37),
                doubleArrayOf(293.66, 369.99, 440.00),
                doubleArrayOf(246.94, 293.66, 369.99),
                doubleArrayOf(277.18, 349.23, 415.30)
            )
        }
        musicTimerId = window.setInterval({
            if (!musicEnabled || volume <= 0.01) return@setInterval
            val step = musicStep
            val idx = step % track.leadHz.size
            val leadFreq = track.leadHz[idx]
            val bassFreq = track.bassHz[idx]
            val arpFreq = track.arpHz[idx]
            val drum = track.drumMask[idx % track.drumMask.size]
            musicStep += 1

            // 1. Lush Polyphonic Cathedral Pad every 8 steps!
            if (step % 8 == 0) {
                val chord = chords[(step / 8) % chords.size]
                val padDur = durSec * 7.8
                for (hz in chord) {
                    playRichTone(hz, padDur, "sawtooth", 0.026 * volume, filterHz = 1350.0, detuneCents = -6.0, sendReverb = true, attackSec = 0.08)
                    playRichTone(hz, padDur, "triangle", 0.022 * volume, filterHz = 1600.0, detuneCents = 6.0, sendReverb = true, attackSec = 0.08)
                }
            }

            // 2. Crystalline Detuned Lead + Cathedral Reverb!
            if (leadFreq > 0.0) {
                val leadWave = if (phase >= 2) "sawtooth" else "triangle"
                playRichTone(leadFreq, durSec * 1.15, leadWave, 0.062 * volume, filterHz = if (phase == 3) 3400.0 else 2500.0, detuneCents = 4.0, sendReverb = true)
                if (phase >= 2 && step % 2 == 0) {
                    playRichTone(leadFreq * 2.0, durSec * 0.6, "sine", 0.022 * volume, filterHz = 4200.0, sendReverb = true)
                }
            }

            // 3. Deep Sub-Bass + Warm Mid Bass
            if (bassFreq > 0.0) {
                playRichTone(bassFreq, durSec * 1.2, "triangle", 0.090 * volume, filterHz = 650.0, sendReverb = false)
                playTone(bassFreq * 0.5, durSec * 1.1, "sine", 0.075 * volume)
            }

            // 4. Shimmering Celestial Harp Arpeggio
            if (arpFreq > 0.0) {
                playRichTone(arpFreq * 2.0, durSec * 0.85, "sine", 0.032 * volume, filterHz = 4000.0, sendReverb = true)
            }

            // 5. Full Drum Kit (Punchy Kick + Noise Snare + Crisp Hi-Hat!)
            if (drum == 1 || drum == 3) {
                playSweep(155.0, 38.0, 0.09, "sine", 0.11 * volume)
            }
            if (drum == 2 || drum == 3 || (phase >= 2 && step % 4 == 2)) {
                playNoiseBurst(0.085, 1900.0, "bandpass", 0.065 * volume, sendReverb = true)
            }
            if (step % 2 == 1 || phase == 3) {
                playNoiseBurst(0.032, 7800.0, "highpass", 0.026 * volume, sendReverb = false)
            }
        }, stepMs)
    }

    private fun startNightmareKingSymphony(phase: Int) {
        // Composed 6/8 Gothic Waltz in D Harmonic Minor (Nightmare King Grimm / Christopher Larkin inspired!)
        // 48-step score (8 measures of 6 eighth-notes): Dm -> Dm/C# -> Bbmaj7 -> A7 -> Gm -> Dm/F -> E°7 -> A7
        val stepMs = when (phase) {
            1 -> 132
            2 -> 118
            else -> 108
        }
        val dur = (stepMs / 1000.0) * 0.96
        val melody = doubleArrayOf(
            // M1 (Dm): D5 - F5 - A5 - G5 - F5 - E5
            587.33, 698.46, 880.00, 783.99, 698.46, 659.25,
            // M2 (A7/C#): C#5 - E5 - A5 - G5 - E5 - C#5
            554.37, 659.25, 880.00, 783.99, 659.25, 554.37,
            // M3 (Bb): D5 - F5 - Bb5 - A5 - G5 - F5
            587.33, 698.46, 932.33, 880.00, 783.99, 698.46,
            // M4 (A7): E5 - - - A5 - G5 - F5 - E5
            659.25, 0.0, 880.00, 783.99, 698.46, 659.25,
            // M5 (Gm): G5 - Bb5 - D6 - C#6 - Bb5 - A5
            783.99, 932.33, 1174.66, 1108.73, 932.33, 880.00,
            // M6 (Dm/F): A5 - F5 - D5 - E5 - F5 - A5
            880.00, 698.46, 587.33, 659.25, 698.46, 880.00,
            // M7 (Edim): Bb5 - G5 - E5 - G5 - Bb5 - G5
            932.33, 783.99, 659.25, 783.99, 932.33, 783.99,
            // M8 (A7): A5 - - - G5 - F5 - E5 - C#5
            880.00, 0.0, 783.99, 698.46, 659.25, 554.37
        )
        val bassRoots = doubleArrayOf(
            146.83, // D3
            138.59, // C#3
            116.54, // Bb2
            110.00, // A2
            98.00,  // G2
            87.31,  // F2
            82.41,  // E2
            110.00  // A2
        )
        val organChords = arrayOf(
            doubleArrayOf(293.66, 349.23, 440.00), // Dm
            doubleArrayOf(277.18, 329.63, 440.00), // A/C#
            doubleArrayOf(233.08, 293.66, 349.23), // Bb
            doubleArrayOf(220.00, 277.18, 329.63), // A7
            doubleArrayOf(196.00, 233.08, 293.66), // Gm
            doubleArrayOf(174.61, 220.00, 293.66), // Dm/F
            doubleArrayOf(164.81, 196.00, 233.08), // Edim
            doubleArrayOf(220.00, 277.18, 329.63)  // A7
        )

        musicTimerId = window.setInterval({
            if (!musicEnabled || volume <= 0.01) return@setInterval
            val step = musicStep
            val idx = step % 48
            val measure = idx / 6
            val beatInBar = idx % 6
            musicStep += 1

            val root = bassRoots[measure]
            val chord = organChords[measure]
            val lead = melody[idx]

            // 1. Gothic Cathedral Pipe Organ (3 stops: 8' + 4' + dark sub) on downbeat & beat 4!
            if (beatInBar == 0) {
                val chordDur = dur * 5.8
                for (hz in chord) {
                    playRichTone(hz, chordDur, "sawtooth", 0.024 * volume, filterHz = 1250.0, detuneCents = -5.0, sendReverb = true, attackSec = 0.03)
                    playRichTone(hz * 2.0, chordDur * 0.85, "triangle", 0.014 * volume, filterHz = 2100.0, detuneCents = 5.0, sendReverb = true, attackSec = 0.03)
                }
                // Deep Pedal Pipe + Orchestral Timpani Boom on 1!
                playRichTone(root, dur * 3.0, "sawtooth", 0.095 * volume, filterHz = 480.0, sendReverb = true)
                playSweep(115.0, 42.0, 0.16, "sine", 0.14 * volume)
            } else if (beatInBar == 3) {
                // Waltz accent on beat 4 (6/8 pulse!)
                playRichTone(root * 1.5, dur * 1.6, "triangle", 0.070 * volume, filterHz = 720.0, sendReverb = false)
                playNoiseBurst(0.08, 1650.0, "bandpass", 0.065 * volume, sendReverb = true)
            }

            // 2. Sharp Baroque Harpsichord arpeggios on every eighth note!
            val harpHz = chord[beatInBar % 3] * (if (beatInBar >= 3) 2.0 else 1.0)
            playRichTone(harpHz, dur * 0.65, "sawtooth", 0.032 * volume, filterHz = 3600.0, sendReverb = true, attackSec = 0.003)

            // 3. Dramatic Violin / Organ Lead Melody!
            if (lead > 0.0) {
                playRichTone(lead, dur * 1.25, "sawtooth", 0.060 * volume, filterHz = if (phase == 3) 3400.0 else 2500.0, detuneCents = 4.0, sendReverb = true, attackSec = 0.012)
                if (phase >= 2) {
                    playRichTone(lead * 0.5, dur * 1.15, "triangle", 0.035 * volume, filterHz = 1800.0, detuneCents = -4.0, sendReverb = true)
                }
            }

            // 4. Driving Battle Percussion in Phase 2 & 3
            if (phase >= 2 && (beatInBar == 2 || beatInBar == 5)) {
                playNoiseBurst(0.035, 6800.0, "highpass", 0.030 * volume, sendReverb = false)
            }
            if (phase == 3 && beatInBar == 4) {
                playSweep(140.0, 46.0, 0.09, "sine", 0.10 * volume)
            }
        }, stepMs)
    }

    fun stopMusic() {
        isPlayingLevel = false
        val id = musicTimerId
        if (id != null) {
            window.clearInterval(id)
            musicTimerId = null
        }
    }

    fun play(event: GameSoundEvent) {
        if (!sfxEnabled || volume <= 0.01) return
        unlock()
        val gain = 0.22 * volume
        val deluxe = (currentLevelId >= 40)
        when (event) {
            GameSoundEvent.PLAYER_SHOT -> {
                playSweep(780.0, 320.0, 0.08, "square", gain)
            }
            GameSoundEvent.ATTACK -> {
                // Multi-layer sword slash: filtered air whoosh + metallic shimmer!
                playNoiseBurst(0.09, 1700.0, "bandpass", gain * 0.55, sendReverb = deluxe)
                playSweep(580.0, 190.0, 0.10, "sawtooth", gain * 0.70)
                if (deluxe) playRichTone(1180.0, 0.09, "triangle", gain * 0.28, filterHz = 3600.0, sendReverb = true)
            }
            GameSoundEvent.JUMP -> {
                playSweep(260.0, 560.0, 0.11, if (deluxe) "triangle" else "square", gain * 0.85)
            }
            GameSoundEvent.DOUBLE_JUMP -> {
                playSweep(440.0, 880.0, 0.12, "triangle", gain * 0.85)
                if (deluxe) playRichTone(1046.5, 0.14, "sine", gain * 0.30, filterHz = 4000.0, sendReverb = true)
            }
            GameSoundEvent.BOSS_HIT -> {
                // Heavy sub-punch + crisp crystalline impact!
                playSweep(190.0, 55.0, 0.11, "sine", gain * 1.15)
                playSweep(320.0, 130.0, 0.09, "sawtooth", gain * 0.75)
                if (deluxe) playRichTone(880.0, 0.14, "triangle", gain * 0.32, filterHz = 3200.0, sendReverb = true)
            }
            GameSoundEvent.PLAYER_HIT -> {
                playNoiseBurst(0.16, 650.0, "lowpass", gain * 0.75, sendReverb = deluxe)
                playSweep(180.0, 58.0, 0.22, "sawtooth", gain * 1.15)
            }
            GameSoundEvent.SHIELD_BLOCK -> {
                // Resonant celestial bell parry!
                playRichTone(880.0, 0.22, "triangle", gain * 0.65, filterHz = 4000.0, sendReverb = true)
                playRichTone(1318.5, 0.26, "sine", gain * 0.48, filterHz = 4500.0, sendReverb = true)
            }
            GameSoundEvent.BOSS_ATTACK -> {
                playSweep(380.0, 165.0, 0.13, if (deluxe) "triangle" else "square", gain * 0.85)
                if (deluxe) playNoiseBurst(0.08, 2200.0, "bandpass", gain * 0.35, sendReverb = true)
            }
            GameSoundEvent.BOSS_CHARGE -> {
                playSweep(180.0, 680.0, 0.28, "sawtooth", gain * 0.85)
                if (deluxe) {
                    playRichTone(440.0, 0.36, "triangle", gain * 0.38, filterHz = 2800.0, sendReverb = true)
                    playRichTone(659.25, 0.36, "sine", gain * 0.30, filterHz = 3200.0, sendReverb = true)
                }
            }
            GameSoundEvent.BOSS_VANISH -> {
                playSweep(760.0, 220.0, 0.20, "sine", gain)
                if (deluxe) playNoiseBurst(0.14, 3400.0, "highpass", gain * 0.28, sendReverb = true)
            }
            GameSoundEvent.CAMERA_SHUTTER -> playSweep(1200.0, 300.0, 0.06, "square", gain)
            GameSoundEvent.PICKUP -> {
                playRichTone(587.33, 0.14, "triangle", gain * 0.65, filterHz = 3600.0, sendReverb = true)
                playRichTone(1174.66, 0.22, "sine", gain * 0.45, filterHz = 4200.0, sendReverb = true)
            }
            GameSoundEvent.ARMOR_BREAK -> {
                playNoiseBurst(0.26, 950.0, "lowpass", gain * 0.90, sendReverb = true)
                playSweep(520.0, 82.0, 0.30, "sawtooth", gain * 1.15)
                playRichTone(1046.5, 0.35, "triangle", gain * 0.45, filterHz = 4000.0, sendReverb = true)
            }
            GameSoundEvent.LASER_FIRE -> {
                playSweep(1040.0, 210.0, 0.28, "sawtooth", gain * 0.95)
                playSweep(520.0, 110.0, 0.26, "triangle", gain * 0.70)
                if (deluxe) playNoiseBurst(0.22, 2600.0, "bandpass", gain * 0.45, sendReverb = true)
            }
            GameSoundEvent.VICTORY -> {
                // Harmonized orchestral fanfare!
                playRichTone(523.25, 0.22, "triangle", gain * 0.75, filterHz = 3600.0, sendReverb = true)
                window.setTimeout({
                    playRichTone(659.25, 0.22, "triangle", gain * 0.75, filterHz = 3800.0, sendReverb = true)
                    playRichTone(523.25, 0.22, "sine", gain * 0.45, filterHz = 3200.0, sendReverb = true)
                }, 140)
                window.setTimeout({
                    playRichTone(783.99, 0.55, "triangle", gain * 0.85, filterHz = 4200.0, sendReverb = true)
                    playRichTone(1046.50, 0.55, "sine", gain * 0.55, filterHz = 4600.0, sendReverb = true)
                }, 280)
            }
            GameSoundEvent.DEFEAT -> {
                playTone(329.63, 0.16, "sawtooth", gain)
                window.setTimeout({ playTone(261.63, 0.16, "sawtooth", gain) }, 160)
                window.setTimeout({ playTone(196.00, 0.32, "sawtooth", gain) }, 320)
            }
        }
    }

    private fun playRichTone(
        freq: Double,
        duration: Double,
        type: String,
        gainVal: Double,
        filterHz: Double = 2400.0,
        detuneCents: Double = 0.0,
        sendReverb: Boolean = false,
        attackSec: Double = 0.008
    ) {
        val c = ctx ?: return
        try {
            val now = c.currentTime as Double
            val osc = c.createOscillator()
            val filter = c.createBiquadFilter()
            val g = c.createGain()
            osc.type = type
            osc.frequency.setValueAtTime(freq, now)
            if (detuneCents != 0.0) osc.detune.setValueAtTime(detuneCents, now)
            filter.type = "lowpass"
            filter.frequency.setValueAtTime(filterHz, now)
            g.gain.setValueAtTime(0.0008, now)
            g.gain.linearRampToValueAtTime(gainVal, now + attackSec)
            g.gain.exponentialRampToValueAtTime(0.0008, now + duration)
            osc.connect(filter)
            filter.connect(g)
            g.connect(masterGain ?: c.destination)
            if (sendReverb && reverbInput != null) {
                g.connect(reverbInput)
            }
            osc.start(now)
            osc.stop(now + duration + 0.02)
        } catch (_: Throwable) {
        }
    }

    private fun playNoiseBurst(
        duration: Double,
        filterHz: Double,
        filterType: String,
        gainVal: Double,
        sendReverb: Boolean = false
    ) {
        val c = ctx ?: return
        val buf = noiseBuffer ?: return
        try {
            val now = c.currentTime as Double
            val src = c.createBufferSource()
            src.buffer = buf
            val filter = c.createBiquadFilter()
            filter.type = filterType
            filter.frequency.setValueAtTime(filterHz, now)
            val g = c.createGain()
            g.gain.setValueAtTime(gainVal, now)
            g.gain.exponentialRampToValueAtTime(0.0008, now + duration)
            src.connect(filter)
            filter.connect(g)
            g.connect(masterGain ?: c.destination)
            if (sendReverb && reverbInput != null) {
                g.connect(reverbInput)
            }
            src.start(now)
            src.stop(now + duration + 0.02)
        } catch (_: Throwable) {
        }
    }

    private fun playTone(freq: Double, duration: Double, type: String, gainVal: Double) {
        val c = ctx ?: return
        try {
            val now = c.currentTime as Double
            val osc = c.createOscillator()
            val g = c.createGain()
            osc.type = type
            osc.frequency.setValueAtTime(freq, now)
            g.gain.setValueAtTime(gainVal, now)
            g.gain.exponentialRampToValueAtTime(0.001, now + duration)
            osc.connect(g)
            g.connect(masterGain ?: c.destination)
            osc.start(now)
            osc.stop(now + duration)
        } catch (_: Throwable) {
        }
    }

    private fun playSweep(startHz: Double, endHz: Double, duration: Double, type: String, gainVal: Double) {
        val c = ctx ?: return
        try {
            val now = c.currentTime as Double
            val osc = c.createOscillator()
            val g = c.createGain()
            osc.type = type
            osc.frequency.setValueAtTime(startHz, now)
            osc.frequency.exponentialRampToValueAtTime(endHz.coerceAtLeast(20.0), now + duration)
            g.gain.setValueAtTime(gainVal, now)
            g.gain.exponentialRampToValueAtTime(0.001, now + duration)
            osc.connect(g)
            g.connect(masterGain ?: c.destination)
            osc.start(now)
            osc.stop(now + duration)
        } catch (_: Throwable) {
        }
    }
}
