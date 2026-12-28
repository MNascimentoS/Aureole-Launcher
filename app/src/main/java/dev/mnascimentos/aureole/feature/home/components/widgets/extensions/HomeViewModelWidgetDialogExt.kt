package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.afterWidgetPickerClosed

fun HomeViewModel.openWidgetPopup(widgetId: Int, topYPx: Float) {
    updateUiState {
        it.copy(
            activeWidgetId = widgetId,
            activeWidgetTopYPx = topYPx,
            showWidgetPopup = true
        )
    }
}

fun HomeViewModel.closeWidgetPopup() {
    updateUiState {
        it.copy(
            activeWidgetId = null,
            activeWidgetTopYPx = 0f,
            showWidgetPopup = false,
            showWidgetResizeDialog = false
        )
    }
}

fun HomeViewModel.setShowWidgetResizeDialog(show: Boolean) {
    updateUiState { it.copy(showWidgetResizeDialog = show, showWidgetPopup = false) }
}

/** Shows or hides the widget picker; hiding it with nothing picked stops a folder from waiting for a widget. */
fun HomeViewModel.setShowWidgetPicker(show: Boolean) {
    updateUiState { if (show) it.copy(showWidgetPicker = true) else it.afterWidgetPickerClosed() }
}
