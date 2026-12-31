package dev.mnascimentos.aureole.composable.clock

import androidx.annotation.StringRes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.utils.glassSurface
import java.util.Calendar
import java.util.TimeZone

private const val MORNING_HOUR_START = 5
private const val MORNING_HOUR_END = 11
private const val AFTERNOON_HOUR_START = 12
private const val AFTERNOON_HOUR_END = 17

/*
 * Pure helpers of ClockHeader. Every theme value they need is read by ClockHeader itself, unconditionally,
 * so that toggling glass, background or style never changes which composition locals a recomposition reads.
 */

/** Greeting string for [hour] (0–23): morning 5–11, afternoon 12–17, evening otherwise. */
@StringRes
internal fun greetingRes(hour: Int): Int = when (hour) {
    in MORNING_HOUR_START..MORNING_HOUR_END -> R.string.home_clock_greeting_morning
    in AFTERNOON_HOUR_START..AFTERNOON_HOUR_END -> R.string.home_clock_greeting_afternoon
    else -> R.string.home_clock_greeting_evening
}

/** Hour of the day (0–23) at [timeMillis] in [timeZone], the default one unless given. */
internal fun hourOfDay(timeMillis: Long = System.currentTimeMillis(), timeZone: TimeZone = TimeZone.getDefault()): Int =
    Calendar.getInstance(timeZone).apply { this.timeInMillis = timeMillis }.get(Calendar.HOUR_OF_DAY)

/** Zone of the time the clock writes in a preview, so screenshots come out the same on any machine. */
internal const val CLOCK_PREVIEW_TIME_ZONE = "UTC"

/** Zone the clock writes the time in: the phone's, or [CLOCK_PREVIEW_TIME_ZONE] in a preview. */
@Composable
@ReadOnlyComposable
internal fun clockTimeZone(): TimeZone =
    if (LocalInspectionMode.current) TimeZone.getTimeZone(CLOCK_PREVIEW_TIME_ZONE) else TimeZone.getDefault()

/**
 * The greeting the clock shows for the hour of [nowMillis], now by default (the message of a layout with one when no
 * custom text is set); the clock editor shows it as the hint of the message field,
 * with the instant the editor was given, so tests and screenshots do not depend on the hour they run.
 */
@Composable
@ReadOnlyComposable
internal fun currentHourGreeting(nowMillis: Long = System.currentTimeMillis()): String =
    stringResource(greetingRes(hourOfDay(nowMillis, clockTimeZone())))

/** Background behind the clock: transparent when off, [surfaceColor] unless a custom [bgColorInt] is set. */
internal fun resolveClockBgColor(
    isBgEnabled: Boolean,
    isHazeEnabled: Boolean,
    bgColorInt: Int,
    hazeOpacity: Float,
    surfaceColor: Color
): Color {
    if (!isBgEnabled) return Color.Transparent
    val baseBgColor = if (bgColorInt != 0) Color(bgColorInt) else surfaceColor
    return if (isHazeEnabled) baseBgColor.copy(alpha = hazeOpacity) else baseBgColor
}

/**
 * The clock has glass only with the glass on and a card: "None" (no card) draws no blur nor tint, on the home and
 * in the editor preview alike.
 */
internal fun hasClockGlass(isHazeEnabled: Boolean, isBackgroundEnabled: Boolean): Boolean =
    isHazeEnabled && isBackgroundEnabled

/**
 * Glass of the clock, under [tintColor] (the card color with its opacity); returns this modifier untouched with no
 * [hazeState], when the glass is off or there is nothing to blur. [blursWallpaperOnly]: see [glassSurface].
 */
internal fun Modifier.clockHazeEffect(
    hazeState: HazeState?,
    blurRadius: Dp,
    tintColor: Color,
    shape: RoundedCornerShape,
    blursWallpaperOnly: Boolean
): Modifier =
    if (hazeState == null) this else glassSurface(hazeState, blurRadius, tintColor, shape, blursWallpaperOnly)
