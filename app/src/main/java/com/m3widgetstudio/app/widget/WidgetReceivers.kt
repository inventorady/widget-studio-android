package com.m3widgetstudio.app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.m3widgetstudio.app.M3WidgetStudioApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

open class BaseM3WidgetReceiver(
    override val glanceAppWidget: GlanceAppWidget
) : GlanceAppWidgetReceiver() {

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        CoroutineScope(Dispatchers.IO).launch {
            appWidgetIds.forEach { id ->
                runCatching { app.container.widgetRepository.unbindInstance(id) }
            }
        }
    }
}

class M3CompactWidgetReceiver : BaseM3WidgetReceiver(M3CompactWidget)
class M3WideWidgetReceiver : BaseM3WidgetReceiver(M3WideWidget)
class M3LargeWidgetReceiver : BaseM3WidgetReceiver(M3LargeWidget)
class M3UniversalWidgetReceiver : BaseM3WidgetReceiver(M3UniversalWidget)

class M3SystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val relevant = action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_BOOT_COMPLETED
        if (!relevant) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WidgetRefreshWorker.schedule(context)
                WidgetUpdateCoordinator.updateAll(context)
            } finally {
                pending.finish()
            }
        }
    }
}
