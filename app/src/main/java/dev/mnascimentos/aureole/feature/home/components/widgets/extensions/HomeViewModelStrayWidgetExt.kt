package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import androidx.core.content.edit
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.model.StrayWidgetsInput
import dev.mnascimentos.aureole.feature.home.components.widgets.model.strayWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetIdsInStacks
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

/** The clean-up runs once per process, whatever view model or screen asks first. */
private val isStrayCleanupClaimed = AtomicBoolean(false)

/**
 * Lets go, once per launch, of the widgets the host holds that nothing uses, and erases the saved lists and dots of
 * groups no layout has anymore. It waits for the layouts and the folders to be read, and for no undo offer or grid
 * edit to be open (what they hold could come back). [readHostIds] gives the ids of the widget host, which lives in
 * the screen. Returns the ids the host should delete: none when a read failed, a restore is pending or a copy of
 * the home could not be read.
 */
suspend fun HomeViewModel.releaseStrayWidgets(readHostIds: () -> List<Int>): List<Int> {
    if (!isStrayCleanupClaimed.compareAndSet(false, true)) return emptyList()
    homeReads.first { it.isDone }
    val (cited, isRestorePending) = withContext(gridLoadDispatcher) {
        runCatching { backupWidgetIds.widgetIdsInCopies() }.getOrNull() to
            runCatching { backupWidgetIds.isRestorePending() }.getOrDefault(true)
    }
    uiState.first { !it.isGridEditMode && it.undoSnackbar?.hasAction != true }
    // From here on nothing suspends: what is read and what is erased are the same moment of the home.
    val state = uiState.value
    val widgets = widgetsState.value
    val groups = groupsState.value
    val stray = StrayWidgetsInput(
        reads = homeReads.value,
        isRestorePending = isRestorePending,
        cited = cited,
        hostIds = readHostIds(),
        widgetPrefs = widgetRepository.prefs.all,
        layouts = state.portraitGridItems + state.landscapeGridItems + state.gridItems,
        otherUses = widgets.widgetIdsInStacks() + widgets.newFolderWidgetIds + widgets.widgetIdsToRelease +
            widgets.widgetIdsAwaitingUndo +
            listOfNotNull(widgets.pendingWidgetId.takeIf { it != -1 }) +
            (groups.folders + listOfNotNull(groups.activeFolder)).flatMap { it.widgetIds }
    ).strayWidgets()
    if (stray.groupKeys.isNotEmpty()) {
        widgetRepository.prefs.edit { stray.groupKeys.forEach(::remove) }
    }
    return stray.widgetIds
}
