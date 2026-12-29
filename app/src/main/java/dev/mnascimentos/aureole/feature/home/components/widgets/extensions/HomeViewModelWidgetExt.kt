package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.consumeLegacyWidgetDotsOff
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.takeWidgetForFolder
import dev.mnascimentos.aureole.feature.home.components.widgets.model.getWidgetIdsForStack
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

fun HomeViewModel.loadWidgetSettings() {
    migrateSingleWidgetsOnce()
    val topIds = widgetRepository.getWidgetIdsForStack("top_widgets")
    val savedHeight = widgetRepository.getSavedWidgetRowHeight()

    val widgetMap = mutableMapOf<String, List<Int>>()
    widgetMap["top_widgets"] = topIds

    val allItems = uiState.value.portraitGridItems + uiState.value.landscapeGridItems
    fun processItem(item: LauncherItemState) {
        if (item.safeType == LauncherItemType.WIDGET_LIST) {
            val stackId = item.safeId
            widgetMap[stackId] = widgetRepository.getWidgetIdsForStack(stackId)
        }
        item.safeChildren.forEach { child -> processItem(child) }
    }
    allItems.forEach { item -> processItem(item) }

    // The old global switch is gone: when it was off, every existing group keeps its dots off (once).
    if (settingsRepository.consumeLegacyWidgetDotsOff()) widgetRepository.turnDotsOff(widgetMap.keys)
    val dotsMap = mutableMapOf<String, Boolean>()
    widgetMap.keys.forEach { stackId -> putDots(dotsMap, stackId) }

    updateWidgetsState {
        it.copy(
            topWidgetIds = topIds,
            widgetStacks = widgetMap,
            widgetRowHeight = savedHeight.dp,
            widgetStackDots = dotsMap
        )
    }
}

fun HomeViewModel.setWidgetRowHeight(height: Dp) {
    updateWidgetsState { it.copy(widgetRowHeight = height) }
    widgetRepository.saveWidgetRowHeight(height.value)
}

fun HomeViewModel.setPendingWidgetId(id: Int) {
    updateWidgetsState { it.copy(pendingWidgetId = id) }
}

fun HomeViewModel.setTargetWidgetStackId(stackId: String?) {
    updateWidgetsState { it.copy(targetWidgetStackId = stackId) }
}

internal fun HomeViewModel.resolveTargetStackId(targetStackId: String?): String {
    return targetStackId
        ?: widgetsState.value.targetWidgetStackId
        ?: widgetsState.value.activeWidgetStackBottomSheet?.stackId
        ?: uiState.value.editingGridItem?.id
        ?: "top_widgets"
}

/**
 * Adds the bound widget [widgetId]: to the folder the picker was opened for, if any; to a new "Widgets" group when
 * the picker was opened for one ([startAddingWidgetGroup]); otherwise to the group it was opened from
 * ([targetStackId] or the one being edited).
 */
fun HomeViewModel.addWidgetId(
    widgetId: Int,
    targetStackId: String? = null
) {
    if (takeWidgetForFolder(widgetId)) {
        updateWidgetsState { it.copy(isAddingWidgetGroup = false) }
        return
    }
    val isNewGroup = widgetsState.value.isAddingWidgetGroup &&
        (targetStackId ?: widgetsState.value.targetWidgetStackId) == null
    if (isNewGroup) addWidgetGroup(widgetId) else addWidgetToStack(widgetId, targetStackId)
    updateWidgetsState { it.copy(isAddingWidgetGroup = false) }
}

private fun HomeViewModel.addWidgetToStack(
    widgetId: Int,
    targetStackId: String?
) {
    val stackId = resolveTargetStackId(targetStackId)
    val currentMap = widgetsState.value.widgetStacks
    val currentList = currentMap[stackId] ?: widgetsState.value.getWidgetIdsForStack(stackId)
    if (!currentList.contains(widgetId)) {
        val newList = currentList + widgetId
        val updatedMap = currentMap + (stackId to newList)
        updateWidgetsState {
            it.copy(
                widgetStacks = updatedMap,
                topWidgetIds = if (stackId == "top_widgets") newList else it.topWidgetIds,
                targetWidgetStackId = null
            )
        }
        widgetRepository.saveWidgetIdsForStack(stackId, newList)
        applyDotsRule(stackId, before = currentList.size, after = newList.size)
    }
}

fun HomeViewModel.removeWidgetId(
    widgetId: Int,
    targetStackId: String? = null
) {
    val stackId = resolveTargetStackId(targetStackId)
    val currentMap = widgetsState.value.widgetStacks
    val currentList = currentMap[stackId] ?: widgetsState.value.getWidgetIdsForStack(stackId)
    val newList = currentList - widgetId
    val updatedMap = currentMap + (stackId to newList)
    updateWidgetsState {
        it.copy(
            widgetStacks = updatedMap,
            topWidgetIds = if (stackId == "top_widgets") newList else it.topWidgetIds
        )
    }
    widgetRepository.saveWidgetIdsForStack(stackId, newList)
    applyDotsRule(stackId, before = currentList.size, after = newList.size)
}

fun HomeViewModel.reorderWidgets(
    newWidgetIds: List<Int>,
    targetStackId: String? = null
) {
    val stackId = resolveTargetStackId(targetStackId)
    val currentMap = widgetsState.value.widgetStacks
    val updatedMap = currentMap + (stackId to newWidgetIds)
    updateWidgetsState {
        it.copy(
            widgetStacks = updatedMap,
            topWidgetIds = if (stackId == "top_widgets") newWidgetIds else it.topWidgetIds
        )
    }
    widgetRepository.saveWidgetIdsForStack(stackId, newWidgetIds)
}
