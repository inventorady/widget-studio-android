package com.m3widgetstudio.app.data.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.speech.RecognizerIntent
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.SearchShortcutType

data class SearchCapabilityReport(
    val voiceAvailable: Boolean,
    val lensAvailable: Boolean,
    val qrScannerAvailable: Boolean,
    val browserAvailable: Boolean
)

data class SearchShortcutStatus(
    val shortcut: SearchShortcutType,
    val isSupported: Boolean,
    val note: String
)

object SearchCapabilityHelper {

    fun probeCapabilities(context: Context): SearchCapabilityReport {
        val pm = context.packageManager
        val voiceOk = SystemLaunchers.voiceSearchIntent().resolveActivity(pm) != null
        val lensOk = findLensLaunchIntent(context) != null
        val qrOk = findQrScannerIntent(context) != null
        val browserOk = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            .resolveActivity(pm) != null
        return SearchCapabilityReport(
            voiceAvailable = voiceOk,
            lensAvailable = lensOk,
            qrScannerAvailable = qrOk,
            browserAvailable = browserOk
        )
    }

    fun inspectShortcuts(context: Context): List<SearchShortcutStatus> {
        val cap = probeCapabilities(context)
        return SearchShortcutType.entries.map { type ->
            when (type) {
                SearchShortcutType.VOICE -> SearchShortcutStatus(
                    type,
                    cap.voiceAvailable,
                    if (cap.voiceAvailable) "Ready (Speech Recognizer)" else "No speech recognizer app"
                )
                SearchShortcutType.LENS -> SearchShortcutStatus(
                    type,
                    cap.lensAvailable || cap.browserAvailable,
                    if (cap.lensAvailable) "Google Lens installed" else "Opens web Lens fallback"
                )
                SearchShortcutType.QR_SCANNER -> SearchShortcutStatus(
                    type,
                    cap.qrScannerAvailable,
                    if (cap.qrScannerAvailable) "Scanner / Camera ready" else "Unavailable on device"
                )
                else -> SearchShortcutStatus(
                    type,
                    cap.browserAvailable,
                    if (cap.browserAvailable) "Launches via ${type.label}" else "No browser installed"
                )
            }
        }
    }

    fun isShortcutSupported(context: Context, shortcut: SearchShortcutType): Boolean {
        val cap = probeCapabilities(context)
        return when (shortcut) {
            SearchShortcutType.VOICE -> cap.voiceAvailable
            SearchShortcutType.QR_SCANNER -> cap.qrScannerAvailable
            SearchShortcutType.LENS -> cap.lensAvailable || cap.browserAvailable
            else -> cap.browserAvailable
        }
    }

    fun findLensLaunchIntent(context: Context): Intent? {
        val pm = context.packageManager
        pm.getLaunchIntentForPackage("com.google.ar.lens")?.let {
            return it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val lensComp = Intent("com.google.android.googlequicksearchbox.LENS").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (lensComp.resolveActivity(pm) != null) return lensComp
        val googleApp = pm.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")
        if (googleApp != null) return googleApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return null
    }

    fun findQrScannerIntent(context: Context): Intent? {
        val pm = context.packageManager
        val camIntent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (camIntent.resolveActivity(pm) != null) return camIntent
        return findLensLaunchIntent(context)
    }

    fun launchQuery(context: Context, provider: SearchProvider, query: String): Boolean {
        val clean = query.trim()
        if (clean.isEmpty()) return false
        val url = provider.buildSearchUrl(clean)
        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(viewIntent) }.isSuccess ||
            SystemLaunchers.launchWebSearch(context, clean)
    }

    fun launchShortcut(
        context: Context,
        shortcut: SearchShortcutType,
        provider: SearchProvider,
        query: String = ""
    ): Boolean {
        return when (shortcut) {
            SearchShortcutType.VOICE -> {
                val vi = SystemLaunchers.voiceSearchIntent().apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (vi.resolveActivity(context.packageManager) != null) {
                    runCatching { context.startActivity(vi) }.isSuccess
                } else false
            }
            SearchShortcutType.LENS -> {
                val nativeLens = findLensLaunchIntent(context)
                if (nativeLens != null && runCatching { context.startActivity(nativeLens) }.isSuccess) {
                    true
                } else {
                    openUrl(context, shortcut.buildFallbackWebUrl(query, provider))
                }
            }
            SearchShortcutType.QR_SCANNER -> {
                val qr = findQrScannerIntent(context) ?: return false
                runCatching { context.startActivity(qr) }.isSuccess
            }
            SearchShortcutType.MAPS -> {
                val clean = query.trim()
                val geoUri = if (clean.isBlank()) "geo:0,0?q=" else "geo:0,0?q=${Uri.encode(clean)}"
                val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (mapIntent.resolveActivity(context.packageManager) != null &&
                    runCatching { context.startActivity(mapIntent) }.isSuccess
                ) {
                    true
                } else {
                    openUrl(context, shortcut.buildFallbackWebUrl(clean, provider))
                }
            }
            else -> openUrl(context, shortcut.buildFallbackWebUrl(query, provider))
        }
    }

    private fun openUrl(context: Context, url: String): Boolean {
        val i = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(i) }.isSuccess
    }
}
