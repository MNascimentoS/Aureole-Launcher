package dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.NEW_FOLDER_DRAFT_ID
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.releasingWidgets
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.widgetsReleased
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.withNewFolderWidget
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.withWidget
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.withoutWidget
import dev.mnascimentos.aureole.feature.home.extensions.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.extensions.showUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/**
 * Hands the widget just bound to the folder the picker was opened for (`targetWidgetFolderId`), or to the draft of
 * the folder being created.
 * False when the picker was not opened for a folder, so the widget goes where it went before.
 */
internal fun HomeViewModel.takeWidgetForFolder(widgetId: Int): Boolean {
    val folderId = widgetsState.value.targetWidgetFolderId ?: return false
    updateWidgetsState { it.copy(targetWidgetFolderId = null) }
    if (folderId == NEW_FOLDER_DRAFT_ID) {
        updateWidgetsState { it.withNewFolderWidget(widgetId) }
    } else {
        saveOrOfferRetry(place = "folder_add_widget", onFailed = { refreshFolders() }) {
            addWidgetToFolder(folderId, widgetId)
        }
    }
    return true
}

/** Saves [widgetId] as the last widget of the folder; a folder deleted meanwhile lets the widget go. */
internal suspend fun HomeViewModel.addWidgetToFolder(folderId: String, widgetId: Int) {
    val folder = folderRepository.getFolders().find { it.id == folderId }
    if (folder == null) {
        releaseWidgets(listOf(widgetId))
        return
    }
    folderRepository.updateFolderWidgets(folderId, folder.withWidget(widgetId).widgetIds)
    refreshActiveFolder(folderId)
}

/**
 * Takes [widgetId] out of the folder and offers "Undo", which puts the widgets back as they were. The widget keeps
 * its host id while the offer lasts, so undoing brings the same widget back; after it, the id is let go.
 */
internal suspend fun HomeViewModel.removeWidgetFromFolder(folderId: String, widgetId: Int) {
    val folder = folderRepository.getFolders().find { it.id == folderId } ?: return
    if (widgetId !in folder.widgetIds) return
    folderRepository.updateFolderWidgets(folderId, folder.withoutWidget(widgetId).widgetIds)
    refreshActiveFolder(folderId)
    showUndo(
        message = TextResource.fromResId(R.string.home_undo_widget_removed),
        onDiscard = { releaseWidgets(listOf(widgetId)) }
    ) {
        saveOrOfferRetry(place = "folder_restore_widget", onFailed = { refreshFolders() }) {
            folderRepository.updateFolderWidgets(folderId, folder.widgetIds)
            refreshActiveFolder(folderId)
        }
    }
}

/** Queues [ids] for the widget host to delete: no folder shows them anymore. */
internal fun HomeViewModel.releaseWidgets(ids: List<Int>) {
    updateWidgetsState { it.releasingWidgets(ids) }
}

/** The widget host deleted [ids]. */
fun HomeViewModel.onWidgetIdsReleased(ids: List<Int>) {
    updateWidgetsState { it.widgetsReleased(ids) }
}

/** Reloads folders and groups; the folder on screen ([folderId]) follows, without opening or closing anything. */
private suspend fun HomeViewModel.refreshActiveFolder(folderId: String) {
    val updatedFolders = folderRepository.getFolders()
    val updatedPanels = containerRepository.getAllContainers().associateBy { it.id }
    updateGroupsState { state ->
        val active = state.activeFolder
        state.copy(
            containers = updatedPanels,
            folders = updatedFolders,
            activeFolder = if (active?.id == folderId) updatedFolders.find { it.id == folderId } ?: active else active
        )
    }
}
