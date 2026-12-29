package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.runtime.mutableStateOf
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState

/** [this] main state with the other areas, for the helpers that read every area of the home. */
internal fun MainUiState.withAreas(
    clock: ClockUiState = ClockUiState(),
    widgets: WidgetsUiState = WidgetsUiState(),
    groups: GroupsUiState = GroupsUiState(),
    appearance: AppearanceUiState = AppearanceUiState()
): HomeAreas = HomeAreas(main = this, clock = clock, widgets = widgets, groups = groups, appearance = appearance)

/** A change of the main state alone, as an entry of a table of what can be open on the home. */
internal fun mainChange(change: (MainUiState) -> MainUiState): (HomeAreas) -> HomeAreas =
    { it.copy(main = change(it.main)) }

/** A change of the clock area alone. */
internal fun clockChange(change: (ClockUiState) -> ClockUiState): (HomeAreas) -> HomeAreas =
    { it.copy(clock = change(it.clock)) }

/** A change of the widget area alone. */
internal fun widgetsChange(change: (WidgetsUiState) -> WidgetsUiState): (HomeAreas) -> HomeAreas =
    { it.copy(widgets = change(it.widgets)) }

/** A change of the groups area alone. */
internal fun groupsChange(change: (GroupsUiState) -> GroupsUiState): (HomeAreas) -> HomeAreas =
    { it.copy(groups = change(it.groups)) }

/** The area states a test hands down next to its main state: the [groups] and [appearance] areas as given. */
internal fun homeAreaStatesOf(
    groups: GroupsUiState = GroupsUiState(),
    appearance: AppearanceUiState = AppearanceUiState()
): HomeAreaStates = HomeAreaStates(groups = mutableStateOf(groups), appearance = mutableStateOf(appearance))
