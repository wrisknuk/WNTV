package com.wrisknuk.tv

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object ThemeManager {

    private const val PREFS = "theme_prefs"
    private const val KEY_NIGHT = "night_mode"

    /** Применить сохранённую тему. Вызывать до setContentView. */
    fun apply(context: Context) {
        AppCompatDelegate.setDefaultNightMode(currentNightMode(context))
    }

    fun currentNightMode(context: Context): Int {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (sp.getBoolean(KEY_NIGHT, false)) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
    }

    fun toggle(context: Context) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        sp.edit().putBoolean(KEY_NIGHT, !sp.getBoolean(KEY_NIGHT, false)).apply()
    }
}
