package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The opening of a sheet only moves on by what was seen (customize-screen-refactor D-40). */
@RunWith(RobolectricTestRunner::class)
class SheetOpeningTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var opening: () -> Float

    private fun show(isAnimated: Boolean) {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            opening = rememberSheetOpening(isAnimated, tween(durationMillis = 300, easing = LinearEasing))
        }
    }

    @Test
    fun `a heavy frame moves the opening on as little as a light one`() {
        assertEquals(16_000_000L, openingStep(16_000_000L, 1f))
        assertEquals(OPENING_MAX_STEP_NANOS, openingStep(700_000_000L, 1f))
        assertEquals(32_000_000L, openingStep(16_000_000L, 0.5f))
        assertEquals(0L, openingStep(-1L, 1f))
    }

    @Test
    fun `it goes from closed to open`() {
        show(isAnimated = true)
        assertEquals(0f, opening(), 0f)

        composeTestRule.mainClock.advanceTimeBy(160)
        assertTrue(opening() in 0.2f..0.7f)

        composeTestRule.mainClock.advanceTimeBy(400)
        assertEquals(1f, opening(), 0f)
    }

    @Test
    fun `with no animation it is open from the start`() {
        show(isAnimated = false)

        assertEquals(1f, opening(), 0f)
    }
}
