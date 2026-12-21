package dev.mnascimentos.aureole.feature.home.components.onboarding.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WelcomeStarsTest {

    private val stars = welcomeStars()

    @Test
    fun `the same seed always gives the same field`() {
        assertEquals(WelcomeStarsSpec.COUNT, stars.size)
        assertEquals(stars, welcomeStars())
        assertNotEquals(stars, welcomeStars(seed = 8))
        assertTrue(stars.all { it.x in 0f..1f && it.y in 0f..1f && it.depth in 0f..1f })
    }

    @Test
    fun `each star has a rhythm of its own inside the range`() {
        val periods = stars.map { it.periodMs }

        assertTrue(periods.all { it in WelcomeStarsSpec.MIN_PERIOD_MS until WelcomeStarsSpec.MAX_PERIOD_MS })
        assertEquals(WelcomeStarsSpec.MIN_PERIOD_MS, periods.first())
        assertEquals(WelcomeStarsSpec.PERIOD_STEPS, periods.distinct().size)
    }

    @Test
    fun `a star glows and dims on a sine, between the two alphas`() {
        val star = WelcomeStar(x = 0f, y = 0f, depth = 0f, periodMs = 4000)

        assertEquals(WelcomeStarsSpec.MIN_ALPHA, star.alphaAt(0L), DELTA)
        assertEquals(WelcomeStarsSpec.STILL_ALPHA, star.alphaAt(1000L), DELTA)
        assertEquals(WelcomeStarsSpec.MAX_ALPHA, star.alphaAt(2000L), DELTA)
        // No jump when the period turns over.
        assertEquals(star.alphaAt(3999L), star.alphaAt(4000L), SMOOTH)
        assertEquals(star.alphaAt(0L), star.alphaAt(8000L), DELTA)
    }

    @Test
    fun `the depth sets where in its rhythm a star starts`() {
        val late = WelcomeStar(x = 0f, y = 0f, depth = 0.5f, periodMs = 4000)

        assertEquals(WelcomeStarsSpec.MAX_ALPHA, late.alphaAt(0L), DELTA)
        assertEquals(-WelcomeStarsSpec.DRIFT_DP, late.driftDpAt(0L), DELTA)
    }

    @Test
    fun `a star drifts up and down once every sixteen seconds`() {
        val star = WelcomeStar(x = 0f, y = 0f, depth = 0f, periodMs = 4000)

        assertEquals(WelcomeStarsSpec.DRIFT_DP, star.driftDpAt(0L), DELTA)
        assertEquals(0f, star.driftDpAt(4000L), DELTA)
        assertEquals(-WelcomeStarsSpec.DRIFT_DP, star.driftDpAt(8000L), DELTA)
        assertEquals(WelcomeStarsSpec.DRIFT_DP, star.driftDpAt(16_000L), DELTA)
    }

    @Test
    fun `standing still, a star keeps one alpha and its place`() {
        stars.forEach { star ->
            assertEquals(WelcomeStarsSpec.STILL_ALPHA, star.alphaAt(null), 0f)
            assertEquals(0f, star.driftDpAt(null), 0f)
        }
    }

    private companion object {
        const val DELTA = 0.001f
        const val SMOOTH = 0.01f
    }
}
