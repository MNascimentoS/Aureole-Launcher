package dev.mnascimentos.aureole.core.designsystem.model

import androidx.compose.runtime.staticCompositionLocalOf

/** Share of the free width the sheet takes next to the preview (the prototype splits 1 : 1.15). */
/** Gaps across the width: before the preview, between the two and after the sheet. */
private const val GAPS_ACROSS = 3

private const val SIDE_SHEET_SHARE = 1.15f / 2.15f

/** How an edit overlay lays out its preview and its sheet. */
enum class OverlayLayout {
    /** Portrait (or no preview): the sheet at the bottom and the preview right above it. */
    STACKED,

    /** Landscape with a preview: the preview on the left, centered, and the sheet on the right. */
    SIDE_BY_SIDE
}

/** How the overlay around this preview is laid out; the preview grows to its column side by side (RF-12). */
val LocalOverlayLayout = staticCompositionLocalOf { OverlayLayout.STACKED }

/** The layout for a screen of [width] x [height] (any unit): side by side only in landscape with a preview. */
fun overlayLayoutFor(width: Float, height: Float, hasPreview: Boolean): OverlayLayout =
    if (hasPreview && width > height) OverlayLayout.SIDE_BY_SIDE else OverlayLayout.STACKED

/**
 * Columns of the side-by-side layout, in pixels from the left edge.
 *
 * @property previewStart Left edge of the preview column.
 * @property previewWidth Width of the preview column.
 * @property sheetStart Left edge of the sheet.
 * @property sheetWidth Width of the sheet.
 */
data class SideBySideColumns(
    val previewStart: Int,
    val previewWidth: Int,
    val sheetStart: Int,
    val sheetWidth: Int
)

/**
 * Splits [width] between the preview and the sheet: [gap] around and between them, inside the safe area left by
 * [insetStart] and [insetEnd]. The sheet takes a little more than half of what is free, never more than
 * [maxSheetWidth]; the preview takes the rest.
 */
fun sideBySideColumns(
    width: Int,
    insets: Pair<Int, Int>,
    gap: Int,
    maxSheetWidth: Int
): SideBySideColumns {
    val free = (safeWidth(width, insets) - gap * GAPS_ACROSS).coerceAtLeast(0)
    val sheetWidth = minOf((free * SIDE_SHEET_SHARE).toInt(), maxSheetWidth.coerceAtLeast(0))
    val previewStart = insets.first + gap
    val previewWidth = free - sheetWidth
    return SideBySideColumns(
        previewStart = previewStart,
        previewWidth = previewWidth,
        sheetStart = previewStart + previewWidth + gap,
        sheetWidth = sheetWidth
    )
}

/**
 * Whether the sheet takes the whole height it can in landscape: next to a preview, or a host that asks for it
 * ([OverlayHostSpec.isTallInLandscape]: Settings, release notes).
 */
fun isTallSheet(layout: OverlayLayout, isLandscape: Boolean, host: OverlayHostSpec): Boolean =
    layout == OverlayLayout.SIDE_BY_SIDE || (isLandscape && host.isTallInLandscape)

/**
 * Fraction of the safe height ([safeHeightPx], below the status bar and the top cutout) a tall sheet takes in
 * landscape, at rest and expanded: all of it but a fixed [topMarginPx] above the sheet (`AureoleDS.dimens.small`,
 * clock-round-14 RF-10, D-07 B, D-08 B). A screen with no height keeps the whole of it.
 */
fun landscapeSheetFraction(safeHeightPx: Float, topMarginPx: Float): Float =
    if (safeHeightPx <= 0f) 1f else ((safeHeightPx - topMarginPx) / safeHeightPx).coerceIn(0f, 1f)

/** Width left between the side insets ([insets]: left, right) of a screen [width] wide, never negative. */
private fun safeWidth(width: Int, insets: Pair<Int, Int>): Int = (width - insets.first - insets.second).coerceAtLeast(0)

/**
 * Horizontal place of a stacked sheet, in pixels from the left edge.
 *
 * @property start Left edge of the sheet.
 * @property width Width of the sheet.
 */
data class SheetSpan(val start: Int, val width: Int)

/**
 * Place of a sheet with no preview beside it: centered in the safe area left by [insets] (left, right: the side
 * navigation bar and the camera cutout), at most [maxSheetWidth] wide; null, or a safe area narrower than that,
 * takes the whole safe area (general-changes RF-03, D-03 C).
 */
fun stackedSheetSpan(width: Int, insets: Pair<Int, Int>, maxSheetWidth: Int?): SheetSpan {
    val safe = safeWidth(width, insets)
    val sheetWidth = maxSheetWidth?.let { minOf(safe, it.coerceAtLeast(0)) } ?: safe
    return SheetSpan(start = insets.first + (safe - sheetWidth) / 2, width = sheetWidth)
}

/**
 * Widest a sheet with no preview gets: the host's [hostMaxSheetWidth] when it sets one, otherwise
 * [landscapeMaxSheetWidth] in landscape (the same width as the settings sheets, general-changes RF-07) and no limit
 * in portrait.
 */
fun stackedMaxSheetWidth(hostMaxSheetWidth: Int?, landscapeMaxSheetWidth: Int, isLandscape: Boolean): Int? =
    hostMaxSheetWidth ?: landscapeMaxSheetWidth.takeIf { isLandscape }
