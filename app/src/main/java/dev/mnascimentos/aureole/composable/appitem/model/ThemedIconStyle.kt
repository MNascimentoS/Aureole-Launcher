package dev.mnascimentos.aureole.composable.appitem.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Opacity of the tile behind a themed icon. */
private const val THEMED_BOX_ALPHA = 0.85f

/**
 * Share of the icon size left as padding between the tile and the themed glyph. Every glyph is cropped to its
 * drawing and fills its square (themed-icons RF-03), so this alone sets its size on the tile: a little over half.
 */
const val THEMED_BOX_PADDING_RATIO = 0.22f

/**
 * Margin around an app icon drawn in a square [size] wide with no tile of its own (the apps of a group): the themed
 * glyph gets the same share it has on a tile, so it does not fill the square; any other icon gets none.
 */
fun themedIconInset(isThemed: Boolean, size: Dp): Dp = if (isThemed) size * THEMED_BOX_PADDING_RATIO else 0.dp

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
