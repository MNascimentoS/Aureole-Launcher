package dev.mnascimentos.aureole.feature.home.components.common

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.utils.outsetCorner
import dev.mnascimentos.aureole.feature.home.model.HomeCustomizeMotion
import dev.mnascimentos.aureole.feature.home.model.HomeMotionMetrics
import dev.mnascimentos.aureole.feature.home.model.landingStart
import kotlinx.coroutines.flow.first

/**
 * The home steps back while the Customize is up, and comes forward when it closes (D-32). With the waves of a hold it
 * steps back under them, so it is still by the time the Customize blurs it (D-37).
 */
@Composable
fun Modifier.customizeRecede(motion: HomeCustomizeMotion): Modifier {
    val isReceded by remember(motion) {
        derivedStateOf { motion.isReceded || motion.ring?.isTakingHome == true }
    }
    val scale by animateFloatAsState(
        targetValue = if (isReceded) HomeMotionMetrics.RECEDE_SCALE else 1f,
        animationSpec = tween(HomeMotionMetrics.RECEDE_MS, easing = FastOutSlowInEasing),
        label = "customizeRecede"
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * A cell born right after a component was added from the Customize flies from where its preview was to its place,
 * lands with a soft bounce and gets an outline that opens and fades (D-32). Any other cell is left as it is.
 */
@Composable
fun Modifier.homeLanding(motion: HomeCustomizeMotion?): Modifier {
    val from = remember { motion?.claimLanding(SystemClock.uptimeMillis()) } ?: return this
    val flight = remember { Animatable(0f) }
    val pulse = remember { Animatable(0f) }
    var bounds by remember { mutableStateOf<Rect?>(null) }
    val color = AureoleDS.colors.onSurfaceHigh
    val radius = AureoleDS.dimens.radiusMedium
    LaunchedEffect(Unit) {
        flight.animateTo(1f, spring(HomeMotionMetrics.LANDING_DAMPING, HomeMotionMetrics.LANDING_STIFFNESS))
    }
    LaunchedEffect(Unit) {
        snapshotFlow { flight.value >= HomeMotionMetrics.PULSE_START }.first { it }
        pulse.animateTo(1f, tween(HomeMotionMetrics.PULSE_MS))
    }
    return this
        .onGloballyPositioned { if (bounds == null) bounds = it.boundsInWindow() }
        .graphicsLayer {
            val to = bounds
            if (to == null) {
                alpha = 0f
            } else {
                val start = landingStart(from, to)
                val left = 1f - flight.value
                translationX = start.offset.x * left
                translationY = start.offset.y * left
                scaleX = 1f + (start.scale - 1f) * left
                scaleY = scaleX
            }
        }
        .drawWithContent {
            drawContent()
            val opened = pulse.value
            if (opened > 0f && opened < 1f) {
                val grown = HomeMotionMetrics.PULSE_GROWTH.toPx() * opened
                drawRoundRect(
                    color = color.copy(alpha = HomeMotionMetrics.PULSE_ALPHA * (1f - opened)),
                    topLeft = Offset(-grown, -grown),
                    size = Size(size.width + grown * 2, size.height + grown * 2),
                    cornerRadius = CornerRadius(outsetCorner(radius.toPx(), grown)),
                    style = Stroke(HomeMotionMetrics.PULSE_STROKE.toPx())
                )
            }
        }
}
