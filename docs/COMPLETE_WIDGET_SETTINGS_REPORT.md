# COMPLETE WIDGET SETTINGS REPORT — M3 Widget Studio (Phase 5)

Audits every customization setting across all **25 implemented widget categories** against `WIDGET_CATALOG.md`, `USER_INPUTS_AND_SETTINGS.md`, and `WIDGET_SETTINGS_MAPPING.md`.

---

## 1. Completed Settings Connected End-to-End (Preview + Room/DataStore + Home Screen)

| Setting Group | Setting Controls | Compose Preview Behavior | Home-Screen Glance Behavior |
| :--- | :--- | :--- | :--- |
| **Material You & Theme** | `useMaterialYouDynamic`, `wallpaperPaletteId` (`system_dynamic` on Android 12+ + 5 curated tonal palettes), `themeOverride` (`Auto`, `Light`, `Dark`) | `resolveWidgetColors(context, config, sysDark)` drives live animated preview colors | `WidgetBitmapFactory.resolveColors` + `WidgetBitmapFactory.createBackground` render exact active palette colors |
| **Custom Colors & Contrast** | Background, Text & Accent HEX/RGB pickers (`ColorPickerModal`) + WCAG Contrast Ratio check (`WidgetFormattingUtils.contrastRatio`) | Updates background fill, border tint, primary text, muted subtitle & accent color live | Same HEX integers applied to Canvas fill bitmap, Glance `ColorProvider`s, and RemoteViews clocks |
| **Shape, Spacing & Opacity** | Allowed shapes per widget (`Rounded`, `Circle`, `Pill`, `Squircle`, `Petal`, `Clover`), `cornerRadiusDp` (`0–36dp`), `internalPaddingDp` (`8–28dp`), `opacity` (`15%–100%`) | `toComposeShape()` / `scallopedShape()` + modifier `.padding()` + `.copy(alpha = opacity)` | `WidgetBitmapFactory.buildShapePath()` + `Canvas` alpha + outer Glance box padding |
| **Dimensions** | Per-widget `supportedSizes` (`2×1`, `2×2`, `4×1`, `4×2`, `4×4`) | Gallery & Studio scale preview card height/width proportionally | Launcher targets `M3CompactWidget` / `Wide` / `Large` / `Universal` + `SizeMode.Responsive` buckets |
| **Typography** | `fontFamily` (`Sans`, `Serif`, `Mono`, `Rounded Display`), `fontSizeScale` (`0.75x–1.45x`), `fontWeight` (`Light`..`Bold`) | Applied to text elements across every typography-capable preview | Applied to Glance `TextStyle`, `RemoteViews` `TextClock` (`TYPEFACE_SANS`/`SERIF`/`MONOSPACE`), and `sp` sizing |
| **Layout & Alignment** | `layoutMode` (`Compact`, `Balanced`, `Split`, `Expressive` filtered per widget), `alignment` (`Start`, `Center`, `End`) | Rearranges split/compact clocks, Date Pill badge visibility, Weather 4-day strip, Compass label & alignment | Mirrors the same `Compact` vs `Balanced`/`Expressive`/`Split` rules and `glanceAlignment()` across Glance widgets |
| **Icon Style** | `iconStyle` (`Filled`, `Outlined`, `Tonal Badge`) filtered to the 12 widgets containing icons | `StyledBadgeIcon` renders solid circle, outlined square, or tonal square badge | `WidgetBitmapFactory.createStyledIconBitmap` (48/64px Canvas vector paths) + Quick Toggles / Contact badge styling |
| **Date & Time Options** | `dateFormat` (4 `SimpleDateFormat` patterns), `use24Hour`, `showSeconds` (Digital seconds + Analog second hand) | Updates clock/date strings live and draws/hides analog second hand every 1000ms | `TextClock` `setFormat12Hour`/`24Hour`, Android 12+ `<AnalogClock>` `setSecondHandTintList`, and Canvas dial second hand |
| **Widget-Specific Sources** | Weather (`weatherCity`, `weatherUseGps`, `weatherUseCelsius`), Photo (`OpenDocument`), Contact (`PickContact`), Quote Index, Tic-Tac-Toe State | Live Open-Meteo fetch, cropped masked image preview, contact monogram/name | Keyed `W_KEYED_MAP` weather cache, `loadShapedPhoto`, tap-to-dial or fallback to Studio when unconfigured |

---

## 2. Explicit Scope Notes & Pending / Excluded Items
1. **Calendar Month Custom Offset:** Deliberately kept on the current real calendar month; custom month-browsing buttons inside the launcher widget were excluded as unverified in Phase 1 metadata.
2. **Bluetooth Peripheral / Earbuds Battery Telemetry:** Excluded from standalone widget implementation due to Android OEM/BLE headset telemetry restrictions.
3. **Typography True Custom Font File / Light Weight on `TextClock`:** Android launcher `RemoteViews` `TextClock` natively supports system `sans-serif`, `serif`, and `monospace` layouts (`widget_text_clock_{sans,serif,mono}.xml`); framework `TextClock` does not expose arbitrary `LIGHT` weight without custom TTF bundling (excluded to keep APK lightweight and Play-friendly).
4. **Live Physical Device Verification:** Pending Moto G45 5G connection (`adb devices -l` attached count = 0).
