package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.local.db.HabitNoteDao
import com.m3widgetstudio.app.data.local.db.HabitNoteEntity
import com.m3widgetstudio.app.data.repository.HabitNoteRepository
import com.m3widgetstudio.app.data.system.AdaptiveRoutineEngine
import com.m3widgetstudio.app.domain.model.BatterySnapshot
import com.m3widgetstudio.app.domain.model.CalendarEventSummary
import com.m3widgetstudio.app.domain.model.CalendarSnapshot
import com.m3widgetstudio.app.domain.model.LiveSystemSnapshot
import com.m3widgetstudio.app.domain.model.NetworkSnapshot
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.widget.GlanceBadgeIcon
import com.m3widgetstudio.app.widget.StackPageNavAction
import com.m3widgetstudio.app.widget.ToggleHabitAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class M3Phase9BNextGenTest {

    private class MemoryHabitDao : HabitNoteDao {
        private val store = MutableStateFlow<Map<String, HabitNoteEntity>>(emptyMap())
        override fun observeAll(): Flow<List<HabitNoteEntity>> = store.map { it.values.toList() }
        override suspend fun getAllOnce(): List<HabitNoteEntity> = store.value.values.toList()
        override suspend fun getById(id: String): HabitNoteEntity? = store.value[id]
        override suspend fun upsert(entity: HabitNoteEntity) {
            store.value = store.value + (entity.id to entity)
        }
        override suspend fun upsertAll(entities: List<HabitNoteEntity>) {
            store.value = store.value + entities.associateBy { it.id }
        }
        override suspend fun deleteById(id: String) {
            store.value = store.value - id
        }
        override suspend fun count(): Int = store.value.size
    }

    @Test
    fun adaptiveRoutinePrioritizesLowBatteryThenCalendarThenWeatherAlert() {
        val now = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 10); set(Calendar.MINUTE, 0) }.timeInMillis
        val cfg = WidgetConfig(category = WidgetCategory.ADAPTIVE_ROUTINE, adaptiveLowBatteryThreshold = 25)

        val lowBatLive = LiveSystemSnapshot(
            battery = BatterySnapshot(percentage = 18, isCharging = false),
            calendar = CalendarSnapshot(
                hasPermission = true,
                events = listOf(CalendarEventSummary(1L, "Standup", "10:30", now + 1800_000L))
            )
        )
        val resLow = AdaptiveRoutineEngine.evaluate(cfg, lowBatLive, now)
        assertTrue(resLow.isAlert)
        assertTrue(resLow.headline.contains("18%"))

        val eventLive = lowBatLive.copy(battery = BatterySnapshot(percentage = 78, isCharging = false))
        val resEvent = AdaptiveRoutineEngine.evaluate(cfg, eventLive, now)
        assertFalse(resEvent.isAlert)
        assertEquals("Standup", resEvent.headline)

        val rainLive = eventLive.copy(
            calendar = CalendarSnapshot(hasPermission = false),
            weather = WeatherSnapshot.Ready("Seattle", 14.0, 12.0, "Rain", 63, 85, 19.0)
        )
        val resRain = AdaptiveRoutineEngine.evaluate(cfg, rainLive, now)
        assertTrue(resRain.isAlert)
        assertTrue(resRain.headline.contains("Rain"))
    }

    @Test
    fun stackCategoriesParserFiltersDuplicatesAndSelfReferences() {
        val parsed = AdaptiveRoutineEngine.parseStackCategories("SMART_STACK,WEATHER_COMPACT,BATTERY_PILL,WEATHER_COMPACT,INVALID")
        assertEquals(listOf(WidgetCategory.WEATHER_COMPACT, WidgetCategory.BATTERY_PILL), parsed)

        val fallback = AdaptiveRoutineEngine.parseStackCategories("SMART_STACK")
        assertEquals(4, fallback.size)
    }

    @Test
    fun habitNoteRepositoryTogglesCompletionAndUpdatesStreaksCleanly() = runBlocking {
        val dao = MemoryHabitDao()
        val repo = HabitNoteRepository(dao)
        repo.ensureSeeded()
        val initial = repo.getAllOnce()
        assertEquals(3, initial.size)

        val added = repo.addItem("Meditate 10m", isHabit = true)!!
        assertEquals(0, added.streakCount)
        assertFalse(added.completedToday)

        repo.toggleCompleted(added.id)
        val done = repo.getAllOnce().first { it.id == added.id }
        assertTrue(done.completedToday)
        assertEquals(1, done.streakCount)

        repo.toggleCompleted(added.id)
        val undone = repo.getAllOnce().first { it.id == added.id }
        assertFalse(undone.completedToday)
        assertEquals(0, undone.streakCount)
    }

    @Test
    fun backupCodecPreservesAllPhase9BGradientStackAdaptiveAndHabitFields() {
        val src = WidgetConfig(
            id = "p9b-roundtrip",
            name = "Next Gen Stack",
            category = WidgetCategory.SMART_STACK,
            useTonalGradient = true,
            stackCategoriesCsv = "ADAPTIVE_ROUTINE,NETWORK_DASHBOARD,HABIT_NOTE",
            adaptiveLowBatteryThreshold = 30,
            adaptiveShowCalendarEvent = false,
            adaptiveShowWeatherAlert = false,
            noteBody = "Ship clean M3 code"
        )
        val json = M3BackupCodec.exportBackup(listOf(src), StudioSettings())
        val imported = (M3BackupCodec.importAny(json) as M3ImportResult.Success).value.widgets.single()

        assertTrue(imported.useTonalGradient)
        assertEquals("ADAPTIVE_ROUTINE,NETWORK_DASHBOARD,HABIT_NOTE", imported.stackCategoriesCsv)
        assertEquals(30, imported.adaptiveLowBatteryThreshold)
        assertFalse(imported.adaptiveShowCalendarEvent)
        assertFalse(imported.adaptiveShowWeatherAlert)
        assertEquals("Ship clean M3 code", imported.noteBody)
    }

    @Test
    fun nextGenActionsNetworkModelAndIconsInstantiateCleanly() {
        assertNotNull(StackPageNavAction())
        assertNotNull(ToggleHabitAction())
        assertEquals(23, GlanceBadgeIcon.entries.size)
        val net = NetworkSnapshot("Wi-Fi", isConnected = true, isValidated = true, isMetered = false, downstreamKbps = 120000)
        assertTrue(net.isValidated)
    }
}
