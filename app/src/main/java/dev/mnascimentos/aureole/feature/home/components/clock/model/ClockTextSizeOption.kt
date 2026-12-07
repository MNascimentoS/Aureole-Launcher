package dev.mnascimentos.aureole.feature.home.components.clock.model

import androidx.annotation.StringRes
import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.model.ClockFit
import dev.mnascimentos.aureole.composable.clock.model.clockLargeLacksRoom
import dev.mnascimentos.aureole.composable.clock.model.resolveClockSizing
import dev.mnascimentos.aureole.composable.clock.model.timeIsShrunk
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
 * How the edited clock writes its time, for the "No room to grow" notice.
 *
 * @property fontScale The system font scale.
 * @property isTwelveHour The time shows the AM/PM.
 * @property widestDpAt Width, in dp, of the widest time the clock can show, in its font and weight, at a size in sp;
 * zero when unknown (nothing measured: only the Large rule counts).
 */
data class ClockTimeText(
    val fontScale: Float,
    val isTwelveHour: Boolean,
    val widestDpAt: (Float) -> Float = { 0f }
)

/**
 * Whether the editor shows "No room to grow" under "Text size": Large is picked and the clock, in [room], cannot
 * reach 120% of the ceiling (clock-round-10-2 D-10 B); or, at any size, the time in its font does not fit the card
 * at the size picked and the card shrinks it to fit (clock-round-13 RF-05, D-05 B), by the same rule the card uses
 * ([timeIsShrunk]). Never without a measured size.
 */
fun showsNoRoomToGrow(
    textSizeKey: String,
    room: ClockRoom,
    lines: List<ClockLine>,
    text: ClockTimeText
): Boolean {
    val size = room.size ?: return false
    val textSize = ClockTextSize.fromKey(textSizeKey)
    val maxTextWidthDp = size.width.value - room.sidePaddingDp * 2
    val maxHeightDp = if (room.hasFreeHeight) Float.POSITIVE_INFINITY else size.height.value
    val lacksRoom = textSize == ClockTextSize.LARGE && clockLargeLacksRoom(
        lines = lines,
        maxTextWidthDp = maxTextWidthDp,
        maxHeightDp = maxHeightDp,
        fontScale = text.fontScale,
        isTwelveHour = text.isTwelveHour
    )
    if (lacksRoom) return true
    val timeSp = resolveClockSizing(
        lines,
        maxTextWidthDp,
        maxHeightDp,
        ClockFit(text.fontScale, text.isTwelveHour, textSize)
    ).textSizePx
    return timeIsShrunk(timeSp, text.widestDpAt(timeSp), maxTextWidthDp)
}
