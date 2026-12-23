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
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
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
    quickActionAppName: String = "",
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
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 470,
    isMedium: Boolean = false,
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
        verticalArrangement = Arrangement.spacedBy(when {
            isCompact -> 6.dp
            isMedium -> 8.dp
            else -> 12.dp
        })
    ) {
        val cardRadius = if (isCompact || isMedium) 16.dp else 20.dp
        // ── 1. Adaptive Connectivity Card ─────────────────────────────────────
        val connGap = if (isMedium) 6.dp else 10.dp
        val enabledConnectivityTiles = buildList {
            if (isCompact) {
                if (settings.showWifiTile || settings.showMobileDataTile) {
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
                    add(
                        ConnectivityTileSpec(
                            icon = internetIcon,
                            label = "Internet",
                            subLabel = internetSubLabel,
                            isActive = isInternetActive,
                            onClick = {
                                performHaptic()
                                onWifiClick()
                            },
                            semanticDesc = "Internet connection status and settings"
                        )
                    )
                }
                if (settings.showBluetoothTile) {
                    add(
                        ConnectivityTileSpec(
                            icon = Icons.Default.Bluetooth,
                            label = "Bluetooth",
                            subLabel = if (status.isBluetoothConnected) "Connected" else if (status.isBluetoothEnabled) "On" else "Off",
                            isActive = status.isBluetoothEnabled,
                            onClick = {
                                performHaptic()
                                if (status.isBluetoothConnected) {
                                    showBluetoothDialog = true
                                } else {
                                    onBluetoothClick()
                                }
                            },
                            semanticDesc = "Bluetooth control, opens Bluetooth settings or device info"
                        )
                    )
                }
            } else {
                if (settings.showWifiTile) {
                    add(
                        ConnectivityTileSpec(
                            icon = Icons.Default.Wifi,
                            label = "Wi-Fi",
                            subLabel = if (status.isWifiConnected) status.wifiSsid else "Off",
                            isActive = status.isWifiConnected,
                            onClick = {
                                performHaptic()
                                onWifiClick()
                            },
                            semanticDesc = "Wi-Fi control, opens Wi-Fi settings"
                        )
                    )
                }
                if (settings.showBluetoothTile) {
                    add(
                        ConnectivityTileSpec(
                            icon = Icons.Default.Bluetooth,
                            label = if (isMedium) "BT" else "Bluetooth",
                            subLabel = if (status.isBluetoothConnected) "Connected" else if (status.isBluetoothEnabled) "On" else "Off",
                            isActive = status.isBluetoothEnabled,
                            onClick = {
                                performHaptic()
                                if (status.isBluetoothConnected) {
                                    showBluetoothDialog = true
                                } else {
                                    onBluetoothClick()
                                }
                            },
                            semanticDesc = "Bluetooth control, opens Bluetooth settings or device info"
                        )
                    )
                }
                if (settings.showHotspotTile) {
                    add(
                        ConnectivityTileSpec(
                            icon = Icons.Default.WifiTethering,
                            label = "Hotspot",
                            subLabel = if (status.isHotspotEnabled) "Active" else "Off",
                            isActive = status.isHotspotEnabled,
                            onClick = {
                                performHaptic()
                                onHotspotClick()
                            },
                            semanticDesc = "Personal Hotspot toggle"
                        )
                    )
                }
                if (settings.showMobileDataTile) {
                    add(
                        ConnectivityTileSpec(
                            icon = Icons.Default.NetworkCell,
                            label = if (isMedium) "Data" else "Mobile Data",
                            subLabel = if (status.isMobileDataEnabled) "On" else "Off",
                            isActive = status.isMobileDataEnabled,
                            onClick = {
                                performHaptic()
                                onMobileDataClick()
                            },
                            semanticDesc = "Mobile Data toggle"
                        )
                    )
                }
            }
        }

        if (enabledConnectivityTiles.isNotEmpty()) {
            val connectivityWeight = when {
                isCompact -> 0.70f
                enabledConnectivityTiles.size <= 2 -> if (isMedium) 0.62f else 0.66f
                else -> if (isMedium) 0.88f else 1f
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(connectivityWeight),
                shape = RoundedCornerShape(cardRadius),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(when {
                            isCompact -> 8.dp
                            isMedium -> 9.dp
                            else -> 14.dp
                        }),
                    verticalArrangement = Arrangement.spacedBy(if (isCompact || isMedium) 6.dp else 10.dp)
                ) {
                    // Section header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Connectivity",
                            style = (if (isCompact || isMedium) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium)
                                .copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Collapse Connectivity",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(if (isCompact || isMedium) 16.dp else 20.dp)
                        )
                    }

                    // Dynamic rows: 1 -> full, 2 -> 1x2, 3 -> 2+1 full-width, 4 -> 2x2
                    val rows = enabledConnectivityTiles.chunked(2)
                    rows.forEach { rowTiles ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else connGap)
                        ) {
                            rowTiles.forEach { spec ->
                                ConnectivityTile(
                                    icon = spec.icon,
                                    label = spec.label,
                                    subLabel = spec.subLabel,
                                    isActive = spec.isActive,
                                    isCompact = isCompact || isMedium,
                                    onClick = spec.onClick,
                                    semanticDesc = spec.semanticDesc,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }
            }
        }


        // ── 2. Display & Sound Card ───────────────────────────────────────────
        val isTightControls = isCompact || isMedium
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(when {
                    isCompact -> 1.30f
                    isMedium -> 1.32f
                    else -> 1f
                }),
            shape = RoundedCornerShape(cardRadius),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(when {
                        isCompact -> 6.dp
                        isMedium -> 9.dp
                        else -> 14.dp
                    }),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Display & Sound",
                        style = (if (isTightControls) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium)
                            .copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Collapse Display & Sound",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isTightControls) 16.dp else 20.dp)
                    )
                }

                // Brightness
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isTightControls) 2.dp else 4.dp)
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
                                modifier = Modifier.size(if (isTightControls) 24.dp else 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(if (isTightControls) 14.dp else 18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(if (isTightControls) 6.dp else 10.dp))
                            Column {
                                Text(
                                    text = if (isTightControls) "Brightness" else "Screen brightness",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = if (isTightControls) 11.sp else 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                if (settings.brightnessMode == BrightnessMode.MANUAL) {
                                    Text(
                                        text = "${(settings.manualBrightness * 100).toInt()}%",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = if (isTightControls) 9.sp else 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (settings.brightnessMode == BrightnessMode.AUTO) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onToggleAutoBrightness)
                        ) {
                            Text(
                                text = "Auto",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isTightControls) 10.sp else 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (settings.brightnessMode == BrightnessMode.AUTO) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(
                                    horizontal = if (isTightControls) 8.dp else 12.dp,
                                    vertical = if (isTightControls) 4.dp else 6.dp
                                )
                            )
                        }
                    }
                    SlateSlider(
                        value = if (settings.brightnessMode == BrightnessMode.AUTO) 0.5f else settings.manualBrightness,
                        onValueChange = onBrightnessChange,
                        enabled = settings.brightnessMode == BrightnessMode.MANUAL,
                        valueRange = 0.05f..1.0f,
                        trackHeight = if (isTightControls) 10.dp else SLATE_SLIDER_TRACK_HEIGHT,
                        containerHeight = if (isTightControls) 24.dp else SLATE_SLIDER_CONTAINER_HEIGHT,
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
                    verticalArrangement = Arrangement.spacedBy(if (isTightControls) 2.dp else 4.dp)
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
                                modifier = Modifier.size(if (isTightControls) 24.dp else 32.dp)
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
                                        modifier = Modifier.size(if (isTightControls) 14.dp else 18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(if (isTightControls) 6.dp else 10.dp))
                            Column {
                                Text(
                                    text = if (isTightControls) "Volume" else "Media volume",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = if (isTightControls) 11.sp else 13.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (settings.isMuted) "Muted" else "${settings.mediaVolumePercent}%",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = if (isTightControls) 9.sp else 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (settings.isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (settings.isMuted) MaterialTheme.colorScheme.errorContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(if (isTightControls) 26.dp else 32.dp)
                                .clip(RoundedCornerShape(8.dp))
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
                                    modifier = Modifier.size(if (isTightControls) 14.dp else 18.dp)
                                )
                            }
                        }
                    }
                    SlateSlider(
                        value = if (settings.isMuted) 0f else settings.mediaVolumePercent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..100f,
                        enabled = !settings.isMuted,
                        trackHeight = if (isTightControls) 10.dp else SLATE_SLIDER_TRACK_HEIGHT,
                        containerHeight = if (isTightControls) 24.dp else SLATE_SLIDER_CONTAINER_HEIGHT,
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
                    .height(if (isMedium) 40.dp else 46.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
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
                }
            }
        }

        // ── 4. Quick Actions: Settings & Configurable shortcut (plus Theme cycle on compact) ──
        val customAppIcon = when (settings.quickActionIcon) {
            QuickActionIcon.CAR         -> Icons.Default.DirectionsCar
            QuickActionIcon.CAMERA      -> Icons.Default.Videocam
            QuickActionIcon.SPEEDOMETER -> Icons.Default.Speed
            QuickActionIcon.DIAGNOSTICS -> Icons.Default.Build
            QuickActionIcon.POWER       -> Icons.Default.PowerSettingsNew
            QuickActionIcon.SECURITY    -> Icons.Default.Security
            QuickActionIcon.MUSIC       -> Icons.Default.MusicNote
            QuickActionIcon.COMPASS     -> Icons.Default.Navigation
            QuickActionIcon.MOON        -> Icons.Default.Nightlight
        }
        val quickIcon = when (settings.quickActionType) {
            QuickActionType.LAUNCH_APP             -> customAppIcon
            QuickActionType.LAUNCH_CUSTOM_ACTIVITY -> customAppIcon
            QuickActionType.TOGGLE_KEEP_SCREEN_ON  -> Icons.Default.PowerSettingsNew
            QuickActionType.TOGGLE_STEALTH_HUD     -> Icons.Default.Nightlight
            QuickActionType.TOGGLE_AUDIO_RECORDING -> if (status.isRecordingAudio) Icons.Default.Stop else Icons.Default.Mic
        }
        val activityShortName = settings.quickActionActivityName
            .substringAfterLast('/')
            .substringAfterLast('.')
            .trim()
        val recMins = status.audioRecordingSeconds / 60
        val recSecs = status.audioRecordingSeconds % 60
        val recTimeStr = String.format(java.util.Locale.US, "%d:%02d", recMins, recSecs)
        val quickTitle = when (settings.quickActionType) {
            QuickActionType.LAUNCH_APP             -> quickActionAppName.ifBlank { "Quick App" }
            QuickActionType.LAUNCH_CUSTOM_ACTIVITY -> activityShortName.ifBlank { quickActionAppName.ifBlank { "Activity" } }
            QuickActionType.TOGGLE_KEEP_SCREEN_ON  -> "Screen On"
            QuickActionType.TOGGLE_STEALTH_HUD     -> "Stealth HUD"
            QuickActionType.TOGGLE_AUDIO_RECORDING -> if (status.isRecordingAudio) "Stop & Save" else "Record Audio"
        }
        val quickSubtitle = when (settings.quickActionType) {
            QuickActionType.LAUNCH_APP             -> if (settings.quickActionPackage.isNotBlank()) "Open App" else "Tap to set"
            QuickActionType.LAUNCH_CUSTOM_ACTIVITY -> if (settings.quickActionActivityName.isNotBlank() || settings.quickActionPackage.isNotBlank()) {
                quickActionAppName.ifBlank { "Custom Activity" }
            } else {
                "Tap to set"
            }
            QuickActionType.TOGGLE_KEEP_SCREEN_ON  -> if (settings.keepScreenOn) "Always On" else "Auto Sleep"
            QuickActionType.TOGGLE_STEALTH_HUD     -> if (status.isStealthHudActive) "Active" else "Tap to Dim"
            QuickActionType.TOGGLE_AUDIO_RECORDING -> if (status.isRecordingAudio) "REC • $recTimeStr" else "Tap to Record"
        }
        val isQuickActive = when (settings.quickActionType) {
            QuickActionType.LAUNCH_APP             -> settings.quickActionPackage.isNotBlank()
            QuickActionType.LAUNCH_CUSTOM_ACTIVITY -> settings.quickActionActivityName.isNotBlank() || settings.quickActionPackage.isNotBlank()
            QuickActionType.TOGGLE_KEEP_SCREEN_ON  -> settings.keepScreenOn
            QuickActionType.TOGGLE_STEALTH_HUD     -> status.isStealthHudActive
            QuickActionType.TOGGLE_AUDIO_RECORDING -> status.isRecordingAudio
        }
        val isQuickRecording = settings.quickActionType == QuickActionType.TOGGLE_AUDIO_RECORDING && status.isRecordingAudio

        if (isCompact) {
            // Compact Mode: 3 Buttons in Bottom Section (Theme Toggle, Settings, Quick Action)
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
                                ThemeMode.DARK -> ThemeMode.LIGHT
                                ThemeMode.LIGHT -> ThemeMode.AUTO
                            }
                            onThemeModeSelect(nextMode)
                        }
                        .semantics { contentDescription = "Display theme: $themeLabel, tap to cycle between Auto, Dark, and Light" },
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
                    color = when {
                        isQuickRecording -> MaterialTheme.colorScheme.errorContainer
                        isQuickActive && settings.quickActionType != QuickActionType.LAUNCH_APP && settings.quickActionType != QuickActionType.LAUNCH_CUSTOM_ACTIVITY -> {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        }
                        else -> MaterialTheme.colorScheme.surfaceContainer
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
                            tint = when {
                                isQuickRecording -> MaterialTheme.colorScheme.error
                                isQuickActive -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            },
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
            // Standard / Medium Tablet Mode: 2 Action Cards with Subtitle & Chevron
            val actionHeight = if (isMedium) 46.dp else 56.dp
            val actionPad = if (isMedium) 10.dp else 14.dp
            val actionIcon = if (isMedium) 20.dp else 24.dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(actionHeight),
                horizontalArrangement = Arrangement.spacedBy(if (isMedium) 6.dp else 10.dp)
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
                            .padding(horizontal = actionPad),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(actionIcon)
                            )
                            Spacer(modifier = Modifier.width(if (isMedium) 7.dp else 10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Settings",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = if (isMedium) 12.sp else 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Preferences",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = if (isMedium) 9.sp else 11.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(if (isMedium) 11.dp else 14.dp)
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
                    color = when {
                        isQuickRecording -> MaterialTheme.colorScheme.errorContainer
                        isQuickActive && settings.quickActionType != QuickActionType.LAUNCH_APP && settings.quickActionType != QuickActionType.LAUNCH_CUSTOM_ACTIVITY -> {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        }
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = actionPad),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = quickIcon,
                                contentDescription = null,
                                tint = when {
                                    isQuickRecording -> MaterialTheme.colorScheme.error
                                    isQuickActive -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(actionIcon)
                            )
                            Spacer(modifier = Modifier.width(if (isMedium) 7.dp else 10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quickTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = if (isMedium) 12.sp else 14.sp
                                    ),
                                    color = if (isQuickRecording) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = quickSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = if (isMedium) 9.sp else 11.sp,
                                        fontWeight = if (isQuickRecording) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = when {
                                        isQuickRecording -> MaterialTheme.colorScheme.error
                                        isQuickActive -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(if (isMedium) 11.dp else 14.dp)
                        )
                    }
                }
            }
        }

    }
}

// ── Shared: single connectivity tile ─────────────────────────────────────────
private data class ConnectivityTileSpec(
    val icon: ImageVector,
    val label: String,
    val subLabel: String,
    val isActive: Boolean,
    val onClick: () -> Unit,
    val semanticDesc: String
)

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
    stacked: Boolean = false,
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
        if (stacked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 9.sp,
                        lineHeight = 10.sp
                    ),
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
