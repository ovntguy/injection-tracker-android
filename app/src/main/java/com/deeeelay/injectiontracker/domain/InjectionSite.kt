package com.deeeelay.injectiontracker.domain

/** Anatomical side. Facing the figure, [RIGHT] is on the screen's left. */
enum class BodySide { RIGHT, LEFT }

/**
 * Frontal injection zones in the locked 140×220 silhouette viewport.
 *
 * Facing the figure: screen-left (low X) is anatomical [RIGHT_*];
 * screen-right (high X) is anatomical [LEFT_*]. Centers are the locked
 * v2-tighter-bands geometry (cx/cy unchanged); v1.1 only renames L↔R.
 * Hit testing is nearest-center with a ≥48dp target ([HIT_TARGET_DP]).
 */
enum class InjectionSite(
    val viewportX: Float,
    val viewportY: Float,
) {
    RIGHT_UPPER_ARM_PROXIMAL(47.0f, 60.0f),
    RIGHT_UPPER_ARM_MID(45.5f, 73.0f),
    RIGHT_UPPER_ARM_DISTAL(44.5f, 86.0f),
    LEFT_UPPER_ARM_PROXIMAL(93.0f, 60.0f),
    LEFT_UPPER_ARM_MID(94.5f, 73.0f),
    LEFT_UPPER_ARM_DISTAL(95.5f, 86.0f),
    RIGHT_ABDOMEN_PROXIMAL(60.0f, 92.0f),
    RIGHT_ABDOMEN_MID(59.5f, 105.0f),
    RIGHT_ABDOMEN_DISTAL(59.5f, 118.0f),
    LEFT_ABDOMEN_PROXIMAL(80.0f, 92.0f),
    LEFT_ABDOMEN_MID(80.5f, 105.0f),
    LEFT_ABDOMEN_DISTAL(80.5f, 118.0f),
    RIGHT_UPPER_THIGH_PROXIMAL(61.0f, 134.0f),
    RIGHT_UPPER_THIGH_MID(61.0f, 146.0f),
    RIGHT_UPPER_THIGH_DISTAL(60.5f, 158.0f),
    LEFT_UPPER_THIGH_PROXIMAL(79.0f, 134.0f),
    LEFT_UPPER_THIGH_MID(79.0f, 146.0f),
    LEFT_UPPER_THIGH_DISTAL(79.5f, 158.0f),

    // Thigh spots picked on an enlarged thigh: 5 rows (1 = highest) of outer, middle and inner,
    // laid out by the owner. The left thigh mirrors the right. They replace the six thigh zones
    // above, which stay defined for entries saved with them.
    RIGHT_THIGH_ROW1_OUTER(54.7f, 134.9f),
    RIGHT_THIGH_ROW1_MIDDLE(57.8f, 135.1f),
    RIGHT_THIGH_ROW1_INNER(61.0f, 134.2f),
    RIGHT_THIGH_ROW2_OUTER(55.0f, 140.0f),
    RIGHT_THIGH_ROW2_MIDDLE(58.5f, 140.0f),
    RIGHT_THIGH_ROW2_INNER(62.4f, 139.4f),
    RIGHT_THIGH_ROW3_OUTER(55.3f, 145.0f),
    RIGHT_THIGH_ROW3_MIDDLE(58.5f, 144.9f),
    RIGHT_THIGH_ROW3_INNER(61.8f, 144.5f),
    RIGHT_THIGH_ROW4_OUTER(54.4f, 149.2f),
    RIGHT_THIGH_ROW4_MIDDLE(58.8f, 149.2f),
    RIGHT_THIGH_ROW4_INNER(62.3f, 148.1f),
    RIGHT_THIGH_ROW5_OUTER(54.8f, 152.9f),
    RIGHT_THIGH_ROW5_MIDDLE(58.5f, 153.1f),
    RIGHT_THIGH_ROW5_INNER(61.7f, 152.1f),
    LEFT_THIGH_ROW1_OUTER(85.3f, 134.9f),
    LEFT_THIGH_ROW1_MIDDLE(82.2f, 135.1f),
    LEFT_THIGH_ROW1_INNER(79.0f, 134.2f),
    LEFT_THIGH_ROW2_OUTER(85.0f, 140.0f),
    LEFT_THIGH_ROW2_MIDDLE(81.5f, 140.0f),
    LEFT_THIGH_ROW2_INNER(77.6f, 139.4f),
    LEFT_THIGH_ROW3_OUTER(84.7f, 145.0f),
    LEFT_THIGH_ROW3_MIDDLE(81.5f, 144.9f),
    LEFT_THIGH_ROW3_INNER(78.2f, 144.5f),
    LEFT_THIGH_ROW4_OUTER(85.6f, 149.2f),
    LEFT_THIGH_ROW4_MIDDLE(81.2f, 149.2f),
    LEFT_THIGH_ROW4_INNER(77.7f, 148.1f),
    LEFT_THIGH_ROW5_OUTER(85.2f, 152.9f),
    LEFT_THIGH_ROW5_MIDDLE(81.5f, 153.1f),
    LEFT_THIGH_ROW5_INNER(78.3f, 152.1f),
    ;

    val zoneId: String get() = name.lowercase()

    companion object {
        const val VIEWPORT_WIDTH = 140f
        const val VIEWPORT_HEIGHT = 220f
        const val ZONE_COUNT = 18
        const val HIT_TARGET_DP = 48f
        const val DISPLAY_DOT_RADIUS = 1.75f
        const val SELECT_CENTER_DOT_RADIUS = 1.5f
        const val HIT_REGIONS_LOCKED = true
        const val CENTERS_VERSION = "v2-tighter-bands"
        const val ZONES_VERSION = "v1.1-lr-swap"

        /** The 18 zones of zones.json and the figure art. */
        val ART_ZONES: List<InjectionSite> by lazy { entries.filterNot { "_ROW" in it.name } }

        val ABDOMEN_SITES: List<InjectionSite> by lazy { entries.filter { "ABDOMEN" in it.name } }

        /** The 15 spots on one enlarged thigh. */
        fun thighSpots(side: BodySide): List<InjectionSite> =
            entries.filter { it.name.startsWith("${side.name}_THIGH_ROW") }

        /**
         * The sites the Log screen offers. The upper-arm zones and the old three-band thigh zones
         * are not offered any more, but stay defined so entries saved with them still display.
         */
        val LOG_SITES: List<InjectionSite> by lazy {
            ABDOMEN_SITES + BodySide.entries.flatMap(::thighSpots)
        }

        fun fromPersistedName(raw: String?): InjectionSite? {
            if (raw.isNullOrBlank()) return null
            entries.find { it.name == raw }?.let { return it }
            entries.find { it.zoneId == raw }?.let { return it }
            return when (raw) {
                "LEFT_UPPER_ARM" -> LEFT_UPPER_ARM_MID
                "RIGHT_UPPER_ARM" -> RIGHT_UPPER_ARM_MID
                "LEFT_STOMACH" -> LEFT_ABDOMEN_MID
                "RIGHT_STOMACH" -> RIGHT_ABDOMEN_MID
                "LEFT_UPPER_THIGH" -> LEFT_UPPER_THIGH_MID
                "RIGHT_UPPER_THIGH" -> RIGHT_UPPER_THIGH_MID
                else -> null
            }
        }

        fun nearest(
            viewportX: Float,
            viewportY: Float,
            maxDistance: Float,
        ): InjectionSite? {
            var best: InjectionSite? = null
            var bestDist = Float.MAX_VALUE
            for (site in ART_ZONES) {
                val dx = site.viewportX - viewportX
                val dy = site.viewportY - viewportY
                val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                if (dist < bestDist) {
                    bestDist = dist
                    best = site
                }
            }
            return best.takeIf { bestDist <= maxDistance }
        }
    }
}
