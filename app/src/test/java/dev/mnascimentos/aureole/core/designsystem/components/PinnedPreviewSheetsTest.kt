package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.composable.sheets.ComponentColorSheet
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorOptions
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.OVERLAY_PREVIEW_TAG
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.EditContainerScreen
import dev.mnascimentos.aureole.feature.home.components.containers.model.EditContainerScreenParams
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Every sheet with a preview pins it (clock-round-14 RF-07, D-01 C): expanded, the preview is still in sight and the
 * sheet stops 16 dp below it. A sheet that turns the pin off keeps the fade of today.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class PinnedPreviewSheetsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun show(sheet: @Composable () -> Unit) {
        composeTestRule.setContent { AureoleLauncherTheme { sheet() } }
        settle()
    }

    private fun settle() {
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    private fun expand() {
        composeTestRule.onNodeWithContentDescription(HANDLE).performCustomAccessibilityActionWithLabel("Expand")
        settle()
    }

    /** Drags the handle up: expands the sheet when it can, stretches and springs back when it cannot. */
    private fun dragUp() {
        composeTestRule.onNodeWithContentDescription(HANDLE)
            .performTouchInput { swipeUp(startY = top, endY = top - SWIPE_PX, durationMillis = SWIPE_MS) }
        settle()
    }

    private fun gapBelowThePreview(): Dp {
        val previewBottom = composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).getUnclippedBoundsInRoot().bottom
        val sheetTop = composeTestRule.onNodeWithContentDescription(HANDLE).getUnclippedBoundsInRoot().top -
            SHEET_TOP_PADDING
        return sheetTop - previewBottom
    }

    private fun assertPinnedAboveTheSheet() {
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).assertIsDisplayed()
        assertTrue(gapBelowThePreview() >= PREVIEW_GAP - GAP_TOLERANCE)
    }

    @Composable
    private fun TallOverlay(pinsPreview: Boolean) {
        AureoleEditOverlay(
            onDismissRequest = {},
            params = AureoleEditOverlayParams(
                config = AureoleEditOverlayConfig(title = "Title", animated = false, pinsPreview = pinsPreview),
                previewContent = { Box(Modifier.size(PREVIEW_SIZE)) },
                sheetContent = {
                    Column(Modifier.verticalScroll(rememberScrollState())) { repeat(ROWS) { Text("Row $it") } }
                }
            )
        )
    }

    @Test
    fun `by default an expanded overlay keeps its preview in sight, 16 dp above the sheet`() {
        show { TallOverlay(pinsPreview = true) }

        expand()

        assertPinnedAboveTheSheet()
    }

    @Test
    fun `with the pin off the preview fades away as the sheet expands`() {
        show { TallOverlay(pinsPreview = false) }

        expand()

        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).assertIsNotDisplayed()
    }

    @Test
    fun `the color picker over a component keeps the component in sight`() {
        show {
            ComponentColorSheet(
                options = ComponentColorOptions(
                    role = ComponentColorRole.TEXT,
                    title = "Text color",
                    subtitle = null,
                    selected = null,
                    themeColor = Color.White,
                    onSelect = {},
                    preview = { Box(Modifier.size(PREVIEW_SIZE)) }
                ),
                onDismissRequest = {}
            )
        }

        dragUp()

        assertPinnedAboveTheSheet()
    }

    @Test
    fun `the group sheet keeps the group in sight`() {
        show {
            ProvideHomeUiState(MainUiState()) {
                EditContainerScreen(
                    params = EditContainerScreenParams(
                        panel = ContainerModel(id = "group"),
                        allApps = emptyList(),
                        onDismiss = {},
                        onSave = {},
                        isNew = false,
                        areTipsSeen = true,
                        onTipsSeen = {}
                    )
                )
            }
        }

        dragUp()

        assertPinnedAboveTheSheet()
    }

    private companion object {
        const val HANDLE = "Close"
        const val SETTLE_MS = 1_000L
        const val ROWS = 80
        const val SWIPE_PX = 900f
        const val SWIPE_MS = 400L
        val PREVIEW_SIZE = 160.dp
        val PREVIEW_GAP = 16.dp
        val GAP_TOLERANCE = 1.5.dp
        val SHEET_TOP_PADDING = 4.dp
    }
}
