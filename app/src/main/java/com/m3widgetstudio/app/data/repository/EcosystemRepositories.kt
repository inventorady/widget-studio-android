package com.m3widgetstudio.app.data.repository

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.local.db.ColorThemeDao
import com.m3widgetstudio.app.data.local.db.ColorThemeEntity
import com.m3widgetstudio.app.data.local.db.CountdownDao
import com.m3widgetstudio.app.data.local.db.CountdownEntity
import com.m3widgetstudio.app.data.local.db.CustomTemplateEntity
import com.m3widgetstudio.app.data.local.db.TemplateDao
import com.m3widgetstudio.app.data.local.db.TodoDao
import com.m3widgetstudio.app.data.local.db.TodoListEntity
import com.m3widgetstudio.app.data.local.db.TodoTaskEntity
import com.m3widgetstudio.app.data.local.db.WaterIntakeDao
import com.m3widgetstudio.app.data.local.db.WaterIntakeEntity
import com.m3widgetstudio.app.domain.model.BackgroundStyle
import com.m3widgetstudio.app.domain.model.CountdownItem
import com.m3widgetstudio.app.domain.model.CustomColorTheme
import com.m3widgetstudio.app.domain.model.CustomTemplateItem
import com.m3widgetstudio.app.domain.model.TemplateCategory
import com.m3widgetstudio.app.domain.model.TodoList
import com.m3widgetstudio.app.domain.model.TodoTask
import com.m3widgetstudio.app.domain.model.WaterIntakeEntry
import com.m3widgetstudio.app.domain.model.WidgetAnimationStyle
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDesignStyle
import com.m3widgetstudio.app.domain.model.WidgetFontFamilyOption
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TodoRepository(private val dao: TodoDao) {
    @Volatile
    private var hasSeeded = false

    fun resetSeedState() { hasSeeded = false }

    val listsFlow: Flow<List<TodoList>> = dao.observeLists().map { l -> l.map { it.toDomain() } }
    val allTasksFlow: Flow<List<TodoTask>> = dao.observeAllTasks().map { l -> l.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        if (hasSeeded) return
        if (dao.listCount() > 0) {
            hasSeeded = true
            return
        }
        val now = System.currentTimeMillis()
        dao.upsertList(TodoListEntity("list-default", "Daily Focus", now))
        dao.upsertList(TodoListEntity("list-work", "Work", now + 1))
        dao.upsertTasks(
            listOf(
                TodoTaskEntity("task-1", "list-default", "Review today's schedule", false, now, now),
                TodoTaskEntity("task-2", "list-default", "Finish deep focus block", false, now, now - 100),
                TodoTaskEntity("task-3", "list-work", "Check team messages", false, now, now - 200)
            )
        )
        hasSeeded = true
    }

    suspend fun getListsOnce(): List<TodoList> = dao.getListsOnce().map { it.toDomain() }
    suspend fun getAllTasksOnce(): List<TodoTask> = dao.getAllTasksOnce().map { it.toDomain() }

    suspend fun addList(name: String): TodoList? {
        val clean = name.trim().take(36)
        if (clean.isEmpty()) return null
        val list = TodoList(id = UUID.randomUUID().toString(), name = clean)
        dao.upsertList(TodoListEntity.fromDomain(list))
        return list
    }

    suspend fun addTask(listId: String, title: String): TodoTask? {
        val clean = title.trim().take(80)
        if (clean.isEmpty()) return null
        val t = TodoTask(id = UUID.randomUUID().toString(), listId = listId.ifBlank { "list-default" }, title = clean)
        dao.upsertTask(TodoTaskEntity.fromDomain(t))
        return t
    }

    suspend fun editTask(taskId: String, newTitle: String) {
        val existing = dao.getTaskById(taskId) ?: return
        val clean = newTitle.trim().take(80)
        if (clean.isEmpty()) return
        dao.upsertTask(existing.copy(title = clean, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleTask(taskId: String) {
        val existing = dao.getTaskById(taskId) ?: return
        dao.upsertTask(existing.copy(isCompleted = !existing.isCompleted, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteTask(taskId: String) = dao.deleteTask(taskId)

    suspend fun deleteList(listId: String) {
        if (listId == "list-default") return
        dao.deleteTasksByList(listId)
        dao.deleteList(listId)
    }
}

class WaterRepository(private val dao: WaterIntakeDao) {
    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun observeToday(): Flow<WaterIntakeEntry> {
        val key = todayKey()
        return dao.observeByDate(key).map { it?.toDomain() ?: WaterIntakeEntry(dateKey = key) }
    }

    val historyFlow: Flow<List<WaterIntakeEntry>> = dao.observeHistory().map { list -> list.map { it.toDomain() } }

    suspend fun getTodayOnce(): WaterIntakeEntry {
        val key = todayKey()
        return dao.getByDateOnce(key)?.toDomain() ?: carryForwardConfig(key)
    }

    private suspend fun carryForwardConfig(key: String): WaterIntakeEntry {
        val prev = dao.getHistoryOnce().firstOrNull()
        return WaterIntakeEntry(dateKey = key, totalMl = 0, goalMl = prev?.goalMl ?: 2000, unit = prev?.unit ?: "ml")
    }

    suspend fun addWater(deltaMl: Int): WaterIntakeEntry {
        val cur = getTodayOnce()
        val updated = cur.copy(
            totalMl = (cur.totalMl + deltaMl).coerceIn(0, 10_000),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsert(WaterIntakeEntity.fromDomain(updated))
        return updated
    }

    suspend fun updateGoalAndUnit(goalMl: Int, unit: String): WaterIntakeEntry {
        val cur = getTodayOnce()
        val updated = cur.copy(
            goalMl = goalMl.coerceIn(500, 6000),
            unit = if (unit.equals("oz", true)) "oz" else "ml",
            updatedAt = System.currentTimeMillis()
        )
        dao.upsert(WaterIntakeEntity.fromDomain(updated))
        return updated
    }

    suspend fun resetToday(): WaterIntakeEntry {
        val cur = getTodayOnce()
        val reset = cur.copy(totalMl = 0, updatedAt = System.currentTimeMillis())
        dao.upsert(WaterIntakeEntity.fromDomain(reset))
        return reset
    }
}

class CountdownRepository(private val dao: CountdownDao) {
    @Volatile
    private var hasSeeded = false
    fun resetSeedState() { hasSeeded = false }

    val allFlow: Flow<List<CountdownItem>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        if (hasSeeded) return
        if (dao.count() > 0) {
            hasSeeded = true
            return
        }
        val dayMs = 86_400_000L
        val now = System.currentTimeMillis()
        dao.upsert(CountdownEntity("cd-1", "Weekend Break", now + 3 * dayMs, "#D0BCFF", now))
        dao.upsert(CountdownEntity("cd-2", "Project Launch", now + 14 * dayMs, "#7DD3FC", now + 1))
        hasSeeded = true
    }

    suspend fun getAllOnce(): List<CountdownItem> = dao.getAllOnce().map { it.toDomain() }

    suspend fun addOrUpdate(item: CountdownItem): CountdownItem {
        val clean = item.copy(title = item.title.trim().ifBlank { "Countdown" }.take(40))
        dao.upsert(CountdownEntity.fromDomain(clean))
        return clean
    }

    suspend fun delete(id: String) = dao.deleteById(id)
}

class TemplateGalleryRepository(private val dao: TemplateDao) {
    @Volatile
    private var hasSeeded = false
    fun resetSeedState() { hasSeeded = false }

    val allTemplatesFlow: Flow<List<CustomTemplateItem>> =
        dao.observeAll().map { list -> list.mapNotNull { it.toDomain(M3BackupCodec::decodeSnapshot) } }

    suspend fun ensureSeeded() {
        if (hasSeeded) return
        if (dao.count() > 0) {
            hasSeeded = true
            return
        }
        val now = System.currentTimeMillis()
        val starters = listOf(
            builtIn("tpl-min-1", "Pure Matte Pill", "Ultra-clean single-line clock pill", TemplateCategory.MINIMAL,
                WidgetConfig(category = WidgetCategory.DIGITAL_MINIMAL, shapeStyle = WidgetShapeStyle.PILL, useMaterialYouDynamic = false, backgroundColorHex = "#1E1F24", textColorHex = "#F4F5F8", accentColorHex = "#CBD5E1"), now),
            builtIn("tpl-min-2", "Airy Minimal Date", "Clean weekday & date badge with translucent surface", TemplateCategory.MINIMAL,
                WidgetConfig(category = WidgetCategory.DATE_PILL, backgroundStyle = BackgroundStyle.TRANSPARENT, opacity = 0.45f, useMaterialYouDynamic = false, backgroundColorHex = "#181A20", textColorHex = "#FFFFFF", accentColorHex = "#E2E8F0"), now),
            builtIn("tpl-aes-1", "Blossom Petal Clock", "Scalloped pastel M3 petal dial", TemplateCategory.AESTHETIC,
                WidgetConfig(category = WidgetCategory.ANALOG_PETAL, shapeStyle = WidgetShapeStyle.PETAL, useMaterialYouDynamic = false, backgroundColorHex = "#2E1E2B", textColorHex = "#FCE7F3", accentColorHex = "#F9A8D4"), now),
            builtIn("tpl-aes-2", "Frosted Silk Weather", "Soft gradient weather & hourly card", TemplateCategory.AESTHETIC,
                WidgetConfig(category = WidgetCategory.WEATHER_FORECAST, backgroundStyle = BackgroundStyle.FROSTED_TONAL, useTonalGradient = true, wallpaperPaletteId = "m3_lavender"), now),
            builtIn("tpl-prod-1", "Interactive Focus Tasks", "Home-screen checkable multi-list To-Do card", TemplateCategory.PRODUCTIVITY,
                WidgetConfig(category = WidgetCategory.TODO_LIST, shapeStyle = WidgetShapeStyle.SQUIRCLE, wallpaperPaletteId = "m3_ocean"), now),
            builtIn("tpl-prod-2", "Deep Focus Pomodoro", "High-contrast session & break timer badge", TemplateCategory.PRODUCTIVITY,
                WidgetConfig(category = WidgetCategory.FOCUS_TIMER, shapeStyle = WidgetShapeStyle.CIRCLE, useMaterialYouDynamic = false, backgroundColorHex = "#16262E", textColorHex = "#ECFEFF", accentColorHex = "#22D3EE"), now),
            builtIn("tpl-neon-1", "Cyber Split Clock", "High-contrast AMOLED cyber cyan split timepiece", TemplateCategory.NEON,
                WidgetConfig(category = WidgetCategory.DIGITAL_EXPRESSIVE, useMaterialYouDynamic = false, backgroundColorHex = "#090A0F", textColorHex = "#F8FAFC", accentColorHex = "#22D3EE", borderWidthDp = 1.6f, borderColorHex = "#22D3EE"), now),
            builtIn("tpl-neon-2", "Electric Audio Battery", "AMOLED Bluetooth & Phone battery ring card", TemplateCategory.NEON,
                WidgetConfig(category = WidgetCategory.BLUETOOTH_BATTERY, useMaterialYouDynamic = false, backgroundColorHex = "#0B0C12", textColorHex = "#E2E8F0", accentColorHex = "#A855F7", borderWidthDp = 1.5f, borderColorHex = "#A855F7"), now),
            builtIn("tpl-retro-1", "Dot-Matrix Horizon", "Mono geometric 24-dot retro clock", TemplateCategory.RETRO,
                WidgetConfig(category = WidgetCategory.ANALOG_DOT_MATRIX, shapeStyle = WidgetShapeStyle.SQUIRCLE, fontFamily = WidgetFontFamilyOption.MONO, useMaterialYouDynamic = false, backgroundColorHex = "#231F18", textColorHex = "#FEF3C7", accentColorHex = "#F59E0B"), now),
            builtIn("tpl-retro-2", "Editorial Serif Quote", "Classic amber-ink quote & fact card", TemplateCategory.RETRO,
                WidgetConfig(category = WidgetCategory.QUOTES_FACTS, fontFamily = WidgetFontFamilyOption.SERIF, useMaterialYouDynamic = false, backgroundColorHex = "#2B2118", textColorHex = "#FDE68A", accentColorHex = "#FBBF24"), now),
            builtIn("tpl-m3-1", "Adaptive Smart Hub", "OS Wallpaper dynamic routine & alert banner", TemplateCategory.MATERIAL_YOU,
                WidgetConfig(category = WidgetCategory.ADAPTIVE_ROUTINE, backgroundStyle = BackgroundStyle.GRADIENT, useTonalGradient = true, wallpaperPaletteId = "system_dynamic"), now),
            builtIn("tpl-m3-2", "Expressive Smart Stack", "Dynamic wallpaper multi-card widget stack", TemplateCategory.MATERIAL_YOU,
                WidgetConfig(category = WidgetCategory.SMART_STACK, backgroundStyle = BackgroundStyle.GRADIENT, useTonalGradient = true, wallpaperPaletteId = "m3_lavender"), now),
            builtIn("tpl-pro-1", "Executive Connectivity", "Live Wi-Fi/Cellular, battery & storage monitor", TemplateCategory.PROFESSIONAL,
                WidgetConfig(category = WidgetCategory.NETWORK_DASHBOARD, shapeStyle = WidgetShapeStyle.ROUNDED, useMaterialYouDynamic = false, backgroundColorHex = "#0F172A", textColorHex = "#F8FAFC", accentColorHex = "#38BDF8"), now),
            builtIn("tpl-pro-2", "Milestone Countdown", "Clean deadline countdown tracker", TemplateCategory.PROFESSIONAL,
                WidgetConfig(category = WidgetCategory.COUNTDOWN, shapeStyle = WidgetShapeStyle.ROUNDED, useMaterialYouDynamic = false, backgroundColorHex = "#18181B", textColorHex = "#FAFAFA", accentColorHex = "#A1A1AA"), now),
            builtIn("tpl-nat-1", "Botanical Habits", "Eucalyptus sage interactive habit checklist", TemplateCategory.NATURE,
                WidgetConfig(category = WidgetCategory.HABIT_NOTE, designStyle = WidgetDesignStyle.NATURE, backgroundStyle = BackgroundStyle.GRADIENT, useTonalGradient = true, wallpaperPaletteId = "m3_sage"), now),
            builtIn("tpl-nat-2", "Spring Hydration Ring", "Forest tonal daily water intake tracker", TemplateCategory.NATURE,
                WidgetConfig(category = WidgetCategory.WATER_TRACKER, designStyle = WidgetDesignStyle.LIQUID, shapeStyle = WidgetShapeStyle.CLOVER, wallpaperPaletteId = "m3_sage", animationStyle = WidgetAnimationStyle.LIQUID_WAVE), now),
            builtIn("tpl-glass-1", "Frosted Glass 3D Time", "Translucent Glassmorphism clock with specular rim", TemplateCategory.GLASS,
                WidgetConfig(category = WidgetCategory.DIGITAL_EXPRESSIVE, designStyle = WidgetDesignStyle.GLASSMORPHISM, backgroundStyle = BackgroundStyle.FROSTED_TONAL, opacity = 0.78f, borderWidthDp = 1.5f, borderColorHex = "#FFFFFF"), now),
            builtIn("tpl-3d-1", "Perspective 3D Analog", "Depth-shaded 3D rotating analog dial", TemplateCategory.THREE_D,
                WidgetConfig(category = WidgetCategory.ANALOG_3D, designStyle = WidgetDesignStyle.THREE_D, shadowIntensity = 0.85f, animationStyle = WidgetAnimationStyle.CARD_FLIP_3D), now),
            builtIn("tpl-lux-1", "Golden Luxury Dial", "Obsidian gold luxury rotating battery dial", TemplateCategory.LUXURY,
                WidgetConfig(category = WidgetCategory.BATTERY_ROTATING_DIAL, designStyle = WidgetDesignStyle.LUXURY, useMaterialYouDynamic = false, backgroundColorHex = "#14110B", textColorHex = "#FEFCE8", accentColorHex = "#F59E0B", borderColorHex = "#D97706", borderWidthDp = 1.8f), now),
            builtIn("tpl-amoled-1", "True AMOLED Pitch Flip", "Zero-glow pure #000000 battery-saving flip clock", TemplateCategory.AMOLED,
                WidgetConfig(category = WidgetCategory.DIGITAL_FLIP, designStyle = WidgetDesignStyle.AMOLED, useMaterialYouDynamic = false, backgroundColorHex = "#000000", textColorHex = "#FFFFFF", accentColorHex = "#CBD5E1", animationStyle = WidgetAnimationStyle.NUMBER_TICK), now),
            builtIn("tpl-grad-1", "Holographic World Clock", "Multi-color shifting world timezone deck", TemplateCategory.GRADIENT,
                WidgetConfig(category = WidgetCategory.WORLD_CLOCK, designStyle = WidgetDesignStyle.HOLOGRAPHIC, backgroundStyle = BackgroundStyle.GRADIENT, useTonalGradient = true, useMaterialYouDynamic = false, backgroundColorHex = "#1E1B4B", gradientStartHex = "#2E1065", gradientMidHex = "#1D4ED8", gradientEndHex = "#BE185D", animationStyle = WidgetAnimationStyle.GRADIENT_SHIFT), now)
        )
        dao.upsertAll(starters.map { CustomTemplateEntity.fromDomain(it, M3BackupCodec::encodeSnapshot) })
        hasSeeded = true
    }

    private fun builtIn(id: String, name: String, desc: String, cat: TemplateCategory, cfg: WidgetConfig, now: Long) =
        CustomTemplateItem(id = id, name = name, description = desc, templateCategory = cat, config = cfg.copy(name = name), isFavorite = false, isBuiltIn = true, updatedAt = now)

    suspend fun saveCustomTemplate(name: String, description: String, cat: TemplateCategory, config: WidgetConfig): CustomTemplateItem {
        val item = CustomTemplateItem(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { config.name }.take(40),
            description = description.trim().ifBlank { "${cat.label} custom style" }.take(100),
            templateCategory = cat,
            config = config.copy(id = UUID.randomUUID().toString(), name = name.trim().ifBlank { config.name }),
            isFavorite = false,
            isBuiltIn = false,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsert(CustomTemplateEntity.fromDomain(item, M3BackupCodec::encodeSnapshot))
        return item
    }

    suspend fun toggleFavorite(id: String) {
        val entity = dao.getById(id) ?: return
        dao.upsert(entity.copy(isFavorite = !entity.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteCustom(id: String) {
        val entity = dao.getById(id) ?: return
        if (!entity.isBuiltIn) dao.deleteById(id)
    }
}

class ColorThemeRepository(private val dao: ColorThemeDao) {
    val allThemesFlow: Flow<List<CustomColorTheme>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getAllOnce(): List<CustomColorTheme> = dao.getAllOnce().map { it.toDomain() }

    suspend fun saveFromConfig(name: String, config: WidgetConfig): CustomColorTheme {
        val clean = name.trim().ifBlank { "Custom Theme" }.take(40)
        val theme = CustomColorTheme(
            name = clean,
            backgroundColorHex = config.backgroundColorHex,
            primaryColorHex = config.primaryColorHex.ifBlank { config.accentColorHex },
            secondaryColorHex = config.secondaryColorHex.ifBlank { config.backgroundColorHex },
            accentColorHex = config.accentColorHex,
            textColorHex = config.textColorHex,
            iconColorHex = config.iconColorHex.ifBlank { config.accentColorHex },
            borderColorHex = config.borderColorHex.ifBlank { config.accentColorHex },
            gradientStartHex = config.gradientStartHex.ifBlank { config.backgroundColorHex },
            gradientMidHex = config.gradientMidHex,
            gradientEndHex = config.gradientEndHex,
            glowColorHex = config.glowColorHex.ifBlank { config.accentColorHex },
            opacity = config.opacity,
            shadowIntensity = config.shadowIntensity
        )
        dao.upsert(ColorThemeEntity.fromDomain(theme))
        return theme
    }

    suspend fun deleteTheme(id: String) = dao.deleteById(id)
}
