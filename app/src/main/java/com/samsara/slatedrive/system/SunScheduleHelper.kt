package com.samsara.slatedrive.system

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Offline astronomical sunrise/sunset calculator for automatic day/night theme switching
 * on vehicle head units that lack ambient light sensors or system dark-mode schedules.
 * Falls back to 07:00–19:00 local time when no GPS coordinates are available.
 */
object SunScheduleHelper {

    fun isNightTime(
        latitude: Double?,
        longitude: Double?,
        calendar: Calendar = Calendar.getInstance()
    ): Boolean {
        val currentMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        val (sunriseMin, sunsetMin) = if (latitude != null && longitude != null) {
            calculateSunriseSunsetMinutes(latitude, longitude, calendar) ?: (420 to 1140)
        } else {
            420 to 1140 // 07:00 to 19:00 fallback
        }
        return currentMinutes < sunriseMin || currentMinutes >= sunsetMin
    }

    /**
     * Returns Pair(sunriseMinutesFromMidnight, sunsetMinutesFromMidnight) in local time,
     * or null for polar day/night edge cases.
     */
    internal fun calculateSunriseSunsetMinutes(
        latitude: Double,
        longitude: Double,
        calendar: Calendar = Calendar.getInstance()
    ): Pair<Int, Int>? {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val tzOffsetHours = calendar.timeZone.getOffset(calendar.timeInMillis) / 3_600_000.0

        val sunriseUtcHours = computeSolarEventUtcHours(dayOfYear, latitude, longitude, isSunrise = true)
            ?: return null
        val sunsetUtcHours = computeSolarEventUtcHours(dayOfYear, latitude, longitude, isSunrise = false)
            ?: return null

        val sunriseLocal = ((sunriseUtcHours + tzOffsetHours) % 24.0 + 24.0) % 24.0
        val sunsetLocal = ((sunsetUtcHours + tzOffsetHours) % 24.0 + 24.0) % 24.0

        return (sunriseLocal * 60.0).toInt().coerceIn(0, 1439) to
            (sunsetLocal * 60.0).toInt().coerceIn(0, 1439)
    }

    private fun computeSolarEventUtcHours(
        dayOfYear: Int,
        latitude: Double,
        longitude: Double,
        isSunrise: Boolean
    ): Double? {
        val zenith = 90.8333 // official sunrise/sunset
        val lngHour = longitude / 15.0
        val t = dayOfYear + ((if (isSunrise) 6.0 else 18.0) - lngHour) / 24.0

        val meanAnomaly = (0.9856 * t) - 3.289
        var sunLong = meanAnomaly +
            (1.916 * sin(Math.toRadians(meanAnomaly))) +
            (0.020 * sin(Math.toRadians(2 * meanAnomaly))) + 282.634
        sunLong = ((sunLong % 360.0) + 360.0) % 360.0

        var rightAsc = Math.toDegrees(kotlin.math.atan(0.91764 * tan(Math.toRadians(sunLong))))
        rightAsc = ((rightAsc % 360.0) + 360.0) % 360.0
        val lQuadrant = floor(sunLong / 90.0) * 90.0
        val raQuadrant = floor(rightAsc / 90.0) * 90.0
        rightAsc = (rightAsc + (lQuadrant - raQuadrant)) / 15.0

        val sinDec = 0.39782 * sin(Math.toRadians(sunLong))
        val cosDec = cos(kotlin.math.asin(sinDec))

        val cosH = (cos(Math.toRadians(zenith)) - (sinDec * sin(Math.toRadians(latitude)))) /
            (cosDec * cos(Math.toRadians(latitude)))
        if (cosH > 1.0 || cosH < -1.0) return null

        val h = if (isSunrise) {
            (360.0 - Math.toDegrees(acos(cosH))) / 15.0
        } else {
            Math.toDegrees(acos(cosH)) / 15.0
        }

        val localMeanTime = h + rightAsc - (0.06571 * t) - 6.622
        return ((localMeanTime - lngHour) % 24.0 + 24.0) % 24.0
    }
}
