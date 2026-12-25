package com.wrisknuk.tv

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View

/**
 * Заставка. Никакой искусственной задержки: 300 мс анимация появления,
 * список приложений греется в фоне, далее сразу Home.
 */
class SplashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val box = findViewById<View>(R.id.splashBox)
        box.alpha = 0f
        box.animate().alpha(1f).setDuration(300).start()

        Thread { AppStore.warmUp(this) }.start()

        window.decorView.postDelayed({
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }, 500)
    }
}
