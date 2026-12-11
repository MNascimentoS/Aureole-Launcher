package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.ui.unit.dp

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
}
