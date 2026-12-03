package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Velocity
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.GestureZoneState
import dev.mnascimentos.aureole.core.designsystem.model.LocalSheetTitleBand
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHeaderSlots
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetController
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetDecorations
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetEvents
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetMotion
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetStateData
import dev.mnascimentos.aureole.core.designsystem.model.SheetBounds
import dev.mnascimentos.aureole.core.designsystem.model.SheetTitleBand
import dev.mnascimentos.aureole.core.designsystem.model.TITLE_BAND_TRANSITION_MS
import dev.mnascimentos.aureole.core.designsystem.model.isDismissArmed
import dev.mnascimentos.aureole.core.designsystem.model.titleBandHeight
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import kotlinx.coroutines.flow.filterNotNull
import kotlin.math.roundToInt

private const val PREVIEW_REST_MAX_PX = 900f
private const val PREVIEW_EXPANDED_PX = 1400f

/**
 * Bottom sheet of [AureoleEditOverlay].
 *
 * At rest it hugs its content up to [SheetBounds.restMaxPx]; expanded it takes [SheetBounds.expandedPx].
 * Dragging the sheet, or scrolling its content past the edge, resizes it; on release it snaps with
 * [OverlaySheetController]. The content stays at the top and the bottom bar at the bottom of the sheet.
 */
@Composable
internal fun SheetSurface(
    stateData: OverlaySheetStateData,
    params: AureoleEditOverlayParams,
    bounds: SheetBounds,
    motion: OverlaySheetMotion,
    modifier: Modifier = Modifier
) {
    val config = params.config
    val controller = rememberSheetController(stateData, bounds, motion, config.showsDismissFeedback)
    val nestedScrollConnection = remember(controller) { sheetNestedScrollConnection(controller) }
    val draggableState = rememberDraggableState { delta -> controller.onDrag(delta) }
    val isExpanded = stateData.isExpanded
    FollowContentHeight(controller, motion)
    // Flips only when the drag crosses the close height, so the handle does not recompose every frame.
    val isDismissArmed by remember(motion, bounds) { derivedStateOf { motion.isDismissArmed(bounds) } }
    val showsArmed = config.showsDismissFeedback && isDismissArmed

    Surface(
        modifier = modifier
            .widthIn(max = config.host.maxSheetWidth)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .sheetHeight(motion, isExpanded, bounds, config.contentKey, config.followsContentHeight)
            .onSizeChanged { size ->
                if (motion.fixedHeight(isExpanded, bounds) == null) motion.restHeight = size.height.toFloat()
            }
            // Locked (a showcase), the sheet stays put: no resize by scrolling or dragging.
            .then(if (config.isLocked) Modifier else Modifier.nestedScroll(nestedScrollConnection))
            .draggable(
                state = draggableState,
                orientation = Orientation.Vertical,
                enabled = !config.isLocked,
                onDragStarted = { controller.onDragStarted() },
                onDragStopped = { velocity -> controller.onRelease(velocity) }
            )
            // Swallows taps so they do not reach the scrim, without merging the sheet into one a11y node.
            .pointerInput(Unit) { detectTapGestures() },
        shape = RoundedCornerShape(
            topStart = AureoleDS.dimens.radiusLarge,
            topEnd = AureoleDS.dimens.radiusLarge
        ),
        color = AureoleDS.colors.surface,
        contentColor = AureoleDS.colors.onSurfaceMedium
    ) {
        SheetTitleBandBox {
            OverlaySheetBody(
                title = config.title,
                onSettingsClick = config.onSettingsClick,
                bottomBarContent = params.bottomBarContent,
                sheetContent = params.sheetContent,
                decorations = config.sheetDecorations {
                    OverlaySheetGestureZone(
                        state = GestureZoneState(isExpanded, config.isLeftHanded, motion.canExpand(bounds), showsArmed),
                        onToggleExpanded = if (config.isLocked) ({}) else controller::toggle,
                        onSettingsClick = config.onSettingsClick.takeUnless { config.isLocked },
                        onDismiss = stateData.triggerDismiss.takeUnless { config.isLocked }
                    )
                }
            )
        }
    }
}

/**
 * Hands a [SheetTitleBand] to the sheet's content and paints it: from the top of the sheet to where the list in
 * front starts (handle, title and what is fixed above the list), edge to edge, in `surfaceVariant` while content is
 * scrolled behind it, with a short fade in and out (clock-round-10 RF-10, RF-11, D-20 A). The handle and the texts
 * are drawn over it.
 */
@Composable
private fun SheetTitleBandBox(content: @Composable () -> Unit) {
    val band = remember { SheetTitleBand() }
    val sheetTop = remember { mutableFloatStateOf(0f) }
    val shown by animateFloatAsState(
        targetValue = if (band.isScrolled) 1f else 0f,
        animationSpec = tween(TITLE_BAND_TRANSITION_MS),
        label = "titleBand"
    )
    val color = AureoleDS.colors.surfaceVariant
    Box(
        modifier = Modifier
            .onGloballyPositioned { sheetTop.floatValue = it.positionInWindow().y }
            .drawBehind {
                val height = titleBandHeight(sheetTop.floatValue, band.listTopInWindow).coerceAtMost(size.height)
                if (shown > 0f && height > 0f) {
                    drawRect(color = color.copy(alpha = color.alpha * shown), size = Size(size.width, height))
                }
            }
    ) {
        CompositionLocalProvider(LocalSheetTitleBand provides band, content = content)
    }
}

/**
 * While expanded, follows the content when it swaps for one of another height (a tab): one that fits at rest takes
 * the sheet back to rest, and one that still needs room only resizes it, both animated from where the sheet was
 * (clock-round-10 RF-21, D-21 A). Nothing at rest (going back to a taller tab never expands by itself) nor while
 * a finger holds the sheet.
 */
@Composable
private fun FollowContentHeight(controller: OverlaySheetController, motion: OverlaySheetMotion) {
    LaunchedEffect(controller, motion) {
        snapshotFlow { motion.pendingResettleFrom }.filterNotNull().collect { from ->
            motion.pendingResettleFrom = null
            if (controller.isExpanded && !controller.isHeld) controller.resettle(from = from)
        }
    }
}

/** Header, margins and handle of the sheet body, from [this] config; [gestureZone] draws the handle. */
private fun AureoleEditOverlayConfig.sheetDecorations(gestureZone: @Composable () -> Unit) = OverlaySheetDecorations(
    edgeToEdgeContent = edgeToEdgeContent,
    showHeaderAction = showHeaderAction && host.showHeaderAction,
    isLeftHanded = isLeftHanded,
    hasTabBottomBar = hasTabBottomBar,
    headerSlots = OverlayHeaderSlots(
        headerIcon = headerIcon,
        titleIcon = titleIcon,
        subtitle = subtitle,
        accessory = headerAccessory,
        leadingAction = headerLeadingAction
    ),
    gestureZone = gestureZone
)

@Composable
private fun rememberSheetController(
    stateData: OverlaySheetStateData,
    bounds: SheetBounds,
    motion: OverlaySheetMotion,
    showsDismissFeedback: Boolean
): OverlaySheetController {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    return remember(stateData, bounds, motion, scope, haptics, density, showsDismissFeedback) {
        OverlaySheetController(
            motion = motion,
            bounds = bounds,
            isExpanded = stateData.isExpanded,
            events = OverlaySheetEvents(
                onExpandedChanged = stateData.onExpandedChanged,
                onDismiss = stateData.triggerDismiss,
                onTick = { haptics.performHapticFeedback(HapticFeedbackType.SegmentTick) },
                onDismissArmed = {
                    if (showsDismissFeedback) haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                }
            ),
            scope = scope,
            density = density
        )
    }
}

/**
 * Sizes the sheet in the layout phase, so a drag only relayouts it: a fixed height while it is held,
 * settling or expanded, and up to the rest height (hugging the content) otherwise. At rest it also measures how
 * tall the content would be, which tells whether the sheet can expand and how far.
 */
private fun Modifier.sheetHeight(
    motion: OverlaySheetMotion,
    isExpanded: Boolean,
    bounds: SheetBounds,
    contentKey: Any?,
    followsContentHeight: Boolean = false
): Modifier {
    return layout { measurable, constraints ->
        val fixed = motion.fixedHeight(isExpanded, bounds)?.roundToInt()?.coerceAtMost(constraints.maxHeight)
        val childConstraints = if (fixed == null) {
            constraints.copy(maxHeight = bounds.restMaxPx.roundToInt().coerceAtMost(constraints.maxHeight))
        } else {
            constraints.copy(minHeight = fixed, maxHeight = fixed)
        }
        val placeable = measurable.measure(childConstraints)
        // Asking for the intrinsic height invalidates the layout again, so it is asked only when the size changed
        // at rest, or when the content swapped ([contentKey]); with [followsContentHeight] also while expanded, so a
        // tab that fits at rest brings the sheet back to rest (clock-round-10 RF-21, D-21 A, D-25).
        val measuredSize = (placeable.width.toLong() shl Int.SIZE_BITS) or placeable.height.toLong()
        val sizeChanged = fixed == null && motion.contentMeasuredSize != measuredSize
        // Expanded, only a sheet that follows its content measures again; the others keep the rest measure.
        val keyChanged = motion.contentKey != contentKey && (fixed == null || followsContentHeight)
        if (sizeChanged || keyChanged) {
            // The first measure is not a swap: a sheet opened expanded stays expanded.
            val isSwap = motion.contentKey != null && motion.contentKey != contentKey && followsContentHeight
            if (fixed == null) motion.contentMeasuredSize = measuredSize
            motion.contentKey = contentKey
            val floor = if (fixed == null) placeable.height else 0
            val resettles = isSwap && isExpanded && motion.pinnedHeight == null
            motion.updateContentFullHeight(measurable.fullHeightOrNull(placeable.width, floor), bounds, resettles)
        }
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
}

/**
 * Height the sheet would take with no limit, from its intrinsic height; null for content that has none (lazy lists
 * and other subcomposed layouts refuse intrinsic measurement). Never less than [measuredHeight]: a sheet whose
 * bottom bar pushes it taller than its content already shows everything.
 */
private fun IntrinsicMeasurable.fullHeightOrNull(width: Int, measuredHeight: Int): Float? {
    val full = try {
        maxIntrinsicHeight(width)
    } catch (ignored: IllegalStateException) {
        return null
    }
    return full.coerceAtLeast(measuredHeight).toFloat()
}

/**
 * Lets the content scroll resize the sheet: scrolling up grows it to the expanded height before the
 * content scrolls (or stretches it, when the content already fits), and pulling down at the top of the content
 * shrinks it, down to closing.
 */
private fun sheetNestedScrollConnection(controller: OverlaySheetController): NestedScrollConnection {
    return object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val canGrow = available.y < 0f && controller.currentHeight() < controller.expandedHeight()
            if (source != NestedScrollSource.UserInput || !canGrow) return Offset.Zero
            return Offset(0f, controller.scrollBy(available.y))
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            val canShrink = available.y > 0f && controller.currentHeight() > 0f
            // A sheet whose content fits stretches with what the content could not scroll.
            val canStretch = available.y < 0f && !controller.canExpand
            if (source != NestedScrollSource.UserInput || !(canShrink || canStretch)) return Offset.Zero
            return Offset(0f, controller.scrollBy(available.y))
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (!controller.isHeld) return Velocity.Zero
            controller.onRelease(available.y)
            return available
        }
    }
}

@Composable
private fun SheetSurfacePreviewContent(isExpanded: Boolean) {
    AureoleLauncherTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(visible = true, modifier = Modifier.align(Alignment.BottomCenter)) {
                SheetSurface(
                    stateData = OverlaySheetStateData(
                        isExpanded = isExpanded,
                        onExpandedChanged = {},
                        triggerDismiss = {},
                        effectiveAnimated = false,
                        animScope = this
                    ),
                    params = AureoleEditOverlayParams(
                        config = AureoleEditOverlayConfig(
                            title = "Preview Title",
                            onSettingsClick = {}
                        ),
                        previewContent = { AureoleText("Preview Content") },
                        bottomBarContent = { AureoleText("Bottom Bar") },
                        sheetContent = { AureoleText("Sheet Content") }
                    ),
                    bounds = SheetBounds(restMaxPx = PREVIEW_REST_MAX_PX, expandedPx = PREVIEW_EXPANDED_PX),
                    motion = remember { OverlaySheetMotion() }
                )
            }
        }
    }
}

@AureolePreview
@Composable
private fun SheetSurfaceDefaultPreview() {
    SheetSurfacePreviewContent(isExpanded = false)
}

@AureolePreview
@Composable
private fun SheetSurfaceExpandedPreview() {
    SheetSurfacePreviewContent(isExpanded = true)
}
