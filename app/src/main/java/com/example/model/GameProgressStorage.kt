package com.example.model

import android.content.Context

interface GameProgressStorage {
    fun getUnlockedLevel(): Int
    fun saveUnlockedLevel(level: Int)
    fun getLevelStars(): Map<Int, Int>
    fun saveLevelStars(level: Int, stars: Int)
    fun getSelectedTheme(): GameTheme
    fun saveSelectedTheme(theme: GameTheme)
}

class InMemoryGameProgressStorage : GameProgressStorage {
    private var unlocked = 1
    private val stars = mutableMapOf<Int, Int>()
    private var theme = GameTheme.NEON_ARCADE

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
}

class SharedPreferencesGameProgressStorage(context: Context) : GameProgressStorage {
    private val prefs = context.getSharedPreferences("color_code_progress", Context.MODE_PRIVATE)

    override fun getUnlockedLevel(): Int =
        prefs.getInt(KEY_UNLOCKED_LEVEL, 1).coerceIn(1, LevelsRepository.allLevels.size)

    override fun saveUnlockedLevel(level: Int) {
        val clamped = level.coerceIn(1, LevelsRepository.allLevels.size)
        if (clamped > getUnlockedLevel()) {
            prefs.edit().putInt(KEY_UNLOCKED_LEVEL, clamped).apply()
        }
    }

    override fun getLevelStars(): Map<Int, Int> {
        val result = mutableMapOf<Int, Int>()
        for (lvl in 1..LevelsRepository.allLevels.size) {
            val s = prefs.getInt("$KEY_STAR_PREFIX$lvl", 0)
            if (s > 0) result[lvl] = s
        }
        return result
    }

    override fun saveLevelStars(level: Int, stars: Int) {
        val key = "$KEY_STAR_PREFIX$level"
        val current = prefs.getInt(key, 0)
        if (stars > current) {
            prefs.edit().putInt(key, stars.coerceIn(1, 3)).apply()
        }
    }

    override fun getSelectedTheme(): GameTheme {
        val name = prefs.getString(KEY_THEME, GameTheme.NEON_ARCADE.name)
        return GameTheme.entries.firstOrNull { it.name == name } ?: GameTheme.NEON_ARCADE
    }

    override fun saveSelectedTheme(theme: GameTheme) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    companion object {
        private const val KEY_UNLOCKED_LEVEL = "unlocked_level"
        private const val KEY_STAR_PREFIX = "level_stars_"
        private const val KEY_THEME = "selected_theme"
    }
}
