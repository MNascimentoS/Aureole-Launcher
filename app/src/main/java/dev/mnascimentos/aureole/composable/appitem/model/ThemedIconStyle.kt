package dev.mnascimentos.aureole.composable.appitem.model

import androidx.compose.ui.graphics.Color

/** Opacity of the tile behind a themed icon. */
private const val THEMED_BOX_ALPHA = 0.85f

/**
 * Share of the icon size left as padding between the tile and the themed glyph. Every glyph is cropped to its
 * drawing and fills its square (themed-icons RF-03), so this alone sets its size on the tile: a little over half.
 */
const val THEMED_BOX_PADDING_RATIO = 0.22f

/**
 * Look of a themed app icon, the one rule shared by the home and the previews: a tile in the surface variant color
 * with the monochrome glyph on top, in the strongest text color of the theme so it reads on any palette
 * (themed-icons RF-04, D-01).
 *
 * @property tile Fill of the tile behind the glyph.
 * @property tint Color of the glyph.
 */
data class ThemedIconStyle(val tile: Color, val tint: Color)

/** The themed icon look for a theme with these colors. */
fun themedIconStyleOf(surfaceVariant: Color, onSurfaceHigh: Color): ThemedIconStyle =
    ThemedIconStyle(tile = surfaceVariant.copy(alpha = THEMED_BOX_ALPHA), tint = onSurfaceHigh)
