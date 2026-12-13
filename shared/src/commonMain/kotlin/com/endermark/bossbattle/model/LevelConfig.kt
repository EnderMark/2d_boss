package com.endermark.bossbattle.model

enum class BattleMode {
    SHOOTER,
    MELEE_PLATFORMER,
    FREE_FLIGHT_SHOOTER
}

enum class ArenaTheme {
    SPACE,
    IRON_ARENA,
    HANOI,
    ZURICH,
    STUDIO,
    ZURICH_TAX,
    PARIS,
    UBS_ALPS,
    GYM_DEV,
    GOOGLE_ZURICH,
    HANOI_SPA,
    OMEGA_FINALE,
    DEEP_SPACE,
    HOLLOW_SANCTUM,
    CRYSTAL_TERRACE,
    ANCIENT_TEMPLE,
    VOLCANIC_FORGE,
    SIGRID_STAGE,
    OPERA_CHAMBER,
    BOMBER_FACTORY,
    BOMBER_ICE,
    BOMBER_CRYPT,
    QIX_NEON,
    MRDO_GARDEN,
    AMIDAR_CIRCUIT,
    SIGRID_MUSE_CONCERT,
    AURORA_CATHEDRAL,
    NIGHTMARE_SANCTUM,
    CRIMSON_TORII,
    EVENT_HORIZON
}

class BossLevel(
    val id: Int,
    val title: String,
    val bossName: String,
    val subtitle: String,
    val mode: BattleMode,
    val arenaTheme: ArenaTheme,
    val hasShield: Boolean = false,
    val bossMaxHp: Int,
    val bossMaxArmor: Int = 0,
    val enablePickups: Boolean = false,
    val multiPhase: Boolean = false,
    val enablePlatforms: Boolean = false,
    val enableLasers: Boolean = false,
    val enableMinions: Boolean = false,
    val enableWeakPoints: Boolean = false,
    val enableTurretFortress: Boolean = false,
    val enableGiantLollo: Boolean = false,
    val enableFuriousLollo: Boolean = false,
    val enableTechLeadLollo: Boolean = false,
    val enableBoardOfDirectors: Boolean = false,
    val enablePistol: Boolean = false,
    val enableHollowKnight: Boolean = false,
    val enablePlayerSpecial: Boolean = false,
    val enableStaggerBoss: Boolean = false,
    val enableEclipseBoss: Boolean = false,
    val enableGlassCannon: Boolean = false,
    val enableGiantStatue: Boolean = false,
    val startInFinalPhase: Boolean = false,
    val enableForgeMaster: Boolean = false,
    val enableSigrid: Boolean = false,
    val enableNevan: Boolean = false,
    val enableBomberman: Boolean = false,
    val bomberVariant: Int = 0,
    val enableQix: Boolean = false,
    val enableMrDo: Boolean = false,
    val enableAmidar: Boolean = false,
    val enableSigridMuse: Boolean = false,
    val enableAuroraValkyrie: Boolean = false,
    val enableNightmareKing: Boolean = false,
    val enableSamuraiDuel: Boolean = false,
    val enableEventHorizon: Boolean = false,
    val bossBaseSpeed: Float,
    val bossAttackInterval: Float,
    val bossEnragedAttackInterval: Float,
    val bossProjectileSpeed: Float,
    val bossEnragedProjectileSpeed: Float,
    val isUnlocked: Boolean = true
)

object LevelCatalog {
    val LEVEL_1 = BossLevel(
        id = 1,
        title = "LIVELLO 1",
        bossName = "GUARDIANO D'OMBRA",
        subtitle = "Navicella • Schiva i colpi e distruggi il custode",
        mode = BattleMode.SHOOTER,
        arenaTheme = ArenaTheme.SPACE,
        hasShield = false,
        bossMaxHp = 100,
        bossBaseSpeed = 240f,
        bossAttackInterval = 1.1f,
        bossEnragedAttackInterval = 0.9f,
        bossProjectileSpeed = 520f,
        bossEnragedProjectileSpeed = 600f,
        isUnlocked = true
    )

    val LEVEL_2 = BossLevel(
        id = 2,
        title = "LIVELLO 2",
        bossName = "COLOSSO DI FERRO",
        subtitle = "Mischia • Salta, fai doppio salto e colpisci da vicino",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.IRON_ARENA,
        hasShield = false,
        bossMaxHp = 120,
        bossBaseSpeed = 165f,
        bossAttackInterval = 2.0f,
        bossEnragedAttackInterval = 1.45f,
        bossProjectileSpeed = 460f,
        bossEnragedProjectileSpeed = 580f,
        isUnlocked = true
    )

    val LEVEL_3 = BossLevel(
        id = 3,
        title = "LIVELLO 3",
        bossName = "CHAN",
        subtitle = "Hanoi • Spada e scudo contro la guerriera delle lanterne",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.HANOI,
        hasShield = true,
        bossMaxHp = 140,
        bossBaseSpeed = 230f,
        bossAttackInterval = 1.65f,
        bossEnragedAttackInterval = 1.2f,
        bossProjectileSpeed = 540f,
        bossEnragedProjectileSpeed = 660f,
        isUnlocked = true
    )

    val LEVEL_4 = BossLevel(
        id = 4,
        title = "LIVELLO 4",
        bossName = "LOLLO ZURICH",
        subtitle = "Zurigo • Senza scudo contro lamentele a raffica",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.ZURICH,
        hasShield = false,
        bossMaxHp = 150,
        bossBaseSpeed = 210f,
        bossAttackInterval = 1.55f,
        bossEnragedAttackInterval = 1.1f,
        bossProjectileSpeed = 510f,
        bossEnragedProjectileSpeed = 630f,
        isUnlocked = true
    )

    val LEVEL_5 = BossLevel(
        id = 5,
        title = "LIVELLO 5",
        bossName = "IVANONE",
        subtitle = "Droni, flash fotografici e sparizioni improvvise",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.STUDIO,
        hasShield = false,
        bossMaxHp = 160,
        bossBaseSpeed = 250f,
        bossAttackInterval = 1.45f,
        bossEnragedAttackInterval = 1.05f,
        bossProjectileSpeed = 560f,
        bossEnragedProjectileSpeed = 690f,
        isUnlocked = true
    )

    val LEVEL_6 = BossLevel(
        id = 6,
        title = "LIVELLO 6",
        bossName = "LOUISE",
        subtitle = "Parigi • Occhi azzurri: ti seduce e poi ti evita",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.PARIS,
        hasShield = false,
        bossMaxHp = 175,
        bossBaseSpeed = 265f,
        bossAttackInterval = 1.45f,
        bossEnragedAttackInterval = 1.05f,
        bossProjectileSpeed = 520f,
        bossEnragedProjectileSpeed = 640f,
        isUnlocked = true
    )

    val LEVEL_7 = BossLevel(
        id = 7,
        title = "LIVELLO 7",
        bossName = "MARCO DI GOOGLE",
        subtitle = "Porsche bianca • Dating, milioni e flash fotografici",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.GOOGLE_ZURICH,
        hasShield = false,
        bossMaxHp = 220,
        bossBaseSpeed = 290f,
        bossAttackInterval = 1.35f,
        bossEnragedAttackInterval = 0.95f,
        bossProjectileSpeed = 590f,
        bossEnragedProjectileSpeed = 720f,
        isUnlocked = true
    )

    val LEVEL_8 = BossLevel(
        id = 8,
        title = "LIVELLO 8",
        bossName = "CARAMEL",
        subtitle = "Hanoi Spa • 3 Fasi, armatura da spezzare, armi e power-up",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.HANOI_SPA,
        hasShield = false,
        bossMaxHp = 260,
        bossMaxArmor = 80,
        enablePickups = true,
        multiPhase = true,
        bossBaseSpeed = 235f,
        bossAttackInterval = 1.45f,
        bossEnragedAttackInterval = 1.0f,
        bossProjectileSpeed = 540f,
        bossEnragedProjectileSpeed = 680f,
        isUnlocked = true
    )

    val LEVEL_9 = BossLevel(
        id = 9,
        title = "LIVELLO 9 • ARCADE",
        bossName = "LOLLO ZURICH",
        subtitle = "Navicella • Pioggia di lamentele da Zurigo",
        mode = BattleMode.SHOOTER,
        arenaTheme = ArenaTheme.ZURICH,
        hasShield = false,
        bossMaxHp = 130,
        bossBaseSpeed = 260f,
        bossAttackInterval = 1.05f,
        bossEnragedAttackInterval = 0.80f,
        bossProjectileSpeed = 520f,
        bossEnragedProjectileSpeed = 620f,
        isUnlocked = true
    )

    val LEVEL_10 = BossLevel(
        id = 10,
        title = "LIVELLO 10 • ARCADE",
        bossName = "IVANONE",
        subtitle = "Navicella • Droni, flash fotografici e sparizioni",
        mode = BattleMode.SHOOTER,
        arenaTheme = ArenaTheme.STUDIO,
        hasShield = false,
        bossMaxHp = 140,
        bossBaseSpeed = 280f,
        bossAttackInterval = 1.0f,
        bossEnragedAttackInterval = 0.78f,
        bossProjectileSpeed = 540f,
        bossEnragedProjectileSpeed = 650f,
        isUnlocked = true
    )

    val LEVEL_11 = BossLevel(
        id = 11,
        title = "LIVELLO 11 • ARCADE",
        bossName = "LOUISE",
        subtitle = "Navicella • Cuori seducenti e schivate parigine",
        mode = BattleMode.SHOOTER,
        arenaTheme = ArenaTheme.PARIS,
        hasShield = false,
        bossMaxHp = 155,
        bossBaseSpeed = 310f,
        bossAttackInterval = 0.98f,
        bossEnragedAttackInterval = 0.74f,
        bossProjectileSpeed = 530f,
        bossEnragedProjectileSpeed = 640f,
        isUnlocked = true
    )

    val LEVEL_12 = BossLevel(
        id = 12,
        title = "LIVELLO 12 • ARCADE",
        bossName = "MARCO DI GOOGLE",
        subtitle = "Navicella • Porsche bianca, milioni e flash fotografici",
        mode = BattleMode.SHOOTER,
        arenaTheme = ArenaTheme.GOOGLE_ZURICH,
        hasShield = false,
        bossMaxHp = 180,
        bossBaseSpeed = 340f,
        bossAttackInterval = 0.92f,
        bossEnragedAttackInterval = 0.68f,
        bossProjectileSpeed = 580f,
        bossEnragedProjectileSpeed = 700f,
        isUnlocked = true
    )

    val LEVEL_13 = BossLevel(
        id = 13,
        title = "LIVELLO 13 • ARCADE",
        bossName = "CARAMEL",
        subtitle = "Navicella • Hanoi Spa a 3 fasi con armatura e pietre calde",
        mode = BattleMode.SHOOTER,
        arenaTheme = ArenaTheme.HANOI_SPA,
        hasShield = false,
        bossMaxHp = 210,
        bossMaxArmor = 70,
        enablePickups = false,
        multiPhase = true,
        bossBaseSpeed = 280f,
        bossAttackInterval = 0.95f,
        bossEnragedAttackInterval = 0.70f,
        bossProjectileSpeed = 560f,
        bossEnragedProjectileSpeed = 680f,
        isUnlocked = true
    )

    val LEVEL_14 = BossLevel(
        id = 14,
        title = "LIVELLO 14 • FINALE",
        bossName = "OMEGA ARCHITECT",
        subtitle = "3 Scenari & Fasi • Piattaforme mobili, raggi laser, armatura e power-up",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.OMEGA_FINALE,
        hasShield = false,
        bossMaxHp = 360,
        bossMaxArmor = 100,
        enablePickups = true,
        multiPhase = true,
        enablePlatforms = true,
        enableLasers = true,
        bossBaseSpeed = 260f,
        bossAttackInterval = 1.40f,
        bossEnragedAttackInterval = 0.95f,
        bossProjectileSpeed = 570f,
        bossEnragedProjectileSpeed = 700f,
        isUnlocked = true
    )

    val LEVEL_15 = BossLevel(
        id = 15,
        title = "LIVELLO 15 • SPAZIO 360°",
        bossName = "DREADNOUGHT STELLARE",
        subtitle = "Pad 360° • Vola libero, ruota, spara e distruggi gli scagnozzi",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        hasShield = false,
        bossMaxHp = 280,
        enableMinions = true,
        bossBaseSpeed = 160f,
        bossAttackInterval = 1.93f,
        bossEnragedAttackInterval = 1.36f,
        bossProjectileSpeed = 460f,
        bossEnragedProjectileSpeed = 560f,
        isUnlocked = true
    )

    val LEVEL_16 = BossLevel(
        id = 16,
        title = "LIVELLO 16 • PUNTI DEBOLI",
        bossName = "CORAZZATA AEGIS",
        subtitle = "Pad 360° • Invincibile: distruggi i 3 punti deboli (dietro e ai lati)",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        hasShield = false,
        bossMaxHp = 240,
        enableMinions = false,
        enableWeakPoints = true,
        bossBaseSpeed = 155f,
        bossAttackInterval = 1.79f,
        bossEnragedAttackInterval = 1.26f,
        bossProjectileSpeed = 480f,
        bossEnragedProjectileSpeed = 580f,
        isUnlocked = true
    )

    val LEVEL_17 = BossLevel(
        id = 17,
        title = "LIVELLO 17 • FORTEZZA ORBITALE",
        bossName = "BASTIONE ORBITALE",
        subtitle = "Pad 360° • Distruggi tutte le torrette attorno per sbloccare la super-torretta in alto",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        hasShield = false,
        bossMaxHp = 260,
        enableMinions = false,
        enableWeakPoints = false,
        enableTurretFortress = true,
        bossBaseSpeed = 0f,
        bossAttackInterval = 1.15f,
        bossEnragedAttackInterval = 0.80f,
        bossProjectileSpeed = 490f,
        bossEnragedProjectileSpeed = 600f,
        isUnlocked = true
    )

    val LEVEL_18 = BossLevel(
        id = 18,
        title = "LIVELLO 18 • LOLLO GIGANTE",
        bossName = "LOLLO ZURICH GIGANTE",
        subtitle = "Pad 360° • Respingi TV e Divano contro la testa pelata per ingolfarlo!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        hasShield = false,
        bossMaxHp = 260,
        enableMinions = false,
        enableWeakPoints = false,
        enableTurretFortress = false,
        enableGiantLollo = true,
        bossBaseSpeed = 140f,
        bossAttackInterval = 1.65f,
        bossEnragedAttackInterval = 1.20f,
        bossProjectileSpeed = 430f,
        bossEnragedProjectileSpeed = 510f,
        isUnlocked = true
    )

    val LEVEL_19 = BossLevel(
        id = 19,
        title = "LIVELLO 19 • LOLLO INFURIATO",
        bossName = "LOLLO GIGANTE INFURIATO",
        subtitle = "Pad 360° • Ingolfato metà tempo, raggi laser ed esplosioni di rabbia!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        hasShield = false,
        bossMaxHp = 320,
        enableLasers = true,
        enableMinions = false,
        enableWeakPoints = false,
        enableTurretFortress = false,
        enableGiantLollo = true,
        enableFuriousLollo = true,
        bossBaseSpeed = 185f,
        bossAttackInterval = 1.32f,
        bossEnragedAttackInterval = 0.96f,
        bossProjectileSpeed = 480f,
        bossEnragedProjectileSpeed = 580f,
        isUnlocked = true
    )

    val LEVEL_20 = BossLevel(
        id = 20,
        title = "LIVELLO 20 • TECH LEAD",
        bossName = "LOLLO TECH LEAD",
        subtitle = "Pad 360° • Cravatta, 3 fasi, programmatori kamikaze e scorregge in Fase 3!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        hasShield = false,
        bossMaxHp = 330,
        multiPhase = true,
        enableMinions = true,
        enableTechLeadLollo = true,
        bossBaseSpeed = 165f,
        bossAttackInterval = 1.45f,
        bossEnragedAttackInterval = 1.05f,
        bossProjectileSpeed = 460f,
        bossEnragedProjectileSpeed = 550f,
        isUnlocked = true
    )

    val LEVEL_21 = BossLevel(
        id = 21,
        title = "LIVELLO 21 • BOARD OF DIRECTORS",
        bossName = "BOARD OF DIRECTORS",
        subtitle = "Pad 360° • Ivanone e Lollo Zurich insieme! Due barre vita e modalità Super-CEO!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        hasShield = false,
        bossMaxHp = 220,
        enableBoardOfDirectors = true,
        bossBaseSpeed = 165f,
        bossAttackInterval = 1.65f,
        bossEnragedAttackInterval = 1.15f,
        bossProjectileSpeed = 450f,
        bossEnragedProjectileSpeed = 540f,
        isUnlocked = true
    )

    val LEVEL_22 = BossLevel(
        id = 22,
        title = "LIVELLO 22 • BOARD PLATFORM",
        bossName = "BOARD OF DIRECTORS",
        subtitle = "Platform con Pistola • Lollo + Ivanone in 3 fasi su piattaforme mobili!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.ZURICH,
        hasShield = false,
        bossMaxHp = 240,
        multiPhase = true,
        enablePlatforms = true,
        enableBoardOfDirectors = true,
        enablePistol = true,
        bossBaseSpeed = 125f,
        bossAttackInterval = 2.35f,
        bossEnragedAttackInterval = 1.75f,
        bossProjectileSpeed = 370f,
        bossEnragedProjectileSpeed = 450f,
        isUnlocked = true
    )

    val LEVEL_23 = BossLevel(
        id = 23,
        title = "LIVELLO 23 • SANCTUM",
        bossName = "IL CAVALIERE VUOTO",
        subtitle = "Stile Hollow Knight • Solo mischia, dialogo iniziale, 3 fasi e mosse telegrafate!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.HOLLOW_SANCTUM,
        hasShield = false,
        bossMaxHp = 300,
        multiPhase = true,
        enablePlatforms = true,
        enableLasers = true,
        enableHollowKnight = true,
        bossBaseSpeed = 195f,
        bossAttackInterval = 1.65f,
        bossEnragedAttackInterval = 1.15f,
        bossProjectileSpeed = 480f,
        bossEnragedProjectileSpeed = 590f,
        isUnlocked = true
    )

    val LEVEL_24 = BossLevel(
        id = 24,
        title = "LIVELLO 24 • SUPERNOVA",
        bossName = "LEVIATANO SUPERNOVA",
        subtitle = "Navicella 2D 360° • Carica e scatena l'Attacco Speciale Nova-Burst!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        bossMaxHp = 380,
        multiPhase = true,
        enableLasers = true,
        enablePlayerSpecial = true,
        bossBaseSpeed = 165f,
        bossAttackInterval = 1.75f,
        bossEnragedAttackInterval = 1.30f,
        bossProjectileSpeed = 340f,
        bossEnragedProjectileSpeed = 420f,
        isUnlocked = true
    )

    val LEVEL_25 = BossLevel(
        id = 25,
        title = "LIVELLO 25 • FORGIA SPENTA",
        bossName = "IL CUSTODE DI CENERE",
        subtitle = "Hollow Knight Pesante • 620 HP, spazzate, meteore e combo/spalle per stunnarlo!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.HOLLOW_SANCTUM,
        hasShield = false,
        bossMaxHp = 620,
        multiPhase = true,
        enablePlatforms = true,
        enableStaggerBoss = true,
        bossBaseSpeed = 115f,
        bossAttackInterval = 2.15f,
        bossEnragedAttackInterval = 1.65f,
        bossProjectileSpeed = 330f,
        bossEnragedProjectileSpeed = 410f,
        isUnlocked = true
    )

    val LEVEL_26 = BossLevel(
        id = 26,
        title = "LIVELLO 26 • ECLISSI",
        bossName = "L'ARALDO DELL'ECLISSI",
        subtitle = "Navicella 2D 360° • Corazza d'Eclissi rigenerante, 4 pattern potenziati e Nova-Burst!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.DEEP_SPACE,
        bossMaxHp = 840,
        multiPhase = true,
        enableLasers = true,
        enablePlayerSpecial = true,
        enableEclipseBoss = true,
        bossBaseSpeed = 155f,
        bossAttackInterval = 1.75f,
        bossEnragedAttackInterval = 1.32f,
        bossProjectileSpeed = 335f,
        bossEnragedProjectileSpeed = 420f,
        isUnlocked = true
    )

    val LEVEL_27 = BossLevel(
        id = 27,
        title = "LIVELLO 27 • TERRAZZA LUNARE",
        bossName = "SELENE",
        subtitle = "4 Fasi • Parkour a tempo, rifletti i colpi dorati, inseguimento verticale e duello finale coi pugnali!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.CRYSTAL_TERRACE,
        hasShield = false,
        bossMaxHp = 360,
        multiPhase = true,
        enablePlatforms = true,
        enableGlassCannon = true,
        bossBaseSpeed = 190f,
        bossAttackInterval = 1.30f,
        bossEnragedAttackInterval = 0.95f,
        bossProjectileSpeed = 580f,
        bossEnragedProjectileSpeed = 700f,
        isUnlocked = true
    )

    val LEVEL_28 = BossLevel(
        id = 28,
        title = "LIVELLO 28 • TEMPIO ANTICO",
        bossName = "IL COLOSSO DI PIETRA",
        subtitle = "Scrolling 2D • Salta tra piattaforme fisse, mobili e fragili, raccogli la Reliquia Solare per sparare al Colosso!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.ANCIENT_TEMPLE,
        hasShield = false,
        bossMaxHp = 260,
        multiPhase = true,
        enablePlatforms = true,
        enableLasers = true,
        enableGiantStatue = true,
        bossBaseSpeed = 120f,
        bossAttackInterval = 1.90f,
        bossEnragedAttackInterval = 1.45f,
        bossProjectileSpeed = 420f,
        bossEnragedProjectileSpeed = 520f,
        isUnlocked = true
    )

    val LEVEL_29 = BossLevel(
        id = 29,
        title = "LIVELLO BONUS • SELENE (FASE 4)",
        bossName = "SELENE • PUGNALI LUNARI",
        subtitle = "Sfida Bonus • Duello equilibrato coi pugnali lunari contro Selene (110 HP)!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.CRYSTAL_TERRACE,
        hasShield = false,
        bossMaxHp = 110,
        multiPhase = false,
        enablePlatforms = false,
        enableGlassCannon = true,
        startInFinalPhase = true,
        bossBaseSpeed = 200f,
        bossAttackInterval = 0.92f,
        bossEnragedAttackInterval = 0.80f,
        bossProjectileSpeed = 590f,
        bossEnragedProjectileSpeed = 650f,
        isUnlocked = true
    )

    val LEVEL_30 = BossLevel(
        id = 30,
        title = "LIVELLO 30 • FORGIA VULCANICA",
        bossName = "EFESTO",
        subtitle = "4 Fasi • Colate di magma, valvole di raffreddamento, comete di fuoco e duello coi martelli!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.VOLCANIC_FORGE,
        hasShield = false,
        bossMaxHp = 400,
        multiPhase = true,
        enablePlatforms = true,
        enableLasers = true,
        enableForgeMaster = true,
        bossBaseSpeed = 215f,
        bossAttackInterval = 1.35f,
        bossEnragedAttackInterval = 0.95f,
        bossProjectileSpeed = 520f,
        bossEnragedProjectileSpeed = 640f,
        isUnlocked = true
    )

    val LEVEL_31 = BossLevel(
        id = 31,
        title = "LIVELLO 31 • SIGRID",
        bossName = "SIGRID",
        subtitle = "4 Fasi • Cucina fiamminga, Main Stage festival, discesa sugli sci e sprint finale (musica diversa a ogni fase!)",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.SIGRID_STAGE,
        hasShield = false,
        bossMaxHp = 380,
        multiPhase = true,
        enablePlatforms = true,
        enableLasers = true,
        enableSigrid = true,
        bossBaseSpeed = 235f,
        bossAttackInterval = 1.25f,
        bossEnragedAttackInterval = 0.88f,
        bossProjectileSpeed = 540f,
        bossEnragedProjectileSpeed = 660f,
        isUnlocked = true
    )

    val LEVEL_32 = BossLevel(
        id = 32,
        title = "LIVELLO 32 • CAMERA DELL'OPERA",
        bossName = "NEVAN",
        subtitle = "Stile DMC3 • Spezza lo Scudo di Pipistrelli (0 danno finché attivo!), fulmini, pavimento elettrificato e Bacio Vampiresco!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.OPERA_CHAMBER,
        hasShield = false,
        bossMaxHp = 380,
        bossMaxArmor = 48,
        multiPhase = true,
        enablePlatforms = true,
        enableLasers = true,
        enableNevan = true,
        bossBaseSpeed = 220f,
        bossAttackInterval = 1.30f,
        bossEnragedAttackInterval = 0.92f,
        bossProjectileSpeed = 530f,
        bossEnragedProjectileSpeed = 650f,
        isUnlocked = true
    )

    val LEVEL_33 = BossLevel(
        id = 33,
        title = "LIVELLO 33 • FABBRICA DI BOMBE",
        bossName = "RE PYRO-BOMB",
        subtitle = "Bomberman Top-Down • Distruggi le casse per power-up, piazza bombe a catena e intrappola il Re delle Bombe!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.BOMBER_FACTORY,
        hasShield = false,
        bossMaxHp = 220,
        multiPhase = true,
        enableBomberman = true,
        bomberVariant = 1,
        bossBaseSpeed = 165f,
        bossAttackInterval = 2.10f,
        bossEnragedAttackInterval = 1.50f,
        bossProjectileSpeed = 400f,
        bossEnragedProjectileSpeed = 480f,
        isUnlocked = true
    )

    val LEVEL_34 = BossLevel(
        id = 34,
        title = "LIVELLO 34 • LABIRINTO GLACIALE",
        bossName = "CRYO-MECH",
        subtitle = "Bomberman Top-Down • Pattina nei corridoi, spara raggi glaciali lungo righe/colonne e rigenera blocchi di ghiaccio!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.BOMBER_ICE,
        hasShield = false,
        bossMaxHp = 260,
        multiPhase = true,
        enableBomberman = true,
        bomberVariant = 2,
        bossBaseSpeed = 195f,
        bossAttackInterval = 2.00f,
        bossEnragedAttackInterval = 1.45f,
        bossProjectileSpeed = 440f,
        bossEnragedProjectileSpeed = 520f,
        isUnlocked = true
    )

    val LEVEL_35 = BossLevel(
        id = 35,
        title = "LIVELLO 35 • CRIPTA AL NEON",
        bossName = "OMBRA DEL LABIRINTO",
        subtitle = "Bomberman Top-Down • Attraversa le casse, si teletrasporta e scatena esplosioni a scacchiera nella cripta!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.BOMBER_CRYPT,
        hasShield = false,
        bossMaxHp = 300,
        multiPhase = true,
        enableBomberman = true,
        bomberVariant = 3,
        bossBaseSpeed = 205f,
        bossAttackInterval = 1.85f,
        bossEnragedAttackInterval = 1.30f,
        bossProjectileSpeed = 460f,
        bossEnragedProjectileSpeed = 540f,
        isUnlocked = true
    )

    val LEVEL_36 = BossLevel(
        id = 36,
        title = "LIVELLO 36 • GRIGLIA QIX",
        bossName = "QIX • FRATTALE NEON",
        subtitle = "Arcade Qix • Traccia linee per conquistare il 75% dell'arena! Evita il Qix, gli Sparx sul bordo e la miccia!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.QIX_NEON,
        hasShield = false,
        bossMaxHp = 100,
        multiPhase = true,
        enableQix = true,
        bossBaseSpeed = 230f,
        bossAttackInterval = 2.0f,
        bossEnragedAttackInterval = 1.35f,
        bossProjectileSpeed = 400f,
        bossEnragedProjectileSpeed = 480f,
        isUnlocked = true
    )

    val LEVEL_37 = BossLevel(
        id = 37,
        title = "LIVELLO 37 • GIARDINO MR. DO!",
        bossName = "RE DIGGER",
        subtitle = "Arcade Mr. Do! • Scava tunnel, raccogli ciliegie, lancia la Palla Rimbalzante e fai cadere le Mele sul Boss!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.MRDO_GARDEN,
        hasShield = false,
        bossMaxHp = 240,
        multiPhase = true,
        enableMrDo = true,
        bossBaseSpeed = 165f,
        bossAttackInterval = 2.0f,
        bossEnragedAttackInterval = 1.4f,
        bossProjectileSpeed = 420f,
        bossEnragedProjectileSpeed = 500f,
        isUnlocked = true
    )

    val LEVEL_38 = BossLevel(
        id = 38,
        title = "LIVELLO 38 • CIRCUITO AMIDAR",
        bossName = "TRACER REX",
        subtitle = "Arcade Amidar • Colora i lati per chiudere i rettangoli, conquista i 4 angoli per il Power-Up e usa SALTA!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.AMIDAR_CIRCUIT,
        hasShield = false,
        bossMaxHp = 240,
        multiPhase = true,
        enableAmidar = true,
        bossBaseSpeed = 190f,
        bossAttackInterval = 2.0f,
        bossEnragedAttackInterval = 1.4f,
        bossProjectileSpeed = 420f,
        bossEnragedProjectileSpeed = 500f,
        isUnlocked = true
    )

    val LEVEL_39 = BossLevel(
        id = 39,
        title = "LIVELLO 39 • CONCERTO DEI MUSE",
        bossName = "SIGRID • MUSE LIVE",
        subtitle = "4 Fasi Scaletta Muse (musica dinamica!) • Hysteria, Plug In Baby (Amplificatori + Laser), Knights of Cydonia e \"OK, I GO TO BED!\"",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.SIGRID_MUSE_CONCERT,
        hasShield = true,
        bossMaxHp = 340,
        multiPhase = true,
        enablePlatforms = true,
        enableLasers = true,
        enableSigridMuse = true,
        bossBaseSpeed = 240f,
        bossAttackInterval = 1.60f,
        bossEnragedAttackInterval = 1.12f,
        bossProjectileSpeed = 480f,
        bossEnragedProjectileSpeed = 590f,
        isUnlocked = true
    )

    val LEVEL_40 = BossLevel(
        id = 40,
        title = "LIVELLO 40 • CATTEDRALE DELL'AURORA",
        bossName = "SERAPHINA",
        subtitle = "Edizione Deluxe • Aurora Boreale live, Rosone Gotico 3D, Sinfonia Polifonica con riverbero e SFX cinematografici!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.AURORA_CATHEDRAL,
        hasShield = true,
        bossMaxHp = 360,
        multiPhase = true,
        enablePlatforms = true,
        enableLasers = true,
        enableAuroraValkyrie = true,
        bossBaseSpeed = 250f,
        bossAttackInterval = 1.55f,
        bossEnragedAttackInterval = 1.10f,
        bossProjectileSpeed = 490f,
        bossEnragedProjectileSpeed = 610f,
        isUnlocked = true
    )

    val LEVEL_41 = BossLevel(
        id = 41,
        title = "LIVELLO 41 • CUORE DELL'INCUBO",
        bossName = "GRIMM",
        subtitle = "Stile Hollow Knight (NKG) • Hitstop, Screen Shake, 5 mosse coreografate, Organo Gotico 6/8 e Cavaliere illustrato!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.NIGHTMARE_SANCTUM,
        hasShield = true,
        bossMaxHp = 420,
        multiPhase = true,
        enablePlatforms = false,
        enableLasers = true,
        enableNightmareKing = true,
        bossBaseSpeed = 300f,
        bossAttackInterval = 1.15f,
        bossEnragedAttackInterval = 0.85f,
        bossProjectileSpeed = 540f,
        bossEnragedProjectileSpeed = 660f,
        isUnlocked = true
    )

    val LEVEL_42 = BossLevel(
        id = 42,
        title = "LIVELLO 42 • DUELLO LUNARE",
        bossName = "KURO",
        subtitle = "Duello Samurai (NO SCUDO!) • Iaijutsu fulmineo, petali di Sakura, Taiko & Shamisen in 3 fasi e Hitstop cinematografico!",
        mode = BattleMode.MELEE_PLATFORMER,
        arenaTheme = ArenaTheme.CRIMSON_TORII,
        hasShield = false,
        bossMaxHp = 400,
        multiPhase = true,
        enablePlatforms = false,
        enableLasers = true,
        enableSamuraiDuel = true,
        bossBaseSpeed = 320f,
        bossAttackInterval = 1.15f,
        bossEnragedAttackInterval = 0.82f,
        bossProjectileSpeed = 540f,
        bossEnragedProjectileSpeed = 680f,
        isUnlocked = true
    )

    val LEVEL_43 = BossLevel(
        id = 43,
        title = "LIVELLO 43 • ORIZZONTE EVENTI",
        bossName = "NOVA",
        subtitle = "Navicella • Buco Nero Gargantua, Anelli Astrolabio, Lente Gravitazionale, Laser Relativistici e Sinfonia Synthwave Cosmica!",
        mode = BattleMode.FREE_FLIGHT_SHOOTER,
        arenaTheme = ArenaTheme.EVENT_HORIZON,
        hasShield = false,
        bossMaxHp = 480,
        multiPhase = true,
        enableLasers = true,
        enableEventHorizon = true,
        bossBaseSpeed = 240f,
        bossAttackInterval = 1.10f,
        bossEnragedAttackInterval = 0.80f,
        bossProjectileSpeed = 480f,
        bossEnragedProjectileSpeed = 600f,
        isUnlocked = true
    )

    val levels: List<BossLevel> = listOf(
        LEVEL_1,
        LEVEL_2,
        LEVEL_3,
        LEVEL_4,
        LEVEL_5,
        LEVEL_6,
        LEVEL_7,
        LEVEL_8,
        LEVEL_9,
        LEVEL_10,
        LEVEL_11,
        LEVEL_12,
        LEVEL_13,
        LEVEL_14,
        LEVEL_15,
        LEVEL_16,
        LEVEL_17,
        LEVEL_18,
        LEVEL_19,
        LEVEL_20,
        LEVEL_21,
        LEVEL_22,
        LEVEL_23,
        LEVEL_24,
        LEVEL_25,
        LEVEL_26,
        LEVEL_27,
        LEVEL_28,
        LEVEL_29,
        LEVEL_30,
        LEVEL_31,
        LEVEL_32,
        LEVEL_33,
        LEVEL_34,
        LEVEL_35,
        LEVEL_36,
        LEVEL_37,
        LEVEL_38,
        LEVEL_39,
        LEVEL_40,
        LEVEL_41,
        LEVEL_42,
        LEVEL_43
    )

    fun findById(id: Int): BossLevel {
        return levels.firstOrNull { it.id == id } ?: LEVEL_1
    }
}
