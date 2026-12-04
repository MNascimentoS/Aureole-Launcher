package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.mnascimentos.aureole.composable.sheets.model.ComponentFontOptions
import dev.mnascimentos.aureole.composable.sheets.model.ThemePickerSheetOptions
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.model.FONT_KEY_LAUNCHER
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockTextSizeSection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ComponentFontSheetTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val selected = mutableListOf<String>()
    private val boldChanges = mutableListOf<Boolean>()
    private var dismissCount = 0

    private val sizes = mutableListOf<String>()

    private fun renderComponent(
        selectedFontName: String = FONT_KEY_LAUNCHER,
        boldLabel: String? = null,
        withTextSize: Boolean = false
    ) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                PickFontBottomSheet(
                    selectedFontName = selectedFontName,
                    onFontSelected = { selected += it },
                    onDismissRequest = { dismissCount++ },
                    options = ThemePickerSheetOptions(
                        componentFont = ComponentFontOptions(
                            title = "Clock font",
                            subtitle = null,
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
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `opened by a component, shows its header, the bold switch and the launcher font marked first`() {
        renderComponent()

        composeTestRule.onNodeWithText("Only for this clock").assertDoesNotExist()
        composeTestRule.onNodeWithText("CLOCK FONT").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bold").assertIsDisplayed()
        composeTestRule.onNodeWithText("Launcher font").assertIsSelected()
    }

    @Test
    fun `flipping the bold switch applies at once and keeps the sheet open`() {
        renderComponent()

        composeTestRule.onNodeWithText("Bold").performClick()
        composeTestRule.waitForIdle()

        assertEquals(listOf(false), boldChanges)
        assertEquals(0, dismissCount)
    }

    @Test
    fun `tapping a font applies it at once and keeps the sheet open with the font marked (RF-03)`() {
        renderComponent()

        composeTestRule.onNodeWithText("Roboto").performClick()
        composeTestRule.mainClock.advanceTimeBy(CLOSE_MS)
        composeTestRule.waitForIdle()

        assertEquals(listOf("Roboto"), selected)
        assertEquals(0, dismissCount)
        composeTestRule.onNodeWithText("CLOCK FONT").assertIsDisplayed()
    }

    @Test
    fun `with its own label, the switch is named after the component (RF-05)`() {
        renderComponent(boldLabel = "Clock weight")

        composeTestRule.onNodeWithText("Clock weight").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bold").assertDoesNotExist()
    }

    @Test
    fun `opened by Customize, has neither the launcher font nor the bold switch`() {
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
    fun `with the text size, picking a size applies at once and keeps the sheet open (clock-round-10-2 RF-06)`() {
        renderComponent(boldLabel = "Clock weight", withTextSize = true)

        composeTestRule.onNodeWithText("TEXT SIZE").assertIsDisplayed()
        composeTestRule.onNodeWithText("Medium").assertIsSelected()
        composeTestRule.onNodeWithText("Large").performClick()
        composeTestRule.mainClock.advanceTimeBy(CLOSE_MS)
        composeTestRule.waitForIdle()

        assertEquals(listOf("LARGE"), sizes)
        assertEquals(0, dismissCount)
        composeTestRule.onNodeWithText("CLOCK FONT").assertIsDisplayed()
    }

    @Test
    fun `without the text size slot, the sheet has no text size`() {
        renderComponent(boldLabel = "Clock weight")

        composeTestRule.onNodeWithText("TEXT SIZE").assertDoesNotExist()
    }

    private companion object {
        const val CLOSE_MS = 1_000L
    }
}
