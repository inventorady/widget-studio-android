# PUBLIC DEMAND RESEARCH — Android Widget Ecosystem (Phase 9B)

**Methodology:** Public web research via `search_web` inspecting Google Play Material You widget reviews, Google/Android documentation, and third-party launcher comparisons (zero fabricated download counts or invented user percentages).

---

## 1. Documented Recurring User Needs & Review Insights

| Recurring User Demand | Public Evidence Observed | Launcher / OS Alternative & Constraint | How M3 Widget Studio Addresses It |
| :--- | :--- | :--- | :--- |
| **Manual Accent & Surface Overrides Alongside Dynamic Colors** | Play Store reviews for Material You widget apps frequently request overriding auto-extracted wallpaper accents manually without giving up dynamic defaults. | Pure Monet widgets lock colors to wallpaper; KWGT requires scripting. | Kept OS `Dynamic` Monet colors + added custom Bg/Text/Accent HEX pickers + `Material You Tonal Gradient` toggle. |
| **Smart Widget Stacks Without Launcher Lock-In** | Users praise Samsung One UI Smart Stacks for layering weather/calendar/battery in one slot (`sammobile.com`, `theintelligence.com`). | Stock Android / Pixel / Moto Launcher lacks native swipe-to-stack for third-party widgets; `ViewFlipper` inside Glance `RemoteViews` is inconsistent across OEMs. | Implemented `SMART_STACK` with interactive `‹` / `›` stack paging buttons, card counter, customizable active card set, and persisted `stackPageIndex`. |
| **Context-Aware "At a Glance" Routines** | Popular demand for widgets surfacing timely info (upcoming events, rain alerts, battery) depending on time & status. | System At-a-Glance has rigid rules and limited visual customization. | Built `ADAPTIVE_ROUTINE` with transparent user-configurable thresholds (low battery %, calendar event toggle, rain advisory, time-of-day routine). |
| **Interactive Productivity & Utility Widgets** | Reviews highlight real checkable lists (`Google Keep`, `TickTick`) and connectivity/battery diagnostics over static launcher shortcuts. | Standard shortcut widgets bounce straight into full apps on every tap. | Added interactive home-screen `HABIT_NOTE` checklists (`ToggleHabitAction` + streak tracking) and permission-minimal `NETWORK_DASHBOARD` (`ConnectivityManager`). |
| **Standalone Search & Animated Folders** | Users consistently ask for fast search across growing libraries and clean organization via interactive folders. | Default launcher folders lack 3D rotation, custom closed/opened shapes & transparency. | Already shipped searchable Gallery + rebuilt complete Folder Studio + `FolderOverlayActivity` (with 3D rotation & shape morphing). |
