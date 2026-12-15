package com.m3widgetstudio.app.data.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.m3widgetstudio.app.domain.model.PedometerSnapshot
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class PedometerSystemProvider(private val context: Context) {

    private val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val sensor: Sensor? = sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val prefs by lazy { context.getSharedPreferences("m3_sensor_cache", Context.MODE_PRIVATE) }

    @Volatile
    private var lastKnownSteps: Int = prefs.getInt("last_steps", 0)

    fun isAvailable(): Boolean = sensor != null

    fun hasActivityPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        } else true

    suspend fun readCurrentSteps(): PedometerSnapshot {
        val avail = isAvailable()
        val perm = hasActivityPermission()
        val manager = sm
        if (!avail || !perm || manager == null || sensor == null) {
            return PedometerSnapshot(sensorAvailable = avail, hasPermission = perm, steps = 0)
        }

        val count = withTimeoutOrNull(850L) {
            suspendCancellableCoroutine { cont ->
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        if (cont.isActive) {
                            manager.unregisterListener(this)
                            val reading = (event.values.firstOrNull()?.toInt() ?: 0).coerceAtLeast(0)
                            lastKnownSteps = reading
                            prefs.edit().putInt("last_steps", reading).apply()
                            cont.resume(reading)
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                if (!manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL) && cont.isActive) {
                    cont.resume(lastKnownSteps)
                }
                cont.invokeOnCancellation { manager.unregisterListener(listener) }
            }
        } ?: lastKnownSteps

        return PedometerSnapshot(sensorAvailable = true, hasPermission = true, steps = count.coerceAtLeast(0))
    }
}
