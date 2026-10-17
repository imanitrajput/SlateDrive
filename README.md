# SlateDrive

[![Release](https://img.shields.io/badge/Release-v1.0.0-blue.svg)](file:///c:/Users/Home-PC/Documents/SlateDrive/CHANGELOG.md)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-orange.svg)](https://developer.android.com)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%E2%80%A2%20Material%20Design%203-blueviolet.svg)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%E2%80%A2%20Unidirectional%20Data%20Flow-informational.svg)](https://developer.android.com/topic/architecture)

**SlateDrive** is an automotive launcher engineered specifically for Android tablets and displays mounted inside vehicles. It replaces the default home screen with an ergonomic, landscape-first, driver-centric cockpit dashboard optimized for **16:10** and wide vehicle displays.

Built with **Jetpack Compose** and **Material Design 3**, SlateDrive provides zero dead space, instant touch targets, low resource consumption, and automated vehicle hardware integrations.

---

## Table of Contents

- [Key Features](#key-features)
  - [Full-Screen Bento Grid Dashboard](#1-full-screen-bento-grid-dashboard)
  - [Dynamic Telemetry & Trip Computer](#2-dynamic-telemetry--trip-computer)
  - [Turn-by-Turn Navigation & Media](#3-turn-by-turn-navigation--media)
  - [Cockpit Ergonomics: LHD & RHD](#4-cockpit-ergonomics-lhd--rhd)
  - [Vehicle Control Center](#5-vehicle-control-center)
  - [Night Driving: Stealth HUD](#6-night-driving-stealth-hud)
  - [Automotive Audio Intelligence (SDVC)](#7-automotive-audio-intelligence-sdvc)
  - [Ignition & Power Automation](#8-ignition--power-automation)
  - [Interior Ambient Accent Colors](#9-interior-ambient-accent-colors)
  - [Adaptive Screen Scaling](#10-adaptive-screen-scaling)
  - [Backup & Restore](#11-backup--restore)
- [Architecture & Tech Stack](#architecture--tech-stack)
- [Building & Testing](#building--testing)
- [Permissions Reference](#permissions-reference)
- [Road Safety Disclaimer](#road-safety-disclaimer)

---

## Key Features

### 1. Full-Screen Bento Grid Dashboard
* **Driver Greetings**: Header tile with time-of-day greeting, driver name, and dynamic driving context sub-greeting:
  * **Parked / Stationary**: `Parked • Ready when you are`
  * **Cruising / Moving**: `Cruising • Eyes on the road`
  * **Just Stopped**: `Just stopped • Quick pause` (with automatic 30s settle timer)
* **Vehicle Branding Badge**: Integrated branding header supporting default SlateDrive insignia or user-uploaded custom badges.
* **Balanced Favorites Dock**: Bottom launcher dock supporting **4, 5, or 6 configurable application slots** with tactile haptic feedback.
* **All Apps Drawer**: Fast slide-in app drawer with instantaneous search and app-hiding management.

### 2. Dynamic Telemetry & Trip Computer
* **Speedometer Readout**: Prominent digital speed with unit toggle (**km/h** or **mph**) and live GPS satellite fix indicator.
* **Digital Compass**: Real-time GPS bearing with a rotating directional needle and cardinal heading badge (**N, NE, E, SE, S, SW, W, NW**).
* **Analog Gauge Arc**: Material Design 3 270-degree sweep arc with calibrated tick marks, numerical scale, and smooth needle sweep.
* **Interactive Trip Computer**: Tap anywhere on the speedometer tile to open the full Trip Computer modal (distance, duration, max speed, average speed, and trip reset).
* **Weather & Clock**: Centered MD3 weather vector icons (Clear, Rain, Snow, Clouds, Fog, Thunderstorm), live temperature, precipitation probability badge, and bold 12H/24H clock with date.

### 3. Turn-by-Turn Navigation & Media
* **Active Route Guidance**: Detects active navigation in the background (Google Maps, Waze, etc.) via notification listener. Displays live maneuver arrows, distance, ETA, and multi-line road/street instructions that wrap cleanly. Single tap opens the active navigation application directly.
* **Idle Navigation Shortcuts**: Cleanly provides one-tap shortcuts for **Go Home** (routing to configured address) and **Search**.
* **Now Playing Media**: Displays track title, artist, album art, and active music player badge.
* **Live Scrubbing Seekbar**: Real-time 500ms ticker advancing the seekbar with full scrub and tap-to-seek support.
* **Prominent Transport Controls**: Large, high-visibility Material Design 3 buttons (**Play / Pause**, **Skip Next / Previous**).

### 4. Cockpit Ergonomics: LHD & RHD
* **Configurable Steering Side**: Instantly swap control center placement (**Settings > Behaviour > Control Center Position**):
  * **Left (LHD)**: Places controls on the left edge closest to drivers in Left-Hand Drive vehicles (Americas, Europe).
  * **Right (RHD)**: Mirrors layout to place controls on the right edge closest to drivers in Right-Hand Drive vehicles (UK, Australia, Japan, India).

### 5. Vehicle Control Center
* **Connectivity Tiles**:
  * **Wi-Fi**: Live SSID and connection state.
  * **Bluetooth**: Connection state with audio sink inspector dialog (displaying connected car kit / head unit details).
  * **Hotspot**: Direct toggle button with live state monitoring (`WIFI_AP_STATE_CHANGED`) and dedicated tethering settings fallback.
  * **Mobile Data**: Direct toggle button with live state observer and cellular settings fallback.
* **Hardware Sliders**: Precision touch sliders for **Screen Brightness** (with Auto toggle) and **Media Volume** (with instant mute toggle).
* **Theme Selector**: Instant toggle between **Light**, **Dark**, **AMOLED Black** (100% pixel power-off), and **Auto** (system-following).
* **Configurable Quick Action**: Direct shortcut for Screen Keep-On Lock, Mute Audio, Stealth HUD, or Custom App Launch.

### 6. Night Driving: Stealth HUD
* **Windshield Glare Elimination**: Minimalist pure black (`#000000`) HUD overlay designed for distraction-free night driving.
* **Hero Split Telemetry**: Large digital speed and heading. When turn-by-turn navigation is active, splits the hero into Speed on the left and active Maneuver/Road guidance on the right.
* **Gesture Audio Controls**: Swipe left or right anywhere on screen to skip music tracks; tap anywhere to exit stealth mode.

### 7. Automotive Audio Intelligence (SDVC)
* **Speed-Dependent Volume Control**: Automatically compensates for road, tire, and wind noise as vehicle speed increases.
* **Multi-Stage Compensation**: Elevates media volume across velocity thresholds (40 km/h, 75 km/h, 110 km/h) and restores manual baseline volume when slowing down or stopping.
* **Configurable Sensitivity**: Select between **Subtle (+5%)**, **Balanced (+10%)**, or **Dynamic (+15%)**.

### 8. Ignition & Power Automation
* **Hardware Power Detection**: Detects vehicle ignition accessory power connection and disconnection via hardware broadcast intents.
* **Smart Sleep & Media Pause**: Automatically pauses active playback when ignition is switched off to preserve vehicle battery.

### 9. Interior Ambient Accent Colors
Tint the entire Material 3 color system (primary, containers, surface tints) to match your vehicle's instrument cluster and ambient LEDs:
* **Slate Blue (Default)**: Modern infotainment tech aesthetic.
* **Cockpit Amber**: Matches amber gauges and classic backlighting.
* **Crimson Redline**: High-contrast sporty red.
* **Electric Cyan**: Modern teal/cyan cockpit lighting.
* **Velocity Blue**: Deep performance blue.
* **Motorsport Green**: Classic racing green.

### 10. Adaptive Screen Scaling
* **Standard Tablet Displays (`screenHeightDp >= 550`)**: Full 2×2 Bento Grid displaying all tiles simultaneously, analog gauge, 2x2 connectivity grid, and standalone theme bar.
* **Compact Displays / Smartphones (`screenHeightDp < 550`)**:
  * Inline vehicle emblem next to driver greeting.
  * Shifted-up control panel reclaiming vertical room to eliminate slider overlap.
  * 1-row swipeable `HorizontalPager` with segmented selector (`[Navigation & Audio]` • `[Instruments & Weather]`).
  * Combined Internet tile (Wi-Fi + Cellular) and single-tap cycle button for themes.
  * Camera cutout / punch hole safe-area wrapping.

### 11. Backup & Restore
* **Direct File Export & Import**: Save your complete setup (accent color, vehicle badge, favorite apps, dock slots, speed/temperature units) directly to a `.json` backup file (`slatedrive-backup.json`), or restore anytime.
* **Clipboard Portability**: Secondary options to copy JSON directly to clipboard or paste from clipboard.

---

## Architecture & Tech Stack

```
com.samsara.slatedrive
├── data/
│   ├── model/                  # Data models, Enums, NavigationGuidance, WeatherData
│   └── preferences/            # DataStore Preferences repository & settings flow
├── system/
│   ├── AppDiscoveryManager     # Installed package discovery & launch resolution
│   ├── GpsSpeedManager         # LocationManager GPS speed, bearing & trip telemetry
│   ├── MediaSessionHelper      # MediaSessionManager playback state & transport control
│   ├── NavigationGuidanceHelper# NotificationListenerService turn-by-turn routing parser
│   ├── SystemStatusMonitor     # Wi-Fi, BT, Hotspot, Mobile Data, Battery & Time tracking
│   └── WeatherManager          # Open-Meteo REST integration
├── theme/                      # MD3 color schemes, dynamic accent palettes & typography
└── ui/
    ├── RoadlineViewModel       # Central UI state machine & event delegation
    ├── components/             # Reusable automotive Compose widgets & Bento cards
    ├── dashboard/              # Bento Box dashboard screen, wide column & stealth HUD
    ├── drawer/                 # Slide-in application drawer & package search
    └── settings/               # Full categorization settings suite & backup management
```

* **UI Layer**: 100% Jetpack Compose with Material Design 3 design tokens and dynamic accent tinting.
* **Window Management**: Immersive full-screen edge-to-edge mode (`WindowCompat` & `WindowInsetsControllerCompat`).
* **Navigation**: Jetpack Navigation 3 (`androidx.navigation3`) with safe backstack preservation.
* **State Management**: Kotlin Coroutines, `StateFlow`, and MVVM architecture (`RoadlineViewModel`).
* **Persistence**: Jetpack DataStore Preferences for reactive, type-safe settings persistence.

---

## Building & Testing

### Prerequisites
* **Android Studio**: Android Studio Ladybug (2024.2.1) or newer recommended.
* **JDK**: Java Development Kit 17 or 21 (uses Android Studio bundled JBR).
* **Android SDK**: Compile SDK 36, Min SDK 26 (Android 8.0 Oreo), Target SDK 36.

### Build Commands

```bash
# Clean project
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest

# Full code quality and lint checks
./gradlew check
```

Compiled APK outputs are generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Permissions Reference

| Permission | Usage |
| :--- | :--- |
| `android.permission.ACCESS_FINE_LOCATION` | Required for real-time driving speed, bearing, trip distance via GPS and local weather. |
| `android.permission.ACCESS_COARSE_LOCATION` | Fallback location for weather forecast fetching. |
| `android.permission.INTERNET` | Fetches live weather conditions from the Open-Meteo API. |
| `android.permission.ACCESS_NETWORK_STATE` | Monitors Wi-Fi and mobile data connection status. |
| `android.permission.ACCESS_WIFI_STATE` | Retrieves current connected Wi-Fi SSID for status indicator. |
| `android.permission.BLUETOOTH` | Monitors Bluetooth connectivity state. |
| `android.permission.BLUETOOTH_CONNECT` | Queries connected Bluetooth audio sink device name on Android 12+. |
| `android.permission.VIBRATE` | Provides tactile haptic feedback for in-vehicle touchscreen controls. |
| `android.permission.QUERY_ALL_PACKAGES` | Allows the launcher to discover and launch installed applications. |
| `android.permission.BIND_NOTIFICATION_LISTENER_SERVICE` | Enables detection of active music players and turn-by-turn navigation notifications. |

---

## Road Safety Disclaimer

> [!IMPORTANT]
> **Safe vehicle operation is always the sole responsibility of the driver.**
> * **Driver Attention**: Never configure launcher settings, reorder favourite apps, or manipulate controls while your vehicle is in motion. All configuration must occur only when the vehicle is safely parked.
> * **GPS Speedometer Notice**: Real-time digital and analog speed telemetry is provided solely for informational and auxiliary convenience. GPS speed estimates are subject to satellite geometry, atmospheric interference, and latency. Drivers must always defer to their vehicle's factory-calibrated speedometer cluster and observe all posted legal speed limits.

---

## License

Private repository. All rights reserved.
