package dev.mnascimentos.aureole.core.designsystem.utils

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceSelection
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
 * Blur layer of the content of the home; the wallpaper is on layer 0. A glass card in the home only blurs what is in a
 * lower layer than the content it is in: on the same one it would draw nothing, not even its color (D-44).
 */
const val HOME_CONTENT_HAZE_LAYER = 1f

private val WallpaperOnly = HazeSourceSelection.All.where { it.zIndex < HOME_CONTENT_HAZE_LAYER }

/**
 * The glass of a card, popup or bar: what is behind it, blurred by [blurRadius] and bent at the edges, under [tint],
 * with a light rim and a thin outline that follow [shape]. The tint is the only color over the blur, so no background
 * goes on top. The outline is drawn just outside [shape]: clip the content after this, never before. With
 * [blursWallpaperOnly] only the wallpaper shows through it, not the rest of the home: what a card looks like there.
 */
fun Modifier.glassSurface(
    hazeState: HazeState,
    blurRadius: Dp,
    tint: Color,
    shape: RoundedCornerShape,
    blursWallpaperOnly: Boolean = false
): Modifier =
    hazeGlass(
        input = if (blursWallpaperOnly) HazeInput.Sources(hazeState, WallpaperOnly) else HazeInput.Sources(hazeState),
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
