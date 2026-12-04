package dev.mnascimentos.aureole.feature.home.components.clock.model

import androidx.annotation.StringRes
import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.model.clockLargeLacksRoom
import dev.mnascimentos.aureole.core.data.model.ClockLine
import dev.mnascimentos.aureole.core.data.model.ClockTextSize

/** A text size of the clock, in the order of the segmented control of "Text size" (clock-round-10-2 RF-06). */
enum class ClockTextSizeOption(val size: ClockTextSize, @StringRes val labelRes: Int) {
    SMALL(ClockTextSize.SMALL, R.string.home_clock_text_size_small),
    MEDIUM(ClockTextSize.MEDIUM, R.string.home_clock_text_size_medium),
    LARGE(ClockTextSize.LARGE, R.string.home_clock_text_size_large);

    companion object {
        /** Segment of the saved [key]; an unknown key reads as Medium, as the clock draws it. */
        fun indexOfKey(key: String): Int = entries.indexOfFirst { it.size == ClockTextSize.fromKey(key) }
    }
}

/**
 * The room the edited clock has on the home, for the "No room to grow" notice (clock-round-10-2 RF-10).
 *
 * @property size Size of the clock on the home; null while it was never measured (no notice then).
 * @property hasFreeHeight The clock of the list header (no grid item id): its height follows its lines, so only the
 * width counts; the height measured at the current size would give a false notice.
 * @property sidePaddingDp Room on each side of the text inside the card.
 */
data class ClockRoom(
    val size: DpSize?,
    val hasFreeHeight: Boolean,
    val sidePaddingDp: Float
)

/**
 * Whether the editor shows "No room to grow" under "Text size": Large is picked and the clock, in [room], cannot
 * reach 120% of the ceiling (D-10 B). Never without a measured size.
 */
fun showsNoRoomToGrow(
    textSizeKey: String,
    room: ClockRoom,
    lines: List<ClockLine>,
    fontScale: Float,
    isTwelveHour: Boolean
): Boolean {
    val size = room.size ?: return false
    if (ClockTextSize.fromKey(textSizeKey) != ClockTextSize.LARGE) return false
    return clockLargeLacksRoom(
        lines = lines,
        maxTextWidthDp = size.width.value - room.sidePaddingDp * 2,
        maxHeightDp = if (room.hasFreeHeight) Float.POSITIVE_INFINITY else size.height.value,
        fontScale = fontScale,
        isTwelveHour = isTwelveHour
    )
}
