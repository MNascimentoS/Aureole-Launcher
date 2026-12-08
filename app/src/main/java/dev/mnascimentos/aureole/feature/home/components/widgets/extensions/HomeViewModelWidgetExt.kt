package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.areSingleWidgetsMigrated
import dev.mnascimentos.aureole.core.data.repository.consumeLegacyWidgetDotsOff
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.model.migrateSingleWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.grid.extensions.addGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.getGridRepository
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.getWidgetIdsForStack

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

    updateUiState {
        it.copy(
            topWidgetIds = topIds,
            widgetStacks = widgetMap,
            widgetRowHeight = savedHeight.dp,
            widgetStackDots = dotsMap,
            widgetFits = readWidgetFits(widgetMap.values.flatten())
        )
    }
}

fun HomeViewModel.setWidgetRowHeight(height: Dp) {
    updateUiState { it.copy(widgetRowHeight = height) }
    widgetRepository.saveWidgetRowHeight(height.value)
}

fun HomeViewModel.setPendingWidgetId(id: Int) {
    updateUiState { it.copy(pendingWidgetId = id) }
}

/**
 * Opens the widget picker to start a new "Widgets" group: the widget picked becomes the group (widgets-refactor
 * RF-02, D-03 A). Closing the picker, or the bind or configure screen, adds nothing.
 */
fun HomeViewModel.startAddingWidgetGroup() {
    updateUiState { it.copy(isAddingWidgetGroup = true, targetWidgetStackId = null, showWidgetPicker = true) }
}

/** Drops a new group that was waiting for its widget: the picker, bind or configure screen was closed. */
fun HomeViewModel.cancelAddingWidgetGroup() {
    updateUiState { it.copy(isAddingWidgetGroup = false, targetParentContainerId = null) }
}

fun HomeViewModel.setTargetWidgetStackId(stackId: String?) {
    updateUiState { it.copy(targetWidgetStackId = stackId) }
}

internal fun HomeViewModel.resolveTargetStackId(targetStackId: String?): String {
    return targetStackId
        ?: uiState.value.targetWidgetStackId
        ?: uiState.value.activeWidgetStackBottomSheet?.stackId
        ?: uiState.value.editingGridItem?.id
        ?: "top_widgets"
}

/**
 * Adds the bound widget [widgetId]: to a new "Widgets" group when the picker was opened for one
 * ([startAddingWidgetGroup]), otherwise to the group it was opened from ([targetStackId] or the one being edited).
 */
fun HomeViewModel.addWidgetId(
    widgetId: Int,
    targetStackId: String? = null
) {
    val isNewGroup = uiState.value.isAddingWidgetGroup &&
        (targetStackId ?: uiState.value.targetWidgetStackId) == null
    if (isNewGroup) addWidgetGroup(widgetId) else addWidgetToStack(widgetId, targetStackId)
    updateUiState { it.copy(isAddingWidgetGroup = false) }
}

/**
 * A new "Widgets" group with [widgetId], in the largest free slot (or the scroll group being filled), with its dots
 * off since it has one widget (RF-04), and its editor open (D-03 A). No room: no group, as for any new item.
 */
private fun HomeViewModel.addWidgetGroup(widgetId: Int) {
    val groupId = addGridItem(GridItemSpec(type = LauncherItemType.WIDGET_LIST)) ?: return
    val ids = listOf(widgetId)
    widgetRepository.saveWidgetIdsForStack(groupId, ids)
    widgetRepository.turnDotsOff(listOf(groupId))
    updateUiState { state ->
        state.copy(
            widgetStacks = state.widgetStacks + (groupId to ids),
            widgetStackDots = state.widgetStackDots + dotsOff(groupId),
            targetWidgetStackId = null,
            editingGridItem = state.findGridItem(groupId)
        )
    }
}

private fun HomeViewModel.addWidgetToStack(
    widgetId: Int,
    targetStackId: String?
) {
    val stackId = resolveTargetStackId(targetStackId)
    val currentMap = uiState.value.widgetStacks
    val currentList = currentMap[stackId] ?: uiState.value.getWidgetIdsForStack(stackId)
    if (!currentList.contains(widgetId)) {
        val newList = currentList + widgetId
        val updatedMap = currentMap + (stackId to newList)
        updateUiState {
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

/**
 * Turns the one-widget items of the saved layouts into "Widgets" groups, once (widgets-refactor RF-03, D-01 A):
 * same id, cell and size, the widget in the group's list and its dots off, in portrait and landscape.
 */
private fun HomeViewModel.migrateSingleWidgetsOnce() {
    if (settingsRepository.areSingleWidgetsMigrated) return
    val state = uiState.value
    val portrait = state.portraitGridItems.migrateSingleWidgets()
    val landscape = state.landscapeGridItems.migrateSingleWidgets()
    if (portrait.hasChanges) getGridRepository().saveGridItems(portrait.items, isLandscape = false)
    if (landscape.hasChanges) getGridRepository().saveGridItems(landscape.items, isLandscape = true)
    val stacks = portrait.stacks + landscape.stacks
    stacks.forEach { (groupId, ids) -> widgetRepository.saveWidgetIdsForStack(groupId, ids) }
    widgetRepository.turnDotsOff(stacks.keys)
    if (stacks.isNotEmpty()) {
        updateUiState {
            val migrated = it.copy(portraitGridItems = portrait.items, landscapeGridItems = landscape.items)
            migrated.copy(gridItems = if (it.isLandscape) landscape.items else portrait.items)
        }
    }
    settingsRepository.areSingleWidgetsMigrated = true
}

/** The item [id] on the active grid or inside one of its scroll groups. */
private fun MainUiState.findGridItem(id: String): LauncherItemState? {
    fun LauncherItemState.find(): LauncherItemState? =
        takeIf { it.id == id } ?: safeChildren.firstNotNullOfOrNull { it.find() }
    return gridItems.firstNotNullOfOrNull { it.find() }
}

/** The dots of [groupId] off, in portrait and landscape. */
private fun dotsOff(groupId: String): Map<String, Boolean> = mapOf(
    widgetDotsKey(groupId, isLandscape = false) to false,
    widgetDotsKey(groupId, isLandscape = true) to false
)

fun HomeViewModel.removeWidgetId(
    widgetId: Int,
    targetStackId: String? = null
) {
    val stackId = resolveTargetStackId(targetStackId)
    val currentMap = uiState.value.widgetStacks
    val currentList = currentMap[stackId] ?: uiState.value.getWidgetIdsForStack(stackId)
    val newList = currentList - widgetId
    val updatedMap = currentMap + (stackId to newList)
    updateUiState {
        it.copy(
            widgetStacks = updatedMap,
            topWidgetIds = if (stackId == "top_widgets") newList else it.topWidgetIds
        )
    }
    widgetRepository.saveWidgetIdsForStack(stackId, newList)
    applyDotsRule(stackId, before = currentList.size, after = newList.size)
    dropWidgetFit(widgetId)
}

fun HomeViewModel.reorderWidgets(
    newWidgetIds: List<Int>,
    targetStackId: String? = null
) {
    val stackId = resolveTargetStackId(targetStackId)
    val currentMap = uiState.value.widgetStacks
    val updatedMap = currentMap + (stackId to newWidgetIds)
    updateUiState {
        it.copy(
            widgetStacks = updatedMap,
            topWidgetIds = if (stackId == "top_widgets") newWidgetIds else it.topWidgetIds
        )
    }
    widgetRepository.saveWidgetIdsForStack(stackId, newWidgetIds)
}
