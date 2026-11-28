package com.example.model

import android.content.Context

interface GameProgressStorage {
    fun getActivePuzzleType(): PuzzleType
    fun saveActivePuzzleType(type: PuzzleType)
    fun getUnlockedLevel(type: PuzzleType = PuzzleType.COLORS): Int
    fun saveUnlockedLevel(type: PuzzleType, level: Int)
    fun saveUnlockedLevel(level: Int) = saveUnlockedLevel(PuzzleType.COLORS, level)
    fun getLevelStars(type: PuzzleType = PuzzleType.COLORS): Map<Int, Int>
    fun saveLevelStars(type: PuzzleType, level: Int, stars: Int)
    fun saveLevelStars(level: Int, stars: Int) = saveLevelStars(PuzzleType.COLORS, level, stars)
    fun getSelectedTheme(): GameTheme
    fun saveSelectedTheme(theme: GameTheme)
    fun getHearts(): Int
    fun saveHearts(hearts: Int)
    fun getNextHeartAtMillis(): Long
    fun saveNextHeartAtMillis(millis: Long)
}

class InMemoryGameProgressStorage : GameProgressStorage {
    private var activeType = PuzzleType.COLORS
    private var colorUnlocked = 1
    private var numberUnlocked = 1
    private val colorStars = mutableMapOf<Int, Int>()
    private val numberStars = mutableMapOf<Int, Int>()
    private var theme = GameTheme.NEON_ARCADE
    private var hearts = GameState.MAX_HEARTS
    private var nextHeartAt = 0L

    override fun getActivePuzzleType(): PuzzleType = activeType
    override fun saveActivePuzzleType(type: PuzzleType) {
        activeType = type
    }

    override fun getUnlockedLevel(type: PuzzleType): Int = when (type) {
        PuzzleType.COLORS -> colorUnlocked
        PuzzleType.NUMBERS -> numberUnlocked
    }

    override fun saveUnlockedLevel(type: PuzzleType, level: Int) {
        val clamped = level.coerceIn(1, LevelsRepository.LEVELS_PER_SIDE)
        when (type) {
            PuzzleType.COLORS -> colorUnlocked = maxOf(colorUnlocked, clamped)
            PuzzleType.NUMBERS -> numberUnlocked = maxOf(numberUnlocked, clamped)
        }
    }

    override fun getLevelStars(type: PuzzleType): Map<Int, Int> = when (type) {
        PuzzleType.COLORS -> colorStars.toMap()
        PuzzleType.NUMBERS -> numberStars.toMap()
    }

    override fun saveLevelStars(type: PuzzleType, level: Int, stars: Int) {
        val clampedLvl = level.coerceIn(1, LevelsRepository.LEVELS_PER_SIDE)
        val clampedStars = stars.coerceIn(1, 3)
        val map = when (type) {
            PuzzleType.COLORS -> colorStars
            PuzzleType.NUMBERS -> numberStars
        }
        val current = map[clampedLvl] ?: 0
        if (clampedStars > current) map[clampedLvl] = clampedStars
    }

    override fun getSelectedTheme(): GameTheme = theme
    override fun saveSelectedTheme(theme: GameTheme) {
        this.theme = theme
    }

    override fun getHearts(): Int = hearts
    override fun saveHearts(hearts: Int) {
        this.hearts = hearts.coerceIn(0, GameState.MAX_HEARTS)
    }

    override fun getNextHeartAtMillis(): Long = nextHeartAt
    override fun saveNextHeartAtMillis(millis: Long) {
        this.nextHeartAt = millis.coerceAtLeast(0L)
    }
}

class SharedPreferencesGameProgressStorage(context: Context) : GameProgressStorage {
    private val prefs = context.getSharedPreferences("color_code_progress_v2", Context.MODE_PRIVATE)
    private val cachedColorStars: MutableMap<Int, Int> by lazy {
        loadStarsMap(KEY_COLOR_STARS_MAP, legacyFallbackKey = KEY_LEGACY_STARS_MAP)
    }
    private val cachedNumberStars: MutableMap<Int, Int> by lazy {
        loadStarsMap(KEY_NUMBER_STARS_MAP, legacyFallbackKey = null)
    }

    override fun getActivePuzzleType(): PuzzleType {
        val raw = prefs.getString(KEY_ACTIVE_MODE, PuzzleType.COLORS.name)
        return PuzzleType.entries.firstOrNull { it.name == raw } ?: PuzzleType.COLORS
    }

    override fun saveActivePuzzleType(type: PuzzleType) {
        prefs.edit().putString(KEY_ACTIVE_MODE, type.name).apply()
    }

    override fun getUnlockedLevel(type: PuzzleType): Int = when (type) {
        PuzzleType.COLORS -> {
            val stored = if (prefs.contains(KEY_COLOR_UNLOCKED)) {
                prefs.getInt(KEY_COLOR_UNLOCKED, 1)
            } else {
                prefs.getInt(KEY_LEGACY_UNLOCKED_LEVEL, 1)
            }
            stored.coerceIn(1, LevelsRepository.LEVELS_PER_SIDE)
        }
        PuzzleType.NUMBERS -> prefs.getInt(KEY_NUMBER_UNLOCKED, 1).coerceIn(1, LevelsRepository.LEVELS_PER_SIDE)
    }

    override fun saveUnlockedLevel(type: PuzzleType, level: Int) {
        val clamped = level.coerceIn(1, LevelsRepository.LEVELS_PER_SIDE)
        if (clamped > getUnlockedLevel(type)) {
            val key = if (type == PuzzleType.NUMBERS) KEY_NUMBER_UNLOCKED else KEY_COLOR_UNLOCKED
            prefs.edit().putInt(key, clamped).apply()
        }
    }

    override fun getLevelStars(type: PuzzleType): Map<Int, Int> = when (type) {
        PuzzleType.COLORS -> cachedColorStars.toMap()
        PuzzleType.NUMBERS -> cachedNumberStars.toMap()
    }

    override fun saveLevelStars(type: PuzzleType, level: Int, stars: Int) {
        if (level !in 1..LevelsRepository.LEVELS_PER_SIDE) return
        val clampedStars = stars.coerceIn(1, 3)
        val cache = if (type == PuzzleType.NUMBERS) cachedNumberStars else cachedColorStars
        val key = if (type == PuzzleType.NUMBERS) KEY_NUMBER_STARS_MAP else KEY_COLOR_STARS_MAP
        val current = cache[level] ?: 0
        if (clampedStars > current) {
            cache[level] = clampedStars
            val encoded = cache.entries.joinToString(",") { "${it.key}:${it.value}" }
            prefs.edit().putString(key, encoded).apply()
        }
    }

    override fun getSelectedTheme(): GameTheme {
        val name = prefs.getString(KEY_THEME, GameTheme.NEON_ARCADE.name)
        return GameTheme.entries.firstOrNull { it.name == name } ?: GameTheme.NEON_ARCADE
    }

    override fun saveSelectedTheme(theme: GameTheme) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    override fun getHearts(): Int =
        prefs.getInt(KEY_HEARTS, GameState.MAX_HEARTS).coerceIn(0, GameState.MAX_HEARTS)

    override fun saveHearts(hearts: Int) {
        prefs.edit().putInt(KEY_HEARTS, hearts.coerceIn(0, GameState.MAX_HEARTS)).apply()
    }

    override fun getNextHeartAtMillis(): Long =
        prefs.getLong(KEY_NEXT_HEART_AT, 0L).coerceAtLeast(0L)

    override fun saveNextHeartAtMillis(millis: Long) {
        prefs.edit().putLong(KEY_NEXT_HEART_AT, millis.coerceAtLeast(0L)).apply()
    }

    private fun loadStarsMap(key: String, legacyFallbackKey: String?): MutableMap<Int, Int> {
        val raw = if (prefs.contains(key)) {
            prefs.getString(key, "").orEmpty()
        } else if (legacyFallbackKey != null) {
            prefs.getString(legacyFallbackKey, "").orEmpty()
        } else {
            ""
        }
        val result = mutableMapOf<Int, Int>()
        if (raw.isBlank()) return result
        raw.split(",").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) {
                val lvl = parts[0].toIntOrNull()
                val star = parts[1].toIntOrNull()
                if (lvl != null && star != null && lvl in 1..LevelsRepository.LEVELS_PER_SIDE) {
                    result[lvl] = star.coerceIn(1, 3)
                }
            }
        }
        return result
    }

    companion object {
        private const val KEY_ACTIVE_MODE = "active_puzzle_mode"
        private const val KEY_COLOR_UNLOCKED = "color_unlocked_level"
        private const val KEY_NUMBER_UNLOCKED = "number_unlocked_level"
        private const val KEY_COLOR_STARS_MAP = "color_stars_compact"
        private const val KEY_NUMBER_STARS_MAP = "number_stars_compact"
        private const val KEY_LEGACY_UNLOCKED_LEVEL = "unlocked_level"
        private const val KEY_LEGACY_STARS_MAP = "level_stars_compact"
        private const val KEY_THEME = "selected_theme"
        private const val KEY_HEARTS = "player_hearts"
        private const val KEY_NEXT_HEART_AT = "next_heart_at_millis"
    }
}
