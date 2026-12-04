package dev.mnascimentos.aureole.composable.actions

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Makes an element fire [onTrigger] only after the finger stays down for [holdMs]. [progress] fills from 0 to 1
 * while holding (the caller draws the ring or bar) and goes back to 0 when the finger lifts early. Fires a long
 * press haptic when it completes. For TalkBack, exposes a long click action named [label] that fires at once.
 */
@Composable
fun Modifier.holdToConfirm(
    label: String,
    holdMs: Long,
    progress: Animatable<Float, *>,
    onTrigger: () -> Unit
): Modifier {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val trigger = rememberUpdatedState(onTrigger)
    return this
        .semantics {
            role = Role.Button
            onLongClick(label = label) {
                trigger.value()
                true
            }
        }
        .pointerInput(holdMs) {
            awaitEachGesture {
                awaitFirstDown()
                val hold: Job = scope.launch {
                    progress.animateTo(1f, tween(holdMs.toInt(), easing = LinearEasing))
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    trigger.value()
                }
                waitForUpOrCancellation()
                hold.cancel()
                scope.launch { progress.snapTo(0f) }
            }
        }
}
