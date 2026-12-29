package com.samsara.slatedrive.ui.speedometer

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.SpeedometerStyle

/**
 * Unified renderer host for all 8 speedometer styles.
 * - Consumes a single [SpeedometerState].
 * - Smoothly interpolates needle/arc fraction only when smoothing is enabled and reduced animations / low-perf mode are off.
 * - Numeric readout updates immediately with tabular digits; displays `--` when speed is unavailable.
 */
@Composable
fun SpeedometerHost(
    style: SpeedometerStyle,
    state: SpeedometerState,
    config: SpeedometerRenderConfig,
    smoothingEnabled: Boolean = true,
    reducedAnimations: Boolean = false,
    showStatusFooter: Boolean = false,
    modifier: Modifier = Modifier
) {
    val maxScale = GaugeGeometry.clampMaxScale(config.maxScale, config.unit)
    val displaySpeed = state.displaySpeed(config.unit)
    val targetFraction = GaugeGeometry.clampFraction(displaySpeed, maxScale)

    val animatedFraction = if (smoothingEnabled && !reducedAnimations) {
        animateFloatAsState(
            targetValue = targetFraction,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
            label = "speedFraction"
        ).value
    } else {
        targetFraction
    }

    val isOverspeed = !state.isPreview &&
        config.speedWarningEnabled &&
        displaySpeed != null &&
        displaySpeed > config.speedWarningLimit

    val a11yText = if (displaySpeed != null) {
        "${displaySpeed.toInt()} ${config.unit.unitSymbol}, ${style.displayName}"
    } else {
        "Speed unavailable, ${GaugeGeometry.formatStatusLabel(state.quality)}"
    }

    Column(
        modifier = modifier.semantics { contentDescription = a11yText },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when (style) {
                SpeedometerStyle.CLASSIC_ANALOGUE -> ClassicAnalogueSpeedometer(
                    displaySpeed = displaySpeed,
                    animatedFraction = animatedFraction,
                    isOverspeed = isOverspeed,
                    config = config,
                    modifier = Modifier.fillMaxSize()
                )
                SpeedometerStyle.DIGITAL -> ModernDigitalSpeedometer(
                    displaySpeed = displaySpeed,
                    isOverspeed = isOverspeed,
                    config = config,
                    modifier = Modifier.fillMaxSize()
                )
                SpeedometerStyle.HYBRID_ANALOGUE -> HybridAnalogueSpeedometer(
                    displaySpeed = displaySpeed,
                    animatedFraction = animatedFraction,
                    isOverspeed = isOverspeed,
                    config = config,
                    modifier = Modifier.fillMaxSize()
                )
                SpeedometerStyle.MINIMAL_ARC -> MinimalArcSpeedometer(
                    displaySpeed = displaySpeed,
                    animatedFraction = animatedFraction,
                    isOverspeed = isOverspeed,
                    config = config,
                    modifier = Modifier.fillMaxSize()
                )
                SpeedometerStyle.VINTAGE_ANALOGUE -> VintageAnalogueSpeedometer(
                    displaySpeed = displaySpeed,
                    animatedFraction = animatedFraction,
                    isOverspeed = isOverspeed,
                    config = config,
                    modifier = Modifier.fillMaxSize()
                )
                SpeedometerStyle.LINEAR -> LinearSpeedometer(
                    displaySpeed = displaySpeed,
                    animatedFraction = animatedFraction,
                    isOverspeed = isOverspeed,
                    config = config,
                    modifier = Modifier.fillMaxSize()
                )
                SpeedometerStyle.SPORT -> SportSpeedometer(
                    displaySpeed = displaySpeed,
                    animatedFraction = animatedFraction,
                    isOverspeed = isOverspeed,
                    config = config,
                    modifier = Modifier.fillMaxSize()
                )
                SpeedometerStyle.SEGMENTED_DIGITAL -> SegmentedDigitalSpeedometer(
                    displaySpeed = displaySpeed,
                    isOverspeed = isOverspeed,
                    config = config,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (showStatusFooter && (config.showGpsStatus || config.showCompass)) {
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (config.showGpsStatus) {
                    val dotColor = when (state.quality) {
                        GpsSpeedQuality.VALID -> Color(0xFF4CAF50)
                        GpsSpeedQuality.SEARCHING -> Color(0xFFFFB74D)
                        GpsSpeedQuality.STALE -> Color(0xFFFF9800)
                        GpsSpeedQuality.UNAVAILABLE, GpsSpeedQuality.OFF -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = GaugeGeometry.formatStatusLabel(state.quality, compact = config.compact),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (config.compact) 10.sp else 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                if (config.showCompass && state.hasBearing && state.headingDegrees != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = "Heading",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(10.dp)
                                    .rotate(state.headingDegrees)
                            )
                            Text(
                                text = "${state.cardinalHeading} ${state.headingDegrees.toInt()}°",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                    fontSize = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
