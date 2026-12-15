package com.m3widgetstudio.app.data.system

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.m3widgetstudio.app.domain.model.NetworkSnapshot

class NetworkSystemProvider(context: Context) {

    private val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    fun getCurrent(): NetworkSnapshot {
        val mgr = cm ?: return NetworkSnapshot()
        val active = mgr.activeNetwork ?: return NetworkSnapshot(transportLabel = "Offline", isConnected = false)
        val caps = mgr.getNetworkCapabilities(active) ?: return NetworkSnapshot(transportLabel = "Offline", isConnected = false)

        val transport = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "Connected"
        }
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val metered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        val downKbps = runCatching { caps.linkDownstreamBandwidthKbps }.getOrDefault(0).coerceAtLeast(0)

        return NetworkSnapshot(
            transportLabel = transport,
            isConnected = true,
            isValidated = validated,
            isMetered = metered,
            downstreamKbps = downKbps
        )
    }
}
