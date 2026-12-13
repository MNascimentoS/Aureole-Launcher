package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp

/** Times and sizes of the home's side of the Customize motion (customize-screen-refactor D-32). */
object HomeMotionMetrics {
    /** The home steps back to this scale while the Customize is up. */
    const val RECEDE_SCALE = 0.94f
    const val RECEDE_MS = 380

    /** A cell born this long after a take-off is the component that was added. */
    const val LANDING_WINDOW_MS = 1500L

    /** Spring of the flight: a soft bounce on landing. */
    const val LANDING_DAMPING = 0.72f
    const val LANDING_STIFFNESS = 260f

    /** The flying component is never drawn smaller or bigger than this, whatever the preview's size. */
    const val LANDING_MIN_SCALE = 0.6f
    const val LANDING_MAX_SCALE = 2.5f

    /** The outline that opens around the component as it lands. */
    const val PULSE_START = 0.9f
    const val PULSE_MS = 380
    const val PULSE_ALPHA = 0.6f
    val PULSE_GROWTH = 12.dp
    val PULSE_STROKE = 2.dp
}

/** Where a landing component starts: [offset] from its place, at [scale]. */
data class HomeLandingStart(val offset: Offset, val scale: Float)

/**
 * The motion the Customize shares with the home (D-32): the home steps back while it is up ([isReceded]), and a
 * component added from its preview flies from there ([takeOff]) to the cell that is born for it ([claimLanding]).
 *
 * @property ring The hold of the home, whose waves become the sheet (D-36); null with no home behind.
 */
class HomeCustomizeMotion(val ring: HomeHoldRing? = null) {
    var isReceded by mutableStateOf(false)

    private var takeOffBounds: Rect? = null
    private var takeOffMs = 0L

    /** The preview at [bounds], in the window, was sent to the home at [nowMs]. */
    fun takeOff(bounds: Rect, nowMs: Long) {
        takeOffBounds = bounds.takeUnless { it.isEmpty }
        takeOffMs = nowMs
    }

    /** The take-off bounds for a cell born at [nowMs], once; null with none in the last [LANDING_WINDOW_MS]. */
    fun claimLanding(nowMs: Long): Rect? {
        val bounds = takeOffBounds ?: return null
        takeOffBounds = null
        return bounds.takeIf { nowMs - takeOffMs in 0..HomeMotionMetrics.LANDING_WINDOW_MS }
    }
}

/** The start of the flight from [from] to [to]: centered on [from], scaled to fit inside it, within the limits. */
fun landingStart(from: Rect, to: Rect): HomeLandingStart {
    if (to.isEmpty) return HomeLandingStart(Offset.Zero, 1f)
    val scale = minOf(from.width / to.width, from.height / to.height)
        .coerceIn(HomeMotionMetrics.LANDING_MIN_SCALE, HomeMotionMetrics.LANDING_MAX_SCALE)
    return HomeLandingStart(offset = from.center - to.center, scale = scale)
}
