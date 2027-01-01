package com.samsara.slatedrive.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SpeedometerStyle
import com.samsara.slatedrive.data.model.SpeedometerTickDensity
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.ui.speedometer.GaugeGeometry
import com.samsara.slatedrive.ui.speedometer.GpsSpeedQuality
import com.samsara.slatedrive.ui.speedometer.SpeedometerHost
import com.samsara.slatedrive.ui.speedometer.SpeedometerRenderConfig
import com.samsara.slatedrive.ui.speedometer.toSpeedometerState
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Standalone Speedometer Tile with dual Digital & Analog readouts,
 * Digital Compass heading/bearing badge, and Trip Computer inspection.
 */
@Composable
fun SpeedometerTile(
    status: SystemStatus,
    speedUnit: SpeedUnit = SpeedUnit.KM_H,
    showGpsSpeed: Boolean = true,
    maxScale: Int = 240,
    speedWarningEnabled: Boolean = false,
    speedWarningLimit: Int = 100,
    speedometerStyle: SpeedometerStyle = SpeedometerStyle.HYBRID_ANALOGUE,
    tickDensity: SpeedometerTickDensity = SpeedometerTickDensity.STANDARD,
    showDigital: Boolean = true,
    showGpsStatusBadge: Boolean = true,
    showCompassBadge: Boolean = true,
    smoothingEnabled: Boolean = true,
    vintageWarmAccent: Boolean = false,
    reducedAnimations: Boolean = false,
    largeClusterMode: Boolean = false,
    onResetTrip: () -> Unit = {},
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 470,
    modifier: Modifier = Modifier
) {
    val speedState = status.toSpeedometerState(isGpsEnabled = showGpsSpeed)
    val displaySpeed = speedState.displaySpeed(speedUnit)
    val speedText = GaugeGeometry.formatDigitalSpeed(displaySpeed)
    val hasLock = speedState.quality == GpsSpeedQuality.VALID
    val isOverspeed = speedWarningEnabled && displaySpeed != null && displaySpeed > speedWarningLimit
    val speedAlertColor = MaterialTheme.colorScheme.error
    val resolvedMaxScale = GaugeGeometry.clampMaxScale(maxScale, speedUnit)
    var showTripDialog by remember { mutableStateOf(false) }

    if (showTripDialog) {
        val distStr = formatTripDistance(status.tripDistanceMeters, speedUnit)
        val durStr = formatTripDuration(status.tripDurationSeconds)
        val maxSpeedUnit = (status.tripMaxSpeedMps * speedUnit.multiplier).toInt()
        val avgSpeedUnit = (status.tripAvgSpeedMps * speedUnit.multiplier).toInt()

        AlertDialog(
            onDismissRequest = { showTripDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Trip Computer")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Distance", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(distStr, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Driving Time", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(durStr, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Max Speed", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$maxSpeedUnit ${speedUnit.unitSymbol}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Avg Speed", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$avgSpeedUnit ${speedUnit.unitSymbol}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetTrip()
                        showTripDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset Trip")
                }
            },
            dismissButton = {
                FilledTonalButton(onClick = { showTripDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .clickable { showTripDialog = true }
            .semantics { contentDescription = "Speedometer tile. Tap to open Trip Computer" },
        shape = RoundedCornerShape(24.dp),
        border = com.samsara.slatedrive.theme.amoledCardBorder(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        if (isCompact) {
            // Compact Mode: Text-only Speedometer Readout (Zero gauge canvas, pure text)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header row: Label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SPEED",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Center: Big digital speed number + unit
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.clickable { showTripDialog = true }
                ) {
                    Text(
                        text = speedText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 44.sp,
                            letterSpacing = (-2).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = when {
                            isOverspeed -> speedAlertColor
                            hasLock -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                        }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = speedUnit.unitSymbol.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = if (isOverspeed) speedAlertColor else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                // Footer row: GPS status and Compass heading as pure text
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = GaugeGeometry.formatStatusLabel(speedState.quality, compact = true),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (hasLock) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (showCompassBadge && status.hasBearing && status.bearingDegrees != null && status.compassHeading.isNotBlank()) {
                        Text(
                            text = "${status.compassHeading} ${status.bearingDegrees.toInt()}°",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Self-sizing Tablet / Driving / Cluster Mode powered by shared SpeedometerHost (8 styles)
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val tileW = maxWidth
                val tileH = maxHeight
                val isTight = tileH < 185.dp || tileW < 340.dp
                val pad = if (largeClusterMode) 16.dp else if (isTight) 10.dp else 14.dp
                val renderConfig = SpeedometerRenderConfig(
                    unit = speedUnit,
                    maxScale = resolvedMaxScale,
                    tickDensity = tickDensity,
                    showDigital = showDigital,
                    showGpsStatus = showGpsStatusBadge,
                    showCompass = showCompassBadge,
                    speedWarningEnabled = speedWarningEnabled,
                    speedWarningLimit = speedWarningLimit,
                    vintageWarmAccent = vintageWarmAccent,
                    compact = isTight && !largeClusterMode,
                    largeClusterMode = largeClusterMode
                )

                val useSideBySideHybrid = !largeClusterMode &&
                    speedometerStyle == SpeedometerStyle.HYBRID_ANALOGUE &&
                    tileW >= 290.dp &&
                    tileH >= 120.dp &&
                    tileW >= tileH * 1.25f

                if (useSideBySideHybrid) {
                    val speedFont = when {
                        tileH < 140.dp -> 34.sp
                        isTight -> 44.sp
                        else -> 56.sp
                    }
                    val unitFont = if (isTight) 12.sp else 15.sp
                    val headerIconBox = if (isTight) 30.dp else 40.dp
                    val headerIconSize = if (isTight) 17.dp else 22.dp

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pad),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(if (isTight) 10.dp else 14.dp),
                                    color = if (hasLock) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier.size(headerIconBox)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (hasLock) Icons.Default.Speed else Icons.Default.GpsOff,
                                            contentDescription = null,
                                            tint = if (hasLock) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(headerIconSize)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(if (isTight) 7.dp else 10.dp))
                                Text(
                                    text = "Speed",
                                    style = (if (isTight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium)
                                        .copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showTripDialog = true }
                            ) {
                                Text(
                                    text = speedText,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = speedFont,
                                        lineHeight = speedFont,
                                        letterSpacing = (-2).sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = when {
                                        isOverspeed -> speedAlertColor
                                        hasLock -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                    },
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = speedUnit.unitSymbol.uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = unitFont
                                    ),
                                    color = if (isOverspeed) speedAlertColor else MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    modifier = Modifier.padding(bottom = if (isTight) 4.dp else 8.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (isTight) 5.dp else 8.dp)
                            ) {
                                if (showGpsStatusBadge) {
                                    val dotColor = when (speedState.quality) {
                                        GpsSpeedQuality.VALID -> Color(0xFF4CAF50)
                                        GpsSpeedQuality.SEARCHING -> Color(0xFFFFB74D)
                                        GpsSpeedQuality.STALE -> Color(0xFFFF9800)
                                        GpsSpeedQuality.UNAVAILABLE, GpsSpeedQuality.OFF -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (isTight) 6.dp else 8.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                        Text(
                                            text = GaugeGeometry.formatStatusLabel(speedState.quality, compact = isTight),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = if (isTight) 10.sp else 12.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }

                                if (showCompassBadge && status.hasBearing && status.bearingDegrees != null && status.compassHeading.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = if (isTight) 5.dp else 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Navigation,
                                                contentDescription = "Bearing",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .size(if (isTight) 9.dp else 11.dp)
                                                    .rotate(status.bearingDegrees)
                                            )
                                            Text(
                                                text = "${status.compassHeading} ${status.bearingDegrees.toInt()}°",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = if (isTight) 10.sp else 11.sp,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = if (isTight) 8.dp else 10.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            thickness = 1.dp
                        )

                        Box(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            SpeedometerHost(
                                style = SpeedometerStyle.HYBRID_ANALOGUE,
                                state = speedState,
                                config = renderConfig.copy(showDigital = false),
                                smoothingEnabled = smoothingEnabled,
                                reducedAnimations = reducedAnimations,
                                showStatusFooter = false,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .aspectRatio(1f)
                            )
                        }
                    }
                } else {
                    SpeedometerHost(
                        style = speedometerStyle,
                        state = speedState,
                        config = renderConfig,
                        smoothingEnabled = smoothingEnabled,
                        reducedAnimations = reducedAnimations,
                        showStatusFooter = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pad)
                    )
                }
            }
        }
    }
}

/**
 * Material Design 3 Analog Speedometer Gauge.
 * Scale: 0 to 240 (automatically displaying MPH or KM/H).
 * Renders an animated needle, active speed arc, MD3 ticks, numbers, and unit label.
 */
@Composable
private fun AnalogSpeedometerGauge(
    currentSpeed: Int,
    speedUnit: SpeedUnit,
    maxScale: Int = 240,
    isOverspeed: Boolean = false,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val maxSpeed = maxScale.toFloat()

    // Smooth needle animation (0 to maxScale)
    val animatedSpeed by animateFloatAsState(
        targetValue = currentSpeed.toFloat().coerceIn(0f, maxSpeed),
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "SpeedNeedleAnimation"
    )

    // MD3 Color Tokens
    val primaryColor = if (isOverspeed) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
    val trackBackgroundColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val tickOutlineColor = MaterialTheme.colorScheme.outlineVariant
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceContainerColor = MaterialTheme.colorScheme.surfaceContainer

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokeWidthPx = (if (isCompact) 6.dp else 9.dp).toPx()
            val radius = (canvasSize / 2f) - strokeWidthPx - (if (isCompact) 12.dp else 16.dp).toPx()

            val startAngle = 135f
            val totalSweepAngle = 270f

            // 1. Inactive background track arc (270 degrees)
            drawArc(
                color = trackBackgroundColor,
                startAngle = startAngle,
                sweepAngle = totalSweepAngle,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )

            // 2. Active speed sweep arc
            val activeSweep = (animatedSpeed / maxSpeed).coerceIn(0f, 1f) * totalSweepAngle
            if (activeSweep > 0f) {
                drawArc(
                    color = primaryColor,
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            }

            // 3. Ticks and Numerical markings (0 to maxScale)
            val majorTickLength = (if (isCompact) 7.dp else 10.dp).toPx()
            val minorTickLength = (if (isCompact) 4.dp else 6.dp).toPx()

            for (v in 0..maxScale step 20) {
                val isMajor = (v % 40 == 0)
                val tickFraction = v / maxSpeed
                val tickAngleDeg = startAngle + tickFraction * totalSweepAngle
                val tickRad = Math.toRadians(tickAngleDeg.toDouble())

                val tickLen = if (isMajor) majorTickLength else minorTickLength
                val innerR = radius - (strokeWidthPx / 2f) - 2f
                val outerR = innerR - tickLen

                val startX = center.x + innerR * cos(tickRad).toFloat()
                val startY = center.y + innerR * sin(tickRad).toFloat()
                val endX = center.x + outerR * cos(tickRad).toFloat()
                val endY = center.y + outerR * sin(tickRad).toFloat()

                val tickColor = if (v <= animatedSpeed) primaryColor else tickOutlineColor
                val tickStroke = if (isMajor) (if (isCompact) 1.5.dp else 2.dp).toPx() else 1.dp.toPx()

                drawLine(
                    color = tickColor,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = tickStroke,
                    cap = StrokeCap.Round
                )

                // Numerical labels on major ticks (0, 40, 80, 120, 160, 200, 240)
                if (isMajor) {
                    val textRadius = outerR - (if (isCompact) 8.dp else 12.dp).toPx()
                    val textX = center.x + textRadius * cos(tickRad).toFloat()
                    val textY = center.y + textRadius * sin(tickRad).toFloat()

                    val textLayout = textMeasurer.measure(
                        text = "$v",
                        style = TextStyle(
                            fontSize = if (isCompact) 8.sp else 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurfaceVariantColor
                        )
                    )

                    drawText(
                        textLayoutResult = textLayout,
                        topLeft = Offset(
                            textX - textLayout.size.width / 2f,
                            textY - textLayout.size.height / 2f
                        )
                    )
                }
            }

            // 4. Analog Needle (MD3 dynamic pointer)
            val needleFraction = (animatedSpeed / maxSpeed).coerceIn(0f, 1f)
            val needleAngleDeg = startAngle + needleFraction * totalSweepAngle
            val needleRad = Math.toRadians(needleAngleDeg.toDouble())

            val needleLength = radius - strokeWidthPx - 4f
            val needleTip = Offset(
                center.x + needleLength * cos(needleRad).toFloat(),
                center.y + needleLength * sin(needleRad).toFloat()
            )

            // Needle pointer line
            drawLine(
                color = primaryColor,
                start = center,
                end = needleTip,
                strokeWidth = (if (isCompact) 2.5.dp else 3.5.dp).toPx(),
                cap = StrokeCap.Round
            )

            // Center pivot outer ring
            drawCircle(
                color = surfaceContainerColor,
                radius = (if (isCompact) 8.dp else 11.dp).toPx(),
                center = center
            )
            // Center pivot inner cap
            drawCircle(
                color = primaryColor,
                radius = (if (isCompact) 4.5.dp else 6.5.dp).toPx(),
                center = center
            )
        }

        // 5. Dial Center Unit Label (MD3 badge at bottom center of dial)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (isCompact) 4.dp else 8.dp)
        ) {
            Text(
                text = speedUnit.unitSymbol.uppercase(),
                style = (if (isCompact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium)
                    .copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                color = if (isOverspeed) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
            )
        }
    }
}

fun formatTripDistance(meters: Float, unit: SpeedUnit): String {
    val km = meters / 1000f
    return if (unit == SpeedUnit.MPH) {
        val miles = km * 0.621371f
        String.format(Locale.US, "%.1f mi", miles)
    } else {
        String.format(Locale.US, "%.1f km", km)
    }
}

fun formatTripDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, secs)
    }
}
