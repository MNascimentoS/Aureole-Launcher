package dev.mnascimentos.aureole.composable.colorpage

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.composable.colorpage.model.COLOR_ROW_DOT_TAG
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The dot of a color row is 32 dp, for a color and for "None" (clock-round-11 RF-02, D-03 B), on the title's top. */
@RunWith(RobolectricTestRunner::class)
class AureoleColorRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setRow(color: Color?) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                AureoleColorRow(title = "Text color", value = "Theme", color = color, onClick = {})
            }
        }
    }

    @Test
    fun `the color dot is 32 dp`() {
        setRow(Color.Red)

        composeTestRule.onNodeWithTag(COLOR_ROW_DOT_TAG, useUnmergedTree = true)
            .assertWidthIsEqualTo(DOT)
            .assertHeightIsEqualTo(DOT)
    }

    @Test
    fun `the None dot is 32 dp`() {
        setRow(null)

        composeTestRule.onNodeWithTag(COLOR_ROW_DOT_TAG, useUnmergedTree = true)
            .assertWidthIsEqualTo(DOT)
            .assertHeightIsEqualTo(DOT)
    }

    @Test
    fun `the dot's top lines up with the title's top (clock-round-13 RF-10, D-08 A)`() {
        setRow(Color.Red)

        val dotTop = composeTestRule.onNodeWithTag(COLOR_ROW_DOT_TAG, useUnmergedTree = true).getBoundsInRoot().top
        val titleTop = composeTestRule.onNodeWithText("Text color", useUnmergedTree = true).getBoundsInRoot().top

        assertEquals(titleTop.value, dotTop.value, TOLERANCE_DP)
    }

    @Test
    fun `the None dot also sits on top`() {
        setRow(null)

        val dotTop = composeTestRule.onNodeWithTag(COLOR_ROW_DOT_TAG, useUnmergedTree = true).getBoundsInRoot().top
        val titleTop = composeTestRule.onNodeWithText("Text color", useUnmergedTree = true).getBoundsInRoot().top

        assertEquals(titleTop.value, dotTop.value, TOLERANCE_DP)
    }

    private companion object {
        val DOT = 32.dp
        const val TOLERANCE_DP = 0.5f
    }
}
