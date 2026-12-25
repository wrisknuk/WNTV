package com.wrisknuk.tv

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache

data class AppItem(val packageName: String, val label: String, val icon: Drawable?)

object AppStore {

    // Кэш иконок: 120 иконок 96x96 px ARGB_8888 — примерно 4 МБ ОЗУ.
    private val iconCache = LruCache<String, Drawable>(120)

    private var cached: List<AppItem>? = null

    /** Прогрев списка со Splash-экрана, чтобы Home открылся мгновенно. */
    fun warmUp(context: Context) {
        try { loadApps(context) } catch (_: Exception) { }
    }

    @Synchronized
    fun loadApps(context: Context): List<AppItem> {
        cached?.let { return it }
        val appContext = context.applicationContext
        val pm = appContext.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val hidden = Prefs.getHidden(appContext)
        val self = appContext.packageName
        val result = ArrayList<AppItem>()
        try {
            for (info in pm.queryIntentActivities(intent, 0)) {
                val activityInfo = info.activityInfo ?: continue
                val pkg = activityInfo.packageName
                if (pkg == self || hidden.contains(pkg)) continue
                val label = try {
                    info.loadLabel(pm)?.toString() ?: pkg
                } catch (_: Exception) { pkg }
                result.add(AppItem(pkg, label, iconOf(pm, activityInfo.applicationInfo)))
            }
        } catch (_: Exception) { }
        result.sortWith(compareBy { it.label.lowercase() })
        cached = result
        return result
    }

    private fun iconOf(pm: PackageManager, info: ApplicationInfo): Drawable? {
        iconCache.get(info.packageName)?.let { return it }
        return try {
            val src = info.loadIcon(pm) ?: return null
            val size = 96
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            src.setBounds(0, 0, size, size)
            src.draw(canvas)
            @Suppress("DEPRECATION")
            val d: Drawable = BitmapDrawable(bmp)
            iconCache.put(info.packageName, d)
            d
        } catch (_: Exception) { null }
    }

    fun invalidate() { cached = null }
}
