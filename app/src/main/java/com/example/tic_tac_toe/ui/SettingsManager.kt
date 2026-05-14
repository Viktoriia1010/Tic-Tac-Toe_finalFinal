package com.example.tictactoe

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun saveColor(color: Int) {
        prefs.edit().putInt("color", color).apply()
    }

    fun getColor(): Int {
        return prefs.getInt("color", 0xFF008080.toInt()) // Твой бирюзовый по умолчанию
    }

    fun saveLanguage(isEnglish: Boolean) {
        prefs.edit().putBoolean("lang", isEnglish).apply()
    }

    fun getLanguage(): Boolean {
        return prefs.getBoolean("lang", false)
    }

    // Теперь эти функции внутри класса и используют правильное имя 'prefs'
    fun saveDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean("dark_mode", isDark).apply()
    }

    fun isDarkMode(): Boolean {
        return prefs.getBoolean("dark_mode", true) // Твой любимый черный по умолчанию
    }
}