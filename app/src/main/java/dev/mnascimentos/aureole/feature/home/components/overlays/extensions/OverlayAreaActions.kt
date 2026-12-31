package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The sheets over the groups and widget groups of the home, passed on to `OverlaySheetLogic` and the widget area.

fun HomeViewModel.openContainerAppBottomSheet(app: AppInfo, panelId: String) =
    overlays.openContainerAppBottomSheet(app, panelId)

fun HomeViewModel.closeContainerAppBottomSheet() = overlays.closeContainerAppBottomSheet()

fun HomeViewModel.openContainerFolderBottomSheet(folder: AppFolder, panelId: String) =
    overlays.openContainerFolderBottomSheet(folder, panelId)

fun HomeViewModel.closeContainerFolderBottomSheet() = overlays.closeContainerFolderBottomSheet()

fun HomeViewModel.openFolderAppBottomSheet(app: AppInfo, folder: AppFolder) =
    overlays.openFolderAppBottomSheet(app, folder)

fun HomeViewModel.closeFolderAppBottomSheet() = overlays.closeFolderAppBottomSheet()

fun HomeViewModel.openWidgetStackBottomSheet(widgetId: Int?, stackId: String) =
    widgetArea.dialogs.openWidgetStackBottomSheet(widgetId, stackId)

fun HomeViewModel.closeWidgetStackBottomSheet() = widgetArea.dialogs.closeWidgetStackBottomSheet()

fun HomeViewModel.toggleWidgetStackDots(stackId: String) = widgetArea.dots.toggleDots(stackId)

fun HomeViewModel.openEditFolderForFolder(folder: AppFolder) = overlays.openEditFolderForFolder(folder)
