# Screenshots — Capture Status & Manual Checklist

> **Current Status:** Real-device screenshots are **not yet included** because no physical Android device or emulator (`adb devices -l`) was connected during GitHub repository preparation. Stock or synthetic placeholder images have deliberately **not** been added.

To add real screenshots from your **Motorola Moto G45 5G** (Android phone):

1. Enable **USB Debugging** on the phone and connect via USB (`adb devices` should list your device).
2. Install the latest APK:
   ```powershell
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
3. Capture screens into this `screenshots/` folder (for example with `adb exec-out screencap -p > screenshots/<name>.png`):
   - [ ] `01-home-dashboard.png` — Main Home dashboard
   - [ ] `02-widget-gallery.png` — Widget Gallery & categories
   - [ ] `03-clock-widgets.png` — Clock designs (Analog 3D, Flip, World Clock)
   - [ ] `04-weather-widgets.png` — Live Weather & Dial widgets
   - [ ] `05-search-bar-studio.png` — Search Widget Studio (20+ designs, color & shortcut controls)
   - [ ] `06-folder-designs.png` — Interactive Folder Studio & rotating folder overlay
   - [ ] `07-color-customization.png` — Color Studio (HEX/RGB picker & palettes)
   - [ ] `08-animation-previews.png` — Animation settings & live Compose preview
   - [ ] `09-homescreen-widgets.png` — Actual pinned widgets running on the Motorola Moto G45 5G home screen
4. Once captured, embed them in the root `README.md` under Section 7 (`Application Screenshots`) using relative Markdown paths (`screenshots/01-home-dashboard.png`, etc.).
