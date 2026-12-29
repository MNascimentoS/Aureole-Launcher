package dev.mnascimentos.aureole.composable

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * A change of the clock area redraws only the views that read the clock: the views of the widgets and of the main
 * state, and the one that hands the areas down, are not composed again.
 */
@RunWith(RobolectricTestRunner::class)
class HomeAreaRecompositionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val clock = mutableStateOf(ClockUiState())
    private val widgets = mutableStateOf(WidgetsUiState())
    private val counts = mutableMapOf<String, Int>()
    private var lastFont: String? = null

    private fun count(name: String) {
        counts[name] = (counts[name] ?: 0) + 1
    }

    @Composable
    private fun ClockReader() {
        val font = homeClockState().clockFontFamily
        SideEffect {
            count("clock")
            lastFont = font
        }
    }

    @Composable
    private fun WidgetsReader() {
        homeWidgetsState().isWidgetRowEnabled
        SideEffect { count("widgets") }
    }

    @Composable
    private fun MainReader() {
        LocalHomeUiState.current.isLandscape
        SideEffect { count("main") }
    }

    @Composable
    private fun EditorFlagReader() {
        rememberFromHomeAreas(MainUiState()) { it.clock.showEditClockBottomSheet }
        SideEffect { count("editor flag") }
    }

    private fun setContent() {
        composeTestRule.setContent {
            SideEffect { count("root") }
            ProvideHomeAreaStates(clock = clock, widgets = widgets) {
                Column {
                    ClockReader()
                    WidgetsReader()
                    MainReader()
                    EditorFlagReader()
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `changing the clock font redraws only the clock views`() {
        setContent()

        clock.value = clock.value.copy(clockFontFamily = "Montserrat")
        composeTestRule.waitForIdle()

        assertEquals(2, counts["clock"])
        assertEquals("Montserrat", lastFont)
        assertEquals(1, counts["widgets"])
        assertEquals(1, counts["main"])
        assertEquals(1, counts["root"])
        assertEquals(1, counts["editor flag"])
    }

    @Test
    fun `a view that reads one flag of the areas redraws only when that flag changes`() {
        setContent()

        clock.value = clock.value.copy(showEditClockBottomSheet = true)
        composeTestRule.waitForIdle()

        assertEquals(2, counts["editor flag"])
        assertEquals(1, counts["widgets"])
        assertEquals(1, counts["root"])
    }

    @Test
    fun `changing the widgets redraws only the widget views`() {
        setContent()

        widgets.value = widgets.value.copy(isWidgetRowEnabled = false)
        composeTestRule.waitForIdle()

        assertEquals(2, counts["widgets"])
        assertEquals(1, counts["clock"])
        assertEquals(1, counts["root"])
    }
}
