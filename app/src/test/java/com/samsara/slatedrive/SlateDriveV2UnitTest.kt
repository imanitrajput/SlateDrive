package com.samsara.slatedrive

import com.samsara.slatedrive.data.model.JourneyProgressPlacement
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.data.model.SpeedometerStyle
import com.samsara.slatedrive.data.model.SpeedometerTickDensity
import com.samsara.slatedrive.data.model.ThreeTileLayout
import com.samsara.slatedrive.data.preferences.RoadlinePreferencesRepository
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.system.NavigationJourneyProcessor
import com.samsara.slatedrive.system.NavigationNotificationSnapshot
import com.samsara.slatedrive.ui.dashboard.DashboardBentoTile
import com.samsara.slatedrive.ui.dashboard.DashboardGridLayout
import com.samsara.slatedrive.ui.speedometer.GaugeGeometry
import com.samsara.slatedrive.ui.speedometer.GpsSpeedQuality
import com.samsara.slatedrive.ui.speedometer.previewSpeedometerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlateDriveV2UnitTest {

    // ── Gauge Math & GPS Quality ─────────────────────────────────────────────
    @Test
    fun gaugeGeometry_angles_zero_midpoint_max_overMax() {
        assertEquals(135f, GaugeGeometry.speedToAngleDeg(0f, 240), 0.01f)
        assertEquals(270f, GaugeGeometry.speedToAngleDeg(120f, 240), 0.01f)
        assertEquals(405f, GaugeGeometry.speedToAngleDeg(240f, 240), 0.01f)
        // Over-max clamps dial angle while numeric readout keeps real value
        assertEquals(405f, GaugeGeometry.speedToAngleDeg(310f, 240), 0.01f)
        assertEquals("310", GaugeGeometry.formatDigitalSpeed(310f))
        // Negative / unavailable clamps fraction to 0 and formats as --
        assertEquals(135f, GaugeGeometry.speedToAngleDeg(null, 240), 0.01f)
        assertEquals("--", GaugeGeometry.formatDigitalSpeed(null))
        assertEquals("--", GaugeGeometry.formatDigitalSpeed(-5f))
        assertEquals("--", GaugeGeometry.formatDigitalSpeed(Float.NaN))
    }

    @Test
    fun gaugeGeometry_pointOnCircle_alignsWithScreenCoordinates() {
        // 270 deg = straight up in Android screen coordinates (x right, y down)
        val (topX, topY) = GaugeGeometry.pointOnCircle(100f, 100f, 50f, 270f)
        assertEquals(100f, topX, 0.01f)
        assertEquals(50f, topY, 0.01f)

        // 0 deg = straight right
        val (rightX, rightY) = GaugeGeometry.pointOnCircle(100f, 100f, 50f, 0f)
        assertEquals(150f, rightX, 0.01f)
        assertEquals(100f, rightY, 0.01f)
    }

    @Test
    fun gaugeGeometry_invalidAndStaleGpsQuality() {
        assertEquals(
            GpsSpeedQuality.OFF,
            GaugeGeometry.resolveGpsStatus(false, false, null, null, 10_000L)
        )
        assertEquals(
            GpsSpeedQuality.SEARCHING,
            GaugeGeometry.resolveGpsStatus(true, false, null, null, 10_000L)
        )
        assertEquals(
            GpsSpeedQuality.UNAVAILABLE,
            GaugeGeometry.resolveGpsStatus(true, true, null, 9_000L, 10_000L)
        )
        assertEquals(
            GpsSpeedQuality.UNAVAILABLE,
            GaugeGeometry.resolveGpsStatus(true, true, -1f, 9_000L, 10_000L)
        )
        assertEquals(
            GpsSpeedQuality.STALE,
            GaugeGeometry.resolveGpsStatus(true, true, 10f, 1_000L, 20_000L)
        )
        assertEquals(
            GpsSpeedQuality.VALID,
            GaugeGeometry.resolveGpsStatus(true, true, 0f, 9_000L, 10_000L)
        )
        assertNull(GaugeGeometry.convertSpeedMps(Float.POSITIVE_INFINITY, SpeedUnit.KM_H))
        assertNull(GaugeGeometry.convertSpeedMps(-2f, SpeedUnit.MPH))
        assertEquals("0", GaugeGeometry.formatDigitalSpeed(0f))
    }

    @Test
    fun previewSpeedometerState_isStrictlyMarkedPreview() {
        val state = previewSpeedometerState(68f, SpeedUnit.KM_H)
        assertTrue(state.isPreview)
        assertEquals(68f, state.displaySpeed(SpeedUnit.KM_H)!!, 0.1f)
    }

    // ── Navigation Journey Progress ──────────────────────────────────────────
    @Test
    fun navigationJourney_parsesRouteSummary_withLocalizedDecimalsAndFormats() {
        val metric = NavigationJourneyProcessor.parseRouteSummary("18 min • 12,4 km • 7:15 PM")
        assertEquals(12_400L, metric.remainingDistanceMeters)
        assertEquals(18L * 60L, metric.remainingDurationSeconds)
        assertEquals("7:15 PM", metric.estimatedArrivalText)

        val imperial = NavigationJourneyProcessor.parseRouteSummary("1 hr 12 min · 42.5 mi · Arrive 19:45")
        assertEquals(68_397L, imperial.remainingDistanceMeters)
        assertEquals(72L * 60L, imperial.remainingDurationSeconds)
        assertEquals("19:45", imperial.estimatedArrivalText)

        val metersOnly = NavigationJourneyProcessor.parseRouteSummary("3 min • 850 m")
        assertEquals(850L, metersOnly.remainingDistanceMeters)
        assertEquals(180L, metersOnly.remainingDurationSeconds)
        assertNull(metersOnly.estimatedArrivalText)
    }

    @Test
    fun navigationJourney_neverConfusesNextTurnDistanceWithRouteRemaining() {
        val processor = NavigationJourneyProcessor()
        val state = processor.process(
            NavigationNotificationSnapshot(
                packageName = "com.google.android.apps.maps",
                appName = "Maps",
                title = "200 m", // Next-turn distance only!
                text = "Turn left onto Main St",
                subText = "Arrive 7:15 PM" // No total remaining route distance
            ),
            nowElapsedMs = 1_000L,
            allowEstimated = true
        )
        assertNull(state.remainingDistanceMeters)
        assertNull(state.progress)
        assertEquals("7:15 PM", state.estimatedArrivalText)
    }

    @Test
    fun navigationJourney_confirmedVsEstimated_andRerouteRebase() {
        val processor = NavigationJourneyProcessor()

        // Estimated baseline captured from first remaining route distance
        val s1 = processor.process(
            NavigationNotificationSnapshot(
                packageName = "com.google.android.apps.maps",
                appName = "Maps",
                title = "300 m",
                text = "Continue straight",
                subText = "30 min • 20 km • 7:30 PM",
                notificationKey = "nav-1"
            ),
            nowElapsedMs = 1_000L,
            allowEstimated = true
        )
        assertTrue(s1.progressIsEstimated)
        assertNull(s1.totalDistanceMeters)
        assertEquals(0f, s1.progress!!, 0.001f)

        val s2 = processor.process(
            NavigationNotificationSnapshot(
                packageName = "com.google.android.apps.maps",
                appName = "Maps",
                title = "1 km",
                text = "Stay on highway",
                subText = "15 min • 10 km • 7:30 PM",
                notificationKey = "nav-1"
            ),
            nowElapsedMs = 5_000L,
            allowEstimated = true
        )
        assertTrue(s2.progressIsEstimated)
        assertEquals(0.5f, s2.progress!!, 0.01f)

        // Reroute increases remaining distance above baseline -> rebases, progress drops to 0%
        val s3 = processor.process(
            NavigationNotificationSnapshot(
                packageName = "com.google.android.apps.maps",
                appName = "Maps",
                title = "500 m",
                text = "Rerouting",
                subText = "40 min • 28 km • 7:45 PM",
                notificationKey = "nav-1"
            ),
            nowElapsedMs = 8_000L,
            allowEstimated = true
        )
        assertEquals(0f, s3.progress!!, 0.001f)
        assertTrue(s3.progressIsEstimated)

        // Confirmed structured EXTRA_PROGRESS overrides estimation
        val confirmed = processor.process(
            NavigationNotificationSnapshot(
                packageName = "com.example.nav",
                appName = "Example Nav",
                title = "200 m",
                text = "Keep left",
                subText = "10 min • 5 km • 8:00 PM",
                progressCurrent = 50,
                progressMax = 100,
                progressIndeterminate = false,
                notificationKey = "nav-2"
            ),
            nowElapsedMs = 10_000L,
            allowEstimated = false
        )
        assertFalse(confirmed.progressIsEstimated)
        assertEquals(0.5f, confirmed.progress!!, 0.001f)
        assertNotNull(confirmed.totalDistanceMeters)
        assertEquals(10_000L, confirmed.totalDistanceMeters)

        // Stale & Clear behavior
        val stale = processor.markStaleIfNeeded(confirmed, nowElapsedMs = 100_000L)
        assertTrue(stale.isStale)
        val cleared = processor.clear("com.example.nav")
        assertFalse(cleared.isNavigating)
        assertNull(cleared.progress)
    }

    // ── Dynamic Bento Grid Layout (2/2, 1/2, 2/1, 1/1, Single, Empty) ───────
    @Test
    fun dynamicBentoGrid_resolves_2x2_1x2_2x1_1x1_single_and_empty() {
        val full = DashboardGridLayout.resolve(true, true, true, true)
        assertEquals("2 / 2", full.layoutLabel)
        assertEquals(2, full.rows.size)
        assertEquals(listOf(DashboardBentoTile.SPEEDOMETER, DashboardBentoTile.SECONDARY), full.rows[0])
        assertEquals(listOf(DashboardBentoTile.NAVIGATION, DashboardBentoTile.MEDIA), full.rows[1])

        val topHero = DashboardGridLayout.resolve(true, false, true, true, ThreeTileLayout.TOP_HERO)
        assertEquals("1 / 2", topHero.layoutLabel)
        assertEquals(listOf(DashboardBentoTile.SPEEDOMETER), topHero.rows[0])
        assertEquals(listOf(DashboardBentoTile.NAVIGATION, DashboardBentoTile.MEDIA), topHero.rows[1])

        val bottomHero = DashboardGridLayout.resolve(true, false, true, true, ThreeTileLayout.BOTTOM_HERO)
        assertEquals("2 / 1", bottomHero.layoutLabel)
        assertEquals(listOf(DashboardBentoTile.NAVIGATION, DashboardBentoTile.MEDIA), bottomHero.rows[0])
        assertEquals(listOf(DashboardBentoTile.SPEEDOMETER), bottomHero.rows[1])

        val pair = DashboardGridLayout.resolve(true, false, true, false)
        assertEquals("1 / 1", pair.layoutLabel)
        assertEquals(1, pair.rows.size)
        assertEquals(listOf(DashboardBentoTile.SPEEDOMETER, DashboardBentoTile.NAVIGATION), pair.rows[0])

        val single = DashboardGridLayout.resolve(true, false, false, false)
        assertEquals("Single", single.layoutLabel)
        assertEquals(listOf(listOf(DashboardBentoTile.SPEEDOMETER)), single.rows)

        val empty = DashboardGridLayout.resolve(false, false, false, false)
        assertEquals("Empty", empty.layoutLabel)
        assertTrue(empty.isEmpty)
    }

    // ── Preference Defaults & Safe Migration Recovery ────────────────────────
    @Test
    fun v2SettingsDefaults_andUnknownEnumRecovery() {
        val defaults = RoadlineSettings()
        assertTrue(defaults.showSpeedometerTile)
        assertTrue(defaults.showSecondaryTile)
        assertTrue(defaults.showNavigationTile)
        assertTrue(defaults.showMediaTile)
        assertEquals(ThreeTileLayout.TOP_HERO, defaults.threeTileLayout)
        assertEquals(SpeedometerStyle.HYBRID_ANALOGUE, defaults.speedometerStyle)
        assertEquals(SpeedometerTickDensity.STANDARD, defaults.speedometerTickDensity)
        assertTrue(defaults.showJourneyProgress)
        assertEquals(JourneyProgressPlacement.BOTH, defaults.journeyProgressPlacement)
        assertFalse(defaults.reducedAnimations)
        assertFalse(defaults.lowPerformanceMode)

        // Unknown / corrupted enum names recover cleanly
        assertEquals(
            SpeedometerStyle.HYBRID_ANALOGUE,
            RoadlinePreferencesRepository.safeEnum("REMOVED_STYLE", SpeedometerStyle.HYBRID_ANALOGUE)
        )
        assertEquals(
            ThreeTileLayout.TOP_HERO,
            RoadlinePreferencesRepository.safeEnum(null, ThreeTileLayout.TOP_HERO)
        )
        assertEquals(
            SpeedometerStyle.SEGMENTED_DIGITAL,
            RoadlinePreferencesRepository.safeEnum("SEGMENTED_DIGITAL", SpeedometerStyle.HYBRID_ANALOGUE)
        )
        assertEquals(1.0f, defaults.emblemScale, 0.001f)
        assertEquals(0.0f, defaults.emblemOffsetX, 0.001f)
        assertEquals(0.0f, defaults.emblemOffsetY, 0.001f)
        assertEquals(com.samsara.slatedrive.data.model.EmblemCropMode.FIT, defaults.emblemCropMode)
        assertEquals(com.samsara.slatedrive.data.model.EmblemCropShape.ROUNDED, defaults.emblemCropShape)
        assertEquals(com.samsara.slatedrive.data.model.SubgreetingStyle.PLAYFUL, defaults.subgreetingStyle)
        assertEquals(com.samsara.slatedrive.data.model.SidebarHeaderPosition.TOP, defaults.sidebarHeaderPosition)
    }

    @Test
    fun subgreetings_coverAllStylesAndStates_withSafeWrap() {
        com.samsara.slatedrive.data.model.SubgreetingStyle.entries.forEach { style ->
            com.samsara.slatedrive.data.model.VehicleMovementState.entries.forEach { state ->
                val pool = com.samsara.slatedrive.data.model.Subgreetings.poolFor(state, style)
                assertTrue(pool.isNotEmpty())
                val first = com.samsara.slatedrive.data.model.Subgreetings.pick(state, style, 0)
                val negative = com.samsara.slatedrive.data.model.Subgreetings.pick(state, style, -1)
                assertTrue(first.isNotBlank())
                assertTrue(negative.isNotBlank())
            }
        }
    }
}
