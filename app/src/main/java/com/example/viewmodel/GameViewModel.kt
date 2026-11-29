package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.UserProgressDocument
import com.example.data.UserProgressRepository
import com.example.model.BottleColor
import com.example.model.ClueHelpersState
import com.example.model.DifficultyTier
import com.example.model.GameProgressStorage
import com.example.model.GameState
import com.example.model.GameTheme
import com.example.model.InMemoryGameProgressStorage
import com.example.model.LevelSpec
import com.example.model.LevelsRepository
import com.example.model.PuzzleType
import com.example.model.SlotClueStatus
import com.example.model.TurnHistoryEntry
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface CloudSyncStatus {
    data object Idle : CloudSyncStatus
    data object Syncing : CloudSyncStatus
    data object Synced : CloudSyncStatus
    data class Error(val message: String) : CloudSyncStatus
}

data class HeartRegenSnapshot(
    val hearts: Int,
    val nextHeartAtMillis: Long,
    val secondsUntilNextHeart: Long
)

class GameViewModel(
    private val storage: GameProgressStorage = InMemoryGameProgressStorage(),
    private val progressRepository: UserProgressRepository? = null,
    private val currentUserId: String? = null,
    private val userDisplayName: String? = null,
    private val clockMillis: () -> Long = { System.currentTimeMillis() },
    private val startTicker: Boolean = true
) : ViewModel() {

    private val initialHeartSnapshot = computeRegeneratedHearts(
        currentHearts = storage.getHearts(),
        nextHeartAtMillis = storage.getNextHeartAtMillis(),
        nowMillis = clockMillis()
    )

    private val initialMode = storage.getActivePuzzleType()

    private val _uiState = MutableStateFlow(
        createStateForLevel(
            levelSpec = LevelsRepository.getLevel(
                puzzleType = initialMode,
                levelNumber = storage.getUnlockedLevel(initialMode)
            ),
            hatTrickRound = 1,
            colorUnlockedLevel = storage.getUnlockedLevel(PuzzleType.COLORS),
            numberUnlockedLevel = storage.getUnlockedLevel(PuzzleType.NUMBERS),
            colorLevelStars = storage.getLevelStars(PuzzleType.COLORS),
            numberLevelStars = storage.getLevelStars(PuzzleType.NUMBERS),
            selectedTheme = storage.getSelectedTheme(),
            hearts = initialHeartSnapshot.hearts,
            nextHeartAtMillis = initialHeartSnapshot.nextHeartAtMillis,
            secondsUntilNextHeart = initialHeartSnapshot.secondsUntilNextHeart
        )
    )
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    private val _sandboxUnlockByMode = MutableStateFlow(
        mapOf(
            PuzzleType.COLORS to false,
            PuzzleType.NUMBERS to false
        )
    )
    val sandboxUnlockByMode: StateFlow<Map<PuzzleType, Boolean>> = _sandboxUnlockByMode.asStateFlow()

    private val _cloudSyncStatus = MutableStateFlow<CloudSyncStatus>(CloudSyncStatus.Idle)
    val cloudSyncStatus: StateFlow<CloudSyncStatus> = _cloudSyncStatus.asStateFlow()

    private var hasAppliedInitialCloudState = false

    init {
        if (initialHeartSnapshot.hearts != storage.getHearts() ||
            initialHeartSnapshot.nextHeartAtMillis != storage.getNextHeartAtMillis()
        ) {
            storage.saveHearts(initialHeartSnapshot.hearts)
            storage.saveNextHeartAtMillis(initialHeartSnapshot.nextHeartAtMillis)
        }
        if (startTicker) {
            viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    refreshHearts()
                }
            }
        }
        val repo = progressRepository
        val uid = currentUserId
        if (repo != null && !uid.isNullOrBlank()) {
            observeCloudProgress(repo, uid)
        }
    }

    private fun observeCloudProgress(repo: UserProgressRepository, uid: String) {
        viewModelScope.launch {
            _cloudSyncStatus.value = CloudSyncStatus.Syncing
            repo.observeUserProgress(uid)
                .map<UserProgressDocument?, CloudSnapshotResult> { doc ->
                    CloudSnapshotResult.Success(doc)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w("GameViewModel", "Failed to observe cloud progress", rootError)
                    emit(CloudSnapshotResult.Failure(rootError.localizedMessage ?: "Cloud sync unavailable"))
                }
                .collect { result ->
                    when (result) {
                        is CloudSnapshotResult.Failure -> {
                            _cloudSyncStatus.value = CloudSyncStatus.Error(result.message)
                        }
                        is CloudSnapshotResult.Success -> {
                            val remote = result.doc
                            if (remote == null) {
                                // First sign-in for this user: seed cloud profile once
                                syncCurrentProgressToCloud()
                            } else {
                                applyRemoteProgress(remote)
                                _cloudSyncStatus.value = CloudSyncStatus.Synced
                            }
                        }
                    }
                }
        }
    }

    private fun applyRemoteProgress(remote: UserProgressDocument) {
        val remoteColorUnlocked = remote.unlockedLevel.toInt().coerceIn(1, LevelsRepository.LEVELS_PER_SIDE)
        val remoteNumberUnlocked = remote.numberUnlockedLevel.toInt().coerceIn(1, LevelsRepository.LEVELS_PER_SIDE)
        val remoteColorStars = remote.toColorLevelStarsIntMap()
        val remoteNumberStars = remote.toNumberLevelStarsIntMap()
        val remoteMode = remote.toPuzzleType()
        val remoteTheme = remote.toGameTheme()

        val now = clockMillis()
        val current = _uiState.value
        val mergedColorUnlocked = maxOf(current.colorUnlockedLevel, remoteColorUnlocked)
        val mergedNumberUnlocked = maxOf(current.numberUnlockedLevel, remoteNumberUnlocked)
        val mergedColorStars = mergeStarsMaps(current.colorLevelStars, remoteColorStars)
        val mergedNumberStars = mergeStarsMaps(current.numberLevelStars, remoteNumberStars)

        val effectiveHeartsSnapshot = if (!hasAppliedInitialCloudState) {
            computeRegeneratedHearts(
                currentHearts = remote.hearts.toInt().coerceIn(0, GameState.MAX_HEARTS),
                nextHeartAtMillis = remote.nextHeartAtMillis.coerceAtLeast(0L),
                nowMillis = now
            )
        } else {
            computeRegeneratedHearts(
                currentHearts = current.hearts,
                nextHeartAtMillis = current.nextHeartAtMillis,
                nowMillis = now
            )
        }

        storage.saveUnlockedLevel(PuzzleType.COLORS, mergedColorUnlocked)
        storage.saveUnlockedLevel(PuzzleType.NUMBERS, mergedNumberUnlocked)
        mergedColorStars.forEach { (lvl, star) -> storage.saveLevelStars(PuzzleType.COLORS, lvl, star) }
        mergedNumberStars.forEach { (lvl, star) -> storage.saveLevelStars(PuzzleType.NUMBERS, lvl, star) }
        storage.saveSelectedTheme(remoteTheme)
        storage.saveHearts(effectiveHeartsSnapshot.hearts)
        storage.saveNextHeartAtMillis(effectiveHeartsSnapshot.nextHeartAtMillis)

        val remoteTargetUnlocked = if (remoteMode == PuzzleType.NUMBERS) mergedNumberUnlocked else mergedColorUnlocked
        val shouldJumpToCloudLevel = !hasAppliedInitialCloudState &&
            current.checksUsed == 0 &&
            current.turnHistory.isEmpty() &&
            !current.isGameOver &&
            (remoteMode != current.effectivePuzzleType || remoteTargetUnlocked != current.levelSpec.levelNumber)
        hasAppliedInitialCloudState = true

        if (shouldJumpToCloudLevel) {
            storage.saveActivePuzzleType(remoteMode)
            _uiState.value = createStateForLevel(
                levelSpec = LevelsRepository.getLevel(remoteMode, remoteTargetUnlocked),
                hatTrickRound = 1,
                colorUnlockedLevel = mergedColorUnlocked,
                numberUnlockedLevel = mergedNumberUnlocked,
                colorLevelStars = mergedColorStars,
                numberLevelStars = mergedNumberStars,
                selectedTheme = remoteTheme,
                hearts = effectiveHeartsSnapshot.hearts,
                nextHeartAtMillis = effectiveHeartsSnapshot.nextHeartAtMillis,
                secondsUntilNextHeart = effectiveHeartsSnapshot.secondsUntilNextHeart
            )
        } else {
            _uiState.update { state ->
                state.copy(
                    colorUnlockedLevel = mergedColorUnlocked,
                    numberUnlockedLevel = mergedNumberUnlocked,
                    colorLevelStars = mergedColorStars,
                    numberLevelStars = mergedNumberStars,
                    selectedTheme = remoteTheme,
                    hearts = effectiveHeartsSnapshot.hearts,
                    nextHeartAtMillis = effectiveHeartsSnapshot.nextHeartAtMillis,
                    secondsUntilNextHeart = effectiveHeartsSnapshot.secondsUntilNextHeart,
                    showOutOfHeartsDialog = if (effectiveHeartsSnapshot.hearts > 0) false else state.showOutOfHeartsDialog
                )
            }
        }
    }

    private fun mergeStarsMaps(local: Map<Int, Int>, remote: Map<Int, Int>): Map<Int, Int> {
        return local.toMutableMap().apply {
            remote.forEach { (lvl, star) ->
                val prev = this[lvl] ?: 0
                if (star > prev) this[lvl] = star
            }
        }
    }

    private fun syncCurrentProgressToCloud() {
        val repo = progressRepository ?: return
        val uid = currentUserId?.takeIf { it.isNotBlank() } ?: return
        val snapshotState = _uiState.value
        viewModelScope.launch {
            _cloudSyncStatus.value = CloudSyncStatus.Syncing
            val result = repo.syncProgress(
                userId = uid,
                displayName = userDisplayName,
                colorUnlockedLevel = snapshotState.colorUnlockedLevel,
                colorLevelStars = snapshotState.colorLevelStars,
                numberUnlockedLevel = snapshotState.numberUnlockedLevel,
                numberLevelStars = snapshotState.numberLevelStars,
                activeMode = snapshotState.effectivePuzzleType,
                selectedTheme = snapshotState.selectedTheme,
                hearts = snapshotState.hearts,
                nextHeartAtMillis = snapshotState.nextHeartAtMillis
            )
            _cloudSyncStatus.value = result.fold(
                onSuccess = { CloudSyncStatus.Synced },
                onFailure = { CloudSyncStatus.Error(it.localizedMessage ?: "Failed to save cloud progress") }
            )
        }
    }

    private sealed interface CloudSnapshotResult {
        data class Success(val doc: UserProgressDocument?) : CloudSnapshotResult
        data class Failure(val message: String) : CloudSnapshotResult
    }

    fun refreshHearts(): HeartRegenSnapshot {
        val now = clockMillis()
        val current = _uiState.value
        val regen = computeRegeneratedHearts(
            currentHearts = current.hearts,
            nextHeartAtMillis = current.nextHeartAtMillis,
            nowMillis = now
        )
        val heartsChanged = regen.hearts != current.hearts
        val timerChanged = regen.nextHeartAtMillis != current.nextHeartAtMillis
        if (heartsChanged || timerChanged) {
            storage.saveHearts(regen.hearts)
            storage.saveNextHeartAtMillis(regen.nextHeartAtMillis)
        }
        val regainedFromZero = current.hearts == 0 && regen.hearts > 0
        _uiState.update { state ->
            state.copy(
                hearts = regen.hearts,
                nextHeartAtMillis = regen.nextHeartAtMillis,
                secondsUntilNextHeart = regen.secondsUntilNextHeart,
                showOutOfHeartsDialog = if (regen.hearts > 0) false else state.showOutOfHeartsDialog,
                bannerStatusMessage = if (regainedFromZero) {
                    "Heart restored! Ready to play!"
                } else {
                    state.bannerStatusMessage
                }
            )
        }
        if (heartsChanged) {
            syncCurrentProgressToCloud()
        }
        return regen
    }

    fun dismissOutOfHeartsDialog() {
        _uiState.update { it.copy(showOutOfHeartsDialog = false) }
    }

    fun toggleSandboxUnlockAll(puzzleType: PuzzleType = _uiState.value.effectivePuzzleType) {
        val current = _uiState.value
        if (!current.canUnlockAllFor(puzzleType)) {
            val modeName = if (puzzleType == PuzzleType.NUMBERS) "Number Locks" else "Color Bottles"
            _uiState.update {
                it.copy(bannerStatusMessage = "Pass Level ${LevelsRepository.UNLOCK_ALL_THRESHOLD} in $modeName to unlock all 1,000!")
            }
            return
        }
        _sandboxUnlockByMode.update { map ->
            val currentFlag = map[puzzleType] == true
            map + (puzzleType to !currentFlag)
        }
    }

    fun switchCampaignMode(targetType: PuzzleType) {
        val heartsNow = refreshHearts()
        if (heartsNow.hearts <= 0) {
            _uiState.update { it.copy(showOutOfHeartsDialog = true) }
            return
        }
        val current = _uiState.value
        if (current.effectivePuzzleType == targetType) return
        val unlockedTarget = current.unlockedLevelFor(targetType)
        storage.saveActivePuzzleType(targetType)
        _uiState.value = createStateForLevel(
            levelSpec = LevelsRepository.getLevel(targetType, unlockedTarget),
            hatTrickRound = 1,
            colorUnlockedLevel = current.colorUnlockedLevel,
            numberUnlockedLevel = current.numberUnlockedLevel,
            colorLevelStars = current.colorLevelStars,
            numberLevelStars = current.numberLevelStars,
            selectedTheme = current.selectedTheme,
            hearts = heartsNow.hearts,
            nextHeartAtMillis = heartsNow.nextHeartAtMillis,
            secondsUntilNextHeart = heartsNow.secondsUntilNextHeart
        )
        syncCurrentProgressToCloud()
    }

    fun togglePuzzleTypeMode() {
        val nextType = if (_uiState.value.effectivePuzzleType == PuzzleType.COLORS) {
            PuzzleType.NUMBERS
        } else {
            PuzzleType.COLORS
        }
        switchCampaignMode(nextType)
    }

    fun selectLevel(levelNumber: Int) {
        selectLevel(_uiState.value.effectivePuzzleType, levelNumber)
    }

    fun selectLevel(puzzleType: PuzzleType, levelNumber: Int) {
        val heartsNow = refreshHearts()
        if (heartsNow.hearts <= 0) {
            _uiState.update { it.copy(showOutOfHeartsDialog = true) }
            return
        }
        val current = _uiState.value
        val canSandbox = current.canUnlockAllFor(puzzleType) &&
            (_sandboxUnlockByMode.value[puzzleType] == true)
        val maxAllowed = if (canSandbox) {
            LevelsRepository.LEVELS_PER_SIDE
        } else {
            current.unlockedLevelFor(puzzleType)
        }
        val targetLevel = levelNumber.coerceIn(1, maxAllowed)
        val spec = LevelsRepository.getLevel(puzzleType, targetLevel)
        storage.saveActivePuzzleType(puzzleType)
        _uiState.value = createStateForLevel(
            levelSpec = spec,
            hatTrickRound = 1,
            colorUnlockedLevel = current.colorUnlockedLevel,
            numberUnlockedLevel = current.numberUnlockedLevel,
            colorLevelStars = current.colorLevelStars,
            numberLevelStars = current.numberLevelStars,
            selectedTheme = current.selectedTheme,
            hearts = heartsNow.hearts,
            nextHeartAtMillis = heartsNow.nextHeartAtMillis,
            secondsUntilNextHeart = heartsNow.secondsUntilNextHeart
        )
        syncCurrentProgressToCloud()
    }

    fun retryLevel() {
        val heartsNow = refreshHearts()
        if (heartsNow.hearts <= 0) {
            _uiState.update { it.copy(showOutOfHeartsDialog = true) }
            return
        }
        val current = _uiState.value
        _uiState.value = createStateForLevel(
            levelSpec = current.levelSpec,
            hatTrickRound = 1,
            colorUnlockedLevel = current.colorUnlockedLevel,
            numberUnlockedLevel = current.numberUnlockedLevel,
            colorLevelStars = current.colorLevelStars,
            numberLevelStars = current.numberLevelStars,
            selectedTheme = current.selectedTheme,
            hearts = heartsNow.hearts,
            nextHeartAtMillis = heartsNow.nextHeartAtMillis,
            secondsUntilNextHeart = heartsNow.secondsUntilNextHeart
        )
    }

    fun nextLevel() {
        val heartsNow = refreshHearts()
        if (heartsNow.hearts <= 0) {
            _uiState.update { it.copy(showOutOfHeartsDialog = true) }
            return
        }
        val current = _uiState.value
        val mode = current.effectivePuzzleType
        val nextNum = (current.levelSpec.levelNumber + 1)
            .coerceAtMost(LevelsRepository.LEVELS_PER_SIDE)
        val spec = LevelsRepository.getLevel(mode, nextNum)
        _uiState.value = createStateForLevel(
            levelSpec = spec,
            hatTrickRound = 1,
            colorUnlockedLevel = current.colorUnlockedLevel,
            numberUnlockedLevel = current.numberUnlockedLevel,
            colorLevelStars = current.colorLevelStars,
            numberLevelStars = current.numberLevelStars,
            selectedTheme = current.selectedTheme,
            hearts = heartsNow.hearts,
            nextHeartAtMillis = heartsNow.nextHeartAtMillis,
            secondsUntilNextHeart = heartsNow.secondsUntilNextHeart
        )
    }

    fun selectTheme(theme: GameTheme) {
        storage.saveSelectedTheme(theme)
        _uiState.update { it.copy(selectedTheme = theme) }
        syncCurrentProgressToCloud()
    }

    fun setDigitAtSelected(digit: Int) {
        val state = _uiState.value
        if (state.isGameOver || state.effectivePuzzleType != PuzzleType.NUMBERS) return
        if (digit !in 0..9) return

        val targetSlot = state.selectedIndex
            ?.takeIf { it in state.currentDigits.indices && it !in state.pinnedIndices }
            ?: state.currentDigits.indices.firstOrNull { it !in state.pinnedIndices }
            ?: return

        val updatedDigits = state.currentDigits.toMutableList().apply {
            this[targetSlot] = digit
        }
        val nextUnpinned = ((targetSlot + 1) until state.currentDigits.size)
            .firstOrNull { it !in state.pinnedIndices }
            ?: state.currentDigits.indices.firstOrNull { it !in state.pinnedIndices }

        _uiState.update {
            it.copy(
                currentDigits = updatedDigits,
                preSwapShelfOrder = state.currentOrder,
                preSwapSpareOrder = state.spareOrder,
                preSwapDigits = state.currentDigits,
                selectedIndex = nextUnpinned,
                hasSwappedThisCheck = true,
                slotClues = state.slotClues - targetSlot,
                bannerStatusMessage = null
            )
        }
    }

    fun onBottleTapped(unifiedIndex: Int) {
        val state = _uiState.value
        if (state.isGameOver) return
        val totalSlots = state.currentOrder.size + state.spareOrder.size
        if (unifiedIndex !in 0 until totalSlots) return

        if (state.clues.radarArmed && unifiedIndex in state.currentOrder.indices) {
            performRadarScanOnSlot(unifiedIndex)
            return
        }

        if (unifiedIndex in state.pinnedIndices) {
            _uiState.update { it.copy(bannerStatusMessage = "Slot ${unifiedIndex + 1} is Pinpoint locked!") }
            return
        }

        // In NUMBERS mode, tapping a shelf slot selects it for quick 0-9 digit entry!
        if (state.effectivePuzzleType == PuzzleType.NUMBERS && unifiedIndex in state.currentDigits.indices) {
            _uiState.update {
                it.copy(
                    selectedIndex = unifiedIndex,
                    bannerStatusMessage = "Tap a digit (0–9) to set slot ${unifiedIndex + 1}, or drag to swap"
                )
            }
            return
        }

        if (state.activeRoundSpec.enforceOneSwapPerCheck && state.hasSwappedThisCheck) {
            val swapped = state.lastSwapIndices
            if (swapped != null && (unifiedIndex == swapped.first || unifiedIndex == swapped.second)) {
                undoSwap()
            } else {
                _uiState.update { it.copy(bannerStatusMessage = "1 swap locked — tap CHECK or Undo") }
            }
            return
        }

        val selected = state.selectedIndex
        when {
            selected == null -> {
                _uiState.update { it.copy(selectedIndex = unifiedIndex, bannerStatusMessage = null) }
            }
            selected == unifiedIndex -> {
                _uiState.update { it.copy(selectedIndex = null) }
            }
            else -> {
                performSwap(selected, unifiedIndex)
            }
        }
    }

    fun onDirectSwap(fromUnifiedIndex: Int, toUnifiedIndex: Int) {
        val state = _uiState.value
        if (state.isGameOver) return
        if (fromUnifiedIndex == toUnifiedIndex) return
        val totalSlots = state.currentOrder.size + state.spareOrder.size
        if (fromUnifiedIndex !in 0 until totalSlots || toUnifiedIndex !in 0 until totalSlots) return

        if (fromUnifiedIndex in state.pinnedIndices || toUnifiedIndex in state.pinnedIndices) {
            _uiState.update { it.copy(bannerStatusMessage = "Pinned slots stay locked in place!") }
            return
        }

        if (state.activeRoundSpec.enforceOneSwapPerCheck && state.hasSwappedThisCheck) {
            val swapped = state.lastSwapIndices
            if (swapped != null &&
                ((fromUnifiedIndex == swapped.first && toUnifiedIndex == swapped.second) ||
                    (fromUnifiedIndex == swapped.second && toUnifiedIndex == swapped.first))
            ) {
                undoSwap()
            } else {
                _uiState.update { it.copy(bannerStatusMessage = "1 swap locked — tap CHECK or Undo") }
            }
            return
        }

        performSwap(fromUnifiedIndex, toUnifiedIndex)
    }

    private fun performSwap(first: Int, second: Int) {
        _uiState.update { state ->
            val shelfSize = state.currentOrder.size
            val combined = (state.currentOrder + state.spareOrder).toMutableList()
            val temp = combined[first]
            combined[first] = combined[second]
            combined[second] = temp

            val newShelf = combined.take(shelfSize)
            val newSpare = combined.drop(shelfSize)

            val newDigits = if (state.effectivePuzzleType == PuzzleType.NUMBERS &&
                first in state.currentDigits.indices && second in state.currentDigits.indices
            ) {
                state.currentDigits.toMutableList().apply {
                    val d = this[first]
                    this[first] = this[second]
                    this[second] = d
                }
            } else {
                state.currentDigits
            }

            val updatedClues = state.slotClues.toMutableMap().apply {
                if (first !in state.pinnedIndices) remove(first)
                if (second !in state.pinnedIndices) remove(second)
            }

            state.copy(
                currentOrder = newShelf,
                spareOrder = newSpare,
                currentDigits = newDigits,
                selectedIndex = if (state.effectivePuzzleType == PuzzleType.NUMBERS) second else null,
                hasSwappedThisCheck = true,
                lastSwapIndices = first to second,
                preSwapShelfOrder = state.currentOrder,
                preSwapSpareOrder = state.spareOrder,
                preSwapDigits = state.currentDigits,
                slotClues = updatedClues,
                bannerStatusMessage = null
            )
        }
    }

    fun undoSwap() {
        _uiState.update { state ->
            val prevShelf = state.preSwapShelfOrder
            val prevSpare = state.preSwapSpareOrder
            if (state.isGameOver || prevShelf == null || prevSpare == null) {
                state
            } else {
                state.copy(
                    currentOrder = prevShelf,
                    spareOrder = prevSpare,
                    currentDigits = state.preSwapDigits ?: state.currentDigits,
                    selectedIndex = if (state.effectivePuzzleType == PuzzleType.NUMBERS) 0 else null,
                    hasSwappedThisCheck = false,
                    lastSwapIndices = null,
                    preSwapShelfOrder = null,
                    preSwapSpareOrder = null,
                    preSwapDigits = null,
                    bannerStatusMessage = null
                )
            }
        }
    }

    fun usePinpointClue() {
        _uiState.update { state ->
            if (state.isGameOver || state.clues.pinpointRemaining <= 0) return@update state

            if (state.effectivePuzzleType == PuzzleType.NUMBERS) {
                val targetIdx = state.selectedIndex
                    ?.takeIf { idx ->
                        idx in state.currentDigits.indices &&
                            idx !in state.pinnedIndices &&
                            state.currentDigits[idx] != state.secretDigits[idx]
                    }
                    ?: state.currentDigits.indices.firstOrNull { idx ->
                        idx !in state.pinnedIndices && state.currentDigits[idx] != state.secretDigits[idx]
                    }
                    ?: state.currentDigits.indices.firstOrNull { it !in state.pinnedIndices }
                    ?: return@update state

                val exactDigit = state.secretDigits[targetIdx]
                val updatedDigits = state.currentDigits.toMutableList().apply {
                    this[targetIdx] = exactDigit
                }
                val newPinned = state.pinnedIndices + targetIdx
                val nextUnpinned = ((targetIdx + 1) until updatedDigits.size)
                    .firstOrNull { it !in newPinned }
                    ?: updatedDigits.indices.firstOrNull { it !in newPinned }

                return@update state.copy(
                    currentDigits = updatedDigits,
                    selectedIndex = nextUnpinned,
                    pinnedIndices = newPinned,
                    slotClues = state.slotClues + (targetIdx to SlotClueStatus.EXACT),
                    clues = state.clues.copy(
                        pinpointRemaining = state.clues.pinpointRemaining - 1,
                        radarArmed = false
                    ),
                    preSwapShelfOrder = null,
                    preSwapSpareOrder = null,
                    preSwapDigits = null,
                    bannerStatusMessage = "Clue: Slot ${targetIdx + 1} is $exactDigit (locked)!"
                )
            }

            val unpinnedMismatches = state.currentOrder.indices.filter { idx ->
                idx !in state.pinnedIndices && state.currentOrder[idx] != state.secretOrder[idx]
            }
            val targetIdx = unpinnedMismatches.firstOrNull()
                ?: state.currentOrder.indices.firstOrNull { it !in state.pinnedIndices }
                ?: return@update state

            val targetColor = state.secretOrder[targetIdx]
            val combined = (state.currentOrder + state.spareOrder).toMutableList()
            val sourceIdx = combined.indexOf(targetColor)
            if (sourceIdx >= 0 && sourceIdx != targetIdx) {
                val tmp = combined[targetIdx]
                combined[targetIdx] = combined[sourceIdx]
                combined[sourceIdx] = tmp
            }
            val shelfSize = state.currentOrder.size
            val newCluesMap = state.slotClues.toMutableMap().apply {
                if (sourceIdx in 0 until shelfSize && sourceIdx !in state.pinnedIndices) {
                    remove(sourceIdx)
                }
                put(targetIdx, SlotClueStatus.EXACT)
            }

            state.copy(
                currentOrder = combined.take(shelfSize),
                spareOrder = combined.drop(shelfSize),
                selectedIndex = null,
                pinnedIndices = state.pinnedIndices + targetIdx,
                slotClues = newCluesMap,
                clues = state.clues.copy(
                    pinpointRemaining = state.clues.pinpointRemaining - 1,
                    radarArmed = false
                ),
                preSwapShelfOrder = null,
                preSwapSpareOrder = null,
                preSwapDigits = null,
                bannerStatusMessage = "Pinpoint locked ${targetColor.displayName} in slot ${targetIdx + 1}!"
            )
        }
    }

    fun toggleRadarClue() {
        _uiState.update { state ->
            if (state.isGameOver || state.clues.radarRemaining <= 0) return@update state

            if (state.effectivePuzzleType == PuzzleType.NUMBERS) {
                val pinnedDigits = state.pinnedIndices.mapNotNull { state.secretDigits.getOrNull(it) }.toSet()
                val unrevealedDigits = state.secretDigits.distinct().filter { it !in state.revealedCodeDigits.keys }
                val unpinnedUnrevealed = unrevealedDigits.filter { it !in pinnedDigits }
                val chosenDigit = (unpinnedUnrevealed.ifEmpty { unrevealedDigits }).shuffled().firstOrNull()

                if (chosenDigit != null) {
                    val freq = state.secretDigits.count { it == chosenDigit }
                    val msg = if (freq > 1) {
                        "Clue: Digit $chosenDigit is in the code (${freq}x)!"
                    } else {
                        "Clue: Digit $chosenDigit is in the code!"
                    }
                    return@update state.copy(
                        revealedCodeDigits = state.revealedCodeDigits + (chosenDigit to freq),
                        clues = state.clues.copy(
                            radarRemaining = state.clues.radarRemaining - 1,
                            radarArmed = false
                        ),
                        bannerStatusMessage = msg
                    )
                }

                val fallbackSlot = state.currentDigits.indices.firstOrNull { idx ->
                    idx !in state.pinnedIndices && state.currentDigits[idx] != state.secretDigits[idx]
                } ?: state.currentDigits.indices.firstOrNull { it !in state.pinnedIndices }
                if (fallbackSlot != null) {
                    val exactDigit = state.secretDigits[fallbackSlot]
                    val updatedDigits = state.currentDigits.toMutableList().apply {
                        this[fallbackSlot] = exactDigit
                    }
                    val newPinned = state.pinnedIndices + fallbackSlot
                    val nextUnpinned = ((fallbackSlot + 1) until updatedDigits.size)
                        .firstOrNull { it !in newPinned }
                        ?: updatedDigits.indices.firstOrNull { it !in newPinned }
                    return@update state.copy(
                        currentDigits = updatedDigits,
                        selectedIndex = nextUnpinned,
                        pinnedIndices = newPinned,
                        slotClues = state.slotClues + (fallbackSlot to SlotClueStatus.EXACT),
                        clues = state.clues.copy(
                            radarRemaining = state.clues.radarRemaining - 1,
                            radarArmed = false
                        ),
                        preSwapShelfOrder = null,
                        preSwapSpareOrder = null,
                        preSwapDigits = null,
                        bannerStatusMessage = "Clue: Slot ${fallbackSlot + 1} is $exactDigit!"
                    )
                }
                return@update state.copy(
                    bannerStatusMessage = "Every digit is already revealed!"
                )
            }

            val selected = state.selectedIndex
            if (!state.clues.radarArmed && selected != null && selected in state.currentOrder.indices) {
                return@update applyRadarScan(state, selected)
            }
            val armed = !state.clues.radarArmed
            state.copy(
                clues = state.clues.copy(radarArmed = armed),
                bannerStatusMessage = if (armed) "Radar armed! Tap any shelf slot to scan" else null
            )
        }
    }

    private fun performRadarScanOnSlot(slotIndex: Int) {
        _uiState.update { state -> applyRadarScan(state, slotIndex) }
    }

    private fun applyRadarScan(state: GameState, slotIndex: Int): GameState {
        if (state.clues.radarRemaining <= 0 || slotIndex !in state.currentOrder.indices) return state

        if (state.effectivePuzzleType == PuzzleType.NUMBERS) {
            val digit = state.currentDigits[slotIndex]
            val status = when {
                state.secretDigits[slotIndex] == digit -> SlotClueStatus.EXACT
                digit in state.secretDigits -> SlotClueStatus.WRONG_SPOT
                else -> SlotClueStatus.NOT_IN_CODE
            }
            val msg = when (status) {
                SlotClueStatus.EXACT -> "Radar: Slot ${slotIndex + 1} ($digit) is EXACT!"
                SlotClueStatus.WRONG_SPOT -> "Radar: Digit $digit belongs in another slot!"
                SlotClueStatus.NOT_IN_CODE -> "Radar: Digit $digit is NOT in the code!"
            }
            return state.copy(
                slotClues = state.slotClues + (slotIndex to status),
                clues = state.clues.copy(
                    radarRemaining = state.clues.radarRemaining - 1,
                    radarArmed = false
                ),
                bannerStatusMessage = msg
            )
        }

        val color = state.currentOrder[slotIndex]
        val status = when {
            state.secretOrder[slotIndex] == color -> SlotClueStatus.EXACT
            color in state.secretOrder -> SlotClueStatus.WRONG_SPOT
            else -> SlotClueStatus.NOT_IN_CODE
        }
        val msg = when (status) {
            SlotClueStatus.EXACT -> "Radar: Slot ${slotIndex + 1} is EXACT!"
            SlotClueStatus.WRONG_SPOT -> "Radar: ${color.displayName} belongs elsewhere!"
            SlotClueStatus.NOT_IN_CODE -> "Radar: ${color.displayName} is a DECOY!"
        }
        return state.copy(
            selectedIndex = null,
            slotClues = state.slotClues + (slotIndex to status),
            clues = state.clues.copy(
                radarRemaining = state.clues.radarRemaining - 1,
                radarArmed = false
            ),
            bannerStatusMessage = msg
        )
    }

    fun useSmartSwapClue() {
        _uiState.update { state ->
            if (state.isGameOver || state.clues.smartSwapRemaining <= 0) return@update state

            if (state.effectivePuzzleType == PuzzleType.NUMBERS) {
                val secretSet = state.secretDigits.toSet()
                val candidates = (0..9).filter { it !in secretSet && it !in state.eliminatedDigits }
                val picked = candidates.shuffled().take(3).sorted()
                if (picked.isNotEmpty()) {
                    val plural = if (picked.size == 1) "" else "s"
                    return@update state.copy(
                        eliminatedDigits = state.eliminatedDigits + picked,
                        clues = state.clues.copy(
                            smartSwapRemaining = state.clues.smartSwapRemaining - 1,
                            radarArmed = false
                        ),
                        bannerStatusMessage = "Ruled out wrong digit$plural: ${picked.joinToString(", ")}"
                    )
                }

                val fallbackSlot = state.currentDigits.indices.firstOrNull { idx ->
                    idx !in state.pinnedIndices && state.currentDigits[idx] != state.secretDigits[idx]
                } ?: state.currentDigits.indices.firstOrNull { it !in state.pinnedIndices }
                    ?: return@update state.copy(bannerStatusMessage = "Every wrong digit is already ruled out!")

                val exactDigit = state.secretDigits[fallbackSlot]
                val updatedDigits = state.currentDigits.toMutableList().apply {
                    this[fallbackSlot] = exactDigit
                }
                val newPinned = state.pinnedIndices + fallbackSlot
                return@update state.copy(
                    currentDigits = updatedDigits,
                    pinnedIndices = newPinned,
                    slotClues = state.slotClues + (fallbackSlot to SlotClueStatus.EXACT),
                    clues = state.clues.copy(
                        smartSwapRemaining = state.clues.smartSwapRemaining - 1,
                        radarArmed = false
                    ),
                    preSwapShelfOrder = null,
                    preSwapSpareOrder = null,
                    preSwapDigits = null,
                    bannerStatusMessage = "Wrong digits cleared! Slot ${fallbackSlot + 1} is $exactDigit!"
                )
            }

            val shelfSize = state.currentOrder.size
            val candidateSlot = state.currentOrder.indices.firstOrNull { idx ->
                idx !in state.pinnedIndices && state.currentOrder[idx] != state.secretOrder[idx]
            } ?: return@update state

            val neededColor = state.secretOrder[candidateSlot]
            val combined = (state.currentOrder + state.spareOrder).toMutableList()
            val sourceIdx = combined.indexOf(neededColor)
            if (sourceIdx < 0 || sourceIdx in state.pinnedIndices) return@update state

            val tmp = combined[candidateSlot]
            combined[candidateSlot] = combined[sourceIdx]
            combined[sourceIdx] = tmp

            val updatedSlotClues = state.slotClues.toMutableMap().apply {
                if (sourceIdx in 0 until shelfSize && sourceIdx !in state.pinnedIndices) {
                    remove(sourceIdx)
                }
                put(candidateSlot, SlotClueStatus.EXACT)
            }

            state.copy(
                currentOrder = combined.take(shelfSize),
                spareOrder = combined.drop(shelfSize),
                selectedIndex = null,
                lastSwapIndices = candidateSlot to sourceIdx,
                preSwapShelfOrder = null,
                preSwapSpareOrder = null,
                preSwapDigits = null,
                slotClues = updatedSlotClues,
                clues = state.clues.copy(
                    smartSwapRemaining = state.clues.smartSwapRemaining - 1,
                    radarArmed = false
                ),
                bannerStatusMessage = "Hint Swap moved ${neededColor.displayName} to slot ${candidateSlot + 1}!"
            )
        }
    }

    fun checkGuess() {
        val heartsNow = refreshHearts()
        if (heartsNow.hearts <= 0) {
            _uiState.update { it.copy(showOutOfHeartsDialog = true) }
            return
        }

        val now = clockMillis()
        var shouldSyncCloud = false
        _uiState.update { state ->
            if (state.isGameOver) return@update state
            if (state.effectivePuzzleType == PuzzleType.COLORS &&
                state.activeRoundSpec.enforceOneSwapPerCheck &&
                !state.hasSwappedThisCheck
            ) {
                return@update state.copy(bannerStatusMessage = "Make at least 1 swap before CHECK!")
            }

            val exact: Int
            val misplaced: Int
            val targetCount: Int
            if (state.effectivePuzzleType == PuzzleType.NUMBERS) {
                exact = countExactDigits(state.secretDigits, state.currentDigits)
                misplaced = countMisplacedDigits(state.secretDigits, state.currentDigits)
                targetCount = state.secretDigits.size
            } else {
                exact = countExactMatches(state.secretOrder, state.currentOrder)
                misplaced = countMisplacedMatches(state.secretOrder, state.currentOrder)
                targetCount = state.secretOrder.size
            }

            val newChecksUsed = state.checksUsed + 1
            val entry = TurnHistoryEntry(
                attemptNumber = newChecksUsed,
                puzzleType = state.effectivePuzzleType,
                guessedOrder = state.currentOrder,
                guessedDigits = state.currentDigits,
                exactMatches = exact,
                misplacedMatches = misplaced
            )
            val updatedHistory = listOf(entry) + state.turnHistory
            val isRoundCleared = exact == targetCount

            if (isRoundCleared) {
                if (state.levelSpec.isHatTrick && state.hatTrickRound < state.hatTrickTotalRounds) {
                    val nextRound = state.hatTrickRound + 1
                    val nextState = createStateForLevel(
                        levelSpec = state.levelSpec,
                        hatTrickRound = nextRound,
                        colorUnlockedLevel = state.colorUnlockedLevel,
                        numberUnlockedLevel = state.numberUnlockedLevel,
                        colorLevelStars = state.colorLevelStars,
                        numberLevelStars = state.numberLevelStars,
                        selectedTheme = state.selectedTheme,
                        hearts = state.hearts,
                        nextHeartAtMillis = state.nextHeartAtMillis,
                        secondsUntilNextHeart = state.secondsUntilNextHeart
                    )
                    return@update nextState.copy(
                        bannerStatusMessage = "HAT-TRICK ${state.hatTrickRound}/${state.hatTrickTotalRounds} CLEARED! Round $nextRound!"
                    )
                }

                val mode = state.effectivePuzzleType
                val stars = calculateStars(newChecksUsed, state.activeRoundSpec.maxChecks)
                val nextUnlocked = maxOf(
                    state.unlockedLevelFor(mode),
                    (state.levelSpec.levelNumber + 1).coerceAtMost(LevelsRepository.LEVELS_PER_SIDE)
                )
                storage.saveUnlockedLevel(mode, nextUnlocked)
                storage.saveLevelStars(mode, state.levelSpec.levelNumber, stars)
                val updatedModeStars = state.levelStarsFor(mode).toMutableMap().apply {
                    val prev = this[state.levelSpec.levelNumber] ?: 0
                    if (stars > prev) this[state.levelSpec.levelNumber] = stars
                }
                shouldSyncCloud = true

                state.copy(
                    selectedIndex = null,
                    hasSwappedThisCheck = false,
                    lastSwapIndices = null,
                    preSwapShelfOrder = null,
                    preSwapSpareOrder = null,
                    preSwapDigits = null,
                    lastExactCount = exact,
                    lastMisplacedCount = misplaced,
                    checksUsed = newChecksUsed,
                    turnHistory = updatedHistory,
                    isLevelWon = true,
                    isLevelFailed = false,
                    earnedStars = stars,
                    colorUnlockedLevel = if (mode == PuzzleType.COLORS) nextUnlocked else state.colorUnlockedLevel,
                    numberUnlockedLevel = if (mode == PuzzleType.NUMBERS) nextUnlocked else state.numberUnlockedLevel,
                    colorLevelStars = if (mode == PuzzleType.COLORS) updatedModeStars else state.colorLevelStars,
                    numberLevelStars = if (mode == PuzzleType.NUMBERS) updatedModeStars else state.numberLevelStars,
                    checkSequenceVersion = state.checkSequenceVersion + 1,
                    bannerStatusMessage = null
                )
            } else {
                val isFailed = newChecksUsed >= state.activeRoundSpec.maxChecks
                val postFailHearts: Int
                val postFailNextAt: Long
                val postFailSeconds: Long
                if (isFailed) {
                    postFailHearts = (state.hearts - 1).coerceIn(0, GameState.MAX_HEARTS)
                    if (postFailHearts >= GameState.MAX_HEARTS) {
                        postFailNextAt = 0L
                        postFailSeconds = 0L
                    } else if (state.hearts >= GameState.MAX_HEARTS || state.nextHeartAtMillis <= now) {
                        postFailNextAt = now + GameState.HEART_REGEN_DURATION_MS
                        postFailSeconds = GameState.HEART_REGEN_DURATION_MS / 1000L
                    } else {
                        postFailNextAt = state.nextHeartAtMillis
                        postFailSeconds = ((postFailNextAt - now + 999L) / 1000L).coerceAtLeast(1L)
                    }
                    storage.saveHearts(postFailHearts)
                    storage.saveNextHeartAtMillis(postFailNextAt)
                    shouldSyncCloud = true
                } else {
                    postFailHearts = state.hearts
                    postFailNextAt = state.nextHeartAtMillis
                    postFailSeconds = state.secondsUntilNextHeart
                }

                state.copy(
                    selectedIndex = if (state.effectivePuzzleType == PuzzleType.NUMBERS) 0 else null,
                    hasSwappedThisCheck = false,
                    lastSwapIndices = null,
                    preSwapShelfOrder = null,
                    preSwapSpareOrder = null,
                    preSwapDigits = null,
                    lastExactCount = exact,
                    lastMisplacedCount = misplaced,
                    checksUsed = newChecksUsed,
                    turnHistory = updatedHistory,
                    isLevelWon = false,
                    isLevelFailed = isFailed,
                    hearts = postFailHearts,
                    nextHeartAtMillis = postFailNextAt,
                    secondsUntilNextHeart = postFailSeconds,
                    checkSequenceVersion = state.checkSequenceVersion + 1,
                    bannerStatusMessage = null
                )
            }
        }
        if (shouldSyncCloud) {
            syncCurrentProgressToCloud()
        }
    }

    private fun createStateForLevel(
        levelSpec: LevelSpec,
        hatTrickRound: Int,
        colorUnlockedLevel: Int,
        numberUnlockedLevel: Int,
        colorLevelStars: Map<Int, Int>,
        numberLevelStars: Map<Int, Int>,
        selectedTheme: GameTheme,
        hearts: Int,
        nextHeartAtMillis: Long,
        secondsUntilNextHeart: Long
    ): GameState {
        val activeSpec = if (levelSpec.isHatTrick) {
            LevelsRepository.buildHatTrickRoundSpec(levelSpec, hatTrickRound)
        } else {
            levelSpec
        }
        val effectiveType = activeSpec.puzzleType
        val decoyCount = if (effectiveType == PuzzleType.NUMBERS) 0 else activeSpec.decoyCount
        val totalColorsNeeded = (activeSpec.objectCount + decoyCount)
            .coerceAtMost(BottleColor.entries.size)
        val palette = BottleColor.entries.shuffled().take(totalColorsNeeded)
        val secret = palette.take(activeSpec.objectCount).shuffled()
        val decoyPool = palette.drop(activeSpec.objectCount)

        var startingShelf: List<BottleColor>
        var startingSpare: List<BottleColor>
        do {
            val allItems = (secret + decoyPool).shuffled()
            startingShelf = allItems.take(activeSpec.objectCount)
            startingSpare = allItems.drop(activeSpec.objectCount)
            val matches = countExactMatches(secret, startingShelf)
            val validStart = if (activeSpec.guaranteeZeroInitialMatches) {
                matches == 0
            } else {
                matches < secret.size
            }
        } while (!validStart)

        // Generate secret digits (allows duplicates like 7855!) and non-matching starting digits
        val secretDigits: List<Int>
        val startingDigits: List<Int>
        if (effectiveType == PuzzleType.NUMBERS) {
            secretDigits = generateSecretDigits(activeSpec.objectCount)
            var candidateStart: List<Int>
            do {
                candidateStart = List(activeSpec.objectCount) { Random.nextInt(0, 10) }
            } while (countExactDigits(secretDigits, candidateStart) > 0)
            startingDigits = candidateStart
        } else {
            secretDigits = emptyList()
            startingDigits = emptyList()
        }

        val isHighTier = activeSpec.difficulty in setOf(
            DifficultyTier.HARD,
            DifficultyTier.EXPERT,
            DifficultyTier.BOSS,
            DifficultyTier.HAT_TRICK
        )
        val helperCounts = ClueHelpersState(
            pinpointRemaining = if (isHighTier) 2 else 1,
            radarRemaining = if (isHighTier) 3 else 2,
            smartSwapRemaining = if (isHighTier) 3 else 2,
            radarArmed = false
        )

        return GameState(
            levelSpec = levelSpec,
            activeRoundSpec = activeSpec.copy(
                puzzleType = effectiveType,
                decoyCount = decoyCount,
                enforceOneSwapPerCheck = if (effectiveType == PuzzleType.NUMBERS) false else activeSpec.enforceOneSwapPerCheck
            ),
            effectivePuzzleType = effectiveType,
            hatTrickRound = hatTrickRound,
            hatTrickTotalRounds = if (levelSpec.isHatTrick) 3 else 1,
            secretOrder = secret,
            currentOrder = startingShelf,
            spareOrder = startingSpare,
            secretDigits = secretDigits,
            currentDigits = startingDigits,
            selectedIndex = if (effectiveType == PuzzleType.NUMBERS) 0 else null,
            hasSwappedThisCheck = false,
            lastSwapIndices = null,
            preSwapShelfOrder = null,
            preSwapSpareOrder = null,
            preSwapDigits = null,
            pinnedIndices = emptySet(),
            slotClues = emptyMap(),
            eliminatedDigits = emptySet(),
            revealedCodeDigits = emptyMap(),
            clues = helperCounts,
            lastExactCount = null,
            lastMisplacedCount = null,
            checksUsed = 0,
            turnHistory = emptyList(),
            isLevelWon = false,
            isLevelFailed = false,
            earnedStars = 0,
            colorUnlockedLevel = colorUnlockedLevel,
            numberUnlockedLevel = numberUnlockedLevel,
            colorLevelStars = colorLevelStars,
            numberLevelStars = numberLevelStars,
            selectedTheme = selectedTheme,
            hearts = hearts,
            maxHearts = GameState.MAX_HEARTS,
            nextHeartAtMillis = nextHeartAtMillis,
            secondsUntilNextHeart = secondsUntilNextHeart,
            showOutOfHeartsDialog = false,
            checkSequenceVersion = 0,
            bannerStatusMessage = null
        )
    }

    private fun generateSecretDigits(count: Int): List<Int> {
        val list = MutableList(count) { Random.nextInt(0, 10) }
        // Ensure at least occasional repeated digits (like 7855) for classic number puzzle spice
        if (count >= 4 && list.toSet().size == count && Random.nextBoolean()) {
            val dupIdx = Random.nextInt(0, count)
            val otherIdx = (dupIdx + 1) % count
            list[otherIdx] = list[dupIdx]
        }
        return list
    }

    companion object {
        fun countExactMatches(secret: List<BottleColor>, guess: List<BottleColor>): Int {
            if (secret.size != guess.size) return 0
            return secret.indices.count { index -> secret[index] == guess[index] }
        }

        fun countMisplacedMatches(secret: List<BottleColor>, guess: List<BottleColor>): Int {
            if (secret.size != guess.size) return 0
            val secretSet = secret.toSet()
            return guess.indices.count { index ->
                guess[index] != secret[index] && guess[index] in secretSet
            }
        }

        fun countExactDigits(secret: List<Int>, guess: List<Int>): Int {
            if (secret.size != guess.size) return 0
            return secret.indices.count { index -> secret[index] == guess[index] }
        }

        fun countMisplacedDigits(secret: List<Int>, guess: List<Int>): Int {
            if (secret.size != guess.size) return 0
            val secretFreq = IntArray(10)
            val guessFreq = IntArray(10)
            for (i in secret.indices) {
                if (secret[i] != guess[i]) {
                    secretFreq[secret[i].coerceIn(0, 9)]++
                    guessFreq[guess[i].coerceIn(0, 9)]++
                }
            }
            var misplaced = 0
            for (d in 0..9) {
                misplaced += minOf(secretFreq[d], guessFreq[d])
            }
            return misplaced
        }

        fun calculateStars(checksUsed: Int, maxChecks: Int): Int {
            val remaining = maxChecks - checksUsed
            return when {
                checksUsed <= 2 || remaining >= (maxChecks / 2) -> 3
                remaining >= 1 -> 2
                else -> 1
            }
        }

        fun computeRegeneratedHearts(
            currentHearts: Int,
            nextHeartAtMillis: Long,
            nowMillis: Long
        ): HeartRegenSnapshot {
            val clampedHearts = currentHearts.coerceIn(0, GameState.MAX_HEARTS)
            if (clampedHearts >= GameState.MAX_HEARTS) {
                return HeartRegenSnapshot(
                    hearts = GameState.MAX_HEARTS,
                    nextHeartAtMillis = 0L,
                    secondsUntilNextHeart = 0L
                )
            }
            if (nextHeartAtMillis <= 0L) {
                val nextAt = nowMillis + GameState.HEART_REGEN_DURATION_MS
                return HeartRegenSnapshot(
                    hearts = clampedHearts,
                    nextHeartAtMillis = nextAt,
                    secondsUntilNextHeart = GameState.HEART_REGEN_DURATION_MS / 1000L
                )
            }
            if (nowMillis < nextHeartAtMillis) {
                val secLeft = ((nextHeartAtMillis - nowMillis + 999L) / 1000L).coerceAtLeast(1L)
                return HeartRegenSnapshot(
                    hearts = clampedHearts,
                    nextHeartAtMillis = nextHeartAtMillis,
                    secondsUntilNextHeart = secLeft
                )
            }
            val elapsed = nowMillis - nextHeartAtMillis
            val gained = 1 + (elapsed / GameState.HEART_REGEN_DURATION_MS).toInt()
            val newHearts = (clampedHearts + gained).coerceAtMost(GameState.MAX_HEARTS)
            if (newHearts >= GameState.MAX_HEARTS) {
                return HeartRegenSnapshot(
                    hearts = GameState.MAX_HEARTS,
                    nextHeartAtMillis = 0L,
                    secondsUntilNextHeart = 0L
                )
            }
            val rem = elapsed % GameState.HEART_REGEN_DURATION_MS
            val newNextAt = nowMillis + (GameState.HEART_REGEN_DURATION_MS - rem)
            val secLeft = ((newNextAt - nowMillis + 999L) / 1000L).coerceAtLeast(1L)
            return HeartRegenSnapshot(
                hearts = newHearts,
                nextHeartAtMillis = newNextAt,
                secondsUntilNextHeart = secLeft
            )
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
