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
internal fun OverlaySheetController.resettleFrom(motion: OverlaySheetMotion, from: Float, bounds: SheetBounds) {
    motion.pinnedHeight = from
    val expand = canExpand
    // Back at rest the sheet hugs the new content, so it settles to that height: the rest height measured before
    // the swap (the old content) left the sheet one frame at the wrong height when it let go (clock-round-13 RF-13).
    if (!expand) motion.restHeight = restHeightAfterSwap(motion.contentFullHeight, motion.restHeight, bounds.restMaxPx)
    settleTo(expand = expand)
}

/** The rest height once the content swapped: the new content's full height, up to [restMaxPx]; unknown keeps [old]. */
internal fun restHeightAfterSwap(contentFullHeight: Float?, old: Float, restMaxPx: Float): Float =
    contentFullHeight?.coerceAtMost(restMaxPx) ?: old
