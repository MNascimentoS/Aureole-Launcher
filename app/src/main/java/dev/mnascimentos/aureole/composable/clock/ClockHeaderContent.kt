package dev.mnascimentos.aureole.composable.clock

import android.graphics.Typeface
import android.view.View
import android.widget.TextClock
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderContentParams
import dev.mnascimentos.aureole.composable.clock.model.ClockLineRooms
import dev.mnascimentos.aureole.composable.clock.model.ClockTimeDisplayParams
import dev.mnascimentos.aureole.composable.clock.model.DATE_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.DATE_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.GREETING_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.GREETING_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.TIME_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.TIME_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.clockCenterShift
import dev.mnascimentos.aureole.composable.clock.model.clockLineGap
import dev.mnascimentos.aureole.composable.clock.model.resolveClockSizing
import dev.mnascimentos.aureole.composable.clock.model.shownLines
import dev.mnascimentos.aureole.composable.clock.model.topPaddingDp
import dev.mnascimentos.aureole.core.data.model.ClockFontChoice
import dev.mnascimentos.aureole.core.data.model.ClockLayout
import dev.mnascimentos.aureole.core.data.model.ClockLine
import dev.mnascimentos.aureole.core.data.model.resolveClockFont
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.model.FONT_KEY_LAUNCHER
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import kotlin.math.roundToInt

private const val GREETING_CROSSFADE_DURATION_MS = 500

@Composable
internal fun ClockHeaderContent(params: ClockHeaderContentParams) {
    // Every size is a share of the time, so the card looks the same at any size on the grid.
    val sizing = params.sizing
    val font = resolveClockFont(params.fontFamily, params.isFontBold)
    val (format12, format24) = ClockHeaderUtils.resolveClockTimeFormats(params.timeFormat)
    val timeParams = ClockTimeDisplayParams(
        colorPrimary = params.colorPrimary,
        textSizePx = sizing.textSizePx,
        format12 = format12,
        format24 = format24,
        typeface = font.timeTypeface(),
        alignment = params.alignment
    )
    val datePattern = ClockHeaderUtils.resolveClockDatePattern(params.dateFormat, LocalConfiguration.current.locales[0])

    // Each line keeps its own height, even when the card is shorter than the estimate: a line is never squeezed
    // into the next one; what does not fit is clipped by the card, centered.
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().wrapContentHeight(unbounded = true)) {
        // One line each, never wider than the card: the widest time and date the clock can show set their sizes.
        val sizes = ClockLineSizes(
            messageSp = sizing.metrics.greetingSp,
            timeSp = rememberFittedTimeSp(timeParams, constraints.maxWidth),
            dateSp = rememberFittedDateSp(datePattern, sizing.metrics.dateSp, font.dateTypeface(), constraints.maxWidth)
        )
        ClockLines(params = params, time = timeParams, datePattern = datePattern, sizes = sizes)
    }
}

/** The lines of the clock, top to bottom, at the same visible distance from each other. */
@Composable
private fun ClockLines(
    params: ClockHeaderContentParams,
    time: ClockTimeDisplayParams,
    datePattern: String,
    sizes: ClockLineSizes
) {
    val (horizontalAlignment, textAlign) = ClockHeaderUtils.resolveClockAlignments(params.alignment)
    val font = resolveClockFont(params.fontFamily, params.isFontBold)
    val dateTypeface = font.dateTypeface()
    val rooms = rememberClockLineRooms(font, sizes)
    val density = LocalDensity.current
    val visibleGapPx = with(density) { params.sizing.metrics.visibleGapDp.dp.toPx() }
    // The lines follow the layout, top to bottom; the message only shows when it fits (resolveClockSizing).
    val lines = params.sizing.shownLines(params.layout.lines)
    Column(
        modifier = Modifier.fillMaxWidth().offset { IntOffset(0, centerShiftPx(params, lines, rooms)) },
        horizontalAlignment = horizontalAlignment
    ) {
        lines.forEachIndexed { index, line ->
            // Keyed by line, so a layout change moves the TextClocks instead of rebuilding them.
            key(line) {
                // The lines are trimmed, but each font leaves its own room around the letters: the space above a
                // line is what is missing for the gap the eye sees to be the same between every pair of lines.
                val gapPx = lines.getOrNull(index - 1)?.let { clockLineGap(visibleGapPx, rooms.of(it), rooms.of(line)) }
                Box(modifier = Modifier.lineGap(with(density) { (gapPx ?: 0f).toDp() })) {
                    when (line) {
                        ClockLine.MESSAGE -> ClockGreetingDisplay(
                            greeting = params.greeting,
                            greetingSizeSp = sizes.messageSp,
                            font = font,
                            textColor = params.composeTextColor,
                            textAlign = textAlign
                        )
                        ClockLine.TIME -> ClockTimeTextClock(time, sizes.timeSp)
                        ClockLine.DATE -> ClockDateDisplay(
                            datePattern = datePattern,
                            dateSizeSp = sizes.dateSp,
                            dateTypeface = dateTypeface,
                            textColor = params.composeTextColor,
                            textAlign = textAlign
                        )
                    }
                }
            }
        }
    }
}

/** [clockCenterShift] of these [lines] in the paddings the card gives them (`ClockHeader`). */
private fun Density.centerShiftPx(
    params: ClockHeaderContentParams,
    lines: List<ClockLine>,
    rooms: ClockLineRooms
): Int {
    if (lines.isEmpty()) return 0
    return clockCenterShift(
        topPadding = params.sizing.topPaddingDp(params.layout.lines, fontScale).dp.toPx(),
        bottomPadding = params.sizing.metrics.edgeDp.dp.toPx(),
        first = rooms.of(lines.first()),
        last = rooms.of(lines.last())
    ).roundToInt()
}

/** The message line, in the clock's family and in [ClockFontChoice.messageWeight] (bold with the switch). */
@Composable
private fun ClockGreetingDisplay(
    greeting: String,
    greetingSizeSp: Float,
    font: ClockFontChoice,
    textColor: Color,
    textAlign: TextAlign
) {
    val fontFamily = font.fontFamily()
    val fontWeight = font.messageWeight
    Crossfade(
        modifier = Modifier.trimVerticalBands(GREETING_TRIM_TOP, GREETING_TRIM_BOTTOM),
        targetState = greeting,
        animationSpec = tween(GREETING_CROSSFADE_DURATION_MS),
        label = "greeting_fade"
    ) { currentGreeting ->
        AureoleText(
            text = currentGreeting,
            color = textColor,
            format = AureoleTextFormatParams(
                fontSize = greetingSizeSp.sp,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                textAlign = textAlign,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        )
    }
}

/** The date, already fitted to the width ([dateSizeSp]). */
@Composable
private fun ClockDateDisplay(
    datePattern: String,
    dateSizeSp: Float,
    dateTypeface: Typeface,
    textColor: Color,
    textAlign: TextAlign
) {
    // Null follows the phone's zone, changes included; a preview pins it.
    val timeZoneId = if (LocalInspectionMode.current) CLOCK_PREVIEW_TIME_ZONE else null
    AndroidView(
        modifier = Modifier.trimVerticalBands(DATE_TRIM_TOP, DATE_TRIM_BOTTOM),
        factory = { ctx ->
            TextClock(ctx).apply {
                keepOnOneLine()
                timeZone = timeZoneId
                format12Hour = datePattern
                format24Hour = datePattern
                textSize = dateSizeSp
                typeface = dateTypeface
                setTextColor(textColor.toArgb())
                textAlignment = when (textAlign) {
                    TextAlign.Center -> View.TEXT_ALIGNMENT_CENTER
                    TextAlign.End, TextAlign.Right -> View.TEXT_ALIGNMENT_TEXT_END
                    else -> View.TEXT_ALIGNMENT_TEXT_START
                }
            }
        },
        update = { clock ->
            clock.format12Hour = datePattern
            clock.format24Hour = datePattern
            clock.textSize = dateSizeSp
            clock.typeface = dateTypeface
            clock.setTextColor(textColor.toArgb())
            clock.textAlignment = when (textAlign) {
                TextAlign.Center -> View.TEXT_ALIGNMENT_CENTER
                TextAlign.End, TextAlign.Right -> View.TEXT_ALIGNMENT_TEXT_END
                else -> View.TEXT_ALIGNMENT_TEXT_START
            }
        }
    )
}

/** The time, already fitted to the width ([sizeSp]). */
@Composable
private fun ClockTimeTextClock(params: ClockTimeDisplayParams, sizeSp: Float) {
    val textClockAlignment = when (params.alignment.uppercase()) {
        "CENTER" -> View.TEXT_ALIGNMENT_CENTER
        "END", "RIGHT" -> View.TEXT_ALIGNMENT_TEXT_END
        else -> View.TEXT_ALIGNMENT_TEXT_START
    }
    // Null follows the phone's zone, changes included; a preview pins it.
    val timeZoneId = if (LocalInspectionMode.current) CLOCK_PREVIEW_TIME_ZONE else null
    AndroidView(
        modifier = Modifier.trimVerticalBands(TIME_TRIM_TOP, TIME_TRIM_BOTTOM),
        factory = { ctx ->
            TextClock(ctx).apply {
                keepOnOneLine()
                timeZone = timeZoneId
                format12Hour = params.format12
                format24Hour = params.format24
                textSize = sizeSp
                setTextColor(params.colorPrimary)
                typeface = params.typeface
                textAlignment = textClockAlignment
            }
        },
        update = { clock ->
            clock.format12Hour = params.format12
            clock.format24Hour = params.format24
            clock.textSize = sizeSp
            clock.setTextColor(params.colorPrimary)
            clock.typeface = params.typeface
            clock.textAlignment = textClockAlignment
        }
    )
}

/**
 * One line, laid out at the view's own width. A plain single-line TextView scrolls horizontally: it lays the text out
 * about a million pixels wide and centers or ends it through a huge `scrollX`, set at its last pre-draw. When the
 * width changes (another font, size or weight) or the view is drawn in a scaled layer (the editor preview), that
 * offset lands off and the end of the time is cut ("00:5"). Without horizontal scrolling the
 * alignment comes from the layout itself and `scrollX` stays 0; the text always fits, sized by [rememberFittedLineSp].
 */
private fun TextClock.keepOnOneLine() {
    isSingleLine = true
    setHorizontallyScrolling(false)
}

@AureolePreview
@Composable
private fun ClockHeaderContentPreview() {
    AureoleLauncherTheme {
        ClockHeaderContent(
            params = ClockHeaderContentParams(
                sizing = resolveClockSizing(
                    ClockLayout.MSG_TIME_DATE.lines,
                    maxTextWidthDp = 300f,
                    maxHeightDp = 152f
                ),
                colorPrimary = android.graphics.Color.WHITE,
                composeTextColor = Color.White,
                greeting = "Boa tarde",
                layout = ClockLayout.MSG_TIME_DATE,
                alignment = "CENTER",
                fontFamily = FONT_KEY_LAUNCHER,
                timeFormat = "12H",
                dateFormat = "DEFAULT"
            )
        )
    }
}

@AureolePreview
@Composable
private fun ClockHeaderContentDateOnTopPreview() {
    AureoleLauncherTheme {
        ClockHeaderContent(
            params = ClockHeaderContentParams(
                sizing = resolveClockSizing(
                    ClockLayout.DATE_ON_TOP.lines,
                    maxTextWidthDp = 300f,
                    maxHeightDp = 152f
                ),
                colorPrimary = android.graphics.Color.WHITE,
                composeTextColor = Color.White,
                greeting = "Bom dia",
                layout = ClockLayout.DATE_ON_TOP,
                alignment = "START",
                fontFamily = FONT_KEY_LAUNCHER,
                timeFormat = "24H",
                dateFormat = "DEFAULT"
            )
        )
    }
}
