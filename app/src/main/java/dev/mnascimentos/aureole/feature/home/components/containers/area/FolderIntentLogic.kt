package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchTarget
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.telemetryKey

/** What the folder views ask ([FolderViewIntent]), passed to the part of the folders that does it. */
class FolderIntentLogic(
    private val deps: GroupsAreaDeps,
    private val state: GroupsStateLogic,
    private val sheet: FolderSheetLogic,
    private val edits: FolderEditLogic,
    private val widgets: FolderWidgetLogic,
) {
    /** Runs [intent]; a write the database refuses puts the folders back to what is saved and offers "Try again". */
    fun onFolderIntent(intent: FolderViewIntent) {
        deps.saves.saveOrOfferRetry(place = "folder_${intent.telemetryKey}", onFailed = { state.refreshFolders() }) {
            handleFolderIntent(intent)
        }
    }

    /** Runs [intent] now. */
    suspend fun handleFolderIntent(intent: FolderViewIntent) {
        when (intent) {
            is FolderViewIntent.OpenCreateFolderDialog -> sheet.openCreateFolderDialog(intent.panelId)
            is FolderViewIntent.SubmitFolderName -> edits.createNewFolder(intent)
            is FolderViewIntent.OpenFolder -> sheet.openFolder(intent)
            is FolderViewIntent.CloseFolder -> sheet.closeFolder()
            is FolderViewIntent.LaunchApp -> launchAppFromFolder(intent.packageName)
            is FolderViewIntent.AddAppToFolder -> sheet.openAddAppToFolder(intent.folderId)
            is FolderViewIntent.SaveFolder -> edits.saveFolder(intent)
            is FolderViewIntent.DeleteFolder -> edits.removeFolderWithUndo(intent.folderId)
            is FolderViewIntent.AddWidgetToFolder -> widgets.pickWidgetFor(intent.folderId)
            is FolderViewIntent.RemoveFolderWidget -> widgets.removeWidgetFromFolder(intent.folderId, intent.widgetId)
        }
    }

    private fun launchAppFromFolder(packageName: String) {
        val appInfo = deps.holder.mainState.value.apps.find { it.packageName == packageName }
        deps.links.launch(
            LaunchRequest(
                target = LaunchTarget.App(packageName, appInfo?.componentName?.className),
                place = LaunchPlace.Folder,
                label = appInfo?.label?.let(TextResource::fromString)
            )
        )
        sheet.closeFolder()
    }
}
