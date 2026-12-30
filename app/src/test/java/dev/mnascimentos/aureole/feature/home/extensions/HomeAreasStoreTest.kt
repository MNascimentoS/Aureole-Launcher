package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/** Each area has its own flow: a change of one area emits only on that flow. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeAreasStoreTest {

    @Test
    fun `changing the clock font emits only the clock area`() = runTest(UnconfinedTestDispatcher()) {
        val store = HomeAreasStore()
        val mains = mutableListOf<MainUiState>()
        val clocks = mutableListOf<ClockUiState>()
        val widgets = mutableListOf<WidgetsUiState>()
        backgroundScope.launch { store.mainState.collect { mains += it } }
        backgroundScope.launch { store.clockState.collect { clocks += it } }
        backgroundScope.launch { store.widgetsState.collect { widgets += it } }

        store.update { it.copy(clock = it.clock.copy(clockFontFamily = FONT)) }

        assertEquals(1, mains.size)
        assertEquals(1, widgets.size)
        assertEquals(listOf(ClockUiState(), ClockUiState(clockFontFamily = FONT)), clocks)
    }

    @Test
    fun `opening the drawer, the release notes or a wallpaper emits only that area`() =
        runTest(UnconfinedTestDispatcher()) {
            val store = HomeAreasStore()
            val mains = mutableListOf<MainUiState>()
            val drawers = mutableListOf<DrawerUiState>()
            val systems = mutableListOf<SystemUiState>()
            val wallpapers = mutableListOf<WallpaperUiState>()
            backgroundScope.launch { store.mainState.collect { mains += it } }
            backgroundScope.launch { store.drawerState.collect { drawers += it } }
            backgroundScope.launch { store.systemState.collect { systems += it } }
            backgroundScope.launch { store.wallpaperState.collect { wallpapers += it } }

            store.update { it.copy(drawer = it.drawer.copy(isAllAppsDrawerOpen = true)) }
            store.update { it.copy(system = it.system.copy(showReleaseNotesBottomSheet = true)) }
            store.updateRaw { it.copy(wallpaper = it.wallpaper.copy(isCustomWallpaperSet = true)) }

            assertEquals(1, mains.size)
            assertEquals(listOf(DrawerUiState(), DrawerUiState(isAllAppsDrawerOpen = true)), drawers)
            assertEquals(listOf(SystemUiState(), SystemUiState(showReleaseNotesBottomSheet = true)), systems)
            assertEquals(listOf(WallpaperUiState(), WallpaperUiState(isCustomWallpaperSet = true)), wallpapers)
            assertEquals(true, store.value.drawer.isAllAppsDrawerOpen)
        }

    @Test
    fun `a change of several areas lands at once and returns the areas before it`() {
        val store = HomeAreasStore()

        val previous = store.update {
            it.copy(
                main = it.main.copy(isGridEditMode = true),
                widgets = it.widgets.copy(showWidgetPicker = true)
            )
        }

        assertEquals(HomeAreas(), previous)
        assertEquals(
            HomeAreas(MainUiState(isGridEditMode = true), widgets = WidgetsUiState(showWidgetPicker = true)),
            store.value
        )
    }

    @Test
    fun `the main state goes through the reducer with the areas before and after, the raw update does not`() {
        val seen = mutableListOf<Pair<HomeAreas, HomeAreas>>()
        val store = HomeAreasStore { previous, next ->
            seen += previous to next
            next.main.copy(showSettingsDialog = true)
        }

        store.update { it.copy(clock = it.clock.copy(showEditClockBottomSheet = true)) }
        assertEquals(true, store.mainState.value.showSettingsDialog)
        assertEquals(HomeAreas(), seen.single().first)
        assertEquals(true, seen.single().second.clock.showEditClockBottomSheet)

        store.updateRaw { it.copy(main = it.main.copy(showSettingsDialog = false)) }
        assertEquals(false, store.mainState.value.showSettingsDialog)
        assertEquals(1, seen.size)
    }

    @Test
    fun `an area left equal keeps the same instance`() {
        val store = HomeAreasStore()
        val main = store.mainState.value
        val widgets = store.widgetsState.value

        store.update { it.copy(clock = it.clock.copy(clockStyle = STYLE)) }

        assertSame(main, store.mainState.value)
        assertSame(widgets, store.widgetsState.value)
    }

    private companion object {
        const val FONT = "Montserrat"
        const val STYLE = "TIME_ONLY"
    }
}
