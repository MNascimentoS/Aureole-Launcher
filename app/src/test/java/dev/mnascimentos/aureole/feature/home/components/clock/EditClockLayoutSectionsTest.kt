package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Style › Layout and Message, and Format › Date with a layout without date (RF-H1, RF-H2, RF-H4). */
@RunWith(RobolectricTestRunner::class)
class EditClockLayoutSectionsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setStyleSection(uiState: MainUiState, actions: HomeScreenActions = createDefaultHomeScreenActions()) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    EditClockStyleSection(
                        uiState = uiState,
                        actions = actions,
                        tempCustomGreeting = "",
                        onGreetingChange = {}
                    )
                }
            }
        }
    }

    @Test
    fun `when the layout has no message, should hide the message section`() {
        setStyleSection(MainUiState(clockStyle = "TIME_ON_TOP"))

        composeTestRule.onNodeWithText("LAYOUT").assertIsDisplayed()
        assertEquals(0, countOf(hasText("MESSAGE")))
    }

    @Test
    fun `when the custom text switch is off, the field is not on screen (clock-round-10-2 RF-05)`() {
        var picked: String? = null
        val actions = createDefaultHomeScreenActions().copy(onUpdateClockMessage = { picked = it })
        setStyleSection(MainUiState(clockStyle = "MSG_ON_TOP"), actions)

        composeTestRule.onNodeWithText("MESSAGE").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Custom text").assertIsOff()
        assertEquals(0, countOf(hasText("Greeting text")))
        assertEquals(0, countOf(hasSetTextAction()))
        composeTestRule.onNodeWithText("Custom text").performScrollTo().performClick()

        assertEquals("CUSTOM", picked)
    }

    @Test
    fun `when the message is the custom text, the switch is on and the field is enabled (RF-05)`() {
        var picked: String? = null
        val actions = createDefaultHomeScreenActions().copy(onUpdateClockMessage = { picked = it })
        setStyleSection(MainUiState(clockStyle = "MSG_ON_BOTTOM", clockMessage = "CUSTOM"), actions)

        composeTestRule.onNode(hasSetTextAction()).performScrollTo().assertIsDisplayed().assertIsEnabled()
        composeTestRule.onNodeWithText("Custom text").assertIsOn().performClick()

        assertEquals("GREETING", picked)
    }

    @Test
    fun `turning the custom text off and on again brings the saved text back (RF-05)`() {
        var message by mutableStateOf("CUSTOM")
        val actions = createDefaultHomeScreenActions().copy(onUpdateClockMessage = { message = it })
        composeTestRule.setContent {
            AureoleLauncherTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    EditClockStyleSection(
                        uiState = MainUiState(clockStyle = "MSG_ON_BOTTOM", clockMessage = message),
                        actions = actions,
                        tempCustomGreeting = "Hello there",
                        onGreetingChange = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Custom text").performScrollTo().performClick()
        assertEquals(0, countOf(hasSetTextAction()))
        composeTestRule.onNodeWithText("Custom text").performScrollTo().performClick()

        composeTestRule.onNode(hasSetTextAction()).performScrollTo().assert(hasText("Hello there")).assertIsEnabled()
    }

    @Test
    fun `when the layout has no date, should disable the date formats and show the notice`() {
        var pickedDate: String? = null
        val actions = createDefaultHomeScreenActions().copy(onUpdateClockDateFormat = { pickedDate = it })
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockFormatSection(uiState = MainUiState(clockStyle = "TIME_ONLY"), actions = actions)
            }
        }

        composeTestRule.onNodeWithText("This layout doesn't show the date.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Short").assertIsNotEnabled().performClick()

        assertNull(pickedDate)
    }

    @Test
    fun `when the layout has a date, should keep the date formats enabled without the notice`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockFormatSection(
                    uiState = MainUiState(clockStyle = "TIME_ON_TOP"),
                    actions = createDefaultHomeScreenActions()
                )
            }
        }

        assertEquals(0, countOf(hasText("This layout doesn't show the date.")))
    }

    private fun countOf(matcher: SemanticsMatcher) = composeTestRule.onAllNodes(matcher).fetchSemanticsNodes().size
}
