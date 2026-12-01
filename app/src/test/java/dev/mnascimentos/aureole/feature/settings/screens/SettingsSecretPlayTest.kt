package dev.mnascimentos.aureole.feature.settings.screens

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsNavigationActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * `jogo-secreto-play-nuvens` RF-01, D-02 = A: Play in the best score popup opens like the 5 taps and counts as
 * played; only opening the popup does not.
 */
@RunWith(RobolectricTestRunner::class)
class SettingsSecretPlayTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var opened = 0

    private fun setContent(isSoundOn: Boolean = true) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsRootScreen(
                    uiState = SettingsUiState(secretSoundOn = isSoundOn),
                    navigation = SettingsNavigationActions({}, {}, {}),
                    secretActions = SecretGameActions(onOpened = { opened++ }),
                    onSecretGameOver = {}
                )
            }
        }
    }

    private fun openPopup() {
        composeTestRule.onNodeWithText("Thank you!").performScrollTo().performTouchInput { longClick() }
        composeTestRule.onNodeWithText("Play").assertExists()
    }

    @Test
    fun `only opening the popup does not count as played`() {
        setContent()
        openPopup()
        assertEquals(0, opened)
    }

    @Test
    fun `play in the popup opens the game and counts as played once`() {
        setContent()
        openPopup()
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithText("Play").performClick()
        assertEquals(1, opened)
    }

    @Test
    fun `play with the sound off still opens and counts`() {
        setContent(isSoundOn = false)
        openPopup()
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithText("Play").performClick()
        assertEquals(1, opened)
    }
}
