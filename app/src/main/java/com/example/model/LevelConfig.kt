package com.example.model

enum class PuzzleType(val label: String) {
    COLORS("Colors"),
    NUMBERS("Numbers")
}

enum class DifficultyTier(val label: String) {
    EASY("Chill"),
    MEDIUM("Normal"),
    HARD("Hard"),
    EXPERT("Extra Hard"),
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
    const val LEVELS_PER_SIDE = 1000
    const val TOTAL_LEVELS = LEVELS_PER_SIDE * 2
    const val UNLOCK_ALL_THRESHOLD = 786

    private val colorTitles = listOf(
        "Neon Spark", "Color Pop", "Alchemist", "Sweet Vault", "Street Spike",
        "Prism Row", "Chroma Lab", "Turbo Bay", "Soda Surge", "Arcane Trial",
        "Pixel Rack", "Hue Drift", "Velvet Mix", "Quantum Lock", "Starlight",
        "Hyper Shift", "Candy Twist", "Vortex Core", "Cosmic Dash", "Apex Vault"
    )

    private val numberTitles = listOf(
        "Digit Trio", "Pin Lock", "Safe Triad", "Keypad Pop", "Zero Vault",
        "Vault Key", "Code 7855", "Combo Run", "Cipher Bay", "Prime Dial",
        "Binary Row", "Matrix Code", "Digit Twist", "Hex Lock", "Pin Boss",
        "Five Dial", "Lockdown", "Code Surge", "Parity Shift", "Cipher Vault"
    )

    val colorLevels: List<LevelSpec> by lazy {
        (1..LEVELS_PER_SIDE).map { buildColorLevel(it) }
    }

    val numberLevels: List<LevelSpec> by lazy {
        (1..LEVELS_PER_SIDE).map { buildNumberLevel(it) }
    }

    fun getLevels(puzzleType: PuzzleType): List<LevelSpec> = when (puzzleType) {
        PuzzleType.COLORS -> colorLevels
        PuzzleType.NUMBERS -> numberLevels
    }

    fun getLevel(puzzleType: PuzzleType, levelNumber: Int): LevelSpec {
        val idx = levelNumber.coerceIn(1, LEVELS_PER_SIDE) - 1
        return getLevels(puzzleType)[idx]
    }

    fun getLevel(levelNumber: Int): LevelSpec = getLevel(PuzzleType.COLORS, levelNumber)

    fun buildHatTrickRoundSpec(baseSpec: LevelSpec, round: Int): LevelSpec {
        if (baseSpec.puzzleType == PuzzleType.NUMBERS) {
            return when (round) {
                1 -> baseSpec.copy(
                    title = "Num Hat-Trick Rd 1",
                    puzzleType = PuzzleType.NUMBERS,
                    objectCount = 5,
                    decoyCount = 0,
                    objectShape = ObjectShape.CRYSTAL_VIAL,
                    maxChecks = 8,
                    enforceOneSwapPerCheck = false
                )
                2 -> baseSpec.copy(
                    title = "Num Hat-Trick Rd 2",
                    puzzleType = PuzzleType.NUMBERS,
                    objectCount = 6,
                    decoyCount = 0,
                    objectShape = ObjectShape.ENERGY_CELL,
                    maxChecks = 9,
                    enforceOneSwapPerCheck = false
                )
                else -> baseSpec.copy(
                    title = "Num Hat-Trick Finale",
                    puzzleType = PuzzleType.NUMBERS,
                    objectCount = 7,
                    decoyCount = 0,
                    objectShape = ObjectShape.ROCKET_FLASK,
                    maxChecks = 10,
                    enforceOneSwapPerCheck = false
                )
            }
        }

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
                puzzleType = PuzzleType.COLORS,
                objectCount = 6,
                decoyCount = 1,
                objectShape = ObjectShape.ENERGY_CELL,
                maxChecks = 7,
                enforceOneSwapPerCheck = true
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

    private fun buildColorLevel(level: Int): LevelSpec {
        val shapes = ObjectShape.entries
        val themes = GameTheme.entries
        val shape = shapes[(level - 1) % shapes.size]
        val theme = themes[((level - 1) / 3) % themes.size]

        if (level == LEVELS_PER_SIDE) {
            return LevelSpec(
                levelNumber = LEVELS_PER_SIDE,
                title = "Bottle Hat-Trick",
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

        // Levels 1..5: 5 bottle levels with 3 objects
        if (level in 1..5) {
            return when (level) {
                1 -> LevelSpec(1, "Warm Up", PuzzleType.COLORS, 3, 0, ObjectShape.SODA_BOTTLE, 8, false, false, DifficultyTier.EASY, GameTheme.NEON_ARCADE)
                2 -> LevelSpec(2, "Boba Pop", PuzzleType.COLORS, 3, 0, ObjectShape.BOBA_CUP, 6, false, false, DifficultyTier.EASY, GameTheme.CANDY_POP)
                3 -> LevelSpec(3, "Alchemist Trio", PuzzleType.COLORS, 3, 0, ObjectShape.POTION_FLASK, 6, false, true, DifficultyTier.MEDIUM, GameTheme.SUNSET_LOUNGE)
                4 -> LevelSpec(4, "Sweet Vault", PuzzleType.COLORS, 3, 0, ObjectShape.CANDY_JAR, 4, true, true, DifficultyTier.MEDIUM, GameTheme.CANDY_POP)
                else -> LevelSpec(5, "Street Spike", PuzzleType.COLORS, 3, 0, ObjectShape.SPRAY_CAN, 3, true, true, DifficultyTier.HARD, GameTheme.CYBER_LAB)
            }
        }

        // Levels 6..15: 10 bottle levels with 4 objects
        if (level in 6..15) {
            val isSpike = level == 10 || level == 13 || level == 15
            val tier = when {
                level == 15 -> DifficultyTier.BOSS
                level == 10 || level == 13 -> DifficultyTier.HARD
                level <= 7 -> DifficultyTier.EASY
                else -> DifficultyTier.MEDIUM
            }
            val checks = when {
                level == 15 -> 4
                isSpike -> 5
                level <= 7 -> 8
                else -> 7
            }
            return LevelSpec(
                levelNumber = level,
                title = if (level == 15) "Quartet Boss" else colorTitles[(level - 1) % colorTitles.size],
                puzzleType = PuzzleType.COLORS,
                objectCount = 4,
                decoyCount = 0,
                objectShape = shape,
                maxChecks = checks,
                enforceOneSwapPerCheck = level >= 9,
                guaranteeZeroInitialMatches = level >= 8,
                difficulty = tier,
                recommendedTheme = theme
            )
        }

        // Levels 16..25: 10 bottle levels with 5 objects
        if (level in 16..25) {
            val isBoss = level == 25
            val isHard = level == 19 || level == 22 || level == 24
            val tier = when {
                isBoss -> DifficultyTier.BOSS
                isHard -> DifficultyTier.HARD
                level <= 17 -> DifficultyTier.EASY
                else -> DifficultyTier.MEDIUM
            }
            val checks = when {
                isBoss -> 5
                isHard -> 6
                level <= 17 -> 9
                else -> 8
            }
            return LevelSpec(
                levelNumber = level,
                title = if (isBoss) "Five Star Boss" else colorTitles[(level - 1) % colorTitles.size],
                puzzleType = PuzzleType.COLORS,
                objectCount = 5,
                decoyCount = 0,
                objectShape = shape,
                maxChecks = checks,
                enforceOneSwapPerCheck = level >= 19,
                guaranteeZeroInitialMatches = true,
                difficulty = tier,
                recommendedTheme = theme
            )
        }

        // Levels 26..999: Escalating permutation + decoy bottle levels
        val objectCount = when {
            level <= 120 -> 5
            level <= 420 -> 6
            else -> 7
        }
        val decoyCount = when {
            level < 35 -> 0
            level < 120 -> if (level % 4 == 0) 1 else 0
            level < 420 -> if (level % 2 == 0) 1 else 0
            level < 700 -> 1
            else -> if (level % 3 == 1) 1 else 0
        }.coerceAtMost(BottleColor.entries.size - objectCount)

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
        } + decoyCount

        val maxChecks = when (tier) {
            DifficultyTier.EASY -> baseChecks + 2
            DifficultyTier.MEDIUM -> baseChecks
            DifficultyTier.HARD -> (baseChecks - 2).coerceAtLeast(5)
            DifficultyTier.EXPERT -> (baseChecks - 3).coerceAtLeast(5)
            DifficultyTier.BOSS -> (baseChecks - 3).coerceAtLeast(5)
            DifficultyTier.HAT_TRICK -> 6
        }

        val levelTitle = when {
            isBoss -> "Bottle Boss #$level"
            decoyCount > 0 -> "Decoy ${colorTitles[(level - 1) % colorTitles.size]}"
            else -> colorTitles[(level - 1) % colorTitles.size]
        }

        return LevelSpec(
            levelNumber = level,
            title = levelTitle,
            puzzleType = PuzzleType.COLORS,
            objectCount = objectCount,
            decoyCount = decoyCount,
            objectShape = shape,
            maxChecks = maxChecks,
            enforceOneSwapPerCheck = tier in setOf(DifficultyTier.HARD, DifficultyTier.EXPERT, DifficultyTier.BOSS),
            guaranteeZeroInitialMatches = true,
            difficulty = tier,
            recommendedTheme = theme
        )
    }

    private fun buildNumberLevel(level: Int): LevelSpec {
        val shapes = ObjectShape.entries
        val themes = GameTheme.entries
        val shape = shapes[(level + 2) % shapes.size]
        val theme = themes[((level - 1) / 3 + 1) % themes.size]

        if (level == LEVELS_PER_SIDE) {
            return LevelSpec(
                levelNumber = LEVELS_PER_SIDE,
                title = "Number Hat-Trick",
                puzzleType = PuzzleType.NUMBERS,
                objectCount = 5,
                decoyCount = 0,
                objectShape = ObjectShape.ROCKET_FLASK,
                maxChecks = 8,
                enforceOneSwapPerCheck = false,
                guaranteeZeroInitialMatches = true,
                difficulty = DifficultyTier.HAT_TRICK,
                recommendedTheme = GameTheme.CYBER_LAB,
                isHatTrick = true
            )
        }

        // Levels 1..5: 3-digit number locks
        if (level in 1..5) {
            val tier = when {
                level <= 2 -> DifficultyTier.EASY
                level <= 4 -> DifficultyTier.MEDIUM
                else -> DifficultyTier.HARD
            }
            val checks = when (level) {
                1 -> 9
                2 -> 8
                3 -> 7
                4 -> 6
                else -> 5
            }
            return LevelSpec(
                levelNumber = level,
                title = numberTitles[(level - 1) % 5],
                puzzleType = PuzzleType.NUMBERS,
                objectCount = 3,
                decoyCount = 0,
                objectShape = shape,
                maxChecks = checks,
                enforceOneSwapPerCheck = false,
                guaranteeZeroInitialMatches = level >= 3,
                difficulty = tier,
                recommendedTheme = theme
            )
        }

        // Levels 6..15: 4-digit number locks (including Level 7: Code 7855!)
        if (level in 6..15) {
            val isBoss = level == 15
            val isSpike = level == 10 || level == 13
            val tier = when {
                isBoss -> DifficultyTier.BOSS
                isSpike -> DifficultyTier.HARD
                level <= 7 -> DifficultyTier.EASY
                else -> DifficultyTier.MEDIUM
            }
            val checks = when {
                isBoss -> 6
                isSpike -> 7
                level <= 7 -> 9
                else -> 8
            }
            return LevelSpec(
                levelNumber = level,
                title = when {
                    level == 7 -> "Code 7855"
                    isBoss -> "Quartet Cipher Boss"
                    else -> numberTitles[(level - 1) % numberTitles.size]
                },
                puzzleType = PuzzleType.NUMBERS,
                objectCount = 4,
                decoyCount = 0,
                objectShape = shape,
                maxChecks = checks,
                enforceOneSwapPerCheck = false,
                guaranteeZeroInitialMatches = true,
                difficulty = tier,
                recommendedTheme = theme
            )
        }

        // Levels 16..25: 5-digit number locks
        if (level in 16..25) {
            val isBoss = level == 25
            val isHard = level == 19 || level == 22 || level == 24
            val tier = when {
                isBoss -> DifficultyTier.BOSS
                isHard -> DifficultyTier.HARD
                level <= 17 -> DifficultyTier.EASY
                else -> DifficultyTier.MEDIUM
            }
            val checks = when {
                isBoss -> 7
                isHard -> 8
                level <= 17 -> 10
                else -> 9
            }
            return LevelSpec(
                levelNumber = level,
                title = if (isBoss) "Five Digit Boss" else numberTitles[(level - 1) % numberTitles.size],
                puzzleType = PuzzleType.NUMBERS,
                objectCount = 5,
                decoyCount = 0,
                objectShape = shape,
                maxChecks = checks,
                enforceOneSwapPerCheck = false,
                guaranteeZeroInitialMatches = true,
                difficulty = tier,
                recommendedTheme = theme
            )
        }

        // Levels 26..999: Escalating 5..7 digit cipher puzzles
        val objectCount = when {
            level <= 120 -> 5
            level <= 420 -> 6
            else -> 7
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
            5 -> 9
            6 -> 10
            else -> 11
        }
        val maxChecks = when (tier) {
            DifficultyTier.EASY -> baseChecks + 2
            DifficultyTier.MEDIUM -> baseChecks
            DifficultyTier.HARD -> (baseChecks - 1).coerceAtLeast(7)
            DifficultyTier.EXPERT -> (baseChecks - 2).coerceAtLeast(7)
            DifficultyTier.BOSS -> (baseChecks - 2).coerceAtLeast(7)
            DifficultyTier.HAT_TRICK -> 8
        }

        return LevelSpec(
            levelNumber = level,
            title = if (isBoss) "Cipher Boss #$level" else "Number Lock #$level",
            puzzleType = PuzzleType.NUMBERS,
            objectCount = objectCount,
            decoyCount = 0,
            objectShape = shape,
            maxChecks = maxChecks,
            enforceOneSwapPerCheck = false,
            guaranteeZeroInitialMatches = true,
            difficulty = tier,
            recommendedTheme = theme
        )
    }
}
