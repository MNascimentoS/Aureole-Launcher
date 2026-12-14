package dev.mnascimentos.aureole.feature.home.components.onboarding

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.drawHoldAndRelease
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.rememberOnboardingLoopsEnabled
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingGlass
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingMotionSpec

private const val SETTLED_PHASE = 0.45f

/**
 * The card of the "hold the clock" demo (customize-screen-refactor D-33), shown before the clock editor of the
 * onboarding: holding an item and letting go opens its own options, holding on customizes the
 * screen. At the bottom, away from the clock; "Show me" opens the editor for the user. Only the button takes
 * touches, so the real hold reaches the clock.
 */
@Composable
fun OnboardingHoldDemoCard(
    isVisible: Boolean,
    glass: OnboardingGlass,
    onShowMe: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        OnboardingCardEntrance(
            fromTop = false,
            modifier = Modifier
                .widthIn(max = OnboardingMotionSpec.CHECKLIST_MAX_WIDTH)
                .navigationBarsPadding()
                .padding(AureoleDS.dimens.medium)
        ) {
            OnboardingGlassCard(
                glass = glass,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
                    AureoleText(
                        text = stringResource(R.string.home_onboarding_hold_demo_title),
                        color = AureoleDS.colors.onSurfaceHigh,
                        format = AureoleTextFormatParams(style = AureoleDS.typography.titleLarge)
                    )
                    AureoleText(
                        text = stringResource(R.string.home_onboarding_hold_demo_body),
                        color = AureoleDS.colors.onSurfaceMedium,
                        format = AureoleTextFormatParams(style = AureoleDS.typography.bodyLarge)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OnboardingTextButton(
                            text = stringResource(R.string.home_onboarding_coach_show_me),
                            onClick = onShowMe
                        )
                    }
                }
            }
        }
    }
}

/**
 * The ghost finger of the "hold the clock" demo (D-33), over the item to hold: it presses, the item gets the
 * outline of a marked component, and it lifts. A plain canvas with no pointer input, so the real hold reaches the
 * item; still, in its marked frame, with the system animations off.
 */
@Composable
fun OnboardingHoldDemoHand(modifier: Modifier = Modifier) {
    val loopsEnabled = rememberOnboardingLoopsEnabled()
    val loopMs = OnboardingMotionSpec.HAND_HOLD_LOOP_MS
    val phase = rememberInfiniteTransition(label = "holdDemoHand").animateFloat(
        initialValue = if (loopsEnabled) 0f else SETTLED_PHASE,
        targetValue = if (loopsEnabled) 1f else SETTLED_PHASE,
        animationSpec = infiniteRepeatable(tween(loopMs, easing = LinearEasing)),
        label = "holdDemoHandPhase"
    )
    val color = AureoleDS.colors.onSurfaceHigh
    val radius = AureoleDS.dimens.radiusMedium
    Canvas(modifier = modifier) { drawHoldAndRelease(phase, loopMs, color, radius) }
}

@AureolePreview
@Composable
private fun OnboardingHoldDemoPreview() {
    AureoleLauncherTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            OnboardingHoldDemoHand(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(AureoleDS.dimens.xLarge)
                    .fillMaxWidth()
                    .padding(bottom = AureoleDS.dimens.sizeExtraLarge)
            )
            OnboardingHoldDemoCard(isVisible = true, glass = OnboardingGlass(), onShowMe = {})
        }
    }
}
