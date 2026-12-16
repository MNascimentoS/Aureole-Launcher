package dev.mnascimentos.aureole.feature.home.components.scrubber.model

import kotlin.math.abs

/** A finger that leaves the edge mostly up or down this many touch slops before pulling in is not a pull. */
const val EDGE_VERTICAL_YIELD_SLOPS = 3f

/** What a touch that started on the alphabet edge of the home turned into. */
enum class EdgePressOutcome {
    /** Still down and not yet pulled in past the touch slop. */
    WAITING,

    /** Pulled in from the edge past the touch slop: open the drawer and scrub with the finger. */
    SCRUB,

    /** Lifted before pulling in: a plain tap, the edge does nothing. */
    TAP,

    /** Something under the finger took the movement, or the finger went up or down instead of in: not a pull. */
    YIELD
}

/** One reading of the finger while the edge waits to decide. */
data class EdgePressSample(
    val isPressed: Boolean,
    /** Travel from the touch down towards the inside of the screen; negative when the finger goes to the edge. */
    val inwardPx: Float,
    /** Vertical travel from the touch down, either way. */
    val verticalPx: Float,
    val touchSlopPx: Float,
    val isConsumed: Boolean = false
)

/** Horizontal travel [dxPx] as a pull into the screen: leftwards from the right edge, rightwards when left-handed. */
fun inwardTravelPx(dxPx: Float, isLeftHanded: Boolean): Float = if (isLeftHanded) dxPx else -dxPx

/**
 * The edge decision, the gesture the onboarding teaches: the finger comes in from the alphabet edge and only then
 * goes down the letters. A tap stays a tap, and a finger that goes up or down the edge without coming in is left to
 * the home.
 */
fun edgePressOutcome(sample: EdgePressSample): EdgePressOutcome = when {
    !sample.isPressed -> EdgePressOutcome.TAP
    sample.isConsumed -> EdgePressOutcome.YIELD
    sample.inwardPx > sample.touchSlopPx -> EdgePressOutcome.SCRUB
    abs(sample.verticalPx) > sample.touchSlopPx * EDGE_VERTICAL_YIELD_SLOPS -> EdgePressOutcome.YIELD
    else -> EdgePressOutcome.WAITING
}

/**
 * The home drag modifier stays on while a gesture that began on the home runs ([isGestureOn]: an edge scrub, a
 * component dragged out of a hold), even after what it opened covers the home. Taking it off ends every touch
 * inside the home, the one of that gesture included.
 */
fun isHomeDragAttached(isOverlayActive: Boolean, isGestureOn: Boolean): Boolean =
    !isOverlayActive || isGestureOn
