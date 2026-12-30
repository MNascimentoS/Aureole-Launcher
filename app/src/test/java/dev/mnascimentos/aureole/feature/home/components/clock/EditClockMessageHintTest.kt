package dev.mnascimentos.aureole.feature.home.components.clock

import android.content.Context
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.composable.clock.greetingRes
import dev.mnascimentos.aureole.composable.clock.hourOfDay
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The greeting of the hour as the hint of the empty message field, and typing over it. */
@RunWith(RobolectricTestRunner::class)
class EditClockMessageHintTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val greeting: String
        get() = ApplicationProvider.getApplicationContext<Context>().getString(greetingRes(hourOfDay()))

    private fun setEditor(saved: String = "", message: String = "CUSTOM") {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockOverlay(
                    uiState = MainUiState(),
                    clockState = ClockUiState(
                        clockStyle = "MSG_ON_BOTTOM",
                        clockMessage = message,
                        clockCustomGreeting = saved
                    ),
                    actions = createDefaultHomeScreenActions(),
                    onDismissRequest = {},
                    options = EditClockOverlayOptions(overlayState = AureoleEditOverlayState(initialExpanded = true))
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    private fun countOf(matcher: SemanticsMatcher) =
        composeTestRule.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().size

    @Test
    fun `with the switch on and the field empty, the hint is the greeting the clock shows`() {
        setEditor()

        composeTestRule.onNode(hasSetTextAction()).performScrollTo()
        // The hint in the field and the message of the preview.
        assertTrue(countOf(hasText(greeting)) >= 2)
        assertEquals(0, countOf(hasText("E.g: Welcome back!")))
    }

    @Test
    fun `typing replaces the greeting in the preview and clearing brings it back`() {
        setEditor()
        val field = composeTestRule.onNode(hasSetTextAction())

        field.performScrollTo().performTextInput("Hi there")
        composeTestRule.waitForIdle()
        assertTrue(countOf(hasText("Hi there")) >= 2)
        assertEquals(0, countOf(hasText(greeting)))

        field.performTextClearance()
        composeTestRule.waitForIdle()
        assertTrue(countOf(hasText(greeting)) >= 2)
    }

    @Test
    fun `a saved text fills the field and the preview without the greeting`() {
        setEditor(saved = "Hello")

        composeTestRule.onNode(hasSetTextAction()).performScrollTo()
        assertTrue(countOf(hasText("Hello")) >= 2)
        assertEquals(0, countOf(hasText(greeting)))
    }

    @Test
    fun `with the greeting picked, the field is there and its hint is the greeting`() {
        setEditor(saved = "Old text", message = "GREETING")

        composeTestRule.onNode(hasSetTextAction()).performScrollTo()
        assertTrue(countOf(hasText(greeting)) >= 2)
        assertEquals(0, countOf(hasText("Old text")))
    }

    private companion object {
        const val SETTLE_MS = 500L
    }
}
