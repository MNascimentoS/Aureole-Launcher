package dev.mnascimentos.aureole.feature.home.grid

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import dev.mnascimentos.aureole.feature.home.grid.model.GridHoldDrag
import dev.mnascimentos.aureole.feature.home.grid.model.HoldDragStep
import dev.mnascimentos.aureole.feature.home.grid.model.holdDragStep

/**
 * A component of the home held until it is marked and then moved far enough ([holdDragStep]) is dragged by that
 * same finger, the home going into edit mode under it ([GridHoldDrag.onStart]): no lifting the finger to pick it
 * up again. The cell listens on
 * the [PointerEventPass.Initial] pass, before what is inside it, so the hold is still marked when the move comes,
 * and it is there in and out of edit mode, so the touch outlives the change of mode. From the start of the drag
 * every move is consumed: nothing inside or under reacts to it. Without a mark it does nothing and takes nothing.
 */
@Composable
internal fun Modifier.gridCellHoldDrag(itemId: String, drag: GridHoldDrag): Modifier {
    val current by rememberUpdatedState(drag)
    return pointerInput(itemId) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var step = HoldDragStep.WAIT
            try {
                while (step != HoldDragStep.GIVE_UP) {
                    step = holdDragMove(awaitChangeOf(down), down, step, current)
                }
            } finally {
                // The gesture taken down under a drag (its node leaving): the component goes back.
                if (step == HoldDragStep.START) current.onCancel()
            }
        }
    }
}

/** One change of the pointer of a hold: the step after it; [HoldDragStep.GIVE_UP] ends the gesture. */
private fun AwaitPointerEventScope.holdDragMove(
    change: PointerInputChange?,
    down: PointerInputChange,
    step: HoldDragStep,
    drag: GridHoldDrag
): HoldDragStep {
    val isDragging = step == HoldDragStep.START
    if (change == null || change.changedToUpIgnoreConsumed()) {
        // A touch taken away (the system's cancel) comes as no change, or as a lift already consumed.
        if (isDragging) drag.finish(change)
        return HoldDragStep.GIVE_UP
    }
    val moved = (change.position - down.position).getDistance()
    val next = if (isDragging) {
        drag.onDrag(change.positionChange())
        step
    } else {
        holdDragStep(step == HoldDragStep.ARM, drag.isMarked(), moved, viewConfiguration.touchSlop)
    }
    if (next == HoldDragStep.START && !isDragging) drag.onStart()
    // From the mark on the move is the drag's: no swipe of the home under it.
    if (next == HoldDragStep.ARM || next == HoldDragStep.START) change.consume()
    return next
}

/** Drops the component where the finger lifted, or puts it back when the touch was taken away. */
private fun GridHoldDrag.finish(lift: PointerInputChange?) {
    if (lift == null || lift.isConsumed) {
        onCancel()
    } else {
        lift.consume()
        onEnd()
    }
}

/** The next change of the pointer of [down], or null when it is gone. */
private suspend fun AwaitPointerEventScope.awaitChangeOf(down: PointerInputChange): PointerInputChange? =
    awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
