package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.repository.HomeGroupsRead
import dev.mnascimentos.aureole.core.data.repository.withoutItems
import dev.mnascimentos.aureole.feature.home.components.containers.model.withEditContainerClosed
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.grid.extensions.containerIds
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.Job

/** The groups and folders on screen: read on start and read again after each write. */
class GroupsStateLogic(private val deps: GroupsAreaDeps) {
    private val holder get() = deps.holder

    /**
     * Reads the saved groups, after every save already asked for. A group of the default layout is created with it; one
     * on a saved layout with nothing saved for it leaves the grid, and what is left over from older versions is erased.
     */
    fun loadContainers() = deps.gate.whenOpen {
        var read: HomeGroupsRead? = null
        deps.saves.saveOrOfferRetry(place = "groups_load", onSaved = { read?.let(::show) }) {
            read = deps.home.readGroups(shown = holder.mainState.value.everyLayout().containerIds().toSet())
        }
    }

    private fun show(read: HomeGroupsRead) {
        val erasedIds = read.erased.map { it.id }.toSet()
        holder.updateAreas { areas ->
            areas.copy(
                main = areas.main.withoutGroups(read.withoutContent),
                groups = areas.groups.copy(
                    containers = read.groups.associateBy { it.id },
                    folders = areas.groups.folders.filterNot { it.panelId in erasedIds }
                )
            )
        }
        val widgetIds = read.erased.flatMap { it.folders }.flatMap { it.widgetIds }
        if (widgetIds.isNotEmpty()) deps.links.releaseWidgets(widgetIds)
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

/** The items of every layout in memory, with the ones an edit goes back to. */
private fun MainUiState.everyLayout() = listOfNotNull(
    gridItems,
    portraitGridItems,
    landscapeGridItems,
    cachedGridItems,
    cachedPortraitGridItems,
    cachedLandscapeGridItems
).flatten()

/** The layouts without the groups [ids], which free their space. */
private fun MainUiState.withoutGroups(ids: Set<String>): MainUiState = if (ids.isEmpty()) {
    this
} else {
    copy(
        gridItems = gridItems.withoutItems(ids),
        portraitGridItems = portraitGridItems.withoutItems(ids),
        landscapeGridItems = landscapeGridItems.withoutItems(ids),
        cachedGridItems = cachedGridItems?.withoutItems(ids),
        cachedPortraitGridItems = cachedPortraitGridItems?.withoutItems(ids),
        cachedLandscapeGridItems = cachedLandscapeGridItems?.withoutItems(ids)
    )
}
