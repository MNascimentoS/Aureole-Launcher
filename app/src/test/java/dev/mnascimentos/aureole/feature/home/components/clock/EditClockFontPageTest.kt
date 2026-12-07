package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performScrollTo
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockSheetPage
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.testing.pressSystemBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** "Change font" opens the "Clock font" page inside the clock editor (clock-round-11 RF-05, RF-06). */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class EditClockFontPageTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setSheet(
        actions: HomeScreenActions = createDefaultHomeScreenActions(),
        initialPage: ClockSheetPage? = null
    ) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockOverlay(
                    uiState = MainUiState(),
                    actions = actions,
                    onDismissRequest = {},
                    options = EditClockOverlayOptions(
                        overlayState = AureoleEditOverlayState(initialExpanded = true),
                        initialPage = initialPage
                    )
                )
            }
        }
        advance()
    }

    private fun advance() {
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    /** Opens the font page (it comes at rest, D-18) and expands it again, so the whole page is on screen. */
    private fun openFontPageExpanded() {
        composeTestRule.onNodeWithText("Change font").performScrollTo().performClick()
        advance()
        composeTestRule.onNodeWithContentDescription(HANDLE).performCustomAccessibilityActionWithLabel("Expand")
        advance()
    }

    private fun countOf(text: String) = composeTestRule.onAllNodes(hasText(text)).fetchSemanticsNodes().size

    @Test
    fun `Change font opens the Clock font page in the sheet, without the tab bar and without a back arrow`() {
        setSheet()

        openFontPageExpanded()

        composeTestRule.onNodeWithText("Clock font").assertIsDisplayed()
        composeTestRule.onNodeWithText("CLOCK FONT").assertIsDisplayed()
        composeTestRule.onNodeWithText("Clock weight").assertIsDisplayed()
        composeTestRule.onNodeWithText("TEXT SIZE").assertIsDisplayed()
        composeTestRule.onNodeWithText("Launcher font").assertIsSelected()
        assertEquals(0, countOf("Format"))
        composeTestRule.onNodeWithContentDescription("Back").assertDoesNotExist()
    }

    @Test
    fun `picking a font and a size applies at once and stays on the page, and back returns to Style`() {
        val fonts = mutableListOf<String>()
        val sizes = mutableListOf<String>()
        val actions = createDefaultHomeScreenActions().copy(
            onUpdateClockFontFamily = { fonts += it },
            onUpdateClockTextSize = { sizes += it }
        )
        setSheet(actions)
        openFontPageExpanded()

        composeTestRule.onNodeWithText("Roboto").performClick()
        composeTestRule.onNodeWithText("Large").performClick()
        advance()

        assertEquals(listOf("Roboto"), fonts)
        assertEquals(listOf("LARGE"), sizes)
        composeTestRule.onNodeWithText("CLOCK FONT").assertIsDisplayed()
        composeTestRule.pressSystemBack()
        advance()
        composeTestRule.onNodeWithText("Change font").performScrollTo().assertIsDisplayed()
        assertTrue(countOf("Format") > 0)
    }

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun `in landscape the font page shows at least one row of fonts`() {
        setSheet(initialPage = ClockSheetPage.Font)

        composeTestRule.onNodeWithText("Launcher font").assertIsDisplayed()
        composeTestRule.onNodeWithText("Istok Web").assertIsDisplayed()
    }

    private companion object {
        const val SETTLE_MS = 500L
        const val HANDLE = "Close"
    }
}
