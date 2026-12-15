package com.m3widgetstudio.app

import android.app.Application
import com.m3widgetstudio.app.data.M3AppContainer
import com.m3widgetstudio.app.widget.WidgetRefreshWorker
import com.m3widgetstudio.app.widget.WidgetUpdateCoordinator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class M3WidgetStudioApp : Application() {

    lateinit var container: M3AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = M3AppContainer(this)
        appScope.launch {
            container.widgetRepository.ensureSeeded()
            val starterPkgs = container.installedAppsProvider.getLaunchableApps().take(6).map { it.packageName }
            container.folderRepository.ensureSeeded(starterPkgs)
            container.widgetRepository.cleanupOrphanedBindings(
                WidgetUpdateCoordinator.getAllActiveAppWidgetIds(this@M3WidgetStudioApp)
            )
        }
        WidgetRefreshWorker.schedule(this)
    }
}
