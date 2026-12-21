package dev.mnascimentos.aureole.feature.home.components.onboarding

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.core.designsystem.icons.Logo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.WelcomeMotion
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.WelcomeStarsSpec
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.alphaAt
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.driftDpAt
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.welcomeStars

private const val RING_STROKE_FRACTION = 0.025f
private const val LOGO_FRACTION = 0.5f
private const val GLOW_RADIUS_FACTOR = 1.6f
private const val GLOW_ALPHA = 0.55f
private const val START_ANGLE = -90f
private const val FULL_SWEEP = 360f

/**
 * Ring, radial glow and logo of the welcome. [motion] is read in the draw and layer phases,
 * so the ignition animates without recomposing.
 */
@Composable
fun WelcomeHaloComponent(
    motion: WelcomeMotion,
    modifier: Modifier = Modifier,
    size: Dp = AureoleDS.dimens.sizeExtraLarge
) {
    val ringColor = AureoleDS.colors.onSurfaceHigh
    val glowColor = AureoleDS.colors.outline
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val glowRadius = this.size.minDimension / 2 * GLOW_RADIUS_FACTOR * motion.glow.value
            drawRadialGlow(color = glowColor.copy(alpha = GLOW_ALPHA), radius = glowRadius)
            val stroke = this.size.minDimension * RING_STROKE_FRACTION
            drawArc(
                color = ringColor,
                startAngle = START_ANGLE,
                sweepAngle = FULL_SWEEP * motion.ring.value,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        AureoleDS.icons.Logo(
            modifier = Modifier
                .size(size * LOGO_FRACTION)
                .graphicsLayer {
                    alpha = motion.logo.value
                    scaleX = motion.logoScale
                    scaleY = motion.logoScale
                },
            tint = ringColor
        )
    }
}

/**
 * The radial glow of the halo: [color] at [center] fading to nothing at [radius]. Shared with the backdrop of the
 * widget hub.
 */
fun DrawScope.drawRadialGlow(color: Color, radius: Float, center: Offset = this.center) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = 0f)),
            center = center,
            radius = radius.coerceAtLeast(1f)
        ),
        radius = radius,
        center = center
    )
}

/**
 * The star field behind the welcome and the widget hub. With [isAnimated] each star glows and dims softly in a rhythm
 * of its own and drifts up and down; without it, and in a preview, they stand still. The clock is read in the draw
 * phase, so nothing recomposes as they move.
 */
@Composable
fun WelcomeStarsComponent(
    isAnimated: Boolean,
    modifier: Modifier = Modifier
) {
    val stars = remember { welcomeStars() }
    val starColor = AureoleDS.colors.onSurfaceHigh
    val clock = remember { mutableLongStateOf(0L) }
    val isMoving = isAnimated && !LocalInspectionMode.current
    if (isMoving) {
        LaunchedEffect(Unit) {
            val start = withInfiniteAnimationFrameMillis { it }
            while (true) clock.longValue = withInfiniteAnimationFrameMillis { it } - start
        }
    }
    Canvas(modifier = modifier) {
        val timeMs = if (isMoving) clock.longValue else null
        stars.forEach { star ->
            drawCircle(
                color = starColor.copy(alpha = star.alphaAt(timeMs)),
                radius = WelcomeStarsSpec.MAX_RADIUS_DP * density * star.depth,
                center = Offset(star.x * size.width, star.y * size.height + star.driftDpAt(timeMs) * density)
            )
        }
    }
}

@AureolePreview
@Composable
private fun WelcomeHaloPreview() {
    AureoleLauncherTheme {
        Box {
            WelcomeStarsComponent(isAnimated = false, modifier = Modifier.matchParentSize())
            WelcomeHaloComponent(motion = remember { WelcomeMotion(isSettled = true) })
        }
    }
}
