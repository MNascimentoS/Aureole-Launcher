package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow

/** How a hold's wave leaves: the ring closed and it runs off the screen, or the finger let go and it draws back. */
enum class HomeHoldEnd(val durationMs: Int) {
    CLOSED(durationMs = 420),
    RELEASED(durationMs = 220)
}

/**
 * The hold's effect (RF-15, D-29): the progress circle around the finger and the waves that leave it and reach the
 * corners of the home when the circle closes. In window coordinates; hidden while [center] is null.
 *
 * @property isStill With the system animations off: the circle shows full from the start, with no waves.
 */
@Stable
class HomeHoldRing(val isStill: Boolean = false) {
    var center by mutableStateOf<Offset?>(null)
        private set
    var progress by mutableFloatStateOf(0f)
        private set

    /** Set while the effect is leaving; [endFraction] goes from 0 to 1 meanwhile. */
    var end by mutableStateOf<HomeHoldEnd?>(null)
        private set
    var endFraction by mutableFloatStateOf(0f)
        private set

    /** The home, in window coordinates: how far the waves go. */
    var bounds by mutableStateOf(Rect.Zero)

    /** What is drawn of [progress]: letting go winds it back. */
    val shownProgress: Float
        get() = if (end == HomeHoldEnd.RELEASED) progress * (1f - RELEASE_REWIND * endFraction) else progress

    val alpha: Float
        get() = (progress / FADE_IN_PROGRESS).coerceIn(0f, 1f) * (1f - endFraction)

    fun show(at: Offset, fill: Float) {
        center = at
        progress = if (isStill) 1f else fill
        end = null
        endFraction = 0f
    }

    /** Starts leaving as [how], unless hidden or already leaving. */
    fun finish(how: HomeHoldEnd) {
        if (center != null && end == null) end = how
    }

    fun fade(fraction: Float) {
        endFraction = fraction
    }

    fun hide() {
        center = null
        progress = 0f
        end = null
        endFraction = 0f
    }

    /** Radius of the front wave, from [startPx] to the farthest corner; null with nothing to draw. */
    fun waveRadius(startPx: Float, overshootPx: Float): Float? {
        val at = center
        if (at == null || isStill) return null
        val overshoot = if (end == HomeHoldEnd.CLOSED) overshootPx * endFraction else 0f
        return holdWaveRadius(shownProgress, startPx, holdWaveReach(at, bounds)) + overshoot
    }

    private companion object {
        const val RELEASE_REWIND = 0.8f
        const val FADE_IN_PROGRESS = 0.1f
    }
}

/** Distance from [center] to the farthest corner of [bounds]. */
fun holdWaveReach(center: Offset, bounds: Rect): Float = hypot(
    max(abs(center.x - bounds.left), abs(bounds.right - center.x)),
    max(abs(center.y - bounds.top), abs(bounds.bottom - center.y))
)

/** The front wave at [progress]: slow around the finger, then faster, at [reachPx] when the circle closes. */
fun holdWaveRadius(progress: Float, startPx: Float, reachPx: Float): Float =
    lerp(startPx, max(startPx, reachPx), progress.coerceIn(0f, 1f).pow(WAVE_EASE))

/**
 * How much the wave pushes the component at [item] away from the finger as it passes: at most [pushPx], over a band
 * of [bandPx]. Nothing for the one under the finger, which must not move during its own hold.
 */
fun holdWavePush(item: Rect, center: Offset, radiusPx: Float, bandPx: Float, pushPx: Float): Offset {
    val away = item.center - center
    val distance = away.getDistance()
    if (item.contains(center) || distance == 0f) return Offset.Zero
    val gap = (distance - radiusPx) / bandPx
    return away / distance * (pushPx * exp(-gap * gap))
}

private const val WAVE_EASE = 1.7f

/** One crest behind the front: how far, how visible and how thick. */
class HomeHoldCrest(val offset: Dp, val alpha: Float, val stroke: Dp)

/** Sizes of the hold with no design-system token (RF-15, D-29). */
object HomeHoldMetrics {
    /** Radius of the progress circle: the finger covers up to ≈ 45 dp, so the circle stays outside it. */
    val RING_RADIUS = 64.dp
    val RING_STROKE = 6.dp

    /** How visible the circle's track is, under the progress. */
    const val TRACK_ALPHA = 0.2f

    /** How much the circle opens as it leaves, once closed. */
    val RING_BURST = 26.dp

    /** A marked component shrinks a little under the finger. */
    const val MARKED_SCALE = 0.97f

    val WAVE_START = 58.dp
    val WAVE_OVERSHOOT = 160.dp

    /** A crest only shows from here out, so none crosses the progress circle. */
    val WAVE_FADE_START = 76.dp
    val WAVE_FADE_LENGTH = 24.dp

    /** Height of the ripple of the crests, from the finger to the corners. */
    val WAVE_AMPLITUDE_MIN = 1.5.dp
    val WAVE_AMPLITUDE_MAX = 7.dp

    /** Soft light inside the front wave. */
    val WAVE_GLOW = 110.dp
    const val WAVE_GLOW_ALPHA = 0.24f

    /** How much the components move as the wave passes, and over what distance. */
    val WAVE_PUSH = 8.dp
    val WAVE_PUSH_BAND = 46.dp

    val CRESTS = listOf(
        HomeHoldCrest(offset = 0.dp, alpha = 0.95f, stroke = 3.dp),
        HomeHoldCrest(offset = 26.dp, alpha = 0.5f, stroke = 2.dp),
        HomeHoldCrest(offset = 56.dp, alpha = 0.28f, stroke = 2.dp),
        HomeHoldCrest(offset = 92.dp, alpha = 0.14f, stroke = 2.dp)
    )
}
