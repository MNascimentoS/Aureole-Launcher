package dev.mnascimentos.aureole.feature.home.components.widgets.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType

/** The old widget row: a list of its own, not a group of the grid. */
private const val TOP_WIDGETS_STACK = "top_widgets"

/**
 * "Widgets" groups just erased: [restore] writes their widgets and dots back, and [widgetIds] are their widgets,
 * which keep their host ids while that can still happen and are let go after it.
 */
data class DroppedWidgetGroups(
    val widgetIds: List<Int> = emptyList(),
    val restore: () -> Unit = {}
)

/** The ids of the "Widgets" groups in the list, at any depth inside scroll groups, each once. */
fun List<LauncherItemState>.widgetGroupIds(): List<String> {
    fun LauncherItemState.groups(): List<String> =
        listOfNotNull(id.takeIf { safeType == LauncherItemType.WIDGET_LIST }) + safeChildren.flatMap { it.groups() }
    return flatMap { it.groups() }.filter { it != TOP_WIDGETS_STACK }.distinct()
}

/**
 * The "Widgets" groups the saved edit of the home took away: they were in either layout when the edit started
 * ([before]) and are in neither now ([after]). A group still in the other orientation stays.
 */
fun widgetGroupsLeft(before: List<LauncherItemState>, after: List<LauncherItemState>): List<String> =
    before.widgetGroupIds() - after.widgetGroupIds().toSet()

/**
 * The ids of [ids] the widget host can delete: none when a copy of the home could not be read ([cited] null),
 * otherwise those no copy holds ([cited]), so restoring a copy brings its widgets back working.
 */
fun releasableWidgetIds(ids: List<Int>, cited: Set<Int>?): List<Int> =
    if (cited == null) emptyList() else ids.filterNot { it in cited }
