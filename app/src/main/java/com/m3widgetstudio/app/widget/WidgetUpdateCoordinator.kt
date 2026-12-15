package com.m3widgetstudio.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.glance.appwidget.updateAll
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.WidgetConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

object WidgetUpdateCoordinator {

    private val providerWidgets = listOf(
        M3CompactWidgetReceiver::class.java to M3CompactWidget,
        M3WideWidgetReceiver::class.java to M3WideWidget,
        M3LargeWidgetReceiver::class.java to M3LargeWidget,
        M3UniversalWidgetReceiver::class.java to M3UniversalWidget,
        M3FolderWidgetReceiver::class.java to M3FolderGlanceWidget
    )

    suspend fun updateAll(context: Context) = coroutineScope {
        val mgr = AppWidgetManager.getInstance(context)
        providerWidgets.forEach { (receiverCls, glanceWidget) ->
            val hasInstances = runCatching {
                mgr.getAppWidgetIds(ComponentName(context, receiverCls)).isNotEmpty()
            }.getOrDefault(true)
            if (hasInstances) {
                launch { runCatching { glanceWidget.updateAll(context) } }
            }
        }
    }

    fun getAllActiveAppWidgetIds(context: Context): Set<Int> {
        val mgr = AppWidgetManager.getInstance(context)
        val receivers = listOf(
            M3CompactWidgetReceiver::class.java,
            M3WideWidgetReceiver::class.java,
            M3LargeWidgetReceiver::class.java,
            M3UniversalWidgetReceiver::class.java,
            M3FolderWidgetReceiver::class.java
        )
        return buildSet {
            receivers.forEach { cls ->
                runCatching {
                    mgr.getAppWidgetIds(ComponentName(context, cls)).forEach { add(it) }
                }
            }
        }
    }

    fun isPinSupported(context: Context): Boolean =
        AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported

    fun requestPin(context: Context, config: WidgetConfig): Boolean {
        val mgr = AppWidgetManager.getInstance(context)
        if (!mgr.isRequestPinAppWidgetSupported) return false

        val cls = when {
            config.widthCells <= 2 && config.heightCells <= 2 -> M3CompactWidgetReceiver::class.java
            config.heightCells >= 3 -> M3LargeWidgetReceiver::class.java
            else -> M3WideWidgetReceiver::class.java
        }

        val callback = Intent(context, PinWidgetReceiver::class.java).apply {
            putExtra(PinWidgetReceiver.EXTRA_WIDGET_ID, config.id)
            putExtra(PinWidgetReceiver.EXTRA_PROVIDER_KEY, cls.simpleName)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            config.id.hashCode(),
            callback,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        return mgr.requestPinAppWidget(ComponentName(context, cls), Bundle(), pi)
    }

    fun requestPinFolder(context: Context, folder: FolderConfig): Boolean {
        val mgr = AppWidgetManager.getInstance(context)
        if (!mgr.isRequestPinAppWidgetSupported) return false
        val cls = M3FolderWidgetReceiver::class.java
        val callback = Intent(context, PinWidgetReceiver::class.java).apply {
            putExtra(PinWidgetReceiver.EXTRA_FOLDER_ID, folder.id)
            putExtra(PinWidgetReceiver.EXTRA_PROVIDER_KEY, cls.simpleName)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            ("folder_" + folder.id).hashCode(),
            callback,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        return mgr.requestPinAppWidget(ComponentName(context, cls), Bundle(), pi)
    }
}

class PinWidgetReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val savedId = intent.getStringExtra(EXTRA_WIDGET_ID)
        val folderId = intent.getStringExtra(EXTRA_FOLDER_ID)
        val provider = intent.getStringExtra(EXTRA_PROVIDER_KEY) ?: "Pinned"
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        if (savedId.isNullOrBlank() && folderId.isNullOrBlank()) return

        val pending = goAsync()
        val app = context.applicationContext as? M3WidgetStudioApp
        if (app == null) {
            pending.finish()
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (!folderId.isNullOrBlank()) {
                    app.container.folderRepository.bindInstance(appWidgetId, folderId, provider)
                } else if (!savedId.isNullOrBlank()) {
                    app.container.widgetRepository.bindInstance(appWidgetId, savedId, provider)
                }
                WidgetUpdateCoordinator.updateAll(context)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val EXTRA_WIDGET_ID = "extra_widget_id"
        const val EXTRA_FOLDER_ID = "extra_folder_id"
        const val EXTRA_PROVIDER_KEY = "extra_provider_key"
    }
}
