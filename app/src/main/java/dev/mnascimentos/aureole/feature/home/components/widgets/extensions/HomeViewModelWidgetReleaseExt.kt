package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.dropStack
import dev.mnascimentos.aureole.core.data.repository.getAllSavedWidgetIds
import dev.mnascimentos.aureole.core.data.repository.restoreStack
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.releaseWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.model.backFromUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.gridItemIdsInUse
import dev.mnascimentos.aureole.feature.home.components.widgets.model.holdingForUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.lettingGoAfterUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.orphanWidgetIds
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetGroupIds
import dev.mnascimentos.aureole.feature.home.components.widgets.model.withWidgetGroups
import dev.mnascimentos.aureole.feature.home.components.widgets.model.withoutWidgetGroups
import dev.mnascimentos.aureole.feature.home.extensions.showUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import kotlinx.coroutines.launch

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

/** The widget groups taken off the home with an item: their widget ids, and how to bring them back. */
internal class DroppedWidgetGroups(val widgetIds: List<Int>, val restore: () -> Unit)

/**
 * Erases the saved widgets and dots of the widget groups in [item] (already off the grid). A group still on a grid
 * (the other orientation, or the layout an edit goes back to) is left as it is.
 */
internal fun HomeViewModel.dropWidgetGroups(item: LauncherItemState): DroppedWidgetGroups {
    val stillOnGrid = uiState.value.gridItemIdsInUse()
    val groupIds = item.widgetGroupIds().distinct().filterNot { it in stillOnGrid }
    if (groupIds.isEmpty()) return DroppedWidgetGroups(emptyList()) {}
    val dots = groupIds.fold(emptyMap<String, Boolean>()) { all, id -> all + dotsOf(id) }
    val saved = groupIds.map { widgetRepository.dropStack(it) }
    updateWidgetsState { it.withoutWidgetGroups(groupIds) }
    return DroppedWidgetGroups(saved.flatMap { it.widgetIds }) {
        saved.forEach { widgetRepository.restoreStack(it) }
        updateWidgetsState { it.withWidgetGroups(saved, dots) }
    }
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
