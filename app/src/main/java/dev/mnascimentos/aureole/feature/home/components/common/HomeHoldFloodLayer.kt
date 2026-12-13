package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import dev.mnascimentos.aureole.core.designsystem.components.overlayBackdropScrim
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetEntrance
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.feature.home.model.HomeFlood
import dev.mnascimentos.aureole.feature.home.model.HomeFloodMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldLook
import dev.mnascimentos.aureole.feature.home.model.HomeHoldPaths
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.cornerDrop
import dev.mnascimentos.aureole.feature.home.model.floodContentAlpha
import dev.mnascimentos.aureole.feature.home.model.floodDrain
import dev.mnascimentos.aureole.feature.home.model.floodLineAlpha
import kotlin.math.ceil
import kotlin.math.min

/** What the hold draws with: the waves in `onSurfaceHigh`, over the color and the corners of the Customize sheet. */
@Composable
internal fun holdLook(): HomeHoldLook = HomeHoldLook(
    wave = AureoleDS.colors.onSurfaceHigh,
    scrim = overlayBackdropScrim(hasBlur = LocalHazeState.current != null),
    surface = AureoleDS.colors.surface,
    sheetRadius = AureoleDS.dimens.radiusLarge
)

/**
 * The waves of the hold as they become the Customize sheet (D-36): the flood drains to the sheet's place, right behind
 * it and in its color. Draws nothing while [ring] has no flood.
 */
@Composable
internal fun HomeHoldFloodLayer(ring: HomeHoldRing, modifier: Modifier = Modifier) {
    val look = holdLook()
    val paths = remember { HomeHoldPaths() }
    // In a layer of its own: a frame of the flood records nothing else again.
    Canvas(modifier = modifier.fillMaxSize().graphicsLayer()) {
        ring.flood?.let { drawFlood(it, ring, look, paths) }
    }
}

/**
 * Runs the flood as the Customize opens (D-36): it takes the waves that wait in [ring] and drains them to the sheet.
 * True until it ends; always false when it opened any other way. Closing the Customize ends it at once.
 */
@Composable
internal fun rememberCustomizeFlood(ring: HomeHoldRing?, isVisible: Boolean): Boolean {
    var isFlooding by remember { mutableStateOf(ring?.canFlood == true) }
    if (ring == null || !isFlooding) return false
    // Taken before the first frame of the Customize, so the waves and the backdrop are never drawn twice.
    DisposableEffect(ring) {
        ring.startFlood()
        onDispose { ring.hide() }
    }
    LaunchedEffect(ring, isVisible) {
        if (isVisible) {
            repeat(HomeFloodMetrics.SETTLE_FRAMES) { withFrameNanos { } }
            val end = HomeFloodMetrics.END_MS
            animate(0f, end.toFloat(), animationSpec = tween(end, easing = LinearEasing)) { ms, _ -> ring.drain(ms) }
        }
        isFlooding = false
    }
    return isFlooding
}

/** The content of the Customize sheet while the flood of [ring] drains to it. */
internal fun floodEntrance(ring: HomeHoldRing) = OverlaySheetEntrance(
    contentAlpha = { ring.flood?.let { floodContentAlpha(it.ms) } ?: 1f },
    contentShift = {
        val left = 1f - floodDrain(ring.flood?.ms ?: HomeFloodMetrics.END_MS.toFloat())
        -HomeFloodMetrics.CONTENT_SHIFT.toPx() * left
    }
)

private fun DrawScope.drawFlood(flood: HomeFlood, ring: HomeHoldRing, look: HomeHoldLook, paths: HomeHoldPaths) {
    val home = ring.bounds
    val rise = HomeFloodMetrics.DRAIN_RISE.toPx()
    val region = flood.region(rise).translate(-home.topLeft)
    val radius = flood.radius(look.sheetRadius.toPx())
    val ripple = HomeFloodMetrics.RIPPLE.toPx()
    val step = HomeFloodMetrics.EDGE_STEP.toPx()
    val edge = { x: Float ->
        val drop = cornerDrop(min(x - region.left, region.right - x), radius)
        region.top + drop - flood.ripple((x - region.left) / region.width, ripple)
    }
    paths.wave.setToEdge(region, step, edge)
    paths.wave.lineTo(region.right, region.bottom)
    paths.wave.lineTo(region.left, region.bottom)
    paths.wave.close()
    drawPath(paths.wave, look.surface)

    // A hold under the sheet's edge has no lines behind the front: they all stopped at the same edge.
    val lines = if (flood.startsAtSheet) ring.crests.take(1) else ring.crests
    lines.forEachIndexed { index, line ->
        val alpha = line.alpha * floodLineAlpha(index, flood.ms)
        if (alpha <= 0f) return@forEachIndexed
        val lag = index * HomeFloodMetrics.LINE_LAG * HomeFloodMetrics.OPEN_MS
        // On the edge, not across it: the sheet would cover half the line as it shows.
        val behind = min(0f, flood.region(rise, lag).top - home.top - region.top) - line.stroke.toPx() / 2
        paths.wave.setToEdge(region, step) { x -> edge(x) + behind }
        drawPath(paths.wave, look.wave.copy(alpha = look.wave.alpha * alpha), style = Stroke(line.stroke.toPx()))
    }
}

/** The line along the top of [region], from side to side, at the height [edge] gives for each x. */
private fun Path.setToEdge(region: Rect, step: Float, edge: (Float) -> Float) {
    rewind()
    val points = ceil(region.width / step).toInt().coerceAtLeast(1)
    for (point in 0..points) {
        val x = min(region.left + point * step, region.right)
        if (point == 0) moveTo(x, edge(x)) else lineTo(x, edge(x))
    }
}

/** The sheet at [bounds]: round on top only. */
internal fun Path.setToSheet(bounds: Rect, radiusPx: Float) {
    rewind()
    val corner = CornerRadius(radiusPx)
    addRoundRect(RoundRect(rect = bounds, topLeft = corner, topRight = corner))
}
