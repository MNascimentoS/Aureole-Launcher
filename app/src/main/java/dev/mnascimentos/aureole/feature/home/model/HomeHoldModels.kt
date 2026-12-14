package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.toSize

/** Step of the hold loop: how often the ring is redrawn while the finger stays down. */
const val HOLD_FRAME_MS = 16L

/**
 * What every hold on the home shares (RF-15, RF-16): the ring, opening the Customize, the tutorial step and the
 * vibration of the mark.
 *
 * @property isTutorial True during the tutorial's "Touch and hold": a hold opens the Customize at the system time.
 * @property isDemo True while the onboarding shows how to hold a component (D-33): a hold only marks it.
 */
class HomeHoldController(
    val ring: HomeHoldRing,
    val onCustomize: () -> Unit,
    val isTutorial: State<Boolean>,
    val onMarked: () -> Unit,
    val isDemo: State<Boolean> = mutableStateOf(false)
) {
    /** The pointer of the hold going on, and who holds it: the first to see its down, the innermost one. */
    private var holderPointer: PointerId? = null
    private var holder: Any? = null

    /** [who] takes the hold of [pointer], unless someone inside already took it. */
    fun claim(pointer: PointerId, who: Any): Boolean {
        if (holderPointer == pointer && holder != null) return false
        holderPointer = pointer
        holder = who
        return true
    }

    /** [who] lets its hold go. */
    fun release(who: Any) {
        if (holder === who) holder = null
    }
}

/**
 * What a hold does at each step (RF-15): [stageOf] gives the stage by the time the finger has been down, [onStage]
 * runs on each change of stage, [onRelease] when the finger lifts, with the stage it reached, [onEnd] always at the
 * end and [onDown] when the finger goes down.
 */
class HomeHoldCallbacks(
    val stageOf: (Long) -> HomeHoldStage,
    val onStage: (HomeHoldStage, Offset) -> Unit,
    val onRelease: (HomeHoldStage) -> Unit,
    val onEnd: () -> Unit,
    val onDown: (Offset) -> Unit = {}
)

/** Where one hold is: its stage, how long the finger has been down and where it is now. */
class HomeHoldTracker(private val stageOf: (Long) -> HomeHoldStage, start: Offset) {
    var stage: HomeHoldStage = HomeHoldStage.Idle
        private set
    var elapsedMs = 0L
        private set
    var position = start
        private set

    /**
     * Moves the hold to [eventElapsedMs] (an event's own time) or, with none, one frame on. Returns the new stage
     * when it changed; once the Customize opened, the stage stays.
     */
    fun advance(eventElapsedMs: Long?, at: Offset?): HomeHoldStage? {
        elapsedMs = eventElapsedMs ?: (elapsedMs + HOLD_FRAME_MS)
        at?.let { position = it }
        val next = if (stage == HomeHoldStage.Customize) stage else stageOf(elapsedMs)
        val changed = next != stage
        stage = next
        return next.takeIf { changed }
    }
}

/** What the outline of a hold goes around (D-33): [bounds] in window coordinates, and how round the component is. */
data class HomeHoldMark(val bounds: Rect, val cornerRadius: Dp)

/** This rectangle at [scale] of its size, around the same center. */
internal fun Rect.scaled(scale: Float): Rect =
    Rect(
        left = center.x - width * scale / 2,
        top = center.y - height * scale / 2,
        right = center.x + width * scale / 2,
        bottom = center.y + height * scale / 2
    )

/**
 * One component's hold: the shared [controller], its own tap and menu (kept current by the composition), the press
 * feedback, how round it is ([cornerRadius]) and whether it is marked now.
 */
@Stable
class HomeHoldHandle(
    val controller: HomeHoldController,
    val onClick: State<(() -> Unit)?>,
    val onMenu: State<() -> Unit>,
    val interactionSource: MutableInteractionSource,
    val indication: Indication?,
    val cornerRadius: Dp
) {
    var isMarked by mutableStateOf(false)

    /** Where the component is, to put the ring under the finger in window coordinates. */
    var coordinates: LayoutCoordinates? = null

    /** The marked component as it shows: shrunk, and only what is on screen (D-41); null when it is not there. */
    fun mark(): HomeHoldMark? {
        val place = coordinates?.takeIf { it.isAttached } ?: return null
        val shown = Rect(place.positionInWindow(), place.size.toSize()).scaled(HomeHoldMetrics.MARKED_SCALE)
        return HomeHoldMark(
            bounds = shown.intersect(place.boundsInWindow()),
            cornerRadius = cornerRadius * HomeHoldMetrics.MARKED_SCALE
        )
    }

    /** How much the hold's wave pushes the component now (D-29), in pixels; zero with no wave on the home. */
    fun wavePush(density: Density): Offset = with(density) {
        // Still on a weak device, and once the Customize takes the waves: its backdrop blurs a still home (D-37).
        val ring = controller.ring.takeIf { it.hasWaves && !it.isLight && it.flood == null } ?: return Offset.Zero
        val at = ring.center ?: return Offset.Zero
        val place = coordinates?.takeIf { it.isAttached } ?: return Offset.Zero
        val radius = ring.waveRadius(
            startPx = HomeHoldMetrics.RING_RADIUS.toPx(),
            overshootPx = HomeHoldMetrics.WAVE_OVERSHOOT.toPx()
        ) ?: return Offset.Zero
        val item = Rect(place.positionInWindow(), place.size.toSize())
        // The waves of a hold under the sheet's edge never get to what is above it (D-36).
        if (!ring.limit.overlaps(item)) return Offset.Zero
        holdWavePush(
            item = item,
            center = at,
            radiusPx = radius,
            bandPx = HomeHoldMetrics.WAVE_PUSH_BAND.toPx(),
            pushPx = HomeHoldMetrics.WAVE_PUSH.toPx()
        ) * (1f - ring.endFraction)
    }
}
