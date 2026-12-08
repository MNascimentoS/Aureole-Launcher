package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.OVERLAY_PREVIEW_TAG
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHostSpec
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * In landscape every tall sheet starts 12 dp below the status bar, at rest and expanded (clock-round-14 RF-10, D-07 B,
 * D-08 B), and the preview next to it stays where it is while the sheet scrolls (RF-06, D-04 A).
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land")
class LandscapeSheetTopTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setOverlay(withPreview: Boolean, host: OverlayHostSpec = OverlayHostSpec()) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                AureoleEditOverlay(
                    onDismissRequest = {},
                    params = AureoleEditOverlayParams(
                        config = AureoleEditOverlayConfig(title = "Title", animated = false, host = host),
                        previewContent = if (withPreview) {
                            { Box(Modifier.size(PREVIEW_SIZE)) }
                        } else {
                            null
                        },
                        sheetContent = {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                repeat(ROWS) { Text("Row $it") }
                            }
                        }
                    )
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    private fun sheetTop(): Dp =
        composeTestRule.onNodeWithContentDescription(HANDLE).getUnclippedBoundsInRoot().top - SHEET_TOP_PADDING

    private fun previewTop(): Dp = composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).getUnclippedBoundsInRoot().top

    private fun scrollSheet() {
        composeTestRule.onRoot().performTouchInput {
            val x = width * SHEET_TOUCH_X
            swipe(start = Offset(x, centerY), end = Offset(x, centerY - SWIPE_PX), durationMillis = SWIPE_MS)
        }
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `next to the preview the sheet starts 12 dp below the top and the preview does not move`() {
        setOverlay(withPreview = true)
        val restPreviewTop = previewTop()
        assertEquals(TOP_MARGIN.value, sheetTop().value, TOLERANCE)

        scrollSheet()

        assertEquals(TOP_MARGIN.value, sheetTop().value, TOLERANCE)
        assertEquals(restPreviewTop.value, previewTop().value, TOLERANCE)
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).assertIsDisplayed()
    }

    @Test
    fun `a tall landscape sheet with no preview starts 12 dp below the top too`() {
        setOverlay(withPreview = false, host = OverlayHostSpec(isTallInLandscape = true))

        assertEquals(TOP_MARGIN.value, sheetTop().value, TOLERANCE)

        scrollSheet()
        assertEquals(TOP_MARGIN.value, sheetTop().value, TOLERANCE)
    }

    private companion object {
        const val HANDLE = "Close"
        const val SETTLE_MS = 1_000L
        const val ROWS = 60
        const val TOLERANCE = 1f
        const val SWIPE_PX = 200f
        const val SWIPE_MS = 400L
        const val SHEET_TOUCH_X = 0.6f
        val PREVIEW_SIZE = 120.dp
        val TOP_MARGIN = 12.dp
        val SHEET_TOP_PADDING = 4.dp
    }
}
