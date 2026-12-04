package dev.mnascimentos.aureole.feature.home.components.clock.model

import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole

/**
 * A page of the clock editor shown in place of its tabs (clock-round-11 RF-05): the color page of a [Color.role]
 * ("Text color", "Card color") or the [Font] page ("Clock font"). The header shows its title and no tab bar, and the
 * system back returns to the tab.
 */
sealed interface ClockSheetPage {
    /** The color page of [role]. */
    data class Color(val role: ComponentColorRole) : ClockSheetPage

    /** The "Clock font" page: weight, text size and the font grid. */
    data object Font : ClockSheetPage
}
