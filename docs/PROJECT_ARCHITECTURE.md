# PROJECT ARCHITECTURE — M3 Widget Studio

## 1. Architectural Pattern & Layering
**M3 Widget Studio** follows a single-module **MVVM + Manual Container (`M3AppContainer`)** architecture built with **Kotlin 2.0.21**, **Jetpack Compose**, **Material 3**, **Jetpack Glance**, **Room**, **Preferences DataStore**, and **WorkManager**.

- **Dependency Root:** `M3WidgetStudioApp` initializes `M3AppContainer` (singleton lazy providers, Room database, DataStore preferences, and `M3WidgetRepository`) and schedules periodic `WorkManager` widget refreshes (`WidgetRefreshWorker`).
- **Presentation State:** `M3StudioViewModel` (`AndroidViewModel`) merges Room Flows (`allWidgetsFlow`, `recentWidgetsFlow`, `favoriteWidgetsFlow`, `bindingsFlow`), DataStore settings/weather/game Flows, and lifecycle-gated hardware telemetry Flows into a single immutable `StateFlow<M3UiState>` via `SharingStarted.WhileSubscribed(5000)`.
- **Navigation Shell:** `M3WidgetStudioRoot` (`ui/navigation/M3NavGraph.kt`) wires a Material 3 `Scaffold` with bottom `NavigationBar` for top-level hubs (`Home`, `Gallery`, `Categories`, `Favorites`, `MyWidgets`) and pushed full-screen routes (`Studio`, `Settings`, `About`, `PrivacyPolicy`, `Feedback`).

---

## 2. Package Structure Mapping
To preserve verified working packages without breaking existing manifest component names while satisfying Phase 2 modular boundaries, responsibilities are organized cleanly as follows:

| Logical Layer (Phase 2) | Implemented Package (`com.m3widgetstudio.app.*`) | Key Responsibilities & Primary Classes |
| :--- | :--- | :--- |
| **Application & Entry** | Root (`com.m3widgetstudio.app`) | `M3WidgetStudioApp` (`Application`), `MainActivity` (Splash, edge-to-edge, deep-link routing) |
| **Data** | `.data` (`.backup`, `.local`, `.local.db`, `.repository`, `.system`) | `M3AppContainer`, `M3Database`, `SavedWidgetDao`, `WidgetBindingDao`, `StudioPreferences`, `M3WidgetRepository`, `M3BackupCodec`, and 10 real Android system providers (`BatterySystemProvider`, `WeatherApiService`, `CalendarSystemProvider`, `CompassSystemProvider`, `DeviceSystemProvider`, `LocationSystemProvider`, `MediaSystemProvider`, `PedometerSystemProvider`, `ScreenTimeSystemProvider`, `QuotesAndGameEngine`) |
| **Domain** | `.domain.model` | Pure domain enums, `WidgetConfig`, `CuratedWallpaperPalettes`, telemetry snapshots, `LiveSystemSnapshot` |
| **Presentation (ViewModel & Screens)** | `.ui` & `.ui.screens.{home,gallery,categories,favorites,mywidgets,about,search}` | `M3StudioViewModel`, `M3UiState`, hub screens, `SearchOverlayActivity` |
| **Navigation** | `.ui.navigation` | `M3Route` sealed hierarchy, `M3WidgetStudioRoot`, `NavHost`, reduced-motion transitions |
| **Customization** | `.ui.screens.studio` | `CustomizationStudioScreen` (live preview canvas & 16 configuration controls) |
| **Settings & Compliance** | `.ui.screens.settings` | `SettingsScreen`, `PrivacyPolicyScreen`, `FeedbackScreen` |
| **Theme & Dynamic Color** | `.ui.theme` | `M3WidgetStudioTheme` (Android 12+ `dynamicDarkColorScheme`/`dynamicLightColorScheme` + fallback palettes), `StudioTypography`, `resolveWidgetColors`, HEX helpers |
| **Reusable Components** | `.ui.components` | `M3WidgetPreviewCard`, `M3ShapesAndBrand` (`toComposeShape`, `M3BrandEmblem`, `WallpaperBackdropBox`), `ColorPickerModal`, `LauncherGuideSheet` |
| **Widgets (Launcher & Glance)** | `.widget` | `BaseM3GlanceWidget` (`M3CompactWidget`, `M3WideWidget`, `M3LargeWidget`, `M3UniversalWidget`), `BaseM3WidgetReceiver` subclasses, `M3SystemEventReceiver`, `PinWidgetReceiver`, `WidgetConfigureActivity`, `WidgetUpdateCoordinator`, `WidgetBitmapFactory`, `WidgetActions`, `WidgetRefreshWorker` |
| **Utilities** | `.utils` | `ResponsiveLayoutUtils` (`WindowWidthTier`, adaptive grid columns/max content width) & `WidgetFormattingUtils` (HEX normalization, °C/°F formatting, cell formatting, opacity clamping) |

---

## 3. Home-Screen Widget & Launcher Foundation
- **4 Size-Targeted Receivers:** Registered in `AndroidManifest.xml` (`M3CompactWidgetReceiver`, `M3WideWidgetReceiver`, `M3LargeWidgetReceiver`, `M3UniversalWidgetReceiver`) backed by `res/xml/widget_info_{compact,wide,large,universal}.xml`.
- **Resizability & Responsiveness:** All XML providers enable `android:resizeMode="horizontal|vertical"`, `android:widgetFeatures="reconfigurable"`, and `GlanceAppWidget` `SizeMode.Responsive` buckets (`110×110`, `180×110`, `250×110`, `250×180`, `250×250 dp`).
- **Configuration & Pinning:**
  - Dragging from the launcher opens `WidgetConfigureActivity` (`APPWIDGET_CONFIGURE`), assigns an `appWidgetId` to a `WidgetConfig`, persists both `savedWidgetId` and a JSON snapshot (`WidgetBindingEntity`), and returns `RESULT_OK`.
  - In-app pinning calls `AppWidgetManager.requestPinAppWidget(...)` with `PinWidgetReceiver` handling confirmation callbacks on Android 8.0+ (`API 26+`).
- **Update & Deletion Lifecycle:**
  - `M3SystemEventReceiver` listens for `TIME_SET`, `TIMEZONE_CHANGED`, `DATE_CHANGED`, and `MY_PACKAGE_REPLACED`.
  - `BaseM3WidgetReceiver.onDeleted` calls `widgetRepository.unbindInstance(appWidgetId)` without deleting saved presets/custom designs.
  - Deleting a saved design preserves its `configSnapshotJson` inside existing `widget_bindings` so placed home-screen widgets keep rendering cleanly.

---

## 4. Compatibility & Security Posture
- **SDK Support:** `minSdk = 26` (Android 8.0), `compileSdk = 35`, `targetSdk = 35`.
- **Network & Backup Rules:** `usesCleartextTraffic="false"`, `network_security_config.xml` HTTPS-only enforcement, and `backup_rules.xml` / `data_extraction_rules.xml` excluding Room SQLite databases, DataStore files, and shared preferences from cloud backup/device transfer.
- **RTL & Localization:** `android:supportsRtl="true"` with `values`, `values-es`, `values-fr`, and `values-ar` string resources.
