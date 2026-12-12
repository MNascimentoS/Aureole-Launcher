package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Full turn of the circle, in degrees, starting at the top. */
private const val FULL_TURN = 360f
private const val TOP_ANGLE = -90f

/** Ripples around a crest, and how many points draw it. */
private const val CREST_RIPPLES = 6
private const val CREST_POINTS = 180

/** How much the ripples turn from the first frame to the closed circle, and how far each crest lags. */
private const val CREST_TURN = 3f
private const val CREST_LAG = 0.7f

/** The crests start close together and spread as the wave goes. */
private const val CREST_SPREAD_START = 0.25f

/** Where the glow peaks, as a fraction of its radius. */
private const val GLOW_PEAK = 0.92f

/** The whole effect of [ring] around [center]: the waves first, the progress circle on top. [path] is reused. */
internal fun DrawScope.drawHoldWave(ring: HomeHoldRing, center: Offset, color: Color, path: Path) {
    val ink = color.copy(alpha = color.alpha * ring.alpha)
    val front = ring.waveRadius(HomeHoldMetrics.WAVE_START.toPx(), HomeHoldMetrics.WAVE_OVERSHOOT.toPx())
    if (front != null) {
        drawWaveGlow(center, front, ink)
        HomeHoldMetrics.CRESTS.forEachIndexed { index, crest ->
            val spread = lerp(CREST_SPREAD_START, 1f, ring.shownProgress)
            val radius = front - crest.offset.toPx() * spread
            path.setToCrest(
                center = center,
                radius = radius,
                amplitude = crestAmplitude(ring.shownProgress),
                phase = (ring.shownProgress + ring.endFraction) * CREST_TURN - index * CREST_LAG
            )
            drawPath(path, ink.scaled(crest.alpha * crestVisibility(radius)), style = Stroke(crest.stroke.toPx()))
        }
    }
    // The progress circle is the last wave: it fills by the finger and, once closed, leaves after the others.
    val leaving = ring.circleLeaving
    drawHoldCircle(
        center = center,
        progress = ring.shownProgress,
        color = ink,
        radiusPx = ring.circleRadius(HomeHoldMetrics.RING_RADIUS.toPx(), HomeHoldMetrics.RING_BURST.toPx()),
        strokePx = lerp(HomeHoldMetrics.RING_STROKE.toPx(), HomeHoldMetrics.RING_WAVE_STROKE.toPx(), leaving)
    )
}

/** The progress circle: a faint full track and, over it, an arc from the top, [progress] of a turn, round caps. */
internal fun DrawScope.drawHoldRing(
    center: Offset,
    progress: Float,
    color: Color,
    radius: Dp = HomeHoldMetrics.RING_RADIUS
) = drawHoldCircle(center, progress, color, radius.toPx(), HomeHoldMetrics.RING_STROKE.toPx())

private fun DrawScope.drawHoldCircle(center: Offset, progress: Float, color: Color, radiusPx: Float, strokePx: Float) {
    val stroke = Stroke(strokePx, cap = StrokeCap.Round)
    drawCircle(color.scaled(HomeHoldMetrics.TRACK_ALPHA), radiusPx, center, style = stroke)
    drawArc(
        color = color,
        startAngle = TOP_ANGLE,
        sweepAngle = FULL_TURN * progress.coerceIn(0f, 1f),
        useCenter = false,
        topLeft = Offset(center.x - radiusPx, center.y - radiusPx),
        size = Size(radiusPx * 2, radiusPx * 2),
        style = stroke
    )
}

/** The outline of the marked component at [bounds] (D-33): "this item", before the circle makes it the whole home. */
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
