# WIDGET CONFIGURATION FLOW — End-to-End Home Screen Lifecycle

## Flow A: Customize In-App First -> Pin to Home Screen
1. User opens **M3 Widget Studio** (`MainActivity`) and selects any template from **Home**, **Widget Gallery** (including per-card size chips), **Categories**, **Favorites**, or **My Widgets**.
2. Studio opens `CustomizationStudioScreen` with only that category's applicable controls (`WidgetCategory.customizationSpec()`).
3. Every change updates `M3WidgetPreviewCard` instantaneously over the selected wallpaper backdrop (including Android 12+ `OS Wallpaper`).
4. User taps **Save** -> `M3WidgetRepository.saveWidget()` writes `SavedWidgetEntity` to Room (`m3_widget_studio.db`), updates existing `widget_bindings` snapshots, and calls `WidgetUpdateCoordinator.updateAll()`.
5. User taps **Pin** -> `LauncherGuideSheet` offers:
   - **Direct Pin (Android 8.0+ supported launchers):** Calls `AppWidgetManager.requestPinAppWidget` targeting the matching size receiver (`M3CompactWidgetReceiver`, `M3WideWidgetReceiver`, or `M3LargeWidgetReceiver`) with a `PendingIntent` to `PinWidgetReceiver`. Upon launcher confirmation, `PinWidgetReceiver` calls `bindInstance(appWidgetId, savedWidgetId, providerKey)` and renders immediately.
   - **Fallback / Manual Guide:** If a launcher blocks direct pinning, clear 3-step widget picker guidance is shown instead of claiming automatic placement.

## Flow B: Android Launcher Widget Picker -> Configure / Reconfigure
1. User long-presses home screen -> **Widgets** -> drags `M3 Studio • Compact (2×2)`, `Wide (4×2)`, `Large (4×4)`, or `Universal` onto desktop.
2. Android launcher opens `WidgetConfigureActivity` (`APPWIDGET_CONFIGURE`).
3. When reconfiguring an existing home widget (`widgetFeatures="reconfigurable"`), `WidgetConfigureActivity` resolves and displays the **Currently assigned** design banner plus a quick link to open the full Studio.
4. Selecting any saved widget and tapping **Apply** calls `bindInstance(appWidgetId, cfg.id, "Configured")`, triggers `WidgetUpdateCoordinator.updateAll()`, and returns `RESULT_OK` with `EXTRA_APPWIDGET_ID`.

## Flow C: Lifecycle, Resizing, Deletion & Reboot Persistence
- **Edit Existing Saved Design:** Saving edits in Studio refreshes all bound launcher widgets sharing that design immediately.
- **Resize on Home Screen:** `SizeMode.Responsive` adjusts layout automatically (`CALENDAR_MONTH` gracefully switches to compact `Agenda` below `175dp` height; `WEATHER_FORECAST` hides 4-day strip in `COMPACT` mode).
- **Widget Tap -> Re-customize:** Tapping widget body launches `MainActivity` with `EXTRA_WIDGET_ID` straight to that widget in Studio (unless intercepted by explicit interactive buttons like Music, Search, Weather `↻`, Toggles, Quotes, Compass, or Tic-Tac-Toe cells).
- **Reboot Persistence:** All bindings & configs live in Room (`widget_bindings`, `saved_widgets`) and DataStore (`m3_widget_studio_prefs`). After device restart, launcher `APPWIDGET_UPDATE` and `M3SystemEventReceiver` (`BOOT_COMPLETED`) reschedule `WidgetRefreshWorker` and refresh every placed instance cleanly.
