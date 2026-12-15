package com.m3widgetstudio.app

import com.m3widgetstudio.app.utils.ResponsiveLayoutUtils
import com.m3widgetstudio.app.utils.WidgetFormattingUtils
import com.m3widgetstudio.app.utils.WindowWidthTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class M3UtilsAndArchitectureTest {

    @Test
    fun responsiveBreakpointsClassifyCorrectly() {
        assertEquals(WindowWidthTier.COMPACT, ResponsiveLayoutUtils.classifyWidthDp(360))
        assertEquals(WindowWidthTier.COMPACT, ResponsiveLayoutUtils.classifyWidthDp(599))
        assertEquals(WindowWidthTier.MEDIUM, ResponsiveLayoutUtils.classifyWidthDp(600))
        assertEquals(WindowWidthTier.MEDIUM, ResponsiveLayoutUtils.classifyWidthDp(839))
        assertEquals(WindowWidthTier.EXPANDED, ResponsiveLayoutUtils.classifyWidthDp(840))

        assertEquals(1, ResponsiveLayoutUtils.adaptiveGridColumns(WindowWidthTier.COMPACT))
        assertEquals(2, ResponsiveLayoutUtils.adaptiveGridColumns(WindowWidthTier.MEDIUM))
        assertEquals(3, ResponsiveLayoutUtils.adaptiveGridColumns(WindowWidthTier.EXPANDED))
    }

    @Test
    fun formattingUtilitiesNormalizeAndFormatCleanly() {
        assertTrue(WidgetFormattingUtils.isValidHexColor("#6750a4"))
        assertTrue(WidgetFormattingUtils.isValidHexColor("D0BCFF"))
        assertFalse(WidgetFormattingUtils.isValidHexColor("INVALID"))

        assertEquals("#7DD3FC", WidgetFormattingUtils.normalizeHexColor("7dd3fc", "#000000"))
        assertEquals("#121318", WidgetFormattingUtils.normalizeHexColor("bad", "#121318"))

        assertEquals("25°C", WidgetFormattingUtils.formatTemperature(24.6, useCelsius = true))
        assertEquals("77°F", WidgetFormattingUtils.formatTemperature(25.0, useCelsius = false))

        assertEquals("4×2", WidgetFormattingUtils.formatGridDimensions(4, 2))
        assertEquals(15, WidgetFormattingUtils.clampOpacityPercent(0.0f))
        assertEquals(100, WidgetFormattingUtils.clampOpacityPercent(2.0f))
        assertEquals(85, WidgetFormattingUtils.clampOpacityPercent(0.85f))
    }
}
