package dev.mnascimentos.aureole.feature.home.components.clock.model

import androidx.annotation.StringRes
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ClockCardFill
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.isClockBackgroundEnabled

/** A fill of the clock card, in the order of the tiles of "Card background", after "None". */
enum class ClockCardFillOption(val fill: ClockCardFill, @StringRes val labelRes: Int) {
    GLASS(ClockCardFill.GLASS, R.string.home_clock_card_fill_glass),
    SOLID(ClockCardFill.SOLID, R.string.home_clock_card_fill_solid);

    companion object {
        /** What the clock of [clockState] is made of now, with the launcher glass [isHazeEnabled]; null: no card. */
        fun markedFor(clockState: ClockUiState, isHazeEnabled: Boolean): ClockCardFillOption? {
            if (!clockState.isClockBackgroundEnabled) return null
            val isGlass = ClockCardFill.fromKey(clockState.clockCardFill).isGlass(isHazeEnabled)
            return if (isGlass) GLASS else SOLID
        }
    }
}
