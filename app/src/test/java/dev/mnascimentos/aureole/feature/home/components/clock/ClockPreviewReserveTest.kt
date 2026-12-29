package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.model.OVERLAY_PREVIEW_TAG
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockSheetPage
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * With the clock editor expanded, picking a font does not move the sheet: the clock
 * keeps the room of the tallest font above it, 16 dp above the sheet. A bigger text size is a bigger clock,
 * and moves it; back to rest the sheet is where it was.
 *
 * Under Robolectric the clock measures the same height in every font, so this guards the editor flow; the sheet
 * staying put while the preview changes height is proven by `PreviewReserveTest`.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class ClockPreviewReserveTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val overlayState = AureoleEditOverlayState()
    private var clockState by mutableStateOf(ClockUiState())

    private fun setSheet() {
        val actions = createDefaultHomeScreenActions().copy(
            onUpdateClockFontFamily = { clockState = clockState.copy(clockFontFamily = it) },
            onUpdateClockTextSize = { clockState = clockState.copy(clockTextSize = it) }
        )
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockOverlay(
                    uiState = MainUiState(),
                    clockState = clockState,
                    actions = actions,
                    onDismissRequest = {},
                    options = EditClockOverlayOptions(overlayState = overlayState, initialPage = ClockSheetPage.Font)
                )
            }
        }
        advance()
    }

    private fun advance() {
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    private fun handleAction(label: String) {
        composeTestRule.onNodeWithContentDescription(HANDLE).performCustomAccessibilityActionWithLabel(label)
        advance()
    }

    private fun sheetTop(): Dp =
        composeTestRule.onNodeWithContentDescription(HANDLE).getUnclippedBoundsInRoot().top - SHEET_TOP_PADDING

    private fun previewBottom(): Dp =
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).getUnclippedBoundsInRoot().bottom

    private fun pickFont(name: String) {
        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(name))
        composeTestRule.onNodeWithText(name).performClick()
        advance()
    }

    @Test
    fun `expanded, fonts of different heights leave the sheet top in place`() {
        setSheet()
        handleAction("Expand")
        assertTrue(overlayState.isExpanded)
        val top = sheetTop()

        FONTS.forEach { font ->
            pickFont(font)

            assertEquals(font, top.value, sheetTop().value, TOLERANCE)
            assertEquals(font, PREVIEW_GAP.value, (sheetTop() - previewBottom()).value, TOLERANCE)
        }
    }

    @Test
    fun `a bigger text size moves the expanded sheet, and rest stays as it was`() {
        setSheet()
        val restTop = sheetTop()
        handleAction("Expand")
        val mediumTop = sheetTop()

        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Large"))
        composeTestRule.onNodeWithText("Large").performClick()
        advance()

        assertTrue(sheetTop() > mediumTop + TOLERANCE.dp)

        handleAction("Collapse")
        assertEquals(restTop.value, sheetTop().value, TOLERANCE)
    }

    private companion object {
        val FONTS = listOf("Orbitron", "Audiowide", "Serif", "Launcher font")
        const val HANDLE = "Close"
        const val SETTLE_MS = 1_000L
        const val TOLERANCE = 0.5f
        val SHEET_TOP_PADDING = 4.dp
        val PREVIEW_GAP = 16.dp
    }
}
