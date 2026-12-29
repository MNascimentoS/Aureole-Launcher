package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import dev.mnascimentos.aureole.feature.home.model.ContainerAppBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.ContainerFolderBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.FolderAppBottomSheetState
import dev.mnascimentos.aureole.feature.home.model.WidgetStackBottomSheetState

fun HomeViewModel.openContainerAppBottomSheet(app: AppInfo, panelId: String) {
    updateGroupsState { it.copy(activeContainerAppBottomSheet = ContainerAppBottomSheetState(app, panelId)) }
}

fun HomeViewModel.closeContainerAppBottomSheet() {
    updateGroupsState { it.copy(activeContainerAppBottomSheet = null) }
}

fun HomeViewModel.openContainerFolderBottomSheet(folder: AppFolder, panelId: String) {
    updateGroupsState { it.copy(activeContainerFolderBottomSheet = ContainerFolderBottomSheetState(folder, panelId)) }
}

fun HomeViewModel.closeContainerFolderBottomSheet() {
    updateGroupsState { it.copy(activeContainerFolderBottomSheet = null) }
}

fun HomeViewModel.openFolderAppBottomSheet(app: AppInfo, folder: AppFolder) {
    updateGroupsState { it.copy(activeFolderAppBottomSheet = FolderAppBottomSheetState(app, folder)) }
}

fun HomeViewModel.closeFolderAppBottomSheet() {
    updateGroupsState { it.copy(activeFolderAppBottomSheet = null) }
}

fun HomeViewModel.openWidgetStackBottomSheet(widgetId: Int?, stackId: String) {
    updateWidgetsState { it.copy(activeWidgetStackBottomSheet = WidgetStackBottomSheetState(widgetId, stackId)) }
}

fun HomeViewModel.closeWidgetStackBottomSheet() {
    updateWidgetsState { it.copy(activeWidgetStackBottomSheet = null) }
}

fun HomeViewModel.toggleWidgetStackDots(stackId: String) {
    val key = widgetDotsKey(stackId, uiState.value.isLandscape)
    val currentMap = widgetsState.value.widgetStackDots
    val currentVal = currentMap[key] ?: widgetRepository.getWidgetDotsState(key, fallbackKey = stackId)
    val newVal = !currentVal
    val updatedMap = currentMap + (key to newVal)
    updateWidgetsState { it.copy(widgetStackDots = updatedMap) }
    widgetRepository.setWidgetDotsState(key, newVal)
}

fun HomeViewModel.openEditFolderForFolder(folder: AppFolder) {
    updateGroupsState { it.copy(activeFolder = folder, isRenameFolderDialogVisible = true) }
}
