package dev.mnascimentos.aureole.core.designsystem.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import dev.mnascimentos.aureole.core.designsystem.model.CASCADE_MS
import dev.mnascimentos.aureole.core.designsystem.model.cascadeDelayMs
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS

/**
 * Item [index] of a cascade: it fades in and rises `medium` into place when it is first drawn, a step after the item
 * before it. A preview or screenshot render shows it in place at once.
 */
@Composable
fun Modifier.cascadeIn(index: Int, startDelayMs: Int = 0): Modifier {
    if (LocalInspectionMode.current) return this
    val progress = remember { Animatable(0f) }
    val risePx = with(LocalDensity.current) { AureoleDS.dimens.medium.toPx() }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(CASCADE_MS, cascadeDelayMs(index, startDelayMs), LinearOutSlowInEasing)
        )
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * risePx
    }
}
