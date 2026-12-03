package dev.mnascimentos.aureole.composable.undo.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Sideways swipe that dismisses the undo offer (clock-round-10 RF-12, D-12 A). */
class UndoSwipeTest {

    @Test
    fun `past the distance, either side dismisses`() {
        assertTrue(shouldDismissUndo(offsetPx = -FAR, widthPx = WIDTH, velocityPx = 0f, density = DENSITY))
        assertTrue(shouldDismissUndo(offsetPx = FAR, widthPx = WIDTH, velocityPx = 0f, density = DENSITY))
    }

    @Test
    fun `short of the distance and slow, it slides back`() {
        assertFalse(shouldDismissUndo(offsetPx = NEAR, widthPx = WIDTH, velocityPx = SLOW, density = DENSITY))
        assertFalse(shouldDismissUndo(offsetPx = 0f, widthPx = WIDTH, velocityPx = FAST, density = DENSITY))
    }

    @Test
    fun `a fast fling the way it moves dismisses, a fling back does not`() {
        assertTrue(shouldDismissUndo(offsetPx = NEAR, widthPx = WIDTH, velocityPx = FAST, density = DENSITY))
        assertFalse(shouldDismissUndo(offsetPx = NEAR, widthPx = WIDTH, velocityPx = -FAST, density = DENSITY))
    }

    @Test
    fun `it fades as it leaves`() {
        assertEquals(1f, undoSwipeAlpha(0f, WIDTH), 0f)
        assertEquals(0.5f, undoSwipeAlpha(-WIDTH / 2, WIDTH), 0.001f)
        assertEquals(0f, undoSwipeAlpha(WIDTH * 2, WIDTH), 0f)
        assertEquals(1f, undoSwipeAlpha(NEAR, 0f), 0f)
    }

    private companion object {
        const val WIDTH = 1000f
        const val FAR = 400f
        const val NEAR = 100f
        const val DENSITY = 2f
        const val SLOW = 200f
        const val FAST = 3000f
    }
}
