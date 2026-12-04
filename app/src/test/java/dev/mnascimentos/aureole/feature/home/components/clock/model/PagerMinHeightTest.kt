package dev.mnascimentos.aureole.feature.home.components.clock.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PagerMinHeightTest {

    @Test
    fun `when expanded, should have no minimum`() {
        assertEquals(0, pagerMinHeight(isExpanded = true, tallestPx = 800))
    }

    @Test
    fun `when at rest, should be the tallest page`() {
        assertEquals(800, pagerMinHeight(isExpanded = false, tallestPx = 800))
    }

    @Test
    fun `when at rest with a negative height, should not go below zero`() {
        assertEquals(0, pagerMinHeight(isExpanded = false, tallestPx = -5))
    }

    @Test
    fun `session tallest page only grows`() {
        assertEquals(900, sessionTallestPage(previousPx = 900, pageHeights = listOf(300, 500)))
        assertEquals(700, sessionTallestPage(previousPx = 400, pageHeights = listOf(300, 700)))
        assertEquals(0, sessionTallestPage(previousPx = 0, pageHeights = emptyList()))
    }

    @Test
    fun `the active page height is the one in front, and none until it is measured (RF-21)`() {
        assertEquals(420, activePageHeight(listOf(900, 420, 300), settledPage = 1))
        assertEquals(null, activePageHeight(listOf(900, 0, 300), settledPage = 1))
        assertEquals(null, activePageHeight(listOf(900), settledPage = 2))
    }

    @Test
    fun `the sheet content key changes with the tab in front and with its height`() {
        val heights = listOf(900, 420, 300)

        assertEquals(1 to 420, clockSheetContentKey(1, heights))
        assertEquals(2 to 0, clockSheetContentKey(2, listOf(900)))
        assertTrue(clockSheetContentKey(1, heights) != clockSheetContentKey(1, listOf(900, 480, 300)))
    }

    @Test
    fun `the sheet follows where the pager goes, except while a finger drags it`() {
        assertEquals(1, clockFrontPage(settledPage = 0, targetPage = 1, isDragged = false))
        assertEquals(0, clockFrontPage(settledPage = 0, targetPage = 1, isDragged = true))
        assertEquals(2, clockFrontPage(settledPage = 2, targetPage = 2, isDragged = false))
    }
}
