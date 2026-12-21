package dev.mnascimentos.aureole.feature.home.grid.model

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import kotlinx.coroutines.CoroutineScope

data class GridLimits(
    val maxCols: Int = 4,
    val maxRows: Int = 8
)

data class SnapParams(
    val xPx: Float,
    val yPx: Float,
    val cellWidthPx: Float,
    val cellHeightPx: Float,
    val colSpan: Int,
    val rowSpan: Int
)

data class SlotSearchRequest(
    val targetColSpan: Int,
    val targetRowSpan: Int,
    val minColSpan: Int = 1,
    val minRowSpan: Int = 1,
    val limits: GridLimits = GridLimits()
)

data class SlotSearchParams(
    val targetCol: Int,
    val targetRow: Int,
    val item: LauncherItemState,
    val items: List<LauncherItemState>,
    val limits: GridLimits,
    val maxCol: Int,
    val maxRow: Int
)

data class DynamicGridItemsParams(
    val items: List<LauncherItemState>,
    val isEditMode: Boolean,
    val metrics: GridMetricsTuple,
    val limits: GridLimits,
    val actions: HomeScreenActions
)

data class GridEditModifierArgs(
    val params: GridCellParams,
    val isDragging: Boolean,
    val isResizing: Boolean,
    val onDraggingChange: (Boolean) -> Unit,
    val dragOffset: Offset,
    val onDragOffsetChange: (Offset) -> Unit,
    val animatableOffset: Animatable<Offset, AnimationVector2D>,
    val coroutineScope: CoroutineScope,
    val currentParams: GridCellParams,
    val currentActions: HomeScreenActions,
    val currentOnDragTargetChange: (DragTargetSlot?) -> Unit
)

data class GridCellDragEndParams(
    val params: GridCellParams,
    val dragOffsetX: Float,
    val dragOffsetY: Float,
    val coroutineScope: CoroutineScope,
    val animatableOffset: Animatable<Offset, AnimationVector2D>
)

data class ScrollViewChildParams(
    val parentId: String,
    val child: LauncherItemState,
    val childIndex: Int,
    val totalChildren: Int,
    val isVertical: Boolean,
)

data class GridItemSpec(
    val type: LauncherItemType,
    val widgetId: Int? = null,
    val targetColSpan: Int? = null,
    val targetRowSpan: Int? = null,
    val minColSpan: Int? = null,
    val minRowSpan: Int? = null,
    val scrollOrientation: ScrollOrientation? = null
)

data class GridMetricsTuple(
    val cellWidthPx: Float,
    val cellHeightPx: Float,
    val cellWidthDp: Dp,
    val cellHeightDp: Dp
)

data class GridEditConfig(
    val isEditMode: Boolean,
    val limits: GridLimits = GridLimits()
)

data class DragTargetSlot(
    val itemId: String,
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int,
    val isValid: Boolean
)

data class ResizeHandleCallbacks(
    val onResizing: (Boolean) -> Unit,
    val onDelta: (Float) -> Unit,
    val onResetExtra: () -> Unit,
    val onResizeItem: (String, Int, Int) -> Unit
)

data class CornerResizeCallbacks(
    val onResizing: (Boolean) -> Unit,
    val onDelta: (Float, Float) -> Unit,
    val onResetExtra: () -> Unit,
    val onResizeItem: (String, Int, Int) -> Unit,
    val onEditItem: () -> Unit
)

data class GridItemEditCallbacks(
    val onResizing: (Boolean) -> Unit,
    val onResizeWidthDelta: (Float) -> Unit,
    val onResizeHeightDelta: (Float) -> Unit,
    val onResizeDelta: (Float, Float) -> Unit,
    val onResetWidthExtra: () -> Unit,
    val onResetHeightExtra: () -> Unit,
    val onResetAllExtra: () -> Unit,
    val onResizeItem: (String, Int, Int) -> Unit,
    val onEditItem: () -> Unit,
    val onDeleteItem: () -> Unit
)

data class GridEditModifierParams(
    val isEditMode: Boolean,
    val itemId: String,
    val isDragging: Boolean,
    val isResizing: Boolean,
    val onDragStart: () -> Unit,
    val onDragEnd: () -> Unit,
    val onDragCancel: () -> Unit,
    val onDrag: (Offset) -> Unit
)

data class CellBoxCallbacks(
    val onResizingChange: (Boolean) -> Unit,
    val onResizeWidthChange: (Float) -> Unit,
    val onResizeHeightChange: (Float) -> Unit,
    val onResizeDelta: (Float, Float) -> Unit,
    val onResetWidth: () -> Unit,
    val onResetHeight: () -> Unit,
    val onResetAll: () -> Unit
)

data class CellBoxMetrics(
    val leftDp: Dp,
    val topDp: Dp,
    val currentWidthDp: Dp,
    val currentHeightDp: Dp,
    val totalDragX: Float,
    val totalDragY: Float
)

data class CellBoxConfig(
    val metrics: CellBoxMetrics,
    val modifier: Modifier,
    val params: GridCellParams,
    val isDragging: Boolean,
    val isResizing: Boolean,
    val callbacks: CellBoxCallbacks,
    val actions: HomeScreenActions,
    val content: @Composable () -> Unit
)

data class GridCellParams(
    val item: LauncherItemState,
    val items: List<LauncherItemState>,
    val isEditMode: Boolean,
    val cellWidthPx: Float,
    val cellHeightPx: Float,
    val cellWidthDp: Dp,
    val cellHeightDp: Dp,
    val limits: GridLimits = GridLimits()
)

/**
 * The drag of a component that starts from a hold, outside edit mode: [isMarked] says whether the hold going on has
 * marked a component, [onStart] takes the home into edit mode and lifts the cell, [onDrag] moves it by a delta,
 * [onEnd] drops it and [onCancel] puts it back.
 */
class GridHoldDrag(
    val isMarked: () -> Boolean,
    val onStart: () -> Unit,
    val onDrag: (Offset) -> Unit,
    val onEnd: () -> Unit,
    val onCancel: () -> Unit
)

/** How far past the mark the finger goes, in touch slops, before the component is picked up and dragged. */
const val HOLD_DRAG_START_SLOPS = 3f

/** What one move of a held finger means for the drag of the component under it. */
enum class HoldDragStep {
    /** Not moved enough to tell. */
    WAIT,

    /** Moved with no mark: a scroll or a swipe, not a drag. */
    GIVE_UP,

    /** Moved off a marked component: the touch is the drag's from here, though it has not started yet. */
    ARM,

    /** Moved far enough: the home goes into edit mode and the component follows the finger. */
    START
}

/**
 * The step of a finger that moved [movedPx] from where it went down. Past the touch slop ([slopPx]) the hold itself
 * ends, so whether there was a mark is told there ([isMarked]) and kept ([isArmed]); the drag starts further on, at
 * [HOLD_DRAG_START_SLOPS] slops, so a finger that only slips does not open the edit mode.
 */
fun holdDragStep(isArmed: Boolean, isMarked: Boolean, movedPx: Float, slopPx: Float): HoldDragStep = when {
    movedPx <= slopPx -> HoldDragStep.WAIT
    !isArmed && !isMarked -> HoldDragStep.GIVE_UP
    movedPx > slopPx * HOLD_DRAG_START_SLOPS -> HoldDragStep.START
    else -> HoldDragStep.ARM
}

/** How far a dragged cell is from its place, kept apart from the screen's state: no move waits for a redraw. */
class GridDragTravel {
    var offset: Offset = Offset.Zero
}
