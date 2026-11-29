package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.DifficultyTier
import com.example.model.GameState
import com.example.model.GameTheme
import com.example.model.LevelsRepository
import com.example.model.PuzzleType
import com.example.model.TurnHistoryEntry
import com.example.ui.components.BottleShelf3DStage
import com.example.ui.components.GameBurgerDrawer
import com.example.ui.components.Mini3DBottleDot
import com.example.ui.components.SecretVault3DRow
import com.example.ui.components.drawerDifficultyColor
import com.example.ui.components.drawerDifficultyIcon
import com.example.viewmodel.CloudSyncStatus
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    userDisplayName: String? = null,
    userEmail: String? = null,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sandboxUnlockByMode by viewModel.sandboxUnlockByMode.collectAsStateWithLifecycle()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var selectedDrawerTab by remember { mutableIntStateOf(0) }
    var showHowToPlay by remember { mutableStateOf(false) }
    var showHeartsInfo by remember { mutableStateOf(false) }
    var dismissedFailedDialogVersion by remember { mutableIntStateOf(-1) }

    val theme = state.selectedTheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = theme.isLight
                controller.isAppearanceLightNavigationBars = theme.isLight
            }
        }
    }
    val bgTop by animateColorAsState(theme.bgTop, tween(400), label = "bg_top")
    val bgBottom by animateColorAsState(theme.bgBottom, tween(400), label = "bg_bottom")
    val spotlight by animateColorAsState(theme.spotlight, tween(400), label = "spotlight")
    val primaryAccent by animateColorAsState(theme.primaryAccent, tween(400), label = "primary_accent")

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            GameBurgerDrawer(
                state = state,
                sandboxUnlockByMode = sandboxUnlockByMode,
                selectedTabIndex = selectedDrawerTab,
                userDisplayName = userDisplayName,
                userEmail = userEmail,
                onSelectTab = { selectedDrawerTab = it },
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onSelectLevel = { puzzleType, lvl ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectLevel(puzzleType, lvl)
                    scope.launch { drawerState.close() }
                },
                onToggleSandboxUnlockAll = { puzzleType ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.toggleSandboxUnlockAll(puzzleType)
                },
                onSelectTheme = { chosenTheme ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectTheme(chosenTheme)
                },
                onSignOut = {
                    scope.launch { drawerState.close() }
                    onSignOut()
                }
            )
        }
    ) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom)))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(spotlight.copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.36f),
                            radius = size.maxDimension * 0.52f
                        )
                    )
                },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { _ ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // 1. Sleek Top Gaming HUD + Live Star Pace & Feedback Strip
                    GameHudTopBar(
                        state = state,
                        theme = theme,
                        primaryAccent = primaryAccent,
                        onOpenBurger = {
                            selectedDrawerTab = 0
                            scope.launch { drawerState.open() }
                        },
                        onOpenLevelMap = {
                            selectedDrawerTab = 0
                            scope.launch { drawerState.open() }
                        },
                        onOpenThemes = {
                            selectedDrawerTab = 1
                            scope.launch { drawerState.open() }
                        },
                        onRestart = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.retryLevel()
                        },
                        onOpenHelp = { showHowToPlay = true }
                    )

                    HeartsStatusBar(
                        state = state,
                        theme = theme,
                        onClick = { showHeartsInfo = true }
                    )

                    GameStatusAndFeedbackStrip(
                        state = state,
                        theme = theme,
                        primaryAccent = primaryAccent
                    )

                    if (cloudSyncStatus is CloudSyncStatus.Error) {
                        val errMsg = (cloudSyncStatus as CloudSyncStatus.Error).message
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF4A1822),
                            border = BorderStroke(1.dp, Color(0xFFFF7A7A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Cloud sync paused: $errMsg",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFC2C2),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // 2. Centerpiece 3D Puzzle Stage
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SecretVault3DRow(
                            secretOrder = state.secretOrder,
                            puzzleType = state.effectivePuzzleType,
                            secretDigits = state.secretDigits,
                            objectShape = state.activeRoundSpec.objectShape,
                            levelNumber = state.levelSpec.levelNumber,
                            isRevealed = state.isLevelWon,
                            theme = theme,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        BottleShelf3DStage(
                            currentOrder = state.currentOrder,
                            spareOrder = state.spareOrder,
                            puzzleType = state.effectivePuzzleType,
                            currentDigits = state.currentDigits,
                            pinnedIndices = state.pinnedIndices,
                            slotClues = state.slotClues,
                            radarArmed = state.clues.radarArmed,
                            objectShape = state.activeRoundSpec.objectShape,
                            levelNumber = state.levelSpec.levelNumber,
                            theme = theme,
                            selectedIndex = state.selectedIndex,
                            lastSwapIndices = state.lastSwapIndices,
                            isInteractionLocked = state.isGameOver || !state.hasHeartsAvailable,
                            onBottleTap = { index ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.onBottleTapped(index)
                            },
                            onDirectSwap = { from, to ->
                                viewModel.onDirectSwap(from, to)
                            }
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = state.bannerStatusMessage ?: when {
                                !state.hasHeartsAvailable -> stringResource(
                                    R.string.out_of_hearts_body,
                                    state.formattedHeartCountdown.ifEmpty { "05:00" }
                                )
                                state.clues.radarArmed -> stringResource(R.string.radar_armed_hint)
                                state.effectivePuzzleType == PuzzleType.NUMBERS -> {
                                    val sel = state.selectedIndex
                                    val revealed = sel?.let { state.revealedSlots[it] }
                                    if (sel != null && revealed != null) {
                                        "Clue: Slot ${sel + 1} is $revealed"
                                    } else {
                                        stringResource(R.string.number_mode_hint)
                                    }
                                }
                                state.selectedIndex != null -> stringResource(R.string.pick_second_bottle)
                                state.activeRoundSpec.enforceOneSwapPerCheck && state.hasSwappedThisCheck ->
                                    stringResource(R.string.swap_locked_hint)
                                else -> stringResource(R.string.drag_or_tap_hint)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (!state.hasHeartsAvailable) {
                                if (theme.isLight) Color(0xFFBE123C) else Color(0xFFFF7A9E)
                            } else if (state.bannerStatusMessage != null || state.clues.radarArmed) {
                                primaryAccent
                            } else {
                                theme.textSecondary.copy(alpha = 0.90f)
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 3. Compact 0–9 Keypad (only when in Numbers Mode)
                    if (state.effectivePuzzleType == PuzzleType.NUMBERS) {
                        DigitEntryKeypad(
                            theme = theme,
                            primaryAccent = primaryAccent,
                            enabled = !state.isGameOver && state.hasHeartsAvailable,
                            eliminatedDigits = state.eliminatedDigits,
                            revealedCodeDigits = state.revealedCodeDigits,
                            onDigitTap = { digit ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.setDigitAtSelected(digit)
                            }
                        )
                    }

                    // 4. Clue Helpers + Action Dock
                    ClueHelpersBar(
                        state = state,
                        theme = theme,
                        onPinpoint = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.usePinpointClue()
                        },
                        onToggleRadar = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.toggleRadarClue()
                        },
                        onSmartSwap = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.useSmartSwapClue()
                        }
                    )

                    GameActionDock(
                        state = state,
                        theme = theme,
                        primaryAccent = primaryAccent,
                        onUndoSwap = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.undoSwap()
                        },
                        onCheckGuess = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.checkGuess()
                        }
                    )

                    // 5. Always-Visible Move History Directly Below the Game
                    BelowGameMoveHistoryPanel(
                        history = state.turnHistory,
                        theme = theme,
                        primaryAccent = primaryAccent
                    )
                }
            }
        }
    }

    if (showHowToPlay) {
        HowToPlayDialog(
            theme = theme,
            onDismiss = { showHowToPlay = false }
        )
    }

    if (showHeartsInfo) {
        HeartsInfoDialog(
            state = state,
            theme = theme,
            onDismiss = { showHeartsInfo = false }
        )
    }

    if (state.showOutOfHeartsDialog) {
        OutOfHeartsDialog(
            state = state,
            theme = theme,
            onDismiss = { viewModel.dismissOutOfHeartsDialog() }
        )
    }

    if (state.isLevelWon) {
        LevelWonDialog(
            state = state,
            theme = theme,
            onReplay = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.retryLevel()
            },
            onNextLevel = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.nextLevel()
            }
        )
    } else if (state.isLevelFailed && dismissedFailedDialogVersion != state.checkSequenceVersion) {
        LevelFailedDialog(
            state = state,
            theme = theme,
            onRetry = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.retryLevel()
            },
            onWaitForHeart = {
                dismissedFailedDialogVersion = state.checkSequenceVersion
            }
        )
    }
}

@Composable
private fun GameHudTopBar(
    state: GameState,
    theme: GameTheme,
    primaryAccent: Color,
    onOpenBurger: () -> Unit,
    onOpenLevelMap: () -> Unit,
    onOpenThemes: () -> Unit,
    onRestart: () -> Unit,
    onOpenHelp: () -> Unit
) {
    val difficulty = state.activeRoundSpec.difficulty
    val difficultyColor = drawerDifficultyColor(difficulty, theme)
    val isChallengeLevel = difficulty in setOf(
        DifficultyTier.HARD,
        DifficultyTier.EXPERT,
        DifficultyTier.BOSS,
        DifficultyTier.HAT_TRICK
    )
    val goldAccent = if (theme.isLight) Color(0xFFD97706) else Color(0xFFFFDF4D)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onOpenBurger,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("burger_menu_button")
        ) {
            BadgedBox(
                badge = {
                    if (state.totalStarsEarned > 0) {
                        Badge(
                            containerColor = Color(0xFFFFDF4D),
                            contentColor = Color(0xFF141000)
                        ) {
                            Text(
                                text = "${state.totalStarsEarned}",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = stringResource(R.string.cd_open_menu),
                    tint = theme.textPrimary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = theme.surface.copy(alpha = 0.94f),
            border = BorderStroke(
                width = if (isChallengeLevel) 1.5.dp else 1.2.dp,
                color = when {
                    state.levelSpec.isHatTrick -> goldAccent
                    isChallengeLevel -> difficultyColor.copy(alpha = 0.85f)
                    else -> theme.border
                }
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
                .clickable(onClick = onOpenLevelMap)
                .testTag("hud_level_pill")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val modeBadge = if (state.effectivePuzzleType == PuzzleType.NUMBERS) "NUM" else "COLOR"
                    Text(
                        text = if (state.levelSpec.isHatTrick) {
                            "$modeBadge 1000 • RD ${state.hatTrickRound}/3"
                        } else {
                            "$modeBadge ${state.levelSpec.levelNumber}/${LevelsRepository.LEVELS_PER_SIDE}"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (state.levelSpec.isHatTrick) goldAccent else primaryAccent,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Expressive difficulty icon badge (replaces wrapped text like "NORMAL")
                    Surface(
                        shape = CircleShape,
                        color = difficultyColor.copy(alpha = if (theme.isLight) 0.16f else 0.22f),
                        border = BorderStroke(1.dp, difficultyColor.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = drawerDifficultyIcon(difficulty),
                            contentDescription = difficulty.label,
                            tint = difficultyColor,
                            modifier = Modifier
                                .padding(3.dp)
                                .size(13.dp)
                        )
                    }
                }
                Text(
                    text = "${state.activeRoundSpec.title} • ${state.activeRoundSpec.objectShape.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenThemes,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("theme_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = stringResource(R.string.cd_choose_theme),
                    tint = theme.secondaryAccent
                )
            }
            IconButton(
                onClick = onRestart,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reset_game_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.cd_reset_game),
                    tint = theme.textSecondary
                )
            }
            IconButton(
                onClick = onOpenHelp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("how_to_play_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = stringResource(R.string.cd_how_to_play),
                    tint = primaryAccent
                )
            }
        }
    }
}

@Composable
private fun HeartsStatusBar(
    state: GameState,
    theme: GameTheme,
    onClick: () -> Unit
) {
    val heartColor = if (theme.isLight) Color(0xFFE11D48) else Color(0xFFFF4D7D)
    val countdown = state.formattedHeartCountdown
    val isDepleted = !state.hasHeartsAvailable

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            isDepleted && theme.isLight -> Color(0xFFFFE4EC)
            isDepleted -> Color(0xFF421828)
            else -> theme.surface.copy(alpha = 0.92f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isDepleted) heartColor else theme.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("hearts_status_pill")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(state.maxHearts) { idx ->
                    val filled = idx < state.hearts
                    Icon(
                        imageVector = if (filled) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (idx == 0) {
                            stringResource(R.string.cd_hearts_status, state.hearts, state.maxHearts)
                        } else {
                            null
                        },
                        tint = if (filled) heartColor else theme.textMuted.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = stringResource(R.string.hearts_count_format, state.hearts, state.maxHearts),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isDepleted) heartColor else theme.textPrimary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (state.hearts < state.maxHearts) {
                    heartColor.copy(alpha = 0.16f)
                } else {
                    theme.successAccent.copy(alpha = 0.15f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (state.hearts < state.maxHearts) {
                        heartColor.copy(alpha = 0.55f)
                    } else {
                        theme.successAccent.copy(alpha = 0.55f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (state.hearts < state.maxHearts) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = heartColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(
                                R.string.hearts_regen_format,
                                countdown.ifEmpty { "05:00" }
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (theme.isLight) Color(0xFFBE123C) else Color(0xFFFFB3C6),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("hearts_countdown_text")
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.hearts_full_label),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = theme.successAccent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameStatusAndFeedbackStrip(
    state: GameState,
    theme: GameTheme,
    primaryAccent: Color
) {
    var pulseActive by remember { mutableStateOf(false) }
    LaunchedEffect(state.checkSequenceVersion) {
        if (state.checkSequenceVersion > 0) {
            pulseActive = true
            delay(220)
            pulseActive = false
        }
    }

    val bannerScale by animateFloatAsState(
        targetValue = if (pulseActive) 1.035f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "feedback_pulse"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "live_stars")
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )

    val checksLeft = state.checksRemaining
    val lowMoves = checksLeft <= 1 && !state.isLevelWon
    val brightGold = if (theme.isLight) Color(0xFFD97706) else Color(0xFFFFDF4D)
    val errorTint = if (theme.isLight) Color(0xFFDC2626) else Color(0xFFFF7A7A)
    val isNumbers = state.effectivePuzzleType == PuzzleType.NUMBERS

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = bannerScale
                scaleY = bannerScale
            }
            .testTag("status_feedback_strip"),
        shape = RoundedCornerShape(16.dp),
        color = theme.surfaceElevated.copy(alpha = 0.92f),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (lowMoves) errorTint else theme.border
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = if (lowMoves) errorTint else primaryAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "$checksLeft/${state.activeRoundSpec.maxChecks} Checks",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (lowMoves) errorTint else theme.textPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(1.dp),
                        modifier = Modifier.graphicsLayer {
                            scaleX = starPulse
                            scaleY = starPulse
                        }
                    ) {
                        repeat(3) { idx ->
                            val lit = idx < state.projectedStars
                            Icon(
                                imageVector = if (lit) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = null,
                                tint = if (lit) brightGold else theme.textMuted.copy(alpha = 0.45f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                Text(
                    text = buildString {
                        append(
                            when {
                                isNumbers -> "Number Locks"
                                state.activeRoundSpec.enforceOneSwapPerCheck -> "Color Bottles • 1 Swap"
                                else -> "Color Bottles • Free Swap"
                            }
                        )
                        append(" • ${state.activeRoundSpec.objectCount} Slots")
                        if (state.activeRoundSpec.decoyCount > 0) append(" + ${state.activeRoundSpec.decoyCount} Decoy")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedContent(
                targetState = state.lastExactCount to state.lastMisplacedCount,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "match_pill_anim"
            ) { (exact, misplaced) ->
                if (exact != null) {
                    val resultColor = when {
                        exact == state.activeRoundSpec.objectCount -> theme.successAccent
                        exact == 0 -> errorTint
                        else -> primaryAccent
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (theme.isLight) theme.surface else theme.bgBottom.copy(alpha = 0.85f),
                        border = BorderStroke(1.3.dp, resultColor.copy(alpha = 0.78f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.right_count_format, exact),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = resultColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if ((state.activeRoundSpec.decoyCount > 0 || isNumbers) && (misplaced ?: 0) > 0) {
                                    Text(
                                        text = "+${misplaced}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = theme.secondaryAccent,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                repeat(state.activeRoundSpec.objectCount) { pip ->
                                    val lit = pip < exact
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (lit) resultColor else theme.surface)
                                            .border(
                                                width = 1.dp,
                                                color = if (lit) theme.textPrimary.copy(alpha = 0.45f) else theme.border,
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitEntryKeypad(
    theme: GameTheme,
    primaryAccent: Color,
    enabled: Boolean,
    eliminatedDigits: Set<Int>,
    revealedCodeDigits: Map<Int, Int>,
    onDigitTap: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = theme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, theme.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("digit_keypad")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf(0..4, 5..9).forEach { range ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    range.forEach { digit ->
                        val isEliminated = digit in eliminatedDigits
                        val revealedCount = revealedCodeDigits[digit]
                        val isRevealedInCode = revealedCount != null
                        // Ruled-out digits are crossed off as a clue but stay tappable — nothing is locked.
                        val keyEnabled = enabled

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isEliminated -> theme.surface.copy(alpha = 0.48f)
                                !enabled -> theme.surface
                                isRevealedInCode -> theme.successAccent.copy(alpha = if (theme.isLight) 0.14f else 0.20f)
                                else -> theme.surfaceElevated
                            },
                            border = BorderStroke(
                                width = if (isRevealedInCode && !isEliminated) 1.6.dp else 1.dp,
                                color = when {
                                    isEliminated -> theme.border.copy(alpha = 0.30f)
                                    isRevealedInCode -> theme.successAccent.copy(alpha = 0.85f)
                                    enabled -> primaryAccent.copy(alpha = 0.45f)
                                    else -> primaryAccent.copy(alpha = 0.18f)
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                                .clickable(enabled = keyEnabled) { onDigitTap(digit) }
                                .testTag("digit_pad_$digit")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$digit",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        textDecoration = if (isEliminated) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = when {
                                        isEliminated -> theme.textMuted.copy(alpha = 0.45f)
                                        isRevealedInCode && enabled -> theme.successAccent
                                        enabled -> theme.textPrimary
                                        else -> theme.textMuted
                                    },
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (revealedCount != null && !isEliminated) {
                                    Text(
                                        text = if (revealedCount > 1) "${revealedCount}x" else "✓",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = theme.successAccent,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(end = 4.dp, top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClueHelpersBar(
    state: GameState,
    theme: GameTheme,
    onPinpoint: () -> Unit,
    onToggleRadar: () -> Unit,
    onSmartSwap: () -> Unit
) {
    val isNumbers = state.effectivePuzzleType == PuzzleType.NUMBERS

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClueHelperChip(
            icon = if (isNumbers) Icons.Filled.Key else Icons.Filled.PushPin,
            label = if (isNumbers) "Reveal #" else "Pinpoint",
            count = state.clues.pinpointRemaining,
            isActive = false,
            enabled = !state.isGameOver && state.hasHeartsAvailable && state.clues.pinpointRemaining > 0,
            accentColor = theme.primaryAccent,
            theme = theme,
            onClick = onPinpoint,
            modifier = Modifier
                .weight(1f)
                .testTag("clue_pinpoint_button")
        )
        ClueHelperChip(
            icon = if (isNumbers) Icons.Filled.Lightbulb else Icons.Filled.TrackChanges,
            label = when {
                isNumbers -> "In Code"
                state.clues.radarArmed -> "Tap Slot"
                else -> "Radar"
            },
            count = state.clues.radarRemaining,
            isActive = !isNumbers && state.clues.radarArmed,
            enabled = !state.isGameOver && state.hasHeartsAvailable && state.clues.radarRemaining > 0,
            accentColor = if (isNumbers) theme.successAccent else theme.secondaryAccent,
            theme = theme,
            onClick = onToggleRadar,
            modifier = Modifier
                .weight(1f)
                .testTag("clue_radar_button")
        )
        ClueHelperChip(
            icon = if (isNumbers) Icons.Filled.VisibilityOff else Icons.Filled.AutoFixHigh,
            label = if (isNumbers) "Rule Out" else "Hint Swap",
            count = state.clues.smartSwapRemaining,
            isActive = false,
            enabled = !state.isGameOver && state.hasHeartsAvailable && state.clues.smartSwapRemaining > 0,
            accentColor = if (isNumbers) theme.secondaryAccent else theme.successAccent,
            theme = theme,
            onClick = onSmartSwap,
            modifier = Modifier
                .weight(1f)
                .testTag("clue_smart_swap_button")
        )
    }
}

@Composable
private fun ClueHelperChip(
    icon: ImageVector,
    label: String,
    count: Int,
    isActive: Boolean,
    enabled: Boolean,
    accentColor: Color,
    theme: GameTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            isActive -> accentColor.copy(alpha = 0.22f)
            enabled -> theme.surfaceElevated.copy(alpha = 0.92f)
            else -> theme.surface.copy(alpha = 0.56f)
        },
        border = BorderStroke(
            width = if (isActive) 1.8.dp else 1.dp,
            color = when {
                isActive -> accentColor
                enabled -> accentColor.copy(alpha = 0.50f)
                else -> theme.border.copy(alpha = 0.45f)
            }
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) accentColor else theme.textMuted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = if (enabled) theme.textPrimary else theme.textMuted,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Surface(
                shape = CircleShape,
                color = if (enabled) accentColor.copy(alpha = 0.18f) else Color.Transparent
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    ),
                    color = if (enabled) accentColor else theme.textMuted,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun GameActionDock(
    state: GameState,
    theme: GameTheme,
    primaryAccent: Color,
    onUndoSwap: () -> Unit,
    onCheckGuess: () -> Unit
) {
    val canUndo = !state.isGameOver && state.hasHeartsAvailable && state.preSwapShelfOrder != null
    val canCheck = !state.isGameOver && state.hasHeartsAvailable && (
        state.effectivePuzzleType == PuzzleType.NUMBERS ||
            !state.activeRoundSpec.enforceOneSwapPerCheck ||
            state.hasSwappedThisCheck
        )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onUndoSwap,
            enabled = canUndo,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (canUndo) theme.textSecondary else theme.border.copy(alpha = 0.45f)
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = theme.textPrimary,
                disabledContentColor = theme.textMuted
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
            modifier = Modifier
                .weight(0.38f)
                .minimumInteractiveComponentSize()
                .testTag("undo_swap_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Undo,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.action_undo_swap),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .weight(0.62f)
                .background(
                    color = if (canCheck) primaryAccent.copy(alpha = 0.65f) else theme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(bottom = if (canCheck) 3.dp else 0.dp)
        ) {
            Button(
                onClick = onCheckGuess,
                enabled = canCheck,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryAccent,
                    contentColor = theme.onPrimaryAccent,
                    disabledContainerColor = theme.surfaceElevated,
                    disabledContentColor = theme.textMuted
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("check_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_check),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BelowGameMoveHistoryPanel(
    history: List<TurnHistoryEntry>,
    theme: GameTheme,
    primaryAccent: Color
) {
    val listState = rememberLazyListState()
    val newestAttempt = history.firstOrNull()?.attemptNumber
    LaunchedEffect(newestAttempt, history.size) {
        if (history.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    val errorTint = if (theme.isLight) Color(0xFFDC2626) else Color(0xFFFF7A7A)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = theme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, theme.border),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp, max = 136.dp)
            .testTag("below_game_history_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = theme.secondaryAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.previous_moves_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = theme.textPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = "${history.size} checks",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (history.isEmpty()) {
                Text(
                    text = stringResource(R.string.history_empty_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(history, key = { it.attemptNumber }) { entry ->
                        val targetCount = if (entry.puzzleType == PuzzleType.NUMBERS) {
                            entry.guessedDigits.size
                        } else {
                            entry.guessedOrder.size
                        }
                        val badgeColor = when {
                            entry.exactMatches == targetCount && targetCount > 0 -> theme.successAccent
                            entry.exactMatches == 0 -> errorTint
                            else -> primaryAccent
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = theme.surfaceElevated.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, theme.border.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${entry.attemptNumber}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = theme.textSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.width(34.dp)
                                )
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        if (targetCount >= 6) 4.dp else 6.dp,
                                        Alignment.CenterHorizontally
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (entry.puzzleType == PuzzleType.NUMBERS) {
                                        val tileWidth = if (targetCount >= 6) 18.dp else 22.dp
                                        entry.guessedDigits.forEach { digit ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (theme.isLight) theme.surface else theme.bgBottom,
                                                border = BorderStroke(1.dp, theme.secondaryAccent.copy(alpha = 0.55f)),
                                                modifier = Modifier.width(tileWidth)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "$digit",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = theme.textPrimary,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        entry.guessedOrder.forEach { color ->
                                            Mini3DBottleDot(bottleColor = color)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.width(114.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = badgeColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "${entry.exactMatches} Right",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = badgeColor,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (entry.misplacedMatches > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = theme.secondaryAccent.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = "${entry.misplacedMatches} Close",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = theme.secondaryAccent,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelWonDialog(
    state: GameState,
    theme: GameTheme,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit
) {
    val hasNext = state.levelSpec.levelNumber < LevelsRepository.LEVELS_PER_SIDE
    val brightGold = if (theme.isLight) Color(0xFFD97706) else Color(0xFFFFDF4D)
    val infiniteTransition = rememberInfiniteTransition(label = "win_stars")
    val winStarScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "win_star_scale"
    )

    AlertDialog(
        onDismissRequest = {},
        containerColor = theme.surface,
        titleContentColor = theme.textPrimary,
        textContentColor = theme.textSecondary,
        shape = RoundedCornerShape(26.dp),
        icon = {
            Surface(
                shape = CircleShape,
                color = brightGold.copy(alpha = 0.18f),
                border = BorderStroke(2.dp, brightGold)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = brightGold,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(36.dp)
                )
            }
        },
        title = {
            Text(
                text = when {
                    state.levelSpec.isHatTrick -> stringResource(R.string.hat_trick_complete_title)
                    hasNext -> stringResource(R.string.level_cleared_title, state.levelSpec.levelNumber)
                    else -> stringResource(R.string.campaign_complete_title)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = if (state.levelSpec.isHatTrick) brightGold else theme.successAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.graphicsLayer {
                        scaleX = winStarScale
                        scaleY = winStarScale
                    }
                ) {
                    repeat(3) { idx ->
                        val earned = idx < state.earnedStars
                        Icon(
                            imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = if (earned) brightGold else theme.textMuted,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Text(
                    text = if (state.levelSpec.isHatTrick) {
                        stringResource(R.string.hat_trick_cleared_subtitle)
                    } else {
                        stringResource(
                            R.string.level_cleared_subtitle,
                            state.checksUsed,
                            state.activeRoundSpec.maxChecks
                        )
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = theme.textPrimary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (theme.isLight) theme.surfaceElevated else theme.bgBottom.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, theme.border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.secret_code_revealed),
                            style = MaterialTheme.typography.labelMedium,
                            color = brightGold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.effectivePuzzleType == PuzzleType.NUMBERS) {
                                state.secretDigits.forEach { digit ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = theme.surfaceElevated,
                                        border = BorderStroke(1.2.dp, brightGold.copy(alpha = 0.75f))
                                    ) {
                                        Text(
                                            text = "$digit",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = theme.textPrimary,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            } else {
                                state.secretOrder.forEach { color ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Mini3DBottleDot(bottleColor = color)
                                        Text(
                                            text = color.shortCode,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = theme.textSecondary,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReplay,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, theme.border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(0.45f)
                        .minimumInteractiveComponentSize()
                        .testTag("replay_button")
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.action_replay),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = if (hasNext) onNextLevel else onReplay,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brightGold,
                        contentColor = if (theme.isLight) Color.White else Color(0xFF141000)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(0.55f)
                        .minimumInteractiveComponentSize()
                        .testTag("next_level_button")
                ) {
                    Text(
                        text = if (hasNext) stringResource(R.string.action_next_level) else stringResource(R.string.action_play_again),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasNext) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    )
}

@Composable
private fun LevelFailedDialog(
    state: GameState,
    theme: GameTheme,
    onRetry: () -> Unit,
    onWaitForHeart: () -> Unit
) {
    val heartColor = if (theme.isLight) Color(0xFFE11D48) else Color(0xFFFF4D7D)
    val canRetry = state.hasHeartsAvailable
    val countdown = state.formattedHeartCountdown.ifEmpty { "05:00" }

    AlertDialog(
        onDismissRequest = {},
        containerColor = theme.surface,
        titleContentColor = theme.textPrimary,
        textContentColor = theme.textSecondary,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(R.string.out_of_checks_title),
                style = MaterialTheme.typography.headlineMedium,
                color = if (theme.isLight) Color(0xFFDC2626) else Color(0xFFFF7A7A),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.out_of_checks_subtitle,
                        state.levelSpec.levelNumber,
                        state.lastExactCount ?: 0,
                        state.activeRoundSpec.objectCount
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = theme.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (theme.isLight) theme.surfaceElevated else theme.bgBottom.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, heartColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(state.maxHearts) { idx ->
                                val filled = idx < state.hearts
                                Icon(
                                    imageVector = if (filled) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (filled) heartColor else theme.textMuted.copy(alpha = 0.5f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = if (canRetry) {
                                "${state.hearts}/${state.maxHearts} Hearts Left • Next +1 in $countdown"
                            } else {
                                "0/${state.maxHearts} Hearts Left • Next +1 free in $countdown"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = if (canRetry) theme.textPrimary else heartColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (canRetry) {
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.primaryAccent,
                        contentColor = theme.onPrimaryAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("retry_level_button")
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_retry_level),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onWaitForHeart,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, heartColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (theme.isLight) heartColor else Color(0xFFFFB3C6)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("wait_for_heart_button")
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.hearts_wait_action),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    )
}

@Composable
private fun HeartsInfoDialog(
    state: GameState,
    theme: GameTheme,
    onDismiss: () -> Unit
) {
    val heartColor = if (theme.isLight) Color(0xFFE11D48) else Color(0xFFFF4D7D)
    val countdown = state.formattedHeartCountdown.ifEmpty { "05:00" }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surface,
        titleContentColor = theme.textPrimary,
        textContentColor = theme.textSecondary,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.testTag("hearts_info_dialog"),
        icon = {
            Surface(
                shape = CircleShape,
                color = heartColor.copy(alpha = 0.16f),
                border = BorderStroke(1.5.dp, heartColor)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = heartColor,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = stringResource(R.string.hearts_info_title),
                style = MaterialTheme.typography.titleLarge,
                color = theme.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(state.maxHearts) { idx ->
                        val filled = idx < state.hearts
                        Icon(
                            imageVector = if (filled) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            tint = if (filled) heartColor else theme.textMuted.copy(alpha = 0.5f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = if (state.hearts < state.maxHearts) {
                        "${state.hearts}/${state.maxHearts} Hearts • Next heart regrows in $countdown"
                    } else {
                        "${state.hearts}/${state.maxHearts} Hearts Full"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = if (state.hearts < state.maxHearts) heartColor else theme.successAccent,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.hearts_info_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.primaryAccent,
                    contentColor = theme.onPrimaryAccent
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = stringResource(R.string.action_got_it),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    )
}

@Composable
private fun OutOfHeartsDialog(
    state: GameState,
    theme: GameTheme,
    onDismiss: () -> Unit
) {
    val heartColor = if (theme.isLight) Color(0xFFE11D48) else Color(0xFFFF4D7D)
    val countdown = state.formattedHeartCountdown.ifEmpty { "05:00" }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surface,
        titleContentColor = theme.textPrimary,
        textContentColor = theme.textSecondary,
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.testTag("out_of_hearts_dialog"),
        icon = {
            Surface(
                shape = CircleShape,
                color = heartColor.copy(alpha = 0.16f),
                border = BorderStroke(1.5.dp, heartColor)
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = heartColor,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(30.dp)
                )
            }
        },
        title = {
            Text(
                text = stringResource(R.string.out_of_hearts_title),
                style = MaterialTheme.typography.headlineMedium,
                color = heartColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(state.maxHearts) {
                        Icon(
                            imageVector = Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            tint = theme.textMuted.copy(alpha = 0.55f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.out_of_hearts_body, countdown),
                    style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                    color = theme.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = heartColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Text(
                    text = stringResource(R.string.action_got_it),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    )
}

@Composable
private fun HowToPlayDialog(
    theme: GameTheme,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surface,
        titleContentColor = theme.textPrimary,
        textContentColor = theme.textSecondary,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.how_to_play_title),
                style = MaterialTheme.typography.titleLarge,
                color = theme.primaryAccent
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RuleLine("1", "Play 2,000 total levels across two separate 1,000-level modes: 1,000 Color Bottle levels and 1,000 Number Lock levels — each ending in a Level 1000 3-Round Hat-Trick Finale!", theme)
                RuleLine("2", "In Color Bottles, drag any 3D bottle onto another or tap two to swap. In Number Locks (including Level 7's 7855 challenge), tap a slot and enter digits with the 0–9 pad to crack the code!", theme)
                RuleLine("3", "Clues adapt to each mode: in Color Bottles use Pinpoint, Radar, and Hint Swap; in Number Locks use Reveal # to see the right digit for a slot, In Code to mark a digit that's in the code on the keypad, and Rule Out to cross off digits that aren't — you enter the answer yourself!", theme)
                RuleLine("4", "Previous moves stay pinned below the board. Open the top-left Menu to switch between both 1,000-level tracks, pick Dark or Light themes, unlock all levels on either side after Level 786, and manage Cloud Save.", theme)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.primaryAccent,
                    contentColor = theme.onPrimaryAccent
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = stringResource(R.string.how_to_play_got_it),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    )
}

@Composable
private fun RuleLine(number: String, text: String, theme: GameTheme) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = theme.primaryAccent.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, theme.primaryAccent)
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall,
                color = theme.primaryAccent,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textSecondary
        )
    }
}
