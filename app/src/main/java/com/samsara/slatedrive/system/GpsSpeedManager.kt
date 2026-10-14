package com.samsara.slatedrive.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GpsSpeedManager(private val context: Context) {

    private val tag = "GpsSpeedManager"
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val _speedMps = MutableStateFlow<Float?>(null)
    val speedMps: StateFlow<Float?> = _speedMps.asStateFlow()

    private val _hasLocationFix = MutableStateFlow(false)
    val hasLocationFix: StateFlow<Boolean> = _hasLocationFix.asStateFlow()

    private val _lastLocation = MutableStateFlow<Location?>(null)
    val lastLocation: StateFlow<Location?> = _lastLocation.asStateFlow()

    private var isListening = false

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            _hasLocationFix.value = true
            _lastLocation.value = location
            if (location.hasSpeed()) {
                _speedMps.value = location.speed.coerceAtLeast(0f)
            } else {
                _speedMps.value = 0f
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

        override fun onProviderEnabled(provider: String) {}

        override fun onProviderDisabled(provider: String) {
            _speedMps.value = null
            _hasLocationFix.value = false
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
        _speedMps.value = null
        _hasLocationFix.value = false
    }
}
