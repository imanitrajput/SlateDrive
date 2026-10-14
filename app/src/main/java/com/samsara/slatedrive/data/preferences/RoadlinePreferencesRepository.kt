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
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.model.WallpaperMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "roadline_settings")

data class RoadlineSettings(
    val userName: String = "Anit",
    val vehicleBrand: VehicleBrand = VehicleBrand.DEFAULT,
    val customLogoUri: String = "",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val brightnessMode: BrightnessMode = BrightnessMode.MANUAL,
    val manualBrightness: Float = 0.70f,
    val mediaVolumePercent: Int = 70,
    val isMuted: Boolean = false,
    val favouritePackages: List<String> = emptyList(),
    val preferredNavPackage: String = "",
    val preferredMusicPackage: String = "",
    val carModeEnabled: Boolean = true,
    val keepScreenOn: Boolean = false,
    val wallpaperMode: WallpaperMode = WallpaperMode.DEFAULT_DARK_NAVY,
    val drawerSortAlphabetical: Boolean = true,
    val includeSelfInDrawer: Boolean = false,
    val showGpsSpeed: Boolean = false,
    val speedUnit: SpeedUnit = SpeedUnit.KM_H,
    val quickActionType: QuickActionType = QuickActionType.TOGGLE_KEEP_SCREEN_ON,
    val quickActionLabel: String = "Drive Mode",
    val quickActionPackage: String = "",
    val quickActionIcon: QuickActionIcon = QuickActionIcon.CAR,
    val homeAddress: String = "",
    val hiddenPackages: List<String> = emptyList()
)

class RoadlinePreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val VEHICLE_BRAND = stringPreferencesKey("vehicle_brand")
        val CUSTOM_LOGO_URI = stringPreferencesKey("custom_logo_uri")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BRIGHTNESS_MODE = stringPreferencesKey("brightness_mode")
        val MANUAL_BRIGHTNESS = floatPreferencesKey("manual_brightness")
        val MEDIA_VOLUME_PERCENT = intPreferencesKey("media_volume_percent")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val FAVOURITE_PACKAGES = stringPreferencesKey("favourite_packages")
        val PREFERRED_NAV_PACKAGE = stringPreferencesKey("preferred_nav_package")
        val PREFERRED_MUSIC_PACKAGE = stringPreferencesKey("preferred_music_package")
        val CAR_MODE_ENABLED = booleanPreferencesKey("car_mode_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        val DRAWER_SORT_ALPHABETICAL = booleanPreferencesKey("drawer_sort_alphabetical")
        val INCLUDE_SELF_IN_DRAWER = booleanPreferencesKey("include_self_in_drawer")
        val SHOW_GPS_SPEED = booleanPreferencesKey("show_gps_speed")
        val SPEED_UNIT = stringPreferencesKey("speed_unit")
        val QUICK_ACTION_TYPE = stringPreferencesKey("quick_action_type")
        val QUICK_ACTION_LABEL = stringPreferencesKey("quick_action_label")
        val QUICK_ACTION_PACKAGE = stringPreferencesKey("quick_action_package")
        val QUICK_ACTION_ICON = stringPreferencesKey("quick_action_icon")
        val HOME_ADDRESS = stringPreferencesKey("home_address")
        val HIDDEN_PACKAGES = stringPreferencesKey("hidden_packages")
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

            val brandName = prefs[Keys.VEHICLE_BRAND] ?: VehicleBrand.DEFAULT.name
            val brand = try {
                VehicleBrand.valueOf(brandName)
            } catch (e: Exception) {
                VehicleBrand.DEFAULT
            }

            val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
            val theme = try {
                ThemeMode.valueOf(themeName)
            } catch (e: Exception) {
                ThemeMode.DARK
            }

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
            val actionType = try {
                QuickActionType.valueOf(actionTypeName)
            } catch (e: Exception) {
                QuickActionType.TOGGLE_KEEP_SCREEN_ON
            }

            val actionIconName = prefs[Keys.QUICK_ACTION_ICON] ?: QuickActionIcon.CAR.name
            val actionIcon = try {
                QuickActionIcon.valueOf(actionIconName)
            } catch (e: Exception) {
                QuickActionIcon.CAR
            }

            RoadlineSettings(
                userName = prefs[Keys.USER_NAME] ?: "Anit",
                vehicleBrand = brand,
                customLogoUri = prefs[Keys.CUSTOM_LOGO_URI] ?: "",
                themeMode = theme,
                brightnessMode = brightnessMode,
                manualBrightness = prefs[Keys.MANUAL_BRIGHTNESS] ?: 0.70f,
                mediaVolumePercent = prefs[Keys.MEDIA_VOLUME_PERCENT] ?: 70,
                isMuted = prefs[Keys.IS_MUTED] ?: false,
                favouritePackages = favs,
                preferredNavPackage = prefs[Keys.PREFERRED_NAV_PACKAGE] ?: "",
                preferredMusicPackage = prefs[Keys.PREFERRED_MUSIC_PACKAGE] ?: "",
                carModeEnabled = prefs[Keys.CAR_MODE_ENABLED] ?: true,
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
                wallpaperMode = wallpaper,
                drawerSortAlphabetical = prefs[Keys.DRAWER_SORT_ALPHABETICAL] ?: true,
                includeSelfInDrawer = prefs[Keys.INCLUDE_SELF_IN_DRAWER] ?: false,
                showGpsSpeed = prefs[Keys.SHOW_GPS_SPEED] ?: false,
                speedUnit = speedUnit,
                quickActionType = actionType,
                quickActionLabel = prefs[Keys.QUICK_ACTION_LABEL] ?: "Drive Mode",
                quickActionPackage = prefs[Keys.QUICK_ACTION_PACKAGE] ?: "",
                quickActionIcon = actionIcon,
                homeAddress = prefs[Keys.HOME_ADDRESS] ?: "",
                hiddenPackages = hidden
            )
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
        val joined = packages.take(4).joinToString(",")
        context.dataStore.edit { it[Keys.FAVOURITE_PACKAGES] = joined }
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

    suspend fun setQuickActionType(type: QuickActionType) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_TYPE] = type.name }
    }

    suspend fun setQuickActionLabel(label: String) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_LABEL] = label.trim() }
    }

    suspend fun setQuickActionPackage(pkg: String) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_PACKAGE] = pkg }
    }

    suspend fun setQuickActionIcon(icon: QuickActionIcon) {
        context.dataStore.edit { it[Keys.QUICK_ACTION_ICON] = icon.name }
    }

    suspend fun setHomeAddress(address: String) {
        context.dataStore.edit { it[Keys.HOME_ADDRESS] = address.trim() }
    }

    suspend fun setHiddenPackages(packages: List<String>) {
        context.dataStore.edit { it[Keys.HIDDEN_PACKAGES] = packages.distinct().joinToString(",") }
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
}
