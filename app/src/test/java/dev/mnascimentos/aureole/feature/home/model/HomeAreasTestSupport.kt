package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState

/** [this] main state with the [clock] and [widgets] areas, for the helpers that read every area of the home. */
internal fun MainUiState.withAreas(
    clock: ClockUiState = ClockUiState(),
    widgets: WidgetsUiState = WidgetsUiState()
): HomeAreas = HomeAreas(main = this, clock = clock, widgets = widgets)

/** A change of the main state alone, as an entry of a table of what can be open on the home. */
internal fun mainChange(change: (MainUiState) -> MainUiState): (HomeAreas) -> HomeAreas =
    { it.copy(main = change(it.main)) }

/** A change of the clock area alone. */
internal fun clockChange(change: (ClockUiState) -> ClockUiState): (HomeAreas) -> HomeAreas =
    { it.copy(clock = change(it.clock)) }

/** A change of the widget area alone. */
internal fun widgetsChange(change: (WidgetsUiState) -> WidgetsUiState): (HomeAreas) -> HomeAreas =
    { it.copy(widgets = change(it.widgets)) }
