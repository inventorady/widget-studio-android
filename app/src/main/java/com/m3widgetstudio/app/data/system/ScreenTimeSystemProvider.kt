package com.m3widgetstudio.app.data.system

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.m3widgetstudio.app.domain.model.ScreenTimeSnapshot
import java.util.Calendar

class ScreenTimeSystemProvider(private val context: Context) {

    @Suppress("DEPRECATION")
    fun hasUsageAccess(): Boolean = runCatching {
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        mode == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)

    fun openUsageSettings() {
        val targeted = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                data = Uri.fromParts("package", context.packageName, null)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(targeted) }.isFailure) {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
            }
        }
    }

    fun getToday(): ScreenTimeSnapshot {
        if (!hasUsageAccess()) return ScreenTimeSnapshot(hasPermission = false)
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return ScreenTimeSnapshot(hasPermission = true)

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val stats = runCatching {
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, cal.timeInMillis, System.currentTimeMillis())
        }.getOrDefault(emptyList())

        var totalMs = 0L
        var topPkg = ""
        var topMs = 0L
        stats.forEach { e ->
            val fg = e.totalTimeInForeground
            if (fg > 0L) {
                totalMs += fg
                if (fg > topMs) {
                    topMs = fg
                    topPkg = e.packageName
                }
            }
        }
        val topLabel = if (topPkg.isNotBlank()) {
            runCatching {
                val ai = context.packageManager.getApplicationInfo(topPkg, 0)
                context.packageManager.getApplicationLabel(ai).toString()
            }.getOrDefault(topPkg)
        } else ""

        return ScreenTimeSnapshot(true, (totalMs / 60_000L).toInt(), topLabel)
    }
}
