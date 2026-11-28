package com.example.model

import androidx.compose.ui.graphics.Color

enum class BottleColor(
    val displayName: String,
    val shortCode: String,
    val primaryHex: Long,
    val highlightHex: Long,
    val shadowHex: Long,
    val capHex: Long,
    val labelAccentHex: Long
) {
    RED(
        displayName = "Cherry Red",
        shortCode = "R",
        primaryHex = 0xFFFF3355,
        highlightHex = 0xFFFF889C,
        shadowHex = 0xFF9E0B26,
        capHex = 0xFFFFB3C1,
        labelAccentHex = 0xFFFFD6DD
    ),
    BLUE(
        displayName = "Electric Blue",
        shortCode = "B",
        primaryHex = 0xFF1E88FF,
        highlightHex = 0xFF7CC4FF,
        shadowHex = 0xFF0A4396,
        capHex = 0xFFA3D8FF,
        labelAccentHex = 0xFFD9F0FF
    ),
    GREEN(
        displayName = "Lime Green",
        shortCode = "G",
        primaryHex = 0xFF1CD96A,
        highlightHex = 0xFF7BF5AA,
        shadowHex = 0xFF0A7D3A,
        capHex = 0xFFA6FCC7,
        labelAccentHex = 0xFFDCFFE9
    ),
    YELLOW(
        displayName = "Lemon Yellow",
        shortCode = "Y",
        primaryHex = 0xFFFFCC1D,
        highlightHex = 0xFFFFEA80,
        shadowHex = 0xFFC27B00,
        capHex = 0xFFFFF2A6,
        labelAccentHex = 0xFFFFF8D6
    ),
    PURPLE(
        displayName = "Grape Purple",
        shortCode = "P",
        primaryHex = 0xFFA445FF,
        highlightHex = 0xFFD29EFF,
        shadowHex = 0xFF56159C,
        capHex = 0xFFE2C2FF,
        labelAccentHex = 0xFFF3E5FF
    );

    val primaryColor: Color get() = Color(primaryHex)
    val highlightColor: Color get() = Color(highlightHex)
    val shadowColor: Color get() = Color(shadowHex)
    val capColor: Color get() = Color(capHex)
    val labelAccentColor: Color get() = Color(labelAccentHex)
}

enum class ObjectShape(
    val displayName: String
) {
    SODA_BOTTLE("Crayon Soda"),
    BOBA_CUP("Boba Drink"),
    POTION_FLASK("Mystic Potion"),
    SPRAY_CAN("Neon Spray"),
    CRYSTAL_VIAL("Gem Vial"),
    ENERGY_CELL("Plasma Cell"),
    CANDY_JAR("Sugar Jar"),
    ROCKET_FLASK("Turbo Flask")
}
