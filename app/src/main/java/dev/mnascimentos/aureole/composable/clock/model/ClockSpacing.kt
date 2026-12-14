package dev.mnascimentos.aureole.composable.clock.model

import dev.mnascimentos.aureole.core.data.model.ClockLine
import kotlin.math.max

/*
 * Everything in the clock card is a share of the time size (relogio-home-sheet D-08), so the card keeps the same
 * organization at any size the user gives it on the grid. The shares are the tokens of `seletores-relogio` D-10 at
 * the large time size (68): `medium` 16 dp of edge, `radiusLarge` 24 dp of corner, message 15 sp and date 14 sp.
 */
private const val REFERENCE_TIME_SP = 68f
private const val EDGE_SHARE = 16f / REFERENCE_TIME_SP
private const val RADIUS_SHARE = 24f / REFERENCE_TIME_SP
private const val GREETING_SHARE = 15f / REFERENCE_TIME_SP
private const val DATE_SHARE = 14f / REFERENCE_TIME_SP

/** Legibility floors: secondary text never under 11 sp, edge never under `xSmall` (8 dp), corner `radiusSmall`. */
const val CLOCK_MIN_TEXT_SP = 11f
const val CLOCK_MIN_EDGE_DP = 8f
const val CLOCK_MIN_RADIUS_DP = 12f

/**
 * The gap the eye sees between two lines of the clock, from the foot of one to the capitals of the next, as a share
 * of the time size: the same between the message and the time as between the time and the date (clock-round-13
 * D-16). It is the middle of what the two used to be in the launcher font (about 13 dp above the time and 16 dp
 * below it at the large size; other fonts were further apart), so a clock with the three lines keeps its height.
 * Never under [CLOCK_MIN_VISIBLE_GAP_DP], so a small clock keeps its lines apart (RF-B4).
 */
private const val VISIBLE_GAP_SHARE = 0.22f
const val CLOCK_MIN_VISIBLE_GAP_DP = 2f

/**
 * Empty room a trimmed line keeps above its capitals and below its baseline, as a share of its own text size.
 * Measured on Istok Web, the launcher font (ascent 1.006 em, descent 0.433 em, capitals 0.70 em), which every line
 * type shares once trimmed: about 0.09 em above and 0.29 em below (clock-round-10 RF-07, D-23).
 */
private const val LINE_TOP_ROOM_SHARE = 0.09f
private const val LINE_BOTTOM_ROOM_SHARE = 0.29f

/** The digits of the launcher font stand this far under the baseline of its letters, as a share of the time size. */
private const val TIME_FOOT_SHARE = 0.017f

/**
 * Sizes of a clock card drawn with the time at [timeSp]: message and date sizes (sp), the edge room, the corner
 * radius and the gap the eye sees between two lines ([visibleGapDp], dp).
 */
data class ClockMetrics(
    val timeSp: Float,
    val greetingSp: Float,
    val dateSp: Float,
    val edgeDp: Float,
    val radiusDp: Float,
    val visibleGapDp: Float
)

/** The [ClockMetrics] of a card whose time is [timeSp]: every size a share of it, with the legibility floors. */
fun clockMetrics(timeSp: Float): ClockMetrics = ClockMetrics(
    timeSp = timeSp,
    greetingSp = max(timeSp * GREETING_SHARE, CLOCK_MIN_TEXT_SP),
    dateSp = max(timeSp * DATE_SHARE, CLOCK_MIN_TEXT_SP),
    edgeDp = max(timeSp * EDGE_SHARE, CLOCK_MIN_EDGE_DP),
    radiusDp = max(timeSp * RADIUS_SHARE, CLOCK_MIN_RADIUS_DP),
    visibleGapDp = max(timeSp * VISIBLE_GAP_SHARE, CLOCK_MIN_VISIBLE_GAP_DP)
)

/**
 * The space between the trimmed lines [upper] and [lower] in the launcher font, in dp with the [fontScale]: what is
 * missing, after the room each line keeps around its glyphs, for the visible gap to be [ClockMetrics.visibleGapDp].
 * Negative when the font already leaves more than that. It estimates the height of the card
 * (`clockCardHeightDp`); the card draws the gap from the font it measures (`clockLineGap`).
 */
fun clockLineGapDp(upper: ClockLine, lower: ClockLine, metrics: ClockMetrics, fontScale: Float = 1f): Float {
    val foot = if (upper == ClockLine.TIME) TIME_FOOT_SHARE else 0f
    val rooms = metrics.textSp(upper) * (LINE_BOTTOM_ROOM_SHARE - foot) + metrics.textSp(lower) * LINE_TOP_ROOM_SHARE
    return metrics.visibleGapDp - rooms * fontScale
}

/**
 * Room added above the first line so the visible top margin (card edge to the capitals of the first line) matches
 * the visible bottom one (baseline of the last line to the card edge), the bottom being the measure
 * (clock-round-10 RF-07): the font leaves more room below a line than above it. Negative when the first line is
 * much bigger than the last (time on top of the date): the top edge then shrinks. In dp, with the [fontScale].
 */
fun clockTopBalanceDp(lines: List<ClockLine>, metrics: ClockMetrics, fontScale: Float = 1f): Float {
    val first = lines.firstOrNull() ?: return 0f
    val last = lines.last()
    val balance = metrics.textSp(last) * LINE_BOTTOM_ROOM_SHARE - metrics.textSp(first) * LINE_TOP_ROOM_SHARE
    return balance * fontScale
}

/** Text size of [line] in this card, in sp. */
fun ClockMetrics.textSp(line: ClockLine): Float = when (line) {
    ClockLine.TIME -> timeSp
    ClockLine.DATE -> dateSp
    ClockLine.MESSAGE -> greetingSp
}
