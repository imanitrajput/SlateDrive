package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.WeatherCondition
import com.samsara.slatedrive.data.model.WeatherData

@Composable
fun DrivingCockpitTile(
    status: SystemStatus,
    speedUnit: SpeedUnit = SpeedUnit.KM_H,
    showGpsSpeed: Boolean = true,
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 550,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isCompact) 12.dp else 20.dp,
                    vertical = if (isCompact) 8.dp else 14.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Section 1: Clock & Date
            ClockDateSection(
                time = status.timeFormatted,
                date = status.dateFormatted,
                isCompact = isCompact,
                modifier = Modifier.weight(1.1f)
            )

            // Divider
            VerticalDivider()

            // Section 2: Speedometer
            SpeedometerSection(
                speedMps = status.gpsSpeedMps,
                hasGpsLocation = status.hasGpsLocation,
                speedUnit = speedUnit,
                showGpsSpeed = showGpsSpeed,
                isCompact = isCompact,
                modifier = Modifier.weight(1.0f)
            )

            // Divider
            VerticalDivider()

            // Section 3: Weather
            WeatherSection(
                weather = status.weather,
                isCompact = isCompact,
                modifier = Modifier.weight(1.1f)
            )
        }
    }
}

@Composable
private fun ClockDateSection(
    time: String,
    date: String,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(if (isCompact) 14.dp else 18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(if (isCompact) 42.dp else 54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (isCompact) 22.dp else 28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(if (isCompact) 8.dp else 14.dp))

        Column {
            Text(
                text = time,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isCompact) 24.sp else 36.sp,
                    letterSpacing = (-0.5).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = date,
                    style = if (isCompact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SpeedometerSection(
    speedMps: Float?,
    hasGpsLocation: Boolean,
    speedUnit: SpeedUnit,
    showGpsSpeed: Boolean,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val rawMps = speedMps ?: 0f
    val currentSpeed = (rawMps * speedUnit.multiplier).toInt().coerceAtLeast(0)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(if (isCompact) 14.dp else 18.dp),
            color = if (hasGpsLocation)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            else
                MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(if (isCompact) 42.dp else 54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = "Speedometer",
                    tint = if (hasGpsLocation) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (isCompact) 22.dp else 30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(if (isCompact) 8.dp else 14.dp))

        Column {
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "$currentSpeed",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isCompact) 26.sp else 38.sp,
                        letterSpacing = (-1).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = speedUnit.unitSymbol.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompact) 11.sp else 13.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasGpsLocation) Color(0xFF4CAF50) else Color(0xFFFF9800)
                        )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (hasGpsLocation) "GPS Locked" else if (showGpsSpeed) "GPS Searching" else "Speed Inactive",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isCompact) 11.sp else 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WeatherSection(
    weather: WeatherData,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val weatherIcon = when (weather.condition) {
        WeatherCondition.CLEAR_DAY -> Icons.Default.WbSunny
        WeatherCondition.CLEAR_NIGHT -> Icons.Default.Nightlight
        WeatherCondition.PARTLY_CLOUDY -> Icons.Default.WbCloudy
        WeatherCondition.CLOUDY -> Icons.Default.Cloud
        WeatherCondition.RAIN -> Icons.Default.Grain
        WeatherCondition.SNOW -> Icons.Default.Grain
        WeatherCondition.THUNDERSTORM -> Icons.Default.Thunderstorm
        WeatherCondition.FOG -> Icons.Default.Cloud
    }

    val iconTint = when (weather.condition) {
        WeatherCondition.CLEAR_DAY -> Color(0xFFFFB300)
        WeatherCondition.CLEAR_NIGHT -> Color(0xFF90CAF9)
        WeatherCondition.PARTLY_CLOUDY -> Color(0xFFFFCC80)
        WeatherCondition.RAIN, WeatherCondition.THUNDERSTORM -> Color(0xFF64B5F6)
        else -> MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(if (isCompact) 14.dp else 18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(if (isCompact) 42.dp else 54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = weather.conditionLabel,
                    tint = iconTint,
                    modifier = Modifier.size(if (isCompact) 22.dp else 30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(if (isCompact) 8.dp else 14.dp))

        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${weather.temperature}°",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isCompact) 24.sp else 36.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = weather.unit,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Text(
                text = weather.conditionLabel,
                style = if (isCompact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VerticalDivider() {
    Surface(
        modifier = Modifier
            .height(52.dp)
            .width(1.dp)
            .padding(horizontal = 2.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    ) {}
}
