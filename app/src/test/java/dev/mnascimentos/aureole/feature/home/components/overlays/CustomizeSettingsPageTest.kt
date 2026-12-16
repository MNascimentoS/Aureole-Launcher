package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.palette.allPalettes
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.feature.settings.components.SettingsAreaOverlay
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.testing.closeOverlayWithBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

private const val CLOSE_STEP_MS = 500L
private const val CLOSE_STEPS = 4
private const val TOLERANCE_DP = 1f
private const val EXPANDED_AT_LEAST_DP = 40f

/** Appearance and Behavior as pages of the Customize sheet (D-50), with the settings' own sheets. */
@RunWith(RobolectricTestRunner::class)
class CustomizeSettingsPageTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var dismissed = 0
    private val savedThemes = mutableListOf<String>()
    private var settingsState by mutableStateOf(SettingsUiState())

    private fun show() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                CustomizeBottomSheet(
                    uiState = MainUiState(),
                    actions = createDefaultHomeScreenActions(),
                    onDismissRequest = { dismissed++ },
                    options = CustomizeSheetOptions(
                        settings = { request ->
                            val isUndoOffered = settingsState.undoSnackbar != null
                            LaunchedEffect(isUndoOffered) { request.onKeepAlive(isUndoOffered) }
                            SettingsAreaOverlay(
                                request = request.toAreaRequest(),
                                uiState = settingsState,
                                actions = SettingsScreenActions(onSelectTheme = { savedThemes += it })
                            )
                        }
                    )
                )
            }
        }
    }

    private fun tap(text: String) {
        composeTestRule.onNodeWithText(text).performScrollTo().performClick()
        composeTestRule.waitForIdle()
    }

    /** The sheet slides out, then the Customize asks to go: state written in one step is seen in the next. */
    private fun letItClose() = repeat(CLOSE_STEPS) {
        composeTestRule.mainClock.advanceTimeBy(CLOSE_STEP_MS)
        composeTestRule.waitForIdle()
    }

    private fun tapOutside() {
        composeTestRule.onRoot().performTouchInput { click(Offset(centerX, 1f)) }
        letItClose()
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `scrolling Behavior expands the sheet, and back brings the rows at the height they had (D-59)`() {
        show()
        val rowsTop = topOf("Customize")
        tap("Behavior")
        composeTestRule.mainClock.advanceTimeBy(CLOSE_STEP_MS)
        assertEquals(rowsTop, topOf("Behavior"), TOLERANCE_DP)

        composeTestRule.onNodeWithText("Home opens all apps").performTouchInput { swipeUp(startY = 0f, endY = -800f) }
        composeTestRule.waitForIdle()
        assertTrue(topOf("Behavior") < rowsTop - EXPANDED_AT_LEAST_DP)

        composeTestRule.closeOverlayWithBack()
        composeTestRule.mainClock.advanceTimeBy(CLOSE_STEP_MS)
        assertEquals(rowsTop, topOf("Customize"), TOLERANCE_DP)

        // The rows all fit: the sheet only stretches under the finger, and springs back.
        composeTestRule.onNodeWithText("Layout").performTouchInput { swipeUp(startY = 0f, endY = -800f) }
        composeTestRule.waitForIdle()
        assertEquals(rowsTop, topOf("Customize"), TOLERANCE_DP)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `back from an expanded picker brings the list at rest (D-59)`() {
        show()
        tap("Appearance")
        composeTestRule.mainClock.advanceTimeBy(CLOSE_STEP_MS)
        val listTop = topOf("Appearance")
        tap("Change font")
        composeTestRule.mainClock.advanceTimeBy(CLOSE_STEP_MS)
        val pickerTop = topOf("Font")
        composeTestRule.onNodeWithText("Roboto").performTouchInput { swipeUp(startY = 0f, endY = -800f) }
        composeTestRule.waitForIdle()
        assertTrue(topOf("Font") < pickerTop)

        composeTestRule.closeOverlayWithBack()
        composeTestRule.mainClock.advanceTimeBy(CLOSE_STEP_MS)
        assertEquals(listTop, topOf("Appearance"), TOLERANCE_DP)
    }

    private fun topOf(title: String): Float =
        composeTestRule.onNodeWithText(title).getUnclippedBoundsInRoot().top.value

    @Test
    fun `Appearance slides in from the right inside the same sheet, with no back arrow`() {
        show()
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithText("Appearance").performClick()
        repeat(FRAMES_TO_SLIDE) {
            composeTestRule.mainClock.advanceTimeByFrame()
            composeTestRule.waitForIdle()
        }
        // The rows are still there, sliding away, so it is one sheet and not a swap of two.
        composeTestRule.onNodeWithText("Layout").assertExists()
        val entering = composeTestRule.onNodeWithText("Color palette").getUnclippedBoundsInRoot().left
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitForIdle()

        assertTrue(entering > composeTestRule.onNodeWithText("Color palette").getUnclippedBoundsInRoot().left)
        composeTestRule.onNodeWithText("Layout").assertDoesNotExist()
        composeTestRule.onNodeWithText("Customize").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Back").assertDoesNotExist()
        composeTestRule.onNodeWithText("09:41").assertDoesNotExist()
    }

    @Test
    fun `back from Behavior brings the rows, in the same sheet`() {
        show()
        tap("Behavior")
        composeTestRule.onNodeWithText("Header offset").assertExists()

        composeTestRule.closeOverlayWithBack()

        composeTestRule.onNodeWithText("Customize").assertIsDisplayed()
        composeTestRule.onNodeWithText("Layout").assertIsDisplayed()
        composeTestRule.onNodeWithText("Header offset").assertDoesNotExist()
        assertEquals(0, dismissed)
        tap("Appearance")
        composeTestRule.onNodeWithText("Color palette").assertExists()
    }

    @Test
    fun `back from a picker saves it and brings the list, then the rows`() {
        show()
        tap("Appearance")
        tap("Color palette")
        composeTestRule.onNodeWithText("09:41").assertExists()
        tap(allPalettes[1].name)

        composeTestRule.closeOverlayWithBack()
        assertEquals(listOf(allPalettes[1].name), savedThemes)
        composeTestRule.onNodeWithText("Themed icons").assertExists()
        composeTestRule.onNodeWithText("09:41").assertDoesNotExist()

        composeTestRule.closeOverlayWithBack()
        composeTestRule.onNodeWithText("Layout").assertIsDisplayed()
        assertEquals(0, dismissed)
    }

    @Test
    fun `tapping outside a page saves and closes the Customize`() {
        show()
        tap("Appearance")
        tap("Color palette")
        tap(allPalettes[1].name)

        tapOutside()

        assertEquals(listOf(allPalettes[1].name), savedThemes)
        assertEquals(1, dismissed)
    }

    @Test
    fun `tapping outside Set background brings the list back, without closing`() {
        show()
        tap("Appearance")
        tap("Set background")

        tapOutside()

        composeTestRule.onNodeWithText("Themed icons").assertIsDisplayed()
        assertEquals(0, dismissed)
    }

    @Test
    fun `Cards and glass takes the place of the sheet and gives the Appearance back`() {
        show()
        tap("Appearance")
        tap("Glass effect")
        composeTestRule.onNodeWithText("Cards and glass").assertExists()
        composeTestRule.onNodeWithText("Themed icons").assertDoesNotExist()

        composeTestRule.closeOverlayWithBack()

        composeTestRule.onNodeWithText("Glass effect").assertExists()
        assertEquals(0, dismissed)
    }

    @Test
    fun `the Undo outlives the sheet, and the Customize goes once it ends`() {
        show()
        tap("Appearance")
        val undo = UndoController()
        undo.show(TextResource.Raw("Palette changed")) {}
        composeTestRule.runOnIdle { settingsState = settingsState.copy(undoSnackbar = undo.state.value) }
        composeTestRule.waitForIdle()

        tapOutside()
        composeTestRule.onNodeWithText("Palette changed").assertExists()
        composeTestRule.onNodeWithText("Themed icons").assertDoesNotExist()
        assertEquals(0, dismissed)

        composeTestRule.runOnIdle { settingsState = settingsState.copy(undoSnackbar = null) }
        letItClose()
        assertEquals(1, dismissed)
    }

    /** Top of the sheet's title on each frame: "Customize", or the page's, above the row of that name. */
    private fun titleTops(): List<Float> = List(FRAMES_TO_SETTLE) {
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.waitForIdle()
        listOf("Customize", "Appearance", "Behavior")
            .flatMap { composeTestRule.onAllNodesWithText(it).fetchSemanticsNodes() }
            .minOf { it.boundsInRoot.top }
    }

    private fun assertSheetKeepsItsHeight(row: String) {
        show()
        composeTestRule.waitForIdle()
        val rest = composeTestRule.onNodeWithText("Customize").fetchSemanticsNode().boundsInRoot.top
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.onNodeWithText(row).performClick()
        val opening = titleTops()
        composeTestRule.closeOverlayWithBack()
        val closing = titleTops()

        assertTrue("$rest opening $opening", opening.all { abs(it - rest) <= 1f })
        assertTrue("$rest closing $closing", closing.all { abs(it - rest) <= 1f })
    }

    @Test
    @Config(qualifiers = "w411dp-h914dp")
    fun `the sheet keeps its height as Behavior comes and goes (D-53)`() = assertSheetKeepsItsHeight("Behavior")

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun `the sheet keeps its height on a short screen, where the rows take most of it (D-53)`() =
        assertSheetKeepsItsHeight("Appearance")

    private companion object {
        const val FRAMES_TO_SETTLE = 40
        const val FRAMES_TO_SLIDE = 5
    }
}
