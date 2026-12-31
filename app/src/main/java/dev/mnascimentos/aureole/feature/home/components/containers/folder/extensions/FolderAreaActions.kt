package dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent

// The folder actions of the home, passed on to the groups area (`FolderIntentLogic`, `FolderSheetLogic`...).

/** Runs [intent]; a write the database refuses puts the folders back to what is saved and offers "Try again". */
fun HomeViewModel.onFolderIntent(intent: FolderViewIntent) = groups.folders.onFolderIntent(intent)

fun HomeViewModel.setRenameFolderDialogVisible(visible: Boolean) =
    groups.folderSheet.setRenameFolderDialogVisible(visible)

fun HomeViewModel.setAddAppToFolderDialogVisible(visible: Boolean) =
    groups.folderSheet.setAddAppToFolderDialogVisible(visible)

/** Takes the app [packageName] out of the folder [folderId] and offers "Undo", which puts it back in its place. */
fun HomeViewModel.removeAppFromFolder(folderId: String, packageName: String) =
    groups.folderEdits.removeAppFromFolder(folderId, packageName)

/** Queues [ids] for the widget host to delete: no folder shows them anymore. */
internal fun HomeViewModel.releaseWidgets(ids: List<Int>) = widgetArea.release.releaseWidgets(ids)

/** The widget host deleted [ids]. */
fun HomeViewModel.onWidgetIdsReleased(ids: List<Int>) = groups.folderWidgets.onWidgetIdsReleased(ids)
