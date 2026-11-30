package com.deeeelay.injectiontracker.ui.silhouette

import com.deeeelay.injectiontracker.domain.InjectionSite
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class ZoneGeometryTest {
    // A 2.2 dp/unit figure at 2.625 px/dp (1080-wide phone).
    private val pxPerDp = 2.625f
    private val w = 140f * 2.2f * pxPerDp
    private val h = 220f * 2.2f * pxPerDp

    private fun centerPx(site: InjectionSite) = ZoneGeometry.markerCenter(site, w, h)

    @Test
    fun markerCentersDeriveFromZonesJsonCxCy() {
        val json = zonesJson()
        val zone = Regex(""""id": "([a-z_]+)",\s*"label": "[^"]*",\s*"cx": ([0-9.]+),\s*"cy": ([0-9.]+)""")
        val parsed = zone.findAll(json).associate { m ->
            m.groupValues[1] to (m.groupValues[2].toFloat() to m.groupValues[3].toFloat())
        }
        assertThat(parsed).hasSize(18)
        val vw = 140f
        val vh = 220f
        InjectionSite.entries.forEach { site ->
            val (cx, cy) = parsed.getValue(site.zoneId)
            val p = ZoneGeometry.markerCenter(site, w, h)
            assertThat(p.x).isWithin(1e-3f).of(cx / vw * w)
            assertThat(p.y).isWithin(1e-3f).of(cy / vh * h)
        }
    }

    @Test
    fun tapOnEveryCenterSnapsToThatZone() {
        InjectionSite.entries.forEach { site ->
            val c = centerPx(site)
            assertThat(ZoneGeometry.snapToZone(c.x, c.y, w, h, pxPerDp)).isEqualTo(site)
        }
    }

    @Test
    fun tapBetweenZonesSnapsToNearest() {
        val a = centerPx(InjectionSite.RIGHT_UPPER_THIGH_PROXIMAL)
        val b = centerPx(InjectionSite.RIGHT_UPPER_THIGH_MID)
        // 30% of the way from proximal to mid -> proximal; 70% -> mid.
        val near = ZoneGeometry.snapToZone(a.x, a.y + (b.y - a.y) * 0.3f, w, h, pxPerDp)
        val far = ZoneGeometry.snapToZone(a.x, a.y + (b.y - a.y) * 0.7f, w, h, pxPerDp)
        assertThat(near).isEqualTo(InjectionSite.RIGHT_UPPER_THIGH_PROXIMAL)
        assertThat(far).isEqualTo(InjectionSite.RIGHT_UPPER_THIGH_MID)
    }

    @Test
    fun tapWithin28dpIsAcceptedAndBeyondIsRejected() {
        // Right upper arm proximal is the outermost-left, top zone; move straight up (away from all others).
        val c = centerPx(InjectionSite.RIGHT_UPPER_ARM_PROXIMAL)
        val inside = ZoneGeometry.snapToZone(c.x, c.y - 27.9f * pxPerDp, w, h, pxPerDp)
        val edge = ZoneGeometry.snapToZone(c.x, c.y - 28f * pxPerDp, w, h, pxPerDp)
        val outside = ZoneGeometry.snapToZone(c.x, c.y - 28.2f * pxPerDp, w, h, pxPerDp)
        assertThat(inside).isEqualTo(InjectionSite.RIGHT_UPPER_ARM_PROXIMAL)
        assertThat(edge).isEqualTo(InjectionSite.RIGHT_UPPER_ARM_PROXIMAL)
        assertThat(outside).isNull()
    }

    @Test
    fun farTapsAreIgnored() {
        assertThat(ZoneGeometry.snapToZone(0f, 0f, w, h, pxPerDp)).isNull()
        assertThat(ZoneGeometry.snapToZone(w / 2, h, w, h, pxPerDp)).isNull()
    }

    @Test
    fun rejectRadiusIsDensityIndependent() {
        val c = ZoneGeometry.markerCenter(InjectionSite.RIGHT_UPPER_ARM_PROXIMAL, 280f, 440f)
        // Same 30 dp offset at 1x and 3x density -> rejected both times.
        assertThat(ZoneGeometry.snapToZone(c.x, c.y - 30f, 280f, 440f, 1f)).isNull()
        val c3 = ZoneGeometry.markerCenter(InjectionSite.RIGHT_UPPER_ARM_PROXIMAL, 840f, 1320f)
        assertThat(ZoneGeometry.snapToZone(c3.x, c3.y - 90f, 840f, 1320f, 3f)).isNull()
        assertThat(ZoneGeometry.snapToZone(c3.x, c3.y - 81f, 840f, 1320f, 3f))
            .isEqualTo(InjectionSite.RIGHT_UPPER_ARM_PROXIMAL)
    }

    @Test
    fun logFigureScaleFillsTheSpaceBetween4And6DpPerUnit() {
        val crop = ZoneGeometry.LOG_CROP
        assertThat(ZoneGeometry.logFigureScale(2000f, 2000f)).isEqualTo(6.0f)
        // Short screens hold the floor and scroll instead.
        assertThat(ZoneGeometry.logFigureScale(100f, 2000f)).isEqualTo(4.0f)
        assertThat(ZoneGeometry.logFigureScale(crop.height * 5f, 2000f)).isWithin(1e-4f).of(5f)
        // A narrow screen limits the scale by width.
        assertThat(ZoneGeometry.logFigureScale(2000f, crop.width * 4.5f)).isWithin(1e-4f).of(4.5f)
        // The floor fits a 320 dp wide screen (24 dp screen and 16 dp hit padding per side).
        assertThat(crop.width * ZoneGeometry.MIN_DP_PER_UNIT).isAtMost(320f - 80f)
    }

    @Test
    fun logOffersTheAbdomenAndThighZonesOnly() {
        assertThat(InjectionSite.LOG_SITES).hasSize(12)
        assertThat(InjectionSite.LOG_SITES.map { it.zoneId }.filter { "upper_arm" in it }).isEmpty()
    }

    @Test
    fun logZoneCentersStayAtLeast48DpApart() {
        val sites = InjectionSite.LOG_SITES
        for (a in sites) {
            for (b in sites - a) {
                val units = kotlin.math.hypot(a.viewportX - b.viewportX, a.viewportY - b.viewportY)
                assertThat(units * ZoneGeometry.MIN_DP_PER_UNIT).isAtLeast(48f - 1e-3f)
            }
        }
    }

    @Test
    fun everyLogZoneHasRoomForA48DpTargetInsideTheCrop() {
        val crop = ZoneGeometry.LOG_CROP
        val half = 24f / ZoneGeometry.MIN_DP_PER_UNIT
        InjectionSite.LOG_SITES.forEach { site ->
            assertThat(site.viewportX - half).isAtLeast(crop.x)
            assertThat(site.viewportX + half).isAtMost(crop.x + crop.width)
            assertThat(site.viewportY - half).isAtLeast(crop.y)
            assertThat(site.viewportY + half).isAtMost(crop.y + crop.height)
        }
    }

    @Test
    fun croppedMarkerCentersStillDeriveFromCxCyAndSnap() {
        val crop = ZoneGeometry.LOG_CROP
        val unitPx = ZoneGeometry.MIN_DP_PER_UNIT * pxPerDp
        val cw = crop.width * unitPx
        val ch = crop.height * unitPx
        InjectionSite.LOG_SITES.forEach { site ->
            val p = ZoneGeometry.markerCenter(site, cw, ch, crop)
            assertThat(p.x).isWithin(1e-2f).of((site.viewportX - crop.x) * unitPx)
            assertThat(p.y).isWithin(1e-2f).of((site.viewportY - crop.y) * unitPx)
            assertThat(
                ZoneGeometry.snapToZone(p.x, p.y, cw, ch, pxPerDp, crop, sites = InjectionSite.LOG_SITES),
            ).isEqualTo(site)
        }
    }

    @Test
    fun logTapAnywhereBetweenNeighboringZonesUpAndDownSelectsOne() {
        // No rings are drawn, so there must be no dead strip down a side of the figure.
        val crop = ZoneGeometry.LOG_CROP
        listOf(ZoneGeometry.MIN_DP_PER_UNIT, ZoneGeometry.MAX_DP_PER_UNIT).forEach { dpPerUnit ->
            val unitPx = dpPerUnit * pxPerDp
            val cw = crop.width * unitPx
            val ch = crop.height * unitPx
            InjectionSite.LOG_SITES.groupBy { it.viewportX < 70f }.values.forEach { side ->
                side.sortedBy { it.viewportY }.zipWithNext().forEach { (upper, lower) ->
                    val a = ZoneGeometry.markerCenter(upper, cw, ch, crop)
                    val b = ZoneGeometry.markerCenter(lower, cw, ch, crop)
                    for (step in 0..20) {
                        val t = step / 20f
                        val hit = ZoneGeometry.snapToZone(
                            a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, cw, ch, pxPerDp, crop,
                            rejectDp = ZoneGeometry.LOG_REJECT_DISTANCE_DP, sites = InjectionSite.LOG_SITES,
                        )
                        assertThat(hit).isAnyOf(upper, lower)
                    }
                }
            }
        }
    }

    @Test
    fun logTapWhereAnArmZoneWasSelectsNoArmZone() {
        val crop = ZoneGeometry.LOG_CROP
        val unitPx = ZoneGeometry.MIN_DP_PER_UNIT * pxPerDp
        val cw = crop.width * unitPx
        val ch = crop.height * unitPx
        val arm = ZoneGeometry.markerCenter(InjectionSite.RIGHT_UPPER_ARM_DISTAL, cw, ch, crop)
        val hit = ZoneGeometry.snapToZone(
            arm.x, arm.y, cw, ch, pxPerDp, crop,
            rejectDp = ZoneGeometry.LOG_REJECT_DISTANCE_DP, sites = InjectionSite.LOG_SITES,
        )
        assertThat(hit).isNull()
    }

    @Test
    fun glyphStatesDifferAndSelectedWins() {
        val a = InjectionSite.LEFT_ABDOMEN_MID
        val b = InjectionSite.RIGHT_UPPER_ARM_MID
        assertThat(zoneGlyph(a, selected = null, lastSite = null)).isEqualTo(ZoneGlyph.Rest)
        assertThat(zoneGlyph(a, selected = null, lastSite = a)).isEqualTo(ZoneGlyph.LastSite)
        assertThat(zoneGlyph(a, selected = a, lastSite = null)).isEqualTo(ZoneGlyph.Selected)
        assertThat(zoneGlyph(a, selected = a, lastSite = a)).isEqualTo(ZoneGlyph.Selected)
        assertThat(zoneGlyph(b, selected = a, lastSite = a)).isEqualTo(ZoneGlyph.Rest)
    }

    @Test
    fun glyphSizesMatchDesignSpec() {
        assertThat(ZoneGeometry.SELECTED_DISC_DP).isEqualTo(20f)
        assertThat(ZoneGeometry.SELECTED_CHECK_DP).isEqualTo(12f)
        assertThat(ZoneGeometry.LAST_SITE_DOT_DP).isEqualTo(10f)
        assertThat(ZoneGeometry.HOME_DOT_DP).isEqualTo(10f)
        assertThat(ZoneGeometry.HOME_HALO_DP).isEqualTo(1.5f)
        assertThat(ZoneGeometry.HOME_RING_STROKE_DP).isEqualTo(1.5f)
        assertThat(ZoneGeometry.HOME_MARKER_DP).isEqualTo(16f)
        assertThat(ZoneGeometry.REJECT_DISTANCE_DP).isEqualTo(28f)
    }

    private fun zonesJson(): String = listOf(
        File("app/src/main/assets/silhouette_zones.json"),
        File("../app/src/main/assets/silhouette_zones.json"),
        File("src/main/assets/silhouette_zones.json"),
    ).first { it.exists() }.readText()
}
