package com.samsara.slatedrive.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.samsara.slatedrive.data.model.AccentColor
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.ControlPanelPosition
import com.samsara.slatedrive.data.model.DashboardSecondaryTileMode
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.TemperatureUnit
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.model.WallpaperMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "roadline_settings")

data class RoadlineSettings(
    val userName: String = "User",
    val hasCompletedOnboarding: Boolean = false,
    val vehicleBrand: VehicleBrand = VehicleBrand.NONE,
    val customLogoUri: String = "",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val useAmoledDark: Boolean = false,
    val accentColor: AccentColor = AccentColor.SLATE_BLUE,
    val brightnessMode: BrightnessMode = BrightnessMode.MANUAL,
    val manualBrightness: Float = 0.70f,
    val mediaVolumePercent: Int = 70,
    val isMuted: Boolean = false,
    val favouritePackages: List<String> = emptyList(),
    val dockSlotCount: Int = 4,
    val preferredNavPackage: String = "",
    val preferredMusicPackage: String = "",
    val carModeEnabled: Boolean = true,
    val keepScreenOn: Boolean = false,
    val wallpaperMode: WallpaperMode = WallpaperMode.DEFAULT_DARK_NAVY,
    val drawerSortAlphabetical: Boolean = true,
    val includeSelfInDrawer: Boolean = false,
    val showGpsSpeed: Boolean = false,
    val speedUnit: SpeedUnit = SpeedUnit.KM_H,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val quickActionType: QuickActionType = QuickActionType.TOGGLE_KEEP_SCREEN_ON,
    val quickActionLabel: String = "Drive Mode",
    val quickActionPackage: String = "",
    val quickActionActivityName: String = "",
    val quickActionIcon: QuickActionIcon = QuickActionIcon.CAR,
    val showWifiTile: Boolean = true,
    val showBluetoothTile: Boolean = true,
    val showHotspotTile: Boolean = true,
    val showMobileDataTile: Boolean = true,
    val showBatteryInStatusBar: Boolean = true,
    val showTopStatusBar: Boolean = true,
    val autoThemeUseSunSchedule: Boolean = false,
    val speedometerMaxScale: Int = 240,
    val speedWarningEnabled: Boolean = false,
    val speedWarningLimit: Int = 100,
    val autoLaunchPackage: String = "",
    val autoLaunchDelaySeconds: Int = 5,
    val dashboardSecondaryTileMode: DashboardSecondaryTileMode = DashboardSecondaryTileMode.WEATHER_CLOCK,
    val homeAddress: String = "",
    val hiddenPackages: List<String> = emptyList(),
    val controlPanelPosition: ControlPanelPosition = ControlPanelPosition.LEFT,
    val ignitionAutomationEnabled: Boolean = false,
    val sdvcEnabled: Boolean = false,
    val sdvcLevel: Int = 1,
    val hapticFeedbackEnabled: Boolean = true,
    val use24HourClock: Boolean = false
)

class RoadlinePreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val VEHICLE_BRAND = stringPreferencesKey("vehicle_brand")
        val CUSTOM_LOGO_URI = stringPreferencesKey("custom_logo_uri")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_AMOLED_DARK = booleanPreferencesKey("use_amoled_dark")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val BRIGHTNESS_MODE = stringPreferencesKey("brightness_mode")
        val MANUAL_BRIGHTNESS = floatPreferencesKey("manual_brightness")
        val MEDIA_VOLUME_PERCENT = intPreferencesKey("media_volume_percent")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val FAVOURITE_PACKAGES = stringPreferencesKey("favourite_packages")
        val DOCK_SLOT_COUNT = intPreferencesKey("dock_slot_count")
        val PREFERRED_NAV_PACKAGE = stringPreferencesKey("preferred_nav_package")
        val PREFERRED_MUSIC_PACKAGE = stringPreferencesKey("preferred_music_package")
        val CAR_MODE_ENABLED = booleanPreferencesKey("car_mode_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        val DRAWER_SORT_ALPHABETICAL = booleanPreferencesKey("drawer_sort_alphabetical")
        val INCLUDE_SELF_IN_DRAWER = booleanPreferencesKey("include_self_in_drawer")
        val SHOW_GPS_SPEED = booleanPreferencesKey("show_gps_speed")
        val SPEED_UNIT = stringPreferencesKey("speed_unit")
        val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
        val QUICK_ACTION_TYPE = stringPreferencesKey("quick_action_type")
        val QUICK_ACTION_LABEL = stringPreferencesKey("quick_action_label")
        val QUICK_ACTION_PACKAGE = stringPreferencesKey("quick_action_package")
        val QUICK_ACTION_ACTIVITY_NAME = stringPreferencesKey("quick_action_activity_name")
        val QUICK_ACTION_ICON = stringPreferencesKey("quick_action_icon")
        val SHOW_WIFI_TILE = booleanPreferencesKey("show_wifi_tile")
        val SHOW_BLUETOOTH_TILE = booleanPreferencesKey("show_bluetooth_tile")
        val SHOW_HOTSPOT_TILE = booleanPreferencesKey("show_hotspot_tile")
        val SHOW_MOBILE_DATA_TILE = booleanPreferencesKey("show_mobile_data_tile")
        val SHOW_BATTERY_IN_STATUS_BAR = booleanPreferencesKey("show_battery_in_status_bar")
        val SHOW_TOP_STATUS_BAR = booleanPreferencesKey("show_top_status_bar")
        val AUTO_THEME_USE_SUN_SCHEDULE = booleanPreferencesKey("auto_theme_use_sun_schedule")
        val SPEEDOMETER_MAX_SCALE = intPreferencesKey("speedometer_max_scale")
        val SPEED_WARNING_ENABLED = booleanPreferencesKey("speed_warning_enabled")
        val SPEED_WARNING_LIMIT = intPreferencesKey("speed_warning_limit")
        val AUTO_LAUNCH_PACKAGE = stringPreferencesKey("auto_launch_package")
        val AUTO_LAUNCH_DELAY_SECONDS = intPreferencesKey("auto_launch_delay_seconds")
        val DASHBOARD_SECONDARY_TILE_MODE = stringPreferencesKey("dashboard_secondary_tile_mode")
        val HOME_ADDRESS = stringPreferencesKey("home_address")
        val HIDDEN_PACKAGES = stringPreferencesKey("hidden_packages")
        val CONTROL_PANEL_POSITION = stringPreferencesKey("control_panel_position")
        val IGNITION_AUTOMATION_ENABLED = booleanPreferencesKey("ignition_automation_enabled")
        val SDVC_ENABLED = booleanPreferencesKey("sdvc_enabled")
        val SDVC_LEVEL = intPreferencesKey("sdvc_level")
        val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    val settingsFlow: Flow<RoadlineSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val favsRaw = prefs[Keys.FAVOURITE_PACKAGES]
            val favs = if (favsRaw == null) {
                listOf(
                    "com.google.android.apps.maps",
                    "com.google.android.apps.youtube.music",
                    "com.android.chrome",
                    "com.google.android.youtube"
                )
            } else if (favsRaw.isBlank()) {
                emptyList()
            } else {
                favsRaw.split(",").filter { it.isNotBlank() }
            }

            val hiddenRaw = prefs[Keys.HIDDEN_PACKAGES] ?: ""
            val hidden = if (hiddenRaw.isBlank()) emptyList() else hiddenRaw.split(",").filter { it.isNotBlank() }

            val brandName = prefs[Keys.VEHICLE_BRAND] ?: VehicleBrand.NONE.name
            val brand = try {
                VehicleBrand.valueOf(brandName)
            } catch (e: Exception) {
                if (brandName == "CUSTOM") VehicleBrand.CUSTOM else VehicleBrand.NONE
            }

            val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
            val legacyAmoled = themeName == "AMOLED"
            val theme = if (legacyAmoled) {
                ThemeMode.DARK
            } else {
                try {
                    ThemeMode.valueOf(themeName)
                } catch (e: Exception) {
                    ThemeMode.DARK
                }
            }
            val useAmoledDark = (prefs[Keys.USE_AMOLED_DARK] ?: false) || legacyAmoled

            val brightnessModeName = prefs[Keys.BRIGHTNESS_MODE] ?: BrightnessMode.MANUAL.name
            val brightnessMode = try {
                BrightnessMode.valueOf(brightnessModeName)
            } catch (e: Exception) {
                BrightnessMode.MANUAL
            }

            val wallpaperName = prefs[Keys.WALLPAPER_MODE] ?: WallpaperMode.DEFAULT_DARK_NAVY.name
            val wallpaper = try {
                WallpaperMode.valueOf(wallpaperName)
            } catch (e: Exception) {
                WallpaperMode.DEFAULT_DARK_NAVY
            }

            val speedUnitName = prefs[Keys.SPEED_UNIT] ?: SpeedUnit.KM_H.name
            val speedUnit = try {
                SpeedUnit.valueOf(speedUnitName)
            } catch (e: Exception) {
                SpeedUnit.KM_H
            }

            val actionTypeName = prefs[Keys.QUICK_ACTION_TYPE] ?: QuickActionType.TOGGLE_KEEP_SCREEN_ON.name
            val actionType = if (actionTypeName == "TOGGLE_MUTE") {
                QuickActionType.TOGGLE_KEEP_SCREEN_ON
            } else {
                try {
                    QuickActionType.valueOf(actionTypeName)
                } catch (e: Exception) {
                    QuickActionType.TOGGLE_KEEP_SCREEN_ON
                }
            }

            val actionIconName = prefs[Keys.QUICK_ACTION_ICON] ?: QuickActionIcon.CAR.name
            val actionIcon = try {
                QuickActionIcon.valueOf(actionIconName)
            } catch (e: Exception) {
                QuickActionIcon.CAR
            }

            val controlPanelPosName = prefs[Keys.CONTROL_PANEL_POSITION] ?: ControlPanelPosition.LEFT.name
            val controlPanelPos = try {
                ControlPanelPosition.valueOf(controlPanelPosName)
            } catch (e: Exception) {
                ControlPanelPosition.LEFT
            }

            val accentColorName = prefs[Keys.ACCENT_COLOR] ?: AccentColor.SLATE_BLUE.name
            val accentColor = try {
                AccentColor.valueOf(accentColorName)
            } catch (e: Exception) {
                when (accentColorName) {
                    "BMW_AMBER" -> AccentColor.COCKPIT_AMBER
                    "MAZDA_RED" -> AccentColor.CRIMSON_REDLINE
                    "MERCEDES_CYAN" -> AccentColor.ELECTRIC_CYAN
                    "FORD_BLUE" -> AccentColor.VELOCITY_BLUE
                    "RACING_GREEN" -> AccentColor.MOTORSPORT_GREEN
                    else -> AccentColor.SLATE_BLUE
                }
            }

            val dockSlotCount = (prefs[Keys.DOCK_SLOT_COUNT] ?: 4).coerceIn(4, 6)

            val tempUnitName = prefs[Keys.TEMPERATURE_UNIT] ?: TemperatureUnit.CELSIUS.name
            val tempUnit = try {
                TemperatureUnit.valueOf(tempUnitName)
            } catch (e: Exception) {
                TemperatureUnit.CELSIUS
            }

            val secondaryModeName = prefs[Keys.DASHBOARD_SECONDARY_TILE_MODE]
                ?: DashboardSecondaryTileMode.WEATHER_CLOCK.name
            val secondaryMode = try {
                DashboardSecondaryTileMode.valueOf(secondaryModeName)
            } catch (e: Exception) {
                DashboardSecondaryTileMode.WEATHER_CLOCK
            }
            val rawScale = prefs[Keys.SPEEDOMETER_MAX_SCALE] ?: 240
            val maxScale = if (rawScale in listOf(160, 200, 240)) rawScale else 240

            RoadlineSettings(
                userName = prefs[Keys.USER_NAME] ?: "User",
                hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
                vehicleBrand = brand,
                customLogoUri = prefs[Keys.CUSTOM_LOGO_URI] ?: "",
                themeMode = theme,
                useAmoledDark = useAmoledDark,
                accentColor = accentColor,
                brightnessMode = brightnessMode,
                manualBrightness = prefs[Keys.MANUAL_BRIGHTNESS] ?: 0.70f,
                mediaVolumePercent = prefs[Keys.MEDIA_VOLUME_PERCENT] ?: 70,
                isMuted = prefs[Keys.IS_MUTED] ?: false,
                favouritePackages = favs,
                dockSlotCount = dockSlotCount,
                preferredNavPackage = prefs[Keys.PREFERRED_NAV_PACKAGE] ?: "",
                preferredMusicPackage = prefs[Keys.PREFERRED_MUSIC_PACKAGE] ?: "",
                carModeEnabled = prefs[Keys.CAR_MODE_ENABLED] ?: true,
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
                wallpaperMode = wallpaper,
                drawerSortAlphabetical = prefs[Keys.DRAWER_SORT_ALPHABETICAL] ?: true,
                includeSelfInDrawer = prefs[Keys.INCLUDE_SELF_IN_DRAWER] ?: false,
                showGpsSpeed = prefs[Keys.SHOW_GPS_SPEED] ?: false,
                speedUnit = speedUnit,
                temperatureUnit = tempUnit,
                quickActionType = actionType,
                quickActionLabel = prefs[Keys.QUICK_ACTION_LABEL] ?: "Drive Mode",
                quickActionPackage = prefs[Keys.QUICK_ACTION_PACKAGE] ?: "",
                quickActionActivityName = prefs[Keys.QUICK_ACTION_ACTIVITY_NAME] ?: "",
                quickActionIcon = actionIcon,
                showWifiTile = prefs[Keys.SHOW_WIFI_TILE] ?: true,
                showBluetoothTile = prefs[Keys.SHOW_BLUETOOTH_TILE] ?: true,
                showHotspotTile = prefs[Keys.SHOW_HOTSPOT_TILE] ?: true,
                showMobileDataTile = prefs[Keys.SHOW_MOBILE_DATA_TILE] ?: true,
                showBatteryInStatusBar = prefs[Keys.SHOW_BATTERY_IN_STATUS_BAR] ?: true,
                showTopStatusBar = prefs[Keys.SHOW_TOP_STATUS_BAR] ?: true,
                autoThemeUseSunSchedule = prefs[Keys.AUTO_THEME_USE_SUN_SCHEDULE] ?: false,
                speedometerMaxScale = maxScale,
                speedWarningEnabled = prefs[Keys.SPEED_WARNING_ENABLED] ?: false,
                speedWarningLimit = (prefs[Keys.SPEED_WARNING_LIMIT] ?: 100).coerceIn(20, 240),
                autoLaunchPackage = prefs[Keys.AUTO_LAUNCH_PACKAGE] ?: "",
                autoLaunchDelaySeconds = (prefs[Keys.AUTO_LAUNCH_DELAY_SECONDS] ?: 5).coerceIn(3, 15),
                dashboardSecondaryTileMode = secondaryMode,
                homeAddress = prefs[Keys.HOME_ADDRESS] ?: "",
                hiddenPackages = hidden,
                controlPanelPosition = controlPanelPos,
                ignitionAutomationEnabled = prefs[Keys.IGNITION_AUTOMATION_ENABLED] ?: false,
                sdvcEnabled = prefs[Keys.SDVC_ENABLED] ?: false,
                sdvcLevel = (prefs[Keys.SDVC_LEVEL] ?: 1).coerceIn(1, 3),
                hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK_ENABLED] ?: true,
                use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false
            )
        }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = enabled }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim() }
    }

    suspend fun setVehicleBrand(brand: VehicleBrand) {
        context.dataStore.edit { it[Keys.VEHICLE_BRAND] = brand.name }
    }

    suspend fun setCustomLogoUri(uri: String) {
        context.dataStore.edit { it[Keys.CUSTOM_LOGO_URI] = uri }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUseAmoledDark(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_AMOLED_DARK] = enabled }
    }

    suspend fun setAccentColor(accent: AccentColor) {
        context.dataStore.edit { it[Keys.ACCENT_COLOR] = accent.name }
    }

    suspend fun setBrightnessMode(mode: BrightnessMode) {
        context.dataStore.edit { it[Keys.BRIGHTNESS_MODE] = mode.name }
    }

    suspend fun setManualBrightness(value: Float) {
        val clamped = value.coerceIn(0.05f, 1.0f)
        context.dataStore.edit { it[Keys.MANUAL_BRIGHTNESS] = clamped }
    }

    suspend fun setMediaVolumePercent(value: Int) {
        val clamped = value.coerceIn(0, 100)
        context.dataStore.edit { it[Keys.MEDIA_VOLUME_PERCENT] = clamped }
    }

    suspend fun setMuted(muted: Boolean) {
        context.dataStore.edit { it[Keys.IS_MUTED] = muted }
    }

    suspend fun setFavouritePackages(packages: List<String>) {
        val joined = packages.take(6).joinToString(",")
        context.dataStore.edit { it[Keys.FAVOURITE_PACKAGES] = joined }
    }

    suspend fun setDockSlotCount(count: Int) {
        val clamped = count.coerceIn(4, 6)
        context.dataStore.edit { it[Keys.DOCK_SLOT_COUNT] = clamped }
    }

    suspend fun setPreferredNavPackage(pkg: String) {
        context.dataStore.edit { it[Keys.PREFERRED_NAV_PACKAGE] = pkg }
    }

    suspend fun setPreferredMusicPackage(pkg: String) {
        context.dataStore.edit { it[Keys.PREFERRED_MUSIC_PACKAGE] = pkg }
    }

    suspend fun setCarModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CAR_MODE_ENABLED] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setWallpaperMode(mode: WallpaperMode) {
        context.dataStore.edit { it[Keys.WALLPAPER_MODE] = mode.name }
    }

    suspend fun setDrawerSortAlphabetical(alphabetical: Boolean) {
        context.dataStore.edit { it[Keys.DRAWER_SORT_ALPHABETICAL] = alphabetical }
    }

    suspend fun setIncludeSelfInDrawer(include: Boolean) {
        context.dataStore.edit { it[Keys.INCLUDE_SELF_IN_DRAWER] = include }
    }

    suspend fun setShowGpsSpeed(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_GPS_SPEED] = show }
    }

    suspend fun setSpeedUnit(unit: SpeedUnit) {
        context.dataStore.edit { it[Keys.SPEED_UNIT] = unit.name }
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.dataStore.edit { it[Keys.TEMPERATURE_UNIT] = unit.name }
    }

    suspend fun setQuickActionType(type: QuickActionType) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_TYPE] = type.name }
    }

    suspend fun setQuickActionLabel(label: String) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_LABEL] = label.trim() }
    }

    suspend fun setQuickActionPackage(pkg: String) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_PACKAGE] = pkg }
    }

    suspend fun setQuickActionActivityName(activityName: String) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_ACTIVITY_NAME] = activityName.trim() }
    }

    suspend fun setQuickActionIcon(icon: QuickActionIcon) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_ICON] = icon.name }
    }

    suspend fun setShowWifiTile(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_WIFI_TILE] = show }
    }

    suspend fun setShowBluetoothTile(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_BLUETOOTH_TILE] = show }
    }

    suspend fun setShowHotspotTile(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_HOTSPOT_TILE] = show }
    }

    suspend fun setShowMobileDataTile(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_MOBILE_DATA_TILE] = show }
    }

    suspend fun setShowBatteryInStatusBar(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_BATTERY_IN_STATUS_BAR] = show }
    }

    suspend fun setShowTopStatusBar(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TOP_STATUS_BAR] = show }
    }

    suspend fun setAutoThemeUseSunSchedule(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_THEME_USE_SUN_SCHEDULE] = enabled }
    }

    suspend fun setSpeedometerMaxScale(scale: Int) {
        val valid = if (scale in listOf(160, 200, 240)) scale else 240
        context.dataStore.edit { it[Keys.SPEEDOMETER_MAX_SCALE] = valid }
    }

    suspend fun setSpeedWarningEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SPEED_WARNING_ENABLED] = enabled }
    }

    suspend fun setSpeedWarningLimit(limit: Int) {
        context.dataStore.edit { it[Keys.SPEED_WARNING_LIMIT] = limit.coerceIn(20, 240) }
    }

    suspend fun setAutoLaunchPackage(pkg: String) {
        context.dataStore.edit { it[Keys.AUTO_LAUNCH_PACKAGE] = pkg }
    }

    suspend fun setAutoLaunchDelaySeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.AUTO_LAUNCH_DELAY_SECONDS] = seconds.coerceIn(3, 15) }
    }

    suspend fun setDashboardSecondaryTileMode(mode: DashboardSecondaryTileMode) {
        context.dataStore.edit { it[Keys.DASHBOARD_SECONDARY_TILE_MODE] = mode.name }
    }

    suspend fun setHomeAddress(address: String) {
        context.dataStore.edit { it[Keys.HOME_ADDRESS] = address.trim() }
    }

    suspend fun setHiddenPackages(packages: List<String>) {
        context.dataStore.edit { it[Keys.HIDDEN_PACKAGES] = packages.distinct().joinToString(",") }
    }

    suspend fun setControlPanelPosition(position: ControlPanelPosition) {
        context.dataStore.edit { it[Keys.CONTROL_PANEL_POSITION] = position.name }
    }

    suspend fun setIgnitionAutomationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IGNITION_AUTOMATION_ENABLED] = enabled }
    }

    suspend fun setSdvcEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SDVC_ENABLED] = enabled }
    }

    suspend fun setSdvcLevel(level: Int) {
        val clamped = level.coerceIn(1, 3)
        context.dataStore.edit { it[Keys.SDVC_LEVEL] = clamped }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_FEEDBACK_ENABLED] = enabled }
    }

    suspend fun toggleHidePackage(packageName: String, currentHidden: List<String>) {
        val updated = currentHidden.toMutableList()
        if (updated.contains(packageName)) {
            updated.remove(packageName)
        } else {
            updated.add(packageName)
        }
        setHiddenPackages(updated)
    }

    fun exportSettingsToJson(settings: RoadlineSettings): String {
        val json = JSONObject()
        json.put("userName", settings.userName)
        json.put("vehicleBrand", settings.vehicleBrand.name)
        json.put("customLogoUri", settings.customLogoUri)
        json.put("themeMode", settings.themeMode.name)
        json.put("useAmoledDark", settings.useAmoledDark)
        json.put("accentColor", settings.accentColor.name)
        json.put("brightnessMode", settings.brightnessMode.name)
        json.put("manualBrightness", settings.manualBrightness.toDouble())
        json.put("mediaVolumePercent", settings.mediaVolumePercent)
        json.put("isMuted", settings.isMuted)
        json.put("favouritePackages", JSONArray(settings.favouritePackages))
        json.put("dockSlotCount", settings.dockSlotCount)
        json.put("preferredNavPackage", settings.preferredNavPackage)
        json.put("preferredMusicPackage", settings.preferredMusicPackage)
        json.put("carModeEnabled", settings.carModeEnabled)
        json.put("keepScreenOn", settings.keepScreenOn)
        json.put("wallpaperMode", settings.wallpaperMode.name)
        json.put("drawerSortAlphabetical", settings.drawerSortAlphabetical)
        json.put("includeSelfInDrawer", settings.includeSelfInDrawer)
        json.put("showGpsSpeed", settings.showGpsSpeed)
        json.put("speedUnit", settings.speedUnit.name)
        json.put("temperatureUnit", settings.temperatureUnit.name)
        json.put("quickActionType", settings.quickActionType.name)
        json.put("quickActionLabel", settings.quickActionLabel)
        json.put("quickActionPackage", settings.quickActionPackage)
        json.put("quickActionActivityName", settings.quickActionActivityName)
        json.put("quickActionIcon", settings.quickActionIcon.name)
        json.put("showWifiTile", settings.showWifiTile)
        json.put("showBluetoothTile", settings.showBluetoothTile)
        json.put("showHotspotTile", settings.showHotspotTile)
        json.put("showMobileDataTile", settings.showMobileDataTile)
        json.put("showBatteryInStatusBar", settings.showBatteryInStatusBar)
        json.put("showTopStatusBar", settings.showTopStatusBar)
        json.put("autoThemeUseSunSchedule", settings.autoThemeUseSunSchedule)
        json.put("speedometerMaxScale", settings.speedometerMaxScale)
        json.put("speedWarningEnabled", settings.speedWarningEnabled)
        json.put("speedWarningLimit", settings.speedWarningLimit)
        json.put("autoLaunchPackage", settings.autoLaunchPackage)
        json.put("autoLaunchDelaySeconds", settings.autoLaunchDelaySeconds)
        json.put("dashboardSecondaryTileMode", settings.dashboardSecondaryTileMode.name)
        json.put("homeAddress", settings.homeAddress)
        json.put("hiddenPackages", JSONArray(settings.hiddenPackages))
        json.put("controlPanelPosition", settings.controlPanelPosition.name)
        json.put("ignitionAutomationEnabled", settings.ignitionAutomationEnabled)
        json.put("sdvcEnabled", settings.sdvcEnabled)
        json.put("sdvcLevel", settings.sdvcLevel)
        json.put("hapticFeedbackEnabled", settings.hapticFeedbackEnabled)
        json.put("use24HourClock", settings.use24HourClock)
        return json.toString(2)
    }

    suspend fun importSettingsFromJson(jsonString: String): Boolean {
        return try {
            val json = JSONObject(jsonString)
            context.dataStore.edit { prefs ->
                if (json.has("userName")) prefs[Keys.USER_NAME] = json.getString("userName")
                if (json.has("vehicleBrand")) prefs[Keys.VEHICLE_BRAND] = json.getString("vehicleBrand")
                if (json.has("customLogoUri")) prefs[Keys.CUSTOM_LOGO_URI] = json.getString("customLogoUri")
                if (json.has("themeMode")) {
                    val importedTheme = json.getString("themeMode")
                    if (importedTheme == "AMOLED") {
                        prefs[Keys.THEME_MODE] = ThemeMode.DARK.name
                        prefs[Keys.USE_AMOLED_DARK] = true
                    } else {
                        prefs[Keys.THEME_MODE] = importedTheme
                    }
                }
                if (json.has("useAmoledDark")) prefs[Keys.USE_AMOLED_DARK] = json.getBoolean("useAmoledDark")
                if (json.has("accentColor")) prefs[Keys.ACCENT_COLOR] = json.getString("accentColor")
                if (json.has("brightnessMode")) prefs[Keys.BRIGHTNESS_MODE] = json.getString("brightnessMode")
                if (json.has("manualBrightness")) prefs[Keys.MANUAL_BRIGHTNESS] = json.getDouble("manualBrightness").toFloat()
                if (json.has("mediaVolumePercent")) prefs[Keys.MEDIA_VOLUME_PERCENT] = json.getInt("mediaVolumePercent")
                if (json.has("isMuted")) prefs[Keys.IS_MUTED] = json.getBoolean("isMuted")
                if (json.has("favouritePackages")) {
                    val arr = json.getJSONArray("favouritePackages")
                    val list = (0 until arr.length()).map { arr.getString(it) }.take(6)
                    prefs[Keys.FAVOURITE_PACKAGES] = list.joinToString(",")
                }
                if (json.has("dockSlotCount")) prefs[Keys.DOCK_SLOT_COUNT] = json.getInt("dockSlotCount").coerceIn(4, 6)
                if (json.has("preferredNavPackage")) prefs[Keys.PREFERRED_NAV_PACKAGE] = json.getString("preferredNavPackage")
                if (json.has("preferredMusicPackage")) prefs[Keys.PREFERRED_MUSIC_PACKAGE] = json.getString("preferredMusicPackage")
                if (json.has("carModeEnabled")) prefs[Keys.CAR_MODE_ENABLED] = json.getBoolean("carModeEnabled")
                if (json.has("keepScreenOn")) prefs[Keys.KEEP_SCREEN_ON] = json.getBoolean("keepScreenOn")
                if (json.has("wallpaperMode")) prefs[Keys.WALLPAPER_MODE] = json.getString("wallpaperMode")
                if (json.has("drawerSortAlphabetical")) prefs[Keys.DRAWER_SORT_ALPHABETICAL] = json.getBoolean("drawerSortAlphabetical")
                if (json.has("includeSelfInDrawer")) prefs[Keys.INCLUDE_SELF_IN_DRAWER] = json.getBoolean("includeSelfInDrawer")
                if (json.has("showGpsSpeed")) prefs[Keys.SHOW_GPS_SPEED] = json.getBoolean("showGpsSpeed")
                if (json.has("speedUnit")) prefs[Keys.SPEED_UNIT] = json.getString("speedUnit")
                if (json.has("temperatureUnit")) prefs[Keys.TEMPERATURE_UNIT] = json.getString("temperatureUnit")
                if (json.has("quickActionType")) {
                    val importedAction = json.getString("quickActionType")
                    prefs[Keys.QUICK_ACTION_TYPE] = if (importedAction == "TOGGLE_MUTE") {
                        QuickActionType.TOGGLE_KEEP_SCREEN_ON.name
                    } else {
                        importedAction
                    }
                }
                if (json.has("quickActionLabel")) prefs[Keys.QUICK_ACTION_LABEL] = json.getString("quickActionLabel")
                if (json.has("quickActionPackage")) prefs[Keys.QUICK_ACTION_PACKAGE] = json.getString("quickActionPackage")
                if (json.has("quickActionActivityName")) prefs[Keys.QUICK_ACTION_ACTIVITY_NAME] = json.getString("quickActionActivityName")
                if (json.has("quickActionIcon")) prefs[Keys.QUICK_ACTION_ICON] = json.getString("quickActionIcon")
                if (json.has("showWifiTile")) prefs[Keys.SHOW_WIFI_TILE] = json.getBoolean("showWifiTile")
                if (json.has("showBluetoothTile")) prefs[Keys.SHOW_BLUETOOTH_TILE] = json.getBoolean("showBluetoothTile")
                if (json.has("showHotspotTile")) prefs[Keys.SHOW_HOTSPOT_TILE] = json.getBoolean("showHotspotTile")
                if (json.has("showMobileDataTile")) prefs[Keys.SHOW_MOBILE_DATA_TILE] = json.getBoolean("showMobileDataTile")
                if (json.has("showBatteryInStatusBar")) prefs[Keys.SHOW_BATTERY_IN_STATUS_BAR] = json.getBoolean("showBatteryInStatusBar")
                if (json.has("showTopStatusBar")) prefs[Keys.SHOW_TOP_STATUS_BAR] = json.getBoolean("showTopStatusBar")
                if (json.has("autoThemeUseSunSchedule")) prefs[Keys.AUTO_THEME_USE_SUN_SCHEDULE] = json.getBoolean("autoThemeUseSunSchedule")
                if (json.has("speedometerMaxScale")) prefs[Keys.SPEEDOMETER_MAX_SCALE] = json.getInt("speedometerMaxScale")
                if (json.has("speedWarningEnabled")) prefs[Keys.SPEED_WARNING_ENABLED] = json.getBoolean("speedWarningEnabled")
                if (json.has("speedWarningLimit")) prefs[Keys.SPEED_WARNING_LIMIT] = json.getInt("speedWarningLimit").coerceIn(20, 240)
                if (json.has("autoLaunchPackage")) prefs[Keys.AUTO_LAUNCH_PACKAGE] = json.getString("autoLaunchPackage")
                if (json.has("autoLaunchDelaySeconds")) prefs[Keys.AUTO_LAUNCH_DELAY_SECONDS] = json.getInt("autoLaunchDelaySeconds").coerceIn(3, 15)
                if (json.has("dashboardSecondaryTileMode")) prefs[Keys.DASHBOARD_SECONDARY_TILE_MODE] = json.getString("dashboardSecondaryTileMode")
                if (json.has("homeAddress")) prefs[Keys.HOME_ADDRESS] = json.getString("homeAddress")
                if (json.has("hiddenPackages")) {
                    val arr = json.getJSONArray("hiddenPackages")
                    val list = (0 until arr.length()).map { arr.getString(it) }
                    prefs[Keys.HIDDEN_PACKAGES] = list.joinToString(",")
                }
                if (json.has("controlPanelPosition")) prefs[Keys.CONTROL_PANEL_POSITION] = json.getString("controlPanelPosition")
                if (json.has("ignitionAutomationEnabled")) prefs[Keys.IGNITION_AUTOMATION_ENABLED] = json.getBoolean("ignitionAutomationEnabled")
                if (json.has("sdvcEnabled")) prefs[Keys.SDVC_ENABLED] = json.getBoolean("sdvcEnabled")
                if (json.has("sdvcLevel")) prefs[Keys.SDVC_LEVEL] = json.getInt("sdvcLevel").coerceIn(1, 3)
                if (json.has("hapticFeedbackEnabled")) prefs[Keys.HAPTIC_FEEDBACK_ENABLED] = json.getBoolean("hapticFeedbackEnabled")
                if (json.has("use24HourClock")) prefs[Keys.USE_24_HOUR_CLOCK] = json.getBoolean("use24HourClock")
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun setHasCompletedOnboarding(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = completed
        }
    }
}
