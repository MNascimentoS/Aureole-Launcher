package dev.mnascimentos.aureole.core.data.repository

import androidx.core.content.edit

private const val KEY_WIDGET_FIT_PREFIX = "widget_fit"

/** The fit saved for the widget [widgetId] (a `WidgetFit` key), or null when it has none (widgets-refactor RF-07). */
fun WidgetRepository.getWidgetFitKey(widgetId: Int): String? = prefs.getString(widgetFitKey(widgetId), null)

/** Saves the fit [key] of the widget [widgetId]; null erases it (the widget left its group). */
fun WidgetRepository.setWidgetFitKey(widgetId: Int, key: String?) {
    prefs.edit { if (key == null) remove(widgetFitKey(widgetId)) else putString(widgetFitKey(widgetId), key) }
}

private fun widgetFitKey(widgetId: Int): String = "${KEY_WIDGET_FIT_PREFIX}_$widgetId"
