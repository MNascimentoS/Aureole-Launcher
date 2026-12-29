package dev.mnascimentos.aureole.feature.home.grid.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.addClock
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.openEditClockBottomSheet
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.openNewContainerEditor
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onOpenQuickButtonSettings
import dev.mnascimentos.aureole.feature.home.extensions.showUndo
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.grid.model.shouldDropNewEmptyGroup

/**
 * Widget hub › Clock: the new clock opens its "Customize clock" sheet at once. Closing the sheet
 * keeps the clock, with the default look when nothing changed. A full grid adds nothing and opens nothing.
 */
fun HomeViewModel.addClockAndEdit() {
    addClock()?.let { openEditClockBottomSheet(it) }
}

/**
 * Widget hub › an item of [spec]: it enters the home and its editor opens at once.
 * A scrolling group opens the sheet that edits one on the home, as a new group ([closeEditGridItem] takes it off if
 * it closes empty); a quick button opens its settings; a group of apps and folders already opens its own editor.
 */
fun HomeViewModel.addGridItemAndEdit(spec: GridItemSpec) {
    val id = addGridItem(spec) ?: return
    when (spec.type) {
        LauncherItemType.SCROLL_VIEW -> openNewScrollGroupEditor(id)
        LauncherItemType.QUICK_BUTTON -> onOpenQuickButtonSettings(id)
        else -> Unit
    }
}

private fun HomeViewModel.openNewScrollGroupEditor(id: String) {
    val group = uiState.value.gridItems.find { it.id == id } ?: return
    updateAreas {
        it.copy(main = it.main.copy(editingGridItem = group), widgets = it.widgets.copy(newScrollGroupId = id))
    }
}

/**
 * Closes the grid item sheet. A scrolling group just added that is still empty leaves the home, with the "not
 * added" notice; one that got an item stays as it is.
 */
fun HomeViewModel.closeEditGridItem() {
    val newScrollGroupId = widgetsState.value.newScrollGroupId
    val group = uiState.value.gridItems.find { it.id == newScrollGroupId }
    updateAreas {
        it.copy(main = it.main.copy(editingGridItem = null), widgets = it.widgets.copy(newScrollGroupId = null))
    }
    if (group == null || !shouldDropNewEmptyGroup(group.safeType, group.safeChildren.size, isNew = true)) return
    deleteGridItem(group.id)
    showGroupNotAdded(R.string.home_customize_item_scrollview) {
        restoreGridItem(group)
        openNewScrollGroupEditor(group.id)
    }
}

/**
 * Says a group of apps and folders just added left the home because it closed empty;
 * "Try again" puts [item] back in its cell and opens its editor as a new group again.
 */
internal fun HomeViewModel.showContainerNotAdded(item: LauncherItemState) {
    showGroupNotAdded(R.string.home_customize_item_container) {
        restoreGridItem(item)
        openNewContainerEditor(item.id)
    }
}

private fun HomeViewModel.showGroupNotAdded(nameRes: Int, retry: () -> Unit) {
    showUndo(
        message = TextResource.fromResId(R.string.home_group_not_added, TextResource.fromResId(nameRes)),
        actionLabel = TextResource.fromResId(R.string.home_group_not_added_retry),
        undo = retry
    )
}
