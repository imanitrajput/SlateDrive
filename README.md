# SlateDrive

**SlateDrive** is a production-grade, native Android launcher application engineered specifically for Android tablets mounted inside vehicles. It transforms tablets into a sleek, landscape-first, driving-friendly automotive dashboard that replaces the standard Android home screen.

Designed with **Material Design 3**, **Jetpack Compose**, and low resource consumption principles, SlateDrive is optimized for landscape displays with a target **16:10 aspect ratio**.

---

## Key Features

### 1. Full-Screen Bento Box Dashboard Grid
Engineered to fill the entire tablet screen edge-to-edge based on an automotive Bento Box blueprint with zero dead space:
* **Top Header Row**:
  * **Driver Greetings Tile**: Bento card displaying personalized greeting ("Good morning / afternoon / evening, <Driver>"), driving subtitle, and cabin greeting.
  * **Vehicle Emblem Tile**: Symmetrical Bento card in the control column showcasing authentic vehicle manufacturer branding or custom emblem, perfectly aligned in height with the Greetings tile.
* **Middle 2×2 Bento Grid** (Strictly Symmetrical & Identically Sized):
  * **Speedometer & Trip Computer Tile**:
    * **Digital Readout**: Prominent bold speed numerals, unit symbol (**km/h** or **mph**), and GPS satellite fix indicator.
    * **Digital Compass**: Real-time GPS bearing with a rotating directional arrow and cardinal heading badge (**N, NE, E, SE, S, SW, W, NW**).
    * **Analog Gauge (0 to 240)**: MD3 270-degree sweep arc with smooth needle animation, calibrated tick marks, numerical scale, and automatic unit recognition.
    * **Interactive Trip Computer**: Tap anywhere on the speedometer tile to inspect live trip statistics (distance, duration, max speed, average speed, and one-tap reset).
  * **Clock & Weather Tile**:
    * **Weather Area (Left)**: Centered layout with real-time Material Design 3 vector icons (no emojis: `WbSunny`, `Nightlight`, `WbCloudy`, `Cloud`, `WaterDrop`, `AcUnit`, `Thunderstorm`), temperature readout, unit selector (**Celsius °C** or **Fahrenheit °F**), condition label, daily High/Low forecast, and MD3 precipitation probability badge with water droplet icon.
    * **Clock & Date Area (Right)**: Centered digital clock in bold **HH:MM** format with an **AM/PM** indicator pill (or 24-hour mode), plus calendar date in full day name format (e.g., **Thursday, 15 Oct**).
  * **Dynamic Turn-by-Turn Navigation Tile**:
    * **Active Route Mode**: Automatically detects ongoing navigation in the background (Google Maps, Waze, etc.) via `NotificationListenerService`. Displays the current maneuver arrow (Turn Left/Right, Slight/Sharp, U-Turn, Roundabout, Destination), distance, multi-line road/street instruction that wraps naturally without truncating, and live ETA pill. Single tap anywhere opens the active navigation application directly.
    * **Idle Mode**: Cleanly transforms into quick driver shortcuts: **Go Home** (one-tap routing to configured home address) and **Search** destination.
  * **Now Playing Media Tile**:
    * Symmetrically matched in height and width with the Navigation tile (`fillMaxSize()` Bento geometry).
    * **Track Info & Artwork (Left)**: Bold track title, artist, album art, and active player badge.
    * **Enlarged MD3 Transport Controls (Right)**: Official Material Design 3 prominent buttons (**Play / Pause**, **Skip Next / Previous**).
    * **Live Scrubbing Seekbar (Bottom)**: Real-time interactive seekbar that continuously advances with the song using a 500ms position ticker based on `PlaybackState.lastPositionUpdateTime`, supporting interactive seeking and scrubbing.
* **Smart Smaller Screen Adaptation (Compact Landscape Pager & Adaptive Layouts)**:
  * **Tablets (`screenHeightDp >= 550`)**: Full 2×2 Bento Grid displaying all 4 cards simultaneously, rich MD3 analog gauges, full album artwork, 2x2 connectivity grid, and 3-button theme selector row without any modification.
  * **Compact Displays / Smartphones (`screenHeightDp < 550`)**:
    * **Inline Emblem & Shifted Control Panel**: The vehicle emblem is placed inline with the driver greeting in the wide column, freeing the entire control column so the control panel shifts directly to the top, reclaiming 52dp of vertical room and completely preventing volume and brightness slider overlap.
    * **Streamlined Header**: Height reduced to **44dp**, greeting text to **15sp Bold**, driver subtitle to **11sp**, and emblem sized at **32dp**.
    * **Adaptive Pager**: 1-row `HorizontalPager` with segmented pill selector (`[Navigation & Audio]` • `[Instruments & Weather]`), giving each card full vertical height without cramping.
    * **Unified Connectivity & Single Theme Cycle**: Connectivity reduced to 2 items—**Internet** (dynamically unifying Wi-Fi with SSID and Mobile Data) and **Bluetooth**—plus a single tap toggle button that cycles between `Light -> Dark -> Auto`.
    * **Centered Music Player**: Album artwork is removed on compact screens to maximize title/artist readability, and transport controls are cleanly centered.
    * **Horizontal Navigation Shortcuts**: In idle mode, **Go Home** and **Search** are presented as 2 side-by-side action tiles.
    * **Text-Only Instruments & Weather**: Speedometer displays pure text (speed, unit, trip action, GPS status, heading) omitting the analog gauge and divider; Weather & Clock display pure text omitting icon container boxes.
* **Enhanced Stealth HUD Mode**:
  * Night-driving minimalist HUD with bold time in `HH:MM` format and `AM`/`PM` badge indicator.
  * **Dual Hero Split**: When navigation is active, splits the center hero into live Speed on the left and Turn-by-Turn Maneuver/Road guidance on the right.
  * **Gesture Controls**: Swipe left or right on screen to skip music tracks; tap anywhere to exit stealth mode.
* **Bottom Favorites Dock**:
  * Spans the full width of the 2-column wide section directly beneath the 2x2 grid.
  * Configurable with 4, 5, or 6 favorite app slots with tactile haptic feedback.
* **Control Panel Pane**:
  * Stretches vertically in the control column to align its bottom edge with the bottom of the Favorites dock.

### 2. Driver Steering Location / Dynamic Control Center Position (LHD & RHD)
* **Cockpit Ergonomics for Any Market**: Configurable control center positioning based on your vehicle's steering wheel side (**Settings > Behaviour > Control Center Position**):
  * **Left (LHD)**: Places the control pane on the left edge closest to drivers in Left-Hand Drive vehicles (Americas, Europe).
  * **Right (RHD)**: Dynamically flips the layout to place the control pane on the right edge closest to drivers in Right-Hand Drive vehicles (UK, Australia, Japan, India).
  * Bento grid columns swap places while preserving identical top/middle/bottom alignment and tile heights.

### 3. Vertically Adaptive Control Center Panel
* **No Unused Void / Dead Space**: Dynamically adapts to fill the full vertical screen height on 16:10 and landscape displays without awkward gaps.
* **Balanced Connectivity 2×2**: Sized toggles for **Wi-Fi**, **Bluetooth**, **Personal Hotspot**, and **Mobile Data** with live SSID/connection badges.
  * **Bluetooth Audio Sink Inspection**: Tapping the Bluetooth badge displays an inspection dialog detailing the currently connected audio sink device (car head unit, external DSP, Bluetooth speaker) with direct access to system pairing settings.
* **Strict Material Design 3 Sliders**: Dedicated **SlateSlider** architecture providing official MD3 16dp rounded capsule tracks and handles for **Screen Brightness** (with Auto toggle), **Media Volume** (with instant mute toggle), and playback seekbars, with optimized vertical spacing.
* **Theme Selector**: Instant switching between **Light**, **Dark**, and **Auto** (system-following) themes.
* **Symmetrical Quick Actions**: Balanced, high-touch shortcuts for **Settings** (Preferences) and a configurable quick action:
  * Screen Keep-On Lock.
  * Mute Audio.
  * Night Driving **Stealth HUD Mode**.
  * Custom Application Launch.
* **Bottom Vehicle Brand Emblem Card**: Beautifully styled emblem display housed at the bottom of the control panel pane.

### 4. Night Driving "Stealth HUD" Mode
* **Windshield Glare Elimination**: Activated instantly via Quick Action shortcut to toggle a minimalist true-black (`#000000`) HUD overlay.
* **OLED/AMOLED Efficiency**: Reduces cabin illumination and eye strain during unlit night journeys.
* **Minimalist Telemetry**: Displays extra-large digital speed, digital compass heading, and clock. Single tap anywhere exits instantly back to the dashboard.

### 5. Speed-Dependent Volume Control (SDVC)
* **Intelligent Cabin Acoustics**: Automatically compensates for road, tire, and wind noise as vehicle speed increases.
* **Multi-Stage Compensation**:
  * Monitors GPS speed in real-time.
  * Smoothly elevates audio volume across highway thresholds (40 km/h, 75 km/h, 110 km/h).
  * Automatically restores the driver's manual baseline volume when slowing down or stopping at traffic lights.
* **Configurable Sensitivity**: Select between **Level 1 (Subtle)**, **Level 2 (Medium)**, or **Level 3 (Aggressive)** under **Settings > Display & Sound**.

### 6. Vehicle Ignition & Power Automation
* **Automatic Power State Detection**: Detects accessory/ignition power connection and disconnection via hardware broadcast intents.
* **Smart Sleep & Media Pause**: Automatically pauses playing media when the vehicle's ignition is switched off (power disconnected), preventing vehicle battery drain and lost media positions.
* **Configurable**: Toggle on or off under **Settings > Behaviour > Ignition & Power Automation**.

### 7. Custom Interior Accent Colors
* **Harmonious Cabin Matching**: Tint the entire Material 3 color system (primary, containers, surface tints) to match your vehicle's gauge cluster and interior ambient LEDs:
  * **Slate Blue (Default)**: Clean modern tech aesthetic.
  * **BMW Warm Amber**: Matches classic BMW instrument clusters and amber cabin backlighting.
  * **Mazda Soul Red**: Vibrant sporty red accent.
  * **Mercedes Cyan**: High-tech teal/cyan cockpit lighting.
  * **Ford Performance Blue**: Bold performance blue.
  * **British Racing Green**: Deep classic motorsport green.
* **Selectable**: Accessible via interactive visual swatches in **Settings > Personalisation**.

### 8. Enlarged Adaptive Favourites Dock & App Drawer
* **Configurable Dock Slot Count**: Choose between **4, 5, or 6 favourite application slots** (**Settings > Applications**) to tailor the dock density to your tablet's screen width.
* **High-Visibility Squircles**: Generously sized touch targets designed for safe, effortless interaction while mounted on the vehicle dash.
* **Tactile Haptic Feedback**: Optional vibration feedback on dock taps and control toggles for confident touchscreen confirmation without looking away from the road.
* **Native Android Adaptive Icons**: Full-bleed rendering of native Android `AdaptiveIconDrawable` foreground and background layers directly clipped to squircles without nested grey boxes.
* **Legacy Icon Fallback**: Clean presentation for legacy/non-adaptive application icons.
* **All Apps Drawer**: Fast slide-in app drawer with instantaneous search, alphabetical sorting, and app-hiding management.

### 9. Authentic Vehicle Brand Emblems
Prominently integrated into the bottom of the Control Center Pane (and settings):
* **App Icon**: Default SlateDrive automotive launcher emblem.
* **Mazda**: Photorealistic chrome emblem.
* **BMW**: Iconic blue-and-white roundel.
* **Mercedes-Benz**: Three-pointed star in chrome ring.
* **Ford**: Authentic blue oval insignia.
* **Nissan**: Metallic chrome ring wordmark.
* **Custom Logo**: Support for user-uploaded custom vehicle emblems from device storage.
* **No Logo**: Clean, badge-free minimal status bar.

### 10. Backup & Restore Launcher Configuration
* **Direct File Export & Import**: Save your complete launcher setup (vehicle brand, favorite applications, dock slot count, accent color, speed/temperature units, layout positioning) directly to a `.json` file (`slatedrive-backup.json`) on device storage or external USB drives, or restore from any saved backup file in one tap.
* **Clipboard Portability**: Secondary options to copy JSON directly to the clipboard or paste from clipboard for quick manual transfer. Accessible under **Settings > About > Backup & Restore Configuration**.

---

## Architecture & Technology Stack

* **UI Layer**: 100% Jetpack Compose using Material Design 3 design tokens and dynamic accent tinting.
* **Window Management**: Immersive full-screen edge-to-edge mode (`WindowCompat` and `WindowInsetsControllerCompat`) that hides the Android system status bar for a clean vehicle cockpit feel.
* **Navigation**: Modern Jetpack Navigation 3 (`androidx.navigation3`) with safe backstack preservation.
* **State Management**: Kotlin Coroutines, `StateFlow`, and MVVM architecture (`RoadlineViewModel`).
* **Preferences**: Jetpack DataStore Preferences for reactive, type-safe settings persistence with JSON backup/restore serialization.
* **System Integrations**:
  * `LocationManager` for real-time GPS speed, bearing tracking, and trip distance accumulation.
  * `AudioManager` for stream volume tracking, mute toggling, and Speed-Dependent Volume Control (SDVC).
  * `MediaSessionManager` / `NotificationListenerService` for media player playback controls and transport seeking.
  * Open-Meteo REST service with zero heavy dependencies for live GPS weather forecasts and precipitation probability.
  * Hardware power connection broadcast receivers for ignition automation.

---

## Building the Project

### Prerequisites
* **Android Studio**: Android Studio Ladybug (2024.2.1) or newer recommended.
* **JDK**: Java Development Kit 17 or 21 (uses Android Studio bundled JBR).
* **Android SDK**: Compile SDK 36, Min SDK 26 (Android 8.0 Oreo), Target SDK 36.

### Command-Line Build
To build the debug APK:
```bash
./gradlew assembleDebug
```
The output APK is generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

### Running Tests & Lint Checks
```bash
# Execute local unit test suite
./gradlew testDebugUnitTest

# Run full project checks including Android Lint
./gradlew check
```

---

## Road Safety & Driver Disclaimers

Safe vehicle operation is always the sole responsibility of the driver. SlateDrive incorporates built-in legal and safety disclaimers viewable under **Settings > About**:
* **Driver Attention**: Never configure launcher settings, reorder favourite apps, or manipulate controls while your vehicle is in motion. All configuration must occur only when the vehicle is safely parked.
* **GPS Speedometer Notice**: Real-time digital and analog speed telemetry is provided solely for informational and auxiliary convenience. GPS speed estimates are subject to satellite geometry, urban reflections, and latency. Drivers must always defer to their vehicle's factory-calibrated speedometer cluster and observe all posted legal speed limits.

---

## Signing the APK / Bundle in Android Studio

To generate a signed, production-ready release build for vehicle installation:

1. **Open Project**: Open the `SlateDrive` directory in **Android Studio**.
2. **Build Menu**: From the top menu, select **Build** > **Generate Signed Bundle / APK...**.
3. **Choose Format**:
   * Select **APK** if you want to sideload or install directly onto your car tablet.
   * Select **Android App Bundle (AAB)** if you plan to publish to the Google Play Store.
   * Click **Next**.
4. **Keystore Configuration**:
   * **Key store path**: Click *Create new...* to create a new keystore file (e.g. `slatedrive-release.jks`), or *Choose existing...* if you already have one.
   * Fill in the keystore password, key alias, key password, and certificate details.
   * Check **Remember passwords** for convenience.
   * Click **Next**.
5. **Select Build Variant**:
   * Select **release**.
   * Under Signature Versions, ensure **V1 (Jar Signature)** and **V2 (Full APK Signature)** (and V3 if available) are checked.
6. **Generate**:
   * Click **Create** / **Finish**.
   * Android Studio will compile, optimize via R8, and sign the release build.
   * Once finished, a notification popup will display with a link to locate the signed release file (typically located under `app/release/`).

---

## Permissions Overview

| Permission | Usage |
| :--- | :--- |
| `android.permission.ACCESS_FINE_LOCATION` | Required to calculate real-time driving speed, bearing, trip distance via GPS and fetch local weather. |
| `android.permission.ACCESS_COARSE_LOCATION` | Fallback location for weather fetching. |
| `android.permission.INTERNET` | Fetches live weather conditions from the Open-Meteo API. |
| `android.permission.ACCESS_NETWORK_STATE` | Verifies Wi-Fi and mobile connectivity status. |
| `android.permission.ACCESS_WIFI_STATE` | Retrieves current connected Wi-Fi SSID for status indicator. |
| `android.permission.BLUETOOTH` | Monitors Bluetooth connectivity state. |
| `android.permission.BLUETOOTH_CONNECT` | Queries connected Bluetooth audio sink device name on Android 12+. |
| `android.permission.VIBRATE` | Provides tactile haptic feedback for in-vehicle touchscreen controls. |
| `android.permission.QUERY_ALL_PACKAGES` | Allows the launcher to discover and launch all installed tablet applications. |
| `android.permission.BIND_NOTIFICATION_LISTENER_SERVICE` | Enables detection of active music players and media playback control. |
