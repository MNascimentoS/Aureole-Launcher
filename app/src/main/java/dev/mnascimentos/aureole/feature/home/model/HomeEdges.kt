package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.unit.Dp

/** Physical side of the screen (not start/end: the camera does not flip with the layout direction). */
enum class HomeSide { Left, Right }

/**
 * Side of the camera cutout in landscape (`clock-round-13` D-04 B): the side whose cutout inset is above 0. Without a
 * cutout (or with one on both sides) the space stays on the left.
 */
fun cameraSide(cutoutLeft: Float, cutoutRight: Float): HomeSide =
    if (cutoutRight > 0f && cutoutLeft <= 0f) HomeSide.Right else HomeSide.Left

/** Extra padding of the home grid on each physical edge, on top of the system bars. */
data class HomeEdgePadding(val top: Dp, val left: Dp, val right: Dp)

/** The landscape side strip of the home: which side and how wide (`clock-round-13` RF-02, D-03 A). */
data class HomeSideZone(val side: HomeSide, val width: Dp)

/**
 * Sizes the home edge rule works with: the empty top space of portrait ([grabZone]), the side strip of landscape
 * ([sideZone]), the small gap and the cutout inset of the camera side.
 */
data class HomeEdgeSizes(val grabZone: Dp, val sideZone: Dp, val gap: Dp, val cameraCutout: Dp)

/**
 * Home grid padding (`clock-round-13` RF-01). Portrait: the empty [HomeEdgeSizes.grabZone] on top and the small gap on
 * both sides, as before. Landscape: the gap on top (D-01 B) and the side strip on the camera side, 64 dp, the status
 * bar plus the top space of portrait (D-02 B), taking the larger of the strip and the cutout inset instead of adding
 * them.
 */
fun homeEdgePadding(isLandscape: Boolean, side: HomeSide, sizes: HomeEdgeSizes): HomeEdgePadding {
    if (!isLandscape) return HomeEdgePadding(top = sizes.grabZone, left = sizes.gap, right = sizes.gap)
    val zone = homeSideZone(side, sizes)
    return HomeEdgePadding(
        top = sizes.gap,
        left = if (zone.side == HomeSide.Left) zone.width else sizes.gap,
        right = if (zone.side == HomeSide.Right) zone.width else sizes.gap
    )
}

/** Side strip in landscape: [HomeEdgeSizes.sideZone] wide, or the cutout inset when that is larger. */
fun homeSideZone(side: HomeSide, sizes: HomeEdgeSizes): HomeSideZone =
    HomeSideZone(side = side, width = maxOf(sizes.sideZone, sizes.cameraCutout))

/** The home grid padding and, in landscape, the side strip that holds the empty space (clock-round-13 RF-01, RF-02). */
data class HomeEdgeLayout(val padding: HomeEdgePadding, val sideZone: HomeSideZone?)

/**
 * These edges for the miniature of the home (preview-home-real), which has no camera to keep clear and no empty
 * space to hold: the smaller side padding on both sides and on top, and no side strip.
 */
fun HomeEdgeLayout.forMiniature(): HomeEdgeLayout {
    val side = minOf(padding.left, padding.right)
    val even = HomeEdgePadding(top = minOf(padding.top, side), left = side, right = side)
    return HomeEdgeLayout(padding = even, sideZone = null)
}

/** [homeEdgePadding] and [homeSideZone] together; the side strip only in landscape. */
fun homeEdgeLayout(isLandscape: Boolean, side: HomeSide, sizes: HomeEdgeSizes): HomeEdgeLayout = HomeEdgeLayout(
    padding = homeEdgePadding(isLandscape, side, sizes),
    sideZone = if (isLandscape) homeSideZone(side, sizes) else null
)
