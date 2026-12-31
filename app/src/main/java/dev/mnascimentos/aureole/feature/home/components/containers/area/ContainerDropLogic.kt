package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.hasItemOnAnyLayout
import dev.mnascimentos.aureole.feature.home.components.containers.model.DroppedContainers
import dev.mnascimentos.aureole.feature.home.components.containers.model.widgetIdsOfGroups
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.grid.extensions.containerIds

/** Groups that leave the home: erased with their folders, and what brings them back. */
class ContainerDropLogic(private val deps: GroupsAreaDeps, private val state: GroupsStateLogic) {
    private val holder get() = deps.holder

    /**
     * Erases the containers among [items] (items, folders and config) and returns what puts them back. A container
     * still on the other layout, or any removal during grid edit (which can be cancelled), is left alone. Same
     * immediate delete + snapshot undo as `dropFavoritesList`. The widgets of their folders are only listed: the
     * caller lets them go once nothing can bring the groups back.
     */
    fun dropContainers(items: List<LauncherItemState>): DroppedContainers {
        val main = holder.mainState.value
        val containers = holder.groupsState.value.containers
        val snapshots = if (main.isGridEditMode) {
            emptyList()
        } else {
            items.containerIds().filterNot { main.hasItemOnAnyLayout(it) }.mapNotNull { containers[it] }
        }
        if (snapshots.isEmpty()) return DroppedContainers()
        state.saveGroups(place = "groups_delete") {
            snapshots.forEach { deps.containers.deleteContainer(it.id) }
        }
        return DroppedContainers(widgetIds = holder.groupsState.value.widgetIdsOfGroups(snapshots.map { it.id })) {
            state.saveGroups(place = "groups_restore") {
                snapshots.forEach { deps.containers.saveContainer(it) }
            }
        }
    }

    /** Takes the group [panelId] off the grid and erases it (a new group closed empty, or the Undo of "added"). */
    fun discardContainer(panelId: String) {
        deps.links.releaseWidgets(holder.groupsState.value.widgetIdsOfGroups(listOf(panelId)))
        deps.links.deleteGridItem(panelId)
        deps.saves.saveOrOfferRetry(
            place = "group_discard",
            onFailed = { state.refreshContainersClosing(panelId) },
            onSaved = { state.refreshContainersClosing(panelId) },
        ) {
            deps.containers.deleteContainer(panelId)
        }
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
