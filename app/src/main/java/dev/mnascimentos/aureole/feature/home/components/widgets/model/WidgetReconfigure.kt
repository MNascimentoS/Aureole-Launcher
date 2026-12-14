package dev.mnascimentos.aureole.feature.home.components.widgets.model

import android.appwidget.AppWidgetProviderInfo
import android.os.Build

/**
 * Whether the editor offers "Reconfigure" for a widget (widgets-refactor RF-08, D-07 A): its provider has a
 * configuration screen ([hasConfigure]) and, on Android 12 and later ([sdkInt]), says it can be configured again
 * after it is placed (`WIDGET_FEATURE_RECONFIGURABLE` in [widgetFeatures]; D-09).
 */
fun canReconfigureWidget(hasConfigure: Boolean, widgetFeatures: Int, sdkInt: Int): Boolean {
    if (!hasConfigure) return false
    if (sdkInt < Build.VERSION_CODES.S) return true
    return widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE != 0
}
