package com.deeeelay.injectiontracker.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SilhouetteZonesJsonTest {
    @Test
    fun assetsLockMatchesEnumCentersAndIds() {
        val json = readLockJson()
        assertThat(json).contains("\"zoneCount\": 18")
        assertThat(json).contains("\"hitTargetDp\": 48")
        assertThat(json).contains("\"displayDotRadius\": 2.0")
        assertThat(json).contains("\"selectCenterDotRadius\": 1.5")
        assertThat(json).contains("\"hitRegionsLocked\": true")
        assertThat(json).contains("\"version\": \"v1.1-lr-swap\"")
        assertThat(json).contains("\"centersVersion\": \"v2-tighter-bands\"")
        assertThat(json).contains("v1.1-lr-swap")
        // 2026-11-14 Visual restyle (style fields only; Design-owned).
        assertThat(json).contains("\"displayStroke\": \"#79747E\"")
        assertThat(json).contains("\"selectStroke\": \"#79747E\"")

        InjectionSite.ART_ZONES.forEach { site ->
            assertThat(json).contains("\"id\": \"${site.zoneId}\"")
            assertThat(json).contains(formatCoord(site.viewportX))
            assertThat(json).contains(formatCoord(site.viewportY))
        }
        assertThat(Regex("\"id\": ").findAll(json).count()).isEqualTo(18)
    }

    @Test
    fun everyZoneHasExplicitSideMatchingItsIdAndFlatRegionBand() {
        val json = readLockJson()
        val zone = Regex(
            """"id": "((right|left)_([a-z_]+)_(proximal|mid|distal))",[^}]*?"side": "([a-z]+)",\s*"region": "([a-z_]+)",\s*"band": "([a-z]+)"""",
        )
        val found = zone.findAll(json).toList()
        assertThat(found).hasSize(18)
        found.forEach { m ->
            val (_, side, region, band, jsonSide, jsonRegion, jsonBand) = m.destructured
            assertThat(jsonSide).isEqualTo(side)
            assertThat(jsonRegion).isEqualTo(region)
            assertThat(jsonBand).isEqualTo(band)
        }
        assertThat(json).doesNotContain("\"bands\"")
    }

    @Test
    fun bodyBoundsMatchTheLogCropConstants() {
        val json = readLockJson()
        val bounds = Regex(
            """"bodyBounds": \{\s*"x": ([0-9.]+),\s*"y": ([0-9.]+),\s*"width": ([0-9.]+),\s*"height": ([0-9.]+)""",
        ).find(json)!!.groupValues.drop(1).map { it.toFloat() }
        val g = com.deeeelay.injectiontracker.ui.silhouette.ZoneGeometry
        assertThat(bounds).containsExactly(g.BODY_X, g.BODY_Y, g.BODY_WIDTH, g.BODY_HEIGHT).inOrder()
    }

    private fun formatCoord(value: Float): String {
        val asInt = value.toInt()
        return if (value == asInt.toFloat()) {
            "%.1f".format(value)
        } else {
            value.toString().removeSuffix("f")
        }
    }

    private fun readLockJson(): String {
        val candidates = listOf(
            File("app/src/main/assets/silhouette_zones.json"),
            File("../app/src/main/assets/silhouette_zones.json"),
            File("src/main/assets/silhouette_zones.json"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("silhouette_zones.json not found from ${File(".").absolutePath}")
        return file.readText()
    }
}
