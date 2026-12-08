package dev.mnascimentos.aureole.composable.clock.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Room kept on the side of a fitted clock line, so rounding never wraps it. */
private const val FIT_WIDTH_SHARE = 0.98f

private const val HOURS_IN_DAY = 24
private const val WIDEST_MINUTE = 58
private const val SAMPLE_YEAR = 2026
private const val FIRST_SAMPLE_DAY = 22
private const val DAYS_IN_WEEK = 7
private const val MONTHS_IN_YEAR = 12

/**
 * The size of a clock line that fits [maxWidthPx] on one line: [sizeSp] when its widest text ([widestPx], measured at
 * [sizeSp]) fits, smaller in the same proportion otherwise. The size from `resolveClockSizing` only estimates the
 * width of the time in ems; a wide font (Orbitron in 12 h at Large) would wrap the AM/PM onto a second line over the
 * date. Nothing measured (zero) keeps the size.
 */
fun fittedLineSizeSp(sizeSp: Float, widestPx: Float, maxWidthPx: Float): Float {
    val room = maxWidthPx * FIT_WIDTH_SHARE
    if (widestPx <= 0f || room <= 0f || widestPx <= room) return sizeSp
    return sizeSp * room / widestPx
}

/**
 * Whether a line of [sizeSp], whose widest text is [widest] at that size, is shrunk to fit [maxWidth]
 * ([fittedLineSizeSp]; both widths in the same unit). The editor's "No room to grow" asks it (clock-round-13 D-05 B).
 */
fun timeIsShrunk(sizeSp: Float, widest: Float, maxWidth: Float): Boolean =
    fittedLineSizeSp(sizeSp, widest, maxWidth) < sizeSp

/** The time written with [pattern] at every hour, minute 58: the widest one sizes the line. */
fun clockTimeSamples(pattern: String, locale: Locale): List<String> = samplesOf(pattern, locale) {
    (0 until HOURS_IN_DAY).map { hour -> sampleCalendar().apply { set(Calendar.HOUR_OF_DAY, hour) } }
}

/** The date written with [pattern] on a week of every month: every month and weekday name is measured. */
fun clockDateSamples(pattern: String, locale: Locale): List<String> = samplesOf(pattern, locale) {
    (0 until MONTHS_IN_YEAR).flatMap { month ->
        (0 until DAYS_IN_WEEK).map { day ->
            sampleCalendar().apply {
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, FIRST_SAMPLE_DAY + day)
            }
        }
    }
}

private fun samplesOf(pattern: String, locale: Locale, calendars: () -> List<Calendar>): List<String> {
    val format = runCatching { SimpleDateFormat(pattern, locale) }.getOrNull() ?: return emptyList()
    return calendars().map { format.format(it.time) }
}

private fun sampleCalendar(): Calendar = Calendar.getInstance().apply {
    clear()
    set(SAMPLE_YEAR, Calendar.JANUARY, 1, 0, WIDEST_MINUTE)
}
