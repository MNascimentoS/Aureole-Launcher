package dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions

import android.appwidget.AppWidgetManager
import android.content.Context

/**
 * Default height, in dp, that the provider of each widget in [widgetIds] asks for, in order; 0 for a widget whose
 * provider is gone.
 */
fun loadFolderWidgetHeightsDp(context: Context, widgetIds: List<Int>): List<Float> {
    if (widgetIds.isEmpty()) return emptyList()
    val manager = AppWidgetManager.getInstance(context)
    val density = context.resources.displayMetrics.density
    return widgetIds.map { id -> (manager?.getAppWidgetInfo(id)?.minHeight ?: 0) / density }
}
