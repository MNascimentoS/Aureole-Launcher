package dev.mnascimentos.aureole.feature.home.components.overlays.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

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
    fun `glass alpha is the drawn one at the default opacity and follows the user's`() {
        assertEquals(0.3f, hubGlassAlpha(base = 0.3f, opacity = 0.5f), 0.0001f)
        assertEquals(0.6f, hubGlassAlpha(base = 0.3f, opacity = 1f), 0.0001f)
        assertEquals(0.15f, hubGlassAlpha(base = 0.3f, opacity = 0.25f), 0.0001f)
        assertEquals(0f, hubGlassAlpha(base = 0.3f, opacity = 0f), 0f)
    }

    @Test
    fun `glass alpha never passes opaque`() {
        assertEquals(1f, hubGlassAlpha(base = 0.72f, opacity = 1f), 0f)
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
    fun `preview sheet look is glass over the hub by default`() {
        val look = AddSheetLook()
        assertEquals(HubSurface.GLASS, look.glass.surface)
        assertEquals(null, look.haze)
        assertEquals(300, CustomizeMotionSpec.PREVIEW_EXIT_MS)
    }
}
