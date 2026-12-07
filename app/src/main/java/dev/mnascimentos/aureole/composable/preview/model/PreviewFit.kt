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
 * Scale of the editor preview next to its sheet (landscape, clock-round-13 RF-12, D-10 B): the visible part of the
 * component, [widthDp] × [heightDp], grows (or shrinks) to the width of the room, keeping its proportion and never
 * taller than the room. A room with no bound in one direction does not limit it; with none at all, the real size.
 */
fun previewFillScale(widthDp: Float, heightDp: Float, roomWidthDp: Float, roomHeightDp: Float): Float {
    if (widthDp <= 0f || heightDp <= 0f) return 1f
    val widthScale = if (roomWidthDp.isFinite()) roomWidthDp / widthDp else Float.POSITIVE_INFINITY
    val heightScale = if (roomHeightDp.isFinite()) roomHeightDp / heightDp else Float.POSITIVE_INFINITY
    val scale = minOf(widthScale, heightScale)
    return if (scale.isFinite()) scale.coerceAtLeast(0f) else 1f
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
