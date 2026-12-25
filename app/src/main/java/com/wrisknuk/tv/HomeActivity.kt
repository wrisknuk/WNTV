package com.wrisknuk.tv

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.KeyEvent
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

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

class HomeActivity : AppCompatActivity() {

    private lateinit var gridAdapter: AppAdapter
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var themeButton: ImageView

    private val handler = Handler(Looper.getMainLooper())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("d MMMM, EEEE", Locale.getDefault())
    private val refreshing = AtomicBoolean(false)

    private val tick = object : Runnable {
        override fun run() {
            val now = Date()
            clock.text = timeFormat.format(now)
            date.text = dateFormat.format(now)
            handler.postDelayed(this, 15_000)
        }
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            AppStore.invalidate()
            refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeManager.apply(this)
        setContentView(R.layout.activity_home)

        clock = findViewById(R.id.clock)
        date = findViewById(R.id.date)
        themeButton = findViewById(R.id.themeButton)

        findViewById<ImageView>(R.id.settingsButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }

        themeButton.setOnClickListener {
            ThemeManager.toggle(this)
            AppCompatDelegate.setDefaultNightMode(ThemeManager.currentNightMode(this))
        }

        gridAdapter = AppAdapter(this, R.layout.item_app)

        val grid = findViewById<RecyclerView>(R.id.grid)
        grid.layoutManager = GridLayoutManager(this, 7)
        grid.adapter = gridAdapter

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, filter)

        refreshApps()
    }

    override fun onResume() {
        super.onResume()
        tick.run()
        updateThemeIcon()
    }

    override fun onPause() {
        handler.removeCallbacks(tick)
        super.onPause()
    }

    override fun onDestroy() {
        try { unregisterReceiver(packageReceiver) } catch (_: Exception) { }
        super.onDestroy()
    }

    private fun updateThemeIcon() {
        val night = AppCompatDelegate.getDefaultNightMode() ==
            AppCompatDelegate.MODE_NIGHT_YES
        themeButton.setImageResource(if (night) R.drawable.ic_theme_moon else R.drawable.ic_theme)
    }

    private fun refreshApps() {
        if (!refreshing.compareAndSet(false, true)) return
        Thread {
            val gridItems = AppStore.loadApps(this)
            handler.post {
                gridAdapter.submit(gridItems)
                refreshing.set(false)
            }
        }.start()
    }

    fun launch(item: AppItem) {
        val intent = packageManager.getLaunchIntentForPackage(item.packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } else {
            Toast.makeText(this, "Не удалось открыть " + item.label, Toast.LENGTH_SHORT).show()
        }
    }

    fun showMenu(item: AppItem) {
        val options = ArrayList<String>()
        options.add("О приложении")
        options.add("Скрыть с главного экрана")

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(item.label)
            .setItems(options.toTypedArray()) { _, which ->
                when (which) {
                    0 -> try {
                        startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:" + item.packageName)
                            )
                        )
                    } catch (_: Exception) {
                        Toast.makeText(this, "Открыть не удалось", Toast.LENGTH_SHORT).show()
                    }
                    1 -> {
                        Prefs.addHidden(this, item.packageName)
                        AppStore.invalidate()
                        refreshApps()
                    }
                }
            }
            .show()
    }

    /** Back на главном экране ничего не закрывает — лаунчер всегда жив. */
    override fun onBackPressed() { }
}
