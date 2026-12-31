package dev.mnascimentos.aureole.feature.home.components.widgets.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.WidgetStackStorage
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** New "Widgets" groups: the widget picked becomes the group, and where a bound widget goes. */
class WidgetGroupLogic(
    private val holder: HomeAreasHolder,
    private val storage: WidgetStackStorage,
    private val stacks: WidgetStackLogic,
    private val release: WidgetReleaseLogic,
    private val links: WidgetAreaLinks,
) {
    /**
     * Opens the widget picker to start a new "Widgets" group: the widget picked becomes the group. Closing the
     * picker, or the bind or configure screen, adds nothing.
     */
    fun startAddingWidgetGroup() {
        holder.updateWidgetsState {
            it.copy(isAddingWidgetGroup = true, targetWidgetStackId = null, showWidgetPicker = true)
        }
    }

    /**
     * Drops a new group (or the folder) that was waiting for its widget: the picker, bind or configure screen was
     * closed.
     */
    fun cancelAddingWidgetGroup() {
        holder.updateAreas {
            it.copy(
                main = it.main.copy(targetParentContainerId = null),
                widgets = it.widgets.copy(isAddingWidgetGroup = false, targetWidgetFolderId = null)
            )
        }
    }

    /**
     * Adds the bound widget [widgetId]: to the folder the picker was opened for, if any; to a new "Widgets" group
     * when the picker was opened for one ([startAddingWidgetGroup]); otherwise to the group it was opened from
     * ([targetStackId] or the one being edited).
     */
    fun addWidgetId(widgetId: Int, targetStackId: String?) {
        if (links.takeWidgetForFolder(widgetId)) {
            holder.updateWidgetsState { it.copy(isAddingWidgetGroup = false) }
            return
        }
        val widgets = holder.widgetsState.value
        val isNewGroup = widgets.isAddingWidgetGroup && (targetStackId ?: widgets.targetWidgetStackId) == null
        if (isNewGroup) addWidgetGroup(widgetId) else stacks.addWidgetToStack(widgetId, targetStackId)
        holder.updateWidgetsState { it.copy(isAddingWidgetGroup = false) }
    }

    /**
     * A new "Widgets" group with [widgetId], in the largest free slot (or the scroll group being filled), with its
     * dots off since it has one widget, and its editor open. No room: no group, as for any new item, and the
     * widget is let go.
     */
    private fun addWidgetGroup(widgetId: Int) {
        val groupId = links.addGridItem(GridItemSpec(type = LauncherItemType.WIDGET_LIST))
        if (groupId == null) {
            release.releaseWidgets(listOf(widgetId))
            return
        }
        val ids = listOf(widgetId)
        storage.saveWidgetIdsForStack(groupId, ids)
        storage.turnDotsOff(listOf(groupId))
        holder.updateAreas { areas ->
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
