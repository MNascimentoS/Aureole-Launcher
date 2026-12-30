package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState

/**
 * The area flows of the home as Compose states, handed down as they are: only a view that reads the value of one
 * of them redraws when that area changes, never the one that hands them down. Two holders are equal when they
 * hold the same states.
 */
data class HomeAreaStates(
    val clock: State<ClockUiState> = mutableStateOf(ClockUiState()),
    val widgets: State<WidgetsUiState> = mutableStateOf(WidgetsUiState()),
    val groups: State<GroupsUiState> = mutableStateOf(GroupsUiState()),
    val appearance: State<AppearanceUiState> = mutableStateOf(AppearanceUiState()),
    val wallpaper: State<WallpaperUiState> = mutableStateOf(WallpaperUiState()),
    val drawer: State<DrawerUiState> = mutableStateOf(DrawerUiState()),
    val system: State<SystemUiState> = mutableStateOf(SystemUiState())
)

/** Every area as these states hold it now, with [main] as the main state; reading it subscribes to them all. */
fun HomeAreaStates.areasWith(main: MainUiState): HomeAreas = HomeAreas(
    main = main,
    clock = clock.value,
    widgets = widgets.value,
    groups = groups.value,
    appearance = appearance.value,
    wallpaper = wallpaper.value,
    drawer = drawer.value,
    system = system.value
)
