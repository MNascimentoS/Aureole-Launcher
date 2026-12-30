package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.dropStack
import dev.mnascimentos.aureole.core.data.repository.getAllSavedWidgetIds
import dev.mnascimentos.aureole.core.data.repository.restoreStack
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.hasItemOnAnyLayout
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.releaseWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.model.DroppedWidgetGroups
import dev.mnascimentos.aureole.feature.home.components.widgets.model.backFromUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.gridItemIdsInUse
import dev.mnascimentos.aureole.feature.home.components.widgets.model.holdingForUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.lettingGoAfterUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.orphanWidgetIds
import dev.mnascimentos.aureole.feature.home.components.widgets.model.releasableWidgetIds
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetGroupIds
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetGroupsLeft
import dev.mnascimentos.aureole.feature.home.components.widgets.model.withWidgetGroups
import dev.mnascimentos.aureole.feature.home.components.widgets.model.withoutWidgetGroups
import dev.mnascimentos.aureole.feature.home.extensions.showUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Offers [undo] with [message] while [widgetIds] keep their host ids. Once the offer is gone (it expires or another
 * one replaces it), the ids no widget group shows are let go; undoing keeps them.
 */
internal fun HomeViewModel.showUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit) {
    updateWidgetsState { it.holdingForUndo(widgetIds) }
    showUndo(message, onDiscard = { updateWidgetsState { it.lettingGoAfterUndo(widgetIds) } }) {
        updateWidgetsState { it.backFromUndo(widgetIds) }
        undo()
    }
}

/**
 * Erases the "Widgets" groups among [items] (their widget list and dots) and returns what puts them back. A group
 * still on a grid (the other layout, or the layout an edit goes back to), or any removal during the grid edit
 * (which can be cancelled), is left alone. The widgets are only listed: the caller lets them go once nothing can
 * bring the groups back.
 */
internal fun HomeViewModel.dropWidgetGroups(items: List<LauncherItemState>): DroppedWidgetGroups {
    val state = uiState.value
    if (state.isGridEditMode) return DroppedWidgetGroups()
    val stillOnGrid = state.gridItemIdsInUse()
    return eraseWidgetGroups(
        items.widgetGroupIds().filterNot { state.hasItemOnAnyLayout(it) || it in stillOnGrid }
    )
}

/**
 * Saving the grid edit: the "Widgets" groups it took from both layouts ([before] is the layout the edit started
 * from) lose their widget list and dots, and their widgets are let go, since the saved edit has no undo.
 */
internal fun HomeViewModel.releaseWidgetGroupsLeftOnSave(before: List<LauncherItemState>) {
    val state = uiState.value
    val left = widgetGroupsLeft(before, state.portraitGridItems + state.landscapeGridItems)
    releaseWidgets(eraseWidgetGroups(left).widgetIds)
}

/**
 * Lets go of the host ids nothing uses: no saved group, no folder, not the widget being added and not waiting for
 * an "Undo". Clears what earlier versions left behind when a widget or a group was removed.
 */
internal fun HomeViewModel.releaseOrphanWidgetIds() {
    // Read first: an id allocated after this is never in the list.
    val hostIds = hostWidgetIds()
    if (hostIds.isEmpty()) return
    viewModelScope.launch {
        val inFolders = folderRepository.getFolders().flatMap { it.widgetIds }
        val inUse = widgetRepository.getAllSavedWidgetIds() + inFolders
        releaseWidgets(orphanWidgetIds(hostIds, inUse, widgetsState.value))
    }
}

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

private fun HomeViewModel.eraseWidgetGroups(groupIds: List<String>): DroppedWidgetGroups {
    if (groupIds.isEmpty()) return DroppedWidgetGroups()
    val shown = groupIds.flatMap { widgetsState.value.widgetStacks[it].orEmpty() }
    val dots = groupIds.fold(emptyMap<String, Boolean>()) { all, id -> all + dotsOf(id) }
    val saved = groupIds.map { widgetRepository.dropStack(it) }
    updateWidgetsState { it.withoutWidgetGroups(groupIds) }
    return DroppedWidgetGroups(widgetIds = (saved.flatMap { it.widgetIds } + shown).distinct()) {
        saved.forEach { widgetRepository.restoreStack(it) }
        updateWidgetsState { it.withWidgetGroups(saved, dots) }
    }
}
