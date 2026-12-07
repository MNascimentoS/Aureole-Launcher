package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_SLIDE_MS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.testing.pressSystemBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The pages of the clock editor slide in and out with the tabs and the tab bar (clock-round-11 RF-07). */
@RunWith(RobolectricTestRunner::class)
class EditClockPageSlideTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val overlayState = AureoleEditOverlayState(initialExpanded = true)

    private fun setSheet(tab: ClockTab = ClockTab.STYLE) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockOverlay(
                    uiState = MainUiState(),
                    actions = createDefaultHomeScreenActions(),
                    onDismissRequest = {},
                    options = EditClockOverlayOptions(overlayState = overlayState, initialTab = tab)
                )
            }
        }
        advance(SETTLE_MS)
    }

    private fun advance(millis: Long) {
        composeTestRule.mainClock.advanceTimeBy(millis)
        composeTestRule.waitForIdle()
    }

    private fun countOf(text: String) = composeTestRule.onAllNodes(hasText(text)).fetchSemanticsNodes().size

    @Test
    fun `mid slide the page and the tabs are both drawn, and at the end only the page with no tab bar`() {
        setSheet()
        val changeFont = composeTestRule.onNodeWithText("Change font").performScrollTo()
        composeTestRule.mainClock.autoAdvance = false

        changeFont.performClick()
        advance(SHEET_PAGE_SLIDE_MS / 2L)
        assertTrue(countOf("CLOCK FONT") > 0)
        assertTrue(countOf("Change font") > 0)

        advance(SHEET_PAGE_SLIDE_MS.toLong() + FRAME_MS)
        assertTrue(countOf("CLOCK FONT") > 0)
        assertEquals(0, countOf("Change font"))
        assertEquals(0, countOf("Format"))
    }

    @Test
    fun `back slides the tabs and the tab bar back in`() {
        setSheet(tab = ClockTab.COLORS)
        val textColor = composeTestRule.onNodeWithText("Text color")
        textColor.assertExists()
        composeTestRule.mainClock.autoAdvance = false
        textColor.performClick()
        advance(SHEET_PAGE_SLIDE_MS.toLong() + FRAME_MS)
        assertEquals(0, countOf("Format"))

        composeTestRule.pressSystemBack()
        advance(SHEET_PAGE_SLIDE_MS.toLong() + FRAME_MS)

        assertTrue(countOf("Format") > 0)
        assertTrue(countOf("Card color") > 0)
        assertEquals(0, countOf("CLOCK TEXT COLOR"))
    }

    @Test
    fun `back in the middle of the slide goes back to the tabs without breaking`() {
        setSheet()
        val changeFont = composeTestRule.onNodeWithText("Change font").performScrollTo()
        composeTestRule.mainClock.autoAdvance = false

        changeFont.performClick()
        advance(SHEET_PAGE_SLIDE_MS / 2L)
        composeTestRule.pressSystemBack()
        advance(SHEET_PAGE_SLIDE_MS.toLong() * 2)

        assertEquals(0, countOf("CLOCK FONT"))
        assertTrue(countOf("Change font") > 0)
        assertTrue(countOf("Format") > 0)
    }

    @Test
    fun `expanded, Change font opens the font page with the sheet back at rest (D-18)`() {
        setSheet()
        assertTrue(overlayState.isExpanded)

        composeTestRule.onNodeWithText("Change font").performScrollTo().performClick()
        advance(SETTLE_MS)

        assertFalse(overlayState.isExpanded)
        assertTrue(countOf("CLOCK FONT") > 0)

        // Back to the tabs, the sheet stays at rest.
        composeTestRule.pressSystemBack()
        advance(SETTLE_MS)
        assertFalse(overlayState.isExpanded)
        assertTrue(countOf("Change font") > 0)
    }

    @Test
    fun `expanded, a color page keeps the sheet expanded`() {
        setSheet(tab = ClockTab.COLORS)

        composeTestRule.onNodeWithText("Text color").performClick()
        advance(SETTLE_MS)

        assertTrue(overlayState.isExpanded)
        assertTrue(countOf("CLOCK TEXT COLOR") > 0)
    }

    private companion object {
        const val SETTLE_MS = 500L
        const val FRAME_MS = 32L
    }
}
