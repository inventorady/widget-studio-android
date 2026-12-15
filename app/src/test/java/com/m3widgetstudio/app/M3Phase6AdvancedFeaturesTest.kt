package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.system.QuotesAndGameEngine
import com.m3widgetstudio.app.domain.model.CalendarEventSummary
import com.m3widgetstudio.app.domain.model.CuratedWallpaperPalettes
import com.m3widgetstudio.app.domain.model.TicTacToeState
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.widget.ContactShortcutAction
import com.m3widgetstudio.app.widget.MediaControlAction
import com.m3widgetstudio.app.widget.NextQuoteAction
import com.m3widgetstudio.app.widget.OpenCalendarAction
import com.m3widgetstudio.app.widget.OpenUsageAccessAction
import com.m3widgetstudio.app.widget.QuickToggleAction
import com.m3widgetstudio.app.widget.RefreshAllAction
import com.m3widgetstudio.app.widget.RefreshCompassWidgetAction
import com.m3widgetstudio.app.widget.TicTacToeMoveAction
import com.m3widgetstudio.app.widget.TicTacToeResetAction
import com.m3widgetstudio.app.widget.WeatherRefreshAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class M3Phase6AdvancedFeaturesTest {

    @Test
    fun calendarEventSummaryDistinguishesAllDayFromTimedEvents() {
        val allDayEvent = CalendarEventSummary(
            id = 1L,
            title = "Team Offsite",
            timeLabel = "All day",
            beginMillis = 1_765_324_800_000L,
            isAllDay = true
        )
        val timedEvent = CalendarEventSummary(
            id = 2L,
            title = "Design Review",
            timeLabel = "14:00",
            beginMillis = 1_765_375_200_000L,
            isAllDay = false
        )

        assertTrue(allDayEvent.isAllDay)
        assertEquals("All day", allDayEvent.timeLabel)
        assertFalse(timedEvent.isAllDay)
        assertEquals("14:00", timedEvent.timeLabel)
    }

    @Test
    fun allGlanceActionCallbacksHaveValidNoArgConstructors() {
        val callbacks = listOf(
            OpenCalendarAction(),
            OpenUsageAccessAction(),
            RefreshAllAction(),
            WeatherRefreshAction(),
            MediaControlAction(),
            QuickToggleAction(),
            NextQuoteAction(),
            TicTacToeMoveAction(),
            TicTacToeResetAction(),
            ContactShortcutAction(),
            RefreshCompassWidgetAction()
        )
        assertEquals(11, callbacks.size)
        callbacks.forEach { assertNotNull(it) }
    }

    @Test
    fun weatherSnapshotAndQuotesEngineProvideConsistentStructuredData() {
        val ready = WeatherSnapshot.Ready(
            locationName = "Bengaluru",
            tempCelsius = 24.5,
            feelsLikeCelsius = 25.0,
            conditionLabel = "Partly Cloudy",
            weatherCode = 2,
            humidityPercent = 58,
            windKmh = 12.4
        )
        assertEquals("Partly Cloudy • 58%", "${ready.conditionLabel} • ${ready.humidityPercent}%")

        assertTrue(QuotesAndGameEngine.quotes.size >= 6)

        // Play a winning diagonal for X in Tic-Tac-Toe
        var state = TicTacToeState()
        state = QuotesAndGameEngine.makeMove(state, 0) // X
        state = QuotesAndGameEngine.makeMove(state, 1) // O
        state = QuotesAndGameEngine.makeMove(state, 4) // X
        state = QuotesAndGameEngine.makeMove(state, 2) // O
        state = QuotesAndGameEngine.makeMove(state, 8) // X wins
        assertEquals("X", state.winner)
        // Subsequent move after win is ignored
        val unchanged = QuotesAndGameEngine.makeMove(state, 5)
        assertEquals(state.board, unchanged.board)
    }

    @Test
    fun all25CategoriesAndWallpaperPalettesProduceValidDefaults() {
        assertEquals(43, WidgetCategory.entries.size)
        assertEquals(5, CuratedWallpaperPalettes.all.size)
        WidgetCategory.entries.forEach { cat ->
            val config = WidgetConfig(category = cat, name = cat.displayName)
            assertEquals(cat, config.category)
            assertTrue(config.cornerRadiusDp in 0f..48f)
            assertTrue(config.opacity in 0.1f..1f)
            assertTrue(config.widthCells >= 1)
            assertTrue(config.heightCells >= 1)
        }
    }
}
