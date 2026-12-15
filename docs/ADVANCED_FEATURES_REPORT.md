# ADVANCED FEATURES REPORT — M3 Widget Studio (Phase 6)

**Project:** `M3WidgetStudio` (`com.m3widgetstudio.app`)  
**Scope:** Phase 6 — Advanced Features & Complete Widget Experience against the verified `com.appslab.materialyou.widgetspro` reference inventory.

---

## 1. Newly Implemented Phase 6 Capabilities

1. **Android 11–15 Package Visibility (`<queries>` in `AndroidManifest.xml`):**
   - Added explicit `<queries>` intents for `ACTION_VIEW` (`https`), `ACTION_DIAL` (`tel`), and `ACTION_MAIN` + `CATEGORY_APP_CALENDAR` so web search, phone dialer shortcuts, and calendar launching resolve reliably on Android 11–15 (including Motorola Moto G45 5G) without requiring broad `QUERY_ALL_PACKAGES`.

2. **All-Day Calendar Event Fidelity (`WidgetModels.kt`, `CalendarSystemProvider.kt`, `M3WidgetPreviewCard.kt`, `M3GlanceWidget.kt`):**
   - Added `isAllDay: Boolean = false` to `CalendarEventSummary` and populated it directly from `CalendarContract.Instances`.
   - Updated both `CalendarAgendaPreview` (Compose preview) and `GlanceCalendarAgenda` (home-screen Glance widget) so all-day events show `"All day"` cleanly rather than localized UTC midnight timestamps.

3. **Stationary Pedometer Step Persistence Across Process Restarts (`PedometerSystemProvider.kt`):**
   - Added a `SharedPreferences("m3_sensor_cache")` cache (`last_steps`) fallback for `Sensor.TYPE_STEP_COUNTER` timeouts when the device is resting stationary, preserving the last observed hardware step count across app restarts while still reporting `sensorAvailable = false` when no hardware step sensor exists.

4. **Calendar & Usage Access Direct Home-Screen Actions (`QuotesAndGameEngine.kt`, `WidgetActions.kt`, `M3GlanceWidget.kt`):**
   - Added `SystemLaunchers.openCalendar(context)` opening `content://com.android.calendar/time/<now>` with fallback to `Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)`.
   - Added `OpenCalendarAction` and `OpenUsageAccessAction` (`Glance` `ActionCallback` classes).
   - Wired `OpenCalendarAction` to both `GlanceCalendarAgenda` and `GlanceCalendarMonth` home-screen widgets.
   - Wired `OpenUsageAccessAction` (`"Tap to enable ↗"`) directly on `GlanceScreenTime` when Usage Access permission is not yet granted.

5. **Direct Home-Screen Telemetry & Sensor Refresh Pills (`M3GlanceWidget.kt`):**
   - Added `↻` tap-to-refresh (`RefreshAllAction`) on `GlanceBattery` pill, `GlanceSystemTelemetry`, `GlancePedometer`, and `GlanceLocation` so users can trigger an immediate hardware/OS poll straight from the home screen alongside background refreshes.

6. **Per-Category Recommended Studio Defaults & Phone Contact Number Lookup (`CustomizationStudioScreen.kt`):**
   - Added `recommendedDefaultsFor(category)` and a dedicated **`Defaults`** quick action alongside `Reset`, `Save`, and `Pin` in `CustomizationStudioScreen.kt`, enabling one-tap category-tuned shape/typography/layout presets.
   - Upgraded `contactLauncher` to query `ContactsContract.Contacts._ID`, `DISPLAY_NAME`, `HAS_PHONE_NUMBER`, and `CommonDataKinds.Phone.NUMBER` for real dialer-ready favorite contact shortcuts.

7. **Weather Preview & Glance Inline Alignment (`M3WidgetPreviewCard.kt`):**
   - Updated `WeatherPreview` to display `"${weather.conditionLabel} • ${weather.humidityPercent}%"` inline, matching `GlanceWeather` rendering.

---

## 2. Existing Phases 1–5 Capabilities Preserved & Refined
- All 25 `WidgetCategory` definitions across 6 `WidgetCategoryGroup`s and 4 responsive `GlanceAppWidget` receivers (`Compact`, `Wide`, `Large`, `Universal`) remain intact.
- Full 16-control customization engine (`WidgetConfig`), WCAG contrast warning guard, 5 curated wallpaper palettes, Material You dynamic colors, Room DAO persistence, keyed multi-instance `WidgetBindingEntity` isolation, and validated JSON backup/restore (`M3BackupCodec`) remain fully operational.
