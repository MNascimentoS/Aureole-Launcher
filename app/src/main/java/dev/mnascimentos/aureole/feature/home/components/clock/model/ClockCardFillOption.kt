package dev.mnascimentos.aureole.feature.home.components.clock.model

import androidx.annotation.StringRes
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ClockCardFill
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.isClockBackgroundEnabled
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** A fill of the clock card, in the order of the tiles of "Card background", after "None" (D-44, D-52). */
enum class ClockCardFillOption(val fill: ClockCardFill, @StringRes val labelRes: Int) {
    GLASS(ClockCardFill.GLASS, R.string.home_clock_card_fill_glass),
    SOLID(ClockCardFill.SOLID, R.string.home_clock_card_fill_solid);

    companion object {
        /** What the clock of [uiState] is made of now; null for a clock with no card. */
        fun markedFor(uiState: MainUiState): ClockCardFillOption? {
            if (!uiState.isClockBackgroundEnabled) return null
            val isGlass = ClockCardFill.fromKey(uiState.clockCardFill).isGlass(uiState.isHazeEnabled)
            return if (isGlass) GLASS else SOLID
        }
    }
}
