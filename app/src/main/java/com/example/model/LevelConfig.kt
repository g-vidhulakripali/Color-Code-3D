package com.example.model

enum class PuzzleType(val label: String) {
    COLORS("Colors"),
    NUMBERS("Numbers")
}

enum class DifficultyTier(val label: String) {
    EASY("Chill"),
    MEDIUM("Normal"),
    HARD("Hard"),
    EXPERT("Expert"),
    BOSS("Boss"),
    HAT_TRICK("Hat-Trick")
}

data class LevelSpec(
    val levelNumber: Int,
    val title: String,
    val puzzleType: PuzzleType,
    val objectCount: Int,
    val decoyCount: Int,
    val objectShape: ObjectShape,
    val maxChecks: Int,
    val enforceOneSwapPerCheck: Boolean,
    val guaranteeZeroInitialMatches: Boolean,
    val difficulty: DifficultyTier,
    val recommendedTheme: GameTheme,
    val isHatTrick: Boolean = false
)

object LevelsRepository {
    const val TOTAL_LEVELS = 1000

    private val titles = listOf(
        "Neon Spark", "Digit Pop", "Alchemist", "Sweet Vault", "Street Spike",
        "Prism Row", "Code 7855", "Turbo Bay", "Soda Surge", "Arcane Trial",
        "Pixel Rack", "Cipher Drift", "Velvet Mix", "Quantum Lock", "Starlight",
        "Hyper Shift", "Candy Twist", "Vortex Core", "Cosmic Dash", "Apex Vault"
    )

    val allLevels: List<LevelSpec> by lazy {
        (1..TOTAL_LEVELS).map { buildLevel(it) }
    }

    fun getLevel(levelNumber: Int): LevelSpec {
        val idx = levelNumber.coerceIn(1, TOTAL_LEVELS) - 1
        return allLevels[idx]
    }

    fun buildHatTrickRoundSpec(baseSpec: LevelSpec, round: Int): LevelSpec {
        return when (round) {
            1 -> baseSpec.copy(
                title = "Hat-Trick Rd 1",
                puzzleType = PuzzleType.COLORS,
                objectCount = 5,
                decoyCount = 0,
                objectShape = ObjectShape.CRYSTAL_VIAL,
                maxChecks = 6,
                enforceOneSwapPerCheck = true
            )
            2 -> baseSpec.copy(
                title = "Hat-Trick Rd 2",
                puzzleType = PuzzleType.NUMBERS,
                objectCount = 5,
                decoyCount = 0,
                objectShape = ObjectShape.ENERGY_CELL,
                maxChecks = 8,
                enforceOneSwapPerCheck = false
            )
            else -> baseSpec.copy(
                title = "Hat-Trick Finale",
                puzzleType = PuzzleType.COLORS,
                objectCount = 7,
                decoyCount = 1,
                objectShape = ObjectShape.ROCKET_FLASK,
                maxChecks = 8,
                enforceOneSwapPerCheck = true
            )
        }
    }

    private fun buildLevel(level: Int): LevelSpec {
        val shapes = ObjectShape.entries
        val themes = GameTheme.entries
        val shape = shapes[(level - 1) % shapes.size]
        val theme = themes[((level - 1) / 3) % themes.size]

        if (level == TOTAL_LEVELS) {
            return LevelSpec(
                levelNumber = TOTAL_LEVELS,
                title = "Grand Hat-Trick",
                puzzleType = PuzzleType.COLORS,
                objectCount = 5,
                decoyCount = 0,
                objectShape = ObjectShape.ROCKET_FLASK,
                maxChecks = 6,
                enforceOneSwapPerCheck = true,
                guaranteeZeroInitialMatches = true,
                difficulty = DifficultyTier.HAT_TRICK,
                recommendedTheme = GameTheme.NEON_ARCADE,
                isHatTrick = true
            )
        }

        // Levels 1..5: 5 levels with 3 objects (Level 3 introduces Number Code!)
        if (level in 1..5) {
            return when (level) {
                1 -> LevelSpec(1, "Warm Up", PuzzleType.COLORS, 3, 0, ObjectShape.SODA_BOTTLE, 8, false, false, DifficultyTier.EASY, GameTheme.NEON_ARCADE)
                2 -> LevelSpec(2, "Boba Pop", PuzzleType.COLORS, 3, 0, ObjectShape.BOBA_CUP, 6, false, false, DifficultyTier.EASY, GameTheme.CANDY_POP)
                3 -> LevelSpec(3, "Digit Trio", PuzzleType.NUMBERS, 3, 0, ObjectShape.POTION_FLASK, 7, false, true, DifficultyTier.MEDIUM, GameTheme.SUNSET_LOUNGE)
                4 -> LevelSpec(4, "Sweet Vault", PuzzleType.COLORS, 3, 0, ObjectShape.CANDY_JAR, 4, true, true, DifficultyTier.MEDIUM, GameTheme.CANDY_POP)
                else -> LevelSpec(5, "Street Spike", PuzzleType.COLORS, 3, 0, ObjectShape.SPRAY_CAN, 3, true, true, DifficultyTier.HARD, GameTheme.CYBER_LAB)
            }
        }

        // Levels 6..15: 10 levels with 4 objects (Levels 7, 10, 13 are 4-digit Number Codes like 7855!)
        if (level in 6..15) {
            val isNumber = level == 7 || level == 10 || level == 13
            val isSpike = level == 10 || level == 13 || level == 15
            val tier = when {
                level == 15 -> DifficultyTier.BOSS
                level == 10 || level == 13 -> DifficultyTier.HARD
                level <= 7 -> DifficultyTier.EASY
                else -> DifficultyTier.MEDIUM
            }
            val checks = when {
                isNumber -> 8
                level == 15 -> 4
                isSpike -> 5
                level <= 7 -> 8
                else -> 7
            }
            return LevelSpec(
                levelNumber = level,
                title = when {
                    level == 7 -> "Code 7855"
                    level == 15 -> "Quartet Boss"
                    else -> titles[(level - 1) % titles.size]
                },
                puzzleType = if (isNumber) PuzzleType.NUMBERS else PuzzleType.COLORS,
                objectCount = 4,
                decoyCount = 0,
                objectShape = shape,
                maxChecks = checks,
                enforceOneSwapPerCheck = !isNumber && level >= 9,
                guaranteeZeroInitialMatches = level >= 8 || isNumber,
                difficulty = tier,
                recommendedTheme = theme
            )
        }

        // Levels 16..25: 10 levels with 5 objects
        if (level in 16..25) {
            val isNumber = level == 18 || level == 21 || level == 24
            val isBoss = level == 25
            val isHard = level == 19 || level == 22 || level == 24
            val tier = when {
                isBoss -> DifficultyTier.BOSS
                isHard -> DifficultyTier.HARD
                level <= 17 -> DifficultyTier.EASY
                else -> DifficultyTier.MEDIUM
            }
            val checks = when {
                isNumber -> 9
                isBoss -> 5
                isHard -> 6
                level <= 17 -> 9
                else -> 8
            }
            return LevelSpec(
                levelNumber = level,
                title = if (isBoss) "Five Star Boss" else titles[(level - 1) % titles.size],
                puzzleType = if (isNumber) PuzzleType.NUMBERS else PuzzleType.COLORS,
                objectCount = 5,
                decoyCount = 0,
                objectShape = shape,
                maxChecks = checks,
                enforceOneSwapPerCheck = !isNumber && level >= 19,
                guaranteeZeroInitialMatches = true,
                difficulty = tier,
                recommendedTheme = theme
            )
        }

        // Levels 26..999: Escalating permutation + Number Cipher levels
        val isNumber = level % 3 == 0
        val objectCount = when {
            level <= 120 -> 5
            level <= 420 -> 6
            else -> 7
        }
        val decoyCount = if (isNumber) {
            0
        } else {
            when {
                level < 35 -> 0
                level < 120 -> if (level % 4 == 0) 1 else 0
                level < 420 -> if (level % 2 == 0) 1 else 0
                level < 700 -> 1
                else -> if (level % 3 == 1) 1 else 0
            }.coerceAtMost(BottleColor.entries.size - objectCount)
        }

        val isBoss = level % 25 == 0
        val isExpertSpike = !isBoss && (level % 10 == 0 || level % 7 == 0)
        val isHardSpike = !isBoss && !isExpertSpike && (level % 4 == 0)

        val tier = when {
            isBoss -> DifficultyTier.BOSS
            isExpertSpike && level >= 150 -> DifficultyTier.EXPERT
            isHardSpike || isExpertSpike -> DifficultyTier.HARD
            level % 5 == 1 -> DifficultyTier.EASY
            else -> DifficultyTier.MEDIUM
        }

        val baseChecks = when (objectCount) {
            5 -> 8
            6 -> 9
            else -> 10
        } + decoyCount + if (isNumber) 2 else 0

        val maxChecks = when (tier) {
            DifficultyTier.EASY -> baseChecks + 2
            DifficultyTier.MEDIUM -> baseChecks
            DifficultyTier.HARD -> (baseChecks - 2).coerceAtLeast(if (isNumber) 7 else 5)
            DifficultyTier.EXPERT -> (baseChecks - 3).coerceAtLeast(if (isNumber) 7 else 5)
            DifficultyTier.BOSS -> (baseChecks - 3).coerceAtLeast(if (isNumber) 7 else 5)
            DifficultyTier.HAT_TRICK -> 6
        }

        val levelTitle = when {
            isBoss -> "Milestone Boss #$level"
            isNumber -> "Number Lock #$level"
            decoyCount > 0 -> "Decoy ${titles[(level - 1) % titles.size]}"
            else -> titles[(level - 1) % titles.size]
        }

        return LevelSpec(
            levelNumber = level,
            title = levelTitle,
            puzzleType = if (isNumber) PuzzleType.NUMBERS else PuzzleType.COLORS,
            objectCount = objectCount,
            decoyCount = decoyCount,
            objectShape = shape,
            maxChecks = maxChecks,
            enforceOneSwapPerCheck = !isNumber && tier in setOf(DifficultyTier.HARD, DifficultyTier.EXPERT, DifficultyTier.BOSS),
            guaranteeZeroInitialMatches = true,
            difficulty = tier,
            recommendedTheme = theme
        )
    }
}
