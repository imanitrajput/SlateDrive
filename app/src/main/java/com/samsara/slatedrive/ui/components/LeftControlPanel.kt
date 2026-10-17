package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.ControlPanelPosition
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.system.SystemStatusMonitor

@Composable
fun LeftControlPanel(
    status: SystemStatus,
    settings: RoadlineSettings,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onHotspotClick: () -> Unit = {},
    onMobileDataClick: () -> Unit = {},
    onBrightnessChange: (Float) -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onThemeModeSelect: (ThemeMode) -> Unit,
    onSettingsClick: () -> Unit,
    onCarModeClick: () -> Unit = {},
    onQuickActionClick: () -> Unit = onCarModeClick,
    isRightAligned: Boolean = settings.controlPanelPosition == ControlPanelPosition.RIGHT,
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 550,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showBluetoothDialog by remember { mutableStateOf(false) }

    fun performHaptic() {
        if (settings.hapticFeedbackEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    if (showBluetoothDialog) {
        val deviceName = SystemStatusMonitor.getConnectedBluetoothDeviceName(context) ?: "Unknown Audio Sink"
        AlertDialog(
            onDismissRequest = { showBluetoothDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bluetooth Audio Sink")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (status.isBluetoothConnected) "Connected Device:" else "Status: Disconnected",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (status.isBluetoothConnected) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = deviceName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Profile: A2DP Media Audio / Car Kit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No active audio sink or vehicle head unit connected.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showBluetoothDialog = false
                    performHaptic()
                    onBluetoothClick()
                }) {
                    Text("System Settings")
                }
            },
            dismissButton = {
                FilledTonalButton(onClick = {
                    showBluetoothDialog = false
                    performHaptic()
                }) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 12.dp)
    ) {
        // ── 1. Connectivity Card ──────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (isCompact) 0.70f else 1f),
            shape = RoundedCornerShape(if (isCompact) 16.dp else 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isCompact) 8.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
            ) {
                // Section header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Connectivity",
                        style = (if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
                            .copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Collapse Connectivity",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
                    )
                }

                if (isCompact) {
                    // Compact Mode: Single row with Internet (combined Wi-Fi & Cellular) + Bluetooth
                    val (internetIcon, internetSubLabel, isInternetActive) = when {
                        status.isWifiConnected -> Triple(
                            Icons.Default.Wifi,
                            status.wifiSsid.ifBlank { "Wi-Fi" },
                            true
                        )
                        status.isMobileDataEnabled -> Triple(
                            Icons.Default.NetworkCell,
                            "Mobile Data",
                            true
                        )
                        else -> Triple(
                            Icons.Default.WifiOff,
                            "Offline",
                            false
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ConnectivityTile(
                            icon = internetIcon,
                            label = "Internet",
                            subLabel = internetSubLabel,
                            isActive = isInternetActive,
                            isCompact = true,
                            onClick = {
                                performHaptic()
                                onWifiClick()
                            },
                            semanticDesc = "Internet connection status and settings",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        ConnectivityTile(
                            icon = Icons.Default.Bluetooth,
                            label = "Bluetooth",
                            subLabel = if (status.isBluetoothConnected) "Connected" else if (status.isBluetoothEnabled) "On" else "Off",
                            isActive = status.isBluetoothEnabled,
                            isCompact = true,
                            onClick = {
                                performHaptic()
                                if (status.isBluetoothConnected) {
                                    showBluetoothDialog = true
                                } else {
                                    onBluetoothClick()
                                }
                            },
                            semanticDesc = "Bluetooth control, opens Bluetooth settings or device info",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    // Standard Tablet 2x2 Grid (Wi-Fi, Bluetooth, Hotspot, Mobile Data)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ConnectivityTile(
                            icon = Icons.Default.Wifi,
                            label = "Wi-Fi",
                            subLabel = if (status.isWifiConnected) status.wifiSsid else "Off",
                            isActive = status.isWifiConnected,
                            isCompact = false,
                            onClick = {
                                performHaptic()
                                onWifiClick()
                            },
                            semanticDesc = "Wi-Fi control, opens Wi-Fi settings",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        ConnectivityTile(
                            icon = Icons.Default.Bluetooth,
                            label = "Bluetooth",
                            subLabel = if (status.isBluetoothConnected) "Connected" else if (status.isBluetoothEnabled) "On" else "Off",
                            isActive = status.isBluetoothEnabled,
                            isCompact = false,
                            onClick = {
                                performHaptic()
                                if (status.isBluetoothConnected) {
                                    showBluetoothDialog = true
                                } else {
                                    onBluetoothClick()
                                }
                            },
                            semanticDesc = "Bluetooth control, opens Bluetooth settings or device info",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ConnectivityTile(
                            icon = Icons.Default.WifiTethering,
                            label = "Hotspot",
                            subLabel = if (status.isHotspotEnabled) "Active" else "Off",
                            isActive = status.isHotspotEnabled,
                            isCompact = false,
                            onClick = {
                                performHaptic()
                                onHotspotClick()
                            },
                            semanticDesc = "Personal Hotspot toggle",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        ConnectivityTile(
                            icon = Icons.Default.NetworkCell,
                            label = "Mobile Data",
                            subLabel = if (status.isMobileDataEnabled) "On" else "Off",
                            isActive = status.isMobileDataEnabled,
                            isCompact = false,
                            onClick = {
                                performHaptic()
                                onMobileDataClick()
                            },
                            semanticDesc = "Mobile Data toggle",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }


        // ── 2. Display & Sound Card ───────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (isCompact) 1.30f else 1f),
            shape = RoundedCornerShape(if (isCompact) 16.dp else 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isCompact) 6.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 3.dp else 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Display & Sound",
                        style = (if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
                            .copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Collapse Display & Sound",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
                    )
                }

                // Brightness
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(if (isCompact) 24.dp else 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(if (isCompact) 14.dp else 18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(if (isCompact) 6.dp else 10.dp))
                            Column {
                                Text(
                                    text = "Screen brightness",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = if (isCompact) 11.sp else 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (settings.brightnessMode == BrightnessMode.MANUAL) {
                                    Text(
                                        text = "${(settings.manualBrightness * 100).toInt()}%",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = if (isCompact) 9.sp else 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        FilterChip(
                            selected = settings.brightnessMode == BrightnessMode.AUTO,
                            onClick = onToggleAutoBrightness,
                            label = {
                                Text(
                                    "Auto",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (isCompact) 10.sp else 11.sp
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(if (isCompact) 1.dp else 2.dp))
                    SlateSlider(
                        value = if (settings.brightnessMode == BrightnessMode.AUTO) 0.5f else settings.manualBrightness,
                        onValueChange = onBrightnessChange,
                        enabled = settings.brightnessMode == BrightnessMode.MANUAL,
                        valueRange = 0.05f..1.0f,
                        trackHeight = if (isCompact) 10.dp else SLATE_SLIDER_TRACK_HEIGHT,
                        containerHeight = if (isCompact) 26.dp else SLATE_SLIDER_CONTAINER_HEIGHT,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                            disabledActiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                            disabledInactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Screen brightness slider" }
                    )
                }

                // Volume
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(if (isCompact) 24.dp else 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (settings.isMuted || settings.mediaVolumePercent == 0) {
                                            Icons.Default.VolumeOff
                                        } else if (settings.mediaVolumePercent < 50) {
                                            Icons.Default.VolumeDown
                                        } else {
                                            Icons.Default.VolumeUp
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(if (isCompact) 14.dp else 18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(if (isCompact) 6.dp else 10.dp))
                            Column {
                                Text(
                                    text = "Media volume",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = if (isCompact) 11.sp else 13.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (settings.isMuted) "Muted" else "${settings.mediaVolumePercent}%",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = if (isCompact) 9.sp else 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (settings.isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (settings.isMuted) MaterialTheme.colorScheme.errorContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(if (isCompact) 24.dp else 32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onToggleMute)
                                .semantics {
                                    contentDescription = if (settings.isMuted) "Unmute media volume" else "Mute media volume"
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (settings.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeMute,
                                    contentDescription = null,
                                    tint = if (settings.isMuted) MaterialTheme.colorScheme.onErrorContainer
                                           else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(if (isCompact) 14.dp else 18.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(if (isCompact) 1.dp else 2.dp))
                    SlateSlider(
                        value = if (settings.isMuted) 0f else settings.mediaVolumePercent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..100f,
                        enabled = !settings.isMuted,
                        trackHeight = if (isCompact) 10.dp else SLATE_SLIDER_TRACK_HEIGHT,
                        containerHeight = if (isCompact) 26.dp else SLATE_SLIDER_CONTAINER_HEIGHT,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                            disabledActiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                            disabledInactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Media volume slider" }
                    )
                }
            }
        }

        // ── 3. Theme Selector (Tablet Only; consolidated into bottom row on compact screens) ──
        if (!isCompact) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemeSegmentButton(
                        selected = settings.themeMode == ThemeMode.LIGHT,
                        icon = Icons.Default.LightMode,
                        label = "Light",
                        onClick = { onThemeModeSelect(ThemeMode.LIGHT) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    ThemeSegmentButton(
                        selected = settings.themeMode == ThemeMode.AUTO,
                        icon = Icons.Default.BrightnessMedium,
                        label = "Auto",
                        onClick = { onThemeModeSelect(ThemeMode.AUTO) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    ThemeSegmentButton(
                        selected = settings.themeMode == ThemeMode.DARK,
                        icon = Icons.Default.Nightlight,
                        label = "Dark",
                        onClick = { onThemeModeSelect(ThemeMode.DARK) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    ThemeSegmentButton(
                        selected = settings.themeMode == ThemeMode.AMOLED,
                        icon = Icons.Default.Contrast,
                        label = "AMOLED",
                        onClick = { onThemeModeSelect(ThemeMode.AMOLED) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }

        // ── 4. Quick Actions: Settings & Configurable shortcut (plus Auto Theme on compact) ──
        val quickIcon = when (settings.quickActionIcon) {
            QuickActionIcon.CAR         -> Icons.Default.DirectionsCar
            QuickActionIcon.CAMERA      -> Icons.Default.Videocam
            QuickActionIcon.SPEEDOMETER  -> Icons.Default.Speed
            QuickActionIcon.DIAGNOSTICS -> Icons.Default.Build
            QuickActionIcon.POWER       -> Icons.Default.PowerSettingsNew
            QuickActionIcon.SECURITY    -> Icons.Default.Security
            QuickActionIcon.MUSIC       -> Icons.Default.MusicNote
            QuickActionIcon.COMPASS     -> Icons.Default.Navigation
            QuickActionIcon.MOON        -> Icons.Default.Nightlight
        }
        val quickTitle    = settings.quickActionLabel.ifBlank { "Quick Action" }
        val quickSubtitle = when (settings.quickActionType) {
            QuickActionType.LAUNCH_APP            -> if (settings.quickActionPackage.isNotBlank()) "App" else "Tap to open"
            QuickActionType.TOGGLE_KEEP_SCREEN_ON -> if (settings.keepScreenOn) "Screen Locked" else "Normal"
            QuickActionType.TOGGLE_MUTE           -> if (settings.isMuted) "Muted" else "Sound On"
            QuickActionType.TOGGLE_STEALTH_HUD    -> if (status.isStealthHudActive) "Active" else "Tap to Dim"
        }
        val isQuickActive = when (settings.quickActionType) {
            QuickActionType.LAUNCH_APP            -> settings.quickActionPackage.isNotBlank()
            QuickActionType.TOGGLE_KEEP_SCREEN_ON -> settings.keepScreenOn
            QuickActionType.TOGGLE_MUTE           -> settings.isMuted
            QuickActionType.TOGGLE_STEALTH_HUD    -> status.isStealthHudActive
        }

        if (isCompact) {
            // Compact Mode: 3 Buttons in Bottom Section (Auto Theme Toggle, Settings, Custom Action)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 1. Theme Cycle Button
                val (themeIcon, themeLabel) = when (settings.themeMode) {
                    ThemeMode.AUTO -> Icons.Default.BrightnessMedium to "Auto"
                    ThemeMode.DARK -> Icons.Default.Nightlight to "Dark"
                    ThemeMode.AMOLED -> Icons.Default.Contrast to "AMOLED"
                    ThemeMode.LIGHT -> Icons.Default.LightMode to "Light"
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            performHaptic()
                            val nextMode = when (settings.themeMode) {
                                ThemeMode.AUTO -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.AMOLED
                                ThemeMode.AMOLED -> ThemeMode.LIGHT
                                ThemeMode.LIGHT -> ThemeMode.AUTO
                            }
                            onThemeModeSelect(nextMode)
                        }
                        .semantics { contentDescription = "Display theme: $themeLabel, tap to cycle between Auto, Dark, AMOLED, and Light" },
                    color = if (settings.themeMode == ThemeMode.AUTO) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = themeIcon,
                            contentDescription = null,
                            tint = if (settings.themeMode == ThemeMode.AUTO) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = themeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 2. Settings Button
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onSettingsClick)
                        .semantics { contentDescription = "Open Settings" },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 3. Custom Quick Action Button
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            performHaptic()
                            onQuickActionClick()
                        }
                        .semantics { contentDescription = "$quickTitle shortcut" },
                    color = if (isQuickActive && settings.quickActionType != QuickActionType.LAUNCH_APP) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = quickIcon,
                            contentDescription = null,
                            tint = if (isQuickActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = quickTitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            // Standard Tablet Mode: 2 Large Cards with Subtitle & Chevron
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Settings
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onSettingsClick)
                        .semantics { contentDescription = "Open Settings" },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Settings",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Preferences",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Dynamic Quick Action
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            performHaptic()
                            onQuickActionClick()
                        }
                        .semantics { contentDescription = "$quickTitle shortcut, $quickSubtitle" },
                    color = if (isQuickActive && settings.quickActionType != QuickActionType.LAUNCH_APP) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Icon(
                                imageVector = quickIcon,
                                contentDescription = null,
                                tint = if (isQuickActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = quickTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = quickSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp
                                    ),
                                    color = if (isQuickActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

    }
}

// ── Shared: single connectivity tile ─────────────────────────────────────────
@Composable
private fun ConnectivityTile(
    icon: ImageVector,
    label: String,
    subLabel: String,
    isActive: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit,
    semanticDesc: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = semanticDesc },
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isCompact) 6.dp else 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(if (isCompact) 24.dp else 32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isCompact) 14.dp else 18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(if (isCompact) 5.dp else 8.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    style = (if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
                        .copy(fontWeight = FontWeight.SemiBold, fontSize = if (isCompact) 10.sp else 13.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isCompact) 8.sp else 11.sp),
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ── Shared: theme selector button ─────────────────────────────────────────────
@Composable
private fun ThemeSegmentButton(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$label theme option, ${if (selected) "selected" else "not selected"}" },
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
