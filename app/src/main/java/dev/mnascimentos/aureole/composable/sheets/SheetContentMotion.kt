package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_CONTENT_FADE_MS
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Below this many pixels the height spring is done: no long tail of sub-pixel frames. */
private const val HEIGHT_VISIBILITY_THRESHOLD_PX = 0.5f

/** Not measured yet. */
private const val UNMEASURED = -1

/**
 * The content of a sheet goes from its old height to the new one on the spring the overlay moves the sheet with (no
 * bounce, `StiffnessMediumLow`), whenever it changes height in the same room: a tab, a page, an item added or
 * removed, a tip skipped. A sheet that hugs its content then grows or shrinks with it, and a preview anchored to the
 * sheet's top follows in the same motion: never a jump of one frame. When the room changes (the sheet dragged,
 * expanded or collapsed) the content follows it at once, 1:1, and so it does while [follows] holds (a page that
 * already resizes on its own, such as a slide). While the height animates, the content is clipped to it.
 */
fun Modifier.animatesHeightSwaps(follows: Boolean = false): Modifier = this then AnimatesHeightSwapsElement(follows)

/**
 * Opacity of the content of a sheet keyed by [key]: 1 at first, then each new key fades the content in over
 * [SHEET_CONTENT_FADE_MS], so a tab or a page that swaps in does not pop.
 */
@Composable
fun rememberSwapAlpha(key: Any?): () -> Float {
    val isFirst = remember { booleanArrayOf(true) }
    val alpha = remember(key) {
        Animatable(if (isFirst[0]) 1f else 0f).also { isFirst[0] = false }
    }
    LaunchedEffect(alpha) { alpha.animateTo(1f, tween(SHEET_CONTENT_FADE_MS)) }
    return { alpha.value }
}

private data class AnimatesHeightSwapsElement(val follows: Boolean) : ModifierNodeElement<AnimatesHeightSwapsNode>() {
    override fun create(): AnimatesHeightSwapsNode = AnimatesHeightSwapsNode(follows)

    override fun update(node: AnimatesHeightSwapsNode) {
        node.follows = follows
    }
}

private class AnimatesHeightSwapsNode(var follows: Boolean) : Modifier.Node(), LayoutModifierNode, DrawModifierNode {
    private val height = Animatable(0f, visibilityThreshold = HEIGHT_VISIBILITY_THRESHOLD_PX)
    private var job: Job? = null
    private var lastHeight = UNMEASURED
    private var lastRoom = UNMEASURED

    private val isAnimating: Boolean
        get() = job?.isActive == true

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        val target = placeable.height
        // Measured with no bound, the sheet asks how tall its content is in full: the real height, nothing to animate.
        if (!constraints.hasBoundedHeight) return layout(placeable.width, target) { placeable.placeRelative(0, 0) }
        val isRoomChanged = constraints.maxHeight != lastRoom
        when {
            lastHeight == UNMEASURED || isRoomChanged || follows -> stop()
            target != lastHeight -> start(from = if (isAnimating) height.value else lastHeight.toFloat(), to = target)
        }
        lastHeight = target
        lastRoom = constraints.maxHeight
        val shown = if (isAnimating) constraints.constrainHeight(height.value.roundToInt()) else target
        return layout(placeable.width, shown) { placeable.placeRelative(0, 0) }
    }

    override fun ContentDrawScope.draw() {
        if (isAnimating) {
            clipRect { this@draw.drawContent() }
        } else {
            drawContent()
        }
    }

    override fun onDetach() {
        stop()
    }

    private fun start(from: Float, to: Int) {
        job?.cancel()
        // Undispatched: the first frame already shows the old height, not the new one.
        job = coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
            height.snapTo(from)
            height.animateTo(
                targetValue = to.toFloat(),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                    visibilityThreshold = HEIGHT_VISIBILITY_THRESHOLD_PX
                )
            )
            job = null
            invalidateMeasurement()
            invalidateDraw()
        }
    }

    private fun stop() {
        job?.cancel()
        job = null
    }
}
