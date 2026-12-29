package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState

/** Changes only the clock area. */
internal fun HomeViewModel.updateClockState(transform: (ClockUiState) -> ClockUiState) {
    updateAreas { it.copy(clock = transform(it.clock)) }
}

/** Changes only the widget area. */
internal fun HomeViewModel.updateWidgetsState(transform: (WidgetsUiState) -> WidgetsUiState) {
    updateAreas { it.copy(widgets = transform(it.widgets)) }
}
