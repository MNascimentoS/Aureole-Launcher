package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.OVERLAY_PREVIEW_TAG
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A preview with a reserve keeps its height above the expanded sheet (clock-round-15 RF-01, D-02 A): the sheet top
 * stays where the reserve puts it as the preview changes height, and the preview sits 16 dp above it. With no reserve
 * (outside the clock editor, RF-04) the sheet follows the measured preview, as before.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class PreviewReserveTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val previewHeight = mutableStateOf(SHORT)

    private fun show(withReserve: Boolean) {
        composeTestRule.setContent { AureoleLauncherTheme { TallOverlay(withReserve) } }
        settle()
        composeTestRule.onNodeWithContentDescription(HANDLE).performCustomAccessibilityActionWithLabel("Expand")
        settle()
    }

    private fun settle() {
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    private fun sheetTop(): Dp =
        composeTestRule.onNodeWithContentDescription(HANDLE).getUnclippedBoundsInRoot().top - SHEET_TOP_PADDING

    private fun previewBottom(): Dp =
        composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).getUnclippedBoundsInRoot().bottom

    private fun setPreviewHeight(height: Dp) {
        previewHeight.value = height
        settle()
    }

    @Composable
    private fun TallOverlay(withReserve: Boolean) {
        AureoleEditOverlay(
            onDismissRequest = {},
            params = AureoleEditOverlayParams(
                config = AureoleEditOverlayConfig(title = "Title", animated = false),
                previewContent = { Box(Modifier.fillMaxWidth().height(previewHeight.value)) },
                previewReserveContent = if (withReserve) {
                    { Box(Modifier.fillMaxWidth().height(TALL)) }
                } else {
                    null
                },
                sheetContent = {
                    Column(Modifier.verticalScroll(rememberScrollState())) { repeat(ROWS) { Text("Row $it") } }
                }
            )
        )
    }

    @Test
    fun `with a reserve the expanded sheet does not move as the preview changes height`() {
        show(withReserve = true)
        val top = sheetTop()

        setPreviewHeight(TALL)
        assertEquals(top.value, sheetTop().value, TOLERANCE)

        setPreviewHeight(SHORT)
        assertEquals(top.value, sheetTop().value, TOLERANCE)
    }

    @Test
    fun `under the reserve a shorter preview sits 16 dp above the sheet`() {
        show(withReserve = true)

        assertEquals(PREVIEW_GAP.value, (sheetTop() - previewBottom()).value, TOLERANCE)
    }

    @Test
    fun `with no reserve the expanded sheet follows the measured preview`() {
        show(withReserve = false)
        val top = sheetTop()

        setPreviewHeight(TALL)

        assertNotEquals(top.value, sheetTop().value, TOLERANCE)
        assertEquals((TALL - SHORT).value, (sheetTop() - top).value, TOLERANCE)
    }

    private companion object {
        const val HANDLE = "Close"
        const val SETTLE_MS = 1_000L
        const val ROWS = 80
        const val TOLERANCE = 1.5f
        val SHORT = 120.dp
        val TALL = 160.dp
        val PREVIEW_GAP = 16.dp
        val SHEET_TOP_PADDING = 4.dp
    }
}
