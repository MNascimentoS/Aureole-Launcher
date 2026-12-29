package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenedFolderWidgetsTest {

    @Test
    fun `carousel takes the tallest provider height`() {
        assertEquals(110f, folderCarouselHeightDp(listOf(40f, 110f, 80f)), 0f)
    }

    @Test
    fun `carousel height is capped at the folder maximum`() {
        assertEquals(OpenedFolderWidgetMetrics.MAX_HEIGHT_DP, folderCarouselHeightDp(listOf(90f, 320f)), 0f)
    }

    @Test
    fun `unknown heights are left out and none known falls back`() {
        assertEquals(70f, folderCarouselHeightDp(listOf(0f, 70f, -1f)), 0f)
        assertEquals(OpenedFolderWidgetMetrics.FALLBACK_HEIGHT_DP, folderCarouselHeightDp(listOf(0f)), 0f)
        assertEquals(OpenedFolderWidgetMetrics.FALLBACK_HEIGHT_DP, folderCarouselHeightDp(emptyList()), 0f)
    }

    @Test
    fun `dots only with two or more widgets`() {
        assertFalse(showsFolderCarouselDots(0))
        assertFalse(showsFolderCarouselDots(1))
        assertTrue(showsFolderCarouselDots(2))
        assertTrue(showsFolderCarouselDots(5))
    }

    @Test
    fun `empty hint only without apps and without widgets`() {
        assertTrue(showsEmptyFolderHint(appCount = 0, widgetCount = 0))
        assertFalse(showsEmptyFolderHint(appCount = 0, widgetCount = 1))
        assertFalse(showsEmptyFolderHint(appCount = 3, widgetCount = 0))
        assertFalse(showsEmptyFolderHint(appCount = 3, widgetCount = 2))
    }

    @Test
    fun `title only with a name and without widgets`() {
        assertTrue(showsOpenedFolderTitle(name = "Tools", widgetCount = 0))
        assertFalse(showsOpenedFolderTitle(name = "Tools", widgetCount = 1))
        assertFalse(showsOpenedFolderTitle(name = " ", widgetCount = 0))
    }

    @Test
    fun `screen margin only for the expanded folder with widgets`() {
        assertTrue(opensWithWidgetScreenMargin(isGridFolder = true, hasWidgets = true))
        assertFalse(opensWithWidgetScreenMargin(isGridFolder = false, hasWidgets = true))
        assertFalse(opensWithWidgetScreenMargin(isGridFolder = true, hasWidgets = false))
        assertFalse(opensWithWidgetScreenMargin(isGridFolder = false, hasWidgets = false))
    }
}
