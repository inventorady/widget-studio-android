package com.m3widgetstudio.app.domain.model

/**
 * Widget-specific external source or permission requirement surfaced inside Customization Studio.
 */
enum class WidgetSourceKind {
    NONE,
    WEATHER,
    PHOTO,
    CONTACT,
    LOCATION,
    CALENDAR,
    USAGE_ACCESS,
    MEDIA_ACCESS,
    STEP_COUNTER,
    COMPASS,
    ADAPTIVE_RULES,
    SMART_STACK,
    HABIT_NOTE,
    TODO_LIST,
    WATER_TRACKER,
    BLUETOOTH_BATTERY,
    FOCUS_TIMER,
    COUNTDOWN,
    WORLD_CLOCK,
    CUSTOM_TEXT,
    APP_SHORTCUTS
}

/**
 * Defines which sizes, shapes, styling controls, and data-source options are genuinely applicable
 * to a given [WidgetCategory]. Prevents exposing irrelevant or non-functional controls across widgets.
 */
data class WidgetCustomizationSpec(
    val supportedSizes: List<Pair<Int, Int>>,
    val allowedShapes: List<WidgetShapeStyle>,
    val supportsCornerRadius: Boolean,
    val supportsTypography: Boolean,
    val supportsAlignment: Boolean,
    val supportsLayoutMode: Boolean,
    val allowedLayoutModes: List<WidgetLayoutMode> = WidgetLayoutMode.entries,
    val supportsIconStyle: Boolean,
    val supportsDateFormat: Boolean,
    val supports24Hour: Boolean,
    val supportsShowSeconds: Boolean,
    val sourceKind: WidgetSourceKind = WidgetSourceKind.NONE
)

private val WideShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE, WidgetShapeStyle.PILL)
private val SquareAndFreeShapes = listOf(
    WidgetShapeStyle.ROUNDED,
    WidgetShapeStyle.CIRCLE,
    WidgetShapeStyle.SQUIRCLE,
    WidgetShapeStyle.PETAL,
    WidgetShapeStyle.CLOVER
)
private val AllShapes = WidgetShapeStyle.entries

fun WidgetCategory.customizationSpec(): WidgetCustomizationSpec = when (this) {
    WidgetCategory.DIGITAL_MINIMAL -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 1, 4 to 1, 4 to 2),
        allowedShapes = WideShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = false,
        supportsDateFormat = true,
        supports24Hour = true,
        supportsShowSeconds = true
    )

    WidgetCategory.DIGITAL_EXPRESSIVE -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE, WidgetShapeStyle.PILL, WidgetShapeStyle.CLOVER),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        supportsIconStyle = false,
        supportsDateFormat = true,
        supports24Hour = true,
        supportsShowSeconds = true
    )

    WidgetCategory.DIGITAL_STACKED -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 2 to 1),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = false,
        supportsDateFormat = false,
        supports24Hour = true,
        supportsShowSeconds = false
    )

    WidgetCategory.ANALOG_PIXEL,
    WidgetCategory.ANALOG_PETAL,
    WidgetCategory.ANALOG_DOT_MATRIX -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 4),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = false,
        supportsAlignment = false,
        supportsLayoutMode = false,
        supportsIconStyle = false,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = true
    )

    WidgetCategory.DATE_PILL -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 1, 4 to 2),
        allowedShapes = WideShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = false,
        supportsDateFormat = true,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.CALENDAR_AGENDA -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = false,
        supportsDateFormat = true,
        supports24Hour = true,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.CALENDAR
    )

    WidgetCategory.CALENDAR_MONTH -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = false,
        supportsLayoutMode = false,
        supportsIconStyle = false,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.CALENDAR
    )

    WidgetCategory.WEATHER_COMPACT -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 1, 4 to 2),
        allowedShapes = AllShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.WEATHER
    )

    WidgetCategory.WEATHER_FORECAST -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.BALANCED, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.WEATHER
    )

    WidgetCategory.BATTERY_RING -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 4),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = false,
        supportsLayoutMode = false,
        supportsIconStyle = false,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.BATTERY_PILL -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 1, 4 to 2),
        allowedShapes = WideShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.SYSTEM_STORAGE_RAM -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 1, 4 to 2),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = false,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.SYSTEM_SCREEN_TIME -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.USAGE_ACCESS
    )

    WidgetCategory.SEARCH_BAR -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 1, 4 to 1, 4 to 2),
        allowedShapes = WideShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.MUSIC_PLAYER -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE, WidgetShapeStyle.PILL),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = false,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.MEDIA_ACCESS
    )

    WidgetCategory.QUICK_SETTINGS -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 1, 4 to 2),
        allowedShapes = WideShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = false,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.CONTACT_SHORTCUT -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 1),
        allowedShapes = AllShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = false,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.CONTACT
    )

    WidgetCategory.PHOTO_FRAME -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2, 4 to 4),
        allowedShapes = AllShapes,
        supportsCornerRadius = true,
        supportsTypography = false,
        supportsAlignment = false,
        supportsLayoutMode = false,
        supportsIconStyle = false,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.PHOTO
    )

    WidgetCategory.PEDOMETER -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.STEP_COUNTER
    )

    WidgetCategory.COMPASS -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = false,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED),
        supportsIconStyle = false,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.COMPASS
    )

    WidgetCategory.LOCATION_STATUS -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 1, 4 to 2),
        allowedShapes = AllShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.LOCATION
    )

    WidgetCategory.QUOTES_FACTS -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.MINI_GAME_TTT -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 4, 2 to 2),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = false,
        supportsLayoutMode = false,
        supportsIconStyle = false,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.ADAPTIVE_ROUTINE -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 1),
        allowedShapes = WideShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = true,
        supportsDateFormat = true,
        supports24Hour = true,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.ADAPTIVE_RULES
    )

    WidgetCategory.SMART_STACK -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 4, 2 to 2),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = true,
        supports24Hour = true,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.SMART_STACK
    )

    WidgetCategory.NETWORK_DASHBOARD -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 1),
        allowedShapes = WideShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.HABIT_NOTE -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 4, 2 to 2),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.HABIT_NOTE
    )

    WidgetCategory.TODO_LIST -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2, 4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.TODO_LIST
    )

    WidgetCategory.WATER_TRACKER -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.WATER_TRACKER
    )

    WidgetCategory.BLUETOOTH_BATTERY -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2, 4 to 1),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE, WidgetShapeStyle.PILL),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.BLUETOOTH_BATTERY
    )

    WidgetCategory.FOCUS_TIMER -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.FOCUS_TIMER
    )

    WidgetCategory.COUNTDOWN -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2, 4 to 1),
        allowedShapes = AllShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.COUNTDOWN
    )

    WidgetCategory.ANALOG_3D -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 4),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = false,
        supportsAlignment = false,
        supportsLayoutMode = false,
        supportsIconStyle = false,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = true
    )

    WidgetCategory.DIGITAL_FLIP -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE, WidgetShapeStyle.PILL),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = false,
        supportsDateFormat = true,
        supports24Hour = true,
        supportsShowSeconds = true
    )

    WidgetCategory.WORLD_CLOCK -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 2, 4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.BALANCED, WidgetLayoutMode.SPLIT),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = true,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.WORLD_CLOCK
    )

    WidgetCategory.WEATHER_DIAL -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.WEATHER
    )

    WidgetCategory.COMPASS_MINIMAL -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.COMPASS
    )

    WidgetCategory.COMPASS_DIGITAL -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE, WidgetShapeStyle.PILL),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.COMPASS
    )

    WidgetCategory.BATTERY_ROTATING_DIAL -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2),
        allowedShapes = SquareAndFreeShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = false,
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false
    )

    WidgetCategory.CUSTOM_TEXT -> WidgetCustomizationSpec(
        supportedSizes = listOf(2 to 2, 4 to 2, 4 to 4),
        allowedShapes = AllShapes,
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED, WidgetLayoutMode.EXPRESSIVE),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.CUSTOM_TEXT
    )

    WidgetCategory.APP_SHORTCUTS -> WidgetCustomizationSpec(
        supportedSizes = listOf(4 to 1, 4 to 2, 4 to 4),
        allowedShapes = listOf(WidgetShapeStyle.ROUNDED, WidgetShapeStyle.SQUIRCLE, WidgetShapeStyle.PILL),
        supportsCornerRadius = true,
        supportsTypography = true,
        supportsAlignment = true,
        supportsLayoutMode = true,
        allowedLayoutModes = listOf(WidgetLayoutMode.COMPACT, WidgetLayoutMode.BALANCED),
        supportsIconStyle = true,
        supportsDateFormat = false,
        supports24Hour = false,
        supportsShowSeconds = false,
        sourceKind = WidgetSourceKind.APP_SHORTCUTS
    )
}

fun WidgetCategory.defaultShapeStyle(): WidgetShapeStyle = when (this) {
    WidgetCategory.ANALOG_PETAL -> WidgetShapeStyle.PETAL
    WidgetCategory.ANALOG_PIXEL,
    WidgetCategory.ANALOG_DOT_MATRIX,
    WidgetCategory.ANALOG_3D,
    WidgetCategory.WEATHER_DIAL,
    WidgetCategory.COMPASS_MINIMAL,
    WidgetCategory.BATTERY_RING,
    WidgetCategory.BATTERY_ROTATING_DIAL -> WidgetShapeStyle.CIRCLE
    WidgetCategory.SEARCH_BAR,
    WidgetCategory.DATE_PILL,
    WidgetCategory.BATTERY_PILL -> WidgetShapeStyle.PILL
    WidgetCategory.MUSIC_PLAYER,
    WidgetCategory.PHOTO_FRAME,
    WidgetCategory.DIGITAL_FLIP -> WidgetShapeStyle.SQUIRCLE
    else -> WidgetShapeStyle.ROUNDED
}

fun WidgetCategory.defaultAnimationStyle(): WidgetAnimationStyle = when (this) {
    WidgetCategory.ANALOG_3D -> WidgetAnimationStyle.CARD_FLIP_3D
    WidgetCategory.DIGITAL_FLIP -> WidgetAnimationStyle.VERTICAL_FLIP
    WidgetCategory.WEATHER_DIAL,
    WidgetCategory.COMPASS,
    WidgetCategory.COMPASS_MINIMAL,
    WidgetCategory.COMPASS_DIGITAL,
    WidgetCategory.BATTERY_ROTATING_DIAL -> WidgetAnimationStyle.ROTATE_360
    WidgetCategory.BATTERY_RING,
    WidgetCategory.BATTERY_PILL,
    WidgetCategory.HABIT_NOTE,
    WidgetCategory.WATER_TRACKER,
    WidgetCategory.FOCUS_TIMER -> WidgetAnimationStyle.CIRCULAR_PROGRESS
    WidgetCategory.CUSTOM_TEXT -> WidgetAnimationStyle.CARD_FLIP_3D
    else -> WidgetAnimationStyle.NONE
}
