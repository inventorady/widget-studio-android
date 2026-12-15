# Smart Battery, Bluetooth & Weather Dashboard

## 1. Bluetooth & Phone Battery Hub (`BLUETOOTH_BATTERY`)
- Implemented by `BluetoothBatteryProvider.kt` and `BatterySystemProvider.kt`.
- **Phone Battery**: reads `BatteryManager` sticky broadcast for charge percentage, AC/USB/Wireless charging source, and battery temperature.
- **Bluetooth Peripherals**:
  - Checks `BLUETOOTH_CONNECT` (Android 12+ / API 31+) or `BLUETOOTH` (API <= 30) plus `BluetoothAdapter.isEnabled`.
  - Queries connected bonded peripherals and GATT-connected devices (`BluetoothProfile.GATT`).
  - Reads battery percentage via `BluetoothDevice.getBatteryLevel()` only when a valid `0..100` integer is returned by Android; otherwise stores `batteryPercent = null` and displays `"Battery unavailable"`. **Never fabricates battery percentages.**
- **Strict Honesty Note**: Android does not expose separate left/right earbud or case battery levels through public AOSP `BluetoothDevice` APIs across all OEMs without vendor-specific AT extensions or Companion Device protocols; those unavailable splits are not faked.

## 2. Device Storage & Memory (`SYSTEM_STORAGE_RAM`)
- `DeviceSystemProvider` distinguishes:
  - Internal device storage (`StatFs` free/total GB on `/data`)
  - Device RAM (`ActivityManager.MemoryInfo` `totalMem` / `availMem`).

## 3. Live Daily Weather, Hourly Forecast & US AQI (`WEATHER_COMPACT`, `WEATHER_FORECAST`)
- `WeatherApiService.kt` queries `https://api.open-meteo.com/v1/forecast` with:
  - `current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m`
  - `hourly=temperature_2m,weather_code&forecast_hours=8`
  - `daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=4`
- Best-effort US Air Quality Index (`us_aqi`) is fetched from `https://air-quality-api.open-meteo.com/v1/air-quality` inside a `runCatching` block (`aqiUs = null` on failure, never fabricating AQI).
- Network timeouts, SSL errors, and permission denials are handled cleanly without crashing.
