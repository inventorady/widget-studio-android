# WIDGET ENGINE ARCHITECTURE — M3 Widget Studio

## 1. Hybrid Glance + Native `RemoteViews` Architecture
**M3 Widget Studio** uses **Jetpack Glance (`androidx.glance:glance-appwidget:1.1.1`)** paired with native Android `RemoteViews` components (`TextClock`, `API 31+ <AnalogClock>`) and offscreen Bitmap Canvas rendering (`WidgetBitmapFactory`) to deliver both **zero-battery live clock ticking** and expressive **Material 3 geometry** across Android 8.0 (`API 26`) through Android 15 (`API 35`).

---

## 2. Manifest & Receiver Topology (`AndroidManifest.xml`)
| Receiver Class | XML Metadata (`res/xml/`) | Default `targetCellWidth × Height` | Resizability & Features | Default Fallback Category |
| :--- | :--- | :---: | :--- | :--- |
| `M3CompactWidgetReceiver` | `widget_info_compact.xml` | `2×2` (`min 110×110dp`) | `horizontal\|vertical`, `reconfigurable` | `BATTERY_RING` |
| `M3WideWidgetReceiver` | `widget_info_wide.xml` | `4×2` (`min 250×110dp`) | `horizontal\|vertical`, `reconfigurable` | `DIGITAL_EXPRESSIVE` |
| `M3LargeWidgetReceiver` | `widget_info_large.xml` | `4×4` (`min 250×250dp`) | `horizontal\|vertical`, `reconfigurable` | `CALENDAR_MONTH` |
| `M3UniversalWidgetReceiver` | `widget_info_universal.xml` | `3×2` (`min 180×110dp`, `minResize 110×110dp`) | `horizontal\|vertical`, `reconfigurable` | `DIGITAL_MINIMAL` |

- **Responsive Breakpoints (`SizeMode.Responsive`):** `110×110`, `180×110`, `250×110`, `250×180`, `250×250 dp`.
- **Supporting Components:**
  - `WidgetConfigureActivity` (`exported="true"`, `APPWIDGET_CONFIGURE` intent filter)
  - `PinWidgetReceiver` (`exported="false"`, handles `AppWidgetManager.requestPinAppWidget` confirmation callback)
  - `M3SystemEventReceiver` (`exported="true"`, listens for `TIME_SET`, `TIMEZONE_CHANGED`, `DATE_CHANGED`, `MY_PACKAGE_REPLACED`, and `BOOT_COMPLETED` with `RECEIVE_BOOT_COMPLETED`)
  - `WidgetRefreshWorker` (WorkManager 30-minute `PeriodicWorkRequest` with `ExistingPeriodicWorkPolicy.KEEP`)
  - `SearchOverlayActivity` (`exported="false"`, translucent search overlay launched directly by Search Bar widget)
  - `M3MediaNotificationListener` (`BIND_NOTIFICATION_LISTENER_SERVICE`, optional live media session inspection)

---

## 3. Instance Isolation & Resilience
- **Per-Instance Binding (`widget_bindings` Room table):** Each launcher widget `appWidgetId` binds independently to a `savedWidgetId` plus a full serialized JSON snapshot (`configSnapshotJson`).
- **Safe Design Deletion:** Deleting a saved design in Studio / My Widgets preserves `configSnapshotJson` on existing `widget_bindings` rows so already placed home-screen widgets keep rendering cleanly.
- **Launcher Widget Deletion:** Removing a widget from the home screen fires `BaseM3WidgetReceiver.onDeleted`, calling `widgetRepository.unbindInstance(appWidgetId)` without deleting saved Studio designs or presets.
- **Per-Instance Weather Cache:** `StudioPreferences.cachedWeatherForFlow(city, useGps)` keys cached Open-Meteo weather by normalized city / GPS mode (bounded to 12 locations) so multiple Weather widgets on the same home screen track independent cities and units (`°C` vs `°F`).
