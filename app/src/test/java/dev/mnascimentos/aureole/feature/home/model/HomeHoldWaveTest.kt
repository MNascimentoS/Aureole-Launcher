package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The hold's progress circle and waves (customize-screen-refactor RF-15, D-29). */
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
    fun `the wave leaves the finger and reaches the farthest corner when the circle closes`() {
        assertEquals(500f, holdWaveReach(Offset.Zero, home), 0.01f)
        assertEquals(250f, holdWaveReach(home.center, home), 0.01f)

        assertEquals(58f, holdWaveRadius(0f, 58f, 500f), 0.01f)
        assertTrue(holdWaveRadius(0.5f, 58f, 500f) < (58f + 500f) / 2)
        assertEquals(500f, holdWaveRadius(1f, 58f, 500f), 0.01f)
    }

    @Test
    fun `closing keeps the progress full and runs the wave off the screen`() {
        ring.show(Offset.Zero, 1f)
        ring.finish(HomeHoldEnd.CLOSED)
        // The end of the gesture comes next and does not turn it into a release.
        ring.finish(HomeHoldEnd.RELEASED)
        ring.fade(0.5f)

        assertEquals(HomeHoldEnd.CLOSED, ring.end)
        assertEquals(1f, ring.shownProgress, 0f)
        assertEquals(0.5f, ring.alpha, 0.01f)
        assertEquals(580f, checkNotNull(ring.waveRadius(58f, 160f)), 0.01f)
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
    fun `with the system animations off the circle is full from the start and there are no waves`() {
        val still = HomeHoldRing(isStill = true)
        still.show(Offset.Zero, 0.1f)

        assertEquals(1f, still.progress, 0f)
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
    fun `the label says options while marked, customize with the circle, and nothing once the hold ends`() {
        assertNull(ring.hint)

        ring.mark = HomeHoldMark(bounds = Rect(10f, 10f, 60f, 40f), finger = Offset(30f, 20f))
        assertEquals(HomeHoldHint.MENU, ring.hint)
        assertEquals(Offset(30f, 20f), ring.hintAnchor)
        assertEquals(1f, ring.markAlpha, 0f)

        ring.show(Offset(32f, 22f), 0.25f)
        assertEquals(HomeHoldHint.CUSTOMIZE, ring.hint)
        assertEquals(Offset(32f, 22f), ring.hintAnchor)
        assertEquals(0.5f, ring.markAlpha, 0.001f)

        ring.show(Offset(32f, 22f), 0.5f)
        assertEquals(0f, ring.markAlpha, 0f)

        ring.finish(HomeHoldEnd.RELEASED)
        assertNull(ring.hint)
    }

    @Test
    fun `the label sits above the finger, below with no room, and never past the sides`() {
        val label = Size(100f, 20f)
        val area = Size(300f, 400f)
        val place = HomeHoldHintPlace(gapPx = 50f, marginPx = 8f, topPx = 30f)

        assertEquals(Offset(100f, 130f), holdHintTopLeft(Offset(150f, 200f), label, area, place))
        assertEquals(Offset(100f, 110f), holdHintTopLeft(Offset(150f, 60f), label, area, place))
        assertEquals(Offset(8f, 130f), holdHintTopLeft(Offset(10f, 200f), label, area, place))
        assertEquals(Offset(192f, 130f), holdHintTopLeft(Offset(295f, 200f), label, area, place))
    }

    @Test
    fun `the progress circle is the last wave, leaving after the others once closed`() {
        ring.bounds = home
        ring.show(Offset.Zero, 0.5f)
        assertEquals(64f, ring.circleRadius(64f, 26f), 0f)
        assertEquals(0f, ring.circleLeaving, 0f)

        ring.show(Offset.Zero, 1f)
        ring.finish(HomeHoldEnd.CLOSED)
        ring.fade(1f)
        assertEquals(300f, ring.circleRadius(64f, 26f), 0.01f)
        assertEquals(1f, ring.circleLeaving, 0f)

        ring.show(Offset.Zero, 0.5f)
        ring.finish(HomeHoldEnd.RELEASED)
        ring.fade(1f)
        assertEquals(64f, ring.circleRadius(64f, 26f), 0f)
    }

    @Test
    fun `with the animations off the closed circle only opens a little`() {
        val still = HomeHoldRing(isStill = true)
        still.bounds = home
        still.show(Offset.Zero, 1f)
        still.finish(HomeHoldEnd.CLOSED)
        still.fade(1f)

        assertEquals(90f, still.circleRadius(64f, 26f), 0.01f)
        assertEquals(0f, still.circleLeaving, 0f)
    }
}
