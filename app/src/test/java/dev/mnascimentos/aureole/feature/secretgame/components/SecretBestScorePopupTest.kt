package dev.mnascimentos.aureole.feature.secretgame.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The best score of the hidden game: its label and the score centered, one above the other. */
@RunWith(RobolectricTestRunner::class)
class SecretBestScorePopupTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `the label and the score are centered, the score below the label`() {
        composeTestRule.setContent {
            AureoleLauncherTheme { SecretBestScoreCard(bestScore = 1590, triggerText = "Thank you!") }
        }

        val label = composeTestRule.onNodeWithText("Best score").assertIsDisplayed().getUnclippedBoundsInRoot()
        val score = composeTestRule.onNodeWithText("1590").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue(score.top >= label.bottom)
        assertEquals(((label.left + label.right) / 2).value, ((score.left + score.right) / 2).value, 0.5f)
    }
}
