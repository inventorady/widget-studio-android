package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.local.db.SavedWidgetDao
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.data.local.db.WidgetBindingDao
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.data.repository.M3WidgetRepository
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetIconStyle
import com.m3widgetstudio.app.utils.WidgetFormattingUtils
import com.m3widgetstudio.app.widget.GlanceBadgeIcon
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class M3Phase5IntegrationTest {

    private class FakeSavedWidgetDao : SavedWidgetDao {
        private val items = MutableStateFlow<Map<String, SavedWidgetEntity>>(emptyMap())
        override fun observeAll(): Flow<List<SavedWidgetEntity>> = items.map { it.values.toList() }
        override fun observeRecent(): Flow<List<SavedWidgetEntity>> = items.map { it.values.sortedByDescending { e -> e.lastUsedAt } }
        override fun observeFavorites(): Flow<List<SavedWidgetEntity>> = items.map { it.values.filter { e -> e.isFavorite } }
        override suspend fun getAllOnce(): List<SavedWidgetEntity> = items.value.values.toList()
        override suspend fun getById(id: String): SavedWidgetEntity? = items.value[id]
        override suspend fun upsert(entity: SavedWidgetEntity) {
            items.value = items.value + (entity.id to entity)
        }
        override suspend fun upsertAll(entities: List<SavedWidgetEntity>) {
            items.value = items.value + entities.associateBy { it.id }
        }
        override suspend fun deleteById(id: String) {
            items.value = items.value - id
        }
        override suspend fun count(): Int = items.value.size
    }

    private class FakeWidgetBindingDao : WidgetBindingDao {
        private val bindings = MutableStateFlow<Map<Int, WidgetBindingEntity>>(emptyMap())
        override fun observeAll(): Flow<List<WidgetBindingEntity>> = bindings.map { it.values.toList() }
        override suspend fun getAllOnce(): List<WidgetBindingEntity> = bindings.value.values.toList()
        override suspend fun getByAppWidgetId(appWidgetId: Int): WidgetBindingEntity? = bindings.value[appWidgetId]
        override suspend fun getBySavedWidgetId(savedWidgetId: String): List<WidgetBindingEntity> =
            bindings.value.values.filter { it.savedWidgetId == savedWidgetId }
        override suspend fun upsert(binding: WidgetBindingEntity) {
            bindings.value = bindings.value + (binding.appWidgetId to binding)
        }
        override suspend fun deleteByAppWidgetId(appWidgetId: Int) {
            bindings.value = bindings.value - appWidgetId
        }
    }

    @Test
    fun editingSharedPresetForOneInstanceDoesNotAffectOtherInstanceOrPreset() = runBlocking {
        val savedDao = FakeSavedWidgetDao()
        val bindingDao = FakeWidgetBindingDao()
        val repo = M3WidgetRepository(savedDao, bindingDao)

        val starter = WidgetConfig(
            id = "preset-clock-1",
            name = "Expressive Clock",
            category = WidgetCategory.DIGITAL_EXPRESSIVE,
            accentColorHex = "#D0BCFF",
            iconStyle = WidgetIconStyle.TONAL_BADGE,
            isPreset = true
        )
        repo.saveWidget(starter)
        repo.bindInstance(appWidgetId = 101, savedWidgetId = starter.id, providerKey = "M3WideWidgetReceiver")
        repo.bindInstance(appWidgetId = 202, savedWidgetId = starter.id, providerKey = "M3WideWidgetReceiver")

        val edited101 = starter.copy(
            accentColorHex = "#86EFAC",
            useMaterialYouDynamic = false,
            use24Hour = true,
            showSeconds = true
        )
        val saved101 = repo.saveForInstance(appWidgetId = 101, config = edited101)

        // Independent ID assigned for #101; preset and instance #202 remain completely untouched
        assertNotEquals(starter.id, saved101.id)
        assertTrue(saved101.name.contains("#101"))

        val resolved101 = repo.resolveInstance(101)!!
        val resolved202 = repo.resolveInstance(202)!!
        val presetAfter = repo.getById(starter.id)!!

        assertEquals("#86EFAC", resolved101.accentColorHex)
        assertTrue(resolved101.use24Hour)
        assertTrue(resolved101.showSeconds)

        assertEquals("#D0BCFF", resolved202.accentColorHex)
        assertEquals(false, resolved202.use24Hour)
        assertEquals("#D0BCFF", presetAfter.accentColorHex)
        assertTrue(presetAfter.isPreset)
    }

    @Test
    fun deletingDesignPreservesBindingSnapshotAndOrphanCleanupRemovesStaleBindings() = runBlocking {
        val savedDao = FakeSavedWidgetDao()
        val bindingDao = FakeWidgetBindingDao()
        val repo = M3WidgetRepository(savedDao, bindingDao)

        val custom = WidgetConfig(
            id = "custom-weather-1",
            name = "Tokyo Weather",
            category = WidgetCategory.WEATHER_FORECAST,
            weatherCity = "Tokyo",
            iconStyle = WidgetIconStyle.FILLED
        )
        repo.saveWidget(custom)
        repo.bindInstance(301, custom.id, "M3WideWidgetReceiver")
        repo.bindInstance(302, custom.id, "M3WideWidgetReceiver")

        // Delete saved design; snapshot still resolves cleanly on placed instances
        repo.deleteWidget(custom.id)
        assertNull(repo.getById(custom.id))
        val snap301 = repo.resolveInstance(301)
        assertNotNull(snap301)
        assertEquals("Tokyo", snap301?.weatherCity)

        // Launcher removes #302 cleanly or in background; cleanup removes only #302
        val removedCount = repo.cleanupOrphanedBindings(activeAppWidgetIds = setOf(301))
        assertEquals(1, removedCount)
        assertNotNull(repo.resolveInstance(301))
        assertNull(repo.resolveInstance(302))
    }

    @Test
    fun wcagContrastAndGlanceBadgeIconsAreValid() {
        val maxContrast = WidgetFormattingUtils.contrastRatio("#000000", "#FFFFFF")
        val sameColor = WidgetFormattingUtils.contrastRatio("#6750A4", "#6750A4")
        val lowContrast = WidgetFormattingUtils.contrastRatio("#FFF59D", "#FFFFFF")

        assertTrue("Black/white contrast should be ~21:1", maxContrast > 20.5)
        assertEquals(1.0, sameColor, 0.01)
        assertTrue("Pale yellow on white should warn <3.0 contrast", lowContrast < 3.0)
        assertEquals(23, GlanceBadgeIcon.entries.size)
    }
}
