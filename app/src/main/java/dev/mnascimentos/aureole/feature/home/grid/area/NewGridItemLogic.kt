package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.quickbutton.QuickButtonLogic
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.grid.model.shouldDropNewEmptyGroup

/** Items added from the widget hub, with their editor opened at once, and the new groups that close empty. */
class NewGridItemLogic(
    private val deps: GridAreaDeps,
    private val items: GridItemLogic,
    private val quickButton: QuickButtonLogic,
) {
    private val holder get() = deps.holder

    /**
     * Widget hub › an item of [spec]: it enters the home and its editor opens at once.
     * A scrolling group opens the sheet that edits one on the home, as a new group ([closeEditGridItem] takes it off if
     * it closes empty); a quick button opens its settings; a group of apps and folders already opens its own editor.
     */
    fun addGridItemAndEdit(spec: GridItemSpec) {
        val id = items.addGridItem(spec) ?: return
        when (spec.type) {
            LauncherItemType.SCROLL_VIEW -> openNewScrollGroupEditor(id)
            LauncherItemType.QUICK_BUTTON -> quickButton.onOpenQuickButtonSettings(id)
            else -> Unit
        }
    }

    /**
     * Closes the grid item sheet. A scrolling group just added that is still empty leaves the home, with the "not
     * added" notice; one that got an item stays as it is.
     */
    fun closeEditGridItem() {
        val newScrollGroupId = holder.widgetsState.value.newScrollGroupId
        val group = holder.mainState.value.gridItems.find { it.id == newScrollGroupId }
        holder.updateAreas {
            it.copy(main = it.main.copy(editingGridItem = null), widgets = it.widgets.copy(newScrollGroupId = null))
        }
        if (group == null || !shouldDropNewEmptyGroup(group.safeType, group.safeChildren.size, isNew = true)) return
        items.deleteGridItem(group.id)
        showGroupNotAdded(R.string.home_customize_item_scrollview) {
            items.restoreGridItem(group)
            openNewScrollGroupEditor(group.id)
        }
    }

    /**
     * Says a group of apps and folders just added left the home because it closed empty;
     * "Try again" puts [item] back in its cell and opens its editor as a new group again.
     */
    fun showContainerNotAdded(item: LauncherItemState) {
        showGroupNotAdded(R.string.home_customize_item_container) {
            items.restoreGridItem(item)
            deps.links.openNewContainerEditor(item.id)
        }
    }

    private fun openNewScrollGroupEditor(id: String) {
        val group = holder.mainState.value.gridItems.find { it.id == id } ?: return
        holder.updateAreas {
            it.copy(main = it.main.copy(editingGridItem = group), widgets = it.widgets.copy(newScrollGroupId = id))
        }
    }

    private fun showGroupNotAdded(nameRes: Int, retry: () -> Unit) {
        deps.feedback.showUndo(
            message = TextResource.fromResId(R.string.home_group_not_added, TextResource.fromResId(nameRes)),
            actionLabel = TextResource.fromResId(R.string.home_group_not_added_retry),
            undo = retry
        )
    }
}
