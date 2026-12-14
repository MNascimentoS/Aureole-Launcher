package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import dev.mnascimentos.aureole.composable.sheets.sheetPageTween
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_SLIDE_MS
import kotlinx.coroutines.delay

/** The tallest a page with a preview above it rests at, as a share of the screen: the preview needs the rest. */
private const val MAX_FRACTION_WITH_PREVIEW = 0.66f

/** The slide of a page is over and the one it replaced is gone. */
private const val PAGE_SETTLED_MS = SHEET_PAGE_SLIDE_MS + 50L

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

/**
 * Tells the sheet its content swapped for [front] (null for the rows): a page rests at the height of the rows, so the
 * size alone does not show there is more to scroll, and the sheet would not expand (D-59). It changes again once the
 * slide is over, when only [front] is left to measure.
 */
@Composable
internal fun rememberPageContentKey(front: Any?): Any {
    var settled by remember { mutableStateOf(front) }
    LaunchedEffect(front) {
        delay(PAGE_SETTLED_MS)
        settled = front
    }
    return front to settled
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
