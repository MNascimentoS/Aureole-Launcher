package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.details
import dev.mnascimentos.aureole.core.data.model.withDetails
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.newFolderWidgetsTaken
import dev.mnascimentos.aureole.feature.home.extensions.offerUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/** Folders created, changed and erased, with the "Undo" that puts them back. */
class FolderEditLogic(
    private val deps: GroupsAreaDeps,
    private val state: GroupsStateLogic,
    private val sheet: FolderSheetLogic,
) {
    private val holder get() = deps.holder

    /**
     * The folder sheet closed on a new folder that holds something: the folder is saved with its name, look, apps
     * and widgets, then opened. The widgets leave the draft before anything else, so the sheet closing right after
     * does not let them go.
     */
    suspend fun createNewFolder(intent: FolderViewIntent.SubmitFolderName) {
        holder.updateWidgetsState { it.newFolderWidgetsTaken(intent.widgetIds) }
        val targetPanelId = holder.groupsState.value.targetPanelIdForFolder
        val newFolder = AppFolder(
            name = intent.details.name,
            panelId = targetPanelId,
            appPackageNames = intent.apps,
            widgetIds = intent.widgetIds
        ).withDetails(intent.details)

        if (targetPanelId != null) {
            deps.containers.addFolderToPanel(targetPanelId, newFolder)
        } else {
            deps.folders.addFolder(newFolder)
        }

        val updatedPanels = deps.containers.getAllContainers().associateBy { it.id }
        val updatedFolders = deps.folders.getFolders()

        holder.updateGroupsState {
            it.copy(
                containers = updatedPanels,
                folders = updatedFolders,
                isCreateFolderDialogVisible = false,
                targetPanelIdForFolder = null,
            )
        }

        state.refreshFoldersAndOpen(newFolder.id)
    }

    /**
     * The folder sheet closed with changes: writes the name and look and the apps that changed, and offers one
     * "Undo" that puts both back.
     */
    suspend fun saveFolder(intent: FolderViewIntent.SaveFolder) {
        val before = holder.groupsState.value.folders.find { it.id == intent.folderId }
        val detailsChanged = before?.details() != intent.details
        val appsChanged = before?.appPackageNames != intent.apps
        if (detailsChanged) deps.folders.updateFolderDetails(intent.folderId, intent.details)
        if (appsChanged) deps.folders.updateFolderApps(intent.folderId, intent.apps)
        state.refreshFoldersAndOpen(intent.folderId)
        holder.updateGroupsState { it.copy(isAddAppToFolderDialogVisible = false, isRenameFolderDialogVisible = false) }
        if (before != null && (detailsChanged || appsChanged)) {
            offerFolderUndo {
                deps.folders.updateFolderDetails(before.id, before.details())
                deps.folders.updateFolderApps(before.id, before.appPackageNames)
            }
        }
    }

    /** Takes the app [packageName] out of the folder [folderId] and offers "Undo", which puts it back in its place. */
    fun removeAppFromFolder(folderId: String, packageName: String) {
        deps.saves.saveOrOfferRetry(place = "folder_remove_app", onFailed = { state.refreshFolders() }) {
            val folder = holder.groupsState.value.folders.find { it.id == folderId } ?: return@saveOrOfferRetry
            val originalPackages = folder.appPackageNames
            val index = originalPackages.indexOf(packageName)
            deps.folders.updateFolderApps(folderId, originalPackages.filterNot { it == packageName })
            state.refreshFoldersAndOpen(folderId)
            if (index < 0) return@saveOrOfferRetry
            val appName = holder.mainState.value.apps.find { it.packageName == packageName }?.label ?: packageName
            deps.undo.offerUndo(TextResource.fromResId(R.string.home_undo_removed_from_folder, appName)) {
                deps.saves.saveOrOfferRetry(place = "folder_restore_app", onFailed = { state.refreshFolders() }) {
                    restoreFolderApp(folderId, packageName, index)
                }
            }
        }
    }

    /** Deletes the folder and offers "Undo", which puts the folder back with its apps. */
    suspend fun removeFolderWithUndo(folderId: String) {
        val folder = holder.groupsState.value.folders.find { it.id == folderId }
        sheet.deleteFolder(folderId)
        if (folder == null) return
        // The folder's widgets keep their host ids while "Undo" can still bring the folder back.
        deps.undo.offerUndo(
            TextResource.fromResId(R.string.home_undo_folder_removed),
            onDiscard = { deps.links.releaseWidgets(folder.widgetIds) }
        ) {
            deps.saves.saveOrOfferRetry(place = "folder_restore", onFailed = { state.refreshFolders() }) {
                restoreFolder(folder)
            }
        }
    }

    private suspend fun restoreFolderApp(folderId: String, packageName: String, index: Int) {
        val current = deps.folders.getFolders().find { it.id == folderId } ?: return
        if (packageName in current.appPackageNames) return
        val restored = current.appPackageNames.toMutableList()
        restored.add(index.coerceAtMost(restored.size), packageName)
        deps.folders.updateFolderApps(folderId, restored)
        state.refreshFoldersAndOpen(folderId)
    }

    private suspend fun restoreFolder(folder: AppFolder) {
        if (deps.folders.getFolders().any { it.id == folder.id }) return
        deps.folders.addFolder(folder)
        state.refreshFolders()
    }

    /** Offers "Undo" for a folder edit; [restore] writes the previous values back and the folders are reloaded. */
    private fun offerFolderUndo(restore: suspend () -> Unit) {
        deps.undo.offerUndo(TextResource.fromResId(R.string.undo_folder_changed)) {
            deps.saves.saveOrOfferRetry(
                place = "folder_undo",
                onFailed = { state.refreshFolders() },
                onSaved = { state.refreshFolders() },
            ) {
                restore()
            }
        }
    }
}
