package com.m3widgetstudio.app.data.system

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.m3widgetstudio.app.domain.model.CompassSnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class CompassSystemProvider(context: Context) {

    private val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotSensor: Sensor? = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magSensor: Sensor? = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    @Volatile
    var latest: CompassSnapshot = initial()
        private set

    fun isAvailable(): Boolean = rotSensor != null || (accelSensor != null && magSensor != null)

    private fun initial() = CompassSnapshot(
        sensorAvailable = isAvailable(),
        accuracyLabel = if (isAvailable()) "Ready" else "No Magnetometer"
    )

    fun observe(): Flow<CompassSnapshot> = callbackFlow {
        val manager = sm
        if (!isAvailable() || manager == null) {
            val unavail = initial()
            latest = unavail
            trySend(unavail)
            awaitClose {}
            return@callbackFlow
        }

        val rMat = FloatArray(9)
        val orient = FloatArray(3)
        val grav = FloatArray(3)
        val mag = FloatArray(3)
        var hasGrav = false
        var sSin = 0.0
        var sCos = 1.0
        var init = false
        var acc = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

        fun publish(deg: Float) {
            val rad = Math.toRadians(deg.toDouble())
            if (!init) {
                sSin = sin(rad)
                sCos = cos(rad)
                init = true
            } else {
                sSin = sSin * 0.78 + sin(rad) * 0.22
                sCos = sCos * 0.78 + cos(rad) * 0.22
            }
            val smooth = ((Math.toDegrees(kotlin.math.atan2(sSin, sCos)) + 360.0) % 360.0).toFloat()
            val needsCal = acc == SensorManager.SENSOR_STATUS_UNRELIABLE || acc == SensorManager.SENSOR_STATUS_ACCURACY_LOW
            val snap = CompassSnapshot(
                sensorAvailable = true,
                azimuthDegrees = smooth,
                cardinal = toCardinal(smooth),
                accuracyLabel = if (needsCal) "Low (Calibrate)" else "High",
                needsCalibration = needsCal
            )
            latest = snap
            trySend(snap)
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMat, event.values)
                        SensorManager.getOrientation(rMat, orient)
                        publish(((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat())
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, grav, 0, 3)
                        hasGrav = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, mag, 0, 3)
                        if (hasGrav && SensorManager.getRotationMatrix(rMat, null, grav, mag)) {
                            SensorManager.getOrientation(rMat, orient)
                            publish(((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat())
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    acc = accuracy
                }
            }
        }

        if (rotSensor != null) {
            manager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }
        awaitClose { manager.unregisterListener(listener) }
    }

    suspend fun sampleOnce(timeoutMs: Long = 1000L): CompassSnapshot {
        val manager = sm
        if (!isAvailable() || manager == null) return initial()
        val sampled = withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                val rMat = FloatArray(9)
                val orient = FloatArray(3)
                val grav = FloatArray(3)
                var hasGrav = false
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        val deg: Float? = when (event.sensor.type) {
                            Sensor.TYPE_ROTATION_VECTOR -> {
                                SensorManager.getRotationMatrixFromVector(rMat, event.values)
                                SensorManager.getOrientation(rMat, orient)
                                ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
                            }
                            Sensor.TYPE_ACCELEROMETER -> {
                                System.arraycopy(event.values, 0, grav, 0, 3)
                                hasGrav = true
                                null
                            }
                            Sensor.TYPE_MAGNETIC_FIELD -> {
                                if (hasGrav && SensorManager.getRotationMatrix(rMat, null, grav, event.values)) {
                                    SensorManager.getOrientation(rMat, orient)
                                    ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
                                } else null
                            }
                            else -> null
                        }
                        if (deg != null && cont.isActive) {
                            manager.unregisterListener(this)
                            val snap = CompassSnapshot(true, deg, toCardinal(deg), "Live", false)
                            latest = snap
                            cont.resume(snap)
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                if (rotSensor != null) manager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_NORMAL)
                else {
                    accelSensor?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
                    magSensor?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
                }
                cont.invokeOnCancellation { manager.unregisterListener(listener) }
            }
        }
        return sampled ?: latest
    }

    companion object {
        fun toCardinal(degrees: Float): String {
            val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
            val idx = ((degrees % 360f + 360f) % 360f / 45f).roundToInt() % 8
            return dirs[idx]
        }
    }
}
