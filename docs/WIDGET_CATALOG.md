# WIDGET CATALOG — Observable Reference Variants & Specifications

Every widget documented below maps what is **publicly verified** from the reference app (`com.appslab.materialyou.widgetspro`) to the exact functional design, sizes, customization surface, and real Android APIs required in **M3 Widget Studio**.

---

## Global Customization Applied Across All Widgets
- **Colors:** Wallpaper Dynamic Material You (`System S+` or curated tonal palettes) OR manual HEX for **Background**, **Text**, **Accent**; **Light / Dark / System Auto** theme override.
- **Typography:** Font Family (`Sans`, `Serif`, `Mono`, `Rounded Display`), Font Scale (`0.75x–1.45x`), Font Weight (`Light`, `Regular`, `Medium`, `Bold`). *(Note: Android `RemoteViews` `TextClock` uses framework `sans-serif`, `serif`, `monospace` XML layouts while Compose previews support full weights.)*
- **Shape & Surface:** `Rounded`, `Circle`, `Pill`, `Squircle`, `Petal`, `Clover`; Corner Radius (`0–36dp`); Internal Padding (`8–28dp`); Opacity (`15%–100%`).
- **Layout & Iconography:** Layout Mode (`Compact`, `Balanced`, `Split`, `Expressive`), Alignment (`Start`, `Center`, `End`), Icon Style (`Filled`, `Outlined`, `Tonal Badge`), Widget Dimensions (`2×1`, `2×2`, `4×1`, `4×2`, `4×4`).

---

## Category 1: Clocks (`DIGITAL_*`, `ANALOG_*`) — *Verified in Reference*

### 1.1 Minimal M3 Digital Clock (`DIGITAL_MINIMAL`)
- **Sizes:** `2×1`, `4×1`, `4×2` (resizable).
- **Variations:** Single-line digital time with date caption below or beside.
- **Colors / Fonts / Shapes / Background:** All global controls; default `ROUNDED` / `PILL`.
- **User Inputs & Interactions:** 12h/24h toggle, show seconds, date format; tapping opens M3 Widget Studio / customizer.
- **Actual Android Functionality:** Live OS ticking via `TextClock` inside `RemoteViews` (`setFormat12Hour`, `setFormat24Hour`).

### 1.2 Expressive Split Clock (`DIGITAL_EXPRESSIVE`)
- **Sizes:** `4×2`, `4×4`.
- **Variations:** Oversized two-tone hours (Primary Text) and minutes (Accent Color) with expressive colon separator.
- **Actual Android Functionality:** Dual synchronized `TextClock` views (`HH`/`hh` and `mm`) tinted independently; zero background polling drain.

### 1.3 Stacked Hour/Minute Clock (`DIGITAL_STACKED`)
- **Sizes:** `2×2`.
- **Variations:** Bold vertical hour over minute stack ideal for compact square grid slots.
- **Actual Android Functionality:** Two stacked `TextClock` views with dynamic text size & color styling.

### 1.4 Pixel Analog Clock (`ANALOG_PIXEL`)
- **Sizes:** `2×2`, `4×4`.
- **Variations:** Crisp circular analog dial with 12 index ticks and contrast second/minute hands.
- **Actual Android Functionality:** Native Android 12+ `<AnalogClock>` with `setDialTintList` / hand tinting (live second hand); Android 8–11 renders crisp Canvas analog bitmap refreshed on tick/system broadcasts.

### 1.5 M3 Petal Clock (`ANALOG_PETAL`) — *Explicitly Named in Reference*
- **Sizes:** `2×2`.
- **Variations:** Signature 10-lobe scalloped M3 Expressive flower-petal silhouette dial.
- **Actual Android Functionality:** Custom Canvas/Vector scalloped path dial + hour/minute hands rendered cleanly into Glance bitmap / Compose Canvas.

### 1.6 Dot-Matrix Clock (`ANALOG_DOT_MATRIX`) — *Explicitly Named in Reference*
- **Sizes:** `2×2`.
- **Variations:** Minimal 24-dot perimeter dial highlighting cardinal 12/3/6/9 indices.
- **Actual Android Functionality:** Canvas dot-ring clock geometry synchronized with `Calendar.getInstance()`.

---

## Category 2: Weather & Date (`WEATHER_*`, `DATE_PILL`, `LOCATION_STATUS`) — *Verified in Reference*

### 2.1 Material Date Pill (`DATE_PILL`)
- **Sizes:** `4×1`, `4×2`.
- **Variations:** Weekday over formatted date + highlighted circular day-number badge.
- **Actual Android Functionality:** Updates automatically on `DATE_CHANGED` / `TIME_SET` / `TIMEZONE_CHANGED` broadcasts and WorkManager sync using user's `WidgetDateFormat`.

### 2.2 Compact Weather (`WEATHER_COMPACT`) & 2.3 Weather Forecast (`WEATHER_FORECAST`)
- **Sizes:** `2×2` (Compact), `4×2` / `4×4` (Forecast).
- **Variations:** Current icon + temperature + condition label (`WEATHER_COMPACT`), or current metrics + humidity + 4-day daily high/low strip (`WEATHER_FORECAST`).
- **User Inputs & Interactions:** City name input or GPS toggle, Celsius/Fahrenheit toggle, tap `↻` refresh button on Home Screen.
- **Actual Android Functionality:** Live HTTPS GET to Open-Meteo Geocoding & Forecast API (`WeatherApiService`), persisted offline fallback cache in DataStore, periodic 30-min `WorkManager` refresh.

### 2.4 Location & City Status (`LOCATION_STATUS`) — *Mentioned in Reference*
- **Sizes:** `2×2`, `4×1`.
- **Variations:** Displays current city/locality pill and optional latitude/longitude coordinates.
- **Actual Android Functionality:** `LocationManager` + `Geocoder` when `ACCESS_COARSE_LOCATION` or `ACCESS_FINE_LOCATION` is granted; shows permission hint gracefully if denied.

---

## Category 3: Calendar (`CALENDAR_AGENDA`, `CALENDAR_MONTH`) — *Verified in Reference*

### 3.1 Calendar Agenda (`CALENDAR_AGENDA`) & 3.2 Monthly Calendar (`CALENDAR_MONTH`)
- **Sizes:** `4×2` (Agenda), `4×4` responsive falling back to Agenda on `<175dp` height (Month).
- **Variations:** Date header + next 2 upcoming events (`CALENDAR_AGENDA`), or full interactive month grid highlighting today (`CALENDAR_MONTH`).
- **Actual Android Functionality:** Queries `CalendarContract.Instances` over the next 7 days strictly when `READ_CALENDAR` is granted; shows non-intrusive permission prompt otherwise.

---

## Category 4: Battery & System Info (`BATTERY_*`, `SYSTEM_*`) — *Battery & Screen Time Verified; RAM/Storage Inferred Expansion*

### 4.1 Battery Ring (`BATTERY_RING`) & 4.2 Battery Capsule (`BATTERY_PILL`)
- **Sizes:** `2×2` (Ring), `4×1` / `4×2` (Capsule).
- **Variations:** Circular progress arc (`BATTERY_RING`) or wide progress pill with temperature/charging source (`BATTERY_PILL`).
- **Note on Reference Bluetooth Earbuds Battery:** Reference app lists connected peripheral/earbuds battery indicators using `BLUETOOTH`; exact third-party headset battery visibility varies across Android OEMs/BLE profiles (`BluetoothDevice.EXTRA_BATTERY_LEVEL` hidden/system API on some builds). Our baseline focuses on verified local phone battery telemetry, flagging Bluetooth peripheral telemetry as optional/device-dependent.
- **Actual Android Functionality:** Sticky `ACTION_BATTERY_CHANGED` broadcast (`BatteryManager`) — level %, charging state, AC/USB/Wireless source, temperature °C, health status.

### 4.3 Device Storage & RAM (`SYSTEM_STORAGE_RAM`)
- **Sizes:** `4×2`.
- **Variations:** Dual side-by-side M3 metric badges for RAM MB used/total and Internal Storage GB free/total.
- **Actual Android Functionality:** Live `ActivityManager.getMemoryInfo` & `StatFs(Environment.getDataDirectory().path)`.

### 4.4 Screen Time Today (`SYSTEM_SCREEN_TIME`) — *Verified in Reference*
- **Sizes:** `2×2`.
- **Variations:** Daily hours/minutes screen-on badge + top used app name.
- **Actual Android Functionality:** `UsageStatsManager.queryUsageStats(INTERVAL_DAILY, ...)` guarded by `AppOpsManager` `PACKAGE_USAGE_STATS` check with one-tap redirect to Android Usage Access Settings.

---

## Category 5: Search & Media (`SEARCH_BAR`, `MUSIC_PLAYER`) — *Verified in Reference*

### 5.1 Expressive Search Bar (`SEARCH_BAR`)
- **Sizes:** `4×1`, `4×2`.
- **Variations:** Material You pill search container with leading magnifying glass & trailing voice microphone icon.
- **Interactions:** Tapping bar opens `SearchOverlayActivity`; tapping mic launches voice recognition directly.
- **Actual Android Functionality:** `Intent.ACTION_WEB_SEARCH` / browser fallback + `RecognizerIntent.ACTION_RECOGNIZE_SPEECH`.

### 5.2 Music Player Controls (`MUSIC_PLAYER`)
- **Sizes:** `4×2`.
- **Variations:** Track title, artist, tonal music badge, Prev / Play-Pause / Next controls.
- **Interactions:** Interactive transport buttons directly on the home screen.
- **Actual Android Functionality:** `MediaSessionManager.getActiveSessions` via user-enabled `NotificationListenerService` + `AudioManager.dispatchMediaKeyEvent` fallback when listener permission is not granted.

---

## Category 6: Tools, Shortcuts & Expressive Extras — *Verified in Reference*

### 6.1 Control Toggles / Quick Settings (`QUICK_SETTINGS`)
- **Sizes:** `4×1`, `4×2`.
- **Variations:** Expressive M3 pill tiles for Wi-Fi, Bluetooth, Sound/Volume, and Display.
- **Actual Android Functionality:** Android 10+ `Settings.Panel` sheets (`ACTION_INTERNET_CONNECTIVITY`, `ACTION_VOLUME`) & Android Settings intents (respecting OS security rules prohibiting silent background Wi-Fi toggles by third-party apps since Android 10).

### 6.2 Contact Shortcut (`CONTACT_SHORTCUT`)
- **Sizes:** `2×2`.
- **Variations:** Monogram avatar circle + contact display name + quick-dial/view tap action.
- **User Inputs:** Android `ActivityResultContracts.PickContact()`.
- **Actual Android Functionality:** Opens chosen contact card or `Intent.ACTION_DIAL`.

### 6.3 Dynamic Photo Frame (`PHOTO_FRAME`)
- **Sizes:** `2×2`, `4×2`, `4×4`.
- **Variations:** User gallery photo cropped & masked into Circle, Squircle, Pill, Rounded, Petal, or Clover shapes.
- **Actual Android Functionality:** Persistable `content://` URI (`OpenDocument`) + memory-safe `inSampleSize` decoding + `PorterDuff.Mode.SRC_IN` shape clipping.

### 6.4 Pedometer / Step Counter (`PEDOMETER`)
- **Sizes:** `2×2`.
- **Variations:** Steps counter + daily goal target (`8,000 steps`).
- **Actual Android Functionality:** Hardware `Sensor.TYPE_STEP_COUNTER` (guarded by `ACTIVITY_RECOGNITION` on Android 10+ and unavailable-sensor fallback).

### 6.5 Live Compass (`COMPASS`)
- **Sizes:** `2×2`.
- **Variations:** Rotating Canvas compass needle, degree azimuth (`0–360°`), cardinal direction (`N/NE/E/...`), accuracy label.
- **Actual Android Functionality:** `TYPE_ROTATION_VECTOR` (or `TYPE_ACCELEROMETER` + `TYPE_MAGNETIC_FIELD` fusion) + tap-to-sample on Home Screen.

### 6.6 Quotes & Facts (`QUOTES_FACTS`)
- **Sizes:** `4×2`.
- **Variations:** Quote/Science Fact badge, serif/expressive quote body, author citation, tap-to-cycle next item.
- **Actual Android Functionality:** Persisted `quoteIndex` updated immediately via Glance `ActionCallback`.

### 6.7 Playable Tic-Tac-Toe Game (`MINI_GAME_TTT`) — *Explicitly Named in Reference*
- **Sizes:** `4×4`.
- **Variations:** 3×3 expressive grid showing `X` (Accent) and `O` (Text), turn indicator, winner/draw banner, and `↺` reset button.
- **Actual Android Functionality:** Fully interactive directly on the Android home screen — each tile triggers `TicTacToeMoveAction` updating DataStore & Glance `RemoteViews` instantly!
