package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.model.BottleColor
import com.example.model.GameProgressStorage
import com.example.model.GameState
import com.example.model.GameTheme
import com.example.model.InMemoryGameProgressStorage
import com.example.model.LevelSpec
import com.example.model.LevelsRepository
import com.example.model.TurnHistoryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel(
    private val storage: GameProgressStorage = InMemoryGameProgressStorage()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        createStateForLevel(
            levelSpec = LevelsRepository.getLevel(storage.getUnlockedLevel()),
            unlockedLevel = storage.getUnlockedLevel(),
            levelStars = storage.getLevelStars(),
            selectedTheme = storage.getSelectedTheme()
        )
    )
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    fun selectLevel(levelNumber: Int) {
        val current = _uiState.value
        val maxUnlocked = current.unlockedLevel
        val targetLevel = levelNumber.coerceIn(1, maxUnlocked)
        val spec = LevelsRepository.getLevel(targetLevel)
        _uiState.value = createStateForLevel(
            levelSpec = spec,
            unlockedLevel = current.unlockedLevel,
            levelStars = current.levelStars,
            selectedTheme = current.selectedTheme
        )
    }

    fun retryLevel() {
        val current = _uiState.value
        _uiState.value = createStateForLevel(
            levelSpec = current.levelSpec,
            unlockedLevel = current.unlockedLevel,
            levelStars = current.levelStars,
            selectedTheme = current.selectedTheme
        )
    }

    fun nextLevel() {
        val current = _uiState.value
        val nextNum = (current.levelSpec.levelNumber + 1)
            .coerceAtMost(LevelsRepository.allLevels.size)
        val spec = LevelsRepository.getLevel(nextNum)
        _uiState.value = createStateForLevel(
            levelSpec = spec,
            unlockedLevel = current.unlockedLevel,
            levelStars = current.levelStars,
            selectedTheme = current.selectedTheme
        )
    }

    fun selectTheme(theme: GameTheme) {
        storage.saveSelectedTheme(theme)
        _uiState.update { it.copy(selectedTheme = theme) }
    }

    fun onBottleTapped(index: Int) {
        val state = _uiState.value
        if (state.isGameOver) return
        if (index !in state.currentOrder.indices) return

        // If 1-swap-per-check is active and already swapped, tapping either swapped item undoes it for easy recovery
        if (state.levelSpec.enforceOneSwapPerCheck && state.hasSwappedThisCheck) {
            val swapped = state.lastSwapIndices
            if (swapped != null && (index == swapped.first || index == swapped.second)) {
                undoSwap()
            }
            return
        }

        val selected = state.selectedIndex
        when {
            selected == null -> {
                _uiState.update { it.copy(selectedIndex = index) }
            }
            selected == index -> {
                _uiState.update { it.copy(selectedIndex = null) }
            }
            else -> {
                performSwap(selected, index)
            }
        }
    }

    fun onDirectSwap(fromIndex: Int, toIndex: Int) {
        val state = _uiState.value
        if (state.isGameOver) return
        if (fromIndex == toIndex) return
        if (fromIndex !in state.currentOrder.indices || toIndex !in state.currentOrder.indices) return

        if (state.levelSpec.enforceOneSwapPerCheck && state.hasSwappedThisCheck) {
            // Dragging the exact swapped pair back acts as a natural gesture undo
            val swapped = state.lastSwapIndices
            if (swapped != null &&
                ((fromIndex == swapped.first && toIndex == swapped.second) ||
                    (fromIndex == swapped.second && toIndex == swapped.first))
            ) {
                undoSwap()
            }
            return
        }

        performSwap(fromIndex, toIndex)
    }

    private fun performSwap(first: Int, second: Int) {
        _uiState.update { state ->
            val updatedOrder = state.currentOrder.toMutableList().apply {
                val temp = this[first]
                this[first] = this[second]
                this[second] = temp
            }
            state.copy(
                currentOrder = updatedOrder,
                selectedIndex = null,
                hasSwappedThisCheck = true,
                lastSwapIndices = first to second,
                preSwapOrder = state.currentOrder
            )
        }
    }

    fun undoSwap() {
        _uiState.update { state ->
            val previousOrder = state.preSwapOrder
            if (state.isGameOver || previousOrder == null) {
                state
            } else {
                state.copy(
                    currentOrder = previousOrder,
                    selectedIndex = null,
                    hasSwappedThisCheck = false,
                    lastSwapIndices = null,
                    preSwapOrder = null
                )
            }
        }
    }

    fun checkGuess() {
        _uiState.update { state ->
            if (state.isGameOver) return@update state
            if (state.levelSpec.enforceOneSwapPerCheck && !state.hasSwappedThisCheck) return@update state

            val matches = countExactMatches(state.secretOrder, state.currentOrder)
            val newChecksUsed = state.checksUsed + 1
            val entry = TurnHistoryEntry(
                attemptNumber = newChecksUsed,
                guessedOrder = state.currentOrder,
                matchCount = matches
            )
            val updatedHistory = listOf(entry) + state.turnHistory
            val isWin = matches == state.secretOrder.size
            val isFailed = !isWin && newChecksUsed >= state.levelSpec.maxChecks

            if (isWin) {
                val stars = calculateStars(newChecksUsed, state.levelSpec.maxChecks)
                val nextUnlocked = maxOf(
                    state.unlockedLevel,
                    (state.levelSpec.levelNumber + 1).coerceAtMost(LevelsRepository.allLevels.size)
                )
                storage.saveUnlockedLevel(nextUnlocked)
                storage.saveLevelStars(state.levelSpec.levelNumber, stars)
                val updatedStars = state.levelStars.toMutableMap().apply {
                    val prev = this[state.levelSpec.levelNumber] ?: 0
                    if (stars > prev) this[state.levelSpec.levelNumber] = stars
                }

                state.copy(
                    selectedIndex = null,
                    hasSwappedThisCheck = false,
                    lastSwapIndices = null,
                    preSwapOrder = null,
                    lastMatchCount = matches,
                    checksUsed = newChecksUsed,
                    turnHistory = updatedHistory,
                    isLevelWon = true,
                    isLevelFailed = false,
                    earnedStars = stars,
                    unlockedLevel = nextUnlocked,
                    levelStars = updatedStars,
                    checkSequenceVersion = state.checkSequenceVersion + 1
                )
            } else {
                state.copy(
                    selectedIndex = null,
                    hasSwappedThisCheck = false,
                    lastSwapIndices = null,
                    preSwapOrder = null,
                    lastMatchCount = matches,
                    checksUsed = newChecksUsed,
                    turnHistory = updatedHistory,
                    isLevelWon = false,
                    isLevelFailed = isFailed,
                    checkSequenceVersion = state.checkSequenceVersion + 1
                )
            }
        }
    }

    private fun createStateForLevel(
        levelSpec: LevelSpec,
        unlockedLevel: Int,
        levelStars: Map<Int, Int>,
        selectedTheme: GameTheme
    ): GameState {
        // Choose objectCount distinct colors from the 5-color palette
        val palette = BottleColor.entries.shuffled().take(levelSpec.objectCount)
        val secret = palette.shuffled()
        var starting: List<BottleColor>
        do {
            starting = secret.shuffled()
            val matches = countExactMatches(secret, starting)
            val validStart = if (levelSpec.guaranteeZeroInitialMatches) {
                matches == 0
            } else {
                matches < secret.size
            }
        } while (!validStart)

        return GameState(
            levelSpec = levelSpec,
            secretOrder = secret,
            currentOrder = starting,
            selectedIndex = null,
            hasSwappedThisCheck = false,
            lastSwapIndices = null,
            preSwapOrder = null,
            lastMatchCount = null,
            checksUsed = 0,
            turnHistory = emptyList(),
            isLevelWon = false,
            isLevelFailed = false,
            earnedStars = 0,
            unlockedLevel = unlockedLevel,
            levelStars = levelStars,
            selectedTheme = selectedTheme,
            checkSequenceVersion = 0
        )
    }

    companion object {
        fun countExactMatches(secret: List<BottleColor>, guess: List<BottleColor>): Int {
            if (secret.size != guess.size) return 0
            return secret.indices.count { index -> secret[index] == guess[index] }
        }

        fun calculateStars(checksUsed: Int, maxChecks: Int): Int {
            val remaining = maxChecks - checksUsed
            return when {
                checksUsed <= 2 || remaining >= (maxChecks / 2) -> 3
                remaining >= 1 -> 2
                else -> 1
            }
        }

        fun provideFactory(storage: GameProgressStorage): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GameViewModel(storage) as T
                }
            }
    }
}
