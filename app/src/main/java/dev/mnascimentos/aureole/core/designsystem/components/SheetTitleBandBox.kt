package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import dev.mnascimentos.aureole.core.designsystem.model.LocalSheetTitleBand
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetController
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetMotion
import dev.mnascimentos.aureole.core.designsystem.model.SheetBounds
import dev.mnascimentos.aureole.core.designsystem.model.SheetTitleBand
import dev.mnascimentos.aureole.core.designsystem.model.TITLE_BAND_TRANSITION_MS
import dev.mnascimentos.aureole.core.designsystem.model.resettleFrom
import dev.mnascimentos.aureole.core.designsystem.model.titleBandHeight
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import kotlinx.coroutines.flow.filterNotNull

/**
 * Hands a [SheetTitleBand] to the sheet's content and paints it: from the top of the sheet to where the list in
 * front starts (handle, title and what is fixed above the list), edge to edge, in `surfaceVariant` while content is
 * scrolled behind it, with a short fade in and out (clock-round-10 RF-10, RF-11, D-20 A). The handle and the texts
 * are drawn over it.
 */
@Composable
internal fun SheetTitleBandBox(content: @Composable () -> Unit) {
    val band = remember { SheetTitleBand() }
    val sheetTop = remember { mutableFloatStateOf(0f) }
    val shown by animateFloatAsState(
        targetValue = if (band.isScrolled) 1f else 0f,
        animationSpec = tween(TITLE_BAND_TRANSITION_MS),
        label = "titleBand"
    )
    val color = AureoleDS.colors.surfaceVariant
    // The sheet's fixed height (expanded, dragged or settling) reaches the body, so its bottom bar stays at the
    // bottom of the sheet while a shorter tab swaps in and the sheet animates; at rest the minimum is zero and the
    // sheet still hugs its content.
    Box(
        propagateMinConstraints = true,
        modifier = Modifier
            .onGloballyPositioned { sheetTop.floatValue = it.positionInWindow().y }
            .drawBehind {
                val height = titleBandHeight(sheetTop.floatValue, band.listTopInWindow).coerceAtMost(size.height)
                if (shown > 0f && height > 0f) {
                    drawRect(color = color.copy(alpha = color.alpha * shown), size = Size(size.width, height))
                }
            }
    ) {
        CompositionLocalProvider(LocalSheetTitleBand provides band, content = content)
    }
}

/**
 * While expanded, follows the content when it swaps for one of another height (a tab): one that fits at rest takes
 * the sheet back to rest, and one that still needs room only resizes it, both animated from where the sheet was
 * (clock-round-10 RF-21, D-21 A). Nothing at rest (going back to a taller tab never expands by itself) nor while
 * a finger holds the sheet.
 */
@Composable
internal fun FollowContentHeight(
    controller: OverlaySheetController,
    motion: OverlaySheetMotion,
    bounds: SheetBounds
) {
    LaunchedEffect(controller, motion, bounds) {
        snapshotFlow { motion.pendingResettleFrom }.filterNotNull().collect { from ->
            motion.pendingResettleFrom = null
            // The swap already held the sheet at [from] (no finger moves it then), so it settles from there.
            if (controller.isExpanded) {
                controller.resettleFrom(motion, from, bounds)
            } else if (motion.pinnedHeight == from) {
                motion.pinnedHeight = null
            }
        }
    }
}
