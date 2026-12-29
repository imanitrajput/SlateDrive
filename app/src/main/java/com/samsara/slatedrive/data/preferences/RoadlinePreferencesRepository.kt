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
import com.samsara.slatedrive.data.model.EmblemCropMode
import com.samsara.slatedrive.data.model.EmblemCropShape
import com.samsara.slatedrive.data.model.JourneyProgressPlacement
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SidebarHeaderPosition
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SpeedometerStyle
import com.samsara.slatedrive.data.model.SpeedometerTickDensity
import com.samsara.slatedrive.data.model.SubgreetingStyle
import com.samsara.slatedrive.data.model.TemperatureUnit
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.ThreeTileLayout
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.model.WallpaperMode
import com.samsara.slatedrive.ui.speedometer.GaugeGeometry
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
    val use24HourClock: Boolean = false,
    // ── v2.0: Dynamic Bento Dashboard Grid ──
    val showSpeedometerTile: Boolean = true,
    val showSecondaryTile: Boolean = true,
    val showNavigationTile: Boolean = true,
    val showMediaTile: Boolean = true,
    val threeTileLayout: ThreeTileLayout = ThreeTileLayout.TOP_HERO,
    // ── v2.0: Speedometer Engine & Styles ──
    val speedometerStyle: SpeedometerStyle = SpeedometerStyle.HYBRID_ANALOGUE,
    val speedometerTickDensity: SpeedometerTickDensity = SpeedometerTickDensity.STANDARD,
    val speedometerShowDigital: Boolean = true,
    val speedometerShowGpsStatus: Boolean = true,
    val speedometerShowCompass: Boolean = true,
    val speedometerSmoothingEnabled: Boolean = true,
    val speedometerVintageWarmAccent: Boolean = false,
    // ── v2.0: Navigation Journey Progress ──
    val showJourneyProgress: Boolean = true,
    val journeyProgressPlacement: JourneyProgressPlacement = JourneyProgressPlacement.BOTH,
    val allowEstimatedJourneyProgress: Boolean = true,
    val showJourneyDistance: Boolean = true,
    val showJourneyDuration: Boolean = true,
    val showJourneyEta: Boolean = true,
    // ── v2.0: Performance & Accessibility ──
    val reducedAnimations: Boolean = false,
    val lowPerformanceMode: Boolean = false,
    // ── v2.0: Emblem Fine Adjustment & Subgreetings ──
    val emblemScale: Float = 1.0f,
    val emblemOffsetX: Float = 0.0f,
    val emblemOffsetY: Float = 0.0f,
    val emblemCropMode: EmblemCropMode = EmblemCropMode.FIT,
    val emblemCropShape: EmblemCropShape = EmblemCropShape.ROUNDED,
    val subgreetingStyle: SubgreetingStyle = SubgreetingStyle.PLAYFUL,
    val sidebarHeaderPosition: SidebarHeaderPosition = SidebarHeaderPosition.TOP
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
        val SHOW_SPEEDOMETER_TILE = booleanPreferencesKey("show_speedometer_tile")
        val SHOW_SECONDARY_TILE = booleanPreferencesKey("show_secondary_tile")
        val SHOW_NAVIGATION_TILE = booleanPreferencesKey("show_navigation_tile")
        val SHOW_MEDIA_TILE = booleanPreferencesKey("show_media_tile")
        val THREE_TILE_LAYOUT = stringPreferencesKey("three_tile_layout")
        val SPEEDOMETER_STYLE = stringPreferencesKey("speedometer_style")
        val SPEEDOMETER_TICK_DENSITY = stringPreferencesKey("speedometer_tick_density")
        val SPEEDOMETER_SHOW_DIGITAL = booleanPreferencesKey("speedometer_show_digital")
        val SPEEDOMETER_SHOW_GPS_STATUS = booleanPreferencesKey("speedometer_show_gps_status")
        val SPEEDOMETER_SHOW_COMPASS = booleanPreferencesKey("speedometer_show_compass")
        val SPEEDOMETER_SMOOTHING_ENABLED = booleanPreferencesKey("speedometer_smoothing_enabled")
        val SPEEDOMETER_VINTAGE_WARM_ACCENT = booleanPreferencesKey("speedometer_vintage_warm_accent")
        val SHOW_JOURNEY_PROGRESS = booleanPreferencesKey("show_journey_progress")
        val JOURNEY_PROGRESS_PLACEMENT = stringPreferencesKey("journey_progress_placement")
        val ALLOW_ESTIMATED_JOURNEY_PROGRESS = booleanPreferencesKey("allow_estimated_journey_progress")
        val SHOW_JOURNEY_DISTANCE = booleanPreferencesKey("show_journey_distance")
        val SHOW_JOURNEY_DURATION = booleanPreferencesKey("show_journey_duration")
        val SHOW_JOURNEY_ETA = booleanPreferencesKey("show_journey_eta")
        val REDUCED_ANIMATIONS = booleanPreferencesKey("reduced_animations")
        val LOW_PERFORMANCE_MODE = booleanPreferencesKey("low_performance_mode")
        val EMBLEM_SCALE = floatPreferencesKey("emblem_scale")
        val EMBLEM_OFFSET_X = floatPreferencesKey("emblem_offset_x")
        val EMBLEM_OFFSET_Y = floatPreferencesKey("emblem_offset_y")
        val EMBLEM_CROP_MODE = stringPreferencesKey("emblem_crop_mode")
        val EMBLEM_CROP_SHAPE = stringPreferencesKey("emblem_crop_shape")
        val SUBGREETING_STYLE = stringPreferencesKey("subgreeting_style")
        val SIDEBAR_HEADER_POSITION = stringPreferencesKey("sidebar_header_position")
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
            val maxScale = GaugeGeometry.clampMaxScale(rawScale, speedUnit)

            val threeTileLayout = safeEnum(prefs[Keys.THREE_TILE_LAYOUT], ThreeTileLayout.TOP_HERO)
            val speedometerStyle = safeEnum(prefs[Keys.SPEEDOMETER_STYLE], SpeedometerStyle.HYBRID_ANALOGUE)
            val speedometerTickDensity = safeEnum(prefs[Keys.SPEEDOMETER_TICK_DENSITY], SpeedometerTickDensity.STANDARD)
            val journeyPlacement = safeEnum(prefs[Keys.JOURNEY_PROGRESS_PLACEMENT], JourneyProgressPlacement.BOTH)
            val emblemCropMode = safeEnum(prefs[Keys.EMBLEM_CROP_MODE], EmblemCropMode.FIT)
            val emblemCropShape = safeEnum(prefs[Keys.EMBLEM_CROP_SHAPE], EmblemCropShape.ROUNDED)
            val subgreetingStyle = safeEnum(prefs[Keys.SUBGREETING_STYLE], SubgreetingStyle.PLAYFUL)
            val sidebarHeaderPosition = safeEnum(prefs[Keys.SIDEBAR_HEADER_POSITION], SidebarHeaderPosition.TOP)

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
                use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
                showSpeedometerTile = prefs[Keys.SHOW_SPEEDOMETER_TILE] ?: true,
                showSecondaryTile = prefs[Keys.SHOW_SECONDARY_TILE] ?: true,
                showNavigationTile = prefs[Keys.SHOW_NAVIGATION_TILE] ?: true,
                showMediaTile = prefs[Keys.SHOW_MEDIA_TILE] ?: true,
                threeTileLayout = threeTileLayout,
                speedometerStyle = speedometerStyle,
                speedometerTickDensity = speedometerTickDensity,
                speedometerShowDigital = prefs[Keys.SPEEDOMETER_SHOW_DIGITAL] ?: true,
                speedometerShowGpsStatus = prefs[Keys.SPEEDOMETER_SHOW_GPS_STATUS] ?: true,
                speedometerShowCompass = prefs[Keys.SPEEDOMETER_SHOW_COMPASS] ?: true,
                speedometerSmoothingEnabled = prefs[Keys.SPEEDOMETER_SMOOTHING_ENABLED] ?: true,
                speedometerVintageWarmAccent = prefs[Keys.SPEEDOMETER_VINTAGE_WARM_ACCENT] ?: false,
                showJourneyProgress = prefs[Keys.SHOW_JOURNEY_PROGRESS] ?: true,
                journeyProgressPlacement = journeyPlacement,
                allowEstimatedJourneyProgress = prefs[Keys.ALLOW_ESTIMATED_JOURNEY_PROGRESS] ?: true,
                showJourneyDistance = prefs[Keys.SHOW_JOURNEY_DISTANCE] ?: true,
                showJourneyDuration = prefs[Keys.SHOW_JOURNEY_DURATION] ?: true,
                showJourneyEta = prefs[Keys.SHOW_JOURNEY_ETA] ?: true,
                reducedAnimations = prefs[Keys.REDUCED_ANIMATIONS] ?: false,
                lowPerformanceMode = prefs[Keys.LOW_PERFORMANCE_MODE] ?: false,
                emblemScale = (prefs[Keys.EMBLEM_SCALE] ?: 1.0f).coerceIn(0.4f, 2.5f),
                emblemOffsetX = (prefs[Keys.EMBLEM_OFFSET_X] ?: 0.0f).coerceIn(-1.0f, 1.0f),
                emblemOffsetY = (prefs[Keys.EMBLEM_OFFSET_Y] ?: 0.0f).coerceIn(-1.0f, 1.0f),
                emblemCropMode = emblemCropMode,
                emblemCropShape = emblemCropShape,
                subgreetingStyle = subgreetingStyle,
                sidebarHeaderPosition = sidebarHeaderPosition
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
        val valid = if (scale in GaugeGeometry.ALL_VALID_SCALES) scale else 240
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

    suspend fun setShowSpeedometerTile(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SPEEDOMETER_TILE] = show }
    }

    suspend fun setShowSecondaryTile(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SECONDARY_TILE] = show }
    }

    suspend fun setShowNavigationTile(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_NAVIGATION_TILE] = show }
    }

    suspend fun setShowMediaTile(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_MEDIA_TILE] = show }
    }

    suspend fun setThreeTileLayout(layout: ThreeTileLayout) {
        context.dataStore.edit { it[Keys.THREE_TILE_LAYOUT] = layout.name }
    }

    suspend fun setSpeedometerStyle(style: SpeedometerStyle) {
        context.dataStore.edit { it[Keys.SPEEDOMETER_STYLE] = style.name }
    }

    suspend fun setSpeedometerTickDensity(density: SpeedometerTickDensity) {
        context.dataStore.edit { it[Keys.SPEEDOMETER_TICK_DENSITY] = density.name }
    }

    suspend fun setSpeedometerShowDigital(show: Boolean) {
        context.dataStore.edit { it[Keys.SPEEDOMETER_SHOW_DIGITAL] = show }
    }

    suspend fun setSpeedometerShowGpsStatus(show: Boolean) {
        context.dataStore.edit { it[Keys.SPEEDOMETER_SHOW_GPS_STATUS] = show }
    }

    suspend fun setSpeedometerShowCompass(show: Boolean) {
        context.dataStore.edit { it[Keys.SPEEDOMETER_SHOW_COMPASS] = show }
    }

    suspend fun setSpeedometerSmoothingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SPEEDOMETER_SMOOTHING_ENABLED] = enabled }
    }

    suspend fun setSpeedometerVintageWarmAccent(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SPEEDOMETER_VINTAGE_WARM_ACCENT] = enabled }
    }

    suspend fun resetSpeedometerDefaults() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SPEEDOMETER_STYLE] = SpeedometerStyle.HYBRID_ANALOGUE.name
            prefs[Keys.SPEEDOMETER_MAX_SCALE] = 240
            prefs[Keys.SPEEDOMETER_TICK_DENSITY] = SpeedometerTickDensity.STANDARD.name
            prefs[Keys.SPEEDOMETER_SHOW_DIGITAL] = true
            prefs[Keys.SPEEDOMETER_SHOW_GPS_STATUS] = true
            prefs[Keys.SPEEDOMETER_SHOW_COMPASS] = true
            prefs[Keys.SPEEDOMETER_SMOOTHING_ENABLED] = true
            prefs[Keys.SPEEDOMETER_VINTAGE_WARM_ACCENT] = false
            prefs[Keys.SPEED_WARNING_ENABLED] = false
            prefs[Keys.SPEED_WARNING_LIMIT] = 100
        }
    }

    suspend fun setShowJourneyProgress(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_JOURNEY_PROGRESS] = show }
    }

    suspend fun setJourneyProgressPlacement(placement: JourneyProgressPlacement) {
        context.dataStore.edit { it[Keys.JOURNEY_PROGRESS_PLACEMENT] = placement.name }
    }

    suspend fun setAllowEstimatedJourneyProgress(allow: Boolean) {
        context.dataStore.edit { it[Keys.ALLOW_ESTIMATED_JOURNEY_PROGRESS] = allow }
    }

    suspend fun setShowJourneyDistance(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_JOURNEY_DISTANCE] = show }
    }

    suspend fun setShowJourneyDuration(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_JOURNEY_DURATION] = show }
    }

    suspend fun setShowJourneyEta(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_JOURNEY_ETA] = show }
    }

    suspend fun setReducedAnimations(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_ANIMATIONS] = enabled }
    }

    suspend fun setLowPerformanceMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LOW_PERFORMANCE_MODE] = enabled }
    }

    suspend fun setEmblemScale(scale: Float) {
        context.dataStore.edit { it[Keys.EMBLEM_SCALE] = scale.coerceIn(0.4f, 2.5f) }
    }

    suspend fun setEmblemOffset(offsetX: Float, offsetY: Float) {
        context.dataStore.edit {
            it[Keys.EMBLEM_OFFSET_X] = offsetX.coerceIn(-1.0f, 1.0f)
            it[Keys.EMBLEM_OFFSET_Y] = offsetY.coerceIn(-1.0f, 1.0f)
        }
    }

    suspend fun setEmblemCropMode(mode: EmblemCropMode) {
        context.dataStore.edit { it[Keys.EMBLEM_CROP_MODE] = mode.name }
    }

    suspend fun setEmblemCropShape(shape: EmblemCropShape) {
        context.dataStore.edit { it[Keys.EMBLEM_CROP_SHAPE] = shape.name }
    }

    suspend fun resetEmblemTransform() {
        context.dataStore.edit {
            it[Keys.EMBLEM_SCALE] = 1.0f
            it[Keys.EMBLEM_OFFSET_X] = 0.0f
            it[Keys.EMBLEM_OFFSET_Y] = 0.0f
            it[Keys.EMBLEM_CROP_MODE] = EmblemCropMode.FIT.name
            it[Keys.EMBLEM_CROP_SHAPE] = EmblemCropShape.ROUNDED.name
        }
    }

    suspend fun setSubgreetingStyle(style: SubgreetingStyle) {
        context.dataStore.edit { it[Keys.SUBGREETING_STYLE] = style.name }
    }

    suspend fun setSidebarHeaderPosition(position: SidebarHeaderPosition) {
        context.dataStore.edit { it[Keys.SIDEBAR_HEADER_POSITION] = position.name }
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
        json.put("showSpeedometerTile", settings.showSpeedometerTile)
        json.put("showSecondaryTile", settings.showSecondaryTile)
        json.put("showNavigationTile", settings.showNavigationTile)
        json.put("showMediaTile", settings.showMediaTile)
        json.put("threeTileLayout", settings.threeTileLayout.name)
        json.put("speedometerStyle", settings.speedometerStyle.name)
        json.put("speedometerTickDensity", settings.speedometerTickDensity.name)
        json.put("speedometerShowDigital", settings.speedometerShowDigital)
        json.put("speedometerShowGpsStatus", settings.speedometerShowGpsStatus)
        json.put("speedometerShowCompass", settings.speedometerShowCompass)
        json.put("speedometerSmoothingEnabled", settings.speedometerSmoothingEnabled)
        json.put("speedometerVintageWarmAccent", settings.speedometerVintageWarmAccent)
        json.put("showJourneyProgress", settings.showJourneyProgress)
        json.put("journeyProgressPlacement", settings.journeyProgressPlacement.name)
        json.put("allowEstimatedJourneyProgress", settings.allowEstimatedJourneyProgress)
        json.put("showJourneyDistance", settings.showJourneyDistance)
        json.put("showJourneyDuration", settings.showJourneyDuration)
        json.put("showJourneyEta", settings.showJourneyEta)
        json.put("reducedAnimations", settings.reducedAnimations)
        json.put("lowPerformanceMode", settings.lowPerformanceMode)
        json.put("emblemScale", settings.emblemScale.toDouble())
        json.put("emblemOffsetX", settings.emblemOffsetX.toDouble())
        json.put("emblemOffsetY", settings.emblemOffsetY.toDouble())
        json.put("emblemCropMode", settings.emblemCropMode.name)
        json.put("emblemCropShape", settings.emblemCropShape.name)
        json.put("subgreetingStyle", settings.subgreetingStyle.name)
        json.put("sidebarHeaderPosition", settings.sidebarHeaderPosition.name)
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
                if (json.has("showSpeedometerTile")) prefs[Keys.SHOW_SPEEDOMETER_TILE] = json.getBoolean("showSpeedometerTile")
                if (json.has("showSecondaryTile")) prefs[Keys.SHOW_SECONDARY_TILE] = json.getBoolean("showSecondaryTile")
                if (json.has("showNavigationTile")) prefs[Keys.SHOW_NAVIGATION_TILE] = json.getBoolean("showNavigationTile")
                if (json.has("showMediaTile")) prefs[Keys.SHOW_MEDIA_TILE] = json.getBoolean("showMediaTile")
                if (json.has("threeTileLayout")) prefs[Keys.THREE_TILE_LAYOUT] = json.getString("threeTileLayout")
                if (json.has("speedometerStyle")) prefs[Keys.SPEEDOMETER_STYLE] = json.getString("speedometerStyle")
                if (json.has("speedometerTickDensity")) prefs[Keys.SPEEDOMETER_TICK_DENSITY] = json.getString("speedometerTickDensity")
                if (json.has("speedometerShowDigital")) prefs[Keys.SPEEDOMETER_SHOW_DIGITAL] = json.getBoolean("speedometerShowDigital")
                if (json.has("speedometerShowGpsStatus")) prefs[Keys.SPEEDOMETER_SHOW_GPS_STATUS] = json.getBoolean("speedometerShowGpsStatus")
                if (json.has("speedometerShowCompass")) prefs[Keys.SPEEDOMETER_SHOW_COMPASS] = json.getBoolean("speedometerShowCompass")
                if (json.has("speedometerSmoothingEnabled")) prefs[Keys.SPEEDOMETER_SMOOTHING_ENABLED] = json.getBoolean("speedometerSmoothingEnabled")
                if (json.has("speedometerVintageWarmAccent")) prefs[Keys.SPEEDOMETER_VINTAGE_WARM_ACCENT] = json.getBoolean("speedometerVintageWarmAccent")
                if (json.has("showJourneyProgress")) prefs[Keys.SHOW_JOURNEY_PROGRESS] = json.getBoolean("showJourneyProgress")
                if (json.has("journeyProgressPlacement")) prefs[Keys.JOURNEY_PROGRESS_PLACEMENT] = json.getString("journeyProgressPlacement")
                if (json.has("allowEstimatedJourneyProgress")) prefs[Keys.ALLOW_ESTIMATED_JOURNEY_PROGRESS] = json.getBoolean("allowEstimatedJourneyProgress")
                if (json.has("showJourneyDistance")) prefs[Keys.SHOW_JOURNEY_DISTANCE] = json.getBoolean("showJourneyDistance")
                if (json.has("showJourneyDuration")) prefs[Keys.SHOW_JOURNEY_DURATION] = json.getBoolean("showJourneyDuration")
                if (json.has("showJourneyEta")) prefs[Keys.SHOW_JOURNEY_ETA] = json.getBoolean("showJourneyEta")
                if (json.has("reducedAnimations")) prefs[Keys.REDUCED_ANIMATIONS] = json.getBoolean("reducedAnimations")
                if (json.has("lowPerformanceMode")) prefs[Keys.LOW_PERFORMANCE_MODE] = json.getBoolean("lowPerformanceMode")
                if (json.has("emblemScale")) prefs[Keys.EMBLEM_SCALE] = json.getDouble("emblemScale").toFloat().coerceIn(0.4f, 2.5f)
                if (json.has("emblemOffsetX")) prefs[Keys.EMBLEM_OFFSET_X] = json.getDouble("emblemOffsetX").toFloat().coerceIn(-1.0f, 1.0f)
                if (json.has("emblemOffsetY")) prefs[Keys.EMBLEM_OFFSET_Y] = json.getDouble("emblemOffsetY").toFloat().coerceIn(-1.0f, 1.0f)
                if (json.has("emblemCropMode")) prefs[Keys.EMBLEM_CROP_MODE] = json.getString("emblemCropMode")
                if (json.has("emblemCropShape")) prefs[Keys.EMBLEM_CROP_SHAPE] = json.getString("emblemCropShape")
                if (json.has("subgreetingStyle")) prefs[Keys.SUBGREETING_STYLE] = json.getString("subgreetingStyle")
                if (json.has("sidebarHeaderPosition")) prefs[Keys.SIDEBAR_HEADER_POSITION] = json.getString("sidebarHeaderPosition")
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

    companion object {
        inline fun <reified T : Enum<T>> safeEnum(name: String?, fallback: T): T {
            if (name.isNullOrBlank()) return fallback
            return try {
                enumValueOf<T>(name)
            } catch (_: IllegalArgumentException) {
                fallback
            }
        }
    }
}
