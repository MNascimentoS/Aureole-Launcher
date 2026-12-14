package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Content a little taller than the rest height of the sheet (clock-round-13 D-19): when only its end margin does not
 * fit the sheet does not expand, and a sheet that grows only a little keeps the preview above it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h1000dp")
class OverlaySheetSmallGrowthTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var contentHeight by mutableStateOf(SMALL_CONTENT)
    private val state = AureoleEditOverlayState()

    private fun setOverlay(contentEndMargin: Dp) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                AureoleEditOverlay(
                    state = state,
                    onDismissRequest = {},
                    params = AureoleEditOverlayParams(
                        config = AureoleEditOverlayConfig(
                            title = "Growth Overlay",
                            animated = false,
                            contentEndMargin = contentEndMargin
                        ),
                        previewContent = { Text("Growth Preview") },
                        sheetContent = {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                Box(modifier = Modifier.fillMaxWidth().height(contentHeight))
                            }
                        }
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

    /** Grows the content until the whole sheet would be [overflow] taller than its rest height. */
    private fun makeContentPassRestBy(overflow: Dp) {
        val sheetTop = composeTestRule.onNodeWithContentDescription(CLOSE).getUnclippedBoundsInRoot().top
        val aroundContent = SCREEN_HEIGHT - sheetTop - contentHeight
        contentHeight = SCREEN_HEIGHT * REST_FRACTION - aroundContent + overflow
        advance()
    }

    private fun canExpand(): Boolean {
        val handle = composeTestRule.onNodeWithContentDescription(CLOSE).fetchSemanticsNode()
        return handle.config.getOrNull(SemanticsActions.CustomActions).orEmpty().any { it.label == EXPAND }
    }

    @Test
    fun `content that passes rest only by its end margin does not expand the sheet`() {
        setOverlay(contentEndMargin = 16.dp)

        makeContentPassRestBy(14.dp)

        assertFalse(canExpand())
        composeTestRule.onNodeWithText("Growth Preview").assertIsDisplayed()
    }

    @Test
    fun `without an end margin, the same content expands the sheet`() {
        setOverlay(contentEndMargin = 0.dp)

        makeContentPassRestBy(14.dp)

        assertTrue(canExpand())
    }

    @Test
    fun `a sheet that grows only a little keeps the preview above it`() {
        setOverlay(contentEndMargin = 0.dp)
        makeContentPassRestBy(40.dp)

        composeTestRule.onNodeWithContentDescription(CLOSE).performCustomAccessibilityActionWithLabel(EXPAND)
        advance()

        assertTrue(state.isExpanded)
        composeTestRule.onNodeWithText("Growth Preview").assertIsDisplayed()
    }

    private companion object {
        val SCREEN_HEIGHT = 1000.dp
        val SMALL_CONTENT = 100.dp
        const val REST_FRACTION = 0.6f
        const val SETTLE_MS = 1_500L
        const val CLOSE = "Close"
        const val EXPAND = "Expand"
    }
}
