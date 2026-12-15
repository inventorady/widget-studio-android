package com.m3widgetstudio.app.data.repository

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.local.db.FolderDao
import com.m3widgetstudio.app.data.local.db.FolderEntity
import com.m3widgetstudio.app.data.local.db.WidgetBindingDao
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.FolderLayoutStyle
import com.m3widgetstudio.app.domain.model.FolderRotationStyle
import com.m3widgetstudio.app.domain.model.FolderShapeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FolderRepository(
    private val folderDao: FolderDao,
    private val widgetBindingDao: WidgetBindingDao
) {
    @Volatile
    private var hasSeeded = false

    fun resetSeedState() {
        hasSeeded = false
    }

    val allFoldersFlow: Flow<List<FolderConfig>> =
        folderDao.observeAll().map { list -> list.map { it.toDomain(M3BackupCodec::decodePackageList) } }

    suspend fun ensureSeeded(starterPackages: List<String>) {
        if (hasSeeded) return
        if (folderDao.count() > 0) {
            hasSeeded = true
            return
        }
        val starter = FolderConfig(
            id = "starter-folder-essentials",
            name = "Quick Apps",
            packageNames = starterPackages.take(6),
            closedShape = FolderShapeStyle.ROUNDED_SQUARE,
            openedShape = FolderShapeStyle.DYNAMIC_ROUNDED,
            animationStyle = FolderRotationStyle.FLIP_3D,
            layoutStyle = FolderLayoutStyle.GRID_2X2,
            updatedAt = System.currentTimeMillis()
        )
        folderDao.upsert(FolderEntity.fromDomain(starter, M3BackupCodec::encodePackageList))
        hasSeeded = true
    }

    suspend fun getAllOnce(): List<FolderConfig> =
        folderDao.getAllOnce().map { it.toDomain(M3BackupCodec::decodePackageList) }

    suspend fun getById(id: String): FolderConfig? =
        folderDao.getById(id)?.toDomain(M3BackupCodec::decodePackageList)

    suspend fun saveFolder(config: FolderConfig): FolderConfig {
        val cleaned = config.copy(
            name = config.name.trim().ifBlank { "Folder" }.take(40),
            packageNames = config.packageNames.distinct().take(48),
            updatedAt = System.currentTimeMillis()
        )
        folderDao.upsert(FolderEntity.fromDomain(cleaned, M3BackupCodec::encodePackageList))
        val snapshot = M3BackupCodec.encodeFolderSnapshot(cleaned)
        widgetBindingDao.getAllOnce()
            .filter { it.folderId == cleaned.id }
            .forEach { b ->
                widgetBindingDao.upsert(b.copy(configSnapshotJson = snapshot, updatedAt = cleaned.updatedAt))
            }
        return cleaned
    }

    suspend fun duplicateFolder(id: String): FolderConfig? {
        val src = getById(id) ?: return null
        val copy = src.copy(
            id = UUID.randomUUID().toString(),
            name = "${src.name} Copy".take(40),
            updatedAt = System.currentTimeMillis()
        )
        folderDao.upsert(FolderEntity.fromDomain(copy, M3BackupCodec::encodePackageList))
        return copy
    }

    suspend fun deleteFolder(id: String) {
        val src = getById(id)
        if (src != null) {
            val snap = M3BackupCodec.encodeFolderSnapshot(src)
            widgetBindingDao.getAllOnce()
                .filter { it.folderId == id && it.configSnapshotJson.isBlank() }
                .forEach { b ->
                    widgetBindingDao.upsert(b.copy(configSnapshotJson = snap))
                }
        }
        folderDao.deleteById(id)
    }

    suspend fun bindInstance(appWidgetId: Int, folderId: String, providerKey: String) {
        val folder = getById(folderId)
        val snap = folder?.let { M3BackupCodec.encodeFolderSnapshot(it) } ?: ""
        widgetBindingDao.upsert(
            WidgetBindingEntity(
                appWidgetId = appWidgetId,
                savedWidgetId = "",
                providerKey = providerKey,
                configSnapshotJson = snap,
                updatedAt = System.currentTimeMillis(),
                folderId = folderId
            )
        )
    }

    suspend fun resolveForInstance(appWidgetId: Int, fallbackFolderId: String? = null): FolderConfig? {
        if (appWidgetId > 0) {
            val binding = widgetBindingDao.getByAppWidgetId(appWidgetId)
            if (binding != null && binding.folderId.isNotBlank()) {
                val live = getById(binding.folderId)
                if (live != null) return live
                val snap = M3BackupCodec.decodeFolderSnapshot(binding.configSnapshotJson)
                if (snap != null) return snap
            }
        }
        if (!fallbackFolderId.isNullOrBlank()) {
            getById(fallbackFolderId)?.let { return it }
        }
        return getAllOnce().firstOrNull()
    }

    suspend fun removeUnavailablePackages(folderId: String, unavailablePackages: Set<String>): FolderConfig? {
        val current = getById(folderId) ?: return null
        val updated = current.copy(packageNames = current.packageNames.filterNot { it in unavailablePackages })
        return saveFolder(updated)
    }

    suspend fun importAll(folders: List<FolderConfig>) {
        folders.forEach { f ->
            folderDao.upsert(FolderEntity.fromDomain(f, M3BackupCodec::encodePackageList))
        }
    }
}
