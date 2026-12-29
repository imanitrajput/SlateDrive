package com.samsara.slatedrive.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import com.samsara.slatedrive.data.model.VehicleMovementState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GpsSpeedManager(private val context: Context) {

    private val tag = "GpsSpeedManager"
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var stoppedJob: Job? = null
    private var wasMoving = false

    private val _movementState = MutableStateFlow(VehicleMovementState.STATIONARY)
    val movementState: StateFlow<VehicleMovementState> = _movementState.asStateFlow()

    private val _speedMps = MutableStateFlow<Float?>(null)
    val speedMps: StateFlow<Float?> = _speedMps.asStateFlow()

    private val _hasLocationFix = MutableStateFlow(false)
    val hasLocationFix: StateFlow<Boolean> = _hasLocationFix.asStateFlow()

    private val _gpsAccuracyMeters = MutableStateFlow<Float?>(null)
    val gpsAccuracyMeters: StateFlow<Float?> = _gpsAccuracyMeters.asStateFlow()

    private val _speedAccuracyMps = MutableStateFlow<Float?>(null)
    val speedAccuracyMps: StateFlow<Float?> = _speedAccuracyMps.asStateFlow()

    private val _lastUpdateElapsedMs = MutableStateFlow<Long?>(null)
    val lastUpdateElapsedMs: StateFlow<Long?> = _lastUpdateElapsedMs.asStateFlow()

    private val _lastLocation = MutableStateFlow<Location?>(null)
    val lastLocation: StateFlow<Location?> = _lastLocation.asStateFlow()

    // Compass Telemetry
    private val _bearingDegrees = MutableStateFlow<Float?>(null)
    val bearingDegrees: StateFlow<Float?> = _bearingDegrees.asStateFlow()

    private val _cardinalHeading = MutableStateFlow("N")
    val cardinalHeading: StateFlow<String> = _cardinalHeading.asStateFlow()

    private val _hasBearing = MutableStateFlow(false)
    val hasBearing: StateFlow<Boolean> = _hasBearing.asStateFlow()

    // Trip Computer Telemetry
    private val _tripDistanceMeters = MutableStateFlow(0f)
    val tripDistanceMeters: StateFlow<Float> = _tripDistanceMeters.asStateFlow()

    private val _tripDurationSeconds = MutableStateFlow(0L)
    val tripDurationSeconds: StateFlow<Long> = _tripDurationSeconds.asStateFlow()

    private val _tripMaxSpeedMps = MutableStateFlow(0f)
    val tripMaxSpeedMps: StateFlow<Float> = _tripMaxSpeedMps.asStateFlow()

    private val _tripAvgSpeedMps = MutableStateFlow(0f)
    val tripAvgSpeedMps: StateFlow<Float> = _tripAvgSpeedMps.asStateFlow()

    private var previousTripLocation: Location? = null
    private var tripStartTimeMs = 0L
    private var isListening = false

    fun resetTrip() {
        _tripDistanceMeters.value = 0f
        _tripDurationSeconds.value = 0L
        _tripMaxSpeedMps.value = 0f
        _tripAvgSpeedMps.value = 0f
        previousTripLocation = _lastLocation.value
        tripStartTimeMs = if (_lastLocation.value != null) System.currentTimeMillis() else 0L
    }

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val nowElapsedMs = SystemClock.elapsedRealtime()
            _hasLocationFix.value = true
            val prev = _lastLocation.value
            _lastLocation.value = location
            _gpsAccuracyMeters.value = if (location.hasAccuracy() && location.accuracy.isFinite() && location.accuracy >= 0f) {
                location.accuracy
            } else {
                null
            }
            _speedAccuracyMps.value = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                location.hasSpeedAccuracy() &&
                location.speedAccuracyMetersPerSecond.isFinite() &&
                location.speedAccuracyMetersPerSecond >= 0f
            ) {
                location.speedAccuracyMetersPerSecond
            } else {
                null
            }

            // Never fabricate zero when speed is unavailable or invalid
            val rawSpeed = if (location.hasSpeed()) location.speed else null
            val currentSpeed = if (rawSpeed != null && rawSpeed.isFinite() && rawSpeed >= 0f) rawSpeed else null
            _speedMps.value = currentSpeed
            if (currentSpeed != null) {
                _lastUpdateElapsedMs.value = nowElapsedMs
            }

            // Update Vehicle Movement State (only on valid speed)
            if (currentSpeed != null) {
                if (currentSpeed >= 1.4f) { // ~5 km/h
                    wasMoving = true
                    stoppedJob?.cancel()
                    stoppedJob = null
                    _movementState.value = VehicleMovementState.MOVING
                } else if (currentSpeed < 0.8f) {
                    if (_movementState.value == VehicleMovementState.MOVING || wasMoving) {
                        _movementState.value = VehicleMovementState.JUST_STOPPED
                        wasMoving = false
                        stoppedJob?.cancel()
                        stoppedJob = scope.launch {
                            delay(30_000L)
                            val latest = _speedMps.value
                            if (latest != null && latest < 0.8f) {
                                _movementState.value = VehicleMovementState.STATIONARY
                            }
                        }
                    }
                }
            }

            // 1. Compass Bearing & Heading
            if (location.hasBearing() && location.bearing.isFinite()) {
                val bearing = ((location.bearing % 360f) + 360f) % 360f
                _bearingDegrees.value = bearing
                _cardinalHeading.value = computeCardinalDirection(bearing)
                _hasBearing.value = true
            }

            // 2. Trip Computer Accumulation
            if (tripStartTimeMs == 0L) {
                tripStartTimeMs = System.currentTimeMillis()
            } else {
                _tripDurationSeconds.value = (System.currentTimeMillis() - tripStartTimeMs) / 1000L
            }

            if (currentSpeed != null && currentSpeed > _tripMaxSpeedMps.value) {
                _tripMaxSpeedMps.value = currentSpeed
            }

            if (previousTripLocation != null && prev != null) {
                val dist = prev.distanceTo(location)
                // Filter out GPS jump noise when standing still (only count if valid speed > 0.3 m/s)
                if (dist in 1.0f..500.0f && (currentSpeed ?: 0f) > 0.3f) {
                    val newTotal = _tripDistanceMeters.value + dist
                    _tripDistanceMeters.value = newTotal
                    val dur = _tripDurationSeconds.value
                    if (dur > 0) {
                        _tripAvgSpeedMps.value = newTotal / dur.toFloat()
                    }
                }
            } else {
                previousTripLocation = location
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

        override fun onProviderEnabled(provider: String) {}

        override fun onProviderDisabled(provider: String) {
            _speedMps.value = null
            _hasLocationFix.value = false
            _gpsAccuracyMeters.value = null
            _speedAccuracyMps.value = null
            _lastUpdateElapsedMs.value = null
            _hasBearing.value = false
            stoppedJob?.cancel()
            _movementState.value = VehicleMovementState.STATIONARY
            wasMoving = false
        }
    }

    private fun computeCardinalDirection(degrees: Float): String {
        return when (degrees) {
            in 337.5f..360f, in 0f..22.5f -> "N"
            in 22.5f..67.5f -> "NE"
            in 67.5f..112.5f -> "E"
            in 112.5f..157.5f -> "SE"
            in 157.5f..202.5f -> "S"
            in 202.5f..247.5f -> "SW"
            in 247.5f..292.5f -> "W"
            in 292.5f..337.5f -> "NW"
            else -> "N"
        }
    }

    fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    fun start(enabled: Boolean) {
        if (!enabled || !hasLocationPermission() || locationManager == null) {
            stop()
            return
        }

        if (isListening) return

        try {
            val provider = when {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                else -> null
            }

            if (provider != null) {
                locationManager.requestLocationUpdates(
                    provider,
                    1000L, // 1 second
                    0.5f,  // 0.5 meter
                    locationListener,
                    Looper.getMainLooper()
                )
                isListening = true
                Log.d(tag, "GPS Speed listener started with provider: $provider")
            } else {
                Log.w(tag, "No location provider enabled for speed tracking")
            }
        } catch (e: SecurityException) {
            Log.w(tag, "Location permission not granted: ${e.message}")
            stop()
        } catch (e: Exception) {
            Log.e(tag, "Failed to start location listener", e)
            stop()
        }
    }

    fun stop() {
        if (isListening) {
            try {
                locationManager?.removeUpdates(locationListener)
                Log.d(tag, "GPS Speed listener stopped")
            } catch (e: Exception) {
                Log.w(tag, "Error removing location updates: ${e.message}")
            }
            isListening = false
        }
        stoppedJob?.cancel()
        _movementState.value = VehicleMovementState.STATIONARY
        wasMoving = false
        _speedMps.value = null
        _hasLocationFix.value = false
        _gpsAccuracyMeters.value = null
        _speedAccuracyMps.value = null
        _lastUpdateElapsedMs.value = null
    }
}
