package dev.mnascimentos.aureole.feature.home.components.containers.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.refreshFolders
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.releaseWidgets
import dev.mnascimentos.aureole.feature.home.components.containers.model.widgetIdsOfGroups
import dev.mnascimentos.aureole.feature.home.extensions.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState

/** Erases the group [panelId] for good, with its folders; their widgets are let go too. */
fun HomeViewModel.deleteContainerInstance(panelId: String) {
    releaseWidgets(groupsState.value.widgetIdsOfGroups(listOf(panelId)))
    saveOrOfferRetry(place = "group_delete", onFailed = { refreshFolders() }) {
        containerRepository.deleteContainer(panelId)
        val updatedPanels = containerRepository.getAllContainers().associateBy { it.id }
        val updatedFolders = folderRepository.getFolders()

        updateGroupsState {
            it.copy(
                containers = updatedPanels,
                folders = updatedFolders,
                isEditContainerDialogVisible = false,
                editingContainerId = null
            )
        }
    }
}

fun HomeViewModel.removeAppFromContainer(panelId: String, packageName: String) {
    val currentContainer = groupsState.value.containers[panelId] ?: return
    val updatedItems = currentContainer.items.filterNot { it.packageName == packageName }
    val updatedAppPackages = currentContainer.appPackageNames.filterNot { it == packageName }
    val updatedContainer = currentContainer.copy(
        items = updatedItems,
        appPackageNames = updatedAppPackages
    )
    saveContainerModel(updatedContainer)
}
