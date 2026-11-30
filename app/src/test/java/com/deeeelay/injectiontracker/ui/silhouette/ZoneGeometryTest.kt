package com.deeeelay.injectiontracker.ui.silhouette

import com.deeeelay.injectiontracker.domain.BodySide
import com.deeeelay.injectiontracker.domain.InjectionSite
import com.deeeelay.injectiontracker.domain.ZoneReadout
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
        InjectionSite.ART_ZONES.forEach { site ->
            val (cx, cy) = parsed.getValue(site.zoneId)
            val p = ZoneGeometry.markerCenter(site, w, h)
            assertThat(p.x).isWithin(1e-3f).of(cx / vw * w)
            assertThat(p.y).isWithin(1e-3f).of(cy / vh * h)
        }
    }

    @Test
    fun tapOnEveryCenterSnapsToThatZone() {
        InjectionSite.ART_ZONES.forEach { site ->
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
    fun logFigureScaleFillsTheSpaceWithinEachViewsLimits() {
        val crop = ZoneGeometry.LOG_CROP
        assertThat(ZoneGeometry.logFigureScale(2000f, 2000f)).isEqualTo(6.0f)
        // Short screens hold the floor and scroll instead.
        assertThat(ZoneGeometry.logFigureScale(100f, 2000f)).isEqualTo(4.0f)
        assertThat(ZoneGeometry.logFigureScale(crop.height * 5f, 2000f)).isWithin(1e-4f).of(5f)
        assertThat(ZoneGeometry.logFigureScale(2000f, crop.width * 4.5f)).isWithin(1e-4f).of(4.5f)
        assertThat(ZoneGeometry.logFigureScale(2000f, 2000f, BodySide.RIGHT)).isEqualTo(22f)
        assertThat(ZoneGeometry.logFigureScale(100f, 2000f, BodySide.LEFT)).isEqualTo(15.5f)
        // Both floors fit a 360 dp wide screen (24 dp screen and 16 dp hit padding per side).
        assertThat(crop.width * ZoneGeometry.MIN_DP_PER_UNIT).isAtMost(360f - 80f)
        val thigh = ZoneGeometry.thighCrop(BodySide.RIGHT)
        assertThat(thigh.width * ZoneGeometry.THIGH_MIN_DP_PER_UNIT).isAtMost(360f - 80f)
    }

    @Test
    fun logOffersSixAbdomenZonesAndFifteenSpotsPerThigh() {
        assertThat(InjectionSite.ABDOMEN_SITES).hasSize(6)
        BodySide.entries.forEach { assertThat(InjectionSite.thighSpots(it)).hasSize(15) }
        assertThat(InjectionSite.LOG_SITES).hasSize(36)
        assertThat(InjectionSite.LOG_SITES.map { it.zoneId }.filter { "upper_" in it }).isEmpty()
    }

    @Test
    fun thighSpotsSitInStraightEvenlySpacedColumnsAndRows() {
        BodySide.entries.forEach { side ->
            val spots = InjectionSite.thighSpots(side)
            val rows = spots.groupBy { it.name.substringAfter("_ROW").substringBefore('_') }
            val columns = spots.groupBy { it.name.substringAfterLast('_') }
            assertThat(rows).hasSize(5)
            assertThat(columns).hasSize(3)
            rows.values.forEach { row -> assertThat(row.map { it.viewportY }.toSet()).hasSize(1) }
            columns.values.forEach { column -> assertThat(column.map { it.viewportX }.toSet()).hasSize(1) }
            listOf(
                spots.map { it.viewportX }.distinct().sorted(),
                spots.map { it.viewportY }.distinct().sorted(),
            ).forEach { lines ->
                val gaps = lines.zipWithNext { a, b -> b - a }
                gaps.forEach { assertThat(it).isWithin(1e-3f).of(gaps.first()) }
            }
        }
    }

    @Test
    fun theLeftThighMirrorsTheRight() {
        InjectionSite.thighSpots(BodySide.RIGHT).zip(InjectionSite.thighSpots(BodySide.LEFT)).forEach { (r, l) ->
            assertThat(l.name).isEqualTo(r.name.replaceFirst("RIGHT", "LEFT"))
            assertThat(l.viewportX).isWithin(1e-3f).of(InjectionSite.VIEWPORT_WIDTH - r.viewportX)
            assertThat(l.viewportY).isEqualTo(r.viewportY)
        }
    }

    @Test
    fun everyTappableSpotIsAtLeast48DpFromItsNeighbors() {
        val views = BodySide.entries.map { InjectionSite.thighSpots(it) to ZoneGeometry.THIGH_MIN_DP_PER_UNIT } +
            (InjectionSite.ABDOMEN_SITES to ZoneGeometry.MIN_DP_PER_UNIT)
        views.forEach { (sites, dpPerUnit) ->
            for (a in sites) {
                for (b in sites - a) {
                    val units = kotlin.math.hypot(a.viewportX - b.viewportX, a.viewportY - b.viewportY)
                    assertThat(units * dpPerUnit).isAtLeast(48f - 1e-3f)
                }
            }
        }
    }

    @Test
    fun everyThighSpotHasRoomForA48DpTargetInsideItsCrop() {
        val half = 24f / ZoneGeometry.THIGH_MIN_DP_PER_UNIT
        BodySide.entries.forEach { side ->
            val crop = ZoneGeometry.thighCrop(side)
            InjectionSite.thighSpots(side).forEach { site ->
                assertThat(site.viewportX - half).isAtLeast(crop.x)
                assertThat(site.viewportX + half).isAtMost(crop.x + crop.width)
                assertThat(site.viewportY - half).isAtLeast(crop.y)
                assertThat(site.viewportY + half).isAtMost(crop.y + crop.height)
            }
        }
    }

    @Test
    fun tapOnEveryEnlargedThighSpotSelectsIt() {
        BodySide.entries.forEach { side ->
            val crop = ZoneGeometry.thighCrop(side)
            val unitPx = ZoneGeometry.THIGH_MIN_DP_PER_UNIT * pxPerDp
            val cw = crop.width * unitPx
            val ch = crop.height * unitPx
            val spots = InjectionSite.thighSpots(side)
            spots.forEach { site ->
                val p = ZoneGeometry.markerCenter(site, cw, ch, crop)
                val hit = ZoneGeometry.snapToZone(
                    p.x, p.y, cw, ch, pxPerDp, crop,
                    rejectDp = ZoneGeometry.LOG_REJECT_DISTANCE_DP, sites = spots,
                )
                assertThat(hit).isEqualTo(site)
            }
        }
    }

    @Test
    fun overviewTapsOpenAThighOnlyOverTheLegs() {
        assertThat(ZoneGeometry.thighAt(60f, 140f)).isEqualTo(BodySide.RIGHT)
        assertThat(ZoneGeometry.thighAt(80f, 140f)).isEqualTo(BodySide.LEFT)
        InjectionSite.ABDOMEN_SITES.forEach { site ->
            assertThat(ZoneGeometry.thighAt(site.viewportX, site.viewportY)).isNull()
        }
        BodySide.entries.forEach { side ->
            InjectionSite.thighSpots(side).forEach { site ->
                assertThat(ZoneGeometry.thighAt(site.viewportX, site.viewportY)).isEqualTo(side)
            }
        }
        assertThat(ZoneGeometry.thighAt(10f, 140f)).isNull()
    }

    @Test
    fun overviewAbdomenTapSelectsTheNearestAbdomenZone() {
        val crop = ZoneGeometry.LOG_CROP
        val unitPx = ZoneGeometry.MIN_DP_PER_UNIT * pxPerDp
        val cw = crop.width * unitPx
        val ch = crop.height * unitPx
        InjectionSite.ABDOMEN_SITES.forEach { site ->
            val p = ZoneGeometry.markerCenter(site, cw, ch, crop)
            val hit = ZoneGeometry.snapToZone(
                p.x, p.y, cw, ch, pxPerDp, crop,
                rejectDp = ZoneGeometry.LOG_REJECT_DISTANCE_DP, sites = InjectionSite.ABDOMEN_SITES,
            )
            assertThat(hit).isEqualTo(site)
        }
    }

    @Test
    fun thighSpotsHaveReadableNames() {
        assertThat(ZoneReadout.label(InjectionSite.RIGHT_THIGH_ROW1_OUTER)).isEqualTo("Right thigh, row 1, outer")
        assertThat(ZoneReadout.label(InjectionSite.LEFT_THIGH_ROW5_INNER)).isEqualTo("Left thigh, row 5, inner")
        assertThat(InjectionSite.LOG_SITES.map(ZoneReadout::label).toSet()).hasSize(36)
        InjectionSite.entries.forEach { site ->
            assertThat(InjectionSite.fromPersistedName(site.name)).isEqualTo(site)
        }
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
