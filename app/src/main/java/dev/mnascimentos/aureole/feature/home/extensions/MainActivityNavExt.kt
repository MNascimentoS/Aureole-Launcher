package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.onSearchQueryChanged
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.closeEditContainerDialog
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.onFolderIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.setShowFavoritePicker
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.onOnboardingBack
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.closeWidgetStackBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.dismissReleaseNotes
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.closeWidgetPopup
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.setShowWidgetPicker
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.grid.extensions.closeEditGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.saveGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.extensions.setShowAddContainerDialog
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.isHomeOverlayActive

fun handleBackNavigation(areas: HomeAreas, viewModel: HomeViewModel) {
    // Editors opened from the checklist sit above it, so they close first.
    if (!areas.isHomeOverlayActive && viewModel.onOnboardingBack()) return
    handleHomeBackNavigation(areas, viewModel)
}

private fun handleHomeBackNavigation(areas: HomeAreas, viewModel: HomeViewModel) {
    val uiState = areas.main
    val widgets = areas.widgets
    val groups = areas.groups
    if (areas.system.showReleaseNotesBottomSheet) {
        viewModel.dismissReleaseNotes()
    } else if (widgets.showWidgetPicker) {
        viewModel.setShowWidgetPicker(show = false)
    } else if (handleWidgetBackNavigation(widgets, viewModel)) {
        return
    } else if (handleFolderBackNavigation(groups, viewModel)) {
        return
    } else if (areas.drawer.isAllAppsDrawerOpen) {
        viewModel.setAllAppsDrawerOpen(open = false)
    } else if (areas.drawer.searchQuery.isNotEmpty()) {
        viewModel.onSearchQueryChanged("")
    } else if (widgets.activeWidgetStackBottomSheet != null) {
        viewModel.closeWidgetStackBottomSheet()
    } else if (groups.showFavoritePickerDialog) {
        viewModel.setShowFavoritePicker(show = false)
    } else if (uiState.showAddContainerDialog) {
        viewModel.setShowAddContainerDialog(false)
    } else if (uiState.editingGridItem != null) {
        viewModel.closeEditGridItem()
    } else if (groups.isEditContainerDialogVisible) {
        viewModel.closeEditContainerDialog()
    } else if (uiState.isGridEditMode) {
        viewModel.saveGridEditMode()
    }
}

private fun handleFolderBackNavigation(groups: GroupsUiState, viewModel: HomeViewModel): Boolean {
    val isFolderActive = groups.isCreateFolderDialogVisible ||
        groups.isAddAppToFolderDialogVisible ||
        groups.isRenameFolderDialogVisible ||
        groups.activeFolder != null
    if (isFolderActive) {
        viewModel.onFolderIntent(FolderViewIntent.CloseFolder)
        return true
    }
    return false
}

private fun handleWidgetBackNavigation(widgets: WidgetsUiState, viewModel: HomeViewModel): Boolean {
    if (widgets.showWidgetPopup || widgets.showWidgetResizeDialog) {
        viewModel.closeWidgetPopup()
        return true
    }
    return false
}
