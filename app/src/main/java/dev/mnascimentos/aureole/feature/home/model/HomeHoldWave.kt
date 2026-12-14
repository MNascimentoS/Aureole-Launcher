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

/** How a hold's wave leaves: the hold completed and it runs off the screen, or the finger let go and it draws back. */
enum class HomeHoldEnd(val durationMs: Int) {
    CLOSED(durationMs = 420),
    RELEASED(durationMs = 220)
}

/**
 * The hold's effect (RF-15, D-29, D-37): the circle that fills around the finger and, once it closes, the waves that
 * leave it and take the home. In window coordinates; hidden while [center] is null.
 *
 * @property isStill With the animations off (in the app or in the system): no waves, only the circle and the
 * outline of the component.
 * @property isLight On a weak device: fewer lines, no glow, and the components stay where they are.
 */
@Stable
class HomeHoldRing(val isStill: Boolean = false, val isLight: Boolean = false) {
    var center by mutableStateOf<Offset?>(null)
        private set

    /** How full the circle is (0 to 1), by the time the finger has been down. */
    var progress by mutableFloatStateOf(0f)
        private set

    /** How far the waves went (0 to 1) since the circle closed, on their own time: the finger may be gone. */
    var wave by mutableFloatStateOf(0f)
        private set

    /** Set while the effect is leaving; [endFraction] goes from 0 to 1 meanwhile. */
    var end by mutableStateOf<HomeHoldEnd?>(null)
        private set
    var endFraction by mutableFloatStateOf(0f)
        private set

    /** The home, in window coordinates: how far the waves go. Empty where nothing draws them, so there are none. */
    var bounds by mutableStateOf(Rect.Zero)

    /** Where the Customize sheet rests (D-36), and the home it was measured in: another home (rotated) is a guess. */
    private var measuredSheet by mutableStateOf<Pair<Rect, Rect>?>(null)
    val sheet: Rect
        get() = measuredSheet?.takeIf { (_, home) -> home == bounds }?.first ?: estimatedSheet(bounds)

    /** The hold is under the sheet's edge: the waves stop there, and fill just the sheet (D-36). */
    val isUnderSheet: Boolean
        get() = center?.let { sheet.contains(it) } == true

    /** How far the waves go: the sheet for a hold under its edge, the whole home otherwise. */
    val limit: Rect
        get() = if (isUnderSheet) sheet else bounds

    /** The waves became the Customize sheet (D-36), which now draws them; null until it takes them. */
    var flood by mutableStateOf<HomeFlood?>(null)
        private set

    /** The circle closed and the waves are on the home, until the Customize lets them go. */
    val hasWaves: Boolean
        get() = !isStill && !bounds.isEmpty && center != null && end == HomeHoldEnd.CLOSED

    /** The waves are on their way to the Customize: the home steps back under them (D-32), before any blur. */
    val isTakingHome: Boolean
        get() = hasWaves && endFraction == 0f

    /** The waves got to their limit and wait for the Customize. */
    val canFlood: Boolean
        get() = hasWaves && wave == 1f

    /** How dark the home is behind the waves; nothing once the Customize has its own backdrop up. */
    val dim: Float
        get() = flood?.holdDim ?: if (hasWaves) floodHoldDim(wave) * (1f - endFraction) else 0f

    /** What the waves are drawn with: the front and the lines behind it. */
    val crests: List<HomeHoldCrest>
        get() = if (isLight) HomeHoldMetrics.LIGHT_CRESTS else HomeHoldMetrics.CRESTS

    /** The component the hold marked (D-33), outlined until the circle takes over; null with none. */
    var mark by mutableStateOf<HomeHoldMark?>(null)

    /** How visible the outline of the marked component is: whole until the circle starts, gone by half of it. */
    val markAlpha: Float
        get() = if (center == null || isStill) 1f else (1f - progress / MARK_FADE_PROGRESS).coerceIn(0f, 1f)

    /** What is drawn of [progress]: letting go winds it back. */
    val shownProgress: Float
        get() = if (end == HomeHoldEnd.RELEASED) progress * (1f - RELEASE_REWIND * endFraction) else progress

    val alpha: Float
        get() = (progress / FADE_IN_PROGRESS).coerceIn(0f, 1f) * (1f - endFraction)

    fun show(at: Offset, fill: Float) {
        center = at
        progress = fill
        wave = 0f
        end = null
        endFraction = 0f
    }

    /** Starts leaving as [how], unless hidden or already leaving. Closed, the circle is full. */
    fun finish(how: HomeHoldEnd) {
        if (center == null || end != null) return
        if (how == HomeHoldEnd.CLOSED) progress = 1f
        end = how
    }

    /** The waves of a closed circle got to [fraction] of their way. */
    fun run(fraction: Float) {
        wave = fraction
    }

    fun fade(fraction: Float) {
        endFraction = fraction
    }

    fun measureSheet(at: Rect) {
        measuredSheet = at to bounds
    }

    /** The Customize takes the waves: from here on [flood] drains to the sheet. */
    fun startFlood() {
        if (canFlood) flood = HomeFlood(ms = 0f, from = limit, to = sheet, startsAtSheet = isUnderSheet)
    }

    fun drain(ms: Float) {
        flood = flood?.let { HomeFlood(ms = ms, from = it.from, to = sheet, startsAtSheet = it.startsAtSheet) }
    }

    fun hide() {
        center = null
        progress = 0f
        wave = 0f
        end = null
        endFraction = 0f
        flood = null
    }

    /** Radius of the front wave, from [startPx] to the farthest corner of [limit]; null with no waves. */
    fun waveRadius(startPx: Float, overshootPx: Float): Float? {
        val at = center?.takeIf { hasWaves } ?: return null
        return holdWaveRadius(wave, startPx, holdWaveReach(at, limit)) + overshootPx * endFraction
    }

    private companion object {
        const val RELEASE_REWIND = 0.8f
        const val FADE_IN_PROGRESS = 0.1f
        const val MARK_FADE_PROGRESS = 0.5f
    }
}

/** Distance from [center] to the farthest corner of [bounds]. */
fun holdWaveReach(center: Offset, bounds: Rect): Float = hypot(
    max(abs(center.x - bounds.left), abs(bounds.right - center.x)),
    max(abs(center.y - bounds.top), abs(bounds.bottom - center.y))
)

/** The front wave at [progress] of its way: slow around the finger, then faster, at [reachPx] in the end. */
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

/**
 * The waves at one moment: the front's radius, how far they went (0 to 1), how much the ripples [turn] and the [limit]
 * they flatten against, in the canvas; null with none.
 *
 * @property crests The front and the lines behind it.
 * @property hasGlow Soft light inside the front.
 */
class HomeHoldFront(
    val radiusPx: Float,
    val progress: Float,
    val turn: Float = progress,
    val limit: Rect? = null,
    val crests: List<HomeHoldCrest> = HomeHoldMetrics.CRESTS,
    val hasGlow: Boolean = true
) {
    /** The front leaves as the closed circle; by 1 it is a wave, with the others behind it. */
    val lift: Float = (progress / HomeHoldMetrics.WAVE_LIFT).coerceIn(0f, 1f)

    /** What follows the front, its lines and glow: in with [lift], gone as it arrives, so nothing stops on screen. */
    val wake: Float = lift * ((1f - progress) / HomeHoldMetrics.WAVE_LAND).coerceIn(0f, 1f)
}

/** One crest behind the front: how far, how visible and how thick. */
class HomeHoldCrest(val offset: Dp, val alpha: Float, val stroke: Dp)

/** Sizes of the hold with no design-system token (RF-15, D-29). */
object HomeHoldMetrics {
    /** A marked component shrinks a little under the finger. */
    const val MARKED_SCALE = 0.97f

    /** The outline of the marked component (D-33): how far outside it and how thick; as round as it is (D-41). */
    val MARK_OUTSET = 6.dp
    val MARK_STROKE = 2.dp
    const val MARK_FADE_MS = 140

    /** The progress circle: outside the finger, which covers up to ≈ 45 dp; under the progress, its faint track. */
    val RING_RADIUS = 64.dp
    val RING_STROKE = 6.dp
    const val TRACK_ALPHA = 0.2f

    /** Once the circle closes, the waves leave from it and take the home in this long, whatever the finger does. */
    const val WAVE_MS = 400
    const val WAVE_LIFT = 0.3f
    const val WAVE_LAND = 0.25f
    val WAVE_OVERSHOOT = 160.dp

    /** A crest only shows from here out, so none is drawn under the finger. */
    val WAVE_FADE_START = 40.dp
    val WAVE_FADE_LENGTH = 24.dp

    /** Height of the ripple of the crests at the corners; they leave the circle smooth. */
    val WAVE_AMPLITUDE = 7.dp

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
    val LIGHT_CRESTS = CRESTS.take(2)
}
