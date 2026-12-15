package com.m3widgetstudio.app.domain.model

import java.util.UUID

enum class WidgetCategoryGroup(val title: String, val subtitle: String) {
    CLOCKS("Clocks", "Pixel, Petal, Dot-Matrix & Expressive M3 timepieces"),
    WEATHER_DATE("Weather & Date", "Live Open-Meteo forecasts & Material You dates"),
    BATTERY_SYSTEM("Battery & System", "Live battery rings, storage, RAM & Screen Time"),
    CALENDAR_NOTES("Calendar & Notes", "Schedules, agenda & quick focus notes"),
    MEDIA_SEARCH("Media & Search", "Now Playing controls & M3 search bars"),
    EXPRESSIVE_EXTRAS("Tools & Expressive", "Photos, Quick Toggles, Contacts, Pedometer, Compass, Quotes & Mini-Game")
}

enum class WidgetCategory(
    val displayName: String,
    val description: String,
    val group: WidgetCategoryGroup,
    val defaultWidthCells: Int,
    val defaultHeightCells: Int,
    val supportsDynamicShapes: Boolean = true
) {
    DIGITAL_MINIMAL("Minimal M3 Clock", "Clean pill digital time with date", WidgetCategoryGroup.CLOCKS, 4, 2),
    DIGITAL_EXPRESSIVE("Expressive Split Clock", "Two-tone oversized M3 typography clock", WidgetCategoryGroup.CLOCKS, 4, 2),
    DIGITAL_STACKED("Stacked Hour/Minute", "Vertical bold digital clock for 2×2 spaces", WidgetCategoryGroup.CLOCKS, 2, 2),
    ANALOG_PIXEL("Pixel Analog Clock", "Android 12+ live ticking analog dial", WidgetCategoryGroup.CLOCKS, 2, 2),
    ANALOG_PETAL("M3 Petal Clock", "Scalloped flower-petal analog dial", WidgetCategoryGroup.CLOCKS, 2, 2),
    ANALOG_DOT_MATRIX("Dot-Matrix Clock", "Expressive dot-ring geometric timepiece", WidgetCategoryGroup.CLOCKS, 2, 2),
    DATE_PILL("Material Date Pill", "Expressive weekday badge & date block", WidgetCategoryGroup.WEATHER_DATE, 4, 1),
    CALENDAR_AGENDA("Calendar Agenda", "Upcoming local calendar events & date", WidgetCategoryGroup.CALENDAR_NOTES, 4, 2),
    CALENDAR_MONTH("Monthly Calendar", "Full month grid with today highlight", WidgetCategoryGroup.CALENDAR_NOTES, 4, 4),
    WEATHER_COMPACT("Compact Weather", "Live temperature & condition badge", WidgetCategoryGroup.WEATHER_DATE, 2, 2),
    WEATHER_FORECAST("Weather Forecast", "Conditions, humidity, wind & 3-day outlook", WidgetCategoryGroup.WEATHER_DATE, 4, 2),
    BATTERY_RING("Battery Ring", "Circular M3 battery percentage & charging status", WidgetCategoryGroup.BATTERY_SYSTEM, 2, 2),
    BATTERY_PILL("Battery Capsule", "Wide charging status, health & temp bar", WidgetCategoryGroup.BATTERY_SYSTEM, 4, 1),
    SYSTEM_STORAGE_RAM("Device Storage & RAM", "Live memory & internal storage gauges", WidgetCategoryGroup.BATTERY_SYSTEM, 4, 2),
    SYSTEM_SCREEN_TIME("Screen Time Today", "Daily usage total via Usage Access", WidgetCategoryGroup.BATTERY_SYSTEM, 2, 2),
    SEARCH_BAR("Expressive Search", "Material You search pill & voice action", WidgetCategoryGroup.MEDIA_SEARCH, 4, 1),
    MUSIC_PLAYER("Music Controls", "Now Playing track metadata & media controls", WidgetCategoryGroup.MEDIA_SEARCH, 4, 2),
    QUICK_SETTINGS("Control Toggles", "Wi-Fi, Bluetooth, Volume & Display panels", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 4, 2),
    CONTACT_SHORTCUT("Contact Shortcut", "One-tap favorite contact launcher", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 2, 2),
    PHOTO_FRAME("Dynamic Photo Frame", "Custom gallery image clipped to M3 shapes", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 2, 2),
    PEDOMETER("Step Counter", "Hardware step sensor daily progress", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 2, 2),
    COMPASS("Live Compass", "Magnetometer azimuth heading & cardinal dial", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 2, 2),
    LOCATION_STATUS("Location & City", "Current city/locality from optional GPS", WidgetCategoryGroup.WEATHER_DATE, 2, 2),
    QUOTES_FACTS("Quotes & Facts", "Daily expressive quote or science fact", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 4, 2),
    MINI_GAME_TTT("Tic-Tac-Toe Game", "Playable home screen M3 Tic-Tac-Toe widget", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 4, 4),
    ADAPTIVE_ROUTINE("Adaptive Smart Card", "Context-aware routines, battery & event alerts", WidgetCategoryGroup.WEATHER_DATE, 4, 2),
    SMART_STACK("Smart Widget Stack", "Multi-card interactive swipe/cycle widget deck", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 4, 2),
    NETWORK_DASHBOARD("Connectivity & Device", "Live Wi-Fi/5G link, battery & storage card", WidgetCategoryGroup.BATTERY_SYSTEM, 4, 2),
    HABIT_NOTE("Notes & Daily Habits", "Quick focus note & interactive habit check-ins", WidgetCategoryGroup.CALENDAR_NOTES, 4, 2),
    TODO_LIST("Interactive To-Do", "Multi-list tasks checkable directly on Home Screen", WidgetCategoryGroup.CALENDAR_NOTES, 4, 4),
    WATER_TRACKER("Water Intake", "Daily hydration goal, quick-add & unit tracker", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 2, 2),
    BLUETOOTH_BATTERY("Audio & Phone Battery", "Phone & connected Bluetooth battery hub", WidgetCategoryGroup.BATTERY_SYSTEM, 4, 2),
    FOCUS_TIMER("Focus Pomodoro Timer", "Interactive focus & break timer with daily stats", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 2, 2),
    COUNTDOWN("Event Countdown", "Track remaining days & hours to target dates", WidgetCategoryGroup.CALENDAR_NOTES, 4, 2),
    ANALOG_3D("3D Rotating Clock", "Perspective 3D analog clock with animated hands", WidgetCategoryGroup.CLOCKS, 2, 2),
    DIGITAL_FLIP("Animated Flip Clock", "Retro-modern split-flap animated number clock", WidgetCategoryGroup.CLOCKS, 4, 2),
    WORLD_CLOCK("World Clocks", "Track multiple global cities & time zones live", WidgetCategoryGroup.CLOCKS, 4, 2),
    WEATHER_DIAL("Rotating Weather Dial", "Circular weather, sunrise/sunset & condition dial", WidgetCategoryGroup.WEATHER_DATE, 2, 2),
    COMPASS_MINIMAL("Minimal Compass", "Clean hairline magnetometer azimuth & cardinal indicator", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 2, 2),
    COMPASS_DIGITAL("Digital Heading Compass", "Full telemetry degrees, cardinal & calibration card", WidgetCategoryGroup.EXPRESSIVE_EXTRAS, 4, 2),
    BATTERY_ROTATING_DIAL("Rotating Battery Dial", "Animated turbine dial & charging progress gauge", WidgetCategoryGroup.BATTERY_SYSTEM, 2, 2),
    CUSTOM_TEXT("Custom Text Card", "Customizable headline, note typography & flip back", WidgetCategoryGroup.CALENDAR_NOTES, 4, 2),
    APP_SHORTCUTS("App Shortcuts Dock", "Quick-launch multi-app shortcut bar or grid", WidgetCategoryGroup.MEDIA_SEARCH, 4, 2);

    companion object {
        fun fromName(raw: String): WidgetCategory =
            entries.firstOrNull { it.name == raw } ?: DIGITAL_EXPRESSIVE
    }
}

enum class WidgetShapeStyle(val label: String) {
    ROUNDED("Rounded"),
    CIRCLE("Circle"),
    PILL("Pill"),
    SQUIRCLE("Squircle"),
    PETAL("Petal"),
    CLOVER("Clover")
}

enum class WidgetFontFamilyOption(val label: String) {
    SANS("Roboto Sans"),
    SERIF("Editorial Serif"),
    MONO("Tech Mono"),
    ROUNDED_DISPLAY("Expressive Display")
}

enum class WidgetFontWeightOption(val label: String) {
    LIGHT("Light"),
    REGULAR("Regular"),
    MEDIUM("Medium"),
    BOLD("Bold")
}

enum class WidgetLayoutMode(val label: String) {
    COMPACT("Compact"),
    BALANCED("Balanced"),
    SPLIT("Split"),
    EXPRESSIVE("Expressive")
}

enum class WidgetAlignment(val label: String) {
    START("Start"),
    CENTER("Center"),
    END("End")
}

enum class WidgetIconStyle(val label: String) {
    FILLED("Filled"),
    OUTLINED("Outlined"),
    TONAL_BADGE("Tonal Badge")
}

enum class WidgetDateFormat(val label: String, val pattern: String) {
    EEE_MMM_D("Thu, Dec 10", "EEE, MMM d"),
    EEEE_MMMM_D("Thursday, December 10", "EEEE, MMMM d"),
    DD_MM_YYYY("10/12/2026", "dd/MM/yyyy"),
    YYYY_MM_DD("2026-12-10", "yyyy-MM-dd")
}

enum class WidgetThemeOverride(val label: String) {
    AUTO("System Auto"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AppLanguageOption(val tag: String, val displayName: String) {
    SYSTEM("system", "System Default"),
    ENGLISH("en", "English"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    ARABIC("ar", "العربية (RTL)")
}

enum class FeedbackCategory(val label: String) {
    BUG("Bug Report"),
    WIDGET_IDEA("Widget Idea"),
    COMPATIBILITY("Device / Launcher Issue"),
    GENERAL("General Feedback")
}

data class MaterialWallpaperPalette(
    val id: String,
    val name: String,
    val wallpaperStartHex: String,
    val wallpaperEndHex: String,
    val lightBgHex: String,
    val lightTextHex: String,
    val lightAccentHex: String,
    val darkBgHex: String,
    val darkTextHex: String,
    val darkAccentHex: String
)

object CuratedWallpaperPalettes {
    val all = listOf(
        MaterialWallpaperPalette(
            id = "m3_lavender",
            name = "Pixel Lavender",
            wallpaperStartHex = "#1E1A2E",
            wallpaperEndHex = "#4A3A7A",
            lightBgHex = "#F3EDFF",
            lightTextHex = "#1D192B",
            lightAccentHex = "#6750A4",
            darkBgHex = "#2B2440",
            darkTextHex = "#F3EDFF",
            darkAccentHex = "#D0BCFF"
        ),
        MaterialWallpaperPalette(
            id = "m3_sage",
            name = "Eucalyptus Botanical",
            wallpaperStartHex = "#102820",
            wallpaperEndHex = "#275845",
            lightBgHex = "#E6F4EA",
            lightTextHex = "#0D2018",
            lightAccentHex = "#1E6F50",
            darkBgHex = "#1B3128",
            darkTextHex = "#E6F4EA",
            darkAccentHex = "#86EFAC"
        ),
        MaterialWallpaperPalette(
            id = "m3_ocean",
            name = "Cobalt Sky",
            wallpaperStartHex = "#0E1D33",
            wallpaperEndHex = "#1E4C78",
            lightBgHex = "#E8F1FF",
            lightTextHex = "#0F1E36",
            lightAccentHex = "#0B57D0",
            darkBgHex = "#192A42",
            darkTextHex = "#E8F1FF",
            darkAccentHex = "#7DD3FC"
        ),
        MaterialWallpaperPalette(
            id = "m3_terracotta",
            name = "Expressive Terracotta",
            wallpaperStartHex = "#301718",
            wallpaperEndHex = "#6B302C",
            lightBgHex = "#FFEBE6",
            lightTextHex = "#331412",
            lightAccentHex = "#B3261E",
            darkBgHex = "#3D211F",
            darkTextHex = "#FFEBE6",
            darkAccentHex = "#FFB4AB"
        ),
        MaterialWallpaperPalette(
            id = "m3_amoled",
            name = "Monochrome Ink",
            wallpaperStartHex = "#06070A",
            wallpaperEndHex = "#181B24",
            lightBgHex = "#F8FAFC",
            lightTextHex = "#0F172A",
            lightAccentHex = "#334155",
            darkBgHex = "#0F1117",
            darkTextHex = "#F8FAFC",
            darkAccentHex = "#CBD5E1"
        )
    )

    fun byId(id: String): MaterialWallpaperPalette = all.firstOrNull { it.id == id } ?: all.first()
}

data class WidgetConfig(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "M3 Expressive Widget",
    val category: WidgetCategory = WidgetCategory.DIGITAL_EXPRESSIVE,
    val backgroundColorHex: String = "#2B2440",
    val textColorHex: String = "#F3EDFF",
    val accentColorHex: String = "#D0BCFF",
    val useMaterialYouDynamic: Boolean = true,
    val wallpaperPaletteId: String = "m3_lavender",
    val themeOverride: WidgetThemeOverride = WidgetThemeOverride.AUTO,
    val fontFamily: WidgetFontFamilyOption = WidgetFontFamilyOption.ROUNDED_DISPLAY,
    val fontSizeScale: Float = 1.0f,
    val fontWeight: WidgetFontWeightOption = WidgetFontWeightOption.BOLD,
    val shapeStyle: WidgetShapeStyle = WidgetShapeStyle.ROUNDED,
    val cornerRadiusDp: Float = 26f,
    val internalPaddingDp: Float = 16f,
    val opacity: Float = 0.94f,
    val layoutMode: WidgetLayoutMode = WidgetLayoutMode.EXPRESSIVE,
    val alignment: WidgetAlignment = WidgetAlignment.START,
    val iconStyle: WidgetIconStyle = WidgetIconStyle.TONAL_BADGE,
    val dateFormat: WidgetDateFormat = WidgetDateFormat.EEE_MMM_D,
    val use24Hour: Boolean = false,
    val showSeconds: Boolean = false,
    val widthCells: Int = 4,
    val heightCells: Int = 2,
    val photoUri: String = "",
    val contactUri: String = "",
    val contactName: String = "",
    val contactPhone: String = "",
    val weatherCity: String = "",
    val weatherUseGps: Boolean = true,
    val weatherUseCelsius: Boolean = true,
    val quoteIndex: Int = 0,
    val useTonalGradient: Boolean = false,
    val stackCategoriesCsv: String = "DIGITAL_MINIMAL,WEATHER_COMPACT,BATTERY_PILL,CALENDAR_AGENDA,QUOTES_FACTS",
    val adaptiveLowBatteryThreshold: Int = 20,
    val adaptiveShowCalendarEvent: Boolean = true,
    val adaptiveShowWeatherAlert: Boolean = true,
    val noteBody: String = "Stay focused today.",
    val borderWidthDp: Float = 1.0f,
    val borderColorHex: String = "",
    val backgroundStyle: BackgroundStyle = BackgroundStyle.SOLID,
    val designStyle: WidgetDesignStyle = WidgetDesignStyle.MATERIAL_YOU,
    val primaryColorHex: String = "",
    val secondaryColorHex: String = "",
    val iconColorHex: String = "",
    val glowColorHex: String = "",
    val gradientStartHex: String = "",
    val gradientMidHex: String = "",
    val gradientEndHex: String = "",
    val shadowIntensity: Float = 0.35f,
    val activeTodoListId: String = "list-default",
    val animationsEnabled: Boolean = true,
    val animationStyle: WidgetAnimationStyle = WidgetAnimationStyle.NONE,
    val animationSpeed: Float = 1.0f,
    val animationIntensity: Float = 0.6f,
    val animationDirection: WidgetAnimationDirection = WidgetAnimationDirection.CLOCKWISE,
    val animationRotationAngleDeg: Float = 0f,
    val animationDurationMs: Int = 2400,
    val animationDelayMs: Int = 0,
    val batteryFriendlyAnimation: Boolean = true,
    val animationTriggerMode: WidgetAnimationTrigger = WidgetAnimationTrigger.AUTOMATIC,
    val worldClockZonesCsv: String = "America/New_York,Europe/London,Asia/Tokyo",
    val customTextHeadline: String = "Stay Creative",
    val customTextBackNote: String = "Tap card to flip for quick notes",
    val shortcutPackagesCsv: String = "",
    val searchConfigJson: String = "",
    val isFavorite: Boolean = false,
    val isPreset: Boolean = false,
    val lastUsedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class BatterySnapshot(
    val percentage: Int = 0,
    val isCharging: Boolean = false,
    val chargingSource: String = "Discharging",
    val temperatureC: Float = 0f,
    val healthLabel: String = "Good"
)

sealed interface WeatherSnapshot {
    data object Unconfigured : WeatherSnapshot
    data object Loading : WeatherSnapshot
    data class Error(val message: String) : WeatherSnapshot
    data class Ready(
        val locationName: String,
        val tempCelsius: Double,
        val feelsLikeCelsius: Double,
        val conditionLabel: String,
        val weatherCode: Int,
        val humidityPercent: Int,
        val windKmh: Double,
        val dailyForecast: List<DailyForecastItem> = emptyList(),
        val hourlyForecast: List<HourlyForecastItem> = emptyList(),
        val aqiUs: Int? = null,
        val sunriseLabel: String = "",
        val sunsetLabel: String = "",
        val updatedAtMillis: Long = System.currentTimeMillis()
    ) : WeatherSnapshot
}

data class DailyForecastItem(
    val dayLabel: String,
    val weatherCode: Int,
    val highCelsius: Double,
    val lowCelsius: Double
)

data class CalendarEventSummary(
    val id: Long,
    val title: String,
    val timeLabel: String,
    val beginMillis: Long,
    val isAllDay: Boolean = false
)

data class CalendarSnapshot(
    val hasPermission: Boolean = false,
    val events: List<CalendarEventSummary> = emptyList()
)

data class MediaSnapshot(
    val hasNotificationAccess: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "No Active Media",
    val artist: String = "Start playback in your music app",
    val packageName: String = ""
)

data class DeviceTelemetrySnapshot(
    val deviceModel: String = "Android",
    val androidVersion: String = "Android",
    val usedRamMb: Long = 0,
    val totalRamMb: Long = 0,
    val freeStorageGb: Double = 0.0,
    val totalStorageGb: Double = 0.0
)

data class ScreenTimeSnapshot(
    val hasPermission: Boolean = false,
    val totalMinutesToday: Int = 0,
    val topAppName: String = ""
)

data class PedometerSnapshot(
    val sensorAvailable: Boolean = true,
    val hasPermission: Boolean = false,
    val steps: Int = 0,
    val goalSteps: Int = 8000
)

data class CompassSnapshot(
    val sensorAvailable: Boolean = true,
    val azimuthDegrees: Float = 0f,
    val cardinal: String = "N",
    val accuracyLabel: String = "Ready",
    val needsCalibration: Boolean = false
)

data class LocationSnapshot(
    val hasPermission: Boolean = false,
    val locality: String = "Location permission optional",
    val coordinatesLabel: String = ""
)

data class QuoteFactItem(
    val text: String,
    val author: String,
    val kind: String
)

data class TicTacToeState(
    val board: String = "         ", // 9 chars: 'X', 'O', or ' '
    val nextTurn: Char = 'X',
    val winner: String = "" // "", "X", "O", or "DRAW"
) {
    fun cellAt(index: Int): Char = board.getOrElse(index) { ' ' }
}

data class NetworkSnapshot(
    val transportLabel: String = "Offline",
    val isConnected: Boolean = false,
    val isValidated: Boolean = false,
    val isMetered: Boolean = false,
    val downstreamKbps: Int = 0
)

data class HabitNoteItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isHabit: Boolean = true,
    val completedToday: Boolean = false,
    val streakCount: Int = 0,
    val lastCompletedDate: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class LiveSystemSnapshot(
    val battery: BatterySnapshot = BatterySnapshot(),
    val weather: WeatherSnapshot = WeatherSnapshot.Unconfigured,
    val calendar: CalendarSnapshot = CalendarSnapshot(),
    val media: MediaSnapshot = MediaSnapshot(),
    val device: DeviceTelemetrySnapshot = DeviceTelemetrySnapshot(),
    val screenTime: ScreenTimeSnapshot = ScreenTimeSnapshot(),
    val pedometer: PedometerSnapshot = PedometerSnapshot(),
    val compass: CompassSnapshot = CompassSnapshot(),
    val location: LocationSnapshot = LocationSnapshot(),
    val network: NetworkSnapshot = NetworkSnapshot(),
    val habitNotes: List<HabitNoteItem> = emptyList(),
    val stackPageIndex: Int = 0,
    val countdownIndex: Int = 0,
    val bluetoothBattery: BluetoothBatterySnapshot = BluetoothBatterySnapshot(),
    val todoLists: List<TodoList> = emptyList(),
    val todoTasks: List<TodoTask> = emptyList(),
    val waterIntake: WaterIntakeEntry = WaterIntakeEntry(dateKey = ""),
    val waterHistory: List<WaterIntakeEntry> = emptyList(),
    val countdowns: List<CountdownItem> = emptyList(),
    val focusSession: FocusSessionState = FocusSessionState(),
    val quote: QuoteFactItem = QuoteFactItem(
        "Simplicity is about subtracting the obvious and adding the meaningful.",
        "John Maeda",
        "Design Quote"
    ),
    val ticTacToe: TicTacToeState = TicTacToeState()
)
