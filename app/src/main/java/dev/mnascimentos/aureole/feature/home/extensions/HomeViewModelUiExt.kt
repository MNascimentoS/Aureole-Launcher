package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.applySearchFilter
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.onFolderIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.model.AllAppsOpenSource
import dev.mnascimentos.aureole.feature.home.model.withAllAppsDrawer

// --- Settings & Side Panel Actions ---

fun HomeViewModel.toggleLeftHandedMode() {
    val newValue = !systemState.value.isLeftHandedMode
    settingsRepository.isLeftHandedMode = newValue
    updateSystemState { it.copy(isLeftHandedMode = newValue) }
}

fun HomeViewModel.toggleContainer() {
    val newValue = !groupsState.value.isContainerEnabled
    settingsRepository.isContainerEnabled = newValue
    updateGroupsState { it.copy(isContainerEnabled = newValue) }
}

fun HomeViewModel.setContainerPosition(position: String) {
    settingsRepository.containerPosition = position
    updateGroupsState { it.copy(containerPosition = position) }
}

fun HomeViewModel.toggleHomeOpensAllApps() {
    val newValue = !drawerState.value.homeButtonOpensAllApps
    settingsRepository.homeButtonOpensAllApps = newValue
    updateDrawerState { it.copy(homeButtonOpensAllApps = newValue) }
}

fun HomeViewModel.setShowSettingsDialog(show: Boolean) {
    updateUiState { it.copy(showSettingsDialog = show) }
}

/** Opens or closes the apps list; [source] says where it comes in from (the edge scrub passes EDGE). */
fun HomeViewModel.setAllAppsDrawerOpen(open: Boolean, source: AllAppsOpenSource = AllAppsOpenSource.BOTTOM) {
    if (open) {
        onFolderIntent(FolderViewIntent.CloseFolder)
    }
    val drawer = drawerState.value
    val hadFilter = drawer.appliedSearchQuery.isNotEmpty() || drawer.searchQuery.isNotEmpty()
    updateDrawerState { it.withAllAppsDrawer(open, source) }
    if (open) {
        updateDrawerState { it.copy(searchQuery = "") }
        applySearchFilter("")
    } else if (hadFilter) {
        // Closing drops the search (withAllAppsDrawer): a search still waiting must not filter again, and the list
        // and the alphabet go back to every app.
        searchJob?.cancel()
        applySearchFilter("")
    }
}

fun HomeViewModel.setShowCustomizeBottomSheet(show: Boolean) {
    updateUiState { it.copy(showCustomizeBottomSheet = show, isCustomizeLeaving = false) }
}

/** While the Customize leaves, back and the swipes are the home's again, even with its Undo on screen. */
fun HomeViewModel.setCustomizeLeaving(isLeaving: Boolean) {
    updateUiState { it.copy(isCustomizeLeaving = isLeaving && it.showCustomizeBottomSheet) }
}
