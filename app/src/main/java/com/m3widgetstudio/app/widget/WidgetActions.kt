package com.m3widgetstudio.app.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.data.system.QuotesAndGameEngine
import com.m3widgetstudio.app.data.system.SearchCapabilityHelper
import com.m3widgetstudio.app.data.system.SystemLaunchers
import com.m3widgetstudio.app.data.system.ToggleType
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.SearchShortcutType
import com.m3widgetstudio.app.domain.model.TicTacToeState
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.first

object WidgetActionKeys {
    val MediaCmd = ActionParameters.Key<String>("media_cmd")
    val ToggleName = ActionParameters.Key<String>("toggle_name")
    val WidgetAppId = ActionParameters.Key<Int>("widget_app_id")
    val WeatherCity = ActionParameters.Key<String>("weather_city")
    val WeatherGps = ActionParameters.Key<Boolean>("weather_gps")
    val TttCell = ActionParameters.Key<Int>("ttt_cell")
    val ContactUri = ActionParameters.Key<String>("contact_uri")
    val ContactPhone = ActionParameters.Key<String>("contact_phone")
    val CalendarNav = ActionParameters.Key<String>("cal_nav")
    val MediaPkg = ActionParameters.Key<String>("media_pkg")
    val StackDelta = ActionParameters.Key<Int>("stack_delta")
    val StackCount = ActionParameters.Key<Int>("stack_count")
    val HabitId = ActionParameters.Key<String>("habit_id")
    val TaskId = ActionParameters.Key<String>("task_id")
    val WaterDeltaMl = ActionParameters.Key<Int>("water_delta_ml")
    val WaterAction = ActionParameters.Key<String>("water_action")
    val FocusCmd = ActionParameters.Key<String>("focus_cmd")
    val SearchShortcut = ActionParameters.Key<String>("search_shortcut")
    val SearchProviderName = ActionParameters.Key<String>("search_provider")
}

class MediaControlAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        when (parameters[WidgetActionKeys.MediaCmd]) {
            "prev" -> app.container.mediaProvider.skipPrevious()
            "next" -> app.container.mediaProvider.skipNext()
            else -> app.container.mediaProvider.togglePlayPause()
        }
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class WeatherRefreshAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        val settings = app.container.preferences.settingsFlow.first()
        val appWidgetId = parameters[WidgetActionKeys.WidgetAppId] ?: -1
        val liveCfg = if (appWidgetId > 0) app.container.widgetRepository.resolveInstance(appWidgetId) else null
        val city = (liveCfg?.weatherCity ?: parameters[WidgetActionKeys.WeatherCity]).orEmpty()
            .ifBlank { settings.weatherCity }
        val useGps = liveCfg?.weatherUseGps ?: parameters[WidgetActionKeys.WeatherGps] ?: settings.weatherUseGps
        val res = app.container.weatherService.fetchWeather(city, useGps)
        if (res is WeatherSnapshot.Ready) {
            val cacheKey = when {
                city.isNotBlank() -> city
                useGps -> "__gps__"
                else -> res.locationName
            }
            app.container.preferences.saveWeather(res, cityKey = cacheKey)
        }
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class QuickToggleAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val name = parameters[WidgetActionKeys.ToggleName] ?: return
        val type = runCatching { ToggleType.valueOf(name) }.getOrNull() ?: return
        SystemLaunchers.openQuickToggle(context, type)
    }
}

class NextQuoteAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        app.container.preferences.incrementQuoteIndex(QuotesAndGameEngine.quotes.size)
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class TicTacToeMoveAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val idx = parameters[WidgetActionKeys.TttCell] ?: return
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        val current = app.container.preferences.ticTacToeFlow.first()
        val next = QuotesAndGameEngine.makeMove(current, idx)
        app.container.preferences.updateTicTacToe(next)
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class TicTacToeResetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        app.container.preferences.updateTicTacToe(TicTacToeState())
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class ContactShortcutAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val uri = parameters[WidgetActionKeys.ContactUri].orEmpty()
        val phone = parameters[WidgetActionKeys.ContactPhone].orEmpty()
        SystemLaunchers.launchContact(context, uri, phone)
    }
}

class RefreshCompassWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        app.container.compassProvider.sampleOnce()
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class OpenCalendarAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        SystemLaunchers.openCalendar(context)
    }
}

class OpenUsageAccessAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        app.container.screenTimeProvider.openUsageSettings()
    }
}

class RefreshAllAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class CalendarMonthNavAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        when (parameters[WidgetActionKeys.CalendarNav]) {
            "prev" -> app.container.preferences.shiftCalendarMonth(-1, reset = false)
            "next" -> app.container.preferences.shiftCalendarMonth(1, reset = false)
            else -> app.container.preferences.shiftCalendarMonth(0, reset = true)
        }
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class OpenMediaAppAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val pkg = parameters[WidgetActionKeys.MediaPkg].orEmpty()
        if (pkg.isBlank()) return
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        app.container.installedAppsProvider.launchApp(pkg)
    }
}

class StackPageNavAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val delta = parameters[WidgetActionKeys.StackDelta] ?: 1
        val count = parameters[WidgetActionKeys.StackCount] ?: 4
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        app.container.preferences.shiftStackPage(delta, count)
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class ToggleHabitAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val habitId = parameters[WidgetActionKeys.HabitId].orEmpty()
        if (habitId.isBlank()) return
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        app.container.habitNoteRepository.toggleCompleted(habitId)
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class ToggleTodoTaskAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val taskId = parameters[WidgetActionKeys.TaskId].orEmpty()
        if (taskId.isBlank()) return
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        app.container.todoRepository.toggleTask(taskId)
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class CycleTodoListAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        val appWidgetId = parameters[WidgetActionKeys.WidgetAppId] ?: -1
        if (appWidgetId <= 0) return
        val lists = app.container.todoRepository.getListsOnce()
        if (lists.size <= 1) return
        val cfg = app.container.widgetRepository.resolveInstance(appWidgetId) ?: return
        val idx = lists.indexOfFirst { it.id == cfg.activeTodoListId }
        val next = lists[(idx + 1) % lists.size]
        app.container.widgetRepository.saveForInstance(appWidgetId, cfg.copy(activeTodoListId = next.id))
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class AddWaterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        when (parameters[WidgetActionKeys.WaterAction]) {
            "reset" -> app.container.waterRepository.resetToday()
            "unit" -> {
                val cur = app.container.waterRepository.getTodayOnce()
                val nextUnit = if (cur.unit.equals("oz", ignoreCase = true)) "ml" else "oz"
                app.container.waterRepository.updateGoalAndUnit(cur.goalMl, nextUnit)
            }
            else -> {
                val delta = parameters[WidgetActionKeys.WaterDeltaMl] ?: 250
                app.container.waterRepository.addWater(delta)
            }
        }
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class FocusTimerAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        when (parameters[WidgetActionKeys.FocusCmd]) {
            "switch" -> app.container.preferences.completeOrSwitchFocusMode()
            "reset" -> app.container.preferences.resetFocusTimer()
            else -> app.container.preferences.toggleFocusRunning()
        }
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class CycleCountdownAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.applicationContext as? M3WidgetStudioApp ?: return
        val delta = parameters[WidgetActionKeys.StackDelta] ?: 1
        val total = app.container.countdownRepository.getAllOnce().size.coerceAtLeast(1)
        app.container.preferences.shiftCountdownIndex(delta, total)
        WidgetUpdateCoordinator.updateAll(context)
    }
}

class OpenSearchShortcutAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val rawShortcut = parameters[WidgetActionKeys.SearchShortcut] ?: return
        val shortcut = runCatching { SearchShortcutType.valueOf(rawShortcut) }.getOrNull() ?: return
        val provider = SearchProvider.fromName(parameters[WidgetActionKeys.SearchProviderName].orEmpty())
        SearchCapabilityHelper.launchShortcut(context, shortcut, provider)
    }
}
