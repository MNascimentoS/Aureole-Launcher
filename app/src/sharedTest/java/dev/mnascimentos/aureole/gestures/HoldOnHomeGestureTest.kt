package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.mnascimentos.aureole.MainActivity
import dev.mnascimentos.aureole.feature.home.components.HOME_TOP_GRAB_ZONE_TAG
import dev.mnascimentos.aureole.feature.home.model.EMPTY_HOLD_RING_START_MS
import dev.mnascimentos.aureole.feature.home.model.HOLD_FRAME_MS
import dev.mnascimentos.aureole.feature.home.model.HOLD_RING_DELAY_MS
import dev.mnascimentos.aureole.feature.home.model.HOLD_RING_FILL_MS
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * Holding on the home with a real finger, on the clock of the test: every time comes from the hold's own timing, so
 * a test fails as soon as the hold opens sooner or later than it says.
 */
@RunWith(AndroidJUnit4::class)
class HoldOnHomeGestureTest {

    private val scenario = GestureScenarioRule()
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(scenario).around(compose)

    private val isCustomizeOpen: Boolean
        get() = compose.activity.viewModel.uiState.value.showCustomizeBottomSheet

    /**
     * The circle closed: the Customize opens when the waves arrive. They run on the screen's own clock (on a phone,
     * the real one), so this waits for them, with a deadline, instead of counting their time.
     */
    private fun awaitCustomizeAfterTheWaves() {
        compose.mainClock.autoAdvance = true
        compose.waitFor { isCustomizeOpen }
        assertTrue(isCustomizeOpen)
    }

    @Test
    fun holdingAnEmptySpotOpensTheCustomizeOnceTheCircleClosesAndTheWavesArrive() {
        val spot = compose.awaitTag(HOME_TOP_GRAB_ZONE_TAG)
        compose.mainClock.autoAdvance = false

        spot.performTouchInput { down(center) }
        compose.holdFor(spot, EMPTY_HOLD_RING_START_MS + HOLD_RING_FILL_MS - HOLD_FRAME_MS)
        assertFalse("the circle is still filling", isCustomizeOpen)

        compose.holdFor(spot, HOLD_FRAME_MS * 2)
        awaitCustomizeAfterTheWaves()
        spot.performTouchInput { up() }
    }

    @Test
    fun lettingGoOfAnEmptySpotBeforeTheCircleClosesOpensNothing() {
        val spot = compose.awaitTag(HOME_TOP_GRAB_ZONE_TAG)
        compose.mainClock.autoAdvance = false

        spot.performTouchInput { down(center) }
        compose.holdFor(spot, EMPTY_HOLD_RING_START_MS + HOLD_RING_FILL_MS / 2)
        spot.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(HOLD_RING_FILL_MS + HomeHoldMetrics.WAVE_MS)

        assertFalse(isCustomizeOpen)
    }

    @Test
    fun lettingGoOfAnEmptySpotBeforeTheCircleShowsOpensNothing() {
        val spot = compose.awaitTag(HOME_TOP_GRAB_ZONE_TAG)
        compose.mainClock.autoAdvance = false

        spot.performTouchInput { down(center) }
        compose.holdFor(spot, EMPTY_HOLD_RING_START_MS - HOLD_FRAME_MS)
        spot.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(HOLD_RING_FILL_MS * 2 + HomeHoldMetrics.WAVE_MS)

        assertFalse(isCustomizeOpen)
    }

    @Test
    fun holdingAnAppMarksItAndHoldingOnOpensTheCustomize() {
        val app = compose.awaitText(GestureScenario.APP_ALPHA)
        val restWidth = app.width()
        compose.mainClock.autoAdvance = false
        var longPressMs = 0L

        app.performTouchInput {
            longPressMs = viewConfiguration.longPressTimeoutMillis
            down(center)
        }
        compose.holdFor(app, longPressMs - HOLD_FRAME_MS)
        assertEquals("not marked before the long press", restWidth, app.width(), WIDTH_TOLERANCE_PX)

        compose.holdFor(app, HOLD_FRAME_MS * 2 + HomeHoldMetrics.MARK_FADE_MS)
        val markedWidth = restWidth * HomeHoldMetrics.MARKED_SCALE
        assertEquals("marked: the app shrinks inside its outline", markedWidth, app.width(), WIDTH_TOLERANCE_PX)
        assertFalse(isCustomizeOpen)

        compose.holdFor(app, HOLD_RING_DELAY_MS + HOLD_RING_FILL_MS - HomeHoldMetrics.MARK_FADE_MS - HOLD_FRAME_MS * 2)
        assertFalse("the circle is still filling", isCustomizeOpen)

        compose.holdFor(app, HOLD_FRAME_MS * 2)
        awaitCustomizeAfterTheWaves()
        app.performTouchInput { up() }
    }

    private companion object {
        const val WIDTH_TOLERANCE_PX = 0.6f
    }
}
