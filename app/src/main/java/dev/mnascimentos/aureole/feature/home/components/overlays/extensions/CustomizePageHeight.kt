package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import dev.mnascimentos.aureole.composable.sheets.sheetPageTween

/** The tallest a page with a preview above it rests at, as a share of the screen: the preview needs the rest. */
private const val MAX_FRACTION_WITH_PREVIEW = 0.66f

/**
 * Share of the screen the Customize sheet takes at rest with a page in front (D-50, D-53): the height the rows had
 * ([rowsHeightPx]), so the sheet stays the same size as a page comes and goes. A picker ([hasPreview]) over tall rows
 * stops where its preview still fits. With the rows not measured it is the page's own [fallback].
 */
@Composable
internal fun rememberPageRestFraction(rowsHeightPx: Float, hasPreview: Boolean, fallback: Float): Float {
    val topInsetPx = WindowInsets.safeDrawing.getTop(LocalDensity.current)
    val safeHeightPx = (LocalWindowInfo.current.containerSize.height - topInsetPx).toFloat()
    val fraction by animateFloatAsState(
        targetValue = pageRestFraction(rowsHeightPx, safeHeightPx, hasPreview, fallback),
        animationSpec = sheetPageTween(),
        label = "customizePageHeight"
    )
    return fraction
}

/** The rest height of a page; see [rememberPageRestFraction]. */
internal fun pageRestFraction(
    rowsHeightPx: Float,
    safeHeightPx: Float,
    hasPreview: Boolean,
    fallback: Float
): Float {
    if (rowsHeightPx <= 0f || safeHeightPx <= 0f) return fallback
    return (rowsHeightPx / safeHeightPx).coerceAtMost(if (hasPreview) MAX_FRACTION_WITH_PREVIEW else 1f)
}
