package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_SLIDE_MS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs

/**
 * A sheet that hugs its content goes from the height of the tabs to the height of a page, and back, in one curve:
 * the content and the tab bar change size together, so their sum only goes one way (clock-round-13 RF-13).
 */
@RunWith(RobolectricTestRunner::class)
class SheetPageHeightTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var page by mutableStateOf(TABS)
    private val heights = mutableListOf<Int>()

    private fun render(tabsHeight: Dp, pageHeight: Dp) {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            AureoleLauncherTheme {
                val tabBar = rememberSheetTabBarState(isOnTabs = page == TABS)
                Column(modifier = Modifier.fillMaxWidth().onSizeChanged { heights += it.height }) {
                    SheetPageSwitch(page = page, isOnTabs = { it == TABS }) { shown ->
                        Box(modifier = Modifier.fillMaxWidth().height(if (shown == TABS) tabsHeight else pageHeight))
                    }
                    SheetTabBarVisibility(state = tabBar) {
                        Box(modifier = Modifier.fillMaxWidth().height(TAB_BAR))
                    }
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
    }

    /** The heights from the one before the switch to the last frame. */
    private fun switchTo(target: String): List<Int> {
        val start = heights.last()
        heights.clear()
        heights += start
        page = target
        Snapshot.sendApplyNotifications()
        repeat(FRAMES) { composeTestRule.mainClock.advanceTimeByFrame() }
        return heights.toList()
    }

    private fun assertOneWay(trace: List<Int>) {
        println("heights $trace")
        assertTrue("too few frames: $trace", trace.size > MIN_FRAMES)
        // The content and the bar round to whole pixels on their own, so their sum may wobble by one pixel.
        val steps = trace.zipWithNext { a, b -> b - a }.filter { abs(it) > ROUNDING_PX }
        assertTrue("heights $trace", steps.all { it > 0 } || steps.all { it < 0 })
        assertTrue("heights $trace", abs(trace.last() - trace.first()) >= abs(trace.max() - trace.min()) - ROUNDING_PX)
    }

    @Test
    fun `opening a taller page grows the sheet in one curve, closing it shrinks it`() {
        render(tabsHeight = 200.dp, pageHeight = 320.dp)

        assertOneWay(switchTo(PAGE))
        assertOneWay(switchTo(TABS))
    }

    @Test
    fun `a page a bit shorter than the tabs, once the bar goes, still moves one way`() {
        render(tabsHeight = 260.dp, pageHeight = 240.dp)

        val opening = switchTo(PAGE)
        assertOneWay(opening)
        assertEquals(240, opening.last())
        assertOneWay(switchTo(TABS))
    }

    private companion object {
        const val TABS = "tabs"
        const val PAGE = "page"
        val TAB_BAR = 56.dp
        const val SETTLE_MS = 2_000L
        const val MIN_FRAMES = 5
        const val ROUNDING_PX = 1
        const val FRAMES = (SHEET_PAGE_SLIDE_MS * 3) / 16
    }
}
