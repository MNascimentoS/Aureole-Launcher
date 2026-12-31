package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.feature.home.components.containers.model.widgetIdsOfGroups
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState

/** Groups that leave the home on their own: a new one that closed empty, or one erased for good. */
class ContainerDropLogic(private val deps: GroupsAreaDeps, private val state: GroupsStateLogic) {
    private val holder get() = deps.holder

    /**
     * Takes the group [panelId] off the grid and erases it in the same save (a new group closed empty, or the Undo of
     * "added").
     */
    fun discardContainer(panelId: String) {
        deps.links.releaseWidgets(holder.groupsState.value.widgetIdsOfGroups(listOf(panelId)))
        deps.home.save(
            place = "group_discard",
            change = deps.links.takeOffGrid(panelId).copy(deletedGroups = listOf(panelId)),
            onFailed = { state.refreshContainersClosing(panelId) },
            onSaved = { state.refreshContainersClosing(panelId) }
        )
    }

    /** Erases the group [panelId] for good, with its folders; their widgets are let go too. */
    fun deleteContainerInstance(panelId: String) {
        deps.links.releaseWidgets(holder.groupsState.value.widgetIdsOfGroups(listOf(panelId)))
        deps.saves.saveOrOfferRetry(place = "group_delete", onFailed = { state.refreshFolders() }) {
            deps.containers.deleteContainer(panelId)
            val updatedPanels = deps.containers.getAllContainers().associateBy { it.id }
            val updatedFolders = deps.folders.getFolders()

            holder.updateGroupsState {
                it.copy(
                    containers = updatedPanels,
                    folders = updatedFolders,
                    isEditContainerDialogVisible = false,
                    editingContainerId = null
                )
            }
        }
    }
}
