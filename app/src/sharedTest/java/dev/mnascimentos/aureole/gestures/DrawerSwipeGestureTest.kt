package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.mnascimentos.aureole.MainActivity
import dev.mnascimentos.aureole.core.data.repository.DrawerSettings
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.APPS_DRAWER_LIST_TAG
import dev.mnascimentos.aureole.feature.home.model.DRAWER_OPEN_PROGRESS
import dev.mnascimentos.aureole.feature.home.model.DRAWER_TRAVEL_FRACTION
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * The swipe up on the home with "Swipe up for all apps" on: the drawer comes up with the finger and opens past
 * [DRAWER_OPEN_PROGRESS] of its travel, goes back down when the finger lets go before that, and a drag down on the
 * open drawer closes it.
 */
@RunWith(AndroidJUnit4::class)
class DrawerSwipeGestureTest {

    private val scenario = GestureScenarioRule(prepare = { DrawerSettings(it).isSwipeUpAllAppsEnabled = true })
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(scenario).around(compose)

    private val isDrawerOpen: Boolean
        get() = compose.activity.viewModel.drawerState.value.isAllAppsDrawerOpen

    /** The finger travel, up the screen, that takes the drawer to [progress] of the way. */
    private fun travelFor(progress: Float): Offset =
        Offset(0f, -compose.screenBounds().height * DRAWER_TRAVEL_FRACTION * progress)

    private fun drawerTop(): Float =
        compose.onAllNodesWithTag(APPS_DRAWER_LIST_TAG, useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false)
            .minOf { it.boundsInRoot.top }

    private fun hasDrawer(): Boolean = compose.hasTag(APPS_DRAWER_LIST_TAG)

    @Test
    fun aSwipeUpPastTheOpeningPointBringsTheDrawerUpWithTheFingerAndOpensIt() {
        val start = compose.emptySpotLow()
        val half = travelFor(DRAWER_OPEN_PROGRESS * PAST_THE_POINT / 2f)

        compose.screen().performTouchInput {
            startDrag(start, half)
            slowMoveBy(half)
        }
        compose.waitFor { hasDrawer() }
        val halfWay = drawerTop()
        assertFalse("still following the finger", isDrawerOpen)

        compose.screen().performTouchInput { slowMoveBy(half) }
        compose.waitFor { drawerTop() < halfWay }
        assertFalse("still following the finger", isDrawerOpen)

        compose.screen().performTouchInput { up() }
        compose.waitFor { isDrawerOpen }
        compose.awaitTag(APPS_DRAWER_LIST_TAG)
    }

    @Test
    fun aShortSwipeUpLetsTheDrawerGoBackDown() {
        val start = compose.emptySpotLow()

        compose.slowSwipe(start, travelFor(DRAWER_OPEN_PROGRESS * SHORT_OF_THE_POINT))
        compose.waitFor { !hasDrawer() }

        assertFalse(isDrawerOpen)
    }

    @Test
    fun aDragDownOnTheOpenDrawerClosesIt() {
        compose.slowSwipe(compose.emptySpotLow(), travelFor(DRAWER_OPEN_PROGRESS * PAST_THE_POINT))
        compose.waitFor { isDrawerOpen }
        compose.waitForIdle()

        val list = compose.awaitTag(APPS_DRAWER_LIST_TAG).fetchSemanticsNode().boundsInRoot
        val start = Offset(list.center.x, list.top + list.height * DRAG_DOWN_FROM)
        compose.slowSwipe(start, -travelFor(DRAWER_OPEN_PROGRESS * PAST_THE_POINT))

        compose.waitFor { !isDrawerOpen }
        assertFalse(isDrawerOpen)
    }

    private companion object {
        /** Well past the opening point, so a pixel of rounding never decides the test. */
        const val PAST_THE_POINT = 1.6f

        /** Well short of it. */
        const val SHORT_OF_THE_POINT = 0.5f

        /** The drag down starts high on the drawer, so it has room to travel. */
        const val DRAG_DOWN_FROM = 0.2f
    }
}
