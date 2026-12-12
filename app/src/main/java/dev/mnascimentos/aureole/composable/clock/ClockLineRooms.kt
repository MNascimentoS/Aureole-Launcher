package dev.mnascimentos.aureole.composable.clock

import android.content.Context
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.text.TextPaint
import android.text.format.DateFormat
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import dev.mnascimentos.aureole.composable.clock.model.ClockLineRoom
import dev.mnascimentos.aureole.composable.clock.model.ClockLineRooms
import dev.mnascimentos.aureole.composable.clock.model.ClockTimeDisplayParams
import dev.mnascimentos.aureole.composable.clock.model.DATE_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.DATE_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.GREETING_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.GREETING_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.TIME_TRIM_BOTTOM
import dev.mnascimentos.aureole.composable.clock.model.TIME_TRIM_TOP
import dev.mnascimentos.aureole.composable.clock.model.clockDateSamples
import dev.mnascimentos.aureole.composable.clock.model.clockLineRoom
import dev.mnascimentos.aureole.composable.clock.model.clockTimeSamples
import dev.mnascimentos.aureole.core.data.model.ClockFontChoice
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS

/** A capital and a digit are as tall as each other in the fonts of the catalog: either marks the top of the ink. */
private const val INK_TOP_SAMPLE = "0"

/**
 * What marks the foot of the ink: a flat-footed digit in the time, a capital in the message and the date. They are
 * not the same: the digits of the launcher font sit a little under the baseline the letters stand on.
 */
private const val DIGIT_FOOT_SAMPLE = "1"
private const val LETTER_FOOT_SAMPLE = "H"

/** How a kind of line is trimmed ([top] and [bottom], shares of its height) and what marks the foot of its ink. */
private data class ClockLineCut(val top: Float, val bottom: Float, val footSample: String)

private val TimeCut = ClockLineCut(TIME_TRIM_TOP, TIME_TRIM_BOTTOM, DIGIT_FOOT_SAMPLE)
private val DateCut = ClockLineCut(DATE_TRIM_TOP, DATE_TRIM_BOTTOM, LETTER_FOOT_SAMPLE)
private val MessageCut = ClockLineCut(GREETING_TRIM_TOP, GREETING_TRIM_BOTTOM, LETTER_FOOT_SAMPLE)

/** Sizes, in sp, the three lines of a clock are drawn at (the time and the date already fitted to the width). */
internal data class ClockLineSizes(val messageSp: Float, val timeSp: Float, val dateSp: Float)

/** The size of the time that fits [maxWidthPx] on one line: a wide font in 12 h never wraps the AM/PM. */
@Composable
internal fun rememberFittedTimeSp(params: ClockTimeDisplayParams, maxWidthPx: Int): Float {
    val pattern = if (DateFormat.is24HourFormat(LocalContext.current)) params.format24 else params.format12
    val locale = LocalConfiguration.current.locales[0]
    val samples = remember(pattern, locale) { clockTimeSamples(pattern, locale) }
    return rememberFittedLineSp(params.textSizePx, params.typeface, maxWidthPx, samples)
}

/** The size of the date that fits [maxWidthPx] on one line: the widest weekday and month of the pattern set it. */
@Composable
internal fun rememberFittedDateSp(datePattern: String, dateSp: Float, typeface: Typeface, maxWidthPx: Int): Float {
    val locale = LocalConfiguration.current.locales[0]
    val samples = remember(datePattern, locale) { clockDateSamples(datePattern, locale) }
    return rememberFittedLineSp(dateSp, typeface, maxWidthPx, samples)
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

/**
 * The empty room each line of the clock keeps around its ink once trimmed, measured in the clock's [font] at
 * [sizes]: the time and the date as a text view lays them out, the message as the text layout does. The gaps
 * between the lines are worked out from it, so they look the same in any font (clock-round-13 D-16).
 */
@Composable
internal fun rememberClockLineRooms(font: ClockFontChoice, sizes: ClockLineSizes): ClockLineRooms {
    val context = LocalContext.current
    val timeTypeface = font.timeTypeface()
    val dateTypeface = font.dateTypeface()
    val message = rememberMessageRoom(font, sizes.messageSp)
    return remember(sizes, context, timeTypeface, dateTypeface, message) {
        ClockLineRooms(
            message = message,
            time = textClockRoom(context, timeTypeface, sizes.timeSp, TimeCut),
            date = textClockRoom(context, dateTypeface, sizes.dateSp, DateCut)
        )
    }
}

/**
 * Room of a one-line `TextClock` in [typeface] at [sizeSp], trimmed by [cut]. Read from a text view set up as the
 * clock's and measured, not worked out from the font: the height and the baseline a view gives a line are the
 * platform's own.
 */
private fun textClockRoom(context: Context, typeface: Typeface, sizeSp: Float, cut: ClockLineCut): ClockLineRoom {
    val view = TextView(context).apply {
        isSingleLine = true
        setHorizontallyScrolling(false)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        this.typeface = typeface
        text = INK_TOP_SAMPLE
    }
    val unbounded = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
    view.measure(unbounded, unbounded)
    return lineRoom(view.measuredHeight.toFloat(), view.baseline.toFloat(), view.paint, cut)
}

/** Room of the message line: its height and baseline come from the text layout, its ink from the font. */
@Composable
private fun rememberMessageRoom(font: ClockFontChoice, sizeSp: Float): ClockLineRoom {
    val density = LocalDensity.current
    val resolver = LocalFontFamilyResolver.current
    val measurer = rememberTextMeasurer()
    val family = font.fontFamily()
    val weight = font.messageWeight
    val style = AureoleDS.typography.text.copy(fontSize = sizeSp.sp, fontFamily = family, fontWeight = weight)
    return remember(style, density, resolver) {
        val layout = measurer.measure(text = INK_TOP_SAMPLE, style = style, maxLines = 1)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = resolver.resolve(family, weight).value as? Typeface ?: Typeface.DEFAULT
            textSize = with(density) { sizeSp.sp.toPx() }
        }
        lineRoom(layout.size.height.toFloat(), layout.firstBaseline, paint, MessageCut)
    }
}

/** The room of a line [height] pixels tall with its [baseline] that far from its top, drawn with [paint]. */
private fun lineRoom(height: Float, baseline: Float, paint: Paint, cut: ClockLineCut): ClockLineRoom = clockLineRoom(
    height = height,
    inkTop = baseline + inkBounds(paint, INK_TOP_SAMPLE).top,
    inkBottom = baseline + inkBounds(paint, cut.footSample).bottom,
    trimTop = cut.top,
    trimBottom = cut.bottom
)

/** Where the ink of [sample] starts and ends, in pixels from the baseline (negative above it). */
private fun inkBounds(paint: Paint, sample: String): Rect {
    val bounds = Rect()
    paint.getTextBounds(sample, 0, sample.length, bounds)
    return bounds
}
