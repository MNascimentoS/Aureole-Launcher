package dev.mnascimentos.aureole.feature.home.components.overlays

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.model.ContainerAppBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.ContainerFolderBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.FolderAppBottomSheetState

/** The sheets that open over a group of the home: an app or a folder of a group, an app of a folder. */
class OverlaySheetLogic(private val holder: HomeAreasHolder) {

    /** Opens the sheet of [app] in the group [panelId]. */
    fun openContainerAppBottomSheet(app: AppInfo, panelId: String) {
        holder.updateGroupsState { it.copy(activeContainerAppBottomSheet = ContainerAppBottomSheetState(app, panelId)) }
    }

    /** Closes the sheet of an app of a group. */
    fun closeContainerAppBottomSheet() {
        holder.updateGroupsState { it.copy(activeContainerAppBottomSheet = null) }
    }

    /** Opens the sheet of [folder] in the group [panelId]. */
    fun openContainerFolderBottomSheet(folder: AppFolder, panelId: String) {
        holder.updateGroupsState {
            it.copy(activeContainerFolderBottomSheet = ContainerFolderBottomSheetState(folder, panelId))
        }
    }

    /** Closes the sheet of a folder of a group. */
    fun closeContainerFolderBottomSheet() {
        holder.updateGroupsState { it.copy(activeContainerFolderBottomSheet = null) }
    }

    /** Opens the sheet of [app] inside [folder]. */
    fun openFolderAppBottomSheet(app: AppInfo, folder: AppFolder) {
        holder.updateGroupsState { it.copy(activeFolderAppBottomSheet = FolderAppBottomSheetState(app, folder)) }
    }

    /** Closes the sheet of an app of a folder. */
    fun closeFolderAppBottomSheet() {
        holder.updateGroupsState { it.copy(activeFolderAppBottomSheet = null) }
    }

    /** Opens the rename dialog of [folder]. */
    fun openEditFolderForFolder(folder: AppFolder) {
        holder.updateGroupsState { it.copy(activeFolder = folder, isRenameFolderDialogVisible = true) }
    }
}
