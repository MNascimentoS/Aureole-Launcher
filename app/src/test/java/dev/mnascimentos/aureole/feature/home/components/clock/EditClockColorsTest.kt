package dev.mnascimentos.aureole.feature.home.components.clock

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.composable.sheets.model.paletteNameOf
import dev.mnascimentos.aureole.core.data.model.CLOCK_CARD_THEME_REF
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.palette.frostbitePalette
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.testing.pressSystemBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Colors tab without the card switch and the color page inside the clock sheet. */
@RunWith(RobolectricTestRunner::class)
class EditClockColorsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun string(id: Int): String = ApplicationProvider.getApplicationContext<Context>().getString(id)

    private fun setSheet(clockState: ClockUiState, actions: HomeScreenActions = createDefaultHomeScreenActions()) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockOverlay(
                    uiState = MainUiState(),
                    clockState = clockState,
                    actions = actions,
                    onDismissRequest = {},
                    options = EditClockOverlayOptions(
                        overlayState = AureoleEditOverlayState(initialExpanded = true),
                        initialTab = ClockTab.COLORS
                    )
                )
            }
        }
        advance()
    }

    private fun advance() {
        composeTestRule.mainClock.advanceTimeBy(500L)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `the Colors rows name the saved colors, None for no card, and open the picker for their role`() {
        val opened = mutableListOf<ComponentColorRole>()
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockColorsSection(
                    clockState = ClockUiState(clockTextColor = OLD_ARGB),
                    onOpenColorPicker = { opened += it }
                )
            }
        }

        composeTestRule.onNodeWithText(string(R.string.theme_color_option_current)).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.home_clock_color_none)).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.home_clock_color_text_title)).performClick()
        composeTestRule.onNodeWithText(string(R.string.home_clock_color_card_title)).performClick()

        assertEquals(listOf(ComponentColorRole.TEXT, ComponentColorRole.CARD), opened)
    }

    @Test
    fun `when the clock has the theme card, should name it Theme`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockColorsSection(
                    clockState = ClockUiState(clockBackgroundColorRef = CLOCK_CARD_THEME_REF.toJson())
                )
            }
        }

        assertEquals(
            2,
            composeTestRule.onAllNodes(hasText(string(R.string.theme_color_swatch_default))).fetchSemanticsNodes().size
        )
    }

    @Test
    fun `Card background marks what the card is, on the card color page only`() {
        val picked = mutableListOf<String>()
        val appearance = AppearanceUiState(isHazeEnabled = true)
        var clockState by mutableStateOf(ClockUiState())
        var role by mutableStateOf(ComponentColorRole.CARD)
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockColorPage(
                    appearance = appearance,
                    clockState = clockState,
                    role = role,
                    onFillChange = { picked += it },
                    onPick = {}
                )
            }
        }
        val glass = composeTestRule.onNodeWithText(string(R.string.home_clock_card_fill_glass))
        val solid = composeTestRule.onNodeWithText(string(R.string.home_clock_card_fill_solid))
        val none = composeTestRule.onNodeWithText(string(R.string.home_clock_color_none))
        glass.assertIsNotSelected()
        solid.assertIsNotSelected()
        none.assertIsSelected()
        // The three on one line, the same size.
        val tiles = listOf(none, glass, solid).map { it.fetchSemanticsNode().boundsInRoot }
        assertEquals(1, tiles.map { it.top }.distinct().size)
        assertEquals(1, tiles.map { it.height }.distinct().size)
        assertEquals(tiles, tiles.sortedBy { it.left })

        clockState = clockState.copy(clockBackgroundColorRef = CLOCK_CARD_THEME_REF.toJson())
        glass.assertIsSelected()
        none.assertIsNotSelected()
        solid.performClick()
        clockState = clockState.copy(clockCardFill = "SOLID")
        solid.assertIsSelected()
        glass.performClick()
        assertEquals(listOf("SOLID", "GLASS"), picked)

        role = ComponentColorRole.TEXT
        solid.assertDoesNotExist()
    }

    @Test
    fun `where the device cannot blur, None is alone above the colors`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockColorPage(
                    appearance = AppearanceUiState(isHazeSupported = false),
                    clockState = ClockUiState(),
                    role = ComponentColorRole.CARD,
                    onPick = {}
                )
            }
        }

        composeTestRule.onNodeWithText(string(R.string.home_clock_color_none)).assertIsSelected()
        composeTestRule.onNodeWithText(string(R.string.home_clock_card_fill_solid)).assertDoesNotExist()
    }

    @Test
    fun `the card page opens in the sheet with None first, hides the tabs and stays open after a pick`() {
        var picked: ThemeColorRef? = null
        val actions = createDefaultHomeScreenActions().copy(onUpdateClockBackgroundColor = { picked = it })
        setSheet(ClockUiState(), actions)

        composeTestRule.onNodeWithText(string(R.string.home_clock_color_card_title)).performClick()
        advance()

        composeTestRule.onNodeWithText(string(R.string.home_clock_color_card_label).uppercase()).assertIsDisplayed()
        composeTestRule.onNodeWithText("Only for this clock").assertDoesNotExist()
        composeTestRule.onNode(hasText(string(R.string.home_clock_color_none)) and isSelectable()).assertIsSelected()
        composeTestRule.onNodeWithText("Format").assertDoesNotExist()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(frostbitePalette.name))
        composeTestRule.onNodeWithText(frostbitePalette.name).performClick()
        advance()

        assertEquals(frostbitePalette.name, paletteNameOf(picked, ComponentColorRole.CARD))
        composeTestRule.onNodeWithText("Format").assertDoesNotExist()
        composeTestRule.pressSystemBack()
        advance()
        composeTestRule.onNodeWithText("Format").assertIsDisplayed()
    }

    @Test
    fun `the card page saves None as null`() {
        var picked: ThemeColorRef? = CLOCK_CARD_THEME_REF
        val actions = createDefaultHomeScreenActions().copy(onUpdateClockBackgroundColor = { picked = it })
        setSheet(ClockUiState(clockBackgroundColorRef = CLOCK_CARD_THEME_REF.toJson()), actions)

        composeTestRule.onNodeWithText(string(R.string.home_clock_color_card_title)).performClick()
        advance()
        composeTestRule.onNodeWithText(string(R.string.home_clock_color_none)).performClick()

        assertNull(picked)
    }

    @Test
    fun `the text page has no back arrow, and the system back keeps the color and returns to the tabs`() {
        var calls = 0
        val actions = createDefaultHomeScreenActions().copy(onUpdateClockTextColor = { calls++ })
        setSheet(ClockUiState(clockTextColor = OLD_ARGB), actions)

        composeTestRule.onNodeWithText(string(R.string.home_clock_color_text_title)).performClick()
        advance()
        val current = hasText(string(R.string.theme_color_option_current)) and isSelectable()
        composeTestRule.onNode(current).assertIsSelected()
        composeTestRule.onNodeWithContentDescription(string(R.string.overlay_sheet_page_back)).assertDoesNotExist()
        composeTestRule.pressSystemBack()
        advance()

        assertEquals(0, calls)
        assertTrue(composeTestRule.onAllNodes(hasText("Format")).fetchSemanticsNodes().isNotEmpty())
    }

    private companion object {
        const val OLD_ARGB = 0xFF123457.toInt()
    }
}
