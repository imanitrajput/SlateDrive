# SlateDrive Changelog

All notable changes and architectural improvements made to the SlateDrive vehicle launcher.

## [1.0.0] - 2026-10-18 (First Release)

### 1. Trademark & IP Protection Cleanup ([`Enums.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/data/model/Enums.kt), [`VehicleEmblem.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/VehicleEmblem.kt), [`SettingsScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/settings/SettingsScreen.kt), [`RoadlinePreferencesRepository.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/data/preferences/RoadlinePreferencesRepository.kt))
* **Removed Bundled Proprietary Automaker Logos**: Completely deleted all bundled OEM trademarked car manufacturer logos (`emblem_bmw.png`, `emblem_ford.png`, `emblem_mazda.png`, `emblem_mercedes.png`, `emblem_nissan.png`) from `res/drawable-nodpi/` to eliminate trademark and legal infringement risks.
* **Simplified `VehicleBrand` Enum**:
  * Reduced `VehicleBrand` to two clean options:
    * `NONE("SlateDrive (Default)")`: Displays the built-in SlateDrive placeholder with a clean vehicle icon.
    * `CUSTOM("Custom Upload")`: Enables drivers to upload any custom image or personal vehicle badge from device storage.
* **Vehicle Preference Selector**: Updated `SettingsScreen.kt` with a streamlined 2-chip selector (`SlateDrive Logo (Default)` vs `Custom Upload`). When `Custom Upload` is active, displays the image picker, file details, and reset buttons.
* **Renamed Accent Color Themes**: Renamed brand-associated accent colors to generic automotive/cockpit/racing themes:
  * `BMW_AMBER` -> `COCKPIT_AMBER ("Cockpit Amber")`
  * `MAZDA_RED` -> `CRIMSON_REDLINE ("Crimson Redline")`
  * `MERCEDES_CYAN` -> `ELECTRIC_CYAN ("Electric Cyan")`
  * `FORD_BLUE` -> `VELOCITY_BLUE ("Velocity Blue")`
  * `RACING_GREEN` -> `MOTORSPORT_GREEN ("Motorsport Green")`
* **Backwards Compatibility**: Added fallback deserializers in `RoadlinePreferencesRepository.kt` so legacy saved brand or theme strings seamlessly map to the new enums without crashes or preference resets.

### 2. Dynamic Driving Context Sub-Greeting ([`Models.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/data/model/Models.kt), [`GpsSpeedManager.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/system/GpsSpeedManager.kt), [`RoadlineViewModel.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/RoadlineViewModel.kt), [`DashboardScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/dashboard/DashboardScreen.kt))
* **Movement State Machine (`VehicleMovementState`)**:
  * Added `VehicleMovementState` (`STATIONARY`, `MOVING`, `JUST_STOPPED`) to `SystemStatus`.
  * `GpsSpeedManager` tracks real-time speed transitions:
    * `currentSpeed >= 1.4 m/s` (~5 km/h) immediately transitions to `MOVING`.
    * Dropping below `0.8 m/s` transitions to `JUST_STOPPED` and triggers a 30-second coroutine timer. If the vehicle remains stopped, it automatically transitions to `STATIONARY`.
* **Dynamic Driver Greeting**:
  * In `DashboardScreen.kt`, the subtitle underneath the main driver greeting (`GreetingsCard`) adapts dynamically:
    * **Parked / Stationary**: `"Parked • Ready when you are"`
    * **Cruising / Moving**: `"Cruising • Eyes on the road"`
    * **Just Stopped**: `"Just stopped • Quick pause"`

### 3. Hotspot & Mobile Data Toggle Buttons ([`SystemStatusMonitor.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/system/SystemStatusMonitor.kt), [`RoadlineViewModel.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/RoadlineViewModel.kt), [`LeftControlPanel.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/LeftControlPanel.kt))
* **Separation from Wi-Fi Internet Panel**:
  * Previously, Hotspot, Mobile Data, and Wi-Fi all launched `Settings.Panel.ACTION_INTERNET_CONNECTIVITY` (the generic Android Wi-Fi internet shortcut popup).
  * Now, Hotspot and Mobile Data act as true toggle buttons.
* **Real-Time State Monitoring (`SystemStatusMonitor.kt`)**:
  * **Hotspot**: Added broadcast receiver listening for `"android.net.wifi.WIFI_AP_STATE_CHANGED"` (`wifi_state == 13` for enabled), plus `isHotspotActive()` reflection query for immediate startup detection.
  * **Mobile Data**: Added `TelephonyManager.isDataEnabled` queries and registered a `ContentObserver` on `Settings.Global.getUriFor("mobile_data")` to detect external changes immediately.
* **Dedicated Toggle Implementations (`RoadlineViewModel.kt`)**:
  * **`toggleHotspot`**: Attempts programmatic direct toggle via `TetheringManager` / `WifiManager.setWifiApEnabled`. When OS permissions restrict direct toggling, directly opens the dedicated `android.settings.TETHER_SETTINGS` page instead of the generic internet panel.
  * **`toggleMobileData`**: Attempts programmatic direct toggle via `TelephonyManager.setDataEnabled`. When OS permissions restrict direct toggling, directly opens dedicated `Settings.ACTION_DATA_ROAMING_SETTINGS` / `Settings.ACTION_NETWORK_OPERATOR_SETTINGS` instead of the generic internet panel.

### 4. Fallback & Rollback Plan
* If reverting the dynamic greeting: in [`DashboardScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/dashboard/DashboardScreen.kt), remove `dynamicSubtitle` and restore static `"Drive safe • Ready when you are"`.
* If reverting connectivity toggles: restore simple `openHotspotSettings` / `openMobileDataSettings` calls in [`RoadlineViewModel.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/RoadlineViewModel.kt).

---

## [1.5.0] - 2026-10-17

### 1. Audio Transport Controls Scaling & Cut-off Fix ([`MediaCard.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/MediaCard.kt))
* **Root Cause**: On tablet displays with narrower tile ratios (such as 1200x2000 5:3 portrait-width ratios in landscape), splitting the playback row into two equal `Modifier.weight(1f)` columns constrained the transport controls column to 50% width (~170dp). Because the previous controls required 204dp (56dp + 12dp + 68dp + 12dp + 56dp), the "Next Track" button was pushed past the right margin and clipped.
* **Responsive Layout Resolution**:
  * Set the Left Half (Album art + Track details) to `Modifier.weight(1f).padding(end = 8.dp)`.
  * Removed `weight(1f)` from the Right Half and applied `Modifier.wrapContentWidth()` with `Arrangement.spacedBy(8.dp, Alignment.End)`.
  * Rescaled tablet transport controls: Previous/Next buttons to `size(48.dp)` (icon 24dp) and Play/Pause button to `size(60.dp)` (icon 32dp), with album artwork adjusted to `size(68.dp)` with 12dp spacing.
  * Total controls footprint reduced from 204dp to 172dp, allowing compose layout measurement to prioritize controls while track text absorbs remaining space with `TextOverflow.Ellipsis`. Eliminates cut-off across all tablet aspect ratios.

### 2. Speedometer Tile: Full-Surface Tap for Trip Computer & Text Wrapping Elimination ([`SpeedometerTile.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/SpeedometerTile.kt))
* **Removed Header Trip Pills**: Removed the cramped "Trip" / "Trip Stats" pill button from the speedometer header in both standard tablet mode and compact screen mode. Completely eliminates ugly text wrapping on narrow columns and screens.
* **Full-Tile Tap Target**: Made the entire `SpeedometerTile` root card clickable (`clickable { showTripDialog = true }`) with accessibility semantics `"Speedometer tile. Tap to open Trip Computer"`. Drivers can now comfortably tap anywhere on the speedometer to open the full Trip Computer modal (distance, driving time, max speed, average speed, and trip reset).

### 3. True Pitch-Black AMOLED Theme Option ([`Enums.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/data/model/Enums.kt), [`Theme.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/theme/Theme.kt), [`DashboardWallpaper.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/DashboardWallpaper.kt), [`LeftControlPanel.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/LeftControlPanel.kt), [`SettingsScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/settings/SettingsScreen.kt))
* **`ThemeMode.AMOLED`**: Added dedicated AMOLED Black mode (`displayName = "AMOLED Black"`).
* **`RoadlineAmoledColorScheme`**: Implemented high-contrast dark color scheme with pure `#000000` background and surfaces (`surface = #000000`, `surfaceContainerLowest = #000000`), deep dark elevation tiers (`surfaceContainer = #0B0B0F`, `surfaceContainerHigh = #131318`, `surfaceContainerHighest = #1C1C23`), pure white primary typography (`#FFFFFF`), and crisp accent highlights.
* **100% OLED Pixel Power-Off**: In `DashboardWallpaper.kt`, added `isAmoled` detection. When active, all radial gradients and curved canvas lines are completely bypassed, guaranteeing true `#000000` pixels across the screen so OLED pixels shut off completely to maximize battery life.
* **Control Panel Integration**:
  * **Tablet Mode**: Expanded the control panel theme selector to 4 segments: `Light | Auto | Dark | AMOLED`.
  * **Compact Mode**: Updated single-tap cycle button to cycle `Auto -> Dark -> AMOLED -> Light -> Auto`.
* **Settings Integration**: Personalisation theme chips dynamically display all options with formatted titles (`displayName`), including `AMOLED Black`.

### 4. Direct Shortcut to Android System Settings ([`SettingsScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/settings/SettingsScreen.kt))
* **Permanent Navigation Rail Shortcut**: Added an "Android Settings" launcher button at the bottom of the left navigation rail in `SettingsScreen.kt`, separated by `Spacer(Modifier.weight(1f))`. Prominently styled in `surfaceContainerHighest` with `Icons.Default.Settings`.
* **Top Header Shortcut**: Added a quick-launch `IconButton` directly next to the "Settings" title header.
* Allows one-tap access to Android's native system settings from anywhere in the launcher settings without needing to locate the "About" tab.

### 5. Fallback & Rollback Plan
* If reverting tablet audio button sizing: In [`MediaCard.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/MediaCard.kt), restore the previous sizes (`84.dp` artwork, `56.dp` previous/next, `68.dp` play/pause) and split `Row` weights.
* If restoring the header trip pill: In [`SpeedometerTile.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/SpeedometerTile.kt), re-add the `Surface` pill in the header row and remove `Modifier.clickable` from the root `Card`.
* If reverting the AMOLED theme: In [`Enums.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/data/model/Enums.kt), remove `ThemeMode.AMOLED` and fallback any saved setting in `RoadlineSettingsRepository` to `ThemeMode.DARK`.

---

## [1.4.0] - 2026-10-15

### 1. Compact Screen Header, Inline Emblem & Control Panel Upward Shift
* **Inline Emblem with Driver Greeting (`GreetingBrandingHeader.kt`, `DashboardScreen.kt`)**:
  * On compact screens (`isCompactHeight == true`), the vehicle manufacturer emblem (or custom logo) is positioned inline on the right side of the driver greeting within `GreetingsCard`.
  * Tapping the inline emblem directly opens vehicle preferences.
* **Shifted Whole Control Panel Pane Up (`DashboardScreen.kt`)**:
  * Omitted `VehicleEmblemCard` from the top of `DashboardControlColumn` on compact screens.
  * The entire `LeftControlPanel` now starts at the very top of the control column, immediately reclaiming **52dp** of critical vertical space.
* **Eliminated Volume & Brightness Slider Overlap (`LeftControlPanel.kt`)**:
  * Rebalanced card vertical weights: **Connectivity** set to `weight(0.70f)` (1-row compact height) and **Display & Sound** expanded to `weight(1.30f)`.
  * Adjusted `SlateSlider` on compact screens: `trackHeight = 10.dp`, `containerHeight = 26.dp` with 1dp spacers and 6dp card padding.
  * **Bottom 3-Button Consolidation**: On compact screens, moved the Auto/Theme button into the bottom section alongside Settings and Custom quick action (`Auto | Settings | Custom`). Removed the standalone theme selector row, freeing up an additional **40dp** of vertical clearance exclusively for the Display & Sound sliders.
* **Tablet Isolation**:
  * Large tablet displays (`screenHeightDp >= 550`) maintain the separate 84dp `VehicleEmblemCard` at the top of the control column, full 30sp headline, 16sp subtitle, 32dp sliders, standalone 46dp 3-button segmented theme selector, and 2 wide quick action cards completely untouched.

### 2. Streamlined Compact Connectivity & Bottom 3-Button Action Row
* **Combined Internet Connectivity Tile (`LeftControlPanel.kt`)**:
  * On compact screens (`isCompact == true`), replaced the 2×2 connectivity grid (Wi-Fi, Bluetooth, Hotspot, Mobile Data) with a single, space-efficient horizontal row containing:
    1. **Internet Tile**: Dynamically unifies Wi-Fi and Mobile Data. When Wi-Fi is connected, displays `Icons.Default.Wifi` and the connected SSID. When Cellular data is active, displays `Icons.Default.NetworkCell` and "Mobile Data". When disconnected, displays `Icons.Default.WifiOff` and "Offline". Tapping launches Android's network/Internet settings.
    2. **Bluetooth Tile**: Displays active audio sink/car kit connection status and opens Bluetooth settings or connected device dialog.
* **3-Button Bottom Row (`LeftControlPanel.kt`)**:
  * On compact screens, consolidated the bottom section into 3 equal-width rounded buttons (`height = 38.dp`):
    1. **Auto Theme Button**: Cycles `Auto -> Dark -> Light -> Auto` with active mode indicator icon and highlighted container.
    2. **Settings Button**: Quick access to vehicle preferences launcher.
    3. **Custom Button**: User-configurable shortcut (Keep Screen On, Car Mode, Diagnostics, Stealth HUD, etc.).
* **Tablet Isolation**:
  * Large tablet screens retain the full 2×2 connectivity grid, standalone 3-button segmented selector row (`Light | Auto | Dark`), and 2 wide action cards without modification.

### 3. Compact Music Player: Centered Controls & Seekbar Overlap Resolution
* **Maximized Track Glanceability (`MediaCard.kt`)**:
  * When `isCompact == true`, omitted the album art thumbnail surface, eliminating horizontal cramping on compact screens.
* **Resolved Seekbar Overlap with Transport Controls**:
  * Bound the compact middle playback column with `Modifier.weight(1f)` and `verticalArrangement = Arrangement.Center`, guaranteeing it stays centered and never overflows into the seekbar.
  * Rescaled compact transport controls: Previous/Next to `size(36.dp)` (icon 20dp) and Play/Pause to `size(44.dp)` (icon 24dp), maintaining generous touch targets while reducing vertical footprint.
  * Optimized compact `SlateSlider` with `trackHeight = 8.dp` and `containerHeight = 18.dp`, with tight time readout padding, completely preventing any collision between the seekbar and transport controls.
* **Tablet Isolation**:
  * Large tablet screens preserve the 2-column layout (left album art + track details, right 56dp/68dp transport controls, 32dp seekbar) untouched.

### 4. Horizontal Navigation Shortcuts
* **Side-by-Side Home & Search Actions (`NavigationCard.kt`)**:
  * In idle navigation mode on compact screens, replaced the 2 vertically stacked cards with 2 side-by-side action tiles in a horizontal `Row`.
  * **Go Home**: Left tile with prominent `Icons.Default.Home` icon in primary container and "Home" label.
  * **Search**: Right tile with prominent `Icons.Default.Search` icon in primary container and "Search" label.
* **Tablet Isolation**:
  * Large tablet screens preserve the 2 stacked horizontal action cards with full home address readout and chevrons.

### 5. Text-Only Speedometer & Time/Weather Readouts
* **Text-Only Speedometer (`SpeedometerTile.kt`)**:
  * When `isCompact == true`, omitted the `Canvas` analog gauge and vertical divider.
  * Displays a focused text-only layout: "SPEED" header, "Trip Stats" text button, large 44sp digital speed number, speed unit (`KM/H` or `MPH`), GPS lock status, and digital compass heading text.
* **Text-Only Time & Weather (`WeatherDateTile.kt`)**:
  * When `isCompact == true`, omitted the weather icon container box and calendar icon.
  * Left side displays pure text weather: large temperature readout (`36°`), unit, condition description, and High/Low temperatures.
  * Right side displays pure text clock and calendar: large digital time (`38sp`), AM/PM indicator, and full date string (`Thursday, 15 Oct`).
### 6. Edge-to-Edge Punch Hole Wrap-Around (Zero Right-Side UI Shift)
* **Cutout Short Edges Window Mode (`MainActivity.kt`, `values-v28/themes.xml`)**:
  * Configured `android:windowLayoutInDisplayCutoutMode="shortEdges"` in XML themes and programmatically via `WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`.
  * Allows the Android application window to render into the physical display cutout areas on the short edges (left and right sides in landscape orientation), preventing the OS from letterboxing the window or pushing content away from the punch hole.
* **Eliminated Unwanted Inset Padding (`DashboardScreen.kt`, `AppDrawerScreen.kt`, `SettingsScreen.kt`)**:
  * Replaced `safeDrawingPadding()` with `contentWindowInsets = WindowInsets(0, 0, 0, 0)` on the root `Scaffold` across all screens.
  * Completely eliminated the asymmetric right-side UI gutter/shift caused by camera punch holes on phone screens.
  * UI now spans symmetrically from bezel to bezel, wrapping smoothly around the camera cutout with clean vehicle dashboard margins (`sidePadding = 8.dp / 14.dp`).

---

### Fallback Plan (Rollback & Recovery Procedures)

If any regressions or device-specific incompatibilities arise, use the following rollback steps:

1. **Reverting Compact Header & Greeting:**
   * In [`DashboardScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/dashboard/DashboardScreen.kt#L160), change `headerHeight = if (isCompactHeight) 44.dp else 84.dp` back to `70.dp / 84.dp`.
   * In [`GreetingBrandingHeader.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/GreetingBrandingHeader.kt#L80-L100), adjust `fontSize` from `15.sp / 11.sp` back to `22.sp / 13.sp`.
2. **Reverting Compact Connectivity & Bottom 3-Button Action Row:**
   * In [`LeftControlPanel.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/LeftControlPanel.kt#L225-L330), remove the compact Internet + Bluetooth row branch to restore the 2×2 grid across all devices.
   * In [`LeftControlPanel.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/LeftControlPanel.kt#L700-L840), remove the compact 3-button bottom row (`Auto | Settings | Custom`) and render the standalone 3-button segmented selector row for all screen sizes.
3. **Reverting Compact Music Player Layout & Seekbar Dimensions:**
   * In [`MediaCard.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/MediaCard.kt#L200-L290), remove the `if (isCompact)` branch in active playback and let all devices use the side-by-side album art layout.
   * In [`MediaCard.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/MediaCard.kt#L470-L510), remove the compact `trackHeight = 8.dp` and `containerHeight = 18.dp` parameters from `SlateSlider` to restore default dimensions.
4. **Reverting Compact Navigation Shortcuts:**
   * In [`NavigationCard.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/NavigationCard.kt#L330-L390), remove the `if (isCompact)` horizontal `Row` branch in `IdleNavigationContent` to restore the 2 stacked cards.
5. **Reverting Text-Only Speedometer & Time/Weather:**
   * In [`SpeedometerTile.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/SpeedometerTile.kt#L187-L290) and [`WeatherDateTile.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/WeatherDateTile.kt#L65-L160), remove the `if (isCompact)` branches to restore the analog gauge canvas and weather icon containers on compact screens.
6. **Reverting Display Cutout Wrap-Around:**
   * In [`MainActivity.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/MainActivity.kt#L68-L73) and `values-v28/themes.xml`, remove `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`.
   * In [`DashboardScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/dashboard/DashboardScreen.kt#L140-L145), restore `modifier.safeDrawingPadding()` and remove `contentWindowInsets = WindowInsets(0, 0, 0, 0)`.

---

## [1.3.0] - 2026-10-15

### 1. Centered Weather & Digital Clock Layout (Material Design 3 Icons)
* **Centered Information Alignment (`WeatherDateTile.kt`)**:
  * Both the **Weather section (Left)** and the **Clock & Date section (Right)** are now centered horizontally (`horizontalAlignment = Alignment.CenterHorizontally`) and vertically within their half of the card, eliminating edge-hugging clutter.
* **Official Material Design 3 Weather Assets (No Emojis)**:
  * Replaced all emoji characters (such as `☔`) with crisp, vector Material 3 icons (`Icons.Default.WaterDrop`, `Icons.Default.AcUnit`, etc.).
  * Weather conditions use dedicated MD3 vector graphics:
    * `CLEAR_DAY`: `Icons.Default.WbSunny` (Golden Amber)
    * `CLEAR_NIGHT`: `Icons.Default.Nightlight` (Soft Blue)
    * `PARTLY_CLOUDY`: `Icons.Default.WbCloudy` (Warm Sun + Cloud)
    * `CLOUDY`: `Icons.Default.Cloud` (Slate Grey)
    * `RAIN`: `Icons.Default.WaterDrop` (Light Blue)
    * `SNOW`: `Icons.Default.AcUnit` (Ice Blue)
    * `THUNDERSTORM`: `Icons.Default.Thunderstorm` (Electric Blue)
    * `FOG`: `Icons.Default.Cloud` (Atmospheric Grey)
  * Rain chance indicator displays a polished Material 3 `WaterDrop` container badge with percentage text.

### 2. 12-Hour (AM/PM) vs 24-Hour (HH:MM) Clock & Full Day Name Date Formatting
* **Configurable Clock Format (`SystemStatusMonitor.kt`, `RoadlinePreferencesRepository.kt`, `SettingsScreen.kt`)**:
  * Added **Clock Display Format** preference setting under **Display & Sound**:
    * **12-Hour (AM/PM)**: Renders digital time in `hh:mm` format accompanied by an accentuated `AM` or `PM` badge pill.
    * **24-Hour (HH:mm)**: Standard 24-hour military/international format without AM/PM text.
  * Preferences persist in DataStore and are included in JSON backup export/import files.
* **Full Day Name Date Formatting**:
  * Updated date format to `EEEE, dd MMM` (e.g., **"Thursday, 15 Oct"**), providing full weekday readability at glance speed.

### 3. Increased Typography & Emblem Scale
* **Header Hierarchy Improvements (`GreetingBrandingHeader.kt`)**:
  * Increased greeting headline font size to **22sp (compact) / 30sp (standard)** with `FontWeight.ExtraBold`.
  * Increased driver subtitle font size to **13sp (compact) / 16sp (standard)** with `FontWeight.Medium`.
  * Increased vehicle emblem size to **56dp (compact) / 72dp (standard)**, and fallback "SlateDrive" brand logo to **26dp/34dp** with **headlineSmall** typography.
  * Adjusted top header height in `DashboardScreen.kt` to **70dp / 84dp** to give the larger graphics ample breathing room.

### 4. Smart Smaller Screen Adaptation (Compact Landscape Pager)
* **Adaptive Bento Architecture (`DashboardScreen.kt`)**:
  * **Tablets (`screenHeightDp >= 550`)**: Full 2×2 Bento Grid displaying all 4 cards (`SpeedometerTile`, `WeatherDateTile`, `NavigationCard`, `MediaCard`) simultaneously.
  * **Compact Displays / Smartphones (`screenHeightDp < 550`)**:
    * Instead of squeezing 4 cards into 2 vertical rows (which collapsed card height to ~100dp), dynamically transitions to an adaptive 1-row `HorizontalPager`.
    * **Page 0 (Driving & Media)**: `NavigationCard` + `MediaCard` side-by-side with full vertical height.
    * **Page 1 (Instruments & Weather)**: `SpeedometerTile` + `WeatherDateTile` side-by-side with full vertical height.
    * **Segmented Pill Selector**: High-glance tap targets (`[Navigation & Audio]` • `[Instruments & Weather]`) with animated selection indicators.
    * **Auto-Routing Focus**: Automatically animates to Page 0 when an active navigation route is detected.
    * **Preserved Full Functionality**: Bottom Favorites Dock, Side Control Panel, Volume/Brightness sliders, and connectivity toggles remain 100% accessible and operational.

### 5. Enhanced Stealth HUD Mode (Gestures & Split Navigation)
* **Bold Time Readout**:
  * Bold digital time numeral in `HH:MM` format with an `AM`/`PM` badge indicator.
* **Dynamic Center Hero Area**:
  * **When Navigation is Active**: Automatically splits into a dual hero layout:
    * **Left**: Clean minimalist speed readout (`currentSpeed` + `speedUnit`).
    * **Right**: Large turn-by-turn maneuver arrow (rotated to angle), maneuver title, high-contrast road instruction, and ETA/distance.
  * **When Navigation is Idle**: Expands to full-width centered high-contrast speedometer.
* **Gesture-Controlled Music Skipping**:
  * **Swipe Left**: Skips to the next music track (`onSkipNextClick`).
  * **Swipe Right**: Skips to the previous music track (`onSkipPreviousClick`).
  * **Tap Anywhere**: Exits Stealth HUD mode immediately back to the dashboard.
  * Subtitle hint: `"STEALTH HUD • SWIPE ◄ ► TO SKIP TRACK • TAP ANYWHERE TO EXIT"`.

---

### Fallback Plan (Rollback & Recovery Procedures)

If any regressions or device-specific incompatibilities arise, use the following rollback steps:

1. **Reverting to 2×2 Bento Grid on Small Screens:**
   * In [`DashboardScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/dashboard/DashboardScreen.kt#L180-L310), replace the `if (isCompactHeight)` `HorizontalPager` branch by restoring the single standard 2-row `Column` containing the 2 `Row` elements. All child tile components accept `isCompact` and will scale to the available height.
2. **Reverting Stealth HUD Touch Gestures:**
   * In [`DashboardScreen.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/dashboard/DashboardScreen.kt#L570-L610), remove `pointerInput(Unit)` and restore `.clickable(onClick = onDismiss)` on the outer `Box`.
3. **Reverting Clock/Date Format Changes:**
   * In [`SystemStatusMonitor.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/system/SystemStatusMonitor.kt#L240-L260), change `dateFormat` back to `SimpleDateFormat("EEE, d MMM", Locale.getDefault())` and `timePattern` back to `"h:mm"`.
4. **Reverting Weather Tile Icons:**
   * In [`WeatherDateTile.kt`](file:///c:/Users/Home-PC/Documents/SlateDrive/app/src/main/java/com/samsara/slatedrive/ui/components/WeatherDateTile.kt), change `horizontalAlignment = Alignment.CenterHorizontally` back to `Alignment.Start` if left-aligned density is preferred.

---

## [1.2.0] - 2026-10-15

### 1. Full-Screen Bento Box Dashboard Architecture
* **Blueprint-Matched Grid Layout (`DashboardScreen.kt`)**:
  * Restructured the dashboard into an edge-to-edge Bento Box grid following the automotive blueprint.
* **Top Header Row**: Symmetrical pairing between **Driver Greetings Area** (personalized greeting, cabin message, subtitle) and **Vehicle Emblem Area** (matching height, showcasing authentic manufacturer badge or custom logo). Removed card tile background containers so typography and insignia float cleanly and borderlessly directly over the dashboard wallpaper.
  * **Middle 2×2 Bento Grid**: Strictly equal dimensions across all 4 central cards (`SpeedometerTile`, `WeatherDateTile`, `NavigationCard`, `MediaCard`). Every tile uses `fillMaxSize()` and balanced vertical distribution to prevent height collapse or asymmetrical voids.
  * **Bottom Favorites Dock**: Sits directly under the 2×2 grid, spanning the entire width of the wide section.
  * **Control Panel Pane**: Seamlessly fills the remaining vertical height of the control column, perfectly aligning its bottom edge with the bottom of the Favorites dock.
  * **LHD / RHD Ergonomics**: Supports instantaneous left or right hand drive column swapping while preserving exact bento tile proportions and vertical alignments.

### 2. Dynamic Turn-by-Turn Navigation Tile & Multi-Line Text Wrapping
* **Background Route Detection (`NavigationGuidanceHelper.kt`, `MediaNotificationListenerService.kt`)**:
  * Automatically intercepts ongoing navigation notifications from navigation apps (Google Maps, Waze, etc.) running in the background.
  * Parses maneuver directions (`TURN_LEFT`, `TURN_RIGHT`, `SLIGHT_LEFT`, `SLIGHT_RIGHT`, `SHARP_LEFT`, `SHARP_RIGHT`, `U_TURN`, `ROUNDABOUT`, `STRAIGHT`, `DESTINATION`).
  * Extracts turn distance, road/street instructions, and ETA/time remaining subtext.
* **Dual-State Dynamic Tile (`NavigationCard.kt`)**:
  * **Active Mode**: Transforms into a live turn-by-turn guidance tile displaying high-visibility directional maneuver arrows (with calibrated rotation angles), street name, and an ETA pill. Single tap anywhere opens the active navigation application via its PendingIntent.
  * **Multi-Line Text Wrapping**: Configured `softWrap = true` with generous multi-line allocations (`maxLines = 2` for maneuver title, `maxLines = 3` for street instruction) and tailored line heights so long road and avenue names wrap naturally to the next line without getting truncated.
  * **Idle Mode**: Cleanly falls back to fast driver shortcuts (**Go Home** to configured address and **Search** destination).

### 3. Live Media Playback Seekbar Ticker & Symmetry Fix
* **Continuous Playback Position Extrapolation (`MediaSessionHelper.kt`)**:
  * Fixed issue where the seekbar did not advance during active playback.
  * Added `computeEstimatedPosition(pbState)` using `lastPositionUpdateTime` and `playbackSpeed`.
  * Implemented a 500ms ticker (`positionTickerRunnable`) on `mainHandler` that continuously updates `positionMs` while playing, delivering smooth, real-time seekbar progress.
* **Now Playing Card Height Symmetry (`MediaCard.kt`)**:
  * Fixed sizing mismatch where the Now Playing card collapsed smaller than the Navigation card.
  * Applied `fillMaxSize()` and `Arrangement.SpaceBetween` to guarantee exact 1:1 proportional sizing with the Navigation card in all playback states (empty, permission required, or active).

### 4. Direct File Export / Import & Streamlined About Section (`SettingsScreen.kt`)
* **Storage Access Framework Integration**:
  * Added **Export to File** using Android's `ActivityResultContracts.CreateDocument("application/json")` to save settings directly to `slatedrive-backup.json` on device storage or external drives.
  * Added **Import from File** using `ActivityResultContracts.OpenDocument()` to restore configuration directly from any saved JSON file.
  * Preserved clipboard "Copy" and "Paste" buttons as secondary fallback utilities.
* **Streamlined About Section**:
  * Removed internal developer-facing clutter ("Target SDK: 36", "Min SDK: 26", "Jetpack Compose architecture").
  * Replaced dense, multi-paragraph legalistic disclaimers with an elegant, modern **Driver Safety Notice** banner.
  * Clean presentation focused on app version, system access management, and configuration backup.

---

## [1.1.0] - 2026-10-15

### 1. Trip Computer & Ride Session Statistics
* **Telemetry Accumulation (`GpsSpeedManager.kt`)**:
  * Real-time calculation and tracking of:
    * Total trip distance (with distance filtering between 1m and 500m when moving above 0.3 m/s to discard stationary GPS signal jitter).
    * Elapsed driving duration (hours, minutes, seconds).
    * Maximum speed reached during the trip session.
    * Average driving speed computed across moving duration.
* **Speedometer Inspection Dialog (`SpeedometerTile.kt`)**:
  * Tap anywhere on the Speedometer tile to view the full Trip Computer modal.
  * Prominent **Reset Trip** button to zero out session distance, duration, and peak speeds.
* **Behaviour Settings Trip Summary (`SettingsScreen.kt`)**:
  * Live-updating Trip Computer Session card under **Settings > Behaviour** displaying current session stats with a dedicated Reset Trip button.

### 2. Digital Compass Bearing & Cardinal Heading
* **Heading Computation (`GpsSpeedManager.kt`, `Models.kt`)**:
  * Calculates real-time GPS bearing degrees (0° to 359°).
  * Automatically maps degrees to the 8 standard cardinal points (**N, NE, E, SE, S, SW, W, NW**).
* **Speedometer Compass Badge (`SpeedometerTile.kt`)**:
  * Displays a rotating directional arrow icon with live cardinal heading and degree readout directly beside the digital speed telemetry.
* **Quick Action Compass Shortcut**:
  * Added `QuickActionIcon.COMPASS` for customizable steering shortcuts.

### 3. Night Driving "Stealth HUD / Screen Dimmer" Mode
* **Minimalist Glare Reduction (`DashboardScreen.kt`)**:
  * One-tap true-black (`#000000`) HUD overlay designed for night driving on unlit highways and country roads.
  * Significantly reduces dashboard reflections against the windshield and conserves power on OLED/AMOLED car screens.
  * Displays extra-large digital speed, compass heading, and automotive digital clock.
  * Single tap anywhere dismisses the HUD and returns to the active dashboard.
* **Quick Action Trigger (`Enums.kt`, `RoadlineViewModel.kt`)**:
  * Added `QuickActionType.TOGGLE_STEALTH_HUD` and `QuickActionIcon.MOON` for immediate 1-tap activation from the control center pane.

### 4. Speed-Dependent Volume Control (SDVC)
* **Acoustic Noise Compensation (`RoadlineViewModel.kt`, `RoadlinePreferencesRepository.kt`)**:
  * Automatically adjusts media playback volume to counteract rising tire, engine, and wind noise at highway speeds.
  * Multi-threshold stepped logic:
    * Under 40 km/h: Driver's baseline volume.
    * 40 to 75 km/h: Level-based volume step 1.
    * 75 to 110 km/h: Level-based volume step 2.
    * Over 110 km/h: Level-based volume step 3.
  * Automatically returns to baseline volume when slowing down or stopping at intersections.
* **Sensitivity Selector (`SettingsScreen.kt`)**:
  * Configurable sensitivity under **Settings > Display & Sound**: **Level 1 (Subtle)**, **Level 2 (Medium)**, or **Level 3 (Aggressive)**.

### 5. Temperature Unit Selector (°C vs °F) & Daily Forecast
* **Unit Conversion (`TemperatureUnit`, `WeatherManager.kt`)**:
  * Switch between **Celsius (°C)** and **Fahrenheit (°F)** with instant reactive conversion across all weather readouts.
  * Accessible via FilterChips under **Settings > Display & Sound**.
* **Daily Forecast Expansion (`WeatherDateTile.kt`, `WeatherManager.kt`)**:
  * Open-Meteo API query expanded to request `daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max`.
  * Renders daily High/Low forecast badge (**H: X°  L: Y°**) and precipitation probability badge (**☔ Z%**) inside the Weather & Date tile.

### 6. Tactile Haptic Feedback
* **Touchscreen Feedback (`RoadlinePreferencesRepository.kt`, `FavouritesDock.kt`, `LeftControlPanel.kt`)**:
  * Integrated subtle tactile haptic vibration for in-vehicle touchscreen controls.
  * Triggers on control center toggles, quick action clicks, and favourite app dock presses.
  * Driver can enable or disable haptics under **Settings > Display & Sound > Tactile Haptic Feedback**.

### 7. Configurable Favourites Dock Count (4, 5, or 6 Apps)
* **Dock Density Customization (`FavouritesDock.kt`, `RoadlinePreferencesRepository.kt`, `SettingsScreen.kt`)**:
  * Configurable favourites dock count allowing **4, 5, or 6 applications** (**Settings > Applications**).
  * Dynamically computes squircle sizes (`86.dp` down to `72.dp`), horizontal paddings, and icon vectors to guarantee perfect fit on wide tablet displays.

### 8. Custom Interior Accent Color Themes
* **Palette Presets (`AccentColor`, `Theme.kt`, `RoadlineViewModel.kt`)**:
  * Added 6 automotive-tailored color schemes that dynamically tint Material Design 3 primary, container, and surface colors:
    * **Slate Blue (Default)**: Modern tech cockpit look.
    * **BMW Warm Amber**: Amber backlighting matching BMW instrument clusters.
    * **Mazda Soul Red**: Premium metallic red theme.
    * **Mercedes Cyan**: Modern Mercedes teal/cyan ambient lighting.
    * **Ford Performance Blue**: Classic high-contrast blue.
    * **British Racing Green**: Traditional deep motorsport green.
  * Interactive color swatch picker in **Settings > Personalisation**.

### 9. Bluetooth Audio Sink Inspection
* **Device Inspection Dialog (`SystemStatusMonitor.kt`, `LeftControlPanel.kt`)**:
  * Tapping the Bluetooth connectivity toggle opens an inspection dialog showing the currently connected Bluetooth audio sink (e.g. car head unit, external DSP, speaker) and connection status.
  * Includes a direct action button to open system Bluetooth settings.

### 10. Vehicle Ignition & Power Automation
* **Hardware Power Intent Listeners (`SystemStatusMonitor.kt`, `RoadlineViewModel.kt`)**:
  * Monitors `ACTION_POWER_CONNECTED` and `ACTION_POWER_DISCONNECTED` hardware broadcasts.
  * When ignition power is cut (charger disconnected), automatically pauses active media playback and prevents battery drain.
  * Configurable under **Settings > Behaviour > Ignition & Power Automation**.

### 11. Backup & Restore Launcher Configuration
* **JSON Export/Import Serialization (`RoadlinePreferencesRepository.kt`, `SettingsScreen.kt`)**:
  * Full launcher configuration serialized into a clean JSON structure (vehicle brand, favourite apps, dock count, accent colors, speed/temperature units, layout alignment).
  * **Export Settings**: One-tap copy to system clipboard with visual confirmation.
  * **Restore Settings**: Paste JSON payload in an AlertDialog to restore all preferences instantly. Located in **Settings > About**.

### 12. Expanded Test Suite
* **Unit Test Coverage (`SlateDriveUnitTest.kt`)**:
  * Verified default settings for all new features and enums.
  * Verified Celsius to Fahrenheit conversion math.
  * Verified favourites dock slot count expansion and clamping (4..6).
  * Verified accent color palette hex values and display names.
  * Verified quick action types, compass cardinal heading mapping (0°..360° to 8 directions), trip computer metrics formatting, and SDVC stepped volume compensation.
  * All tests pass cleanly (`./gradlew testDebugUnitTest`).

---

## [Unreleased] - 2026-10-14

### 1. Control Center Pane & Screen Adaptation
* **Screen Filling & Optimized Slider Spacing (16:10 Display Target)**:
  * Eliminated excessive void space around Screen Brightness and Media Volume sliders by switching to compact vertical spacing (`spacedBy(2.dp..4.dp)`) without restrictive child weights.
  * Balanced connectivity card weight (`0.85f`) and display & sound card weight (`1f`) to free up substantial vertical room.
* **Balanced Connectivity Section**:
  * Added **Personal Hotspot** and **Mobile Data** quick toggles alongside Wi-Fi and Bluetooth in a 2×2 grid.
  * Refined tile container sizes (`24.dp / 32.dp` circular badge with `14.dp / 18.dp` icon vectors) for a neat, compact cockpit feel.
  * Active connections highlight current SSID or status with the primary theme color.
* **Optimized Display & Sound Section**:
  * Reduced icon circular badges to `24.dp / 32.dp` with `14.dp / 18.dp` icon vectors for maximum thumb clearance.
  * Integrated unified `SlateSlider` components (16dp rounded capsule tracks) for screen brightness and volume.
* **Refined Theme Selector & Quick Actions**:
  * Set Theme Selector height to `38.dp / 46.dp` and Quick Actions height to `44.dp / 56.dp`.
* **Vehicle Brand Emblem Bottom Card**:
  * Relocated vehicle brand emblem from the top greeting header to a dedicated card at the bottom of the Control Center Pane (`54.dp / 74.dp` card, `44.dp / 60.dp` emblem height).
  * Centered box alignment accommodating Ford, BMW, Mercedes-Benz, Mazda, Nissan, or user-uploaded custom emblems.

---

### 2. Driver Steering Location / Dynamic Control Center Position (LHD vs RHD)
* **Steering Wheel Side Adaptability**:
  * Drivers in Left-Hand Drive (LHD, e.g. Americas/Europe) and Right-Hand Drive (RHD, e.g. UK/Australia/Japan/India) markets can configure the control panel position.
  * **Left Side (LHD)**: Places the control center pane on the left edge closest to the driver's reach in LHD vehicles, with the 2×2 tile grid and dock on the right.
  * **Right Side (RHD)**: Dynamically swaps the layout so the control center pane is placed on the right edge closest to RHD drivers, with the 2×2 tile grid and dock on the left.
  * Horizontal margins dynamically mirror (`start = 8.dp, end = 16.dp` vs `start = 16.dp, end = 8.dp`) to maintain symmetrical cockpit margins.
  * Selectable under **Settings > Behaviour > Control Center Position (Driver Steering Side)** with instant DataStore persistence.

---

### 3. Strict Material Design 3 Slider & Transport Controls
* **Strict MD3 Slider Architecture (`SlateSlider.kt`)**:
  * Implemented official Material Design 3 slider specification: **`16.dp`** capsule track container with rounded ends.
  * Standard MD3 thumb (pill/handle) and touch container (`44.dp`).
  * Used for Volume, Brightness, and Seekbar across `LeftControlPanel.kt`, `MediaCard.kt`, and `SettingsScreen.kt`.
* **Interactive Media Scrubbing & Seeking (`MediaCard.kt`, `MediaSessionHelper.kt`)**:
  * Connected Now Playing seek bar to live Android `MediaSession` transport controls via `MediaController.TransportControls.seekTo(positionMs)`.
  * Real-time drag state feedback (`isDragging`, `dragProgress`) with live time readout update while dragging.
  * Instant local playback state update (`copy(positionMs = targetMs)`) to eliminate UI latency before the media service's next state tick.
* **Prominently Enlarged MD3 Media Controls (`MediaCard.kt`)**:
  * Redesigned active playback layout into an ergonomic 2-column horizontal split:
    * **Left Side**: Album art (`84.dp` / `56.dp`), track title, artist, and media session app badge.
    * **Right Side**: Prominently enlarged official Material Design 3 transport buttons:
      * **Play/Pause**: Large `74.dp` (`58.dp` compact) `FilledIconButton` with `42.dp` (`32.dp` compact) icon vector.
      * **Previous / Next Track**: `58.dp` (`48.dp` compact) `FilledTonalIconButton` with `32.dp` (`26.dp` compact) icon vector.
    * **Bottom**: Full-width interactive `SlateSlider` playback seekbar with real-time scrub duration and time readouts.

---

### 4. Symmetrical 2×2 Dashboard Tile Grid
* **Four Equal-Sized Dashboard Tiles**:
  * **SpeedometerTile (`SpeedometerTile.kt`)**:
    * **Digital Speed** on the left side with bold numeral, unit, and GPS lock indicator.
    * **Analog Speedometer Gauge (0 to 240)** on the right side: 270-degree sweep arc, smooth needle animation, minor/major ticks (0, 40, 80, 120, 160, 200, 240) with numerical markings, center pivot ring, and auto-adapting unit symbol (`KM/H` or `MPH`).
  * **WeatherDateTile (`WeatherDateTile.kt`)**:
    * **Weather on the Left Area**: Condition icon surface, large bold temperature readout, unit, and condition label.
    * **Clock & Date on the Right Area**: Prominent digital clock, calendar date row, filling the right area.
  * **NavigationCard (`NavigationCard.kt`)**: One-tap Go Home routing, Search shortcut, estimated route info.
  * **MediaCard (`MediaCard.kt`)**: Track metadata, album artwork, MD3 seekbar, and MD3 transport controls.
* **Responsive Row & Column Layout**:
  * Outer column and inner rows use `weight(1f)` so all four tiles remain identical in height and width across various tablet aspect ratios.

---

### 5. Curated Vehicle Emblems & Custom Logo Support
* **Curated Brand Selection**:
  * Retained exclusive car brands: **Ford**, **BMW**, **Mercedes-Benz**, **Mazda**, and **Nissan**.
  * Retained **App Icon** as the default launcher emblem.
  * Retained **Custom Logo** (user image upload from device storage).
  * Retained **No Logo** option for a minimalist status bar.
  * Cleaned up unselected third-party brand assets and enums.

---

### 6. Road Safety & GPS Speedometer Disclaimers
* **Cleaned Up Display & Sound Settings**:
  * Removed the GPS Speedometer warning callout from the Display & Sound settings tab to keep speed settings clean and focused.
* **Comprehensive Legal & Safety Card in About**:
  * Kept the comprehensive Road Safety & Driver Responsibility disclaimer card exclusively in the About settings menu, covering driving distractions, operating controls only while parked, and not relying on auxiliary GPS speed for legal speedometer adherence.

---

### 7. Quality & Architecture Fixes
* **Lint Resolution**: Fixed Android Lint `WrongConstant` issue in `SystemStatusMonitor.kt` by using `BluetoothAdapter.STATE_CONNECTED`.
* **Testing**: All unit tests in `SlateDriveUnitTest.kt` and Gradle verification checks (`./gradlew check`, `./gradlew assembleDebug`) pass cleanly.
