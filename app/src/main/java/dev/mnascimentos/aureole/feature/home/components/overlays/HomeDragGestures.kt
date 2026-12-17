package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Velocity
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.EdgePressOutcome
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.EdgePressSample
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.ScrubberBounds
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.ScrubberDimensions
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.ScrubberEdgeZone
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.ScrubberOptions
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.edgePressOutcome
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.inwardTravelPx
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.scrubberBoundsFor
import dev.mnascimentos.aureole.feature.home.model.HomeDragParams
import dev.mnascimentos.aureole.feature.home.model.SwipeScrollTracker
import dev.mnascimentos.aureole.feature.home.model.VerticalGestureState
import dev.mnascimentos.aureole.feature.home.model.isInSystemZone

/**
 * Home gestures: a vertical swipe opens the drawer (up) or the notification shade (down); a finger that comes in from
 * the alphabet edge, as tall as the letters, opens the drawer on the letter at its height and keeps scrubbing as it
 * goes down, until it lifts (RF-20). It is the "L" the onboarding coach draws.
 *
 * The edge detector is the inner modifier, so it sees each event before the vertical one and only what the
 * children under the finger left; the vertical one ignores gestures that started on the edge.
 *
 * Both detectors are always in the chain, in the same order. The edge scrub opens the drawer while the finger is
 * still down, which turns the vertical swipes off: taking the vertical detector out at that moment would make
 * Compose hand its node to the edge detector and restart it, ending the scrub under the finger with no letter
 * selected. A vertical detector with both swipes off installs no gesture instead.
 */
fun Modifier.homeDragGestures(params: HomeDragParams): Modifier =
    verticalDetector(params).homeEdgeScrubGestures(params)

/**
 * A swipe that starts on something scrollable (the apps list, a scrolling group, a widget) is taken by it, so the
 * home sees only the delta it leaves: a swipe down at its top opens the shade, a swipe up at its bottom opens the
 * drawer, each through its [tracker] (RF-B2). The tracker starts over on every new finger.
 */
fun Modifier.homeSwipeNestedScroll(
    tracker: SwipeScrollTracker,
    connection: NestedScrollConnection
): Modifier = pointerInput(tracker) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        tracker.reset()
    }
}.nestedScroll(connection)

/** The nested scroll side of [homeSwipeNestedScroll]; [canOpen] is read on each step, as the state changes. */
fun swipeNestedConnection(
    tracker: SwipeScrollTracker,
    canOpen: () -> Boolean,
    onOpen: () -> Unit
): NestedScrollConnection = object : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        val isUserDrag = source == NestedScrollSource.UserInput
        if (isUserDrag && tracker.onPostScroll(consumed.y, available.y) && canOpen()) onOpen()
        return Offset.Zero
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        tracker.reset()
        return Velocity.Zero
    }
}

/** The alphabet edge strip of the home, or null when the alphabet is off. */
internal fun HomeDragParams.scrubberEdgeZone(): ScrubberEdgeZone? {
    if (isAlphabetScrubberDisabled) return null
    return ScrubberEdgeZone(
        screenWidthPx = screenWidthPx,
        edgeWidthPx = with(density) { ScrubberDimensions.EdgeGestureStartWidth.toPx() },
        bounds = scrubberBoundsFor(screenHeightPx, density, ScrubberOptions(bottomPadding = scrubberBottomPadding)),
        isLeftHanded = isLeftHandedMode
    )
}

private fun Modifier.verticalDetector(params: HomeDragParams): Modifier = pointerInput(
    params.isLeftHandedMode,
    params.isAlphabetScrubberDisabled,
    params.isSwipeDownEnabled,
    params.isSwipeUpEnabled,
    params.screenHeightPx,
    params.screenWidthPx
) {
    // A swipe that is off detects nothing: the home and what is on it keep every touch (RF-02).
    if (!params.isSwipeDownEnabled && !params.isSwipeUpEnabled) return@pointerInput
    val edgeZone = params.scrubberEdgeZone()
    val gesture = VerticalGestureState()
    val velocity = VelocityTracker()
    var isEdgeGesture = false
    var totalDragOffset = Offset.Zero

    fun finish(isCancelled: Boolean = false) {
        finishVerticalGesture(gesture, params, isCancelled)
        if (gesture.isDrawerDrag) {
            val upDpPerSec = -velocity.calculateVelocity().y / params.density.density
            params.drawerDrag?.onEnd?.invoke(gesture.progress, upDpPerSec)
        }
        gesture.reset()
    }

    detectDragGestures(
        orientationLock = null,
        onDragStart = { down, _, _ ->
            totalDragOffset = Offset.Zero
            gesture.reset()
            velocity.resetTracking()
            velocity.addPosition(down.uptimeMillis, down.position)
            isEdgeGesture = edgeZone?.contains(down.position.x, down.position.y) == true ||
                params.isInSystemZone(down.position)
        },
        onDrag = { change, dragAmount ->
            totalDragOffset += dragAmount
            velocity.addPosition(change.uptimeMillis, change.position)
            if (!isEdgeGesture) {
                handleVerticalGesture(change, totalDragOffset, gesture, params, viewConfiguration.touchSlop)
            }
        },
        onDragEnd = { finish() },
        onDragCancel = { finish(isCancelled = true) }
    )
}

private fun Modifier.homeEdgeScrubGestures(params: HomeDragParams): Modifier = pointerInput(
    params.isLeftHandedMode,
    params.isAlphabetScrubberDisabled,
    params.screenHeightPx,
    params.screenWidthPx
) {
    val edgeZone = params.scrubberEdgeZone() ?: return@pointerInput
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (!edgeZone.contains(down.position.x, down.position.y)) return@awaitEachGesture
        val start = awaitEdgeScrubStart(down, params.isLeftHandedMode) ?: return@awaitEachGesture
        runEdgeScrub(pointerId = down.id, startY = start.y, bounds = edgeZone.bounds, params = params)
    }
}

/** Waits for the finger to come in from the edge; the position the scrub starts from, or null if it never does. */
private suspend fun AwaitPointerEventScope.awaitEdgeScrubStart(
    down: PointerInputChange,
    isLeftHanded: Boolean
): Offset? {
    val touchSlopPx = viewConfiguration.touchSlop
    var position = down.position
    var outcome = EdgePressOutcome.WAITING
    while (outcome == EdgePressOutcome.WAITING) {
        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
        if (change != null) position = change.position
        val travel = position - down.position
        outcome = edgePressOutcome(
            EdgePressSample(
                isPressed = change?.pressed == true,
                inwardPx = inwardTravelPx(travel.x, isLeftHanded),
                verticalPx = travel.y,
                touchSlopPx = touchSlopPx,
                isConsumed = change?.isConsumed == true
            )
        )
        if (outcome == EdgePressOutcome.SCRUB) change?.consume()
    }
    return position.takeIf { outcome == EdgePressOutcome.SCRUB }
}

/**
 * Opens the drawer and hands the finger to its alphabet until it lifts. Events are taken in the initial pass, so the
 * home items under the finger see them consumed and drop their click or long press.
 */
private suspend fun AwaitPointerEventScope.runEdgeScrub(
    pointerId: PointerId,
    startY: Float,
    bounds: ScrubberBounds,
    params: HomeDragParams
) {
    params.onEdgeScrubChange(true)
    try {
        if (!params.isAllAppsDrawerOpen) params.onAllAppsDrawerOpenFromEdge()
        params.onExternalTouchYChange(bounds.toLocalY(startY))
        var isPressed = true
        while (isPressed) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == pointerId }
            isPressed = change?.pressed == true
            change?.consume()
            if (change != null && isPressed) params.onExternalTouchYChange(bounds.toLocalY(change.position.y))
        }
    } finally {
        params.onExternalTouchYChange(-1f)
        params.onEdgeScrubChange(false)
    }
}
