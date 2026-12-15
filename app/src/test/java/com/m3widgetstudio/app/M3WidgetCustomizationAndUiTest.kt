package com.m3widgetstudio.app

import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.domain.model.WidgetSourceKind
import com.m3widgetstudio.app.domain.model.customizationSpec
import com.m3widgetstudio.app.domain.model.defaultShapeStyle
import com.m3widgetstudio.app.ui.navigation.M3Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class M3WidgetCustomizationAndUiTest {

    @Test
    fun everyWidgetHasValidPerWidgetCustomizationSpec() {
        WidgetCategory.entries.forEach { cat ->
            val spec = cat.customizationSpec()
            assertTrue("${cat.name} must define supportedSizes", spec.supportedSizes.isNotEmpty())
            assertTrue("${cat.name} must define allowedShapes", spec.allowedShapes.isNotEmpty())
            assertTrue(
                "${cat.name} default size ${cat.defaultWidthCells}x${cat.defaultHeightCells} must be in supportedSizes",
                (cat.defaultWidthCells to cat.defaultHeightCells) in spec.supportedSizes
            )
            assertTrue(
                "${cat.name} defaultShapeStyle must be allowed",
                cat.defaultShapeStyle() in spec.allowedShapes
            )
        }
    }

    @Test
    fun widgetSpecificCapabilitiesDifferAppropriatelyByCategory() {
        val petalSpec = WidgetCategory.ANALOG_PETAL.customizationSpec()
        assertFalse(petalSpec.supportsTypography)
        assertFalse(petalSpec.supports24Hour)
        assertFalse(petalSpec.supportsDateFormat)
        assertTrue(petalSpec.supportsShowSeconds)
        assertEquals(WidgetShapeStyle.PETAL, WidgetCategory.ANALOG_PETAL.defaultShapeStyle())

        val photoSpec = WidgetCategory.PHOTO_FRAME.customizationSpec()
        assertFalse(photoSpec.supportsTypography)
        assertFalse(photoSpec.supportsIconStyle)
        assertFalse(photoSpec.supportsDateFormat)
        assertEquals(WidgetSourceKind.PHOTO, photoSpec.sourceKind)

        val weatherSpec = WidgetCategory.WEATHER_FORECAST.customizationSpec()
        assertTrue(weatherSpec.supportsTypography)
        assertTrue(weatherSpec.supportsIconStyle)
        assertEquals(WidgetSourceKind.WEATHER, weatherSpec.sourceKind)

        val splitClockSpec = WidgetCategory.DIGITAL_EXPRESSIVE.customizationSpec()
        assertTrue(splitClockSpec.supportsTypography)
        assertTrue(splitClockSpec.supports24Hour)
        assertTrue(splitClockSpec.supportsDateFormat)
        assertTrue(splitClockSpec.supportsShowSeconds)
        assertFalse(splitClockSpec.supportsIconStyle)
    }

    @Test
    fun navigationRoutesBuildWithAndWithoutArguments() {
        assertEquals("gallery", M3Route.Gallery.build())
        assertTrue(M3Route.Gallery.build().startsWith("gallery"))
        val studioRoute = M3Route.Studio.build(category = WidgetCategory.ANALOG_PETAL, widthCells = 2, heightCells = 2)
        assertTrue(studioRoute.contains("category=ANALOG_PETAL"))
        assertTrue(studioRoute.contains("width=2"))
        assertTrue(studioRoute.contains("height=2"))
    }
}
