package dev.mnascimentos.aureole.composable.sheets

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.repository.ReleaseNotesRepository
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What's new in landscape: a tall sheet, the chips and "Got it" in view. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land")
class ReleaseNotesLandscapeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val versions = ReleaseNotesRepository.getReleaseNotes()
    private val current = versions.first()

    private fun text(id: Int): String = ApplicationProvider.getApplicationContext<Context>().getString(id)

    private fun setSheet() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ReleaseNotesBottomSheet(
                    installedVersionName = "${current.versionName}.900",
                    onDismissRequest = {},
                    allVersions = versions
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun top(text: String): Dp = composeTestRule.onNodeWithText(text).getUnclippedBoundsInRoot().top

    private fun bottom(text: String): Dp = composeTestRule.onNodeWithText(text).getUnclippedBoundsInRoot().bottom

    @Test
    fun `the first card is whole above the bottom bar, with the chips and Got it in view`() {
        setSheet()
        val items = current.sections.flatMap { it.items }
        val header = composeTestRule.onNodeWithText("What's new").getUnclippedBoundsInRoot().bottom

        composeTestRule.onNodeWithText("Got it").assertIsDisplayed()
        composeTestRule.onNodeWithText("v${current.versionName} (Current)").assertIsDisplayed()
        // Before (60% of the height) the first card was cut in the middle; tall, it ends above the bottom bar
        // (two whole cards do not fit in a 411 dp tall phone with the real notes).
        assertTrue(top(text(items[0].title)) > header)
        assertTrue(bottom(text(items[0].description)) < top("Got it"))
    }

    @Test
    fun `tapping a version swaps the cards and marks the chip`() {
        setSheet()
        val past = versions[1]
        val chip = composeTestRule.onNodeWithText("v${past.versionName}")

        chip.performClick()
        composeTestRule.waitForIdle()

        chip.assertIsSelected()
        composeTestRule.onNodeWithText(text(past.sections.first().items.first().title)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Got it").assertIsDisplayed()
    }
}
