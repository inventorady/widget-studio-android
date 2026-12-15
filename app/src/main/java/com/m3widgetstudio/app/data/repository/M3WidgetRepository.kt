package com.m3widgetstudio.app.data.repository

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3BackupPayload
import com.m3widgetstudio.app.data.local.db.SavedWidgetDao
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.data.local.db.WidgetBindingDao
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.domain.model.WidgetAlignment
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetFontFamilyOption
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class M3WidgetRepository(
    private val savedWidgetDao: SavedWidgetDao,
    private val widgetBindingDao: WidgetBindingDao
) {
    val allWidgetsFlow: Flow<List<WidgetConfig>> =
        savedWidgetDao.observeAll().map { list -> list.map { it.toDomain() } }

    val recentWidgetsFlow: Flow<List<WidgetConfig>> =
        savedWidgetDao.observeRecent().map { list -> list.map { it.toDomain() } }

    val favoriteWidgetsFlow: Flow<List<WidgetConfig>> =
        savedWidgetDao.observeFavorites().map { list -> list.map { it.toDomain() } }

    @Volatile
    private var hasSeeded = false

    fun resetSeedState() {
        hasSeeded = false
    }

    val bindingsFlow: Flow<List<WidgetBindingEntity>> = widgetBindingDao.observeAll()

    suspend fun ensureSeeded() {
        if (hasSeeded) return
        if (savedWidgetDao.count() > 0) {
            hasSeeded = true
            return
        }
        val now = System.currentTimeMillis()
        val starters = listOf(
            WidgetConfig(
                name = "Material Expressive Clock",
                category = WidgetCategory.DIGITAL_EXPRESSIVE,
                wallpaperPaletteId = "m3_lavender",
                fontFamily = WidgetFontFamilyOption.ROUNDED_DISPLAY,
                isFavorite = true,
                isPreset = true,
                lastUsedAt = now,
                updatedAt = now
            ),
            WidgetConfig(
                name = "M3 Petal Analog Dial",
                category = WidgetCategory.ANALOG_PETAL,
                wallpaperPaletteId = "m3_sage",
                backgroundColorHex = "#1B3128",
                textColorHex = "#E6F4EA",
                accentColorHex = "#86EFAC",
                shapeStyle = WidgetShapeStyle.PETAL,
                alignment = WidgetAlignment.CENTER,
                widthCells = 2,
                heightCells = 2,
                isFavorite = true,
                isPreset = true,
                lastUsedAt = now - 1000,
                updatedAt = now - 1000
            ),
            WidgetConfig(
                name = "Sky Dynamic Weather",
                category = WidgetCategory.WEATHER_FORECAST,
                wallpaperPaletteId = "m3_ocean",
                backgroundColorHex = "#192A42",
                textColorHex = "#E8F1FF",
                accentColorHex = "#7DD3FC",
                widthCells = 4,
                heightCells = 2,
                isPreset = true,
                lastUsedAt = now - 2000,
                updatedAt = now - 2000
            ),
            WidgetConfig(
                name = "Orbital Battery Ring",
                category = WidgetCategory.BATTERY_RING,
                wallpaperPaletteId = "m3_lavender",
                shapeStyle = WidgetShapeStyle.CIRCLE,
                alignment = WidgetAlignment.CENTER,
                widthCells = 2,
                heightCells = 2,
                isFavorite = true,
                isPreset = true,
                lastUsedAt = now - 3000,
                updatedAt = now - 3000
            ),
            WidgetConfig(
                name = "M3 Expressive Search",
                category = WidgetCategory.SEARCH_BAR,
                wallpaperPaletteId = "m3_terracotta",
                backgroundColorHex = "#3D211F",
                textColorHex = "#FFEBE6",
                accentColorHex = "#FFB4AB",
                shapeStyle = WidgetShapeStyle.PILL,
                cornerRadiusDp = 36f,
                widthCells = 4,
                heightCells = 1,
                isPreset = true,
                lastUsedAt = now - 4000,
                updatedAt = now - 4000
            ),
            WidgetConfig(
                name = "Tonal Media Player",
                category = WidgetCategory.MUSIC_PLAYER,
                wallpaperPaletteId = "m3_ocean",
                backgroundColorHex = "#192A42",
                textColorHex = "#E8F1FF",
                accentColorHex = "#7DD3FC",
                shapeStyle = WidgetShapeStyle.SQUIRCLE,
                widthCells = 4,
                heightCells = 2,
                isPreset = true,
                lastUsedAt = now - 5000,
                updatedAt = now - 5000
            )
        )
        savedWidgetDao.upsertAll(starters.map { SavedWidgetEntity.fromDomain(it) })
        hasSeeded = true
    }

    suspend fun getById(id: String): WidgetConfig? = savedWidgetDao.getById(id)?.toDomain()

    suspend fun getAllOnce(): List<WidgetConfig> = savedWidgetDao.getAllOnce().map { it.toDomain() }

    suspend fun saveWidget(config: WidgetConfig): WidgetConfig {
        val now = System.currentTimeMillis()
        val updated = config.copy(updatedAt = now, lastUsedAt = now)
        savedWidgetDao.upsert(SavedWidgetEntity.fromDomain(updated))
        val snapshot = M3BackupCodec.encodeSnapshot(updated)
        widgetBindingDao.getBySavedWidgetId(updated.id).forEach { binding ->
            widgetBindingDao.upsert(binding.copy(configSnapshotJson = snapshot, updatedAt = now))
        }
        return updated
    }

    suspend fun duplicateWidget(id: String): WidgetConfig? {
        val src = savedWidgetDao.getById(id)?.toDomain() ?: return null
        val now = System.currentTimeMillis()
        val copy = src.copy(
            id = UUID.randomUUID().toString(),
            name = "${src.name} Copy",
            isPreset = false,
            lastUsedAt = now,
            updatedAt = now
        )
        savedWidgetDao.upsert(SavedWidgetEntity.fromDomain(copy))
        return copy
    }

    suspend fun toggleFavorite(id: String) {
        val src = savedWidgetDao.getById(id)?.toDomain() ?: return
        savedWidgetDao.upsert(SavedWidgetEntity.fromDomain(src.copy(isFavorite = !src.isFavorite, updatedAt = System.currentTimeMillis())))
    }

    suspend fun deleteWidget(id: String) {
        val src = savedWidgetDao.getById(id)?.toDomain()
        if (src != null) {
            val snap = M3BackupCodec.encodeSnapshot(src)
            widgetBindingDao.getBySavedWidgetId(id).forEach { binding ->
                if (binding.configSnapshotJson.isBlank()) {
                    widgetBindingDao.upsert(binding.copy(configSnapshotJson = snap))
                }
            }
        }
        savedWidgetDao.deleteById(id)
    }

    suspend fun bindInstance(appWidgetId: Int, savedWidgetId: String, providerKey: String) {
        val cfg = savedWidgetDao.getById(savedWidgetId)?.toDomain()
        val snap = cfg?.let { M3BackupCodec.encodeSnapshot(it) } ?: ""
        widgetBindingDao.upsert(
            WidgetBindingEntity(
                appWidgetId = appWidgetId,
                savedWidgetId = savedWidgetId,
                providerKey = providerKey,
                configSnapshotJson = snap,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resolveInstance(appWidgetId: Int): WidgetConfig? {
        if (appWidgetId <= 0) return null
        val binding = widgetBindingDao.getByAppWidgetId(appWidgetId) ?: return null
        val live = savedWidgetDao.getById(binding.savedWidgetId)?.toDomain()
        return live ?: M3BackupCodec.decodeSnapshot(binding.configSnapshotJson)
    }

    suspend fun saveForInstance(appWidgetId: Int, config: WidgetConfig): WidgetConfig {
        if (appWidgetId <= 0) return saveWidget(config)
        val now = System.currentTimeMillis()
        val existingBinding = widgetBindingDao.getByAppWidgetId(appWidgetId)
        val siblings = widgetBindingDao.getBySavedWidgetId(config.id)
        val sharedWithOthers = siblings.any { it.appWidgetId != appWidgetId }
        val needsDedicatedCopy = config.isPreset || sharedWithOthers

        val targetConfig = if (needsDedicatedCopy) {
            val baseName = config.name.replace(Regex("""\s*\(#\d+\)$"""), "").trim()
            config.copy(
                id = UUID.randomUUID().toString(),
                name = "$baseName (#$appWidgetId)",
                isPreset = false,
                lastUsedAt = now,
                updatedAt = now
            )
        } else {
            config.copy(isPreset = false, lastUsedAt = now, updatedAt = now)
        }

        savedWidgetDao.upsert(SavedWidgetEntity.fromDomain(targetConfig))
        val snapshot = M3BackupCodec.encodeSnapshot(targetConfig)
        widgetBindingDao.upsert(
            WidgetBindingEntity(
                appWidgetId = appWidgetId,
                savedWidgetId = targetConfig.id,
                providerKey = existingBinding?.providerKey ?: "Instance",
                configSnapshotJson = snapshot,
                updatedAt = now
            )
        )
        return targetConfig
    }

    suspend fun cleanupOrphanedBindings(activeAppWidgetIds: Set<Int>): Int {
        val all = widgetBindingDao.getAllOnce()
        var removed = 0
        all.forEach { binding ->
            if (binding.appWidgetId !in activeAppWidgetIds) {
                widgetBindingDao.deleteByAppWidgetId(binding.appWidgetId)
                removed++
            }
        }
        return removed
    }

    suspend fun unbindInstance(appWidgetId: Int) {
        widgetBindingDao.deleteByAppWidgetId(appWidgetId)
    }

    suspend fun importPayload(payload: M3BackupPayload) {
        if (payload.widgets.isNotEmpty()) {
            savedWidgetDao.upsertAll(payload.widgets.map { SavedWidgetEntity.fromDomain(it) })
        }
    }
}
