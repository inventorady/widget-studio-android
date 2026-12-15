# SCREEN BREAKDOWN — Reference App & Target Application Architecture

## 1. Observable Reference Screens (`com.appslab.materialyou.widgetspro`)
Based on public Play Store metadata and app directory summaries:
- **Verified Screens/Tabs in Reference:**
  1. **Explore / Home Tab:** Displays featured Material You widget layouts, new additions, and trending sets. *(Exact pixel arrangement and card aspect ratios unknown without raw screenshots.)*
  2. **Categories Tab:** Filters widgets by category (Clocks, Weather, Quick Settings, Battery/Device Info, Photos, Quotes/Productivity).
  3. **Wallpapers Tab:** Browsable collection of 500+ theme-matching wallpapers designed for Material You color extraction.
  4. **Widget Picker / Configuration Flow:** Native Android widget picker entry (`no KWGT required`) with tap-to-add flow, shape selection (`dynamic shapes`), and color/accent adjustment.
- **Unverified / Unknown Reference UI Details:**
  - Exact visual layout of the reference's **Widget Detail** screen vs inline quick-config sheet.
  - Exact contents of the **Settings** and **About** pages (e.g., whether the reference exposes a toggle for 12h/24h globally or per-widget).
  - Because `com.appslab.materialyou.widgetspro` is a **$1.99 paid app**, no separate in-app "Upgrade / Paywall" modal is confirmed inside the Pro SKU.

---

## 2. Target 8-Section Navigation Map (Project Specification)
Per the M3 Widget Studio architecture requirement, all **8 main sections** will be structured cleanly using Material 3 `Scaffold`, top app bar actions, and a bottom `NavigationBar`:

| Section | Entry Point | Core Purpose & Interactive Elements | Empty / Loading / Error States |
| :--- | :--- | :--- | :--- |
| **1. Home** | Bottom Tab 1 (`Home`) | Featured Material You live preview over selected wallpaper backdrop; quick wallpaper palette strip (with Android 12+ live dynamic option); Recently Used widget carousel; hub shortcuts to Categories, Favorites, My Widgets, Settings & About. | Shows featured default template if user cleared saved library; displays banner notices smoothly. |
| **2. Widget Gallery** | Bottom Tab 2 (`Gallery`) | Full searchable catalog of all 25 functional widget variants (`TextField` search + horizontal `FilterChip` group strip), each rendered with a **live** Compose preview over wallpaper backdrop + `Studio` button. | Empty search card with clear-query guidance when filter yields zero matches. |
| **3. Categories** | Bottom Tab 3 (`Categories`) | 6 grouped Material 3 category cards (*Clocks*, *Weather & Date*, *Battery & System*, *Calendar & Notes*, *Media & Search*, *Tools & Expressive*) listing every widget chip inside each group and deep-linking to filtered Gallery or directly into the Studio. | All 6 static curated groups always available offline. |
| **4. Favorites** | Bottom Tab 4 (`Favorites`) | Dedicated view of user-starred widget configurations for fast access to Edit, Unfavorite, Duplicate, or Pin to Home Screen. | Expressive starred empty state ("No Favorite Widgets Yet") with button jumping to Widget Gallery. |
| **5. My Widgets** | Bottom Tab 5 (`My Widgets`) | Saved custom designs & presets filterable by `All`, `Presets`, `Custom`; per-card Edit, Favorite, Duplicate, Share JSON, Safe Delete, and Pin; plus **Active Home-Screen Instances (`appWidgetId`)** panel supporting per-instance reassignment. | Empty library card with direct CTA to open Customization Studio. |
| **6. Customization Studio** | Action from Home / Gallery / Categories / Favorites / My Widgets / `LauncherGuide` | Live realistic wallpaper preview updating instantaneously on every slider/chip change across sizes (`2×1`..`4×4`); all **16 customization controls** (Dynamic colors, Light/Dark/Auto, Background/Text/Accent pickers, 4 fonts, scale, weight, 6 dynamic shapes, corner radius, padding, opacity, layout, alignment, icon style, date/time format) + Reset, Save, and Pin CTAs; plus photo/contact/weather pickers where applicable. | Graceful feedback when permissions (Location/Contacts/Storage) are denied; Reset restores baseline without losing saved DB state until Save. |
| **7. Settings** | Top-Bar Action / Home / Drawer | Theme Mode (`System`, `Light`, `Dark`), Material You Dynamic Color toggle, Language switcher (`System`, `English`, `Español`, `Français`, `العربية` RTL), Reduced Motion toggle, Default 24h & °C/°F defaults, Weather city/GPS setup, Optional Permissions panel, JSON Backup Export/Import/Paste, Privacy Policy & Data Wipe, and Honest Feedback links. | Displays offline/network error banners safely while preserving cached weather; disables unsupported system dialogs gracefully. |
| **8. About** | Settings / Home Menu | App logo, Version Name & Code, standalone Material You mission statement, free/no-ads transparency, third-party Open-Meteo API disclosure, Launcher Setup Guide launcher, links to Privacy Policy and Feedback. | Static local screen — always renders cleanly offline. |
| **Sub-Screens** | Inside `Settings` / `About` / Launcher | **Privacy Policy Screen** (full local/HTTPS/permission breakdown + confirmed *Clear All Local Data*), **Feedback & Bug Report Screen** (validated form handing off to Email/Share/Local File), **Launcher Guide Bottom Sheet** (Direct Pin + Manual step-by-step launcher walkthrough), and **Widget Configure Activity** (launched by Android launcher when placing a new widget instance). | Input validation errors inline; file/email intent fallbacks verified cleanly. |
