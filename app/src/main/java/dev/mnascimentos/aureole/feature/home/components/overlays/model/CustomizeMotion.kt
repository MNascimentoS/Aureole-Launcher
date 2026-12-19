package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.MutableFloatState
import androidx.compose.ui.geometry.Rect

/** Lets the entry spring settle to the pixel instead of stopping 1% short. */
private const val PREVIEW_ENTER_THRESHOLD = 0.001f

/** Times and shares of the Customize's own motion (customize-screen-refactor D-32). */
object CustomizeMotionSpec {
    /** The rows of the Customize sheet start their cascade this long after it starts rising. */
    const val ROWS_CASCADE_DELAY_MS = 80

    /**
     * The preview sheet of the widget hub coming in: it rises from below the screen on the spring of the other action
     * sheets (`AureoleEditOverlaySheet`), with no bounce.
     */
    val PREVIEW_ENTER: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
        visibilityThreshold = PREVIEW_ENTER_THRESHOLD
    )

    /**
     * The preview sheet of the widget hub leaving: it slides down, the scrim and the blur behind it fade, all in this
     * time and on the exit curve of the overlay sheets (hub-widgets RF-09).
     */
    const val PREVIEW_EXIT_MS = 300
    val PREVIEW_EXIT_EASING: Easing = FastOutLinearInEasing
}

/**
 * How far below its place the preview sheet of the hub is at [progress] of its way in, in pixels: it rises from below
 * the screen, all of its [height] down, as the other action sheets do.
 */
fun previewEnterOffset(progress: Float, height: Float): Float = (1f - progress.coerceIn(0f, 1f)) * height

/**
 * What a card of the widget hub tells the screen (hub-widgets RF-14, RF-15; customize-hub-changes RF-02).
 *
 * @property onAdd The "+" of the card was tapped: add the item; the bounds are its icon's, in the window.
 * @property onDetails The card was tapped anywhere else, "See details" included: open the preview sheet.
 */
data class AddWidgetsGridCallbacks(
    val onAdd: (CustomizeAddItem, Rect?) -> Unit,
    val onDetails: (CustomizeAddItem) -> Unit
)

/**
 * How far down the preview sheet is while it leaves, in pixels, on top of the [dragY] a drag left it at: at [exit] 1
 * the whole of its [height] is below where it rests, so it is off the screen (hub-widgets RF-09).
 */
fun previewExitOffset(exit: Float, dragY: Float, height: Float): Float =
    (height - dragY).coerceAtLeast(0f) * exit.coerceIn(0f, 1f)

/**
 * How the preview sheet of the hub is drawn (D-15 A): the card is always solid; only the outline of the preview
 * follows the user's "Cards and glass".
 *
 * @property glass The user's "Cards and glass".
 * @property previewSeed Fixes the apps and the folder icon the preview draws (screenshot tests); null for a new draw
 * at every opening (customize-hub-changes RF-05).
 */
data class AddSheetLook(val glass: HubGlass = HubGlass(), val previewSeed: Int? = null)

/**
 * Where the preview sheet is drawn at each frame: [offsetY], how far below its place it is for its height while it
 * comes in or leaves, plus how far a drag has pulled it down ([dragY]), both in pixels.
 */
class AddSheetPlace(val dragY: MutableFloatState, val offsetY: (Float) -> Float)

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
