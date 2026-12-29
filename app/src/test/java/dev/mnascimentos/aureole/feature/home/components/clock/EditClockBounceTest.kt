package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The clock editor bounces instead of expanding when the tab in front fits at rest, measured on the device and
 * never by the tab's name.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class EditClockBounceTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setSheet(
        tab: ClockTab,
        state: AureoleEditOverlayState = AureoleEditOverlayState(),
        clockState: ClockUiState = ClockUiState()
    ) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockOverlay(
                    uiState = MainUiState(),
                    clockState = clockState,
                    actions = createDefaultHomeScreenActions(),
                    onDismissRequest = {},
                    options = EditClockOverlayOptions(overlayState = state, initialTab = tab)
                )
            }
        }
        advance()
    }

    private fun advance() {
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    /** TalkBack offers "Expand" on the handle only when the sheet can grow. */
    private fun canExpand(): Boolean {
        val handle = composeTestRule.onNodeWithContentDescription(CLOSE).fetchSemanticsNode()
        return handle.config.getOrNull(SemanticsActions.CustomActions).orEmpty().any { it.label == EXPAND }
    }

    @Test
    @Config(qualifiers = TALL_SCREEN)
    fun `on a tall screen, Format fits at rest and only bounces`() {
        setSheet(ClockTab.FORMAT)

        assertFalse(canExpand())
    }

    @Test
    @Config(qualifiers = SHORT_SCREEN)
    fun `on a short screen, Format does not fit and expands`() {
        setSheet(ClockTab.FORMAT)

        assertTrue(canExpand())
    }

    @Test
    @Config(qualifiers = PHONE_SCREEN)
    fun `expanded on Style, going to Format brings the sheet back to rest by itself`() {
        val state = AureoleEditOverlayState()
        // With a message the Style tab is taller than the rest height of this screen; Format fits.
        setSheet(ClockTab.STYLE, state, ClockUiState(clockStyle = "MSG_TIME_DATE"))
        assertTrue("Style needs room on this screen", canExpand())
        composeTestRule.onNodeWithContentDescription(CLOSE).performCustomAccessibilityActionWithLabel(EXPAND)
        advance()
        assertTrue(state.isExpanded)

        composeTestRule.onNodeWithText("Format").performClick()
        advance()

        assertFalse(state.isExpanded)
    }

    private companion object {
        const val TALL_SCREEN = "w411dp-h1400dp"
        const val SHORT_SCREEN = "w411dp-h560dp"
        const val PHONE_SCREEN = "w411dp-h960dp"
        const val SETTLE_MS = 1_500L
        const val CLOSE = "Close"
        const val EXPAND = "Expand"
    }
}
