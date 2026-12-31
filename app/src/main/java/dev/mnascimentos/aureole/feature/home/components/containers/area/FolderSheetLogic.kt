package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.feature.home.components.containers.folder.OpenedFolderOverlayUtils
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.discardingNewFolderWidgets
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/** The folder sheet and its dialogs: open, close and the folder erased from it. */
class FolderSheetLogic(private val deps: GroupsAreaDeps, private val state: GroupsStateLogic) {
    private val holder get() = deps.holder

    fun setRenameFolderDialogVisible(visible: Boolean) {
        holder.updateGroupsState { it.copy(isRenameFolderDialogVisible = visible) }
    }

    fun setAddAppToFolderDialogVisible(visible: Boolean) {
        holder.updateGroupsState { it.copy(isAddAppToFolderDialogVisible = visible) }
    }

    /** Opens the sheet of a new folder, inside the group [panelId] or on its own. */
    fun openCreateFolderDialog(panelId: String?) {
        holder.updateGroupsState { it.copy(isCreateFolderDialogVisible = true, targetPanelIdForFolder = panelId) }
    }

    /** Opens the app picker of the folder [folderId] (or of the folder open). */
    fun openAddAppToFolder(folderId: String?) {
        val groups = holder.groupsState.value
        val targetFolder = groups.folders.find { it.id == folderId } ?: groups.activeFolder
        holder.updateGroupsState {
            it.copy(isAddAppToFolderDialogVisible = true, activeFolder = targetFolder ?: it.activeFolder)
        }
    }

    /** Opens the folder of [intent] where it was tapped. */
    fun openFolder(intent: FolderViewIntent.OpenFolder) {
        val active = OpenedFolderOverlayUtils.folderToOpen(holder.groupsState.value.folders, intent.folderId)
        holder.updateGroupsState {
            it.copy(openedFolderId = intent.folderId, activeFolder = active, activeFolderTopYPx = intent.topYPx)
        }
    }

    /** Closes the folder and its dialogs. */
    fun closeFolder() {
        // A new folder's sheet closed empty lets the widgets picked for it go (a created one already took them).
        holder.updateWidgetsState { it.discardingNewFolderWidgets() }
        holder.updateGroupsState {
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

    /** Erases the folder [folderId] and closes its sheet. */
    suspend fun deleteFolder(folderId: String) {
        deps.folders.deleteFolder(folderId)
        state.refreshFolders()
        closeFolder()
    }
}
