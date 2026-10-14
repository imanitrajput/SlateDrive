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

    private var timeReceiver: BroadcastReceiver? = null
    private var batteryReceiver: BroadcastReceiver? = null
    private var bluetoothReceiver: BroadcastReceiver? = null
    private var volumeReceiver: BroadcastReceiver? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var volumeObserver: ContentObserver? = null

    var onVolumeChanged: ((percent: Int, isMuted: Boolean) -> Unit)? = null

    private val timeFormat = SimpleDateFormat("h:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("EEE, d MMM", Locale.getDefault())

    fun start() {
        updateTime()
        updateBattery(null)
        updateWifi()
        updateBluetooth()
        updateVolume()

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

        // 2. Battery Receiver
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                updateBattery(intent)
            }
        }
        val batteryFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val initialBattery = context.registerReceiver(batteryReceiver, batteryFilter)
        updateBattery(initialBattery)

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

        // 4. Wi-Fi / Network Callback
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    updateWifi()
                }

                override fun onLost(network: Network) {
                    updateWifi()
                }

                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    updateWifi()
                }
            }
            networkCallback?.let { connectivityManager?.registerNetworkCallback(request, it) }
        } catch (e: Exception) {
            Log.w(tag, "Could not register network callback: ${e.message}")
        }

        // 5. Volume Broadcast Receiver & Observer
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
        volumeReceiver?.let {
            try { context.unregisterReceiver(it) } catch (ignored: Exception) {}
            volumeReceiver = null
        }
        networkCallback?.let {
            try { connectivityManager?.unregisterNetworkCallback(it) } catch (ignored: Exception) {}
            networkCallback = null
        }
        volumeObserver?.let {
            try { context.contentResolver.unregisterContentObserver(it) } catch (ignored: Exception) {}
            volumeObserver = null
        }
    }

    fun updateTime() {
        val now = Date()
        val timeStr = timeFormat.format(now)
        val dateStr = dateFormat.format(now)
        _systemStatus.value = _systemStatus.value.copy(
            timeFormatted = timeStr,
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
        var ssid = "Disconnected"

        try {
            val activeNetwork = connectivityManager?.activeNetwork
            val capabilities = connectivityManager?.getNetworkCapabilities(activeNetwork)
            if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                isConnected = true
                val info = wifiManager?.connectionInfo
                val rawSsid = info?.ssid?.replace("\"", "") ?: ""
                ssid = if (rawSsid.isNotBlank() && rawSsid != "<unknown ssid>") rawSsid else "Connected"
            } else if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                isConnected = true
                ssid = "Mobile"
            } else if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                isConnected = true
                ssid = "Ethernet"
            }
        } catch (e: Exception) {
            Log.w(tag, "Error checking wifi: ${e.message}")
        }

        _systemStatus.value = _systemStatus.value.copy(
            isWifiConnected = isConnected,
            wifiSsid = ssid
        )
    }

    fun updateBluetooth() {
        var isEnabled = false
        var isConnected = false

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
                val adapter = bluetoothManager?.adapter
                if (adapter != null) {
                    isEnabled = adapter.isEnabled
                    isConnected = isEnabled && adapter.getProfileConnectionState(android.bluetooth.BluetoothProfile.A2DP) == android.bluetooth.BluetoothProfile.STATE_CONNECTED
                }
            } catch (e: SecurityException) {
                Log.w(tag, "Bluetooth permission not granted for status inspection: ${e.message}")
            } catch (e: Exception) {
                Log.w(tag, "Error checking bluetooth: ${e.message}")
            }
        }

        _systemStatus.value = _systemStatus.value.copy(
            isBluetoothEnabled = isEnabled,
            isBluetoothConnected = isConnected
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
