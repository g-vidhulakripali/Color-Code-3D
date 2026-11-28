package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.HelpOutline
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
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.BottleColor
import com.example.model.DifficultyTier
import com.example.model.GameState
import com.example.model.GameTheme
import com.example.model.LevelSpec
import com.example.model.LevelsRepository
import com.example.model.TurnHistoryEntry
import com.example.ui.components.BottleShelf3DStage
import com.example.ui.components.SecretVault3DRow
import com.example.ui.theme.NeutralTextMuted
import com.example.ui.theme.NeutralTextPrimary
import com.example.ui.theme.NeutralTextSecondary
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class DrawerTab(val title: String) {
    HISTORY("History"),
    LEVELS("Levels"),
    THEMES("Themes")
}

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var selectedDrawerTab by remember { mutableIntStateOf(0) }
    var showHowToPlay by remember { mutableStateOf(false) }

    val theme = state.selectedTheme
    val bgTop by animateColorAsState(theme.bgTop, tween(400), label = "bg_top")
    val bgBottom by animateColorAsState(theme.bgBottom, tween(400), label = "bg_bottom")
    val spotlight by animateColorAsState(theme.spotlight, tween(400), label = "spotlight")
    val primaryAccent by animateColorAsState(theme.primaryAccent, tween(400), label = "primary_accent")

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            GameBurgerDrawer(
                state = state,
                selectedTabIndex = selectedDrawerTab,
                onSelectTab = { selectedDrawerTab = it },
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onSelectLevel = { lvl ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectLevel(lvl)
                    scope.launch { drawerState.close() }
                },
                onSelectTheme = { chosenTheme ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectTheme(chosenTheme)
                }
            )
        }
    ) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                spotlight.copy(alpha = 0.24f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.44f),
                            radius = size.maxDimension * 0.54f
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
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // 1. Sleek Top Gaming HUD
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GameHudTopBar(
                            state = state,
                            theme = theme,
                            primaryAccent = primaryAccent,
                            onOpenBurger = {
                                selectedDrawerTab = 0
                                scope.launch { drawerState.open() }
                            },
                            onOpenThemes = {
                                selectedDrawerTab = 2
                                scope.launch { drawerState.open() }
                            },
                            onRestart = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.retryLevel()
                            },
                            onOpenHelp = { showHowToPlay = true }
                        )

                        // 2. Compact Checks Budget & Feedback Strip (no awkward centered logo!)
                        GameStatusAndFeedbackStrip(
                            state = state,
                            theme = theme,
                            primaryAccent = primaryAccent,
                            onOpenHistory = {
                                selectedDrawerTab = 0
                                scope.launch { drawerState.open() }
                            }
                        )
                    }

                    // 3. Centerpiece 3D Puzzle Stage
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SecretVault3DRow(
                            secretOrder = state.secretOrder,
                            objectShape = state.levelSpec.objectShape,
                            levelNumber = state.levelSpec.levelNumber,
                            isRevealed = state.isLevelWon,
                            theme = theme,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        BottleShelf3DStage(
                            currentOrder = state.currentOrder,
                            objectShape = state.levelSpec.objectShape,
                            levelNumber = state.levelSpec.levelNumber,
                            theme = theme,
                            selectedIndex = state.selectedIndex,
                            lastSwapIndices = state.lastSwapIndices,
                            isInteractionLocked = state.isGameOver,
                            onBottleTap = { index ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.onBottleTapped(index)
                            },
                            onDirectSwap = { from, to ->
                                viewModel.onDirectSwap(from, to)
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Subtle gameplay hint below shelf
                        Text(
                            text = when {
                                state.selectedIndex != null ->
                                    stringResource(R.string.pick_second_bottle)
                                state.levelSpec.enforceOneSwapPerCheck && state.hasSwappedThisCheck ->
                                    stringResource(R.string.swap_locked_hint)
                                else ->
                                    stringResource(R.string.drag_or_tap_hint)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeutralTextSecondary.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                    }

                    // 4. Bottom Arcade Control Dock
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
    } else if (state.isLevelFailed) {
        LevelFailedDialog(
            state = state,
            theme = theme,
            onRetry = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.retryLevel()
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
    onOpenThemes: () -> Unit,
    onRestart: () -> Unit,
    onOpenHelp: () -> Unit
) {
    val difficultyColor = difficultyColor(state.levelSpec.difficulty, theme)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Burger Menu Button (Houses Move History, Levels 1-25, Themes)
        IconButton(
            onClick = onOpenBurger,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("burger_menu_button")
        ) {
            BadgedBox(
                badge = {
                    if (state.turnHistory.isNotEmpty()) {
                        Badge(
                            containerColor = primaryAccent,
                            contentColor = Color(0xFF141000)
                        ) {
                            Text(
                                text = "${state.turnHistory.size}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = stringResource(R.string.cd_open_menu),
                    tint = NeutralTextPrimary
                )
            }
        }

        // Center Level & Object Pill
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = theme.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.2.dp, theme.border),
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(horizontal = 4.dp)
                .clickable(onClick = onOpenBurger)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "LVL ${state.levelSpec.levelNumber}/25",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = primaryAccent
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = difficultyColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, difficultyColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = state.levelSpec.difficulty.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = difficultyColor,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = "${state.levelSpec.title} • ${state.levelSpec.objectShape.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Right quick icons: Theme, Restart, Help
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
                    tint = NeutralTextSecondary
                )
            }
            IconButton(
                onClick = onOpenHelp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("how_to_play_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.HelpOutline,
                    contentDescription = stringResource(R.string.cd_how_to_play),
                    tint = primaryAccent
                )
            }
        }
    }
}

@Composable
private fun GameStatusAndFeedbackStrip(
    state: GameState,
    theme: GameTheme,
    primaryAccent: Color,
    onOpenHistory: () -> Unit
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
        targetValue = if (pulseActive) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "feedback_pulse"
    )

    val checksLeft = state.checksRemaining
    val lowMoves = checksLeft <= 1 && !state.isLevelWon

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = bannerScale
                scaleY = bannerScale
            }
            .testTag("status_feedback_strip"),
        shape = RoundedCornerShape(18.dp),
        color = theme.surfaceElevated.copy(alpha = 0.88f),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (lowMoves) Color(0xFFFF6B6B) else theme.border
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Checks Remaining + Swap Mode Tag
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = if (lowMoves) Color(0xFFFF6B6B) else primaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$checksLeft / ${state.levelSpec.maxChecks} Checks Left",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (lowMoves) Color(0xFFFF8585) else NeutralTextPrimary
                    )
                }
                Text(
                    text = if (state.levelSpec.enforceOneSwapPerCheck) {
                        "1 Swap per Check • ${state.levelSpec.objectCount} Items"
                    } else {
                        "Free Swap • ${state.levelSpec.objectCount} Items"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralTextSecondary
                )
            }

            // Right: Live Check Feedback Pill (or History shortcut before first check)
            AnimatedContent(
                targetState = state.lastMatchCount,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "match_pill_anim"
            ) { matchCount ->
                if (matchCount == null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = theme.bgBottom.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, theme.border),
                        modifier = Modifier.clickable(onClick = onOpenHistory)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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
                                text = "Ready",
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.secondaryAccent
                            )
                        }
                    }
                } else {
                    val resultColor = when {
                        matchCount == state.levelSpec.objectCount -> theme.successAccent
                        matchCount == 0 -> Color(0xFFFF7A7A)
                        else -> primaryAccent
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = theme.bgBottom.copy(alpha = 0.78f),
                        border = BorderStroke(1.3.dp, resultColor.copy(alpha = 0.7f)),
                        modifier = Modifier.clickable(onClick = onOpenHistory)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.right_count_format, matchCount),
                                style = MaterialTheme.typography.labelLarge,
                                color = resultColor
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(state.levelSpec.objectCount) { pip ->
                                    val lit = pip < matchCount
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (lit) resultColor else theme.surface)
                                            .border(
                                                width = 1.dp,
                                                color = if (lit) Color.White.copy(alpha = 0.7f) else theme.border,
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
private fun GameActionDock(
    state: GameState,
    theme: GameTheme,
    primaryAccent: Color,
    onUndoSwap: () -> Unit,
    onCheckGuess: () -> Unit
) {
    val canUndo = !state.isGameOver && state.preSwapOrder != null
    val canCheck = !state.isGameOver && (!state.levelSpec.enforceOneSwapPerCheck || state.hasSwappedThisCheck)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onUndoSwap,
            enabled = canUndo,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (canUndo) NeutralTextSecondary else theme.border.copy(alpha = 0.45f)
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = NeutralTextPrimary,
                disabledContentColor = NeutralTextMuted
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            modifier = Modifier
                .weight(0.42f)
                .minimumInteractiveComponentSize()
                .testTag("undo_swap_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Undo,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_undo_swap),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }

        // Tactile 3D-beveled CHECK button
        Box(
            modifier = Modifier
                .weight(0.58f)
                .background(
                    color = if (canCheck) primaryAccent.copy(alpha = 0.65f) else theme.surface,
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(bottom = if (canCheck) 4.dp else 0.dp)
        ) {
            Button(
                onClick = onCheckGuess,
                enabled = canCheck,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryAccent,
                    contentColor = Color(0xFF141000),
                    disabledContainerColor = theme.surfaceElevated,
                    disabledContentColor = NeutralTextMuted
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("check_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_check),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun GameBurgerDrawer(
    state: GameState,
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    onCloseDrawer: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onSelectTheme: (GameTheme) -> Unit
) {
    val theme = state.selectedTheme

    ModalDrawerSheet(
        drawerContainerColor = theme.bgBottom,
        drawerContentColor = NeutralTextPrimary,
        modifier = Modifier.widthIn(max = 340.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = theme.primaryAccent
                )
                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_menu),
                        tint = NeutralTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = theme.surface,
                contentColor = theme.primaryAccent,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = theme.primaryAccent
                        )
                    }
                },
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                DrawerTab.entries.forEachIndexed { idx, tab ->
                    Tab(
                        selected = selectedTabIndex == idx,
                        onClick = { onSelectTab(idx) },
                        text = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    DrawerTab.HISTORY -> Icons.Filled.History
                                    DrawerTab.LEVELS -> Icons.Filled.GridView
                                    DrawerTab.THEMES -> Icons.Filled.Palette
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        selectedContentColor = theme.primaryAccent,
                        unselectedContentColor = NeutralTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (DrawerTab.entries[selectedTabIndex]) {
                DrawerTab.HISTORY -> DrawerHistoryTab(
                    history = state.turnHistory,
                    theme = theme
                )
                DrawerTab.LEVELS -> DrawerLevelsTab(
                    currentLevel = state.levelSpec.levelNumber,
                    unlockedLevel = state.unlockedLevel,
                    levelStars = state.levelStars,
                    theme = theme,
                    onSelectLevel = onSelectLevel
                )
                DrawerTab.THEMES -> DrawerThemesTab(
                    selectedTheme = theme,
                    onSelectTheme = onSelectTheme
                )
            }
        }
    }
}

@Composable
private fun DrawerHistoryTab(
    history: List<TurnHistoryEntry>,
    theme: GameTheme
) {
    if (history.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = theme.secondaryAccent.copy(alpha = 0.7f),
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = stringResource(R.string.history_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeutralTextPrimary
                )
                Text(
                    text = stringResource(R.string.history_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("drawer_history_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = history,
                key = { it.attemptNumber }
            ) { entry ->
                val isWin = entry.matchCount == entry.guessedOrder.size
                val badgeColor = when {
                    isWin -> theme.successAccent
                    entry.matchCount == 0 -> Color(0xFFFF7A7A)
                    else -> theme.primaryAccent
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = theme.surfaceElevated,
                    border = BorderStroke(1.dp, theme.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "#${entry.attemptNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.secondaryAccent
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                entry.guessedOrder.forEach { color ->
                                    Mini3DBottleDot(bottleColor = color)
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = theme.bgBottom.copy(alpha = 0.75f),
                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "${entry.matchCount} Right",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerLevelsTab(
    currentLevel: Int,
    unlockedLevel: Int,
    levelStars: Map<Int, Int>,
    theme: GameTheme,
    onSelectLevel: (Int) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("drawer_levels_grid")
    ) {
        items(LevelsRepository.allLevels, key = { it.levelNumber }) { spec ->
            val isUnlocked = spec.levelNumber <= unlockedLevel
            val isCurrent = spec.levelNumber == currentLevel
            val stars = levelStars[spec.levelNumber] ?: 0
            val diffColor = difficultyColor(spec.difficulty, theme)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = when {
                    isCurrent -> theme.primaryAccent.copy(alpha = 0.22f)
                    isUnlocked -> theme.surfaceElevated
                    else -> theme.surface.copy(alpha = 0.55f)
                },
                border = BorderStroke(
                    width = if (isCurrent) 2.dp else 1.dp,
                    color = when {
                        isCurrent -> theme.primaryAccent
                        spec.difficulty == DifficultyTier.BOSS && isUnlocked -> diffColor.copy(alpha = 0.7f)
                        else -> theme.border
                    }
                ),
                modifier = Modifier
                    .height(68.dp)
                    .clickable(enabled = isUnlocked) { onSelectLevel(spec.levelNumber) }
                    .testTag("level_cell_${spec.levelNumber}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (!isUnlocked) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = NeutralTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${spec.levelNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeutralTextMuted
                        )
                    } else {
                        Text(
                            text = "${spec.levelNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCurrent) theme.primaryAccent else NeutralTextPrimary
                        )
                        Text(
                            text = "${spec.objectCount}x",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = diffColor
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            repeat(3) { starIdx ->
                                Icon(
                                    imageVector = if (starIdx < stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = null,
                                    tint = if (starIdx < stars) theme.primaryAccent else NeutralTextMuted,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerThemesTab(
    selectedTheme: GameTheme,
    onSelectTheme: (GameTheme) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("drawer_themes_list")
    ) {
        items(GameTheme.entries) { candidate ->
            val isSelected = candidate == selectedTheme
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = candidate.surfaceElevated,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) candidate.primaryAccent else candidate.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectTheme(candidate) }
                    .testTag("theme_option_${candidate.name}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = candidate.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = NeutralTextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                candidate.bgTop,
                                candidate.shelfTop,
                                candidate.secondaryAccent,
                                candidate.primaryAccent
                            ).forEach { swatch ->
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                                )
                            }
                        }
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = candidate.primaryAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Mini3DBottleDot(bottleColor: BottleColor) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val r = size.minDimension / 2f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    bottleColor.highlightColor,
                    bottleColor.primaryColor,
                    bottleColor.shadowColor
                ),
                center = Offset(size.width * 0.35f, size.height * 0.30f),
                radius = r * 1.15f
            ),
            radius = r
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = r * 0.22f,
            center = Offset(size.width * 0.34f, size.height * 0.30f)
        )
    }
}

@Composable
private fun LevelWonDialog(
    state: GameState,
    theme: GameTheme,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit
) {
    val hasNext = state.levelSpec.levelNumber < LevelsRepository.allLevels.size

    AlertDialog(
        onDismissRequest = {},
        containerColor = theme.surface,
        titleContentColor = NeutralTextPrimary,
        textContentColor = NeutralTextSecondary,
        shape = RoundedCornerShape(26.dp),
        icon = {
            Surface(
                shape = CircleShape,
                color = theme.primaryAccent.copy(alpha = 0.18f),
                border = BorderStroke(2.dp, theme.primaryAccent)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = theme.primaryAccent,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(34.dp)
                )
            }
        },
        title = {
            Text(
                text = if (hasNext) {
                    stringResource(R.string.level_cleared_title, state.levelSpec.levelNumber)
                } else {
                    stringResource(R.string.campaign_complete_title)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = theme.successAccent,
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
                // Earned 1-3 Stars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { idx ->
                        val earned = idx < state.earnedStars
                        Icon(
                            imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = if (earned) theme.primaryAccent else NeutralTextMuted,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(
                        R.string.level_cleared_subtitle,
                        state.checksUsed,
                        state.levelSpec.maxChecks
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NeutralTextPrimary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = theme.bgBottom.copy(alpha = 0.72f),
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
                            color = theme.primaryAccent
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            state.secretOrder.forEach { color ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Mini3DBottleDot(bottleColor = color)
                                    Text(
                                        text = color.shortCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeutralTextSecondary
                                    )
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
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeutralTextPrimary),
                    modifier = Modifier
                        .weight(0.42f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_replay))
                }
                Button(
                    onClick = if (hasNext) onNextLevel else onReplay,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.primaryAccent,
                        contentColor = Color(0xFF141000)
                    ),
                    modifier = Modifier
                        .weight(0.58f)
                        .minimumInteractiveComponentSize()
                        .testTag("next_level_button")
                ) {
                    Text(
                        text = if (hasNext) {
                            stringResource(R.string.action_next_level)
                        } else {
                            stringResource(R.string.action_play_again)
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (hasNext) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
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
    onRetry: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        containerColor = theme.surface,
        titleContentColor = NeutralTextPrimary,
        textContentColor = NeutralTextSecondary,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(R.string.out_of_checks_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFFF7A7A),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = stringResource(
                    R.string.out_of_checks_subtitle,
                    state.levelSpec.levelNumber,
                    state.lastMatchCount ?: 0,
                    state.levelSpec.objectCount
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = NeutralTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.primaryAccent,
                    contentColor = Color(0xFF141000)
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
                    style = MaterialTheme.typography.titleMedium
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
        titleContentColor = NeutralTextPrimary,
        textContentColor = NeutralTextSecondary,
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
                RuleLine("1", "Crack the hidden 3D sequence across 25 progressive levels (3 items in Levels 1–5, 4 in 6–16, and 5 in 17–25).", theme)
                RuleLine("2", "Drag any 3D object directly onto another—or tap two objects—to swap them smoothly.", theme)
                RuleLine("3", "Tap CHECK to see how many items are in the exact right spot before running out of checks.", theme)
                RuleLine("4", "Open the top-left Menu anytime to view Move History, switch Levels, or change Game Themes!", theme)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.primaryAccent,
                    contentColor = Color(0xFF141000)
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = stringResource(R.string.how_to_play_got_it),
                    style = MaterialTheme.typography.labelLarge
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
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = NeutralTextSecondary
        )
    }
}

private fun difficultyColor(tier: DifficultyTier, theme: GameTheme): Color = when (tier) {
    DifficultyTier.EASY -> theme.successAccent
    DifficultyTier.MEDIUM -> theme.secondaryAccent
    DifficultyTier.HARD -> Color(0xFFFF9F43)
    DifficultyTier.BOSS -> Color(0xFFFF4D8D)
}
