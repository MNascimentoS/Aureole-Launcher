package dev.mnascimentos.aureole.feature.home.components.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetProviderSize
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetSizeDp
import timber.log.Timber
import kotlin.math.roundToInt

/**
 * What this provider says about its widget's size, as [WidgetProviderSize] in dp. The info gives its sizes in
 * pixels, so they are divided by the screen [density]: read as dp, "Original" and "Fit" overflowed the card and
 * looked like "Stretch" on the phone.
 */
internal fun AppWidgetProviderInfo.providerSize(density: Float): WidgetProviderSize = WidgetProviderSize(
    minWidth = minWidth / density,
    minHeight = minHeight / density,
    resizesHorizontally = resizeMode and AppWidgetProviderInfo.RESIZE_HORIZONTAL != 0,
    resizesVertically = resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL != 0,
    minResizeWidth = minResizeWidth / density,
    minResizeHeight = minResizeHeight / density
)

/**
 * The options that tell a provider the size its widget is shown at (widgets-refactor RF-07): the same width and
 * height as min and max, and on Android 12+ the exact size in [AppWidgetManager.OPTION_APPWIDGET_SIZES], so it
 * lays itself out for the card it is in.
 */
internal fun widgetSizeOptions(size: WidgetSizeDp, sdkInt: Int = Build.VERSION.SDK_INT): Bundle {
    val width = size.width.roundToInt()
    val height = size.height.roundToInt()
    return Bundle().apply {
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, width)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, height)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, width)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, height)
        if (sdkInt >= Build.VERSION_CODES.S && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            putParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, arrayListOf(SizeF(size.width, size.height)))
        }
    }
}

/** Sends [size] to the provider of [widgetId]; the one place that does it (home, editor and a new widget). */
internal fun AppWidgetManager.sendWidgetSize(widgetId: Int, size: WidgetSizeDp) {
    if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID || size.width <= 0f || size.height <= 0f) return
    try {
        updateAppWidgetOptions(widgetId, widgetSizeOptions(size))
    } catch (e: IllegalArgumentException) {
        Timber.tag(TAG).w(e, "Failed to send the size of widget $widgetId")
    } catch (e: IllegalStateException) {
        Timber.tag(TAG).w(e, "Failed to send the size of widget $widgetId")
    } catch (e: SecurityException) {
        Timber.tag(TAG).w(e, "Failed to send the size of widget $widgetId")
    }
}

private const val TAG = "WidgetSizeOptions"
