package dev.mnascimentos.aureole.util

import androidx.compose.ui.unit.Dp

private const val PERCENT_BASE = 100f

/** Converts a 0-100 percentage into a 0f-1f fraction. */
fun Int.percentToFraction(): Float = this / PERCENT_BASE

/**
 * Height of the "Header offset" (Settings › Behavior) over an area [available] high: [percent] of it, never less than
 * [minimum]. The apps drawer, the settings and the widget hub start their content this far below the status bar.
 */
fun headerOffsetHeight(available: Dp, percent: Int, minimum: Dp): Dp =
    (available * percent.percentToFraction()).coerceAtLeast(minimum)
