package com.samsara.slatedrive

import com.samsara.slatedrive.data.model.BrightnessMode
import com.samsara.slatedrive.data.model.QuickActionIcon
import com.samsara.slatedrive.data.model.QuickActionType
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.ThemeMode
import com.samsara.slatedrive.data.model.VehicleBrand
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
        assertEquals("Anit", settings.userName)
        assertEquals(VehicleBrand.DEFAULT, settings.vehicleBrand)
        assertEquals(ThemeMode.DARK, settings.themeMode)
        assertEquals(BrightnessMode.MANUAL, settings.brightnessMode)
        assertEquals(0.70f, settings.manualBrightness, 0.001f)
        assertEquals(70, settings.mediaVolumePercent)
        assertFalse(settings.isMuted)
        assertTrue(settings.carModeEnabled)
        assertFalse(settings.keepScreenOn)
        assertEquals(WallpaperMode.DEFAULT_DARK_NAVY, settings.wallpaperMode)
        assertFalse(settings.showGpsSpeed)
        assertEquals(SpeedUnit.KM_H, settings.speedUnit)
        assertEquals(QuickActionType.TOGGLE_KEEP_SCREEN_ON, settings.quickActionType)
        assertEquals("Drive Mode", settings.quickActionLabel)
        assertEquals(QuickActionIcon.CAR, settings.quickActionIcon)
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
    fun favouritesList_preservesFourSlots() {
        val favs = listOf("com.app1", "com.app2")
        val mutable = favs.toMutableList()
        while (mutable.size < 4) {
            mutable.add("")
        }
        assertEquals(4, mutable.size)
        assertEquals("com.app1", mutable[0])
        assertEquals("com.app2", mutable[1])
        assertEquals("", mutable[2])
        assertEquals("", mutable[3])

        // Test reorder
        val item = mutable.removeAt(0)
        mutable.add(1, item)
        assertEquals("com.app2", mutable[0])
        assertEquals("com.app1", mutable[1])
    }

    @Test
    fun vehicleBrands_haveDisplayNames() {
        assertEquals("App Icon", VehicleBrand.DEFAULT.displayName)
        assertEquals("Mazda", VehicleBrand.MAZDA.displayName)
        assertEquals("BMW", VehicleBrand.BMW.displayName)
        assertEquals("Mercedes-Benz", VehicleBrand.MERCEDES.displayName)
        assertEquals("Ford", VehicleBrand.FORD.displayName)
        assertEquals("Nissan", VehicleBrand.NISSAN.displayName)
        assertEquals("Custom Logo", VehicleBrand.CUSTOM.displayName)
        assertEquals("No Logo", VehicleBrand.NONE.displayName)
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
}
