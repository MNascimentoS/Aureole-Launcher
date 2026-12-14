package dev.mnascimentos.aureole.feature.home.components.clock.model

import androidx.annotation.StringRes
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ClockCardFill
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.isClockBackgroundEnabled
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** A fill of the clock card, in the order of the segmented control of "Card background" (D-44). */
enum class ClockCardFillOption(val fill: ClockCardFill, @StringRes val labelRes: Int) {
    GLASS(ClockCardFill.GLASS, R.string.home_clock_card_fill_glass),
    SOLID(ClockCardFill.SOLID, R.string.home_clock_card_fill_solid);

    companion object {
        /** Segment of what the clock of [uiState] draws now; -1, none, for a clock with no card. */
        fun indexFor(uiState: MainUiState): Int {
            if (!uiState.isClockBackgroundEnabled) return -1
            val isGlass = ClockCardFill.fromKey(uiState.clockCardFill).isGlass(uiState.isHazeEnabled)
            return (if (isGlass) GLASS else SOLID).ordinal
        }
    }
}
