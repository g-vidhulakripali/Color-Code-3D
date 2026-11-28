package com.example

import com.example.model.BottleColor
import com.example.model.GameTheme
import com.example.model.LevelsRepository
import com.example.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    @Test
    fun levelsRepository_has25LevelsWithProgressiveBottleCounts() {
        val levels = LevelsRepository.allLevels
        assertEquals(25, levels.size)

        // Levels 1..5 have 3 objects
        assertTrue((1..5).all { LevelsRepository.getLevel(it).objectCount == 3 })
        // Levels 6..16 have 4 objects
        assertTrue((6..16).all { LevelsRepository.getLevel(it).objectCount == 4 })
        // Levels 17..25 have 5 objects
        assertTrue((17..25).all { LevelsRepository.getLevel(it).objectCount == 5 })
    }

    @Test
    fun initialState_startsAtLevel1With3DistinctBottles_andNotSolved() {
        val viewModel = GameViewModel()
        val state = viewModel.uiState.value

        assertEquals(1, state.levelSpec.levelNumber)
        assertEquals(3, state.secretOrder.size)
        assertEquals(3, state.currentOrder.size)
        assertEquals(state.secretOrder.toSet(), state.currentOrder.toSet())
        assertNotEquals(state.secretOrder, state.currentOrder)
        assertEquals(0, state.checksUsed)
        assertFalse(state.isGameOver)
    }

    @Test
    fun directDragSwap_andTapSwap_andUndo_workCorrectly() {
        val viewModel = GameViewModel()
        val initialOrder = viewModel.uiState.value.currentOrder

        // Direct drag swap between slot 0 and slot 2
        viewModel.onDirectSwap(0, 2)
        val afterDrag = viewModel.uiState.value
        assertEquals(initialOrder[0], afterDrag.currentOrder[2])
        assertEquals(initialOrder[2], afterDrag.currentOrder[0])
        assertTrue(afterDrag.hasSwappedThisCheck)

        // Undo restores original order
        viewModel.undoSwap()
        assertEquals(initialOrder, viewModel.uiState.value.currentOrder)
        assertFalse(viewModel.uiState.value.hasSwappedThisCheck)

        // Tap-to-swap between slot 1 and slot 2
        viewModel.onBottleTapped(1)
        assertEquals(1, viewModel.uiState.value.selectedIndex)
        viewModel.onBottleTapped(2)
        assertNull(viewModel.uiState.value.selectedIndex)
        assertEquals(initialOrder[1], viewModel.uiState.value.currentOrder[2])
        assertEquals(initialOrder[2], viewModel.uiState.value.currentOrder[1])
    }

    @Test
    fun checkGuess_recordsHistory_andUnlocksNextLevelOnWin() {
        val viewModel = GameViewModel()
        val state = viewModel.uiState.value
        val secret = state.secretOrder

        // Solve the 3-item puzzle via direct swaps
        for (i in secret.indices) {
            val currentIdx = viewModel.uiState.value.currentOrder.indexOf(secret[i])
            if (currentIdx != i) {
                viewModel.onDirectSwap(i, currentIdx)
            }
        }

        viewModel.checkGuess()
        val afterWin = viewModel.uiState.value

        assertTrue(afterWin.isLevelWon)
        assertFalse(afterWin.isLevelFailed)
        assertEquals(3, afterWin.lastMatchCount)
        assertEquals(1, afterWin.turnHistory.size)
        assertEquals(3, afterWin.earnedStars)
        assertEquals(2, afterWin.unlockedLevel)

        viewModel.nextLevel()
        assertEquals(2, viewModel.uiState.value.levelSpec.levelNumber)
    }

    @Test
    fun themeSelection_updatesState() {
        val viewModel = GameViewModel()
        viewModel.selectTheme(GameTheme.CYBER_LAB)
        assertEquals(GameTheme.CYBER_LAB, viewModel.uiState.value.selectedTheme)
    }
}
