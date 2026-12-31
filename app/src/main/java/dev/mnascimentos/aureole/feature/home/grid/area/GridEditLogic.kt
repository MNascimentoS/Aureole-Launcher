package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.data.repository.layoutChange
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.abandonPendingTask
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.keepingCreatedAppsList
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
import dev.mnascimentos.aureole.feature.home.grid.extensions.containerIds
import dev.mnascimentos.aureole.feature.home.grid.extensions.missingContainerIds
import dev.mnascimentos.aureole.feature.home.grid.extensions.updateActiveGridItemsInState
import dev.mnascimentos.aureole.feature.home.grid.model.contentLeftBy

/** The grid edit mode: entering it, moving and resizing items, cancelling and saving, and the sheets it opens. */
class GridEditLogic(private val deps: GridAreaDeps, private val content: GridContentLogic) {
    private val holder get() = deps.holder

    /** Opens or closes "Add component"; closing forgets the scrolling group it was adding to (unless a widget is). */
    fun setShowAddContainerDialog(show: Boolean) {
        val isAddingWidgetGroup = holder.widgetsState.value.isAddingWidgetGroup
        holder.updateMain {
            it.copy(
                showAddContainerDialog = show,
                targetParentContainerId = if (show || isAddingWidgetGroup) it.targetParentContainerId else null
            )
        }
    }

    /** Opens the sheet of [item], or closes it with null. */
    fun setEditingGridItem(item: LauncherItemState?) {
        holder.updateMain { it.copy(editingGridItem = item) }
    }

    fun dismissGridError() {
        holder.updateMain { it.copy(gridErrorMessage = null) }
    }

    /** Enters the edit mode, keeping the layouts to restore on cancel. */
    fun enterGridEditMode() {
        holder.updateMain {
            it.copy(
                isGridEditMode = true,
                cachedPortraitGridItems = it.portraitGridItems,
                cachedLandscapeGridItems = it.landscapeGridItems,
                cachedGridItems = it.gridItems
            )
        }
    }

    /**
     * Goes back to the layout the edit started from; the favorites task keeps the apps list it created (saved). Nothing
     * that was on the home is erased: only the groups and favorites the edit itself added go with it.
     */
    fun cancelGridEditMode() {
        val edited = holder.mainState.value.let { it.portraitGridItems + it.landscapeGridItems }
        var keptAppsList: List<LauncherItemState>? = null
        holder.updateMain { state ->
            val cachedPortrait = state.cachedPortraitGridItems ?: state.portraitGridItems
            val cachedLandscape = state.cachedLandscapeGridItems ?: state.landscapeGridItems
            val kept = state.keepingCreatedAppsList(if (state.isLandscape) cachedLandscape else cachedPortrait)
            keptAppsList = kept
            val restoredPortrait = if (kept != null && !state.isLandscape) kept else cachedPortrait
            val restoredLandscape = if (kept != null && state.isLandscape) kept else cachedLandscape
            val restoredGridItems = if (state.isLandscape) restoredLandscape else restoredPortrait
            state.copy(
                isGridEditMode = false,
                portraitGridItems = restoredPortrait,
                landscapeGridItems = restoredLandscape,
                gridItems = restoredGridItems,
                cachedPortraitGridItems = null,
                cachedLandscapeGridItems = null,
                cachedGridItems = null,
                // Cancelling undoes the onboarding item too, so its task cannot complete.
                onboarding = state.onboarding.abandonPendingTask()
            )
        }
        val kept = keptAppsList?.let { layoutChange(it, holder.mainState.value.isLandscape) } ?: HomeChange()
        val left = holder.areas.contentLeftBy(edited)
        content.erase(kept, left) { deps.links.releaseWidgets(left.widgetIds) }
    }

    /** Saves the grid edit mode; with the onboarding list on screen and no task pending, that completes the layout. */
    fun saveGridEditMode() {
        val hadTask = holder.mainState.value.onboarding.pendingTask != null
        persistGridEditMode()
        if (!hadTask) deps.onboarding.completeLayoutOnOwnSave()
    }

    /**
     * Saves both layouts and leaves the edit mode, with no onboarding bookkeeping. In the same save, the groups and
     * apps lists the edit took from both layouts are erased and the groups it added are created. The widgets of what
     * left are let go.
     */
    fun persistGridEditMode() {
        val state = holder.mainState.value
        val before = state.cachedPortraitGridItems.orEmpty() + state.cachedLandscapeGridItems.orEmpty()
        holder.updateMain {
            it.copy(
                isGridEditMode = false,
                cachedPortraitGridItems = null,
                cachedLandscapeGridItems = null,
                cachedGridItems = null
            )
        }
        val left = holder.areas.contentLeftBy(before)
        // An "Undo" still open can bring a group back with its widgets: then the clean-up of the next launch lets go.
        val canComeBack = state.undoSnackbar?.hasAction == true
        content.erase(
            HomeChange(
                portrait = state.portraitGridItems,
                landscape = state.landscapeGridItems,
                newGroups = (state.portraitGridItems + state.landscapeGridItems)
                    .missingContainerIds(before.containerIds().toSet())
            ),
            left
        ) { if (!canComeBack) deps.links.releaseWidgets(left.widgetIds) }
        deps.saves.releaseWidgetGroupsLeftOnSave(before)
    }

    /** Moves the item [id] to [newCol], [newRow] when that is inside the grid and free. */
    fun moveGridItem(id: String, newCol: Int, newRow: Int) = changeIfFree(id) { it.copy(col = newCol, row = newRow) }

    /** Resizes the item [id] when the new size fits inside the grid and is free. */
    fun resizeGridItem(id: String, newColSpan: Int, newRowSpan: Int) =
        changeIfFree(id) { it.copy(colSpan = newColSpan, rowSpan = newRowSpan) }

    private fun changeIfFree(id: String, change: (LauncherItemState) -> LauncherItemState) {
        holder.updateMain { state ->
            val currentItems = state.gridItems
            val targetIndex = currentItems.indexOfFirst { it.id == id }
            if (targetIndex == -1) return@updateMain state
            val updatedItem = change(currentItems[targetIndex])
            val hasCollision = GridEngineUtils.checkCollisionWithOthers(
                updatedItem,
                currentItems.filterNot { it.id == id }
            )
            val withinBounds = GridEngineUtils.isWithinBounds(
                updatedItem.col,
                updatedItem.row,
                updatedItem.colSpan,
                updatedItem.rowSpan,
                state.gridLimits
            )
            if (hasCollision || !withinBounds) return@updateMain state
            val updatedList = currentItems.toMutableList().apply { this[targetIndex] = updatedItem }
            deps.grid.saveUnlessEditing(state, updatedList)
            updateActiveGridItemsInState(state, updatedList)
        }
    }
}
