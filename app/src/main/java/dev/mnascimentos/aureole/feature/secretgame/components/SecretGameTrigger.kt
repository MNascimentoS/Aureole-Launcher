package dev.mnascimentos.aureole.feature.secretgame.components

import android.os.SystemClock
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameHostState
import dev.mnascimentos.aureole.feature.secretgame.model.SecretShineState
import dev.mnascimentos.aureole.feature.secretgame.model.SecretTapCounter

/**
 * Opens the game like the 5th tap: strong vibration, [SecretGameHostState.open], then [onOpened] (open sound and
 * "played"). Shared by the 5 taps and by Play in the best score popup (`jogo-secreto-play-nuvens` RF-01).
 */
fun SecretGameHostState.openWithFeedback(haptic: HapticFeedback, onOpened: () -> Unit) {
    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    open()
    onOpened()
}

/**
 * Gesture of the hidden game on a text: [SecretGameTuning.TAPS_TO_OPEN] quick taps open the game through [host] (each
 * tap vibrates lightly, the last one harder); a long press shows the best score and is not a tap.
 */
fun Modifier.secretGameTrigger(
    host: SecretGameHostState,
    haptic: HapticFeedback,
    shine: SecretShineState,
    onOpened: () -> Unit
): Modifier =
    pointerInput(host, shine) {
        detectTapGestures(
            onTap = {
                shine.cancel()
                val result = host.counter.register(SystemClock.uptimeMillis())
                host.counter = result.counter
                if (result.triggered) {
                    host.openWithFeedback(haptic, onOpened)
                } else {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            },
            onLongPress = {
                shine.cancel()
                host.counter = SecretTapCounter()
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                host.showBestScore = true
            }
        )
    }
