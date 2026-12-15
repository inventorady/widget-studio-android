package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetAnimationDirection
import com.m3widgetstudio.app.domain.model.WidgetAnimationStyle
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WorldClockCatalog
import com.m3widgetstudio.app.domain.model.customizationSpec
import com.m3widgetstudio.app.domain.model.defaultAnimationStyle
import com.m3widgetstudio.app.domain.model.defaultShapeStyle
import com.m3widgetstudio.app.ui.components.M3AnimationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class M3Phase9DRotationAndExpansionTest {

    private val newCategories = listOf(
        WidgetCategory.ANALOG_3D,
        WidgetCategory.DIGITAL_FLIP,
        WidgetCategory.WORLD_CLOCK,
        WidgetCategory.WEATHER_DIAL,
        WidgetCategory.COMPASS_MINIMAL,
        WidgetCategory.COMPASS_DIGITAL,
        WidgetCategory.BATTERY_ROTATING_DIAL,
        WidgetCategory.CUSTOM_TEXT,
        WidgetCategory.APP_SHORTCUTS
    )

    @Test
    fun allNinePhase9DCategoriesHaveConsistentSpecsShapesSizesAndDefaultAnimations() {
        assertEquals(9, newCategories.size)
        newCategories.forEach { cat ->
            val spec = cat.customizationSpec()
            assertTrue("${cat.name} must have allowed shapes", spec.allowedShapes.isNotEmpty())
            assertTrue(
                "${cat.name} default shape must be allowed",
                cat.defaultShapeStyle() in spec.allowedShapes
            )
            assertTrue(
                "${cat.name} default grid size must be supported",
                (cat.defaultWidthCells to cat.defaultHeightCells) in spec.supportedSizes
            )
            assertTrue(WidgetAnimationStyle.entries.contains(cat.defaultAnimationStyle()))
        }
    }

    @Test
    fun animationEngineRespectsSpeedDirectionAndBatteryReducedMotionGating() {
        assertEquals(9000, M3AnimationEngine.resolveCycleDurationMs(9000, 1.0f, batteryFriendly = false))
        assertEquals(11_250, M3AnimationEngine.resolveCycleDurationMs(9000, 1.0f, batteryFriendly = true))
        assertEquals(4500, M3AnimationEngine.resolveCycleDurationMs(9000, 2.0f, batteryFriendly = false))
        assertEquals(16_000, M3AnimationEngine.resolveCycleDurationMs(9000, 0.5f, batteryFriendly = false))
        assertEquals(1f, M3AnimationEngine.directionSign(WidgetAnimationDirection.CLOCKWISE), 0.01f)
        assertEquals(-1f, M3AnimationEngine.directionSign(WidgetAnimationDirection.COUNTER_CLOCKWISE), 0.01f)

        val rotating = WidgetConfig(
            category = WidgetCategory.WEATHER_DIAL,
            animationsEnabled = true,
            animationStyle = WidgetAnimationStyle.ROTATE_360
        )
        assertTrue(M3AnimationEngine.shouldRunContinuousLoop(rotating, reducedMotion = false, isBatteryCharging = false))
        assertFalse(M3AnimationEngine.shouldRunContinuousLoop(rotating, reducedMotion = true, isBatteryCharging = false))
        assertFalse(M3AnimationEngine.shouldRunContinuousLoop(rotating.copy(animationsEnabled = false), reducedMotion = false, isBatteryCharging = false))

        val flip = WidgetConfig(category = WidgetCategory.CUSTOM_TEXT, animationsEnabled = true, animationStyle = WidgetAnimationStyle.CARD_FLIP_3D)
        assertFalse(M3AnimationEngine.shouldRunContinuousLoop(flip, reducedMotion = false, isBatteryCharging = false))

        val ringCharging = WidgetConfig(category = WidgetCategory.BATTERY_RING, animationsEnabled = true, animationStyle = WidgetAnimationStyle.CIRCULAR_PROGRESS)
        assertFalse(M3AnimationEngine.shouldRunContinuousLoop(ringCharging, reducedMotion = false, isBatteryCharging = false))
        assertTrue(M3AnimationEngine.shouldRunContinuousLoop(ringCharging, reducedMotion = false, isBatteryCharging = true))
    }

    @Test
    fun worldClockAndWeatherSunriseSunsetBehaveDeterministically() {
        val zones = WorldClockCatalog.parseZones("America/New_York, Europe/London, Asia/Tokyo, Asia/Kolkata, UTC")
        assertEquals(4, zones.size)
        val entries24 = WorldClockCatalog.evaluateZones("America/New_York,Europe/London,Asia/Tokyo", use24Hour = true, nowMillis = 1_765_400_000_000L)
        assertEquals(3, entries24.size)
        assertEquals("New York", entries24[0].cityLabel)
        assertEquals(5, entries24[0].formattedTime.length) // HH:mm

        val weather = WeatherSnapshot.Ready(
            locationName = "Bengaluru",
            tempCelsius = 26.0,
            feelsLikeCelsius = 27.0,
            conditionLabel = "Clear Sky",
            weatherCode = 0,
            humidityPercent = 52,
            windKmh = 9.0,
            sunriseLabel = "06:28",
            sunsetLabel = "17:58"
        )
        assertEquals("06:28", weather.sunriseLabel)
        assertEquals("17:58", weather.sunsetLabel)
    }

    @Test
    fun roomV5AndBackupCodecPreserveAndSanitizeAllAnimationAndExpansionFields() {
        val src = WidgetConfig(
            id = "p9d-config",
            name = "3D Horizon Clock",
            category = WidgetCategory.ANALOG_3D,
            animationsEnabled = true,
            animationStyle = WidgetAnimationStyle.CARD_FLIP_3D,
            animationSpeed = 1.5f,
            animationIntensity = 0.85f,
            animationDirection = WidgetAnimationDirection.COUNTER_CLOCKWISE,
            worldClockZonesCsv = "Asia/Tokyo,Europe/London",
            customTextHeadline = "Build Great Apps",
            customTextBackNote = "Flipped back side details",
            shortcutPackagesCsv = "com.android.settings,com.android.chrome"
        )
        assertEquals(src, SavedWidgetEntity.fromDomain(src).toDomain())

        val json = M3BackupCodec.exportBackup(listOf(src), StudioSettings())
        val restored = (M3BackupCodec.importAny(json) as M3ImportResult.Success).value.widgets.single()
        assertEquals(WidgetAnimationStyle.CARD_FLIP_3D, restored.animationStyle)
        assertEquals(1.5f, restored.animationSpeed, 0.001f)
        assertEquals(0.85f, restored.animationIntensity, 0.001f)
        assertEquals(WidgetAnimationDirection.COUNTER_CLOCKWISE, restored.animationDirection)
        assertEquals("Asia/Tokyo,Europe/London", restored.worldClockZonesCsv)
        assertEquals("Build Great Apps", restored.customTextHeadline)
        assertEquals("Flipped back side details", restored.customTextBackNote)
        assertEquals("com.android.settings,com.android.chrome", restored.shortcutPackagesCsv)

        // Check clamping on out-of-range JSON values
        val clampedJson = json
            .replace("1.5", "9.9")
            .replace("0.85", "-1.2")
        val clamped = (M3BackupCodec.importAny(clampedJson) as M3ImportResult.Success).value.widgets.single()
        assertEquals(2.0f, clamped.animationSpeed, 0.001f)
        assertEquals(0.1f, clamped.animationIntensity, 0.001f)
    }
}
