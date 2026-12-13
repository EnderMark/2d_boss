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
        if (levelId == 42) {
            startSamuraiDuelSymphony(phase)
            return
        }
        if (levelId == 43) {
            startEventHorizonSymphony(phase)
            return
        }
        if (levelId == 44) {
            startNevanDmc3Symphony(phase)
            return
        }
        if (levelId == 45) {
            startNTropySymphony(phase)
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

    private fun startNTropySymphony(phase: Int) {
        val stepMs = when (phase) {
            1 -> 130
            2 -> 118
            else -> 106
        }
        val durSec = (stepMs / 1000.0) * 0.92
        // Crash Bandicoot 3: Warped — Dr. N. Tropy Clockwork Marimba & Chromatic Brass Groove!
        val C2 = 65.41; val Eb2 = 77.78; val Fs2 = 92.50; val G2 = 98.00; val Ab2 = 103.83; val B2 = 123.47
        val C4 = 261.63; val Eb4 = 311.13; val F4 = 349.23; val Fs4 = 369.99; val G4 = 392.00; val Ab4 = 415.30; val B4 = 493.88; val C5 = 523.25; val Eb5 = 622.25

        // Bouncy sinister Crash Bandicoot marimba/xylophone melody (chromatic tritone swagger!)
        val marimba = doubleArrayOf(
            C4, 0.0, Eb4, Fs4, G4, 0.0, Fs4, Eb4,
            C4, 0.0, G4, Ab4, G4, Fs4, F4, Eb4,
            C4, 0.0, Eb4, G4, C5, 0.0, B4, Ab4,
            G4, Fs4, F4, Eb4, B4 * 0.5, 0.0, C4, 0.0
        )
        // Bouncy tuba/synth-bass line
        val bass = doubleArrayOf(
            C2, 0.0, C2 * 2.0, 0.0, G2, 0.0, Fs2, 0.0,
            C2, 0.0, Eb2, 0.0, G2, 0.0, Ab2, G2,
            C2, 0.0, C2 * 2.0, 0.0, Ab2, 0.0, G2, 0.0,
            Fs2, 0.0, G2, 0.0, B2 * 0.5, 0.0, C2, 0.0
        )
        // Brass stabs on dramatic accents
        val brassStab = doubleArrayOf(
            C5, 0.0, 0.0, 0.0, 0.0, 0.0, Eb5, 0.0,
            0.0, 0.0, G4, 0.0, Ab4, 0.0, G4, 0.0,
            C5, 0.0, 0.0, 0.0, Eb5, 0.0, 0.0, 0.0,
            B4, 0.0, 0.0, 0.0, C5, 0.0, 0.0, 0.0
        )

        musicTimerId = window.setInterval({
            if (!musicEnabled || volume <= 0.01) return@setInterval
            val step = musicStep
            val idx = step % 32
            musicStep += 1

            val shift = if (phase == 3) 1.05946 else 1.0

            // 1. Iconic Clockwork Tick-Tock Percussion on every beat!
            val tickFreq = if (idx % 2 == 0) 3200.0 else 2350.0
            playNoiseBurst(0.018, tickFreq, "bandpass", 0.042 * volume, sendReverb = true)

            // 2. Bouncy Wooden Marimba / Xylophone Lead (fast woody transient!)
            val mHz = marimba[idx]
            if (mHz > 0.0) {
                playRichTone(mHz * shift, durSec * 0.65, "triangle", 0.075 * volume, filterHz = 3400.0, sendReverb = true, attackSec = 0.002)
                playRichTone(mHz * shift * 2.0, durSec * 0.25, "sine", 0.028 * volume, filterHz = 4800.0, sendReverb = false, attackSec = 0.001)
            }

            // 3. Bouncy Crash Tuba / Synth Bass
            val bHz = bass[idx]
            if (bHz > 0.0) {
                playRichTone(bHz * shift, durSec * 0.95, "sawtooth", 0.085 * volume, filterHz = 780.0, sendReverb = false, attackSec = 0.005)
                playTone(bHz * shift, durSec * 0.95, "sine", 0.075 * volume)
            }

            // 4. Sinister Clockwork Brass Stabs (Phases 1-3, harmonized in Phase 2+)
            val brHz = brassStab[idx]
            if (brHz > 0.0) {
                playRichTone(brHz * shift, durSec * 1.4, "sawtooth", 0.048 * volume, filterHz = 2600.0, detuneCents = 5.0, sendReverb = true, attackSec = 0.012)
                if (phase >= 2) {
                    playRichTone(brHz * shift * 0.75, durSec * 1.4, "square", 0.026 * volume, filterHz = 2000.0, detuneCents = -5.0, sendReverb = true, attackSec = 0.012)
                }
            }

            // 5. Punchy Tribal Crash Kick & Snare
            val beat = idx % 8
            if (beat == 0 || beat == 3 || (phase >= 2 && beat == 6)) {
                playSweep(155.0, 46.0, 0.11, "sine", 0.130 * volume)
            }
            if (beat == 2 || beat == 6) {
                playNoiseBurst(0.065, 1950.0, "highpass", 0.055 * volume, sendReverb = true)
            }
        }, stepMs)
    }

    private fun startNevanDmc3Symphony(phase: Int) {
        val stepMs = when (phase) {
            1 -> 118
            2 -> 110
            else -> 102
        }
        val durSec = (stepMs / 1000.0) * 0.94
        // DMC3 Nevan Battle OST: E Phrygian / Harmonic Minor Industrial Gothic Metal!
        // Heavy syncopated palm-muted Drop-E metal guitar chug riff (Hz)
        val E2 = 82.41; val F2 = 87.31; val G2 = 98.00; val A2 = 110.00; val Bb2 = 116.54; val B2 = 123.47; val C3 = 130.81
        val metalRiff = doubleArrayOf(
            E2, E2, 0.0, E2, G2, 0.0, F2, E2,
            E2, E2, 0.0, Bb2, A2, 0.0, G2, F2,
            E2, E2, 0.0, E2, C3, 0.0, B2, A2,
            G2, 0.0, F2, E2, B2, 0.0, F2, E2
        )
        // Baroque Gothic Harpsichord / Opera Organ arpeggios dancing over the metal guitars!
        val E4 = 329.63; val Fs4 = 369.99; val G4 = 392.00; val A4 = 440.00; val B4 = 493.88; val C5 = 523.25; val Ds5 = 622.25; val E5 = 659.25; val G5 = 783.99
        val harpsichord = doubleArrayOf(
            E4, G4, B4, E5, B4, G4, E4, B4,
            C5, E5, G5, E5, C5, G4, E4, C5,
            A4, C5, E5, C5, A4, E4, C5, A4,
            B4, Ds5, Fs4 * 2.0, Ds5, B4, Fs4 * 2.0, Ds5, B4
        )
        // Screaming DMC3 Electric Guitar Lead (sustained demonic bends & harmonic minor runs)
        val guitarLead = doubleArrayOf(
            E5, 0.0, 0.0, G5, 0.0, Fs4 * 2.0, E5, 0.0,
            C5, 0.0, B4, 0.0, A4, 0.0, G4, 0.0,
            A4, 0.0, C5, 0.0, E5, 0.0, Ds5, 0.0,
            B4, 0.0, Ds5, E5, Fs4 * 2.0, 0.0, E5, 0.0
        )
        val organChords: Array<DoubleArray> = arrayOf(
            doubleArrayOf(164.81, 196.00, 246.94), // Em
            doubleArrayOf(130.81, 164.81, 196.00), // C
            doubleArrayOf(110.00, 130.81, 164.81), // Am
            doubleArrayOf(123.47, 155.56, 185.00)  // B (Harmonic Minor V!)
        )

        musicTimerId = window.setInterval({
            if (!musicEnabled || volume <= 0.01) return@setInterval
            val step = musicStep
            val idx = step % 32
            val bar = (idx / 8) % 4
            musicStep += 1

            // 1. Gothic Cathedral Pipe Organ Chords every 8 steps (Opera Hall atmosphere!)
            if (step % 8 == 0) {
                val chord = organChords[bar]
                val padDur = durSec * 7.8
                for (hz in chord) {
                    playRichTone(hz, padDur, "sawtooth", 0.024 * volume, filterHz = 1400.0, detuneCents = -6.0, sendReverb = true, attackSec = 0.04)
                    playRichTone(hz * 2.0, padDur, "triangle", 0.016 * volume, filterHz = 2200.0, detuneCents = 6.0, sendReverb = true, attackSec = 0.05)
                }
            }

            // 2. Heavy Industrial Drop-E Distorted Power-Chord Guitar Chug (Root + Perfect 5th!)
            val rHz = metalRiff[idx]
            if (rHz > 0.0) {
                playRichTone(rHz, durSec * 0.78, "sawtooth", 0.095 * volume, filterHz = 1650.0, sendReverb = false, attackSec = 0.003)
                playRichTone(rHz * 1.498, durSec * 0.72, "square", 0.048 * volume, filterHz = 1900.0, detuneCents = 5.0, sendReverb = false, attackSec = 0.003)
                playTone(rHz * 0.5, durSec * 0.85, "sine", 0.070 * volume)
            }

            // 3. Baroque Gothic Harpsichord Arpeggio (bright metallic pluck contrasting the heavy metal!)
            val hHz = harpsichord[idx]
            if (idx % 2 == 0 || phase >= 2) {
                playRichTone(hHz, durSec * 0.62, "sawtooth", 0.032 * volume, filterHz = 4600.0, sendReverb = true, attackSec = 0.002)
                playRichTone(hHz * 2.0, durSec * 0.30, "triangle", 0.014 * volume, filterHz = 5200.0, sendReverb = true, attackSec = 0.002)
            }

            // 4. Screaming Electric Guitar Lead (joins strongly in Phase 2 & 3!)
            val lHz = guitarLead[idx]
            if (lHz > 0.0 && (phase >= 2 || (step / 32) % 2 == 1)) {
                playRichTone(lHz, durSec * 1.85, "sawtooth", 0.058 * volume, filterHz = 3600.0, detuneCents = 7.0, sendReverb = true, attackSec = 0.010)
                playRichTone(lHz, durSec * 1.85, "square", 0.030 * volume, filterHz = 2800.0, detuneCents = -7.0, sendReverb = true, attackSec = 0.010)
                if (phase == 3) {
                    // Harmonic fifth screaming shred in Phase 3!
                    playRichTone(lHz * 1.498, durSec * 1.5, "sawtooth", 0.026 * volume, filterHz = 3800.0, sendReverb = true, attackSec = 0.012)
                }
            }

            // 5. Driving Metal Double-Kick & Industrial Snare!
            val beat = idx % 8
            if (beat == 0 || beat == 3 || (phase >= 2 && (beat == 1 || beat == 6))) {
                playSweep(165.0, 44.0, 0.095, "sine", 0.140 * volume)
            }
            if (beat == 2 || beat == 6) {
                playNoiseBurst(0.080, 2100.0, "highpass", 0.070 * volume, sendReverb = true)
            }
            if (idx % 2 == 1) {
                // Crisp metal ride/hi-hat
                playNoiseBurst(0.022, 6500.0, "highpass", 0.022 * volume, sendReverb = false)
            }
        }, stepMs)
    }

    private fun startSamuraiDuelSymphony(phase: Int) {
        val stepMs = when (phase) {
            1 -> 132
            2 -> 118
            else -> 106
        }
        val durSec = (stepMs / 1000.0) * 0.96
        // Hirajoshi Japanese Pentatonic Scale in D (D, Eb, G, A, Bb)
        val D3 = 146.83; val Eb3 = 155.56; val G3 = 196.00; val A3 = 220.00; val Bb3 = 233.08
        val D4 = 293.66; val Eb4 = 311.13; val G4 = 392.00; val A4 = 440.00; val Bb4 = 466.16
        val D5 = 587.33; val Eb5 = 622.25; val G5 = 783.99; val A5 = 880.00

        // 32-step Shamisen ostinato (crisp driving Japanese duel pluck)
        val shamisen = doubleArrayOf(
            D4, 0.0, D4, Eb4, G4, 0.0, A4, G4,
            Bb4, 0.0, A4, G4, Eb4, 0.0, D4, A3,
            D4, 0.0, G4, A4, Bb4, 0.0, D5, Bb4,
            A4, G4, Eb4, D4, A3, 0.0, D4, 0.0
        )
        // Haunting Shakuhachi bamboo flute melody (soaring Hirajoshi phrases)
        val flute = doubleArrayOf(
            D5, 0.0, 0.0, 0.0, Eb5, 0.0, D5, 0.0,
            A4, 0.0, 0.0, 0.0, G4, 0.0, A4, Bb4,
            D5, 0.0, 0.0, 0.0, G5, 0.0, Eb5, D5,
            A4, 0.0, Bb4, 0.0, A4, 0.0, 0.0, 0.0
        )
        val droneRoots = doubleArrayOf(D3, D3, Bb3 * 0.5, A3 * 0.5)

        musicTimerId = window.setInterval({
            if (!musicEnabled || volume <= 0.01) return@setInterval
            val step = musicStep
            val idx = step % 32
            musicStep += 1

            // 1. Deep Atmospheric Koto/Shakuhachi Drone every 8 steps
            if (step % 8 == 0) {
                val root = droneRoots[(step / 8) % droneRoots.size]
                val padDur = durSec * 7.8
                playRichTone(root, padDur, "triangle", 0.048 * volume, filterHz = 720.0, sendReverb = true, attackSec = 0.06)
                playRichTone(root * 1.5, padDur, "sine", 0.032 * volume, filterHz = 1100.0, sendReverb = true, attackSec = 0.08)
            }

            // 2. Crisp Shamisen Pluck (fast percussive attack)
            val sHz = shamisen[idx]
            if (sHz > 0.0) {
                val shift = if (phase == 3) 1.05946 else 1.0
                playRichTone(sHz * shift, durSec * 0.72, "sawtooth", 0.048 * volume, filterHz = 2900.0, sendReverb = true, attackSec = 0.003)
                playRichTone(sHz * shift * 2.0, durSec * 0.30, "triangle", 0.018 * volume, filterHz = 4200.0, sendReverb = false, attackSec = 0.002)
            }

            // 3. Haunting Shakuhachi Bamboo Flute Lead
            val fHz = flute[idx]
            if (fHz > 0.0) {
                val shift = if (phase == 3) 1.05946 else 1.0
                playRichTone(fHz * shift, durSec * 2.8, "triangle", 0.064 * volume, filterHz = 2100.0, detuneCents = 4.0, sendReverb = true, attackSec = 0.035)
                playRichTone(fHz * shift, durSec * 2.6, "sine", 0.044 * volume, filterHz = 1800.0, detuneCents = -4.0, sendReverb = true, attackSec = 0.04)
                playNoiseBurst(0.06, 2600.0, "bandpass", 0.014 * volume, sendReverb = true)
            }

            // 4. Booming Taiko War Drums + Hyoshigi Wood Clacks!
            val beat = idx % 8
            if (beat == 0 || beat == 3 || (phase >= 2 && beat == 6)) {
                playSweep(150.0, 46.0, 0.16, "sine", 0.145 * volume)
                playNoiseBurst(0.04, 480.0, "lowpass", 0.045 * volume, sendReverb = true)
            }
            if (beat == 2 || beat == 5 || (phase == 3 && beat == 7)) {
                // Sharp wooden Hyoshigi / Taiko rim clack
                playNoiseBurst(0.028, 2400.0, "bandpass", 0.055 * volume, sendReverb = true)
            }
        }, stepMs)
    }

    private fun startEventHorizonSymphony(phase: Int) {
        val stepMs = when (phase) {
            1 -> 126
            2 -> 116
            else -> 105
        }
        val durSec = (stepMs / 1000.0) * 0.95
        // Interstellar / Cosmic Space-Opera Synthwave in C Minor (Cm -> Ab -> Fm -> G)
        val chords: Array<DoubleArray> = arrayOf(
            doubleArrayOf(261.63, 311.13, 392.00), // Cm
            doubleArrayOf(207.65, 261.63, 311.13), // Ab
            doubleArrayOf(174.61, 207.65, 261.63), // Fm
            doubleArrayOf(196.00, 246.94, 293.66)  // G
        )
        val bassRoots = doubleArrayOf(65.41, 51.91, 43.65, 49.00) // C2, Ab1, F1, G1
        val leadMelody = doubleArrayOf(
            523.25, 0.0, 622.25, 0.0, 783.99, 0.0, 622.25, 587.33,
            523.25, 0.0, 415.30, 0.0, 622.25, 0.0, 523.25, 0.0,
            698.46, 0.0, 622.25, 0.0, 523.25, 0.0, 415.30, 392.00,
            493.88, 0.0, 587.33, 0.0, 783.99, 0.0, 698.46, 0.0
        )

        musicTimerId = window.setInterval({
            if (!musicEnabled || volume <= 0.01) return@setInterval
            val step = musicStep
            val idx = step % 32
            val bar = (idx / 8) % 4
            musicStep += 1

            // 1. Lush Interstellar Brass/String Cosmic Pad every 8 steps
            if (step % 8 == 0) {
                val chord = chords[bar]
                val padDur = durSec * 7.9
                for (hz in chord) {
                    playRichTone(hz, padDur, "sawtooth", 0.026 * volume, filterHz = if (phase == 3) 2200.0 else 1500.0, detuneCents = -7.0, sendReverb = true, attackSec = 0.07)
                    playRichTone(hz, padDur, "sawtooth", 0.024 * volume, filterHz = if (phase == 3) 2200.0 else 1500.0, detuneCents = 7.0, sendReverb = true, attackSec = 0.07)
                }
            }

            // 2. Driving 16th-Note Analog Synthwave Bass Arpeggio
            val bRoot = bassRoots[bar]
            val bHz = if (idx % 2 == 0) bRoot else bRoot * 2.0
            playRichTone(bHz, durSec * 0.85, "sawtooth", 0.088 * volume, filterHz = if (phase >= 2) 1150.0 else 820.0, sendReverb = false, attackSec = 0.004)
            if (idx % 4 == 0) {
                playTone(bRoot, durSec * 1.4, "sine", 0.085 * volume)
            }

            // 3. Shimmering Cosmic Bell Arpeggio
            val arpNote = chords[bar][idx % 3] * 2.0
            if (idx % 2 == 1 || phase >= 2) {
                playRichTone(arpNote, durSec * 0.65, "triangle", 0.026 * volume, filterHz = 4400.0, sendReverb = true, attackSec = 0.005)
            }

            // 4. Soaring Sci-Fi Synth Lead
            val lHz = leadMelody[idx]
            if (lHz > 0.0) {
                val mult = if (phase == 3) 1.1892 else 1.0 // modulates up minor 3rd in Phase 3!
                playRichTone(lHz * mult, durSec * 1.75, "sawtooth", 0.056 * volume, filterHz = 3200.0, detuneCents = 5.0, sendReverb = true, attackSec = 0.012)
                playRichTone(lHz * mult, durSec * 1.75, "triangle", 0.040 * volume, filterHz = 2800.0, detuneCents = -5.0, sendReverb = true, attackSec = 0.012)
            }

            // 5. Punchy Synthwave Kick & Gated Reverb Snare
            val beat = idx % 8
            if (beat == 0 || beat == 4) {
                playSweep(155.0, 42.0, 0.11, "sine", 0.135 * volume)
            }
            if (beat == 2 || beat == 6) {
                playNoiseBurst(0.085, 2200.0, "highpass", 0.060 * volume, sendReverb = true)
            }
        }, stepMs)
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
