package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Times and sizes of the waves that flood the home and become the Customize sheet (D-36). */
object HomeFloodMetrics {
    /** The flood drains to the sheet in about [OPEN_MS]; by [END_MS] it matches the sheet to the pixel. */
    const val OPEN_MS = 560
    const val END_MS = 700

    /** With no Customize by then, the waves leave on their own. */
    const val HANDOFF_TIMEOUT_MS = 1000L

    /** The flood is as opaque as the sheet past this share of the waves. */
    const val FILL_AT = 0.75f

    /**
     * The home is this dark when the waves arrive, with no blur: it would be redone at every frame of a moving home.
     * Blurred and fully dark, the backdrop of the Customize comes in this long after it opens, over a still home.
     */
    const val HOLD_DIM = 0.85f
    const val BACKDROP_MS = 160

    /** The flood waits for the first frames of the Customize, the heaviest ones, before it drains. */
    const val SETTLE_FRAMES = 2

    /** The content of the sheet comes in while the flood drains, from a little above its place. */
    const val CONTENT_DELAY_MS = 157
    const val CONTENT_FADE_MS = 180
    val CONTENT_SHIFT = 18.dp

    /** A flood of the whole home drains from this far above it. */
    val DRAIN_RISE = 60.dp

    /** Ripple of the top edge while it drains: height, how fast it comes in, how many across and how it moves. */
    val RIPPLE = 9.dp
    const val RIPPLE_IN_MS = 120f
    const val RIPPLES_ACROSS = 1.2f
    const val RIPPLE_SPEED = 7f
    val EDGE_STEP = 4.dp

    /** The lines over the edge leave after this share of [OPEN_MS], the ones behind it sooner than the front. */
    const val LINES_HOLD = 0.25f
    const val FRONT_LINE_FADE = 0.7f
    const val BACK_LINES_FADE = 0.45f

    /** Each line behind the front follows the edge this much later, as a share of [OPEN_MS]. */
    const val LINE_LAG = 0.05f

    /** Share of the home the sheet takes, until it is measured for the first time. */
    const val SHEET_SHARE = 0.58f
}

/** The color of the waves, what darkens the home behind them, and the color and top corners of the sheet. */
data class HomeHoldLook(val wave: Color, val scrim: Color, val surface: Color, val sheetRadius: Dp)

/** Paths the hold draws with, reused from frame to frame. */
class HomeHoldPaths {
    val wave = Path()
    val clip = Path()
}

private const val SPRING_SPEED = 7.2f
private const val SPRING_DAMPING = 0.86f
private const val RIPPLE_DECAY = 0.42f
private const val SMOOTH_STEP = 3f

/** How far the flood drained [ms] after the Customize opened: 0 to 1 on a spring, with a slight overshoot. */
fun floodDrain(ms: Float): Float {
    if (ms <= 0f) return 0f
    val time = SPRING_SPEED * ms / HomeFloodMetrics.OPEN_MS
    val damped = sqrt(1f - SPRING_DAMPING * SPRING_DAMPING)
    val swing = cos(damped * time) + SPRING_DAMPING / damped * sin(damped * time)
    return 1f - exp(-SPRING_DAMPING * time) * swing
}

/** How dark the home is while the waves cross it, at [progress] (0 to 1). */
fun floodHoldDim(progress: Float): Float = HomeFloodMetrics.HOLD_DIM * smoothStep(progress)

/** How opaque the flood is while the waves cross the home. */
fun floodFill(progress: Float): Float = smoothStep(progress / HomeFloodMetrics.FILL_AT)

/** How visible the content of the sheet is [ms] after it opened. */
fun floodContentAlpha(ms: Float): Float =
    ((ms - HomeFloodMetrics.CONTENT_DELAY_MS) / HomeFloodMetrics.CONTENT_FADE_MS).coerceIn(0f, 1f)

/** How visible the line [index] over the draining edge is (0 = the front). */
fun floodLineAlpha(index: Int, ms: Float): Float {
    val fade = if (index == 0) HomeFloodMetrics.FRONT_LINE_FADE else HomeFloodMetrics.BACK_LINES_FADE
    return 1f - smoothStep((ms / HomeFloodMetrics.OPEN_MS - HomeFloodMetrics.LINES_HOLD) / fade)
}

/** Where the sheet rests in a [home] where it was never measured. */
fun estimatedSheet(home: Rect): Rect =
    home.copy(top = home.bottom - home.height * HomeFloodMetrics.SHEET_SHARE)

/**
 * The flood [ms] after the Customize opened, draining [from] where the waves stopped [to] the sheet.
 *
 * @property startsAtSheet The waves stopped at the sheet's own edge (a hold under it): nothing to drain, the edge only
 * ripples.
 */
class HomeFlood(val ms: Float, val from: Rect, val to: Rect, val startsAtSheet: Boolean) {
    /**
     * How visible the backdrop of the Customize is. Under a flood of the whole home it is there from the start, with
     * nobody seeing it arrive; over a home still in sight it fades in.
     */
    val backdropAlpha: Float
        get() = if (startsAtSheet) (ms / HomeFloodMetrics.BACKDROP_MS).coerceIn(0f, 1f) else 1f

    /** How dark the waves keep the home, until that backdrop covers it. */
    val holdDim: Float
        get() = if (backdropAlpha < 1f) HomeFloodMetrics.HOLD_DIM else 0f

    /** What the flood covers now, its edge still flat; [lagMs] behind for the lines that follow it. */
    fun region(risePx: Float, lagMs: Float = 0f): Rect {
        val start = if (startsAtSheet) from else from.copy(top = from.top - risePx)
        return lerp(start, to, floodDrain(ms - lagMs))
    }

    /** How round the top corners are: the sheet's, reached as the flood gets to it. */
    fun radius(sheetRadiusPx: Float): Float =
        if (startsAtSheet) sheetRadiusPx else sheetRadiusPx * floodDrain(ms).coerceIn(0f, 1f).pow(CORNER_EASE)

    /** How far the ripple lifts the edge at [share] of its width. Never under it: there the sheet already shows. */
    fun ripple(share: Float, heightPx: Float): Float {
        val strength = (ms / HomeFloodMetrics.RIPPLE_IN_MS).coerceIn(0f, 1f) *
            exp(-ms / (HomeFloodMetrics.OPEN_MS * RIPPLE_DECAY))
        val turn = 2f * PI.toFloat() * HomeFloodMetrics.RIPPLES_ACROSS * share -
            HomeFloodMetrics.RIPPLE_SPEED * ms / HomeFloodMetrics.OPEN_MS
        return heightPx * strength * (1f + sin(turn)) / 2f
    }

    private companion object {
        const val CORNER_EASE = 3
    }
}

/** How far a top corner of [radiusPx] takes the edge down, [sidePx] away from the nearest side. */
fun cornerDrop(sidePx: Float, radiusPx: Float): Float {
    if (sidePx >= radiusPx) return 0f
    val inside = radiusPx - sidePx.coerceAtLeast(0f)
    return radiusPx - sqrt(radiusPx * radiusPx - inside * inside)
}

private fun smoothStep(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (SMOOTH_STEP - 2f * t)
}
