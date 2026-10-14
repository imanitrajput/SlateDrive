package com.samsara.slatedrive.ui.dashboard

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.samsara.slatedrive.data.model.AppInfo
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.MediaPlaybackState
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.ui.components.AppPickerSheet
import com.samsara.slatedrive.ui.components.DashboardWallpaper
import com.samsara.slatedrive.ui.components.DrivingCockpitTile
import com.samsara.slatedrive.ui.components.FavouritesDock
import com.samsara.slatedrive.ui.components.GreetingBrandingHeader
import com.samsara.slatedrive.ui.components.LeftControlPanel
import com.samsara.slatedrive.ui.components.MediaCard
import com.samsara.slatedrive.ui.components.NavigationCard
import com.samsara.slatedrive.ui.components.TopStatusBar
import kotlinx.coroutines.launch

private enum class PickerType {
    NONE,
    FAVOURITE_SLOT,
    PREFERRED_NAV,
    PREFERRED_MUSIC
}

@Composable
fun DashboardScreen(
    status: SystemStatus,
    settings: RoadlineSettings,
    playbackState: MediaPlaybackState,
    favouriteApps: List<AppInfo?>,
    installedApps: List<AppInfo>,
    greetingPrefix: String,
    isDarkTheme: Boolean,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onThemeModeSelect: (com.samsara.slatedrive.data.model.ThemeMode) -> Unit,
    onSettingsClick: () -> Unit,
    onQuickActionClick: () -> Unit = {},
    onCarModeClick: () -> Unit = onQuickActionClick,
    onGoHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onSkipNextClick: () -> Unit,
    onSkipPreviousClick: () -> Unit,
    onOpenMusicAppClick: () -> Unit,
    onGrantNotificationPermissionClick: () -> Unit,
    onAppClick: (String) -> Unit,
    onAllAppsClick: () -> Unit,
    onSetFavouriteSlot: (Int, String) -> Unit,
    onRemoveFavouriteSlot: (Int) -> Unit,
    onSetPreferredNavApp: (String) -> Unit,
    onSetPreferredMusicApp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var activePicker by remember { mutableStateOf(PickerType.NONE) }
    var selectedSlotIndex by remember { mutableStateOf(0) }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isCompactHeight = configuration.screenHeightDp < 550

    DashboardWallpaper(
        mode = settings.wallpaperMode,
        isDark = isDarkTheme
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            modifier = modifier.safeDrawingPadding()
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Top Status Bar with optional GPS Speedometer
                TopStatusBar(
                    status = status,
                    showGpsSpeed = settings.showGpsSpeed,
                    speedUnit = settings.speedUnit
                )

                // Main Landscape Layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // Left Control Panel (28% - 32% width)
                    LeftControlPanel(
                        status = status,
                        settings = settings,
                        onWifiClick = onWifiClick,
                        onBluetoothClick = onBluetoothClick,
                        onBrightnessChange = onBrightnessChange,
                        onToggleAutoBrightness = onToggleAutoBrightness,
                        onVolumeChange = onVolumeChange,
                        onToggleMute = onToggleMute,
                        onThemeModeSelect = onThemeModeSelect,
                        onSettingsClick = onSettingsClick,
                        onQuickActionClick = onQuickActionClick,
                        isCompact = isCompactHeight,
                        modifier = Modifier
                            .weight(if (isCompactHeight) 0.32f else 0.30f)
                            .fillMaxHeight()
                    )

                    // Right Main Content Area (68% - 72% width)
                    Column(
                        modifier = Modifier
                            .weight(if (isCompactHeight) 0.68f else 0.70f)
                            .fillMaxHeight()
                            .padding(
                                start = if (isCompactHeight) 4.dp else 8.dp,
                                end = if (isCompactHeight) 10.dp else 20.dp,
                                bottom = if (isCompactHeight) 6.dp else 16.dp
                            ),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Greeting and Vehicle Branding Header
                        GreetingBrandingHeader(
                            greetingPrefix = greetingPrefix,
                            userName = settings.userName,
                            brand = settings.vehicleBrand,
                            customLogoUri = settings.customLogoUri,
                            isCompact = isCompactHeight
                        )

                        // Dedicated Driving Cockpit Tile (Time, Date, Speedometer & Weather)
                        DrivingCockpitTile(
                            status = status,
                            speedUnit = settings.speedUnit,
                            showGpsSpeed = settings.showGpsSpeed,
                            isCompact = isCompactHeight
                        )

                        // Middle Cards (Navigation and Media side-by-side)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = if (isCompactHeight) 4.dp else 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 16.dp)
                        ) {
                            NavigationCard(
                                onGoHomeClick = onGoHomeClick,
                                onSearchClick = onSearchClick,
                                onSelectNavAppClick = { activePicker = PickerType.PREFERRED_NAV },
                                homeAddress = settings.homeAddress,
                                isCompact = isCompactHeight,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )

                            MediaCard(
                                playbackState = playbackState,
                                onPlayPauseClick = onPlayPauseClick,
                                onSkipNextClick = onSkipNextClick,
                                onSkipPreviousClick = onSkipPreviousClick,
                                onOpenMusicAppClick = onOpenMusicAppClick,
                                onGrantPermissionClick = onGrantNotificationPermissionClick,
                                onSelectMusicAppClick = { activePicker = PickerType.PREFERRED_MUSIC },
                                isCompact = isCompactHeight,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        // Bottom Favourites Dock
                        FavouritesDock(
                            favourites = favouriteApps,
                            onAppClick = onAppClick,
                            onAddSlotClick = { slot ->
                                selectedSlotIndex = slot
                                activePicker = PickerType.FAVOURITE_SLOT
                            },
                            onEditFavouritesClick = onSettingsClick,
                            onAllAppsClick = onAllAppsClick,
                            isCompact = isCompactHeight
                        )
                    }
                }
            }
        }
    }

    // Modal Pickers
    when (activePicker) {
        PickerType.FAVOURITE_SLOT -> {
            AppPickerSheet(
                title = "Choose App for Slot ${selectedSlotIndex + 1}",
                apps = installedApps,
                currentPackage = favouriteApps.getOrNull(selectedSlotIndex)?.packageName ?: "",
                canClear = true,
                onAppSelected = { app ->
                    onSetFavouriteSlot(selectedSlotIndex, app.packageName)
                    scope.launch {
                        snackbarHostState.showSnackbar("Added ${app.label} to favourites")
                    }
                },
                onClear = {
                    onRemoveFavouriteSlot(selectedSlotIndex)
                    scope.launch {
                        snackbarHostState.showSnackbar("Slot cleared")
                    }
                },
                onDismiss = { activePicker = PickerType.NONE }
            )
        }
        PickerType.PREFERRED_NAV -> {
            AppPickerSheet(
                title = "Select Preferred Navigation App",
                apps = installedApps,
                currentPackage = settings.preferredNavPackage,
                canClear = true,
                onAppSelected = { app ->
                    onSetPreferredNavApp(app.packageName)
                    scope.launch {
                        snackbarHostState.showSnackbar("Preferred navigation set to ${app.label}")
                    }
                },
                onClear = {
                    onSetPreferredNavApp("")
                },
                onDismiss = { activePicker = PickerType.NONE }
            )
        }
        PickerType.PREFERRED_MUSIC -> {
            AppPickerSheet(
                title = "Select Preferred Music App",
                apps = installedApps,
                currentPackage = settings.preferredMusicPackage,
                canClear = true,
                onAppSelected = { app ->
                    onSetPreferredMusicApp(app.packageName)
                    scope.launch {
                        snackbarHostState.showSnackbar("Preferred music set to ${app.label}")
                    }
                },
                onClear = {
                    onSetPreferredMusicApp("")
                },
                onDismiss = { activePicker = PickerType.NONE }
            )
        }
        PickerType.NONE -> {
            // Nothing to show
        }
    }
}
