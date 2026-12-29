<div align="center">
  <img src="docs/assets/app_icon_squircle.png" alt="SlateDrive App Icon" width="128" height="128" />

# SlateDrive

[![Release](https://img.shields.io/badge/Release-v2.0.0-blue.svg)](CHANGELOG.md)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-orange.svg)](https://developer.android.com)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%E2%80%A2%20Material%20Design%203-blueviolet.svg)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%E2%80%A2%20Unidirectional%20Data%20Flow-informational.svg)](https://developer.android.com/topic/architecture)

**SlateDrive** is an automotive dashboard launcher engineered specifically for Android tablets and vehicle-mounted displays. It transforms any landscape screen into an ergonomic, driving-focused cockpit.

</div>

> **Flexible Usage: Default Launcher or Standalone App**  
> SlateDrive can be set as your **default Android home screen launcher** (`HOME` intent) to create a dedicated infotainment unit, or simply opened as a **standalone dashboard app** whenever your tablet is mounted in your car.

---

## Screenshots

> **Minimal Text Navigation (No Full-Screen Map Required)**  
> Prefer keeping your whole cockpit visible instead of covering the screen with a map? SlateDrive reads live turn-by-turn alerts from Google Maps, Waze, and other navigation apps and presents **glanceable arrow icons, street instructions, and ETA** inside a compact tile (plus in **Night Stealth HUD**), with a one-tap **Open App** button whenever you want the full map.

<table>
  <tr>
    <td width="50%" align="center">
      <img src="docs/assets/Screenshot_20261221_182831_SlateDrive.jpg" alt="Active minimal text turn-by-turn navigation on SlateDrive dashboard" width="100%" /><br />
      <sub><b>Minimal Text Navigation</b>: Crisp maneuver icon, street text & ETA without a full-screen map</sub>
    </td>
    <td width="50%" align="center">
      <img src="docs/assets/Screenshot_20261221_182840_SlateDrive.jpg" alt="Night Stealth HUD showing speed and minimal navigation guidance" width="100%" /><br />
      <sub><b>Night Stealth HUD</b>: Pure-black AMOLED speed & turn guidance with swipe track skip</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="docs/assets/dashboard_adaptive_grid.png" alt="SlateDrive adaptive 1/2 bento dashboard grid with wide speedometer" width="100%" /><br />
      <sub><b>Adaptive Bento Grid (2/2, 1/2, 1/1, Single)</b>: Wide hero speedometer, navigation, media & auto-scaling connectivity</sub>
    </td>
    <td width="50%" align="center">
      <img src="docs/assets/Screenshot_20261221_182535_SlateDrive.jpg" alt="SlateDrive personalisation settings" width="100%" /><br />
      <sub><b>Personalisation Settings</b>: Themes, accent palettes, custom vehicle emblem & wallpapers</sub>
    </td>
  </tr>
</table>

---

## Highlights

* **Dynamic Bento Grid**: Choose 1 to 4 main tiles (**Speedometer**, **Clock & Weather**, **Navigation**, **Now Playing**) and watch the dashboard adapt automatically (**2/2**, **1/2**, **2/1**, **1/1**, or **Single** hero tile) with a live miniature layout preview in **Settings → Dashboard**.
* **8 Speedometer Styles & Gallery**: Switch between **Classic Analogue**, **Modern Digital**, **Hybrid Analogue**, **Minimal Arc**, **Vintage Analogue**, **Linear**, **Sport**, and **Segmented Digital**, all powered by a single GPS speed source with an isolated preview slider in the Style Gallery and honest `--` unavailable states.
* **Driver Sidebar & Emblem Fine-Tuning**: Larger vehicle emblem, personalized greeting, and rotating subgreetings (**Classic / Friendly / Playful**) anchored at either the **Top** or **Bottom** of the LHD/RHD sidebar, plus a dedicated **Fine-Tune Emblem** dialog with drag/pinch preview, crop mode, frame shape, zoom, and X/Y position controls.
* **Minimal Text Turn-by-Turn Navigation & Journey Progress**: Compact, distraction-free navigation tile (Google Maps, Waze, and more) with 28 crisp maneuver icons (turns, U-turns, roundabouts, forks, merges, ramps), multi-line street guidance, ETA, and an integrated **Journey Progress Bar** (confirmed when provided by the navigation app, clearly labeled `Est.` when estimated from session start, and shown as a compact strip if the Navigation tile is hidden). Tap **Open App** anytime to jump into the full map view; automatically switches to **Go Home** / **Search** shortcuts when idle.
* **Telemetry & Instruments**: Shared GPS speedometer (**km/h** & **mph**) with unit-specific max scales, optional overspeed highlight, GPS quality/freshness status, compass heading, live weather, and a **Trip Computer**.
* **Now Playing Media**: Track metadata, album artwork, enlarged MD3 transport controls, and an interactive 500ms live scrubbing seekbar.
* **Ergonomic Cockpit Controls**: Toggle between **LHD (Left-Hand Drive)** and **RHD (Right-Hand Drive)** to place the sidebar closest to your steering wheel.
* **Adaptive Connectivity Grid & Sliders**: Live Wi-Fi, Bluetooth (with audio sink inspector), Hotspot, and Mobile Data toggles that mirror the bento grid (**4 → 2×2**, **3 → 1/2**, **2 → 1×2**, **1 → 1×1**) with expressive Active / Inactive / Unavailable / Pending states, long-press to Android settings, expandable details, and precision brightness & volume sliders.
* **Night Stealth HUD**: Minimalist pure-black (`#000000`) AMOLED display with large speed/heading telemetry, turn-by-turn split view, and swipe gesture track skip.
* **Cabin Intelligence & Performance**:
  * **Speed-Dependent Volume Control (SDVC)**: Multi-stage automatic volume compensation across highway speeds.
  * **Ignition Automation**: Hardware power sensing that auto-pauses media when accessory power is switched off.
  * **Reduced Animations & Low-Performance Mode**: Optional toggles for older or constrained head units.
* **Themes & Accents**: **Light**, **Auto** (with optional offline sunrise/sunset fallback), and **Dark** theme modes with a global **AMOLED Black in Dark Mode** toggle (`#000000`), plus 6 cabin accent palettes (*Slate Blue, Cockpit Amber, Crimson Redline, Electric Cyan, Velocity Blue, Motorsport Green*).
* **Adaptive Scaling**: Seamlessly adapts across large tablets, mid-size 8–9" displays, and compact landscape phones.
* **Backup & Portability**: Export and import complete settings via `.json` file or clipboard.

---

## Installation & Auto-Updates

### Direct Download
Download the latest APK from [GitHub Releases](https://github.com/imanitrajput/SlateDrive/releases/latest):
* **`arm64-v8a`**: Recommended for most modern Android tablets & phones
* **`armeabi-v7a`**: For older 32-bit Android head units / IVIs
* **`universal`**: Works on any supported device if you're unsure which architecture you have


## Custom Vehicle Emblem

SlateDrive does not bundle third-party automaker logos. To display your own vehicle emblem on the dashboard:

1. Download a transparent PNG/WebP emblem for your personal device (for example, from community directories like [CarLogos.org](https://www.carlogos.org/car-brands/) or [Brandlogos.net](https://brandlogos.net/tag/car-logo)).
2. Open **Settings → Personalisation → Vehicle Brand Emblem**, select **Custom Upload**, and pick the image.

> **Trademark Note:** Third-party links are provided strictly for personal convenience. All automotive logos and trademarks belong to their respective owners and are not affiliated with, endorsed by, or distributed with SlateDrive.

---

## Key Permissions

| Permission | Purpose |
| :--- | :--- |
| `ACCESS_FINE_LOCATION` | Real-time GPS speed, bearing, trip distance, and local weather. |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Live media transport controls and turn-by-turn navigation alerts. |
| `BLUETOOTH_CONNECT` | Connected car kit / audio sink device inspection (Android 12+). |
| `RECORD_AUDIO` | Optional; used only if you enable the 1-tap Audio Recording quick action. |
| `QUERY_ALL_PACKAGES` | Launcher application discovery and dock shortcuts. |

---

## Credits

* **Navigation Icons**: Turn-by-turn maneuver icons by [Mapbox Directions Icons](https://github.com/mapbox/directions-icons) (CC0 1.0 Public Domain).

---

## Road Safety Disclaimer

> [!IMPORTANT]
> **Safe vehicle operation is always the sole responsibility of the driver.**  
> Never configure launcher settings while driving. GPS speed telemetry is provided for auxiliary convenience; always defer to your vehicle's factory instrument cluster and observe posted speed limits.

---

## License

Released under the [MIT License](LICENSE). Navigation maneuver icons from [Mapbox Directions Icons](https://github.com/mapbox/directions-icons) are licensed under CC0 1.0 Public Domain.
