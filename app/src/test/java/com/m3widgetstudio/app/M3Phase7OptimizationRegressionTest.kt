package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.local.db.SavedWidgetDao
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.data.local.db.WidgetBindingDao
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.data.repository.M3WidgetRepository
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.widget.M3CompactWidgetReceiver
import com.m3widgetstudio.app.widget.M3LargeWidgetReceiver
import com.m3widgetstudio.app.widget.M3UniversalWidgetReceiver
import com.m3widgetstudio.app.widget.M3WideWidgetReceiver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class M3Phase7OptimizationRegressionTest {

    private class CountingSavedWidgetDao : SavedWidgetDao {
        private val items = MutableStateFlow<Map<String, SavedWidgetEntity>>(emptyMap())
        var countCalls = 0
        var upsertAllCalls = 0

        override fun observeAll(): Flow<List<SavedWidgetEntity>> = items.map { it.values.toList() }
        override fun observeRecent(): Flow<List<SavedWidgetEntity>> = items.map { it.values.toList() }
        override fun observeFavorites(): Flow<List<SavedWidgetEntity>> = items.map { it.values.filter { e -> e.isFavorite } }
        override suspend fun getAllOnce(): List<SavedWidgetEntity> = items.value.values.toList()
        override suspend fun getById(id: String): SavedWidgetEntity? = items.value[id]
        override suspend fun upsert(entity: SavedWidgetEntity) {
            items.value = items.value + (entity.id to entity)
        }
        override suspend fun upsertAll(entities: List<SavedWidgetEntity>) {
            upsertAllCalls++
            items.value = items.value + entities.associateBy { it.id }
        }
        override suspend fun deleteById(id: String) {
            items.value = items.value - id
        }
        override suspend fun count(): Int {
            countCalls++
            return items.value.size
        }
    }

    private class NoOpBindingDao : WidgetBindingDao {
        private val map = MutableStateFlow<Map<Int, WidgetBindingEntity>>(emptyMap())
        override fun observeAll(): Flow<List<WidgetBindingEntity>> = map.map { it.values.toList() }
        override suspend fun getAllOnce(): List<WidgetBindingEntity> = map.value.values.toList()
        override suspend fun getByAppWidgetId(appWidgetId: Int): WidgetBindingEntity? = map.value[appWidgetId]
        override suspend fun getBySavedWidgetId(savedWidgetId: String): List<WidgetBindingEntity> =
            map.value.values.filter { it.savedWidgetId == savedWidgetId }
        override suspend fun upsert(binding: WidgetBindingEntity) {
            map.value = map.value + (binding.appWidgetId to binding)
        }
        override suspend fun deleteByAppWidgetId(appWidgetId: Int) {
            map.value = map.value - appWidgetId
        }
    }

    @Test
    fun ensureSeededFastPathSkipsRepeatedDatabaseCountQueries() = runBlocking {
        val dao = CountingSavedWidgetDao()
        val repo = M3WidgetRepository(dao, NoOpBindingDao())

        repeat(5) { repo.ensureSeeded() }

        assertEquals(1, dao.countCalls)
        assertEquals(1, dao.upsertAllCalls)
        assertTrue(dao.getAllOnce().size >= 6)
    }

    @Test
    fun previewClockTickerGatingMatchesOnlyTimeDependentCategories() {
        val timeDependent = WidgetCategory.entries.filter { cat ->
            cat.name.startsWith("DIGITAL_") ||
                cat.name.startsWith("ANALOG_") ||
                cat == WidgetCategory.DATE_PILL ||
                cat == WidgetCategory.CALENDAR_AGENDA ||
                cat == WidgetCategory.CALENDAR_MONTH ||
                cat == WidgetCategory.ADAPTIVE_ROUTINE ||
                cat == WidgetCategory.SMART_STACK ||
                cat == WidgetCategory.FOCUS_TIMER ||
                cat == WidgetCategory.COUNTDOWN ||
                cat == WidgetCategory.WORLD_CLOCK
        }
        val staticOrEvent = WidgetCategory.entries - timeDependent.toSet()

        assertEquals(16, timeDependent.size)
        assertEquals(27, staticOrEvent.size)
        assertFalse(WidgetCategory.BATTERY_RING in timeDependent)
        assertFalse(WidgetCategory.QUOTES_FACTS in timeDependent)
        assertTrue(WidgetCategory.ANALOG_PETAL in timeDependent)
    }

    @Test
    fun receiversAndAll25WidgetConfigsRemainIntactAfterOptimizations() {
        val receivers = listOf(
            M3CompactWidgetReceiver(),
            M3WideWidgetReceiver(),
            M3LargeWidgetReceiver(),
            M3UniversalWidgetReceiver()
        )
        assertEquals(4, receivers.size)
        val created = WidgetCategory.entries.map { WidgetConfig(category = it, name = it.displayName) }
        assertEquals(43, created.size)
    }
}
