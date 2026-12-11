package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.dp

/** Step of the hold loop: how often the ring is redrawn while the finger stays down. */
const val HOLD_FRAME_MS = 16L

/** The ring under the finger (RF-15): where it is, in the home's coordinates, and how full. Hidden while null. */
@Stable
class HomeHoldRing {
    var center by mutableStateOf<Offset?>(null)
        private set
    var progress by mutableFloatStateOf(0f)
        private set

    fun show(at: Offset, fill: Float) {
        center = at
        progress = fill
    }

    fun hide() {
        center = null
        progress = 0f
    }
}

/**
 * What every hold on the home shares (RF-15, RF-16): the ring, opening the Customize, the tutorial step and the
 * vibration of the mark.
 *
 * @property isTutorial True during the tutorial's "Touch and hold": a hold opens the Customize at the system time.
 * @property isRingFull With the system animations off, the ring shows full from the start; the times stay.
 */
class HomeHoldController(
    val ring: HomeHoldRing,
    val onCustomize: () -> Unit,
    val isTutorial: State<Boolean>,
    val isRingFull: Boolean,
    val onMarked: () -> Unit
) {
    /** The pointer of the hold going on, and who holds it: the first to see its down, the innermost one. */
    var holderPointer: PointerId? = null
    var holder: Any? = null
}

/**
 * One component's hold: the shared [controller], its own tap and menu (kept current by the composition), the press
 * feedback and whether it is marked now.
 */
@Stable
class HomeHoldHandle(
    val controller: HomeHoldController,
    val onClick: State<(() -> Unit)?>,
    val onMenu: State<() -> Unit>,
    val interactionSource: MutableInteractionSource,
    val indication: Indication?
) {
    var isMarked by mutableStateOf(false)

    /** Where the component is, to put the ring under the finger in window coordinates. */
    var coordinates: LayoutCoordinates? = null
}

/** Sizes of the hold with no design-system token (RF-15). */
object HomeHoldMetrics {
    /** Radius of the ring under the finger, the tutorial hand's. */
    val RING_RADIUS = 28.dp

    /** Stroke of the ring. */
    val RING_STROKE = 4.dp

    /** A marked component shrinks a little under the finger. */
    const val MARKED_SCALE = 0.97f
}

/** The home's hold controller; null outside the home (a component then keeps a controller of its own). */
val LocalHomeHold = staticCompositionLocalOf<HomeHoldController?> { null }
