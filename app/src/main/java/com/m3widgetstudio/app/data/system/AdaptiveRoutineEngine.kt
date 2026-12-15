package com.m3widgetstudio.app.data.system

import com.m3widgetstudio.app.domain.model.BatterySnapshot
import com.m3widgetstudio.app.domain.model.CalendarSnapshot
import com.m3widgetstudio.app.domain.model.LiveSystemSnapshot
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.utils.WidgetFormattingUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AdaptiveCardState(
    val routineBadge: String,
    val headline: String,
    val detail: String,
    val isAlert: Boolean
)

object AdaptiveRoutineEngine {

    fun evaluate(
        config: WidgetConfig,
        live: LiveSystemSnapshot,
        nowMillis: Long = System.currentTimeMillis()
    ): AdaptiveCardState {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val routine = when (hour) {
            in 5..11 -> "Morning Routine"
            in 12..17 -> "Focus Routine"
            in 18..22 -> "Evening Routine"
            else -> "Night Routine"
        }

        // Priority 1: Low battery safeguard rule
        val battery = live.battery
        if (config.adaptiveLowBatteryThreshold > 0 &&
            battery.percentage in 1..config.adaptiveLowBatteryThreshold &&
            !battery.isCharging
        ) {
            return AdaptiveCardState(
                routineBadge = "$routine • Power Alert",
                headline = "Battery at ${battery.percentage}%",
                detail = "Below ${config.adaptiveLowBatteryThreshold}% threshold • Plug in soon",
                isAlert = true
            )
        }

        // Priority 2: Upcoming calendar event within 3 hours (when permission granted)
        val calSnap = live.calendar
        if (config.adaptiveShowCalendarEvent && calSnap.hasPermission) {
            val threeHoursMs = 3L * 60L * 60L * 1000L
            val upcoming = calSnap.events.firstOrNull { ev ->
                ev.beginMillis in nowMillis..(nowMillis + threeHoursMs)
            }
            if (upcoming != null) {
                val timeLabel = if (upcoming.isAllDay) {
                    upcoming.timeLabel
                } else {
                    val fmt = if (config.use24Hour) "HH:mm" else "h:mm a"
                    SimpleDateFormat(fmt, Locale.getDefault()).format(Date(upcoming.beginMillis))
                }
                return AdaptiveCardState(
                    routineBadge = "$routine • Up Next",
                    headline = upcoming.title,
                    detail = "Starts $timeLabel",
                    isAlert = false
                )
            }
        }

        // Priority 3: Weather rain / storm advisory OR weather overview
        val weather = live.weather
        if (config.adaptiveShowWeatherAlert && weather is WeatherSnapshot.Ready) {
            val tempStr = WidgetFormattingUtils.formatTemperature(weather.tempCelsius, config.weatherUseCelsius)
            if (weather.weatherCode >= 51) {
                return AdaptiveCardState(
                    routineBadge = "$routine • Weather Alert",
                    headline = "${weather.conditionLabel} ($tempStr)",
                    detail = "${weather.locationName} • Wind ${weather.windKmh.toInt()} km/h",
                    isAlert = true
                )
            }
            return AdaptiveCardState(
                routineBadge = routine,
                headline = "$tempStr in ${weather.locationName}",
                detail = "${weather.conditionLabel} • Battery ${battery.percentage}%",
                isAlert = false
            )
        }

        // Default context card per time window
        val timeFmt = if (config.use24Hour) "HH:mm" else "h:mm a"
        val timeStr = SimpleDateFormat(timeFmt, Locale.getDefault()).format(Date(nowMillis))
        val fallbackDetail = when (hour) {
            in 5..11 -> "Today: ${live.habitNotes.count { !it.completedToday }} active habit(s)"
            in 12..17 -> "${live.network.transportLabel} • Battery ${battery.percentage}%"
            in 18..22 -> if (battery.isCharging) "Charging (${battery.percentage}%)" else "Battery ${battery.percentage}% for tomorrow"
            else -> "Quiet hours • ${live.device.freeStorageGb.let { String.format(Locale.US, "%.1f GB free", it) }}"
        }
        return AdaptiveCardState(
            routineBadge = routine,
            headline = timeStr,
            detail = fallbackDetail,
            isAlert = false
        )
    }

    fun parseStackCategories(csv: String): List<com.m3widgetstudio.app.domain.model.WidgetCategory> {
        val parsed = csv.split(",")
            .mapNotNull { raw ->
                val t = raw.trim()
                if (t.isEmpty()) null else com.m3widgetstudio.app.domain.model.WidgetCategory.entries.firstOrNull { it.name == t }
            }
            .filter { it != com.m3widgetstudio.app.domain.model.WidgetCategory.SMART_STACK }
            .distinct()
        return if (parsed.isNotEmpty()) parsed else listOf(
            com.m3widgetstudio.app.domain.model.WidgetCategory.DIGITAL_MINIMAL,
            com.m3widgetstudio.app.domain.model.WidgetCategory.WEATHER_COMPACT,
            com.m3widgetstudio.app.domain.model.WidgetCategory.BATTERY_PILL,
            com.m3widgetstudio.app.domain.model.WidgetCategory.QUOTES_FACTS
        )
    }
}
