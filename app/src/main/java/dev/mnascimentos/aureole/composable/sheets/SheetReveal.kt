package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import dev.mnascimentos.aureole.composable.sheets.model.SheetRevealShape
import dev.mnascimentos.aureole.composable.sheets.model.SheetRevealSpec
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.cascadeIn

/** A screen of its own is drawn, all but unseen, until its frames are steady: the first ones are the slow ones. */
private const val WARM_UP_ALPHA = 0.01f
private const val WARM_UP_MAX_FRAMES = 10
private const val WARM_UP_STEADY_FRAMES = 2
private const val STEADY_FRAME_NANOS = 34_000_000L

/** Waits for a few frames in a row with no long wait between them, for a while at most. */
private suspend fun awaitSteadyFrames() {
    var last = withFrameNanos { it }
    var steady = 0
    repeat(WARM_UP_MAX_FRAMES) {
        val now = withFrameNanos { it }
        steady = if (now - last <= STEADY_FRAME_NANOS) steady + 1 else 0
        last = now
        if (steady == WARM_UP_STEADY_FRAMES) return
    }
}

/** True in a screen that is growing in, whose items come in as a cascade. */
val LocalSheetRevealing = compositionLocalOf { false }

/**
 * A full screen that grows out of the sheet under it and shrinks back into it as [isVisible] changes (D-32): "Add
 * widgets" and the settings (D-54). With [startsHidden] it also grows in when it starts visible, as a screen of its
 * own does. [onShown] is called each time it covers the whole screen.
 */
@Composable
fun SheetReveal(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    startsHidden: Boolean = false,
    onShown: () -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val reveal = remember { Animatable(if (isVisible && !startsHidden) 1f else 0f) }
    var isRevealing by remember { mutableStateOf(startsHidden) }
    val currentOnShown by rememberUpdatedState(onShown)
    val radiusPx = with(LocalDensity.current) { AureoleDS.dimens.radiusLarge.toPx() }
    LaunchedEffect(isVisible) {
        if (isRevealing) awaitSteadyFrames()
        val target = if (isVisible) 1f else 0f
        if (reveal.value != target) {
            reveal.animateTo(target, tween(SheetRevealSpec.DURATION_MS, easing = SheetRevealSpec.EASING))
        }
        isRevealing = false
        if (isVisible) currentOnShown()
    }
    if (!isVisible && reveal.value == 0f) return
    CompositionLocalProvider(LocalSheetRevealing provides isRevealing) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .graphicsLayer {
                    val unseen = if (isRevealing) WARM_UP_ALPHA else 0f
                    alpha = (reveal.value / SheetRevealSpec.OPAQUE_AT).coerceIn(unseen, 1f)
                    shape = SheetRevealShape(reveal.value, radiusPx)
                    clip = true
                },
            content = content
        )
    }
}

/** Item [index] of the cascade of a screen that grows in; still on one that was already there. */
@Composable
fun Modifier.cascadeInWhileRevealing(index: Int): Modifier {
    val isRevealing = LocalSheetRevealing.current
    val cascades = remember { isRevealing }
    return if (cascades) cascadeIn(index, SheetRevealSpec.CASCADE_DELAY_MS) else this
}

@AureolePreview
@Composable
private fun SheetRevealPreview() {
    AureoleLauncherTheme {
        SheetReveal(isVisible = true) {
            Box(modifier = Modifier.fillMaxSize().background(AureoleDS.colors.surface))
        }
    }
}
