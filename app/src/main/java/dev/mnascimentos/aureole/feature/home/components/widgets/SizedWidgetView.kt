package dev.mnascimentos.aureole.feature.home.components.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.view.View
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetSizeDp

/**
 * The live widget [widgetId], filling the space it gets, with its provider told that size so it picks the layout
 * that fits it (widgets-refactor RF-07). The widget always fills its card: the launcher cannot redraw a widget, so a
 * smaller box only leaves empty room around it (D-11). [viewModifier] goes on the widget's view itself.
 */
@Composable
internal fun SizedWidgetView(
    widgetId: Int,
    appWidgetHost: AppWidgetHost?,
    modifier: Modifier = Modifier,
    viewModifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val size = WidgetSizeDp(maxWidth.value, maxHeight.value)
        AndroidView(
            factory = { ctx -> createWidgetHostView(ctx, appWidgetHost, widgetId) },
            update = { view -> view.sendSizeOnce(widgetId, size) },
            modifier = viewModifier.fillMaxSize()
        )
    }
}

/** Sends [size] to the provider of [widgetId] when it changed since the last time this view sent one. */
private fun View.sendSizeOnce(widgetId: Int, size: WidgetSizeDp) {
    val isNewSize = tag != size && size.width > 0f && size.height > 0f && size.height.isFinite()
    if (this !is AppWidgetHostView || !isNewSize) return
    tag = size
    AppWidgetManager.getInstance(context).sendWidgetSize(widgetId, size)
}
