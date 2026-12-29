package dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions

import android.appwidget.AppWidgetManager
import android.content.Context
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetThumb

/**
 * Thumbnails of the folder's widgets [widgetIds], in order: the provider's preview image, or its icon, and its name.
 * A widget whose provider is gone still shows, with the glyph and no name, so it can be taken out.
 */
fun loadFolderWidgetThumbs(context: Context, widgetIds: List<Int>): List<FolderWidgetThumb> {
    if (widgetIds.isEmpty()) return emptyList()
    val manager = AppWidgetManager.getInstance(context)
    val densityDpi = context.resources.displayMetrics.densityDpi
    return widgetIds.map { id ->
        val info = manager?.getAppWidgetInfo(id)
        FolderWidgetThumb(
            widgetId = id,
            label = info?.loadLabel(context.packageManager).orEmpty(),
            preview = info?.let { it.loadPreviewImage(context, densityDpi) ?: it.loadIcon(context, densityDpi) }
        )
    }
}
