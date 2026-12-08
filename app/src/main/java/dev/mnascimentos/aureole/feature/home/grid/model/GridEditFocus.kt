package dev.mnascimentos.aureole.feature.home.grid.model

import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * [this] state in the Layout mode, focused on [focusItemId] (null: the whole home). Already in the Layout mode (a
 * new item opens it), it keeps the layout saved when the edit started, so cancelling still goes back to it
 * (widgets-refactor RF-06).
 */
fun MainUiState.enteringGridEdit(focusItemId: String?): MainUiState {
    val inEdit = if (isGridEditMode) {
        this
    } else {
        copy(
            isGridEditMode = true,
            cachedPortraitGridItems = portraitGridItems,
            cachedLandscapeGridItems = landscapeGridItems,
            cachedGridItems = gridItems
        )
    }
    return inEdit.copy(gridEditFocusId = focusItemId)
}

/** How an item of the Layout mode is drawn: in front (the focus), stepped back, or as usual (no focus). */
enum class GridEditEmphasis { FOCUSED, BACKGROUND, NORMAL }

/** The emphasis of the item [itemId] when the Layout mode is focused on [focusItemId] (widgets-refactor D-05 C). */
fun gridEditEmphasis(itemId: String, focusItemId: String?, isEditMode: Boolean): GridEditEmphasis = when {
    !isEditMode || focusItemId == null -> GridEditEmphasis.NORMAL
    itemId == focusItemId -> GridEditEmphasis.FOCUSED
    else -> GridEditEmphasis.BACKGROUND
}
