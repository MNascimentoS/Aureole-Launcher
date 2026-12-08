package dev.mnascimentos.aureole.feature.home.components.widgets.model

import androidx.annotation.StringRes
import dev.mnascimentos.aureole.R

/**
 * How a widget sits in its card (widgets-refactor RF-07, D-06 A), saved for each widget.
 *
 * @property key Saved value; never rename.
 */
enum class WidgetFit(val key: String, @StringRes val labelRes: Int) {
    /** Keeps the widget's own proportion, as big as the card allows, centered. */
    FIT("fit", R.string.home_widget_fit_fit),

    /** Fills the whole card: how every widget was drawn before the fit existed. */
    STRETCH("stretch", R.string.home_widget_fit_stretch),

    /** The smallest size the widget asks for, centered. */
    ORIGINAL("original", R.string.home_widget_fit_original);

    companion object {
        /** The default for a widget with no fit saved: [STRETCH], the look it always had. */
        val DEFAULT = STRETCH

        /** The fit saved as [key], or [DEFAULT] for none or an unknown one. */
        fun fromKey(key: String?): WidgetFit = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

/**
 * What a widget's provider says about its size, in dp.
 *
 * @property minWidth Width it asks for (`minWidth`).
 * @property minHeight Height it asks for (`minHeight`).
 * @property resizesHorizontally Its `resizeMode` lets it grow or shrink sideways.
 * @property resizesVertically Its `resizeMode` lets it grow or shrink up and down.
 * @property minResizeWidth Narrowest it may get when resized (`minResizeWidth`, 0 when unset).
 * @property minResizeHeight Lowest it may get when resized (`minResizeHeight`, 0 when unset).
 */
data class WidgetProviderSize(
    val minWidth: Float,
    val minHeight: Float,
    val resizesHorizontally: Boolean = true,
    val resizesVertically: Boolean = true,
    val minResizeWidth: Float = 0f,
    val minResizeHeight: Float = 0f
)

/** A widget size in dp. */
data class WidgetSizeDp(val width: Float, val height: Float)

/**
 * Size of the widget inside a card of [cardWidth] × [cardHeight] dp with [fit] (widgets-refactor RF-07): never
 * bigger than the card. STRETCH fills it, FIT keeps the provider's proportion, ORIGINAL keeps the provider's size.
 * An axis the provider does not resize stays at its own size (or the card, when smaller) whatever the fit; a resized
 * axis never goes under its `minResize` size unless the card itself is smaller.
 */
fun widgetContentSize(cardWidth: Float, cardHeight: Float, fit: WidgetFit, provider: WidgetProviderSize): WidgetSizeDp {
    val ownWidth = provider.minWidth.takeIf { it > 0f } ?: cardWidth
    val ownHeight = provider.minHeight.takeIf { it > 0f } ?: cardHeight
    val (width, height) = when (fit) {
        WidgetFit.STRETCH -> cardWidth to cardHeight
        WidgetFit.ORIGINAL -> ownWidth to ownHeight
        WidgetFit.FIT -> {
            val scale = minOf(cardWidth / ownWidth, cardHeight / ownHeight)
            ownWidth * scale to ownHeight * scale
        }
    }
    return WidgetSizeDp(
        width = axisSize(width, ownWidth, provider.resizesHorizontally, provider.minResizeWidth, cardWidth),
        height = axisSize(height, ownHeight, provider.resizesVertically, provider.minResizeHeight, cardHeight)
    )
}

private fun axisSize(wanted: Float, own: Float, resizes: Boolean, minResize: Float, card: Float): Float {
    val size = if (resizes) maxOf(wanted, minResize) else own
    return size.coerceIn(0f, card)
}
