package dev.mnascimentos.aureole.feature.settings.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.mnascimentos.aureole.core.designsystem.palette.allPalettes
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsAreaRequest
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.testing.closeOverlayWithBack
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Settings › Appearance over another screen, as the home's Customize opens it (customize-screen-refactor D-25). */
@RunWith(RobolectricTestRunner::class)
class SettingsAppearanceOverlayTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var closed = 0

    private fun show(actions: SettingsScreenActions = SettingsScreenActions()) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsAreaOverlay(
                    request = SettingsAreaRequest(SettingsArea.APPEARANCE, onClosed = { closed++ }),
                    uiState = SettingsUiState(),
                    actions = actions
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `opens straight on the whole Appearance list, with nothing above (D-49)`() {
        show()

        composeTestRule.onNodeWithText("09:41").assertDoesNotExist()
        listOf("Color palette", "Change font", "Themed icons", "Hide sheet drag handle", "Set background")
            .forEach { composeTestRule.onNodeWithText(it).assertExists() }
        composeTestRule.onNodeWithText("Glass effect").performScrollTo().assertExists()
        composeTestRule.onNodeWithText("Change border").assertExists()
    }

    @Test
    fun `a switch applies at once and keeps the list open`() {
        var toggled = 0
        show(SettingsScreenActions(onToggleThemedAppIcons = { toggled++ }))

        composeTestRule.onNodeWithText("Themed icons").performClick()

        assertEquals(1, toggled)
        assertEquals(0, closed)
    }

    @Test
    fun `back from a picker saves it and comes back to the list, back from the list closes`() {
        val saved = mutableListOf<String>()
        show(SettingsScreenActions(onSelectTheme = { saved += it }))

        composeTestRule.onNodeWithText("Color palette").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(allPalettes[1].name).performScrollTo().performClick()
        composeTestRule.closeOverlayWithBack()

        assertEquals(listOf(allPalettes[1].name), saved)
        composeTestRule.onNodeWithText("Themed icons").assertExists()
        assertEquals(0, closed)

        composeTestRule.closeOverlayWithBack()
        composeTestRule.waitForIdle()
        assertEquals(1, closed)
    }
}
