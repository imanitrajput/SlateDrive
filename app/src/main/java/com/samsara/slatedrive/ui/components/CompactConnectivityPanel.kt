package com.samsara.slatedrive.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material.icons.filled.SignalCellularOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material.icons.filled.WifiTetheringOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.system.SystemStatusMonitor
import kotlinx.coroutines.delay

enum class ConnectivityToggleState {
    ACTIVE,
    INACTIVE,
    UNAVAILABLE,
    PENDING
}

data class CompactConnectivityItem(
    val id: String,
    val label: String,
    val statusText: String,
    val detailText: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val state: ConnectivityToggleState,
    val onTap: () -> Unit,
    val onLongPress: () -> Unit,
    val accessibilityLabel: String
)

/**
 * Compact connectivity control strip with expressive active/inactive/unavailable/pending states,
 * long-press shortcut to Android settings, and an expandable details section.
 *
 * Touch targets remain >= 48dp; when width is constrained, items wrap to 2 rows instead of shrinking.
 */
@Composable
fun CompactConnectivityPanel(
    status: SystemStatus,
    settings: RoadlineSettings,
    isCompact: Boolean,
    isMedium: Boolean,
    reducedAnimations: Boolean = false,
    onWifiClick: () -> Unit,
    onWifiSettingsClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onBluetoothSettingsClick: () -> Unit,
    onBluetoothInfoClick: () -> Unit,
    onHotspotClick: () -> Unit,
    onHotspotSettingsClick: () -> Unit,
    onMobileDataClick: () -> Unit,
    onMobileDataSettingsClick: () -> Unit,
    onPerformHaptic: () -> Unit,
    initiallyExpanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    var pendingId by remember { mutableStateOf<String?>(null) }

    // Clear pending indicator if system state changes or after a short safety timeout
    LaunchedEffect(
        pendingId,
        status.isWifiConnected,
        status.isWifiEnabled,
        status.isBluetoothEnabled,
        status.isBluetoothConnected,
        status.isHotspotEnabled,
        status.isMobileDataEnabled
    ) {
        if (pendingId != null) {
            delay(250L)
            pendingId = null
        }
    }

    LaunchedEffect(pendingId) {
        if (pendingId != null) {
            delay(2500L)
            pendingId = null
        }
    }

    val btDeviceName = remember(status.isBluetoothConnected, status.isBluetoothPermissionGranted) {
        if (status.isBluetoothConnected && status.isBluetoothPermissionGranted) {
            SystemStatusMonitor.getConnectedBluetoothDeviceName(context)
        } else {
            null
        }
    }

    val items = buildList {
        if (settings.showWifiTile) {
            val isWifiOn = status.isWifiConnected || status.isWifiEnabled
            val state = when {
                !status.isWifiAvailable -> ConnectivityToggleState.UNAVAILABLE
                pendingId == "wifi" -> ConnectivityToggleState.PENDING
                isWifiOn -> ConnectivityToggleState.ACTIVE
                else -> ConnectivityToggleState.INACTIVE
            }
            val detail = when {
                !status.isWifiAvailable -> "Hardware unavailable"
                status.isWifiConnected -> status.wifiSsid.ifBlank { "Connected" }
                status.isWifiEnabled -> "On • Not connected"
                else -> "Off • Tap to open Wi-Fi"
            }
            add(
                CompactConnectivityItem(
                    id = "wifi",
                    label = "Wi-Fi",
                    statusText = when (state) {
                        ConnectivityToggleState.ACTIVE -> if (status.isWifiConnected) "Connected" else "On"
                        ConnectivityToggleState.UNAVAILABLE -> "N/A"
                        ConnectivityToggleState.PENDING -> "Wait…"
                        ConnectivityToggleState.INACTIVE -> "Off"
                    },
                    detailText = detail,
                    activeIcon = Icons.Default.Wifi,
                    inactiveIcon = Icons.Default.WifiOff,
                    state = state,
                    onTap = {
                        onPerformHaptic()
                        if (status.isWifiAvailable) {
                            onWifiClick()
                        } else {
                            onWifiSettingsClick()
                        }
                    },
                    onLongPress = {
                        onPerformHaptic()
                        onWifiSettingsClick()
                    },
                    accessibilityLabel = "Wi-Fi: $detail. Tap to open Wi-Fi panel, hold for settings."
                )
            )
        }

        if (settings.showBluetoothTile) {
            val btUnavailable = !status.isBluetoothAvailable
            val state = when {
                btUnavailable -> ConnectivityToggleState.UNAVAILABLE
                pendingId == "bt" -> ConnectivityToggleState.PENDING
                status.isBluetoothEnabled -> ConnectivityToggleState.ACTIVE
                else -> ConnectivityToggleState.INACTIVE
            }
            val detail = when {
                btUnavailable -> "Hardware unavailable"
                !status.isBluetoothPermissionGranted -> "Permission needed • Hold for settings"
                status.isBluetoothConnected -> btDeviceName ?: "Connected (Audio)"
                status.isBluetoothEnabled -> "On • Not connected"
                else -> "Off"
            }
            add(
                CompactConnectivityItem(
                    id = "bt",
                    label = "BT",
                    statusText = when {
                        btUnavailable -> "N/A"
                        !status.isBluetoothPermissionGranted -> "Perm"
                        pendingId == "bt" -> "Wait…"
                        status.isBluetoothConnected -> "Paired"
                        status.isBluetoothEnabled -> "On"
                        else -> "Off"
                    },
                    detailText = detail,
                    activeIcon = Icons.Default.Bluetooth,
                    inactiveIcon = Icons.Default.BluetoothDisabled,
                    state = state,
                    onTap = {
                        onPerformHaptic()
                        if (btUnavailable || !status.isBluetoothPermissionGranted) {
                            onBluetoothSettingsClick()
                        } else if (status.isBluetoothConnected) {
                            onBluetoothInfoClick()
                        } else {
                            pendingId = "bt"
                            onBluetoothClick()
                        }
                    },
                    onLongPress = {
                        onPerformHaptic()
                        onBluetoothSettingsClick()
                    },
                    accessibilityLabel = "Bluetooth: $detail. Tap to toggle or inspect, hold for settings."
                )
            )
        }

        if (settings.showHotspotTile) {
            val state = when {
                !status.isHotspotAvailable -> ConnectivityToggleState.UNAVAILABLE
                pendingId == "hotspot" -> ConnectivityToggleState.PENDING
                status.isHotspotEnabled -> ConnectivityToggleState.ACTIVE
                else -> ConnectivityToggleState.INACTIVE
            }
            val detail = when {
                !status.isHotspotAvailable -> "Not supported on this device"
                status.isHotspotEnabled -> "Hotspot active"
                else -> "Off • Opens hotspot settings if restricted"
            }
            add(
                CompactConnectivityItem(
                    id = "hotspot",
                    label = "Hotspot",
                    statusText = when (state) {
                        ConnectivityToggleState.ACTIVE -> "On"
                        ConnectivityToggleState.UNAVAILABLE -> "N/A"
                        ConnectivityToggleState.PENDING -> "Wait…"
                        ConnectivityToggleState.INACTIVE -> "Off"
                    },
                    detailText = detail,
                    activeIcon = Icons.Default.WifiTethering,
                    inactiveIcon = Icons.Default.WifiTetheringOff,
                    state = state,
                    onTap = {
                        onPerformHaptic()
                        if (status.isHotspotAvailable) {
                            pendingId = "hotspot"
                            onHotspotClick()
                        } else {
                            onHotspotSettingsClick()
                        }
                    },
                    onLongPress = {
                        onPerformHaptic()
                        onHotspotSettingsClick()
                    },
                    accessibilityLabel = "Hotspot: $detail. Tap to toggle or open settings, hold for settings."
                )
            )
        }

        if (settings.showMobileDataTile) {
            val state = when {
                !status.isMobileDataAvailable -> ConnectivityToggleState.UNAVAILABLE
                pendingId == "data" -> ConnectivityToggleState.PENDING
                status.isMobileDataEnabled -> ConnectivityToggleState.ACTIVE
                else -> ConnectivityToggleState.INACTIVE
            }
            val detail = when {
                !status.isMobileDataAvailable -> "No cellular modem"
                status.isMobileDataEnabled -> "Enabled"
                else -> "Off • Opens network settings if restricted"
            }
            add(
                CompactConnectivityItem(
                    id = "data",
                    label = "Data",
                    statusText = when (state) {
                        ConnectivityToggleState.ACTIVE -> "On"
                        ConnectivityToggleState.UNAVAILABLE -> "N/A"
                        ConnectivityToggleState.PENDING -> "Wait…"
                        ConnectivityToggleState.INACTIVE -> "Off"
                    },
                    detailText = detail,
                    activeIcon = Icons.Default.NetworkCell,
                    inactiveIcon = Icons.Default.SignalCellularOff,
                    state = state,
                    onTap = {
                        onPerformHaptic()
                        if (status.isMobileDataAvailable) {
                            pendingId = "data"
                            onMobileDataClick()
                        } else {
                            onMobileDataSettingsClick()
                        }
                    },
                    onLongPress = {
                        onPerformHaptic()
                        onMobileDataSettingsClick()
                    },
                    accessibilityLabel = "Mobile Data: $detail. Tap to toggle or open settings, hold for settings."
                )
            )
        }
    }

    if (items.isEmpty()) return

    val cardRadius = if (isCompact || isMedium) 16.dp else 20.dp
    val pad = when {
        isCompact -> 8.dp
        isMedium -> 10.dp
        else -> 12.dp
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cardRadius),
        border = com.samsara.slatedrive.theme.amoledCardBorder(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp)
        ) {
            // Header row with expand/collapse chevron
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        onPerformHaptic()
                        isExpanded = !isExpanded
                    }
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .semantics {
                        contentDescription = if (isExpanded) "Collapse connectivity details" else "Expand connectivity details"
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Connectivity",
                    style = (if (isCompact || isMedium) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall)
                        .copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Dynamic bento grid matching main dashboard:
            // 4 -> 2x2, 3 -> 1/2 (first wide), 2 -> 1x2, 1 -> 1x1
            val gap = 6.dp
            val rows = when (items.size) {
                4 -> listOf(items.subList(0, 2), items.subList(2, 4))
                3 -> listOf(listOf(items[0]), items.subList(1, 3))
                2 -> listOf(items)
                else -> listOf(items)
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        rowItems.forEach { item ->
                            ExpressiveConnectivityChip(
                                item = item,
                                isCompact = isCompact,
                                reducedAnimations = reducedAnimations,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Expandable details section (no background scans; surfaces already-known state + quick shortcuts)
            val showDetails: @Composable () -> Unit = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        thickness = 1.dp
                    )
                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onPerformHaptic()
                                    item.onLongPress()
                                }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (item.state == ConnectivityToggleState.ACTIVE) item.activeIcon else item.inactiveIcon,
                                    contentDescription = null,
                                    tint = if (item.state == ConnectivityToggleState.ACTIVE) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = item.detailText,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Open ${item.label} settings",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = "Hold any tile to open Android settings",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }

            if (reducedAnimations) {
                if (isExpanded) showDetails()
            } else {
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(animationSpec = tween(180)),
                    exit = shrinkVertically(animationSpec = tween(150))
                ) {
                    showDetails()
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpressiveConnectivityChip(
    item: CompactConnectivityItem,
    isCompact: Boolean,
    reducedAnimations: Boolean,
    modifier: Modifier = Modifier
) {
    val isActive = item.state == ConnectivityToggleState.ACTIVE
    val isUnavailable = item.state == ConnectivityToggleState.UNAVAILABLE
    val isPending = item.state == ConnectivityToggleState.PENDING

    val targetRadius = if (isActive) 20.dp else 12.dp
    val targetBg = when (item.state) {
        ConnectivityToggleState.ACTIVE -> MaterialTheme.colorScheme.primaryContainer
        ConnectivityToggleState.PENDING -> MaterialTheme.colorScheme.secondaryContainer
        ConnectivityToggleState.UNAVAILABLE -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
        ConnectivityToggleState.INACTIVE -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val targetFg = when (item.state) {
        ConnectivityToggleState.ACTIVE -> MaterialTheme.colorScheme.onPrimaryContainer
        ConnectivityToggleState.PENDING -> MaterialTheme.colorScheme.onSecondaryContainer
        ConnectivityToggleState.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        ConnectivityToggleState.INACTIVE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val radius = if (reducedAnimations) targetRadius else animateDpAsState(
        targetValue = targetRadius,
        animationSpec = tween(180),
        label = "connRadius"
    ).value
    val bgColor = if (reducedAnimations) targetBg else animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(180),
        label = "connBg"
    ).value
    val fgColor = if (reducedAnimations) targetFg else animateColorAsState(
        targetValue = targetFg,
        animationSpec = tween(180),
        label = "connFg"
    ).value

    val shape = RoundedCornerShape(radius)

    Surface(
        modifier = modifier
            .heightIn(min = if (isCompact) 48.dp else 56.dp)
            .clip(shape)
            .alpha(if (isUnavailable) 0.72f else 1f)
            .combinedClickable(
                role = Role.Button,
                onClick = item.onTap,
                onLongClick = item.onLongPress
            )
            .semantics {
                contentDescription = item.accessibilityLabel
                selected = isActive
                stateDescription = item.statusText
            },
        color = bgColor,
        shape = shape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = if (isCompact) 6.dp else 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(20.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isPending) {
                    CircularProgressIndicator(
                        color = fgColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (isActive) item.activeIcon else item.inactiveIcon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp
                ),
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
