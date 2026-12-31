package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.data.repository.withoutItems
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.hasItemOnAnyLayout
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
import dev.mnascimentos.aureole.feature.home.grid.extensions.containerIds
import dev.mnascimentos.aureole.feature.home.grid.extensions.flattenWithChildren
import dev.mnascimentos.aureole.feature.home.grid.extensions.updateActiveGridItemsInState
import dev.mnascimentos.aureole.feature.home.grid.extensions.withNewGridItemInEditMode
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.grid.model.SlotSearchRequest
import dev.mnascimentos.aureole.feature.home.grid.model.contentLeftBy
import dev.mnascimentos.aureole.feature.home.grid.model.contentOf
import dev.mnascimentos.aureole.feature.home.grid.model.layoutToSave
import java.util.UUID

/** Items added to the grid (in the largest free slot), taken off it with "Undo" and put back. */
class GridItemLogic(
    private val deps: GridAreaDeps,
    private val scrollViews: ScrollViewLogic,
    private val content: GridContentLogic,
) {
    private val holder get() = deps.holder

    /**
     * Adds an item of [spec] in the largest free slot (or to the scroll view being filled) and enters edit mode. A new
     * clock also gets its own config, a copy of the default look. Returns the id of the new item, or null when there
     * was no room for it.
     */
    fun addGridItem(spec: GridItemSpec): String? {
        val newId = UUID.randomUUID().toString()
        placeGridItem(spec, newId)
        val isPlaced = holder.mainState.value.hasItemOnAnyLayout(newId)
        if (spec.type == LauncherItemType.CLOCK && isPlaced) deps.links.giveNewClockItsConfig(newId)
        // A new group opens its editor at once.
        if (spec.type == LauncherItemType.SHORTCUTS_CONTAINER && isPlaced) deps.links.openNewContainerEditor(newId)
        return newId.takeIf { isPlaced }
    }

    /**
     * Takes the item [id] (or the child of a scrolling group) off the layout on screen, closes its sheet and returns
     * the layout to save: nothing while the grid is being edited.
     */
    fun takeOffGrid(id: String): HomeChange {
        holder.updateMain { state ->
            updateActiveGridItemsInState(state, state.gridItems.withoutItems(setOf(id))).copy(editingGridItem = null)
        }
        return holder.mainState.value.layoutToSave()
    }

    /** Takes the item [id] off the layout on screen for good; the groups and favorites it held go in the same save. */
    fun deleteGridItem(id: String) {
        val taken = holder.mainState.value.gridItems.flattenWithChildren().filter { it.id == id }
        val layout = takeOffGrid(id)
        val left = holder.areas.contentLeftBy(taken)
        content.erase(layout, left) { deps.links.releaseWidgets(left.widgetIds) }
    }

    /**
     * Removes the item and offers "Undo", which puts it back in the same cell. In the same save as the layout, an apps
     * list loses its favorites and a group (or the groups of a scrolling group) its items, folders and config; a clock
     * also loses its config and a "Widgets" group its widget list and dots. The undo writes them back. What is still
     * on the other orientation, or on the layout an edit goes back to, is kept. The widgets of those groups and
     * folders are let go once the undo is gone.
     */
    fun removeGridItemWithUndo(id: String) {
        val links = deps.links
        val item = holder.mainState.value.gridItems.find { it.id == id }
        if (item == null) {
            holder.updateMain { it.copy(editingGridItem = null) }
            return
        }
        val held = holder.groupsState.value.contentOf(listOf(item))
        val layout = takeOffGrid(id)
        val left = holder.areas.contentLeftBy(listOf(item))
        content.erase(layout, left)
        // After the delete, so a clock with the same id still in the other layout keeps the shared config.
        val restoreClock = if (item.safeType == LauncherItemType.CLOCK) links.dropClockConfig(id) else null
        val droppedWidgetGroups = links.dropWidgetGroups(listOf(item))
        // The widgets of the group (or of its folders) keep their host ids while "Undo" can still bring it back.
        links.offerUndoHoldingWidgets(
            message = TextResource.fromResId(R.string.home_undo_component_removed),
            widgetIds = left.widgetIds + droppedWidgetGroups.widgetIds
        ) {
            val layoutBack = if (putBack(item)) holder.mainState.value.layoutToSave() else HomeChange()
            // All it held, and not only what left: an edit saved meanwhile may have erased the rest.
            val known = holder.groupsState.value.containerFavorites
            val lost = held.favorites.filter { (list, apps) -> apps.isNotEmpty() && list !in known }
            content.restore(layoutBack, held.copy(favorites = lost + left.favorites))
            restoreClock?.invoke()
            droppedWidgetGroups.restore()
        }
    }

    /**
     * Puts [item] back on the layout on screen, unless it is already there; a group in it that was erased is created
     * again, empty.
     */
    fun restoreGridItem(item: LauncherItemState) {
        if (!putBack(item)) return
        deps.home.save(
            place = "grid",
            change = holder.mainState.value.layoutToSave().copy(newGroups = listOf(item).containerIds())
        )
    }

    /** Puts [item] back on the layout on screen; false when it is already there. */
    private fun putBack(item: LauncherItemState): Boolean {
        if (holder.mainState.value.gridItems.any { it.id == item.id }) return false
        holder.updateMain { state -> updateActiveGridItemsInState(state, state.gridItems + item) }
        return true
    }

    private fun placeGridItem(spec: GridItemSpec, newId: String) {
        val currentParentId = holder.mainState.value.targetParentContainerId
        if (currentParentId != null) {
            scrollViews.addChildToScrollView(currentParentId, spec.type, spec.widgetId, childId = newId)
            return
        }

        var hasNoRoom = false
        holder.updateMain { state ->
            val (defaultSpans, defaultMinSpans) = GridDefaults.getDefaultSpanForType(spec.type)
            val reqMinColSpan = spec.minColSpan ?: defaultMinSpans.first
            val reqMinRowSpan = spec.minRowSpan ?: defaultMinSpans.second

            val largestSlotResult = GridEngineUtils.findLargestAvailableSlot(
                request = SlotSearchRequest(
                    targetColSpan = spec.targetColSpan ?: defaultSpans.first,
                    targetRowSpan = spec.targetRowSpan ?: defaultSpans.second,
                    minColSpan = reqMinColSpan,
                    minRowSpan = reqMinRowSpan,
                    limits = state.gridLimits
                ),
                items = state.gridItems
            )

            hasNoRoom = largestSlotResult == null
            if (largestSlotResult == null) {
                state
            } else {
                val (actualColSpan, actualRowSpan, slot) = largestSlotResult
                val newItem = LauncherItemState(
                    id = newId,
                    type = spec.type,
                    col = slot.first,
                    row = slot.second,
                    colSpan = actualColSpan,
                    rowSpan = actualRowSpan,
                    minColSpan = reqMinColSpan,
                    minRowSpan = reqMinRowSpan,
                    widgetId = spec.widgetId,
                    scrollOrientation = spec.scrollOrientation
                )
                withNewGridItemInEditMode(state, newItem)
            }
        }
        // No room in the grid: a snackbar says so, over whatever is open (the widget hub stays).
        if (hasNoRoom) deps.feedback.showNotice(TextResource.fromResId(R.string.home_grid_no_space_error))
    }
}
