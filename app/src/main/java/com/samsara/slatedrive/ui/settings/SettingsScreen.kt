package com.samsara.slatedrive.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.samsara.slatedrive.theme.amoledCardBorder
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.samsara.slatedrive.data.model.AccentColor
import com.samsara.slatedrive.data.model.AppInfo
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.ControlPanelPosition
import com.samsara.slatedrive.data.model.DashboardSecondaryTileMode
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.TemperatureUnit
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.model.WallpaperMode
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.ui.components.AppPickerSheet
import com.samsara.slatedrive.ui.components.DrawableImage
import com.samsara.slatedrive.ui.components.SlateSlider
import com.samsara.slatedrive.ui.components.VehicleEmblem
import com.samsara.slatedrive.ui.components.formatTripDistance
import com.samsara.slatedrive.ui.components.formatTripDuration

enum class SettingsTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    PERSONALISATION("Personalisation", Icons.Default.Palette),
    DASHBOARD("Dashboard", Icons.Default.Tune),
    APPLICATIONS("Applications", Icons.Default.Apps),
    DISPLAY_SOUND("Display & Sound", Icons.Default.BrightnessMedium),
    BEHAVIOUR("Behaviour", Icons.Default.Settings),
    ABOUT("About", Icons.Default.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: RoadlineSettings,
    installedApps: List<AppInfo>,
    favouriteApps: List<AppInfo?>,
    greetingPrefix: String,
    status: SystemStatus = SystemStatus(),
    onBackToDashboard: () -> Unit,
    onSetUserName: (String) -> Unit,
    onSetVehicleBrand: (VehicleBrand) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetUseAmoledDark: (Boolean) -> Unit = {},
    onSetAccentColor: (AccentColor) -> Unit = {},
    onSetBrightnessMode: (BrightnessMode) -> Unit,
    onSetManualBrightness: (Float) -> Unit,
    onSetMediaVolume: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onSetFavouriteSlot: (Int, String) -> Unit,
    onRemoveFavouriteSlot: (Int) -> Unit,
    onSetDockSlotCount: (Int) -> Unit = {},
    onSetPreferredNavApp: (String) -> Unit,
    onSetPreferredMusicApp: (String) -> Unit,
    onSetCarModeEnabled: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetWallpaperMode: (WallpaperMode) -> Unit,
    onSetDrawerSortAlphabetical: (Boolean) -> Unit,
    onSetIncludeSelfInDrawer: (Boolean) -> Unit,
    onSetHomeAddress: (String) -> Unit = {},
    onUnhideApp: (String) -> Unit = {},
    onToggleHideApp: (String) -> Unit = {},
    onUploadCustomEmblem: (Uri) -> Unit = {},
    onResetCustomEmblem: () -> Unit = {},
    onSetShowGpsSpeed: (Boolean) -> Unit = {},
    onSetSpeedUnit: (SpeedUnit) -> Unit = {},
    onSetTemperatureUnit: (TemperatureUnit) -> Unit = {},
    onSetUse24HourClock: (Boolean) -> Unit = {},
    onSetControlPanelPosition: (ControlPanelPosition) -> Unit = {},
    onSetQuickActionType: (QuickActionType) -> Unit = {},
    onSetQuickActionLabel: (String) -> Unit = {},
    onSetQuickActionPackage: (String) -> Unit = {},
    onSetQuickActionActivityName: (String) -> Unit = {},
    onSetQuickActionIcon: (QuickActionIcon) -> Unit = {},
    onGetExportedActivities: (String) -> List<String> = { emptyList() },
    onSetShowWifiTile: (Boolean) -> Unit = {},
    onSetShowBluetoothTile: (Boolean) -> Unit = {},
    onSetShowHotspotTile: (Boolean) -> Unit = {},
    onSetShowMobileDataTile: (Boolean) -> Unit = {},
    onSetShowBatteryInStatusBar: (Boolean) -> Unit = {},
    onSetShowTopStatusBar: (Boolean) -> Unit = {},
    onSetAutoThemeUseSunSchedule: (Boolean) -> Unit = {},
    onSetSpeedometerMaxScale: (Int) -> Unit = {},
    onSetSpeedWarningEnabled: (Boolean) -> Unit = {},
    onSetSpeedWarningLimit: (Int) -> Unit = {},
    onSetAutoLaunchPackage: (String) -> Unit = {},
    onSetAutoLaunchDelaySeconds: (Int) -> Unit = {},
    onSetDashboardSecondaryTileMode: (DashboardSecondaryTileMode) -> Unit = {},
    onSetIgnitionAutomationEnabled: (Boolean) -> Unit = {},
    onSetSdvcEnabled: (Boolean) -> Unit = {},
    onSetSdvcLevel: (Int) -> Unit = {},
    onSetHapticFeedbackEnabled: (Boolean) -> Unit = {},
    onResetTrip: () -> Unit = {},
    onExportBackup: () -> String = { "" },
    onImportBackup: (String, (Boolean) -> Unit) -> Unit = { _, cb -> cb(false) },
    onOpenDefaultLauncherSettings: () -> Unit,
    onOpenAndroidSettings: () -> Unit,
    onOpenNotificationAccessSettings: () -> Unit,
    v2Callbacks: V2SettingsCallbacks = V2SettingsCallbacks(),
    initialTab: SettingsTab = SettingsTab.PERSONALISATION,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var activePickerTitle by remember { mutableStateOf<String?>(null) }
    var activePickerSlot by remember { mutableStateOf<Int?>(null) }
    var isPickingNav by remember { mutableStateOf(false) }
    var isPickingMusic by remember { mutableStateOf(false) }
    var isPickingQuickActionApp by remember { mutableStateOf(false) }
    var isPickingAutoLaunchApp by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
        ),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Left Navigation Rail / Tabs (Tablet landscape)
            Surface(
                modifier = Modifier
                    .width(260.dp)
                    .fillMaxHeight(),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header with Back Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackToDashboard) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Return to Dashboard",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Navigation Tabs
                    SettingsTab.values().forEach { tab ->
                        val isSelected = selectedTab == tab
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedTab = tab }
                                .semantics { contentDescription = "${tab.title} settings tab, ${if (isSelected) "selected" else "not selected"}" },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Android System Settings Shortcut Button in Navigation Rail
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenAndroidSettings() }
                            .semantics { contentDescription = "Open Android System Settings" },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = "Android Settings",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (amoledCardBorder() != null) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }

            // Right Pane Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(24.dp)
            ) {
                when (selectedTab) {
                    SettingsTab.PERSONALISATION -> {
                        PersonalisationSettingsPane(
                            settings = settings,
                            greetingPrefix = greetingPrefix,
                            onSetUserName = onSetUserName,
                            onSetVehicleBrand = onSetVehicleBrand,
                            onSetThemeMode = onSetThemeMode,
                            onSetUseAmoledDark = onSetUseAmoledDark,
                            onSetAutoThemeUseSunSchedule = onSetAutoThemeUseSunSchedule,
                            onSetAccentColor = onSetAccentColor,
                            onSetWallpaperMode = onSetWallpaperMode,
                            onUploadCustomEmblem = onUploadCustomEmblem,
                            onResetCustomEmblem = onResetCustomEmblem,
                            v2Callbacks = v2Callbacks
                        )
                    }
                    SettingsTab.DASHBOARD -> {
                        DashboardSettingsPane(
                            settings = settings,
                            onSetControlPanelPosition = onSetControlPanelPosition,
                            onSetShowTopStatusBar = onSetShowTopStatusBar,
                            onSetShowBatteryInStatusBar = onSetShowBatteryInStatusBar,
                            onSetDashboardSecondaryTileMode = onSetDashboardSecondaryTileMode,
                            onSetShowWifiTile = onSetShowWifiTile,
                            onSetShowBluetoothTile = onSetShowBluetoothTile,
                            onSetShowHotspotTile = onSetShowHotspotTile,
                            onSetShowMobileDataTile = onSetShowMobileDataTile,
                            v2Callbacks = v2Callbacks
                        )
                    }
                    SettingsTab.APPLICATIONS -> {
                        ApplicationsSettingsPane(
                            settings = settings,
                            installedApps = installedApps,
                            favouriteApps = favouriteApps,
                            onPickFavourite = { slot ->
                                activePickerSlot = slot
                                activePickerTitle = "Choose App for Favourites Slot ${slot + 1}"
                            },
                            onRemoveFavourite = onRemoveFavouriteSlot,
                            onSetDockSlotCount = onSetDockSlotCount,
                            onPickNav = {
                                isPickingNav = true
                                activePickerTitle = "Select Preferred Navigation App"
                            },
                            onPickMusic = {
                                isPickingMusic = true
                                activePickerTitle = "Select Preferred Music App"
                            },
                            onSetDrawerSort = onSetDrawerSortAlphabetical,
                            onSetIncludeSelf = onSetIncludeSelfInDrawer,
                            onSetHomeAddress = onSetHomeAddress,
                            onUnhideApp = onUnhideApp,
                            onToggleHideApp = onToggleHideApp,
                            onPickAutoLaunchApp = {
                                isPickingAutoLaunchApp = true
                                activePickerTitle = "Select Auto-Launch Application"
                            },
                            onSetAutoLaunchDelaySeconds = onSetAutoLaunchDelaySeconds,
                            onClearAutoLaunchApp = { onSetAutoLaunchPackage("") }
                        )
                    }
                    SettingsTab.DISPLAY_SOUND -> {
                        DisplaySoundSettingsPane(
                            settings = settings,
                            onSetBrightnessMode = onSetBrightnessMode,
                            onSetManualBrightness = onSetManualBrightness,
                            onSetMediaVolume = onSetMediaVolume,
                            onToggleMute = onToggleMute,
                            onSetShowGpsSpeed = onSetShowGpsSpeed,
                            onSetSpeedUnit = onSetSpeedUnit,
                            onSetTemperatureUnit = onSetTemperatureUnit,
                            onSetUse24HourClock = onSetUse24HourClock,
                            onSetShowBatteryInStatusBar = onSetShowBatteryInStatusBar,
                            onSetShowTopStatusBar = onSetShowTopStatusBar,
                            onSetSpeedometerMaxScale = onSetSpeedometerMaxScale,
                            onSetSpeedWarningEnabled = onSetSpeedWarningEnabled,
                            onSetSpeedWarningLimit = onSetSpeedWarningLimit,
                            onSetDashboardSecondaryTileMode = onSetDashboardSecondaryTileMode,
                            onSetSdvcEnabled = onSetSdvcEnabled,
                            onSetSdvcLevel = onSetSdvcLevel,
                            onSetHapticFeedbackEnabled = onSetHapticFeedbackEnabled,
                            v2Callbacks = v2Callbacks
                        )
                    }
                    SettingsTab.BEHAVIOUR -> {
                        BehaviourSettingsPane(
                            settings = settings,
                            installedApps = installedApps,
                            status = status,
                            onSetControlPanelPosition = onSetControlPanelPosition,
                            onSetKeepScreenOn = onSetKeepScreenOn,
                            onSetQuickActionType = onSetQuickActionType,
                            onSetQuickActionLabel = onSetQuickActionLabel,
                            onSetQuickActionIcon = onSetQuickActionIcon,
                            onSetQuickActionActivityName = onSetQuickActionActivityName,
                            onGetExportedActivities = onGetExportedActivities,
                            onSetShowWifiTile = onSetShowWifiTile,
                            onSetShowBluetoothTile = onSetShowBluetoothTile,
                            onSetShowHotspotTile = onSetShowHotspotTile,
                            onSetShowMobileDataTile = onSetShowMobileDataTile,
                            onSetIgnitionAutomationEnabled = onSetIgnitionAutomationEnabled,
                            onResetTrip = onResetTrip,
                            onPickQuickActionApp = {
                                isPickingQuickActionApp = true
                                activePickerTitle = "Select Quick Action Application"
                            },
                            onPickAutoLaunchApp = {
                                isPickingAutoLaunchApp = true
                                activePickerTitle = "Select Auto-Launch Application"
                            },
                            onSetAutoLaunchDelaySeconds = onSetAutoLaunchDelaySeconds,
                            onClearAutoLaunchApp = { onSetAutoLaunchPackage("") },
                            onOpenDefaultLauncher = onOpenDefaultLauncherSettings,
                            v2Callbacks = v2Callbacks
                        )
                    }
                    SettingsTab.ABOUT -> {
                        AboutSettingsPane(
                            onExportBackup = onExportBackup,
                            onImportBackup = onImportBackup,
                            onOpenAndroidSettings = onOpenAndroidSettings,
                            onOpenNotificationAccess = onOpenNotificationAccessSettings
                        )
                    }
                }
            }
        }
    }

    // App Picker Dialog / Bottom Sheet
    if (activePickerTitle != null) {
        val currentPkg = when {
            activePickerSlot != null -> favouriteApps.getOrNull(activePickerSlot!!)?.packageName ?: ""
            isPickingNav -> settings.preferredNavPackage
            isPickingMusic -> settings.preferredMusicPackage
            isPickingQuickActionApp -> settings.quickActionPackage
            isPickingAutoLaunchApp -> settings.autoLaunchPackage
            else -> ""
        }

        AppPickerSheet(
            title = activePickerTitle ?: "Select Application",
            apps = installedApps,
            currentPackage = currentPkg,
            canClear = true,
            onAppSelected = { app ->
                if (activePickerSlot != null) {
                    onSetFavouriteSlot(activePickerSlot!!, app.packageName)
                } else if (isPickingNav) {
                    onSetPreferredNavApp(app.packageName)
                } else if (isPickingMusic) {
                    onSetPreferredMusicApp(app.packageName)
                } else if (isPickingQuickActionApp) {
                    onSetQuickActionPackage(app.packageName)
                    onSetQuickActionActivityName("")
                } else if (isPickingAutoLaunchApp) {
                    onSetAutoLaunchPackage(app.packageName)
                }
                activePickerTitle = null
                activePickerSlot = null
                isPickingNav = false
                isPickingMusic = false
                isPickingQuickActionApp = false
                isPickingAutoLaunchApp = false
            },
            onClear = {
                if (activePickerSlot != null) {
                    onRemoveFavouriteSlot(activePickerSlot!!)
                } else if (isPickingNav) {
                    onSetPreferredNavApp("")
                } else if (isPickingMusic) {
                    onSetPreferredMusicApp("")
                } else if (isPickingQuickActionApp) {
                    onSetQuickActionPackage("")
                } else if (isPickingAutoLaunchApp) {
                    onSetAutoLaunchPackage("")
                }
                activePickerTitle = null
                activePickerSlot = null
                isPickingNav = false
                isPickingMusic = false
                isPickingQuickActionApp = false
                isPickingAutoLaunchApp = false
            },
            onDismiss = {
                activePickerTitle = null
                activePickerSlot = null
                isPickingNav = false
                isPickingMusic = false
                isPickingQuickActionApp = false
                isPickingAutoLaunchApp = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalisationSettingsPane(
    settings: RoadlineSettings,
    greetingPrefix: String,
    onSetUserName: (String) -> Unit,
    onSetVehicleBrand: (VehicleBrand) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetUseAmoledDark: (Boolean) -> Unit,
    onSetAutoThemeUseSunSchedule: (Boolean) -> Unit,
    onSetAccentColor: (AccentColor) -> Unit,
    onSetWallpaperMode: (WallpaperMode) -> Unit,
    onUploadCustomEmblem: (Uri) -> Unit,
    onResetCustomEmblem: () -> Unit,
    v2Callbacks: V2SettingsCallbacks = V2SettingsCallbacks()
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var nameInput by remember(settings.userName) { mutableStateOf(settings.userName) }
    var showEmblemFineTuneDialog by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { onUploadCustomEmblem(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Personalisation",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        // 1. User Name & Greeting
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Display Name & Greeting",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Preview: \"$greetingPrefix, ${nameInput.ifBlank { "User" }}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            onSetUserName(nameInput)
                            val nameToShow = nameInput.ifBlank { "User" }
                            Toast.makeText(context, "Display name saved: $nameToShow", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Save")
                    }
                }

                SubgreetingStyleSelector(
                    selectedStyle = settings.subgreetingStyle,
                    onSelectStyle = v2Callbacks.onSetSubgreetingStyle
                )
                SidebarHeaderPositionSelector(
                    selectedPosition = settings.sidebarHeaderPosition,
                    onSelectPosition = v2Callbacks.onSetSidebarHeaderPosition
                )
            }
        }

        // 2. Vehicle Brand Selection & Custom Emblem Upload
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Vehicle Brand Emblem",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Choose manufacturer emblem or upload your vehicle's insignia",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    VehicleEmblem(
                        brand = settings.vehicleBrand,
                        customLogoUri = settings.customLogoUri,
                        scale = settings.emblemScale,
                        offsetX = settings.emblemOffsetX,
                        offsetY = settings.emblemOffsetY,
                        cropMode = settings.emblemCropMode,
                        cropShape = settings.emblemCropShape
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilterChip(
                        selected = settings.vehicleBrand == VehicleBrand.NONE,
                        onClick = { onSetVehicleBrand(VehicleBrand.NONE) },
                        label = { Text("SlateDrive Logo (Default)") },
                        leadingIcon = if (settings.vehicleBrand == VehicleBrand.NONE) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        shape = RoundedCornerShape(12.dp)
                    )
                    FilterChip(
                        selected = settings.vehicleBrand == VehicleBrand.CUSTOM,
                        onClick = { onSetVehicleBrand(VehicleBrand.CUSTOM) },
                        label = { Text("Custom Upload") },
                        leadingIcon = if (settings.vehicleBrand == VehicleBrand.CUSTOM) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                if (settings.vehicleBrand == VehicleBrand.CUSTOM) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { imagePicker.launch("image/*") },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Upload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (settings.customLogoUri.isNotBlank()) "Change Emblem Image" else "Upload Emblem Image")
                        }
                        if (settings.customLogoUri.isNotBlank()) {
                            FilledTonalButton(
                                onClick = { showEmblemFineTuneDialog = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Fine-Tune…")
                            }
                            OutlinedButton(
                                onClick = onResetCustomEmblem,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Reset")
                            }
                        }
                    }

                    if (showEmblemFineTuneDialog && settings.customLogoUri.isNotBlank()) {
                        EmblemFineTuneDialog(
                            settings = settings,
                            callbacks = v2Callbacks,
                            onDismiss = { showEmblemFineTuneDialog = false }
                        )
                    }
                }
            }
        }

        // 3. Theme Mode Selection
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Color Theme Mode",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThemeMode.values().forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.displayName) },
                            leadingIcon = if (settings.themeMode == mode) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "AMOLED Black in Dark Mode",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Use pure #000000 black surfaces whenever Dark mode (or Auto at night) is active",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.useAmoledDark,
                        onCheckedChange = onSetUseAmoledDark
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Sunrise / Sunset Auto Schedule",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Switch Auto theme using offline GPS sunrise/sunset (07:00–19:00 fallback) instead of system night mode",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.autoThemeUseSunSchedule,
                        onCheckedChange = onSetAutoThemeUseSunSchedule
                    )
                }
            }
        }

        // 3b. Vehicle Interior Ambient Accent Color
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Interior Ambient Accent Color",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Personalise the in-vehicle UI accent lighting for buttons, gauges, and highlights",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AccentColor.values().forEach { accent ->
                        val isSelected = settings.accentColor == accent
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSetAccentColor(accent) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(accent.primaryDark))
                                )
                            },
                            label = { Text(accent.displayName) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // 4. Wallpaper Style
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Dashboard Wallpaper",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WallpaperMode.values().forEach { mode ->
                        FilterChip(
                            selected = settings.wallpaperMode == mode,
                            onClick = { onSetWallpaperMode(mode) },
                            label = { Text(mode.displayName) },
                            leadingIcon = if (settings.wallpaperMode == mode) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DashboardSettingsPane(
    settings: RoadlineSettings,
    onSetControlPanelPosition: (ControlPanelPosition) -> Unit,
    onSetShowTopStatusBar: (Boolean) -> Unit,
    onSetShowBatteryInStatusBar: (Boolean) -> Unit,
    onSetDashboardSecondaryTileMode: (DashboardSecondaryTileMode) -> Unit,
    onSetShowWifiTile: (Boolean) -> Unit,
    onSetShowBluetoothTile: (Boolean) -> Unit,
    onSetShowHotspotTile: (Boolean) -> Unit,
    onSetShowMobileDataTile: (Boolean) -> Unit,
    v2Callbacks: V2SettingsCallbacks
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        DashboardV2SettingsCard(settings = settings, callbacks = v2Callbacks)

        // Control Center Position (Driver Steering Side)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Control Center Position (Driver Steering Side)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Position the sidebar closest to your steering wheel so shortcuts and sliders are within easy reach while driving.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ControlPanelPosition.values().forEach { position ->
                        val isSelected = settings.controlPanelPosition == position
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSetControlPanelPosition(position) },
                            label = {
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(
                                        text = position.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = position.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // Status Bar & Secondary Info Tile Options
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Show Top Status Bar",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Hide to reclaim extra vertical room for dashboard tiles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.showTopStatusBar,
                        onCheckedChange = onSetShowTopStatusBar
                    )
                }

                if (settings.showTopStatusBar) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Show Battery Indicator",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Display battery icon and percentage (turn off for hardwired head units)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.showBatteryInStatusBar,
                            onCheckedChange = onSetShowBatteryInStatusBar
                        )
                    }
                }

                Text(
                    text = "Secondary Info Tile Mode",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = settings.dashboardSecondaryTileMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardSecondaryTileMode.values().forEach { mode ->
                        FilterChip(
                            selected = settings.dashboardSecondaryTileMode == mode,
                            onClick = { onSetDashboardSecondaryTileMode(mode) },
                            label = { Text(mode.displayName) },
                            leadingIcon = if (settings.dashboardSecondaryTileMode == mode) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // Connectivity Grid Tiles
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Connectivity Tiles",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Choose which quick toggles appear in the Connectivity card. The grid adjusts automatically or hides when all are turned off.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tileToggles = listOf(
                        Triple("Wi-Fi", settings.showWifiTile, onSetShowWifiTile),
                        Triple("Bluetooth", settings.showBluetoothTile, onSetShowBluetoothTile),
                        Triple("Hotspot", settings.showHotspotTile, onSetShowHotspotTile),
                        Triple("Mobile Data", settings.showMobileDataTile, onSetShowMobileDataTile)
                    )
                    tileToggles.forEach { (label, checked, onChange) ->
                        FilterChip(
                            selected = checked,
                            onClick = { onChange(!checked) },
                            label = { Text(label) },
                            leadingIcon = if (checked) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicationsSettingsPane(
    settings: RoadlineSettings,
    installedApps: List<AppInfo>,
    favouriteApps: List<AppInfo?>,
    onPickFavourite: (Int) -> Unit,
    onRemoveFavourite: (Int) -> Unit,
    onSetDockSlotCount: (Int) -> Unit,
    onPickNav: () -> Unit,
    onPickMusic: () -> Unit,
    onSetDrawerSort: (Boolean) -> Unit,
    onSetIncludeSelf: (Boolean) -> Unit,
    onSetHomeAddress: (String) -> Unit,
    onUnhideApp: (String) -> Unit,
    onToggleHideApp: (String) -> Unit,
    onPickAutoLaunchApp: () -> Unit = {},
    onSetAutoLaunchDelaySeconds: (Int) -> Unit = {},
    onClearAutoLaunchApp: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var homeAddressInput by remember(settings.homeAddress) { mutableStateOf(settings.homeAddress) }
    var isManagingHiddenApps by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Applications",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        // 1. Home Address & Navigation Destination
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Home Address / Navigation Target",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Destination launched by the 'Go Home' dashboard shortcut",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = if (homeAddressInput.isBlank()) "Currently using map app's default 'Home' destination" else "Target destination: \"$homeAddressInput\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = homeAddressInput,
                        onValueChange = { homeAddressInput = it },
                        label = { Text("Home Address (e.g. 123 Main St or City)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            onSetHomeAddress(homeAddressInput)
                            val msg = if (homeAddressInput.isNotBlank()) "Home location saved: $homeAddressInput" else "Home location cleared (defaults to Home)"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Save")
                    }
                }
            }
        }

        // 2. Default Navigation & Music Apps
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Default Shortcuts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Navigation App
                val navApp = installedApps.find { it.packageName == settings.preferredNavPackage }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Navigation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Preferred Navigation App", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                            Text(navApp?.label ?: "Auto-detect (Google Maps/Waze)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    FilledTonalButton(onClick = onPickNav, shape = RoundedCornerShape(12.dp)) {
                        Text("Change")
                    }
                }

                // Music App
                val musicApp = installedApps.find { it.packageName == settings.preferredMusicPackage }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Preferred Music App", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                            Text(musicApp?.label ?: "Auto-detect (Spotify/YT Music)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    FilledTonalButton(onClick = onPickMusic, shape = RoundedCornerShape(12.dp)) {
                        Text("Change")
                    }
                }
            }
        }

        // 3. Favourites Dock Slots Manager (Configurable 4, 5, or 6 Apps)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Favourites Dock Slots",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Configure how many application shortcut slots appear in the bottom favourites dock",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(4, 5, 6).forEach { count ->
                        FilterChip(
                            selected = settings.dockSlotCount == count,
                            onClick = { onSetDockSlotCount(count) },
                            label = { Text("$count Apps") },
                            leadingIcon = if (settings.dockSlotCount == count) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                for (i in 0 until settings.dockSlotCount) {
                    val app = favouriteApps.getOrNull(i)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Slot ${i + 1}:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            if (app != null) {
                                DrawableImage(drawable = app.icon, contentDescription = app.label, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(app.label, style = MaterialTheme.typography.bodyLarge)
                            } else {
                                Text("Empty", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = { onPickFavourite(i) }, shape = RoundedCornerShape(12.dp)) {
                                Text(if (app != null) "Change" else "Select")
                            }
                            if (app != null) {
                                IconButton(onClick = { onRemoveFavourite(i) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear slot ${i + 1}", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Hidden Applications (Hide distraction or system apps)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hidden Applications (${settings.hiddenPackages.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Hide apps from the All Apps drawer or unhide them here",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { isManagingHiddenApps = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Manage")
                    }
                }

                if (settings.hiddenPackages.isEmpty()) {
                    Text(
                        text = "No apps currently hidden. You can hide apps here or by long-pressing any app in the All Apps drawer.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val hiddenAppList = installedApps.filter { it.packageName in settings.hiddenPackages }
                        hiddenAppList.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    DrawableImage(
                                        drawable = app.icon,
                                        contentDescription = app.label,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(app.label, style = MaterialTheme.typography.bodyLarge)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onUnhideApp(app.packageName)
                                        Toast.makeText(context, "${app.label} is now visible in drawer", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Unhide")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. App Drawer Preferences
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "App Drawer Organisation",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Sort alphabetically (A-Z)", style = MaterialTheme.typography.bodyLarge)
                        Text("Organises installed applications alphabetically", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = settings.drawerSortAlphabetical, onCheckedChange = onSetDrawerSort)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Display SlateDrive in app drawer", style = MaterialTheme.typography.bodyLarge)
                        Text("Excludes launcher icon by default", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = settings.includeSelfInDrawer, onCheckedChange = onSetIncludeSelf)
                }
            }
        }

        // 6. Auto-Launch App on Startup
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            val autoApp = installedApps.find { it.packageName == settings.autoLaunchPackage }
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Auto-Launch App on Startup",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = autoApp?.label ?: if (settings.autoLaunchPackage.isNotBlank()) settings.autoLaunchPackage else "Off (launches once per cold start)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (settings.autoLaunchPackage.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (settings.autoLaunchPackage.isNotBlank()) {
                            OutlinedButton(onClick = onClearAutoLaunchApp, shape = RoundedCornerShape(12.dp)) {
                                Text("Clear")
                            }
                        }
                        FilledTonalButton(onClick = onPickAutoLaunchApp, shape = RoundedCornerShape(12.dp)) {
                            Text(if (settings.autoLaunchPackage.isNotBlank()) "Change" else "Choose")
                        }
                    }
                }
                if (settings.autoLaunchPackage.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Delay:", style = MaterialTheme.typography.bodyMedium)
                        listOf(3, 5, 10).forEach { sec ->
                            FilterChip(
                                selected = settings.autoLaunchDelaySeconds == sec,
                                onClick = { onSetAutoLaunchDelaySeconds(sec) },
                                label = { Text("${sec}s") },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog to Manage App Visibility (Hide / Unhide)
    if (isManagingHiddenApps) {
        AlertDialog(
            onDismissRequest = { isManagingHiddenApps = false },
            title = {
                Text("App Visibility Manager", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Toggle visibility for apps in the All Apps drawer. Hidden apps will not appear in the launcher grid.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    installedApps.forEach { app ->
                        val isHidden = app.packageName in settings.hiddenPackages
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onToggleHideApp(app.packageName)
                                }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                DrawableImage(drawable = app.icon, contentDescription = app.label, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(app.label, style = MaterialTheme.typography.bodyMedium)
                                    if (isHidden) {
                                        Text("Hidden from drawer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            Switch(
                                checked = !isHidden,
                                onCheckedChange = {
                                    onToggleHideApp(app.packageName)
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { isManagingHiddenApps = false }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun DisplaySoundSettingsPane(
    settings: RoadlineSettings,
    onSetBrightnessMode: (BrightnessMode) -> Unit,
    onSetManualBrightness: (Float) -> Unit,
    onSetMediaVolume: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onSetShowGpsSpeed: (Boolean) -> Unit,
    onSetSpeedUnit: (SpeedUnit) -> Unit,
    onSetTemperatureUnit: (TemperatureUnit) -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit = {},
    onSetShowBatteryInStatusBar: (Boolean) -> Unit = {},
    onSetShowTopStatusBar: (Boolean) -> Unit = {},
    onSetSpeedometerMaxScale: (Int) -> Unit = {},
    onSetSpeedWarningEnabled: (Boolean) -> Unit = {},
    onSetSpeedWarningLimit: (Int) -> Unit = {},
    onSetDashboardSecondaryTileMode: (DashboardSecondaryTileMode) -> Unit = {},
    onSetSdvcEnabled: (Boolean) -> Unit,
    onSetSdvcLevel: (Int) -> Unit,
    onSetHapticFeedbackEnabled: (Boolean) -> Unit,
    v2Callbacks: V2SettingsCallbacks = V2SettingsCallbacks()
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            onSetShowGpsSpeed(true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Display & Sound",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        // 1. GPS Speedometer (New Feature)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "GPS Speedometer",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Display real-time digital vehicle speed on the dashboard top bar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = settings.showGpsSpeed,
                        onCheckedChange = { show ->
                            if (show) {
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPermission) {
                                    onSetShowGpsSpeed(true)
                                } else {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                }
                            } else {
                                onSetShowGpsSpeed(false)
                            }
                        }
                    )
                }

                if (settings.showGpsSpeed) {
                    Text(
                        text = "Speed Measurement Unit",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SpeedUnit.values().forEach { unit ->
                            FilterChip(
                                selected = settings.speedUnit == unit,
                                onClick = { onSetSpeedUnit(unit) },
                                label = { Text(unit.displayName) },
                                leadingIcon = if (settings.speedUnit == unit) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    SpeedometerV2Controls(
                        settings = settings,
                        callbacks = v2Callbacks,
                        onSetSpeedometerMaxScale = onSetSpeedometerMaxScale
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Overspeed Warning Highlight",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Highlights speed, arc, and needle in red above your chosen limit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.speedWarningEnabled,
                            onCheckedChange = onSetSpeedWarningEnabled
                        )
                    }

                    if (settings.speedWarningEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Limit: ${settings.speedWarningLimit} ${settings.speedUnit.unitSymbol}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onSetSpeedWarningLimit((settings.speedWarningLimit - 5).coerceAtLeast(20)) },
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("−5") }
                                OutlinedButton(
                                    onClick = { onSetSpeedWarningLimit((settings.speedWarningLimit + 5).coerceAtMost(240)) },
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("+5") }
                            }
                        }
                    }
                }
            }
        }

        // 2. Screen Brightness
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Screen Brightness",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto brightness", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = settings.brightnessMode == BrightnessMode.AUTO,
                        onCheckedChange = { isAuto ->
                            onSetBrightnessMode(if (isAuto) BrightnessMode.AUTO else BrightnessMode.MANUAL)
                        }
                    )
                }

                if (settings.brightnessMode == BrightnessMode.MANUAL) {
                    Text(
                        text = "Brightness Level: ${(settings.manualBrightness * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SlateSlider(
                        value = settings.manualBrightness,
                        onValueChange = onSetManualBrightness,
                        valueRange = 0.05f..1.0f
                    )
                }
            }
        }

        // 3. Media Volume
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Media Stream Volume",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Muted", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = settings.isMuted,
                        onCheckedChange = { onToggleMute() }
                    )
                }

                Text(
                    text = "Volume Level: ${settings.mediaVolumePercent}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                SlateSlider(
                    value = settings.mediaVolumePercent.toFloat(),
                    onValueChange = { onSetMediaVolume(it.toInt()) },
                    valueRange = 0f..100f,
                    enabled = !settings.isMuted
                )
            }
        }

        // 4. Weather Temperature Unit
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Weather Temperature Unit",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Select Celsius or Fahrenheit for weather tile forecasts and current conditions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TemperatureUnit.values().forEach { unit ->
                        FilterChip(
                            selected = settings.temperatureUnit == unit,
                            onClick = { onSetTemperatureUnit(unit) },
                            label = { Text(unit.displayName) },
                            leadingIcon = if (settings.temperatureUnit == unit) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // 4b. Clock Display Format (12-Hour vs 24-Hour)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Clock Display Format",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Choose between 12-Hour clock with AM/PM indicator or 24-Hour (HH:mm) military format",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = !settings.use24HourClock,
                        onClick = { onSetUse24HourClock(false) },
                        label = { Text("12-Hour (AM/PM)") },
                        leadingIcon = if (!settings.use24HourClock) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        shape = RoundedCornerShape(12.dp)
                    )
                    FilterChip(
                        selected = settings.use24HourClock,
                        onClick = { onSetUse24HourClock(true) },
                        label = { Text("24-Hour (HH:mm)") },
                        leadingIcon = if (settings.use24HourClock) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // 5. Speed-Dependent Volume Control (SDVC)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Speed-Dependent Volume Control (SDVC)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Automatically boost media volume at highway speeds to overcome road noise, and restore when stopped",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.sdvcEnabled,
                        onCheckedChange = onSetSdvcEnabled
                    )
                }

                if (settings.sdvcEnabled) {
                    Text(
                        text = "Compensation Level",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            1 to "Subtle (+5%)",
                            2 to "Balanced (+10%)",
                            3 to "Dynamic (+15%)"
                        ).forEach { (lvl, label) ->
                            FilterChip(
                                selected = settings.sdvcLevel == lvl,
                                onClick = { onSetSdvcLevel(lvl) },
                                label = { Text(label) },
                                leadingIcon = if (settings.sdvcLevel == lvl) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Tactile Haptic Feedback
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tactile Haptic Feedback",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Vibrate subtly when pressing dock icons, connectivity buttons, and quick actions",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.hapticFeedbackEnabled,
                        onCheckedChange = onSetHapticFeedbackEnabled
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BehaviourSettingsPane(
    settings: RoadlineSettings,
    installedApps: List<AppInfo>,
    status: SystemStatus = SystemStatus(),
    onSetControlPanelPosition: (ControlPanelPosition) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetQuickActionType: (QuickActionType) -> Unit,
    onSetQuickActionLabel: (String) -> Unit,
    onSetQuickActionIcon: (QuickActionIcon) -> Unit,
    onSetQuickActionActivityName: (String) -> Unit,
    onGetExportedActivities: (String) -> List<String>,
    onSetShowWifiTile: (Boolean) -> Unit,
    onSetShowBluetoothTile: (Boolean) -> Unit,
    onSetShowHotspotTile: (Boolean) -> Unit,
    onSetShowMobileDataTile: (Boolean) -> Unit,
    onSetIgnitionAutomationEnabled: (Boolean) -> Unit,
    onResetTrip: () -> Unit,
    onPickQuickActionApp: () -> Unit,
    onPickAutoLaunchApp: () -> Unit,
    onSetAutoLaunchDelaySeconds: (Int) -> Unit,
    onClearAutoLaunchApp: () -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    v2Callbacks: V2SettingsCallbacks = V2SettingsCallbacks()
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var activityInput by remember(settings.quickActionActivityName) {
        mutableStateOf(settings.quickActionActivityName)
    }
    val exportedActivities = remember(settings.quickActionPackage, settings.quickActionType) {
        if (settings.quickActionType == QuickActionType.LAUNCH_CUSTOM_ACTIVITY && settings.quickActionPackage.isNotBlank()) {
            onGetExportedActivities(settings.quickActionPackage)
        } else {
            emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Behaviour",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        NavigationJourneySettingsCard(settings = settings, callbacks = v2Callbacks)

        PerformanceSettingsCard(settings = settings, callbacks = v2Callbacks)

        // 2. Quick Action Shortcut Configuration
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Quick Action Shortcut Button",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Choose what the one-tap shortcut button next to Settings in the control panel does. Label and icon update automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Action Type Selector (wrapping nicely on any screen width)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionType.values().forEach { type ->
                        FilterChip(
                            selected = settings.quickActionType == type,
                            onClick = { onSetQuickActionType(type) },
                            label = { Text(type.displayName) },
                            leadingIcon = if (settings.quickActionType == type) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // Clear explanation of currently selected action
                Text(
                    text = settings.quickActionType.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                // If Audio Recording: Optional Microphone Permission status & consent reminder
                if (settings.quickActionType == QuickActionType.TOGGLE_AUDIO_RECORDING) {
                    var hasMicPermission by remember {
                        mutableStateOf(
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                        )
                    }
                    val micPermissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        hasMicPermission = granted
                        if (granted) {
                            Toast.makeText(context, "Microphone permission granted", Toast.LENGTH_SHORT).show()
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = "Microphone Permission",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = if (hasMicPermission) {
                                    "Granted • Saved locally to Recordings/SlateDrive"
                                } else {
                                    "Optional • Required to record audio with 1 tap"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasMicPermission) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!hasMicPermission) {
                            FilledTonalButton(
                                onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Grant")
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Granted",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = "Note: Check local audio recording consent laws before recording conversations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // If Launch App or Custom Activity: App Picker, Activity Picker & Icon Picker
                if (settings.quickActionType == QuickActionType.LAUNCH_APP ||
                    settings.quickActionType == QuickActionType.LAUNCH_CUSTOM_ACTIVITY
                ) {
                    val assignedApp = installedApps.find { it.packageName == settings.quickActionPackage }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Assigned Application", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                            Text(
                                text = assignedApp?.label ?: if (settings.quickActionPackage.isNotBlank()) settings.quickActionPackage else "None (Tap to select)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        FilledTonalButton(onClick = onPickQuickActionApp, shape = RoundedCornerShape(12.dp)) {
                            Text(if (assignedApp != null) "Change" else "Choose App")
                        }
                    }

                    if (settings.quickActionType == QuickActionType.LAUNCH_CUSTOM_ACTIVITY) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = activityInput,
                                onValueChange = { activityInput = it },
                                label = { Text("Activity Class (or pkg/.Activity)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            Button(
                                onClick = {
                                    onSetQuickActionActivityName(activityInput)
                                    Toast.makeText(context, "Custom activity saved", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Save")
                            }
                        }

                        if (exportedActivities.isNotEmpty()) {
                            Text(
                                text = "Exported Activities (${exportedActivities.size})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                exportedActivities.take(25).forEach { act ->
                                    val shortName = act.substringAfterLast('.')
                                    FilterChip(
                                        selected = settings.quickActionActivityName == act,
                                        onClick = {
                                            activityInput = act
                                            onSetQuickActionActivityName(act)
                                        },
                                        label = { Text(shortName) },
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                        } else if (settings.quickActionPackage.isNotBlank()) {
                            Text(
                                text = "No exported activities found for this app. You can still type an activity class manually.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text("Button Icon", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionIcon.values().forEach { iconOption ->
                            val iconVector = when (iconOption) {
                                QuickActionIcon.CAR -> Icons.Default.DirectionsCar
                                QuickActionIcon.CAMERA -> Icons.Default.Videocam
                                QuickActionIcon.SPEEDOMETER -> Icons.Default.Speed
                                QuickActionIcon.DIAGNOSTICS -> Icons.Default.Build
                                QuickActionIcon.POWER -> Icons.Default.PowerSettingsNew
                                QuickActionIcon.SECURITY -> Icons.Default.Security
                                QuickActionIcon.MUSIC -> Icons.Default.MusicNote
                                QuickActionIcon.COMPASS -> Icons.Default.Navigation
                                QuickActionIcon.MOON -> Icons.Default.Nightlight
                            }
                            FilterChip(
                                selected = settings.quickActionIcon == iconOption,
                                onClick = { onSetQuickActionIcon(iconOption) },
                                leadingIcon = { Icon(iconVector, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                label = { Text(iconOption.displayName) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Keep Screen On
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Keep Screen On Permanently", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                        Text("Prevents display from sleeping while dashboard is open (disabled by default)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = settings.keepScreenOn, onCheckedChange = onSetKeepScreenOn)
                }
            }
        }

        // 4. Vehicle Ignition Automation
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Vehicle Ignition Power Automation", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                        Text(
                            "Automatically pauses media audio and releases screen keep-on when vehicle power (charger) is disconnected; restores keep-on when connected",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.ignitionAutomationEnabled,
                        onCheckedChange = onSetIgnitionAutomationEnabled
                    )
                }
            }
        }

        // 5. Trip Computer Session Summary
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Trip Computer Statistics", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    }
                    OutlinedButton(onClick = onResetTrip, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Trip")
                    }
                }

                val distStr = formatTripDistance(status.tripDistanceMeters, settings.speedUnit)
                val durStr = formatTripDuration(status.tripDurationSeconds)
                val maxSpeed = (status.tripMaxSpeedMps * settings.speedUnit.multiplier).toInt()
                val avgSpeed = (status.tripAvgSpeedMps * settings.speedUnit.multiplier).toInt()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Distance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(distStr, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Duration", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(durStr, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Top Speed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$maxSpeed ${settings.speedUnit.unitSymbol}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Avg Speed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$avgSpeed ${settings.speedUnit.unitSymbol}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // 6. Default Launcher
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Default Launcher Setup", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                Text(
                    text = "Set SlateDrive as your default Home application so that pressing the home button or tablet nav bar returns to SlateDrive.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onOpenDefaultLauncher, shape = RoundedCornerShape(12.dp)) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set as Default Launcher")
                }
            }
        }
    }
}

@Composable
private fun AboutSettingsPane(
    onExportBackup: () -> String,
    onImportBackup: (String, (Boolean) -> Unit) -> Unit,
    onOpenAndroidSettings: () -> Unit,
    onOpenNotificationAccess: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }

    // File picker launcher for exporting configuration to a .json file
    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val json = onExportBackup()
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(json.toByteArray(Charsets.UTF_8))
                    os.flush()
                }
                Toast.makeText(context, "Settings exported to file successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to export file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // File picker launcher for restoring configuration from a .json file
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: ""
                if (content.isNotBlank()) {
                    onImportBackup(content) { success ->
                        if (success) {
                            Toast.makeText(context, "Settings restored from file!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Invalid backup file format", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to read file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "About SlateDrive",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        // 1. App Info / Hero Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "SlateDrive",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Version 2.0.0 • In-Car Tablet Dashboard",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Landscape-first automotive infotainment interface for Android.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Backup & Restore (File Export / Import & Clipboard fallback)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column {
                    Text(
                        text = "Backup & Restore Configuration",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Export your vehicle brand, favorite apps, accent colors, and cockpit layouts to a file, or restore them anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Primary File Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            exportFileLauncher.launch("slatedrive-backup.json")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export to File")
                    }

                    FilledTonalButton(
                        onClick = {
                            importFileLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Import from File")
                    }
                }

                // Secondary Clipboard Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val json = onExportBackup()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("SlateDrive Settings", json))
                            Toast.makeText(context, "Settings JSON copied to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Copy to Clipboard", style = MaterialTheme.typography.labelMedium)
                    }

                    OutlinedButton(
                        onClick = {
                            importJsonText = ""
                            showImportDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Paste from Clipboard", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // 3. System Access & Integration Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "System Access",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notification Listener Access", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        Text("Required for live media controls and turn-by-turn guidance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = onOpenNotificationAccess, shape = RoundedCornerShape(12.dp)) {
                        Text("Manage")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Android System Settings", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        Text("Open device-level connectivity and display settings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = onOpenAndroidSettings, shape = RoundedCornerShape(12.dp)) {
                        Text("Open Settings")
                    }
                }
            }
        }

        // 4. Open Source Credits Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = amoledCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Credits & Open Source",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SlateDrive on GitHub",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Open source • MIT License\ngithub.com/imanitrajput/SlateDrive",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/imanitrajput/SlateDrive")
                                ).apply {
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Unable to open browser", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Open")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mapbox Directions Icons",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Turn-by-turn navigation icons (CC0 1.0 Public Domain)\ngithub.com/mapbox/directions-icons",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/mapbox/directions-icons")
                                ).apply {
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Unable to open browser", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("View")
                    }
                }
            }
        }

        // 5. Clean, Concise Driver Safety Notice
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Safety Notice",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Driver Safety Notice",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Configure launcher preferences only when safely parked. GPS speed telemetry is provided for auxiliary convenience; always defer to your vehicle's instrument cluster and posted speed limits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Restore Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Paste the exported JSON settings payload below to restore your launcher configuration.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        placeholder = { Text("Paste JSON here...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBackup(importJsonText) { success ->
                            if (success) {
                                Toast.makeText(context, "Settings restored successfully!", Toast.LENGTH_SHORT).show()
                                showImportDialog = false
                            } else {
                                Toast.makeText(context, "Invalid JSON backup format", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = importJsonText.isNotBlank()
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
