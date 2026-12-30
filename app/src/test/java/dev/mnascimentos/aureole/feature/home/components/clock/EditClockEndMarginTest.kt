package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
 * A tab whose controls fit at rest and only its 16 dp end margin does not (Format with "Time only", where the notice
 * "This layout doesn't show the date." makes the tab taller): the sheet bounces instead of growing those few dp, and
 * the clock above it stays in sight. The screen height is taken from the measured tab, so the
 * case is the same on every font and density.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h1400dp")
class EditClockEndMarginTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var screenHeight by mutableStateOf(TALL_SCREEN)
    private val overlayState = AureoleEditOverlayState()

    private fun setFormatTab() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                Box(modifier = Modifier.fillMaxWidth().height(screenHeight)) {
                    EditClockOverlay(
                        uiState = MainUiState(),
                        clockState = ClockUiState(clockStyle = "TIME_ONLY"),
                        actions = createDefaultHomeScreenActions(),
                        onDismissRequest = {},
                        options = EditClockOverlayOptions(overlayState = overlayState, initialTab = ClockTab.FORMAT)
                    )
                }
            }
        }
        advance()
    }

    private fun advance() {
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    /**
     * Height the sheet needs to show the whole Format tab, its end margin included: what is above the last control,
     * the margin, and what the sheet draws below the pager (the tab bar).
     */
    private fun formatTabSheetHeight(): Dp {
        val sheetTop = composeTestRule.onNodeWithContentDescription(CLOSE).getUnclippedBoundsInRoot().top
        val pager = composeTestRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange))
            .getUnclippedBoundsInRoot()
        val lastTile = composeTestRule.onNodeWithText("Numeric").getUnclippedBoundsInRoot()
        val belowPager = screenHeight - pager.bottom
        return (lastTile.bottom - sheetTop) + END_MARGIN + belowPager
    }

    /** Makes the screen as tall as it takes for the Format tab to pass the rest height by [overflow]. */
    private fun setScreenWhereFormatPassesRestBy(overflow: Dp) {
        val needed = formatTabSheetHeight()
        screenHeight = (needed - overflow) / REST_FRACTION
        advance()
    }

    private fun canExpand(): Boolean {
        val handle = composeTestRule.onNodeWithContentDescription(CLOSE).fetchSemanticsNode()
        return handle.config.getOrNull(SemanticsActions.CustomActions).orEmpty().any { it.label == EXPAND }
    }

    @Test
    fun `when only the end margin does not fit, Format bounces and scrolling leaves the sheet at rest`() {
        setFormatTab()
        composeTestRule.onNodeWithText("This layout doesn't show the date.").assertIsDisplayed()

        setScreenWhereFormatPassesRestBy(END_MARGIN_ONLY)

        assertFalse("the sheet should not expand to show only its end margin", canExpand())
        composeTestRule.onNodeWithText("24 Hours").performTouchInput { swipeUp() }
        advance()
        // Still at rest: the preview only fades as the sheet leaves its rest height.
        assertFalse(overlayState.isExpanded)
        assertFalse(canExpand())
    }

    @Test
    fun `when the controls themselves do not fit, Format still expands`() {
        setFormatTab()

        setScreenWhereFormatPassesRestBy(CONTROLS_CUT)

        assertTrue(canExpand())
    }

    private companion object {
        val TALL_SCREEN = 1400.dp
        val END_MARGIN = 16.dp

        /** More than the 8 dp slack of every sheet and less than slack plus end margin. */
        val END_MARGIN_ONLY = 14.dp
        val CONTROLS_CUT = 48.dp
        const val REST_FRACTION = 0.6f
        const val SETTLE_MS = 1_500L
        const val CLOSE = "Close"
        const val EXPAND = "Expand"
    }
}
