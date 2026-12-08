package dev.mnascimentos.aureole.feature.home.components.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.view.View
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetFit
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetSizeDp
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetContentSize

/**
 * The live widget [widgetId] in the space it gets, sized and centered by its [fit], and its provider told that size,
 * so it lays itself out for it (widgets-refactor RF-07). [viewModifier] goes on the widget's view itself.
 */
@Composable
internal fun FittedWidgetView(
    widgetId: Int,
    appWidgetHost: AppWidgetHost?,
    fit: WidgetFit,
    modifier: Modifier = Modifier,
    viewModifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val info = remember(widgetId) {
        runCatching { AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId) }.getOrNull()
    }
    val density = LocalDensity.current.density
    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val card = WidgetSizeDp(maxWidth.value, maxHeight.value)
        val size = info?.let { widgetContentSize(card.width, card.height, fit, it.providerSize(density)) } ?: card
        AndroidView(
            factory = { ctx -> createWidgetHostView(ctx, appWidgetHost, widgetId) },
            update = { view -> view.sendSizeOnce(widgetId, size) },
            modifier = viewModifier.size(size.width.dp, size.height.dp)
        )
    }
}

/** Sends [size] to the provider of [widgetId] when it changed since the last time this view sent one. */
private fun View.sendSizeOnce(widgetId: Int, size: WidgetSizeDp) {
    val isNewSize = tag != size && size.width > 0f && size.height > 0f
    if (this !is AppWidgetHostView || !isNewSize) return
    tag = size
    AppWidgetManager.getInstance(context).sendWidgetSize(widgetId, size)
}
