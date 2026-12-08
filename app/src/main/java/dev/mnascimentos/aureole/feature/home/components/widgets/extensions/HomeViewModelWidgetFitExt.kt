package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import dev.mnascimentos.aureole.core.data.repository.getWidgetFitKey
import dev.mnascimentos.aureole.core.data.repository.setWidgetFitKey
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetFit

/** The saved fit of each widget in [widgetIds] (widgets-refactor RF-07, D-06 A). */
internal fun HomeViewModel.readWidgetFits(widgetIds: Collection<Int>): Map<Int, WidgetFit> =
    widgetIds.associateWith { WidgetFit.fromKey(widgetRepository.getWidgetFitKey(it)) }

/** Sets how the widget [widgetId] sits in its card; the other widgets of its group keep theirs (D-06 A). */
fun HomeViewModel.setWidgetFit(widgetId: Int, fit: WidgetFit) {
    widgetRepository.setWidgetFitKey(widgetId, fit.key)
    updateUiState { it.copy(widgetFits = it.widgetFits + (widgetId to fit)) }
}

/** Erases the fit of the widget [widgetId], which left its group. */
internal fun HomeViewModel.dropWidgetFit(widgetId: Int) {
    widgetRepository.setWidgetFitKey(widgetId, null)
    updateUiState { it.copy(widgetFits = it.widgetFits - widgetId) }
}
