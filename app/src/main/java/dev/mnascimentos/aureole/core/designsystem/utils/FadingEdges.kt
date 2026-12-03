package dev.mnascimentos.aureole.core.designsystem.utils

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.core.designsystem.model.LocalSheetTitleBand
import dev.mnascimentos.aureole.core.designsystem.model.SheetTitleBand
import dev.mnascimentos.aureole.core.designsystem.model.fadeEdgesFor
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Fades the content of a scrollable area into transparency where it meets the fixed header (top) or the tab bar
 * (bottom), only on the edges that have more content behind them. The fade height is a DS dimen and only paints
 * over the content: it takes no space and no touch area, so the last item stays whole above the bar (RF-E3, RF-E4).
 *
 * Inside an overlay sheet ([LocalSheetTitleBand]) the top does not fade: while [isActive] (the page in front), the
 * area tells the sheet where it starts and whether content is scrolled behind the title, and the sheet's title band
 * changes color instead (clock-round-10 RF-10, D-09 A). Elsewhere (home, drawer) both edges fade as before.
 */
fun Modifier.fadingEdges(state: ScrollableState, fadeHeight: Dp, isActive: Boolean = true): Modifier =
    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .then(FadingEdgesElement(state, fadeHeight, isActive))

/**
 * A scrolling list of an overlay sheet that does not fade (menus, Customize, settings): it only tells the sheet's
 * title band where it starts and whether content is behind the title (clock-round-10 RF-10, D-11 B). Nothing
 * outside a sheet.
 */
fun Modifier.reportsSheetScroll(state: ScrollableState): Modifier =
    then(FadingEdgesElement(state, fadeHeight = Dp.Unspecified, isActive = true))

private data class FadingEdgesElement(
    val state: ScrollableState,
    val fadeHeight: Dp,
    val isActive: Boolean
) : ModifierNodeElement<FadingEdgesNode>() {
    override fun create() = FadingEdgesNode(state, fadeHeight, isActive)

    override fun update(node: FadingEdgesNode) = node.update(state, fadeHeight, isActive)

    override fun InspectorInfo.inspectableProperties() {
        name = "fadingEdges"
        properties["fadeHeight"] = fadeHeight
        properties["isActive"] = isActive
    }
}

/** Fades the edges ([fadeHeight] specified) and reports to the sheet's title band, when there is one. */
private class FadingEdgesNode(
    private var state: ScrollableState,
    private var fadeHeight: Dp,
    private var isActive: Boolean
) : Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode, CompositionLocalConsumerModifierNode {
    private var band: SheetTitleBand? = null
    private var reporting: Job? = null

    override fun onDetach() {
        reporting = null
        band?.release(this)
        band = null
    }

    fun update(state: ScrollableState, fadeHeight: Dp, isActive: Boolean) {
        val changed = state != this.state || isActive != this.isActive
        this.state = state
        this.fadeHeight = fadeHeight
        this.isActive = isActive
        if (changed && band != null) restartReporting()
        invalidateDraw()
    }

    /** The page in front reports whether its content is behind the title; a page that leaves the front lets go. */
    private fun restartReporting() {
        reporting?.cancel()
        reporting = null
        val band = band ?: return
        if (!isActive) {
            band.release(this)
            return
        }
        reporting = coroutineScope.launch {
            snapshotFlow { state.canScrollBackward }.collect { band.report(this@FadingEdgesNode, it) }
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        // The sheet's band is read once the area is placed, then kept until it leaves.
        if (band == null) {
            band = currentValueOf(LocalSheetTitleBand)
            restartReporting()
        }
        if (isActive) band?.place(this, coordinates.positionInWindow().y)
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (fadeHeight == Dp.Unspecified) return
        val inSheet = currentValueOf(LocalSheetTitleBand) != null
        val edges = fadeEdgesFor(state.canScrollBackward, state.canScrollForward, inTitleBandSheet = inSheet)
        val height = fadeHeight.toPx().coerceAtMost(size.height / 2)
        if (edges.top) {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = 0f, endY = height),
                size = Size(size.width, height),
                blendMode = BlendMode.DstIn
            )
        }
        if (edges.bottom) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Black, Color.Transparent),
                    startY = size.height - height,
                    endY = size.height
                ),
                topLeft = Offset(0f, size.height - height),
                size = Size(size.width, height),
                blendMode = BlendMode.DstIn
            )
        }
    }
}
