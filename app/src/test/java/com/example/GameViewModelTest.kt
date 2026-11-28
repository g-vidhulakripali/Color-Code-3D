package com.example

import com.example.model.DifficultyTier
import com.example.model.GameTheme
import com.example.model.LevelsRepository
import com.example.model.SlotClueStatus
import com.example.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    @Test
    fun levelsRepository_has1000Levels_withExactCountsAndHatTrickAt1000() {
        val levels = LevelsRepository.allLevels
        assertEquals(1000, levels.size)

        // Levels 1..5 have 3 objects (5 levels)
        assertTrue((1..5).all { LevelsRepository.getLevel(it).objectCount == 3 })
        // Levels 6..15 have 4 objects (10 levels)
        assertTrue((6..15).all { LevelsRepository.getLevel(it).objectCount == 4 })
        // Levels 16..25 have 5 objects (10 levels)
        assertTrue((16..25).all { LevelsRepository.getLevel(it).objectCount == 5 })

        // Escalating high-permutation levels
        assertTrue(LevelsRepository.getLevel(200).objectCount == 6)
        assertTrue(LevelsRepository.getLevel(500).objectCount == 7)

        // Level 1000 is the 3-round Hat-Trick Finale
        val level1000 = LevelsRepository.getLevel(1000)
        assertTrue(level1000.isHatTrick)
        assertEquals(DifficultyTier.HAT_TRICK, level1000.difficulty)
    }

    @Test
    fun clueHelpers_pinpointRadarAndSmartSwap_workCorrectly() {
        val viewModel = GameViewModel()

        // Use Pinpoint -> locks slot in pinnedIndices
        val initialPinpoints = viewModel.uiState.value.clues.pinpointRemaining
        viewModel.usePinpointClue()
        val afterPin = viewModel.uiState.value
        assertEquals(initialPinpoints - 1, afterPin.clues.pinpointRemaining)
        assertEquals(1, afterPin.pinnedIndices.size)
        val pinnedSlot = afterPin.pinnedIndices.first()
        assertEquals(afterPin.secretOrder[pinnedSlot], afterPin.currentOrder[pinnedSlot])
        assertEquals(SlotClueStatus.EXACT, afterPin.slotClues[pinnedSlot])

        // Arm Radar & tap an unpinned slot
        val unpinnedSlot = (0 until afterPin.currentOrder.size).first { it !in afterPin.pinnedIndices }
        viewModel.toggleRadarClue()
        assertTrue(viewModel.uiState.value.clues.radarArmed)
        viewModel.onBottleTapped(unpinnedSlot)
        assertFalse(viewModel.uiState.value.clues.radarArmed)
        assertTrue(viewModel.uiState.value.slotClues.containsKey(unpinnedSlot))
    }

    @Test
    fun hatTrickLevel1000_requiresThreeConsecutiveRoundWins() {
        val viewModel = GameViewModel()
        viewModel.toggleSandboxUnlockAll()
        viewModel.selectLevel(1000)

        assertEquals(1, viewModel.uiState.value.hatTrickRound)
        assertEquals(3, viewModel.uiState.value.hatTrickTotalRounds)

        // Solve Round 1 -> advances to Round 2 (not level won yet!)
        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertFalse(viewModel.uiState.value.isLevelWon)
        assertEquals(2, viewModel.uiState.value.hatTrickRound)

        // Solve Round 2 -> advances to Round 3
        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertFalse(viewModel.uiState.value.isLevelWon)
        assertEquals(3, viewModel.uiState.value.hatTrickRound)

        // Solve Round 3 -> wins Level 1000 Hat-Trick!
        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertTrue(viewModel.uiState.value.isLevelWon)
        assertTrue(viewModel.uiState.value.earnedStars in 1..3)
    }

    @Test
    fun directDragSwap_andTapSwap_andUndo_workCorrectly() {
        val viewModel = GameViewModel()
        val initialOrder = viewModel.uiState.value.currentOrder

        viewModel.onDirectSwap(0, 2)
        val afterDrag = viewModel.uiState.value
        assertEquals(initialOrder[0], afterDrag.currentOrder[2])
        assertEquals(initialOrder[2], afterDrag.currentOrder[0])
        assertTrue(afterDrag.hasSwappedThisCheck)

        viewModel.undoSwap()
        assertEquals(initialOrder, viewModel.uiState.value.currentOrder)
        assertFalse(viewModel.uiState.value.hasSwappedThisCheck)

        viewModel.onBottleTapped(1)
        assertEquals(1, viewModel.uiState.value.selectedIndex)
        viewModel.onBottleTapped(2)
        assertNull(viewModel.uiState.value.selectedIndex)
    }

    @Test
    fun themeSelection_updatesState() {
        val viewModel = GameViewModel()
        viewModel.selectTheme(GameTheme.CYBER_LAB)
        assertEquals(GameTheme.CYBER_LAB, viewModel.uiState.value.selectedTheme)
    }

    @Test
    fun numberCode7855_duplicateDigits_exactAndMisplacedScoring_andKeypadWork() {
        // Secret 7855 vs Guess 5871 -> '8' exact (index 1), '5' & '7' misplaced = 1 exact, 2 misplaced
        val secret = listOf(7, 8, 5, 5)
        assertEquals(1, GameViewModel.countExactDigits(secret, listOf(5, 8, 7, 1)))
        assertEquals(2, GameViewModel.countMisplacedDigits(secret, listOf(5, 8, 7, 1)))
        assertEquals(4, GameViewModel.countExactDigits(secret, listOf(7, 8, 5, 5)))
        assertEquals(0, GameViewModel.countMisplacedDigits(secret, listOf(7, 8, 5, 5)))

        val viewModel = GameViewModel()
        viewModel.toggleSandboxUnlockAll()
        viewModel.selectLevel(7) // Code 7855 (4-digit Number Lock)
        assertEquals(com.example.model.PuzzleType.NUMBERS, viewModel.uiState.value.effectivePuzzleType)

        viewModel.onBottleTapped(0)
        viewModel.setDigitAtSelected(7)
        viewModel.setDigitAtSelected(8)
        viewModel.setDigitAtSelected(5)
        viewModel.setDigitAtSelected(5)
        assertEquals(listOf(7, 8, 5, 5), viewModel.uiState.value.currentDigits)

        viewModel.togglePuzzleTypeMode()
        assertEquals(com.example.model.PuzzleType.COLORS, viewModel.uiState.value.effectivePuzzleType)
    }

    @Test
    fun heartsSystem_startsWithFive_losesOnLevelFail_gatesAtZero_andRegeneratesOverTime() {
        var fakeNow = 1_000_000L
        val storage = com.example.model.InMemoryGameProgressStorage()
        val viewModel = GameViewModel(
            storage = storage,
            clockMillis = { fakeNow },
            startTicker = false
        )

        assertEquals(5, viewModel.uiState.value.hearts)
        assertEquals(5, viewModel.uiState.value.maxHearts)
        assertTrue(viewModel.uiState.value.hasHeartsAvailable)
        assertEquals(0L, viewModel.uiState.value.nextHeartAtMillis)

        // Fail 5 rounds in a row on Level 1 (Number mode guarantees 0 matches easily)
        viewModel.togglePuzzleTypeMode()
        repeat(5) { round ->
            failCurrentRound(viewModel)
            val expectedHearts = 4 - round
            assertTrue(viewModel.uiState.value.isLevelFailed)
            assertEquals(expectedHearts, viewModel.uiState.value.hearts)
            assertEquals(expectedHearts, storage.getHearts())
            if (expectedHearts > 0) {
                viewModel.retryLevel()
            }
        }

        // Now at 0 hearts: retryLevel and selectLevel must block & show Out of Hearts dialog
        assertEquals(0, viewModel.uiState.value.hearts)
        assertFalse(viewModel.uiState.value.hasHeartsAvailable)
        viewModel.retryLevel()
        assertTrue(viewModel.uiState.value.showOutOfHeartsDialog)

        viewModel.dismissOutOfHeartsDialog()
        assertFalse(viewModel.uiState.value.showOutOfHeartsDialog)
        viewModel.selectLevel(1)
        assertTrue(viewModel.uiState.value.showOutOfHeartsDialog)

        // Advance time by 1 regeneration interval (5 minutes) -> 1 heart grows back!
        fakeNow += com.example.model.GameState.HEART_REGEN_DURATION_MS
        val snapshot = viewModel.refreshHearts()
        assertEquals(1, snapshot.hearts)
        assertEquals(1, viewModel.uiState.value.hearts)
        assertTrue(viewModel.uiState.value.hasHeartsAvailable)
        assertFalse(viewModel.uiState.value.showOutOfHeartsDialog)

        // Retrying works again with 1 heart
        viewModel.retryLevel()
        assertFalse(viewModel.uiState.value.isLevelFailed)

        // Advance enough intervals to refill past max -> caps cleanly at 5 and clears timer
        fakeNow += com.example.model.GameState.HEART_REGEN_DURATION_MS * 10
        val fullSnapshot = viewModel.refreshHearts()
        assertEquals(5, fullSnapshot.hearts)
        assertEquals(0L, fullSnapshot.nextHeartAtMillis)
        assertEquals(0L, fullSnapshot.secondsUntilNextHeart)
    }

    private fun failCurrentRound(viewModel: GameViewModel) {
        val state = viewModel.uiState.value
        val maxChecks = state.activeRoundSpec.maxChecks
        // Pick a digit guaranteed NOT to be in secretDigits so every check fails
        val wrongDigit = (0..9).first { it !in state.secretDigits }
        repeat(maxChecks) {
            state.currentDigits.indices.forEach { idx ->
                viewModel.onBottleTapped(idx)
                viewModel.setDigitAtSelected(wrongDigit)
            }
            viewModel.checkGuess()
        }
    }

    private fun solveCurrentRound(viewModel: GameViewModel) {
        val initial = viewModel.uiState.value
        if (initial.effectivePuzzleType == com.example.model.PuzzleType.NUMBERS) {
            initial.secretDigits.forEachIndexed { idx, digit ->
                viewModel.onBottleTapped(idx)
                viewModel.setDigitAtSelected(digit)
            }
            return
        }

        val secret = initial.secretOrder
        for (i in secret.indices) {
            val currentCombined = viewModel.uiState.value.currentOrder + viewModel.uiState.value.spareOrder
            val currentIdx = currentCombined.indexOf(secret[i])
            if (currentIdx != i && i !in viewModel.uiState.value.pinnedIndices) {
                if (viewModel.uiState.value.activeRoundSpec.enforceOneSwapPerCheck &&
                    viewModel.uiState.value.hasSwappedThisCheck
                ) {
                    viewModel.checkGuess()
                }
                viewModel.onDirectSwap(i, currentIdx)
            }
        }
    }
}
