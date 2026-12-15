package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.local.db.FolderDao
import com.m3widgetstudio.app.data.local.db.FolderEntity
import com.m3widgetstudio.app.data.local.db.WidgetBindingDao
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.data.repository.FolderRepository
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.FolderLayoutStyle
import com.m3widgetstudio.app.domain.model.FolderRotationStyle
import com.m3widgetstudio.app.domain.model.FolderShapeStyle
import com.m3widgetstudio.app.widget.CalendarMonthNavAction
import com.m3widgetstudio.app.widget.M3FolderWidgetReceiver
import com.m3widgetstudio.app.widget.OpenMediaAppAction
import com.m3widgetstudio.app.widget.folderCornerFractionOrDp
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

class M3Phase9AFolderSystemTest {

    private class MemoryFolderDao : FolderDao {
        private val map = MutableStateFlow<Map<String, FolderEntity>>(emptyMap())
        override fun observeAll(): Flow<List<FolderEntity>> = map.map { it.values.toList() }
        override suspend fun getAllOnce(): List<FolderEntity> = map.value.values.toList()
        override suspend fun getById(id: String): FolderEntity? = map.value[id]
        override suspend fun upsert(entity: FolderEntity) {
            map.value = map.value + (entity.id to entity)
        }
        override suspend fun deleteById(id: String) {
            map.value = map.value - id
        }
        override suspend fun count(): Int = map.value.size
    }

    private class MemoryBindingDao : WidgetBindingDao {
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
    fun folderRepositorySupportsMultipleIndependentFoldersSnapshotFallbackAndMissingAppCleanup() = runBlocking {
        val fDao = MemoryFolderDao()
        val bDao = MemoryBindingDao()
        val repo = FolderRepository(fDao, bDao)

        repo.ensureSeeded(listOf("com.android.settings", "com.android.dialer"))
        assertEquals(1, repo.getAllOnce().size)

        val work = repo.saveFolder(
            FolderConfig(
                id = "folder-work",
                name = "Work Tools",
                packageNames = listOf("com.slack", "com.google.android.gm", "com.deleted.app"),
                closedShape = FolderShapeStyle.CIRCLE,
                openedShape = FolderShapeStyle.DYNAMIC_ROUNDED,
                animationStyle = FolderRotationStyle.SPIN_ROTATE,
                columns = 4
            )
        )
        val social = repo.saveFolder(
            FolderConfig(
                id = "folder-social",
                name = "Social",
                packageNames = listOf("com.whatsapp", "com.instagram.android"),
                closedShape = FolderShapeStyle.PILL,
                openedShape = FolderShapeStyle.ROUNDED_SQUARE,
                animationStyle = FolderRotationStyle.FLIP_3D
            )
        )

        repo.bindInstance(appWidgetId = 701, folderId = work.id, providerKey = "M3FolderWidgetReceiver")
        repo.bindInstance(appWidgetId = 702, folderId = social.id, providerKey = "M3FolderWidgetReceiver")

        val inst1 = repo.resolveForInstance(701)!!
        val inst2 = repo.resolveForInstance(702)!!
        assertEquals("Work Tools", inst1.name)
        assertEquals("Social", inst2.name)
        assertNotEquals(inst1.closedShape, inst2.closedShape)

        // Remove unavailable package inside Work folder without affecting Social
        val cleaned = repo.removeUnavailablePackages(work.id, setOf("com.deleted.app"))!!
        assertEquals(listOf("com.slack", "com.google.android.gm"), cleaned.packageNames)
        assertEquals(2, repo.resolveForInstance(702)!!.packageNames.size)

        // Delete Work folder -> instance #701 keeps preserved snapshot safely
        repo.deleteFolder(work.id)
        assertNull(repo.getById(work.id))
        val preserved = repo.resolveForInstance(701)
        assertNotNull(preserved)
        assertEquals("Work Tools", preserved!!.name)
        assertEquals(FolderShapeStyle.CIRCLE, preserved.closedShape)
    }

    @Test
    fun folderAnimationsShapesAndBackupCodecPreserveAll13Settings() {
        val folder = FolderConfig(
            id = "anim-test",
            name = "Games",
            packageNames = listOf("com.game.one", "com.game.two", "com.game.three"),
            closedShape = FolderShapeStyle.SQUARE,
            openedShape = FolderShapeStyle.PILL,
            backgroundColorHex = "#102820",
            textColorHex = "#E6F4EA",
            accentColorHex = "#86EFAC",
            useMaterialYouDynamic = false,
            transparency = 0.78f,
            iconSizeDp = 62,
            iconSpacingDp = 16,
            folderPaddingDp = 22,
            cornerRadiusDp = 32f,
            animationStyle = FolderRotationStyle.SPIN_ROTATE,
            rotationIntensity = 1.25f,
            animationSpeed = 1.5f,
            showTitleClosed = false,
            showTitleOpened = true,
            layoutStyle = FolderLayoutStyle.HERO_BADGES,
            columns = 4
        )

        assertTrue(folder.durationMillis(reducedMotion = true) == 80)
        assertEquals(280, folder.durationMillis(reducedMotion = false))
        assertEquals(450f, folder.rotationTargetDegrees(), 0.01f)
        assertTrue(folderCornerFractionOrDp(FolderShapeStyle.CIRCLE, 10f, 100f, 10f) >= 49f)
        assertTrue(folderCornerFractionOrDp(FolderShapeStyle.SQUARE, 30f, 100f, 20f) <= 12f)

        val json = M3BackupCodec.exportBackup(emptyList(), StudioSettings(), listOf(folder))
        val res = M3BackupCodec.importAny(json) as M3ImportResult.Success
        val imported = res.value.folders.single()

        assertEquals("Games", imported.name)
        assertEquals(3, imported.packageNames.size)
        assertEquals(FolderShapeStyle.SQUARE, imported.closedShape)
        assertEquals(FolderShapeStyle.PILL, imported.openedShape)
        assertEquals(FolderRotationStyle.SPIN_ROTATE, imported.animationStyle)
        assertEquals(FolderLayoutStyle.HERO_BADGES, imported.layoutStyle)
        assertEquals(4, imported.columns)
        assertEquals(62, imported.iconSizeDp)
        assertEquals(16, imported.iconSpacingDp)
        assertEquals(22, imported.folderPaddingDp)
        assertEquals(1.25f, imported.rotationIntensity, 0.01f)
        assertEquals(1.5f, imported.animationSpeed, 0.01f)
        assertEquals(false, imported.showTitleClosed)
        assertEquals(true, imported.showTitleOpened)
    }

    @Test
    fun folderReceiverAndNewWidgetActionsInstantiateCleanly() {
        assertNotNull(M3FolderWidgetReceiver())
        assertNotNull(CalendarMonthNavAction())
        assertNotNull(OpenMediaAppAction())
        assertEquals(5, FolderShapeStyle.entries.size)
        assertEquals(4, FolderRotationStyle.entries.size)
        assertEquals(4, FolderLayoutStyle.entries.size)
    }
}
