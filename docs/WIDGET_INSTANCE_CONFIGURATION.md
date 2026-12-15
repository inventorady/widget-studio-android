# WIDGET INSTANCE CONFIGURATION — Multi-Instance Isolation & Persistence

## 1. Per-Instance Architecture
M3 Widget Studio decouples **Saved Widget Templates/Designs (`saved_widgets`)** from **Placed Home-Screen Instances (`widget_bindings`)**:

- Each launcher instance receives a unique Android `appWidgetId` (`Int > 0`).
- Placing two copies of the same starter design (e.g., two `WEATHER_FORECAST` or `DIGITAL_EXPRESSIVE` widgets) creates two distinct rows in `widget_bindings` keyed by `appWidgetId`.

---

## 2. Independent Customization Guarantee (`saveForInstance`)
Implemented in `M3WidgetRepository.saveForInstance(appWidgetId, config)`:
1. Tapping a home-screen widget launches `MainActivity` with a unique explicit `Intent` action (`"com.m3widgetstudio.EDIT_INSTANCE_$appWidgetId"`) carrying both `EXTRA_WIDGET_ID` and `EXTRA_APP_WIDGET_ID` (preventing Android `PendingIntent` collisions between sibling instances).
2. Studio displays `"Home Screen Instance #$appWidgetId (Independent)"`.
3. When saving:
   - If the source design is a **starter preset** (`isPreset == true`) OR **shared by another active `appWidgetId`**, `saveForInstance()` automatically allocates a new UUID + dedicated configuration (`"<Name> (#<appWidgetId>)"`), binds ONLY `#appWidgetId` to it, and leaves all other placed instances and starter presets completely unchanged.
   - If `#appWidgetId` already owns an exclusive custom design, updates it in place and syncs its snapshot.
4. For **Weather widgets**, `StudioPreferences.cachedWeatherForFlow(city, useGps)` keys cached forecasts in `W_KEYED_MAP` (bounded to 12 cities) so refreshing `"London"` never overwrites `"Tokyo"` on another instance.

---

## 3. Lifecycle Cleanup Rules
- **Removing a Widget From Launcher (`BaseM3WidgetReceiver.onDeleted`):** Deletes only that `appWidgetId` row from `widget_bindings`; saved designs in `My Widgets` remain intact.
- **Deleting a Design in App (`M3WidgetRepository.deleteWidget`):** Ensures placed `widget_bindings` rows retain a complete serialized `configSnapshotJson` before deleting from `saved_widgets`, so placed home-screen widgets keep rendering seamlessly (`"Preserved Snapshot"`).
- **Orphaned Binding Sweep (`M3WidgetStudioApp.onCreate` -> `cleanupOrphanedBindings`):** Queries `WidgetUpdateCoordinator.getAllActiveAppWidgetIds(context)` across all 4 receivers and removes any stale rows from `widget_bindings` left behind if the OS/launcher removed widgets while the app was inactive.
- **Reboot Persistence (`M3SystemEventReceiver` + `BOOT_COMPLETED`):** Reschedules `WidgetRefreshWorker` and triggers `WidgetUpdateCoordinator.updateAll(context)` immediately on device boot.
