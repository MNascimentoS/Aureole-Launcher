package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState

/**
 * The area flows of the home as Compose states, handed down as they are: only a view that reads the value of one
 * of them redraws when that area changes, never the one that hands them down.
 */
class HomeAreaStates(
    val clock: State<ClockUiState> = mutableStateOf(ClockUiState()),
    val widgets: State<WidgetsUiState> = mutableStateOf(WidgetsUiState()),
    val groups: State<GroupsUiState> = mutableStateOf(GroupsUiState()),
    val appearance: State<AppearanceUiState> = mutableStateOf(AppearanceUiState())
)
