package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BottleColor
import com.example.model.DifficultyTier
import com.example.model.GameState
import com.example.model.GameTheme
import com.example.model.LevelsRepository
import com.example.model.PuzzleType
import com.example.ui.theme.NeutralTextMuted
import com.example.ui.theme.NeutralTextPrimary
import com.example.ui.theme.NeutralTextSecondary

enum class DrawerTab(val title: String) {
    LEVELS("2,000 Levels"),
    THEMES("Themes")
}

@Composable
fun GameBurgerDrawer(
    state: GameState,
    sandboxUnlockByMode: Map<PuzzleType, Boolean>,
    selectedTabIndex: Int,
    userDisplayName: String?,
    userEmail: String?,
    onSelectTab: (Int) -> Unit,
    onCloseDrawer: () -> Unit,
    onSelectLevel: (PuzzleType, Int) -> Unit,
    onToggleSandboxUnlockAll: (PuzzleType) -> Unit,
    onSelectTheme: (GameTheme) -> Unit,
    onSignOut: () -> Unit
) {
    val theme = state.selectedTheme
    val clampedTab = selectedTabIndex.coerceIn(0, DrawerTab.entries.lastIndex)

    ModalDrawerSheet(
        drawerContainerColor = theme.bgBottom,
        drawerContentColor = NeutralTextPrimary,
        modifier = Modifier.widthIn(max = 352.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = theme.primaryAccent
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFD54F).copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFE066),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${state.totalStarsEarned}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFE066)
                            )
                        }
                    }
                }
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

            // Player Cloud Account Card + Sign Out
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = theme.surfaceElevated,
                border = BorderStroke(1.dp, theme.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = theme.secondaryAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = userDisplayName?.takeIf { it.isNotBlank() } ?: "Player",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeutralTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = userEmail?.takeIf { it.isNotBlank() } ?: "Cloud Save Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeutralTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, theme.border),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.action_sign_out),
                            tint = NeutralTextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            TabRow(
                selectedTabIndex = clampedTab,
                containerColor = theme.surface,
                contentColor = theme.primaryAccent,
                indicator = { tabPositions ->
                    if (clampedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[clampedTab]),
                            color = theme.primaryAccent
                        )
                    }
                },
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                DrawerTab.entries.forEachIndexed { idx, tab ->
                    Tab(
                        selected = clampedTab == idx,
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

            when (DrawerTab.entries[clampedTab]) {
                DrawerTab.LEVELS -> DrawerLevelsTab(
                    state = state,
                    sandboxUnlockByMode = sandboxUnlockByMode,
                    theme = theme,
                    onToggleSandbox = onToggleSandboxUnlockAll,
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
private fun DrawerLevelsTab(
    state: GameState,
    sandboxUnlockByMode: Map<PuzzleType, Boolean>,
    theme: GameTheme,
    onToggleSandbox: (PuzzleType) -> Unit,
    onSelectLevel: (PuzzleType, Int) -> Unit
) {
    var browsedMode by remember(state.effectivePuzzleType) { mutableStateOf(state.effectivePuzzleType) }
    val unlockedForBrowsed = state.unlockedLevelFor(browsedMode)
    val levelStarsForBrowsed = state.levelStarsFor(browsedMode)
    val canUnlockAll = state.canUnlockAllFor(browsedMode)
    val isSandboxEnabled = canUnlockAll && (sandboxUnlockByMode[browsedMode] == true)
    val currentLevelInBrowsed = if (browsedMode == state.effectivePuzzleType) {
        state.levelSpec.levelNumber
    } else {
        unlockedForBrowsed
    }

    val initialChapter = ((currentLevelInBrowsed - 1) / 100).coerceIn(0, 9)
    var selectedChapter by remember(browsedMode, currentLevelInBrowsed) { mutableIntStateOf(initialChapter) }

    val infiniteTransition = rememberInfiniteTransition(label = "star_twinkle")
    val starGlowScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_glow"
    )

    val startLevel = selectedChapter * 100 + 1
    val endLevel = ((selectedChapter + 1) * 100).coerceAtMost(LevelsRepository.LEVELS_PER_SIDE)
    val chapterLevels = remember(browsedMode, selectedChapter) {
        LevelsRepository.getLevels(browsedMode).subList(startLevel - 1, endLevel)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 1. Campaign Switcher: 1,000 Color Bottles vs 1,000 Number Locks
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(PuzzleType.COLORS, PuzzleType.NUMBERS).forEach { mode ->
                val selected = browsedMode == mode
                val modeColor = if (mode == PuzzleType.NUMBERS) theme.secondaryAccent else theme.primaryAccent
                val modeUnlocked = state.unlockedLevelFor(mode)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) modeColor.copy(alpha = 0.22f) else theme.surface,
                    border = BorderStroke(
                        width = if (selected) 1.6.dp else 1.dp,
                        color = if (selected) modeColor else theme.border
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { browsedMode = mode }
                        .testTag(if (mode == PuzzleType.NUMBERS) "drawer_mode_numbers" else "drawer_mode_colors")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (mode == PuzzleType.NUMBERS) Icons.Filled.Dialpad else Icons.Filled.GridView,
                            contentDescription = null,
                            tint = if (selected) modeColor else NeutralTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = if (mode == PuzzleType.NUMBERS) "Numbers (1K)" else "Bottles (1K)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) modeColor else NeutralTextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "$modeUnlocked/1000",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = NeutralTextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Per-Side Unlock All 1,000 Button (Locked until Level 786 is passed on that side)
        val browsedName = if (browsedMode == PuzzleType.NUMBERS) "Numbers" else "Bottles"
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (canUnlockAll) theme.surfaceElevated else theme.surface.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, if (canUnlockAll) theme.primaryAccent.copy(alpha = 0.65f) else theme.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isSandboxEnabled) Icons.Filled.LockOpen else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = when {
                            isSandboxEnabled -> theme.primaryAccent
                            canUnlockAll -> NeutralTextPrimary
                            else -> NeutralTextMuted
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = if (canUnlockAll) {
                                "Unlock All 1,000 ($browsedName)"
                            } else {
                                "Unlock All after Lvl 786"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (canUnlockAll) NeutralTextPrimary else NeutralTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (canUnlockAll) {
                                "Jump to any $browsedName level or Lvl 1000"
                            } else {
                                "$browsedName progress: $unlockedForBrowsed/${LevelsRepository.UNLOCK_ALL_THRESHOLD} required"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (canUnlockAll) NeutralTextSecondary else NeutralTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = isSandboxEnabled,
                    enabled = canUnlockAll,
                    onCheckedChange = { onToggleSandbox(browsedMode) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF141000),
                        checkedTrackColor = theme.primaryAccent
                    ),
                    modifier = Modifier.testTag("sandbox_unlock_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (chapter in 0 until 10) {
                val cStart = chapter * 100 + 1
                val cEnd = (chapter + 1) * 100
                val isSelected = selectedChapter == chapter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedChapter = chapter },
                    label = {
                        Text(
                            text = if (chapter == 9) "901–1K" else "$cStart–$cEnd",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = theme.surface,
                        selectedContainerColor = theme.primaryAccent,
                        labelColor = NeutralTextSecondary,
                        selectedLabelColor = Color(0xFF141000)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = theme.border,
                        selectedBorderColor = theme.primaryAccent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("drawer_levels_grid")
        ) {
            items(chapterLevels, key = { "${browsedMode.name}_${it.levelNumber}" }) { spec ->
                val isUnlocked = isSandboxEnabled || spec.levelNumber <= unlockedForBrowsed
                val isCurrent = browsedMode == state.effectivePuzzleType &&
                    spec.levelNumber == state.levelSpec.levelNumber
                val stars = levelStarsForBrowsed[spec.levelNumber] ?: 0
                val isHatTrick = spec.isHatTrick
                val diffColor = drawerDifficultyColor(spec.difficulty, theme)
                val brightGold = Color(0xFFFFDF4D)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isHatTrick -> Color(0xFF4A1942)
                        isCurrent -> theme.primaryAccent.copy(alpha = 0.24f)
                        isUnlocked -> theme.surfaceElevated
                        else -> theme.surface.copy(alpha = 0.52f)
                    },
                    border = BorderStroke(
                        width = if (isCurrent || isHatTrick) 2.dp else 1.dp,
                        color = when {
                            isHatTrick -> brightGold
                            isCurrent -> theme.primaryAccent
                            spec.difficulty in setOf(DifficultyTier.BOSS, DifficultyTier.EXPERT) && isUnlocked ->
                                diffColor.copy(alpha = 0.75f)
                            else -> theme.border
                        }
                    ),
                    modifier = Modifier
                        .height(74.dp)
                        .clickable(enabled = isUnlocked) { onSelectLevel(browsedMode, spec.levelNumber) }
                        .testTag("level_cell_${spec.levelNumber}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (isHatTrick) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = brightGold,
                                modifier = Modifier
                                    .size(16.dp)
                                    .graphicsLayer {
                                        scaleX = starGlowScale
                                        scaleY = starGlowScale
                                    }
                            )
                        } else if (!isUnlocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = NeutralTextMuted,
                                modifier = Modifier.size(13.dp)
                            )
                        }

                        Text(
                            text = if (isHatTrick) "1000" else "${spec.levelNumber}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (spec.levelNumber >= 1000) 14.sp else 16.sp
                            ),
                            color = when {
                                isHatTrick -> brightGold
                                isCurrent -> theme.primaryAccent
                                isUnlocked -> NeutralTextPrimary
                                else -> NeutralTextMuted
                            }
                        )
                        val typeTag = if (spec.puzzleType == PuzzleType.NUMBERS) "NUM" else "${spec.objectCount}x"
                        Text(
                            text = if (isHatTrick) "HAT-TRICK" else typeTag,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (isHatTrick) brightGold else diffColor
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(1.dp),
                            modifier = Modifier.graphicsLayer {
                                if (stars > 0) {
                                    scaleX = starGlowScale
                                    scaleY = starGlowScale
                                }
                            }
                        ) {
                            repeat(3) { starIdx ->
                                val lit = starIdx < stars
                                Icon(
                                    imageVector = if (lit) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = null,
                                    tint = when {
                                        lit -> brightGold
                                        isUnlocked -> brightGold.copy(alpha = 0.42f)
                                        else -> NeutralTextMuted.copy(alpha = 0.45f)
                                    },
                                    modifier = Modifier.size(12.dp)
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
fun Mini3DBottleDot(bottleColor: BottleColor) {
    Canvas(modifier = Modifier.size(15.dp)) {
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

fun drawerDifficultyColor(tier: DifficultyTier, theme: GameTheme): Color = when (tier) {
    DifficultyTier.EASY -> theme.successAccent
    DifficultyTier.MEDIUM -> theme.secondaryAccent
    DifficultyTier.HARD -> Color(0xFFFF9F43)
    DifficultyTier.EXPERT -> Color(0xFFFF5E7E)
    DifficultyTier.BOSS -> Color(0xFFFF4D8D)
    DifficultyTier.HAT_TRICK -> Color(0xFFFFDF4D)
}
