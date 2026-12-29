package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.core.graphics.drawable.toDrawable
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetParams
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.testing.closeOverlayWithBack
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The sheet hugs a 60% share of the window: the default Robolectric window leaves the grid no height. */
private const val TALL_WINDOW = "w400dp-h900dp"

@RunWith(RobolectricTestRunner::class)
class FolderAppPickerSearchTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun app(label: String, pkg: String) = AppInfo(
        label = label,
        packageName = pkg,
        componentName = ComponentName(pkg, "Main"),
        icon = 0xFF2E7D32.toInt().toDrawable()
    )

    private val camera = app("Camera", "com.camera")
    private val camcorder = app("Camcorder", "com.camcorder")
    private val gallery = app("Gallery", "com.gallery")

    private fun setPicker(selected: List<String>, onSave: (List<String>) -> Unit, isLeftHanded: Boolean = false) {
        composeTestRule.setContent {
            ProvideHomeUiState(HomeAreas(MainUiState(), system = SystemUiState(isLeftHandedMode = isLeftHanded))) {
                AureoleLauncherTheme {
                    FolderSheet(
                        params = FolderSheetParams(
                            allApps = listOf(gallery, camera, camcorder),
                            folder = AppFolder(id = "f", name = "Media", appPackageNames = selected),
                            isLeftHanded = isLeftHanded
                        ),
                        actions = FolderSheetActions(onDismiss = {}, onSave = { _, apps -> onSave(apps) })
                    )
                }
            }
        }
    }

    /** The search field: the last text field (the name of the folder is the first). */
    private fun searchField() = composeTestRule.onAllNodes(hasSetTextAction()).onLast()

    private fun search(text: String) {
        searchField().performTextInput(text)
        composeTestRule.mainClock.advanceTimeBy(1000L)
        composeTestRule.waitForIdle()
    }

    @Config(qualifiers = TALL_WINDOW)
    @Test
    fun `search shows ranked results with the hint`() {
        setPicker(emptyList(), onSave = {})
        search("cam")

        composeTestRule.onNodeWithText("Camera").assertIsDisplayed()
        composeTestRule.onNodeWithText("Camcorder").assertIsDisplayed()
        composeTestRule.onNodeWithText("best result below · ↵ picks").assertIsDisplayed()
    }

    @Test
    fun `enter marks the best result and closing the sheet reports it`() {
        var saved = emptyList<String>()
        setPicker(emptyList(), onSave = { saved = it })
        search("cam")

        searchField().performImeAction()
        composeTestRule.waitForIdle()
        composeTestRule.closeOverlayWithBack()

        assertEquals(listOf("com.camcorder"), saved)
    }

    @Test
    fun `enter unmarks the best result when it is already in the folder`() {
        var saved = listOf("x")
        setPicker(listOf("com.camcorder"), onSave = { saved = it })
        search("cam")

        searchField().performImeAction()
        composeTestRule.waitForIdle()
        composeTestRule.closeOverlayWithBack()

        assertEquals(emptyList<String>(), saved)
    }

    @Test
    fun `enter uses the best of the current query before the debounce`() {
        var saved = emptyList<String>()
        setPicker(emptyList(), onSave = { saved = it })

        searchField().performTextInput("gal")
        searchField().performImeAction()
        composeTestRule.waitForIdle()
        composeTestRule.closeOverlayWithBack()

        assertEquals(listOf("com.gallery"), saved)
    }

    @Test
    fun `enter without results changes nothing`() {
        var saved = listOf("x")
        setPicker(listOf("com.gallery"), onSave = { saved = it })
        search("zzz")

        searchField().performImeAction()
        composeTestRule.waitForIdle()
        composeTestRule.closeOverlayWithBack()

        assertEquals("closing with nothing changed saves nothing", listOf("x"), saved)
    }

    @Test
    fun `tray keeps the chosen apps while searching and its remove badge unmarks the app`() {
        var saved = listOf("x")
        setPicker(listOf("com.gallery"), onSave = { saved = it })
        search("cam")

        composeTestRule.onNodeWithText("1 in the folder", substring = true).performClick()
        composeTestRule.onNodeWithContentDescription("Remove").assertIsDisplayed().performClick()
        composeTestRule.closeOverlayWithBack()

        assertEquals(emptyList<String>(), saved)
    }

    @Test
    fun `left handed mode renders the sheet with no save button`() {
        setPicker(listOf("com.gallery"), onSave = {}, isLeftHanded = true)

        composeTestRule.onNodeWithText("Edit folder").assertExists()
        composeTestRule.onNodeWithText("Save 1 app").assertDoesNotExist()
    }
}
