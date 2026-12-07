package dev.mnascimentos.aureole.composable.clock

import android.graphics.Typeface
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.sp
import dev.mnascimentos.aureole.composable.clock.model.CLOCK_TIME_PATTERN_12H
import dev.mnascimentos.aureole.composable.clock.model.ClockFit
import dev.mnascimentos.aureole.composable.clock.model.ResolvedClockConfig
import dev.mnascimentos.aureole.composable.clock.model.clockDateSamples
import dev.mnascimentos.aureole.composable.clock.model.clockTimeSamples
import dev.mnascimentos.aureole.composable.clock.model.resolveClockSizing
import dev.mnascimentos.aureole.composable.clock.model.shownLines
import dev.mnascimentos.aureole.core.data.model.ClockLine
import dev.mnascimentos.aureole.core.data.model.resolveClockFont
import dev.mnascimentos.aureole.core.data.model.resolveClockLayout
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS

/**
 * Width, in dp, of the text the clock [config] writes in a card of [size] on the home ([hasFreeHeight]: the list
 * header, whose height follows its lines): its widest line, message, time or date, at the sizes the card gives them.
 * Time and date are measured over every hour, weekday and month, so the width does not move with the clock. The
 * editor preview of a clock without a card grows this text to its column (clock-round-13 RF-12).
 */
@Composable
internal fun rememberClockTextWidthDp(config: ResolvedClockConfig, size: DpSize, hasFreeHeight: Boolean): Float {
    val density = LocalDensity.current
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    val sidePadding = AureoleDS.dimens.large
    val greeting = clockGreeting(
        resolveClockLayout(config.style, config.message).message,
        config.customGreeting,
        currentHourGreeting()
    )
    val font = resolveClockFont(config.fontFamily, config.isFontBold)
    val timeTypeface = font.timeTypeface()
    val dateTypeface = font.dateTypeface()
    val fontFamily = font.fontFamily()
    val measurer = rememberTextMeasurer()
    return remember(
        config, size, hasFreeHeight, density, locale, is24Hour, greeting, timeTypeface, dateTypeface, fontFamily
    ) {
        val lines = resolveClockLayout(config.style, config.message).layout.lines
        val roomDp = size.width.value - sidePadding.value * 2
        val timePattern = ClockHeaderUtils.resolveClockTimePattern(config.timeFormat, is24Hour)
        val sizing = resolveClockSizing(
            lines = lines,
            maxTextWidthDp = roomDp,
            maxHeightDp = if (hasFreeHeight) Float.POSITIVE_INFINITY else size.height.value,
            fit = ClockFit(density.fontScale, timePattern == CLOCK_TIME_PATTERN_12H, config.textSize)
        )
        val roomPx = roomDp * density.density
        val toPx: (Float) -> Float = { with(density) { it.sp.toPx() } }
        fun fittedWidthPx(sizeSp: Float, samples: List<String>, typeface: Typeface): Float {
            val fitted = fittedSizeSp(sizeSp, samples, typeface, roomPx, toPx)
            return widestWidthPx(samples, typeface, toPx(fitted))
        }
        val widestPx = sizing.shownLines(lines).maxOfOrNull { line ->
            when (line) {
                ClockLine.TIME -> fittedWidthPx(sizing.textSizePx, clockTimeSamples(timePattern, locale), timeTypeface)
                ClockLine.DATE -> fittedWidthPx(
                    sizing.metrics.dateSp,
                    clockDateSamples(ClockHeaderUtils.resolveClockDatePattern(config.dateFormat, locale), locale),
                    dateTypeface
                )
                ClockLine.MESSAGE -> measurer.measure(
                    text = greeting,
                    style = TextStyle(
                        fontSize = sizing.metrics.greetingSp.sp,
                        fontFamily = fontFamily,
                        fontWeight = font.messageWeight
                    ),
                    maxLines = 1
                ).size.width.toFloat().coerceAtMost(roomPx)
            }
        } ?: 0f
        widestPx / density.density
    }
}
