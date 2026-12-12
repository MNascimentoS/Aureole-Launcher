package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeCustomizeMotionTest {

    private val preview = Rect(100f, 800f, 500f, 1000f)

    @Test
    fun `when a component took off, should hand its bounds to the first cell born in time, once`() {
        val motion = HomeCustomizeMotion()
        motion.takeOff(preview, nowMs = 1_000)

        assertEquals(preview, motion.claimLanding(nowMs = 1_400))
        assertNull(motion.claimLanding(nowMs = 1_450))
    }

    @Test
    fun `when nothing took off or the cell is born too late, should not land`() {
        val motion = HomeCustomizeMotion()
        assertNull(motion.claimLanding(nowMs = 10))

        motion.takeOff(preview, nowMs = 1_000)
        assertNull(motion.claimLanding(nowMs = 1_000 + HomeMotionMetrics.LANDING_WINDOW_MS + 1))
        // A late claim spends the take-off: a cell born later never flies from an old preview.
        motion.takeOff(preview, nowMs = 5_000)
        assertEquals(preview, motion.claimLanding(nowMs = 5_000 + HomeMotionMetrics.LANDING_WINDOW_MS))
    }

    @Test
    fun `when the preview has no size, should not take off`() {
        val motion = HomeCustomizeMotion()
        motion.takeOff(Rect(10f, 10f, 10f, 10f), nowMs = 0)

        assertNull(motion.claimLanding(nowMs = 1))
    }

    @Test
    fun `when the Customize opens and closes, should keep the receded state it was given`() {
        val motion = HomeCustomizeMotion()
        assertFalse(motion.isReceded)

        motion.isReceded = true

        assertTrue(motion.isReceded)
    }

    @Test
    fun `when a flight starts, should be centered on the preview and scaled to fit inside it`() {
        val cell = Rect(600f, 200f, 800f, 300f)

        val start = landingStart(from = preview, to = cell)

        assertEquals(Offset(-400f, 650f), start.offset)
        // 400x200 over 200x100: twice the cell on both axes.
        assertEquals(2f, start.scale, 0.001f)
    }

    @Test
    fun `when the preview is much bigger or smaller than the cell, should clamp the scale`() {
        val small = Rect(0f, 0f, 20f, 20f)
        val big = Rect(0f, 0f, 2000f, 2000f)
        val cell = Rect(0f, 0f, 200f, 200f)

        assertEquals(HomeMotionMetrics.LANDING_MIN_SCALE, landingStart(small, cell).scale, 0.001f)
        assertEquals(HomeMotionMetrics.LANDING_MAX_SCALE, landingStart(big, cell).scale, 0.001f)
        assertEquals(HomeLandingStart(Offset.Zero, 1f), landingStart(preview, Rect.Zero))
    }
}
