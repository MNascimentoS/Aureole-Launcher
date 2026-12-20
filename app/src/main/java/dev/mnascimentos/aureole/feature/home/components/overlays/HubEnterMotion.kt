package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import dev.mnascimentos.aureole.core.designsystem.utils.areAnimationsEnabled
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMotionSpec

/**
 * A piece of the widget hub coming in as the hub opens: [delayMs] after it is first drawn it fades in and rises into
 * place. The title, the labels and the cards each have a delay of their own, so the hub fills line by line. With the
 * animations off, and in a preview or screenshot render, it is in place at once.
 */
@Composable
internal fun Modifier.hubEnter(delayMs: Int): Modifier {
    if (!areAnimationsEnabled()) return this
    val progress = remember { Animatable(0f) }
    val risePx = with(LocalDensity.current) { CustomizeMetrics.HUB_ITEM_RISE.toPx() }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(CustomizeMotionSpec.HUB_ITEM_ENTER_MS, delayMs, CustomizeMotionSpec.HUB_ITEM_EASING)
        )
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * risePx
    }
}
