package dev.mnascimentos.aureole.feature.home.grid.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec

// The new item and scrolling group actions of the home, passed on to the grid area (`NewGridItemLogic`,
// `ScrollViewLogic`).

/** Widget hub › an item of [spec]: it enters the home and its editor opens at once. */
fun HomeViewModel.addGridItemAndEdit(spec: GridItemSpec) = grid.newItems.addGridItemAndEdit(spec)

/** Closes the grid item sheet; a scrolling group just added that is still empty leaves the home. */
fun HomeViewModel.closeEditGridItem() = grid.newItems.closeEditGridItem()

/** Says a group of apps and folders just added left the home because it closed empty, with "Try again". */
internal fun HomeViewModel.showContainerNotAdded(item: LauncherItemState) = grid.newItems.showContainerNotAdded(item)

fun HomeViewModel.openAddContainerForParent(parentId: String) = grid.scrollViews.openAddContainerForParent(parentId)

fun HomeViewModel.updateScrollViewOrientation(parentId: String, orientation: ScrollOrientation) =
    grid.scrollViews.updateScrollViewOrientation(parentId, orientation)

fun HomeViewModel.resizeChildInScrollView(parentId: String, childId: String, newColSpan: Int, newRowSpan: Int) =
    grid.scrollViews.resizeChildInScrollView(parentId, childId, newColSpan, newRowSpan)

fun HomeViewModel.removeChildFromScrollView(parentId: String, childId: String) =
    grid.scrollViews.removeChildFromScrollView(parentId, childId)

fun HomeViewModel.moveChildInScrollView(parentId: String, childId: String, moveUp: Boolean) =
    grid.scrollViews.moveChildInScrollView(parentId, childId, moveUp)
