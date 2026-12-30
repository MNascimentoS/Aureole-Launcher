package dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchTarget
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.OpenedFolderOverlayUtils
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.NEW_FOLDER_DRAFT_ID
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.discardingNewFolderWidgets
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.pickingWidgetFor
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.telemetryKey
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.withoutNewFolderWidget
import dev.mnascimentos.aureole.feature.home.extensions.launch
import dev.mnascimentos.aureole.feature.home.extensions.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.extensions.showUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/** Runs [intent]; a write the database refuses puts the folders back to what is saved and offers "Try again". */
fun HomeViewModel.onFolderIntent(intent: FolderViewIntent) {
    saveOrOfferRetry(place = "folder_${intent.telemetryKey}", onFailed = { refreshFolders() }) {
        handleFolderIntent(intent)
    }
}

internal suspend fun HomeViewModel.handleFolderIntent(intent: FolderViewIntent) {
    when (intent) {
        is FolderViewIntent.OpenCreateFolderDialog -> {
            updateGroupsState {
                it.copy(
                    isCreateFolderDialogVisible = true,
                    targetPanelIdForFolder = intent.panelId,
                )
            }
        }
        is FolderViewIntent.SubmitFolderName -> createNewFolder(intent)
        is FolderViewIntent.OpenFolder -> openFolder(intent)
        is FolderViewIntent.CloseFolder -> closeFolder()
        is FolderViewIntent.LaunchApp -> launchAppFromFolder(intent.packageName)
        is FolderViewIntent.AddAppToFolder -> {
            val targetFolder = groupsState.value.folders.find { it.id == intent.folderId }
                ?: groupsState.value.activeFolder
            updateGroupsState {
                it.copy(
                    isAddAppToFolderDialogVisible = true,
                    activeFolder = targetFolder ?: it.activeFolder
                )
            }
        }
        is FolderViewIntent.SaveFolder -> saveFolder(intent)
        is FolderViewIntent.DeleteFolder -> removeFolderWithUndo(intent.folderId)
        is FolderViewIntent.AddWidgetToFolder -> updateWidgetsState { it.pickingWidgetFor(intent.folderId) }
        is FolderViewIntent.RemoveFolderWidget -> if (intent.folderId == NEW_FOLDER_DRAFT_ID) {
            updateWidgetsState { it.withoutNewFolderWidget(intent.widgetId) }
        } else {
            removeWidgetFromFolder(intent.folderId, intent.widgetId)
        }
    }
}

private fun HomeViewModel.openFolder(intent: FolderViewIntent.OpenFolder) {
    val active = OpenedFolderOverlayUtils.folderToOpen(groupsState.value.folders, intent.folderId)

    updateGroupsState {
        it.copy(
            openedFolderId = intent.folderId,
            activeFolder = active,
            activeFolderTopYPx = intent.topYPx
        )
    }
}

private fun HomeViewModel.closeFolder() {
    // A new folder's sheet closed empty lets the widgets picked for it go (a created one already took them).
    updateWidgetsState { it.discardingNewFolderWidgets() }
    updateGroupsState {
        it.copy(
            openedFolderId = null,
            activeFolder = null,
            isAddAppToFolderDialogVisible = false,
            isRenameFolderDialogVisible = false,
            isCreateFolderDialogVisible = false,
            targetPanelIdForFolder = null
        )
    }
}

private fun HomeViewModel.launchAppFromFolder(packageName: String) {
    val appInfo = uiState.value.apps.find { it.packageName == packageName }
    launch(
        LaunchRequest(
            target = LaunchTarget.App(packageName, appInfo?.componentName?.className),
            place = LaunchPlace.Folder,
            label = appInfo?.label?.let(TextResource::fromString)
        )
    )
    closeFolder()
}

internal suspend fun HomeViewModel.deleteFolder(folderId: String) {
    folderRepository.deleteFolder(folderId)
    refreshFolders()
    closeFolder()
}

internal suspend fun HomeViewModel.refreshFoldersAndOpen(folderId: String) {
    val updatedFolders = folderRepository.getFolders()
    val updatedPanels = containerRepository.getAllContainers().associateBy { it.id }
    val active = updatedFolders.find { it.id == folderId }
    updateGroupsState {
        it.copy(
            containers = updatedPanels,
            folders = updatedFolders,
            openedFolderId = active?.id,
            activeFolder = active
        )
    }
}

internal suspend fun HomeViewModel.refreshFolders() {
    val updatedFolders = folderRepository.getFolders()
    val updatedPanels = containerRepository.getAllContainers().associateBy { it.id }
    updateGroupsState {
        it.copy(
            containers = updatedPanels,
            folders = updatedFolders
        )
    }
}

fun HomeViewModel.removeAppFromFolder(folderId: String, packageName: String) {
    saveOrOfferRetry(place = "folder_remove_app", onFailed = { refreshFolders() }) {
        val folder = groupsState.value.folders.find { it.id == folderId } ?: return@saveOrOfferRetry
        val originalPackages = folder.appPackageNames
        val index = originalPackages.indexOf(packageName)
        val newAppPackages = originalPackages.filterNot { it == packageName }
        folderRepository.updateFolderApps(folderId, newAppPackages)
        refreshFoldersAndOpen(folderId)
        if (index < 0) return@saveOrOfferRetry
        val appName = uiState.value.apps.find { it.packageName == packageName }?.label ?: packageName
        showUndo(TextResource.fromResId(R.string.home_undo_removed_from_folder, appName)) {
            saveOrOfferRetry(place = "folder_restore_app", onFailed = { refreshFolders() }) {
                restoreFolderApp(folderId, packageName, index)
            }
        }
    }
}

private suspend fun HomeViewModel.restoreFolderApp(folderId: String, packageName: String, index: Int) {
    val current = folderRepository.getFolders().find { it.id == folderId } ?: return
    if (packageName in current.appPackageNames) return
    val restored = current.appPackageNames.toMutableList()
    restored.add(index.coerceAtMost(restored.size), packageName)
    folderRepository.updateFolderApps(folderId, restored)
    refreshFoldersAndOpen(folderId)
}
