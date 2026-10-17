# SlateDrive

[![Release](https://img.shields.io/badge/Release-v1.0.0-blue.svg)](CHANGELOG.md)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-orange.svg)](https://developer.android.com)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%E2%80%A2%20Material%20Design%203-blueviolet.svg)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%E2%80%A2%20Unidirectional%20Data%20Flow-informational.svg)](https://developer.android.com/topic/architecture)

**SlateDrive** is an automotive dashboard launcher engineered specifically for Android tablets and vehicle-mounted displays. It transforms any landscape screen into an ergonomic, driving-focused cockpit.

> **Flexible Usage: Default Launcher or Standalone App**  
> SlateDrive can be set as your **default Android home screen launcher** (`HOME` intent) to create a dedicated infotainment unit, or simply opened as a **standalone dashboard app** whenever your tablet is mounted in your car.

---

## Highlights

* **Full-Screen Bento Grid**: Symmetrical 16:10 automotive cockpit layout with personalized driver greetings and custom vehicle badge support.
* **Telemetry & Instruments**: Digital and analog speedometer (**km/h** & **mph**), GPS compass, live weather, and a **Trip Computer**.
* **Turn-by-Turn Navigation**: Background integration (Google Maps, Waze) displaying live maneuvers, distance, ETA, and natural multi-line street guidance; transforms into quick shortcuts (**Go Home** / **Search**) when idle.
* **Now Playing Media**: Track metadata, album artwork, enlarged MD3 transport controls, and an interactive 500ms live scrubbing seekbar.
* **Ergonomic Cockpit Controls**: Toggle between **LHD (Left-Hand Drive)** and **RHD (Right-Hand Drive)** to place controls closest to your steering wheel.
* **Connectivity & Sliders**: Live Wi-Fi, Bluetooth with audio sink inspector, direct **Hotspot** and **Mobile Data** toggle buttons, plus precision sliders for volume and brightness.
* **Night Stealth HUD**: Minimalist pure-black (`#000000`) AMOLED display with large speed/heading telemetry, turn-by-turn split view, and swipe gesture track skip.
* **Cabin Intelligence**:
  * **Speed-Dependent Volume Control (SDVC)**: Multi-stage automatic volume compensation across highway speeds.
  * **Ignition Automation**: Hardware power sensing that auto-pauses media when accessory power is switched off.
* **Themes & Accents**: 4 theme modes (**Light**, **Dark**, **AMOLED Black**, **Auto**) and 6 cabin accent palettes (*Slate Blue, Cockpit Amber, Crimson Redline, Electric Cyan, Velocity Blue, Motorsport Green*).
* **Adaptive Scaling**: Seamlessly adapts between large tablets (full 2×2 grid) and compact screens/phones (inline badge, shifted layout, swipeable 1-row pager, and punch-hole wrapping).
* **Backup & Portability**: Export and import complete settings via `.json` file or clipboard.

---

## Key Permissions

| Permission | Purpose |
| :--- | :--- |
| `ACCESS_FINE_LOCATION` | Real-time GPS speed, bearing, trip distance, and local weather. |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Live media transport controls and turn-by-turn navigation alerts. |
| `BLUETOOTH_CONNECT` | Connected car kit / audio sink device inspection (Android 12+). |
| `QUERY_ALL_PACKAGES` | Launcher application discovery and dock shortcuts. |

---

## Road Safety Disclaimer

> [!IMPORTANT]
> **Safe vehicle operation is always the sole responsibility of the driver.**  
> Never configure launcher settings while driving. GPS speed telemetry is provided for auxiliary convenience; always defer to your vehicle's factory instrument cluster and observe posted speed limits.

---

## License

Private repository. All rights reserved.
"# SlateDrive" 
