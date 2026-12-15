package com.m3widgetstudio.app.data.system

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.m3widgetstudio.app.domain.model.DeviceTelemetrySnapshot

class DeviceSystemProvider(private val context: Context) {

    fun getTelemetry(): DeviceTelemetrySnapshot {
        val mfg = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = if (Build.MODEL.startsWith(mfg, ignoreCase = true)) Build.MODEL else "$mfg ${Build.MODEL}"

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRam = memInfo.totalMem / (1024L * 1024L)
        val availRam = memInfo.availMem / (1024L * 1024L)
        val usedRam = (totalRam - availRam).coerceAtLeast(0L)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val gb = 1024.0 * 1024.0 * 1024.0

        return DeviceTelemetrySnapshot(
            deviceModel = model,
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            usedRamMb = usedRam,
            totalRamMb = totalRam,
            freeStorageGb = statFs.availableBytes / gb,
            totalStorageGb = statFs.totalBytes / gb
        )
    }
}
