# USER INPUTS, SETTINGS, PERMISSIONS & WORKFLOWS

## 1. Free vs. Premium Analysis
- **Reference App (`com.appslab.materialyou.widgetspro`):** Distributed as a **$1.99 USD paid application** on Google Play (`AppsLab Co.`). All advertised 300–400+ widgets and 500+ wallpapers appear unlocked after purchasing the Pro package, without recurring subscriptions or ads reported in indexed listings. *(Whether a separate limited free companion app existed under another ID is unverified without Store cross-links.)*
- **Target Project Decision (M3 Widget Studio):** Per project specifications, all core features, widgets, dynamic Material You colors, and customization tools remain **100% unlocked and ad-free** while keeping clean modular data models (`isPreset` / configuration architecture) so optional future tiers could be introduced if ever needed without disrupting UX.

---

## 2. Verified & Required Permissions Matrix

| Permission / Special Access | Reference Verification | Target Purpose & Feature | Graceful Denial Behavior |
| :--- | :--- | :--- | :--- |
| `INTERNET`, `ACCESS_NETWORK_STATE` | **Verified** | Live weather forecast & city geocoding via Open-Meteo HTTPS | Offline weather widgets retain cached DataStore forecast + clean notice |
| `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` | **Verified** | GPS Weather & `Location & City` widget | User can manually enter any city for Weather; non-location widgets unaffected |
| `READ_CALENDAR` | **Verified** | Calendar Agenda & Month event overlays | Displays clean "Grant Calendar access" prompt inside Calendar widgets |
| `ACTIVITY_RECOGNITION` (API 29+) | **Verified** | Hardware Step Counter (`TYPE_STEP_COUNTER`) | Shows step permission prompt or "No Step Sensor" on hardware lacking pedometer |
| `BLUETOOTH_CONNECT` (API 31+, optional) | **Verified in Ref** *(for earbuds)* | Optional Bluetooth headset status/battery (if implemented) | Phone battery widgets remain fully functional without Bluetooth permission |
| `READ_CONTACTS` / `PickContact` | **Inferred/Optional** | Contact Shortcut widget (`PickContact` picker grants one-shot URI without broad contact read) | Allows dialer intent fallback cleanly |
| `PACKAGE_USAGE_STATS` (Special Access) | **Inferred for Screen Time** | Daily Screen Time widget via `UsageStatsManager` | Prompts user with one-tap redirect to Android Usage Access settings |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | **Optional Special Access** | Music Widget Now Playing track title/artist | Falls back to `AudioManager.isMusicActive` + standard `MediaKey` events |
| `USE_EXACT_ALARM` (Reference noted) | **Verified in Ref** | Reference uses exact alarms for timed Weather/Photo updates | **M3 Widget Studio Alternative:** Uses battery-friendly `WorkManager` (30 min periodic), native `TextClock`/`AnalogClock` (zero alarm wakeups for clocks), and system time/date/package broadcasts (`ACTION_TIME_CHANGED`, `TIMEZONE_CHANGED`, `DATE_CHANGED`) — avoiding sensitive Play Store `USE_EXACT_ALARM` policy declarations unless strictly required! |

---

## 3. User Inputs & Customization Controls (`Customization Studio`)
All **16 customization inputs** required for interactive real-time configuration:
1. **Widget Name Input** (validated 1–50 chars, sanitized)
2. **Widget Dimensions** (`2×1`, `2×2`, `4×1`, `4×2`, `4×4` cell targets)
3. **Material You Dynamic Color Switch** (`useMaterialYouDynamic`)
4. **Wallpaper Tonal Palette Selector** (`Pixel Lavender`, `Eucalyptus Botanical`, `Cobalt Sky`, `Expressive Terracotta`, `Monochrome Ink`)
5. **Widget Theme Override** (`System Auto`, `Light`, `Dark`)
6. **Custom HEX & RGB Color Pickers** (`Background`, `Text`, `Accent` with `#RRGGBB` input validation)
7. **Shape Geometry** (`Rounded`, `Circle`, `Pill`, `Squircle`, `Petal`, `Clover`)
8. **Corner Radius Slider** (`0dp` – `36dp`)
9. **Internal Padding Slider** (`8dp` – `28dp`)
10. **Widget Opacity Slider** (`15%` – `100%`)
11. **Font Family Selector** (`Roboto Sans`, `Editorial Serif`, `Tech Mono`, `Expressive Display`)
12. **Font Size Scale Slider** (`0.75x` – `1.45x`)
13. **Font Weight Selector** (`Light`, `Regular`, `Medium`, `Bold`)
14. **Layout Mode** (`Compact`, `Balanced`, `Split`, `Expressive`)
15. **Content Alignment & Icon Style** (`Start`/`Center`/`End` alignment; `Filled`/`Outlined`/`Tonal Badge` icons)
16. **Date & Time Options** (4 `DateFormat` patterns, `12h/24h` switch, `Show Seconds` switch)
- **Widget-Specific Inputs:** Photo File Picker (`OpenDocument`), Contact Picker (`PickContact`), Weather City text input + Celsius/Fahrenheit + GPS toggle.
- **Actions:** `Reset` (restores snapshot baseline), `Save` (writes Room DB + syncs active home instances), `Pin` (triggers `requestPinAppWidget` / `LauncherGuideSheet`).

---

## 4. App Settings & Backup Workflows
- **Appearance Settings:** App Theme (`System`, `Light`, `Dark`), Dynamic Color OS toggle (`API 31+`), Reduced Motion accessibility toggle.
- **Global Formatting:** Default 24-Hour Clock, Default Celsius/Fahrenheit, Per-App Language (`System`, `English`, `Español`, `Français`, `العربية` RTL).
- **Backup & Restore:**
  - **Export Backup JSON:** Storage Access Framework `CreateDocument` writes versioned `m3widgetstudio.backup.v1` JSON.
  - **Import File / Paste JSON:** Size-bounded (`<= 1 MB`) parser validates schema, clamps numeric bounds, strips control characters, and rejects corrupted JSON cleanly without crashing.
- **Privacy & Support:** Dedicated `Privacy Policy` screen with confirmed `Clear All Local App Data`, and honest in-app `Feedback & Bug Report` workflow (`mailto:`/`ACTION_SEND`/Local File/Clipboard — zero fake server claims).

---

## 5. Android Launcher Integration & Configuration Workflows
1. **Path A — In-App Studio First:** User browses Gallery/Categories -> customizes in Studio -> taps **Save** & **Pin** -> `AppWidgetManager.requestPinAppWidget` opens Android system confirmation dialog -> `PinWidgetReceiver` binds `appWidgetId` to `savedWidgetId` + stores snapshot in Room -> `WidgetUpdateCoordinator` renders widget immediately.
2. **Path B — Home Screen Picker First:** User long-presses wallpaper -> opens system **Widgets** drawer -> drags M3 Widget Studio **Compact**, **Wide**, **Large**, or **Universal** widget onto desktop -> launcher automatically opens `WidgetConfigureActivity` -> user selects any saved configuration -> taps **Apply** -> `RESULT_OK` completes placement and binds `appWidgetId`.
3. **Refresh & Cleanup:**
   - Time/date clocks tick natively via `TextClock` and `<AnalogClock>` without waking the CPU.
   - Weather & telemetry sync every 30 minutes via `WorkManager` + instant refresh via widget tap actions (`RefreshWidget`, `WeatherRefreshAction`, `TicTacToeMoveAction`, `MediaControlAction`).
   - Deleting a widget from the home screen invokes `onDeleted` -> `unbindInstance(appWidgetId)` without deleting the user's saved Studio design; deleting a saved design in My Widgets preserves `configSnapshotJson` on existing home-screen bindings so pinned widgets never break unexpectedly.
