package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun `when the layout has no message, the notice shows above the field, which is disabled (D-14, D-17 B)`() {
        setStyleSection(MainUiState(clockStyle = "TIME_ON_TOP"))

        composeTestRule.onNodeWithText("LAYOUT").assertIsDisplayed()
        assertEquals(1, countOf(hasText("MESSAGE")))
        val notice = composeTestRule.onNodeWithText("This layout doesn't show the message.")
            .performScrollTo().assertIsDisplayed()
        val field = composeTestRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText))
            .performScrollTo().assertIsDisplayed()
        // Disabled: it takes no text, and TalkBack reads it as disabled.
        field.assertIsNotEnabled()
        assertEquals(0, countOf(hasSetTextAction()))
        assertEquals(1, countOf(hasText("Greeting text")))
        assertTrue(notice.getUnclippedBoundsInRoot().bottom <= field.getUnclippedBoundsInRoot().top)
    }

    @Test
    fun `with a message in the layout, there is no notice`() {
        setStyleSection(MainUiState(clockStyle = "MSG_ON_TOP"))

        assertEquals(0, countOf(hasText("This layout doesn't show the message.")))
    }

    @Test
    fun `with the greeting, the field is there and empty, with no switch (clock-round-11 D-10)`() {
        setStyleSection(MainUiState(clockStyle = "MSG_ON_TOP"))

        composeTestRule.onNode(hasSetTextAction()).performScrollTo().assertIsDisplayed().assertIsEnabled()
        assertEquals(1, countOf(hasText("Greeting text")))
        assertEquals(0, countOf(hasText("Custom text")))
    }

    @Test
    fun `typing makes the message the custom text and clearing it brings the greeting back (D-10)`() {
        var message by mutableStateOf("GREETING")
        var saved = ""
        val actions = createDefaultHomeScreenActions().copy(onUpdateClockMessage = { message = it })
        composeTestRule.setContent {
            AureoleLauncherTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    EditClockStyleSection(
                        uiState = MainUiState(clockStyle = "MSG_ON_BOTTOM", clockMessage = message),
                        actions = actions,
                        tempCustomGreeting = saved,
                        onGreetingChange = { saved = it }
                    )
                }
            }
        }
        val field = composeTestRule.onNode(hasSetTextAction()).performScrollTo()

        field.performTextInput("Hello")
        composeTestRule.waitForIdle()
        assertEquals("CUSTOM", message)
        assertEquals("Hello", saved)

        field.performTextClearance()
        composeTestRule.waitForIdle()
        assertEquals("GREETING", message)
        assertEquals("", saved)
    }

    @Test
    fun `a text saved while the greeting is picked is not shown in the field (D-10)`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    EditClockStyleSection(
                        uiState = MainUiState(clockStyle = "MSG_ON_BOTTOM", clockMessage = "GREETING"),
                        actions = createDefaultHomeScreenActions(),
                        tempCustomGreeting = "Old text",
                        onGreetingChange = {}
                    )
                }
            }
        }

        composeTestRule.onNode(hasSetTextAction()).performScrollTo()
        assertEquals(0, countOf(hasText("Old text")))
    }

    @Test
    fun `with the custom text, the field holds it`() {
        setStyleSection(MainUiState(clockStyle = "MSG_ON_BOTTOM", clockMessage = "CUSTOM"))

        composeTestRule.onNode(hasSetTextAction()).performScrollTo().assertIsDisplayed()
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
