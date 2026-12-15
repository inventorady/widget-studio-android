package com.m3widgetstudio.app.data.system

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.m3widgetstudio.app.domain.model.LocationSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class LocationSystemProvider(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    suspend fun getCurrent(): LocationSnapshot = withContext(Dispatchers.IO) {
        if (!hasLocationPermission()) {
            return@withContext LocationSnapshot(hasPermission = false, locality = "Location Permission Needed")
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext LocationSnapshot(hasPermission = true, locality = "GPS Unavailable")
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }
        var best: Location? = null
        providers.forEach { p ->
            runCatching {
                if (lm.isProviderEnabled(p)) {
                    val l = lm.getLastKnownLocation(p)
                    if (l != null && (best == null || l.time > best!!.time)) best = l
                }
            }
        }
        val loc = best ?: return@withContext LocationSnapshot(hasPermission = true, locality = "Waiting for GPS fix")
        val locality = if (Geocoder.isPresent()) {
            runCatching {
                val a = Geocoder(context, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)?.firstOrNull()
                a?.locality ?: a?.subAdminArea ?: a?.adminArea ?: "Located"
            }.getOrDefault("Located")
        } else "Located"

        LocationSnapshot(
            hasPermission = true,
            locality = locality,
            coordinatesLabel = String.format(Locale.US, "%.2f°, %.2f°", loc.latitude, loc.longitude)
        )
    }
}
