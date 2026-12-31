package dev.mnascimentos.aureole.feature.home.grid.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.addClock
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.openEditClockBottomSheet
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec

// The grid item actions of the home, passed on to the grid area (`GridEditLogic`, `GridItemLogic`).

fun HomeViewModel.setShowAddContainerDialog(show: Boolean) = grid.edit.setShowAddContainerDialog(show)

fun HomeViewModel.setEditingGridItem(item: LauncherItemState?) = grid.edit.setEditingGridItem(item)

fun HomeViewModel.dismissGridError() = grid.edit.dismissGridError()

fun HomeViewModel.moveGridItem(id: String, newCol: Int, newRow: Int) = grid.edit.moveGridItem(id, newCol, newRow)

fun HomeViewModel.resizeGridItem(id: String, newColSpan: Int, newRowSpan: Int) =
    grid.edit.resizeGridItem(id, newColSpan, newRowSpan)

/**
 * Adds an item of [spec] in the largest free slot (or to the scroll view being filled) and enters edit mode.
 * Returns the id of the new item, or null when there was no room for it.
 */
fun HomeViewModel.addGridItem(spec: GridItemSpec): String? = grid.items.addGridItem(spec)

fun HomeViewModel.deleteGridItem(id: String) = grid.items.deleteGridItem(id)

/** Removes the item and offers "Undo", which puts it back in the same cell with what it held. */
fun HomeViewModel.removeGridItemWithUndo(id: String) = grid.items.removeGridItemWithUndo(id)

internal fun HomeViewModel.restoreGridItem(item: LauncherItemState) = grid.items.restoreGridItem(item)

/**
 * Widget hub › Clock: the new clock opens its "Customize clock" sheet at once. Closing the sheet
 * keeps the clock, with the default look when nothing changed. A full grid adds nothing and opens nothing.
 */
fun HomeViewModel.addClockAndEdit() {
    addClock()?.let { openEditClockBottomSheet(it) }
}
