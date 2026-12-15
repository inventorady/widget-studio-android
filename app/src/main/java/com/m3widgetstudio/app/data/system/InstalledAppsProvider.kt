package com.m3widgetstudio.app.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.util.LruCache
import com.m3widgetstudio.app.domain.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsProvider(context: Context) {

    private val appContext = context.applicationContext
    private val iconCache = LruCache<String, Bitmap>(64)

    suspend fun getLaunchableApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = appContext.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        }.getOrDefault(emptyList())

        val seen = LinkedHashMap<String, InstalledAppInfo>()
        activities.forEach { info ->
            val pkg = info.activityInfo?.packageName ?: return@forEach
            if (pkg == appContext.packageName) return@forEach
            if (!seen.containsKey(pkg)) {
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                seen[pkg] = InstalledAppInfo(packageName = pkg, label = label, isAvailable = true)
            }
        }
        seen.values.sortedBy { it.label.lowercase() }
    }

    fun resolvePackageInfo(packageName: String): InstalledAppInfo {
        val pm = appContext.packageManager
        val launchIntent = pm.getLaunchIntentForPackage(packageName)
        val appInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
        }.getOrNull()
        val label = appInfo?.let { runCatching { pm.getApplicationLabel(it).toString() }.getOrNull() } ?: packageName
        return InstalledAppInfo(
            packageName = packageName,
            label = label,
            isAvailable = launchIntent != null && appInfo != null
        )
    }

    fun loadAppIconBitmap(packageName: String, sizePx: Int = 112): Bitmap? {
        val key = "${packageName}_$sizePx"
        iconCache.get(key)?.let { cached ->
            if (!cached.isRecycled) return cached
        }
        val pm = appContext.packageManager
        val drawable = runCatching { pm.getApplicationIcon(packageName) }.getOrNull() ?: return null
        val bmp = if (drawable is BitmapDrawable && drawable.bitmap != null &&
            drawable.bitmap.width in (sizePx - 8)..(sizePx + 32) &&
            drawable.bitmap.height in (sizePx - 8)..(sizePx + 32)
        ) {
            drawable.bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).also { out ->
                val canvas = Canvas(out)
                drawable.setBounds(0, 0, sizePx, sizePx)
                drawable.draw(canvas)
            }
        }
        iconCache.put(key, bmp)
        return bmp
    }

    fun launchApp(packageName: String): Boolean {
        val intent = appContext.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return runCatching {
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
