package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import dev.mnascimentos.aureole.core.designsystem.model.AnchoredPreview
import dev.mnascimentos.aureole.core.designsystem.model.AnchoredSheetState
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetMotion
import dev.mnascimentos.aureole.core.designsystem.model.PreviewPinSpace
import dev.mnascimentos.aureole.core.designsystem.model.SheetBounds
import dev.mnascimentos.aureole.core.designsystem.model.StackedSheetMotion
import dev.mnascimentos.aureole.core.designsystem.model.expandGrowth
import dev.mnascimentos.aureole.core.designsystem.model.isPreviewHidden
import dev.mnascimentos.aureole.core.designsystem.model.pinnedExpandedCeiling
import dev.mnascimentos.aureole.core.designsystem.model.pinnedPreviewTop
import dev.mnascimentos.aureole.core.designsystem.model.previewFitsExpanded
import dev.mnascimentos.aureole.core.designsystem.model.previewRoomAtRest
import dev.mnascimentos.aureole.core.designsystem.model.reservedPreviewHeight
import dev.mnascimentos.aureole.core.designsystem.model.stackedSheetSpan
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import kotlin.math.roundToInt

/**
 * Places the sheet at the bottom and the preview right above the sheet's real top, measured in the same
 * layout pass. The preview follows the sheet while it is dragged, settles, expands or slides in and out with the
 * overlay (the hidden fraction of the sheet height below its place), so the room it takes shrinks
 * with the rising sheet. It keeps the size it gets above the sheet at rest: no scale, so it is never cut at the
 * sides (a scaled layer also threw off the clock's Haze glass, RF-G1). Fully faded (preview alpha 0) it is not
 * placed, so it takes no touch. The sheet is centered in the safe area, at most [maxSheetWidth] wide (null: the whole
 * safe area), and never taller than the screen below the status bar (general-changes RF-03, RF-04).
 *
 * A pinned preview ([StackedSheetMotion.pinsPreview], clock-round-14) rises with the sheet only up to the top of the
 * safe area and stays there, and sets how tall the sheet may get ([OverlaySheetMotion.previewCeilingPx]): the sheet
 * stops 16 dp below it and its content scrolls in the room left, so the preview is never covered. With a
 * [AnchoredPreview.reserve] the sheet stops below the reserved height instead, when it is taller than the preview
 * (`reservedPreviewHeight`, clock-round-15 RF-01): the preview stays 16 dp above the sheet, the spare room above it
 * (D-02 A), and the sheet does not move as the preview changes between the looks the reserve holds.
 */
@Composable
internal fun AnchoredPreviewLayout(
    state: AnchoredSheetState,
    maxSheetWidth: Int?,
    motion: StackedSheetMotion,
    preview: AnchoredPreview,
    sheet: @Composable () -> Unit
) {
    val (bounds, sheetMotion, isExpanded) = state
    val (hiddenFraction, currentPreviewAlpha, pinsPreview) = motion
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safe = WindowInsets.safeDrawing
    val previewGapPx = with(density) { AureoleDS.dimens.medium.roundToPx() }
    val previewTopPaddingPx = with(density) { AureoleDS.dimens.large.roundToPx() }
    Layout(
        contents = listOf(preview.content, sheet, preview.reserve ?: NoReserve),
        modifier = Modifier.fillMaxSize()
    ) { (previewMeasurables, sheetMeasurables, reserveMeasurables), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val isBounded = constraints.hasBoundedHeight
        val topLimit = safe.getTop(density)
        // The preview is measured first, from the rest height the sheet had: a pinned preview sets how tall the sheet
        // may get, so the sheet never shows a frame above it (clock-round-14 RF-03). An unbounded parent (e.g. inside
        // a scroll) has no height to subtract from: keep it unbounded, since Infinity minus anything is not a height
        // Constraints can represent.
        val previewMaxHeight = constraints.boundedOrInfinity {
            previewRoomAtRest(it, sheetMotion.restOrMax(bounds), previewGapPx, previewTopPaddingPx)
        }
        val previewConstraints = loose.copy(maxHeight = previewMaxHeight)
        val previewPlaceables = previewMeasurables.map { it.measure(previewConstraints) }
        val previewHeight = previewPlaceables.maxOfOrNull { it.height } ?: 0
        val isPinned = pinsPreview && isBounded
        // The reserve is only measured, for the room the pinned preview takes; it is never placed.
        val reserveHeight = reserveMeasurables.takeIf { isPinned }
            ?.maxOfOrNull { it.measure(previewConstraints).height }
        val pinnedHeight = reservedPreviewHeight(previewHeight, reserveHeight)
        val space = PreviewPinSpace(topLimit, pinnedHeight, previewGapPx, safe.getBottom(density))
        sheetMotion.updatePreviewCeiling(isPinned, bounds, constraints.maxHeight, space)

        val span = stackedSheetSpan(
            width = constraints.maxWidth,
            insets = safe.getLeft(density, layoutDirection) to safe.getRight(density, layoutDirection),
            maxSheetWidth = maxSheetWidth
        )
        val sheetMaxHeight = constraints.boundedOrInfinity { it - topLimit }
        val sheetPlaceables = sheetMeasurables.map {
            it.measure(loose.copy(maxWidth = span.width, maxHeight = sheetMaxHeight.coerceAtLeast(0)))
        }
        val sheetHeight = sheetPlaceables.maxOfOrNull { it.height } ?: 0
        if (sheetMotion.fixedHeight(isExpanded, bounds) == null && sheetMotion.restOuterHeight != sheetHeight) {
            sheetMotion.restOuterHeight = sheetHeight
        }
        val restSheetHeight = sheetMotion.restOrMax(bounds)
        val layoutHeight = if (isBounded) {
            constraints.maxHeight
        } else {
            previewTopPaddingPx + previewHeight + previewGapPx + sheetHeight
        }
        // A sheet that grows little leaves room for the preview: it then stays in sight (clock-round-13 D-19).
        sheetMotion.previewFitsExpanded = isBounded &&
            sheetMotion.fitsExpanded(bounds, layoutHeight - restSheetHeight - previewGapPx - previewHeight, topLimit)

        layout(constraints.maxWidth, layoutHeight) {
            val slide = (hiddenFraction() * sheetHeight).roundToInt()
            val sheetTop = layoutHeight - sheetHeight + sheetMotion.translation(bounds).roundToInt() + slide
            if (!isPreviewHidden(currentPreviewAlpha())) {
                previewPlaceables.forEach { it.placeRelative(0, previewTopOf(it, sheetTop, space, isPinned)) }
            }
            // Centered in the safe area: absolute place, since the side insets are left and right, not start/end.
            sheetPlaceables.forEach { it.place(span.start + (span.width - it.width) / 2, sheetTop) }
        }
    }
}

/** Reserve slot of a preview with no reserve: nothing to measure. */
private val NoReserve: @Composable () -> Unit = {}

/** Height of the sheet slot at rest, or the most it takes at rest while it has not been measured yet. */
private fun OverlaySheetMotion.restOrMax(bounds: SheetBounds): Int =
    restOuterHeight.takeIf { it > 0 } ?: bounds.restMaxPx.roundToInt()

/**
 * Sets how tall the sheet may get below a pinned preview ([isPinned]) of [space] in a layout [layoutHeightPx] tall;
 * null when the preview is not pinned. Written only when it changes, since the sheet reads it while it is measured.
 */
private fun OverlaySheetMotion.updatePreviewCeiling(
    isPinned: Boolean,
    bounds: SheetBounds,
    layoutHeightPx: Int,
    space: PreviewPinSpace
) {
    val ceiling = if (isPinned) pinnedExpandedCeiling(bounds.expandedPx, layoutHeightPx, space) else null
    if (previewCeilingPx != ceiling) previewCeilingPx = ceiling
}

/** Top of the [preview]: [space] gap above [sheetTop], and pinned at the top limit when [isPinned]. */
private fun previewTopOf(preview: Placeable, sheetTop: Int, space: PreviewPinSpace, isPinned: Boolean): Int =
    if (isPinned) {
        pinnedPreviewTop(sheetTop, space.gapPx, preview.height, space.topLimitPx)
    } else {
        sheetTop - space.gapPx - preview.height
    }

/** [bounded] of the max height when the height is bounded; Infinity (as it is) inside an unbounded parent. */
private inline fun Constraints.boundedOrInfinity(bounded: (Int) -> Int): Int =
    if (hasBoundedHeight) bounded(maxHeight) else Constraints.Infinity

/** The preview whose top at rest is [previewTopAtRest] still fits with the sheet expanded (`previewFitsExpanded`). */
private fun OverlaySheetMotion.fitsExpanded(bounds: SheetBounds, previewTopAtRest: Int, topLimit: Int): Boolean =
    previewFitsExpanded(previewTopAtRest = previewTopAtRest, growth = expandGrowth(bounds), topLimit = topLimit)
