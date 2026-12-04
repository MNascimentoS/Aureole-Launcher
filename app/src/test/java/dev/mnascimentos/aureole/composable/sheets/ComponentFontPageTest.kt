package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.mnascimentos.aureole.composable.sheets.model.ComponentFontOptions
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.model.FONT_KEY_LAUNCHER
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockTextSizeSection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The font page of a component with its own font (clock-round-11 RF-05, RF-06). */
@RunWith(RobolectricTestRunner::class)
class ComponentFontPageTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val selected = mutableListOf<String>()
    private val boldChanges = mutableListOf<Boolean>()
    private val sizes = mutableListOf<String>()

    private fun renderPage(boldLabel: String? = null, withTextSize: Boolean = false) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ComponentFontPage(
                    selectedFontName = FONT_KEY_LAUNCHER,
                    onFontSelected = { selected += it },
                    options = ComponentFontOptions(
                        sectionLabel = "Clock font",
                        sample = "16:16",
                        isBold = true,
                        onBoldChange = { boldChanges += it },
                        boldLabel = boldLabel,
                        extraSection = if (withTextSize) {
                            {
                                EditClockTextSizeSection(
                                    selectedKey = "MEDIUM",
                                    onSelect = { sizes += it },
                                    showsNoRoom = false
                                )
                            }
                        } else {
                            null
                        }
                    )
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `shows the bold switch, the section label and the launcher font marked first`() {
        renderPage()

        composeTestRule.onNodeWithText("CLOCK FONT").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bold").assertIsDisplayed()
        composeTestRule.onNodeWithText("Launcher font").assertIsSelected()
    }

    @Test
    fun `flipping the bold switch applies at once`() {
        renderPage()

        composeTestRule.onNodeWithText("Bold").performClick()
        composeTestRule.waitForIdle()

        assertEquals(listOf(false), boldChanges)
    }

    @Test
    fun `tapping a font applies it at once and the page stays (RF-03)`() {
        renderPage()

        composeTestRule.onNodeWithText("Roboto").performClick()
        composeTestRule.waitForIdle()

        assertEquals(listOf("Roboto"), selected)
        composeTestRule.onNodeWithText("CLOCK FONT").assertIsDisplayed()
    }

    @Test
    fun `with its own label, the switch is named after the component (RF-05)`() {
        renderPage(boldLabel = "Clock weight")

        composeTestRule.onNodeWithText("Clock weight").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bold").assertDoesNotExist()
    }

    @Test
    fun `opened by Customize, the font sheet has neither the launcher font nor the bold switch`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                PickFontBottomSheet(selectedFontName = "Istok Web", onFontSelected = {}, onDismissRequest = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Launcher font").assertDoesNotExist()
        composeTestRule.onNodeWithText("Bold").assertDoesNotExist()
        composeTestRule.onNodeWithText("Istok Web").assertIsSelected()
    }

    @Test
    fun `with the text size, picking a size applies at once (clock-round-10-2 RF-06)`() {
        renderPage(boldLabel = "Clock weight", withTextSize = true)

        composeTestRule.onNodeWithText("TEXT SIZE").assertIsDisplayed()
        composeTestRule.onNodeWithText("Medium").assertIsSelected()
        composeTestRule.onNodeWithText("Large").performClick()
        composeTestRule.waitForIdle()

        assertEquals(listOf("LARGE"), sizes)
        composeTestRule.onNodeWithText("CLOCK FONT").assertIsDisplayed()
    }

    @Test
    fun `without the text size slot, the page has no text size`() {
        renderPage(boldLabel = "Clock weight")

        composeTestRule.onNodeWithText("TEXT SIZE").assertDoesNotExist()
    }
}
