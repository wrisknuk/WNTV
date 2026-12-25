package com.wrisknuk.tv

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Handler
import android.os.Looper

/**
 * Отслеживание активных VPN-туннелей в реальном времени.
 * Событие приходит сразу при подключении и отключении туннеля.
 */
class VpnWatcher(context: Context, private val onChange: (Boolean) -> Unit) {

    private val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val main = Handler(Looper.getMainLooper())
    private var tunnels = 0

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            tunnels++
            post(tunnels > 0)
        }

        override fun onLost(network: Network) {
            tunnels = maxOf(0, tunnels - 1)
            post(tunnels > 0)
        }
    }

    private val request = NetworkRequest.Builder()
        .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
        .build()

    fun start() {
        try { cm.registerNetworkCallback(request, callback) } catch (_: Exception) { }
    }

    fun stop() {
        try { cm.unregisterNetworkCallback(callback) } catch (_: Exception) { }
    }

    private fun post(active: Boolean) {
        main.post { onChange(active) }
    }
}
