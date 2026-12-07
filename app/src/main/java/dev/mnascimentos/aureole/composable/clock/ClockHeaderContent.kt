package dev.mnascimentos.aureole.composable.clock

import android.graphics.Typeface
import android.text.format.DateFormat
import android.view.View
import android.widget.TextClock
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderContentParams
import dev.mnascimentos.aureole.composable.clock.model.ClockTimeDisplayParams
import dev.mnascimentos.aureole.composable.clock.model.DATE_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.DATE_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.GREETING_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.GREETING_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.TIME_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.TIME_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.clockDateSamples
import dev.mnascimentos.aureole.composable.clock.model.clockSpacing
import dev.mnascimentos.aureole.composable.clock.model.clockTimeSamples
import dev.mnascimentos.aureole.composable.clock.model.gapDp
import dev.mnascimentos.aureole.composable.clock.model.resolveClockSizing
import dev.mnascimentos.aureole.composable.clock.model.shownLines
import dev.mnascimentos.aureole.core.data.model.ClockFontChoice
import dev.mnascimentos.aureole.core.data.model.ClockLayout
import dev.mnascimentos.aureole.core.data.model.ClockLine
import dev.mnascimentos.aureole.core.data.model.resolveClockFont
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.model.FONT_KEY_LAUNCHER
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

private const val GREETING_CROSSFADE_DURATION_MS = 500

@Composable
internal fun ClockHeaderContent(params: ClockHeaderContentParams) {
    val (horizontalAlignment, textAlign) = ClockHeaderUtils.resolveClockAlignments(params.alignment)

    // Every size is a share of the time (D-08), so the card looks the same at any size on the grid.
    val sizing = params.sizing
    val greetingSize = sizing.metrics.greetingSp
    val dateSize = sizing.metrics.dateSp

    val font = resolveClockFont(params.fontFamily, params.isFontBold)
    val dateTypeface = font.dateTypeface()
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
    // into the next one (RF-B4); what does not fit is clipped by the card, centered.
    Column(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(unbounded = true),
        horizontalAlignment = horizontalAlignment
    ) {
        // The lines follow the layout, top to bottom; the message only shows when it fits (resolveClockSizing).
        val lines = sizing.shownLines(params.layout.lines)
        val gaps = clockSpacing(lines).between
        lines.forEachIndexed { index, line ->
            // Keyed by line, so a layout change moves the TextClocks instead of rebuilding them.
            key(line) {
                // The space above each line comes only from clockSpacing, a share of the time: the lines are trimmed.
                val gap = gaps.getOrNull(index - 1)?.let { sizing.metrics.gapDp(it) } ?: 0f
                Box(modifier = Modifier.lineGap(gap.dp)) {
                    when (line) {
                        ClockLine.MESSAGE -> ClockGreetingDisplay(
                            greeting = params.greeting,
                            greetingSizeSp = greetingSize,
                            font = font,
                            textColor = params.composeTextColor,
                            textAlign = textAlign
                        )
                        ClockLine.TIME -> ClockTimeDisplay(params = timeParams)
                        ClockLine.DATE -> ClockDateDisplay(
                            datePattern = datePattern,
                            dateSizeSp = dateSize,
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

/** The message line, in the clock's family and in [ClockFontChoice.messageWeight] (bold with the switch, RF-04). */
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

@Composable
private fun ClockDateDisplay(
    datePattern: String,
    dateSizeSp: Float,
    dateTypeface: Typeface,
    textColor: Color,
    textAlign: TextAlign
) = BoxWithConstraints {
    val locale = LocalConfiguration.current.locales[0]
    // One line, never wider than the card: the widest weekday and month of the pattern set the size.
    val samples = remember(datePattern, locale) { clockDateSamples(datePattern, locale) }
    val fittedSp = rememberFittedLineSp(dateSizeSp, dateTypeface, constraints.maxWidth, samples)
    AndroidView(
        modifier = Modifier.trimVerticalBands(DATE_TRIM_TOP, DATE_TRIM_BOTTOM),
        factory = { ctx ->
            TextClock(ctx).apply {
                keepOnOneLine()
                format12Hour = datePattern
                format24Hour = datePattern
                textSize = fittedSp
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
            clock.textSize = fittedSp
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

@Composable
private fun ClockTimeDisplay(params: ClockTimeDisplayParams) {
    val textClockAlignment = when (params.alignment.uppercase()) {
        "CENTER" -> View.TEXT_ALIGNMENT_CENTER
        "END", "RIGHT" -> View.TEXT_ALIGNMENT_TEXT_END
        else -> View.TEXT_ALIGNMENT_TEXT_START
    }
    val pattern = if (DateFormat.is24HourFormat(LocalContext.current)) params.format24 else params.format12
    val locale = LocalConfiguration.current.locales[0]

    BoxWithConstraints {
        // One line, never wider than the card: a wide font in 12 h never wraps the AM/PM over the date.
        val samples = remember(pattern, locale) { clockTimeSamples(pattern, locale) }
        val fittedSp = rememberFittedLineSp(params.textSizePx, params.typeface, constraints.maxWidth, samples)
        ClockTimeTextClock(params, fittedSp, textClockAlignment)
    }
}

@Composable
private fun ClockTimeTextClock(params: ClockTimeDisplayParams, sizeSp: Float, textClockAlignment: Int) {
    AndroidView(
        modifier = Modifier.trimVerticalBands(TIME_TRIM_TOP, TIME_TRIM_BOTTOM),
        factory = { ctx ->
            TextClock(ctx).apply {
                keepOnOneLine()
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
 * offset lands off and the end of the time is cut ("00:5", clock-round-13 RF-05). Without horizontal scrolling the
 * alignment comes from the layout itself and `scrollX` stays 0; the text always fits, sized by [rememberFittedLineSp].
 */
private fun TextClock.keepOnOneLine() {
    isSingleLine = true
    setHorizontallyScrolling(false)
}

/**
 * [sizeSp] shrunk so the widest of [samples] (measured in [typeface]) fits [maxWidthPx] on one line
 * ([fittedSizeSp]); measured again only when one of them changes.
 */
@Composable
private fun rememberFittedLineSp(
    sizeSp: Float,
    typeface: Typeface,
    maxWidthPx: Int,
    samples: List<String>
): Float {
    val density = LocalDensity.current
    return remember(samples, sizeSp, density, typeface, maxWidthPx) {
        fittedSizeSp(sizeSp, samples, typeface, maxWidthPx.toFloat()) { with(density) { it.sp.toPx() } }
    }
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
