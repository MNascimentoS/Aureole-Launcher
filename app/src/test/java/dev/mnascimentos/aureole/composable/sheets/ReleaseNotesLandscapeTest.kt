package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.core.data.repository.ReleaseNotesRepository
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What's new in landscape (general-changes RF-08, RF-10): a tall sheet, the chips and "Got it" in view. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land")
class ReleaseNotesLandscapeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val versions = ReleaseNotesRepository.getReleaseNotes()

    private fun setSheet() {
        composeTestRule.setContent {
            AureoleLauncherTheme { ReleaseNotesBottomSheet(onDismissRequest = {}, allVersions = versions) }
        }
        composeTestRule.waitForIdle()
    }

    private fun top(text: String): Dp = composeTestRule.onNodeWithText(text).getUnclippedBoundsInRoot().top

    private fun bottom(text: String): Dp = composeTestRule.onNodeWithText(text).getUnclippedBoundsInRoot().bottom

    @Test
    fun `the first card is whole above the bottom bar, with the chips and Got it in view`() {
        setSheet()
        val items = versions.first { it.isCurrent }.sections.flatMap { it.items }
        val header = composeTestRule.onNodeWithText("What's new").getUnclippedBoundsInRoot().bottom

        composeTestRule.onNodeWithText("Got it").assertIsDisplayed()
        composeTestRule.onNodeWithText("v${versions.first { it.isCurrent }.versionName} (Current)").assertIsDisplayed()
        // Before (60% of the height) the first card was cut in the middle; tall, it ends above the bottom bar
        // (general-changes D-06: two whole cards do not fit in a 411 dp tall phone with the real notes).
        assertTrue(top(items[0].title) > header)
        assertTrue(bottom(items[0].description) < top("Got it"))
    }

    @Test
    fun `tapping a version swaps the cards and marks the chip`() {
        setSheet()
        val past = versions.first { !it.isCurrent }
        val chip = composeTestRule.onNodeWithText("v${past.versionName}")

        chip.performClick()
        composeTestRule.waitForIdle()

        chip.assertIsSelected()
        composeTestRule.onNodeWithText(past.sections.first().items.first().title).assertIsDisplayed()
        composeTestRule.onNodeWithText("Got it").assertIsDisplayed()
    }
}
