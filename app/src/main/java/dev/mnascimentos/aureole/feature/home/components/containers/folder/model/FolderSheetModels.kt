package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import androidx.annotation.StringRes
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormMode
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.FolderDetails
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** The two tabs of the folder sheet: what is in the folder (widgets and apps) and how it looks. */
enum class FolderSheetTab(@param:StringRes val labelRes: Int) {
    APPS(R.string.home_folder_tab_apps),
    LOOK(R.string.home_folder_tab_look)
}

/**
 * Id the widget picker is opened for while a folder is still being created: the widget picked goes to the draft of
 * the new folder (`MainUiState.newFolderWidgetIds`), not to a saved folder.
 */
const val NEW_FOLDER_DRAFT_ID = "new_folder_draft"

/**
 * What the folder sheet opens with. [folder] null creates a folder ("Create" at the foot); a folder edits it
 * (closing saves). [widgetRow] is the "Add widget" row of the Apps tab; null hides it (a folder outside a group).
 */
data class FolderSheetParams(
    val allApps: List<AppInfo>,
    val folder: AppFolder? = null,
    val initialTab: FolderSheetTab = FolderSheetTab.APPS,
    val widgetRow: FolderWidgetRowParams? = null,
    val isLeftHanded: Boolean = false,
    /** The Look tab opens on the form or straight on the grid of every icon (screenshots). */
    val initialMode: FolderFormMode = FolderFormMode.FORM,
    /** The tray of the chosen apps starts open ("Edit folder items"); otherwise it starts as the pill. */
    val isTrayInitiallyOpen: Boolean = false,
    /** The Apps tab opens with this search done (screenshots); empty when the sheet opens. */
    val initialSearch: String = "",
    /** A new folder opens as its group asks; expanded when the group says nothing. */
    val newFolderOpensExpanded: Boolean = true
)

/**
 * What the folder sheet does. [onSave] gets the name and look and the apps, in order: on "Create" for a new folder,
 * on closing with changes for a saved one. [onDelete] adds "Delete folder" at the end of the Look tab (editing only).
 */
data class FolderSheetActions(
    val onDismiss: () -> Unit,
    val onSave: (FolderDetails, List<String>) -> Unit,
    val onDelete: (() -> Unit)? = null
)

/**
 * The tab the sheet opens on from the folder's menus: "Edit folder" (name and look) opens on Look, "Edit folder
 * items" and every other way in on Apps.
 */
fun folderSheetTabFor(isEditingLook: Boolean, isEditingItems: Boolean): FolderSheetTab =
    if (isEditingLook && !isEditingItems) FolderSheetTab.LOOK else FolderSheetTab.APPS

/** How a folder made now opens: as its group asks for grid folders, expanded outside a group or for an unknown one. */
fun MainUiState.newFolderOpensExpanded(): Boolean =
    targetPanelIdForFolder?.let { containers[it]?.isGridFolderEnabled } ?: true
