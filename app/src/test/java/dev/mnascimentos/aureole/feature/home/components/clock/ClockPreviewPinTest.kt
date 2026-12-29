package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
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
import dev.mnascimentos.aureole.testing.pressSystemBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The clock above the editor sheet never goes away: it rises with the sheet up to
 * the top of the safe area and stays there, the expanded sheet stops 16 dp below it and going back to rest brings it
 * back to its place.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class ClockPreviewPinTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val overlayState = AureoleEditOverlayState()

    private fun setSheet(
        clockState: ClockUiState = ClockUiState(),
        page: ClockSheetPage? = ClockSheetPage.Font,
        onDismiss: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockOverlay(
                    uiState = MainUiState(),
                    clockState = clockState,
                    actions = createDefaultHomeScreenActions(),
                    onDismissRequest = onDismiss,
                    options = EditClockOverlayOptions(overlayState = overlayState, initialPage = page)
                )
            }
        }
        advance()
    }

    private fun advance() {
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    private fun previewTop(): Dp = composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).getUnclippedBoundsInRoot().top

    private fun previewBottom(): Dp =
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).getUnclippedBoundsInRoot().bottom

    private fun sheetTop(): Dp =
        composeTestRule.onNodeWithContentDescription(HANDLE).getUnclippedBoundsInRoot().top - SHEET_TOP_PADDING

    private fun sheetFraction(): Float {
        val root = composeTestRule.onRoot().getUnclippedBoundsInRoot()
        return (root.bottom - sheetTop()).value / (root.bottom - root.top).value
    }

    /** Scrolls the font grid up: the sheet grows to its expanded height first. */
    private fun scrollGridUp() {
        // Low in the sheet, inside the grid, at rest and expanded.
        composeTestRule.onRoot().performTouchInput {
            val startY = height * GRID_TOUCH_FRACTION
            swipeUp(startY = startY, endY = startY - SWIPE_PX, durationMillis = SWIPE_MS)
        }
        advance()
    }

    private fun assertPreviewRightAboveTheSheet() {
        assertEquals(PREVIEW_GAP.value, (sheetTop() - previewBottom()).value, GAP_TOLERANCE)
    }

    @Test
    fun `scrolling the font page expands the sheet below the clock, which stays in sight`() {
        setSheet()

        scrollGridUp()

        assertTrue(overlayState.isExpanded)
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).assertIsDisplayed()
        assertTrue(previewTop() >= 0.dp)
        assertPreviewRightAboveTheSheet()
        assertTrue(sheetFraction() <= EXPANDED_FRACTION + FRACTION_TOLERANCE)
    }

    @Test
    fun `scrolling the grid of the expanded sheet does not move the clock`() {
        setSheet()
        scrollGridUp()
        val pinnedTop = previewTop()

        scrollGridUp()

        assertEquals(pinnedTop.value, previewTop().value, 0.5f)
    }

    @Test
    // Tall enough for the short "Time only" clock to leave room above the 0.9 ceiling.
    @Config(qualifiers = "w411dp-h1400dp")
    fun `with time only the sheet stops at the 0_9 ceiling and the clock stays 16 dp above it`() {
        setSheet(clockState = ClockUiState(clockStyle = "TIME_ONLY"))

        composeTestRule.onNodeWithContentDescription(HANDLE).performCustomAccessibilityActionWithLabel("Expand")
        advance()

        assertEquals(EXPANDED_FRACTION, sheetFraction(), FRACTION_TOLERANCE)
        assertPreviewRightAboveTheSheet()
        assertTrue(previewTop() > 0.dp)
    }

    @Test
    fun `back to rest the clock goes back to its place`() {
        setSheet()
        val restTop = previewTop()
        scrollGridUp()
        assertTrue(previewTop() < restTop)

        composeTestRule.onNodeWithContentDescription(HANDLE).performCustomAccessibilityActionWithLabel("Collapse")
        advance()

        assertEquals(restTop.value, previewTop().value, 0.5f)
        assertPreviewRightAboveTheSheet()
    }

    @Test
    fun `a big clock stays whole at the top and the expanded sheet starts 16 dp below it`() {
        setSheet(clockState = BIG_CLOCK)
        val restHeight = previewBottom() - previewTop()
        assertPreviewRightAboveTheSheet()

        scrollGridUp()

        assertTrue(overlayState.isExpanded)
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).assertIsDisplayed()
        // Not cut nor scaled again: the same height as at rest, from the top of the screen down.
        assertEquals(restHeight.value, (previewBottom() - previewTop()).value, 0.5f)
        assertTrue(previewTop() >= 0.dp)
        assertPreviewRightAboveTheSheet()
        assertTrue(sheetFraction() < EXPANDED_FRACTION)
    }

    @Test
    fun `opened expanded, the first frame already has the sheet below the clock`() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockOverlay(
                    uiState = MainUiState(),
                    clockState = ClockUiState(),
                    actions = createDefaultHomeScreenActions(),
                    onDismissRequest = {},
                    options = EditClockOverlayOptions(
                        overlayState = AureoleEditOverlayState(initialExpanded = true),
                        initialPage = ClockSheetPage.Font
                    )
                )
            }
        }
        composeTestRule.mainClock.advanceTimeByFrame()

        assertTrue(sheetTop() - previewBottom() >= PREVIEW_GAP - GAP_TOLERANCE.dp)
    }

    @Test
    fun `closing the editor takes the clock away with it`() {
        var dismissed = false
        setSheet(page = null, onDismiss = { dismissed = true })

        composeTestRule.pressSystemBack()
        advance()

        assertTrue(dismissed)
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).assertDoesNotExist()
    }

    private companion object {
        /** Message, time and date in the Large size: about 220 dp of clock. */
        val BIG_CLOCK = ClockUiState(clockStyle = "MSG_TIME_DATE", clockTextSize = "LARGE")
        const val HANDLE = "Close"
        const val SETTLE_MS = 1_000L
        const val EXPANDED_FRACTION = 0.9f
        const val FRACTION_TOLERANCE = 0.01f
        val SHEET_TOP_PADDING = 4.dp
        val PREVIEW_GAP = 16.dp
        const val GAP_TOLERANCE = 1.5f
        const val SWIPE_PX = 900f
        const val SWIPE_MS = 400L
        const val GRID_TOUCH_FRACTION = 0.8f
    }
}
