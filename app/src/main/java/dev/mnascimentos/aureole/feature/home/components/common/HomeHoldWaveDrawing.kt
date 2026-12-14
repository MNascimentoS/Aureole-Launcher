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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import dev.mnascimentos.aureole.core.designsystem.utils.outsetCorner
import dev.mnascimentos.aureole.feature.home.model.HomeHoldFront
import dev.mnascimentos.aureole.feature.home.model.HomeHoldLook
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldPaths
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.floodFill
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Full turn of the circle, in degrees, starting at the top. */
private const val FULL_TURN = 360f
private const val TOP_ANGLE = -90f

/** Ripples around a crest. */
private const val CREST_RIPPLES = 6

/** How much the ripples turn while the waves cross the home, and how far each crest lags. */
private const val CREST_TURN = 3f
private const val CREST_LAG = 0.7f

/** The crests start close together and spread as the wave goes. */
private const val CREST_SPREAD_START = 0.25f

/** Where the glow peaks, as a fraction of its radius. */
private const val GLOW_PEAK = 0.92f

/** The points of a crest, few and joined by curves; their angles are the same at every frame. */
private object CrestPoints {
    const val COUNT = 72
    private val angles = FloatArray(COUNT) { (2 * PI * it / COUNT).toFloat() }
    val cos = FloatArray(COUNT) { cos(angles[it]) }
    val sin = FloatArray(COUNT) { sin(angles[it]) }
    val rippleCos = FloatArray(COUNT) { cos(CREST_RIPPLES * angles[it]) }
    val rippleSin = FloatArray(COUNT) { sin(CREST_RIPPLES * angles[it]) }
}

/** The whole effect of [ring] around [center]: the circle while it fills, then the waves it becomes (D-37). */
internal fun DrawScope.drawHold(ring: HomeHoldRing, center: Offset, look: HomeHoldLook, paths: HomeHoldPaths) {
    if (ring.hasWaves) {
        drawHoldWaves(ring, center, look, paths)
    } else {
        drawHoldCircle(center, ring.shownProgress, look.wave.scaled(ring.alpha))
    }
}

/** The progress circle: a faint full track and, over it, an arc from the top, [progress] of a turn, round caps. */
internal fun DrawScope.drawHoldCircle(center: Offset, progress: Float, color: Color) {
    val radius = HomeHoldMetrics.RING_RADIUS.toPx()
    val stroke = Stroke(HomeHoldMetrics.RING_STROKE.toPx(), cap = StrokeCap.Round)
    drawCircle(color.scaled(HomeHoldMetrics.TRACK_ALPHA), radius, center, style = stroke)
    drawArc(
        color = color,
        startAngle = TOP_ANGLE,
        sweepAngle = FULL_TURN * progress.coerceIn(0f, 1f),
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = stroke
    )
}

/**
 * The waves over the color of the Customize sheet, which floods the home with them (D-36) and, for a hold under the
 * sheet's edge, stops at it.
 */
private fun DrawScope.drawHoldWaves(ring: HomeHoldRing, center: Offset, look: HomeHoldLook, paths: HomeHoldPaths) {
    val start = HomeHoldMetrics.RING_RADIUS.toPx()
    val reach = ring.waveRadius(start, HomeHoldMetrics.WAVE_OVERSHOOT.toPx()) ?: return
    // Past the corner by the ripple, so nothing of the home shows while the Customize opens.
    val radius = reach + crestAmplitude(ring.wave) * 2
    val turn = ring.wave + ring.endFraction
    val alpha = 1f - ring.endFraction
    val fill = look.surface.scaled(floodFill(ring.wave) * alpha)
    if (!ring.isUnderSheet) {
        val front = HomeHoldFront(radius, ring.wave, turn, crests = ring.crests, hasGlow = !ring.isLight)
        drawHoldFront(front, center, look.wave.scaled(alpha), paths.wave, fill)
        return
    }
    // The circle may cross the sheet's edge: the waves settle on it as they leave.
    val lift = (ring.wave / HomeHoldMetrics.WAVE_LIFT).coerceIn(0f, 1f)
    val sheet = ring.sheet.translate(-ring.bounds.topLeft)
    // The line of the front rests on the sheet, not under it.
    val line = HomeHoldMetrics.CRESTS.first().stroke.toPx()
    val top = sheet.top - line
    val limit = sheet.copy(top = lerp(min(top, center.y - start * 2), top, lift))
    val stop = limit.copy(top = limit.top + line / 2)
    val front = HomeHoldFront(radius, ring.wave, turn, stop, ring.crests, hasGlow = !ring.isLight)
    paths.clip.setToSheet(limit, look.sheetRadius.toPx())
    clipPath(paths.clip) { drawHoldFront(front, center, look.wave.scaled(alpha), paths.wave, fill) }
}

/** The waves at [front], around [center]: [fill] inside the front, the glow and the crests. [path] is reused. */
internal fun DrawScope.drawHoldFront(
    front: HomeHoldFront,
    center: Offset,
    color: Color,
    path: Path,
    fill: Color = Color.Transparent
) {
    val spread = lerp(CREST_SPREAD_START, 1f, front.progress)
    front.crests.forEachIndexed { index, crest ->
        val radius = front.radiusPx - crest.offset.toPx() * spread
        path.setToCrest(
            front,
            center,
            radius,
            crestAmplitude(front.progress),
            front.turn * CREST_TURN - index * CREST_LAG
        )
        if (index == 0) {
            if (fill.alpha > 0f) drawPath(path, fill)
            if (front.hasGlow) drawWaveGlow(center, front.radiusPx, color.scaled(front.wake))
        }
        // The front starts as thick as the circle it was; the others come in behind it.
        val stroke = if (index == 0) lerp(HomeHoldMetrics.RING_STROKE, crest.stroke, front.lift) else crest.stroke
        val alpha = crest.alpha * crestVisibility(radius) * if (index == 0) 1f else front.wake
        if (alpha > 0f) drawPath(path, color.scaled(alpha), style = Stroke(stroke.toPx()))
    }
}

/**
 * The outline of the marked component at [bounds] (D-33): "this item", before the circle makes it the whole home. The
 * same gap all around, corners included: its corners share the center of the component's, of [cornerRadius] (D-41).
 */
internal fun DrawScope.drawHoldMark(bounds: Rect, cornerRadius: Dp, color: Color) {
    val outset = HomeHoldMetrics.MARK_OUTSET.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(bounds.left - outset, bounds.top - outset),
        size = Size(bounds.width + outset * 2, bounds.height + outset * 2),
        cornerRadius = CornerRadius(outsetCorner(cornerRadius.toPx(), outset)),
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
    // Only the ring where there is light: the rest of the disc would be painted for nothing.
    val band = front * (1f - start)
    drawCircle(glow, front - band / 2, center, style = Stroke(band))
}

private fun DrawScope.crestAmplitude(progress: Float): Float = HomeHoldMetrics.WAVE_AMPLITUDE.toPx() * progress

private fun DrawScope.crestVisibility(radius: Float): Float =
    ((radius - HomeHoldMetrics.WAVE_FADE_START.toPx()) / HomeHoldMetrics.WAVE_FADE_LENGTH.toPx()).coerceIn(0f, 1f)

/** A crest of [radius], rippled by [amplitude]: curves between the middles of its points, which they bend around. */
private fun Path.setToCrest(front: HomeHoldFront, center: Offset, radius: Float, amplitude: Float, phase: Float) {
    val top = front.limit?.top ?: Float.NEGATIVE_INFINITY
    val phaseSin = sin(phase)
    val phaseCos = cos(phase)
    fun point(index: Int): Offset {
        val at = index % CrestPoints.COUNT
        val ripple = CrestPoints.rippleSin[at] * phaseCos + CrestPoints.rippleCos[at] * phaseSin
        val reach = radius + amplitude * ripple
        return Offset(
            x = center.x + CrestPoints.cos[at] * reach,
            y = (center.y + CrestPoints.sin[at] * reach).coerceAtLeast(top)
        )
    }
    rewind()
    var bend = point(0)
    val start = (point(CrestPoints.COUNT - 1) + bend) / 2f
    moveTo(start.x, start.y)
    repeat(CrestPoints.COUNT) { index ->
        val next = point(index + 1)
        quadraticTo(bend.x, bend.y, (bend.x + next.x) / 2, (bend.y + next.y) / 2)
        bend = next
    }
    close()
}

private fun Color.scaled(fraction: Float): Color = copy(alpha = alpha * fraction)
