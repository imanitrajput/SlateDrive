package com.samsara.slatedrive.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.samsara.slatedrive.data.model.AccentColor
import com.samsara.slatedrive.data.model.AppInfo
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.ControlPanelPosition
import com.samsara.slatedrive.data.model.DashboardSecondaryTileMode
import com.samsara.slatedrive.data.model.EmblemCropMode
import com.samsara.slatedrive.data.model.EmblemCropShape
import com.samsara.slatedrive.data.model.JourneyProgressPlacement
import com.samsara.slatedrive.data.model.MediaPlaybackState
import com.samsara.slatedrive.data.model.NavigationGuidance
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SidebarHeaderPosition
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SpeedometerStyle
import com.samsara.slatedrive.data.model.SpeedometerTickDensity
import com.samsara.slatedrive.data.model.SubgreetingStyle
import com.samsara.slatedrive.data.model.SystemStatus
import com.samsara.slatedrive.data.model.TemperatureUnit
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.ThreeTileLayout
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.model.VehicleMovementState
import com.samsara.slatedrive.data.model.WallpaperMode
import com.samsara.slatedrive.data.model.WeatherData
import com.samsara.slatedrive.data.preferences.RoadlinePreferencesRepository
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.system.AppDiscoveryManager
import com.samsara.slatedrive.system.GpsSpeedManager
import com.samsara.slatedrive.system.MediaSessionHelper
import com.samsara.slatedrive.system.NavigationGuidanceHelper
import com.samsara.slatedrive.system.NavigationJourneyState
import com.samsara.slatedrive.system.QuickAudioRecorder
import com.samsara.slatedrive.system.RecordingResult
import com.samsara.slatedrive.system.SunScheduleHelper
import com.samsara.slatedrive.system.SystemStatusMonitor
import com.samsara.slatedrive.system.WeatherManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class RoadlineViewModel(application: Application) : AndroidViewModel(application) {

    val preferencesRepository = RoadlinePreferencesRepository(application)
    val appDiscoveryManager = AppDiscoveryManager(application)
    val systemStatusMonitor = SystemStatusMonitor(application)
    val mediaSessionHelper = MediaSessionHelper(application)
    val navigationGuidanceHelper = NavigationGuidanceHelper(application)
    val gpsSpeedManager = GpsSpeedManager(application)
    val weatherManager = WeatherManager(application, viewModelScope)
    val quickAudioRecorder = QuickAudioRecorder(application, viewModelScope)

    private val _isStealthHudActive = MutableStateFlow(false)
    val isStealthHudActive: StateFlow<Boolean> = _isStealthHudActive.asStateFlow()

    private val _homeNavigationChannel = Channel<Unit>(Channel.CONFLATED)
    val homeNavigationEvent = _homeNavigationChannel.receiveAsFlow()

    private val _isSettingsLoaded = MutableStateFlow(false)
    val isSettingsLoaded: StateFlow<Boolean> = _isSettingsLoaded.asStateFlow()

    private val _isSunNightTime = MutableStateFlow(SunScheduleHelper.isNightTime(null, null))
    val isSunNightTime: StateFlow<Boolean> = _isSunNightTime.asStateFlow()

    private var hasHandledAutoLaunch = false
    private var autoLaunchJob: kotlinx.coroutines.Job? = null

    private var isSdvcBoosted = false
    private var preSdvcVolume = 70

    val settings: StateFlow<RoadlineSettings> = preferencesRepository.settingsFlow
        .onEach { _isSettingsLoaded.value = true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, RoadlineSettings())

    @Suppress("UNCHECKED_CAST")
    val systemStatus: StateFlow<SystemStatus> = combine(
        listOf(
            systemStatusMonitor.systemStatus,
            gpsSpeedManager.speedMps,
            gpsSpeedManager.hasLocationFix,
            weatherManager.weather,
            gpsSpeedManager.bearingDegrees,
            gpsSpeedManager.cardinalHeading,
            gpsSpeedManager.hasBearing,
            gpsSpeedManager.tripDistanceMeters,
            gpsSpeedManager.tripDurationSeconds,
            gpsSpeedManager.tripMaxSpeedMps,
            gpsSpeedManager.tripAvgSpeedMps,
            _isStealthHudActive,
            navigationGuidanceHelper.guidance,
            gpsSpeedManager.movementState,
            quickAudioRecorder.isRecording,
            quickAudioRecorder.elapsedSeconds,
            gpsSpeedManager.gpsAccuracyMeters,
            gpsSpeedManager.speedAccuracyMps,
            gpsSpeedManager.lastUpdateElapsedMs,
            navigationGuidanceHelper.journeyState
        )
    ) { array ->
        val baseStatus = array[0] as SystemStatus
        val speed = array[1] as? Float
        val hasFix = array[2] as Boolean
        val weatherData = array[3] as WeatherData
        val bearing = array[4] as? Float
        val heading = array[5] as String
        val hasBearing = array[6] as Boolean
        val tripDist = array[7] as Float
        val tripDur = array[8] as Long
        val tripMax = array[9] as Float
        val tripAvg = array[10] as Float
        val stealth = array[11] as Boolean
        val navGuidance = array[12] as NavigationGuidance
        val movementState = array[13] as VehicleMovementState
        val isRecordingAudio = array[14] as Boolean
        val audioRecordingSeconds = array[15] as Long
        val gpsAccuracyMeters = array[16] as? Float
        val speedAccuracyMps = array[17] as? Float
        val lastSpeedUpdateElapsedMs = array[18] as? Long
        val navJourney = array[19] as NavigationJourneyState

        baseStatus.copy(
            gpsSpeedMps = speed,
            hasGpsLocation = hasFix,
            gpsAccuracyMeters = gpsAccuracyMeters,
            speedAccuracyMps = speedAccuracyMps,
            lastSpeedUpdateElapsedMs = lastSpeedUpdateElapsedMs,
            weather = weatherData,
            bearingDegrees = bearing,
            compassHeading = heading,
            hasBearing = hasBearing,
            tripDistanceMeters = tripDist,
            tripDurationSeconds = tripDur,
            tripMaxSpeedMps = tripMax,
            tripAvgSpeedMps = tripAvg,
            isStealthHudActive = stealth,
            navigation = navGuidance,
            navigationJourney = navJourney,
            movementState = movementState,
            isRecordingAudio = isRecordingAudio,
            audioRecordingSeconds = audioRecordingSeconds
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SystemStatus())

    val playbackState: StateFlow<MediaPlaybackState> = mediaSessionHelper.playbackState

    val installedApps: StateFlow<List<AppInfo>> = appDiscoveryManager.installedApps

    // Combines settings and installed apps to produce dynamic dock slots (4, 5, or 6 apps)
    val favouriteApps: StateFlow<List<AppInfo?>> = combine(settings, installedApps) { currentSettings, apps ->
        val result = mutableListOf<AppInfo?>()
        val favPackages = currentSettings.favouritePackages
        val slotLimit = currentSettings.dockSlotCount

        for (i in 0 until slotLimit) {
            val pkg = favPackages.getOrNull(i)
            if (pkg != null && pkg.isNotBlank()) {
                val app = apps.find { it.packageName == pkg } ?: appDiscoveryManager.getApp(pkg)
                result.add(app)
            } else {
                result.add(null)
            }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        appDiscoveryManager.start()
        systemStatusMonitor.start()
        mediaSessionHelper.start()
        navigationGuidanceHelper.start()
        weatherManager.start()

        // Forward GPS location updates to weather manager & sunrise/sunset theme calculation
        viewModelScope.launch {
            gpsSpeedManager.lastLocation.collect { loc ->
                weatherManager.onLocationUpdated(loc)
                _isSunNightTime.value = SunScheduleHelper.isNightTime(loc?.latitude, loc?.longitude)
            }
        }

        // Re-evaluate sunrise/sunset schedule whenever the displayed clock minute updates
        viewModelScope.launch {
            systemStatusMonitor.systemStatus.collect {
                val loc = gpsSpeedManager.lastLocation.value
                _isSunNightTime.value = SunScheduleHelper.isNightTime(loc?.latitude, loc?.longitude)
            }
        }

        // Sync temperature unit setting to weather manager
        viewModelScope.launch {
            settings.collect { currentSettings ->
                weatherManager.setTemperatureUnit(currentSettings.temperatureUnit)
            }
        }

        // Sync 12h/24h clock and estimated journey progress
        viewModelScope.launch {
            settings.collect { currentSettings ->
                systemStatusMonitor.set24HourClock(currentSettings.use24HourClock)
                navigationGuidanceHelper.setAllowEstimatedProgress(currentSettings.allowEstimatedJourneyProgress)
            }
        }

        // Vehicle Power ACC / Ignition Automation
        systemStatusMonitor.onPowerDisconnected = {
            if (settings.value.ignitionAutomationEnabled) {
                mediaSessionHelper.pause()
                setKeepScreenOn(false)
            }
        }
        systemStatusMonitor.onPowerConnected = {
            if (settings.value.ignitionAutomationEnabled) {
                setKeepScreenOn(true)
            }
        }

        // Speed-Dependent Volume Control (SDVC)
        viewModelScope.launch {
            gpsSpeedManager.speedMps.collect { speedMps ->
                val currentSpeed = speedMps ?: 0f
                val currentSettings = settings.value
                if (currentSettings.sdvcEnabled) {
                    // ~60 km/h is 16.6 m/s
                    if (currentSpeed >= 16.6f && !isSdvcBoosted && !currentSettings.isMuted) {
                        val boost = currentSettings.sdvcLevel * 5
                        preSdvcVolume = currentSettings.mediaVolumePercent
                        val boosted = (preSdvcVolume + boost).coerceIn(0, 100)
                        isSdvcBoosted = true
                        systemStatusMonitor.setMediaVolumePercent(boosted)
                        preferencesRepository.setMediaVolumePercent(boosted)
                    } else if (currentSpeed <= 8.3f && isSdvcBoosted) { // ~30 km/h
                        isSdvcBoosted = false
                        systemStatusMonitor.setMediaVolumePercent(preSdvcVolume)
                        preferencesRepository.setMediaVolumePercent(preSdvcVolume)
                    }
                } else {
                    isSdvcBoosted = false
                }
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
        navigationGuidanceHelper.stop()
        gpsSpeedManager.stop()
        weatherManager.stop()
        quickAudioRecorder.release()
    }

    fun onResume() {
        appDiscoveryManager.refreshApps()
        systemStatusMonitor.updateTime()
        systemStatusMonitor.updateWifi()
        systemStatusMonitor.updateBluetooth()
        systemStatusMonitor.updateHotspot()
        systemStatusMonitor.updateMobileData()
        mediaSessionHelper.refresh()
        navigationGuidanceHelper.checkExistingNotifications()
        if (settings.value.showGpsSpeed) {
            gpsSpeedManager.start(true)
        }
    }

    fun launchActiveNavigation() {
        val guidance = systemStatus.value.navigation
        if (guidance.isActive) {
            try {
                if (guidance.contentIntent != null) {
                    guidance.contentIntent.send()
                } else if (guidance.packageName.isNotBlank()) {
                    val intent = getApplication<Application>().packageManager.getLaunchIntentForPackage(guidance.packageName)
                    intent?.let {
                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        getApplication<Application>().startActivity(it)
                    }
                }
            } catch (e: Exception) {
                Log.w("RoadlineViewModel", "Error launching active navigation intent: ${e.message}")
            }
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

    fun completeWelcomePrompt(enteredName: String) = viewModelScope.launch {
        val nameToSave = enteredName.trim().ifBlank { "User" }
        preferencesRepository.setUserName(nameToSave)
        preferencesRepository.setHasCompletedOnboarding(true)
    }

    fun skipWelcomePrompt() = viewModelScope.launch {
        preferencesRepository.setUserName("User")
        preferencesRepository.setHasCompletedOnboarding(true)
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
            preferencesRepository.setVehicleBrand(VehicleBrand.NONE)
        } catch (e: Exception) {
            Log.e("RoadlineViewModel", "Failed to reset custom emblem: ${e.message}", e)
        }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        preferencesRepository.setThemeMode(mode)
    }

    fun setUseAmoledDark(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setUseAmoledDark(enabled)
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
        val maxSlots = settings.value.dockSlotCount.coerceIn(4, 6)
        val currentFavs = settings.value.favouritePackages.toMutableList()
        while (currentFavs.size < maxSlots) {
            currentFavs.add("")
        }
        if (slotIndex in 0 until maxSlots) {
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

    fun setControlPanelPosition(position: ControlPanelPosition) = viewModelScope.launch {
        preferencesRepository.setControlPanelPosition(position)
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

    fun setQuickActionActivityName(activityName: String) = viewModelScope.launch {
        preferencesRepository.setQuickActionActivityName(activityName)
    }

    fun setQuickActionIcon(icon: QuickActionIcon) = viewModelScope.launch {
        preferencesRepository.setQuickActionIcon(icon)
    }

    fun setShowWifiTile(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowWifiTile(show)
    }

    fun setShowBluetoothTile(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowBluetoothTile(show)
    }

    fun setShowHotspotTile(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowHotspotTile(show)
    }

    fun setShowMobileDataTile(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowMobileDataTile(show)
    }

    fun setShowBatteryInStatusBar(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowBatteryInStatusBar(show)
    }

    fun setShowTopStatusBar(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowTopStatusBar(show)
    }

    fun setAutoThemeUseSunSchedule(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setAutoThemeUseSunSchedule(enabled)
    }

    fun setSpeedometerMaxScale(scale: Int) = viewModelScope.launch {
        preferencesRepository.setSpeedometerMaxScale(scale)
    }

    fun setSpeedWarningEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setSpeedWarningEnabled(enabled)
    }

    fun setSpeedWarningLimit(limit: Int) = viewModelScope.launch {
        preferencesRepository.setSpeedWarningLimit(limit)
    }

    fun setAutoLaunchPackage(pkg: String) = viewModelScope.launch {
        preferencesRepository.setAutoLaunchPackage(pkg)
    }

    fun setAutoLaunchDelaySeconds(seconds: Int) = viewModelScope.launch {
        preferencesRepository.setAutoLaunchDelaySeconds(seconds)
    }

    fun setDashboardSecondaryTileMode(mode: DashboardSecondaryTileMode) = viewModelScope.launch {
        preferencesRepository.setDashboardSecondaryTileMode(mode)
    }

    fun maybeTriggerAutoLaunch() {
        if (hasHandledAutoLaunch) return
        val current = settings.value
        val pkg = current.autoLaunchPackage.trim()
        if (pkg.isBlank() || pkg == getApplication<Application>().packageName) {
            hasHandledAutoLaunch = true
            return
        }
        hasHandledAutoLaunch = true
        val delaySec = current.autoLaunchDelaySeconds.coerceIn(3, 15)
        val appLabel = installedApps.value.find { it.packageName == pkg }?.label ?: pkg
        android.widget.Toast.makeText(
            getApplication(),
            "Auto-launching $appLabel in ${delaySec}s…",
            android.widget.Toast.LENGTH_SHORT
        ).show()
        autoLaunchJob?.cancel()
        autoLaunchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(delaySec * 1000L)
            launchApp(pkg)
        }
    }

    fun cancelAutoLaunch() {
        autoLaunchJob?.cancel()
        autoLaunchJob = null
    }

    fun getExportedActivities(packageName: String): List<String> {
        return appDiscoveryManager.getExportedActivities(packageName)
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

    fun setAccentColor(accent: AccentColor) = viewModelScope.launch {
        preferencesRepository.setAccentColor(accent)
    }

    fun setDockSlotCount(count: Int) = viewModelScope.launch {
        preferencesRepository.setDockSlotCount(count)
    }

    fun setTemperatureUnit(unit: TemperatureUnit) = viewModelScope.launch {
        preferencesRepository.setTemperatureUnit(unit)
    }

    fun setIgnitionAutomationEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setIgnitionAutomationEnabled(enabled)
    }

    fun setUse24HourClock(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setUse24HourClock(enabled)
    }

    fun setSdvcEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setSdvcEnabled(enabled)
    }

    fun setSdvcLevel(level: Int) = viewModelScope.launch {
        preferencesRepository.setSdvcLevel(level)
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setHapticFeedbackEnabled(enabled)
    }

    // ── v2.0: Dynamic Bento Dashboard Grid ──
    fun setShowSpeedometerTile(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowSpeedometerTile(show)
    }

    fun setShowSecondaryTile(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowSecondaryTile(show)
    }

    fun setShowNavigationTile(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowNavigationTile(show)
    }

    fun setShowMediaTile(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowMediaTile(show)
    }

    fun setThreeTileLayout(layout: ThreeTileLayout) = viewModelScope.launch {
        preferencesRepository.setThreeTileLayout(layout)
    }

    // ── v2.0: Speedometer Engine & Gallery ──
    fun setSpeedometerStyle(style: SpeedometerStyle) = viewModelScope.launch {
        preferencesRepository.setSpeedometerStyle(style)
    }

    fun setSpeedometerTickDensity(density: SpeedometerTickDensity) = viewModelScope.launch {
        preferencesRepository.setSpeedometerTickDensity(density)
    }

    fun setSpeedometerShowDigital(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setSpeedometerShowDigital(show)
    }

    fun setSpeedometerShowGpsStatus(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setSpeedometerShowGpsStatus(show)
    }

    fun setSpeedometerShowCompass(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setSpeedometerShowCompass(show)
    }

    fun setSpeedometerSmoothingEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setSpeedometerSmoothingEnabled(enabled)
    }

    fun setSpeedometerVintageWarmAccent(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setSpeedometerVintageWarmAccent(enabled)
    }

    fun resetSpeedometerDefaults() = viewModelScope.launch {
        preferencesRepository.resetSpeedometerDefaults()
    }

    // ── v2.0: Navigation Journey Progress ──
    fun setShowJourneyProgress(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowJourneyProgress(show)
    }

    fun setJourneyProgressPlacement(placement: JourneyProgressPlacement) = viewModelScope.launch {
        preferencesRepository.setJourneyProgressPlacement(placement)
    }

    fun setAllowEstimatedJourneyProgress(allow: Boolean) = viewModelScope.launch {
        preferencesRepository.setAllowEstimatedJourneyProgress(allow)
        navigationGuidanceHelper.setAllowEstimatedProgress(allow)
    }

    fun setShowJourneyDistance(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowJourneyDistance(show)
    }

    fun setShowJourneyDuration(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowJourneyDuration(show)
    }

    fun setShowJourneyEta(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowJourneyEta(show)
    }

    // ── v2.0: Performance & Accessibility ──
    fun setReducedAnimations(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setReducedAnimations(enabled)
    }

    fun setLowPerformanceMode(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setLowPerformanceMode(enabled)
    }

    // ── v2.0: Emblem Fine Adjustment & Subgreetings ──
    fun setEmblemScale(scale: Float) = viewModelScope.launch {
        preferencesRepository.setEmblemScale(scale)
    }

    fun setEmblemOffset(offsetX: Float, offsetY: Float) = viewModelScope.launch {
        preferencesRepository.setEmblemOffset(offsetX, offsetY)
    }

    fun setEmblemCropMode(mode: EmblemCropMode) = viewModelScope.launch {
        preferencesRepository.setEmblemCropMode(mode)
    }

    fun setEmblemCropShape(shape: EmblemCropShape) = viewModelScope.launch {
        preferencesRepository.setEmblemCropShape(shape)
    }

    fun resetEmblemTransform() = viewModelScope.launch {
        preferencesRepository.resetEmblemTransform()
    }

    fun setSubgreetingStyle(style: SubgreetingStyle) = viewModelScope.launch {
        preferencesRepository.setSubgreetingStyle(style)
    }

    fun setSidebarHeaderPosition(position: SidebarHeaderPosition) = viewModelScope.launch {
        preferencesRepository.setSidebarHeaderPosition(position)
    }

    fun toggleStealthHud() {
        _isStealthHudActive.value = !_isStealthHudActive.value
    }

    fun onHomePressed() {
        _isStealthHudActive.value = false
        _homeNavigationChannel.trySend(Unit)
    }

    fun dismissStealthHud() {
        _isStealthHudActive.value = false
    }

    fun resetTrip() {
        gpsSpeedManager.resetTrip()
    }

    fun exportSettingsJson(): String {
        return preferencesRepository.exportSettingsToJson(settings.value)
    }

    fun importSettingsJson(json: String, onComplete: (Boolean) -> Unit = {}) = viewModelScope.launch {
        val success = preferencesRepository.importSettingsFromJson(json)
        onComplete(success)
    }

    fun executeQuickAction() {
        val current = settings.value
        when (current.quickActionType) {
            QuickActionType.LAUNCH_APP -> {
                if (current.quickActionPackage.isNotBlank()) {
                    launchApp(current.quickActionPackage)
                }
            }
            QuickActionType.LAUNCH_CUSTOM_ACTIVITY -> {
                val ok = appDiscoveryManager.launchCustomActivity(
                    current.quickActionPackage,
                    current.quickActionActivityName
                )
                if (!ok) {
                    android.widget.Toast.makeText(
                        getApplication(),
                        "Could not launch custom activity",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
            QuickActionType.TOGGLE_KEEP_SCREEN_ON -> {
                setKeepScreenOn(!current.keepScreenOn)
            }
            QuickActionType.TOGGLE_STEALTH_HUD -> {
                toggleStealthHud()
            }
            QuickActionType.TOGGLE_AUDIO_RECORDING -> {
                handleRecordingResult(quickAudioRecorder.toggleRecording())
            }
        }
    }

    fun startAudioRecordingIfPermitted() {
        handleRecordingResult(quickAudioRecorder.startRecording())
    }

    private fun handleRecordingResult(result: RecordingResult) {
        val ctx = getApplication<Application>()
        when (result) {
            is RecordingResult.Started -> {
                android.widget.Toast.makeText(
                    ctx,
                    "Recording audio… tap again to stop & save",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
            is RecordingResult.Saved -> {
                android.widget.Toast.makeText(
                    ctx,
                    "Saved to ${result.locationHint}/${result.fileName}",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
            is RecordingResult.Error -> {
                android.widget.Toast.makeText(ctx, result.message, android.widget.Toast.LENGTH_SHORT).show()
            }
            RecordingResult.PermissionRequired -> {
                // Handled by UI permission launcher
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
    fun mediaSeekTo(positionMs: Long) = mediaSessionHelper.seekTo(positionMs)

    fun openNotificationSettings() = mediaSessionHelper.openNotificationAccessSettings()

    fun toggleWifi(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val intent = Intent(Settings.Panel.ACTION_WIFI).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } else {
                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
                if (wifiManager != null) {
                    @Suppress("DEPRECATION")
                    wifiManager.isWifiEnabled = !wifiManager.isWifiEnabled
                } else {
                    openWifiSettings(context)
                }
            }
        } catch (e: Exception) {
            openWifiSettings(context)
        }
    }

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

    fun toggleBluetooth(context: Context) {
        try {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager
            val adapter = btManager?.adapter
            if (adapter != null) {
                @Suppress("MissingPermission", "DEPRECATION")
                if (adapter.isEnabled) {
                    @Suppress("MissingPermission")
                    adapter.disable()
                } else {
                    @Suppress("MissingPermission")
                    adapter.enable()
                }
            } else {
                openBluetoothSettings(context)
            }
        } catch (e: Exception) {
            openBluetoothSettings(context)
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

    fun toggleHotspot(context: Context) {
        val current = systemStatus.value.isHotspotEnabled
        val target = !current
        var toggledDirectly = false

        // 1. Attempt programmatic direct toggle
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val tetheringManager = context.getSystemService(Context.TETHERING_SERVICE)
                if (tetheringManager != null) {
                    if (!target) {
                        // Turning off hotspot (TETHERING_WIFI = 0)
                        val stopMethod = tetheringManager.javaClass.getMethod("stopTethering", Int::class.javaPrimitiveType)
                        stopMethod.invoke(tetheringManager, 0)
                        toggledDirectly = true
                    }
                }
            }
        } catch (e: Exception) {
            Log.d("RoadlineViewModel", "TetheringManager stopTethering not available: ${e.message}")
        }

        if (!toggledDirectly) {
            try {
                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
                val method = wifiManager?.javaClass?.getMethod(
                    "setWifiApEnabled",
                    android.net.wifi.WifiConfiguration::class.java,
                    Boolean::class.javaPrimitiveType
                )
                if (method != null && wifiManager != null) {
                    method.invoke(wifiManager, null, target)
                    toggledDirectly = true
                }
            } catch (e: Exception) {
                Log.d("RoadlineViewModel", "setWifiApEnabled direct toggle not permitted: ${e.message}")
            }
        }

        // 2. If direct toggle succeeded, update state; otherwise open dedicated Hotspot settings
        if (toggledDirectly) {
            systemStatusMonitor.updateHotspot()
        } else {
            openHotspotSettings(context)
        }
    }

    fun openHotspotSettings(context: Context) {
        val tetherIntents = listOf(
            Intent().setComponent(android.content.ComponentName("com.android.settings", "com.android.settings.TetherSettings")),
            Intent("android.settings.TETHER_SETTINGS"),
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        )
        for (intent in tetherIntents) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return
            } catch (ignored: Exception) {}
        }
        openAndroidSettings(context)
    }

    fun toggleMobileData(context: Context) {
        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager
        var toggledDirectly = false

        // 1. Attempt programmatic direct toggle
        try {
            val current = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                telephonyManager?.isDataEnabled ?: systemStatus.value.isMobileDataEnabled
            } else {
                systemStatus.value.isMobileDataEnabled
            }
            val target = !current
            val method = telephonyManager?.javaClass?.getMethod("setDataEnabled", Boolean::class.javaPrimitiveType)
            if (method != null && telephonyManager != null) {
                method.invoke(telephonyManager, target)
                toggledDirectly = true
            }
        } catch (e: Exception) {
            Log.d("RoadlineViewModel", "setDataEnabled direct toggle not permitted: ${e.message}")
        }

        // 2. If direct toggle succeeded, update state; otherwise open dedicated Mobile Data settings
        if (toggledDirectly) {
            systemStatusMonitor.updateMobileData()
        } else {
            openMobileDataSettings(context)
        }
    }

    fun openMobileDataSettings(context: Context) {
        val mobileDataIntents = listOf(
            Intent(Settings.ACTION_DATA_ROAMING_SETTINGS),
            Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS),
            Intent("android.settings.DATA_ROAMING_SETTINGS")
        )
        for (intent in mobileDataIntents) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return
            } catch (ignored: Exception) {}
        }
        openAndroidSettings(context)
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
