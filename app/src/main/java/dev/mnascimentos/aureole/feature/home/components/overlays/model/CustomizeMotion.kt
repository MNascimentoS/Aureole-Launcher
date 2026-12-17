package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.runtime.MutableFloatState
import androidx.compose.ui.geometry.Rect
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.sheets.model.SheetRevealSpec

/** Times and shares of the Customize's own motion (customize-screen-refactor D-32). */
object CustomizeMotionSpec {
    /** The rows of the Customize sheet start their cascade this long after it starts rising. */
    const val ROWS_CASCADE_DELAY_MS = 80

    /** A card growing into its action sheet, and back. */
    const val MORPH_MS = 440

    /** The sheet's surface is opaque past this share of the morph; its content fades in between the next two. */
    const val MORPH_SURFACE_AT = 0.25f
    const val MORPH_CONTENT_FROM = 0.35f
    const val MORPH_CONTENT_TO = 0.85f

    /** Fast out, slow settle: the Material "emphasized" curve. */
    val EMPHASIZED = SheetRevealSpec.EASING

    /**
     * The preview sheet of the widget hub leaving: it slides down, the scrim and the blur behind it fade, all in this
     * time and on the exit curve of the overlay sheets (hub-widgets RF-09).
     */
    const val PREVIEW_EXIT_MS = 300
    val PREVIEW_EXIT_EASING: Easing = FastOutLinearInEasing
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

/**
 * What a card of the widget hub tells the screen (hub-widgets RF-14, RF-15).
 *
 * @property onAdd The "+" or the body of the card was tapped: add the item; the bounds are its icon's, in the window.
 * @property onDetails The "See details" link was tapped: open the preview sheet; the bounds are the card's, in the
 * root.
 */
data class AddWidgetsGridCallbacks(
    val onAdd: (CustomizeAddItem, Rect?) -> Unit,
    val onDetails: (CustomizeAddItem, Rect?) -> Unit
)

/**
 * How far down the preview sheet is while it leaves, in pixels, on top of the [dragY] a drag left it at: at [exit] 1
 * the whole of its [height] is below where it rests, so it is off the screen (hub-widgets RF-09).
 */
fun previewExitOffset(exit: Float, dragY: Float, height: Float): Float =
    (height - dragY).coerceAtLeast(0f) * exit.coerceIn(0f, 1f)

/**
 * How the preview sheet of the hub is drawn (RF-17, D-14 A, D-15 A).
 *
 * @property glass The user's "Cards and glass".
 * @property haze The hub behind the sheet, which its glass blurs; null draws it solid.
 */
data class AddSheetLook(val glass: HubGlass = HubGlass(), val haze: HazeState? = null)

/**
 * Where the preview sheet is drawn at each frame: the [frame] of its entrance for its height, plus how far a drag
 * has pulled it down ([dragY], in pixels).
 */
class AddSheetPlace(val dragY: MutableFloatState, val frame: (Float) -> SheetMorphFrame)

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
    val onTakeOff: (Rect) -> Unit = {}
)
