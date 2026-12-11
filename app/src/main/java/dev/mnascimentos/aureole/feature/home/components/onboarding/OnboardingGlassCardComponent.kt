package dev.mnascimentos.aureole.feature.home.components.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.glassBlurRadius
import dev.mnascimentos.aureole.core.designsystem.utils.glassSurface
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingGlass

private const val SOLID_SURFACE_ALPHA = 0.94f

/** The card has text over the live home: never more see-through than this. */
private const val GLASS_MIN_ALPHA = 0.6f

/** Frosted card over the live home; a near-opaque surface when blur is unavailable. */
@Composable
fun OnboardingGlassCard(
    glass: OnboardingGlass,
    modifier: Modifier = Modifier,
    contentPadding: Dp = AureoleDS.dimens.medium,
    content: @Composable BoxScope.() -> Unit
) {
    val hazeState = glass.hazeState
    val shape = RoundedCornerShape(AureoleDS.dimens.radiusLarge)
    val surface = if (glass.isHazeEnabled && hazeState != null) {
        Modifier
            .glassSurface(
                hazeState = hazeState,
                blurRadius = glassBlurRadius(AureoleDS.dimens.large),
                tint = AureoleDS.colors.surfaceVariant.copy(alpha = glass.hazeOpacity.coerceAtLeast(GLASS_MIN_ALPHA)),
                shape = shape
            )
            .clip(shape)
    } else {
        Modifier.clip(shape).background(AureoleDS.colors.surface.copy(alpha = SOLID_SURFACE_ALPHA))
    }
    Box(
        modifier = modifier
            .then(surface)
            .padding(contentPadding),
        content = content
    )
}

@AureolePreview
@Composable
private fun OnboardingGlassCardPreview() {
    AureoleLauncherTheme {
        OnboardingGlassCard(glass = OnboardingGlass()) {
            AureoleText(
                text = stringResource(R.string.home_onboarding_welcome_title),
                color = AureoleDS.colors.onSurfaceHigh
            )
        }
    }
}
