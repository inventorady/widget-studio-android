# DATA MODELS & PERSISTENCE SCHEMA — M3 Widget Studio

All models below match the verified source files in `domain/model/WidgetModels.kt`, `data/local/db/Entities.kt`, `data/local/StudioPreferences.kt`, and `ui/M3StudioViewModel.kt`.

---

## 1. Domain Configuration Models (`WidgetModels.kt`)

### `WidgetCategory` (25 Enum Entries Grouped Into 6 `WidgetCategoryGroup`s)
- **`CLOCKS`:** `DIGITAL_MINIMAL`, `DIGITAL_EXPRESSIVE`, `DIGITAL_STACKED`, `ANALOG_PIXEL`, `ANALOG_PETAL`, `ANALOG_DOT_MATRIX`
- **`WEATHER_DATE`:** `DATE_PILL`, `WEATHER_COMPACT`, `WEATHER_FORECAST`, `LOCATION_STATUS`
- **`BATTERY_SYSTEM`:** `BATTERY_RING`, `BATTERY_PILL`, `SYSTEM_STORAGE_RAM`, `SYSTEM_SCREEN_TIME`
- **`CALENDAR_NOTES`:** `CALENDAR_AGENDA`, `CALENDAR_MONTH`
- **`MEDIA_SEARCH`:** `SEARCH_BAR`, `MUSIC_PLAYER`
- **`EXPRESSIVE_EXTRAS`:** `QUICK_SETTINGS`, `CONTACT_SHORTCUT`, `PHOTO_FRAME`, `PEDOMETER`, `COMPASS`, `QUOTES_FACTS`, `MINI_GAME_TTT`

### Customization Option Enums
- `WidgetShapeStyle`: `ROUNDED`, `CIRCLE`, `PILL`, `SQUIRCLE`, `PETAL`, `CLOVER`
- `WidgetFontFamilyOption`: `SANS`, `SERIF`, `MONO`, `ROUNDED_DISPLAY`
- `WidgetFontWeightOption`: `LIGHT`, `REGULAR`, `MEDIUM`, `BOLD`
- `WidgetLayoutMode`: `COMPACT`, `BALANCED`, `SPLIT`, `EXPRESSIVE`
- `WidgetAlignment`: `START`, `CENTER`, `END`
- `WidgetIconStyle`: `FILLED`, `OUTLINED`, `TONAL_BADGE`
- `WidgetDateFormat`: `EEE_MMM_D`, `EEEE_MMMM_D`, `DD_MM_YYYY`, `YYYY_MM_DD`
- `WidgetThemeOverride`: `AUTO`, `LIGHT`, `DARK`
- `AppThemeMode`: `SYSTEM`, `LIGHT`, `DARK`
- `AppLanguageOption`: `SYSTEM` (`system`), `ENGLISH` (`en`), `SPANISH` (`es`), `FRENCH` (`fr`), `ARABIC` (`ar` RTL)
- `FeedbackCategory`: `BUG`, `WIDGET_IDEA`, `COMPATIBILITY`, `GENERAL`

### `CuratedWallpaperPalettes` (5 Material 3 Tonal Palettes)
- `m3_lavender` (*Pixel Lavender*)
- `m3_sage` (*Eucalyptus Botanical*)
- `m3_ocean` (*Cobalt Sky*)
- `m3_terracotta` (*Expressive Terracotta*)
- `m3_amoled` (*Monochrome Ink*)

### `WidgetConfig`
Core configuration domain model carrying identity (`id`, `name`, `category`), colors (`backgroundColorHex`, `textColorHex`, `accentColorHex`, `useMaterialYouDynamic`, `wallpaperPaletteId`, `themeOverride`), typography (`fontFamily`, `fontSizeScale`, `fontWeight`), surface & geometry (`shapeStyle`, `cornerRadiusDp`, `internalPaddingDp`, `opacity`), layout & formatting (`layoutMode`, `alignment`, `iconStyle`, `dateFormat`, `use24Hour`, `showSeconds`, `widthCells`, `heightCells`), widget-specific bindings (`photoUri`, `contactUri`, `contactName`, `contactPhone`, `weatherCity`, `weatherUseGps`, `weatherUseCelsius`, `quoteIndex`), and library metadata (`isFavorite`, `isPreset`, `lastUsedAt`, `updatedAt`).

### Live Telemetry & State Snapshots
Aggregated into `LiveSystemSnapshot`:
- `BatterySnapshot` (`percentage`, `isCharging`, `chargingSource`, `temperatureC`, `healthLabel`)
- `WeatherSnapshot` (`Unconfigured`, `Loading`, `Error`, `Ready` with `DailyForecastItem` list)
- `CalendarSnapshot` (`hasPermission`, `events` list of `CalendarEventSummary`)
- `MediaSnapshot` (`hasNotificationAccess`, `isPlaying`, `title`, `artist`, `packageName`)
- `DeviceTelemetrySnapshot` (`deviceModel`, `androidVersion`, `usedRamMb`, `totalRamMb`, `freeStorageGb`, `totalStorageGb`)
- `ScreenTimeSnapshot` (`hasPermission`, `totalMinutesToday`, `topAppName`)
- `PedometerSnapshot` (`sensorAvailable`, `hasPermission`, `steps`, `goalSteps`)
- `CompassSnapshot` (`sensorAvailable`, `azimuthDegrees`, `cardinal`, `accuracyLabel`, `needsCalibration`)
- `LocationSnapshot` (`hasPermission`, `locality`, `coordinatesLabel`)
- `QuoteFactItem` (`text`, `author`, `kind`)
- `TicTacToeState` (`board`, `nextTurn`, `winner`)

---

## 2. Room Database Schema (`M3Database`, Version 1)
1. **`saved_widgets` (`SavedWidgetEntity`):** Stores user-saved custom configurations and seeded starter presets mapped 1:1 via `toDomain()` / `fromDomain()`. Queried reactively by `SavedWidgetDao` (`observeAll()`, `observeRecent()`, `observeFavorites()`).
2. **`widget_bindings` (`WidgetBindingEntity`):** Maps each launcher-assigned `appWidgetId` (`@PrimaryKey Int`) to `savedWidgetId`, `providerKey`, `configSnapshotJson`, and `updatedAt`. Preserves `configSnapshotJson` on `deleteWidget()` so existing placed widgets never break when a Studio item is removed.

---

## 3. Preferences DataStore (`StudioPreferences`)
File name: `m3_widget_studio_prefs`:
- **`StudioSettings`:** `themeMode`, `dynamicColorEnabled`, `languageOption`, `defaultUse24Hour`, `defaultUseCelsius`, `selectedWallpaperPaletteId`, `weatherCity`, `weatherUseGps`, `quoteIndex`, `calendarMonthOffset`, `reducedMotion`.
- **Cached Weather Keys:** `w_loc`, `w_temp`, `w_feels`, `w_cond`, `w_code`, `w_humid`, `w_wind`, `w_forecast` (JSON array), `w_updated`.
- **Interactive Game State:** `ttt_board`, `ttt_turn`, `ttt_winner`.
- **Feedback Log:** `feedback_json` (up to 5 recent `FeedbackRecord` summaries).

---

## 4. Presentation UI State (`M3UiState`) & Backup Codec (`M3BackupCodec`)
- **`M3UiState`:** Exposes `settings`, `allWidgets`, `recentWidgets`, `favoriteWidgets`, `bindings`, `live`, `feedbackHistory`, and `bannerMessage`.
- **`M3BackupCodec`:** Encodes/decodes `m3widgetstudio.widget.v1` and `m3widgetstudio.backup.v1` JSON payloads capped at `1,000,000` characters (`MAX_WIDGETS = 200`), validating HEX colors (`#RRGGBB`), stripping control characters, and clamping `opacity`, `cornerRadiusDp`, `internalPaddingDp`, and `fontSizeScale`.
