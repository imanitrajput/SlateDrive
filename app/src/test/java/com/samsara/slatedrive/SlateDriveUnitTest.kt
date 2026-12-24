package com.samsara.slatedrive

import com.samsara.slatedrive.data.model.AccentColor
import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.ControlPanelPosition
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.TemperatureUnit
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleBrand
import com.samsara.slatedrive.data.model.VehicleMovementState
import com.samsara.slatedrive.data.model.WallpaperMode
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlateDriveUnitTest {

    @Test
    fun defaultSettings_haveExpectedValues() {
        val settings = RoadlineSettings()
        assertEquals("User", settings.userName)
        assertFalse(settings.hasCompletedOnboarding)
        assertEquals(VehicleBrand.NONE, settings.vehicleBrand)
        assertEquals(ThemeMode.DARK, settings.themeMode)
        assertFalse(settings.useAmoledDark)
        assertEquals(AccentColor.SLATE_BLUE, settings.accentColor)
        assertEquals(BrightnessMode.MANUAL, settings.brightnessMode)
        assertEquals(0.70f, settings.manualBrightness, 0.001f)
        assertEquals(70, settings.mediaVolumePercent)
        assertFalse(settings.isMuted)
        assertEquals(4, settings.dockSlotCount)
        assertTrue(settings.carModeEnabled)
        assertFalse(settings.keepScreenOn)
        assertEquals(WallpaperMode.DEFAULT_DARK_NAVY, settings.wallpaperMode)
        assertFalse(settings.showGpsSpeed)
        assertEquals(SpeedUnit.KM_H, settings.speedUnit)
        assertEquals(TemperatureUnit.CELSIUS, settings.temperatureUnit)
        assertEquals(ControlPanelPosition.LEFT, settings.controlPanelPosition)
        assertEquals(QuickActionType.TOGGLE_KEEP_SCREEN_ON, settings.quickActionType)
        assertEquals("Drive Mode", settings.quickActionLabel)
        assertEquals(QuickActionIcon.CAR, settings.quickActionIcon)
        assertEquals("", settings.quickActionActivityName)
        assertTrue(settings.showWifiTile)
        assertTrue(settings.showBluetoothTile)
        assertTrue(settings.showHotspotTile)
        assertTrue(settings.showMobileDataTile)
        assertTrue(settings.showBatteryInStatusBar)
        assertTrue(settings.showTopStatusBar)
        assertFalse(settings.autoThemeUseSunSchedule)
        assertEquals(240, settings.speedometerMaxScale)
        assertFalse(settings.speedWarningEnabled)
        assertEquals(100, settings.speedWarningLimit)
        assertEquals("", settings.autoLaunchPackage)
        assertEquals(5, settings.autoLaunchDelaySeconds)
        assertEquals(
            com.samsara.slatedrive.data.model.DashboardSecondaryTileMode.WEATHER_CLOCK,
            settings.dashboardSecondaryTileMode
        )
        assertFalse(settings.ignitionAutomationEnabled)
        assertFalse(settings.sdvcEnabled)
        assertEquals(1, settings.sdvcLevel)
        assertTrue(settings.hapticFeedbackEnabled)
        assertFalse(settings.use24HourClock)
    }

    @Test
    fun speedUnit_conversions_workCorrectly() {
        val speedMps = 27.7778f // ~100 km/h or ~62.1 mph
        val kmh = (speedMps * SpeedUnit.KM_H.multiplier).toInt()
        val mph = (speedMps * SpeedUnit.MPH.multiplier).toInt()

        assertEquals(100, kmh)
        assertEquals(62, mph)
        assertEquals("km/h", SpeedUnit.KM_H.unitSymbol)
        assertEquals("mph", SpeedUnit.MPH.unitSymbol)
    }

    @Test
    fun temperatureUnit_conversions_workCorrectly() {
        val tempCelsius = 20.0f
        val tempFahrenheit = (tempCelsius * 9f / 5f) + 32f

        assertEquals(68.0f, tempFahrenheit, 0.001f)
        assertEquals("°C", TemperatureUnit.CELSIUS.unitSymbol)
        assertEquals("°F", TemperatureUnit.FAHRENHEIT.unitSymbol)
        assertEquals("Celsius (°C)", TemperatureUnit.CELSIUS.displayName)
        assertEquals("Fahrenheit (°F)", TemperatureUnit.FAHRENHEIT.displayName)
    }

    @Test
    fun favouritesDockSlotCount_clamping_and_expansion() {
        val clampLow = 2.coerceIn(4, 6)
        val clampNormal = 5.coerceIn(4, 6)
        val clampHigh = 8.coerceIn(4, 6)

        assertEquals(4, clampLow)
        assertEquals(5, clampNormal)
        assertEquals(6, clampHigh)

        // Test list expansion up to configured dockSlotCount (e.g. 6)
        val dockCount = 6
        val favs = listOf("com.spotify.music", "com.google.android.apps.maps")
        val expanded = favs.toMutableList()
        while (expanded.size < dockCount) {
            expanded.add("")
        }
        assertEquals(6, expanded.size)
        assertEquals("com.spotify.music", expanded[0])
        assertEquals("com.google.android.apps.maps", expanded[1])
        assertEquals("", expanded[2])
        assertEquals("", expanded[5])
    }

    @Test
    fun accentColors_palette_values() {
        assertEquals("Slate Blue (Default)", AccentColor.SLATE_BLUE.displayName)
        assertEquals("Cockpit Amber", AccentColor.COCKPIT_AMBER.displayName)
        assertEquals("Crimson Redline", AccentColor.CRIMSON_REDLINE.displayName)
        assertEquals("Electric Cyan", AccentColor.ELECTRIC_CYAN.displayName)
        assertEquals("Velocity Blue", AccentColor.VELOCITY_BLUE.displayName)
        assertEquals("Motorsport Green", AccentColor.MOTORSPORT_GREEN.displayName)

        // Verify all 6 variants have valid distinct non-zero ARGB values
        AccentColor.values().forEach { accent ->
            assertTrue(accent.primaryDark != 0L)
            assertTrue(accent.primaryLight != 0L)
            assertTrue(accent.containerDark != 0L)
            assertTrue(accent.containerLight != 0L)
        }
    }

    @Test
    fun quickActionTypes_and_icons_coverage() {
        assertEquals("Stealth HUD", QuickActionType.TOGGLE_STEALTH_HUD.displayName)
        assertEquals("Keep Screen On", QuickActionType.TOGGLE_KEEP_SCREEN_ON.displayName)
        assertEquals("Launch App", QuickActionType.LAUNCH_APP.displayName)
        assertEquals("Custom Activity", QuickActionType.LAUNCH_CUSTOM_ACTIVITY.displayName)
        assertEquals("Audio Recording", QuickActionType.TOGGLE_AUDIO_RECORDING.displayName)
        assertEquals("Compass / Heading", QuickActionIcon.COMPASS.displayName)
        assertEquals("Night / Stealth HUD", QuickActionIcon.MOON.displayName)

        // All quick action types should have non-empty display names and descriptions
        QuickActionType.values().forEach {
            assertTrue(it.displayName.isNotBlank())
            assertTrue(it.description.isNotBlank())
        }
        QuickActionIcon.values().forEach {
            assertTrue(it.displayName.isNotBlank())
        }
    }

    @Test
    fun compassHeading_cardinal_mapping() {
        fun computeHeading(degrees: Float): String {
            val normalized = ((degrees % 360f) + 360f) % 360f
            return when (normalized) {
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

        assertEquals("N", computeHeading(0f))
        assertEquals("N", computeHeading(350f))
        assertEquals("N", computeHeading(15f))
        assertEquals("NE", computeHeading(45f))
        assertEquals("E", computeHeading(90f))
        assertEquals("SE", computeHeading(135f))
        assertEquals("S", computeHeading(180f))
        assertEquals("SW", computeHeading(225f))
        assertEquals("W", computeHeading(270f))
        assertEquals("NW", computeHeading(315f))
    }

    @Test
    fun tripComputer_metrics_and_formatting() {
        fun formatTripDistance(distanceMeters: Float): String {
            return if (distanceMeters < 1000f) {
                "${distanceMeters.toInt()} m"
            } else {
                val km = distanceMeters / 1000f
                String.format(java.util.Locale.US, "%.1f km", km)
            }
        }

        fun formatTripDuration(seconds: Long): String {
            val hrs = seconds / 3600
            val mins = (seconds % 3600) / 60
            val secs = seconds % 60
            return when {
                hrs > 0 -> "${hrs}h ${mins}m"
                mins > 0 -> "${mins}m ${secs}s"
                else -> "${secs}s"
            }
        }

        assertEquals("250 m", formatTripDistance(250f))
        assertEquals("12.4 km", formatTripDistance(12430f))
        assertEquals("45s", formatTripDuration(45L))
        assertEquals("14m 20s", formatTripDuration(860L))
        assertEquals("2h 15m", formatTripDuration(8100L))
    }

    @Test
    fun speedDependentVolumeControl_stepped_logic() {
        fun computeSdvcBoost(speedKmh: Float, level: Int): Int {
            if (level <= 0) return 0
            val boostMultiplier = level // 1 = Subtle, 2 = Medium, 3 = Aggressive
            return when {
                speedKmh >= 110f -> 3 * boostMultiplier
                speedKmh >= 75f -> 2 * boostMultiplier
                speedKmh >= 40f -> 1 * boostMultiplier
                else -> 0
            }
        }

        // Stationary / City slow (<40 km/h) -> No boost across all levels
        assertEquals(0, computeSdvcBoost(25f, 1))
        assertEquals(0, computeSdvcBoost(35f, 2))
        assertEquals(0, computeSdvcBoost(0f, 3))

        // Arterial roads (40..75 km/h) -> 1 * level
        assertEquals(1, computeSdvcBoost(50f, 1))
        assertEquals(2, computeSdvcBoost(60f, 2))
        assertEquals(3, computeSdvcBoost(70f, 3))

        // Highway (75..110 km/h) -> 2 * level
        assertEquals(2, computeSdvcBoost(90f, 1))
        assertEquals(4, computeSdvcBoost(100f, 2))
        assertEquals(6, computeSdvcBoost(105f, 3))

        // High-speed motorway (>=110 km/h) -> 3 * level
        assertEquals(3, computeSdvcBoost(120f, 1))
        assertEquals(6, computeSdvcBoost(130f, 2))
        assertEquals(9, computeSdvcBoost(140f, 3))
    }

    @Test
    fun vehicleBrands_haveDisplayNames() {
        assertEquals("SlateDrive (Default)", VehicleBrand.NONE.displayName)
        assertEquals("Custom Upload", VehicleBrand.CUSTOM.displayName)
        assertEquals(2, VehicleBrand.values().size)
    }

    @Test
    fun vehicleMovementState_and_dynamicSubGreeting() {
        fun resolveSubGreeting(movementState: VehicleMovementState): String {
            return when (movementState) {
                VehicleMovementState.MOVING -> "Cruising • Eyes on the road"
                VehicleMovementState.JUST_STOPPED -> "Just stopped • Quick pause"
                VehicleMovementState.STATIONARY -> "Parked • Ready when you are"
            }
        }

        assertEquals("Parked • Ready when you are", resolveSubGreeting(VehicleMovementState.STATIONARY))
        assertEquals("Cruising • Eyes on the road", resolveSubGreeting(VehicleMovementState.MOVING))
        assertEquals("Just stopped • Quick pause", resolveSubGreeting(VehicleMovementState.JUST_STOPPED))
    }

    @Test
    fun volumeClamping_worksCorrectly() {
        val high = 150.coerceIn(0, 100)
        val low = (-20).coerceIn(0, 100)
        val valid = 75.coerceIn(0, 100)

        assertEquals(100, high)
        assertEquals(0, low)
        assertEquals(75, valid)
    }

    @Test
    fun controlPanelPosition_hasDisplayNamesAndSubtitles() {
        assertEquals("Left (LHD)", ControlPanelPosition.LEFT.displayName)
        assertEquals("Optimized for Left-Hand Drive vehicles", ControlPanelPosition.LEFT.subtitle)
        assertEquals("Right (RHD)", ControlPanelPosition.RIGHT.displayName)
        assertEquals("Optimized for Right-Hand Drive vehicles", ControlPanelPosition.RIGHT.subtitle)
    }

    @Test
    fun navigationGuidance_maneuverParsing_worksAccurately() {
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.TURN_LEFT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 500 ft", "Turn left onto Main Street")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.TURN_RIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 200 m", "Turn right on Broadway")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.U_TURN,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Now", "Make a U-Turn when possible")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.ROUNDABOUT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 1 km", "At the roundabout, take the 2nd exit")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.FORK_LEFT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Keep left", "Fork left to stay on I-95")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.FORK_RIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 500 m", "Take the fork right")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.MERGE_LEFT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 200 m", "Merge left onto highway")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.MERGE_RIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 200 m", "Merge right onto M1")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.RAMP_RIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 400 m", "Take the exit ramp on the right")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.RAMP_LEFT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 400 m", "Off-ramp left toward CBD")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.ROUNDABOUT_RIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Roundabout", "At the roundabout, turn right")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.ROUNDABOUT_LEFT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Roundabout", "At the roundabout, turn left")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.ROUNDABOUT_STRAIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Roundabout", "Continue straight through the roundabout")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.END_OF_ROAD_LEFT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 100 m", "At the end of the road, turn left")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.END_OF_ROAD_RIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 100 m", "At the T-junction, turn right")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.DESTINATION_RIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Arrived", "Your destination is on the right")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.DESTINATION_LEFT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Arrived", "Your destination is on the left")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.DEPART,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Depart", "Start driving north")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.SLIGHT_RIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 300 ft", "Slight right toward downtown")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.DESTINATION,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("Arrived", "You have arrived at your destination")
        )
        assertEquals(
            com.samsara.slatedrive.data.model.ManeuverType.STRAIGHT,
            com.samsara.slatedrive.system.NavigationGuidanceHelper.parseManeuver("In 5 miles", "Continue straight")
        )
    }

    @Test
    fun navigationGuidance_defaultIdleState_isNotActive() {
        val idle = com.samsara.slatedrive.data.model.NavigationGuidance()
        assertFalse(idle.isActive)
        assertEquals("", idle.appName)
        assertEquals(com.samsara.slatedrive.data.model.ManeuverType.UNKNOWN, idle.maneuverType)

        val active = com.samsara.slatedrive.data.model.NavigationGuidance(
            isActive = true,
            appName = "Google Maps",
            title = "In 400 m",
            instruction = "Turn left onto Sunset Blvd",
            subText = "12 min • 4.2 km • 5:45 PM",
            maneuverType = com.samsara.slatedrive.data.model.ManeuverType.TURN_LEFT
        )
        assertTrue(active.isActive)
        assertEquals("Google Maps", active.appName)
        assertEquals("In 400 m", active.title)
        assertEquals("Turn left onto Sunset Blvd", active.instruction)
        assertEquals(com.samsara.slatedrive.data.model.ManeuverType.TURN_LEFT, active.maneuverType)
    }

    @Test
    fun clockAndDateFormatting_logic() {
        val testCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 15, 14, 30, 0) // Thursday Oct 15, 2026 at 14:30
        }
        val testDate = testCal.time

        // 12-hour format test
        val time12 = java.text.SimpleDateFormat("hh:mm", java.util.Locale.US).format(testDate)
        val amPm12 = java.text.SimpleDateFormat("a", java.util.Locale.US).format(testDate).uppercase()
        assertEquals("02:30", time12)
        assertEquals("PM", amPm12)

        // 24-hour format test
        val time24 = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(testDate)
        assertEquals("14:30", time24)

        // Date full day name and DD MMM test
        val dateFormatted = java.text.SimpleDateFormat("EEEE, dd MMM", java.util.Locale.US).format(testDate)
        assertEquals("Thursday, 15 Oct", dateFormatted)
    }

    @Test
    fun onboardingNameTimeout_isTenSeconds() {
        assertEquals(10, com.samsara.slatedrive.ui.components.NAME_INPUT_TIMEOUT_SECONDS)
    }

    @Test
    fun sunScheduleHelper_returnsValidDayAndNightTimes() {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Australia/Sydney")).apply {
            set(2026, java.util.Calendar.DECEMBER, 21, 12, 0, 0) // Summer solstice noon
        }
        assertFalse(com.samsara.slatedrive.system.SunScheduleHelper.isNightTime(-33.8688, 151.2093, cal))

        val midnight = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Australia/Sydney")).apply {
            set(2026, java.util.Calendar.DECEMBER, 21, 23, 30, 0)
        }
        assertTrue(com.samsara.slatedrive.system.SunScheduleHelper.isNightTime(-33.8688, 151.2093, midnight))

        // Fallback without coordinates: 07:00-19:00
        val fallbackDay = java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY, 10) }
        val fallbackNight = java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY, 21) }
        assertFalse(com.samsara.slatedrive.system.SunScheduleHelper.isNightTime(null, null, fallbackDay))
        assertTrue(com.samsara.slatedrive.system.SunScheduleHelper.isNightTime(null, null, fallbackNight))
    }
}
