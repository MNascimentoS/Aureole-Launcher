package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import dev.mnascimentos.aureole.core.data.model.CLOCK_CARD_THEME_REF
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.feature.home.HomeViewModel

/** Picks the text color; null is "Theme default". The legacy ARGB is cleared so the ref is the only source. */
fun HomeViewModel.updateClockTextColor(color: ThemeColorRef?) =
    editClock { it.copy(textColor = 0, textColorRef = color?.toJson()) }

/** Picks the card color; null is "None", no card (RF-E2). The legacy ARGB is cleared so the ref is the only source. */
fun HomeViewModel.updateClockBackgroundColor(color: ThemeColorRef?) =
    editClock { it.copy(backgroundColor = 0, backgroundColorRef = color?.toJson()) }

/**
 * Picks what fills the card (a `ClockCardFill` key, D-44). A clock with no card ("None") gets the theme card, so the
 * pick always shows.
 */
fun HomeViewModel.updateClockCardFill(fill: String) = editClock {
    if (it.isBackgroundEnabled) {
        it.copy(cardFill = fill)
    } else {
        it.copy(cardFill = fill, backgroundColorRef = CLOCK_CARD_THEME_REF.toJson())
    }
}
