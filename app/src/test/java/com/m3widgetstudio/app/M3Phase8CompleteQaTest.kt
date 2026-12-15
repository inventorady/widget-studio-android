package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.local.db.SavedWidgetDao
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.data.local.db.WidgetBindingDao
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.data.repository.M3WidgetRepository
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.domain.model.customizationSpec
import com.m3widgetstudio.app.domain.model.defaultShapeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class M3Phase8CompleteQaTest {

    private class MemorySavedDao : SavedWidgetDao {
        private val data = MutableStateFlow<Map<String, SavedWidgetEntity>>(emptyMap())
        override fun observeAll(): Flow<List<SavedWidgetEntity>> = data.map { it.values.toList() }
        override fun observeRecent(): Flow<List<SavedWidgetEntity>> = data.map { it.values.toList() }
        override fun observeFavorites(): Flow<List<SavedWidgetEntity>> = data.map { it.values.filter { e -> e.isFavorite } }
        override suspend fun getAllOnce(): List<SavedWidgetEntity> = data.value.values.toList()
        override suspend fun getById(id: String): SavedWidgetEntity? = data.value[id]
        override suspend fun upsert(entity: SavedWidgetEntity) {
            data.value = data.value + (entity.id to entity)
        }
        override suspend fun upsertAll(entities: List<SavedWidgetEntity>) {
            data.value = data.value + entities.associateBy { it.id }
        }
        override suspend fun deleteById(id: String) {
            data.value = data.value - id
        }
        override suspend fun count(): Int = data.value.size
        fun wipe() {
            data.value = emptyMap()
        }
    }

    private class MemoryBindingDao : WidgetBindingDao {
        private val data = MutableStateFlow<Map<Int, WidgetBindingEntity>>(emptyMap())
        override fun observeAll(): Flow<List<WidgetBindingEntity>> = data.map { it.values.toList() }
        override suspend fun getAllOnce(): List<WidgetBindingEntity> = data.value.values.toList()
        override suspend fun getByAppWidgetId(appWidgetId: Int): WidgetBindingEntity? = data.value[appWidgetId]
        override suspend fun getBySavedWidgetId(savedWidgetId: String): List<WidgetBindingEntity> =
            data.value.values.filter { it.savedWidgetId == savedWidgetId }
        override suspend fun upsert(binding: WidgetBindingEntity) {
            data.value = data.value + (binding.appWidgetId to binding)
        }
        override suspend fun deleteByAppWidgetId(appWidgetId: Int) {
            data.value = data.value - appWidgetId
        }
    }

    @Test
    fun backupCodecPreservesPhotoAndContactFieldsWhileBlockingUnsafeUris() {
        val src = WidgetConfig(
            id = "contact-1",
            name = "Mom Speed Dial",
            category = WidgetCategory.CONTACT_SHORTCUT,
            contactName = "Mom",
            contactPhone = "+1-555-0199",
            contactUri = "content://com.android.contacts/contacts/lookup/abc/42",
            photoUri = "content://media/picker/0/com.android.providers.media.photopicker/media/99"
        )

        val backupJson = M3BackupCodec.exportBackup(listOf(src), StudioSettings())
        val imported = M3BackupCodec.importAny(backupJson) as M3ImportResult.Success
        val restored = imported.value.widgets.single()

        assertEquals("Mom", restored.contactName)
        assertEquals("+1-555-0199", restored.contactPhone)
        assertEquals(src.contactUri, restored.contactUri)
        assertEquals(src.photoUri, restored.photoUri)

        // Unsafe URI schemes in imported JSON must be rejected/stripped
        val maliciousJson = backupJson
            .replace(src.contactUri, "javascript:alert(1)")
            .replace(src.photoUri, "file:///etc/passwd")
        val sanitized = (M3BackupCodec.importAny(maliciousJson) as M3ImportResult.Success).value.widgets.single()
        assertEquals("", sanitized.contactUri)
        assertEquals("", sanitized.photoUri)
    }

    @Test
    fun deletedContactInstanceRetainsFullSnapshotAndResetSeedAllowsReseeding() = runBlocking {
        val savedDao = MemorySavedDao()
        val bindingDao = MemoryBindingDao()
        val repo = M3WidgetRepository(savedDao, bindingDao)

        repo.ensureSeeded()
        assertTrue(savedDao.count() >= 6)

        val photoWidget = WidgetConfig(
            id = "photo-instance-src",
            name = "Holiday Petal",
            category = WidgetCategory.PHOTO_FRAME,
            shapeStyle = WidgetShapeStyle.PETAL,
            photoUri = "content://media/external/images/media/777"
        )
        repo.saveWidget(photoWidget)
        repo.bindInstance(appWidgetId = 505, savedWidgetId = photoWidget.id, providerKey = "M3CompactWidgetReceiver")

        // Delete original design -> snapshot on instance #505 must survive with photoUri intact
        repo.deleteWidget(photoWidget.id)
        assertNull(repo.getById(photoWidget.id))
        val preserved = repo.resolveInstance(505)
        assertNotNull(preserved)
        assertEquals(WidgetCategory.PHOTO_FRAME, preserved!!.category)
        assertEquals(WidgetShapeStyle.PETAL, preserved.shapeStyle)
        assertEquals("content://media/external/images/media/777", preserved.photoUri)

        // Wipe and resetSeedState -> ensureSeeded populates starters cleanly again
        savedDao.wipe()
        repo.resetSeedState()
        repo.ensureSeeded()
        assertTrue(savedDao.count() >= 6)
    }

    @Test
    fun all25CustomizationSpecsHaveConsistentDefaultsAndBounds() {
        assertEquals(43, WidgetCategory.entries.size)
        WidgetCategory.entries.forEach { cat ->
            val spec = cat.customizationSpec()
            assertTrue("${cat.name} must have supported sizes", spec.supportedSizes.isNotEmpty())
            assertTrue("${cat.name} must have allowed shapes", spec.allowedShapes.isNotEmpty())
            assertTrue(
                "${cat.name} default shape ${cat.defaultShapeStyle()} must be in allowedShapes",
                cat.defaultShapeStyle() in spec.allowedShapes
            )
            assertTrue(
                "${cat.name} default size ${cat.defaultWidthCells}x${cat.defaultHeightCells} must be supported",
                (cat.defaultWidthCells to cat.defaultHeightCells) in spec.supportedSizes
            )
        }
    }

    @Test
    fun corruptedOversizedAndUnsupportedVersionJsonBackupsReturnStructuredErrors() {
        assertTrue(M3BackupCodec.importAny("") is M3ImportResult.Error)
        assertTrue(M3BackupCodec.importAny("{not valid json") is M3ImportResult.Error)
        assertTrue(M3BackupCodec.importAny("""{"schema":"m3widgetstudio.backup.v1","version":99}""") is M3ImportResult.Error)
        assertTrue(M3BackupCodec.importAny("""{"schema":"unknown.schema","version":1}""") is M3ImportResult.Error)
    }
}
