package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.DashboardSecondaryTileMode
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.WeatherCondition
import com.samsara.slatedrive.data.model.WeatherData

/**
 * Weather + Date/Time Tile.
 * Layout: Weather on the LEFT side, Digital Clock & Date on the RIGHT side.
 * Both spaces are horizontally and vertically centered with high glanceability and zero emojis.
 */
@Composable
fun WeatherDateTile(
    status: SystemStatus,
    secondaryTileMode: DashboardSecondaryTileMode = DashboardSecondaryTileMode.WEATHER_CLOCK,
    speedUnit: SpeedUnit = SpeedUnit.KM_H,
    onResetTrip: () -> Unit = {},
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 470,
    modifier: Modifier = Modifier
) {
    val (weatherIcon, iconTint) = weatherIconAndTintFor(status.weather)

    Card(
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(24.dp),
        border = com.samsara.slatedrive.theme.amoledCardBorder(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        if (secondaryTileMode == DashboardSecondaryTileMode.CLOCK_ONLY) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTight = isCompact || maxHeight < 170.dp
                val clockSize = when {
                    isCompact -> 46.sp
                    isTight -> 44.sp
                    else -> 64.sp
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isTight) 12.dp else 18.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = status.timeFormatted,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = clockSize,
                                lineHeight = clockSize,
                                letterSpacing = (-2).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        if (status.amPmFormatted.isNotBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                modifier = Modifier.padding(bottom = if (isTight) 6.dp else 10.dp)
                            ) {
                                Text(
                                    text = status.amPmFormatted,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(if (isTight) 4.dp else 8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (isTight) 15.dp else 19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = status.dateFormatted,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (isTight) 13.sp else 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else if (secondaryTileMode == DashboardSecondaryTileMode.TRIP_CLOCK) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTight = isCompact || maxHeight < 185.dp || maxWidth < 340.dp
                val clockFont = if (isTight) 32.sp else 46.sp
                val distStr = formatTripDistance(status.tripDistanceMeters, speedUnit)
                val durStr = formatTripDuration(status.tripDurationSeconds)
                val maxSpd = (status.tripMaxSpeedMps * speedUnit.multiplier).toInt()
                val avgSpd = (status.tripAvgSpeedMps * speedUnit.multiplier).toInt()

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isTight) 10.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Compact 2x2 Trip Computer
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .clickable(onClick = onResetTrip),
                        verticalArrangement = Arrangement.spacedBy(if (isTight) 4.dp else 8.dp, Alignment.CenterVertically)
                    ) {
                        Text(
                            text = "TRIP • TAP TO RESET",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (isTight) 8.sp else 9.sp,
                                letterSpacing = 0.6.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MiniTripStat("Dist", distStr, isTight, Modifier.weight(1f))
                            MiniTripStat("Time", durStr, isTight, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MiniTripStat("Avg", "$avgSpd ${speedUnit.unitSymbol}", isTight, Modifier.weight(1f))
                            MiniTripStat("Max", "$maxSpd ${speedUnit.unitSymbol}", isTight, Modifier.weight(1f))
                        }
                    }

                    VerticalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = if (isTight) 8.dp else 12.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        thickness = 1.dp
                    )

                    // Right: Clock & Date
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center) {
                            Text(
                                text = status.timeFormatted,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = clockFont,
                                    lineHeight = clockFont,
                                    letterSpacing = (-1.5).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            if (status.amPmFormatted.isNotBlank()) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = status.amPmFormatted,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = if (isTight) 10.sp else 11.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = if (isTight) 4.dp else 8.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = status.dateFormatted,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (isTight) 10.sp else 13.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else if (isCompact) {
            // Compact Mode: Text-only Weather and Time/Date (No icon containers, pure text)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Weather (Pure Text)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${status.weather.temperature}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 36.sp,
                                letterSpacing = (-1).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = status.weather.unit,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }

                    Text(
                        text = status.weather.conditionLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )

                    if (status.weather.maxTemperature != null && status.weather.minTemperature != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "H:${status.weather.maxTemperature}° L:${status.weather.minTemperature}°",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Subtle Divider
                VerticalDivider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                    thickness = 1.dp
                )

                // Right: Clock & Date (Pure Text)
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = status.timeFormatted,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 38.sp,
                                letterSpacing = (-1.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )

                        if (status.amPmFormatted.isNotBlank()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = status.amPmFormatted,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = status.dateFormatted,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Self-sizing Tablet Mode: adapts gracefully to medium (8.7") and large tablets
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTight = maxHeight < 185.dp || maxWidth < 340.dp
                val pad = if (isTight) 10.dp else 16.dp
                val iconBox = if (isTight) 34.dp else 50.dp
                val iconSize = if (isTight) 20.dp else 28.dp
                val tempFont = when {
                    maxHeight < 140.dp -> 26.sp
                    isTight -> 32.sp
                    else -> 44.sp
                }
                val unitFont = if (isTight) 12.sp else 16.sp
                val clockFont = when {
                    maxHeight < 140.dp -> 28.sp
                    isTight -> 34.sp
                    else -> 48.sp
                }
                val dateFont = if (isTight) 11.sp else 14.sp

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(pad),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Area: Weather
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(if (isTight) 12.dp else 16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(iconBox)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = weatherIcon,
                                    contentDescription = status.weather.conditionLabel,
                                    tint = iconTint,
                                    modifier = Modifier.size(iconSize)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(if (isTight) 4.dp else 8.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${status.weather.temperature}",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = tempFont,
                                    lineHeight = tempFont,
                                    letterSpacing = (-1).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = status.weather.unit,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = unitFont
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                modifier = Modifier.padding(bottom = if (isTight) 3.dp else 7.dp)
                            )
                        }

                        Text(
                            text = status.weather.conditionLabel,
                            style = (if (isTight) MaterialTheme.typography.labelSmall else MaterialTheme.typography.titleSmall)
                                .copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )

                        if (status.weather.maxTemperature != null && status.weather.minTemperature != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "H:${status.weather.maxTemperature}°  L:${status.weather.minTemperature}°",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (isTight) 10.sp else 12.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                val rainProb = status.weather.precipitationProbability ?: 0
                                if (rainProb > 0 && !isTight) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.WaterDrop,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "$rainProb%",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Divider
                    VerticalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = if (isTight) 8.dp else 14.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        thickness = 1.dp
                    )

                    // Right Area: Clock & Date
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = status.timeFormatted,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = clockFont,
                                    lineHeight = clockFont,
                                    letterSpacing = (-1.5).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )

                            if (status.amPmFormatted.isNotBlank()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                    modifier = Modifier.padding(bottom = if (isTight) 4.dp else 8.dp)
                                ) {
                                    Text(
                                        text = status.amPmFormatted,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = if (isTight) 10.sp else 12.sp,
                                            letterSpacing = 0.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(if (isTight) 4.dp else 8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(if (isTight) 13.dp else 17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = status.dateFormatted,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = dateFont
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Helper ────────────────────────────────────────────────────────────────────

@Composable
private fun MiniTripStat(
    label: String,
    value: String,
    isTight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.padding(horizontal = if (isTight) 6.dp else 8.dp, vertical = if (isTight) 3.dp else 5.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isTight) 9.sp else 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isTight) 11.sp else 13.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun weatherIconAndTintFor(weather: WeatherData): Pair<ImageVector, Color> {
    val icon = when (weather.condition) {
        WeatherCondition.CLEAR_DAY     -> Icons.Default.WbSunny
        WeatherCondition.CLEAR_NIGHT   -> Icons.Default.Nightlight
        WeatherCondition.PARTLY_CLOUDY -> Icons.Default.WbCloudy
        WeatherCondition.CLOUDY        -> Icons.Default.Cloud
        WeatherCondition.RAIN          -> Icons.Default.WaterDrop
        WeatherCondition.SNOW          -> Icons.Default.AcUnit
        WeatherCondition.THUNDERSTORM  -> Icons.Default.Thunderstorm
        WeatherCondition.FOG           -> Icons.Default.Cloud
    }
    val tint = when (weather.condition) {
        WeatherCondition.CLEAR_DAY     -> Color(0xFFFFB300)
        WeatherCondition.CLEAR_NIGHT   -> Color(0xFF90CAF9)
        WeatherCondition.PARTLY_CLOUDY -> Color(0xFFFFCC80)
        WeatherCondition.RAIN, WeatherCondition.THUNDERSTORM -> Color(0xFF64B5F6)
        WeatherCondition.SNOW          -> Color(0xFFE0F7FA)
        else -> Color(0xFF90A4AE)
    }
    return icon to tint
}
