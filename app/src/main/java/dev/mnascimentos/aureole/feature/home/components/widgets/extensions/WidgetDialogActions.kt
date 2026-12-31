package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The widget popup, resize dialog and picker of the home, passed on to the widget area (`WidgetDialogLogic`).

/** Opens the popup of the widget [widgetId], whose top is at [topYPx]. */
fun HomeViewModel.openWidgetPopup(widgetId: Int, topYPx: Float) = widgetArea.dialogs.openWidgetPopup(widgetId, topYPx)

/** Closes the widget popup and its resize dialog. */
fun HomeViewModel.closeWidgetPopup() = widgetArea.dialogs.closeWidgetPopup()

/** Shows or hides the resize dialog, in place of the popup. */
fun HomeViewModel.setShowWidgetResizeDialog(show: Boolean) = widgetArea.dialogs.setShowWidgetResizeDialog(show)

/** Shows or hides the widget picker; hiding it with nothing picked stops a folder from waiting for a widget. */
fun HomeViewModel.setShowWidgetPicker(show: Boolean) = widgetArea.dialogs.setShowWidgetPicker(show)

/** Keeps the id of the widget being bound. */
fun HomeViewModel.setPendingWidgetId(id: Int) = widgetArea.dialogs.setPendingWidgetId(id)

/** Keeps the group the picker was opened for. */
fun HomeViewModel.setTargetWidgetStackId(stackId: String?) = widgetArea.dialogs.setTargetWidgetStackId(stackId)
