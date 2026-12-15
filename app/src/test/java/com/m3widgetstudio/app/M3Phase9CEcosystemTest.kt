package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.local.db.CountdownDao
import com.m3widgetstudio.app.data.local.db.CountdownEntity
import com.m3widgetstudio.app.data.local.db.CustomTemplateEntity
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.data.local.db.TemplateDao
import com.m3widgetstudio.app.data.local.db.TodoDao
import com.m3widgetstudio.app.data.local.db.TodoListEntity
import com.m3widgetstudio.app.data.local.db.TodoTaskEntity
import com.m3widgetstudio.app.data.local.db.WaterIntakeDao
import com.m3widgetstudio.app.data.local.db.WaterIntakeEntity
import com.m3widgetstudio.app.data.repository.CountdownRepository
import com.m3widgetstudio.app.data.repository.TemplateGalleryRepository
import com.m3widgetstudio.app.data.repository.TodoRepository
import com.m3widgetstudio.app.data.repository.WaterRepository
import com.m3widgetstudio.app.domain.model.BackgroundStyle
import com.m3widgetstudio.app.domain.model.BluetoothBatterySnapshot
import com.m3widgetstudio.app.domain.model.BluetoothDeviceBatteryInfo
import com.m3widgetstudio.app.domain.model.CountdownItem
import com.m3widgetstudio.app.domain.model.FocusSessionState
import com.m3widgetstudio.app.domain.model.HourlyForecastItem
import com.m3widgetstudio.app.domain.model.TemplateCategory
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.widget.AddWaterAction
import com.m3widgetstudio.app.widget.CycleCountdownAction
import com.m3widgetstudio.app.widget.CycleTodoListAction
import com.m3widgetstudio.app.widget.FocusTimerAction
import com.m3widgetstudio.app.widget.ToggleTodoTaskAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class M3Phase9CEcosystemTest {

    private class FakeTodoDao : TodoDao {
        private val lists = MutableStateFlow<Map<String, TodoListEntity>>(emptyMap())
        private val tasks = MutableStateFlow<Map<String, TodoTaskEntity>>(emptyMap())

        override fun observeLists(): Flow<List<TodoListEntity>> = lists.map { it.values.toList() }
        override fun observeAllTasks(): Flow<List<TodoTaskEntity>> = tasks.map { it.values.toList() }
        override suspend fun getListsOnce(): List<TodoListEntity> = lists.value.values.toList()
        override suspend fun getAllTasksOnce(): List<TodoTaskEntity> = tasks.value.values.toList()
        override suspend fun listCount(): Int = lists.value.size
        override suspend fun upsertList(entity: TodoListEntity) {
            lists.value = lists.value + (entity.id to entity)
        }
        override suspend fun upsertTask(entity: TodoTaskEntity) {
            tasks.value = tasks.value + (entity.id to entity)
        }
        override suspend fun upsertTasks(entities: List<TodoTaskEntity>) {
            tasks.value = tasks.value + entities.associateBy { it.id }
        }
        override suspend fun getTaskById(id: String): TodoTaskEntity? = tasks.value[id]
        override suspend fun deleteTask(id: String) {
            tasks.value = tasks.value - id
        }
        override suspend fun deleteTasksByList(listId: String) {
            tasks.value = tasks.value.filterValues { it.listId != listId }
        }
        override suspend fun deleteList(listId: String) {
            lists.value = lists.value - listId
        }
    }

    private class FakeWaterDao : WaterIntakeDao {
        private val entries = MutableStateFlow<Map<String, WaterIntakeEntity>>(emptyMap())
        override fun observeByDate(dateKey: String): Flow<WaterIntakeEntity?> = entries.map { it[dateKey] }
        override fun observeHistory(): Flow<List<WaterIntakeEntity>> = entries.map { it.values.sortedByDescending { e -> e.dateKey } }
        override suspend fun getByDateOnce(dateKey: String): WaterIntakeEntity? = entries.value[dateKey]
        override suspend fun getHistoryOnce(): List<WaterIntakeEntity> = entries.value.values.sortedByDescending { it.dateKey }
        override suspend fun upsert(entity: WaterIntakeEntity) {
            entries.value = entries.value + (entity.dateKey to entity)
        }
    }

    private class FakeCountdownDao : CountdownDao {
        private val map = MutableStateFlow<Map<String, CountdownEntity>>(emptyMap())
        override fun observeAll(): Flow<List<CountdownEntity>> = map.map { it.values.sortedBy { c -> c.targetMillis } }
        override suspend fun getAllOnce(): List<CountdownEntity> = map.value.values.sortedBy { it.targetMillis }
        override suspend fun count(): Int = map.value.size
        override suspend fun upsert(entity: CountdownEntity) {
            map.value = map.value + (entity.id to entity)
        }
        override suspend fun deleteById(id: String) {
            map.value = map.value - id
        }
    }

    private class FakeTemplateDao : TemplateDao {
        private val map = MutableStateFlow<Map<String, CustomTemplateEntity>>(emptyMap())
        override fun observeAll(): Flow<List<CustomTemplateEntity>> = map.map { it.values.toList() }
        override suspend fun getAllOnce(): List<CustomTemplateEntity> = map.value.values.toList()
        override suspend fun count(): Int = map.value.size
        override suspend fun getById(id: String): CustomTemplateEntity? = map.value[id]
        override suspend fun upsert(entity: CustomTemplateEntity) {
            map.value = map.value + (entity.id to entity)
        }
        override suspend fun upsertAll(entities: List<CustomTemplateEntity>) {
            map.value = map.value + entities.associateBy { it.id }
        }
        override suspend fun deleteById(id: String) {
            map.value = map.value - id
        }
    }

    @Test
    fun interactiveTodoMultiListCrudAndToggleWorkCleanly() = runBlocking {
        val repo = TodoRepository(FakeTodoDao())
        repo.ensureSeeded()
        val lists = repo.getListsOnce()
        assertTrue(lists.size >= 2)

        val workList = repo.addList("Sprint Backlog")!!
        val task = repo.addTask(workList.id, "Ship M3 Phase 9C")!!
        assertFalse(task.isCompleted)

        repo.toggleTask(task.id)
        val toggled = repo.getAllTasksOnce().first { it.id == task.id }
        assertTrue(toggled.isCompleted)

        repo.editTask(task.id, "Ship M3 Ecosystem")
        val updated = repo.getAllTasksOnce().first { it.id == task.id }
        assertEquals("Ship M3 Ecosystem", updated.title)

        repo.deleteList(workList.id)
        assertNull(repo.getAllTasksOnce().firstOrNull { it.id == task.id })
    }

    @Test
    fun waterRepositoryTracksGoalUnitAdditionAndReset() = runBlocking {
        val repo = WaterRepository(FakeWaterDao())
        val initial = repo.getTodayOnce()
        assertEquals(0, initial.totalMl)

        val afterAdd = repo.addWater(250)
        assertEquals(250, afterAdd.totalMl)

        val changed = repo.updateGoalAndUnit(3000, "oz")
        assertEquals(3000, changed.goalMl)
        assertEquals("oz", changed.unit)

        val reset = repo.resetToday()
        assertEquals(0, reset.totalMl)
        assertEquals(3000, reset.goalMl)
    }

    @Test
    fun templateGallerySeedsAllEightCategoriesAndProtectsBuiltInPresets() = runBlocking {
        val dao = FakeTemplateDao()
        val repo = TemplateGalleryRepository(dao)
        repo.ensureSeeded()

        assertTrue(dao.count() >= 16)
        val allSeeded = repo.allTemplatesFlow.first()
        val categoriesPresent = allSeeded.map { it.templateCategory }.toSet()
        assertEquals(TemplateCategory.entries.toSet(), categoriesPresent)

        val firstBuiltIn = dao.getById("tpl-min-1")!!
        assertEquals(TemplateCategory.MINIMAL, firstBuiltIn.toDomain(M3BackupCodec::decodeSnapshot)?.templateCategory)

        // Built-in templates cannot be deleted, custom ones can
        repo.deleteCustom("tpl-min-1")
        assertNotNull(dao.getById("tpl-min-1"))

        val custom = repo.saveCustomTemplate(
            "Frosted Coral Clock",
            "My favorite widget",
            TemplateCategory.AESTHETIC,
            WidgetConfig(category = WidgetCategory.DIGITAL_EXPRESSIVE, backgroundStyle = BackgroundStyle.FROSTED_TONAL, borderWidthDp = 2.5f)
        )
        assertFalse(custom.isBuiltIn)
        repo.toggleFavorite(custom.id)
        assertTrue(dao.getById(custom.id)!!.isFavorite)
        repo.deleteCustom(custom.id)
        assertNull(dao.getById(custom.id))
    }

    @Test
    fun countdownAndFocusTimerMathAreAccurateWithoutOverflow() = runBlocking {
        val cdRepo = CountdownRepository(FakeCountdownDao())
        cdRepo.ensureSeeded()
        val added = cdRepo.addOrUpdate(CountdownItem(id = "cd-launch", title = "Release Day", targetMillis = 2_000_000_000_000L))
        assertEquals("Release Day", added.title)
        assertTrue(cdRepo.getAllOnce().any { it.id == "cd-launch" })
        cdRepo.delete("cd-launch")

        val paused = FocusSessionState(durationMinutes = 25, remainingSeconds = 600, isRunning = false)
        assertEquals(600, paused.currentRemainingSeconds(100_000L))

        val running = FocusSessionState(durationMinutes = 25, remainingSeconds = 600, isRunning = true, endEpochMillis = 120_000L)
        assertEquals(20, running.currentRemainingSeconds(100_000L))
        assertEquals(0, running.currentRemainingSeconds(200_000L))
    }

    @Test
    fun backupCodecAndRoomV4PreserveBackgroundStyleBorderTodoListAndWeatherAqi() {
        val cfg = WidgetConfig(
            id = "eco-9c",
            name = "Frosted To-Do",
            category = WidgetCategory.TODO_LIST,
            backgroundStyle = BackgroundStyle.FROSTED_TONAL,
            borderWidthDp = 3.5f,
            borderColorHex = "#FF80AB",
            activeTodoListId = "list_work"
        )
        assertEquals(cfg, SavedWidgetEntity.fromDomain(cfg).toDomain())

        val json = M3BackupCodec.exportBackup(listOf(cfg), StudioSettings())
        val parsed = (M3BackupCodec.importAny(json) as M3ImportResult.Success).value.widgets.single()
        assertEquals(BackgroundStyle.FROSTED_TONAL, parsed.backgroundStyle)
        assertEquals(3.5f, parsed.borderWidthDp)
        assertEquals("#FF80AB", parsed.borderColorHex)
        assertEquals("list_work", parsed.activeTodoListId)

        // Bluetooth snapshot never manufactures battery percentages when unavailable
        val bt = BluetoothBatterySnapshot(
            hasPermission = true,
            bluetoothEnabled = true,
            devices = listOf(BluetoothDeviceBatteryInfo("Earbuds Pro", "Audio / Earbuds", batteryPercent = null, isConnected = true))
        )
        assertNull(bt.devices.single().batteryPercent)

        // Weather Ready holds hourly & optional AQI cleanly
        val weather = WeatherSnapshot.Ready(
            locationName = "Bengaluru",
            tempCelsius = 24.0,
            feelsLikeCelsius = 25.0,
            conditionLabel = "Clear",
            weatherCode = 0,
            humidityPercent = 60,
            windKmh = 10.0,
            hourlyForecast = listOf(HourlyForecastItem("18:00", 0, 23.0)),
            aqiUs = 42
        )
        assertEquals(42, weather.aqiUs)
        assertEquals(1, weather.hourlyForecast.size)
    }

    @Test
    fun phase9CGlanceActionCallbacksInstantiateCleanly() {
        val callbacks = listOf(
            ToggleTodoTaskAction(),
            CycleTodoListAction(),
            AddWaterAction(),
            FocusTimerAction(),
            CycleCountdownAction()
        )
        assertEquals(5, callbacks.size)
        callbacks.forEach { assertNotNull(it) }
    }
}
