package com.example.model

enum class DifficultyTier(val label: String) {
    EASY("Chill"),
    MEDIUM("Normal"),
    HARD("Hard"),
    BOSS("Boss")
}

data class LevelSpec(
    val levelNumber: Int,
    val title: String,
    val objectCount: Int,
    val objectShape: ObjectShape,
    val maxChecks: Int,
    val enforceOneSwapPerCheck: Boolean,
    val guaranteeZeroInitialMatches: Boolean,
    val difficulty: DifficultyTier,
    val recommendedTheme: GameTheme
)

object LevelsRepository {
    val allLevels: List<LevelSpec> = listOf(
        // Levels 1-5: 3 Objects (quick ramp-up with Hard spike at Level 5)
        LevelSpec(1, "Warm Up", 3, ObjectShape.SODA_BOTTLE, 8, false, false, DifficultyTier.EASY, GameTheme.NEON_ARCADE),
        LevelSpec(2, "Boba Pop", 3, ObjectShape.BOBA_CUP, 6, false, false, DifficultyTier.EASY, GameTheme.CANDY_POP),
        LevelSpec(3, "Alchemist", 3, ObjectShape.POTION_FLASK, 5, false, true, DifficultyTier.MEDIUM, GameTheme.SUNSET_LOUNGE),
        LevelSpec(4, "Sweet Vault", 3, ObjectShape.CANDY_JAR, 4, true, true, DifficultyTier.MEDIUM, GameTheme.CANDY_POP),
        LevelSpec(5, "Street Spike", 3, ObjectShape.SPRAY_CAN, 3, true, true, DifficultyTier.HARD, GameTheme.CYBER_LAB),

        // Levels 6-16: 4 Objects (steady climb with Hard/Boss spikes at 9, 10, 13, 15, 16)
        LevelSpec(6, "Crystal Quartet", 4, ObjectShape.CRYSTAL_VIAL, 9, false, false, DifficultyTier.EASY, GameTheme.NEON_ARCADE),
        LevelSpec(7, "Core Charge", 4, ObjectShape.ENERGY_CELL, 8, false, false, DifficultyTier.MEDIUM, GameTheme.CYBER_LAB),
        LevelSpec(8, "Ignition Bay", 4, ObjectShape.ROCKET_FLASK, 7, false, true, DifficultyTier.MEDIUM, GameTheme.SUNSET_LOUNGE),
        LevelSpec(9, "Soda Surge", 4, ObjectShape.SODA_BOTTLE, 5, true, true, DifficultyTier.HARD, GameTheme.NEON_ARCADE),
        LevelSpec(10, "Arcane Boss", 4, ObjectShape.POTION_FLASK, 4, true, true, DifficultyTier.BOSS, GameTheme.SUNSET_LOUNGE),
        LevelSpec(11, "Boba Rush", 4, ObjectShape.BOBA_CUP, 7, false, true, DifficultyTier.MEDIUM, GameTheme.CANDY_POP),
        LevelSpec(12, "Sugar Lock", 4, ObjectShape.CANDY_JAR, 6, true, true, DifficultyTier.MEDIUM, GameTheme.CANDY_POP),
        LevelSpec(13, "Neon Gauntlet", 4, ObjectShape.SPRAY_CAN, 5, true, true, DifficultyTier.HARD, GameTheme.CYBER_LAB),
        LevelSpec(14, "Prism Row", 4, ObjectShape.CRYSTAL_VIAL, 6, true, true, DifficultyTier.MEDIUM, GameTheme.NEON_ARCADE),
        LevelSpec(15, "Reactor Boss", 4, ObjectShape.ENERGY_CELL, 4, true, true, DifficultyTier.BOSS, GameTheme.CYBER_LAB),
        LevelSpec(16, "Thruster Trial", 4, ObjectShape.ROCKET_FLASK, 5, true, true, DifficultyTier.HARD, GameTheme.SUNSET_LOUNGE),

        // Levels 17-25: 5 Objects (Master & Grand Finale levels)
        LevelSpec(17, "Full Rack", 5, ObjectShape.SODA_BOTTLE, 9, false, true, DifficultyTier.MEDIUM, GameTheme.NEON_ARCADE),
        LevelSpec(18, "Boba Blitz", 5, ObjectShape.BOBA_CUP, 8, false, true, DifficultyTier.MEDIUM, GameTheme.CANDY_POP),
        LevelSpec(19, "Shadow Elixir", 5, ObjectShape.POTION_FLASK, 6, true, true, DifficultyTier.HARD, GameTheme.SUNSET_LOUNGE),
        LevelSpec(20, "Vault Keeper", 5, ObjectShape.CANDY_JAR, 5, true, true, DifficultyTier.BOSS, GameTheme.CANDY_POP),
        LevelSpec(21, "Tag Matrix", 5, ObjectShape.SPRAY_CAN, 7, true, true, DifficultyTier.MEDIUM, GameTheme.CYBER_LAB),
        LevelSpec(22, "Gem Vortex", 5, ObjectShape.CRYSTAL_VIAL, 6, true, true, DifficultyTier.HARD, GameTheme.NEON_ARCADE),
        LevelSpec(23, "Plasma Core", 5, ObjectShape.ENERGY_CELL, 5, true, true, DifficultyTier.HARD, GameTheme.CYBER_LAB),
        LevelSpec(24, "Hyper Drive", 5, ObjectShape.ROCKET_FLASK, 5, true, true, DifficultyTier.HARD, GameTheme.SUNSET_LOUNGE),
        LevelSpec(25, "Color Overlord", 5, ObjectShape.SODA_BOTTLE, 5, true, true, DifficultyTier.BOSS, GameTheme.NEON_ARCADE)
    )

    fun getLevel(levelNumber: Int): LevelSpec {
        return allLevels.firstOrNull { it.levelNumber == levelNumber } ?: allLevels.first()
    }
}
