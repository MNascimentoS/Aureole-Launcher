package dev.mnascimentos.aureole.feature.settings.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsAreaRequest
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.feature.settings.model.wallpaperEditorCloseOf
import dev.mnascimentos.aureole.testing.closeOverlayWithBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * "Set background", the photo editor and the Undo of the Appearance opened over the home (customize-screen-refactor
 * RF-13, D-25): the settings' own sheets, closing back one step at a time. The view model is a small fake running the
 * same pure decision (`wallpaperEditorCloseOf`) with a real [UndoController] (agents/aureole_testing.md §6).
 */
@RunWith(RobolectricTestRunner::class)
class SettingsAppearanceOverlayBackgroundTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var uiState by mutableStateOf(SettingsUiState())
    private var isOpen by mutableStateOf(true)
    private val undo = UndoController()
    private var closed = 0

    private val actions = SettingsScreenActions(
        onWallpaperEditorOpened = { uiState = uiState.copy(isWallpaperEditorRequested = false) },
        onWallpaperEditorClosed = { before, after ->
            val close = wallpaperEditorCloseOf(before, after, photoSwapped = false)
            if (close.save) uiState = uiState.copy(wallpaperAdjustments = after)
            close.message?.let { message ->
                undo.show(TextResource.fromResId(message)) { uiState = uiState.copy(wallpaperAdjustments = before) }
                uiState = uiState.copy(undoSnackbar = undo.state.value)
            }
        }
    )

    private fun show(initial: SettingsUiState) {
        uiState = initial
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SettingsAreaOverlay(
                    request = SettingsAreaRequest(
                        area = SettingsArea.APPEARANCE.takeIf { isOpen },
                        onClosed = {
                            closed++
                            isOpen = false
                        }
                    ),
                    uiState = uiState,
                    actions = actions
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Set background").performScrollTo().performClick()
        composeTestRule.waitForIdle()
    }

    private val withPhoto = SettingsUiState(isCustomWallpaperSet = true, customWallpaperPath = "")

    @Test
    fun `Set background opens in place of the list, and back brings the list without closing`() {
        show(SettingsUiState())

        composeTestRule.onNodeWithText("Solid color").assertExists()
        composeTestRule.onNodeWithText("Themed icons").assertDoesNotExist()

        composeTestRule.closeOverlayWithBack()

        composeTestRule.onNodeWithText("Themed icons").assertExists()
        assertEquals(0, closed)
    }

    @Test
    fun `the photo editor closes back to Set background, then the list, and its Undo outlives the sheets`() {
        show(withPhoto)
        composeTestRule.onNodeWithContentDescription("Edit photo").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Dim").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Dim").performSemanticsAction(SemanticsActions.SetProgress) {
            it(0.5f)
        }

        composeTestRule.closeOverlayWithBack()
        composeTestRule.onNodeWithText("Set background").assertExists()
        assertEquals(0.5f, uiState.wallpaperAdjustments.dim, 0.001f)
        assertTrue(uiState.wallpaperAdjustments != WallpaperAdjustments.DEFAULT)

        composeTestRule.closeOverlayWithBack()
        composeTestRule.onNodeWithText("Themed icons").performScrollTo().assertExists()
        composeTestRule.closeOverlayWithBack()
        composeTestRule.waitForIdle()

        assertEquals(1, closed)
        composeTestRule.onNodeWithText("Themed icons").assertDoesNotExist()
        composeTestRule.onNodeWithText("Undo").assertExists()
    }
}
