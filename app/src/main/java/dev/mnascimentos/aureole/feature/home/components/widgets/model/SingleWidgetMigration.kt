package dev.mnascimentos.aureole.feature.home.components.widgets.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType

/**
 * A layout with its one-widget items turned into "Widgets" groups (widgets-refactor RF-03, D-01 A).
 *
 * @property items The layout, each single widget now a [LauncherItemType.WIDGET_LIST] with the same id, cell and size.
 * @property stacks The widget ids of each new group, by its id: the widget it had, or none when it had no valid one.
 */
data class SingleWidgetMigration(
    val items: List<LauncherItemState>,
    val stacks: Map<String, List<Int>>
) {
    /** Whether the layout had a single widget to turn into a group. */
    val hasChanges: Boolean
        get() = stacks.isNotEmpty()
}

/**
 * [this] layout with every one-widget item (on the grid and inside scroll groups) turned into a "Widgets" group with
 * that widget, in the same place and size and under the same id, so its cell, undo and edit history still match.
 */
fun List<LauncherItemState>.migrateSingleWidgets(): SingleWidgetMigration {
    val stacks = linkedMapOf<String, List<Int>>()
    fun migrate(item: LauncherItemState): LauncherItemState {
        val children = item.children?.map(::migrate)
        if (item.type != LauncherItemType.SINGLE_APP_WIDGET) return item.copy(children = children)
        stacks[item.safeId] = listOfNotNull(item.widgetId?.takeIf { it > 0 })
        return item.copy(id = item.safeId, type = LauncherItemType.WIDGET_LIST, widgetId = null, children = children)
    }
    return SingleWidgetMigration(map(::migrate), stacks)
}
