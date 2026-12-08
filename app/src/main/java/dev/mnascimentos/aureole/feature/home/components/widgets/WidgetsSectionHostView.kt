package dev.mnascimentos.aureole.feature.home.components.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import dev.mnascimentos.aureole.R
import timber.log.Timber

private const val WIDGET_NOT_AVAILABLE_TEXT = "Widget indisponível"

internal fun createWidgetHostView(
    context: Context,
    appWidgetHost: AppWidgetHost?,
    widgetId: Int
): View {
    if (appWidgetHost == null) {
        return createErrorWidgetView(context, WIDGET_NOT_AVAILABLE_TEXT)
    }
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val appWidgetInfo = appWidgetManager.getAppWidgetInfo(widgetId)
    return if (appWidgetInfo != null) {
        try {
            // The size goes to the provider once the view knows it (FittedWidgetView, widgets-refactor RF-07).
            val hostView = appWidgetHost.createView(context, widgetId, appWidgetInfo)
            hostView.layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            hostView
        } catch (e: SecurityException) {
            Timber.tag("WidgetHostItem").e(e, "Error creating widget view")
            createErrorWidgetView(context, context.getString(R.string.home_widget_tap_to_configure))
        } catch (e: IllegalArgumentException) {
            Timber.tag("WidgetHostItem").e(e, "Error creating widget view")
            createErrorWidgetView(context, context.getString(R.string.home_widget_tap_to_configure))
        } catch (e: IllegalStateException) {
            Timber.tag("WidgetHostItem").e(e, "Error creating widget view")
            createErrorWidgetView(context, context.getString(R.string.home_widget_tap_to_configure))
        }
    } else {
        createErrorWidgetView(context, context.getString(R.string.home_widget_unavailable))
    }
}

internal fun createErrorWidgetView(context: Context, message: String): TextView {
    return TextView(context).apply {
        text = message
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
    }
}
