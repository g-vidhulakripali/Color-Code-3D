package com.example.model

data class TurnHistoryEntry(
    val attemptNumber: Int,
    val guessedOrder: List<BottleColor>,
    val matchCount: Int
)

data class GameState(
    val levelSpec: LevelSpec = LevelsRepository.getLevel(1),
    val secretOrder: List<BottleColor> = emptyList(),
    val currentOrder: List<BottleColor> = emptyList(),
    val selectedIndex: Int? = null,
    val hasSwappedThisCheck: Boolean = false,
    val lastSwapIndices: Pair<Int, Int>? = null,
    val preSwapOrder: List<BottleColor>? = null,
    val lastMatchCount: Int? = null,
    val checksUsed: Int = 0,
    val turnHistory: List<TurnHistoryEntry> = emptyList(),
    val isLevelWon: Boolean = false,
    val isLevelFailed: Boolean = false,
    val earnedStars: Int = 0,
    val unlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val selectedTheme: GameTheme = GameTheme.NEON_ARCADE,
    val checkSequenceVersion: Int = 0
) {
    val checksRemaining: Int
        get() = (levelSpec.maxChecks - checksUsed).coerceAtLeast(0)

    val isGameOver: Boolean
        get() = isLevelWon || isLevelFailed
}
