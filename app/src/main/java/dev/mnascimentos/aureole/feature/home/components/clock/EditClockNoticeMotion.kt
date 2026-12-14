package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockMetrics

/**
 * How a part of the clock editor comes in (a notice, the message field): sliding 8 dp down, opening its height and
 * fading in, all in [EditClockMetrics.NOTICE_ANIMATION_MS] (clock-round-13 RF-09, D-07 C). With animations off in the
 * system it appears at once.
 */
@Composable
@ReadOnlyComposable
internal fun editClockPartEnter(): EnterTransition {
    val slidePx = with(LocalDensity.current) { EditClockMetrics.NOTICE_SLIDE_DP.dp.roundToPx() }
    val duration = EditClockMetrics.NOTICE_ANIMATION_MS
    return slideInVertically(tween(duration)) { -slidePx } + expandVertically(tween(duration)) + fadeIn(tween(duration))
}

/** The reverse of [editClockPartEnter]: up 8 dp, closing its height and fading out. */
@Composable
@ReadOnlyComposable
internal fun editClockPartExit(): ExitTransition {
    val slidePx = with(LocalDensity.current) { EditClockMetrics.NOTICE_SLIDE_DP.dp.roundToPx() }
    val duration = EditClockMetrics.NOTICE_ANIMATION_MS
    return slideOutVertically(tween(duration)) { -slidePx } +
        shrinkVertically(tween(duration)) +
        fadeOut(tween(duration))
}
