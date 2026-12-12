package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

private const val EMPHASIZED_X1 = 0.2f

/** Times and shares of the Customize's own motion (customize-screen-refactor D-32). */
object CustomizeMotionSpec {
    /** The sheet growing into the "Add widgets" screen, and back. */
    const val REVEAL_MS = 420

    /** Where the screen's top starts, as a share of its height: about where the sheet's top is. */
    const val REVEAL_START = 0.55f

    /** The screen is fully opaque past this share of the reveal. */
    const val REVEAL_OPAQUE_AT = 0.3f

    /** The rows of the Customize sheet start their cascade this long after it starts rising. */
    const val ROWS_CASCADE_DELAY_MS = 80

    /** The cards of the screen start their cascade this long after it starts growing. */
    const val GRID_CASCADE_DELAY_MS = 140

    /** A card growing into its action sheet, and back. */
    const val MORPH_MS = 440

    /** The sheet's surface is opaque past this share of the morph; its content fades in between the next two. */
    const val MORPH_SURFACE_AT = 0.25f
    const val MORPH_CONTENT_FROM = 0.35f
    const val MORPH_CONTENT_TO = 0.85f

    /** Fast out, slow settle: the Material "emphasized" curve. */
    val EMPHASIZED = CubicBezierEasing(EMPHASIZED_X1, 0f, 0f, 1f)
}

/**
 * The "Add widgets" screen while it grows out of the sheet: at [fraction] 0 only the part below
 * [CustomizeMotionSpec.REVEAL_START] shows, with the sheet's rounded top ([radiusPx]); at 1, the whole screen.
 */
data class SheetRevealShape(val fraction: Float, val radiusPx: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val closed = 1f - fraction.coerceIn(0f, 1f)
        val corner = CornerRadius(radiusPx * closed)
        val top = size.height * CustomizeMotionSpec.REVEAL_START * closed
        return Outline.Rounded(
            RoundRect(rect = Rect(0f, top, size.width, size.height), topLeft = corner, topRight = corner)
        )
    }
}

/** One frame of the action sheet's way in: where it is drawn, and how much of it and of its content shows. */
data class SheetMorphFrame(
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val translationX: Float = 0f,
    val translationY: Float = 0f,
    val alpha: Float = 1f,
    val contentAlpha: Float = 1f
)

/**
 * The action sheet at [progress] of its way in. With the tapped card's [origin] and the sheet's [rest] bounds it
 * grows from the card to its place, the content fading in on the way; with no card it slides up from below its
 * [height]. Before the sheet is measured it is not drawn.
 */
fun sheetMorphAt(progress: Float, origin: Rect?, rest: Rect?, height: Float): SheetMorphFrame {
    val p = progress.coerceIn(0f, 1f)
    return when {
        origin == null -> SheetMorphFrame(translationY = (1f - p) * height)
        rest == null || rest.isEmpty -> SheetMorphFrame(alpha = 0f, contentAlpha = 0f)
        else -> cardMorphAt(p, origin, rest)
    }
}

private fun cardMorphAt(p: Float, origin: Rect, rest: Rect): SheetMorphFrame {
    val left = 1f - p
    val span = CustomizeMotionSpec.MORPH_CONTENT_TO - CustomizeMotionSpec.MORPH_CONTENT_FROM
    return SheetMorphFrame(
        scaleX = 1f + (origin.width / rest.width - 1f) * left,
        scaleY = 1f + (origin.height / rest.height - 1f) * left,
        translationX = (origin.left - rest.left) * left,
        translationY = (origin.top - rest.top) * left,
        alpha = (p / CustomizeMotionSpec.MORPH_SURFACE_AT).coerceAtMost(1f),
        contentAlpha = ((p - CustomizeMotionSpec.MORPH_CONTENT_FROM) / span).coerceIn(0f, 1f)
    )
}

/** What a card of the "Add widgets" grid tells the screen: where it is, in the root, then that it was tapped. */
data class AddWidgetsGridCallbacks(val onItem: (CustomizeAddItem) -> Unit, val onItemBounds: (Rect) -> Unit)

/** How the action sheet comes in: from the tapped card at [origin] (in the root), or from below with none. */
data class AddSheetMotion(val origin: Rect? = null, val onTakeOff: (Rect) -> Unit = {})

/** What the "Add widgets" screen does: go back, add an item, and tell where its preview was (in the window). */
data class AddWidgetsActions(
    val onBack: () -> Unit,
    val onAdd: (CustomizeAddItem) -> Unit,
    val onTakeOff: (Rect) -> Unit = {}
)

/** What the action sheet does: add its item, close, and tell where its preview is (in the window) when adding. */
data class AddSheetActions(
    val onAdd: (CustomizeAddItem) -> Unit,
    val onDismiss: () -> Unit,
    val onTakeOff: (Rect) -> Unit
)
