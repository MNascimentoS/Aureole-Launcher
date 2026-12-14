package dev.mnascimentos.aureole.feature.settings.screens

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class SettingsRootScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `when rendering SettingsRootScreen, should display app header and navigation options`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsRootScreen(
                    uiState = SettingsUiState(),
                    onNavigateToBehavior = {},
                    onNavigateToAppearance = {},
                    onNavigateToAdvanced = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Aureole").assertExists()
        composeTestRule.onNodeWithText("Appearance").assertExists()
        composeTestRule.onNodeWithText("Behavior").assertExists()
        composeTestRule.onNodeWithText("Advanced").assertExists()
        composeTestRule.onNodeWithText("Thank you!").assertExists()
    }

    @Test
    fun `when clicking menu items, should invoke corresponding navigation callbacks`() {
        var behaviorNavigated = false
        var appearanceNavigated = false
        var advancedNavigated = false

        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsRootScreen(
                    uiState = SettingsUiState(),
                    onNavigateToBehavior = { behaviorNavigated = true },
                    onNavigateToAppearance = { appearanceNavigated = true },
                    onNavigateToAdvanced = { advancedNavigated = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Appearance").performScrollTo().performClick()
        assertTrue(appearanceNavigated)

        composeTestRule.onNodeWithText("Behavior").performScrollTo().performClick()
        assertTrue(behaviorNavigated)

        composeTestRule.onNodeWithText("Advanced").performScrollTo().performClick()
        assertTrue(advancedNavigated)
    }

    @Test
    fun `should show the three area cards with the new subtitles and no value tags`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsRootScreen(
                    uiState = SettingsUiState(),
                    onNavigateToBehavior = {},
                    onNavigateToAppearance = {},
                    onNavigateToAdvanced = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Colors, background, font, and glass").assertExists()
        composeTestRule.onNodeWithText("Gestures, list, and home screen").assertExists()
        composeTestRule.onNodeWithText("System, about, and credits").assertExists()
        composeTestRule.onNodeWithText("Frostbite").assertDoesNotExist()
        composeTestRule.onNodeWithText("Istok Web").assertDoesNotExist()
        listOf("Appearance", "Behavior", "Advanced").forEach {
            composeTestRule.onNodeWithText(it).assertHasClickAction()
        }
    }

    @Test
    fun `when clicking header, should open release notes overlay`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsRootScreen(
                    uiState = SettingsUiState(),
                    onNavigateToBehavior = {},
                    onNavigateToAppearance = {},
                    onNavigateToAdvanced = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Aureole").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Got it").assertExists()
    }

    @Test
    fun `in portrait, thank you line should sit below the options`() = assertThankYouBelowOptions()

    @Test
    @Config(qualifiers = "w891dp-h411dp")
    fun `in landscape, thank you line should sit below the options`() = assertThankYouBelowOptions()

    @Test
    @Config(qualifiers = "w891dp-h320dp")
    fun `in a short landscape, the last card should keep its height and scroll into view`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsRootScreen(SettingsUiState(), {}, {}, {})
            }
        }
        fun heightOf(title: String) = composeTestRule.onNodeWithText(title).getUnclippedBoundsInRoot()
            .let { (it.bottom - it.top).value }

        assertEquals(heightOf("Appearance"), heightOf("Advanced"), 1f)
        composeTestRule.onNodeWithText("System, about, and credits").performScrollTo().assertIsDisplayed()
    }

    private fun assertThankYouBelowOptions() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsRootScreen(
                    uiState = SettingsUiState(),
                    onNavigateToBehavior = {},
                    onNavigateToAppearance = {},
                    onNavigateToAdvanced = {}
                )
            }
        }

        val advancedBottom = composeTestRule.onNodeWithText("Advanced").getUnclippedBoundsInRoot().bottom
        val thankYouTop = composeTestRule.onNodeWithText("Thank you!").getUnclippedBoundsInRoot().top
        assertTrue(thankYouTop >= advancedBottom)
    }
}
