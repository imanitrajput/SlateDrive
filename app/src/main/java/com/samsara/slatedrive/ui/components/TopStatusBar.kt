package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SystemStatus

@Composable
fun TopStatusBar(
    status: SystemStatus,
    showGpsSpeed: Boolean = false,
    speedUnit: SpeedUnit = SpeedUnit.KM_H,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Right: Status Icons (Wi-Fi, Bluetooth, Battery)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Wi-Fi
            Icon(
                imageVector = if (status.isWifiConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                contentDescription = if (status.isWifiConnected) "Wi-Fi Connected (${status.wifiSsid})" else "Wi-Fi Disconnected",
                tint = if (status.isWifiConnected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )

            // Bluetooth
            val btIcon = when {
                status.isBluetoothConnected -> Icons.Default.BluetoothConnected
                status.isBluetoothEnabled -> Icons.Default.Bluetooth
                else -> Icons.Default.BluetoothDisabled
            }
            Icon(
                imageVector = btIcon,
                contentDescription = if (status.isBluetoothConnected) "Bluetooth Connected" else if (status.isBluetoothEnabled) "Bluetooth On" else "Bluetooth Off",
                tint = if (status.isBluetoothEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )

            // Battery
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (status.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                    contentDescription = if (status.isCharging) "Charging at ${status.batteryPercent}%" else "Battery ${status.batteryPercent}%",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${status.batteryPercent}%",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
