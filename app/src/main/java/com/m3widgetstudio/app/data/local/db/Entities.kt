package com.m3widgetstudio.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.m3widgetstudio.app.domain.model.BackgroundStyle
import com.m3widgetstudio.app.domain.model.CountdownItem
import com.m3widgetstudio.app.domain.model.CustomColorTheme
import com.m3widgetstudio.app.domain.model.CustomTemplateItem
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.FolderLayoutStyle
import com.m3widgetstudio.app.domain.model.FolderRotationStyle
import com.m3widgetstudio.app.domain.model.FolderShapeStyle
import com.m3widgetstudio.app.domain.model.HabitNoteItem
import com.m3widgetstudio.app.domain.model.TemplateCategory
import com.m3widgetstudio.app.domain.model.TodoList
import com.m3widgetstudio.app.domain.model.TodoTask
import com.m3widgetstudio.app.domain.model.WaterIntakeEntry
import com.m3widgetstudio.app.domain.model.WidgetAlignment
import com.m3widgetstudio.app.domain.model.WidgetAnimationDirection
import com.m3widgetstudio.app.domain.model.WidgetAnimationStyle
import com.m3widgetstudio.app.domain.model.WidgetAnimationTrigger
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDateFormat
import com.m3widgetstudio.app.domain.model.WidgetDesignStyle
import com.m3widgetstudio.app.domain.model.WidgetFontFamilyOption
import com.m3widgetstudio.app.domain.model.WidgetFontWeightOption
import com.m3widgetstudio.app.domain.model.WidgetIconStyle
import com.m3widgetstudio.app.domain.model.WidgetLayoutMode
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.domain.model.WidgetThemeOverride

@Entity(tableName = "saved_widgets")
data class SavedWidgetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryName: String,
    val backgroundColorHex: String,
    val textColorHex: String,
    val accentColorHex: String,
    val useMaterialYouDynamic: Boolean,
    val wallpaperPaletteId: String,
    val themeOverrideName: String,
    val fontFamilyName: String,
    val fontSizeScale: Float,
    val fontWeightName: String,
    val shapeStyleName: String,
    val cornerRadiusDp: Float,
    val internalPaddingDp: Float,
    val opacity: Float,
    val layoutModeName: String,
    val alignmentName: String,
    val iconStyleName: String,
    val dateFormatName: String,
    val use24Hour: Boolean,
    val showSeconds: Boolean,
    val widthCells: Int,
    val heightCells: Int,
    val photoUri: String,
    val contactUri: String,
    val contactName: String,
    val contactPhone: String,
    val weatherCity: String,
    val weatherUseGps: Boolean,
    val weatherUseCelsius: Boolean,
    val quoteIndex: Int,
    val useTonalGradient: Boolean = false,
    val stackCategoriesCsv: String = "DIGITAL_MINIMAL,WEATHER_COMPACT,BATTERY_PILL,CALENDAR_AGENDA,QUOTES_FACTS",
    val adaptiveLowBatteryThreshold: Int = 20,
    val adaptiveShowCalendarEvent: Boolean = true,
    val adaptiveShowWeatherAlert: Boolean = true,
    val noteBody: String = "Stay focused today.",
    val borderWidthDp: Float = 1.0f,
    val borderColorHex: String = "",
    val backgroundStyleName: String = BackgroundStyle.SOLID.name,
    val designStyleName: String = WidgetDesignStyle.MATERIAL_YOU.name,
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
    val animationStyleName: String = WidgetAnimationStyle.NONE.name,
    val animationSpeed: Float = 1.0f,
    val animationIntensity: Float = 0.6f,
    val animationDirectionName: String = WidgetAnimationDirection.CLOCKWISE.name,
    val animationRotationAngleDeg: Float = 0f,
    val animationDurationMs: Int = 2400,
    val animationDelayMs: Int = 0,
    val batteryFriendlyAnimation: Boolean = true,
    val animationTriggerModeName: String = WidgetAnimationTrigger.AUTOMATIC.name,
    val worldClockZonesCsv: String = "America/New_York,Europe/London,Asia/Tokyo",
    val customTextHeadline: String = "Stay Creative",
    val customTextBackNote: String = "Tap card to flip for quick notes",
    val shortcutPackagesCsv: String = "",
    val searchConfigJson: String = "",
    val isFavorite: Boolean,
    val isPreset: Boolean,
    val lastUsedAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): WidgetConfig = WidgetConfig(
        id = id,
        name = name,
        category = WidgetCategory.fromName(categoryName),
        backgroundColorHex = backgroundColorHex,
        textColorHex = textColorHex,
        accentColorHex = accentColorHex,
        useMaterialYouDynamic = useMaterialYouDynamic,
        wallpaperPaletteId = wallpaperPaletteId,
        themeOverride = enumSafe(themeOverrideName, WidgetThemeOverride.AUTO),
        fontFamily = enumSafe(fontFamilyName, WidgetFontFamilyOption.ROUNDED_DISPLAY),
        fontSizeScale = fontSizeScale,
        fontWeight = enumSafe(fontWeightName, WidgetFontWeightOption.BOLD),
        shapeStyle = enumSafe(shapeStyleName, WidgetShapeStyle.ROUNDED),
        cornerRadiusDp = cornerRadiusDp,
        internalPaddingDp = internalPaddingDp,
        opacity = opacity,
        layoutMode = enumSafe(layoutModeName, WidgetLayoutMode.EXPRESSIVE),
        alignment = enumSafe(alignmentName, WidgetAlignment.START),
        iconStyle = enumSafe(iconStyleName, WidgetIconStyle.TONAL_BADGE),
        dateFormat = enumSafe(dateFormatName, WidgetDateFormat.EEE_MMM_D),
        use24Hour = use24Hour,
        showSeconds = showSeconds,
        widthCells = widthCells,
        heightCells = heightCells,
        photoUri = photoUri,
        contactUri = contactUri,
        contactName = contactName,
        contactPhone = contactPhone,
        weatherCity = weatherCity,
        weatherUseGps = weatherUseGps,
        weatherUseCelsius = weatherUseCelsius,
        quoteIndex = quoteIndex,
        useTonalGradient = useTonalGradient,
        stackCategoriesCsv = stackCategoriesCsv,
        adaptiveLowBatteryThreshold = adaptiveLowBatteryThreshold,
        adaptiveShowCalendarEvent = adaptiveShowCalendarEvent,
        adaptiveShowWeatherAlert = adaptiveShowWeatherAlert,
        noteBody = noteBody,
        borderWidthDp = borderWidthDp,
        borderColorHex = borderColorHex,
        backgroundStyle = enumSafe(backgroundStyleName, BackgroundStyle.SOLID),
        designStyle = enumSafe(designStyleName, WidgetDesignStyle.MATERIAL_YOU),
        primaryColorHex = primaryColorHex,
        secondaryColorHex = secondaryColorHex,
        iconColorHex = iconColorHex,
        glowColorHex = glowColorHex,
        gradientStartHex = gradientStartHex,
        gradientMidHex = gradientMidHex,
        gradientEndHex = gradientEndHex,
        shadowIntensity = shadowIntensity,
        activeTodoListId = activeTodoListId,
        animationsEnabled = animationsEnabled,
        animationStyle = enumSafe(animationStyleName, WidgetAnimationStyle.NONE),
        animationSpeed = animationSpeed,
        animationIntensity = animationIntensity,
        animationDirection = enumSafe(animationDirectionName, WidgetAnimationDirection.CLOCKWISE),
        animationRotationAngleDeg = animationRotationAngleDeg,
        animationDurationMs = animationDurationMs,
        animationDelayMs = animationDelayMs,
        batteryFriendlyAnimation = batteryFriendlyAnimation,
        animationTriggerMode = enumSafe(animationTriggerModeName, WidgetAnimationTrigger.AUTOMATIC),
        worldClockZonesCsv = worldClockZonesCsv,
        customTextHeadline = customTextHeadline,
        customTextBackNote = customTextBackNote,
        shortcutPackagesCsv = shortcutPackagesCsv,
        searchConfigJson = searchConfigJson,
        isFavorite = isFavorite,
        isPreset = isPreset,
        lastUsedAt = lastUsedAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(c: WidgetConfig): SavedWidgetEntity = SavedWidgetEntity(
            id = c.id,
            name = c.name,
            categoryName = c.category.name,
            backgroundColorHex = c.backgroundColorHex,
            textColorHex = c.textColorHex,
            accentColorHex = c.accentColorHex,
            useMaterialYouDynamic = c.useMaterialYouDynamic,
            wallpaperPaletteId = c.wallpaperPaletteId,
            themeOverrideName = c.themeOverride.name,
            fontFamilyName = c.fontFamily.name,
            fontSizeScale = c.fontSizeScale,
            fontWeightName = c.fontWeight.name,
            shapeStyleName = c.shapeStyle.name,
            cornerRadiusDp = c.cornerRadiusDp,
            internalPaddingDp = c.internalPaddingDp,
            opacity = c.opacity,
            layoutModeName = c.layoutMode.name,
            alignmentName = c.alignment.name,
            iconStyleName = c.iconStyle.name,
            dateFormatName = c.dateFormat.name,
            use24Hour = c.use24Hour,
            showSeconds = c.showSeconds,
            widthCells = c.widthCells,
            heightCells = c.heightCells,
            photoUri = c.photoUri,
            contactUri = c.contactUri,
            contactName = c.contactName,
            contactPhone = c.contactPhone,
            weatherCity = c.weatherCity,
            weatherUseGps = c.weatherUseGps,
            weatherUseCelsius = c.weatherUseCelsius,
            quoteIndex = c.quoteIndex,
            useTonalGradient = c.useTonalGradient,
            stackCategoriesCsv = c.stackCategoriesCsv,
            adaptiveLowBatteryThreshold = c.adaptiveLowBatteryThreshold,
            adaptiveShowCalendarEvent = c.adaptiveShowCalendarEvent,
            adaptiveShowWeatherAlert = c.adaptiveShowWeatherAlert,
            noteBody = c.noteBody,
            borderWidthDp = c.borderWidthDp,
            borderColorHex = c.borderColorHex,
            backgroundStyleName = c.backgroundStyle.name,
            designStyleName = c.designStyle.name,
            primaryColorHex = c.primaryColorHex,
            secondaryColorHex = c.secondaryColorHex,
            iconColorHex = c.iconColorHex,
            glowColorHex = c.glowColorHex,
            gradientStartHex = c.gradientStartHex,
            gradientMidHex = c.gradientMidHex,
            gradientEndHex = c.gradientEndHex,
            shadowIntensity = c.shadowIntensity,
            activeTodoListId = c.activeTodoListId,
            animationsEnabled = c.animationsEnabled,
            animationStyleName = c.animationStyle.name,
            animationSpeed = c.animationSpeed,
            animationIntensity = c.animationIntensity,
            animationDirectionName = c.animationDirection.name,
            animationRotationAngleDeg = c.animationRotationAngleDeg,
            animationDurationMs = c.animationDurationMs,
            animationDelayMs = c.animationDelayMs,
            batteryFriendlyAnimation = c.batteryFriendlyAnimation,
            animationTriggerModeName = c.animationTriggerMode.name,
            worldClockZonesCsv = c.worldClockZonesCsv,
            customTextHeadline = c.customTextHeadline,
            customTextBackNote = c.customTextBackNote,
            shortcutPackagesCsv = c.shortcutPackagesCsv,
            searchConfigJson = c.searchConfigJson,
            isFavorite = c.isFavorite,
            isPreset = c.isPreset,
            lastUsedAt = c.lastUsedAt,
            updatedAt = c.updatedAt
        )
    }
}

@Entity(tableName = "widget_bindings")
data class WidgetBindingEntity(
    @PrimaryKey val appWidgetId: Int,
    val savedWidgetId: String,
    val providerKey: String,
    val configSnapshotJson: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val folderId: String = ""
)

@Entity(tableName = "app_folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val packagesJson: String,
    val closedShapeName: String,
    val openedShapeName: String,
    val backgroundColorHex: String,
    val textColorHex: String,
    val accentColorHex: String,
    val useMaterialYouDynamic: Boolean,
    val wallpaperPaletteId: String,
    val transparency: Float,
    val iconSizeDp: Int,
    val iconSpacingDp: Int,
    val folderPaddingDp: Int,
    val cornerRadiusDp: Float,
    val animationStyleName: String,
    val rotationIntensity: Float,
    val animationSpeed: Float,
    val showTitleClosed: Boolean,
    val showTitleOpened: Boolean,
    val layoutStyleName: String,
    val columns: Int,
    val updatedAt: Long
) {
    fun toDomain(decodePackages: (String) -> List<String>): FolderConfig = FolderConfig(
        id = id,
        name = name,
        packageNames = decodePackages(packagesJson),
        closedShape = enumSafe(closedShapeName, FolderShapeStyle.ROUNDED_SQUARE),
        openedShape = enumSafe(openedShapeName, FolderShapeStyle.DYNAMIC_ROUNDED),
        backgroundColorHex = backgroundColorHex,
        textColorHex = textColorHex,
        accentColorHex = accentColorHex,
        useMaterialYouDynamic = useMaterialYouDynamic,
        wallpaperPaletteId = wallpaperPaletteId,
        transparency = transparency,
        iconSizeDp = iconSizeDp,
        iconSpacingDp = iconSpacingDp,
        folderPaddingDp = folderPaddingDp,
        cornerRadiusDp = cornerRadiusDp,
        animationStyle = enumSafe(animationStyleName, FolderRotationStyle.FLIP_3D),
        rotationIntensity = rotationIntensity,
        animationSpeed = animationSpeed,
        showTitleClosed = showTitleClosed,
        showTitleOpened = showTitleOpened,
        layoutStyle = enumSafe(layoutStyleName, FolderLayoutStyle.GRID_2X2),
        columns = columns,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(c: FolderConfig, encodePackages: (List<String>) -> String): FolderEntity = FolderEntity(
            id = c.id,
            name = c.name,
            packagesJson = encodePackages(c.packageNames),
            closedShapeName = c.closedShape.name,
            openedShapeName = c.openedShape.name,
            backgroundColorHex = c.backgroundColorHex,
            textColorHex = c.textColorHex,
            accentColorHex = c.accentColorHex,
            useMaterialYouDynamic = c.useMaterialYouDynamic,
            wallpaperPaletteId = c.wallpaperPaletteId,
            transparency = c.transparency,
            iconSizeDp = c.iconSizeDp,
            iconSpacingDp = c.iconSpacingDp,
            folderPaddingDp = c.folderPaddingDp,
            cornerRadiusDp = c.cornerRadiusDp,
            animationStyleName = c.animationStyle.name,
            rotationIntensity = c.rotationIntensity,
            animationSpeed = c.animationSpeed,
            showTitleClosed = c.showTitleClosed,
            showTitleOpened = c.showTitleOpened,
            layoutStyleName = c.layoutStyle.name,
            columns = c.columns,
            updatedAt = c.updatedAt
        )
    }
}

private inline fun <reified T : Enum<T>> enumSafe(raw: String, fallback: T): T =
    runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)

@Entity(tableName = "habit_notes")
data class HabitNoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val isHabit: Boolean,
    val completedToday: Boolean,
    val streakCount: Int,
    val lastCompletedDate: String,
    val updatedAt: Long
) {
    fun toDomain(): HabitNoteItem = HabitNoteItem(
        id = id,
        title = title,
        isHabit = isHabit,
        completedToday = completedToday,
        streakCount = streakCount,
        lastCompletedDate = lastCompletedDate,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(item: HabitNoteItem): HabitNoteEntity = HabitNoteEntity(
            id = item.id,
            title = item.title,
            isHabit = item.isHabit,
            completedToday = item.completedToday,
            streakCount = item.streakCount,
            lastCompletedDate = item.lastCompletedDate,
            updatedAt = item.updatedAt
        )
    }
}

@Entity(tableName = "todo_lists")
data class TodoListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long
) {
    fun toDomain(): TodoList = TodoList(id = id, name = name, createdAt = createdAt)
    companion object {
        fun fromDomain(l: TodoList): TodoListEntity = TodoListEntity(l.id, l.name, l.createdAt)
    }
}

@Entity(tableName = "todo_tasks")
data class TodoTaskEntity(
    @PrimaryKey val id: String,
    val listId: String,
    val title: String,
    val isCompleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): TodoTask = TodoTask(id, listId, title, isCompleted, createdAt, updatedAt)
    companion object {
        fun fromDomain(t: TodoTask): TodoTaskEntity = TodoTaskEntity(t.id, t.listId, t.title, t.isCompleted, t.createdAt, t.updatedAt)
    }
}

@Entity(tableName = "water_intake")
data class WaterIntakeEntity(
    @PrimaryKey val dateKey: String,
    val totalMl: Int,
    val goalMl: Int,
    val unit: String,
    val updatedAt: Long
) {
    fun toDomain(): WaterIntakeEntry = WaterIntakeEntry(dateKey, totalMl, goalMl, unit, updatedAt)
    companion object {
        fun fromDomain(e: WaterIntakeEntry): WaterIntakeEntity = WaterIntakeEntity(e.dateKey, e.totalMl, e.goalMl, e.unit, e.updatedAt)
    }
}

@Entity(tableName = "countdowns")
data class CountdownEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetMillis: Long,
    val accentHex: String,
    val createdAt: Long
) {
    fun toDomain(): CountdownItem = CountdownItem(id, title, targetMillis, accentHex, createdAt)
    companion object {
        fun fromDomain(c: CountdownItem): CountdownEntity = CountdownEntity(c.id, c.title, c.targetMillis, c.accentHex, c.createdAt)
    }
}

@Entity(tableName = "custom_templates")
data class CustomTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val templateCategoryName: String,
    val configJson: String,
    val isFavorite: Boolean,
    val isBuiltIn: Boolean,
    val updatedAt: Long
) {
    fun toDomain(decodeConfig: (String) -> WidgetConfig?): CustomTemplateItem? {
        val cfg = decodeConfig(configJson) ?: return null
        return CustomTemplateItem(
            id = id,
            name = name,
            description = description,
            templateCategory = enumSafe(templateCategoryName, TemplateCategory.MINIMAL),
            config = cfg,
            isFavorite = isFavorite,
            isBuiltIn = isBuiltIn,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromDomain(item: CustomTemplateItem, encodeConfig: (WidgetConfig) -> String): CustomTemplateEntity = CustomTemplateEntity(
            id = item.id,
            name = item.name,
            description = item.description,
            templateCategoryName = item.templateCategory.name,
            configJson = encodeConfig(item.config),
            isFavorite = item.isFavorite,
            isBuiltIn = item.isBuiltIn,
            updatedAt = item.updatedAt
        )
    }
}

@Entity(tableName = "custom_color_themes")
data class ColorThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val backgroundColorHex: String,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val accentColorHex: String,
    val textColorHex: String,
    val iconColorHex: String,
    val borderColorHex: String,
    val gradientStartHex: String,
    val gradientMidHex: String,
    val gradientEndHex: String,
    val glowColorHex: String,
    val opacity: Float,
    val shadowIntensity: Float,
    val createdAt: Long
) {
    fun toDomain(): CustomColorTheme = CustomColorTheme(
        id = id,
        name = name,
        backgroundColorHex = backgroundColorHex,
        primaryColorHex = primaryColorHex,
        secondaryColorHex = secondaryColorHex,
        accentColorHex = accentColorHex,
        textColorHex = textColorHex,
        iconColorHex = iconColorHex,
        borderColorHex = borderColorHex,
        gradientStartHex = gradientStartHex,
        gradientMidHex = gradientMidHex,
        gradientEndHex = gradientEndHex,
        glowColorHex = glowColorHex,
        opacity = opacity,
        shadowIntensity = shadowIntensity,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(t: CustomColorTheme): ColorThemeEntity = ColorThemeEntity(
            id = t.id,
            name = t.name,
            backgroundColorHex = t.backgroundColorHex,
            primaryColorHex = t.primaryColorHex,
            secondaryColorHex = t.secondaryColorHex,
            accentColorHex = t.accentColorHex,
            textColorHex = t.textColorHex,
            iconColorHex = t.iconColorHex,
            borderColorHex = t.borderColorHex,
            gradientStartHex = t.gradientStartHex,
            gradientMidHex = t.gradientMidHex,
            gradientEndHex = t.gradientEndHex,
            glowColorHex = t.glowColorHex,
            opacity = t.opacity,
            shadowIntensity = t.shadowIntensity,
            createdAt = t.createdAt
        )
    }
}
