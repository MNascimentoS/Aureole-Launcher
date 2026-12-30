package dev.mnascimentos.aureole.feature.home.components.containers.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.model.withEditContainerClosed
import dev.mnascimentos.aureole.feature.home.extensions.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState

/** Writes groups with [write]; saved or refused, the groups on screen are reloaded from the database. */
internal fun HomeViewModel.saveGroups(place: String, write: suspend () -> Unit) =
    saveOrOfferRetry(
        place = place,
        onFailed = { refreshContainers() },
        onSaved = { refreshContainers() },
        write = write
    )

internal suspend fun HomeViewModel.refreshContainers() {
    val containers = containerRepository.getAllContainers().associateBy { it.id }
    val folders = folderRepository.getFolders()
    updateGroupsState { it.copy(containers = containers, folders = folders) }
}

internal suspend fun HomeViewModel.refreshContainersClosing(panelId: String) {
    val updatedPanels = containerRepository.getAllContainers().associateBy { it.id }
    val updatedFolders = folderRepository.getFolders()
    updateGroupsState {
        it.copy(containers = updatedPanels, folders = updatedFolders).withEditContainerClosed(panelId)
    }
}
