package com.samsara.slatedrive.system

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import com.samsara.slatedrive.data.model.SystemStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SystemStatusMonitor(private val context: Context) {

    private val tag = "SystemStatusMonitor"

    private val _systemStatus = MutableStateFlow(SystemStatus())
    val systemStatus: StateFlow<SystemStatus> = _systemStatus.asStateFlow()

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager

    private var timeReceiver: BroadcastReceiver? = null
    private var batteryReceiver: BroadcastReceiver? = null
    private var bluetoothReceiver: BroadcastReceiver? = null
    private var hotspotReceiver: BroadcastReceiver? = null
    private var volumeReceiver: BroadcastReceiver? = null
    private var powerReceiver: BroadcastReceiver? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var volumeObserver: ContentObserver? = null
    private var mobileDataObserver: ContentObserver? = null

    var onVolumeChanged: ((percent: Int, isMuted: Boolean) -> Unit)? = null
    var onPowerConnected: (() -> Unit)? = null
    var onPowerDisconnected: (() -> Unit)? = null

    private var is24HourClock: Boolean = false

    fun set24HourClock(enabled: Boolean) {
        if (is24HourClock != enabled) {
            is24HourClock = enabled
            updateTime()
        }
    }

    fun start() {
        updateTime()
        updateBattery(null)
        updateWifi()
        updateBluetooth()
        updateVolume()
        updateHotspot()
        updateMobileData()

        // 1. Time Receiver (Fired once every minute by system - zero wakeups!)
        timeReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                updateTime()
            }
        }
        val timeFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        context.registerReceiver(timeReceiver, timeFilter)

        // 2. Battery & Power Receiver
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                updateBattery(intent)
            }
        }
        val batteryFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val initialBattery = context.registerReceiver(batteryReceiver, batteryFilter)
        updateBattery(initialBattery)

        powerReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_POWER_CONNECTED -> {
                        updateBattery(null)
                        onPowerConnected?.invoke()
                    }
                    Intent.ACTION_POWER_DISCONNECTED -> {
                        updateBattery(null)
                        onPowerDisconnected?.invoke()
                    }
                }
            }
        }
        val powerFilter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        context.registerReceiver(powerReceiver, powerFilter)

        // 3. Bluetooth State Receiver
        bluetoothReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                updateBluetooth()
            }
        }
        val btFilter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
        }
        try {
            context.registerReceiver(bluetoothReceiver, btFilter)
        } catch (e: Exception) {
            Log.w(tag, "Could not register bluetooth receiver: ${e.message}")
        }

        // 4. Wi-Fi & Cellular Network Callback
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    updateWifi()
                    updateMobileData()
                }

                override fun onLost(network: Network) {
                    updateWifi()
                    updateMobileData()
                }

                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    updateWifi()
                    updateMobileData()
                }
            }
            networkCallback?.let { connectivityManager?.registerNetworkCallback(request, it) }
        } catch (e: Exception) {
            Log.w(tag, "Could not register network callback: ${e.message}")
        }

        // 5. Hotspot State Broadcast Receiver
        hotspotReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                updateHotspot(intent)
            }
        }
        val hotspotFilter = IntentFilter("android.net.wifi.WIFI_AP_STATE_CHANGED")
        try {
            context.registerReceiver(hotspotReceiver, hotspotFilter)
        } catch (e: Exception) {
            Log.w(tag, "Could not register hotspot receiver: ${e.message}")
        }

        // 6. Mobile Data Content Observer
        try {
            mobileDataObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    updateMobileData()
                }
            }
            mobileDataObserver?.let {
                context.contentResolver.registerContentObserver(
                    Settings.Global.getUriFor("mobile_data"),
                    false,
                    it
                )
            }
        } catch (e: Exception) {
            Log.w(tag, "Could not register mobile data observer: ${e.message}")
        }

        // 7. Volume Broadcast Receiver & Observer
        volumeReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                updateVolume()
            }
        }
        val volumeFilter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        try {
            context.registerReceiver(volumeReceiver, volumeFilter)
        } catch (e: Exception) {
            Log.w(tag, "Could not register volume receiver: ${e.message}")
        }

        try {
            volumeObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    updateVolume()
                }
            }
            volumeObserver?.let {
                context.contentResolver.registerContentObserver(
                    Settings.System.CONTENT_URI,
                    true,
                    it
                )
            }
        } catch (e: Exception) {
            Log.w(tag, "Could not register volume observer: ${e.message}")
        }
    }

    fun stop() {
        timeReceiver?.let {
            try { context.unregisterReceiver(it) } catch (ignored: Exception) {}
            timeReceiver = null
        }
        batteryReceiver?.let {
            try { context.unregisterReceiver(it) } catch (ignored: Exception) {}
            batteryReceiver = null
        }
        bluetoothReceiver?.let {
            try { context.unregisterReceiver(it) } catch (ignored: Exception) {}
            bluetoothReceiver = null
        }
        hotspotReceiver?.let {
            try { context.unregisterReceiver(it) } catch (ignored: Exception) {}
            hotspotReceiver = null
        }
        volumeReceiver?.let {
            try { context.unregisterReceiver(it) } catch (ignored: Exception) {}
            volumeReceiver = null
        }
        powerReceiver?.let {
            try { context.unregisterReceiver(it) } catch (ignored: Exception) {}
            powerReceiver = null
        }
        networkCallback?.let {
            try { connectivityManager?.unregisterNetworkCallback(it) } catch (ignored: Exception) {}
            networkCallback = null
        }
        volumeObserver?.let {
            try { context.contentResolver.unregisterContentObserver(it) } catch (ignored: Exception) {}
            volumeObserver = null
        }
        mobileDataObserver?.let {
            try { context.contentResolver.unregisterContentObserver(it) } catch (ignored: Exception) {}
            mobileDataObserver = null
        }
    }

    fun getConnectedBluetoothDeviceName(): String? = getConnectedBluetoothDeviceName(context)

    companion object {
        fun getConnectedBluetoothDeviceName(context: Context): String? {
            val hasBtPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.BLUETOOTH_CONNECT
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            } else {
                true
            }

            if (hasBtPermission) {
                try {
                    val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                    val adapter = btManager?.adapter
                    if (adapter != null && adapter.isEnabled) {
                        val bonded = adapter.bondedDevices
                        return bonded.firstOrNull()?.name
                    }
                } catch (ignored: Exception) {}
            }
            return null
        }
    }

    fun updateTime() {
        val now = Date()
        val timePattern = if (is24HourClock) "HH:mm" else "hh:mm"
        val timeFormat = SimpleDateFormat(timePattern, Locale.getDefault())
        val timeStr = timeFormat.format(now)

        val amPmStr = if (is24HourClock) "" else {
            SimpleDateFormat("a", Locale.getDefault()).format(now).uppercase()
        }

        // Date: DD MM format with full day name eg Thursday
        val dateFormat = SimpleDateFormat("EEEE, dd MMM", Locale.getDefault())
        val dateStr = dateFormat.format(now)

        _systemStatus.value = _systemStatus.value.copy(
            timeFormatted = timeStr,
            amPmFormatted = amPmStr,
            dateFormatted = dateStr
        )
    }

    private fun updateBattery(intent: Intent?) {
        val batteryIntent = intent ?: context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (batteryIntent != null) {
            val level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val status = batteryIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

            val percent = if (level >= 0 && scale > 0) {
                ((level.toFloat() / scale.toFloat()) * 100).toInt().coerceIn(0, 100)
            } else {
                100
            }

            _systemStatus.value = _systemStatus.value.copy(
                batteryPercent = percent,
                isCharging = isCharging
            )
        }
    }

    fun updateWifi() {
        var isConnected = false
        var isEnabled = false
        val isAvailable = wifiManager != null
        var ssid = "Disconnected"

        try {
            isEnabled = wifiManager?.isWifiEnabled == true
            val activeNetwork = connectivityManager?.activeNetwork
            val capabilities = connectivityManager?.getNetworkCapabilities(activeNetwork)
            if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                isConnected = true
                isEnabled = true
                @Suppress("DEPRECATION")
                val info = wifiManager?.connectionInfo
                val rawSsid = info?.ssid?.replace("\"", "") ?: ""
                ssid = if (rawSsid.isNotBlank() && rawSsid != "<unknown ssid>") rawSsid else "Connected"
            } else if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                ssid = "Mobile"
            } else if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                ssid = "Ethernet"
            }
        } catch (e: Exception) {
            Log.w(tag, "Error checking wifi: ${e.message}")
        }

        _systemStatus.value = _systemStatus.value.copy(
            isWifiConnected = isConnected,
            isWifiEnabled = isEnabled,
            isWifiAvailable = isAvailable,
            wifiSsid = ssid
        )
    }

    fun updateBluetooth() {
        var isEnabled = false
        var isConnected = false
        val adapter = bluetoothManager?.adapter
        val isAvailable = adapter != null

        val hasBtPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.BLUETOOTH_CONNECT
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (hasBtPermission && adapter != null) {
            try {
                isEnabled = adapter.isEnabled
                isConnected = isEnabled && adapter.getProfileConnectionState(android.bluetooth.BluetoothProfile.A2DP) == android.bluetooth.BluetoothAdapter.STATE_CONNECTED
            } catch (e: SecurityException) {
                Log.w(tag, "Bluetooth permission not granted for status inspection: ${e.message}")
            } catch (e: Exception) {
                Log.w(tag, "Error checking bluetooth: ${e.message}")
            }
        }

        _systemStatus.value = _systemStatus.value.copy(
            isBluetoothEnabled = isEnabled,
            isBluetoothConnected = isConnected,
            isBluetoothAvailable = isAvailable,
            isBluetoothPermissionGranted = hasBtPermission
        )
    }

    fun isHotspotActive(): Boolean {
        return try {
            val method = wifiManager?.javaClass?.getMethod("isWifiApEnabled")
            (method?.invoke(wifiManager) as? Boolean) ?: false
        } catch (e: Exception) {
            false
        }
    }

    fun updateHotspot(intent: Intent? = null) {
        val isAvailable = context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_WIFI)
        val isEnabled = if (intent != null && intent.hasExtra("wifi_state")) {
            val state = intent.getIntExtra("wifi_state", 11)
            state == 13 // 13 is WIFI_AP_STATE_ENABLED
        } else {
            isHotspotActive()
        }
        _systemStatus.value = _systemStatus.value.copy(
            isHotspotEnabled = isEnabled,
            isHotspotAvailable = isAvailable
        )
    }

    fun updateMobileData() {
        var isEnabled = false
        val hasTelephony = context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_TELEPHONY)
        val isAvailable = hasTelephony && telephonyManager != null
        try {
            if (isAvailable) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    isEnabled = telephonyManager?.isDataEnabled ?: false
                } else {
                    val method = telephonyManager?.javaClass?.getMethod("getDataEnabled")
                    isEnabled = (method?.invoke(telephonyManager) as? Boolean) ?: false
                }
            }
        } catch (e: Exception) {
            try {
                val activeNetwork = connectivityManager?.activeNetwork
                val capabilities = connectivityManager?.getNetworkCapabilities(activeNetwork)
                isEnabled = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            } catch (ignored: Exception) {}
        }
        _systemStatus.value = _systemStatus.value.copy(
            isMobileDataEnabled = isEnabled,
            isMobileDataAvailable = isAvailable
        )
    }

    fun updateVolume() {
        // Reads media volume and notifies listener
        audioManager?.let { am ->
            val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val percent = if (max > 0) ((current.toFloat() / max.toFloat()) * 100).toInt().coerceIn(0, 100) else 0
            val isMuted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.isStreamMute(AudioManager.STREAM_MUSIC) || current == 0
            } else {
                current == 0
            }
            onVolumeChanged?.invoke(percent, isMuted)
        }
    }

    fun getMediaVolumePercent(): Int {
        val am = audioManager ?: return 70
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        return if (max > 0) ((current.toFloat() / max.toFloat()) * 100).toInt().coerceIn(0, 100) else 0
    }

    fun setMediaVolumePercent(percent: Int) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt().coerceIn(0, max)
        try {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (e: Exception) {
            Log.e(tag, "Failed to set volume: ${e.message}")
        }
    }

    fun isMediaMuted(): Boolean {
        val am = audioManager ?: return false
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.isStreamMute(AudioManager.STREAM_MUSIC) || current == 0
        } else {
            current == 0
        }
    }

    fun toggleMediaMute(currentlyMuted: Boolean, previousVolumePercent: Int): Pair<Boolean, Int> {
        val am = audioManager ?: return Pair(!currentlyMuted, previousVolumePercent)
        if (currentlyMuted) {
            // Unmute: restore previous volume or 50%
            val restore = if (previousVolumePercent > 5) previousVolumePercent else 50
            setMediaVolumePercent(restore)
            return Pair(false, restore)
        } else {
            // Mute: save current volume and set to 0
            val current = getMediaVolumePercent()
            setMediaVolumePercent(0)
            return Pair(true, current)
        }
    }
}
