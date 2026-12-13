package com.endermark.bossbattle.audio

import kotlin.math.pow

enum class WaveKind {
    SQUARE,
    SAW,
    TRIANGLE,
    SINE
}

class BossTrack(
    val stepMs: Int,
    val leadWave: WaveKind,
    val bassWave: WaveKind,
    val leadHz: DoubleArray,
    val bassHz: DoubleArray,
    val arpHz: DoubleArray,
    val drumMask: IntArray // 0=none, 1=kick, 2=snare/hat, 3=accent
)

/**
 * Generates a unique, evolving 64-step (4-section: A -> B -> Climax C -> Bridge)
 * soundtrack for every boss level (1..28), shared across Android and Web!
 */
object BossSoundtracks {

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    // Distinct musical scales (semitone offsets from root)
    private val SCALES = arrayOf(
        intArrayOf(0, 2, 3, 5, 7, 8, 10, 12), // 0: Natural Minor (heroic/dark)
        intArrayOf(0, 1, 3, 5, 7, 8, 10, 12), // 1: Phrygian (gothic / ancient temple)
        intArrayOf(0, 2, 3, 5, 7, 9, 10, 12), // 2: Dorian (space / synthwave)
        intArrayOf(0, 3, 5, 7, 10, 12, 15, 17), // 3: Minor Pentatonic (eastern / Hanoi)
        intArrayOf(0, 1, 4, 5, 7, 8, 10, 12), // 4: Phrygian Dominant (colossus / desert)
        intArrayOf(0, 2, 3, 6, 7, 8, 11, 12), // 5: Harmonic/Hungarian Minor (dramatic / Selene)
        intArrayOf(0, 2, 4, 6, 7, 9, 11, 12), // 6: Lydian (ethereal / Paris / crystal)
        intArrayOf(0, 2, 3, 5, 6, 8, 9, 11)   // 7: Diminished tension (boss rush / chaos)
    )

    // 4-bar chord root degree progressions (each bar = 16 steps -> 64 steps total!)
    private val PROGRESSIONS = arrayOf(
        intArrayOf(0, 5, 3, 4), // i - VI - iv - v
        intArrayOf(0, 6, 5, 4), // i - VII - VI - v (Andalusian)
        intArrayOf(0, 3, 5, 6), // i - iv - VI - VII
        intArrayOf(0, 2, 5, 4), // i - III - VI - v
        intArrayOf(0, 4, 3, 6), // i - v - iv - VII
        intArrayOf(0, 1, 5, 4), // i - bII - VI - v (Phrygian)
        intArrayOf(0, 3, 6, 2)  // i - iv - VII - III
    )

    // Diverse 16-step melodic contour recipes (degree offsets; -1 = rest)
    private val MOTIFS_A = arrayOf(
        intArrayOf(0, -1, 2, 4, 5, -1, 4, 2, 3, -1, 2, 0, 4, 2, 1, -1),
        intArrayOf(0, 4, 7, -1, 6, 4, 2, -1, 3, 5, 4, 2, 0, -1, 2, 4),
        intArrayOf(4, -1, 3, 2, 0, -1, 2, 3, 4, 5, 7, -1, 5, 4, 2, -1),
        intArrayOf(0, 2, 3, 5, 4, -1, 2, 0, 5, 4, 3, 2, 4, -1, 0, -1),
        intArrayOf(7, -1, 5, 4, 2, 4, 5, -1, 3, 2, 0, 2, 4, -1, 5, 4),
        intArrayOf(0, -1, 4, -1, 5, 4, 3, 2, 0, 2, 4, 5, 7, -1, 4, -1),
        intArrayOf(2, 4, 5, 7, -1, 5, 4, 2, 3, -1, 4, 5, 2, 0, -1, 2)
    )

    private val MOTIFS_B = arrayOf(
        intArrayOf(4, 5, 7, -1, 5, 4, 3, 2, 4, -1, 5, 7, 8, 7, 5, 4),
        intArrayOf(7, 5, 4, 2, 3, -1, 4, 5, 7, -1, 5, 3, 2, 0, 2, -1),
        intArrayOf(0, 2, 4, 7, 5, 4, 2, -1, 3, 5, 7, 5, 4, 2, 1, 0),
        intArrayOf(5, -1, 7, 5, 4, 2, 0, 2, 4, 5, 4, 2, 3, -1, 2, 0),
        intArrayOf(2, -1, 4, 5, 7, 8, 7, 5, 4, -1, 2, 3, 5, 4, 2, -1)
    )

    private val MOTIFS_C = arrayOf(
        intArrayOf(7, 7, 5, 7, 8, -1, 7, 5, 4, 5, 7, 5, 4, 2, 4, -1),
        intArrayOf(8, -1, 7, 5, 7, 5, 4, 2, 5, 7, 8, 7, 5, 4, 2, 4),
        intArrayOf(4, 7, 8, 7, 5, -1, 4, 7, 5, 4, 3, 2, 4, 5, 7, -1),
        intArrayOf(7, 5, 4, 5, 7, 8, 7, -1, 5, 4, 2, 4, 5, 7, 5, 4)
    )

    private val MOTIFS_BRIDGE = arrayOf(
        intArrayOf(0, -1, -1, 4, 3, -1, -1, 2, 1, -1, 2, 3, 4, -1, 5, -1),
        intArrayOf(4, -1, 2, -1, 0, -1, 2, 4, 5, -1, 4, -1, 2, 3, 4, 5),
        intArrayOf(2, -1, 0, -1, 4, -1, 3, 2, 0, 2, 4, -1, 5, 4, 2, -1)
    )

    private val DRUM_PATTERNS = arrayOf(
        intArrayOf(1, 0, 2, 0, 3, 0, 2, 0, 1, 0, 2, 1, 3, 0, 2, 2),
        intArrayOf(1, 0, 0, 2, 1, 0, 2, 0, 1, 1, 0, 2, 3, 0, 2, 0),
        intArrayOf(1, 2, 0, 2, 3, 2, 0, 2, 1, 2, 1, 2, 3, 2, 2, 2),
        intArrayOf(1, 0, 2, 0, 0, 0, 2, 0, 1, 0, 2, 0, 3, 0, 0, 2),
        intArrayOf(1, 0, 1, 2, 3, 0, 2, 1, 1, 0, 2, 0, 3, 2, 1, 2)
    )

    fun forLevel(levelId: Int, phase: Int = 1): BossTrack {
        val id = levelId.coerceAtLeast(1)
        val effectivePhase = phase.coerceIn(1, 4)
        // Unique motif/progression seed per phase for Sigrid (31) and Nevan (32), unchanged for all other levels!
        val motifSeed = when (id) {
            31 -> 310 + effectivePhase
            32 -> 320 + effectivePhase
            39 -> 390 + effectivePhase
            40 -> 400 + effectivePhase
            41 -> 410 + effectivePhase
            else -> id
        }

        // Curated thematic parameters for signature bosses + unique deterministic variety for all levels!
        val rootMidi: Int
        val scaleIdx: Int
        val stepMs: Int
        val leadWave: WaveKind
        val bassWave: WaveKind

        when (id) {
            23 -> { // Hollow Knight (gothic cathedral organ)
                rootMidi = 62; scaleIdx = 1; stepMs = 175; leadWave = WaveKind.TRIANGLE; bassWave = WaveKind.SINE
            }
            24 -> { // Supernova Leviathan (cosmic synthwave)
                rootMidi = 60; scaleIdx = 2; stepMs = 155; leadWave = WaveKind.SAW; bassWave = WaveKind.TRIANGLE
            }
            25 -> { // Ashen Warden (heavy gothic anvil)
                rootMidi = 57; scaleIdx = 1; stepMs = 185; leadWave = WaveKind.SAW; bassWave = WaveKind.SINE
            }
            26 -> { // Eclipse Herald (mystic orbital synth)
                rootMidi = 63; scaleIdx = 5; stepMs = 165; leadWave = WaveKind.TRIANGLE; bassWave = WaveKind.SAW
            }
            27 -> { // Selene (ethereal crystal waltz / lunar music-box)
                rootMidi = 66; scaleIdx = 5; stepMs = 150; leadWave = WaveKind.SINE; bassWave = WaveKind.TRIANGLE
            }
            28 -> { // Giant Statue (ancient temple colossus)
                rootMidi = 58; scaleIdx = 4; stepMs = 180; leadWave = WaveKind.SQUARE; bassWave = WaveKind.SAW
            }
            29 -> { // Bonus Selene Phase 4 (high-tempo lunar dagger duel!)
                rootMidi = 66; scaleIdx = 5; stepMs = 132; leadWave = WaveKind.SAW; bassWave = WaveKind.TRIANGLE
            }
            30 -> { // Efesto (heavy volcanic anvil & molten brass Phrygian-Dominant anthem)
                rootMidi = 59; scaleIdx = 4; stepMs = 152; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
            }
            31 -> { // Sigrid — changes soundtrack every phase!
                when (effectivePhase) {
                    1 -> { // Phase 1: Cozy upbeat Flemish Kitchen groove (Lydian)
                        rootMidi = 65; scaleIdx = 6; stepMs = 158; leadWave = WaveKind.TRIANGLE; bassWave = WaveKind.SINE
                    }
                    2 -> { // Phase 2: Main Stage Festival electro-rave beat (Natural Minor)
                        rootMidi = 62; scaleIdx = 0; stepMs = 128; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
                    }
                    3 -> { // Phase 3: Exhilarating Alpine Ski slalom synthwave (Dorian)
                        rootMidi = 67; scaleIdx = 2; stepMs = 136; leadWave = WaveKind.SQUARE; bassWave = WaveKind.TRIANGLE
                    }
                    else -> { // Phase 4: Hyper-tempo Afterparty Sprint finale (Harmonic Minor)
                        rootMidi = 64; scaleIdx = 5; stepMs = 118; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            32 -> { // Nevan (DMC3 gothic electric-guitar rock — escalates in intensity per phase!)
                when (effectivePhase) {
                    1 -> {
                        rootMidi = 61; scaleIdx = 5; stepMs = 144; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
                    }
                    2 -> {
                        rootMidi = 61; scaleIdx = 1; stepMs = 132; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
                    }
                    else -> {
                        rootMidi = 63; scaleIdx = 7; stepMs = 120; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            33 -> { // Re Pyro-Bomb (classic upbeat Bomberman chiptune arcade!)
                rootMidi = 64; scaleIdx = 0; stepMs = 134; leadWave = WaveKind.SQUARE; bassWave = WaveKind.TRIANGLE
            }
            34 -> { // Cryo-Mech (crystalline ice-maze synth arpeggio!)
                rootMidi = 67; scaleIdx = 2; stepMs = 138; leadWave = WaveKind.TRIANGLE; bassWave = WaveKind.SAW
            }
            35 -> { // Ombra del Labirinto (fast spooky neon crypt arcade!)
                rootMidi = 62; scaleIdx = 5; stepMs = 122; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
            }
            39 -> { // Sigrid at Muse Concert — 4-phase synth-rock setlist!
                when (effectivePhase) {
                    1 -> { // Phase 1: Hysteria (driving minor bass synth groove)
                        rootMidi = 57; scaleIdx = 0; stepMs = 124; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                    2 -> { // Phase 2: Plug In Baby (baroque harmonic minor fuzz riff)
                        rootMidi = 59; scaleIdx = 5; stepMs = 118; leadWave = WaveKind.SQUARE; bassWave = WaveKind.SAW
                    }
                    3 -> { // Phase 3: Knights of Cydonia (epic space-western gallop)
                        rootMidi = 64; scaleIdx = 4; stepMs = 110; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
                    }
                    else -> { // Phase 4: Encore Sprint — "OK, I GO TO BED!"
                        rootMidi = 62; scaleIdx = 1; stepMs = 104; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            40 -> { // Seraphina — Aurora Cathedral Symphony (3 escalating movements!)
                when (effectivePhase) {
                    1 -> { // Movement I: Dawn of the Aurora (celestial Lydian-minor cathedral)
                        rootMidi = 62; scaleIdx = 2; stepMs = 138; leadWave = WaveKind.TRIANGLE; bassWave = WaveKind.SINE
                    }
                    2 -> { // Movement II: Prismatic Storm (electric crystal arpeggios)
                        rootMidi = 64; scaleIdx = 5; stepMs = 120; leadWave = WaveKind.SAW; bassWave = WaveKind.TRIANGLE
                    }
                    else -> { // Movement III: Celestial Apotheosis (epic final tempo!)
                        rootMidi = 66; scaleIdx = 1; stepMs = 108; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            41 -> { // Nightmare King — Gothic 6/8 Cathedral Organ & Harpsichord Waltz!
                when (effectivePhase) {
                    1 -> {
                        rootMidi = 62; scaleIdx = 5; stepMs = 126; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                    2 -> {
                        rootMidi = 62; scaleIdx = 5; stepMs = 116; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
                    }
                    else -> {
                        rootMidi = 64; scaleIdx = 5; stepMs = 108; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            42 -> { // Kurohane — Moonlit Samurai Duel (Hirajoshi pentatonic Taiko & Shamisen!)
                when (effectivePhase) {
                    1 -> {
                        rootMidi = 62; scaleIdx = 3; stepMs = 132; leadWave = WaveKind.TRIANGLE; bassWave = WaveKind.SINE
                    }
                    2 -> {
                        rootMidi = 62; scaleIdx = 3; stepMs = 120; leadWave = WaveKind.SAW; bassWave = WaveKind.TRIANGLE
                    }
                    else -> {
                        rootMidi = 64; scaleIdx = 4; stepMs = 110; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            43 -> { // Astrion — Event Horizon Space Opera (C Minor Synthwave!)
                when (effectivePhase) {
                    1 -> {
                        rootMidi = 60; scaleIdx = 0; stepMs = 128; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                    2 -> {
                        rootMidi = 60; scaleIdx = 5; stepMs = 118; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
                    }
                    else -> {
                        rootMidi = 63; scaleIdx = 5; stepMs = 108; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            44 -> { // Nevan DMC3 — Gothic Opera Harpsichord meets Industrial Metal!
                when (effectivePhase) {
                    1 -> {
                        rootMidi = 64; scaleIdx = 5; stepMs = 118; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                    2 -> {
                        rootMidi = 64; scaleIdx = 5; stepMs = 110; leadWave = WaveKind.SAW; bassWave = WaveKind.SQUARE
                    }
                    else -> {
                        rootMidi = 64; scaleIdx = 4; stepMs = 102; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            45 -> { // Dr. N. Tropy (Crash 3: Warped) — Clockwork Marimba & Brass Groove!
                when (effectivePhase) {
                    1 -> {
                        rootMidi = 60; scaleIdx = 5; stepMs = 130; leadWave = WaveKind.TRIANGLE; bassWave = WaveKind.SAW
                    }
                    2 -> {
                        rootMidi = 60; scaleIdx = 5; stepMs = 118; leadWave = WaveKind.SQUARE; bassWave = WaveKind.SAW
                    }
                    else -> {
                        rootMidi = 62; scaleIdx = 4; stepMs = 106; leadWave = WaveKind.SAW; bassWave = WaveKind.SAW
                    }
                }
            }
            3, 14 -> { // Hanoi / Spa (pentatonic Eastern)
                rootMidi = 64 - (id % 3); scaleIdx = 3; stepMs = 165; leadWave = WaveKind.TRIANGLE; bassWave = WaveKind.SINE
            }
            7 -> { // Paris Louise (playful Lydian waltz)
                rootMidi = 65; scaleIdx = 6; stepMs = 160; leadWave = WaveKind.SINE; bassWave = WaveKind.TRIANGLE
            }
            else -> {
                val roots = intArrayOf(57, 59, 60, 62, 64, 65, 67, 58, 61, 63)
                rootMidi = roots[(id * 3) % roots.size]
                scaleIdx = (id * 5 + 1) % SCALES.size
                stepMs = 148 + ((id * 11) % 42)
                leadWave = WaveKind.entries[(id * 3) % WaveKind.entries.size]
                bassWave = if (id % 2 == 0) WaveKind.TRIANGLE else WaveKind.SINE
            }
        }

        val scale = SCALES[scaleIdx]
        val prog = PROGRESSIONS[(motifSeed * 3 + 2) % PROGRESSIONS.size]
        val motifA = MOTIFS_A[(motifSeed * 2) % MOTIFS_A.size]
        val motifB = MOTIFS_B[(motifSeed * 3 + 1) % MOTIFS_B.size]
        val motifC = MOTIFS_C[(motifSeed * 5) % MOTIFS_C.size]
        val motifBridge = MOTIFS_BRIDGE[(motifSeed * 7) % MOTIFS_BRIDGE.size]
        val drums = DRUM_PATTERNS[(motifSeed * 2 + 1) % DRUM_PATTERNS.size]

        val leadHz = DoubleArray(64)
        val bassHz = DoubleArray(64)
        val arpHz = DoubleArray(64)

        fun scaleNote(degree: Int, octaveOffset: Int = 0): Double {
            val len = scale.size
            val norm = ((degree % len) + len) % len
            val oct = (degree / len) + octaveOffset
            return midiToHz(rootMidi + scale[norm] + oct * 12)
        }

        val motifs = arrayOf(motifA, motifB, motifC, motifBridge)
        for (bar in 0 until 4) {
            val chordDeg = prog[bar]
            val motif = motifs[bar]
            for (step in 0 until 16) {
                val idx = bar * 16 + step
                val deg = motif[step]
                leadHz[idx] = if (deg >= 0) {
                    val octaveLift = if (bar == 2) 1 else 0 // Climax bar lifts an octave!
                    scaleNote(chordDeg + deg, octaveLift)
                } else {
                    0.0
                }

                // Driving bassline that changes rhythm per section
                bassHz[idx] = when {
                    bar == 3 && step % 4 != 0 -> 0.0 // Sparse atmospheric bridge
                    step % 4 == 0 -> scaleNote(chordDeg, -2)
                    step % 4 == 2 -> scaleNote(chordDeg + (if (bar == 2) 4 else 2), -2)
                    else -> 0.0
                }

                // Shimmering counter-arpeggio (active in B and C sections for richness!)
                arpHz[idx] = if (bar == 1 || bar == 2) {
                    val arpOffset = when (step % 4) {
                        0 -> 0
                        1 -> 2
                        2 -> 4
                        else -> 7
                    }
                    scaleNote(chordDeg + arpOffset, 0)
                } else {
                    0.0
                }
            }
        }

        return BossTrack(
            stepMs = stepMs,
            leadWave = leadWave,
            bassWave = bassWave,
            leadHz = leadHz,
            bassHz = bassHz,
            arpHz = arpHz,
            drumMask = drums
        )
    }
}
