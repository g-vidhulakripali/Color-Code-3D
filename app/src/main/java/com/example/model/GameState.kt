package com.example.model

import java.util.Locale

enum class SlotClueStatus {
    EXACT,
    WRONG_SPOT,
    NOT_IN_CODE
}

data class ClueHelpersState(
    val pinpointRemaining: Int = 1,
    val radarRemaining: Int = 2,
    val smartSwapRemaining: Int = 2,
    val radarArmed: Boolean = false
)

data class TurnHistoryEntry(
    val attemptNumber: Int,
    val puzzleType: PuzzleType,
    val guessedOrder: List<BottleColor>,
    val guessedDigits: List<Int> = emptyList(),
    val exactMatches: Int,
    val misplacedMatches: Int
)

data class GameState(
    val levelSpec: LevelSpec = LevelsRepository.getLevel(PuzzleType.COLORS, 1),
    val activeRoundSpec: LevelSpec = LevelsRepository.getLevel(PuzzleType.COLORS, 1),
    val effectivePuzzleType: PuzzleType = PuzzleType.COLORS,
    val hatTrickRound: Int = 1,
    val hatTrickTotalRounds: Int = 1,
    val secretOrder: List<BottleColor> = emptyList(),
    val currentOrder: List<BottleColor> = emptyList(),
    val spareOrder: List<BottleColor> = emptyList(),
    val secretDigits: List<Int> = emptyList(),
    val currentDigits: List<Int> = emptyList(),
    val selectedIndex: Int? = null,
    val hasSwappedThisCheck: Boolean = false,
    val lastSwapIndices: Pair<Int, Int>? = null,
    val preSwapShelfOrder: List<BottleColor>? = null,
    val preSwapSpareOrder: List<BottleColor>? = null,
    val preSwapDigits: List<Int>? = null,
    val pinnedIndices: Set<Int> = emptySet(),
    val slotClues: Map<Int, SlotClueStatus> = emptyMap(),
    val eliminatedDigits: Set<Int> = emptySet(),
    val revealedCodeDigits: Map<Int, Int> = emptyMap(),
    /** Number mode: slot index -> correct digit, given by the Reveal clue as a hint (never auto-filled or locked). */
    val revealedSlots: Map<Int, Int> = emptyMap(),
    val clues: ClueHelpersState = ClueHelpersState(),
    val lastExactCount: Int? = null,
    val lastMisplacedCount: Int? = null,
    val checksUsed: Int = 0,
    val turnHistory: List<TurnHistoryEntry> = emptyList(),
    val isLevelWon: Boolean = false,
    val isLevelFailed: Boolean = false,
    val earnedStars: Int = 0,
    val colorUnlockedLevel: Int = 1,
    val numberUnlockedLevel: Int = 1,
    val colorLevelStars: Map<Int, Int> = emptyMap(),
    val numberLevelStars: Map<Int, Int> = emptyMap(),
    val selectedTheme: GameTheme = GameTheme.NEON_ARCADE,
    val hearts: Int = MAX_HEARTS,
    val maxHearts: Int = MAX_HEARTS,
    val nextHeartAtMillis: Long = 0L,
    val secondsUntilNextHeart: Long = 0L,
    val showOutOfHeartsDialog: Boolean = false,
    val checkSequenceVersion: Int = 0,
    val bannerStatusMessage: String? = null
) {
    val unlockedLevel: Int
        get() = unlockedLevelFor(effectivePuzzleType)

    val levelStars: Map<Int, Int>
        get() = levelStarsFor(effectivePuzzleType)

    fun unlockedLevelFor(type: PuzzleType): Int = when (type) {
        PuzzleType.COLORS -> colorUnlockedLevel
        PuzzleType.NUMBERS -> numberUnlockedLevel
    }

    fun levelStarsFor(type: PuzzleType): Map<Int, Int> = when (type) {
        PuzzleType.COLORS -> colorLevelStars
        PuzzleType.NUMBERS -> numberLevelStars
    }

    fun canUnlockAllFor(type: PuzzleType): Boolean =
        unlockedLevelFor(type) > LevelsRepository.UNLOCK_ALL_THRESHOLD

    val canUnlockAllForCurrentMode: Boolean
        get() = canUnlockAllFor(effectivePuzzleType)

    val checksRemaining: Int
        get() = (activeRoundSpec.maxChecks - checksUsed).coerceAtLeast(0)

    val isGameOver: Boolean
        get() = isLevelWon || isLevelFailed

    val hasHeartsAvailable: Boolean
        get() = hearts > 0

    val formattedHeartCountdown: String
        get() {
            if (hearts >= maxHearts || secondsUntilNextHeart <= 0L) return ""
            val mins = secondsUntilNextHeart / 60L
            val secs = secondsUntilNextHeart % 60L
            return String.format(Locale.US, "%02d:%02d", mins, secs)
        }

    val projectedStars: Int
        get() = when {
            isLevelFailed -> 0
            isLevelWon -> earnedStars
            else -> {
                val maxC = activeRoundSpec.maxChecks.coerceAtLeast(1)
                val projectedUsed = (checksUsed + if (lastExactCount == null) 1 else 0).coerceAtLeast(1)
                val rem = (maxC - checksUsed).coerceAtLeast(0)
                when {
                    checksUsed == 0 || rem >= (maxC / 2) -> 3
                    rem >= 2 || projectedUsed < maxC -> 2
                    else -> 1
                }
            }
        }

    val totalStarsEarned: Int
        get() = colorLevelStars.values.sum() + numberLevelStars.values.sum()

    companion object {
        const val MAX_HEARTS = 5
        const val HEART_REGEN_DURATION_MS = 5 * 60_000L
    }
}
