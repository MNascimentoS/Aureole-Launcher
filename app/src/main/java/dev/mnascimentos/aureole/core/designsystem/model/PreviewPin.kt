package dev.mnascimentos.aureole.core.designsystem.model

/** Test tag of the preview slot above (or next to) the overlay sheet. */
const val OVERLAY_PREVIEW_TAG = "overlay_preview"

/**
 * Top of a pinned preview above a stacked sheet, in pixels from the top of the layout (clock-round-14 RF-02, D-02 A):
 * [gapPx] above the sheet top ([sheetTopPx]) like at rest, so it rises with the growing sheet, but never above
 * [topLimitPx] (the bottom of the status bar and top cutout), where it stays pinned.
 */
fun pinnedPreviewTop(sheetTopPx: Int, gapPx: Int, previewHeightPx: Int, topLimitPx: Int): Int =
    maxOf(topLimitPx, sheetTopPx - gapPx - previewHeightPx)

/**
 * Height a pinned preview takes above the expanded sheet, in pixels (clock-round-15 RF-01, D-01 A): the measured
 * [measuredPx], or [reservePx] (the tallest look the preview can take, e.g. the clock in every font) when that is
 * taller. Never less than the measured height, so the preview is never cut or covered. Since the sheet stops below
 * the reserved height, a shorter preview sits [PreviewPinSpace.gapPx] above it with the spare room on top (D-02 A).
 */
fun reservedPreviewHeight(measuredPx: Int, reservePx: Int?): Int = maxOf(measuredPx, reservePx ?: 0)

/**
 * Tallest the sheet may get below a pinned preview, in pixels (clock-round-14 RF-03, D-06 B): what is left of the
 * layout ([layoutHeightPx]) under the top limit, the preview and the gap, minus the bottom inset the sheet pads
 * itself with ([bottomInsetPx]), and never more than [expandedPx] (the 0.9 ceiling of every sheet). A short preview
 * leaves the sheet at [expandedPx], with the preview [gapPx] above it, short of the top limit.
 */
fun pinnedExpandedCeiling(expandedPx: Float, layoutHeightPx: Int, pin: PreviewPinSpace): Float {
    val room = layoutHeightPx - pin.topLimitPx - pin.previewHeightPx - pin.gapPx - pin.bottomInsetPx
    return minOf(expandedPx, room.coerceAtLeast(0).toFloat())
}

/**
 * Highest the sheet expands to, in pixels: [expandedPx] when no pinned preview sets a [ceilingPx]; else the lower of
 * the two, or null when that leaves the sheet no taller than at rest ([restPx]): it then does not expand and its
 * content scrolls inside it (clock-round-14 RF-03).
 */
fun expandedCeilingOrNull(expandedPx: Float, ceilingPx: Float?, restPx: Float): Float? {
    if (ceilingPx == null) return expandedPx
    return minOf(expandedPx, ceilingPx).takeIf { it > restPx }
}

/**
 * Height the preview gets above the sheet at rest, in pixels: the layout minus the rest sheet, the gap and the top
 * padding. The preview scales itself to it (`previewFitScale`), so it is never cut at rest.
 */
fun previewRoomAtRest(layoutHeightPx: Int, restSheetHeightPx: Int, gapPx: Int, topPaddingPx: Int): Int =
    (layoutHeightPx - restSheetHeightPx - gapPx - topPaddingPx).coerceAtLeast(0)

/**
 * Room a pinned preview takes above the sheet, in pixels.
 *
 * @property topLimitPx Bottom of the status bar and top cutout: the preview stops there.
 * @property previewHeightPx Height the preview takes: as laid out on the screen, or its reserved height when that is
 * taller (`reservedPreviewHeight`, clock-round-15).
 * @property gapPx Gap between the preview and the sheet top (`AureoleDS.dimens.medium`).
 * @property bottomInsetPx Bottom inset the sheet pads itself with, outside the height it moves.
 */
data class PreviewPinSpace(
    val topLimitPx: Int,
    val previewHeightPx: Int,
    val gapPx: Int,
    val bottomInsetPx: Int = 0
)
