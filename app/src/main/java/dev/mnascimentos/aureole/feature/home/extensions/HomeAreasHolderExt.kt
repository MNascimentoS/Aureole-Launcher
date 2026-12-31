package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState

/** Changes only the clock area. */
fun HomeAreasHolder.updateClockState(transform: (ClockUiState) -> ClockUiState) {
    updateAreas { it.copy(clock = transform(it.clock)) }
}

/** Changes only the widget area. */
fun HomeAreasHolder.updateWidgetsState(transform: (WidgetsUiState) -> WidgetsUiState) {
    updateAreas { it.copy(widgets = transform(it.widgets)) }
}

/** Changes only the groups area. */
fun HomeAreasHolder.updateGroupsState(transform: (GroupsUiState) -> GroupsUiState) {
    updateAreas { it.copy(groups = transform(it.groups)) }
}

/** Changes only the appearance area. */
fun HomeAreasHolder.updateAppearanceState(transform: (AppearanceUiState) -> AppearanceUiState) {
    updateAreas { it.copy(appearance = transform(it.appearance)) }
}

/** Changes only the wallpaper area. */
fun HomeAreasHolder.updateWallpaperState(transform: (WallpaperUiState) -> WallpaperUiState) {
    updateAreas { it.copy(wallpaper = transform(it.wallpaper)) }
}

/** Changes only the apps drawer area. */
fun HomeAreasHolder.updateDrawerState(transform: (DrawerUiState) -> DrawerUiState) {
    updateAreas { it.copy(drawer = transform(it.drawer)) }
}

/** Changes only the system area. */
fun HomeAreasHolder.updateSystemState(transform: (SystemUiState) -> SystemUiState) {
    updateAreas { it.copy(system = transform(it.system)) }
}
