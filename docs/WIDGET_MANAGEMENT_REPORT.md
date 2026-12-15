# WIDGET MANAGEMENT REPORT — M3 Widget Studio (Phase 6)

**Scope:** Multi-instance widget binding lifecycle, customization isolation, Studio workflow controls, and backup/restore reliability.

---

## 1. Per-Instance Architecture (`appWidgetId` Isolation)
- Every placed home-screen widget instance is tracked in Room (`WidgetBindingEntity`) keyed by its Android `appWidgetId`.
- Editing a shared starter preset from a placed widget's reconfiguration flow (`WidgetConfigureActivity` -> `CustomizationStudioScreen`) calls `M3WidgetRepository.saveForInstance(appWidgetId, config)`, creating an independent saved design copy (preserving the original preset and all other placed widget instances).
- Deleting a saved design (`deleteWidget`) preserves the resolved snapshot on already-placed home-screen instances so existing launcher widgets never break unexpectedly.
- `cleanupOrphanedBindings` removes stale DB bindings when `AppWidgetManager` confirms widget IDs were removed from the home screen or after `onDeleted`.

---

## 2. Studio Management Controls (Phase 6 Upgrade)
- **`Defaults` *(New Phase 6)*:** Applies category-tailored styling via `recommendedDefaultsFor(cat)` in `CustomizationStudioScreen.kt` (distinct defaults per widget family rather than a single generic reset).
- **`Reset`:** Restores the original loaded preset/instance baseline.
- **`Save`:** Persists the `WidgetConfig` into Room (`SavedWidgetEntity`), marks `isRecent` / timestamp, and refreshes bound Glance instances.
- **`Pin`:** Triggers Android 8.0+ (`requestPinAppWidget`) launcher pinning workflow with step-by-step fallback guidance when custom launchers restrict direct pinning.
- **Live Contact Selection:** `contactLauncher` resolves `ContactsContract.Contacts._ID`, `DISPLAY_NAME`, `HAS_PHONE_NUMBER`, and `CommonDataKinds.Phone.NUMBER` so favorite contact widgets retain dial-capable phone URIs independently per instance.

---

## 3. Backup, Export & Restart Persistence
- `M3BackupCodec` exports/imports saved widget configurations, favorites, and user settings using versioned JSON validated before applying.
- Pedometer stationary step fallback (`SharedPreferences("m3_sensor_cache")` -> `"last_steps"`) and keyed weather cache survive process termination and device reboots alongside `BOOT_COMPLETED` receiver coordination.
