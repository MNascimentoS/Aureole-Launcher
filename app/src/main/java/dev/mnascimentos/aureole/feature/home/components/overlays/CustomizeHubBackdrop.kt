package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.areAnimationsEnabled
import dev.mnascimentos.aureole.feature.home.components.onboarding.WelcomeStarsComponent
import dev.mnascimentos.aureole.feature.home.components.onboarding.drawRadialGlow
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingMotionSpec
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics

/**
 * What sits behind the title and the grid of the widget hub: the stars of the
 * welcome and its radial glow in the theme's `outline`, centred on the title at [glowCenterY] from the top. It does not
 * scroll with the grid. The glow pulses in the time of the welcome and the stars glow, dim and drift as they do there;
 * with the animations off both stand still.
 */
@Composable
internal fun CustomizeHubBackdrop(glowCenterY: Dp, modifier: Modifier = Modifier) {
    val isAnimated = areAnimationsEnabled()
    if (isAnimated) {
        val transition = rememberInfiniteTransition(label = "hubBackdrop")
        val pulse = transition.animateFloat(
            initialValue = 1f,
            targetValue = OnboardingMotionSpec.GLOW_PULSE_SCALE,
            animationSpec = infiniteRepeatable(tween(OnboardingMotionSpec.GLOW_PULSE_MS / 2), RepeatMode.Reverse),
            label = "hubGlowPulse"
        )
        HubBackdropLayers(glowCenterY, isAnimated = true, pulse = { pulse.value }, modifier = modifier)
    } else {
        HubBackdropLayers(glowCenterY, isAnimated = false, pulse = { 1f }, modifier = modifier)
    }
}

/** Glow under the stars; [pulse] is read in the draw phase, so nothing recomposes as it moves. */
@Composable
private fun HubBackdropLayers(
    glowCenterY: Dp,
    isAnimated: Boolean,
    pulse: () -> Float,
    modifier: Modifier = Modifier
) {
    val glow = AureoleDS.colors.outline.copy(alpha = CustomizeMetrics.HUB_GLOW_ALPHA)
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRadialGlow(
                color = glow,
                radius = CustomizeMetrics.HUB_GLOW_RADIUS.toPx() * pulse(),
                center = Offset(size.width / 2, glowCenterY.toPx())
            )
        }
        WelcomeStarsComponent(isAnimated = isAnimated, modifier = Modifier.matchParentSize())
    }
}

private val PREVIEW_GLOW_CENTER = 120.dp

@AureolePreview
@Composable
private fun CustomizeHubBackdropPreview() {
    AureoleLauncherTheme {
        CustomizeHubBackdrop(
            glowCenterY = PREVIEW_GLOW_CENTER,
            modifier = Modifier.fillMaxSize().background(AureoleDS.colors.background)
        )
    }
}
