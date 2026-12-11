package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sizes of the Customize flow with no design-system token (RF-01, RF-03, RF-18; print 08). */
object CustomizeMetrics {
    /** Minimum height of a row of the Customize sheet ("Grupos" card of print 08). */
    val ROW_MIN_HEIGHT = 70.dp

    /** Minimum height of a card of the "Add widgets" grid ("Itens" card of print 08). */
    val CARD_MIN_HEIGHT = 118.dp

    /** Border of the card whose action sheet is open (print 21). */
    val SELECTED_BORDER = 1.5.dp

    /** Alpha of the `surfaceVariant` background of rows and cards. */
    const val CARD_ALPHA = 0.5f

    /** Slide of the "Add widgets" screen in and out, as the app's screens. */
    const val SCREEN_SLIDE_MS = 300

    /** Height of the preview area of the action sheet (RF-18). */
    val PREVIEW_HEIGHT = 200.dp

    /** Corners of the floating action sheet, the four of them (print 30). */
    val SHEET_RADIUS = 28.dp

    /** Tile of an item in the group preview, the group editor's. */
    val GROUP_TILE = 52.dp

    /** Clock line in the small clock of the scrolling group preview. */
    val SCROLL_CLOCK_TEXT = 28.sp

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
