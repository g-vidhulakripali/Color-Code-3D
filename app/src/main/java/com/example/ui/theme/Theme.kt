package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorCodeDarkScheme = darkColorScheme(
    primary = CheckGold,
    onPrimary = Color(0xFF1A1400),
    primaryContainer = Color(0xFF47370A),
    onPrimaryContainer = CheckGold,
    secondary = TeamBoysPrimary,
    onSecondary = Color(0xFF04262E),
    secondaryContainer = TeamBoysContainer,
    onSecondaryContainer = TeamBoysGlow,
    tertiary = TeamGirlsPrimary,
    onTertiary = Color(0xFF330618),
    tertiaryContainer = TeamGirlsContainer,
    onTertiaryContainer = TeamGirlsGlow,
    background = StudioDeepBg,
    onBackground = NeutralTextPrimary,
    surface = StudioSurface,
    onSurface = NeutralTextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = NeutralTextSecondary,
    outline = StudioBorder,
    outlineVariant = Color(0xFF2B305C)
)

@Composable
fun ColorCodeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ColorCodeDarkScheme,
        typography = ColorCodeTypography,
        content = content
    )
}
