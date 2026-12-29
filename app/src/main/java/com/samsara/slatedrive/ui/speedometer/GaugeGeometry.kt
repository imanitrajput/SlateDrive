package com.samsara.slatedrive.ui.speedometer

import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SpeedometerTickDensity
import kotlin.math.cos
import kotlin.math.sin

enum class GpsSpeedQuality {
    OFF,
    SEARCHING,
    UNAVAILABLE,
    STALE,
    VALID
}

/**
 * Pure, framework-independent speedometer geometry and validation utilities.
 * Angular convention for Android screen coordinates (+x right, +y down):
 * 270° circular dial starts at 135° (bottom-left) and sweeps clockwise to 405° (bottom-right).
 */
object GaugeGeometry {
    const val DEFAULT_START_ANGLE_DEG = 135f
    const val DEFAULT_SWEEP_ANGLE_DEG = 270f
    const val DEFAULT_STALE_THRESHOLD_MS = 10_000L

    val KMH_SCALE_PRESETS = listOf(120, 160, 180, 200, 240, 300)
    val MPH_SCALE_PRESETS = listOf(80, 100, 120, 140, 160, 200)
    val ALL_VALID_SCALES = (KMH_SCALE_PRESETS + MPH_SCALE_PRESETS).distinct().sorted()

    fun scalePresetsForUnit(unit: SpeedUnit): List<Int> =
        if (unit == SpeedUnit.MPH) MPH_SCALE_PRESETS else KMH_SCALE_PRESETS

    fun clampMaxScale(scale: Int, unit: SpeedUnit = SpeedUnit.KM_H): Int {
        val presets = scalePresetsForUnit(unit)
        return if (scale in ALL_VALID_SCALES) scale else presets.last()
    }

    /**
     * Converts raw m/s to display unit. Returns null if input is missing, NaN/infinite, or negative.
     */
    fun convertSpeedMps(speedMps: Float?, unit: SpeedUnit): Float? {
        if (speedMps == null || !speedMps.isFinite() || speedMps < 0f) return null
        return speedMps * unit.multiplier
    }

    /**
     * Converts km/h to display unit. Returns null if missing, non-finite, or negative.
     */
    fun convertSpeedKmh(speedKmh: Float?, unit: SpeedUnit): Float? {
        if (speedKmh == null || !speedKmh.isFinite() || speedKmh < 0f) return null
        return if (unit == SpeedUnit.MPH) speedKmh * 0.621371f else speedKmh
    }

    /**
     * Clamps needle/arc fraction to [0f, 1f]. Over-max speed pins needle/arc while numeric readout shows actual speed.
     */
    fun clampFraction(displaySpeed: Float?, maxScale: Int): Float {
        if (displaySpeed == null || !displaySpeed.isFinite() || displaySpeed <= 0f || maxScale <= 0) {
            return 0f
        }
        return (displaySpeed / maxScale.toFloat()).coerceIn(0f, 1f)
    }

    fun speedToAngleDeg(
        displaySpeed: Float?,
        maxScale: Int,
        startAngleDeg: Float = DEFAULT_START_ANGLE_DEG,
        sweepAngleDeg: Float = DEFAULT_SWEEP_ANGLE_DEG
    ): Float {
        return startAngleDeg + clampFraction(displaySpeed, maxScale) * sweepAngleDeg
    }

    fun tickAngleDeg(
        tickValue: Float,
        maxScale: Int,
        startAngleDeg: Float = DEFAULT_START_ANGLE_DEG,
        sweepAngleDeg: Float = DEFAULT_SWEEP_ANGLE_DEG
    ): Float {
        if (maxScale <= 0) return startAngleDeg
        val fraction = (tickValue / maxScale.toFloat()).coerceIn(0f, 1f)
        return startAngleDeg + fraction * sweepAngleDeg
    }

    fun pointOnCircle(cx: Float, cy: Float, radius: Float, angleDeg: Float): Pair<Float, Float> {
        val rad = Math.toRadians(angleDeg.toDouble())
        return Pair(
            cx + radius * cos(rad).toFloat(),
            cy + radius * sin(rad).toFloat()
        )
    }

    fun majorStepForScale(maxScale: Int, density: SpeedometerTickDensity): Int {
        val baseStep = when {
            maxScale <= 120 -> 20
            maxScale <= 180 -> 30
            maxScale <= 240 -> 40
            else -> 50
        }
        return when (density) {
            SpeedometerTickDensity.LOW -> baseStep * 2
            SpeedometerTickDensity.STANDARD -> baseStep
            SpeedometerTickDensity.HIGH -> if (baseStep >= 40) baseStep / 2 else baseStep
        }
    }

    fun minorStepForScale(maxScale: Int, density: SpeedometerTickDensity): Int {
        val major = majorStepForScale(maxScale, density)
        return when (density) {
            SpeedometerTickDensity.LOW -> major
            SpeedometerTickDensity.STANDARD -> (major / 2).coerceAtLeast(5)
            SpeedometerTickDensity.HIGH -> (major / 4).coerceAtLeast(5)
        }
    }

    fun isSpeedStale(
        lastUpdateElapsedMs: Long?,
        nowElapsedMs: Long,
        staleThresholdMs: Long = DEFAULT_STALE_THRESHOLD_MS
    ): Boolean {
        if (lastUpdateElapsedMs == null) return true
        val ageMs = nowElapsedMs - lastUpdateElapsedMs
        return ageMs < 0L || ageMs > staleThresholdMs
    }

    fun resolveGpsStatus(
        isGpsEnabled: Boolean,
        hasLocationFix: Boolean,
        speedMps: Float?,
        lastUpdateElapsedMs: Long?,
        nowElapsedMs: Long,
        staleThresholdMs: Long = DEFAULT_STALE_THRESHOLD_MS
    ): GpsSpeedQuality {
        if (!isGpsEnabled) return GpsSpeedQuality.OFF
        if (!hasLocationFix) return GpsSpeedQuality.SEARCHING
        if (speedMps == null || !speedMps.isFinite() || speedMps < 0f) return GpsSpeedQuality.UNAVAILABLE
        if (lastUpdateElapsedMs != null && isSpeedStale(lastUpdateElapsedMs, nowElapsedMs, staleThresholdMs)) {
            return GpsSpeedQuality.STALE
        }
        return GpsSpeedQuality.VALID
    }

    fun formatStatusLabel(quality: GpsSpeedQuality, compact: Boolean = false): String = when (quality) {
        GpsSpeedQuality.VALID -> if (compact) "GPS" else "GPS available"
        GpsSpeedQuality.SEARCHING -> if (compact) "Search" else "Acquiring GPS…"
        GpsSpeedQuality.UNAVAILABLE -> if (compact) "No spd" else "Speed unavailable"
        GpsSpeedQuality.STALE -> if (compact) "Stale" else "Signal stale"
        GpsSpeedQuality.OFF -> if (compact) "Off" else "GPS off"
    }

    fun formatDigitalSpeed(displaySpeed: Float?): String {
        return if (displaySpeed == null || !displaySpeed.isFinite() || displaySpeed < 0f) {
            "--"
        } else {
            displaySpeed.toInt().toString()
        }
    }
}
