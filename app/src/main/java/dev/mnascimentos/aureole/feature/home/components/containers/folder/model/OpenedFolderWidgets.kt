package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import android.appwidget.AppWidgetHost
import androidx.compose.ui.unit.dp

/** Layout restrictions of the widgets on top of an opened folder that no token covers. */
object OpenedFolderWidgetMetrics {
    /** Tallest a widget gets in the folder, whatever height its provider asks for. */
    const val MAX_HEIGHT_DP = 200f

    /** Height of a widget whose provider is gone or tells no height. */
    const val FALLBACK_HEIGHT_DP = 120f

    /** Height of the carousel in a folder that opens as the list (Popup), whatever its providers ask for. */
    const val LIST_HEIGHT_DP = 140f

    /** Margin of the expanded folder from the screen edges when it shows widgets. */
    val ScreenMargin = 16.dp
}

/** The widgets on top of an opened folder: [widgetIds] in order, live through [appWidgetHost]. */
data class OpenedFolderWidgetsParams(
    val widgetIds: List<Int>,
    val appWidgetHost: AppWidgetHost?,
    /** Height of the carousel, in dp: see [folderCarouselHeightDp]. */
    val heightDp: Float
)

/**
 * Height of the folder's widget carousel, in dp: the tallest default height among the providers
 * ([providerHeightsDp]), capped at [OpenedFolderWidgetMetrics.MAX_HEIGHT_DP]. Unknown heights (0 or less) are left
 * out; with none known it is [OpenedFolderWidgetMetrics.FALLBACK_HEIGHT_DP].
 */
fun folderCarouselHeightDp(providerHeightsDp: List<Float>): Float {
    val tallest = providerHeightsDp.filter { it > 0f }.maxOrNull() ?: OpenedFolderWidgetMetrics.FALLBACK_HEIGHT_DP
    return tallest.coerceAtMost(OpenedFolderWidgetMetrics.MAX_HEIGHT_DP)
}

/** Dots under the carousel, and swiping between widgets, only with 2 or more widgets. */
fun showsFolderCarouselDots(widgetCount: Int): Boolean = widgetCount >= 2

/** The opened folder shows its [name] on top only when it has a name and no widgets; widgets take the top. */
fun showsOpenedFolderTitle(name: String, widgetCount: Int): Boolean = name.isNotBlank() && widgetCount == 0

/** The "no apps" hint of an opened folder: only when it has neither apps nor widgets. */
fun showsEmptyFolderHint(appCount: Int, widgetCount: Int): Boolean = appCount == 0 && widgetCount == 0

/**
 * The expanded folder with widgets keeps [OpenedFolderWidgetMetrics.ScreenMargin] from both screen edges so the
 * widget gets the width; the list (Popup) stays where and as wide as it is without widgets.
 */
fun opensWithWidgetScreenMargin(isGridFolder: Boolean, hasWidgets: Boolean): Boolean = isGridFolder && hasWidgets
