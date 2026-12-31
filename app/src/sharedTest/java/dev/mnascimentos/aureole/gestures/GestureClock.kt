package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performTouchInput

/** How far a resting finger trembles: well inside the touch slop, but a change the screen does not drop. */
private const val TREMBLE_PX = 0.25f

/**
 * Keeps the finger that went down on [node] where it is for [millis] (turn `mainClock.autoAdvance` off first). The
 * screen gets a trembling move at the new time, as a phone sends while a finger rests (a move that changes nothing is
 * dropped, and the hold reads its time from the events), and the test's clock moves by exactly that, so the frames
 * and the animations follow, on the computer and on a phone. The tremble goes back and forth, so the finger never
 * drifts.
 */
fun ComposeTestRule.holdFor(node: SemanticsNodeInteraction, millis: Long) {
    val start = mainClock.currentTime
    node.performTouchInput {
        val tremble = if ((currentPosition() ?: center).y > center.y) -TREMBLE_PX else TREMBLE_PX
        moveBy(Offset(0f, tremble), delayMillis = millis)
    }
    val left = start + millis - mainClock.currentTime
    if (left > 0) mainClock.advanceTimeBy(left)
}

/** How wide the node is on screen now, shrinks of its layers included. */
fun SemanticsNodeInteraction.width(): Float = fetchSemanticsNode().boundsInRoot.width
