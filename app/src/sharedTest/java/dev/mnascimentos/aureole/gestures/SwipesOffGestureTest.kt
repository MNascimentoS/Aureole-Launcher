package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.mnascimentos.aureole.MainActivity
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.APPS_DRAWER_LIST_TAG
import dev.mnascimentos.aureole.feature.home.model.DRAWER_OPEN_PROGRESS
import dev.mnascimentos.aureole.feature.home.model.DRAWER_TRAVEL_FRACTION
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** With both home swipes off in the settings (as they start), a swipe up opens no drawer and a swipe down no shade. */
@RunWith(AndroidJUnit4::class)
class SwipesOffGestureTest {

    private val scenario = GestureScenarioRule()
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(scenario).around(compose)

    private val travel: Offset
        get() = Offset(0f, compose.screenBounds().height * DRAWER_TRAVEL_FRACTION * DRAWER_OPEN_PROGRESS * FAR)

    @Test
    fun aSwipeUpWithTheSwipeOffOpensNothing() {
        compose.slowSwipe(compose.emptySpotLow(), -travel)
        compose.waitForIdle()

        assertFalse(compose.activity.viewModel.drawerState.value.isAllAppsDrawerOpen)
        assertFalse(compose.hasTag(APPS_DRAWER_LIST_TAG))
    }

    @Test
    fun aSwipeDownWithTheSwipeOffAsksForNoShade() {
        val low = compose.emptySpotLow()
        compose.slowSwipe(Offset(low.x, low.y - travel.y), travel)
        compose.waitForIdle()

        assertEquals(0, scenario.shade.calls)
    }

    private companion object {
        const val FAR = 1.6f
    }
}
