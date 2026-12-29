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
import com.samsara.slatedrive.data.model.JourneyProgressPlacement
import com.samsara.slatedrive.data.model.MediaPlaybackState
import com.samsara.slatedrive.data.model.Subgreetings
import com.samsara.slatedrive.data.model.ThreeTileLayout
import com.samsara.slatedrive.ui.components.DriverSidebarHeader
import com.samsara.slatedrive.ui.components.JourneyProgressStrip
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
    onWifiSettingsClick: () -> Unit = onWifiClick,
    onBluetoothClick: () -> Unit,
    onBluetoothSettingsClick: () -> Unit = onBluetoothClick,
    onHotspotClick: () -> Unit = {},
    onHotspotSettingsClick: () -> Unit = onHotspotClick,
    onMobileDataClick: () -> Unit = {},
    onMobileDataSettingsClick: () -> Unit = onMobileDataClick,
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
    var subgreetingSeed by remember { mutableStateOf((System.currentTimeMillis() / 1000L).toInt()) }
    val dynamicSubtitle = remember(status.movementState, settings.subgreetingStyle, subgreetingSeed) {
        Subgreetings.pick(status.movementState, settings.subgreetingStyle, subgreetingSeed)
    }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isCompactHeight = configuration.screenHeightDp < 550

    val gridPlan = remember(
        settings.showSpeedometerTile,
        settings.showSecondaryTile,
        settings.showNavigationTile,
        settings.showMediaTile,
        settings.threeTileLayout
    ) {
        DashboardGridLayout.resolve(
            showSpeedometer = settings.showSpeedometerTile,
            showSecondary = settings.showSecondaryTile,
            showNavigation = settings.showNavigationTile,
            showMedia = settings.showMediaTile,
            threeTileLayout = settings.threeTileLayout
        )
    }

    // Pager state for adaptive smaller screen layout (used only when 3+ tiles are active on compact screens)
    val enabledTileList = remember(gridPlan) { gridPlan.rows.flatten() }
    val compactPages = remember(enabledTileList) { enabledTileList.chunked(2).ifEmpty { listOf(emptyList()) } }
    val pagerState = rememberPagerState(pageCount = { compactPages.size })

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
                val reduceMotion = settings.reducedAnimations || settings.lowPerformanceMode
                val showCardProgress = settings.showJourneyProgress &&
                    (settings.journeyProgressPlacement == JourneyProgressPlacement.CARD ||
                        settings.journeyProgressPlacement == JourneyProgressPlacement.BOTH)
                val showStripProgress = settings.showJourneyProgress &&
                    (settings.journeyProgressPlacement == JourneyProgressPlacement.STRIP ||
                        !settings.showNavigationTile)

                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Status Bar (optional: can be hidden completely for extra hero room)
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
                            // 1. Compact-only top greeting (on medium/expanded, Greeting lives in the Driver Sidebar!)
                            if (isCompact) {
                                GreetingsCard(
                                    greetingPrefix = greetingPrefix,
                                    userName = if (settings.hasCompletedOnboarding) settings.userName else "User",
                                    brand = settings.vehicleBrand,
                                    customLogoUri = settings.customLogoUri,
                                    onEmblemClick = onSettingsClick,
                                    subtitle = dynamicSubtitle,
                                    isCompact = true,
                                    isMedium = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(headerHeight)
                                        .clickable { subgreetingSeed += 1 }
                                )
                            }

                            @Composable
                            fun RenderBentoTile(
                                tile: DashboardBentoTile,
                                isHeroTile: Boolean,
                                compactTile: Boolean,
                                tileModifier: Modifier
                            ) {
                                when (tile) {
                                    DashboardBentoTile.SPEEDOMETER -> SpeedometerTile(
                                        status = status,
                                        speedUnit = settings.speedUnit,
                                        showGpsSpeed = settings.showGpsSpeed,
                                        maxScale = settings.speedometerMaxScale,
                                        speedWarningEnabled = settings.speedWarningEnabled,
                                        speedWarningLimit = settings.speedWarningLimit,
                                        speedometerStyle = settings.speedometerStyle,
                                        tickDensity = settings.speedometerTickDensity,
                                        showDigital = settings.speedometerShowDigital,
                                        showGpsStatusBadge = settings.speedometerShowGpsStatus,
                                        showCompassBadge = settings.speedometerShowCompass,
                                        smoothingEnabled = settings.speedometerSmoothingEnabled,
                                        vintageWarmAccent = settings.speedometerVintageWarmAccent,
                                        reducedAnimations = reduceMotion,
                                        largeClusterMode = isHeroTile,
                                        onResetTrip = onResetTrip,
                                        isCompact = compactTile,
                                        modifier = tileModifier
                                    )
                                    DashboardBentoTile.SECONDARY -> WeatherDateTile(
                                        status = status,
                                        secondaryTileMode = settings.dashboardSecondaryTileMode,
                                        speedUnit = settings.speedUnit,
                                        onResetTrip = onResetTrip,
                                        isCompact = compactTile,
                                        modifier = tileModifier
                                    )
                                    DashboardBentoTile.NAVIGATION -> NavigationCard(
                                        guidance = status.navigation,
                                        journey = status.navigationJourney,
                                        speedUnit = settings.speedUnit,
                                        showJourneyProgress = showCardProgress,
                                        showJourneyDistance = settings.showJourneyDistance,
                                        showJourneyDuration = settings.showJourneyDuration,
                                        showJourneyEta = settings.showJourneyEta,
                                        onOpenActiveNavigationClick = onOpenActiveNavigationClick,
                                        onGoHomeClick = onGoHomeClick,
                                        onSearchClick = onSearchClick,
                                        onSelectNavAppClick = { activePicker = PickerType.PREFERRED_NAV },
                                        homeAddress = settings.homeAddress,
                                        isCompact = compactTile,
                                        modifier = tileModifier
                                    )
                                    DashboardBentoTile.MEDIA -> MediaCard(
                                        playbackState = playbackState,
                                        onPlayPauseClick = onPlayPauseClick,
                                        onSkipNextClick = onSkipNextClick,
                                        onSkipPreviousClick = onSkipPreviousClick,
                                        onOpenMusicAppClick = onOpenMusicAppClick,
                                        onGrantPermissionClick = onGrantNotificationPermissionClick,
                                        onSelectMusicAppClick = { activePicker = PickerType.PREFERRED_MUSIC },
                                        onSeekTo = onSeekToClick,
                                        isCompact = compactTile,
                                        modifier = tileModifier
                                    )
                                }
                            }

                            // 2. Dynamic Middle Bento Grid: 2/2, 1/2, 2/1, 1/1, or Single (plus graceful empty state)
                            if (gridPlan.isEmpty) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "No dashboard tiles selected",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Choose 1 to 4 tiles in Behaviour settings to build your layout.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        androidx.compose.material3.Button(
                                            onClick = onSettingsClick,
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Configure Tiles")
                                        }
                                    }
                                }
                            } else if (isCompact) {
                                if (compactPages.size > 1) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        compactPages.forEachIndexed { index, pageTiles ->
                                            val isSelected = pagerState.currentPage == index
                                            val pageTitle = pageTiles.joinToString(" & ") { it.label }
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
                                                        text = pageTitle,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                                        ),
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    pageSpacing = tileGap
                                ) { page ->
                                    val pageTiles = compactPages.getOrElse(page) { emptyList() }
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.spacedBy(tileGap)
                                    ) {
                                        pageTiles.forEach { tile ->
                                            RenderBentoTile(
                                                tile = tile,
                                                isHeroTile = pageTiles.size == 1,
                                                compactTile = true,
                                                tileModifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(tileGap)
                                ) {
                                    gridPlan.rows.forEach { rowTiles ->
                                        val isSingleRowHero = gridPlan.totalTiles == 1
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(tileGap)
                                        ) {
                                            rowTiles.forEach { tile ->
                                                RenderBentoTile(
                                                    tile = tile,
                                                    isHeroTile = isSingleRowHero || rowTiles.size == 1,
                                                    compactTile = false,
                                                    tileModifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (showStripProgress) {
                                JourneyProgressStrip(
                                    journey = status.navigationJourney,
                                    speedUnit = settings.speedUnit,
                                    showDistance = settings.showJourneyDistance,
                                    showDuration = settings.showJourneyDuration,
                                    showEta = settings.showJourneyEta
                                )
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

                    // Driver Sidebar Column: Larger Emblem + Greeting + Fun Subgreeting (Top or Bottom) + Snug Controls
                    @Composable
                    fun DashboardControlColumn(modifier: Modifier = Modifier) {
                        val headerAtBottom = settings.sidebarHeaderPosition == com.samsara.slatedrive.data.model.SidebarHeaderPosition.BOTTOM
                        val quickActionAppName = remember(installedApps, settings.quickActionPackage) {
                            installedApps.find { it.packageName == settings.quickActionPackage }?.label ?: ""
                        }

                        @Composable
                        fun SidebarBrandingBlock() {
                            DriverSidebarHeader(
                                greetingPrefix = greetingPrefix,
                                userName = if (settings.hasCompletedOnboarding) settings.userName else "User",
                                subtitle = dynamicSubtitle,
                                brand = settings.vehicleBrand,
                                customLogoUri = settings.customLogoUri,
                                emblemScale = settings.emblemScale,
                                emblemOffsetX = settings.emblemOffsetX,
                                emblemOffsetY = settings.emblemOffsetY,
                                emblemCropMode = settings.emblemCropMode,
                                emblemCropShape = settings.emblemCropShape,
                                isMedium = isMedium,
                                onEmblemClick = onSettingsClick,
                                onSubgreetingClick = { subgreetingSeed += 1 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }

                        @Composable
                        fun SidebarControlsBlock() {
                            LeftControlPanel(
                                status = status,
                                settings = settings,
                                quickActionAppName = quickActionAppName,
                                onWifiClick = onWifiClick,
                                onWifiSettingsClick = onWifiSettingsClick,
                                onBluetoothClick = onBluetoothClick,
                                onBluetoothSettingsClick = onBluetoothSettingsClick,
                                onHotspotClick = onHotspotClick,
                                onHotspotSettingsClick = onHotspotSettingsClick,
                                onMobileDataClick = onMobileDataClick,
                                onMobileDataSettingsClick = onMobileDataSettingsClick,
                                onBrightnessChange = onBrightnessChange,
                                onToggleAutoBrightness = onToggleAutoBrightness,
                                onVolumeChange = onVolumeChange,
                                onToggleMute = onToggleMute,
                                onThemeModeSelect = onThemeModeSelect,
                                onSettingsClick = onSettingsClick,
                                onQuickActionClick = handleQuickAction,
                                reducedAnimations = reduceMotion,
                                isRightAligned = isControlPanelOnRight,
                                isCompact = isCompact,
                                isMedium = isMedium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Column(
                            modifier = modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else tileGap)
                        ) {
                            if (!isCompact && !headerAtBottom) {
                                SidebarBrandingBlock()
                            }
                            SidebarControlsBlock()
                            if (!isCompact && headerAtBottom) {
                                SidebarBrandingBlock()
                            }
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
    val displaySpeed = com.samsara.slatedrive.ui.speedometer.GaugeGeometry.convertSpeedMps(status.gpsSpeedMps, speedUnit)
    val speedText = com.samsara.slatedrive.ui.speedometer.GaugeGeometry.formatDigitalSpeed(displaySpeed)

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
                            text = speedText,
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
                        text = speedText,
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
