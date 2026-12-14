package dev.mnascimentos.aureole.core.designsystem.model

/**
 * The content now needs [full] pixels to show everything. With [resettles] (an expanded sheet that follows its
 * content, after a swap) a change of the expanded height asks the sheet to settle again from where it was
 * ([OverlaySheetMotion.pendingResettleFrom]): back to rest when the content now fits (clock-round-10 RF-21, D-21 A).
 */
internal fun OverlaySheetMotion.updateContentFullHeight(full: Float?, bounds: SheetBounds, resettles: Boolean) {
    val before = expandedHeight(bounds)
    contentFullHeight = full
    if (resettles && before != null && expandedHeight(bounds) != before) {
        // Held where it was until the settle starts, so the sheet never shows one frame at the new height first.
        pinnedHeight = before
        pendingResettleFrom = before
    }
}

/**
 * The content changed height while expanded: from [from] (where the sheet was), back to rest when it now fits, or
 * to its new expanded height, animated (clock-round-10 RF-21, D-21 A). [motion] is the one this controller moves.
 */
internal fun OverlaySheetController.resettleFrom(motion: OverlaySheetMotion, from: Float) {
    motion.pinnedHeight = from
    settleTo(expand = canExpand)
}

/**
 * Back to rest from the expanded height, animated; nothing at rest. Held where it is until the settle starts, so a
 * content swap in the same frame does not show the sheet at rest first (clock-round-13 D-18). [motion] is the one
 * this controller moves.
 */
internal fun OverlaySheetController.collapseToRest(motion: OverlaySheetMotion) {
    if (!isExpanded) return
    motion.pinnedHeight = currentHeight()
    settleTo(expand = false)
}

/** How much taller the sheet gets from rest to expanded; zero when its content already fits. */
internal fun OverlaySheetMotion.expandGrowth(bounds: SheetBounds): Float =
    expandedHeight(bounds)?.let { it - restOrFallback(bounds) }?.coerceAtLeast(0f) ?: 0f
