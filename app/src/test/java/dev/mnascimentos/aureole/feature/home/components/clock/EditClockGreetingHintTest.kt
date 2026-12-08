package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar

/**
 * The hint of the "Greeting text" field is the greeting for the instant the editor was given, not the hour the test
 * runs, so the editor screenshots do not change with the time of day.
 */
@RunWith(RobolectricTestRunner::class)
class EditClockGreetingHintTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun at(hour: Int): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 0)
    }.timeInMillis

    private fun showField(nowMillis: Long) {
        composeTestRule.setContent {
            AureoleLauncherTheme { EditClockGreetingField(text = "", onTextChange = {}, nowMillis = nowMillis) }
        }
    }

    @Test
    fun `at nine in the morning the hint is the morning greeting`() {
        showField(at(MORNING))

        composeTestRule.onNodeWithText("Good morning").assertExists()
    }

    @Test
    fun `at eight in the evening the hint is the evening greeting`() {
        showField(at(EVENING))

        composeTestRule.onNodeWithText("Good evening").assertExists()
    }

    private companion object {
        const val MORNING = 9
        const val EVENING = 20
    }
}
