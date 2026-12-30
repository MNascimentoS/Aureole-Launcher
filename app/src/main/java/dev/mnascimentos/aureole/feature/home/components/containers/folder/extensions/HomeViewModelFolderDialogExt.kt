package dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.details
import dev.mnascimentos.aureole.core.data.model.withDetails
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.newFolderWidgetsTaken
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

fun HomeViewModel.setRenameFolderDialogVisible(visible: Boolean) {
    updateGroupsState { it.copy(isRenameFolderDialogVisible = visible) }
}

fun HomeViewModel.setAddAppToFolderDialogVisible(visible: Boolean) {
    updateGroupsState { it.copy(isAddAppToFolderDialogVisible = visible) }
}

/**
 * The folder sheet closed on a new folder that holds something: the folder is saved with its name, look, apps and
 * widgets, then opened. The widgets leave the draft before anything else, so the sheet closing right after does not
 * let them go.
 */
internal suspend fun HomeViewModel.createNewFolder(intent: FolderViewIntent.SubmitFolderName) {
    updateWidgetsState { it.newFolderWidgetsTaken(intent.widgetIds) }
    val targetPanelId = groupsState.value.targetPanelIdForFolder
    val newFolder = AppFolder(
        name = intent.details.name,
        panelId = targetPanelId,
        appPackageNames = intent.apps,
        widgetIds = intent.widgetIds
    ).withDetails(intent.details)

    if (targetPanelId != null) {
        containerRepository.addFolderToPanel(targetPanelId, newFolder)
    } else {
        folderRepository.addFolder(newFolder)
    }

    val updatedPanels = containerRepository.getAllContainers().associateBy { it.id }
    val updatedFolders = folderRepository.getFolders()

    updateGroupsState {
        it.copy(
            containers = updatedPanels,
            folders = updatedFolders,
            isCreateFolderDialogVisible = false,
            targetPanelIdForFolder = null,
        )
    }

    refreshFoldersAndOpen(newFolder.id)
}

/**
 * The folder sheet closed with changes: writes the name and look and the apps that changed, and offers one "Undo"
 * that puts both back.
 */
internal suspend fun HomeViewModel.saveFolder(intent: FolderViewIntent.SaveFolder) {
    val before = groupsState.value.folders.find { it.id == intent.folderId }
    val detailsChanged = before?.details() != intent.details
    val appsChanged = before?.appPackageNames != intent.apps
    if (detailsChanged) folderRepository.updateFolderDetails(intent.folderId, intent.details)
    if (appsChanged) folderRepository.updateFolderApps(intent.folderId, intent.apps)
    refreshFoldersAndOpen(intent.folderId)
    updateGroupsState { it.copy(isAddAppToFolderDialogVisible = false, isRenameFolderDialogVisible = false) }
    if (before != null && (detailsChanged || appsChanged)) {
        offerFolderUndo {
            folderRepository.updateFolderDetails(before.id, before.details())
            folderRepository.updateFolderApps(before.id, before.appPackageNames)
        }
    }
}
