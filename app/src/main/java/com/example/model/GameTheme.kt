package com.example.model

import androidx.compose.ui.graphics.Color

enum class GameTheme(
    val displayName: String,
    val isLight: Boolean,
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
    val successAccentHex: Long,
    val textPrimaryHex: Long,
    val textSecondaryHex: Long,
    val textMutedHex: Long,
    val onPrimaryAccentHex: Long
) {
    // --- DARK MODE THEMES ---
    NEON_ARCADE(
        displayName = "Neon Arcade",
        isLight = false,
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
        successAccentHex = 0xFF2EE59D,
        textPrimaryHex = 0xFFF8FAFC,
        textSecondaryHex = 0xFFB3BBE0,
        textMutedHex = 0xFF7B84B0,
        onPrimaryAccentHex = 0xFF141000
    ),
    CYBER_LAB(
        displayName = "Cyber Lab",
        isLight = false,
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
        successAccentHex = 0xFFA3E635,
        textPrimaryHex = 0xFFF4FBF9,
        textSecondaryHex = 0xFFA7D3CA,
        textMutedHex = 0xFF6B9C94,
        onPrimaryAccentHex = 0xFF032219
    ),
    SUNSET_LOUNGE(
        displayName = "Sunset Lounge",
        isLight = false,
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
        successAccentHex = 0xFF4ADE80,
        textPrimaryHex = 0xFFFFF7F9,
        textSecondaryHex = 0xFFE2B7CC,
        textMutedHex = 0xFFA3768F,
        onPrimaryAccentHex = 0xFF241100
    ),
    CANDY_POP(
        displayName = "Candy Pop",
        isLight = false,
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
        successAccentHex = 0xFF5EEAD4,
        textPrimaryHex = 0xFFFBF7FF,
        textSecondaryHex = 0xFFCDBCEB,
        textMutedHex = 0xFF9380BA,
        onPrimaryAccentHex = 0xFF280519
    ),

    // --- LIGHT MODE THEMES ---
    DAYLIGHT_STUDIO(
        displayName = "Daylight Studio",
        isLight = true,
        bgTopHex = 0xFFF7F9FD,
        bgBottomHex = 0xFFE9EFFA,
        spotlightHex = 0xFF60A5FA,
        surfaceHex = 0xFFFFFFFF,
        surfaceElevatedHex = 0xFFF1F5FB,
        borderHex = 0xFFCBD5E8,
        shelfTopHex = 0xFFDCE6F7,
        shelfFrontHex = 0xFFB8C9E8,
        shelfBottomHex = 0xFF94ABD6,
        primaryAccentHex = 0xFF2563EB,
        secondaryAccentHex = 0xFF0284C7,
        successAccentHex = 0xFF059669,
        textPrimaryHex = 0xFF0F172A,
        textSecondaryHex = 0xFF475569,
        textMutedHex = 0xFF8A98AC,
        onPrimaryAccentHex = 0xFFFFFFFF
    ),
    MINT_BREEZE(
        displayName = "Mint Breeze",
        isLight = true,
        bgTopHex = 0xFFF1FDF8,
        bgBottomHex = 0xFFDDF6EC,
        spotlightHex = 0xFF34D399,
        surfaceHex = 0xFFFFFFFF,
        surfaceElevatedHex = 0xFFECFBF4,
        borderHex = 0xFFB2DFCE,
        shelfTopHex = 0xFFC7EFE0,
        shelfFrontHex = 0xFF9ADBC3,
        shelfBottomHex = 0xFF72C0A4,
        primaryAccentHex = 0xFF0D9488,
        secondaryAccentHex = 0xFF0284C7,
        successAccentHex = 0xFF16A34A,
        textPrimaryHex = 0xFF0C2923,
        textSecondaryHex = 0xFF3B6359,
        textMutedHex = 0xFF78A196,
        onPrimaryAccentHex = 0xFFFFFFFF
    ),
    PEACH_SORBET(
        displayName = "Peach Sorbet",
        isLight = true,
        bgTopHex = 0xFFFFF8F3,
        bgBottomHex = 0xFFFFE6D6,
        spotlightHex = 0xFFFB923C,
        surfaceHex = 0xFFFFFFFF,
        surfaceElevatedHex = 0xFFFFF1E8,
        borderHex = 0xFFF2C8AF,
        shelfTopHex = 0xFFFCD9C4,
        shelfFrontHex = 0xFFF3B795,
        shelfBottomHex = 0xFFDF9269,
        primaryAccentHex = 0xFFEA580C,
        secondaryAccentHex = 0xFFDB2777,
        successAccentHex = 0xFF059669,
        textPrimaryHex = 0xFF2C160C,
        textSecondaryHex = 0xFF6B4230,
        textMutedHex = 0xFFA67B67,
        onPrimaryAccentHex = 0xFFFFFFFF
    ),
    LAVENDER_SKY(
        displayName = "Lavender Sky",
        isLight = true,
        bgTopHex = 0xFFF7F5FF,
        bgBottomHex = 0xFFE8E2FF,
        spotlightHex = 0xFFA78BFA,
        surfaceHex = 0xFFFFFFFF,
        surfaceElevatedHex = 0xFFF0ECFF,
        borderHex = 0xFFCFC4F7,
        shelfTopHex = 0xFFDDD4FF,
        shelfFrontHex = 0xFFBCB0F5,
        shelfBottomHex = 0xFF9888DF,
        primaryAccentHex = 0xFF7C3AED,
        secondaryAccentHex = 0xFF2563EB,
        successAccentHex = 0xFF059669,
        textPrimaryHex = 0xFF1E1638,
        textSecondaryHex = 0xFF54477B,
        textMutedHex = 0xFF8B7EB0,
        onPrimaryAccentHex = 0xFFFFFFFF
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
    val textPrimary: Color get() = Color(textPrimaryHex)
    val textSecondary: Color get() = Color(textSecondaryHex)
    val textMuted: Color get() = Color(textMutedHex)
    val onPrimaryAccent: Color get() = Color(onPrimaryAccentHex)
}
