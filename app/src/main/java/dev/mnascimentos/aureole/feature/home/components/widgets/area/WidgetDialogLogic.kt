package dev.mnascimentos.aureole.feature.home.components.widgets.area

import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.afterWidgetPickerClosed
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import dev.mnascimentos.aureole.feature.home.model.WidgetStackBottomSheetState

/** What the widget area shows over the home: the widget popup, the resize dialog, the picker and a group's sheet. */
class WidgetDialogLogic(private val holder: HomeAreasHolder) {

    /** Opens the popup of the widget [widgetId], whose top is at [topYPx]. */
    fun openWidgetPopup(widgetId: Int, topYPx: Float) {
        holder.updateWidgetsState {
            it.copy(activeWidgetId = widgetId, activeWidgetTopYPx = topYPx, showWidgetPopup = true)
        }
    }

    /** Closes the widget popup and its resize dialog. */
    fun closeWidgetPopup() {
        holder.updateWidgetsState {
            it.copy(
                activeWidgetId = null,
                activeWidgetTopYPx = 0f,
                showWidgetPopup = false,
                showWidgetResizeDialog = false
            )
        }
    }

    /** Shows or hides the resize dialog, in place of the popup. */
    fun setShowWidgetResizeDialog(show: Boolean) {
        holder.updateWidgetsState { it.copy(showWidgetResizeDialog = show, showWidgetPopup = false) }
    }

    /** Shows or hides the widget picker; hiding it with nothing picked stops a folder from waiting for a widget. */
    fun setShowWidgetPicker(show: Boolean) {
        holder.updateWidgetsState { if (show) it.copy(showWidgetPicker = true) else it.afterWidgetPickerClosed() }
    }

    /** Keeps the id of the widget being bound. */
    fun setPendingWidgetId(id: Int) {
        holder.updateWidgetsState { it.copy(pendingWidgetId = id) }
    }

    /** Keeps the group the picker was opened for. */
    fun setTargetWidgetStackId(stackId: String?) {
        holder.updateWidgetsState { it.copy(targetWidgetStackId = stackId) }
    }

    /** Opens the sheet of the group [stackId], for the widget [widgetId] (null: the group itself). */
    fun openWidgetStackBottomSheet(widgetId: Int?, stackId: String) {
        holder.updateWidgetsState {
            it.copy(activeWidgetStackBottomSheet = WidgetStackBottomSheetState(widgetId, stackId))
        }
    }

    /** Closes the sheet of a group. */
    fun closeWidgetStackBottomSheet() {
        holder.updateWidgetsState { it.copy(activeWidgetStackBottomSheet = null) }
    }
}
