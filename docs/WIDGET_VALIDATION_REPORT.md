# WIDGET VALIDATION REPORT — M3 Widget Studio

**Total Implemented Categories:** `25 / 25` mapped to `4` Jetpack Glance `GlanceAppWidgetReceiver`s (`M3CompactWidgetReceiver`, `M3WideWidgetReceiver`, `M3LargeWidgetReceiver`, `M3UniversalWidgetReceiver`).

---

## 1. Per-Widget Validation Matrix (`WIDGET_CATALOG.md`)

| Widget Category | Home-Screen Engine | Interactions Verified in Code & JVM Tests | Resizing & Multiple Instances | Live Device Launcher Status |
| :--- | :--- | :--- | :--- | :--- |
| `DIGITAL_MINIMAL`, `DIGITAL_EXPRESSIVE`, `DIGITAL_STACKED` | `AndroidRemoteViews` (`TextClock`) | Live OS ticking + tap opens specific `appWidgetId` Studio editor | Responsive `SizeMode`; per-`appWidgetId` Room snapshot | **Pending Moto G45 5G** |
| `ANALOG_PIXEL`, `ANALOG_PETAL`, `ANALOG_DOT_MATRIX` | `<AnalogClock>` (API 31+) & Canvas dial bitmaps | Second-hand tint toggle + tap opens Studio | Square aspect dial scaling | **Pending Moto G45 5G** |
| `DATE_PILL` | Glance Row/Column + day badge | Date format + compact/balanced toggle + `DATE_CHANGED` broadcast | `4×1`, `4×2` sizes | **Pending Moto G45 5G** |
| `CALENDAR_AGENDA`, `CALENDAR_MONTH` | Glance + `CalendarContract.Instances` | `isAllDay` label + `OpenCalendarAction` launcher tap | `CALENDAR_MONTH` collapses `<175dp` to agenda | **Pending Moto G45 5G** |
| `WEATHER_COMPACT`, `WEATHER_FORECAST` | Glance + Open-Meteo HTTPS + `W_KEYED_MAP` | `WeatherRefreshAction` `↻` per-instance city/GPS sync | `2×2` Compact & `4×2`/`4×4` Forecast | **Pending Moto G45 5G** |
| `BATTERY_RING`, `BATTERY_PILL` | Canvas progress ring & wide pill (`ACTION_BATTERY_CHANGED`) | Temp, source, percentage + `RefreshAllAction` `↻` pill | `2×2` Ring & `4×1`/`4×2` Pill | **Pending Moto G45 5G** |
| `SYSTEM_STORAGE_RAM`, `SYSTEM_SCREEN_TIME` | Glance + `ActivityManager`/`StatFs` & `UsageStatsManager` | `RefreshAllAction` `↻` & `OpenUsageAccessAction` (`Tap to enable ↗`) | `Compact`/`Balanced` telemetry modes | **Pending Moto G45 5G** |
| `SEARCH_BAR`, `MUSIC_PLAYER`, `QUICK_SETTINGS` | `SearchOverlayActivity`, `MediaSessionManager`, `Settings.Panel` | Voice mic, Play/Pause/Prev/Next, 4 Toggles (`Wi-Fi`, `BT`, `Sound`, `Display`) | Pill/wide sizing across `4×1`/`4×2` | **Pending Moto G45 5G** |
| `CONTACT_SHORTCUT`, `PHOTO_FRAME`, `PEDOMETER`, `COMPASS`, `LOCATION_STATUS`, `QUOTES_FACTS`, `MINI_GAME_TTT` | `PickContact`, `OpenDocument` mask, `TYPE_STEP_COUNTER`, Magnetometer, `LocationManager`, DataStore Quote/Game | Dial/contact launch, adaptive photo mask, `RefreshCompassWidgetAction`, `NextQuoteAction`, `TicTacToeMoveAction` / `ResetAction` | Independent instance configs saved via `saveForInstance` | **Pending Moto G45 5G** |
