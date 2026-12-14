package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.State
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.feature.home.components.common.drawHoldCircle
import dev.mnascimentos.aureole.feature.home.components.common.drawHoldFront
import dev.mnascimentos.aureole.feature.home.components.common.drawHoldMark
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.EdgeScrubPath
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingMotionSpec
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.ScrubberDimensions
import dev.mnascimentos.aureole.feature.home.model.HomeHoldFront
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.holdWaveRadius
import dev.mnascimentos.aureole.feature.home.model.holdWaveReach

private const val FINGER_ALPHA = 0.9f
private const val TRAIL_ALPHA = 0.35f
private const val SWIPE_START_Y = 0.78f

/** Below the coach card, so the finger and its trail never pass under it. */
private const val PRESS_Y = 0.6f
private const val FADE_OUT_START = 0.8f

/** When the circle of the "touch and hold" closes; the waves take the rest of the loop. */
private const val PRESS_CLOSE = 0.55f

/** The "hold and let go" loop (D-33): when the outline of the item shows, and when the finger lifts. */
private const val HOLD_MARK_START = 0.25f
private const val HOLD_LIFT_START = 0.6f
private const val HOLD_RAMP = 0.1f

private fun fadeFor(phase: Float, loopMs: Int): Float {
    val appear = OnboardingMotionSpec.HAND_APPEAR_MS.toFloat() / loopMs
    return when {
        phase < appear -> phase / appear
        phase > FADE_OUT_START -> ((1f - phase) / (1f - FADE_OUT_START)).coerceIn(0f, 1f)
        else -> 1f
    }
}

private fun DrawScope.drawFinger(center: Offset, alpha: Float, color: Color) {
    drawCircle(color.copy(alpha = FINGER_ALPHA * alpha), OnboardingMotionSpec.HAND_FINGER_RADIUS.toPx(), center)
}

internal fun DrawScope.drawSwipeUp(phase: State<Float>, loopMs: Int, color: Color) {
    val t = FastOutSlowInEasing.transform((phase.value / FADE_OUT_START).coerceIn(0f, 1f))
    val start = Offset(size.width / 2, size.height * SWIPE_START_Y)
    val finger = start.copy(y = start.y - size.height * OnboardingMotionSpec.HAND_SWIPE_TRAVEL * t)
    val alpha = fadeFor(phase.value, loopMs)
    val trailWidth = OnboardingMotionSpec.HAND_TRAIL_WIDTH.toPx()
    drawLine(color.copy(alpha = TRAIL_ALPHA * alpha), start, finger, trailWidth, StrokeCap.Round)
    drawFinger(finger, alpha, color)
}

/** Finger position of the edge scrub hint at [phase] (0..1): pull in from the edge, pause, then slide down. */
internal fun edgeScrubPoint(phase: Float, path: EdgeScrubPath): Offset {
    val pullRaw = phase / OnboardingMotionSpec.HAND_EDGE_PULL_END
    val pull = FastOutSlowInEasing.transform(pullRaw.coerceIn(0f, 1f))
    val slideSpan = OnboardingMotionSpec.HAND_EDGE_SLIDE_END - OnboardingMotionSpec.HAND_EDGE_SLIDE_START
    val slideRaw = (phase - OnboardingMotionSpec.HAND_EDGE_SLIDE_START) / slideSpan
    val slide = FastOutSlowInEasing.transform(slideRaw.coerceIn(0f, 1f))
    return Offset(
        x = path.edgeX + path.inwardSign * path.pullPx * pull,
        y = path.startY + (path.endY - path.startY) * slide
    )
}

internal fun DrawScope.drawEdgeScrub(phase: State<Float>, isLeftHandedMode: Boolean, color: Color) {
    val (startY, endY) = scrubberHintPath(size.height, ScrubberDimensions.PaddingBottom.toPx())
    val path = EdgeScrubPath(
        edgeX = if (isLeftHandedMode) 0f else size.width,
        inwardSign = if (isLeftHandedMode) 1f else -1f,
        pullPx = OnboardingMotionSpec.HAND_EDGE_PULL_TRAVEL.toPx(),
        startY = startY,
        endY = endY
    )
    val finger = edgeScrubPoint(phase.value, path)
    val alpha = fadeFor(phase.value, OnboardingMotionSpec.HAND_EDGE_LOOP_MS)
    val trailColor = color.copy(alpha = TRAIL_ALPHA * alpha)
    val trailWidth = OnboardingMotionSpec.HAND_TRAIL_WIDTH.toPx()
    // Two segments draw the whole "L": edge to the pulled point, then the pulled point to the finger.
    drawLine(trailColor, Offset(path.edgeX, startY), Offset(finger.x, startY), trailWidth, StrokeCap.Round)
    if (finger.y > startY) {
        drawLine(trailColor, Offset(path.pulledX, startY), finger, trailWidth, StrokeCap.Round)
    }
    drawFinger(finger, alpha, color)
}

/**
 * A finger holds an empty spot: the home's own circle fills around it and, closed, becomes the waves
 * (customize-screen-refactor RF-16, D-37).
 */
internal fun DrawScope.drawPressAndHold(phase: State<Float>, loopMs: Int, color: Color, path: Path) {
    val center = Offset(size.width / 2, size.height * PRESS_Y)
    val alpha = fadeFor(phase.value, loopMs)
    val ink = color.copy(alpha = alpha)
    if (phase.value < PRESS_CLOSE) {
        drawHoldCircle(center, phase.value / PRESS_CLOSE, ink)
    } else {
        val progress = ((phase.value - PRESS_CLOSE) / (1f - PRESS_CLOSE)).coerceIn(0f, 1f)
        val reach = holdWaveReach(center, Rect(Offset.Zero, size))
        val radius = holdWaveRadius(progress, HomeHoldMetrics.RING_RADIUS.toPx(), reach)
        drawHoldFront(HomeHoldFront(radius, progress), center, ink, path)
    }
    drawFinger(center, alpha, color)
}

/**
 * A finger holds the middle of the item, the item gets the outline of a marked component, and the finger lifts
 * (customize-screen-refactor D-33): the hold that opens a component's own options, with no waves.
 */
internal fun DrawScope.drawHoldAndRelease(phase: State<Float>, loopMs: Int, color: Color, cornerRadius: Dp) {
    val alpha = fadeFor(phase.value, loopMs)
    val marked = ((phase.value - HOLD_MARK_START) / HOLD_RAMP).coerceIn(0f, 1f)
    val lifted = ((phase.value - HOLD_LIFT_START) / HOLD_RAMP).coerceIn(0f, 1f)
    drawHoldMark(Rect(Offset.Zero, size), cornerRadius, color.copy(alpha = alpha * marked))
    drawFinger(Offset(size.width / 2, size.height / 2), alpha * (1f - lifted), color)
}
