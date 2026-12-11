package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** One hold step by step, and who holds a touch (customize-screen-refactor RF-15). */
class HomeHoldTrackerTest {

    private val tracker = HomeHoldTracker({ homeHoldStage(it, LONG_PRESS) }, Offset.Zero)

    @Test
    fun `frames move the hold one frame at a time and report only changes of stage`() {
        assertNull(tracker.advance(null, null))
        assertEquals(HOLD_FRAME_MS, tracker.elapsedMs)

        assertEquals(HomeHoldStage.Marked, tracker.advance(LONG_PRESS, Offset(1f, 2f)))
        assertEquals(Offset(1f, 2f), tracker.position)
        assertNull(tracker.advance(LONG_PRESS + 1, null))
    }

    @Test
    fun `once the Customize opened, the stage stays`() {
        assertEquals(HomeHoldStage.Customize, tracker.advance(2_000, null))

        assertNull(tracker.advance(3_000, null))
        assertEquals(HomeHoldStage.Customize, tracker.stage)
    }

    @Test
    fun `the innermost listener holds a touch and the others let it go until it is released`() {
        val controller = HomeHoldController(
            ring = HomeHoldRing(),
            onCustomize = {},
            isTutorial = mutableStateOf(false),
            isRingFull = false,
            onMarked = {}
        )
        val inner = Any()
        val outer = Any()

        assertTrue(controller.claim(PointerId(1), inner))
        assertFalse(controller.claim(PointerId(1), outer))
        controller.release(inner)
        assertTrue(controller.claim(PointerId(2), outer))
    }

    @Test
    fun `the ring shows where and how full, and hides`() {
        val ring = HomeHoldRing()

        ring.show(Offset(5f, 6f), 0.5f)
        assertEquals(Offset(5f, 6f), ring.center)
        assertEquals(0.5f, ring.progress, 0f)

        ring.hide()
        assertNull(ring.center)
        assertEquals(0f, ring.progress, 0f)
    }

    private companion object {
        const val LONG_PRESS = 400L
    }
}
