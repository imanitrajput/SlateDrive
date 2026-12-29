package com.samsara.slatedrive.data.model

import android.graphics.Bitmap
import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable? = null,
    val isSystemApp: Boolean = false
)

data class MediaPlaybackState(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val packageName: String = "",
    val appName: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val artwork: Bitmap? = null,
    val isAvailable: Boolean = false,
    val hasNotificationPermission: Boolean = false
)

enum class WeatherCondition {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    RAIN,
    SNOW,
    THUNDERSTORM,
    FOG
}

data class WeatherData(
    val temperature: Int = 22,
    val minTemperature: Int? = null,
    val maxTemperature: Int? = null,
    val unit: String = "°C",
    val precipitationProbability: Int? = null,
    val condition: WeatherCondition = WeatherCondition.CLEAR_DAY,
    val conditionLabel: String = "Clear skies",
    val locationName: String = "Local Area",
    val isLive: Boolean = false
)

data class SystemStatus(
    val timeFormatted: String = "10:24",
    val amPmFormatted: String = "AM",
    val dateFormatted: String = "Thursday, 15 Oct",
    val isWifiConnected: Boolean = false,
    val isWifiEnabled: Boolean = false,
    val isWifiAvailable: Boolean = true,
    val wifiSsid: String = "Disconnected",
    val isBluetoothEnabled: Boolean = false,
    val isBluetoothConnected: Boolean = false,
    val isBluetoothAvailable: Boolean = true,
    val isBluetoothPermissionGranted: Boolean = true,
    val isHotspotEnabled: Boolean = false,
    val isHotspotAvailable: Boolean = true,
    val isMobileDataEnabled: Boolean = false,
    val isMobileDataAvailable: Boolean = true,
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val gpsSpeedMps: Float? = null,
    val hasGpsLocation: Boolean = false,
    val gpsAccuracyMeters: Float? = null,
    val speedAccuracyMps: Float? = null,
    val lastSpeedUpdateElapsedMs: Long? = null,
    val compassHeading: String = "N",
    val bearingDegrees: Float? = null,
    val hasBearing: Boolean = false,
    val tripDistanceMeters: Float = 0f,
    val tripDurationSeconds: Long = 0L,
    val tripMaxSpeedMps: Float = 0f,
    val tripAvgSpeedMps: Float = 0f,
    val isStealthHudActive: Boolean = false,
    val isRecordingAudio: Boolean = false,
    val audioRecordingSeconds: Long = 0L,
    val weather: WeatherData = WeatherData(),
    val navigation: NavigationGuidance = NavigationGuidance(),
    val navigationJourney: com.samsara.slatedrive.system.NavigationJourneyState = com.samsara.slatedrive.system.NavigationJourneyState(),
    val movementState: VehicleMovementState = VehicleMovementState.STATIONARY
)

enum class VehicleMovementState {
    STATIONARY,
    MOVING,
    JUST_STOPPED
}

enum class ManeuverType {
    STRAIGHT,
    DEPART,
    TURN_LEFT,
    TURN_RIGHT,
    SLIGHT_LEFT,
    SLIGHT_RIGHT,
    SHARP_LEFT,
    SHARP_RIGHT,
    U_TURN,
    FORK_LEFT,
    FORK_RIGHT,
    MERGE_LEFT,
    MERGE_RIGHT,
    RAMP_LEFT,
    RAMP_RIGHT,
    END_OF_ROAD_LEFT,
    END_OF_ROAD_RIGHT,
    ROUNDABOUT,
    ROUNDABOUT_LEFT,
    ROUNDABOUT_RIGHT,
    ROUNDABOUT_STRAIGHT,
    ROUNDABOUT_SLIGHT_LEFT,
    ROUNDABOUT_SLIGHT_RIGHT,
    ROUNDABOUT_SHARP_LEFT,
    ROUNDABOUT_SHARP_RIGHT,
    DESTINATION,
    DESTINATION_LEFT,
    DESTINATION_RIGHT,
    UNKNOWN
}

data class NavigationGuidance(
    val isActive: Boolean = false,
    val packageName: String = "",
    val appName: String = "",
    val title: String = "",
    val instruction: String = "",
    val subText: String = "",
    val maneuverType: ManeuverType = ManeuverType.UNKNOWN,
    val contentIntent: android.app.PendingIntent? = null
)


