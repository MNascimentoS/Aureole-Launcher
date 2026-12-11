package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import dev.mnascimentos.aureole.feature.home.model.HOLD_FRAME_MS
import dev.mnascimentos.aureole.feature.home.model.HomeHoldController
import dev.mnascimentos.aureole.feature.home.model.HomeHoldStage

/** Full turn of the ring, in degrees, starting at the top. */
private const val FULL_TURN = 360f
private const val TOP_ANGLE = -90f

/**
 * One hold at a time, from down to up (RF-15): [stageOf] gives the stage by the time the finger has been down,
 * [onStage] runs on each change, [onRelease] when the finger lifts with the stage it reached, [onEnd] always at the
 * end. Only the innermost listener of a touch (the first to see its down, [controller]) holds it; the others let it
 * go. Moving past the touch slop, or a touch taken by someone else (a scroll) before the mark, cancels. From the
 * mark on, every move and the lift are consumed, so nothing under reacts to the same hold.
 */
internal suspend fun PointerInputScope.awaitHold(
    pass: PointerEventPass,
    stageOf: (Long) -> HomeHoldStage,
    onStage: (HomeHoldStage, Offset) -> Unit,
    onRelease: (HomeHoldStage) -> Unit,
    onEnd: () -> Unit,
    controller: HomeHoldController? = null,
    onDown: (Offset) -> Unit = {}
) {
    val token = Any()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = pass)
        if (controller != null) {
            if (controller.holderPointer == down.id && controller.holder != null) return@awaitEachGesture
            controller.holderPointer = down.id
            controller.holder = token
        }
        onDown(down.position)
        var stage: HomeHoldStage = HomeHoldStage.Idle
        var elapsed = 0L
        var position = down.position
        try {
            while (true) {
                val event = withTimeoutOrNull(HOLD_FRAME_MS) { awaitPointerEvent(pass) }
                val change = event?.changes?.firstOrNull { it.id == down.id }
                if (event != null && change == null) break
                elapsed = change?.let { it.uptimeMillis - down.uptimeMillis } ?: (elapsed + HOLD_FRAME_MS)
                change?.let { position = it.position }
                // The stage first, by the time of the event: a late lift is a hold, not a tap.
                val next = if (stage == HomeHoldStage.Customize) stage else stageOf(elapsed)
                if (next != stage) {
                    stage = next
                    onStage(next, position)
                }
                if (change == null) continue
                if (change.changedToUpIgnoreConsumed()) {
                    // A tap someone inside already took is not this one's.
                    if (stage != HomeHoldStage.Idle || !change.isConsumed) {
                        change.consume()
                        onRelease(stage)
                    }
                    break
                }
                val moved = (change.position - down.position).getDistance() > viewConfiguration.touchSlop
                if (moved || (stage == HomeHoldStage.Idle && change.isConsumed)) break
                if (stage != HomeHoldStage.Idle) change.consume()
            }
        } finally {
            if (controller?.holder === token) controller.holder = null
            onEnd()
        }
    }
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
