package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.blockingTouches
import dev.mnascimentos.aureole.feature.home.model.HomeFloodMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldPaths
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import kotlinx.coroutines.delay

/**
 * Draws the hold's effect (RF-15, D-29, D-37), in `onSurfaceHigh`: the outline of the marked component (D-33), the
 * circle that fills around the finger and, once it closes, the waves that flood the home with the color of the
 * Customize sheet (D-36). Let go before, the circle draws back and hides [ring]; closed, [onWavesArrive] runs when the
 * waves have covered what they cover, and the Customize takes them ([HomeHoldFloodLayer]): the heavy first frames of
 * its sheet fall on a picture that is still. No touch gets to the home under the waves.
 */
@Composable
fun HomeHoldRingLayer(ring: HomeHoldRing, onWavesArrive: () -> Unit, modifier: Modifier = Modifier) {
    val look = holdLook()
    val paths = remember { HomeHoldPaths() }
    HoldRingClock(ring, onWavesArrive)
    val markIn by animateFloatAsState(
        targetValue = if (ring.mark != null) 1f else 0f,
        animationSpec = tween(HomeHoldMetrics.MARK_FADE_MS),
        label = "holdMark"
    )
    val hasWaves by remember(ring) { derivedStateOf { ring.isTakingHome } }
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { ring.bounds = it.boundsInWindow() }
            .blockingTouches(hasWaves)
            // In a layer of its own: a frame of the hold records nothing else again.
            .graphicsLayer()
    ) {
        val dim = ring.dim
        if (dim > 0f) drawRect(look.scrim.copy(alpha = look.scrim.alpha * dim))
        ring.mark?.let { mark ->
            val ink = look.wave.copy(alpha = look.wave.alpha * markIn * ring.markAlpha)
            drawHoldMark(mark.bounds.translate(-ring.bounds.topLeft), mark.cornerRadius, ink)
        }
        val center = ring.center ?: return@Canvas
        if (ring.flood == null) drawHold(ring, center - ring.bounds.topLeft, look, paths)
    }
}

/** What happens to [ring] once the finger is done with it: the waves of a closed circle run, then it leaves. */
@Composable
private fun HoldRingClock(ring: HomeHoldRing, onWavesArrive: () -> Unit) {
    val currentOnWavesArrive by rememberUpdatedState(onWavesArrive)
    val isFlooding by remember(ring) { derivedStateOf { ring.flood != null } }
    LaunchedEffect(ring, ring.end, isFlooding) {
        val end = ring.end ?: return@LaunchedEffect
        if (isFlooding) return@LaunchedEffect
        if (ring.hasWaves) {
            animate(0f, 1f, animationSpec = tween(HomeHoldMetrics.WAVE_MS, easing = LinearEasing)) { value, _ ->
                ring.run(value)
            }
            currentOnWavesArrive()
            // They wait, whole, for the Customize to take them (D-36).
            delay(HomeFloodMetrics.HANDOFF_TIMEOUT_MS)
        }
        animate(initialValue = 0f, targetValue = 1f, animationSpec = tween(end.durationMs)) { value, _ ->
            ring.fade(value)
        }
        ring.hide()
    }
}
