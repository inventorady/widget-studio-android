# Phase 1 — Verified Reference Feature Inventory & M3 Widget Studio Blueprint

## 1. Reference Application Overview
- **Reference Listing:** `https://play.google.com/store/apps/details?id=com.appslab.materialyou.widgetspro`
- **Public Name / Branding:** Material You Widgets (also marketed as *M3 Expressive Widgets*)
- **Developer:** AppsLab Co.
- **Stand-Alone Operation:** Runs natively via standard Android App Widgets (no KWGT required).
- **Observable System Requirement on Reference:** Android 12+ (`minSdk 31`); M3 Widget Studio targets **`minSdk = 26`** (Android 8.0) through **`targetSdk = 35`** (Android 15) with full Material You Dynamic Color (`Build.VERSION_CODES.S+`) and rich fallback tonal palettes on pre-Android 12 devices.

> **Verification Transparency Note:** Data below was gathered from indexed Google Play / app catalog summaries via web search. Live Chrome inspection of embedded screenshot pixel details was not available in this session (`DevToolsActivePort` not present), so all widget graphics, layouts, icons, and the 8-section M3 Widget Studio UI are engineered from original vector/Compose/Glance implementations matching the verified capabilities.

---

## 2. Verified Observable Widget Categories vs. M3 Widget Studio Implementation

| Category | Verified in Public Reference Listings | M3 Widget Studio Implementation (`WidgetCategory` Variants) |
| :--- | :--- | :--- |
| **Digital Clocks** | Yes — minimalist digital, aesthetic & Material You typography clocks | `DIGITAL_MINIMAL`, `DIGITAL_EXPRESSIVE` (split/bold M3), `DIGITAL_STACKED` |
| **Analog Clocks** | Yes — Pixel-style analog, **Petal** scalloped dial, **Dot Matrix** | `ANALOG_PIXEL`, `ANALOG_PETAL` (scalloped Canvas/Bitmap & Glance dial), `ANALOG_DOT_MATRIX` |
| **Date Widgets** | Yes — clean date & day displays | `DATE_PILL` (expressive day/date card) |
| **Calendar Widgets** | Yes — agenda and schedule trackers | `CALENDAR_AGENDA` (live `READ_CALENDAR` events + date header), `CALENDAR_MONTH` (interactive month grid) |
| **Weather Widgets** | Yes — current conditions, hourly/daily forecasts (compact & wide) | `WEATHER_COMPACT`, `WEATHER_FORECAST` (real Open-Meteo HTTPS API + optional GPS/city search) |
| **Battery Widgets** | Yes — real-time battery level & connected device indicators | `BATTERY_RING`, `BATTERY_PILL` (real `ACTION_BATTERY_CHANGED` level, charging source, temp/health; Bluetooth headset name/battery best-effort if BT permitted, else honest phone status) |
| **System Info Widgets** | Yes — **Screen Time**, device telemetry | `SYSTEM_STORAGE_RAM` (real `ActivityManager` + `StatFs`), `SYSTEM_SCREEN_TIME` (real `UsageStatsManager` with Usage Access flow) |
| **Search Widgets** | Yes — Material You styled search bars | `SEARCH_BAR` (M3 Expressive search pill + optional voice trigger launching real browser/web/voice intents) |
| **Music Widgets** | Yes — media playback controls (play, pause, next/previous) | `MUSIC_PLAYER` (real `MediaSessionManager` + `NotificationListenerService` metadata & transport controls) |
| **Quick-Access & Contacts** | Yes — Quick Settings toggles, Dynamic Shapes, **Contact shortcuts** | `QUICK_SETTINGS` (Wi-Fi/Internet panel, Bluetooth, Volume/DND panel, Display settings), `CONTACT_SHORTCUT` (real Android Contact picker `PickContact` launching dial/message) |
| **Photo Widgets** | Yes — customizable photo blocks with dynamic shapes | `PHOTO_FRAME` (persisted `content://` URI with Circle, Squircle, Petal, Clover, Pill, Rounded clipping) |
| **Health, Tools & Extras** | Yes — **Pedometer**, **Compass**, **Location**, **Quotes & Facts**, **Games** (Tic-Tac-Toe) | `PEDOMETER` (`TYPE_STEP_COUNTER` hardware sensor), `COMPASS` (`TYPE_ROTATION_VECTOR` / magnetometer), `LOCATION_STATUS` (reverse-geocoded city/coords on permission), `QUOTES_FACTS` (curated tap-to-cycle quotes/facts), `MINI_GAME_TTT` (interactive Home Screen Tic-Tac-Toe widget!) |

**Total Core Functional Widget Variants:** **22 distinct widget types** spanning all verified categories (plus per-instance size/theme/shape/layout permutations).

---

## 3. Customization Studio Controls (Section 4 Spec)
Every widget supports an interactive live-preview Configuration Studio with real functional persistence:
1. Background Color (custom HEX + Material You tonal tokens)
2. Text Color
3. Accent Color
4. Material You Dynamic Color toggle (`dynamicColorScheme` on Android 12+ / curated tonal fallback)
5. Theme Mode override (`Auto / System`, `Light`, `Dark`)
6. Font Family (`Sans`, `Serif`, `Monospace`, `Rounded Display`)
7. Font Size Scale (`0.75x` – `1.45x`)
8. Font Weight (`Light`, `Regular`, `Medium`, `Bold`)
9. Corner Radius (`0dp` – `36dp`) + Dynamic Shape selector (`Rounded`, `Circle`, `Pill`, `Squircle`, `Petal`, `Clover`)
10. Internal Padding (`8dp` – `28dp`)
11. Widget Opacity (`0.15f` – `1.0f`)
12. Layout Style (`Compact`, `Balanced`, `Split`, `Expressive`)
13. Content Alignment (`Start`, `Center`, `End`)
14. Icon Style (`Filled`, `Outlined`, `Tonal Badge`)
15. Date & Time Format (`12h` / `24h`, `EEE MMM d`, `dd/MM/yyyy`, `MMMM dd`)
16. Widget Dimensions (`2x1`, `2x2`, `4x1`, `4x2`, `4x4`) + Wallpaper-Aware Backdrop Switcher

---

## 4. Application Navigation Structure (8 Main Sections)
1. **Home** — Dynamic M3 hero, Wallpaper Palette / Dynamic Color card, Recently Used widgets, Quick Create actions.
2. **Widget Gallery** — Searchable catalog of all 22 widget variants with live previews & one-tap Studio launch.
3. **Categories** — Grouped showcase (Clocks, Weather & Time, Battery & System, Productivity & Calendar, Media & Search, Tools & Expressive Extras).
4. **Favorites** — Starred/pinned favorite widget configurations & presets.
5. **My Widgets** — Saved user configurations, Duplicate/Edit/Delete, Backup JSON export/share, plus active Android Home Screen (`appWidgetId`) bindings & instance re-assignment.
6. **Customization Studio** — Real-time Jetpack Compose preview canvas (with wallpaper-aware backdrop selector, size preview switcher, reset & save, and direct Home Screen Pin CTA).
7. **Settings** — Theme mode, Dynamic Color toggle, Language switcher (`System`, `English`, `Español`, `Français`, `العربية` RTL), Default 12h/24h & Celsius/Fahrenheit, Permissions dashboard, JSON Backup & Restore, Privacy Policy & Clear Data.
8. **About** — App version (`1.0.0`), M3 Widget Studio open-source / non-monetized mission, Attribution/Privacy summary, Home Screen setup guide.
