# SlateDrive

**SlateDrive** is a production-grade, native Android launcher application engineered specifically for Android tablets mounted inside vehicles. It transforms tablets into a sleek, landscape-first, driving-friendly automotive dashboard that replaces the standard Android home screen.

Designed with **Material Design 3**, **Jetpack Compose**, and low resource consumption principles, SlateDrive is optimized for landscape displays with a target **16:10 aspect ratio**.

---

## Key Features

### 1. Dedicated Automotive Cockpit Tile
* **Digital Clock & Calendar Date**: Prominently displayed with large automotive typography for at-a-glance visibility while driving.
* **Live GPS Speedometer**: Real-time vehicle speed tracking using the device's hardware GPS, with user-selectable units (**km/h** or **mph**) and GPS satellite fix status.
* **Automotive Weather Widget**: Weather display showing current temperature and condition icon (sunny, cloudy, rain, snow, night clear, etc.), with automatic day/night cycles and live sync via the Open-Meteo API when GPS and internet are available.

### 2. Vertically Adaptive Left Control Panel
* **No Unused Void / Dead Space**: Dynamically adapts to fill the full vertical screen height on 16:10 and other landscape tablet ratios.
* **Connectivity Shortcuts**: One-tap quick toggles for Wi-Fi and Bluetooth settings.
* **Drive-Safe Hardware Sliders**: Large, finger-friendly sliders for **Screen Brightness** (with Auto-brightness toggle) and **Media Volume** (with instant mute toggle).
* **Theme Selector**: Instant switching between **Light**, **Dark**, and **Auto** (system-following) themes.
* **Customizable Quick Action**: Configurable shortcut button (Screen Keep-On Lock, Mute, or quick application launch).
* **System Settings**: Direct entry into SlateDrive's comprehensive settings console.

### 3. Integrated Navigation & Media Center
* **Navigation Tile**:
  * One-tap **Go Home** button that opens turn-by-turn navigation directly to the user's configured home address in Google Maps, Waze, or the user's preferred navigation app.
  * Destination **Search** shortcut for finding locations or points of interest.
* **Now Playing Tile**:
  * Displays active media track title, artist, album art, and playback progress.
  * Driver-friendly playback controls (**Play / Pause**, **Skip Next**, **Skip Previous**).
  * Direct launch into preferred music streaming service (Spotify, YouTube Music, local players).

### 4. Enlarged Adaptive Favourites Dock
* **High-Visibility 86dp Squircles**: Generously sized touch targets designed for safe, effortless interaction while mounted on the vehicle dash.
* **Native Android Adaptive Icons**: Full-bleed rendering of native Android `AdaptiveIconDrawable` foreground and background layers directly clipped to 22dp squircles without nested grey boxes.
* **Legacy Icon Fallback**: Clean presentation for legacy/non-adaptive application icons.
* **All Apps Drawer**: Fast slide-in app drawer with instantaneous search, alphabetical sorting, and app-hiding management.

### 5. Authentic Vehicle Brand Emblems
Top-right vehicle badge customizer supporting:
* **App Icon**: Default SlateDrive automotive launcher emblem.
* **Mazda**: Photorealistic chrome emblem.
* **BMW**: Iconic blue-and-white roundel.
* **Mercedes-Benz**: Three-pointed star in chrome ring.
* **Ford**: Authentic blue oval insignia.
* **Nissan**: Metallic chrome ring wordmark.
* **Custom Logo**: Support for user-uploaded custom vehicle emblems from device storage.
* **No Logo**: Clean, badge-free minimal status bar.

---

## Architecture & Technology Stack

* **UI Layer**: 100% Jetpack Compose using Material Design 3 design tokens.
* **Window Management**: Immersive full-screen edge-to-edge mode (`WindowCompat` and `WindowInsetsControllerCompat`) that hides the Android system status bar for a clean vehicle cockpit feel.
* **Navigation**: Modern Jetpack Navigation 3 (`androidx.navigation3`) with safe backstack preservation.
* **State Management**: Kotlin Coroutines, `StateFlow`, and MVVM architecture (`RoadlineViewModel`).
* **Preferences**: Jetpack DataStore Preferences for reactive, type-safe settings persistence.
* **System Integrations**:
  * `LocationManager` for real-time GPS speed telemetry.
  * `AudioManager` for stream volume tracking and mute toggling.
  * `MediaSessionManager` / `NotificationListenerService` for media player playback controls.
  * Open-Meteo REST service with zero heavy dependencies for live GPS weather forecasts.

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
| `android.permission.ACCESS_FINE_LOCATION` | Required to calculate real-time driving speed via GPS and fetch local weather. |
| `android.permission.ACCESS_COARSE_LOCATION` | Fallback location for weather fetching. |
| `android.permission.INTERNET` | Fetches live weather conditions from the Open-Meteo API. |
| `android.permission.ACCESS_NETWORK_STATE` | Verifies Wi-Fi and mobile connectivity status. |
| `android.permission.ACCESS_WIFI_STATE` | Retrieves current connected Wi-Fi SSID for status indicator. |
| `android.permission.BLUETOOTH` | Monitors Bluetooth connectivity state. |
| `android.permission.QUERY_ALL_PACKAGES` | Allows the launcher to discover and launch all installed tablet applications. |
| `android.permission.BIND_NOTIFICATION_LISTENER_SERVICE` | Enables detection of active music players and media playback control. |
