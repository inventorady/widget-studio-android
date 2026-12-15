package com.m3widgetstudio.app.data

import android.content.Context
import com.m3widgetstudio.app.data.local.StudioPreferences
import com.m3widgetstudio.app.data.local.db.M3Database
import com.m3widgetstudio.app.data.repository.ColorThemeRepository
import com.m3widgetstudio.app.data.repository.CountdownRepository
import com.m3widgetstudio.app.data.repository.FolderRepository
import com.m3widgetstudio.app.data.repository.HabitNoteRepository
import com.m3widgetstudio.app.data.repository.M3WidgetRepository
import com.m3widgetstudio.app.data.repository.TemplateGalleryRepository
import com.m3widgetstudio.app.data.repository.TodoRepository
import com.m3widgetstudio.app.data.repository.WaterRepository
import com.m3widgetstudio.app.data.system.BatterySystemProvider
import com.m3widgetstudio.app.data.system.BluetoothBatteryProvider
import com.m3widgetstudio.app.data.system.CalendarSystemProvider
import com.m3widgetstudio.app.data.system.CompassSystemProvider
import com.m3widgetstudio.app.data.system.DeviceSystemProvider
import com.m3widgetstudio.app.data.system.InstalledAppsProvider
import com.m3widgetstudio.app.data.system.LocationSystemProvider
import com.m3widgetstudio.app.data.system.MediaSystemProvider
import com.m3widgetstudio.app.data.system.NetworkSystemProvider
import com.m3widgetstudio.app.data.system.PedometerSystemProvider
import com.m3widgetstudio.app.data.system.ScreenTimeSystemProvider
import com.m3widgetstudio.app.data.system.WeatherApiService

class M3AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: M3Database by lazy { M3Database.getInstance(appContext) }
    val preferences: StudioPreferences by lazy { StudioPreferences(appContext) }

    val widgetRepository: M3WidgetRepository by lazy {
        M3WidgetRepository(
            savedWidgetDao = database.savedWidgetDao(),
            widgetBindingDao = database.widgetBindingDao()
        )
    }

    val folderRepository: FolderRepository by lazy {
        FolderRepository(
            folderDao = database.folderDao(),
            widgetBindingDao = database.widgetBindingDao()
        )
    }

    val habitNoteRepository: HabitNoteRepository by lazy {
        HabitNoteRepository(dao = database.habitNoteDao())
    }

    val todoRepository: TodoRepository by lazy {
        TodoRepository(dao = database.todoDao())
    }

    val waterRepository: WaterRepository by lazy {
        WaterRepository(dao = database.waterIntakeDao())
    }

    val countdownRepository: CountdownRepository by lazy {
        CountdownRepository(dao = database.countdownDao())
    }

    val templateRepository: TemplateGalleryRepository by lazy {
        TemplateGalleryRepository(dao = database.templateDao())
    }

    val colorThemeRepository: ColorThemeRepository by lazy {
        ColorThemeRepository(dao = database.colorThemeDao())
    }

    val bluetoothBatteryProvider: BluetoothBatteryProvider by lazy { BluetoothBatteryProvider(appContext) }
    val installedAppsProvider: InstalledAppsProvider by lazy { InstalledAppsProvider(appContext) }
    val networkProvider: NetworkSystemProvider by lazy { NetworkSystemProvider(appContext) }

    val batteryProvider: BatterySystemProvider by lazy { BatterySystemProvider(appContext) }
    val weatherService: WeatherApiService by lazy { WeatherApiService(appContext) }
    val calendarProvider: CalendarSystemProvider by lazy { CalendarSystemProvider(appContext) }
    val deviceProvider: DeviceSystemProvider by lazy { DeviceSystemProvider(appContext) }
    val mediaProvider: MediaSystemProvider by lazy { MediaSystemProvider(appContext) }
    val compassProvider: CompassSystemProvider by lazy { CompassSystemProvider(appContext) }
    val pedometerProvider: PedometerSystemProvider by lazy { PedometerSystemProvider(appContext) }
    val screenTimeProvider: ScreenTimeSystemProvider by lazy { ScreenTimeSystemProvider(appContext) }
    val locationProvider: LocationSystemProvider by lazy { LocationSystemProvider(appContext) }
}
