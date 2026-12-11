package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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

/** Full turn of the ring, in degrees, starting at the top. */
private const val FULL_TURN = 360f
private const val TOP_ANGLE = -90f

/**
 * One hold at a time, from down to up (RF-15), as [callbacks] say. Only the innermost listener of a touch (the first
 * to see its down, [controller]) holds it; the others let it go. Moving past the touch slop, or a touch taken by
 * someone else (a scroll) before the mark, cancels. From the mark on, every move and the lift are consumed, so
 * nothing under reacts to the same hold.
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
                isHolding = holdStep(event, down, tracker, callbacks)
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
    tracker: HomeHoldTracker,
    callbacks: HomeHoldCallbacks
): Boolean {
    val change = event?.changes?.firstOrNull { it.id == down.id }
    if (event != null && change == null) return false
    // The stage first, by the time of the event: a late lift is a hold, not a tap.
    tracker.advance(change?.let { it.uptimeMillis - down.uptimeMillis }, change?.position)
        ?.let { callbacks.onStage(it, tracker.position) }
    return change == null || holdContinues(change, down, tracker.stage, callbacks)
}

private fun AwaitPointerEventScope.holdContinues(
    change: PointerInputChange,
    down: PointerInputChange,
    stage: HomeHoldStage,
    callbacks: HomeHoldCallbacks
): Boolean {
    val isIdle = stage == HomeHoldStage.Idle
    if (change.changedToUpIgnoreConsumed()) {
        // A tap someone inside already took is not this one's.
        if (!isIdle || !change.isConsumed) {
            change.consume()
            callbacks.onRelease(stage)
        }
        return false
    }
    val moved = (change.position - down.position).getDistance() > viewConfiguration.touchSlop
    val isTaken = isIdle && change.isConsumed
    if (!isIdle && !moved) change.consume()
    return !moved && !isTaken
}

/** The hold ring: an arc from the top, [progress] of a full turn, round caps. */
internal fun DrawScope.drawHoldRing(center: Offset, progress: Float, color: Color, radiusPx: Float, strokePx: Float) {
    drawArc(
        color = color,
        startAngle = TOP_ANGLE,
        sweepAngle = FULL_TURN * progress.coerceIn(0f, 1f),
        useCenter = false,
        topLeft = Offset(center.x - radiusPx, center.y - radiusPx),
        size = Size(radiusPx * 2, radiusPx * 2),
        style = Stroke(strokePx, cap = StrokeCap.Round)
    )
}
