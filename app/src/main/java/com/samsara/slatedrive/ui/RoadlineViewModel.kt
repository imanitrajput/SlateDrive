package com.samsara.slatedrive.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.samsara.slatedrive.data.model.AppInfo
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.MediaPlaybackState
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.model.WallpaperMode
import com.samsara.slatedrive.data.preferences.RoadlinePreferencesRepository
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.system.AppDiscoveryManager
import com.samsara.slatedrive.system.GpsSpeedManager
import com.samsara.slatedrive.system.MediaSessionHelper
import com.samsara.slatedrive.system.SystemStatusMonitor
import com.samsara.slatedrive.system.WeatherManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class RoadlineViewModel(application: Application) : AndroidViewModel(application) {

    val preferencesRepository = RoadlinePreferencesRepository(application)
    val appDiscoveryManager = AppDiscoveryManager(application)
    val systemStatusMonitor = SystemStatusMonitor(application)
    val mediaSessionHelper = MediaSessionHelper(application)
    val gpsSpeedManager = GpsSpeedManager(application)
    val weatherManager = WeatherManager(application, viewModelScope)

    val settings: StateFlow<RoadlineSettings> = preferencesRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, RoadlineSettings())

    val systemStatus: StateFlow<SystemStatus> = combine(
        systemStatusMonitor.systemStatus,
        gpsSpeedManager.speedMps,
        gpsSpeedManager.hasLocationFix,
        weatherManager.weather
    ) { baseStatus, speed, hasFix, weatherData ->
        baseStatus.copy(
            gpsSpeedMps = speed,
            hasGpsLocation = hasFix,
            weather = weatherData
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SystemStatus())

    val playbackState: StateFlow<MediaPlaybackState> = mediaSessionHelper.playbackState

    val installedApps: StateFlow<List<AppInfo>> = appDiscoveryManager.installedApps

    // Combines settings and installed apps to produce the 4 slots
    val favouriteApps: StateFlow<List<AppInfo?>> = combine(settings, installedApps) { currentSettings, apps ->
        val result = mutableListOf<AppInfo?>()
        val favPackages = currentSettings.favouritePackages

        for (i in 0 until 4) {
            val pkg = favPackages.getOrNull(i)
            if (pkg != null && pkg.isNotBlank()) {
                val app = apps.find { it.packageName == pkg } ?: appDiscoveryManager.getApp(pkg)
                result.add(app)
            } else {
                result.add(null)
            }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.Eagerly, listOf(null, null, null, null))

    init {
        appDiscoveryManager.start()
        systemStatusMonitor.start()
        mediaSessionHelper.start()
        weatherManager.start()

        // Forward GPS location updates to weather manager
        viewModelScope.launch {
            gpsSpeedManager.lastLocation.collect { loc ->
                weatherManager.onLocationUpdated(loc)
            }
        }

        // Sync system volume to repository if not initialized and listen for hardware volume key changes
        val initialVolume = systemStatusMonitor.getMediaVolumePercent()
        val initialMuted = systemStatusMonitor.isMediaMuted()
        viewModelScope.launch {
            preferencesRepository.setMediaVolumePercent(initialVolume)
            preferencesRepository.setMuted(initialMuted)
        }

        systemStatusMonitor.onVolumeChanged = { percent, isMuted ->
            viewModelScope.launch {
                preferencesRepository.setMediaVolumePercent(percent)
                preferencesRepository.setMuted(isMuted)
            }
        }

        // Listen for GPS speed setting changes
        viewModelScope.launch {
            settings.collect { currentSettings ->
                if (currentSettings.showGpsSpeed) {
                    gpsSpeedManager.start(true)
                } else {
                    gpsSpeedManager.stop()
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        appDiscoveryManager.stop()
        systemStatusMonitor.stop()
        mediaSessionHelper.stop()
        gpsSpeedManager.stop()
        weatherManager.stop()
    }

    fun onResume() {
        appDiscoveryManager.refreshApps()
        systemStatusMonitor.updateTime()
        systemStatusMonitor.updateWifi()
        systemStatusMonitor.updateBluetooth()
        mediaSessionHelper.refresh()
        if (settings.value.showGpsSpeed) {
            gpsSpeedManager.start(true)
        }
    }

    fun onPause() {
        gpsSpeedManager.stop()
    }

    fun hasLocationPermission(): Boolean = gpsSpeedManager.hasLocationPermission()

    fun getGreetingPrefix(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    fun setUserName(name: String) = viewModelScope.launch {
        preferencesRepository.setUserName(name)
    }

    fun setVehicleBrand(brand: VehicleBrand) = viewModelScope.launch {
        preferencesRepository.setVehicleBrand(brand)
    }

    fun setCustomLogoUri(uri: String) = viewModelScope.launch {
        preferencesRepository.setCustomLogoUri(uri)
    }

    fun saveCustomCarEmblem(uri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        try {
            val context = getApplication<Application>()
            val destFile = File(context.filesDir, "custom_vehicle_emblem.png")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            preferencesRepository.setCustomLogoUri(destFile.absolutePath)
            preferencesRepository.setVehicleBrand(VehicleBrand.CUSTOM)
        } catch (e: Exception) {
            Log.e("RoadlineViewModel", "Failed to save custom emblem: ${e.message}", e)
        }
    }

    fun resetCustomCarEmblem() = viewModelScope.launch(Dispatchers.IO) {
        try {
            val context = getApplication<Application>()
            val destFile = File(context.filesDir, "custom_vehicle_emblem.png")
            if (destFile.exists()) {
                destFile.delete()
            }
            preferencesRepository.setCustomLogoUri("")
            preferencesRepository.setVehicleBrand(VehicleBrand.DEFAULT)
        } catch (e: Exception) {
            Log.e("RoadlineViewModel", "Failed to reset custom emblem: ${e.message}", e)
        }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        preferencesRepository.setThemeMode(mode)
    }

    fun setBrightnessMode(mode: BrightnessMode) = viewModelScope.launch {
        preferencesRepository.setBrightnessMode(mode)
    }

    fun setManualBrightness(value: Float) = viewModelScope.launch {
        preferencesRepository.setManualBrightness(value)
    }

    fun setMediaVolume(percent: Int) {
        systemStatusMonitor.setMediaVolumePercent(percent)
        viewModelScope.launch {
            preferencesRepository.setMediaVolumePercent(percent)
            if (percent > 0) {
                preferencesRepository.setMuted(false)
            }
        }
    }

    fun toggleMute() {
        val currentMuted = settings.value.isMuted
        val currentVolume = settings.value.mediaVolumePercent
        val (nextMuted, newVolume) = systemStatusMonitor.toggleMediaMute(currentMuted, currentVolume)
        viewModelScope.launch {
            preferencesRepository.setMuted(nextMuted)
            preferencesRepository.setMediaVolumePercent(newVolume)
        }
    }

    fun setFavouriteApp(slotIndex: Int, packageName: String) = viewModelScope.launch {
        val currentFavs = settings.value.favouritePackages.toMutableList()
        while (currentFavs.size < 4) {
            currentFavs.add("")
        }
        if (slotIndex in 0..3) {
            currentFavs[slotIndex] = packageName
            preferencesRepository.setFavouritePackages(currentFavs)
        }
    }

    fun removeFavouriteApp(slotIndex: Int) = viewModelScope.launch {
        val currentFavs = settings.value.favouritePackages.toMutableList()
        if (slotIndex in currentFavs.indices) {
            currentFavs[slotIndex] = ""
            preferencesRepository.setFavouritePackages(currentFavs)
        }
    }

    fun setPreferredNavPackage(pkg: String) = viewModelScope.launch {
        preferencesRepository.setPreferredNavPackage(pkg)
    }

    fun setPreferredMusicPackage(pkg: String) = viewModelScope.launch {
        preferencesRepository.setPreferredMusicPackage(pkg)
    }

    fun setCarModeEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setCarModeEnabled(enabled)
    }

    fun setKeepScreenOn(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setKeepScreenOn(enabled)
    }

    fun setWallpaperMode(mode: WallpaperMode) = viewModelScope.launch {
        preferencesRepository.setWallpaperMode(mode)
    }

    fun setDrawerSortAlphabetical(alphabetical: Boolean) = viewModelScope.launch {
        preferencesRepository.setDrawerSortAlphabetical(alphabetical)
    }

    fun setIncludeSelfInDrawer(include: Boolean) = viewModelScope.launch {
        preferencesRepository.setIncludeSelfInDrawer(include)
    }

    fun setShowGpsSpeed(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowGpsSpeed(show)
        if (show) {
            gpsSpeedManager.start(true)
        } else {
            gpsSpeedManager.stop()
        }
    }

    fun setSpeedUnit(unit: SpeedUnit) = viewModelScope.launch {
        preferencesRepository.setSpeedUnit(unit)
    }

    fun setQuickActionType(type: QuickActionType) = viewModelScope.launch {
        preferencesRepository.setQuickActionType(type)
    }

    fun setQuickActionLabel(label: String) = viewModelScope.launch {
        preferencesRepository.setQuickActionLabel(label)
    }

    fun setQuickActionPackage(pkg: String) = viewModelScope.launch {
        preferencesRepository.setQuickActionPackage(pkg)
    }

    fun setQuickActionIcon(icon: QuickActionIcon) = viewModelScope.launch {
        preferencesRepository.setQuickActionIcon(icon)
    }

    fun setHomeAddress(address: String) = viewModelScope.launch {
        preferencesRepository.setHomeAddress(address)
    }

    fun toggleHideApp(packageName: String) = viewModelScope.launch {
        preferencesRepository.toggleHidePackage(packageName, settings.value.hiddenPackages)
    }

    fun unhideApp(packageName: String) = viewModelScope.launch {
        val updated = settings.value.hiddenPackages.toMutableList()
        updated.remove(packageName)
        preferencesRepository.setHiddenPackages(updated)
    }

    fun hideApp(packageName: String) = viewModelScope.launch {
        val updated = settings.value.hiddenPackages.toMutableList()
        if (!updated.contains(packageName)) {
            updated.add(packageName)
            preferencesRepository.setHiddenPackages(updated)
        }
    }

    fun executeQuickAction() {
        val current = settings.value
        when (current.quickActionType) {
            QuickActionType.LAUNCH_APP -> {
                if (current.quickActionPackage.isNotBlank()) {
                    launchApp(current.quickActionPackage)
                }
            }
            QuickActionType.TOGGLE_KEEP_SCREEN_ON -> {
                setKeepScreenOn(!current.keepScreenOn)
            }
            QuickActionType.TOGGLE_MUTE -> {
                toggleMute()
            }
        }
    }

    fun launchApp(packageName: String): Boolean {
        return appDiscoveryManager.launchApp(packageName)
    }

    fun launchNavigation(query: String = "") {
        val preferred = settings.value.preferredNavPackage
        appDiscoveryManager.launchNavigation(preferred, query)
    }

    fun launchNavigationHome() {
        val preferred = settings.value.preferredNavPackage
        val homeLocation = settings.value.homeAddress.trim()
        val query = if (homeLocation.isNotBlank()) homeLocation else "Home"
        appDiscoveryManager.launchNavigation(preferred, query)
    }

    fun launchMusic() {
        val preferred = settings.value.preferredMusicPackage
        appDiscoveryManager.launchMusic(preferred)
    }

    fun mediaPlayPause() = mediaSessionHelper.playPause()
    fun mediaSkipNext() = mediaSessionHelper.skipToNext()
    fun mediaSkipPrevious() = mediaSessionHelper.skipToPrevious()

    fun openNotificationSettings() = mediaSessionHelper.openNotificationAccessSettings()

    fun openWifiSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            openAndroidSettings(context)
        }
    }

    fun openBluetoothSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            openAndroidSettings(context)
        }
    }

    fun openDefaultLauncherSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (ignored: Exception) {}
        }
    }

    fun openDisplaySettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (ignored: Exception) {}
    }

    fun openSoundSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_SOUND_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (ignored: Exception) {}
    }

    fun openAndroidSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (ignored: Exception) {}
    }
}
