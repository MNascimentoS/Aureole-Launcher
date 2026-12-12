package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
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

    /** The component the hold marked (D-33), outlined until the circle takes over; null with none. */
    var mark by mutableStateOf<HomeHoldMark?>(null)

    /** What the label by the finger says now (D-33); null with nothing to say. */
    val hint: HomeHoldHint?
        get() = when {
            end != null -> null
            center != null -> HomeHoldHint.CUSTOMIZE
            mark != null -> HomeHoldHint.MENU
            else -> null
        }

    /** Where the finger is, for the label: the circle's centre, else where the mark began. */
    val hintAnchor: Offset?
        get() = center ?: mark?.finger

    /** Where the label last was, inside the home, so it fades out in place once the hold is over. */
    var lastHintFinger = Offset.Zero

    /** How visible the outline of the marked component is: whole until the circle shows, gone by half of it. */
    val markAlpha: Float
        get() = if (center == null) 1f else (1f - progress / MARK_FADE_PROGRESS).coerceIn(0f, 1f)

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

    /**
     * Radius of the progress circle, which is the last wave (D-33): [basePx] while it fills; once closed it leaves
     * after the others, part of the way to the farthest corner. Still, it only opens by [burstPx].
     */
    fun circleRadius(basePx: Float, burstPx: Float): Float {
        val at = center
        if (at == null || end != HomeHoldEnd.CLOSED) return basePx
        val reach = if (isStill) 0f else holdWaveReach(at, bounds) * LAST_WAVE_REACH
        return lerp(basePx, max(basePx + burstPx, reach), endFraction)
    }

    /** How far the circle has gone on being a wave: 0 while it fills, 1 when it is gone. */
    val circleLeaving: Float
        get() = if (end == HomeHoldEnd.CLOSED && !isStill) endFraction else 0f

    private companion object {
        const val RELEASE_REWIND = 0.8f
        const val LAST_WAVE_REACH = 0.6f
        const val FADE_IN_PROGRESS = 0.1f
        const val MARK_FADE_PROGRESS = 0.5f
    }
}

/** The component a hold marked and where the finger was then, in window coordinates (D-33). */
data class HomeHoldMark(val bounds: Rect, val finger: Offset)

/**
 * What a hold is about to do, told by the label next to the finger (D-33): [MENU] while only the component is
 * marked (letting go opens its options), [CUSTOMIZE] once the circle and the waves are on.
 */
enum class HomeHoldHint { MENU, CUSTOMIZE }

/** Where the label may go: [gapPx] away from the finger, [marginPx] from the sides, no higher than [topPx]. */
class HomeHoldHintPlace(val gapPx: Float, val marginPx: Float, val topPx: Float)

/**
 * Top-left corner of the hold's label of [label] size inside [area] (D-33): centred over [finger], above it and
 * clear of the circle; below when it would not fit under the top; never past the sides.
 */
fun holdHintTopLeft(finger: Offset, label: Size, area: Size, place: HomeHoldHintPlace): Offset {
    val maxX = max(place.marginPx, area.width - label.width - place.marginPx)
    val above = finger.y - place.gapPx - label.height
    return Offset(
        x = (finger.x - label.width / 2).coerceIn(place.marginPx, maxX),
        y = if (above >= place.topPx) above else finger.y + place.gapPx
    )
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

    /** How much the circle opens at least as it leaves, once closed, and how thin it gets as the last wave. */
    val RING_BURST = 26.dp
    val RING_WAVE_STROKE = 2.dp

    /** A marked component shrinks a little under the finger. */
    const val MARKED_SCALE = 0.97f

    /** The outline of the marked component (D-33): how far outside it, how round and how thick. */
    val MARK_OUTSET = 6.dp
    val MARK_RADIUS = 22.dp
    val MARK_STROKE = 2.dp
    const val MARK_FADE_MS = 140

    /** The label sits this far from the finger, outside the circle, and fades in this long. */
    val HINT_GAP = 88.dp
    const val HINT_FADE_MS = 140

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
