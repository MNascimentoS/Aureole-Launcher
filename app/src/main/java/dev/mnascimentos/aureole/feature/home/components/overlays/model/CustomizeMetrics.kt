package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.ui.unit.dp

/** Sizes of the Customize flow with no design-system token (RF-01, RF-03, RF-18; print 08). */
object CustomizeMetrics {
    /** Minimum height of a row of the Customize sheet ("Grupos" card of print 08). */
    val ROW_MIN_HEIGHT = 70.dp

    /** Height of the "See details" link of a hub card (hub-widgets RF-13). */
    val CARD_LINK_HEIGHT = 40.dp

    /** Name and sentence of a hub card: one line by design, a second one before cutting (RF-16). */
    const val CARD_TEXT_MAX_LINES = 2

    /** Alpha of the divider above the link of a hub card. */
    const val CARD_DIVIDER_ALPHA = 0.16f

    /** Glass of a hub card (RF-17, D-13 A): the gradient from the top corner, at the default glass opacity. */
    const val GLASS_TOP_ALPHA = 0.16f
    const val GLASS_MID_ALPHA = 0.30f
    const val GLASS_BOTTOM_ALPHA = 0.55f
    const val GLASS_MID_STOP = 0.45f

    /** How far the gradient leans to the end side, as a share of the card's height (160°). */
    const val GLASS_SLANT = 0.36f

    /** The light outline of a hub card, and how much brighter its top edge is. */
    const val GLASS_BORDER_ALPHA = 0.18f
    const val CARD_SHINE_ALPHA = 0.14f

    /** Shine on the top edge of the "+" and of the icon square, gone by [SHINE_END] of their height. */
    const val PLUS_SHINE_ALPHA = 0.6f
    const val ICON_SHINE_ALPHA = 0.18f
    const val SHINE_END = 0.3f

    /** Glass of the preview sheet's card over the blurred hub (D-14 A), at the default glass opacity. */
    const val POPUP_GLASS_ALPHA = 0.72f

    /** Light top edge of the preview sheet's card when it is solid, and outline of the preview block with glass. */
    const val POPUP_EDGE_ALPHA = 0.22f
    const val PREVIEW_OUTLINE_ALPHA = 0.14f

    /** Shadow of the raised pieces of a hub card: the "+" and the icon square (print 12). */
    val ELEVATED_SHADOW = 4.dp

    /** Border of the card whose action sheet is open (print 21). */
    val SELECTED_BORDER = 1.5.dp

    /** Alpha of the `surfaceVariant` background of rows and cards. */
    const val CARD_ALPHA = 0.5f

    /** Height of the preview area of the action sheet (RF-18). */
    val PREVIEW_HEIGHT = 200.dp

    /** Tile of an item in the group preview, the group editor's. */
    val GROUP_TILE = 52.dp

    /** The small clock of the scrolling group preview: low enough for the next components to show under it (D-48). */
    val SCROLL_CLOCK_HEIGHT = 56.dp

    /** Width of the scrollbar of the scrolling group preview. */
    val SCROLLBAR_WIDTH = 3.dp

    /** Share of the preview height the scrollbar thumb takes. */
    const val SCROLLBAR_FRACTION = 0.4f

    /** Alpha of the glass card behind the apps list and the widget previews. */
    const val GLASS_ALPHA = 0.35f

    /** Days of a week, columns of the calendar preview. */
    const val WEEK_DAYS = 7

    /** Days of the sample month (January, starting on a Thursday) and the day marked as today. */
    const val SAMPLE_MONTH_DAYS = 31
    const val SAMPLE_FIRST_WEEKDAY = 4
    const val SAMPLE_TODAY = 1

    /** How far a drag down must go to close the action sheet. */
    val SHEET_DISMISS_DRAG = 96.dp
}
