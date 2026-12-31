package dev.mnascimentos.aureole.feature.home.grid.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** [state] with [updatedList] as the layout on screen and as the layout of its orientation. */
internal fun updateActiveGridItemsInState(
    state: MainUiState,
    updatedList: List<LauncherItemState>
): MainUiState {
    val newPortrait = if (!state.isLandscape) updatedList else state.portraitGridItems
    val newLandscape = if (state.isLandscape) updatedList else state.landscapeGridItems
    return state.copy(
        gridItems = updatedList,
        portraitGridItems = newPortrait,
        landscapeGridItems = newLandscape
    )
}

/** Adds [newItem] to the active grid and enters edit mode, keeping the layout to restore on cancel. */
internal fun withNewGridItemInEditMode(state: MainUiState, newItem: LauncherItemState): MainUiState {
    val newStateWithGrid = updateActiveGridItemsInState(state, state.gridItems + newItem).copy(
        showAddContainerDialog = false,
        targetParentContainerId = null,
        isGridEditMode = true
    )
    return if (!state.isGridEditMode) {
        newStateWithGrid.copy(
            cachedPortraitGridItems = state.portraitGridItems,
            cachedLandscapeGridItems = state.landscapeGridItems,
            cachedGridItems = state.gridItems
        )
    } else {
        newStateWithGrid
    }
}
