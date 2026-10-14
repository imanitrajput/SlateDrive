package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.preferences.RoadlineSettings

@Composable
fun LeftControlPanel(
    status: SystemStatus,
    settings: RoadlineSettings,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onThemeModeSelect: (ThemeMode) -> Unit,
    onSettingsClick: () -> Unit,
    onCarModeClick: () -> Unit = {},
    onQuickActionClick: () -> Unit = onCarModeClick,
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 550,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(
                start = if (isCompact) 8.dp else 16.dp,
                end = if (isCompact) 4.dp else 8.dp,
                bottom = if (isCompact) 6.dp else 16.dp
            ),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Connectivity Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(if (isCompact) 16.dp else 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(if (isCompact) 6.dp else 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Connectivity",
                        style = (if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium).copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Collapse Connectivity",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
                ) {
                    // Wi-Fi Tile
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isCompact) 44.dp else 64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onWifiClick)
                            .semantics { contentDescription = "Wi-Fi control, opens Wi-Fi settings" },
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isCompact) 6.dp else 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (status.isWifiConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(if (isCompact) 28.dp else 40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Wifi,
                                        contentDescription = null,
                                        tint = if (status.isWifiConnected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(if (isCompact) 16.dp else 22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 10.dp))
                            Column {
                                Text(
                                    text = "Wi-Fi",
                                    style = (if (isCompact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.titleSmall).copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (status.isWifiConnected) status.wifiSsid else "Off",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isCompact) 10.sp else 12.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Bluetooth Tile
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isCompact) 44.dp else 64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onBluetoothClick)
                            .semantics { contentDescription = "Bluetooth control, opens Bluetooth settings" },
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isCompact) 6.dp else 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (status.isBluetoothEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(if (isCompact) 28.dp else 40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Bluetooth,
                                        contentDescription = null,
                                        tint = if (status.isBluetoothEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(if (isCompact) 16.dp else 22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 10.dp))
                            Column {
                                Text(
                                    text = "Bluetooth",
                                    style = (if (isCompact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.titleSmall).copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (status.isBluetoothConnected) "Connected" else if (status.isBluetoothEnabled) "On" else "Off",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isCompact) 10.sp else 12.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Display & Sound Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(if (isCompact) 16.dp else 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(if (isCompact) 6.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Display & Sound",
                        style = (if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium).copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Collapse Display & Sound",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
                    )
                }

                // Sub-section A: Screen Brightness
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(if (isCompact) 26.dp else 36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(if (isCompact) 14.dp else 20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 10.dp))
                            Column {
                                Text(
                                    text = "Screen brightness",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = if (isCompact) 11.sp else 14.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (settings.brightnessMode == BrightnessMode.MANUAL) {
                                    Text(
                                        text = "${(settings.manualBrightness * 100).toInt()}%",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isCompact) 9.sp else 12.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Auto button
                        FilterChip(
                            selected = settings.brightnessMode == BrightnessMode.AUTO,
                            onClick = onToggleAutoBrightness,
                            label = { Text("Auto", style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isCompact) 10.sp else 11.sp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // Brightness Slider
                    Slider(
                        value = if (settings.brightnessMode == BrightnessMode.AUTO) 0.5f else settings.manualBrightness,
                        onValueChange = onBrightnessChange,
                        enabled = settings.brightnessMode == BrightnessMode.MANUAL,
                        valueRange = 0.05f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                            disabledActiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isCompact) 18.dp else 24.dp)
                            .semantics { contentDescription = "Screen brightness slider" }
                    )
                }

                // Sub-section B: Media Volume
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(if (isCompact) 26.dp else 36.dp)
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
                                        modifier = Modifier.size(if (isCompact) 14.dp else 20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 10.dp))
                            Text(
                                text = "Media volume",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = if (isCompact) 11.sp else 14.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (settings.isMuted) "Muted" else "${settings.mediaVolumePercent}%",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = if (isCompact) 11.sp else 14.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // Mute/Unmute IconButton
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (settings.isMuted) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .size(if (isCompact) 26.dp else 36.dp)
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
                                        tint = if (settings.isMuted) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(if (isCompact) 14.dp else 20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Volume Slider
                    Slider(
                        value = if (settings.isMuted) 0f else settings.mediaVolumePercent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isCompact) 18.dp else 24.dp)
                            .semantics { contentDescription = "Media volume slider" }
                    )
                }
            }
        }

        // 3. Theme Selector (Light, Auto, Dark)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(if (isCompact) 12.dp else 16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (isCompact) 2.dp else 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Light
                ThemeSegmentButton(
                    selected = settings.themeMode == ThemeMode.LIGHT,
                    icon = Icons.Default.LightMode,
                    label = "Light",
                    onClick = { onThemeModeSelect(ThemeMode.LIGHT) },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(2.dp))

                // Auto
                ThemeSegmentButton(
                    selected = settings.themeMode == ThemeMode.AUTO,
                    icon = Icons.Default.BrightnessMedium,
                    label = "Auto",
                    onClick = { onThemeModeSelect(ThemeMode.AUTO) },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(2.dp))

                // Dark
                ThemeSegmentButton(
                    selected = settings.themeMode == ThemeMode.DARK,
                    icon = Icons.Default.Nightlight,
                    label = "Dark",
                    onClick = { onThemeModeSelect(ThemeMode.DARK) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Quick Actions: Settings & Car Mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
        ) {
            // Settings Card
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(if (isCompact) 44.dp else 64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onSettingsClick)
                    .semantics { contentDescription = "Open Settings" },
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isCompact) 8.dp else 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(if (isCompact) 18.dp else 24.dp)
                        )
                        Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 10.dp))
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium, fontSize = if (isCompact) 12.sp else 16.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isCompact) 12.dp else 14.dp)
                    )
                }
            }

            // Dynamic Quick Action Card
            val quickIcon = when (settings.quickActionIcon) {
                QuickActionIcon.CAR -> Icons.Default.DirectionsCar
                QuickActionIcon.CAMERA -> Icons.Default.Videocam
                QuickActionIcon.SPEEDOMETER -> Icons.Default.Speed
                QuickActionIcon.DIAGNOSTICS -> Icons.Default.Build
                QuickActionIcon.POWER -> Icons.Default.PowerSettingsNew
                QuickActionIcon.SECURITY -> Icons.Default.Security
                QuickActionIcon.MUSIC -> Icons.Default.MusicNote
            }
            val quickTitle = settings.quickActionLabel.ifBlank { "Quick Action" }
            val quickSubtitle = when (settings.quickActionType) {
                QuickActionType.LAUNCH_APP -> if (settings.quickActionPackage.isNotBlank()) "App" else "Tap to open"
                QuickActionType.TOGGLE_KEEP_SCREEN_ON -> if (settings.keepScreenOn) "Screen Locked" else "Normal"
                QuickActionType.TOGGLE_MUTE -> if (settings.isMuted) "Muted" else "Sound On"
            }
            val isQuickActive = when (settings.quickActionType) {
                QuickActionType.LAUNCH_APP -> settings.quickActionPackage.isNotBlank()
                QuickActionType.TOGGLE_KEEP_SCREEN_ON -> settings.keepScreenOn
                QuickActionType.TOGGLE_MUTE -> settings.isMuted
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(if (isCompact) 44.dp else 64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onQuickActionClick)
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
                        .fillMaxWidth()
                        .padding(horizontal = if (isCompact) 8.dp else 14.dp),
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
                            modifier = Modifier.size(if (isCompact) 16.dp else 22.dp)
                        )
                        Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 10.dp))
                        Column {
                            Text(
                                text = quickTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium, fontSize = if (isCompact) 11.sp else 14.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = quickSubtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isCompact) 9.sp else 12.sp),
                                color = if (isQuickActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isCompact) 12.dp else 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeSegmentButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$label theme option, ${if (selected) "selected" else "not selected"}" },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
