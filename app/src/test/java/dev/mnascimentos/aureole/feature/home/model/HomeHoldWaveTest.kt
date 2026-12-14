package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The hold's circle, waves and outline (customize-screen-refactor RF-15, D-29, D-37). */
class HomeHoldWaveTest {

    private val home = Rect(0f, 0f, 300f, 400f)
    private val ring = HomeHoldRing().apply { bounds = home }

    @Test
    fun `the ring shows where and how full, and hides`() {
        ring.show(Offset(5f, 6f), 0.5f)
        assertEquals(Offset(5f, 6f), ring.center)
        assertEquals(0.5f, ring.progress, 0f)

        ring.hide()
        assertNull(ring.center)
        assertEquals(0f, ring.progress, 0f)
        assertNull(ring.waveRadius(10f, 0f))
    }

    @Test
    fun `the wave leaves the finger and reaches the farthest corner when the hold completes`() {
        assertEquals(500f, holdWaveReach(Offset.Zero, home), 0.01f)
        assertEquals(250f, holdWaveReach(home.center, home), 0.01f)

        assertEquals(58f, holdWaveRadius(0f, 58f, 500f), 0.01f)
        assertTrue(holdWaveRadius(0.5f, 58f, 500f) < (58f + 500f) / 2)
        assertEquals(500f, holdWaveRadius(1f, 58f, 500f), 0.01f)
    }

    @Test
    fun `while the circle fills there are no waves and the home is as it was`() {
        ring.show(Offset.Zero, 0.9f)

        assertNull(ring.waveRadius(64f, 160f))
        assertEquals(0f, ring.dim, 0f)
        assertFalse(ring.hasWaves)
        assertFalse(ring.isTakingHome)
    }

    @Test
    fun `the closed circle becomes the waves, which cross the home on their own`() {
        ring.show(Offset.Zero, 0.97f)
        ring.finish(HomeHoldEnd.CLOSED)
        // The end of the gesture comes next and does not turn it into a release.
        ring.finish(HomeHoldEnd.RELEASED)

        assertEquals(HomeHoldEnd.CLOSED, ring.end)
        assertEquals(1f, ring.shownProgress, 0f)
        assertTrue(ring.isTakingHome)
        assertEquals(64f, checkNotNull(ring.waveRadius(64f, 160f)), 0.01f)

        ring.run(1f)
        assertEquals(500f, checkNotNull(ring.waveRadius(64f, 160f)), 0.01f)
    }

    @Test
    fun `waves nobody took run off the screen and let the home go`() {
        ring.show(Offset.Zero, 1f)
        ring.finish(HomeHoldEnd.CLOSED)
        ring.run(1f)
        ring.fade(0.5f)

        assertEquals(580f, checkNotNull(ring.waveRadius(64f, 160f)), 0.01f)
        assertFalse(ring.isTakingHome)
    }

    @Test
    fun `a new hold starts with no waves`() {
        ring.show(Offset.Zero, 1f)
        ring.finish(HomeHoldEnd.CLOSED)
        ring.run(0.7f)
        ring.show(Offset.Zero, 0.1f)

        assertEquals(0f, ring.wave, 0f)
        assertFalse(ring.hasWaves)
    }

    @Test
    fun `with nothing to draw them there are no waves`() {
        val alone = HomeHoldRing()
        alone.show(Offset.Zero, 1f)
        alone.finish(HomeHoldEnd.CLOSED)

        assertFalse(alone.hasWaves)
    }

    @Test
    fun `a weak device draws fewer lines`() {
        assertEquals(HomeHoldMetrics.CRESTS, ring.crests)
        assertEquals(HomeHoldMetrics.CRESTS.take(2), HomeHoldRing(isLight = true).crests)
    }

    @Test
    fun `the front leaves as the circle and is a wave soon after`() {
        assertEquals(0f, HomeHoldFront(64f, 0f).lift, 0f)
        assertEquals(1f, HomeHoldFront(64f, 0.5f).lift, 0f)
    }

    @Test
    fun `what follows the front is gone when it arrives`() {
        assertEquals(0f, HomeHoldFront(64f, 0f).wake, 0f)
        assertEquals(1f, HomeHoldFront(64f, 0.5f).wake, 0f)
        assertEquals(0f, HomeHoldFront(64f, 1f).wake, 0f)
    }

    @Test
    fun `letting go draws the progress back, and a new hold starts over`() {
        ring.show(Offset.Zero, 0.5f)
        ring.finish(HomeHoldEnd.RELEASED)
        ring.fade(1f)
        assertEquals(0.1f, ring.shownProgress, 0.01f)
        assertEquals(0f, ring.alpha, 0f)

        ring.show(Offset.Zero, 0.2f)
        assertNull(ring.end)
        assertEquals(0.2f, ring.shownProgress, 0f)
        assertEquals(1f, ring.alpha, 0f)
    }

    @Test
    fun `finishing with nothing on screen does nothing`() {
        ring.finish(HomeHoldEnd.RELEASED)
        assertNull(ring.end)
    }

    @Test
    fun `with the system animations off there are no waves and the outline stays`() {
        val still = HomeHoldRing(isStill = true).apply { bounds = home }
        still.show(Offset.Zero, 0.6f)
        assertEquals(0.6f, still.shownProgress, 0f)
        still.finish(HomeHoldEnd.CLOSED)

        assertFalse(still.hasWaves)
        assertEquals(1f, still.markAlpha, 0f)
        assertNull(still.waveRadius(58f, 160f))
    }

    @Test
    fun `the wave pushes a component away as it passes, and never the one under the finger`() {
        val item = Rect(90f, -10f, 110f, 10f)

        assertEquals(8f, holdWavePush(item, Offset.Zero, 100f, 46f, 8f).x, 0.01f)
        assertEquals(0f, holdWavePush(item, Offset.Zero, 100f, 46f, 8f).y, 0.01f)
        assertEquals(0f, holdWavePush(item, Offset.Zero, 500f, 46f, 8f).x, 0.01f)
        assertEquals(Offset.Zero, holdWavePush(item, Offset(95f, 0f), 10f, 46f, 8f))
    }

    @Test
    fun `the outline is whole while the component is marked and gone by half of the circle`() {
        ring.mark = HomeHoldMark(Rect(10f, 10f, 60f, 40f), 16.dp)
        assertEquals(1f, ring.markAlpha, 0f)

        ring.show(Offset(32f, 22f), 0.25f)
        assertEquals(0.5f, ring.markAlpha, 0.001f)

        ring.show(Offset(32f, 22f), 0.5f)
        assertEquals(0f, ring.markAlpha, 0f)
    }
}
