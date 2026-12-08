package dev.mnascimentos.aureole.core.designsystem.model

/**
 * Opacity of the preview above an overlay sheet for how far the sheet is expanded ([expandFraction], 0 at rest and 1
 * expanded): it only fades, linearly and without extra easing, and never scales, so it is never cut at the sides
 * (ajustes-review-aislan-2 RF-G2, D-04). Out-of-range fractions (an overshooting spring) are clamped to 0..1.
 */
fun previewAlpha(expandFraction: Float): Float = (1f - expandFraction).coerceIn(0f, 1f)

/**
 * Opacity of the preview of an overlay laid out as [layout]: it fades with the sheet ([previewAlpha]) only when the
 * sheet can cover it (stacked, portrait); next to the sheet (landscape) the sheet never covers it, so it stays fully
 * shown while the sheet scrolls, expands or is dragged (clock-round-13 RF-11). Above a sheet that grows so little that
 * the preview still fits on the screen ([fitsExpanded], see [previewFitsExpanded]) it does not fade either: there is
 * room for it (clock-round-13 D-19). A pinned preview ([pinsPreview]) never fades: the sheet stops below it
 * (clock-round-14 RF-01). Closing still takes it along.
 */
fun previewAlphaFor(
    layout: OverlayLayout,
    expandFraction: Float,
    fitsExpanded: Boolean = false,
    pinsPreview: Boolean = false
): Float = if (layout == OverlayLayout.SIDE_BY_SIDE || fitsExpanded || pinsPreview) 1f else previewAlpha(expandFraction)

/**
 * Whether the preview still fits on the screen with the sheet expanded: its top at rest ([previewTopAtRest], pixels
 * from the top of the screen) moved up by how much the sheet grows ([growth]) stays at or below [topLimit] (the status
 * bar). False for a sheet that does not grow.
 */
fun previewFitsExpanded(previewTopAtRest: Int, growth: Float, topLimit: Int): Boolean =
    growth > 0f && previewTopAtRest - growth >= topLimit

/** At this opacity the preview is gone: it is not placed, so it takes no touch. */
fun isPreviewHidden(alpha: Float): Boolean = alpha <= 0f
