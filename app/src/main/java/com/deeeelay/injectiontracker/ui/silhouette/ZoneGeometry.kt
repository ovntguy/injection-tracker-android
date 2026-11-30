package com.deeeelay.injectiontracker.ui.silhouette

import com.deeeelay.injectiontracker.domain.BodySide
import com.deeeelay.injectiontracker.domain.InjectionSite
import kotlin.math.hypot

/**
 * Pure geometry for the code-drawn zone markers (Design polish spec 2026-11-14, items 1–4).
 *
 * Marker centers come only from the locked zones.json cx/cy (mirrored by [InjectionSite]),
 * scaled to the rendered figure. Nothing here moves a zone.
 */
object ZoneGeometry {
    /** Ignore taps farther than this from every zone center. */
    const val REJECT_DISTANCE_DP = 28f

    /**
     * Log draws nothing on unpicked zones, so there is no mark to aim at: a tap reaches further.
     * 52 dp covers every gap up and down between neighboring zones at any Log figure scale.
     */
    const val LOG_REJECT_DISTANCE_DP = 52f

    /** Tap region extends this far past the figure bounds. */
    const val HIT_PADDING_DP = 16f

    /**
     * Silhouette body extents in viewBox units, matching `bodyBounds` in zones.json. Home sizes its
     * figure by the body, not the 140x220 frame.
     */
    const val BODY_X = 32.9f
    const val BODY_Y = 5f
    const val BODY_WIDTH = 74.2f
    const val BODY_HEIGHT = 210f

    /**
     * Log figure dp per viewBox unit. The floor keeps neighboring zone centers at least 48 dp apart
     * (the closest pair, in a thigh, is 12 units); below it the screen scrolls instead.
     */
    const val MIN_DP_PER_UNIT = 4.0f
    const val MAX_DP_PER_UNIT = 6.0f

    /**
     * Enlarged-thigh dp per viewBox unit. The closest thigh spots are 3.1 units apart, so the floor
     * keeps them at least 48 dp apart; below it the screen scrolls instead.
     */
    const val THIGH_MIN_DP_PER_UNIT = 15.5f
    const val THIGH_MAX_DP_PER_UNIT = 22f

    /** On the Log overview, a tap at or below this height on a leg opens that thigh. */
    const val THIGH_TOP_Y = 126f

    // Glyph sizes in dp (Design spec; supersede viewBox dot radii).
    const val LAST_SITE_DOT_DP = 10f
    const val SELECTED_DISC_DP = 20f
    const val SELECTED_HALO_DP = 2f
    const val SELECTED_CHECK_DP = 12f
    const val SELECTED_STROKE_DP = 2f
    const val HOME_DOT_DP = 10f
    const val HOME_HALO_DP = 1.5f
    const val HOME_RING_STROKE_DP = 1.5f

    /** Home marker overall diameter: dot + halo + ring on both sides. */
    const val HOME_MARKER_DP = HOME_DOT_DP + 2 * HOME_HALO_DP + 2 * HOME_RING_STROKE_DP

    data class Point(val x: Float, val y: Float)

    /** The part of the 140×220 viewBox that is drawn, in viewBox units. */
    data class ViewWindow(val x: Float, val y: Float, val width: Float, val height: Float)

    /** Whole frame (Home). */
    val FULL_FRAME = ViewWindow(0f, 0f, InjectionSite.VIEWPORT_WIDTH, InjectionSite.VIEWPORT_HEIGHT)

    /** Lower abdomen to just above the knees (Log). Art outside it is clipped. */
    val LOG_CROP = ViewWindow(x = 46f, y = 84f, width = 48f, height = 86f)

    /** One enlarged thigh. The two windows mirror each other about the figure's center line. */
    fun thighCrop(side: BodySide): ViewWindow = ViewWindow(
        x = if (side == BodySide.RIGHT) 49.4f else 72.6f,
        y = 132f,
        width = 18f,
        height = 23f,
    )

    /** The thigh at a point of the Log overview, or null for a point above or beside the legs. */
    fun thighAt(viewX: Float, viewY: Float): BodySide? {
        if (viewY < THIGH_TOP_Y || viewY > LOG_CROP.y + LOG_CROP.height) return null
        if (viewX < LOG_CROP.x || viewX > LOG_CROP.x + LOG_CROP.width) return null
        return if (viewX < InjectionSite.VIEWPORT_WIDTH / 2) BodySide.RIGHT else BodySide.LEFT
    }

    /**
     * Center of [site] in the rendered figure's local coordinates (any unit, px or dp), where the
     * figure shows [window] of the viewBox scaled to [figureWidth] × [figureHeight].
     */
    fun markerCenter(
        site: InjectionSite,
        figureWidth: Float,
        figureHeight: Float,
        window: ViewWindow = FULL_FRAME,
    ): Point =
        Point(
            x = (site.viewportX - window.x) / window.width * figureWidth,
            y = (site.viewportY - window.y) / window.height * figureHeight,
        )

    /**
     * Nearest zone to a tap at ([tapX], [tapY]) in figure-local px, or null when the
     * nearest center is more than [REJECT_DISTANCE_DP] away.
     */
    fun snapToZone(
        tapX: Float,
        tapY: Float,
        figureWidthPx: Float,
        figureHeightPx: Float,
        pxPerDp: Float,
        window: ViewWindow = FULL_FRAME,
        rejectDp: Float = REJECT_DISTANCE_DP,
        sites: List<InjectionSite> = InjectionSite.ART_ZONES,
    ): InjectionSite? {
        var best: InjectionSite? = null
        var bestPx = Float.MAX_VALUE
        for (site in sites) {
            val c = markerCenter(site, figureWidthPx, figureHeightPx, window)
            val d = hypot((c.x - tapX).toDouble(), (c.y - tapY).toDouble()).toFloat()
            if (d < bestPx) {
                bestPx = d
                best = site
            }
        }
        return best.takeIf { bestPx / pxPerDp <= rejectDp }
    }

    /**
     * dp per viewBox unit for the Log figure: fill the available space with the crop in view (the
     * overview, or one thigh), within that view's limits. At the floor the screen scrolls instead.
     */
    fun logFigureScale(
        availableHeightDp: Float,
        availableWidthDp: Float,
        thigh: BodySide? = null,
    ): Float {
        val crop = if (thigh == null) LOG_CROP else thighCrop(thigh)
        val min = if (thigh == null) MIN_DP_PER_UNIT else THIGH_MIN_DP_PER_UNIT
        val max = if (thigh == null) MAX_DP_PER_UNIT else THIGH_MAX_DP_PER_UNIT
        return minOf(availableHeightDp / crop.height, availableWidthDp / crop.width).coerceIn(min, max)
    }
}

/** Visual state of one zone marker (item 4: differs by shape, fill and label). */
enum class ZoneGlyph { Rest, LastSite, Selected }

fun zoneGlyph(site: InjectionSite, selected: InjectionSite?, lastSite: InjectionSite?): ZoneGlyph =
    when (site) {
        selected -> ZoneGlyph.Selected
        lastSite -> ZoneGlyph.LastSite
        else -> ZoneGlyph.Rest
    }
