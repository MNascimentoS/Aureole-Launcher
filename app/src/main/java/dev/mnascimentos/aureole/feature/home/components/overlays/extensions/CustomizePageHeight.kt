package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import dev.mnascimentos.aureole.composable.sheets.sheetPageTween

/**
 * Share of the screen the Customize sheet takes at rest with the page [pageKey] in front (D-50): its [target], reached
 * from the height the rows had ([rowsHeightPx]) as the page slides in, so a sheet taller than the page does not jump
 * down to it.
 */
@Composable
internal fun rememberPageRestFraction(pageKey: Any?, target: Float, rowsHeightPx: () -> Float): Float {
    val topInsetPx = WindowInsets.safeDrawing.getTop(LocalDensity.current)
    val safeHeightPx = (LocalWindowInfo.current.containerSize.height - topInsetPx).toFloat()
    val fraction = remember(pageKey) { Animatable(pageStartFraction(rowsHeightPx(), safeHeightPx, target)) }
    LaunchedEffect(fraction, target) { fraction.animateTo(target, sheetPageTween()) }
    return fraction.value
}

/** Where the rest height of a page starts: the share the rows took, when it is more than the page's own [target]. */
internal fun pageStartFraction(rowsHeightPx: Float, safeHeightPx: Float, target: Float): Float =
    if (safeHeightPx <= 0f) target else (rowsHeightPx / safeHeightPx).coerceIn(target, maxOf(target, 1f))
