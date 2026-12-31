package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.releaseWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.model.migrateSingleWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import dev.mnascimentos.aureole.feature.home.grid.extensions.addGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.getGridRepository
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * Opens the widget picker to start a new "Widgets" group: the widget picked becomes the group. Closing the picker, or
 * the bind or configure screen, adds nothing.
 */
fun HomeViewModel.startAddingWidgetGroup() {
    updateWidgetsState { it.copy(isAddingWidgetGroup = true, targetWidgetStackId = null, showWidgetPicker = true) }
}

/**
 * Drops a new group (or the folder) that was waiting for its widget: the picker, bind or configure screen was
 * closed.
 */
fun HomeViewModel.cancelAddingWidgetGroup() {
    updateAreas {
        it.copy(
            main = it.main.copy(targetParentContainerId = null),
            widgets = it.widgets.copy(isAddingWidgetGroup = false, targetWidgetFolderId = null)
        )
    }
}

/**
 * A new "Widgets" group with [widgetId], in the largest free slot (or the scroll group being filled), with its dots
 * off since it has one widget, and its editor open. No room: no group, as for any new item, and the widget is let go.
 */
internal fun HomeViewModel.addWidgetGroup(widgetId: Int) {
    val groupId = addGridItem(GridItemSpec(type = LauncherItemType.WIDGET_LIST))
    if (groupId == null) {
        releaseWidgets(listOf(widgetId))
        return
    }
    val ids = listOf(widgetId)
    widgetRepository.saveWidgetIdsForStack(groupId, ids)
    widgetRepository.turnDotsOff(listOf(groupId))
    updateAreas { areas ->
        val widgets = areas.widgets
        areas.copy(
            main = areas.main.copy(editingGridItem = areas.main.findGridItem(groupId)),
            widgets = widgets.copy(
                widgetStacks = widgets.widgetStacks + (groupId to ids),
                widgetStackDots = widgets.widgetStackDots + dotsOff(groupId),
                targetWidgetStackId = null
            )
        )
    }
}

/**
 * Turns the one-widget items of the saved layouts into "Widgets" groups, once:
 * same id, cell and size, the widget in the group's list and its dots off, in portrait and landscape.
 */
internal fun HomeViewModel.migrateSingleWidgetsOnce() {
    if (widgetSettings.areSingleWidgetsMigrated) return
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
    widgetSettings.areSingleWidgetsMigrated = true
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
