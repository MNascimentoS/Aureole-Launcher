package dev.mnascimentos.aureole.core.designsystem.utils

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.hazeGlass

/** Where the glass cannot blur (no hardware blur, or a screenshot render), the tint alone keeps the text legible. */
private const val FALLBACK_ALPHA = 0.85f

/**
 * The glass of a card, popup or bar: what is behind it, blurred by [blurRadius] and bent at the edges, under [tint],
 * with a light rim and a thin outline that follow [shape]. The tint is the only color over the blur, so no background
 * goes on top. The outline is drawn just outside [shape]: clip the content after this, never before.
 */
fun Modifier.glassSurface(hazeState: HazeState, blurRadius: Dp, tint: Color, shape: RoundedCornerShape): Modifier =
    hazeGlass(
        input = HazeInput.Sources(hazeState),
        style = GlassStyle.regular.then {
            optics(GlassOptics.regular.copy(blurRadius = OpticalSizeValue.Fixed(blurRadius)))
            tint(tint)
            fallbackColor(tint.copy(alpha = FALLBACK_ALPHA))
            shape(shape)
        }
    )

/** The blur of a whole screen behind an overlay, under [tint]: no edges, so no glass. */
fun Modifier.backdropBlur(hazeState: HazeState, blurRadius: Dp, tint: Color): Modifier = hazeBlur(
    input = HazeInput.Sources(hazeState),
    style = HazeBlurStyle {
        blurEnabled(true)
        blurRadius(blurRadius)
        colorEffects(listOf(HazeColorEffect.tint(tint)))
    }
)
