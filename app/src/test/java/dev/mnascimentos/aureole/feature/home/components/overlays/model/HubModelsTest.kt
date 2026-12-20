package dev.mnascimentos.aureole.feature.home.components.overlays.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sqrt

class HubModelsTest {

    @Test
    fun `hub always starts below the screen when it animates`() {
        assertEquals(0f, initialHubProgress(isVisible = true, animationsEnabled = true), 0f)
        assertEquals(0f, initialHubProgress(isVisible = false, animationsEnabled = true), 0f)
    }

    @Test
    fun `hub is in place at once with the animations off`() {
        assertEquals(1f, initialHubProgress(isVisible = true, animationsEnabled = false), 0f)
        assertEquals(0f, initialHubProgress(isVisible = false, animationsEnabled = false), 0f)
    }

    @Test
    fun `title rides the grid while the header offset is on screen`() {
        val top = hubTitleBarAt(scrollPx = 0, offsetPx = 240)
        assertEquals(240f, top.translationY, 0f)
        assertFalse(top.isPinned)
        assertFalse(top.hasBand)

        val halfway = hubTitleBarAt(scrollPx = 100, offsetPx = 240)
        assertEquals(140f, halfway.translationY, 0f)
        assertFalse(halfway.isPinned)
        assertFalse(halfway.hasBand)
    }

    @Test
    fun `title pins with no band right when the offset is gone`() {
        val pinned = hubTitleBarAt(scrollPx = 240, offsetPx = 240)
        assertEquals(0f, pinned.translationY, 0f)
        assertTrue(pinned.isPinned)
        assertFalse(pinned.hasBand)
    }

    @Test
    fun `band shows once content is scrolled behind the pinned title`() {
        val scrolled = hubTitleBarAt(scrollPx = 241, offsetPx = 240)
        assertEquals(0f, scrolled.translationY, 0f)
        assertTrue(scrolled.isPinned)
        assertTrue(scrolled.hasBand)
    }

    @Test
    fun `options default to the default header offset and nothing frozen`() {
        val options = AddWidgetsOptions()
        assertEquals(10, options.headerOffsetPercent)
        assertEquals(null, options.frozenProgress)
        assertEquals(null, options.initialSelected)
    }

    @Test
    fun `hub is glass only with the switch on and blur supported`() {
        assertEquals(HubSurface.GLASS, hubGlassFor(isHazeEnabled = true, isHazeSupported = true, 0.5f).surface)
        assertEquals(HubSurface.SOLID, hubGlassFor(isHazeEnabled = false, isHazeSupported = true, 0.5f).surface)
        assertEquals(HubSurface.SOLID, hubGlassFor(isHazeEnabled = true, isHazeSupported = false, 0.5f).surface)
    }

    @Test
    fun `hub glass keeps the opacity the user chose`() {
        assertEquals(0.8f, hubGlassFor(isHazeEnabled = true, isHazeSupported = true, 0.8f).opacity, 0f)
        assertEquals(HUB_DEFAULT_GLASS_OPACITY, HubGlass().opacity, 0f)
        assertTrue(HubGlass().isEnabled)
    }

    @Test
    fun `preview sheet leaves by the whole of its height`() {
        assertEquals(0f, previewExitOffset(exit = 0f, dragY = 0f, height = 800f), 0f)
        assertEquals(400f, previewExitOffset(exit = 0.5f, dragY = 0f, height = 800f), 0f)
        assertEquals(800f, previewExitOffset(exit = 1f, dragY = 0f, height = 800f), 0f)
    }

    @Test
    fun `preview sheet goes on from where the drag left it`() {
        // Dragged 300 down, only the 500 left are covered: drag plus offset ends at the full height.
        assertEquals(0f, previewExitOffset(exit = 0f, dragY = 300f, height = 800f), 0f)
        assertEquals(500f, previewExitOffset(exit = 1f, dragY = 300f, height = 800f), 0f)
        assertEquals(0f, previewExitOffset(exit = 1f, dragY = 900f, height = 800f), 0f)
    }

    @Test
    fun `preview sheet look follows the glass of the hub by default`() {
        val look = AddSheetLook()
        assertEquals(HubSurface.GLASS, look.glass.surface)
        assertEquals(300, CustomizeMotionSpec.PREVIEW_EXIT_MS)
    }

    @Test
    fun `the hub springs past its place by the same distance on any screen`() {
        listOf(1600f, 2400f, 3120f).forEach { height ->
            val rise = hubRiseSpring(heightPx = height, overshootPx = 30f)
            assertEquals(30f / height, overshootShareOf(rise), 0.0001f)
            assertEquals(CustomizeMotionSpec.HUB_RISE_PEAK_MS.toFloat(), peakMsOf(rise), 0.5f)
            assertTrue(rise.dampingRatio > 0f && rise.dampingRatio < 1f)
        }
    }

    @Test
    fun `a taller screen gets a stiffer, more damped spring for the same overshoot`() {
        val short = hubRiseSpring(heightPx = 1600f, overshootPx = 30f)
        val tall = hubRiseSpring(heightPx = 3200f, overshootPx = 30f)

        assertTrue(tall.dampingRatio > short.dampingRatio)
        assertTrue(tall.stiffness > short.stiffness)
    }

    @Test
    fun `with no height yet the spring still bounces a little and settles`() {
        val unknown = hubRiseSpring(heightPx = 0f, overshootPx = 30f)
        val huge = hubRiseSpring(heightPx = 100f, overshootPx = 90f)

        assertTrue(unknown.dampingRatio > 0.8f && unknown.dampingRatio < 1f)
        assertTrue(huge.dampingRatio > 0.4f)
        assertTrue(unknown.stiffness > 0f && huge.stiffness > 0f)
    }

    @Test
    fun `labels come in one after the other`() {
        assertEquals(110, hubLabelDelayMs(groupIndex = 0))
        assertEquals(250, hubLabelDelayMs(groupIndex = 1))
        assertEquals(110, hubLabelDelayMs(groupIndex = -1))
    }

    @Test
    fun `cards come in row by row, the second column a little after the first`() {
        assertEquals(140, hubCardDelayMs(row = 0, column = 0))
        assertEquals(170, hubCardDelayMs(row = 0, column = 1))
        assertEquals(210, hubCardDelayMs(row = 1, column = 0))
        assertEquals(310, hubCardDelayMs(row = 2, column = 1))
        assertEquals(140, hubCardDelayMs(row = -1, column = -1))
        assertTrue(CustomizeMotionSpec.HUB_TITLE_DELAY_MS < hubLabelDelayMs(0))
    }

    /** How far past the target a spring goes, as a share of the way: the first peak of an underdamped spring. */
    private fun overshootShareOf(rise: HubRiseSpring): Float {
        val damping = rise.dampingRatio.toDouble()
        return exp(-PI * damping / sqrt(1 - damping * damping)).toFloat()
    }

    /** When that first peak is, in milliseconds. */
    private fun peakMsOf(rise: HubRiseSpring): Float {
        val damping = rise.dampingRatio.toDouble()
        val damped = sqrt(rise.stiffness.toDouble()) * sqrt(1 - damping * damping)
        return (PI / damped * 1000).toFloat()
    }
}
