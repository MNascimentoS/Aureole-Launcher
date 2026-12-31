package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.hasItemOnAnyLayout
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
import dev.mnascimentos.aureole.feature.home.grid.extensions.updateActiveGridItemsInState
import dev.mnascimentos.aureole.feature.home.grid.extensions.withNewGridItemInEditMode
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.grid.model.SlotSearchRequest
import java.util.UUID

/** Items added to the grid (in the largest free slot), taken off it with "Undo" and put back. */
class GridItemLogic(private val deps: GridAreaDeps, private val scrollViews: ScrollViewLogic) {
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

    /** Takes the item [id] off the layout on screen (saved unless the grid is being edited) and closes its sheet. */
    fun deleteGridItem(id: String) {
        holder.updateMain { state ->
            val updatedList = state.gridItems.filterNot { it.id == id }
            deps.grid.saveUnlessEditing(state, updatedList)
            updateActiveGridItemsInState(state, updatedList).copy(editingGridItem = null)
        }
    }

    /**
     * Removes the item and offers "Undo", which puts it back in the same cell. A favorites list also loses its saved
     * favorites right away, a clock its config and a container (or the containers of a scroll group) its items,
     * folders and config, and a "Widgets" group its widget list and dots; the undo writes them back. A widget group
     * still on the other orientation keeps them. The widgets of those groups and folders are let go once the undo is
     * gone.
     */
    fun removeGridItemWithUndo(id: String) {
        val links = deps.links
        val item = holder.mainState.value.gridItems.find { it.id == id }
        val restoreFavorites = if (item?.safeType == LauncherItemType.APPS_LIST) links.dropFavoritesList(id) else null
        deleteGridItem(id)
        if (item == null) return
        // After the delete, so a clock with the same id still in the other layout keeps the shared config.
        val restoreClock = if (item.safeType == LauncherItemType.CLOCK) links.dropClockConfig(id) else null
        val droppedContainers = links.dropContainers(listOf(item))
        val droppedWidgetGroups = links.dropWidgetGroups(listOf(item))
        // The widgets of the group (or of its folders) keep their host ids while "Undo" can still bring it back.
        links.offerUndoHoldingWidgets(
            message = TextResource.fromResId(R.string.home_undo_component_removed),
            widgetIds = droppedContainers.widgetIds + droppedWidgetGroups.widgetIds
        ) {
            restoreGridItem(item)
            restoreFavorites?.invoke()
            restoreClock?.invoke()
            droppedContainers.restore()
            droppedWidgetGroups.restore()
        }
    }

    /** Puts [item] back on the layout on screen, unless it is already there. */
    fun restoreGridItem(item: LauncherItemState) {
        holder.updateMain { state ->
            if (state.gridItems.any { it.id == item.id }) {
                state
            } else {
                val restored = state.gridItems + item
                deps.grid.saveUnlessEditing(state, restored)
                updateActiveGridItemsInState(state, restored)
            }
        }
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
