package com.m3widgetstudio.app.data.backup

import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.domain.model.AppThemeMode
import com.m3widgetstudio.app.domain.model.BackgroundStyle
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.FolderLayoutStyle
import com.m3widgetstudio.app.domain.model.FolderRotationStyle
import com.m3widgetstudio.app.domain.model.FolderShapeStyle
import com.m3widgetstudio.app.domain.model.SearchConfigCodec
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
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class M3BackupPayload(
    val version: Int,
    val exportedAt: Long,
    val widgets: List<WidgetConfig>,
    val settings: StudioSettings?,
    val folders: List<FolderConfig> = emptyList()
)

sealed interface M3ImportResult<out T> {
    data class Success<T>(val value: T) : M3ImportResult<T>
    data class Error(val message: String) : M3ImportResult<Nothing>
}

object M3BackupCodec {
    const val SCHEMA_BACKUP = "m3widgetstudio.backup.v1"
    const val SCHEMA_SINGLE = "m3widgetstudio.widget.v1"
    const val CURRENT_VERSION = 1
    const val MAX_CHARS = 1_000_000
    const val MAX_WIDGETS = 200

    private val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")
    private val ctrlRegex = Regex("[\\u0000-\\u001F\\u007F]")

    fun encodeSnapshot(config: WidgetConfig): String = widgetToJson(config).toString()

    fun decodeSnapshot(raw: String): WidgetConfig? {
        if (raw.isBlank() || raw.length > MAX_CHARS) return null
        return runCatching { jsonToWidget(JSONObject(raw), preserveId = true) }.getOrNull()
    }

    fun encodeFolderSnapshot(config: FolderConfig): String = folderToJson(config).toString()

    fun decodeFolderSnapshot(raw: String): FolderConfig? {
        if (raw.isBlank() || raw.length > MAX_CHARS) return null
        return runCatching { jsonToFolder(JSONObject(raw), preserveId = true) }.getOrNull()
    }

    fun encodePackageList(packages: List<String>): String =
        JSONArray().apply { packages.take(64).forEach { p -> val s = sanitize(p, 128); if (s.isNotEmpty()) put(s) } }.toString()

    fun decodePackageList(raw: String): List<String> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until minOf(arr.length(), 64)) {
                val p = sanitize(arr.optString(i, ""), 128)
                if (p.isNotEmpty()) add(p)
            }
        }
    }.getOrDefault(emptyList())

    fun exportWidget(config: WidgetConfig): String = JSONObject().apply {
        put("schema", SCHEMA_SINGLE)
        put("version", CURRENT_VERSION)
        put("exportedAt", System.currentTimeMillis())
        put("widget", widgetToJson(config))
    }.toString(2)

    fun exportBackup(widgets: List<WidgetConfig>, settings: StudioSettings, folders: List<FolderConfig> = emptyList()): String {
        val arr = JSONArray()
        widgets.forEach { arr.put(widgetToJson(it)) }
        val folderArr = JSONArray()
        folders.forEach { folderArr.put(folderToJson(it)) }
        val settingsObj = JSONObject().apply {
            put("themeMode", settings.themeMode.name)
            put("dynamicColorEnabled", settings.dynamicColorEnabled)
            put("defaultUse24Hour", settings.defaultUse24Hour)
            put("defaultUseCelsius", settings.defaultUseCelsius)
            put("selectedWallpaperPaletteId", settings.selectedWallpaperPaletteId)
            put("weatherCity", settings.weatherCity)
            put("weatherUseGps", settings.weatherUseGps)
            put("reducedMotion", settings.reducedMotion)
        }
        return JSONObject().apply {
            put("schema", SCHEMA_BACKUP)
            put("version", CURRENT_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("widgets", arr)
            put("folders", folderArr)
            put("settings", settingsObj)
        }.toString(2)
    }

    fun importAny(rawJson: String): M3ImportResult<M3BackupPayload> {
        if (rawJson.length > MAX_CHARS) {
            return M3ImportResult.Error("Backup exceeds maximum allowed size (1 MB).")
        }
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return M3ImportResult.Error("Backup JSON is empty.")

        return try {
            val root = JSONObject(trimmed)
            val schema = root.optString("schema", "")
            val version = root.optInt("version", 0)
            if (version < 1 || version > CURRENT_VERSION) {
                return M3ImportResult.Error("Unsupported backup version: $version")
            }

            when (schema) {
                SCHEMA_BACKUP -> {
                    val arr = root.optJSONArray("widgets")
                        ?: return M3ImportResult.Error("Backup missing 'widgets' list.")
                    if (arr.length() > MAX_WIDGETS) {
                        return M3ImportResult.Error("Too many widgets in backup (max $MAX_WIDGETS).")
                    }
                    val widgets = buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            add(jsonToWidget(obj, preserveId = false))
                        }
                    }
                    val settingsObj = root.optJSONObject("settings")
                    val restoredSettings = settingsObj?.let { s ->
                        StudioSettings(
                            themeMode = enumOrDefault(s.optString("themeMode", ""), AppThemeMode.SYSTEM),
                            dynamicColorEnabled = s.optBoolean("dynamicColorEnabled", true),
                            defaultUse24Hour = s.optBoolean("defaultUse24Hour", false),
                            defaultUseCelsius = s.optBoolean("defaultUseCelsius", true),
                            selectedWallpaperPaletteId = sanitize(s.optString("selectedWallpaperPaletteId", "m3_lavender"), 40)
                                .ifBlank { "m3_lavender" },
                            weatherCity = sanitize(s.optString("weatherCity", ""), 80),
                            weatherUseGps = s.optBoolean("weatherUseGps", true),
                            reducedMotion = s.optBoolean("reducedMotion", false)
                        )
                    }
                    val foldersArr = root.optJSONArray("folders")
                    val folders = if (foldersArr != null) {
                        buildList {
                            for (i in 0 until minOf(foldersArr.length(), MAX_WIDGETS)) {
                                val fObj = foldersArr.optJSONObject(i) ?: continue
                                add(jsonToFolder(fObj, preserveId = false))
                            }
                        }
                    } else emptyList()
                    M3ImportResult.Success(
                        M3BackupPayload(version, root.optLong("exportedAt", System.currentTimeMillis()), widgets, restoredSettings, folders)
                    )
                }

                SCHEMA_SINGLE -> {
                    val obj = root.optJSONObject("widget")
                        ?: return M3ImportResult.Error("Shared file missing 'widget' payload.")
                    M3ImportResult.Success(
                        M3BackupPayload(version, root.optLong("exportedAt", System.currentTimeMillis()), listOf(jsonToWidget(obj, false)), null)
                    )
                }

                else -> M3ImportResult.Error("Unrecognized M3 Widget Studio file format.")
            }
        } catch (_: Exception) {
            M3ImportResult.Error("Invalid or corrupted JSON backup file.")
        }
    }

    private fun widgetToJson(c: WidgetConfig): JSONObject = JSONObject().apply {
        put("id", c.id)
        put("name", c.name)
        put("category", c.category.name)
        put("backgroundColorHex", c.backgroundColorHex)
        put("textColorHex", c.textColorHex)
        put("accentColorHex", c.accentColorHex)
        put("useMaterialYouDynamic", c.useMaterialYouDynamic)
        put("wallpaperPaletteId", c.wallpaperPaletteId)
        put("themeOverride", c.themeOverride.name)
        put("fontFamily", c.fontFamily.name)
        put("fontSizeScale", c.fontSizeScale.toDouble())
        put("fontWeight", c.fontWeight.name)
        put("shapeStyle", c.shapeStyle.name)
        put("cornerRadiusDp", c.cornerRadiusDp.toDouble())
        put("internalPaddingDp", c.internalPaddingDp.toDouble())
        put("opacity", c.opacity.toDouble())
        put("layoutMode", c.layoutMode.name)
        put("alignment", c.alignment.name)
        put("iconStyle", c.iconStyle.name)
        put("dateFormat", c.dateFormat.name)
        put("use24Hour", c.use24Hour)
        put("showSeconds", c.showSeconds)
        put("widthCells", c.widthCells)
        put("heightCells", c.heightCells)
        put("weatherCity", c.weatherCity)
        put("weatherUseGps", c.weatherUseGps)
        put("weatherUseCelsius", c.weatherUseCelsius)
        put("photoUri", c.photoUri)
        put("contactUri", c.contactUri)
        put("contactName", c.contactName)
        put("contactPhone", c.contactPhone)
        put("useTonalGradient", c.useTonalGradient)
        put("stackCategoriesCsv", c.stackCategoriesCsv)
        put("adaptiveLowBatteryThreshold", c.adaptiveLowBatteryThreshold)
        put("adaptiveShowCalendarEvent", c.adaptiveShowCalendarEvent)
        put("adaptiveShowWeatherAlert", c.adaptiveShowWeatherAlert)
        put("noteBody", c.noteBody)
        put("borderWidthDp", c.borderWidthDp.toDouble())
        put("borderColorHex", c.borderColorHex)
        put("backgroundStyle", c.backgroundStyle.name)
        put("designStyle", c.designStyle.name)
        put("primaryColorHex", c.primaryColorHex)
        put("secondaryColorHex", c.secondaryColorHex)
        put("iconColorHex", c.iconColorHex)
        put("glowColorHex", c.glowColorHex)
        put("gradientStartHex", c.gradientStartHex)
        put("gradientMidHex", c.gradientMidHex)
        put("gradientEndHex", c.gradientEndHex)
        put("shadowIntensity", c.shadowIntensity.toDouble())
        put("activeTodoListId", c.activeTodoListId)
        put("animationsEnabled", c.animationsEnabled)
        put("animationStyle", c.animationStyle.name)
        put("animationSpeed", c.animationSpeed.toDouble())
        put("animationIntensity", c.animationIntensity.toDouble())
        put("animationDirection", c.animationDirection.name)
        put("animationRotationAngleDeg", c.animationRotationAngleDeg.toDouble())
        put("animationDurationMs", c.animationDurationMs)
        put("animationDelayMs", c.animationDelayMs)
        put("batteryFriendlyAnimation", c.batteryFriendlyAnimation)
        put("animationTriggerMode", c.animationTriggerMode.name)
        put("worldClockZonesCsv", c.worldClockZonesCsv)
        put("customTextHeadline", c.customTextHeadline)
        put("customTextBackNote", c.customTextBackNote)
        put("shortcutPackagesCsv", c.shortcutPackagesCsv)
        put("searchConfigJson", c.searchConfigJson)
        put("isFavorite", c.isFavorite)
        put("isPreset", c.isPreset)
    }

    private fun jsonToWidget(obj: JSONObject, preserveId: Boolean): WidgetConfig {
        val cat = WidgetCategory.fromName(obj.optString("category", WidgetCategory.DIGITAL_EXPRESSIVE.name))
        val now = System.currentTimeMillis()
        val id = if (preserveId) obj.optString("id", "").ifBlank { UUID.randomUUID().toString() } else UUID.randomUUID().toString()
        return WidgetConfig(
            id = id,
            name = sanitize(obj.optString("name", cat.displayName), 60).ifBlank { cat.displayName },
            category = cat,
            backgroundColorHex = sanitizeHex(obj.optString("backgroundColorHex", "#2B2440"), "#2B2440"),
            textColorHex = sanitizeHex(obj.optString("textColorHex", "#F3EDFF"), "#F3EDFF"),
            accentColorHex = sanitizeHex(obj.optString("accentColorHex", "#D0BCFF"), "#D0BCFF"),
            useMaterialYouDynamic = obj.optBoolean("useMaterialYouDynamic", true),
            wallpaperPaletteId = sanitize(obj.optString("wallpaperPaletteId", "m3_lavender"), 40).ifBlank { "m3_lavender" },
            themeOverride = enumOrDefault(obj.optString("themeOverride", ""), WidgetThemeOverride.AUTO),
            fontFamily = enumOrDefault(obj.optString("fontFamily", ""), WidgetFontFamilyOption.ROUNDED_DISPLAY),
            fontSizeScale = obj.optDouble("fontSizeScale", 1.0).toFloat().coerceIn(0.75f, 1.45f),
            fontWeight = enumOrDefault(obj.optString("fontWeight", ""), WidgetFontWeightOption.BOLD),
            shapeStyle = enumOrDefault(obj.optString("shapeStyle", ""), WidgetShapeStyle.ROUNDED),
            cornerRadiusDp = obj.optDouble("cornerRadiusDp", 26.0).toFloat().coerceIn(0f, 36f),
            internalPaddingDp = obj.optDouble("internalPaddingDp", 16.0).toFloat().coerceIn(8f, 28f),
            opacity = obj.optDouble("opacity", 0.94).toFloat().coerceIn(0.15f, 1.0f),
            layoutMode = enumOrDefault(obj.optString("layoutMode", ""), WidgetLayoutMode.EXPRESSIVE),
            alignment = enumOrDefault(obj.optString("alignment", ""), WidgetAlignment.START),
            iconStyle = enumOrDefault(obj.optString("iconStyle", ""), WidgetIconStyle.TONAL_BADGE),
            dateFormat = enumOrDefault(obj.optString("dateFormat", ""), WidgetDateFormat.EEE_MMM_D),
            use24Hour = obj.optBoolean("use24Hour", false),
            showSeconds = obj.optBoolean("showSeconds", false),
            widthCells = obj.optInt("widthCells", cat.defaultWidthCells).coerceIn(1, 5),
            heightCells = obj.optInt("heightCells", cat.defaultHeightCells).coerceIn(1, 5),
            weatherCity = sanitize(obj.optString("weatherCity", ""), 80),
            weatherUseGps = obj.optBoolean("weatherUseGps", true),
            weatherUseCelsius = obj.optBoolean("weatherUseCelsius", true),
            photoUri = sanitizeUri(obj.optString("photoUri", "")),
            contactUri = sanitizeUri(obj.optString("contactUri", "")),
            contactName = sanitize(obj.optString("contactName", ""), 80),
            contactPhone = sanitize(obj.optString("contactPhone", ""), 32),
            useTonalGradient = obj.optBoolean("useTonalGradient", false),
            stackCategoriesCsv = sanitize(
                obj.optString("stackCategoriesCsv", "DIGITAL_MINIMAL,WEATHER_COMPACT,BATTERY_PILL,CALENDAR_AGENDA,QUOTES_FACTS"),
                240
            ).ifBlank { "DIGITAL_MINIMAL,WEATHER_COMPACT,BATTERY_PILL,CALENDAR_AGENDA,QUOTES_FACTS" },
            adaptiveLowBatteryThreshold = obj.optInt("adaptiveLowBatteryThreshold", 20).coerceIn(5, 50),
            adaptiveShowCalendarEvent = obj.optBoolean("adaptiveShowCalendarEvent", true),
            adaptiveShowWeatherAlert = obj.optBoolean("adaptiveShowWeatherAlert", true),
            noteBody = sanitize(obj.optString("noteBody", "Stay focused today."), 180),
            borderWidthDp = obj.optDouble("borderWidthDp", 1.0).toFloat().coerceIn(0f, 6f),
            borderColorHex = obj.optString("borderColorHex", "").let { if (it.isBlank()) "" else sanitizeHex(it, "") },
            backgroundStyle = enumOrDefault(obj.optString("backgroundStyle", ""), BackgroundStyle.SOLID),
            designStyle = enumOrDefault(obj.optString("designStyle", ""), WidgetDesignStyle.MATERIAL_YOU),
            primaryColorHex = obj.optString("primaryColorHex", "").let { if (it.isBlank()) "" else sanitizeHex(it, "") },
            secondaryColorHex = obj.optString("secondaryColorHex", "").let { if (it.isBlank()) "" else sanitizeHex(it, "") },
            iconColorHex = obj.optString("iconColorHex", "").let { if (it.isBlank()) "" else sanitizeHex(it, "") },
            glowColorHex = obj.optString("glowColorHex", "").let { if (it.isBlank()) "" else sanitizeHex(it, "") },
            gradientStartHex = obj.optString("gradientStartHex", "").let { if (it.isBlank()) "" else sanitizeHex(it, "") },
            gradientMidHex = obj.optString("gradientMidHex", "").let { if (it.isBlank()) "" else sanitizeHex(it, "") },
            gradientEndHex = obj.optString("gradientEndHex", "").let { if (it.isBlank()) "" else sanitizeHex(it, "") },
            shadowIntensity = obj.optDouble("shadowIntensity", 0.35).toFloat().coerceIn(0f, 1f),
            activeTodoListId = sanitize(obj.optString("activeTodoListId", "list-default"), 64).ifBlank { "list-default" },
            animationsEnabled = obj.optBoolean("animationsEnabled", true),
            animationStyle = enumOrDefault(obj.optString("animationStyle", ""), WidgetAnimationStyle.NONE),
            animationSpeed = obj.optDouble("animationSpeed", 1.0).toFloat().coerceIn(0.5f, 2.0f),
            animationIntensity = obj.optDouble("animationIntensity", 0.6).toFloat().coerceIn(0.1f, 1.0f),
            animationDirection = enumOrDefault(obj.optString("animationDirection", ""), WidgetAnimationDirection.CLOCKWISE),
            animationRotationAngleDeg = obj.optDouble("animationRotationAngleDeg", 0.0).toFloat().coerceIn(-180f, 180f),
            animationDurationMs = obj.optInt("animationDurationMs", 2400).coerceIn(400, 8000),
            animationDelayMs = obj.optInt("animationDelayMs", 0).coerceIn(0, 2000),
            batteryFriendlyAnimation = obj.optBoolean("batteryFriendlyAnimation", true),
            animationTriggerMode = enumOrDefault(obj.optString("animationTriggerMode", ""), WidgetAnimationTrigger.AUTOMATIC),
            worldClockZonesCsv = sanitize(obj.optString("worldClockZonesCsv", "America/New_York,Europe/London,Asia/Tokyo"), 200)
                .ifBlank { "America/New_York,Europe/London,Asia/Tokyo" },
            customTextHeadline = sanitize(obj.optString("customTextHeadline", "Stay Creative"), 60)
                .ifBlank { "Stay Creative" },
            customTextBackNote = sanitize(obj.optString("customTextBackNote", "Tap card to flip for quick notes"), 160),
            shortcutPackagesCsv = sanitize(obj.optString("shortcutPackagesCsv", ""), 400),
            searchConfigJson = obj.optString("searchConfigJson", "").let { rawSearch ->
                if (rawSearch.isBlank()) "" else SearchConfigCodec.encode(SearchConfigCodec.decode(rawSearch))
            },
            isFavorite = obj.optBoolean("isFavorite", false),
            isPreset = obj.optBoolean("isPreset", false),
            lastUsedAt = now,
            updatedAt = now
        )
    }

    private fun sanitize(raw: String, maxLen: Int): String =
        raw.replace(ctrlRegex, "").trim().take(maxLen)

    private fun sanitizeUri(raw: String): String {
        val cleaned = raw.replace(ctrlRegex, "").trim().take(512)
        if (cleaned.isEmpty()) return ""
        val scheme = cleaned.substringBefore(':', "").lowercase()
        return if (scheme == "content" || scheme == "android.resource") cleaned else ""
    }

    private fun sanitizeHex(raw: String, fallback: String): String {
        val candidate = if (raw.startsWith("#")) raw else "#$raw"
        return if (hexRegex.matches(candidate)) candidate.uppercase() else fallback
    }

    private fun folderToJson(f: FolderConfig): JSONObject = JSONObject().apply {
        put("id", f.id)
        put("name", f.name)
        put("packages", JSONArray().apply { f.packageNames.forEach { put(it) } })
        put("closedShape", f.closedShape.name)
        put("openedShape", f.openedShape.name)
        put("backgroundColorHex", f.backgroundColorHex)
        put("textColorHex", f.textColorHex)
        put("accentColorHex", f.accentColorHex)
        put("useMaterialYouDynamic", f.useMaterialYouDynamic)
        put("wallpaperPaletteId", f.wallpaperPaletteId)
        put("transparency", f.transparency.toDouble())
        put("iconSizeDp", f.iconSizeDp)
        put("iconSpacingDp", f.iconSpacingDp)
        put("folderPaddingDp", f.folderPaddingDp)
        put("cornerRadiusDp", f.cornerRadiusDp.toDouble())
        put("animationStyle", f.animationStyle.name)
        put("rotationIntensity", f.rotationIntensity.toDouble())
        put("animationSpeed", f.animationSpeed.toDouble())
        put("showTitleClosed", f.showTitleClosed)
        put("showTitleOpened", f.showTitleOpened)
        put("layoutStyle", f.layoutStyle.name)
        put("columns", f.columns)
    }

    private fun jsonToFolder(obj: JSONObject, preserveId: Boolean): FolderConfig {
        val pkgs = obj.optJSONArray("packages")?.let { arr ->
            buildList {
                for (i in 0 until minOf(arr.length(), 64)) {
                    val p = sanitize(arr.optString(i, ""), 128)
                    if (p.isNotEmpty()) add(p)
                }
            }
        } ?: emptyList()
        val id = if (preserveId) obj.optString("id", "").ifBlank { UUID.randomUUID().toString() } else UUID.randomUUID().toString()
        return FolderConfig(
            id = id,
            name = sanitize(obj.optString("name", "Quick Folder"), 40).ifBlank { "Quick Folder" },
            packageNames = pkgs,
            closedShape = enumOrDefault(obj.optString("closedShape", ""), FolderShapeStyle.ROUNDED_SQUARE),
            openedShape = enumOrDefault(obj.optString("openedShape", ""), FolderShapeStyle.DYNAMIC_ROUNDED),
            backgroundColorHex = sanitizeHex(obj.optString("backgroundColorHex", "#252136"), "#252136"),
            textColorHex = sanitizeHex(obj.optString("textColorHex", "#F3EDFF"), "#F3EDFF"),
            accentColorHex = sanitizeHex(obj.optString("accentColorHex", "#D0BCFF"), "#D0BCFF"),
            useMaterialYouDynamic = obj.optBoolean("useMaterialYouDynamic", true),
            wallpaperPaletteId = sanitize(obj.optString("wallpaperPaletteId", "m3_lavender"), 40).ifBlank { "m3_lavender" },
            transparency = obj.optDouble("transparency", 0.94).toFloat().coerceIn(0.15f, 1.0f),
            iconSizeDp = obj.optInt("iconSizeDp", 54).coerceIn(38, 72),
            iconSpacingDp = obj.optInt("iconSpacingDp", 12).coerceIn(6, 24),
            folderPaddingDp = obj.optInt("folderPaddingDp", 16).coerceIn(8, 28),
            cornerRadiusDp = obj.optDouble("cornerRadiusDp", 28.0).toFloat().coerceIn(0f, 40f),
            animationStyle = enumOrDefault(obj.optString("animationStyle", ""), FolderRotationStyle.FLIP_3D),
            rotationIntensity = obj.optDouble("rotationIntensity", 1.0).toFloat().coerceIn(0f, 1.5f),
            animationSpeed = obj.optDouble("animationSpeed", 1.0).toFloat().coerceIn(0.5f, 2.0f),
            showTitleClosed = obj.optBoolean("showTitleClosed", true),
            showTitleOpened = obj.optBoolean("showTitleOpened", true),
            layoutStyle = enumOrDefault(obj.optString("layoutStyle", ""), FolderLayoutStyle.GRID_2X2),
            columns = obj.optInt("columns", 3).coerceIn(2, 5),
            updatedAt = System.currentTimeMillis()
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, default: T): T =
        runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
}
