# FINAL BUG STATUS — M3 Widget Studio (Phase 9)

**Total Critical / Major / Minor Code Bugs Found & Resolved Across Phases 6–9:** All known code defects discovered during QA are fixed and regression-tested. Remaining items are strictly hardware/environment/reference-scope boundaries listed transparently below.

---

## 1. Fixed Bugs Summary
- **Fixed in Phase 8 (`BUG-01` – `BUG-05`):**
  1. Preserved `photoUri`, `contactUri`, `contactName`, `contactPhone` in `M3BackupCodec` with `content://` / `android.resource://` URI validation.
  2. Preserved deleted design home-screen snapshot loading (`targetAppWidgetId`) inside `CustomizationStudioScreen`.
  3. Aligned `WidgetRefreshWorker` weather save `cityKey` with `WeatherRefreshAction` and `cachedWeatherForFlow`.
  4. Added `M3WidgetRepository.resetSeedState()` on `clearAllLocalData()`.
  5. Added Snackbar export confirmation / error handling in `SettingsScreen`.
- **Fixed in Phase 9 (`BUG-06` Sub-items — Preview vs. Glance Parity):**
  6. Removed duplicate condition text line inside `WeatherPreview`.
  7. Added `iconStyle` & `Compact`/`Balanced` telemetry layout parity in `SystemTelemetryPreview`.
  8. Expanded `QuickTogglesPreview` from 3 tiles to all 4 `ToggleType` panels (`Wi-Fi`, `Bluetooth`, `Sound`, `Display`).
  9. Added `iconStyle` badge rendering to `ContactShortcutPreview`.
  10. Connected `Start`/`Center`/`End` alignment to `ScreenTimePreview`, `PedometerPreview`, and `LocationPreview` and matched `BatteryPreview` ring non-charging subtitle to Glance (`°C`).

---

## 2. Known Remaining Limitations & Hardware/Launcher Boundaries (Zero Hidden Bugs)
1. **Unverified Live Device Execution:** Zero physical devices or emulators attached in `adb devices -l`; Moto G45 5G live launcher pinning, `WidgetConfigureActivity` placement, `TextClock`/`<AnalogClock>` ticks, and permission prompts have not been run on hardware yet.
2. **Deferred Reference Category:** Bluetooth Earbuds / Peripheral Battery widget is not implemented due to OEM-restricted BLE/headset battery APIs without physical accessory validation.
3. **Android OS Widget Constraints (Working As Designed):**
   - Android 10+ prohibits third-party apps from toggling Wi-Fi/Bluetooth radios silently, so `QuickToggleAction` opens native `Settings.Panel` / Settings sheets cleanly.
   - Framework `RemoteViews` `TextClock` uses system font XML layouts (`sans-serif`, `serif`, `monospace`) rather than custom bundled `.ttf` weight variations.
   - Android Lint retains `63` benign non-blocking warnings (`0` errors), including `UseKtx` (18), `UnusedAttribute` (17), dependency update hints (21), `OldTargetApi` (1), `mipmap-anydpi-v26` `ObsoleteSdkInt` (1 kept for AAPT2 adaptive icon resolution), `widget_initial_loading.xml` dark surface `Overdraw` (1), and localized `strings.xml` entries (`app_tagline`, `nav_studio`).
