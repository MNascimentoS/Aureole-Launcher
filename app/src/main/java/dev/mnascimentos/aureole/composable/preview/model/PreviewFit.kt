package dev.mnascimentos.aureole.composable.preview.model

/**
 * Scale of the editor preview of a component measured [widthDp] × [heightDp] on the home (the clock, the app &
 * folder group), in a room [roomWidthDp] × [roomHeightDp]: the real size (1) when it fits, shrunk just enough when it
 * does not, never grown. A room with no bound in one direction does not limit it.
 */
fun previewFitScale(widthDp: Float, heightDp: Float, roomWidthDp: Float, roomHeightDp: Float): Float {
    if (widthDp <= 0f || heightDp <= 0f) return 1f
    val widthScale = if (roomWidthDp.isFinite()) roomWidthDp / widthDp else 1f
    val heightScale = if (roomHeightDp.isFinite()) roomHeightDp / heightDp else 1f
    return minOf(1f, widthScale, heightScale).coerceAtLeast(0f)
}

/**
 * Most the editor preview grows next to its sheet: one and a half times its size on the home. A card of the home
 * still fills the column (274 dp to 386 dp is 1.41 times), and a clock without a card, which is only text, does not
 * take the whole column and look oversized (clock-round-13 D-15).
 */
const val PREVIEW_MAX_GROWTH = 1.5f

/**
 * Scale of the editor preview next to its sheet (landscape, clock-round-13 RF-12, D-10 B): the visible part of the
 * component, [widthDp] × [heightDp], grows to the width of the room, keeping its proportion, never taller than the
 * room and never past [PREVIEW_MAX_GROWTH]; it shrinks when it does not fit. A room with no bound in one direction
 * does not limit it; with none at all, the real size.
 */
fun previewFillScale(widthDp: Float, heightDp: Float, roomWidthDp: Float, roomHeightDp: Float): Float {
    if (widthDp <= 0f || heightDp <= 0f) return 1f
    val widthScale = if (roomWidthDp.isFinite()) roomWidthDp / widthDp else Float.POSITIVE_INFINITY
    val heightScale = if (roomHeightDp.isFinite()) roomHeightDp / heightDp else Float.POSITIVE_INFINITY
    val scale = minOf(widthScale, heightScale)
    return if (scale.isFinite()) scale.coerceIn(0f, PREVIEW_MAX_GROWTH) else 1f
}

/** The preview scale for its layout: filling the column next to the sheet ([isSideBySide]), the real size above it. */
fun previewScale(
    isSideBySide: Boolean,
    widthDp: Float,
    heightDp: Float,
    roomWidthDp: Float,
    roomHeightDp: Float
): Float =
    if (isSideBySide) {
        previewFillScale(widthDp, heightDp, roomWidthDp, roomHeightDp)
    } else {
        previewFitScale(widthDp, heightDp, roomWidthDp, roomHeightDp)
    }
