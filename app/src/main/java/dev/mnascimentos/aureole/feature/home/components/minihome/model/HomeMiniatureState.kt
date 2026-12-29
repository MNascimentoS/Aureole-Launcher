package dev.mnascimentos.aureole.feature.home.components.minihome.model

import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * The home as the miniature draws it: the grid saved for the orientation it shows ([isLandscape]), out of the edit
 * mode, whatever the home behind is doing ([miniatureGroups] closes its folder).
 */
fun MainUiState.miniatureState(isLandscape: Boolean): MainUiState {
    val saved = if (isLandscape) landscapeGridItems else portraitGridItems
    return copy(
        gridItems = saved.ifEmpty { gridItems },
        isLandscape = isLandscape,
        isGridEditMode = false,
        isMiniature = true
    )
}

/** The groups as the miniature draws them: no folder open, whatever the home behind is doing. */
fun GroupsUiState.miniatureGroups(): GroupsUiState = copy(openedFolderId = null)
