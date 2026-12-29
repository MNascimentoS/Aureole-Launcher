package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the areas of the home, one flow each, and changes them together. An area that a change leaves equal
 * does not emit, so a view that reads only the clock is the only one to redraw when only the clock changes.
 * [reduceMain] turns the main state of a change into the one published (the onboarding rules); the raw
 * updates skip it.
 */
class HomeAreasStore(
    private val reduceMain: (previous: HomeAreas, next: HomeAreas) -> MainUiState = { _, next -> next.main }
) {
    private val lock = Any()
    private val main = MutableStateFlow(MainUiState())
    private val clock = MutableStateFlow(ClockUiState())
    private val widgets = MutableStateFlow(WidgetsUiState())
    private val groups = MutableStateFlow(GroupsUiState())
    private val appearance = MutableStateFlow(AppearanceUiState())
    private val wallpaper = MutableStateFlow(WallpaperUiState())
    private val drawer = MutableStateFlow(DrawerUiState())
    private val system = MutableStateFlow(SystemUiState())

    val mainState: StateFlow<MainUiState> = main.asStateFlow()
    val clockState: StateFlow<ClockUiState> = clock.asStateFlow()
    val widgetsState: StateFlow<WidgetsUiState> = widgets.asStateFlow()
    val groupsState: StateFlow<GroupsUiState> = groups.asStateFlow()
    val appearanceState: StateFlow<AppearanceUiState> = appearance.asStateFlow()
    val wallpaperState: StateFlow<WallpaperUiState> = wallpaper.asStateFlow()
    val drawerState: StateFlow<DrawerUiState> = drawer.asStateFlow()
    val systemState: StateFlow<SystemUiState> = system.asStateFlow()

    /** Every area as it is now. */
    val value: HomeAreas
        get() = HomeAreas(
            main = main.value,
            clock = clock.value,
            widgets = widgets.value,
            groups = groups.value,
            appearance = appearance.value,
            wallpaper = wallpaper.value,
            drawer = drawer.value,
            system = system.value
        )

    /** Applies [transform] to all the areas at once, through [reduceMain]; returns the areas before it. */
    fun update(transform: (HomeAreas) -> HomeAreas): HomeAreas = synchronized(lock) {
        val previous = value
        val next = transform(previous)
        publishAreas(next)
        main.value = reduceMain(previous, next)
        previous
    }

    /** Applies [transform] to all the areas at once, without [reduceMain]. */
    fun updateRaw(transform: (HomeAreas) -> HomeAreas) {
        synchronized(lock) {
            val next = transform(value)
            publishAreas(next)
            main.value = next.main
        }
    }

    /** Every area but the main one, which each update publishes on its own terms. */
    private fun publishAreas(next: HomeAreas) {
        clock.value = next.clock
        widgets.value = next.widgets
        groups.value = next.groups
        appearance.value = next.appearance
        wallpaper.value = next.wallpaper
        drawer.value = next.drawer
        system.value = next.system
    }
}
