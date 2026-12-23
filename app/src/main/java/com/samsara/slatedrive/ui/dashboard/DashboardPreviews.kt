package com.samsara.slatedrive.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.samsara.slatedrive.data.model.AppInfo
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.MediaPlaybackState
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.model.WallpaperMode
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.theme.RoadlineTheme
import com.samsara.slatedrive.ui.drawer.AppDrawerScreen
import com.samsara.slatedrive.ui.settings.SettingsScreen

private val sampleStatus = SystemStatus(
    timeFormatted = "10:24",
    amPmFormatted = "AM",
    dateFormatted = "Thursday, 15 Oct",
    isWifiConnected = true,
    wifiSsid = "Home5G",
    isBluetoothEnabled = true,
    isBluetoothConnected = true,
    batteryPercent = 100,
    isCharging = true
)

private val sampleSettingsDark = RoadlineSettings(
    userName = "User",
    hasCompletedOnboarding = true,
    vehicleBrand = VehicleBrand.NONE,
    themeMode = ThemeMode.DARK,
    brightnessMode = BrightnessMode.AUTO,
    manualBrightness = 0.70f,
    mediaVolumePercent = 70,
    isMuted = false,
    favouritePackages = listOf("com.google.android.apps.maps", "com.spotify.music", "com.google.android.dialer", "com.google.android.apps.messaging"),
    carModeEnabled = true,
    wallpaperMode = WallpaperMode.DEFAULT_DARK_NAVY
)

private val sampleSettingsLight = sampleSettingsDark.copy(
    themeMode = ThemeMode.LIGHT
)

private val samplePlayback = MediaPlaybackState(
    title = "Good Days",
    artist = "SZA",
    album = "Good Days",
    appName = "Spotify",
    isPlaying = true,
    positionMs = 84000L,
    durationMs = 232000L,
    artwork = null,
    isAvailable = true,
    hasNotificationPermission = true
)

private val sampleFavourites = listOf(
    AppInfo("com.google.android.apps.maps", "", "Maps"),
    AppInfo("com.spotify.music", "", "Spotify"),
    AppInfo("com.google.android.dialer", "", "Phone"),
    AppInfo("com.google.android.apps.messaging", "", "Messages")
)

@Preview(name = "Dashboard - 16:10 Tablet Dark", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
fun DashboardDarkPreview() {
    RoadlineTheme(themeMode = ThemeMode.DARK) {
        DashboardScreen(
            status = sampleStatus,
            settings = sampleSettingsDark,
            playbackState = samplePlayback,
            favouriteApps = sampleFavourites,
            installedApps = sampleFavourites,
            greetingPrefix = "Good afternoon",
            isDarkTheme = true,
            onWifiClick = {},
            onBluetoothClick = {},
            onBrightnessChange = { _ -> },
            onToggleAutoBrightness = {},
            onVolumeChange = { _ -> },
            onToggleMute = {},
            onThemeModeSelect = { _ -> },
            onSettingsClick = {},
            onCarModeClick = {},
            onGoHomeClick = {},
            onSearchClick = {},
            onPlayPauseClick = {},
            onSkipNextClick = {},
            onSkipPreviousClick = {},
            onOpenMusicAppClick = {},
            onGrantNotificationPermissionClick = {},
            onAppClick = { _ -> },
            onAllAppsClick = {},
            onSetFavouriteSlot = { _, _ -> },
            onRemoveFavouriteSlot = { _ -> },
            onSetPreferredNavApp = { _ -> },
            onSetPreferredMusicApp = { _ -> }
        )
    }
}

@Preview(name = "Dashboard - 16:10 Tablet Light", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
fun DashboardLightPreview() {
    RoadlineTheme(themeMode = ThemeMode.LIGHT) {
        DashboardScreen(
            status = sampleStatus,
            settings = sampleSettingsLight,
            playbackState = samplePlayback,
            favouriteApps = sampleFavourites,
            installedApps = sampleFavourites,
            greetingPrefix = "Good afternoon",
            isDarkTheme = false,
            onWifiClick = {},
            onBluetoothClick = {},
            onBrightnessChange = { _ -> },
            onToggleAutoBrightness = {},
            onVolumeChange = { _ -> },
            onToggleMute = {},
            onThemeModeSelect = { _ -> },
            onSettingsClick = {},
            onCarModeClick = {},
            onGoHomeClick = {},
            onSearchClick = {},
            onPlayPauseClick = {},
            onSkipNextClick = {},
            onSkipPreviousClick = {},
            onOpenMusicAppClick = {},
            onGrantNotificationPermissionClick = {},
            onAppClick = { _ -> },
            onAllAppsClick = {},
            onSetFavouriteSlot = { _, _ -> },
            onRemoveFavouriteSlot = { _ -> },
            onSetPreferredNavApp = { _ -> },
            onSetPreferredMusicApp = { _ -> }
        )
    }
}

@Preview(name = "Dashboard - 8.7\" Tablet Dark (Xiaomi Pad)", widthDp = 950, heightDp = 520, showBackground = true)
@Composable
fun DashboardMediumTabletPreview() {
    RoadlineTheme(themeMode = ThemeMode.DARK) {
        DashboardScreen(
            status = sampleStatus,
            settings = sampleSettingsDark,
            playbackState = samplePlayback,
            favouriteApps = sampleFavourites,
            installedApps = sampleFavourites,
            greetingPrefix = "Good evening",
            isDarkTheme = true,
            onWifiClick = {},
            onBluetoothClick = {},
            onBrightnessChange = { _ -> },
            onToggleAutoBrightness = {},
            onVolumeChange = { _ -> },
            onToggleMute = {},
            onThemeModeSelect = { _ -> },
            onSettingsClick = {},
            onCarModeClick = {},
            onGoHomeClick = {},
            onSearchClick = {},
            onPlayPauseClick = {},
            onSkipNextClick = {},
            onSkipPreviousClick = {},
            onOpenMusicAppClick = {},
            onGrantNotificationPermissionClick = {},
            onAppClick = { _ -> },
            onAllAppsClick = {},
            onSetFavouriteSlot = { _, _ -> },
            onRemoveFavouriteSlot = { _ -> },
            onSetPreferredNavApp = { _ -> },
            onSetPreferredMusicApp = { _ -> }
        )
    }
}

@Preview(name = "Dashboard - Phone Landscape Dark", widthDp = 840, heightDp = 390, showBackground = true)
@Composable
fun DashboardPhoneLandscapePreview() {
    RoadlineTheme(themeMode = ThemeMode.DARK) {
        DashboardScreen(
            status = sampleStatus,
            settings = sampleSettingsDark,
            playbackState = samplePlayback,
            favouriteApps = sampleFavourites,
            installedApps = sampleFavourites,
            greetingPrefix = "Good afternoon",
            isDarkTheme = true,
            onWifiClick = {},
            onBluetoothClick = {},
            onBrightnessChange = { _ -> },
            onToggleAutoBrightness = {},
            onVolumeChange = { _ -> },
            onToggleMute = {},
            onThemeModeSelect = { _ -> },
            onSettingsClick = {},
            onCarModeClick = {},
            onGoHomeClick = {},
            onSearchClick = {},
            onPlayPauseClick = {},
            onSkipNextClick = {},
            onSkipPreviousClick = {},
            onOpenMusicAppClick = {},
            onGrantNotificationPermissionClick = {},
            onAppClick = { _ -> },
            onAllAppsClick = {},
            onSetFavouriteSlot = { _, _ -> },
            onRemoveFavouriteSlot = { _ -> },
            onSetPreferredNavApp = { _ -> },
            onSetPreferredMusicApp = { _ -> }
        )
    }
}

@Preview(name = "App Drawer - Landscape", widthDp = 1280, heightDp = 720, showBackground = true)
@Composable
fun AppDrawerPreview() {
    RoadlineTheme(themeMode = ThemeMode.DARK) {
        AppDrawerScreen(
            installedApps = sampleFavourites + listOf(
                AppInfo("com.waze", "", "Waze"),
                AppInfo("com.google.android.youtube", "", "YouTube"),
                AppInfo("com.android.chrome", "", "Chrome"),
                AppInfo("com.android.settings", "", "Settings")
            ),
            includeSelf = false,
            alphabetical = true,
            onAppClick = {},
            onBackToDashboard = {}
        )
    }
}

@Preview(name = "Settings - Landscape", widthDp = 1280, heightDp = 720, showBackground = true)
@Composable
fun SettingsPreview() {
    RoadlineTheme(themeMode = ThemeMode.DARK) {
        SettingsScreen(
            settings = sampleSettingsDark,
            installedApps = sampleFavourites,
            favouriteApps = sampleFavourites,
            greetingPrefix = "Good afternoon",
            onBackToDashboard = {},
            onSetUserName = {},
            onSetVehicleBrand = {},
            onSetThemeMode = {},
            onSetBrightnessMode = {},
            onSetManualBrightness = {},
            onSetMediaVolume = {},
            onToggleMute = {},
            onSetFavouriteSlot = { _, _ -> },
            onRemoveFavouriteSlot = {},
            onSetPreferredNavApp = {},
            onSetPreferredMusicApp = {},
            onSetCarModeEnabled = {},
            onSetKeepScreenOn = {},
            onSetWallpaperMode = {},
            onSetDrawerSortAlphabetical = {},
            onSetIncludeSelfInDrawer = {},
            onOpenDefaultLauncherSettings = {},
            onOpenAndroidSettings = {},
            onOpenNotificationAccessSettings = {}
        )
    }
}
