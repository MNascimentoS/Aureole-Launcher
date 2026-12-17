package dev.mnascimentos.aureole.composable.undo.model

import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import kotlin.math.abs
import kotlin.math.sign

const val UNDO_SNACKBAR_DURATION_MS = 4000L

/**
 * One pending "Undo" offer. A new [id] means a new offer, even when the text is the same. [actionLabel] is the text
 * of the button when the offer is not an undo ("Try again"); null is "Undo". With [hasAction] false it is only a
 * notice: the message and the draining bar, no button.
 */
data class UndoSnackbarState(
    val id: Long,
    val message: TextResource,
    val durationMs: Long = UNDO_SNACKBAR_DURATION_MS,
    val actionLabel: TextResource? = null,
    val hasAction: Boolean = true,
)

/** Share of the snackbar width a sideways swipe must pass to dismiss it (clock-round-10 RF-12, D-12 A). */
const val UNDO_DISMISS_DISTANCE_SHARE = 0.35f

/** A sideways fling faster than this, in dp per second, dismisses even short of the distance. */
const val UNDO_DISMISS_VELOCITY_DP = 900f

/**
 * Whether letting go of a snackbar swiped [offsetPx] sideways (either side) at [velocityPx] per second dismisses it:
 * past [UNDO_DISMISS_DISTANCE_SHARE] of its [widthPx], or flung that way fast enough. Short of it, it slides back.
 * [density] turns the velocity into dp.
 */
fun shouldDismissUndo(offsetPx: Float, widthPx: Float, velocityPx: Float, density: Float): Boolean {
    if (offsetPx == 0f || widthPx <= 0f) return false
    val isFar = abs(offsetPx) >= widthPx * UNDO_DISMISS_DISTANCE_SHARE
    val isFlung = sign(velocityPx) == sign(offsetPx) && abs(velocityPx) / density >= UNDO_DISMISS_VELOCITY_DP
    return isFar || isFlung
}

/** Opacity of a snackbar swiped [offsetPx] sideways: fades as it leaves, gone at its full [widthPx]. */
fun undoSwipeAlpha(offsetPx: Float, widthPx: Float): Float =
    if (widthPx <= 0f) 1f else 1f - (abs(offsetPx) / widthPx).coerceIn(0f, 1f)
