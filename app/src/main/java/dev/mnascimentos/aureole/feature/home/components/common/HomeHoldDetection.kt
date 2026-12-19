package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import dev.mnascimentos.aureole.feature.home.model.HOLD_FRAME_MS
import dev.mnascimentos.aureole.feature.home.model.HomeHoldCallbacks
import dev.mnascimentos.aureole.feature.home.model.HomeHoldController
import dev.mnascimentos.aureole.feature.home.model.HomeHoldStage
import dev.mnascimentos.aureole.feature.home.model.HomeHoldTracker

/**
 * One hold at a time, from down to up (RF-15), as [callbacks] say. Only the innermost listener of a touch (the first
 * to see its down, [controller]) holds it; the others let it go. Moving past the touch slop, or a touch taken by
 * someone else (a scroll) before the mark, cancels. From the mark on, every move and the lift are consumed, so
 * nothing under reacts to the same hold. A listener on the [PointerEventPass.Initial] pass sees a tap before what is
 * inside it (the view of a widget): it leaves the quick tap alone, so the widget still opens.
 */
internal suspend fun PointerInputScope.awaitHold(
    pass: PointerEventPass,
    controller: HomeHoldController,
    callbacks: HomeHoldCallbacks
) {
    val token = Any()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = pass)
        if (!controller.claim(down.id, token)) return@awaitEachGesture
        callbacks.onDown(down.position)
        val tracker = HomeHoldTracker(callbacks.stageOf, down.position)
        try {
            var isHolding = true
            while (isHolding) {
                val event = withTimeoutOrNull(HOLD_FRAME_MS) { awaitPointerEvent(pass) }
                isHolding = holdStep(event, down, HoldListener(tracker, callbacks, pass))
            }
        } finally {
            controller.release(token)
            callbacks.onEnd()
        }
    }
}

/** One step of a hold: a frame with no event, or an event. False when the hold is over. */
private fun AwaitPointerEventScope.holdStep(
    event: PointerEvent?,
    down: PointerInputChange,
    listener: HoldListener
): Boolean {
    val tracker = listener.tracker
    val callbacks = listener.callbacks
    val change = event?.changes?.firstOrNull { it.id == down.id }
    if (event != null && change == null) return false
    // The stage first, by the time of the event: a late lift is a hold, not a tap.
    tracker.advance(change?.let { it.uptimeMillis - down.uptimeMillis }, change?.position)
        ?.let { callbacks.onStage(it, tracker.position) }
    return change == null || holdContinues(change, down, listener)
}

private fun AwaitPointerEventScope.holdContinues(
    change: PointerInputChange,
    down: PointerInputChange,
    listener: HoldListener
): Boolean {
    val stage = listener.tracker.stage
    val isIdle = stage == HomeHoldStage.Idle
    if (change.changedToUpIgnoreConsumed()) {
        // A tap someone inside already took is not this one's; nor is the one they have not seen yet.
        val isTapOfInside = isIdle && (change.isConsumed || listener.pass == PointerEventPass.Initial)
        if (!isTapOfInside) {
            change.consume()
            listener.callbacks.onRelease(stage)
        }
        return false
    }
    val moved = (change.position - down.position).getDistance() > viewConfiguration.touchSlop
    val isTaken = isIdle && change.isConsumed
    if (!isIdle && !moved) change.consume()
    return !moved && !isTaken
}

/** What a hold in progress carries from step to step: its stage, what to call and the pass it listens on. */
private class HoldListener(val tracker: HomeHoldTracker, val callbacks: HomeHoldCallbacks, val pass: PointerEventPass)
