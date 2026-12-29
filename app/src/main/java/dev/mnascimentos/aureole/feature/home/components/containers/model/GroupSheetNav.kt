package dev.mnascimentos.aureole.feature.home.components.containers.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormDraft
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormMode
import dev.mnascimentos.aureole.composable.dialogs.model.initialFolderDraft
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab

/**
 * Where the group sheet is: the [tab] and, in its place, the [page] open; and while a folder is made ("New folder")
 * or edited in place, its draft (the typed name stays as typed; the group gets the resolved one), the tab of the
 * folder (Apps | Look) and whether Look shows the grid of every icon.
 */
class GroupSheetNav(initialTab: GroupTab = GroupTab.ITEMS) {
    var tab: GroupTab by mutableStateOf(initialTab)
        private set
    var page: GroupSheetPage by mutableStateOf(GroupSheetPage.Tabs)
        private set
    var folderDraft: FolderFormDraft by mutableStateOf(FolderFormDraft(name = ""))
        private set
    var folderMode: FolderFormMode by mutableStateOf(FolderFormMode.FORM)
    var folderTab: FolderSheetTab by mutableStateOf(FolderSheetTab.APPS)

    /** True while a page covers the tabs. */
    val isOnPage: Boolean
        get() = page != GroupSheetPage.Tabs

    /** True on the pages of a folder (new or edited), which share the folder's name line and tabs. */
    val isOnFolderPage: Boolean
        get() = page == GroupSheetPage.NewFolder || page is GroupSheetPage.FolderEditor

    fun selectTab(target: GroupTab) {
        tab = target
        page = GroupSheetPage.Tabs
    }

    /**
     * Opens [target]; a new folder looks closed as the group's do ([isGroupGridFolder]) and, like every new folder,
     * opens Expanded.
     */
    fun open(target: GroupSheetPage, isGroupGridFolder: Boolean = true) {
        if (target == GroupSheetPage.NewFolder) {
            startFolder(initialFolderDraft(null).copy(displayAsGrid = isGroupGridFolder))
        }
        page = target
    }

    /** Opens the folder sheet of [folder] in place of the tabs, on its apps. */
    fun openFolder(folder: AppFolder) {
        startFolder(initialFolderDraft(folder))
        page = GroupSheetPage.FolderEditor(folder.id)
    }

    fun editFolderDraft(draft: FolderFormDraft) {
        folderDraft = draft
    }

    /** Picks the folder's tab; Look always opens on its form. */
    fun selectFolderTab(target: FolderSheetTab) {
        folderTab = target
        folderMode = FolderFormMode.FORM
    }

    /**
     * Back from a page: the folder's icon grid goes back to its form, any other page to the tab it came from; true
     * when it went back, false on the tabs (the caller closes the sheet).
     */
    fun back(): Boolean {
        val current = page
        return when {
            isOnFolderPage && folderMode == FolderFormMode.ALL_ICONS -> {
                folderMode = FolderFormMode.FORM
                true
            }
            current != GroupSheetPage.Tabs -> {
                page = GroupSheetPage.Tabs
                true
            }
            else -> false
        }
    }

    private fun startFolder(draft: FolderFormDraft) {
        folderDraft = draft
        folderMode = FolderFormMode.FORM
        folderTab = FolderSheetTab.APPS
    }
}
