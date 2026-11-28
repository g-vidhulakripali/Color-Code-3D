package com.example.model

import androidx.compose.ui.graphics.Color

enum class GameTheme(
    val displayName: String,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val spotlightHex: Long,
    val surfaceHex: Long,
    val surfaceElevatedHex: Long,
    val borderHex: Long,
    val shelfTopHex: Long,
    val shelfFrontHex: Long,
    val shelfBottomHex: Long,
    val primaryAccentHex: Long,
    val secondaryAccentHex: Long,
    val successAccentHex: Long
) {
    NEON_ARCADE(
        displayName = "Neon Arcade",
        bgTopHex = 0xFF1B1D3F,
        bgBottomHex = 0xFF0E1024,
        spotlightHex = 0xFF22D3EE,
        surfaceHex = 0xFF22254A,
        surfaceElevatedHex = 0xFF2D3163,
        borderHex = 0xFF42488A,
        shelfTopHex = 0xFF3E447E,
        shelfFrontHex = 0xFF252852,
        shelfBottomHex = 0xFF141633,
        primaryAccentHex = 0xFFFFC93C,
        secondaryAccentHex = 0xFF22D3EE,
        successAccentHex = 0xFF2EE59D
    ),
    CYBER_LAB(
        displayName = "Cyber Lab",
        bgTopHex = 0xFF0E292E,
        bgBottomHex = 0xFF081418,
        spotlightHex = 0xFF10B981,
        surfaceHex = 0xFF133339,
        surfaceElevatedHex = 0xFF1B454D,
        borderHex = 0xFF2A6773,
        shelfTopHex = 0xFF245963,
        shelfFrontHex = 0xFF13373E,
        shelfBottomHex = 0xFF0A2024,
        primaryAccentHex = 0xFF34D399,
        secondaryAccentHex = 0xFF38BDF8,
        successAccentHex = 0xFFA3E635
    ),
    SUNSET_LOUNGE(
        displayName = "Sunset Lounge",
        bgTopHex = 0xFF33182D,
        bgBottomHex = 0xFF170B17,
        spotlightHex = 0xFFFF6B6B,
        surfaceHex = 0xFF3D1E37,
        surfaceElevatedHex = 0xFF4F2747,
        borderHex = 0xFF753B68,
        shelfTopHex = 0xFF663459,
        shelfFrontHex = 0xFF421F39,
        shelfBottomHex = 0xFF240F20,
        primaryAccentHex = 0xFFFFB74D,
        secondaryAccentHex = 0xFFFF6B8B,
        successAccentHex = 0xFF4ADE80
    ),
    CANDY_POP(
        displayName = "Candy Pop",
        bgTopHex = 0xFF2A1947,
        bgBottomHex = 0xFF150C26,
        spotlightHex = 0xFFFF66B2,
        surfaceHex = 0xFF352159,
        surfaceElevatedHex = 0xFF462C75,
        borderHex = 0xFF6B47AB,
        shelfTopHex = 0xFF5D3E96,
        shelfFrontHex = 0xFF3B2463,
        shelfBottomHex = 0xFF20123A,
        primaryAccentHex = 0xFFFF85C0,
        secondaryAccentHex = 0xFF67E8F9,
        successAccentHex = 0xFF5EEAD4
    );

    val bgTop: Color get() = Color(bgTopHex)
    val bgBottom: Color get() = Color(bgBottomHex)
    val spotlight: Color get() = Color(spotlightHex)
    val surface: Color get() = Color(surfaceHex)
    val surfaceElevated: Color get() = Color(surfaceElevatedHex)
    val border: Color get() = Color(borderHex)
    val shelfTop: Color get() = Color(shelfTopHex)
    val shelfFront: Color get() = Color(shelfFrontHex)
    val shelfBottom: Color get() = Color(shelfBottomHex)
    val primaryAccent: Color get() = Color(primaryAccentHex)
    val secondaryAccent: Color get() = Color(secondaryAccentHex)
    val successAccent: Color get() = Color(successAccentHex)
}
