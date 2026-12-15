package com.m3widgetstudio.app.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class WidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? M3WidgetStudioApp ?: return Result.success()
        runCatching {
            val s = app.container.preferences.settingsFlow.first()
            if (s.weatherCity.isNotBlank() || (s.weatherUseGps && app.container.weatherService.hasLocationPermission())) {
                val res = app.container.weatherService.fetchWeather(s.weatherCity, s.weatherUseGps)
                if (res is WeatherSnapshot.Ready) {
                    val cacheKey = when {
                        s.weatherCity.isNotBlank() -> s.weatherCity
                        s.weatherUseGps -> "__gps__"
                        else -> res.locationName
                    }
                    app.container.preferences.saveWeather(res, cityKey = cacheKey)
                }
            }
        }
        WidgetUpdateCoordinator.updateAll(applicationContext)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "m3_widget_periodic_refresh"

        fun schedule(context: Context) {
            val req = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(30, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        }
    }
}
