package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.model.LevelSpec
import com.example.model.LevelsRepository
import com.example.model.PuzzleType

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
    val starBadgeColor = if (theme.isLight) Color(0xFFD97706) else Color(0xFFFFD54F)

    ModalDrawerSheet(
        drawerContainerColor = theme.bgBottom,
        drawerContentColor = theme.textPrimary,
        modifier = Modifier.widthIn(max = 356.dp)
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
                        color = theme.primaryAccent,
                        maxLines = 1,
                        softWrap = false
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = starBadgeColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, starBadgeColor.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = starBadgeColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${state.totalStarsEarned}",
                                style = MaterialTheme.typography.labelSmall,
                                color = starBadgeColor,
                                maxLines = 1,
                                softWrap = false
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
                        tint = theme.textSecondary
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
                                color = theme.textPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = userEmail?.takeIf { it.isNotBlank() } ?: "Cloud Save Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary,
                                maxLines = 1,
                                softWrap = false,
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
                            tint = theme.textPrimary,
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
                                maxLines = 1,
                                softWrap = false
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
                        unselectedContentColor = theme.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                    color = if (selected) modeColor.copy(alpha = 0.20f) else theme.surface,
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
                            tint = if (selected) modeColor else theme.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = if (mode == PuzzleType.NUMBERS) "Numbers (1K)" else "Bottles (1K)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) modeColor else theme.textPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$modeUnlocked/1000",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = theme.textSecondary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Creative Mode / Chapter Illustration Banner
        val bannerRes = when {
            selectedChapter == 9 -> R.drawable.img_hat_trick_finale
            browsedMode == PuzzleType.NUMBERS -> R.drawable.img_numbers_chapter
            else -> R.drawable.img_bottles_chapter
        }
        val bannerTitle = when {
            selectedChapter == 9 && browsedMode == PuzzleType.NUMBERS -> "Number Hat-Trick Chapter"
            selectedChapter == 9 -> "Bottle Hat-Trick Chapter"
            browsedMode == PuzzleType.NUMBERS -> "Number Locks • $startLevel–$endLevel"
            else -> "Color Bottles • $startLevel–$endLevel"
        }
        val chapterStarsEarned = remember(browsedMode, selectedChapter, levelStarsForBrowsed) {
            (startLevel..endLevel).sumOf { levelStarsForBrowsed[it] ?: 0 }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (selectedChapter == 9) Color(0xFFFFD54F) else theme.border),
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = bannerRes),
                    contentDescription = bannerTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xDE090B1A),
                                    Color(0x99090B1A),
                                    Color(0x44090B1A)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = bannerTitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DifficultyLegendDot(
                                color = Color(0xFFFF8A00),
                                label = "Hard"
                            )
                            DifficultyLegendDot(
                                color = Color(0xFFFF3D71),
                                label = "Extra Hard"
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xCC111428),
                        border = BorderStroke(1.dp, Color(0xFFFFDF4D).copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFDF4D),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "$chapterStarsEarned/300",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFFDF4D),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Per-Side Unlock All 1,000 Button (Locked until Level 786 is passed on that side)
        val browsedName = if (browsedMode == PuzzleType.NUMBERS) "Numbers" else "Bottles"
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (canUnlockAll) theme.surfaceElevated else theme.surface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, if (canUnlockAll) theme.primaryAccent.copy(alpha = 0.65f) else theme.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 5.dp),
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
                            canUnlockAll -> theme.textPrimary
                            else -> theme.textMuted
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = if (canUnlockAll) {
                                "Unlock All 1K ($browsedName)"
                            } else {
                                "Unlock All after Lvl 786"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (canUnlockAll) theme.textPrimary else theme.textSecondary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (canUnlockAll) {
                                "Jump to any $browsedName level"
                            } else {
                                "$browsedName: $unlockedForBrowsed/${LevelsRepository.UNLOCK_ALL_THRESHOLD}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (canUnlockAll) theme.textSecondary else theme.textMuted,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = isSandboxEnabled,
                    enabled = canUnlockAll,
                    onCheckedChange = { onToggleSandbox(browsedMode) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = theme.onPrimaryAccent,
                        checkedTrackColor = theme.primaryAccent
                    ),
                    modifier = Modifier.testTag("sandbox_unlock_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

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
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = theme.surface,
                        selectedContainerColor = theme.primaryAccent,
                        labelColor = theme.textSecondary,
                        selectedLabelColor = theme.onPrimaryAccent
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

        Spacer(modifier = Modifier.height(6.dp))

        // 3 columns for spacious creative illustrations, hard/extra-hard badges, and zero wrapped text!
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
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

                CreativeLevelGridCard(
                    spec = spec,
                    isUnlocked = isUnlocked,
                    isCurrent = isCurrent,
                    stars = stars,
                    starGlowScale = starGlowScale,
                    theme = theme,
                    onClick = { onSelectLevel(browsedMode, spec.levelNumber) }
                )
            }
        }
    }
}

@Composable
private fun DifficultyLegendDot(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun CreativeLevelGridCard(
    spec: LevelSpec,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    stars: Int,
    starGlowScale: Float,
    theme: GameTheme,
    onClick: () -> Unit
) {
    val isHatTrick = spec.isHatTrick
    val isHard = spec.difficulty == DifficultyTier.HARD
    val isExtraHard = spec.difficulty == DifficultyTier.EXPERT
    val isBoss = spec.difficulty == DifficultyTier.BOSS
    val isHighlightedChallenge = isHard || isExtraHard || isBoss || isHatTrick

    val hardColor = Color(0xFFFF8A00)
    val extraHardColor = Color(0xFFFF3D71)
    val bossColor = Color(0xFFD946EF)
    val brightGold = if (theme.isLight) Color(0xFFD97706) else Color(0xFFFFDF4D)
    val diffColor = drawerDifficultyColor(spec.difficulty, theme)

    val cardBgColor = when {
        isHatTrick -> Color(0xFF451946)
        isCurrent -> theme.primaryAccent.copy(alpha = if (theme.isLight) 0.14f else 0.24f)
        isExtraHard -> extraHardColor.copy(alpha = if (theme.isLight) 0.12f else 0.18f)
        isBoss -> bossColor.copy(alpha = if (theme.isLight) 0.12f else 0.17f)
        isHard -> hardColor.copy(alpha = if (theme.isLight) 0.11f else 0.16f)
        isUnlocked -> theme.surfaceElevated
        else -> theme.surface.copy(alpha = if (theme.isLight) 0.72f else 0.56f)
    }

    val cardBorderColor = when {
        isHatTrick -> Color(0xFFFFDF4D)
        isCurrent -> theme.primaryAccent
        isExtraHard -> extraHardColor.copy(alpha = if (isUnlocked) 0.92f else 0.50f)
        isBoss -> bossColor.copy(alpha = if (isUnlocked) 0.92f else 0.50f)
        isHard -> hardColor.copy(alpha = if (isUnlocked) 0.85f else 0.45f)
        else -> theme.border
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardBgColor,
        border = BorderStroke(
            width = if (isCurrent || isHatTrick || isExtraHard || isBoss) 1.8.dp else if (isHard) 1.5.dp else 1.dp,
            color = cardBorderColor
        ),
        modifier = Modifier
            .height(104.dp)
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("level_cell_${spec.levelNumber}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 5.dp)
        ) {
            // Top-left challenge / difficulty pill ONLY when Hard, Extra Hard, Boss, or Hat-Trick
            if (isHighlightedChallenge) {
                val badgeText = when (spec.difficulty) {
                    DifficultyTier.HARD -> "HARD"
                    DifficultyTier.EXPERT -> "X-HARD"
                    DifficultyTier.BOSS -> "BOSS"
                    DifficultyTier.HAT_TRICK -> "FINALE"
                    else -> ""
                }
                val badgeAccent = when (spec.difficulty) {
                    DifficultyTier.HAT_TRICK -> Color(0xFFFFDF4D)
                    else -> diffColor
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeAccent.copy(alpha = if (theme.isLight && !isHatTrick) 0.16f else 0.24f),
                    border = BorderStroke(0.8.dp, badgeAccent.copy(alpha = 0.75f)),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = drawerDifficultyIcon(spec.difficulty),
                            contentDescription = spec.difficulty.label,
                            tint = badgeAccent,
                            modifier = Modifier.size(9.dp)
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = badgeAccent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            } else {
                // Subtle level slot count chip on normal/easy levels
                val typeTag = if (spec.puzzleType == PuzzleType.NUMBERS) "${spec.objectCount}D" else "${spec.objectCount}x"
                Text(
                    text = typeTag,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isUnlocked) theme.textSecondary else theme.textMuted,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 2.dp)
                )
            }

            // Top-right Lock / Active indicator
            if (!isUnlocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = theme.textMuted,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(12.dp)
                )
            }

            // Centerpiece: Creative level illustration + Level number
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(top = 10.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (isHatTrick) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFFFDF4D),
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                scaleX = starGlowScale
                                scaleY = starGlowScale
                            }
                    )
                } else {
                    LevelCardCreativeArtwork(
                        spec = spec,
                        isUnlocked = isUnlocked,
                        theme = theme
                    )
                }

                Text(
                    text = "${spec.levelNumber}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = if (spec.levelNumber >= 1000) 13.sp else 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = when {
                        isHatTrick -> Color(0xFFFFDF4D)
                        isCurrent -> theme.primaryAccent
                        isUnlocked -> theme.textPrimary
                        else -> theme.textMuted
                    },
                    maxLines = 1,
                    softWrap = false
                )
            }

            // Bottom Stars Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .graphicsLayer {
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
                            isUnlocked -> brightGold.copy(alpha = 0.40f)
                            else -> theme.textMuted.copy(alpha = 0.42f)
                        },
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelCardCreativeArtwork(
    spec: LevelSpec,
    isUnlocked: Boolean,
    theme: GameTheme
) {
    val palette = BottleColor.entries
    val mainColor = palette[(spec.levelNumber - 1) % palette.size]
    val alphaScale = if (isUnlocked) 1f else 0.45f

    if (spec.puzzleType == PuzzleType.NUMBERS) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .graphicsLayer { alpha = alphaScale },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val ringColor = when (spec.difficulty) {
                    DifficultyTier.EXPERT -> Color(0xFFFF3D71)
                    DifficultyTier.BOSS -> Color(0xFFD946EF)
                    DifficultyTier.HARD -> Color(0xFFFF8A00)
                    else -> theme.secondaryAccent
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            mainColor.highlightColor.copy(alpha = 0.36f),
                            theme.bgBottom
                        )
                    ),
                    radius = r * 0.92f
                )
                drawCircle(
                    color = ringColor,
                    radius = r * 0.88f,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.35f),
                    radius = r * 0.62f,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            Text(
                text = if (spec.levelNumber == 7) "7855" else "${spec.objectCount}D",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (spec.levelNumber == 7) 7.sp else 9.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (theme.isLight) Color.White else theme.textPrimary,
                maxLines = 1,
                softWrap = false
            )
        }
    } else {
        Canvas(
            modifier = Modifier
                .size(width = 24.dp, height = 32.dp)
                .graphicsLayer { alpha = alphaScale }
        ) {
            draw3DCollectibleObject(
                shape = spec.objectShape,
                bottleColor = mainColor,
                levelVariant = spec.levelNumber,
                isSelected = false,
                isHighlightedSwap = false,
                highlightRingColor = theme.primaryAccent,
                fizzPhase = 0.35f,
                liftFraction = 0f,
                isCompact = true
            )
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
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = candidate.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = candidate.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = candidate.primaryAccent.copy(alpha = 0.16f),
                                border = BorderStroke(0.8.dp, candidate.primaryAccent.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = if (candidate.isLight) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = null,
                                        tint = candidate.primaryAccent,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = if (candidate.isLight) "LIGHT" else "DARK",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = candidate.primaryAccent,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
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
                                        .border(
                                            width = 1.dp,
                                            color = candidate.textPrimary.copy(alpha = 0.28f),
                                            shape = CircleShape
                                        )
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
    DifficultyTier.HARD -> if (theme.isLight) Color(0xFFEA580C) else Color(0xFFFF9F43)
    DifficultyTier.EXPERT -> if (theme.isLight) Color(0xFFE11D48) else Color(0xFFFF3D71)
    DifficultyTier.BOSS -> if (theme.isLight) Color(0xFFC026D3) else Color(0xFFE879F9)
    DifficultyTier.HAT_TRICK -> if (theme.isLight) Color(0xFFD97706) else Color(0xFFFFDF4D)
}

fun drawerDifficultyIcon(tier: DifficultyTier): ImageVector = when (tier) {
    DifficultyTier.EASY -> Icons.Filled.Spa
    DifficultyTier.MEDIUM -> Icons.Filled.Tune
    DifficultyTier.HARD -> Icons.Filled.LocalFireDepartment
    DifficultyTier.EXPERT -> Icons.Filled.Whatshot
    DifficultyTier.BOSS -> Icons.Filled.WorkspacePremium
    DifficultyTier.HAT_TRICK -> Icons.Filled.EmojiEvents
}
