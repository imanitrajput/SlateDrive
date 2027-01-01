package com.samsara.slatedrive.ui.speedometer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SpeedometerTickDensity
import kotlin.math.min as mathMin

/**
 * Shared render configuration for all 8 speedometer styles.
 */
data class SpeedometerRenderConfig(
    val unit: SpeedUnit = SpeedUnit.KM_H,
    val maxScale: Int = 240,
    val tickDensity: SpeedometerTickDensity = SpeedometerTickDensity.STANDARD,
    val showDigital: Boolean = true,
    val showGpsStatus: Boolean = true,
    val showCompass: Boolean = true,
    val speedWarningEnabled: Boolean = false,
    val speedWarningLimit: Int = 100,
    val vintageWarmAccent: Boolean = false,
    val compact: Boolean = false,
    val largeClusterMode: Boolean = false
)

// Cached tick descriptor to avoid per-frame allocations inside Canvas draw lambdas
private data class DialTick(
    val value: Int,
    val angleDeg: Float,
    val isMajor: Boolean
)

private fun buildDialTicks(maxScale: Int, density: SpeedometerTickDensity): List<DialTick> {
    val majorStep = GaugeGeometry.majorStepForScale(maxScale, density)
    val minorStep = GaugeGeometry.minorStepForScale(maxScale, density)
    val ticks = mutableListOf<DialTick>()
    var v = 0
    while (v <= maxScale) {
        val isMajor = (v % majorStep == 0)
        ticks.add(
            DialTick(
                value = v,
                angleDeg = GaugeGeometry.tickAngleDeg(v.toFloat(), maxScale),
                isMajor = isMajor
            )
        )
        v += minorStep
    }
    if (ticks.lastOrNull()?.value != maxScale) {
        ticks.add(
            DialTick(
                value = maxScale,
                angleDeg = GaugeGeometry.tickAngleDeg(maxScale.toFloat(), maxScale),
                isMajor = true
            )
        )
    }
    return ticks
}

// ── 1. Classic Analogue ──────────────────────────────────────────────────────
@Composable
fun ClassicAnalogueSpeedometer(
    displaySpeed: Float?,
    animatedFraction: Float,
    isOverspeed: Boolean,
    config: SpeedometerRenderConfig,
    modifier: Modifier = Modifier
) {
    val maxScale = GaugeGeometry.clampMaxScale(config.maxScale, config.unit)
    val ticks = remember(maxScale, config.tickDensity) { buildDialTicks(maxScale, config.tickDensity) }
    val textMeasurer = rememberTextMeasurer()

    val primaryColor = if (isOverspeed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val bezelColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    val dialBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f)
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainer

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = d / 2f - 4.dp.toPx()
            if (outerR <= 12f) return@Canvas

            // Dial face & outer bezel
            drawCircle(color = dialBg, radius = outerR, center = center)
            drawCircle(color = bezelColor, radius = outerR, center = center, style = Stroke(width = 2.dp.toPx()))

            val majorLen = (outerR * 0.14f).coerceAtLeast(4f)
            val minorLen = (outerR * 0.08f).coerceAtLeast(2.5f)
            val tickOuterR = outerR - outerR * 0.08f
            val labelR = tickOuterR - majorLen - (outerR * 0.15f)
            val labelFontSp = (outerR * 0.11f / density).coerceIn(7f, 15f).sp

            ticks.forEach { tick ->
                val len = if (tick.isMajor) majorLen else minorLen
                val (x1, y1) = GaugeGeometry.pointOnCircle(center.x, center.y, tickOuterR, tick.angleDeg)
                val (x2, y2) = GaugeGeometry.pointOnCircle(center.x, center.y, tickOuterR - len, tick.angleDeg)
                val isLit = (tick.value / maxScale.toFloat()) <= animatedFraction + 0.001f
                drawLine(
                    color = if (tick.isMajor) (if (isLit) primaryColor else onSurface) else onSurfaceVariant.copy(alpha = 0.6f),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = if (tick.isMajor) 2.2.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
                if (tick.isMajor && outerR >= 44f) {
                    val (lx, ly) = GaugeGeometry.pointOnCircle(center.x, center.y, labelR, tick.angleDeg)
                    val layout = textMeasurer.measure(
                        text = "${tick.value}",
                        style = TextStyle(
                            fontSize = labelFontSp,
                            fontWeight = FontWeight.SemiBold,
                            color = onSurface,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    drawText(layout, topLeft = Offset(lx - layout.size.width / 2f, ly - layout.size.height / 2f))
                }
            }

            // Central rotating needle with slight counterweight
            val needleAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG + animatedFraction * GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG
            val (tx, ty) = GaugeGeometry.pointOnCircle(center.x, center.y, tickOuterR - majorLen * 0.65f, needleAngle)
            val (bx, by) = GaugeGeometry.pointOnCircle(center.x, center.y, outerR * 0.16f, needleAngle + 180f)
            drawLine(
                color = primaryColor,
                start = Offset(bx, by),
                end = Offset(tx, ty),
                strokeWidth = (outerR * 0.045f).coerceIn(2f, 5f),
                cap = StrokeCap.Round
            )

            // Center hub
            drawCircle(color = surfaceBg, radius = (outerR * 0.11f).coerceIn(5f, 14f), center = center)
            drawCircle(color = primaryColor, radius = (outerR * 0.06f).coerceIn(3f, 8f), center = center)
        }

        // Bottom unit & optional digital readout
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (config.compact) 6.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (config.showDigital && !config.compact) {
                Text(
                    text = GaugeGeometry.formatDigitalSpeed(displaySpeed),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isOverspeed) primaryColor else onSurface.copy(alpha = if (displaySpeed != null) 1f else 0.45f)
                )
            }
            Text(
                text = config.unit.unitSymbol,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = if (isOverspeed) primaryColor else onSurfaceVariant
            )
        }
    }
}

// ── 2. Modern Digital (Lightest option, zero dial Canvas) ────────────────────
@Composable
fun ModernDigitalSpeedometer(
    displaySpeed: Float?,
    isOverspeed: Boolean,
    config: SpeedometerRenderConfig,
    modifier: Modifier = Modifier
) {
    val accentColor = if (isOverspeed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val textColor = when {
        isOverspeed -> accentColor
        displaySpeed != null -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    }

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val fontSize = when {
            config.largeClusterMode -> (min(maxWidth, maxHeight).value * 0.50f).coerceIn(64f, 152f).sp
            config.compact -> (min(maxWidth, maxHeight).value * 0.48f).coerceIn(30f, 56f).sp
            else -> (min(maxWidth, maxHeight).value * 0.52f).coerceIn(48f, 92f).sp
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = GaugeGeometry.formatDigitalSpeed(displaySpeed),
                style = TextStyle(
                    fontSize = fontSize,
                    lineHeight = fontSize,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-2).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = config.unit.unitSymbol.uppercase(),
                style = (if (config.compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium).copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                color = accentColor,
                maxLines = 1
            )
        }
    }
}

// ── 3. Hybrid Analogue (Needle + subtle arc + bold central digits) ───────────
@Composable
fun HybridAnalogueSpeedometer(
    displaySpeed: Float?,
    animatedFraction: Float,
    isOverspeed: Boolean,
    config: SpeedometerRenderConfig,
    modifier: Modifier = Modifier
) {
    val maxScale = GaugeGeometry.clampMaxScale(config.maxScale, config.unit)
    val ticks = remember(maxScale, config.tickDensity) { buildDialTicks(maxScale, config.tickDensity) }
    val primaryColor = if (isOverspeed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val tickColor = MaterialTheme.colorScheme.outlineVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val dialDim = min(maxWidth, maxHeight)
        val speedSp = (dialDim.value * if (config.largeClusterMode) 0.34f else 0.31f).coerceIn(22f, 96f).sp
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokePx = (d * 0.045f).coerceIn(4f, 12f)
            val r = (d / 2f) - strokePx - 4.dp.toPx()
            if (r <= 12f) return@Canvas

            val arcTopLeft = Offset(center.x - r, center.y - r)
            val arcSize = Size(r * 2, r * 2)

            drawArc(
                color = trackColor,
                startAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG,
                sweepAngle = GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedFraction > 0f) {
                drawArc(
                    color = primaryColor,
                    startAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG,
                    sweepAngle = animatedFraction * GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Perimeter ticks
            ticks.forEach { tick ->
                val len = if (tick.isMajor) r * 0.11f else r * 0.06f
                val outer = r - strokePx * 0.65f - 2f
                val (x1, y1) = GaugeGeometry.pointOnCircle(center.x, center.y, outer, tick.angleDeg)
                val (x2, y2) = GaugeGeometry.pointOnCircle(center.x, center.y, outer - len, tick.angleDeg)
                val lit = (tick.value / maxScale.toFloat()) <= animatedFraction + 0.001f
                drawLine(
                    color = if (lit) primaryColor else tickColor,
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = if (tick.isMajor) 2.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Short floating perimeter needle pointer so center stays unobstructed for digits
            val needleAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG + animatedFraction * GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG
            val (n1x, n1y) = GaugeGeometry.pointOnCircle(center.x, center.y, r - r * 0.34f, needleAngle)
            val (n2x, n2y) = GaugeGeometry.pointOnCircle(center.x, center.y, r + strokePx * 0.3f, needleAngle)
            drawLine(
                color = primaryColor,
                start = Offset(n1x, n1y),
                end = Offset(n2x, n2y),
                strokeWidth = (strokePx * 0.55f).coerceIn(2.5f, 6f),
                cap = StrokeCap.Round
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (config.showDigital) {
                Text(
                    text = GaugeGeometry.formatDigitalSpeed(displaySpeed),
                    style = TextStyle(
                        fontSize = speedSp,
                        lineHeight = speedSp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1.5).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = when {
                        isOverspeed -> primaryColor
                        displaySpeed != null -> onSurface
                        else -> onSurface.copy(alpha = 0.45f)
                    },
                    maxLines = 1
                )
            }
            Text(
                text = config.unit.unitSymbol,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = (dialDim.value * if (config.showDigital) 0.085f else 0.11f).coerceIn(9f, 18f).sp
                ),
                color = if (isOverspeed) primaryColor else onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

// ── 4. Minimal Arc (Thick rounded Material 3 arc) ────────────────────────────
@Composable
fun MinimalArcSpeedometer(
    displaySpeed: Float?,
    animatedFraction: Float,
    isOverspeed: Boolean,
    config: SpeedometerRenderConfig,
    modifier: Modifier = Modifier
) {
    val primaryColor = if (isOverspeed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val dialDim = min(maxWidth, maxHeight)
        val speedSp = (dialDim.value * if (config.largeClusterMode) 0.34f else 0.32f).coerceIn(22f, 96f).sp
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokePx = (d * 0.095f).coerceIn(8f, 22f)
            val r = (d / 2f) - strokePx / 2f - 4.dp.toPx()
            if (r <= 10f) return@Canvas

            val topLeft = Offset(center.x - r, center.y - r)
            val arcSize = Size(r * 2, r * 2)
            drawArc(
                color = trackColor,
                startAngle = 145f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedFraction > 0f) {
                drawArc(
                    color = primaryColor,
                    startAngle = 145f,
                    sweepAngle = animatedFraction * 250f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = GaugeGeometry.formatDigitalSpeed(displaySpeed),
                style = TextStyle(
                    fontSize = speedSp,
                    lineHeight = speedSp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = when {
                    isOverspeed -> primaryColor
                    displaySpeed != null -> onSurface
                    else -> onSurface.copy(alpha = 0.45f)
                },
                maxLines = 1
            )
            Text(
                text = config.unit.unitSymbol,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = (dialDim.value * 0.085f).coerceIn(9f, 16f).sp,
                    fontWeight = FontWeight.Medium
                ),
                color = if (isOverspeed) primaryColor else onSurfaceVariant
            )
        }
    }
}

// ── 5. Vintage Analogue (Fine ticks, thin bezel, optional warm amber) ────────
@Composable
fun VintageAnalogueSpeedometer(
    displaySpeed: Float?,
    animatedFraction: Float,
    isOverspeed: Boolean,
    config: SpeedometerRenderConfig,
    modifier: Modifier = Modifier
) {
    val maxScale = GaugeGeometry.clampMaxScale(config.maxScale, config.unit)
    val ticks = remember(maxScale, config.tickDensity) { buildDialTicks(maxScale, config.tickDensity) }
    val textMeasurer = rememberTextMeasurer()

    val warmAmber = Color(0xFFFFB74D)
    val accent = when {
        isOverspeed -> MaterialTheme.colorScheme.error
        config.vintageWarmAccent -> warmAmber
        else -> MaterialTheme.colorScheme.primary
    }
    val needleColor = when {
        isOverspeed -> MaterialTheme.colorScheme.error
        config.vintageWarmAccent -> Color(0xFFFF7043)
        else -> MaterialTheme.colorScheme.tertiary
    }
    val ringColor = if (config.vintageWarmAccent) warmAmber.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainer

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = d / 2f - 4.dp.toPx()
            if (outerR <= 12f) return@Canvas

            // Double thin vintage bezel
            drawCircle(color = ringColor, radius = outerR, center = center, style = Stroke(width = 1.5.dp.toPx()))
            drawCircle(color = ringColor.copy(alpha = 0.45f), radius = outerR - 5.dp.toPx(), center = center, style = Stroke(width = 0.8.dp.toPx()))

            val tickOuterR = outerR - 8.dp.toPx()
            val majorLen = outerR * 0.13f
            val minorLen = outerR * 0.075f
            val labelR = tickOuterR - majorLen - outerR * 0.14f
            val labelFontSp = (outerR * 0.105f / density).coerceIn(7f, 14f).sp

            ticks.forEach { tick ->
                val len = if (tick.isMajor) majorLen else minorLen
                val (x1, y1) = GaugeGeometry.pointOnCircle(center.x, center.y, tickOuterR, tick.angleDeg)
                val (x2, y2) = GaugeGeometry.pointOnCircle(center.x, center.y, tickOuterR - len, tick.angleDeg)
                drawLine(
                    color = if (tick.isMajor) accent else onSurfaceVariant.copy(alpha = 0.55f),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = if (tick.isMajor) 1.5.dp.toPx() else 0.8.dp.toPx()
                )
                if (tick.isMajor && outerR >= 44f) {
                    val (lx, ly) = GaugeGeometry.pointOnCircle(center.x, center.y, labelR, tick.angleDeg)
                    val layout = textMeasurer.measure(
                        text = "${tick.value}",
                        style = TextStyle(
                            fontSize = labelFontSp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            color = onSurface,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    drawText(layout, topLeft = Offset(lx - layout.size.width / 2f, ly - layout.size.height / 2f))
                }
            }

            // Fine tapered needle
            val needleAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG + animatedFraction * GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG
            val (tx, ty) = GaugeGeometry.pointOnCircle(center.x, center.y, tickOuterR - majorLen * 0.35f, needleAngle)
            val (bx, by) = GaugeGeometry.pointOnCircle(center.x, center.y, outerR * 0.18f, needleAngle + 180f)
            drawLine(
                color = needleColor,
                start = Offset(bx, by),
                end = Offset(tx, ty),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(color = ringColor, radius = (outerR * 0.09f).coerceIn(4f, 11f), center = center)
            drawCircle(color = surfaceBg, radius = (outerR * 0.045f).coerceIn(2f, 6f), center = center)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (config.compact) 6.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (config.showDigital && !config.compact) {
                Text(
                    text = GaugeGeometry.formatDigitalSpeed(displaySpeed),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = accent
                )
            }
            Text(
                text = config.unit.unitSymbol,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Serif),
                color = onSurfaceVariant
            )
        }
    }
}

// ── 6. Linear (Horizontal segmented bar, ideal for ultrawide displays) ──────
@Composable
fun LinearSpeedometer(
    displaySpeed: Float?,
    animatedFraction: Float,
    isOverspeed: Boolean,
    config: SpeedometerRenderConfig,
    modifier: Modifier = Modifier
) {
    val maxScale = GaugeGeometry.clampMaxScale(config.maxScale, config.unit)
    val primaryColor = if (isOverspeed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val speedSp = (maxHeight.value * if (config.largeClusterMode) 0.42f else 0.40f).coerceIn(26f, 88f).sp
        val barHeight = (maxHeight * 0.14f).coerceIn(8.dp, 20.dp)
        val segments = 20

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row {
                Text(
                    text = GaugeGeometry.formatDigitalSpeed(displaySpeed),
                    style = TextStyle(
                        fontSize = speedSp,
                        lineHeight = speedSp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = when {
                        isOverspeed -> primaryColor
                        displaySpeed != null -> onSurface
                        else -> onSurface.copy(alpha = 0.45f)
                    },
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline()
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = config.unit.unitSymbol,
                    style = (if (config.compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
                        .copy(fontWeight = FontWeight.Bold),
                    color = primaryColor,
                    modifier = Modifier.alignByBaseline()
                )
            }

            Spacer(modifier = Modifier.height(if (config.compact) 6.dp else 10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
            ) {
                val gapPx = 3.dp.toPx()
                val segWidth = (size.width - gapPx * (segments - 1)) / segments
                val activeCount = (animatedFraction * segments).toInt().coerceIn(0, segments)
                val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                for (i in 0 until segments) {
                    val x = i * (segWidth + gapPx)
                    val segFraction = (i + 1) / segments.toFloat()
                    val isWarnZone = config.speedWarningEnabled && (segFraction * maxScale) > config.speedWarningLimit
                    val color = when {
                        i < activeCount && isWarnZone -> Color(0xFFEF4444)
                        i < activeCount -> primaryColor
                        isWarnZone -> Color(0xFFEF4444).copy(alpha = 0.22f)
                        else -> trackColor
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, 0f),
                        size = Size(segWidth, size.height),
                        cornerRadius = radius
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(0, maxScale / 2, maxScale).forEach { mark ->
                    Text(
                        text = "$mark",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                            fontSize = if (config.compact) 9.sp else 11.sp
                        ),
                        color = onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ── 7. Sport (Bold outer dial, dynamic arc, optional user warning region) ────
@Composable
fun SportSpeedometer(
    displaySpeed: Float?,
    animatedFraction: Float,
    isOverspeed: Boolean,
    config: SpeedometerRenderConfig,
    modifier: Modifier = Modifier
) {
    val maxScale = GaugeGeometry.clampMaxScale(config.maxScale, config.unit)
    val ticks = remember(maxScale, config.tickDensity) { buildDialTicks(maxScale, config.tickDensity) }
    val primaryColor = if (isOverspeed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val warnColor = Color(0xFFEF4444)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val dialDim = min(maxWidth, maxHeight)
        val speedSp = (dialDim.value * if (config.largeClusterMode) 0.34f else 0.30f).coerceIn(22f, 92f).sp
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokePx = (d * 0.08f).coerceIn(6f, 18f)
            val r = (d / 2f) - strokePx / 2f - 5.dp.toPx()
            if (r <= 12f) return@Canvas

            val topLeft = Offset(center.x - r, center.y - r)
            val arcSize = Size(r * 2, r * 2)

            // Outer sport ring
            drawArc(
                color = trackColor,
                startAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG,
                sweepAngle = GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
            )

            // Optional user-configured speed warning region (never arbitrary redline)
            if (config.speedWarningEnabled && config.speedWarningLimit in 1 until maxScale) {
                val warnStartFraction = config.speedWarningLimit / maxScale.toFloat()
                val warnStartAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG + warnStartFraction * GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG
                val warnSweep = (1f - warnStartFraction) * GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG
                drawArc(
                    color = warnColor.copy(alpha = 0.45f),
                    startAngle = warnStartAngle,
                    sweepAngle = warnSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                )
            }

            if (animatedFraction > 0f) {
                drawArc(
                    color = primaryColor,
                    startAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG,
                    sweepAngle = animatedFraction * GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                )
            }

            // Bold sport ticks
            ticks.forEach { tick ->
                val len = if (tick.isMajor) r * 0.16f else r * 0.08f
                val outer = r - strokePx / 2f - 2f
                val (x1, y1) = GaugeGeometry.pointOnCircle(center.x, center.y, outer, tick.angleDeg)
                val (x2, y2) = GaugeGeometry.pointOnCircle(center.x, center.y, outer - len, tick.angleDeg)
                val inWarn = config.speedWarningEnabled && tick.value > config.speedWarningLimit
                val lit = (tick.value / maxScale.toFloat()) <= animatedFraction + 0.001f
                drawLine(
                    color = when {
                        inWarn -> warnColor
                        lit -> primaryColor
                        else -> onSurfaceVariant.copy(alpha = 0.55f)
                    },
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = if (tick.isMajor) 2.5.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Butt
                )
            }

            // Sport needle tip
            val needleAngle = GaugeGeometry.DEFAULT_START_ANGLE_DEG + animatedFraction * GaugeGeometry.DEFAULT_SWEEP_ANGLE_DEG
            val (n1x, n1y) = GaugeGeometry.pointOnCircle(center.x, center.y, r - r * 0.38f, needleAngle)
            val (n2x, n2y) = GaugeGeometry.pointOnCircle(center.x, center.y, r + strokePx * 0.35f, needleAngle)
            drawLine(
                color = if (isOverspeed) warnColor else onSurface,
                start = Offset(n1x, n1y),
                end = Offset(n2x, n2y),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = GaugeGeometry.formatDigitalSpeed(displaySpeed),
                style = TextStyle(
                    fontSize = speedSp,
                    lineHeight = speedSp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1.5).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = when {
                    isOverspeed -> warnColor
                    displaySpeed != null -> onSurface
                    else -> onSurface.copy(alpha = 0.45f)
                },
                maxLines = 1
            )
            Text(
                text = config.unit.unitSymbol.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontSize = (dialDim.value * 0.08f).coerceIn(8f, 14f).sp
                ),
                color = primaryColor
            )
        }
    }
}

// ── 8. Segmented Digital (Retro 7-segment vector digits) ─────────────────────
// Segment bits: a=top, b=topRight, c=bottomRight, d=bottom, e=bottomLeft, f=topLeft, g=middle
private fun segmentMaskForChar(ch: Char): Int = when (ch) {
    '0' -> 0b0111111
    '1' -> 0b0000110
    '2' -> 0b1011011
    '3' -> 0b1001111
    '4' -> 0b1100110
    '5' -> 0b1101101
    '6' -> 0b1111101
    '7' -> 0b0000111
    '8' -> 0b1111111
    '9' -> 0b1101111
    '-' -> 0b1000000
    else -> 0b0000000
}

@Composable
fun SegmentedDigitalSpeedometer(
    displaySpeed: Float?,
    isOverspeed: Boolean,
    config: SpeedometerRenderConfig,
    modifier: Modifier = Modifier
) {
    val activeColor = if (isOverspeed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val text = if (displaySpeed == null || !displaySpeed.isFinite() || displaySpeed < 0f) {
        "---"
    } else {
        displaySpeed.toInt().toString().padStart(3, ' ')
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            contentAlignment = Alignment.Center
        ) {
            val digitH = (mathMin(maxHeight.value, maxWidth.value * 0.55f)).coerceIn(36f, 130f).dp
            val digitW = digitH * 0.56f
            val spacing = (digitW * 0.18f).coerceAtLeast(4.dp)
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                text.forEach { ch ->
                    SevenSegmentDigit(
                        mask = segmentMaskForChar(ch),
                        activeColor = activeColor,
                        inactiveColor = inactiveColor,
                        modifier = Modifier
                            .width(digitW)
                            .height(digitH)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = config.unit.unitSymbol.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            ),
            color = if (isOverspeed) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SevenSegmentDigit(
    mask: Int,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val t = (w * 0.18f).coerceAtLeast(2.5f)
        val gap = (t * 0.35f).coerceAtLeast(1f)
        val midY = h / 2f

        fun drawHSeg(y: Float, active: Boolean) {
            path.reset()
            path.moveTo(gap + t * 0.5f, y - t * 0.5f)
            path.lineTo(w - gap - t * 0.5f, y - t * 0.5f)
            path.lineTo(w - gap, y)
            path.lineTo(w - gap - t * 0.5f, y + t * 0.5f)
            path.lineTo(gap + t * 0.5f, y + t * 0.5f)
            path.lineTo(gap, y)
            path.close()
            drawPath(path, if (active) activeColor else inactiveColor)
        }

        fun drawVSeg(x: Float, yStart: Float, yEnd: Float, active: Boolean) {
            path.reset()
            path.moveTo(x, yStart + gap)
            path.lineTo(x + t * 0.5f, yStart + gap + t * 0.5f)
            path.lineTo(x + t * 0.5f, yEnd - gap - t * 0.5f)
            path.lineTo(x, yEnd - gap)
            path.lineTo(x - t * 0.5f, yEnd - gap - t * 0.5f)
            path.lineTo(x - t * 0.5f, yStart + gap + t * 0.5f)
            path.close()
            drawPath(path, if (active) activeColor else inactiveColor)
        }

        val leftX = t * 0.5f
        val rightX = w - t * 0.5f

        drawHSeg(t * 0.5f, (mask and 0b0000001) != 0)              // a
        drawVSeg(rightX, t * 0.5f, midY, (mask and 0b0000010) != 0) // b
        drawVSeg(rightX, midY, h - t * 0.5f, (mask and 0b0000100) != 0) // c
        drawHSeg(h - t * 0.5f, (mask and 0b0001000) != 0)          // d
        drawVSeg(leftX, midY, h - t * 0.5f, (mask and 0b0010000) != 0)  // e
        drawVSeg(leftX, t * 0.5f, midY, (mask and 0b0100000) != 0)  // f
        drawHSeg(midY, (mask and 0b1000000) != 0)                  // g
    }
}
