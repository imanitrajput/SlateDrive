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
    val isSettingsLoaded by viewModel.isSettingsLoaded.collectAsState()
    val isSunNightTime by viewModel.isSunNightTime.collectAsState()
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

    val autoDarkOverride = if (settings.autoThemeUseSunSchedule) isSunNightTime else null
    val isDark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> autoDarkOverride ?: isSystemInDarkTheme()
    }

    androidx.compose.runtime.LaunchedEffect(isSettingsLoaded) {
        if (isSettingsLoaded) {
            viewModel.maybeTriggerAutoLaunch()
        }
    }

    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
        val activity = view.context as? android.app.Activity ?: return@SideEffect
        androidx.core.view.WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightNavigationBars = !isDark
        }
    }

    RoadlineTheme(
        themeMode = settings.themeMode,
        useAmoledDark = settings.useAmoledDark,
        autoDarkOverride = autoDarkOverride,
        accentColor = settings.accentColor
    ) {
        val backStack = rememberNavBackStack(DashboardDestination)

        androidx.compose.runtime.LaunchedEffect(Unit) {
            viewModel.homeNavigationEvent.collect {
                while (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            }
        }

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
                        onWifiClick = { viewModel.toggleWifi(context) },
                        onWifiSettingsClick = { viewModel.openWifiSettings(context) },
                        onBluetoothClick = { viewModel.toggleBluetooth(context) },
                        onBluetoothSettingsClick = { viewModel.openBluetoothSettings(context) },
                        onHotspotClick = { viewModel.toggleHotspot(context) },
                        onHotspotSettingsClick = { viewModel.openHotspotSettings(context) },
                        onMobileDataClick = { viewModel.toggleMobileData(context) },
                        onMobileDataSettingsClick = { viewModel.openMobileDataSettings(context) },
                        onBrightnessChange = { b: Float -> viewModel.setManualBrightness(b) },
                        onToggleAutoBrightness = {
                            val nextMode = if (settings.brightnessMode == BrightnessMode.AUTO) BrightnessMode.MANUAL else BrightnessMode.AUTO
                            viewModel.setBrightnessMode(nextMode)
                        },
                        onVolumeChange = { v: Int -> viewModel.setMediaVolume(v) },
                        onToggleMute = { viewModel.toggleMute() },
                        onThemeModeSelect = { tm: ThemeMode -> viewModel.setThemeMode(tm) },
                        onSettingsClick = {
                            viewModel.cancelAutoLaunch()
                            backStack.add(SettingsDestination())
                        },
                        onEditFavouritesClick = { backStack.add(SettingsDestination("APPLICATIONS")) },
                        onQuickActionClick = { viewModel.executeQuickAction() },
                        onStartAudioRecording = { viewModel.startAudioRecordingIfPermitted() },
                        onOpenActiveNavigationClick = { viewModel.launchActiveNavigation() },
                        onGoHomeClick = { viewModel.launchNavigationHome() },
                        onSearchClick = { viewModel.launchNavigation("") },
                        onPlayPauseClick = { viewModel.mediaPlayPause() },
                        onSkipNextClick = { viewModel.mediaSkipNext() },
                        onSkipPreviousClick = { viewModel.mediaSkipPrevious() },
                        onSeekToClick = { viewModel.mediaSeekTo(it) },
                        onOpenMusicAppClick = { viewModel.launchMusic() },
                        onGrantNotificationPermissionClick = { viewModel.openNotificationSettings() },
                        onAppClick = { pkg -> viewModel.launchApp(pkg) },
                        onAllAppsClick = { backStack.add(AppDrawerDestination) },
                        onSetFavouriteSlot = { slot, pkg -> viewModel.setFavouriteApp(slot, pkg) },
                        onRemoveFavouriteSlot = { slot -> viewModel.removeFavouriteApp(slot) },
                        onSetPreferredNavApp = { pkg -> viewModel.setPreferredNavPackage(pkg) },
                        onSetPreferredMusicApp = { pkg -> viewModel.setPreferredMusicPackage(pkg) },
                        onResetTrip = { viewModel.resetTrip() },
                        onDismissStealthHud = { viewModel.dismissStealthHud() },
                        onCompleteWelcomePrompt = { enteredName -> viewModel.completeWelcomePrompt(enteredName) },
                        onSkipWelcomePrompt = { viewModel.skipWelcomePrompt() },
                        onOpenDefaultLauncherSettings = { viewModel.openDefaultLauncherSettings(context) },
                        isSettingsLoaded = isSettingsLoaded
                    )
                }

                entry<SpeedometerGalleryDestination> {
                    com.samsara.slatedrive.ui.speedometer.SpeedometerGalleryScreen(
                        settings = settings,
                        onSelectStyle = { viewModel.setSpeedometerStyle(it) },
                        onBack = { backStack.removeLastOrNull() }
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

                entry<SettingsDestination> { destination ->
                    val targetTab = try {
                        com.samsara.slatedrive.ui.settings.SettingsTab.valueOf(destination.initialTab)
                    } catch (_: Exception) {
                        com.samsara.slatedrive.ui.settings.SettingsTab.PERSONALISATION
                    }
                    SettingsScreen(
                        settings = settings,
                        installedApps = installedApps,
                        favouriteApps = favouriteApps,
                        greetingPrefix = viewModel.getGreetingPrefix(),
                        status = systemStatus,
                        initialTab = targetTab,
                        onBackToDashboard = { backStack.removeLastOrNull() },
                        onSetUserName = { viewModel.setUserName(it) },
                        onSetVehicleBrand = { viewModel.setVehicleBrand(it) },
                        onSetThemeMode = { viewModel.setThemeMode(it) },
                        onSetUseAmoledDark = { viewModel.setUseAmoledDark(it) },
                        onSetAccentColor = { viewModel.setAccentColor(it) },
                        onSetBrightnessMode = { viewModel.setBrightnessMode(it) },
                        onSetManualBrightness = { viewModel.setManualBrightness(it) },
                        onSetMediaVolume = { viewModel.setMediaVolume(it) },
                        onToggleMute = { viewModel.toggleMute() },
                        onSetFavouriteSlot = { slot, pkg -> viewModel.setFavouriteApp(slot, pkg) },
                        onRemoveFavouriteSlot = { slot -> viewModel.removeFavouriteApp(slot) },
                        onSetDockSlotCount = { viewModel.setDockSlotCount(it) },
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
                        onSetTemperatureUnit = { viewModel.setTemperatureUnit(it) },
                        onSetUse24HourClock = { viewModel.setUse24HourClock(it) },
                        onSetControlPanelPosition = { viewModel.setControlPanelPosition(it) },
                        onSetQuickActionType = { viewModel.setQuickActionType(it) },
                        onSetQuickActionLabel = { viewModel.setQuickActionLabel(it) },
                        onSetQuickActionPackage = { viewModel.setQuickActionPackage(it) },
                        onSetQuickActionActivityName = { viewModel.setQuickActionActivityName(it) },
                        onSetQuickActionIcon = { viewModel.setQuickActionIcon(it) },
                        onGetExportedActivities = { viewModel.getExportedActivities(it) },
                        onSetShowWifiTile = { viewModel.setShowWifiTile(it) },
                        onSetShowBluetoothTile = { viewModel.setShowBluetoothTile(it) },
                        onSetShowHotspotTile = { viewModel.setShowHotspotTile(it) },
                        onSetShowMobileDataTile = { viewModel.setShowMobileDataTile(it) },
                        onSetShowBatteryInStatusBar = { viewModel.setShowBatteryInStatusBar(it) },
                        onSetShowTopStatusBar = { viewModel.setShowTopStatusBar(it) },
                        onSetAutoThemeUseSunSchedule = { viewModel.setAutoThemeUseSunSchedule(it) },
                        onSetSpeedometerMaxScale = { viewModel.setSpeedometerMaxScale(it) },
                        onSetSpeedWarningEnabled = { viewModel.setSpeedWarningEnabled(it) },
                        onSetSpeedWarningLimit = { viewModel.setSpeedWarningLimit(it) },
                        onSetAutoLaunchPackage = { viewModel.setAutoLaunchPackage(it) },
                        onSetAutoLaunchDelaySeconds = { viewModel.setAutoLaunchDelaySeconds(it) },
                        onSetDashboardSecondaryTileMode = { viewModel.setDashboardSecondaryTileMode(it) },
                        onSetIgnitionAutomationEnabled = { viewModel.setIgnitionAutomationEnabled(it) },
                        onSetSdvcEnabled = { viewModel.setSdvcEnabled(it) },
                        onSetSdvcLevel = { viewModel.setSdvcLevel(it) },
                        onSetHapticFeedbackEnabled = { viewModel.setHapticFeedbackEnabled(it) },
                        onResetTrip = { viewModel.resetTrip() },
                        onExportBackup = { viewModel.exportSettingsJson() },
                        onImportBackup = { json, cb -> viewModel.importSettingsJson(json, cb) },
                        onOpenDefaultLauncherSettings = { viewModel.openDefaultLauncherSettings(context) },
                        onOpenAndroidSettings = { viewModel.openAndroidSettings(context) },
                        onOpenNotificationAccessSettings = { viewModel.openNotificationSettings() },
                        v2Callbacks = com.samsara.slatedrive.ui.settings.V2SettingsCallbacks(
                            onOpenSpeedometerGallery = { backStack.add(SpeedometerGalleryDestination) },
                            onSetShowSpeedometerTile = { viewModel.setShowSpeedometerTile(it) },
                            onSetShowSecondaryTile = { viewModel.setShowSecondaryTile(it) },
                            onSetShowNavigationTile = { viewModel.setShowNavigationTile(it) },
                            onSetShowMediaTile = { viewModel.setShowMediaTile(it) },
                            onSetThreeTileLayout = { viewModel.setThreeTileLayout(it) },
                            onSetSpeedometerTickDensity = { viewModel.setSpeedometerTickDensity(it) },
                            onSetSpeedometerShowDigital = { viewModel.setSpeedometerShowDigital(it) },
                            onSetSpeedometerShowGpsStatus = { viewModel.setSpeedometerShowGpsStatus(it) },
                            onSetSpeedometerShowCompass = { viewModel.setSpeedometerShowCompass(it) },
                            onSetSpeedometerSmoothingEnabled = { viewModel.setSpeedometerSmoothingEnabled(it) },
                            onSetSpeedometerVintageWarmAccent = { viewModel.setSpeedometerVintageWarmAccent(it) },
                            onResetSpeedometerDefaults = { viewModel.resetSpeedometerDefaults() },
                            onSetShowJourneyProgress = { viewModel.setShowJourneyProgress(it) },
                            onSetJourneyProgressPlacement = { viewModel.setJourneyProgressPlacement(it) },
                            onSetAllowEstimatedJourneyProgress = { viewModel.setAllowEstimatedJourneyProgress(it) },
                            onSetShowJourneyDistance = { viewModel.setShowJourneyDistance(it) },
                            onSetShowJourneyDuration = { viewModel.setShowJourneyDuration(it) },
                            onSetShowJourneyEta = { viewModel.setShowJourneyEta(it) },
                            onSetReducedAnimations = { viewModel.setReducedAnimations(it) },
                            onSetLowPerformanceMode = { viewModel.setLowPerformanceMode(it) },
                            onSetEmblemScale = { viewModel.setEmblemScale(it) },
                            onSetEmblemOffset = { x, y -> viewModel.setEmblemOffset(x, y) },
                            onSetEmblemCropMode = { viewModel.setEmblemCropMode(it) },
                            onSetEmblemCropShape = { viewModel.setEmblemCropShape(it) },
                            onResetEmblemTransform = { viewModel.resetEmblemTransform() },
                            onSetSubgreetingStyle = { viewModel.setSubgreetingStyle(it) },
                            onSetSidebarHeaderPosition = { viewModel.setSidebarHeaderPosition(it) }
                        )
                    )
                }
            }
        )
    }
}
