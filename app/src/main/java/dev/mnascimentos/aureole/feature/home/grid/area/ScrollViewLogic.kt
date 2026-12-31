package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import dev.mnascimentos.aureole.feature.home.grid.extensions.updateActiveGridItemsInState
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.launch
import java.util.UUID

private const val MAX_CHILD_SPAN = 3

/**
 * The scrolling groups of the grid: their direction and the children added, resized, moved and taken off. Each
 * change applies to the group on the layout and to the one open in its sheet, and is saved unless the grid is
 * being edited.
 */
class ScrollViewLogic(private val deps: GridAreaDeps) {
    private val holder get() = deps.holder

    /** Opens "Add component" to add a child to the scrolling group [parentId]. */
    fun openAddContainerForParent(parentId: String) {
        holder.updateMain { it.copy(targetParentContainerId = parentId, showAddContainerDialog = true) }
    }

    fun updateScrollViewOrientation(parentId: String, orientation: ScrollOrientation) {
        holder.updateMain { state ->
            state.withParentChanged(parentId) { it.copy(scrollOrientation = orientation) }
        }
    }

    /** Adds a child of [type] to the scrolling group [parentId]; a group of apps also gets its entity. */
    fun addChildToScrollView(
        parentId: String,
        type: LauncherItemType,
        widgetId: Int? = null,
        childId: String = UUID.randomUUID().toString()
    ) {
        if (type == LauncherItemType.SHORTCUTS_CONTAINER) {
            deps.scope.launch { deps.links.ensureContainerShown(childId) }
        }
        holder.updateAreas { areas ->
            val (defaultSpans, defaultMinSpans) = GridDefaults.getDefaultSpanForType(type)
            val newChild = LauncherItemState(
                id = childId,
                type = type,
                col = 0,
                row = 0,
                colSpan = defaultSpans.first.coerceAtMost(MAX_CHILD_SPAN),
                rowSpan = defaultSpans.second.coerceAtMost(MAX_CHILD_SPAN),
                minColSpan = defaultMinSpans.first,
                minRowSpan = defaultMinSpans.second,
                widgetId = widgetId
            )
            val main = areas.main.withParentChanged(parentId) { it.copy(children = it.safeChildren + newChild) }
            areas.copy(
                main = main.copy(
                    showAddContainerDialog = false,
                    targetParentContainerId = null,
                    gridErrorMessage = null,
                ),
                widgets = areas.widgets.copy(isAddingWidgetGroup = false)
            )
        }
    }

    /** Resizes the child [childId] of [parentId], never below one cell. */
    fun resizeChildInScrollView(parentId: String, childId: String, newColSpan: Int, newRowSpan: Int) {
        holder.updateMain { state ->
            state.withParentChanged(parentId) { parent ->
                parent.copy(
                    children = parent.safeChildren.map { child ->
                        if (child.id == childId) {
                            child.copy(colSpan = newColSpan.coerceAtLeast(1), rowSpan = newRowSpan.coerceAtLeast(1))
                        } else {
                            child
                        }
                    }
                )
            }
        }
    }

    /** Takes the child [childId] off [parentId]; a group of apps or "Widgets" group it was is
     * erased and its widgets let go. */
    fun removeChildFromScrollView(parentId: String, childId: String) {
        val removed = holder.mainState.value.gridItems.find { it.id == parentId }
            ?.safeChildren?.find { it.id == childId }
        holder.updateMain { state ->
            state.withParentChanged(parentId) { parent ->
                parent.copy(children = parent.safeChildren.filterNot { it.id == childId })
            }
        }
        if (removed != null) {
            val links = deps.links
            links.releaseWidgets(
                links.dropContainers(listOf(removed)).widgetIds + links.dropWidgetGroups(listOf(removed)).widgetIds
            )
        }
    }

    /** Moves the child [childId] of [parentId] one place up or down; nothing at the ends. */
    fun moveChildInScrollView(parentId: String, childId: String, moveUp: Boolean) {
        holder.updateMain { state ->
            val parent = state.gridItems.find { it.id == parentId }
                ?: state.editingGridItem
                ?: return@updateMain state

            val children = parent.safeChildren.toMutableList()
            val index = children.indexOfFirst { it.id == childId }
            if (index == -1) return@updateMain state

            val newIndex = if (moveUp) index - 1 else index + 1
            if (newIndex !in 0 until children.size) return@updateMain state

            val itemToMove = children.removeAt(index)
            children.add(newIndex, itemToMove)
            state.withParentChanged(parentId) { it.copy(children = children) }
        }
    }

    /** Applies [change] to the group [parentId] on the layout (saved unless editing) and in its open sheet. */
    private fun MainUiState.withParentChanged(
        parentId: String,
        change: (LauncherItemState) -> LauncherItemState
    ): MainUiState {
        val updatedItems = gridItems.map { item -> if (item.id == parentId) change(item) else item }
        deps.grid.saveUnlessEditing(this, updatedItems)
        val editing = editingGridItem
        val updatedEditingItem = if (editing?.id == parentId) change(editing) else editing
        return updateActiveGridItemsInState(this, updatedItems).copy(editingGridItem = updatedEditingItem)
    }
}
