package dev.mnascimentos.aureole.fixtures

import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState

/** As áreas de grupos e aparência que um caso da home entrega ao lado do estado principal. */
internal data class HomeFixtureAreas(
    val groups: GroupsUiState = GroupsUiState(),
    val appearance: AppearanceUiState = AppearanceUiState()
)

/** A aparência dos dados de exemplo: sem vidro, o resto como o padrão do app. */
internal val SampleAppearance = AppearanceUiState(isHazeEnabled = false)
