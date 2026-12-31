package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dev.mnascimentos.aureole.feature.home.grid.gridCellTag

/** Steps of a slow swipe: slow enough that its speed never decides how it ends, only how far it went. */
const val SLOW_SWIPE_STEPS = 40

/** The whole screen, to touch it anywhere by its own coordinates. */
fun ComposeTestRule.screen(): SemanticsNodeInteraction = onRoot(useUnmergedTree = true)

/** Where the screen is, in its own coordinates. */
fun ComposeTestRule.screenBounds(): Rect = screen().fetchSemanticsNode().boundsInRoot

/**
 * An empty spot of the fixed home, low on the screen: the free columns between the apps list and the group, near the
 * bottom of both, so a swipe up from it has room to travel.
 */
fun ComposeTestRule.emptySpotLow(): Offset {
    val apps = awaitTag(gridCellTag(GestureScenario.APPS_LIST_ID)).fetchSemanticsNode().boundsInRoot
    val group = awaitTag(gridCellTag(GestureScenario.GROUP_ID)).fetchSemanticsNode().boundsInRoot
    return Offset((apps.right + group.left) / 2f, apps.top + apps.height * LOW_SPOT_FRACTION)
}

/** Down at [start] and past the touch slop along [travel], so the gesture is already a drag. */
fun TouchInjectionScope.startDrag(start: Offset, travel: Offset) {
    down(start)
    moveBy(travel / travel.getDistance() * (viewConfiguration.touchSlop + 1f))
}

/** [travel] in [SLOW_SWIPE_STEPS] small moves, one per event period. */
fun TouchInjectionScope.slowMoveBy(travel: Offset) {
    repeat(SLOW_SWIPE_STEPS) { moveBy(travel / SLOW_SWIPE_STEPS.toFloat()) }
}

/** A whole slow swipe from [start]: past the slop, then [travel], and up. */
fun ComposeTestRule.slowSwipe(start: Offset, travel: Offset) {
    screen().performTouchInput {
        startDrag(start, travel)
        slowMoveBy(travel)
        up()
    }
}

private const val LOW_SPOT_FRACTION = 0.9f
