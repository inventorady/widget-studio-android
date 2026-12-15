package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetLayoutMode
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.widget.BaseM3GlanceWidget
import com.m3widgetstudio.app.widget.M3CompactWidget
import com.m3widgetstudio.app.widget.M3LargeWidget
import com.m3widgetstudio.app.widget.M3UniversalWidget
import com.m3widgetstudio.app.widget.M3WideWidget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class M3WidgetEngineAndPersistenceTest {

    @Test
    fun allFourGlanceWidgetProvidersInitializeWithResponsiveSizeModes() {
        assertNotNull(M3CompactWidget.sizeMode)
        assertNotNull(M3WideWidget.sizeMode)
        assertNotNull(M3LargeWidget.sizeMode)
        assertNotNull(M3UniversalWidget.sizeMode)
        val base = BaseM3GlanceWidget(WidgetCategory.DIGITAL_MINIMAL)
        assertNotNull(base.sizeMode)
    }

    @Test
    fun multipleWidgetInstancesMaintainIndependentConfigurationsAndWeatherCities() {
        val weatherLondon = WidgetConfig(
            id = "inst-weather-london",
            name = "London Weather",
            category = WidgetCategory.WEATHER_FORECAST,
            weatherCity = "London",
            weatherUseGps = false,
            weatherUseCelsius = true,
            layoutMode = WidgetLayoutMode.EXPRESSIVE
        )
        val weatherNewYork = WidgetConfig(
            id = "inst-weather-ny",
            name = "NY Weather",
            category = WidgetCategory.WEATHER_COMPACT,
            weatherCity = "New York",
            weatherUseGps = false,
            weatherUseCelsius = false,
            layoutMode = WidgetLayoutMode.COMPACT
        )
        val petalClock = WidgetConfig(
            id = "inst-clock-petal",
            name = "Petal Dial",
            category = WidgetCategory.ANALOG_PETAL,
            shapeStyle = WidgetShapeStyle.PETAL,
            showSeconds = true
        )

        val b1 = WidgetBindingEntity(appWidgetId = 101, savedWidgetId = weatherLondon.id, providerKey = "M3WideWidgetReceiver", configSnapshotJson = M3BackupCodec.encodeSnapshot(weatherLondon))
        val b2 = WidgetBindingEntity(appWidgetId = 102, savedWidgetId = weatherNewYork.id, providerKey = "M3CompactWidgetReceiver", configSnapshotJson = M3BackupCodec.encodeSnapshot(weatherNewYork))
        val b3 = WidgetBindingEntity(appWidgetId = 103, savedWidgetId = petalClock.id, providerKey = "M3CompactWidgetReceiver", configSnapshotJson = M3BackupCodec.encodeSnapshot(petalClock))

        assertNotEquals(b1.appWidgetId, b2.appWidgetId)
        val r1 = M3BackupCodec.decodeSnapshot(b1.configSnapshotJson)!!
        val r2 = M3BackupCodec.decodeSnapshot(b2.configSnapshotJson)!!
        val r3 = M3BackupCodec.decodeSnapshot(b3.configSnapshotJson)!!

        assertEquals("London", r1.weatherCity)
        assertEquals(true, r1.weatherUseCelsius)
        assertEquals("New York", r2.weatherCity)
        assertEquals(false, r2.weatherUseCelsius)
        assertEquals(WidgetShapeStyle.PETAL, r3.shapeStyle)
        assertEquals(true, r3.showSeconds)
    }
}
