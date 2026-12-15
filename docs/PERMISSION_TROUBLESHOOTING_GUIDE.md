# Permission & OEM Troubleshooting Guide

## Runtime & System Diagnostic Wizard (`TroubleshootingWizardScreen.kt`)
Accessible directly from **Home → Permission & OEM Troubleshooting Wizard** and **Settings → Optional Device Permissions**.

| Diagnostic Check | Android API Used | Purpose |
|---|---|---|
| **Battery Optimization Exemption** | `PowerManager.isIgnoringBatteryOptimizations(packageName)` | Prevents OS Doze/OEM task killers from freezing WorkManager widget syncs |
| **Bluetooth Peripheral Battery** | `Manifest.permission.BLUETOOTH_CONNECT` (API 31+) / `BLUETOOTH` | Lets `BluetoothBatteryProvider` list connected earbuds/smartwatch peripherals |
| **GPS Weather & Location** | `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` | Optional auto-location Open-Meteo forecasts (manual city always works offline of GPS) |
| **Calendar Agenda / Month** | `Manifest.permission.READ_CALENDAR` | Optional read-only upcoming calendar events |
| **Hardware Step Counter** | `Manifest.permission.ACTIVITY_RECOGNITION` | Reads `Sensor.TYPE_STEP_COUNTER` on Android 10+ |
| **Media Notification Listener** | `Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS` | Optional active track title/artist alongside Play/Pause/Skip buttons |
| **Screen Time Usage Access** | `Settings.ACTION_USAGE_ACCESS_SETTINGS` | Optional daily usage minutes & top app display |

## Verified OEM Behavior & Guidance
- **Motorola Moto G45 5G (Hello UI / MyUX)**: Set **App Info → App battery usage → Unrestricted**. Long-press home screen → Widgets → place & resize any `M3 Studio` widget.
- **Samsung One UI**: Remove M3 Widget Studio from **Sleeping / Deep sleeping apps** under Device Care → Battery.
- **Xiaomi HyperOS / MIUI**: Enable **Autostart** and set Battery Saver to **No restrictions**.
- **OnePlus / Oppo**: Allow background activity and auto-launch under App Battery Management.

## Lock Screen & AOD Reality Check
Standard Android handsets do not grant third-party `AppWidgetProvider` widgets arbitrary interactive placement on the System Always-On Display (AOD) or OEM lock screens outside supported API contexts (`widgetCategory="home_screen"` is retained honestly without broken promises). High-contrast AMOLED themes are provided for dark home setups.
