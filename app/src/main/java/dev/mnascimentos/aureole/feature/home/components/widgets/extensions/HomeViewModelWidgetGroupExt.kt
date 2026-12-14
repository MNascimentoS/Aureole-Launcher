package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.areSingleWidgetsMigrated
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.model.migrateSingleWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.grid.extensions.addGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.getGridRepository
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.model.MainUiState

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

/**
 * A new "Widgets" group with [widgetId], in the largest free slot (or the scroll group being filled), with its dots
 * off since it has one widget (RF-04), and its editor open (D-03 A). No room: no group, as for any new item.
 */
internal fun HomeViewModel.addWidgetGroup(widgetId: Int) {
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

/**
 * Turns the one-widget items of the saved layouts into "Widgets" groups, once (widgets-refactor RF-03, D-01 A):
 * same id, cell and size, the widget in the group's list and its dots off, in portrait and landscape.
 */
internal fun HomeViewModel.migrateSingleWidgetsOnce() {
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
