# SlateDrive Changelog

All notable changes and releases for the SlateDrive vehicle launcher.

## [1.1.0] - 2026-12-21

### Added
* **Turn-by-Turn Navigation Icons**: Replaced generic rotated arrows with 28 crisp vector maneuver icons from [Mapbox Directions Icons](https://github.com/mapbox/directions-icons) (CC0 1.0 Public Domain), covering straight, depart, standard/slight/sharp turns, U-turns, forks, merges, off-ramps/exits, T-junctions/end-of-road, directional roundabouts, and left/right arrivals across both the dashboard navigation card and Night Stealth HUD.
* **Expanded Maneuver Parsing**: Improved `NavigationGuidanceHelper` to accurately detect roundabouts with exit direction, off-ramps/exits, merges, forks, end-of-road junctions, departures, and destination side.
* **First-Run Name Onboarding**: Added a welcome prompt for new devices/installs with a 10-second auto-timeout that defaults the display name to `User` when no input is entered (cancels immediately as soon as the user types).
* **Open Source Release (MIT License)**: Added the [MIT License](LICENSE) for public release and updated repository documentation accordingly.
* **GitHub Link in About**: Added a direct link to `https://github.com/imanitrajput/SlateDrive` in the in-app **About** screen.
* **Open Source Credits**: Added attribution and a link to Mapbox Directions Icons in both the in-app **About** screen and `README.md`.

### Changed
* Changed the default display name and blank-name fallbacks consistently to `User`.
* Disabled Android Auto Backup (`android:allowBackup="false"`) so stale preferences are not silently restored across devices or reinstalls (manual JSON export/import in Settings remains available).
* Moved `play_store_512.png` out of `app/src/main/res/` to `docs/assets/` and removed redundant `app/.gitignore` and stray README formatting for a cleaner repository layout.
* Enabled dashboard wallpapers in Light and AMOLED display modes and added in-drawer app uninstall support.

### Fixed
* **Home Button Navigation from Settings & App Drawer**: Overrode `MainActivity.onNewIntent` for `CATEGORY_HOME` intents on the `singleTask` activity so pressing the system Home button from Settings, App Drawer, or Stealth HUD returns directly to the launcher dashboard.
* Prevented the onboarding dialog from flashing before DataStore preferences finish loading and avoided displaying any stale name behind the prompt.

## [1.0.0] - 2026-10-18 - Initial Release

Initial release of **SlateDrive**, a distraction-free automotive dashboard and launcher designed for Android in-car tablets, head units, and smartphones.

### Highlights & Key Features

* **Automotive Bento Dashboard**:
  * High-visibility glanceable tiles: Greeting & Vehicle Identity, Live GPS Speedometer & Trip Computer, Media Playback Controller, and customizable Favorites Dock.
  * Real-time vehicle telemetry: dynamic driving context greetings (Parked, Cruising, Just Stopped), GPS speed display with km/h & mph support, and persistent trip metrics.
  * Adaptive layout system: responsive multi-column layout for widescreen tablets (≥550dp) and intelligent 2-page swipeable pager for compact landscape smartphones.

* **Media & Navigation Hub**:
  * Media session listener supporting Spotify, YouTube Music, Audible, and all standard Android media apps.
  * Transport controls, seekable progress bar, active playback metadata, and album artwork extraction.
  * Dedicated navigation launcher supporting Google Maps, Waze, and user-specified custom turn-by-turn navigation apps.

* **Theming & Display Personalization**:
  * Four display modes: **Light**, **Dark**, **AMOLED Black** (pure `#000000` power-saving mode for OLED panels), and **Auto** (day/night system follow).
  * 6 cockpit-inspired accent color palettes (Slate Blue, Cockpit Amber, Crimson Redline, Electric Cyan, Velocity Blue, Motorsport Green).
  * Hardware-accelerated dashboard wallpapers (Deep Navy Infotainment, Subtle Curves, and Solid Minimal Surface).
  * Vehicle identity personalization with support for custom badge image uploads.

* **In-Car Control Center**:
  * Left control rail providing quick access to Wi-Fi, Bluetooth, Mobile Data, and Hotspot toggles.
  * Large, touch-friendly hardware volume and screen brightness sliders with automatic brightness toggle.
  * Configurable Quick Action button for one-touch access to Dashcam/Camera, Mute, Screen Lock, or custom apps.

* **All Apps Drawer & App Management**:
  * Fast, searchable app grid with alphabetical sorting.
  * In-drawer app options dialog: Launch, view system App Info, hide/unhide apps, and native uninstallation.
  * Ability to hide unused apps from the primary launcher view.

* **Flexible Deployment**:
  * Dual-mode operation: Set as the default Android home launcher or run as a standalone dashboard app.
  * Complete system settings shortcut integration directly from the navigation rail.

* **Privacy & Efficiency**:
  * 100% offline, local-first architecture with zero analytics, telemetry tracking, or cloud dependencies.
  * Settings backup and restore via standard JSON file export/import.
