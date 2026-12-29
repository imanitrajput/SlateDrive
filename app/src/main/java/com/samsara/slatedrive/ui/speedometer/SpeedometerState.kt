package com.samsara.slatedrive.ui.speedometer

import android.os.SystemClock
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SystemStatus

/**
 * Shared speed model consumed by all 8 speedometer renderers.
 * Internal speed is stored consistently in m/s and km/h; display conversion happens at render time.
 * Preview states set [isPreview] = true and are strictly isolated from live GPS/warnings/adaptive logic.
 */
data class SpeedometerState(
    val speedMps: Float?,
    val speedKmh: Float?,
    val headingDegrees: Float?,
    val cardinalHeading: String,
    val hasBearing: Boolean,
    val gpsAccuracyMeters: Float?,
    val speedAccuracyMps: Float?,
    val isGpsAvailable: Boolean,
    val quality: GpsSpeedQuality,
    val lastUpdateElapsedMs: Long?,
    val isPreview: Boolean = false
) {
    fun displaySpeed(unit: SpeedUnit): Float? = GaugeGeometry.convertSpeedMps(speedMps, unit)
}

fun SystemStatus.toSpeedometerState(
    isGpsEnabled: Boolean,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
): SpeedometerState {
    val quality = GaugeGeometry.resolveGpsStatus(
        isGpsEnabled = isGpsEnabled,
        hasLocationFix = hasGpsLocation,
        speedMps = gpsSpeedMps,
        lastUpdateElapsedMs = lastSpeedUpdateElapsedMs,
        nowElapsedMs = nowElapsedMs
    )
    val validMps = if (quality == GpsSpeedQuality.VALID) gpsSpeedMps else null
    val kmh = validMps?.let { it * SpeedUnit.KM_H.multiplier }
    return SpeedometerState(
        speedMps = validMps,
        speedKmh = kmh,
        headingDegrees = bearingDegrees,
        cardinalHeading = compassHeading,
        hasBearing = hasBearing,
        gpsAccuracyMeters = gpsAccuracyMeters,
        speedAccuracyMps = speedAccuracyMps,
        isGpsAvailable = quality == GpsSpeedQuality.VALID,
        quality = quality,
        lastUpdateElapsedMs = lastSpeedUpdateElapsedMs,
        isPreview = false
    )
}

fun previewSpeedometerState(
    displaySpeed: Float,
    unit: SpeedUnit
): SpeedometerState {
    val clamped = displaySpeed.coerceAtLeast(0f)
    val mps = clamped / unit.multiplier
    val kmh = mps * SpeedUnit.KM_H.multiplier
    return SpeedometerState(
        speedMps = mps,
        speedKmh = kmh,
        headingDegrees = 315f,
        cardinalHeading = "NW",
        hasBearing = true,
        gpsAccuracyMeters = null,
        speedAccuracyMps = null,
        isGpsAvailable = true,
        quality = GpsSpeedQuality.VALID,
        lastUpdateElapsedMs = null,
        isPreview = true
    )
}
