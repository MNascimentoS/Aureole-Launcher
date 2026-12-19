package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The hold of the home (customize-screen-refactor RF-15, RF-16): tap, menu, Customize, cancel and empty spot. */
@RunWith(RobolectricTestRunner::class)
class HomeHoldGestureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var taps = 0
    private var menus = 0
    private var customizes = 0

    private lateinit var ring: HomeHoldRing

    private fun show(isTutorial: Boolean = false, isDemo: Boolean = false, hasLayer: Boolean = false) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                val controller = rememberHomeHoldController(
                    onCustomize = { customizes++ },
                    isTutorial = isTutorial,
                    isDemo = isDemo
                )
                ring = controller.ring
                CompositionLocalProvider(
                    LocalHomeActions provides createDefaultHomeScreenActions().copy(holdController = controller)
                ) {
                    Box(modifier = Modifier.size(300.dp).testTag(EMPTY).homeEmptyHold(controller)) {
                        val hold = rememberHomeHold(onMenu = { menus++ }, onClick = { taps++ })
                        Box(modifier = Modifier.size(100.dp).testTag(ITEM).homeHold(hold, customizeLabel = "Customize"))
                    }
                    if (hasLayer) HomeHoldRingLayer(ring = controller.ring, onWavesArrive = controller.onCustomize)
                }
            }
        }
    }

    private fun hold(tag: String, ms: Long, move: Offset = Offset.Zero) {
        composeTestRule.onNodeWithTag(tag).performTouchInput {
            val start = if (tag == ITEM) center else Offset(width - 10f, height - 10f)
            down(start)
            if (move != Offset.Zero) moveBy(move)
            advanceEventTime(ms)
            up()
        }
        composeTestRule.waitForIdle()
    }

    private fun assertCalls(tap: Int, menu: Int, customize: Int) {
        assertEquals(listOf(tap, menu, customize), listOf(taps, menus, customizes))
    }

    @Test
    fun `a quick tap runs the component's click`() {
        show()
        hold(ITEM, 100)
        assertCalls(tap = 1, menu = 0, customize = 0)
    }

    @Test
    fun `letting go after the mark opens the menu, not the Customize`() {
        show()
        hold(ITEM, 500)
        assertCalls(tap = 0, menu = 1, customize = 0)
    }

    @Test
    fun `letting go while the ring fills still opens the menu`() {
        show()
        hold(ITEM, 1_400)
        assertCalls(tap = 0, menu = 1, customize = 0)
    }

    @Test
    fun `holding until the ring closes opens the Customize and not the menu`() {
        show()
        hold(ITEM, 1_900)
        assertCalls(tap = 0, menu = 0, customize = 1)
    }

    @Test
    fun `on the home, the closed circle runs its waves before the Customize opens (D-37)`() {
        show(hasLayer = true)
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithTag(ITEM).performTouchInput {
            down(center)
            advanceEventTime(1_900)
            up()
        }
        composeTestRule.mainClock.advanceTimeBy(HomeHoldMetrics.WAVE_MS / 2L)
        assertTrue(ring.isTakingHome)
        assertCalls(tap = 0, menu = 0, customize = 0)

        composeTestRule.mainClock.advanceTimeBy(HomeHoldMetrics.WAVE_MS.toLong())
        assertTrue(ring.canFlood)
        assertCalls(tap = 0, menu = 0, customize = 1)

        // Nobody took them: they leave on their own.
        composeTestRule.mainClock.advanceTimeBy(2_000)
        assertNull(ring.center)
        assertCalls(tap = 0, menu = 0, customize = 1)
    }

    @Test
    fun `on the home, letting go while the circle fills draws it back with no waves`() {
        show(hasLayer = true)
        hold(EMPTY, 1_000)

        assertNull(ring.center)
        assertCalls(tap = 0, menu = 0, customize = 0)
    }

    @Test
    fun `moving past the touch slop cancels everything`() {
        show()
        hold(ITEM, 1_900, move = Offset(200f, 0f))
        assertCalls(tap = 0, menu = 0, customize = 0)
    }

    @Test
    fun `on an empty spot, letting go before the ring closes does nothing`() {
        show()
        hold(EMPTY, 1_000)
        assertCalls(tap = 0, menu = 0, customize = 0)
    }

    @Test
    fun `on an empty spot, holding until the ring closes opens the Customize once`() {
        show()
        hold(EMPTY, 1_400)
        assertCalls(tap = 0, menu = 0, customize = 1)
    }

    @Test
    fun `during the tutorial, a hold on a component opens the Customize at the system time with no menu`() {
        show(isTutorial = true)
        hold(ITEM, 500)
        assertCalls(tap = 0, menu = 0, customize = 1)
    }

    @Test
    fun `during the hold demo, a component only opens its options, however long the hold`() {
        show(isDemo = true)
        hold(ITEM, 2_000)
        assertCalls(tap = 0, menu = 1, customize = 0)
    }

    @Test
    fun `during the hold demo, a tap and a hold on an empty spot do nothing`() {
        show(isDemo = true)
        hold(ITEM, 50)
        hold(EMPTY, 1_400)
        assertCalls(tap = 0, menu = 0, customize = 0)
    }

    @Test
    fun `the outline goes around the component as it shrinks, as round as it is (D-41)`() {
        show()
        composeTestRule.onNodeWithTag(ITEM).performTouchInput {
            down(center)
            advanceEventTime(500)
            moveBy(Offset.Zero)
        }

        val mark = requireNotNull(ring.mark)
        val density = composeTestRule.density.density
        val inset = 100 * density * (1f - HomeHoldMetrics.MARKED_SCALE) / 2
        assertEquals(inset, mark.bounds.left, 0.5f)
        assertEquals(inset, mark.bounds.top, 0.5f)
        assertEquals(100 * density - inset, mark.bounds.right, 0.5f)
        assertEquals(100 * density - inset, mark.bounds.bottom, 0.5f)
        assertEquals(16f * HomeHoldMetrics.MARKED_SCALE, mark.cornerRadius.value, 0.01f)

        composeTestRule.onNodeWithTag(ITEM).performTouchInput { up() }
        composeTestRule.waitForIdle()
        assertNull(ring.mark)
    }

    /** A widget: the hold listens before the view inside it, which takes the touches (Initial pass). */
    private fun showWidget() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                val controller = rememberHomeHoldController(
                    onCustomize = { customizes++ },
                    isTutorial = false,
                    isDemo = false
                )
                CompositionLocalProvider(
                    LocalHomeActions provides createDefaultHomeScreenActions().copy(holdController = controller)
                ) {
                    val hold = rememberHomeHold(onMenu = { menus++ })
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .homeHold(hold, customizeLabel = "Customize", pass = PointerEventPass.Initial)
                    ) {
                        Box(modifier = Modifier.size(100.dp).testTag(ITEM).clickable { taps++ })
                    }
                }
            }
        }
    }

    @Test
    fun `a quick tap on a widget reaches what is inside it`() {
        showWidget()
        hold(ITEM, 100)
        assertCalls(tap = 1, menu = 0, customize = 0)
    }

    @Test
    fun `holding a widget opens its menu and what is inside it gets no tap`() {
        showWidget()
        hold(ITEM, 500)
        assertCalls(tap = 0, menu = 1, customize = 0)
    }

    private companion object {
        const val ITEM = "item"
        const val EMPTY = "empty"
    }
}
