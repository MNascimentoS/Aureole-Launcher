package dev.mnascimentos.aureole.composable

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreaStates
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * A change of one area redraws only the views that read it: the views of the other areas and of the main state,
 * and the one that hands the areas down, are not composed again.
 */
@RunWith(RobolectricTestRunner::class)
class HomeAreaRecompositionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val clock = mutableStateOf(ClockUiState())
    private val widgets = mutableStateOf(WidgetsUiState())
    private val groups = mutableStateOf(GroupsUiState())
    private val appearance = mutableStateOf(AppearanceUiState())
    private val wallpaper = mutableStateOf(WallpaperUiState())
    private val drawer = mutableStateOf(DrawerUiState())
    private val system = mutableStateOf(SystemUiState())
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
    private fun GroupsReader() {
        homeGroupsState().showFolderLabels
        SideEffect { count("groups") }
    }

    @Composable
    private fun AppearanceReader() {
        homeAppearanceState().selectedFontName
        SideEffect { count("appearance") }
    }

    @Composable
    private fun WallpaperReader() {
        homeWallpaperState().isCustomWallpaperSet
        SideEffect { count("wallpaper") }
    }

    @Composable
    private fun DrawerReader() {
        homeDrawerState().isAllAppsDrawerOpen
        SideEffect { count("drawer") }
    }

    @Composable
    private fun SystemReader() {
        homeSystemState().showReleaseNotesBottomSheet
        SideEffect { count("system") }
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
            ProvideHomeAreaStates(HomeAreaStates(clock, widgets, groups, appearance, wallpaper, drawer, system)) {
                Column {
                    ClockReader()
                    WidgetsReader()
                    GroupsReader()
                    AppearanceReader()
                    WallpaperReader()
                    DrawerReader()
                    SystemReader()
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
        assertEquals(1, counts["groups"])
        assertEquals(1, counts["appearance"])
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

    @Test
    fun `changing the groups redraws only the groups views`() {
        setContent()

        groups.value = groups.value.copy(showFolderLabels = true)
        composeTestRule.waitForIdle()

        assertEquals(2, counts["groups"])
        assertEquals(1, counts["clock"])
        assertEquals(1, counts["widgets"])
        assertEquals(1, counts["appearance"])
        assertEquals(1, counts["main"])
        assertEquals(1, counts["root"])
    }

    @Test
    fun `changing the appearance redraws only the appearance views`() {
        setContent()

        appearance.value = appearance.value.copy(selectedFontName = "Montserrat")
        composeTestRule.waitForIdle()

        assertEquals(2, counts["appearance"])
        assertEquals(1, counts["clock"])
        assertEquals(1, counts["groups"])
        assertEquals(1, counts["main"])
        assertEquals(1, counts["root"])
    }

    @Test
    fun `opening the drawer redraws only the drawer views`() {
        setContent()

        drawer.value = drawer.value.copy(isAllAppsDrawerOpen = true)
        composeTestRule.waitForIdle()

        assertEquals(2, counts["drawer"])
        assertEquals(1, counts["clock"])
        assertEquals(1, counts["wallpaper"])
        assertEquals(1, counts["system"])
        assertEquals(1, counts["main"])
        assertEquals(1, counts["root"])
    }

    @Test
    fun `changing the wallpaper redraws only the wallpaper views`() {
        setContent()

        wallpaper.value = wallpaper.value.copy(isCustomWallpaperSet = true)
        composeTestRule.waitForIdle()

        assertEquals(2, counts["wallpaper"])
        assertEquals(1, counts["drawer"])
        assertEquals(1, counts["system"])
        assertEquals(1, counts["main"])
        assertEquals(1, counts["root"])
    }

    @Test
    fun `showing the release notes redraws only the system views`() {
        setContent()

        system.value = system.value.copy(showReleaseNotesBottomSheet = true)
        composeTestRule.waitForIdle()

        assertEquals(2, counts["system"])
        assertEquals(1, counts["drawer"])
        assertEquals(1, counts["wallpaper"])
        assertEquals(1, counts["clock"])
        assertEquals(1, counts["main"])
        assertEquals(1, counts["root"])
    }
}
