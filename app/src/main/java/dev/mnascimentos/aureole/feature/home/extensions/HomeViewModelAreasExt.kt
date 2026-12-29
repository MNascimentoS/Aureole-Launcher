package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState

/** Changes only the clock area. */
internal fun HomeViewModel.updateClockState(transform: (ClockUiState) -> ClockUiState) {
    updateAreas { it.copy(clock = transform(it.clock)) }
}

/** Changes only the widget area. */
internal fun HomeViewModel.updateWidgetsState(transform: (WidgetsUiState) -> WidgetsUiState) {
    updateAreas { it.copy(widgets = transform(it.widgets)) }
}

/** Changes only the groups area. */
internal fun HomeViewModel.updateGroupsState(transform: (GroupsUiState) -> GroupsUiState) {
    updateAreas { it.copy(groups = transform(it.groups)) }
}

/** Changes only the appearance area. */
internal fun HomeViewModel.updateAppearanceState(transform: (AppearanceUiState) -> AppearanceUiState) {
    updateAreas { it.copy(appearance = transform(it.appearance)) }
}

/** Changes only the wallpaper area. */
internal fun HomeViewModel.updateWallpaperState(transform: (WallpaperUiState) -> WallpaperUiState) {
    updateAreas { it.copy(wallpaper = transform(it.wallpaper)) }
}

/** Changes only the apps drawer area. */
internal fun HomeViewModel.updateDrawerState(transform: (DrawerUiState) -> DrawerUiState) {
    updateAreas { it.copy(drawer = transform(it.drawer)) }
}

/** Changes only the system area. */
internal fun HomeViewModel.updateSystemState(transform: (SystemUiState) -> SystemUiState) {
    updateAreas { it.copy(system = transform(it.system)) }
}
