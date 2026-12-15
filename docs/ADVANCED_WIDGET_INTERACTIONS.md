# ADVANCED WIDGET INTERACTIONS — M3 Widget Studio (Phase 6)

This document catalogs every real `ActionCallback` and Activity/System intent wired to the home-screen Jetpack Glance widgets in [`WidgetActions.kt`](file:///C:/Users/Admin/.gemini/antigravity/scratch/M3WidgetStudio/app/src/main/java/com/m3widgetstudio/app/widget/WidgetActions.kt) and [`M3GlanceWidget.kt`](file:///C:/Users/Admin/.gemini/antigravity/scratch/M3WidgetStudio/app/src/main/java/com/m3widgetstudio/app/widget/M3GlanceWidget.kt).

---

## 1. Interactive ActionCallback Inventory (11 Callbacks)

| `ActionCallback` Class | Target Widget(s) | Real Android Behavior | Status |
| :--- | :--- | :--- | :--- |
| `OpenCalendarAction` *(New Phase 6)* | `GlanceCalendarAgenda`, `GlanceCalendarMonth` | Launches `content://com.android.calendar/time/<now>` via `SystemLaunchers.openCalendar`, falling back to `CATEGORY_APP_CALENDAR` | Verified in JVM tests; live launcher pending device |
| `OpenUsageAccessAction` *(New Phase 6)* | `GlanceScreenTime` | Opens Android Usage Access Settings (`ACTION_USAGE_ACCESS_SETTINGS`) when permission is missing | Verified in JVM tests; live launcher pending device |
| `RefreshAllAction` | `GlanceBattery` pill, `GlanceSystemTelemetry`, `GlancePedometer`, `GlanceLocation` *(New pills)* | Re-polls live battery, RAM/storage, step counter, and location/system snapshots and updates widget UI | Verified in JVM tests; live launcher pending device |
| `WeatherRefreshAction` | `GlanceWeather` | Refreshes Open-Meteo HTTPS weather snapshot for the instance's configured city/location | Implemented & tested in JVM suites |
| `MediaControlAction` | `GlanceMusicPlayer` | Dispatches Play/Pause, Previous, and Next commands to active `MediaSession` / audio key events | Implemented & tested in JVM suites |
| `QuickToggleAction` | `GlanceQuickSettings` | Launches system Internet, Bluetooth, Volume, and Display settings panels (`Settings.Panel` / Settings intents) | Implemented & tested in JVM suites |
| `ContactShortcutAction` | `GlanceContact` | Opens `ACTION_DIAL` (`tel:`) or contact card for the resolved `ContactsContract` contact | Upgraded with phone-number query in Phase 6 |
| `NextQuoteAction` | `GlanceQuotes` | Cycles DataStore quote/fact index and refreshes widget text immediately | Implemented & tested in JVM suites |
| `TicTacToeMoveAction` | `GlanceTicTacToe` | Advances interactive X/O turn state in DataStore via `QuotesAndGameEngine.makeMove` and detects win/draw | Implemented & unit-tested |
| `TicTacToeResetAction` | `GlanceTicTacToe` | Resets the home-screen 3×3 board state cleanly | Implemented & tested in JVM suites |
| `RefreshCompassWidgetAction` | `GlanceCompass` | Samples magnetometer/accelerometer azimuth and updates circular compass dial bitmap | Implemented & tested in JVM suites |

---

## 2. Package Visibility & Security Hygiene
- `AndroidManifest.xml` `<queries>` explicitly whitelists `https` `ACTION_VIEW`, `tel` `ACTION_DIAL`, and `ACTION_MAIN` / `CATEGORY_APP_CALENDAR` so Android 11–15 launchers resolve external intents cleanly without requesting excessive permissions.
- Every action respects Android runtime permission boundaries (e.g., `UsageStats`, `READ_CALENDAR`, `ACTIVITY_RECOGNITION`, optional Location) and offers direct in-widget recovery affordances instead of fake data.
