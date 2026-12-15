package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.system.ToggleType
import com.m3widgetstudio.app.domain.model.AppThemeMode
import com.m3widgetstudio.app.domain.model.WidgetAlignment
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDateFormat
import com.m3widgetstudio.app.domain.model.WidgetFontFamilyOption
import com.m3widgetstudio.app.domain.model.WidgetFontWeightOption
import com.m3widgetstudio.app.domain.model.WidgetIconStyle
import com.m3widgetstudio.app.domain.model.WidgetLayoutMode
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.domain.model.WidgetSourceKind
import com.m3widgetstudio.app.domain.model.WidgetThemeOverride
import com.m3widgetstudio.app.domain.model.customizationSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class M3Phase9FinalVerificationTest {

    @Test
    fun quickToggleTypesMatchAllFourExpectedSystemPanels() {
        assertEquals(listOf("Wi-Fi", "Bluetooth", "Sound", "Display"), ToggleType.entries.map { it.label })
    }

    @Test
    fun allWidgetSpecificSourceKindsAreProperlyAssignedAcross25Categories() {
        val sources = WidgetCategory.entries.associateWith { it.customizationSpec().sourceKind }
        assertEquals(WidgetSourceKind.PHOTO, sources[WidgetCategory.PHOTO_FRAME])
        assertEquals(WidgetSourceKind.CONTACT, sources[WidgetCategory.CONTACT_SHORTCUT])
        assertEquals(WidgetSourceKind.WEATHER, sources[WidgetCategory.WEATHER_COMPACT])
        assertEquals(WidgetSourceKind.WEATHER, sources[WidgetCategory.WEATHER_FORECAST])
        assertEquals(WidgetSourceKind.CALENDAR, sources[WidgetCategory.CALENDAR_AGENDA])
        assertEquals(WidgetSourceKind.CALENDAR, sources[WidgetCategory.CALENDAR_MONTH])
        assertEquals(WidgetSourceKind.USAGE_ACCESS, sources[WidgetCategory.SYSTEM_SCREEN_TIME])
        assertEquals(WidgetSourceKind.MEDIA_ACCESS, sources[WidgetCategory.MUSIC_PLAYER])
        assertEquals(WidgetSourceKind.STEP_COUNTER, sources[WidgetCategory.PEDOMETER])
        assertEquals(WidgetSourceKind.COMPASS, sources[WidgetCategory.COMPASS])
        assertEquals(WidgetSourceKind.LOCATION, sources[WidgetCategory.LOCATION_STATUS])
    }

    @Test
    fun full16SettingVariationsRoundTripCleanlyThroughBackupCodec() {
        val sample = WidgetConfig(
            id = "verify-full-settings",
            name = "Verified M3 Full Test",
            category = WidgetCategory.WEATHER_FORECAST,
            backgroundColorHex = "#192A42",
            textColorHex = "#E8F1FF",
            accentColorHex = "#7DD3FC",
            useMaterialYouDynamic = false,
            wallpaperPaletteId = "m3_ocean",
            themeOverride = WidgetThemeOverride.DARK,
            fontFamily = WidgetFontFamilyOption.SERIF,
            fontSizeScale = 1.25f,
            fontWeight = WidgetFontWeightOption.MEDIUM,
            shapeStyle = WidgetShapeStyle.SQUIRCLE,
            cornerRadiusDp = 28f,
            internalPaddingDp = 20f,
            opacity = 0.85f,
            layoutMode = WidgetLayoutMode.EXPRESSIVE,
            alignment = WidgetAlignment.END,
            iconStyle = WidgetIconStyle.OUTLINED,
            dateFormat = WidgetDateFormat.YYYY_MM_DD,
            use24Hour = true,
            showSeconds = true,
            widthCells = 4,
            heightCells = 2,
            weatherCity = "Tokyo",
            weatherUseGps = false,
            weatherUseCelsius = false,
            isFavorite = true
        )
        val settings = StudioSettings(
            themeMode = AppThemeMode.DARK,
            dynamicColorEnabled = false,
            defaultUse24Hour = true,
            defaultUseCelsius = false,
            selectedWallpaperPaletteId = "m3_ocean",
            weatherCity = "Tokyo",
            weatherUseGps = false,
            reducedMotion = true
        )

        val json = M3BackupCodec.exportBackup(listOf(sample), settings)
        val res = M3BackupCodec.importAny(json) as M3ImportResult.Success
        val out = res.value.widgets.single()

        assertEquals(sample.backgroundColorHex, out.backgroundColorHex)
        assertEquals(sample.textColorHex, out.textColorHex)
        assertEquals(sample.accentColorHex, out.accentColorHex)
        assertEquals(sample.themeOverride, out.themeOverride)
        assertEquals(sample.fontFamily, out.fontFamily)
        assertEquals(sample.fontSizeScale, out.fontSizeScale, 0.01f)
        assertEquals(sample.fontWeight, out.fontWeight)
        assertEquals(sample.shapeStyle, out.shapeStyle)
        assertEquals(sample.layoutMode, out.layoutMode)
        assertEquals(sample.alignment, out.alignment)
        assertEquals(sample.iconStyle, out.iconStyle)
        assertEquals(sample.dateFormat, out.dateFormat)
        assertEquals("Tokyo", out.weatherCity)
        assertEquals(settings.reducedMotion, res.value.settings?.reducedMotion)
        assertTrue(out.isFavorite)
    }
}
