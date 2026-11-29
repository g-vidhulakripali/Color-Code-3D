package com.example

import com.example.model.DifficultyTier
import com.example.model.GameTheme
import com.example.model.InMemoryGameProgressStorage
import com.example.model.LevelsRepository
import com.example.model.PuzzleType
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
    fun levelsRepository_has2000SplitLevels_1000ColorsAnd1000Numbers_withHatTrickAt1000() {
        val colorLevels = LevelsRepository.colorLevels
        val numberLevels = LevelsRepository.numberLevels
        assertEquals(1000, LevelsRepository.LEVELS_PER_SIDE)
        assertEquals(2000, LevelsRepository.TOTAL_LEVELS)
        assertEquals(786, LevelsRepository.UNLOCK_ALL_THRESHOLD)

        assertEquals(1000, colorLevels.size)
        assertEquals(1000, numberLevels.size)
        assertTrue(colorLevels.all { it.puzzleType == PuzzleType.COLORS })
        assertTrue(numberLevels.all { it.puzzleType == PuzzleType.NUMBERS })

        // Bottle Levels 1..5 have 3 objects, 6..15 have 4 objects, 16..25 have 5 objects
        assertTrue((1..5).all { LevelsRepository.getLevel(PuzzleType.COLORS, it).objectCount == 3 })
        assertTrue((6..15).all { LevelsRepository.getLevel(PuzzleType.COLORS, it).objectCount == 4 })
        assertTrue((16..25).all { LevelsRepository.getLevel(PuzzleType.COLORS, it).objectCount == 5 })

        // Escalating high-permutation levels on both sides
        assertEquals(6, LevelsRepository.getLevel(PuzzleType.COLORS, 200).objectCount)
        assertEquals(7, LevelsRepository.getLevel(PuzzleType.COLORS, 500).objectCount)
        assertEquals(6, LevelsRepository.getLevel(PuzzleType.NUMBERS, 200).objectCount)
        assertEquals(7, LevelsRepository.getLevel(PuzzleType.NUMBERS, 500).objectCount)
        assertEquals("Code 7855", LevelsRepository.getLevel(PuzzleType.NUMBERS, 7).title)

        // Level 1000 on both sides is a 3-round Hat-Trick Finale
        val color1000 = LevelsRepository.getLevel(PuzzleType.COLORS, 1000)
        assertTrue(color1000.isHatTrick)
        assertEquals(PuzzleType.COLORS, color1000.puzzleType)
        assertEquals(DifficultyTier.HAT_TRICK, color1000.difficulty)

        val number1000 = LevelsRepository.getLevel(PuzzleType.NUMBERS, 1000)
        assertTrue(number1000.isHatTrick)
        assertEquals(PuzzleType.NUMBERS, number1000.puzzleType)
        assertEquals(DifficultyTier.HAT_TRICK, number1000.difficulty)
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
    fun numberModeClues_revealExactDigit_inCodeDigit_andRuleOutWrongDigits() {
        val storage = InMemoryGameProgressStorage().apply {
            saveUnlockedLevel(PuzzleType.NUMBERS, 7)
        }
        val viewModel = GameViewModel(storage = storage, startTicker = false)
        viewModel.selectLevel(PuzzleType.NUMBERS, 7)

        // 1. Reveal # tells the exact digit for the selected slot as a hint, without filling or locking it
        viewModel.onBottleTapped(1)
        val beforeReveal = viewModel.uiState.value
        val pinBefore = beforeReveal.clues.pinpointRemaining
        viewModel.usePinpointClue()
        val afterReveal = viewModel.uiState.value
        assertEquals(pinBefore - 1, afterReveal.clues.pinpointRemaining)
        assertEquals(afterReveal.secretDigits[1], afterReveal.revealedSlots[1])
        assertEquals(beforeReveal.currentDigits, afterReveal.currentDigits)
        assertTrue(afterReveal.pinnedIndices.isEmpty())

        // Slot stays editable: player types the revealed digit in themselves
        viewModel.onBottleTapped(1)
        viewModel.setDigitAtSelected(afterReveal.secretDigits[1])
        assertEquals(afterReveal.secretDigits[1], viewModel.uiState.value.currentDigits[1])

        // Swapping is disabled in Number Locks
        val digitsBeforeSwap = viewModel.uiState.value.currentDigits
        viewModel.onDirectSwap(0, 1)
        assertEquals(digitsBeforeSwap, viewModel.uiState.value.currentDigits)

        // 2. In Code immediately reveals a digit present in secretDigits without arming radar
        val inCodeBefore = afterReveal.clues.radarRemaining
        viewModel.toggleRadarClue()
        val afterInCode = viewModel.uiState.value
        assertFalse(afterInCode.clues.radarArmed)
        assertEquals(inCodeBefore - 1, afterInCode.clues.radarRemaining)
        assertEquals(1, afterInCode.revealedCodeDigits.size)
        val (revealedDigit, revealedCount) = afterInCode.revealedCodeDigits.entries.first()
        assertTrue(revealedDigit in afterInCode.secretDigits)
        assertEquals(afterInCode.secretDigits.count { it == revealedDigit }, revealedCount)

        // 3. Rule Out eliminates up to 3 wrong digits not in the secret code
        val ruleOutBefore = afterInCode.clues.smartSwapRemaining
        viewModel.useSmartSwapClue()
        val afterRuleOut = viewModel.uiState.value
        assertEquals(ruleOutBefore - 1, afterRuleOut.clues.smartSwapRemaining)
        assertTrue(afterRuleOut.eliminatedDigits.isNotEmpty())
        assertTrue(afterRuleOut.eliminatedDigits.size <= 3)
        assertTrue(afterRuleOut.eliminatedDigits.all { it !in afterRuleOut.secretDigits })
    }

    @Test
    fun hatTrickLevel1000_requiresThreeConsecutiveRoundWins_onBothSides() {
        val storage = InMemoryGameProgressStorage().apply {
            saveUnlockedLevel(PuzzleType.COLORS, 787)
            saveUnlockedLevel(PuzzleType.NUMBERS, 787)
        }
        val viewModel = GameViewModel(storage = storage, startTicker = false)
        viewModel.toggleSandboxUnlockAll(PuzzleType.COLORS)
        viewModel.selectLevel(PuzzleType.COLORS, 1000)

        assertEquals(PuzzleType.COLORS, viewModel.uiState.value.effectivePuzzleType)
        assertEquals(1, viewModel.uiState.value.hatTrickRound)
        assertEquals(3, viewModel.uiState.value.hatTrickTotalRounds)

        // Solve Color Round 1 -> advances to Round 2 (not level won yet!)
        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertFalse(viewModel.uiState.value.isLevelWon)
        assertEquals(2, viewModel.uiState.value.hatTrickRound)

        // Solve Color Round 2 -> advances to Round 3
        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertFalse(viewModel.uiState.value.isLevelWon)
        assertEquals(3, viewModel.uiState.value.hatTrickRound)

        // Solve Color Round 3 -> wins Color Level 1000 Hat-Trick!
        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertTrue(viewModel.uiState.value.isLevelWon)
        assertTrue(viewModel.uiState.value.earnedStars in 1..3)

        // Now verify Number Level 1000 Hat-Trick also plays 3 consecutive NUMBERS rounds
        viewModel.toggleSandboxUnlockAll(PuzzleType.NUMBERS)
        viewModel.selectLevel(PuzzleType.NUMBERS, 1000)
        assertEquals(PuzzleType.NUMBERS, viewModel.uiState.value.effectivePuzzleType)
        assertEquals(1, viewModel.uiState.value.hatTrickRound)

        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertFalse(viewModel.uiState.value.isLevelWon)
        assertEquals(2, viewModel.uiState.value.hatTrickRound)

        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertFalse(viewModel.uiState.value.isLevelWon)
        assertEquals(3, viewModel.uiState.value.hatTrickRound)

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
    fun numberCode7855_duplicateDigits_exactAndMisplacedScoring_andCampaignSwitchWork() {
        // Secret 7855 vs Guess 5871 -> '8' exact (index 1), '5' & '7' misplaced = 1 exact, 2 misplaced
        val secret = listOf(7, 8, 5, 5)
        assertEquals(1, GameViewModel.countExactDigits(secret, listOf(5, 8, 7, 1)))
        assertEquals(2, GameViewModel.countMisplacedDigits(secret, listOf(5, 8, 7, 1)))
        assertEquals(4, GameViewModel.countExactDigits(secret, listOf(7, 8, 5, 5)))
        assertEquals(0, GameViewModel.countMisplacedDigits(secret, listOf(7, 8, 5, 5)))

        val storage = InMemoryGameProgressStorage().apply {
            saveUnlockedLevel(PuzzleType.NUMBERS, 7)
        }
        val viewModel = GameViewModel(storage = storage, startTicker = false)
        viewModel.selectLevel(PuzzleType.NUMBERS, 7) // Code 7855 (4-digit Number Lock)
        assertEquals(PuzzleType.NUMBERS, viewModel.uiState.value.effectivePuzzleType)
        assertEquals("Code 7855", viewModel.uiState.value.levelSpec.title)

        viewModel.onBottleTapped(0)
        viewModel.setDigitAtSelected(7)
        viewModel.setDigitAtSelected(8)
        viewModel.setDigitAtSelected(5)
        viewModel.setDigitAtSelected(5)
        assertEquals(listOf(7, 8, 5, 5), viewModel.uiState.value.currentDigits)

        viewModel.togglePuzzleTypeMode()
        assertEquals(PuzzleType.COLORS, viewModel.uiState.value.effectivePuzzleType)
        assertEquals(1, viewModel.uiState.value.levelSpec.levelNumber)
    }

    @Test
    fun unlockAllButton_requiresPassingLevel786_independentlyPerSide() {
        // Level 786 is NOT enough; unlockedLevel must be > 786 (i.e. >= 787)
        val storage = InMemoryGameProgressStorage().apply {
            saveUnlockedLevel(PuzzleType.COLORS, 787) // passed 786 on Colors!
            saveUnlockedLevel(PuzzleType.NUMBERS, 786) // still AT 786 on Numbers (not passed yet)
            saveLevelStars(PuzzleType.COLORS, 1, 3)
            saveLevelStars(PuzzleType.NUMBERS, 1, 2)
        }
        val viewModel = GameViewModel(storage = storage, startTicker = false)

        assertTrue(viewModel.uiState.value.canUnlockAllFor(PuzzleType.COLORS))
        assertFalse(viewModel.uiState.value.canUnlockAllFor(PuzzleType.NUMBERS))
        assertEquals(5, viewModel.uiState.value.totalStarsEarned)

        // Unlock All works on COLORS
        viewModel.toggleSandboxUnlockAll(PuzzleType.COLORS)
        assertEquals(true, viewModel.sandboxUnlockByMode.value[PuzzleType.COLORS])
        viewModel.selectLevel(PuzzleType.COLORS, 1000)
        assertEquals(1000, viewModel.uiState.value.levelSpec.levelNumber)

        // Unlock All is STILL blocked on NUMBERS until Level 786 is cleared
        viewModel.toggleSandboxUnlockAll(PuzzleType.NUMBERS)
        assertEquals(false, viewModel.sandboxUnlockByMode.value[PuzzleType.NUMBERS])
        assertTrue(
            viewModel.uiState.value.bannerStatusMessage.orEmpty().contains("786")
        )
        viewModel.selectLevel(PuzzleType.NUMBERS, 1000)
        assertEquals(PuzzleType.NUMBERS, viewModel.uiState.value.effectivePuzzleType)
        assertEquals(786, viewModel.uiState.value.levelSpec.levelNumber)

        // Beat Number Level 786 -> unlocks 787, enabling Unlock All on NUMBERS too!
        solveCurrentRound(viewModel)
        viewModel.checkGuess()
        assertTrue(viewModel.uiState.value.isLevelWon)
        assertEquals(787, viewModel.uiState.value.numberUnlockedLevel)
        assertTrue(viewModel.uiState.value.canUnlockAllFor(PuzzleType.NUMBERS))

        viewModel.toggleSandboxUnlockAll(PuzzleType.NUMBERS)
        assertEquals(true, viewModel.sandboxUnlockByMode.value[PuzzleType.NUMBERS])
        viewModel.selectLevel(PuzzleType.NUMBERS, 1000)
        assertEquals(1000, viewModel.uiState.value.levelSpec.levelNumber)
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

    @Test
    fun dragDropTargetComputation_handlesLeftRightMultiSlotAndSpareDecoy() {
        // 3 slots, 100px wide each -> slot 0 dragged right 70px lands on slot 1, +170px lands on slot 2
        assertEquals(
            1,
            com.example.ui.components.computeDropTargetSlot(
                originSlot = 0,
                slotCount = 3,
                spareCount = 0,
                slotWidthPx = 100f,
                downThresholdPx = 120f,
                dragOffsetX = 70f,
                dragOffsetY = 5f
            )
        )
        assertEquals(
            2,
            com.example.ui.components.computeDropTargetSlot(
                originSlot = 0,
                slotCount = 3,
                spareCount = 0,
                slotWidthPx = 100f,
                downThresholdPx = 120f,
                dragOffsetX = 170f,
                dragOffsetY = -10f
            )
        )
        // Slot 2 dragged left -80px lands on slot 1
        assertEquals(
            1,
            com.example.ui.components.computeDropTargetSlot(
                originSlot = 2,
                slotCount = 3,
                spareCount = 0,
                slotWidthPx = 100f,
                downThresholdPx = 120f,
                dragOffsetX = -80f,
                dragOffsetY = 0f
            )
        )
        // Dragging down past threshold onto spare tray when spareCount > 0 targets slotCount
        assertEquals(
            3,
            com.example.ui.components.computeDropTargetSlot(
                originSlot = 1,
                slotCount = 3,
                spareCount = 1,
                slotWidthPx = 100f,
                downThresholdPx = 120f,
                dragOffsetX = 0f,
                dragOffsetY = 150f
            )
        )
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
