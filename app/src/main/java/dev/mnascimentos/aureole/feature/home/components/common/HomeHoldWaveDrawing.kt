package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.util.lerp
import dev.mnascimentos.aureole.feature.home.model.HomeHoldFront
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Ripples around a crest, and how many points draw it. */
private const val CREST_RIPPLES = 6
private const val CREST_POINTS = 180

/** How much the ripples turn from the first frame to the completed hold, and how far each crest lags. */
private const val CREST_TURN = 3f
private const val CREST_LAG = 0.7f

/** The crests start close together and spread as the wave goes. */
private const val CREST_SPREAD_START = 0.25f

/** Where the glow peaks, as a fraction of its radius. */
private const val GLOW_PEAK = 0.92f

/** The whole effect of [ring] around [center]: the waves of the hold (D-29, D-34). [path] is reused. */
internal fun DrawScope.drawHoldWave(ring: HomeHoldRing, center: Offset, color: Color, path: Path) {
    val radius = ring.waveRadius(HomeHoldMetrics.WAVE_START.toPx(), HomeHoldMetrics.WAVE_OVERSHOOT.toPx()) ?: return
    val front = HomeHoldFront(radius, ring.shownProgress, turn = ring.shownProgress + ring.endFraction)
    drawHoldFront(front, center, color.scaled(ring.alpha), path)
}

/** The glow and the crests of the waves at [front], around [center]. [path] is reused. */
internal fun DrawScope.drawHoldFront(front: HomeHoldFront, center: Offset, color: Color, path: Path) {
    drawWaveGlow(center, front.radiusPx, color)
    val spread = lerp(CREST_SPREAD_START, 1f, front.progress)
    HomeHoldMetrics.CRESTS.forEachIndexed { index, crest ->
        val radius = front.radiusPx - crest.offset.toPx() * spread
        path.setToCrest(
            center = center,
            radius = radius,
            amplitude = crestAmplitude(front.progress),
            phase = front.turn * CREST_TURN - index * CREST_LAG
        )
        drawPath(path, color.scaled(crest.alpha * crestVisibility(radius)), style = Stroke(crest.stroke.toPx()))
    }
}

/** The outline of the marked component at [bounds] (D-33): "this item", before the waves make it the whole home. */
internal fun DrawScope.drawHoldMark(bounds: Rect, color: Color) {
    val outset = HomeHoldMetrics.MARK_OUTSET.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(bounds.left - outset, bounds.top - outset),
        size = Size(bounds.width + outset * 2, bounds.height + outset * 2),
        cornerRadius = CornerRadius(HomeHoldMetrics.MARK_RADIUS.toPx()),
        style = Stroke(HomeHoldMetrics.MARK_STROKE.toPx())
    )
}

private fun DrawScope.drawWaveGlow(center: Offset, front: Float, color: Color) {
    val start = ((front - HomeHoldMetrics.WAVE_GLOW.toPx()) / front).coerceIn(0f, GLOW_PEAK)
    val glow = Brush.radialGradient(
        0f to Color.Transparent,
        start to Color.Transparent,
        GLOW_PEAK to color.scaled(HomeHoldMetrics.WAVE_GLOW_ALPHA),
        1f to Color.Transparent,
        center = center,
        radius = front
    )
    drawCircle(glow, front, center)
}

private fun DrawScope.crestAmplitude(progress: Float): Float =
    lerp(HomeHoldMetrics.WAVE_AMPLITUDE_MIN.toPx(), HomeHoldMetrics.WAVE_AMPLITUDE_MAX.toPx(), progress)

private fun DrawScope.crestVisibility(radius: Float): Float =
    ((radius - HomeHoldMetrics.WAVE_FADE_START.toPx()) / HomeHoldMetrics.WAVE_FADE_LENGTH.toPx()).coerceIn(0f, 1f)

private fun Path.setToCrest(center: Offset, radius: Float, amplitude: Float, phase: Float) {
    rewind()
    repeat(CREST_POINTS) { point ->
        val angle = (2 * PI * point / CREST_POINTS).toFloat()
        val reach = radius + amplitude * sin(CREST_RIPPLES * angle + phase)
        val x = center.x + cos(angle) * reach
        val y = center.y + sin(angle) * reach
        if (point == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun Color.scaled(fraction: Float): Color = copy(alpha = alpha * fraction)
