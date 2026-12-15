package com.m3widgetstudio.app.ui

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.FeedbackRecord
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.data.system.QuotesAndGameEngine
import com.m3widgetstudio.app.domain.model.AppLanguageOption
import com.m3widgetstudio.app.domain.model.AppThemeMode
import com.m3widgetstudio.app.domain.model.BatterySnapshot
import com.m3widgetstudio.app.domain.model.BluetoothBatterySnapshot
import com.m3widgetstudio.app.domain.model.CalendarSnapshot
import com.m3widgetstudio.app.domain.model.ColorPalettePreset
import com.m3widgetstudio.app.domain.model.CompassSnapshot
import com.m3widgetstudio.app.domain.model.CountdownItem
import com.m3widgetstudio.app.domain.model.CustomColorTheme
import com.m3widgetstudio.app.domain.model.CustomTemplateItem
import com.m3widgetstudio.app.domain.model.DeviceTelemetrySnapshot
import com.m3widgetstudio.app.domain.model.FeedbackCategory
import com.m3widgetstudio.app.domain.model.FocusSessionState
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.HabitNoteItem
import com.m3widgetstudio.app.domain.model.InstalledAppInfo
import com.m3widgetstudio.app.domain.model.LiveSystemSnapshot
import com.m3widgetstudio.app.domain.model.LocationSnapshot
import com.m3widgetstudio.app.domain.model.MediaSnapshot
import com.m3widgetstudio.app.domain.model.NetworkSnapshot
import com.m3widgetstudio.app.domain.model.PedometerSnapshot
import com.m3widgetstudio.app.domain.model.ScreenTimeSnapshot
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.TemplateCategory
import com.m3widgetstudio.app.domain.model.TicTacToeState
import com.m3widgetstudio.app.domain.model.TodoList
import com.m3widgetstudio.app.domain.model.TodoTask
import com.m3widgetstudio.app.domain.model.WaterIntakeEntry
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.widget.WidgetUpdateCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class M3UiState(
    val settings: StudioSettings = StudioSettings(),
    val allWidgets: List<WidgetConfig> = emptyList(),
    val recentWidgets: List<WidgetConfig> = emptyList(),
    val favoriteWidgets: List<WidgetConfig> = emptyList(),
    val bindings: List<WidgetBindingEntity> = emptyList(),
    val live: LiveSystemSnapshot = LiveSystemSnapshot(),
    val feedbackHistory: List<FeedbackRecord> = emptyList(),
    val bannerMessage: String? = null,
    val folders: List<FolderConfig> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val templates: List<CustomTemplateItem> = emptyList(),
    val colorThemes: List<CustomColorTheme> = emptyList()
)

private data class EcosystemSnapshotSlice(
    val todoLists: List<TodoList> = emptyList(),
    val todoTasks: List<TodoTask> = emptyList(),
    val waterIntake: WaterIntakeEntry = WaterIntakeEntry(dateKey = ""),
    val waterHistory: List<WaterIntakeEntry> = emptyList(),
    val countdowns: List<CountdownItem> = emptyList(),
    val focusSession: FocusSessionState = FocusSessionState(),
    val templates: List<CustomTemplateItem> = emptyList(),
    val bluetoothBattery: BluetoothBatterySnapshot = BluetoothBatterySnapshot(),
    val colorThemes: List<CustomColorTheme> = emptyList()
)

class M3StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as M3WidgetStudioApp
    private val c = app.container

    private val batteryFlow = MutableStateFlow(BatterySnapshot())
    private val calendarFlow = MutableStateFlow(CalendarSnapshot())
    private val mediaFlow = MutableStateFlow(MediaSnapshot())
    private val deviceFlow = MutableStateFlow(DeviceTelemetrySnapshot())
    private val screenTimeFlow = MutableStateFlow(ScreenTimeSnapshot())
    private val pedometerFlow = MutableStateFlow(PedometerSnapshot())
    private val locationFlow = MutableStateFlow(LocationSnapshot())
    private val networkFlow = MutableStateFlow(NetworkSnapshot())
    private val bluetoothBatteryFlow = MutableStateFlow(BluetoothBatterySnapshot())
    private val weatherOverrideFlow = MutableStateFlow<WeatherSnapshot?>(null)
    private val bannerFlow = MutableStateFlow<String?>(null)
    private val isForegroundFlow = MutableStateFlow(true)
    private val installedAppsFlow = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val todoBundleFlow = combine(
        c.todoRepository.listsFlow,
        c.todoRepository.allTasksFlow,
        c.waterRepository.observeToday(),
        c.waterRepository.historyFlow,
        c.colorThemeRepository.allThemesFlow
    ) { lists, tasks, water, history, themes ->
        listOf(lists, tasks, water, history, themes)
    }
    private val ecosystemFlow: Flow<EcosystemSnapshotSlice> = combine(
        todoBundleFlow,
        c.countdownRepository.allFlow,
        c.preferences.focusSessionFlow,
        c.templateRepository.allTemplatesFlow,
        bluetoothBatteryFlow
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val todoArr = arr[0] as List<Any>
        @Suppress("UNCHECKED_CAST")
        val todoLists = todoArr[0] as List<TodoList>
        @Suppress("UNCHECKED_CAST")
        val todoTasks = todoArr[1] as List<TodoTask>
        val water = todoArr[2] as WaterIntakeEntry
        @Suppress("UNCHECKED_CAST")
        val history = todoArr[3] as List<WaterIntakeEntry>
        @Suppress("UNCHECKED_CAST")
        val themes = todoArr[4] as List<CustomColorTheme>
        @Suppress("UNCHECKED_CAST")
        val countdowns = arr[1] as List<CountdownItem>
        val focus = arr[2] as FocusSessionState
        @Suppress("UNCHECKED_CAST")
        val templates = arr[3] as List<CustomTemplateItem>
        val bt = arr[4] as BluetoothBatterySnapshot
        EcosystemSnapshotSlice(
            todoLists = todoLists,
            todoTasks = todoTasks,
            waterIntake = water,
            waterHistory = history,
            countdowns = countdowns,
            focusSession = focus,
            templates = templates,
            bluetoothBattery = bt,
            colorThemes = themes
        )
    }
    private val nextGenExtraFlow = combine(
        networkFlow,
        c.habitNoteRepository.allItemsFlow,
        ecosystemFlow
    ) { net, habits, eco -> Triple(net, habits, eco) }
    private val folderStateFlow = combine(c.folderRepository.allFoldersFlow, installedAppsFlow, nextGenExtraFlow) { folders, apps, extras ->
        Triple(folders, apps, extras)
    }

    val compassFlow: Flow<CompassSnapshot> = c.compassProvider.observe()

    private val telemetryFlow = combine(
        batteryFlow,
        calendarFlow,
        mediaFlow,
        deviceFlow,
        screenTimeFlow,
        pedometerFlow,
        locationFlow,
        weatherOverrideFlow,
        c.preferences.cachedWeatherFlow,
        c.preferences.ticTacToeFlow
    ) { args ->
        val battery = args[0] as BatterySnapshot
        val calendar = args[1] as CalendarSnapshot
        val media = args[2] as MediaSnapshot
        val device = args[3] as DeviceTelemetrySnapshot
        val st = args[4] as ScreenTimeSnapshot
        val pedo = args[5] as PedometerSnapshot
        val loc = args[6] as LocationSnapshot
        val wOver = args[7] as WeatherSnapshot?
        val wCached = args[8] as WeatherSnapshot
        val ttt = args[9] as TicTacToeState
        LiveSystemSnapshot(
            battery = battery,
            weather = wOver ?: wCached,
            calendar = calendar,
            media = media,
            device = device,
            screenTime = st,
            pedometer = pedo,
            compass = c.compassProvider.latest,
            location = loc,
            ticTacToe = ttt
        )
    }

    val uiState: StateFlow<M3UiState> = combine(
        c.preferences.settingsFlow,
        c.widgetRepository.allWidgetsFlow,
        c.widgetRepository.recentWidgetsFlow,
        c.widgetRepository.favoriteWidgetsFlow,
        c.widgetRepository.bindingsFlow,
        telemetryFlow,
        c.preferences.feedbackHistoryFlow,
        bannerFlow,
        folderStateFlow
    ) { args ->
        val settings = args[0] as StudioSettings
        @Suppress("UNCHECKED_CAST")
        val allW = args[1] as List<WidgetConfig>
        @Suppress("UNCHECKED_CAST")
        val recW = args[2] as List<WidgetConfig>
        @Suppress("UNCHECKED_CAST")
        val favW = args[3] as List<WidgetConfig>
        @Suppress("UNCHECKED_CAST")
        val bindings = args[4] as List<WidgetBindingEntity>
        val rawLive = args[5] as LiveSystemSnapshot
        @Suppress("UNCHECKED_CAST")
        val fb = args[6] as List<FeedbackRecord>
        val banner = args[7] as String?
        @Suppress("UNCHECKED_CAST")
        val folderTriple = args[8] as Triple<List<FolderConfig>, List<InstalledAppInfo>, Triple<NetworkSnapshot, List<HabitNoteItem>, EcosystemSnapshotSlice>>
        val eco = folderTriple.third.third

        val qIdx = Math.floorMod(settings.quoteIndex, QuotesAndGameEngine.quotes.size)
        M3UiState(
            settings = settings,
            allWidgets = allW,
            recentWidgets = recW,
            favoriteWidgets = favW,
            bindings = bindings,
            live = rawLive.copy(
                quote = QuotesAndGameEngine.quotes[qIdx],
                network = folderTriple.third.first,
                habitNotes = folderTriple.third.second,
                stackPageIndex = settings.stackPageIndex,
                countdownIndex = settings.countdownIndex,
                bluetoothBattery = eco.bluetoothBattery,
                todoLists = eco.todoLists,
                todoTasks = eco.todoTasks,
                waterIntake = eco.waterIntake,
                waterHistory = eco.waterHistory,
                countdowns = eco.countdowns,
                focusSession = eco.focusSession
            ),
            feedbackHistory = fb,
            bannerMessage = banner,
            folders = folderTriple.first,
            installedApps = folderTriple.second,
            templates = eco.templates,
            colorThemes = eco.colorThemes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), M3UiState())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            c.widgetRepository.ensureSeeded()
            c.habitNoteRepository.ensureSeeded()
            c.todoRepository.ensureSeeded()
            c.countdownRepository.ensureSeeded()
            c.templateRepository.ensureSeeded()
            val apps = c.installedAppsProvider.getLaunchableApps()
            installedAppsFlow.value = apps
            c.folderRepository.ensureSeeded(apps.take(6).map { it.packageName })
        }
        viewModelScope.launch {
            while (true) {
                isForegroundFlow.first { it }
                refreshSignals()
                delay(15_000L)
            }
        }
    }

    fun setForegroundActive(active: Boolean) {
        isForegroundFlow.value = active
    }

    fun refreshSignals() {
        viewModelScope.launch(Dispatchers.IO) {
            batteryFlow.value = c.batteryProvider.getCurrent()
            calendarFlow.value = c.calendarProvider.getUpcomingEvents(3)
            mediaFlow.value = c.mediaProvider.getCurrentMedia()
            deviceFlow.value = c.deviceProvider.getTelemetry()
            screenTimeFlow.value = c.screenTimeProvider.getToday()
            pedometerFlow.value = c.pedometerProvider.readCurrentSteps()
            locationFlow.value = c.locationProvider.getCurrent()
            networkFlow.value = c.networkProvider.getCurrent()
            bluetoothBatteryFlow.value = c.bluetoothBatteryProvider.captureSnapshot()
        }
    }

    fun clearBanner() {
        bannerFlow.value = null
    }

    fun showBanner(message: String) {
        bannerFlow.value = message
    }

    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { c.preferences.setThemeMode(mode) }
    fun setDynamicColorEnabled(enabled: Boolean) = viewModelScope.launch { c.preferences.setDynamicColorEnabled(enabled) }
    fun setDefault24Hour(use24h: Boolean) = viewModelScope.launch {
        c.preferences.setDefaultUse24Hour(use24h)
        WidgetUpdateCoordinator.updateAll(app)
    }
    fun setDefaultCelsius(celsius: Boolean) = viewModelScope.launch {
        c.preferences.setDefaultUseCelsius(celsius)
        WidgetUpdateCoordinator.updateAll(app)
    }
    fun setWallpaperPalette(id: String) = viewModelScope.launch {
        c.preferences.setWallpaperPaletteId(id)
    }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch {
        c.preferences.setReducedMotion(enabled)
    }

    fun setLanguageOption(option: AppLanguageOption) = viewModelScope.launch {
        c.preferences.setLanguageOption(option)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val lm = app.getSystemService(android.app.LocaleManager::class.java)
            lm?.applicationLocales = if (option == AppLanguageOption.SYSTEM) {
                android.os.LocaleList.getEmptyLocaleList()
            } else {
                android.os.LocaleList.forLanguageTags(option.tag)
            }
        } else {
            val loc = if (option == AppLanguageOption.SYSTEM) java.util.Locale.getDefault() else java.util.Locale.forLanguageTag(option.tag)
            java.util.Locale.setDefault(loc)
        }
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Language updated to ${option.displayName}"
    }

    fun refreshWeather(city: String, useGps: Boolean) = viewModelScope.launch {
        c.preferences.setWeatherConfig(city, useGps)
        val cached = c.preferences.cachedWeatherFlow.first()
        if (cached !is WeatherSnapshot.Ready) weatherOverrideFlow.value = WeatherSnapshot.Loading
        val res = c.weatherService.fetchWeather(city, useGps)
        when (res) {
            is WeatherSnapshot.Ready -> {
                weatherOverrideFlow.value = res
                val cacheKey = when {
                    city.isNotBlank() -> city
                    useGps -> "__gps__"
                    else -> res.locationName
                }
                c.preferences.saveWeather(res, cityKey = cacheKey)
                WidgetUpdateCoordinator.updateAll(app)
                bannerFlow.value = "Weather updated for ${res.locationName}"
            }
            is WeatherSnapshot.Error -> {
                weatherOverrideFlow.value = if (cached is WeatherSnapshot.Ready) null else res
                bannerFlow.value = res.message
            }
            else -> weatherOverrideFlow.value = res
        }
    }

    fun handleMediaAction(cmd: String) = viewModelScope.launch {
        when (cmd) {
            "prev" -> c.mediaProvider.skipPrevious()
            "next" -> c.mediaProvider.skipNext()
            else -> c.mediaProvider.togglePlayPause()
        }
        delay(250L)
        mediaFlow.value = c.mediaProvider.getCurrentMedia()
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun nextQuote() = viewModelScope.launch {
        c.preferences.incrementQuoteIndex(QuotesAndGameEngine.quotes.size)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun ticTacToeMove(cellIdx: Int) = viewModelScope.launch {
        val current = c.preferences.ticTacToeFlow.first()
        val next = QuotesAndGameEngine.makeMove(current, cellIdx)
        c.preferences.updateTicTacToe(next)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun ticTacToeReset() = viewModelScope.launch {
        c.preferences.updateTicTacToe(TicTacToeState())
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun saveWidget(config: WidgetConfig, onDone: (WidgetConfig) -> Unit = {}) = viewModelScope.launch {
        val saved = c.widgetRepository.saveWidget(config)
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Saved \"${saved.name}\""
        onDone(saved)
    }

    fun saveWidgetForInstance(appWidgetId: Int, config: WidgetConfig, onDone: (WidgetConfig) -> Unit = {}) = viewModelScope.launch {
        val saved = c.widgetRepository.saveForInstance(appWidgetId, config)
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = if (appWidgetId > 0) {
            "Saved independent config \"${saved.name}\" for home widget #$appWidgetId"
        } else {
            "Saved \"${saved.name}\""
        }
        onDone(saved)
    }

    fun duplicateWidget(id: String) = viewModelScope.launch {
        val copy = c.widgetRepository.duplicateWidget(id)
        if (copy != null) bannerFlow.value = "Duplicated as ${copy.name}"
    }

    fun toggleFavorite(id: String) = viewModelScope.launch {
        c.widgetRepository.toggleFavorite(id)
    }

    fun deleteWidget(id: String) = viewModelScope.launch {
        c.widgetRepository.deleteWidget(id)
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Widget removed (pinned home instances stay safe)"
    }

    fun reassignInstance(appWidgetId: Int, savedWidgetId: String) = viewModelScope.launch {
        c.widgetRepository.bindInstance(appWidgetId, savedWidgetId, "Reassigned")
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Updated home screen widget #$appWidgetId"
    }

    fun requestPin(config: WidgetConfig): Boolean {
        val ok = WidgetUpdateCoordinator.requestPin(app, config)
        bannerFlow.value = if (ok) {
            "Confirm widget placement in your Android launcher"
        } else {
            "Direct pinning unavailable on this launcher — add via Home Widgets menu"
        }
        return ok
    }

    fun refreshAllHomeWidgets() = viewModelScope.launch {
        refreshSignals()
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "All home-screen widgets refreshed"
    }

    suspend fun exportBackupJson(): String {
        val widgets = c.widgetRepository.getAllOnce()
        val folders = c.folderRepository.getAllOnce()
        val settings = c.preferences.settingsFlow.first()
        return M3BackupCodec.exportBackup(widgets, settings, folders)
    }

    fun exportSingleWidgetJson(config: WidgetConfig): String = M3BackupCodec.exportWidget(config)

    fun importBackupJson(rawJson: String, restoreSettings: Boolean) = viewModelScope.launch {
        when (val res = M3BackupCodec.importAny(rawJson)) {
            is M3ImportResult.Error -> bannerFlow.value = res.message
            is M3ImportResult.Success -> {
                c.widgetRepository.importPayload(res.value)
                c.folderRepository.importAll(res.value.folders)
                if (restoreSettings && res.value.settings != null) {
                    c.preferences.restoreSettings(res.value.settings)
                }
                WidgetUpdateCoordinator.updateAll(app)
                bannerFlow.value = "Imported ${res.value.widgets.size} widget(s) & ${res.value.folders.size} folder(s)"
            }
        }
    }

    fun loadInstalledApps() = viewModelScope.launch(Dispatchers.IO) {
        installedAppsFlow.value = c.installedAppsProvider.getLaunchableApps()
    }

    fun saveFolder(config: FolderConfig, onDone: (FolderConfig) -> Unit = {}) = viewModelScope.launch {
        val saved = c.folderRepository.saveFolder(config)
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Folder \"${saved.name}\" saved"
        onDone(saved)
    }

    fun duplicateFolder(id: String) = viewModelScope.launch {
        val copy = c.folderRepository.duplicateFolder(id)
        if (copy != null) bannerFlow.value = "Duplicated folder as \"${copy.name}\""
    }

    fun deleteFolder(id: String) = viewModelScope.launch {
        c.folderRepository.deleteFolder(id)
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Folder removed"
    }

    fun pinFolder(folder: FolderConfig): Boolean {
        val ok = WidgetUpdateCoordinator.requestPinFolder(app, folder)
        bannerFlow.value = if (ok) {
            "Confirm folder placement in your Android launcher"
        } else {
            "Direct pinning unavailable — add 'M3 Studio • Interactive Folder' from Home Widgets menu"
        }
        return ok
    }

    fun dismissOnboarding() = viewModelScope.launch {
        c.preferences.setOnboardingDismissed(true)
    }

    fun shiftStackPage(delta: Int, pageCount: Int) = viewModelScope.launch {
        c.preferences.shiftStackPage(delta, pageCount)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun addHabitNote(title: String, isHabit: Boolean = true) = viewModelScope.launch {
        val added = c.habitNoteRepository.addItem(title, isHabit)
        if (added != null) {
            WidgetUpdateCoordinator.updateAll(app)
            bannerFlow.value = "Added \"${added.title}\""
        }
    }

    fun toggleHabit(id: String) = viewModelScope.launch {
        c.habitNoteRepository.toggleCompleted(id)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun deleteHabitNote(id: String) = viewModelScope.launch {
        c.habitNoteRepository.deleteItem(id)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun recordFeedback(category: FeedbackCategory, summary: String, method: String) = viewModelScope.launch {
        c.preferences.recordFeedback(category, summary, method)
    }

    fun clearAllLocalData() = viewModelScope.launch {
        withContext(Dispatchers.IO) { c.database.clearAllTables() }
        c.widgetRepository.resetSeedState()
        c.folderRepository.resetSeedState()
        c.habitNoteRepository.resetSeedState()
        c.todoRepository.resetSeedState()
        c.countdownRepository.resetSeedState()
        c.templateRepository.resetSeedState()
        c.preferences.clearAll()
        weatherOverrideFlow.value = WeatherSnapshot.Unconfigured
        refreshSignals()
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "All local widgets, cache, and preferences cleared"
    }

    // --- Phase 9C Ecosystem Controls ---
    fun addTodoList(name: String) = viewModelScope.launch {
        val list = c.todoRepository.addList(name)
        if (list != null) {
            WidgetUpdateCoordinator.updateAll(app)
            bannerFlow.value = "Created list \"${list.name}\""
        }
    }

    fun addTodoTask(listId: String, title: String) = viewModelScope.launch {
        val task = c.todoRepository.addTask(listId, title)
        if (task != null) {
            WidgetUpdateCoordinator.updateAll(app)
            bannerFlow.value = "Added task \"${task.title}\""
        }
    }

    fun editTodoTask(taskId: String, newTitle: String) = viewModelScope.launch {
        c.todoRepository.editTask(taskId, newTitle)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun toggleTodoTask(taskId: String) = viewModelScope.launch {
        c.todoRepository.toggleTask(taskId)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun deleteTodoTask(taskId: String) = viewModelScope.launch {
        c.todoRepository.deleteTask(taskId)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun deleteTodoList(listId: String) = viewModelScope.launch {
        c.todoRepository.deleteList(listId)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun addWater(deltaMl: Int) = viewModelScope.launch {
        c.waterRepository.addWater(deltaMl)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun updateWaterGoal(goalMl: Int, unit: String) = viewModelScope.launch {
        c.waterRepository.updateGoalAndUnit(goalMl, unit)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun resetWaterToday() = viewModelScope.launch {
        c.waterRepository.resetToday()
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun handleFocusAction(cmd: String) = viewModelScope.launch {
        when (cmd) {
            "switch" -> c.preferences.completeOrSwitchFocusMode()
            "reset" -> c.preferences.resetFocusTimer()
            else -> c.preferences.toggleFocusRunning()
        }
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun configureFocusDurations(focusMinutes: Int, breakMinutes: Int) = viewModelScope.launch {
        c.preferences.resetFocusTimer(focusMinutes, breakMinutes)
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Focus timer updated (${focusMinutes}m / ${breakMinutes}m)"
    }

    fun saveCountdown(title: String, targetEpochMillis: Long, accentHex: String = "#D0BCFF", existingId: String? = null) =
        viewModelScope.launch {
            val clean = title.trim().take(40)
            if (clean.isBlank()) return@launch
            c.countdownRepository.addOrUpdate(
                CountdownItem(
                    id = existingId ?: java.util.UUID.randomUUID().toString(),
                    title = clean,
                    targetMillis = targetEpochMillis,
                    accentHex = accentHex
                )
            )
            WidgetUpdateCoordinator.updateAll(app)
            bannerFlow.value = "Saved countdown \"$clean\""
        }

    fun deleteCountdown(id: String) = viewModelScope.launch {
        c.countdownRepository.delete(id)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun shiftCountdown(delta: Int = 1) = viewModelScope.launch {
        val total = c.countdownRepository.getAllOnce().size.coerceAtLeast(1)
        c.preferences.shiftCountdownIndex(delta, total)
        WidgetUpdateCoordinator.updateAll(app)
    }

    fun saveCustomTemplate(name: String, description: String, category: TemplateCategory, config: WidgetConfig) =
        viewModelScope.launch {
            val tpl = c.templateRepository.saveCustomTemplate(name, description, category, config)
            bannerFlow.value = "Saved template \"${tpl.name}\""
        }

    fun toggleTemplateFavorite(id: String) = viewModelScope.launch {
        c.templateRepository.toggleFavorite(id)
    }

    fun deleteCustomTemplate(id: String) = viewModelScope.launch {
        c.templateRepository.deleteCustom(id)
        bannerFlow.value = "Template removed"
    }

    fun saveCustomColorTheme(name: String, config: WidgetConfig) = viewModelScope.launch {
        val saved = c.colorThemeRepository.saveFromConfig(name, config)
        bannerFlow.value = "Saved color theme \"${saved.name}\""
    }

    fun deleteCustomColorTheme(id: String) = viewModelScope.launch {
        c.colorThemeRepository.deleteTheme(id)
        bannerFlow.value = "Color theme removed"
    }

    fun applyColorThemeToWidgets(theme: CustomColorTheme, widgetIds: Set<String>) = viewModelScope.launch {
        val all = c.widgetRepository.getAllOnce()
        var updatedCount = 0
        all.filter { it.id in widgetIds }.forEach { w ->
            c.widgetRepository.saveWidget(theme.applyTo(w))
            updatedCount++
        }
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Applied \"${theme.name}\" to $updatedCount widget(s)"
    }

    fun applyPresetPaletteToWidgets(preset: ColorPalettePreset, widgetIds: Set<String>) = viewModelScope.launch {
        val all = c.widgetRepository.getAllOnce()
        var updatedCount = 0
        all.filter { it.id in widgetIds }.forEach { w ->
            c.widgetRepository.saveWidget(
                w.copy(
                    useMaterialYouDynamic = false,
                    backgroundColorHex = preset.bgHex,
                    primaryColorHex = preset.primaryHex,
                    secondaryColorHex = preset.secondaryHex,
                    accentColorHex = preset.accentHex,
                    textColorHex = preset.textHex,
                    iconColorHex = preset.iconHex,
                    borderColorHex = preset.borderHex,
                    glowColorHex = preset.glowHex,
                    gradientStartHex = preset.gradStartHex,
                    gradientMidHex = preset.gradMidHex,
                    gradientEndHex = preset.gradEndHex
                )
            )
            updatedCount++
        }
        WidgetUpdateCoordinator.updateAll(app)
        bannerFlow.value = "Applied ${preset.name} to $updatedCount widget(s)"
    }

    fun hasLocationPermission() = c.weatherService.hasLocationPermission()
    fun hasCalendarPermission() = c.calendarProvider.hasCalendarPermission()
    fun hasActivityPermission() = c.pedometerProvider.hasActivityPermission()
    fun hasBluetoothPermission() = c.bluetoothBatteryProvider.hasBluetoothPermission()
    fun hasMediaAccess() = c.mediaProvider.hasNotificationAccess()
    fun openMediaSettings() = c.mediaProvider.openNotificationListenerSettings()
    fun hasUsageAccess() = c.screenTimeProvider.hasUsageAccess()
    fun openUsageSettings() = c.screenTimeProvider.openUsageSettings()

    fun isBatteryOptimizationIgnored(): Boolean {
        val pm = app.getSystemService(android.os.PowerManager::class.java) ?: return true
        return pm.isIgnoringBatteryOptimizations(app.packageName)
    }

    fun openBatteryOptimizationSettings() {
        val intent = android.content.Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { app.startActivity(intent) }
    }

    fun openAppDetailsSettings() {
        val intent = android.content.Intent(
            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            android.net.Uri.parse("package:${app.packageName}")
        ).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { app.startActivity(intent) }
    }

    fun setSearchHistoryEnabled(enabled: Boolean) = viewModelScope.launch {
        c.preferences.setSearchHistoryEnabled(enabled)
        bannerFlow.value = if (enabled) "Search history enabled (opt-in)" else "Search history disabled & cleared"
    }

    fun clearSearchHistory() = viewModelScope.launch {
        c.preferences.clearSearchHistory()
        bannerFlow.value = "Search history cleared"
    }

    fun setDefaultSearchProvider(provider: SearchProvider) = viewModelScope.launch {
        c.preferences.setDefaultSearchProvider(provider)
    }
}
