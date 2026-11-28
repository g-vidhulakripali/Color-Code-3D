package com.example.model

import android.content.Context

interface GameProgressStorage {
    fun getUnlockedLevel(): Int
    fun saveUnlockedLevel(level: Int)
    fun getLevelStars(): Map<Int, Int>
    fun saveLevelStars(level: Int, stars: Int)
    fun getSelectedTheme(): GameTheme
    fun saveSelectedTheme(theme: GameTheme)
    fun getHearts(): Int
    fun saveHearts(hearts: Int)
    fun getNextHeartAtMillis(): Long
    fun saveNextHeartAtMillis(millis: Long)
}

class InMemoryGameProgressStorage : GameProgressStorage {
    private var unlocked = 1
    private val stars = mutableMapOf<Int, Int>()
    private var theme = GameTheme.NEON_ARCADE
    private var hearts = GameState.MAX_HEARTS
    private var nextHeartAt = 0L

    override fun getUnlockedLevel(): Int = unlocked
    override fun saveUnlockedLevel(level: Int) {
        unlocked = maxOf(unlocked, level)
    }

    override fun getLevelStars(): Map<Int, Int> = stars.toMap()
    override fun saveLevelStars(level: Int, stars: Int) {
        val current = this.stars[level] ?: 0
        if (stars > current) this.stars[level] = stars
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
    private val cachedStars: MutableMap<Int, Int> by lazy { loadStarsMap() }

    override fun getUnlockedLevel(): Int =
        prefs.getInt(KEY_UNLOCKED_LEVEL, 1).coerceIn(1, LevelsRepository.TOTAL_LEVELS)

    override fun saveUnlockedLevel(level: Int) {
        val clamped = level.coerceIn(1, LevelsRepository.TOTAL_LEVELS)
        if (clamped > getUnlockedLevel()) {
            prefs.edit().putInt(KEY_UNLOCKED_LEVEL, clamped).apply()
        }
    }

    override fun getLevelStars(): Map<Int, Int> = cachedStars.toMap()

    override fun saveLevelStars(level: Int, stars: Int) {
        val clampedStars = stars.coerceIn(1, 3)
        val current = cachedStars[level] ?: 0
        if (clampedStars > current) {
            cachedStars[level] = clampedStars
            val encoded = cachedStars.entries.joinToString(",") { "${it.key}:${it.value}" }
            prefs.edit().putString(KEY_STARS_MAP, encoded).apply()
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

    private fun loadStarsMap(): MutableMap<Int, Int> {
        val raw = prefs.getString(KEY_STARS_MAP, "").orEmpty()
        val result = mutableMapOf<Int, Int>()
        if (raw.isBlank()) return result
        raw.split(",").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) {
                val lvl = parts[0].toIntOrNull()
                val star = parts[1].toIntOrNull()
                if (lvl != null && star != null && lvl in 1..LevelsRepository.TOTAL_LEVELS) {
                    result[lvl] = star.coerceIn(1, 3)
                }
            }
        }
        return result
    }

    companion object {
        private const val KEY_UNLOCKED_LEVEL = "unlocked_level"
        private const val KEY_STARS_MAP = "level_stars_compact"
        private const val KEY_THEME = "selected_theme"
        private const val KEY_HEARTS = "player_hearts"
        private const val KEY_NEXT_HEART_AT = "next_heart_at_millis"
    }
}
