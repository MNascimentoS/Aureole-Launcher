package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.currentCoroutineContext

/** The most the opening moves on in one frame, however long that frame took: about two frames at 60 Hz. */
internal const val OPENING_MAX_STEP_NANOS = 32_000_000L

/**
 * How far a sheet opened (0 to 1), along [spec]. The first frames of a sheet are the heaviest ones, and an animation
 * on the wall clock would be over by the time they are drawn: the sheet would just show up. This one only moves on by
 * what was seen, at most [OPENING_MAX_STEP_NANOS] a frame. Already 1 with [isAnimated] false, read once.
 */
@Composable
internal fun rememberSheetOpening(isAnimated: Boolean, spec: AnimationSpec<Float>): () -> Float {
    var opened by remember { mutableFloatStateOf(if (isAnimated) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (opened == 1f) return@LaunchedEffect
        val scale = currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f
        val animation = TargetBasedAnimation(spec, Float.VectorConverter, initialValue = 0f, targetValue = 1f)
        var played = if (scale == 0f) animation.durationNanos else 0L
        var last = withFrameNanos { it }
        while (played < animation.durationNanos) {
            val now = withFrameNanos { it }
            played += openingStep(now - last, scale)
            last = now
            opened = animation.getValueFromNanos(played)
        }
        opened = 1f
    }
    return remember { { opened } }
}

/** How much the opening moves on after a frame of [frameNanos], at the system's animation [scale]. */
internal fun openingStep(frameNanos: Long, scale: Float): Long =
    (frameNanos.coerceIn(0L, OPENING_MAX_STEP_NANOS) / scale).toLong()
