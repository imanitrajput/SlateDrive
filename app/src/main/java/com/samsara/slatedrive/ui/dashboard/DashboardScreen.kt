package com.samsara.slatedrive.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.AppInfo
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.ControlPanelPosition
import com.samsara.slatedrive.data.model.MediaPlaybackState
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleMovementState
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.ui.components.AppPickerSheet
import com.samsara.slatedrive.ui.components.DashboardWallpaper
import com.samsara.slatedrive.ui.components.SpeedometerTile
import com.samsara.slatedrive.ui.components.WeatherDateTile
import com.samsara.slatedrive.ui.components.FavouritesDock
import com.samsara.slatedrive.ui.components.GreetingsCard
import com.samsara.slatedrive.ui.components.LeftControlPanel
import com.samsara.slatedrive.ui.components.MediaCard
import com.samsara.slatedrive.ui.components.NavigationCard
import com.samsara.slatedrive.ui.components.TopStatusBar
import com.samsara.slatedrive.ui.components.VehicleEmblemCard
import com.samsara.slatedrive.ui.components.maneuverIconResFor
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
    installedApps: List<AppInfo>,
    favouriteApps: List<AppInfo?>,
    greetingPrefix: String,
    isDarkTheme: Boolean,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onHotspotClick: () -> Unit = {},
    onMobileDataClick: () -> Unit = {},
    onBrightnessChange: (Float) -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onThemeModeSelect: (com.samsara.slatedrive.data.model.ThemeMode) -> Unit,
    onSettingsClick: () -> Unit,
    onEditFavouritesClick: () -> Unit = onSettingsClick,
    onQuickActionClick: () -> Unit = {},
    onStartAudioRecording: () -> Unit = {},
    onCarModeClick: () -> Unit = onQuickActionClick,
    onOpenActiveNavigationClick: () -> Unit = {},
    onGoHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onSkipNextClick: () -> Unit,
    onSkipPreviousClick: () -> Unit,
    onSeekToClick: (Long) -> Unit = {},
    onOpenMusicAppClick: () -> Unit,
    onGrantNotificationPermissionClick: () -> Unit,
    onAppClick: (String) -> Unit,
    onAllAppsClick: () -> Unit,
    onSetFavouriteSlot: (Int, String) -> Unit,
    onRemoveFavouriteSlot: (Int) -> Unit,
    onSetPreferredNavApp: (String) -> Unit,
    onSetPreferredMusicApp: (String) -> Unit,
    onResetTrip: () -> Unit = {},
    onDismissStealthHud: () -> Unit = {},
    onCompleteWelcomePrompt: (String) -> Unit = {},
    onSkipWelcomePrompt: () -> Unit = {},
    onOpenDefaultLauncherSettings: () -> Unit = {},
    isSettingsLoaded: Boolean = true,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { /* Location permission updated */ }

    val micPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartAudioRecording()
        }
    }

    val dashboardContext = androidx.compose.ui.platform.LocalContext.current
    val handleQuickAction: () -> Unit = {
        if (settings.quickActionType == com.samsara.slatedrive.data.model.QuickActionType.TOGGLE_AUDIO_RECORDING &&
            !status.isRecordingAudio &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                dashboardContext,
                android.Manifest.permission.RECORD_AUDIO
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            micPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        } else {
            onQuickActionClick()
        }
    }

    var activePicker by remember { mutableStateOf(PickerType.NONE) }
    var selectedSlotIndex by remember { mutableStateOf(0) }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isCompactHeight = configuration.screenHeightDp < 550

    // Pager state for adaptive smaller screen layout
    val pagerState = rememberPagerState(pageCount = { 2 })

    // Welcome Onboarding Dialog for new users (wait until persisted settings have loaded)
    if (isSettingsLoaded && !settings.hasCompletedOnboarding) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val hasLocationPerm = remember(status) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }

        com.samsara.slatedrive.ui.components.WelcomeOnboardingDialog(
            onComplete = onCompleteWelcomePrompt,
            onSkipNotNow = onSkipWelcomePrompt,
            onGrantLocationPermission = {
                locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
            },
            onGrantMediaAccess = onGrantNotificationPermissionClick,
            onOpenDefaultLauncherSettings = onOpenDefaultLauncherSettings,
            hasLocationPermission = hasLocationPerm,
            hasMediaPermission = playbackState.hasNotificationPermission
        )
    }

    // Auto-scroll to Navigation & Media page if routing becomes active
    LaunchedEffect(status.navigation.isActive) {
        if (status.navigation.isActive && pagerState.currentPage != 0) {
            pagerState.animateScrollToPage(0)
        }
    }

    DashboardWallpaper(
        mode = settings.wallpaperMode,
        isDark = isDarkTheme,
        isAmoled = isDarkTheme && settings.useAmoledDark
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
            ),
            modifier = modifier
        ) { paddingValues ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                val usableHeight = maxHeight
                val usableWidth = maxWidth
                val isCompact = usableHeight < 470.dp
                val isMedium = !isCompact && (usableHeight < 650.dp || usableWidth < 1080.dp)

                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Status Bar (optional — can be hidden completely for extra hero room)
                    if (settings.showTopStatusBar) {
                        TopStatusBar(
                            status = status,
                            showGpsSpeed = settings.showGpsSpeed,
                            speedUnit = settings.speedUnit,
                            showBattery = settings.showBatteryInStatusBar,
                            isMedium = isMedium,
                            isCompact = isCompact
                        )
                    }

                    // ── Full-Screen Bento Box Grid Blueprint ─────────────────────────
                    val isControlPanelOnRight = settings.controlPanelPosition == ControlPanelPosition.RIGHT
                    val tileGap = when {
                        isCompact -> 6.dp
                        isMedium -> 8.dp
                        else -> 12.dp
                    }
                    val headerHeight = when {
                        isCompact -> 42.dp
                        isMedium -> 50.dp
                        else -> 76.dp
                    }
                    val sidePadding = when {
                        isCompact -> 8.dp
                        isMedium -> 10.dp
                        else -> 14.dp
                    }
                    val bottomPadding = when {
                        isCompact -> 4.dp
                        isMedium -> 8.dp
                        else -> 12.dp
                    }

                    // Wide Column: Top = Greetings, Middle = Bento Tiles (or Adaptive Pager), Bottom = Favorites Dock
                    @Composable
                    fun DashboardWideColumn(modifier: Modifier = Modifier) {
                        Column(
                            modifier = modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(tileGap)
                        ) {
                            // 1. Top Bento Tile: Greetings (with inline vehicle emblem on compact screens)
                            val dynamicSubtitle = when (status.movementState) {
                                VehicleMovementState.MOVING -> "Cruising • Eyes on the road"
                                VehicleMovementState.JUST_STOPPED -> "Just stopped • Quick pause"
                                VehicleMovementState.STATIONARY -> "Parked • Ready when you are"
                            }
                            GreetingsCard(
                                greetingPrefix = greetingPrefix,
                                userName = if (settings.hasCompletedOnboarding) settings.userName else "User",
                                brand = settings.vehicleBrand,
                                customLogoUri = settings.customLogoUri,
                                onEmblemClick = onSettingsClick,
                                subtitle = dynamicSubtitle,
                                isCompact = isCompact,
                                isMedium = isMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(headerHeight)
                            )

                            // 2. Middle Bento Grid: 2×2 on medium/expanded tablets, Adaptive 1-row Pager on compact screens
                            if (isCompact) {
                                // Compact Screen Pager Segment Selector
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val pageTitles = listOf("Navigation & Audio", "Instruments & Weather")
                                    pageTitles.forEachIndexed { index, title ->
                                        val isSelected = pagerState.currentPage == index
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(28.dp)
                                                .clickable {
                                                    scope.launch { pagerState.animateScrollToPage(index) }
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = title,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                                    ),
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                // Horizontal Pager giving each card full vertical height
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    pageSpacing = tileGap
                                ) { page ->
                                    if (page == 0) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.spacedBy(tileGap)
                                        ) {
                                            NavigationCard(
                                                guidance = status.navigation,
                                                onOpenActiveNavigationClick = onOpenActiveNavigationClick,
                                                onGoHomeClick = onGoHomeClick,
                                                onSearchClick = onSearchClick,
                                                onSelectNavAppClick = { activePicker = PickerType.PREFERRED_NAV },
                                                homeAddress = settings.homeAddress,
                                                isCompact = true,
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
                                                onSeekTo = onSeekToClick,
                                                isCompact = true,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.spacedBy(tileGap)
                                        ) {
                                            SpeedometerTile(
                                                status = status,
                                                speedUnit = settings.speedUnit,
                                                showGpsSpeed = settings.showGpsSpeed,
                                                maxScale = settings.speedometerMaxScale,
                                                speedWarningEnabled = settings.speedWarningEnabled,
                                                speedWarningLimit = settings.speedWarningLimit,
                                                onResetTrip = onResetTrip,
                                                isCompact = true,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                            WeatherDateTile(
                                                status = status,
                                                secondaryTileMode = settings.dashboardSecondaryTileMode,
                                                speedUnit = settings.speedUnit,
                                                onResetTrip = onResetTrip,
                                                isCompact = true,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Standard 2x2 Bento Box Grid on Medium & Expanded tablet displays
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(tileGap)
                                ) {
                                    // Row 1: Speedometer | Weather & Clock
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(tileGap)
                                    ) {
                                        SpeedometerTile(
                                            status = status,
                                            speedUnit = settings.speedUnit,
                                            showGpsSpeed = settings.showGpsSpeed,
                                            maxScale = settings.speedometerMaxScale,
                                            speedWarningEnabled = settings.speedWarningEnabled,
                                            speedWarningLimit = settings.speedWarningLimit,
                                            onResetTrip = onResetTrip,
                                            isCompact = false,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                        WeatherDateTile(
                                            status = status,
                                            secondaryTileMode = settings.dashboardSecondaryTileMode,
                                            speedUnit = settings.speedUnit,
                                            onResetTrip = onResetTrip,
                                            isCompact = false,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                    }

                                    // Row 2: Dynamic Navigation Tile | Symmetrical Now Playing Tile
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(tileGap)
                                    ) {
                                        NavigationCard(
                                            guidance = status.navigation,
                                            onOpenActiveNavigationClick = onOpenActiveNavigationClick,
                                            onGoHomeClick = onGoHomeClick,
                                            onSearchClick = onSearchClick,
                                            onSelectNavAppClick = { activePicker = PickerType.PREFERRED_NAV },
                                            homeAddress = settings.homeAddress,
                                            isCompact = false,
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
                                            onSeekTo = onSeekToClick,
                                            isCompact = false,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                    }
                                }
                            }

                            // 3. Bottom Bento Tile: Slimmer Favourites Dock spanning full 2-column width
                            FavouritesDock(
                                favourites = favouriteApps,
                                onAppClick = onAppClick,
                                onAddSlotClick = { slot ->
                                    selectedSlotIndex = slot
                                    activePicker = PickerType.FAVOURITE_SLOT
                                },
                                onRemoveSlotClick = { slot ->
                                    onRemoveFavouriteSlot(slot)
                                    scope.launch { snackbarHostState.showSnackbar("Removed from favourites") }
                                },
                                onEditFavouritesClick = onEditFavouritesClick,
                                onAllAppsClick = onAllAppsClick,
                                hapticFeedbackEnabled = settings.hapticFeedbackEnabled,
                                isCompact = isCompact,
                                isMedium = isMedium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Control Column: Top = Vehicle Emblem (Tablet only), Bottom = Control Panel Pane
                    @Composable
                    fun DashboardControlColumn(modifier: Modifier = Modifier) {
                        Column(
                            modifier = modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(if (isCompact) 0.dp else tileGap)
                        ) {
                            if (!isCompact) {
                                VehicleEmblemCard(
                                    brand = settings.vehicleBrand,
                                    customLogoUri = settings.customLogoUri,
                                    onSettingsClick = onSettingsClick,
                                    isCompact = false,
                                    isMedium = isMedium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(headerHeight)
                                )
                            }

                            val quickActionAppName = remember(installedApps, settings.quickActionPackage) {
                                installedApps.find { it.packageName == settings.quickActionPackage }?.label ?: ""
                            }

                            LeftControlPanel(
                                status = status,
                                settings = settings,
                                quickActionAppName = quickActionAppName,
                                onWifiClick = onWifiClick,
                                onBluetoothClick = onBluetoothClick,
                                onHotspotClick = onHotspotClick,
                                onMobileDataClick = onMobileDataClick,
                                onBrightnessChange = onBrightnessChange,
                                onToggleAutoBrightness = onToggleAutoBrightness,
                                onVolumeChange = onVolumeChange,
                                onToggleMute = onToggleMute,
                                onThemeModeSelect = onThemeModeSelect,
                                onSettingsClick = onSettingsClick,
                                onQuickActionClick = handleQuickAction,
                                isRightAligned = isControlPanelOnRight,
                                isCompact = isCompact,
                                isMedium = isMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }

                    // Main Landscape Row - Dynamically switches between Left (LHD) and Right (RHD)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(
                                start = sidePadding,
                                end = sidePadding,
                                bottom = bottomPadding,
                                top = if (!settings.showTopStatusBar) sidePadding else if (isMedium) 2.dp else 4.dp
                            ),
                        horizontalArrangement = Arrangement.spacedBy(tileGap)
                    ) {
                        val wideWeight = when {
                            isCompact -> 0.68f
                            isMedium -> 0.68f
                            else -> 0.70f
                        }
                        val controlWeight = 1f - wideWeight

                        if (isControlPanelOnRight) {
                            DashboardWideColumn(modifier = Modifier.weight(wideWeight))
                            DashboardControlColumn(modifier = Modifier.weight(controlWeight))
                        } else {
                            DashboardControlColumn(modifier = Modifier.weight(controlWeight))
                            DashboardWideColumn(modifier = Modifier.weight(wideWeight))
                        }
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

    // Stealth HUD Overlay (Night driving minimalist true-black screen dimmer)
    if (status.isStealthHudActive) {
        StealthHudOverlay(
            status = status,
            speedUnit = settings.speedUnit,
            onDismiss = onDismissStealthHud,
            onSkipNextClick = onSkipNextClick,
            onSkipPreviousClick = onSkipPreviousClick
        )
    }
}

@Composable
private fun StealthHudOverlay(
    status: SystemStatus,
    speedUnit: SpeedUnit,
    onDismiss: () -> Unit,
    onSkipNextClick: () -> Unit,
    onSkipPreviousClick: () -> Unit
) {
    val rawMps = status.gpsSpeedMps ?: 0f
    val currentSpeed = (rawMps * speedUnit.multiplier).toInt().coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDragX = 0f
                    var isDrag = false
                    val touchSlop = viewConfiguration.touchSlop
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (change.pressed) {
                            val dx = change.position.x - change.previousPosition.x
                            totalDragX += dx
                            if (kotlin.math.abs(totalDragX) > touchSlop) {
                                isDrag = true
                                change.consume()
                            }
                        } else {
                            // Pointer up
                            if (isDrag) {
                                if (totalDragX < -60f) {
                                    onSkipNextClick()
                                } else if (totalDragX > 60f) {
                                    onSkipPreviousClick()
                                }
                            } else {
                                onDismiss()
                            }
                            break
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Status: Bold Clock (with AM/PM) & Compass
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = status.timeFormatted,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = Color.White
                    )
                    if (status.amPmFormatted.isNotBlank()) {
                        Text(
                            text = status.amPmFormatted,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                if (status.compassHeading.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = "Bearing",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(status.bearingDegrees ?: 0f)
                        )
                        Text(
                            text = if (status.hasBearing && status.bearingDegrees != null)
                                "${status.compassHeading} ${status.bearingDegrees.toInt()}°"
                            else
                                status.compassHeading,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Center Hero Area: Split between Speed and Turn-by-Turn Navigation (if active)
            if (status.navigation.isActive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Half: Minimalist Speedometer
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$currentSpeed",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 84.sp,
                                letterSpacing = (-3).sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = speedUnit.unitSymbol.uppercase(),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Vertical Divider
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(0.6f)
                            .width(1.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    )

                    // Right Half: Turn-by-Turn Maneuver & Road Instruction
                    val iconRes = maneuverIconResFor(status.navigation.maneuverType)
                    Row(
                        modifier = Modifier.weight(1.4f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            modifier = Modifier.size(68.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = status.navigation.maneuverType.name,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(18.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (status.navigation.title.isNotBlank()) {
                                Text(
                                    text = status.navigation.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = status.navigation.instruction.ifBlank { "Follow route" },
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 28.sp
                                ),
                                color = Color.White,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (status.navigation.subText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = status.navigation.subText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color.White.copy(alpha = 0.7f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            } else {
                // Inactive Navigation: Full centered Speedometer
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$currentSpeed",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 110.sp,
                            letterSpacing = (-4).sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = speedUnit.unitSymbol.uppercase(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Bottom: Low-glare Gesture Hint
            Text(
                text = "STEALTH HUD • SWIPE ◄ ► TO SKIP TRACK • TAP ANYWHERE TO EXIT",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                ),
                color = Color.White.copy(alpha = 0.45f)
            )
        }
    }
}
