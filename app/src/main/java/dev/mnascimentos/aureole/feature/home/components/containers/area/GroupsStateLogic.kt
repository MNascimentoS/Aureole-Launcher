package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.feature.home.components.containers.model.withEditContainerClosed
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.grid.extensions.missingContainerIds
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The groups and folders on screen: read on start and read again after each write. */
class GroupsStateLogic(private val deps: GroupsAreaDeps) {
    private val holder get() = deps.holder

    /** Reads the saved groups; a group on the grid that was never saved is created with the initial values. */
    fun loadContainers() = deps.gate.whenOpen {
        deps.scope.launch {
            val panelsMap = deps.containers.getAllContainers().associateBy { it.id }.toMutableMap()
            val state = holder.mainState.value
            (state.gridItems + state.portraitGridItems + state.landscapeGridItems)
                .missingContainerIds(panelsMap.keys)
                .forEach { id -> panelsMap[id] = ensureContainer(id) }

            holder.updateGroupsState { it.copy(containers = panelsMap) }
        }
    }

    /**
     * Makes sure the container [id] exists, with the initial values: position and expand cell come from the settings
     * (they only seed a new container), and every new container starts without a background.
     */
    suspend fun ensureContainer(id: String): ContainerModel = deps.containers.ensureContainer(
        panelId = id,
        position = deps.prefs.containerPosition,
        isExpandCell = deps.prefs.isContainerExpandCell
    )

    /** Puts a container just created in the database into the state, so it renders (empty) at once. */
    fun refreshContainerInState(model: ContainerModel) {
        holder.updateGroupsState { it.copy(containers = it.containers + (model.id to model)) }
    }

    /** Writes groups with [write]; saved or refused, the groups on screen are reloaded from the database. */
    fun saveGroups(place: String, write: suspend () -> Unit): Job = deps.saves.saveOrOfferRetry(
        place = place,
        onFailed = { refreshContainers() },
        onSaved = { refreshContainers() },
        write = write
    )

    /** Reloads groups and folders. */
    suspend fun refreshContainers() {
        val containers = deps.containers.getAllContainers().associateBy { it.id }
        val folders = deps.folders.getFolders()
        holder.updateGroupsState { it.copy(containers = containers, folders = folders) }
    }

    /** Reloads groups and folders and closes the editor of [panelId], if it is still the one open. */
    suspend fun refreshContainersClosing(panelId: String) {
        val updatedPanels = deps.containers.getAllContainers().associateBy { it.id }
        val updatedFolders = deps.folders.getFolders()
        holder.updateGroupsState {
            it.copy(containers = updatedPanels, folders = updatedFolders).withEditContainerClosed(panelId)
        }
    }

    /** Reloads folders and groups. */
    suspend fun refreshFolders() {
        val updatedFolders = deps.folders.getFolders()
        val updatedPanels = deps.containers.getAllContainers().associateBy { it.id }
        holder.updateGroupsState { it.copy(containers = updatedPanels, folders = updatedFolders) }
    }

    /** Reloads folders and groups and opens the folder [folderId] (none when it is gone). */
    suspend fun refreshFoldersAndOpen(folderId: String) {
        val updatedFolders = deps.folders.getFolders()
        val updatedPanels = deps.containers.getAllContainers().associateBy { it.id }
        val active = updatedFolders.find { it.id == folderId }
        holder.updateGroupsState {
            it.copy(
                containers = updatedPanels,
                folders = updatedFolders,
                openedFolderId = active?.id,
                activeFolder = active
            )
        }
    }

    /** Reloads folders and groups; the folder on screen ([folderId]) follows, without opening or closing anything. */
    suspend fun refreshActiveFolder(folderId: String) {
        val updatedFolders = deps.folders.getFolders()
        val updatedPanels = deps.containers.getAllContainers().associateBy { it.id }
        holder.updateGroupsState { state ->
            val active = state.activeFolder
            state.copy(
                containers = updatedPanels,
                folders = updatedFolders,
                activeFolder = if (active?.id == folderId) {
                    updatedFolders.find { it.id == folderId } ?: active
                } else {
                    active
                }
            )
        }
    }
}
