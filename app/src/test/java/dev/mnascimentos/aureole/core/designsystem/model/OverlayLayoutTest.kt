package dev.mnascimentos.aureole.core.designsystem.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Landscape with a preview puts the preview beside the sheet; everything else keeps the portrait layout. */
class OverlayLayoutTest {

    @Test
    fun `landscape with a preview goes side by side`() {
        assertEquals(OverlayLayout.SIDE_BY_SIDE, overlayLayoutFor(width = 915f, height = 411f, hasPreview = true))
    }

    @Test
    fun `portrait, a square screen or no preview stay stacked`() {
        assertEquals(OverlayLayout.STACKED, overlayLayoutFor(width = 411f, height = 915f, hasPreview = true))
        assertEquals(OverlayLayout.STACKED, overlayLayoutFor(width = 600f, height = 600f, hasPreview = true))
        assertEquals(OverlayLayout.STACKED, overlayLayoutFor(width = 915f, height = 411f, hasPreview = false))
    }

    @Test
    fun `an unbounded height is never landscape`() {
        assertEquals(
            OverlayLayout.STACKED,
            overlayLayoutFor(width = 915f, height = Float.POSITIVE_INFINITY, hasPreview = true)
        )
    }

    @Test
    fun `the sheet takes a little more than half of the free width, after the safe area and the gaps`() {
        val columns = sideBySideColumns(width = 2000, insets = 0 to 100, gap = 50, maxSheetWidth = 5000)
        // Free: 2000 - 100 - 3 * 50 = 1750; the sheet takes 1.15 / 2.15 of it.
        assertEquals(936, columns.sheetWidth)
        assertEquals(50, columns.previewStart)
        assertEquals(1750 - 936, columns.previewWidth)
        assertEquals(50 + 814 + 50, columns.sheetStart)
        assertEquals(2000 - 100 - 50, columns.sheetStart + columns.sheetWidth)
    }

    @Test
    fun `a wide screen caps the sheet and gives the rest to the preview`() {
        val columns = sideBySideColumns(width = 3000, insets = 40 to 0, gap = 20, maxSheetWidth = 1000)
        assertEquals(1000, columns.sheetWidth)
        assertEquals(60, columns.previewStart)
        assertEquals(3000 - 40 - 60 - 1000, columns.previewWidth)
        assertEquals(3000 - 20, columns.sheetStart + columns.sheetWidth)
    }

    @Test
    fun `a 914 dp phone gives the clock sheet 400 dp and the preview the rest (clock-round-13 D-11 B)`() {
        val columns = sideBySideColumns(width = 914, insets = 0 to 0, gap = 16, maxSheetWidth = 400)
        assertEquals(400, columns.sheetWidth)
        assertEquals(914 - 3 * 16 - 400, columns.previewWidth)
    }

    @Test
    fun `a screen where the share is under 400 dp keeps today's split`() {
        val columns = sideBySideColumns(width = 700, insets = 0 to 0, gap = 16, maxSheetWidth = 400)
        assertEquals(((700 - 3 * 16) * 1.15f / 2.15f).toInt(), columns.sheetWidth)
    }

    @Test
    fun `a screen too narrow for the gaps leaves empty columns instead of negative ones`() {
        val columns = sideBySideColumns(width = 10, insets = 0 to 0, gap = 20, maxSheetWidth = 1000)
        assertEquals(0, columns.sheetWidth)
        assertEquals(0, columns.previewWidth)
    }

    @Test
    fun `next to a preview the sheet is tall`() {
        assertTrue(isTallSheet(OverlayLayout.SIDE_BY_SIDE, true, OverlayHostSpec()))
    }

    @Test
    fun `a landscape sheet with no preview is tall only when the host asks`() {
        assertFalse(isTallSheet(OverlayLayout.STACKED, true, OverlayHostSpec()))
        assertTrue(isTallSheet(OverlayLayout.STACKED, true, OverlayHostSpec(isTallInLandscape = true)))
    }

    @Test
    fun `portrait is never tall, even when the host asks for tall landscape sheets`() {
        assertFalse(isTallSheet(OverlayLayout.STACKED, false, OverlayHostSpec(isTallInLandscape = true)))
    }

    @Test
    fun `a tall landscape sheet leaves only 12 dp above it (clock-round-14 RF-10)`() {
        // 411 dp of height with a 24 dp status bar: 387 dp of safe height, the sheet top 12 dp below it, at 36 dp.
        val fraction = landscapeSheetFraction(safeHeightPx = 387f, topMarginPx = 12f)

        assertEquals(375f, fraction * 387f, 0.01f)
    }

    @Test
    fun `a screen with no height keeps the whole of it`() {
        assertEquals(1f, landscapeSheetFraction(safeHeightPx = 0f, topMarginPx = 12f), 0f)
        assertEquals(0f, landscapeSheetFraction(safeHeightPx = 10f, topMarginPx = 12f), 0f)
    }

    @Test
    fun `a stacked sheet is centered in the safe area, at most the max width`() {
        // Safe area: 2000 - 0 - 120 = 1880; the sheet takes 1000 and the rest is split on both sides.
        assertEquals(SheetSpan(start = 440, width = 1000), stackedSheetSpan(2000, 0 to 120, maxSheetWidth = 1000))
        // Cutout on the left: the sheet moves right with the safe area.
        assertEquals(SheetSpan(start = 560, width = 1000), stackedSheetSpan(2000, 120 to 0, maxSheetWidth = 1000))
    }

    @Test
    fun `a stacked sheet narrower safe area or no max width takes the whole safe area`() {
        assertEquals(SheetSpan(start = 100, width = 700), stackedSheetSpan(900, 100 to 100, maxSheetWidth = 1000))
        assertEquals(SheetSpan(start = 0, width = 1080), stackedSheetSpan(1080, 0 to 0, maxSheetWidth = null))
        assertEquals(SheetSpan(start = 300, width = 0), stackedSheetSpan(500, 300 to 300, maxSheetWidth = 1000))
    }

    @Test
    fun `the stacked max width is the host one, else the settings width in landscape only`() {
        assertEquals(800, stackedMaxSheetWidth(800, landscapeMaxSheetWidth = 1200, isLandscape = false))
        assertEquals(1200, stackedMaxSheetWidth(null, landscapeMaxSheetWidth = 1200, isLandscape = true))
        assertEquals(null, stackedMaxSheetWidth(null, landscapeMaxSheetWidth = 1200, isLandscape = false))
    }
}
