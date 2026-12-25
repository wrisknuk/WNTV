package com.wrisknuk.tv

import android.content.Context

object Prefs {
    private const val FILE = "wrisknuk_prefs"

    private fun sp(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun getFavorites(c: Context): List<String> =
        sp(c).getString("favorites", "")
            ?.split("|")
            ?.filter { it.isNotBlank() }
            ?: emptyList()

    fun setFavorites(c: Context, list: List<String>) {
        sp(c).edit().putString("favorites", list.joinToString("|")).apply()
    }

    fun isFavorite(c: Context, pkg: String): Boolean = getFavorites(c).contains(pkg)

    fun getHidden(c: Context): Set<String> =
        sp(c).getStringSet("hidden", emptySet()) ?: emptySet()

    fun addHidden(c: Context, pkg: String) {
        val set = getHidden(c).toMutableSet()
        set.add(pkg)
        sp(c).edit().putStringSet("hidden", set).apply()
    }
}
