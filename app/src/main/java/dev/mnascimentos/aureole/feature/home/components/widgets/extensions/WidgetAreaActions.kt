package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The widget actions of the home, passed on to the widget area (`WidgetArea`).

/** Reads the saved widget groups and the widget row, after the one-time widget migrations. */
fun HomeViewModel.loadWidgetSettings() = widgetArea.load.loadWidgetSettings()

/** Shows the widget row at [height] and saves it. */
fun HomeViewModel.setWidgetRowHeight(height: Dp) = widgetArea.stacks.setWidgetRowHeight(height)

/**
 * Adds the bound widget [widgetId]: to the folder the picker was opened for, if any; to a new "Widgets" group when
 * the picker was opened for one ([startAddingWidgetGroup]); otherwise to the group it was opened from
 * ([targetStackId] or the one being edited).
 */
fun HomeViewModel.addWidgetId(widgetId: Int, targetStackId: String? = null) =
    widgetArea.groups.addWidgetId(widgetId, targetStackId)

/** Takes [widgetId] out of the group it is for. */
fun HomeViewModel.removeWidgetId(widgetId: Int, targetStackId: String? = null) =
    widgetArea.stacks.removeWidgetId(widgetId, targetStackId)

/** Saves [newWidgetIds] as the widgets of the group it is for, in that order. */
fun HomeViewModel.reorderWidgets(newWidgetIds: List<Int>, targetStackId: String? = null) =
    widgetArea.stacks.reorderWidgets(newWidgetIds, targetStackId)

/** Takes [widgetId] out of the stack and offers "Undo", which puts the stack back as it was. */
fun HomeViewModel.removeWidgetWithUndo(widgetId: Int, targetStackId: String? = null) =
    widgetArea.stacks.removeWidgetWithUndo(widgetId, targetStackId)

/** Saves [newWidgetIds] as the order of the stack and offers "Undo", which restores the previous order. */
fun HomeViewModel.reorderWidgetsWithUndo(newWidgetIds: List<Int>, targetStackId: String? = null) =
    widgetArea.stacks.reorderWidgetsWithUndo(newWidgetIds, targetStackId)

/** Opens the widget picker to start a new "Widgets" group: the widget picked becomes the group. */
fun HomeViewModel.startAddingWidgetGroup() = widgetArea.groups.startAddingWidgetGroup()

/** Drops a new group (or the folder) that was waiting for its widget. */
fun HomeViewModel.cancelAddingWidgetGroup() = widgetArea.groups.cancelAddingWidgetGroup()
