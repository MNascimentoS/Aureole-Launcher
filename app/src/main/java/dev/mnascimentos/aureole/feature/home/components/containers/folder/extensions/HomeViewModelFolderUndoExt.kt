package dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.extensions.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.extensions.showUndo

/** Deletes the folder and offers "Undo", which puts the folder back with its apps. */
internal suspend fun HomeViewModel.removeFolderWithUndo(folderId: String) {
    val folder = groupsState.value.folders.find { it.id == folderId }
    deleteFolder(folderId)
    if (folder == null) return
    // The folder's widgets keep their host ids while "Undo" can still bring the folder back.
    showUndo(
        message = TextResource.fromResId(R.string.home_undo_folder_removed),
        onDiscard = { releaseWidgets(folder.widgetIds) }
    ) {
        saveOrOfferRetry(place = "folder_restore", onFailed = { refreshFolders() }) { restoreFolder(folder) }
    }
}

private suspend fun HomeViewModel.restoreFolder(folder: AppFolder) {
    if (folderRepository.getFolders().any { it.id == folder.id }) return
    folderRepository.addFolder(folder)
    refreshFolders()
}

/** Offers "Undo" for a folder edit; [restore] writes the previous values back and the folders are reloaded. */
internal fun HomeViewModel.offerFolderUndo(restore: suspend () -> Unit) {
    showUndo(TextResource.fromResId(R.string.undo_folder_changed)) {
        saveOrOfferRetry(place = "folder_undo", onFailed = { refreshFolders() }, onSaved = { refreshFolders() }) {
            restore()
        }
    }
}
