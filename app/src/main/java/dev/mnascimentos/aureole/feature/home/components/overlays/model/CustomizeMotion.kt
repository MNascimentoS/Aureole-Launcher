package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.MutableFloatState
import androidx.compose.ui.geometry.Rect
import dev.mnascimentos.aureole.composable.sheets.model.SheetRevealSpec

/** Lets the entry spring settle to the pixel instead of stopping 1% short. */
private const val PREVIEW_ENTER_THRESHOLD = 0.001f

/** Times and shares of the Customize's own motion. */
object CustomizeMotionSpec {
    /** The rows of the Customize sheet start their cascade this long after it starts rising. */
    const val ROWS_CASCADE_DELAY_MS = 80

    /**
     * The widget hub springing up: it goes past its place, reaching the farthest point at this time, and comes back.
     * The spring itself depends on the height of the screen ([hubRiseSpring]).
     */
    const val HUB_RISE_PEAK_MS = 392

    /** Lets the spring of the hub run to the end instead of stopping 1% short, in the middle of the way back. */
    const val HUB_RISE_THRESHOLD = 0.0005f

    /**
     * The pieces of the hub coming in, each fading in and rising in this time: the title first, then each label and
     * each card, a row after the other and the second column after the first.
     */
    const val HUB_ITEM_ENTER_MS = 380
    val HUB_ITEM_EASING: Easing = SheetRevealSpec.EASING
    const val HUB_TITLE_DELAY_MS = 80
    const val HUB_LABEL_DELAY_MS = 110
    const val HUB_LABEL_STEP_MS = 140
    const val HUB_CARD_DELAY_MS = 140
    const val HUB_ROW_STEP_MS = 70
    const val HUB_COLUMN_STEP_MS = 30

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
     * The preview sheet of the widget hub leaving: it slides down, the scrim behind it fades, all in this
     * time and on the exit curve of the overlay sheets.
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
 * What a card of the widget hub tells the screen.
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
 * the whole of its [height] is below where it rests, so it is off the screen.
 */
fun previewExitOffset(exit: Float, dragY: Float, height: Float): Float =
    (height - dragY).coerceAtLeast(0f) * exit.coerceIn(0f, 1f)

/**
 * How the preview sheet of the hub is drawn: the card is always solid; only the outline of the preview
 * follows the user's "Cards and glass".
 *
 * @property glass The user's "Cards and glass".
 * @property previewSeed Fixes the apps and the folder icon the preview draws (screenshot tests); null for a new draw
 * at every opening.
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
