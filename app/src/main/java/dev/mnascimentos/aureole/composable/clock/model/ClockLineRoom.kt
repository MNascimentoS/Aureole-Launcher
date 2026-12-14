package dev.mnascimentos.aureole.composable.clock.model

import dev.mnascimentos.aureole.core.data.model.ClockLine
import kotlin.math.roundToInt

/**
 * Empty room a trimmed clock line still keeps around what is drawn, in pixels: [top] above its capitals or digits,
 * [bottom] below the foot of its letters or digits. It depends on the font, so it is measured
 * (`rememberClockLineRooms`).
 */
data class ClockLineRoom(val top: Float, val bottom: Float)

/**
 * The room of a line [height] pixels tall, whose capitals start [inkTop] pixels from its top and stand [inkBottom]
 * pixels from its top, once `trimVerticalBands` took [trimTop] and [trimBottom] (shares of the height, in whole
 * pixels as it does) off it.
 */
fun clockLineRoom(height: Float, inkTop: Float, inkBottom: Float, trimTop: Float, trimBottom: Float): ClockLineRoom =
    ClockLineRoom(
        top = inkTop - (height * trimTop).roundToInt(),
        bottom = height - inkBottom - (height * trimBottom).roundToInt()
    )

/** The rooms of the three kinds of line of a clock, measured in its font and sizes. */
data class ClockLineRooms(val message: ClockLineRoom, val time: ClockLineRoom, val date: ClockLineRoom) {
    fun of(line: ClockLine): ClockLineRoom = when (line) {
        ClockLine.MESSAGE -> message
        ClockLine.TIME -> time
        ClockLine.DATE -> date
    }
}

/**
 * How far down to move the lines of a card, in pixels, so the margins the eye sees are the same: from the top edge to
 * the ink of the [first] line and from the ink of the [last] one to the bottom edge. The card is padded by
 * [topPadding] and [bottomPadding], worked out for the launcher font; other fonts leave other rooms (D-46).
 */
fun clockCenterShift(
    topPadding: Float,
    bottomPadding: Float,
    first: ClockLineRoom,
    last: ClockLineRoom
): Float = (bottomPadding + last.bottom - topPadding - first.top) / 2f

/**
 * The space to put between two trimmed lines so the gap the eye sees, from the foot of [upper] to the capitals
 * of [lower], is [visibleGap] (all in pixels). Negative when the font already leaves more room than that: the lower
 * line is pulled up. With it the message, the time and the date sit at the same distance from each other in any
 * font (clock-round-13 D-16).
 */
fun clockLineGap(visibleGap: Float, upper: ClockLineRoom, lower: ClockLineRoom): Float =
    visibleGap - upper.bottom - lower.top
