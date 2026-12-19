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

    /** Where the light top edge of the preview sheet's card is gone, as a share of its height. */
    const val SHINE_END = 0.3f

    /** Light top edge of the preview sheet's card, and outline of the preview block with glass. */
    const val POPUP_EDGE_ALPHA = 0.22f
    const val PREVIEW_OUTLINE_ALPHA = 0.14f

    /** Alpha of the fill of the size badge of a hub card, under its `onSurfaceMedium` text (customize-hub-changes). */
    const val SIZE_BADGE_ALPHA = 0.2f

    /** Alpha of the flat `onSurfaceMedium` outline of a hub card (customize-hub-changes D-01 B). */
    const val CARD_BORDER_ALPHA = 0.18f

    /** The glow behind the title of the hub: alpha of its `outline` centre and its radius at rest (RF-09, D-11 D). */
    const val HUB_GLOW_ALPHA = 0.28f
    val HUB_GLOW_RADIUS = 260.dp

    /** Where the stars of the hub stand with the animations off (RF-09). */
    const val HUB_STILL_TWINKLE = 0.5f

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
