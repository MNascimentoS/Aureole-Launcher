package dev.mnascimentos.aureole.feature.home.grid

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.home.grid.model.DragTargetSlot
import dev.mnascimentos.aureole.feature.home.grid.model.GridCellDragEndParams
import dev.mnascimentos.aureole.feature.home.grid.model.GridCellParams
import dev.mnascimentos.aureole.feature.home.grid.model.GridDragTravel
import dev.mnascimentos.aureole.feature.home.grid.model.GridEditModifierArgs
import dev.mnascimentos.aureole.feature.home.grid.model.GridEditModifierParams
import dev.mnascimentos.aureole.feature.home.grid.model.GridHoldDrag
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun Modifier.rememberGridCellEditModifier(args: GridEditModifierArgs): Modifier {
    val item = args.params.item
    // Entering edit mode redraws the whole home: moves that came before the redraw would be lost if they were
    // added to the offset of the last composition.
    val travel = remember { GridDragTravel() }
    val editParams = GridEditModifierParams(
        isEditMode = args.params.isEditMode,
        itemId = item.id,
        isDragging = args.isDragging,
        isResizing = args.isResizing,
        onDragStart = {
            travel.offset = Offset.Zero
            args.onDraggingChange(true)
            args.onDragOffsetChange(Offset.Zero)
            args.coroutineScope.launch { args.animatableOffset.snapTo(Offset.Zero) }
        },
        onDragEnd = {
            handleDragEnd(
                dragParams = GridCellDragEndParams(
                    params = args.currentParams,
                    dragOffsetX = travel.offset.x,
                    dragOffsetY = travel.offset.y,
                    coroutineScope = args.coroutineScope,
                    animatableOffset = args.animatableOffset
                ),
                onMoveItem = { id, c, r -> args.currentActions.onMoveGridItem(id, c, r) },
                onFinishDrag = {
                    args.onDraggingChange(false)
                    args.onDragOffsetChange(Offset.Zero)
                    args.currentOnDragTargetChange(null)
                }
            )
        },
        onDragCancel = {
            args.onDraggingChange(false)
            args.onDragOffsetChange(Offset.Zero)
            args.currentOnDragTargetChange(null)
        },
        onDrag = { amount ->
            travel.offset += amount
            args.onDragOffsetChange(travel.offset)
            updateDragTargetSlot(args.currentParams, travel.offset.x, travel.offset.y, args.currentOnDragTargetChange)
        }
    )
    return this.gridCellHoldDrag(item.id, holdDragOf(args, editParams))
        .then(Modifier.gridCellEditModifier(editParams))
}

/** The drag that starts from a marked hold, out of edit mode: it enters edit mode and hands over to [editParams]. */
private fun holdDragOf(args: GridEditModifierArgs, editParams: GridEditModifierParams): GridHoldDrag {
    val holdController = args.currentActions.holdController
    val tracker = args.currentActions.gridGestureTracker
    return GridHoldDrag(
        // The tutorial and the onboarding's demo teach the hold itself: no drag out of them.
        isMarked = {
            holdController != null && holdController.ring.mark != null &&
                !holdController.isTutorial.value && !holdController.isDemo.value
        },
        onStart = {
            // Before the edit mode: the home must know of the drag by the time it would let its listeners go.
            tracker.isHoldDragging = true
            args.currentActions.onEnterGridEditMode()
            editParams.onDragStart()
        },
        onDrag = { amount -> editParams.onDrag(amount) },
        onEnd = {
            tracker.isHoldDragging = false
            editParams.onDragEnd()
        },
        onCancel = {
            tracker.isHoldDragging = false
            editParams.onDragCancel()
        }
    )
}

internal fun handleDragEnd(
    dragParams: GridCellDragEndParams,
    onMoveItem: (String, Int, Int) -> Unit,
    onFinishDrag: () -> Unit
) {
    val targetSlot = calculateTargetSlot(
        params = dragParams.params,
        dragOffsetX = dragParams.dragOffsetX,
        dragOffsetY = dragParams.dragOffsetY
    )
    if (targetSlot != null && targetSlot.isValid) {
        onMoveItem(dragParams.params.item.id, targetSlot.col, targetSlot.row)
        onFinishDrag()
    } else {
        dragParams.coroutineScope.launch {
            dragParams.animatableOffset.animateTo(
                targetValue = Offset.Zero,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            )
            onFinishDrag()
        }
    }
}

internal fun updateDragTargetSlot(
    params: GridCellParams,
    dragOffsetX: Float,
    dragOffsetY: Float,
    onDragTargetChange: (DragTargetSlot?) -> Unit
) {
    val slot = calculateTargetSlot(params, dragOffsetX, dragOffsetY)
    onDragTargetChange(slot)
}

private fun calculateTargetSlot(
    params: GridCellParams,
    dragOffsetX: Float,
    dragOffsetY: Float
): DragTargetSlot? {
    val item = params.item
    val rawTargetCol = (item.col + (dragOffsetX / params.cellWidthPx)).roundToInt()
    val rawTargetRow = (item.row + (dragOffsetY / params.cellHeightPx)).roundToInt()

    val maxCols = params.limits.maxCols
    val maxRows = params.limits.maxRows

    val clampedCol = rawTargetCol.coerceIn(0, (maxCols - item.colSpan).coerceAtLeast(0))
    val clampedRow = rawTargetRow.coerceIn(0, (maxRows - item.rowSpan).coerceAtLeast(0))

    if (clampedCol == item.col && clampedRow == item.row) {
        return null
    }

    val candidate = LauncherItemState(
        id = item.id,
        type = item.type,
        col = clampedCol,
        row = clampedRow,
        colSpan = item.colSpan,
        rowSpan = item.rowSpan
    )
    val isValid = !GridEngineUtils.checkCollisionWithOthers(candidate, params.items) &&
        GridEngineUtils.isWithinBounds(clampedCol, clampedRow, item.colSpan, item.rowSpan, params.limits)

    return DragTargetSlot(
        itemId = item.id,
        col = clampedCol,
        row = clampedRow,
        colSpan = item.colSpan,
        rowSpan = item.rowSpan,
        isValid = isValid
    )
}

@Composable
internal fun Modifier.gridCellEditModifier(params: GridEditModifierParams): Modifier {
    val currentParams by rememberUpdatedState(params)
    return if (params.isEditMode) {
        this
            .border(
                width = AureoleDS.dimens.minimal,
                color = if (params.isDragging || params.isResizing) {
                    AureoleDS.colors.onSurfaceHigh
                } else {
                    AureoleDS.colors.outline.copy(alpha = 0.5f)
                },
                shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium)
            )
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
            .pointerInput(params.itemId) {
                detectDragGestures(
                    onDragStart = { currentParams.onDragStart() },
                    onDragEnd = { currentParams.onDragEnd() },
                    onDragCancel = { currentParams.onDragCancel() },
                    onDrag = { change, amount ->
                        change.consume()
                        currentParams.onDrag(amount)
                    }
                )
            }
    } else {
        this
    }
}
