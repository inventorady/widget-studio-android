# Deep Customization Engine & Sync

## Shared Styling Model
Every visual knob in `CustomizationStudioScreen` writes to `WidgetConfig` and is rendered equivalently by:
1. **Compose Live Preview** (`ui/components/M3WidgetPreviewCard.kt`)
2. **Home-Screen Jetpack Glance Renderer** (`widget/M3GlanceWidget.kt` + `widget/WidgetBitmapFactory.kt`)

## Customization Controls Supported
- **Background Modes (`BackgroundStyle`)**:
  - `SOLID`: Flat solid surface (`backgroundColorHex` + `opacity`) or legacy `useTonalGradient` blend.
  - `GRADIENT`: Linear tonal gradient from `bgHex` to `surfaceVariantHex`.
  - `TRANSPARENT`: Reduced surface alpha (`5%–35%`) for glass-over-wallpaper clarity.
  - `FROSTED_TONAL`: Multi-stop tonal gradient blended with a semi-translucent frosted highlight & crisp edge highlight (implemented compatibly across Android versions without relying on restricted real-time backdrop blur RenderEffects inside launcher `RemoteViews`).
- **Borders & Strokes**: `borderWidthDp` (`0dp..6dp`) and custom `borderColorHex` (`ColorSlot.BORDER` picker).
- **Color Studio**: Material You OS Dynamic (`wallpaperPaletteId = "system_dynamic"` on Android 12+), 5 curated wallpaper palettes, custom Hex picker with WCAG contrast warning `< 3.0:1`.
- **Shapes & Spacing**: `ROUNDED`, `SQUIRCLE`, `PILL`, `CIRCLE`, `PETAL` (10-lobe scallop), `CLOVER` (4-lobe scallop), `cornerRadiusDp` (`0..36dp`), `internalPaddingDp` (`8..28dp`), `opacity` (`15%..100%`).
- **Typography & Layout**: `SANS`, `SERIF`, `MONO`, `ROUNDED_DISPLAY`; weights `LIGHT`, `REGULAR`, `MEDIUM`, `BOLD`; `fontSizeScale` (`0.75x..1.45x`); `WidgetAlignment`, `WidgetLayoutMode`, `WidgetIconStyle`.
- **Serialization & Migration**: Room v4 columns + `M3BackupCodec.kt` preserve and sanitize every field (bounding floats, stripping control chars, validating hex colors).
