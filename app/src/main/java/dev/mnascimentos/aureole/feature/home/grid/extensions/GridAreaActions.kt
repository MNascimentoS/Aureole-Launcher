package dev.mnascimentos.aureole.feature.home.grid.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The layout and edit mode actions of the home, passed on to the grid area (`GridLoadLogic`, `GridEditLogic`).

/** Reads both layouts off the main thread; only the latest call applies its result. */
fun HomeViewModel.loadGridItems(isLandscape: Boolean = false) = grid.load.loadGridItems(isLandscape)

/** Same as [loadGridItems] but on the calling thread and done when it returns; drops any load still in flight. */
internal fun HomeViewModel.loadGridItemsNow(isLandscape: Boolean = false) = grid.load.loadGridItemsNow(isLandscape)

fun HomeViewModel.updateGridItemsOrientation(maxCols: Int, maxRows: Int) =
    grid.load.updateGridItemsOrientation(maxCols, maxRows)

fun HomeViewModel.resetGridItems() = grid.load.resetGridItems()

fun HomeViewModel.enterGridEditMode() = grid.edit.enterGridEditMode()

/** Goes back to the layout the edit started from; the favorites task keeps the apps list it created (saved). */
fun HomeViewModel.cancelGridEditMode() = grid.edit.cancelGridEditMode()

/** Saves the grid edit mode; with the onboarding list on screen and no task pending, that completes the layout step. */
fun HomeViewModel.saveGridEditMode() = grid.edit.saveGridEditMode()

/** Saves both layouts and leaves the edit mode, with no onboarding bookkeeping. */
internal fun HomeViewModel.persistGridEditMode() = grid.edit.persistGridEditMode()
