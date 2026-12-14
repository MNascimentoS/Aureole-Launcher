package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The waves of the hold flooding the home and becoming the Customize sheet (customize-screen-refactor D-36). */
class HomeHoldFloodTest {

    private val home = Rect(0f, 0f, 300f, 400f)
    private val rest = Rect(0f, 160f, 300f, 390f)
    private val ring = HomeHoldRing().apply {
        bounds = home
        measureSheet(rest)
    }

    private fun HomeHoldRing.completeAt(at: Offset) {
        show(at, 1f)
        finish(HomeHoldEnd.CLOSED)
        run(1f)
    }

    @Test
    fun `a hold over the sheet floods the whole home`() {
        ring.completeAt(Offset(150f, 20f))

        assertFalse(ring.isUnderSheet)
        assertEquals(home, ring.limit)
        assertEquals(holdWaveReach(Offset(150f, 20f), home), checkNotNull(ring.waveRadius(40f, 0f)), 0.01f)
    }

    @Test
    fun `a hold under the edge of the sheet goes only to its limits`() {
        ring.completeAt(Offset(150f, 380f))

        assertTrue(ring.isUnderSheet)
        assertEquals(rest, ring.limit)
        assertEquals(holdWaveReach(Offset(150f, 380f), rest), checkNotNull(ring.waveRadius(40f, 0f)), 0.01f)
    }

    @Test
    fun `the sheet is a guess until measured, and again in another home`() {
        assertEquals(rest, ring.sheet)

        val rotated = Rect(0f, 0f, 400f, 300f)
        ring.bounds = rotated
        assertEquals(estimatedSheet(rotated), ring.sheet)
        assertEquals(rotated.bottom, ring.sheet.bottom, 0f)
        assertTrue(ring.sheet.top in 100f..150f)
    }

    @Test
    fun `only a completed hold becomes the sheet`() {
        ring.startFlood()
        assertNull(ring.flood)

        ring.show(Offset(150f, 20f), 0.5f)
        ring.startFlood()
        assertNull(ring.flood)

        ring.finish(HomeHoldEnd.RELEASED)
        assertFalse(ring.canFlood)
    }

    @Test
    fun `the Customize takes the waves only once they arrived`() {
        ring.show(Offset(150f, 20f), 1f)
        ring.finish(HomeHoldEnd.CLOSED)
        ring.run(0.9f)
        assertFalse(ring.canFlood)

        ring.run(1f)
        assertTrue(ring.canFlood)
    }

    @Test
    fun `with the system animations off the sheet opens on its own`() {
        val still = HomeHoldRing(isStill = true).apply { bounds = home }
        still.completeAt(Offset(150f, 20f))

        assertFalse(still.canFlood)
        assertEquals(0f, still.dim, 0f)
    }

    @Test
    fun `the home darkens with the waves and comes back when nobody takes them`() {
        ring.show(Offset(150f, 20f), 1f)
        assertEquals(0f, ring.dim, 0f)
        ring.finish(HomeHoldEnd.CLOSED)
        ring.run(0.5f)
        val half = ring.dim
        ring.run(1f)
        assertTrue(half > 0f && half < ring.dim)
        assertEquals(HomeFloodMetrics.HOLD_DIM, ring.dim, 0.001f)

        ring.fade(1f)
        assertEquals(0f, ring.dim, 0f)
    }

    @Test
    fun `under a flood of the whole home the backdrop is there from the start`() {
        ring.completeAt(Offset(150f, 20f))
        ring.startFlood()

        assertEquals(1f, checkNotNull(ring.flood).backdropAlpha, 0f)
        assertEquals(0f, ring.dim, 0f)
    }

    @Test
    fun `over a home in sight the backdrop fades in and the home stays dark until then`() {
        ring.completeAt(Offset(150f, 380f))
        ring.startFlood()
        assertEquals(0f, checkNotNull(ring.flood).backdropAlpha, 0f)
        assertEquals(HomeFloodMetrics.HOLD_DIM, ring.dim, 0f)

        ring.drain(HomeFloodMetrics.BACKDROP_MS / 2f)
        assertEquals(0.5f, checkNotNull(ring.flood).backdropAlpha, 0.01f)
        assertEquals(HomeFloodMetrics.HOLD_DIM, ring.dim, 0f)

        ring.drain(HomeFloodMetrics.BACKDROP_MS.toFloat())
        assertEquals(1f, checkNotNull(ring.flood).backdropAlpha, 0f)
        assertEquals(0f, ring.dim, 0f)
    }

    @Test
    fun `the flood of the whole home starts above it and drains to the sheet`() {
        ring.completeAt(Offset(150f, 20f))
        ring.startFlood()
        val start = checkNotNull(ring.flood)
        assertEquals(-60f, start.region(60f).top, 0f)
        assertEquals(home.bottom, start.region(60f).bottom, 0f)
        assertEquals(0f, start.radius(24f), 0f)

        ring.drain(HomeFloodMetrics.END_MS.toFloat())
        val end = checkNotNull(ring.flood)
        assertEquals(rest.top, end.region(60f).top, 0.6f)
        assertEquals(rest.bottom, end.region(60f).bottom, 0.6f)
        assertEquals(24f, end.radius(24f), 0.1f)
    }

    @Test
    fun `a line behind the front drains later`() {
        ring.completeAt(Offset(150f, 20f))
        ring.startFlood()
        ring.drain(150f)
        val flood = checkNotNull(ring.flood)

        assertTrue(flood.region(60f, lagMs = 56f).top < flood.region(60f).top)
    }

    @Test
    fun `the flood of a hold under the sheet is already the sheet`() {
        ring.completeAt(Offset(150f, 380f))
        ring.startFlood()
        val flood = checkNotNull(ring.flood)

        assertTrue(flood.startsAtSheet)
        assertEquals(rest, flood.region(60f))
        assertEquals(24f, flood.radius(24f), 0f)
    }

    @Test
    fun `a sheet measured as it opens moves the end of the flood, not its start`() {
        val unmeasured = HomeHoldRing().apply { bounds = home }
        unmeasured.completeAt(Offset(150f, 380f))
        unmeasured.startFlood()
        unmeasured.measureSheet(rest)
        unmeasured.drain(0f)
        assertEquals(estimatedSheet(home), checkNotNull(unmeasured.flood).region(60f))

        unmeasured.drain(5000f)
        assertEquals(rest.top, checkNotNull(unmeasured.flood).region(60f).top, 0.1f)
        assertNotNull(unmeasured.center)
    }

    @Test
    fun `the ripple only lifts the edge, and settles`() {
        val shares = (0..20).map { it / 20f }
        fun at(ms: Float) = HomeFlood(ms, home, rest, startsAtSheet = false)

        assertTrue(shares.all { at(0f).ripple(it, 9f) == 0f })
        assertTrue(shares.all { at(150f).ripple(it, 9f) in 0f..9f })
        assertTrue(shares.any { at(150f).ripple(it, 9f) > 3f })
        assertTrue(shares.all { at(HomeFloodMetrics.END_MS.toFloat()).ripple(it, 9f) < 0.6f })
    }

    @Test
    fun `the lines leave and the content arrives before the end`() {
        assertEquals(1f, floodLineAlpha(0, 0f), 0f)
        assertTrue(floodLineAlpha(1, 300f) < floodLineAlpha(0, 300f))
        assertEquals(0f, floodLineAlpha(0, HomeFloodMetrics.END_MS.toFloat()), 0f)

        assertEquals(0f, floodContentAlpha(100f), 0f)
        assertEquals(1f, floodContentAlpha(HomeFloodMetrics.END_MS.toFloat()), 0f)
        assertEquals(0f, floodFill(0f), 0f)
        assertEquals(1f, floodFill(1f), 0f)
    }

    @Test
    fun `the corners take the edge down only near the sides`() {
        assertEquals(24f, cornerDrop(0f, 24f), 0f)
        assertEquals(0f, cornerDrop(24f, 24f), 0f)
        assertTrue(cornerDrop(10f, 24f) in 1f..10f)
        assertEquals(0f, cornerDrop(5f, 0f), 0f)
    }
}
