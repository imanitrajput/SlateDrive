package com.samsara.slatedrive

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.theme.RoadlineTheme
import com.samsara.slatedrive.ui.RoadlineViewModel
import com.samsara.slatedrive.ui.dashboard.DashboardScreen
import com.samsara.slatedrive.ui.drawer.AppDrawerScreen
import com.samsara.slatedrive.ui.settings.SettingsScreen

@Composable
fun SlateDriveApp(
    viewModel: RoadlineViewModel = viewModel(),
    onUpdateScreenBrightness: (Float?) -> Unit,
    onUpdateKeepScreenOn: (Boolean) -> Unit
) = RoadlineApp(viewModel, onUpdateScreenBrightness, onUpdateKeepScreenOn)

@Composable
fun RoadlineApp(
    viewModel: RoadlineViewModel = viewModel(),
    onUpdateScreenBrightness: (Float?) -> Unit,
    onUpdateKeepScreenOn: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val systemStatus by viewModel.systemStatus.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val favouriteApps by viewModel.favouriteApps.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    // Apply Window Brightness and Keep Screen On with LaunchedEffect
    val manualBrightness = if (settings.brightnessMode == BrightnessMode.MANUAL) settings.manualBrightness else null
    androidx.compose.runtime.LaunchedEffect(manualBrightness) {
        onUpdateScreenBrightness(manualBrightness)
    }
    androidx.compose.runtime.LaunchedEffect(settings.keepScreenOn) {
        onUpdateKeepScreenOn(settings.keepScreenOn)
    }

    val isDark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }

    RoadlineTheme(
        themeMode = settings.themeMode
    ) {
        val backStack = rememberNavBackStack(DashboardDestination)

        BackHandler(enabled = backStack.size > 1) {
            backStack.removeLastOrNull()
        }

        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            entryProvider = entryProvider {
                entry<DashboardDestination> { _ ->
                    DashboardScreen(
                        status = systemStatus,
                        settings = settings,
                        playbackState = playbackState,
                        favouriteApps = favouriteApps,
                        installedApps = installedApps,
                        greetingPrefix = viewModel.getGreetingPrefix(),
                        isDarkTheme = isDark,
                        onWifiClick = { viewModel.openWifiSettings(context) },
                        onBluetoothClick = { viewModel.openBluetoothSettings(context) },
                        onBrightnessChange = { b: Float -> viewModel.setManualBrightness(b) },
                        onToggleAutoBrightness = {
                            val nextMode = if (settings.brightnessMode == BrightnessMode.AUTO) BrightnessMode.MANUAL else BrightnessMode.AUTO
                            viewModel.setBrightnessMode(nextMode)
                        },
                        onVolumeChange = { v: Int -> viewModel.setMediaVolume(v) },
                        onToggleMute = { viewModel.toggleMute() },
                        onThemeModeSelect = { tm: ThemeMode -> viewModel.setThemeMode(tm) },
                        onSettingsClick = { backStack.add(SettingsDestination) },
                        onQuickActionClick = { viewModel.executeQuickAction() },
                        onGoHomeClick = { viewModel.launchNavigationHome() },
                        onSearchClick = { viewModel.launchNavigation("") },
                        onPlayPauseClick = { viewModel.mediaPlayPause() },
                        onSkipNextClick = { viewModel.mediaSkipNext() },
                        onSkipPreviousClick = { viewModel.mediaSkipPrevious() },
                        onOpenMusicAppClick = { viewModel.launchMusic() },
                        onGrantNotificationPermissionClick = { viewModel.openNotificationSettings() },
                        onAppClick = { pkg -> viewModel.launchApp(pkg) },
                        onAllAppsClick = { backStack.add(AppDrawerDestination) },
                        onSetFavouriteSlot = { slot, pkg -> viewModel.setFavouriteApp(slot, pkg) },
                        onRemoveFavouriteSlot = { slot -> viewModel.removeFavouriteApp(slot) },
                        onSetPreferredNavApp = { pkg -> viewModel.setPreferredNavPackage(pkg) },
                        onSetPreferredMusicApp = { pkg -> viewModel.setPreferredMusicPackage(pkg) }
                    )
                }

                entry<AppDrawerDestination> {
                    AppDrawerScreen(
                        installedApps = installedApps,
                        includeSelf = settings.includeSelfInDrawer,
                        alphabetical = settings.drawerSortAlphabetical,
                        hiddenPackages = settings.hiddenPackages,
                        onAppClick = { pkg ->
                            viewModel.launchApp(pkg)
                        },
                        onBackToDashboard = {
                            backStack.removeLastOrNull()
                        },
                        onToggleHideApp = { pkg ->
                            viewModel.toggleHideApp(pkg)
                        }
                    )
                }

                entry<SettingsDestination> {
                    SettingsScreen(
                        settings = settings,
                        installedApps = installedApps,
                        favouriteApps = favouriteApps,
                        greetingPrefix = viewModel.getGreetingPrefix(),
                        onBackToDashboard = { backStack.removeLastOrNull() },
                        onSetUserName = { viewModel.setUserName(it) },
                        onSetVehicleBrand = { viewModel.setVehicleBrand(it) },
                        onSetThemeMode = { viewModel.setThemeMode(it) },
                        onSetBrightnessMode = { viewModel.setBrightnessMode(it) },
                        onSetManualBrightness = { viewModel.setManualBrightness(it) },
                        onSetMediaVolume = { viewModel.setMediaVolume(it) },
                        onToggleMute = { viewModel.toggleMute() },
                        onSetFavouriteSlot = { slot, pkg -> viewModel.setFavouriteApp(slot, pkg) },
                        onRemoveFavouriteSlot = { slot -> viewModel.removeFavouriteApp(slot) },
                        onSetPreferredNavApp = { viewModel.setPreferredNavPackage(it) },
                        onSetPreferredMusicApp = { viewModel.setPreferredMusicPackage(it) },
                        onSetCarModeEnabled = { viewModel.setCarModeEnabled(it) },
                        onSetKeepScreenOn = { viewModel.setKeepScreenOn(it) },
                        onSetWallpaperMode = { viewModel.setWallpaperMode(it) },
                        onSetDrawerSortAlphabetical = { viewModel.setDrawerSortAlphabetical(it) },
                        onSetIncludeSelfInDrawer = { viewModel.setIncludeSelfInDrawer(it) },
                        onSetHomeAddress = { viewModel.setHomeAddress(it) },
                        onUnhideApp = { viewModel.unhideApp(it) },
                        onToggleHideApp = { viewModel.toggleHideApp(it) },
                        onUploadCustomEmblem = { viewModel.saveCustomCarEmblem(it) },
                        onResetCustomEmblem = { viewModel.resetCustomCarEmblem() },
                        onSetShowGpsSpeed = { viewModel.setShowGpsSpeed(it) },
                        onSetSpeedUnit = { viewModel.setSpeedUnit(it) },
                        onSetQuickActionType = { viewModel.setQuickActionType(it) },
                        onSetQuickActionLabel = { viewModel.setQuickActionLabel(it) },
                        onSetQuickActionPackage = { viewModel.setQuickActionPackage(it) },
                        onSetQuickActionIcon = { viewModel.setQuickActionIcon(it) },
                        onOpenDefaultLauncherSettings = { viewModel.openDefaultLauncherSettings(context) },
                        onOpenAndroidSettings = { viewModel.openAndroidSettings(context) },
                        onOpenNotificationAccessSettings = { viewModel.openNotificationSettings() }
                    )
                }
            }
        )
    }
}
