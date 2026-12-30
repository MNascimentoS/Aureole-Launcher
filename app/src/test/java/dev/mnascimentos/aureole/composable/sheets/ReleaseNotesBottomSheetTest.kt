package dev.mnascimentos.aureole.composable.sheets

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteItem
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteSection
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ReleaseNotesBottomSheetTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun text(id: Int): String = ApplicationProvider.getApplicationContext<Context>().getString(id)

    private fun version(name: String, title: Int, description: Int) = ReleaseNoteVersion(
        versionName = name,
        sections = listOf(
            ReleaseNoteSection(R.string.release_notes_0938_section_1, listOf(ReleaseNoteItem(title, description)))
        )
    )

    private val versions = listOf(
        version("2.0.0", R.string.release_notes_0938_1_title, R.string.release_notes_0938_1_description),
        version("1.0.0", R.string.release_notes_0930_1_title, R.string.release_notes_0930_1_description)
    )

    private fun setSheet(installed: String = "2.0.0.55", onDismiss: () -> Unit = {}) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ReleaseNotesBottomSheet(
                    installedVersionName = installed,
                    onDismissRequest = onDismiss,
                    allVersions = versions
                )
            }
        }
    }

    @Test
    fun `opens on the installed version marked current, with chips for all versions`() {
        setSheet()

        composeTestRule.onNodeWithText(text(R.string.release_notes_0938_1_title)).assertExists()
        composeTestRule.onNodeWithText("v2.0.0 (Current)").assertIsDisplayed()
        composeTestRule.onNodeWithText("v1.0.0").assertIsDisplayed()
    }

    @Test
    fun `an older build opens on its own note`() {
        setSheet(installed = "1.5.0.40")

        composeTestRule.onNodeWithText(text(R.string.release_notes_0930_1_title)).assertExists()
        composeTestRule.onNodeWithText("v1.0.0 (Current)").assertIsDisplayed()
        composeTestRule.onNodeWithText("v2.0.0").assertIsDisplayed()
    }

    @Test
    fun `a dev build opens on the newest note without current`() {
        setSheet(installed = "0.1.900")

        composeTestRule.onNodeWithText(text(R.string.release_notes_0938_1_title)).assertExists()
        composeTestRule.onNodeWithText("v2.0.0").assertIsDisplayed()
        composeTestRule.onNodeWithText("v1.0.0").assertIsDisplayed()
    }

    @Test
    fun `tapping a chip swaps the cards`() {
        setSheet()

        composeTestRule.onNodeWithText("v1.0.0").performClick()

        composeTestRule.onNodeWithText(text(R.string.release_notes_0930_1_title)).assertExists()
        composeTestRule.onNodeWithText(text(R.string.release_notes_0930_1_description)).assertExists()
    }

    @Test
    @Config(qualifiers = "b+pt+BR")
    fun `in portuguese the notes and the current chip are in portuguese`() {
        setSheet()

        composeTestRule.onNodeWithText("Salvar ao Fechar, com Desfazer").assertExists()
        composeTestRule.onNodeWithText("v2.0.0 (Atual)").assertIsDisplayed()
    }

    @Test
    fun `in english the notes are in english`() {
        setSheet()

        composeTestRule.onNodeWithText("Save on close, with Undo").assertExists()
    }

    @Test
    fun `understood closes the sheet`() {
        var dismissed = false
        setSheet { dismissed = true }

        composeTestRule.onNodeWithText("Got it").performClick()

        assertTrue(dismissed)
    }
}
