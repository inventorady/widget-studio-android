package com.m3widgetstudio.app.domain.model

import java.util.UUID

enum class BackgroundStyle(val label: String) {
    SOLID("Solid"),
    GRADIENT("Gradient"),
    TRANSPARENT("Transparent"),
    FROSTED_TONAL("Frosted Tonal")
}

enum class TemplateCategory(val label: String) {
    MINIMAL("Minimal"),
    MATERIAL_YOU("Material You"),
    NEON("Neon"),
    GLASS("Glass"),
    THREE_D("3D"),
    LUXURY("Luxury"),
    PRODUCTIVITY("Productivity"),
    NATURE("Nature"),
    AMOLED("AMOLED"),
    GRADIENT("Gradient"),
    AESTHETIC("Aesthetic"),
    RETRO("Retro"),
    PROFESSIONAL("Professional")
}

data class CustomTemplateItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val templateCategory: TemplateCategory,
    val config: WidgetConfig,
    val isFavorite: Boolean = false,
    val isBuiltIn: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

data class TodoList(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class TodoTask(
    val id: String = UUID.randomUUID().toString(),
    val listId: String,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class WaterIntakeEntry(
    val dateKey: String,
    val totalMl: Int = 0,
    val goalMl: Int = 2000,
    val unit: String = "ml",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun displayAmount(ml: Int = totalMl): String =
        if (unit.equals("oz", ignoreCase = true)) {
            "${(ml / 29.5735).toInt()} oz"
        } else {
            "$ml ml"
        }

    fun progressFraction(): Float = (totalMl.toFloat() / goalMl.coerceAtLeast(250).toFloat()).coerceIn(0f, 1f)
}

data class CountdownItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val targetMillis: Long,
    val accentHex: String = "#D0BCFF",
    val createdAt: Long = System.currentTimeMillis()
)

data class FocusSessionState(
    val durationMinutes: Int = 25,
    val breakMinutes: Int = 5,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isBreakMode: Boolean = false,
    val endEpochMillis: Long = 0L,
    val completedSessionsToday: Int = 0,
    val focusMinutesToday: Int = 0,
    val statsDateKey: String = ""
) {
    fun currentRemainingSeconds(nowMillis: Long = System.currentTimeMillis()): Int {
        if (!isRunning || endEpochMillis <= 0L) return remainingSeconds.coerceAtLeast(0)
        return ((endEpochMillis - nowMillis) / 1000L).toInt().coerceAtLeast(0)
    }

    fun progressFraction(nowMillis: Long = System.currentTimeMillis()): Float {
        val totalSecs = (if (isBreakMode) breakMinutes else durationMinutes).coerceAtLeast(1) * 60f
        val rem = currentRemainingSeconds(nowMillis).toFloat()
        return (1f - (rem / totalSecs)).coerceIn(0f, 1f)
    }
}

data class BluetoothDeviceBatteryInfo(
    val name: String,
    val deviceTypeLabel: String,
    val batteryPercent: Int? = null, // null when OS/device does not expose battery level
    val isConnected: Boolean = true
)

data class BluetoothBatterySnapshot(
    val hasPermission: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val devices: List<BluetoothDeviceBatteryInfo> = emptyList()
)

data class HourlyForecastItem(
    val hourLabel: String,
    val weatherCode: Int,
    val tempCelsius: Double
)
