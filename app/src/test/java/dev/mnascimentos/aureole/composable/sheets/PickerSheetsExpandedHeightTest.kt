package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorOptions
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.model.OVERLAY_PREVIEW_TAG
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.model.FONT_KEY_LAUNCHER
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockBottomSheet
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockOverlay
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
 * Expanded, the font and palette pickers reach the ceiling of the overlay, on a phone-sized
 * screen where the catalog is shorter than the ceiling. The clock pages and the pickers with the mini-home stop below
 * their pinned preview instead; the color mode, with no preview, still reaches 0.9.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class PickerSheetsExpandedHeightTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun expandAndMeasure(
        expand: () -> Unit = {
            composeTestRule.onNodeWithContentDescription(HANDLE).performCustomAccessibilityActionWithLabel("Expand")
        },
        handle: () -> SemanticsNodeInteraction = { composeTestRule.onNodeWithContentDescription(HANDLE) },
        sheet: @Composable () -> Unit
    ): Float {
        composeTestRule.setContent { AureoleLauncherTheme { sheet() } }
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
        expand()
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
        val root = composeTestRule.onRoot().getUnclippedBoundsInRoot()
        val sheetTop = handle().getUnclippedBoundsInRoot().top - SHEET_TOP_PADDING
        return (root.bottom - sheetTop).value / (root.bottom - root.top).value
    }

    /**
     * A sheet with a preview pins it: expanded, it stops 16 dp below the preview (the
     * clock, the mini-home), never above the 0.9 ceiling, and the preview is still on screen.
     */
    private fun assertStopsBelowThePreview(fraction: Float) {
        val previewBottom = composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).getUnclippedBoundsInRoot().bottom
        val sheetTop = composeTestRule.onNodeWithContentDescription(HANDLE).getUnclippedBoundsInRoot().top -
            SHEET_TOP_PADDING
        assertTrue(fraction <= EXPANDED_FRACTION + FRACTION_TOLERANCE)
        assertEquals(PREVIEW_GAP.value, (sheetTop - previewBottom).value, GAP_TOLERANCE)
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).assertIsDisplayed()
    }

    /** The clock editor open on its "Clock font" page. */
    @Composable
    private fun ClockFontSheet() {
        EditClockOverlay(
            uiState = MainUiState(),
            clockState = ClockUiState(),
            actions = createDefaultHomeScreenActions(),
            onDismissRequest = {},
            options = EditClockOverlayOptions(initialPage = ClockSheetPage.Font)
        )
    }

    @Test
    fun `the clock font page stops below the pinned clock`() {
        val fraction = expandAndMeasure { ClockFontSheet() }

        assertStopsBelowThePreview(fraction)
    }

    @Test
    fun `dragging the handle of the font page up stops below the pinned clock`() {
        val fraction = expandAndMeasure(
            expand = {
                composeTestRule.onNodeWithContentDescription(HANDLE)
                    .performTouchInput { swipeUp(startY = top, endY = top - SWIPE_PX, durationMillis = SWIPE_MS) }
            }
        ) { ClockFontSheet() }

        assertStopsBelowThePreview(fraction)
    }

    @Test
    fun `pulling the font grid up at its top expands the sheet below the pinned clock`() {
        val fraction = expandAndMeasure(
            expand = {
                composeTestRule.onNodeWithText("Roboto")
                    .performTouchInput {
                        swipeUp(
                            startY = centerY,
                            endY = centerY - SWIPE_PX,
                            durationMillis = SWIPE_MS
                        )
                    }
            }
        ) { ClockFontSheet() }

        assertStopsBelowThePreview(fraction)
    }

    @Test
    fun `the font page opened from the clock sheet stops below the pinned clock`() {
        val fraction = expandAndMeasure(
            expand = {
                composeTestRule.onNodeWithText("Change font").performScrollTo().performClick()
                composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
                composeTestRule.waitForIdle()
                // The page is drawn inside the clock sheet: there is only its handle.
                composeTestRule.onNodeWithContentDescription(HANDLE)
                    .performCustomAccessibilityActionWithLabel("Expand")
            }
        ) {
            EditClockBottomSheet(
                uiState = MainUiState(),
                clockState = ClockUiState(),
                actions = createDefaultHomeScreenActions(),
                onDismissRequest = {}
            )
        }

        assertStopsBelowThePreview(fraction)
    }

    @Test
    fun `the launcher font picker stops below its pinned mini-home`() {
        val fraction = expandAndMeasure {
            PickFontBottomSheet(selectedFontName = FONT_KEY_LAUNCHER, onFontSelected = {}, onDismissRequest = {})
        }

        assertStopsBelowThePreview(fraction)
    }

    @Test
    fun `the palette picker stops below its pinned mini-home`() {
        val fraction = expandAndMeasure {
            PickPaletteBottomSheet(selectedPaletteName = "", onPaletteSelected = {}, onDismissRequest = {})
        }

        assertStopsBelowThePreview(fraction)
    }

    @Test
    fun `the palette picker in color mode reaches the ceiling`() {
        val fraction = expandAndMeasure {
            PickPaletteBottomSheet(
                color = ComponentColorOptions(
                    role = ComponentColorRole.TEXT,
                    title = "Text color",
                    subtitle = null,
                    selected = null,
                    themeColor = Color.White,
                    onSelect = {}
                ),
                onDismissRequest = {}
            )
        }

        assertEquals(EXPANDED_FRACTION, fraction, FRACTION_TOLERANCE)
    }

    private companion object {
        const val HANDLE = "Close"
        const val SETTLE_MS = 1_000L
        const val EXPANDED_FRACTION = 0.9f
        const val FRACTION_TOLERANCE = 0.01f
        val SHEET_TOP_PADDING = 4.dp
        val PREVIEW_GAP = 16.dp
        const val GAP_TOLERANCE = 1.5f
        const val SWIPE_PX = 900f
        const val SWIPE_MS = 400L
    }
}
