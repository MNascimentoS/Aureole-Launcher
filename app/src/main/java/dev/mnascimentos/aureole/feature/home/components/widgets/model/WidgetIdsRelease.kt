package dev.mnascimentos.aureole.feature.home.components.widgets.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.SavedWidgetStack
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.releasingWidgets
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** [ids] left the home while an "Undo" can still bring them back: they keep their host ids. */
fun WidgetsUiState.holdingForUndo(ids: List<Int>): WidgetsUiState =
    if (ids.isEmpty()) this else copy(widgetIdsAwaitingUndo = (widgetIdsAwaitingUndo + ids).distinct())

/** The "Undo" for [ids] was used: they are back and wait no more. */
fun WidgetsUiState.backFromUndo(ids: List<Int>): WidgetsUiState =
    copy(widgetIdsAwaitingUndo = widgetIdsAwaitingUndo - ids.toSet())

/** The "Undo" for [ids] is gone: the ones no widget group shows are queued for the host to delete. */
fun WidgetsUiState.lettingGoAfterUndo(ids: List<Int>): WidgetsUiState {
    val shown = widgetIdsInStacks()
    return backFromUndo(ids).releasingWidgets(ids.filterNot { it in shown })
}

/** Every widget id a group or the widget row shows now. */
fun WidgetsUiState.widgetIdsInStacks(): Set<Int> = (widgetStacks.values.flatten() + topWidgetIds).toSet()

/**
 * The host ids nothing uses: not in [inUse] (saved groups and folders), not in a group on screen, not the widget
 * being bound or configured, not waiting for an "Undo", not in the folder being created and not already queued.
 */
fun orphanWidgetIds(hostIds: List<Int>, inUse: Set<Int>, state: WidgetsUiState): List<Int> {
    val kept = inUse + state.widgetIdsInStacks() + state.widgetIdsAwaitingUndo + state.newFolderWidgetIds +
        state.widgetIdsToRelease + state.pendingWidgetId
    return hostIds.filterNot { it in kept }.distinct()
}

/** The ids of the widget groups in [item], itself or among its children. */
fun LauncherItemState.widgetGroupIds(): List<String> =
    (if (safeType == LauncherItemType.WIDGET_LIST) listOf(safeId) else emptyList()) +
        safeChildren.flatMap { it.widgetGroupIds() }

/**
 * The ids of every item still on a grid: portrait, landscape and the layouts an edit would go back to. A widget
 * group found here keeps its widgets.
 */
fun MainUiState.gridItemIdsInUse(): Set<String> {
    val layouts = listOfNotNull(
        gridItems,
        portraitGridItems,
        landscapeGridItems,
        cachedGridItems,
        cachedPortraitGridItems,
        cachedLandscapeGridItems
    )
    return layouts.flatten().flatMap { it.allIds() }.toSet()
}

private fun LauncherItemState.allIds(): List<String> = listOf(safeId) + safeChildren.flatMap { it.allIds() }

/** The groups [ids] left the home: their widgets and dots are no longer shown. */
fun WidgetsUiState.withoutWidgetGroups(ids: List<String>): WidgetsUiState {
    if (ids.isEmpty()) return this
    val dotsKeys = ids.flatMap { listOf(widgetDotsKey(it, isLandscape = false), widgetDotsKey(it, isLandscape = true)) }
    return copy(widgetStacks = widgetStacks - ids.toSet(), widgetStackDots = widgetStackDots - dotsKeys.toSet())
}

/** The groups in [saved] are back, with their widgets and the [dots] they showed when they left. */
fun WidgetsUiState.withWidgetGroups(saved: List<SavedWidgetStack>, dots: Map<String, Boolean>): WidgetsUiState =
    copy(
        widgetStacks = widgetStacks + saved.associate { it.stackId to it.widgetIds },
        widgetStackDots = widgetStackDots + dots
    )
