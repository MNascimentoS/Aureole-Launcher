package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.model.DroppedWidgetGroups
import dev.mnascimentos.aureole.feature.home.components.widgets.model.releasableWidgetIds
import kotlinx.coroutines.withContext

// What the grid and the folders ask of the widget area (`WidgetReleaseLogic`) when they take widgets off the home.

/**
 * Offers [undo] with [message] while [widgetIds] keep their host ids. Once the offer is gone (it expires or another
 * one replaces it), the ids no widget group shows are let go; undoing keeps them.
 */
internal fun HomeViewModel.showUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit) =
    widgetArea.release.offerUndoHoldingWidgets(message, widgetIds, undo)

/**
 * Erases the "Widgets" groups among [items] (their widget list and dots) and returns what puts them back; a group
 * still on a grid, or any removal during the grid edit, is left alone.
 */
internal fun HomeViewModel.dropWidgetGroups(items: List<LauncherItemState>): DroppedWidgetGroups =
    widgetArea.release.dropWidgetGroups(items)

/**
 * Saving the grid edit: the "Widgets" groups it took from both layouts ([before] is the layout the edit started
 * from) lose their widget list and dots, and their widgets are let go, since the saved edit has no undo.
 */
internal fun HomeViewModel.releaseWidgetGroupsLeftOnSave(before: List<LauncherItemState>) =
    widgetArea.release.releaseWidgetGroupsLeftOnSave(before)

/**
 * The ids of [ids] the widget host can delete now: the ones no copy of the home holds, or none when a copy could
 * not be read. The copies are read off the main thread.
 */
suspend fun HomeViewModel.widgetIdsSafeToRelease(ids: List<Int>): List<Int> {
    val cited = withContext(gridLoadDispatcher) {
        runCatching { backupWidgetIds.widgetIdsInCopies() }.getOrNull()
    }
    return releasableWidgetIds(ids, cited)
}
