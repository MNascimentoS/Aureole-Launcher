package dev.mnascimentos.aureole.composable.sheets.model

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

private const val EMPHASIZED_X1 = 0.2f

/** A sheet growing into a full screen, and back (customize-screen-refactor D-32, D-54). */
object SheetRevealSpec {
    const val DURATION_MS = 420

    /** Where the screen's top starts, as a share of its height: about where the sheet's top is. */
    const val START = 0.55f

    /** The screen is fully opaque past this share of the reveal. */
    const val OPAQUE_AT = 0.3f

    /** The items of the screen start their cascade this long after it starts growing. */
    const val CASCADE_DELAY_MS = 140

    /** Fast out, slow settle: the Material "emphasized" curve. */
    val EASING: Easing = CubicBezierEasing(EMPHASIZED_X1, 0f, 0f, 1f)
}

/**
 * The screen while it grows out of the sheet: at [fraction] 0 only the part below [SheetRevealSpec.START] shows, with
 * the sheet's rounded top ([radiusPx]); at 1, the whole screen.
 */
data class SheetRevealShape(val fraction: Float, val radiusPx: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val closed = 1f - fraction.coerceIn(0f, 1f)
        val corner = CornerRadius(radiusPx * closed)
        val top = size.height * SheetRevealSpec.START * closed
        return Outline.Rounded(
            RoundRect(rect = Rect(0f, top, size.width, size.height), topLeft = corner, topRight = corner)
        )
    }
}
