package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.NEW_FOLDER_DRAFT_ID
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.pickingWidgetFor
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.widgetsReleased
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.withNewFolderWidget
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.withWidget
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.withoutNewFolderWidget
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.withoutWidget
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/** The widgets of a folder: picked for it, taken out with an "Undo", and the ids the widget host let go. */
class FolderWidgetLogic(private val deps: GroupsAreaDeps, private val state: GroupsStateLogic) {
    private val holder get() = deps.holder

    /** Opens the widget picker for the folder [folderId]. */
    fun pickWidgetFor(folderId: String) {
        holder.updateWidgetsState { it.pickingWidgetFor(folderId) }
    }

    /**
     * Hands the widget just bound to the folder the picker was opened for (`targetWidgetFolderId`), or to the draft
     * of the folder being created. False when the picker was not opened for a folder, so the widget goes where it
     * went before.
     */
    fun takeWidgetForFolder(widgetId: Int): Boolean {
        val folderId = holder.widgetsState.value.targetWidgetFolderId ?: return false
        holder.updateWidgetsState { it.copy(targetWidgetFolderId = null) }
        if (folderId == NEW_FOLDER_DRAFT_ID) {
            holder.updateWidgetsState { it.withNewFolderWidget(widgetId) }
        } else {
            deps.saves.saveOrOfferRetry(place = "folder_add_widget", onFailed = { state.refreshFolders() }) {
                addWidgetToFolder(folderId, widgetId)
            }
        }
        return true
    }

    /** Saves [widgetId] as the last widget of the folder; a folder deleted meanwhile lets the widget go. */
    suspend fun addWidgetToFolder(folderId: String, widgetId: Int) {
        val folder = deps.folders.getFolders().find { it.id == folderId }
        if (folder == null) {
            deps.links.releaseWidgets(listOf(widgetId))
            return
        }
        deps.folders.updateFolderWidgets(folderId, folder.withWidget(widgetId).widgetIds)
        state.refreshActiveFolder(folderId)
    }

    /**
     * Takes [widgetId] out of the folder (or of the draft of a new folder) and offers "Undo", which puts the widgets
     * back as they were. The widget keeps its host id while the offer lasts, so undoing brings the same widget back;
     * after it, the id is let go.
     */
    suspend fun removeWidgetFromFolder(folderId: String, widgetId: Int) {
        if (folderId == NEW_FOLDER_DRAFT_ID) {
            holder.updateWidgetsState { it.withoutNewFolderWidget(widgetId) }
            return
        }
        val folder = deps.folders.getFolders().find { it.id == folderId } ?: return
        if (widgetId !in folder.widgetIds) return
        deps.folders.updateFolderWidgets(folderId, folder.withoutWidget(widgetId).widgetIds)
        state.refreshActiveFolder(folderId)
        deps.links.offerUndoHoldingWidgets(
            TextResource.fromResId(R.string.home_undo_widget_removed),
            listOf(widgetId)
        ) {
            deps.saves.saveOrOfferRetry(place = "folder_restore_widget", onFailed = { state.refreshFolders() }) {
                deps.folders.updateFolderWidgets(folderId, folder.widgetIds)
                state.refreshActiveFolder(folderId)
            }
        }
    }

    /** The widget host deleted [ids]. */
    fun onWidgetIdsReleased(ids: List<Int>) {
        holder.updateWidgetsState { it.widgetsReleased(ids) }
    }
}
