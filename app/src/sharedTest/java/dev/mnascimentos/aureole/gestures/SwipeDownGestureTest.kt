package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.mnascimentos.aureole.MainActivity
import dev.mnascimentos.aureole.core.data.repository.DrawerSettings
import dev.mnascimentos.aureole.feature.home.grid.extensions.enterGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.gridCellTag
import dev.mnascimentos.aureole.feature.home.model.SWIPE_DOWN_OPEN_DP
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * The swipe down on the home with "Swipe down for notifications" on: past [SWIPE_DOWN_OPEN_DP] it asks for the
 * notification shade when the finger lets go (recorded, the shade of the system never opens); short of it, or in
 * edit mode, where the swipe-down conditions say no, it asks nothing.
 */
@RunWith(AndroidJUnit4::class)
class SwipeDownGestureTest {

    private val scenario = GestureScenarioRule(prepare = { DrawerSettings(it).isSwipeDownNotificationsEnabled = true })
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(scenario).around(compose)

    /** [times] the distance that opens the shade, down the screen. */
    private fun travelOf(times: Float): Offset =
        Offset(0f, with(compose.activity.resources.displayMetrics) { SWIPE_DOWN_OPEN_DP * times * density })

    /** An empty spot high on the home, so a swipe down has room to travel. */
    private fun emptySpotHigh(): Offset = compose.emptySpotLow().let { low ->
        Offset(low.x, low.y - travelOf(FAR_PAST_THE_LIMIT).y)
    }

    @Test
    fun aSwipeDownPastTheLimitAsksForTheShadeOnceWhenTheFingerLetsGo() {
        compose.slowSwipe(emptySpotHigh(), travelOf(PAST_THE_LIMIT))
        compose.waitFor { scenario.shade.calls > 0 }
        compose.waitForIdle()

        assertEquals(1, scenario.shade.calls)
    }

    @Test
    fun aShortSwipeDownAsksNothing() {
        compose.slowSwipe(emptySpotHigh(), travelOf(SHORT_OF_THE_LIMIT))
        compose.waitForIdle()

        assertEquals(0, scenario.shade.calls)
    }

    @Test
    fun inEditModeASwipeDownAsksNothing() {
        compose.awaitTag(gridCellTag(GestureScenario.GROUP_ID))
        compose.runOnUiThread { compose.activity.viewModel.enterGridEditMode() }
        compose.waitFor { compose.activity.viewModel.uiState.value.isGridEditMode }
        compose.waitForIdle()

        compose.slowSwipe(emptySpotHigh(), travelOf(PAST_THE_LIMIT))
        compose.waitForIdle()

        assertEquals(0, scenario.shade.calls)
    }

    private companion object {
        const val PAST_THE_LIMIT = 2f
        const val FAR_PAST_THE_LIMIT = 2.5f
        const val SHORT_OF_THE_LIMIT = 0.5f
    }
}
