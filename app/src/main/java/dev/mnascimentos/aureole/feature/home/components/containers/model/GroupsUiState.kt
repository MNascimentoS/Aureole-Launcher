package dev.mnascimentos.aureole.feature.home.components.containers.model

import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.feature.home.model.ContainerAppBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.ContainerFolderBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.FolderAppBottomSheetState

/**
 * The groups area of the home: the look of the app groups, the favorites, the folders and their dialogs, the
 * group editor and the app and folder sheets opened from a group or a folder.
 */
data class GroupsUiState(
    val isContainerEnabled: Boolean = true,
    val isContainerBackgroundEnabled: Boolean = true,
    val isContainerExpandCell: Boolean = false,
    val showContainerAddFolderButton: Boolean = true,
    val containerPosition: String = "Center",
    val showFolderLabels: Boolean = false,

    // Favorites & Folders
    val favoriteAppPackages: List<String> = emptyList(),
    val containerFavorites: Map<String, List<String>> = emptyMap(),
    val activeFavoriteContainerId: String? = null,
    val folders: List<AppFolder> = emptyList(),
    val favoriteApps: List<AppInfo> = emptyList(),
    val showFavoritePickerDialog: Boolean = false,

    // Folder dialogs
    val openedFolderId: String? = null,
    val activeFolder: AppFolder? = null,
    val activeFolderTopYPx: Float = 0f,
    val isCreateFolderDialogVisible: Boolean = false,
    val targetPanelIdForFolder: String? = null,
    val isAddAppToFolderDialogVisible: Boolean = false,
    val isRenameFolderDialogVisible: Boolean = false,

    // Group editor
    val containers: Map<String, ContainerModel> = emptyMap(),
    val editingContainerId: String? = null,
    val isEditContainerDialogVisible: Boolean = false,
    val editContainerOpenCount: Int = 0,
    /** The group being edited was just added from "Add component": closing it empty removes it. */
    val editingContainerIsNew: Boolean = false,
    /** The tips of the first group were seen: no tips and no "Start here" any more. */
    val isContainerTipsSeen: Boolean = false,
    /** Size each group has on the home, by grid item id, in memory only: the editor preview draws it so. */
    val containerSizes: Map<String, DpSize> = emptyMap(),

    // Contextual Bottom Sheets
    val activeContainerAppBottomSheet: ContainerAppBottomSheetState? = null,
    val activeContainerFolderBottomSheet: ContainerFolderBottomSheetState? = null,
    val activeFolderAppBottomSheet: FolderAppBottomSheetState? = null
)
