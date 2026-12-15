# Android Tech Stack — M3 Widget Studio

| Layer | Technology & Role |
|---|---|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material 3 (`MaterialTheme` dynamic color on Android 12+) |
| **Home-Screen Widgets** | Jetpack Glance (`GlanceAppWidget`, `SizeMode.Responsive`, `ActionCallback`) + Canvas bitmap rendering (`WidgetBitmapFactory`) + Transparent Morph Overlay (`FolderOverlayActivity`) |
| **Persistence (Structured)** | Room Database (`M3Database`, version `4`) with explicit SQLite migrations `1->2->3->4` |
| **Persistence (Preferences / Ephemeral State)** | Jetpack DataStore (`StudioPreferences`) for settings, keyed weather cache, Focus timer state, Tic-Tac-Toe, stack/countdown indices |
| **Scheduling & System Broadcasts** | WorkManager (`WidgetPeriodicSyncWorker`), `WidgetRefreshReceiver`, `BootCompletedReceiver` |
| **Networking** | Direct `HttpURLConnection` HTTPS (`WeatherApiService`) to `api.open-meteo.com`, `geocoding-api.open-meteo.com`, and `air-quality-api.open-meteo.com` (`usesCleartextTraffic="false"`) |
| **Device APIs** | `BatteryManager`, `BluetoothManager` / `BluetoothAdapter`, `SensorManager`, `MediaSessionManager` (`NotificationListenerService`), `UsageStatsManager`, `LocationManager`, `ConnectivityManager` |
| **Architecture Pattern** | Single-module MVVM + Manual Dependency Injection (`M3AppContainer`) |
