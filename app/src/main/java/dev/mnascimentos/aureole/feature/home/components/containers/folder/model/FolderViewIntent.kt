package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import dev.mnascimentos.aureole.core.data.model.FolderDetails

sealed interface FolderViewIntent {
    data class OpenCreateFolderDialog(val panelId: String? = null) : FolderViewIntent

    /**
     * The folder sheet of a new folder closed holding something: the folder with its name and look, [apps] in order
     * and [widgetIds] picked.
     */
    data class SubmitFolderName(
        val details: FolderDetails,
        val apps: List<String> = emptyList(),
        val widgetIds: List<Int> = emptyList()
    ) : FolderViewIntent
    data class OpenFolder(val folderId: String, val topYPx: Float = 0f) : FolderViewIntent
    object CloseFolder : FolderViewIntent
    data class LaunchApp(val packageName: String) : FolderViewIntent
    data class AddAppToFolder(val folderId: String) : FolderViewIntent

    /** The folder sheet closed with changes: the name and look and the apps, in order, with one "Undo". */
    data class SaveFolder(
        val folderId: String,
        val details: FolderDetails,
        val apps: List<String>
    ) : FolderViewIntent
    data class DeleteFolder(val folderId: String) : FolderViewIntent

    /**
     * Opens the widget picker over the folder sheet; the widget picked goes into the folder, or into the draft of
     * the folder being created when [folderId] is [NEW_FOLDER_DRAFT_ID].
     */
    data class AddWidgetToFolder(val folderId: String) : FolderViewIntent

    /** Takes the widget [widgetId] out of the folder, with "Undo"; its host id goes when the offer ends. */
    data class RemoveFolderWidget(val folderId: String, val widgetId: Int) : FolderViewIntent
}
