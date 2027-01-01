# SlateDrive Changelog

All notable changes and releases for the SlateDrive vehicle launcher.

## [2.0.1] - 2027-01-01

### Fixed
* **True Pitch-Black AMOLED Mode**: Removed the radial gradient and blue wave wallpaper overlay when AMOLED mode is active, set background, surface, `surfaceVariant`, and card container tones (`surfaceContainerLowest`, `surfaceContainerLow`, `surfaceContainer`) to `#000000` with transparent `surfaceTint`, and lowered elevated container and container accent tones for OLED displays.
* **AMOLED Hairline Card Borders & Settings Divider**: Added subtle `1.dp` hairline borders (`outlineVariant`) around dashboard cards, control panel surfaces, journey strip, and all Settings section cards (plus a vertical sidebar divider in Settings) only when AMOLED mode is active, keeping Light and Dark themes unchanged.
* **Linear Speedometer Unit Baseline**: Aligned the speed value and unit label using `alignByBaseline()` in `LinearSpeedometer` so `-- km/h` and `0 km/h` share a consistent baseline without shifting down while acquiring GPS.

## [2.0.0] - 2026-12-29

### Added
* **Dynamic Bento Dashboard Grid**: Choose any combination of the 4 main tiles (**Speedometer**, **Clock & Weather**, **Navigation**, **Now Playing**) in **Settings → Dashboard** with a live miniature layout preview. The grid adapts automatically: **4 → 2/2**, **3 → 1/2 (Top wide)** or **2/1 (Bottom wide)**, **2 → 1/1**, **1 → Single** full-area hero view, and a graceful empty state when all are turned off.
* **8 Interchangeable Speedometer Styles & Gallery**: Added **Classic Analogue**, **Modern Digital**, **Hybrid Analogue**, **Minimal Arc**, **Vintage Analogue** (optional warm amber accent), **Linear**, **Sport** (optional user-defined warning region), and **Segmented Digital** (retro 7-segment vector display), all sharing a single GPS speed source and cached Canvas rendering. Browse and preview all 8 live in the new 2-column **Speedometer Style Gallery** with an isolated preview-only speed slider.
* **Driver Sidebar Layout & Rotating Subgreetings**: Moved the larger **Vehicle Emblem**, personalized greeting, and rotating subgreetings into the left/right control sidebar so the main bento grid uses the full vertical height. Added a **Greeting & Emblem Position (`Top` | `Bottom`)** toggle and **Subgreeting Vibe (`Classic` | `Friendly` | `Playful`)** selector; tap the subgreeting on the dashboard anytime to shuffle.
* **Vehicle Emblem Fine-Adjustment Submenu**: Added a dedicated **Fine-Tune…** dialog under **Settings → Personalisation** featuring drag-to-reposition and pinch-to-zoom preview, **Crop Mode** (`Fit` | `Fill / Crop`), **Frame Shape** (`Square` | `Rounded` | `Circle`), **Size / Zoom** (`0.4×–2.5×`), **X/Y Position** sliders, and Reset.
* **Navigation Journey Progress Bar**: Complements existing turn-by-turn guidance with remaining route distance, duration, ETA, and progress inside the **Navigation** card, plus a persistent full-width strip when enabled or when the Navigation tile is hidden. Reads structured progress extras when exposed, distinguishes confirmed vs. estimated progress (`Est.`), rebases honestly on reroutes, and clears automatically when navigation ends.
* **Expressive Connectivity Grid with Details**: Upgraded Connectivity toggles to match the main bento grid (**4 → 2×2**, **3 → 1/2**, **2 → 1×2**, **1 → 1×1**) with expressive Active / Inactive / Unavailable / Pending states, long-press shortcuts to Android settings, and an expandable details panel.
* **Performance & Motion Controls**: Added **Reduced Animations** and **Low-Performance Mode** toggles under **Settings → Behaviour** for older or constrained head units.

### Changed
* **Standardised Settings Categories**: Added a dedicated **Dashboard** tab and reorganised options into clear homes: **Personalisation** (identity, subgreetings, emblem & fine-tune submenu, theme, wallpaper), **Dashboard** (bento grid, LHD/RHD sidebar side, status bar & battery toggles, secondary tile mode, connectivity tiles), **Applications** (home address, defaults, dock slots, hidden apps, drawer, auto-launch on startup), **Display & Sound** (speedometer, brightness, volume, temperature unit, SDVC, haptics), **Behaviour** (journey progress, quick action, keep screen on, ignition automation, trip summary, performance, default launcher), and **About**.
* **Tighter Control Panel Sizing**: `Display & Sound` now uses natural height with balanced slider spacing instead of stretching empty vertical space.
* **Speedometer Aspect-Aware Rendering**: Circular dials scale to `minDimension` so they never clip on narrow/portrait cards, and side-by-side Hybrid layout activates only on wide landscape proportions without duplicating the numeric readout.

### Fixed
* **Honest GPS Speed Reporting**: Missing, invalid, or stale GPS speed readings now show `--` and an accurate status (`GPS off`, `Acquiring GPS…`, `Speed unavailable`, `Signal stale`) instead of fabricating `0`.
* **Navigation Duration Parsing**: Fixed regex ordering so multi-unit durations (e.g. `1 hr 12 min`) parse both hours and minutes accurately.
* **JSON Backup & Migration**: All new v2.0 preferences are persisted with safe unknown-enum recovery and included in JSON export/import.

## [1.3.0] - 2026-12-24

### Added
* **Sunrise / Sunset Auto Theme Fallback**: Added an offline astronomical sunrise/sunset calculation option under **Settings → Personalisation** so **Auto** theme switches reliably on head units without ambient light sensors or system dark-mode schedules (falls back to 07:00–19:00 without GPS).
* **Status Bar & Battery Visibility Toggles**: Added **Show Top Status Bar** and **Show Battery Indicator** switches under **Settings → Display & Sound** for hardwired head units and extra vertical dashboard space.
* **Custom Speedometer Scale & Overspeed Alert**: Added selectable analog dial max scales (`160` / `200` / `240`) and an optional **Overspeed Warning** threshold that highlights the digital speed, unit, arc, and needle in red when exceeded.
* **Long-Press Dock Actions**: Long-press any icon in the Favourites dock to **Launch**, **Replace App**, open **App Info**, or **Remove from Dock** without opening Settings.
* **Auto-Launch App on Startup**: Optionally launch a chosen app (e.g. navigation or music) once per cold startup after a `3s`, `5s`, or `10s` delay.
* **Secondary Dashboard Tile Modes**: Switch the Weather & Clock tile between **Weather & Clock**, **Trip & Clock** (live trip distance, duration, avg & max speed with tap-to-reset), or **Clock Only**.
* **Obtainium & Auto-Update Guide**: Added installation and Obtainium regex filter instructions in `README.md`.

### Improved
* **Head Unit / IVI Installation Compatibility**: Marked optional hardware `<uses-feature>` entries (`microphone`, `bluetooth`, `location`, `location.gps`, `wifi`, `screen.landscape`) as `required="false"` and enabled **v1 + v2 + v3** APK signing schemes on release builds.

## [1.2.0] - 2026-12-23

### Added
* **Adaptive Connectivity Tiles**: Toggle which quick controls appear (`Wi-Fi`, `Bluetooth`, `Hotspot`, `Mobile Data`) in **Settings → Behaviour**. The Connectivity card automatically scales its grid (**4 → 2×2**, **3 → 2+1**, **2 → 1×2**, **1 → full tile**, or **0 → hides card** to give extra room to **Display & Sound**).
* **Global AMOLED Black Setting**: Moved AMOLED out of the theme switcher into a global **AMOLED Black in Dark Mode** toggle in **Settings → Personalisation**. When enabled, both **Dark** and **Auto** (at night) automatically use pure `#000000` black surfaces and wallpapers.
* **1-Tap Audio Recording Quick Action**: Added an optional **Audio Recording** shortcut (`RECORD_AUDIO` runtime permission) that records cabin audio locally as `.m4a` into `Recordings/SlateDrive/`, shows a live `REC • mm:ss` timer on the button, and stops/saves automatically on the second tap.
* **Custom Activity Quick Action**: Launch any exported activity from an installed app (with auto-discovered activity chips or manual `pkg/.Activity` entry) directly from the dashboard shortcut button.

### Changed
* **Responsive Scaling & Slimmer Favourites Dock**: Reworked dashboard sizing into 3 tiers (`COMPACT`, `MEDIUM`, `EXPANDED`) driven by actual post-inset `BoxWithConstraints` dimensions. Slimmed the Favourites dock into a single sleek row on compact and medium tablets (such as 8.7" displays) and made Speedometer, Weather/Clock, Navigation, Media, and control-panel tiles self-sizing so hero sections have much more breathing room.
* Simplified the **Quick Action Shortcut Button** by removing the manual custom-label field (labels, subtitles, and icons now update automatically) and replacing the redundant Mute quick action (mute is already next to the volume slider).
* Simplified the dashboard theme switcher to **Light | Auto | Dark**.
* Synced Android navigation bar icon contrast (`isAppearanceLightNavigationBars`) with Light/Dark/AMOLED themes.

### Fixed
* **System Navigation Bar Overlap**: Applied `WindowInsets.safeDrawing` (horizontal + bottom) across Dashboard, Settings, and App Drawer so 3-button navigation bars and cutouts never overlap controls or Favourites labels.
* Fixed text/slider clipping on mid-size tablets (e.g. 8–9" displays), eliminated `AMOLED` wrapping in the theme switcher, fixed `Auto` brightness chip pill padding, and removed the duplicate degree symbol (`24° °C` → `24°C`) in the weather tile.
* Automatically migrates legacy saved `AMOLED` theme and `TOGGLE_MUTE` quick action preferences.

## [1.1.0] - 2026-12-21 - First Public Release (MIT License)

First public open-source release of **SlateDrive**, released under the [MIT License](LICENSE).

### Highlights & Features

* **Minimal Text Turn-by-Turn Navigation**:
  * Compact navigation tile reading live turn-by-turn alerts from Google Maps, Waze, and other navigation apps, displaying maneuver icons, street instructions, and ETA without filling the whole screen with a map (with a one-tap **Open App** shortcut whenever you want the full map).
  * 28 vector maneuver icons from [Mapbox Directions Icons](https://github.com/mapbox/directions-icons) (CC0 1.0 Public Domain) covering straight, depart, standard/slight/sharp turns, U-turns, forks, merges, off-ramps/exits, T-junctions, directional roundabouts, and left/right arrivals across both the dashboard card and Night Stealth HUD.
  * Automatically switches to **Go Home** / **Search** shortcuts when idle.

* **Automotive Bento Dashboard**:
  * Glanceable landscape layout with personalized greeting, custom vehicle emblem upload (bring your own PNG/WebP), digital & analog GPS speedometer (**km/h** & **mph**), compass heading, live weather, and trip computer.
  * **LHD / RHD** control rail mirroring so quick controls sit closest to the steering wheel.
  * Adaptive sizing for both widescreen tablets (full 2×2 grid) and compact landscape displays (swipeable pager).

* **Night Stealth HUD**:
  * Pure-black (`#000000`) AMOLED driving view showing large speed, compass heading, active turn-by-turn guidance, and swipe gestures to skip tracks.

* **Media & In-Car Controls**:
  * Live media session controller with track metadata, album art, transport controls, and scrubbing seekbar.
  * Quick toggles for Wi-Fi, Bluetooth, Hotspot, and Mobile Data, plus touch-friendly volume and brightness sliders and a configurable Quick Action button.
  * **Speed-Dependent Volume Control (SDVC)** and **Ignition / ACC Automation** (auto-pause media on power loss).

* **Themes & Personalisation**:
  * Four display modes (**Light**, **Dark**, **AMOLED Black**, **Auto**), 6 cockpit accent palettes, and dashboard wallpapers across all themes.
  * First-run onboarding prompt for driver name with a 10-second auto-default to `User` when idle.

* **App Drawer & Dual-Mode Launcher**:
  * Searchable app drawer with alphabetical sorting, hide/unhide management, system App Info, and uninstall support.
  * Works as either your default Android `HOME` launcher (pressing Home from Settings, App Drawer, or Stealth HUD returns to the dashboard) or a standalone dashboard app.

* **Privacy, Backup & Credits**:
  * 100% offline, local-first architecture with no accounts, analytics, or ads.
  * Manual JSON export/import in Settings for backup and restore.
  * In-app **About** screen links to the [GitHub repository](https://github.com/imanitrajput/SlateDrive) and [Mapbox Directions Icons](https://github.com/mapbox/directions-icons) attribution.
