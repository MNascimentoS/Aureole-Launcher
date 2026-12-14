package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/**
 * Opens the settings ([onOpen]) over the Customize sheet, which stays there while they grow out of it (D-54) and
 * goes ([onCovered]) once the home is fully covered, so it is not there on the way back. A second tap meanwhile does
 * nothing.
 */
@Composable
internal fun rememberOpenSettings(onOpen: () -> Unit, onCovered: () -> Unit): () -> Unit {
    var isLeaving by remember { mutableStateOf(false) }
    val currentOnOpen by rememberUpdatedState(onOpen)
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { if (isLeaving) onCovered() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { isLeaving = false }
    return remember {
        {
            if (!isLeaving) {
                isLeaving = true
                currentOnOpen()
            }
        }
    }
}
