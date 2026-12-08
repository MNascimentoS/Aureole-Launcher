package dev.mnascimentos.aureole.core.designsystem.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The pinned preview of the overlay and the ceiling it sets for the sheet below it (clock-round-14 RF-02, RF-03). */
class PreviewPinTest {

    @Test
    fun `at rest the preview stays right above the sheet`() {
        val top = pinnedPreviewTop(sheetTopPx = 1_000, gapPx = GAP, previewHeightPx = 300, topLimitPx = TOP)

        assertEquals(1_000 - GAP - 300, top)
    }

    @Test
    fun `as the sheet rises the preview stops at the top limit`() {
        assertEquals(TOP, pinnedPreviewTop(sheetTopPx = 300, gapPx = GAP, previewHeightPx = 300, topLimitPx = TOP))
    }

    @Test
    fun `a tall preview lowers the ceiling below the expanded height`() {
        // 411 x 914 dp at 1x: status bar 24, clock of 220, gap 16, navigation bar 48.
        val ceiling = pinnedExpandedCeiling(
            expandedPx = 0.9f * (914 - 24),
            layoutHeightPx = 914,
            pin = PreviewPinSpace(topLimitPx = 24, previewHeightPx = 220, gapPx = GAP, bottomInsetPx = 48)
        )

        assertEquals(606f, ceiling, 0f)
        // The whole sheet slot, bottom inset included, is under three quarters of the screen (D-03 A).
        assertEquals(0.72f, (ceiling + 48) / 914, 0.01f)
    }

    @Test
    fun `a short preview leaves the ceiling at the expanded height, short of the top`() {
        val expanded = 0.9f * (914 - 24)
        val ceiling = pinnedExpandedCeiling(
            expandedPx = expanded,
            layoutHeightPx = 914,
            pin = PreviewPinSpace(topLimitPx = 24, previewHeightPx = 60, gapPx = GAP)
        )

        assertEquals(expanded, ceiling, 0f)
        // The preview then sits 16 dp above the sheet, below the top limit.
        val sheetTop = 914 - ceiling.toInt()
        assertEquals(sheetTop - GAP - 60, pinnedPreviewTop(sheetTop, GAP, previewHeightPx = 60, topLimitPx = 24))
    }

    @Test
    fun `no room left gives a ceiling of zero, never a negative height`() {
        val ceiling = pinnedExpandedCeiling(
            expandedPx = 900f,
            layoutHeightPx = 400,
            pin = PreviewPinSpace(topLimitPx = 24, previewHeightPx = 500, gapPx = GAP)
        )

        assertEquals(0f, ceiling, 0f)
    }

    @Test
    fun `the ceiling never takes the sheet below its rest height - it then does not expand`() {
        assertNull(expandedCeilingOrNull(expandedPx = 900f, ceilingPx = 500f, restPx = 500f))
        assertNull(expandedCeilingOrNull(expandedPx = 900f, ceilingPx = 300f, restPx = 500f))
        assertEquals(700f, expandedCeilingOrNull(expandedPx = 900f, ceilingPx = 700f, restPx = 500f)!!, 0f)
    }

    @Test
    fun `a sheet with no pinned preview keeps its expanded height`() {
        assertEquals(900f, expandedCeilingOrNull(expandedPx = 900f, ceilingPx = null, restPx = 900f)!!, 0f)
    }

    @Test
    fun `the room of the preview at rest is what the rest sheet, the gap and the top padding leave`() {
        val room = previewRoomAtRest(914, restSheetHeightPx = 500, gapPx = GAP, topPaddingPx = 24)

        assertEquals(914 - 500 - GAP - 24, room)
        assertEquals(0, previewRoomAtRest(400, restSheetHeightPx = 500, gapPx = GAP, topPaddingPx = 24))
    }

    @Test
    fun `the motion caps its expanded height at the preview ceiling`() {
        val motion = OverlaySheetMotion()
        val bounds = SheetBounds(restMaxPx = 500f, expandedPx = 900f)
        motion.restHeight = 400f
        assertEquals(900f, motion.expandedHeight(bounds)!!, 0f)

        motion.previewCeilingPx = 700f
        assertEquals(700f, motion.expandedHeight(bounds)!!, 0f)

        motion.previewCeilingPx = 350f
        assertNull(motion.expandedHeight(bounds))
    }

    @Test
    fun `a reserve taller than the preview sets the room it takes`() {
        assertEquals(150, reservedPreviewHeight(measuredPx = 120, reservePx = 150))
    }

    @Test
    fun `a preview taller than the reserve keeps its height - it is never cut`() {
        assertEquals(170, reservedPreviewHeight(measuredPx = 170, reservePx = 150))
        assertEquals(120, reservedPreviewHeight(measuredPx = 120, reservePx = null))
    }

    @Test
    fun `fonts of different heights under one reserve give the sheet the same ceiling`() {
        // clock-round-15 RF-01: the shortest and the tallest font, Medium, under the reserve of the tallest (150).
        val ceilings = listOf(120, 135, 150).map { fontHeight ->
            pinnedExpandedCeiling(
                expandedPx = 0.9f * (914 - 24),
                layoutHeightPx = 914,
                pin = PreviewPinSpace(24, reservedPreviewHeight(fontHeight, reservePx = 150), GAP, bottomInsetPx = 48)
            )
        }

        assertEquals(1, ceilings.distinct().size)
        assertEquals(914 - 24 - 150 - GAP - 48f, ceilings.first(), 0f)
    }

    @Test
    fun `a taller reserve - a bigger text size - lowers the ceiling`() {
        // clock-round-15 RF-03: Small to Large measures the fonts again, and the sheet may move.
        fun ceilingFor(reserve: Int) = pinnedExpandedCeiling(
            expandedPx = 0.9f * (914 - 24),
            layoutHeightPx = 914,
            pin = PreviewPinSpace(24, reservedPreviewHeight(120, reserve), GAP, bottomInsetPx = 48)
        )

        assertEquals(ceilingFor(150) - 60f, ceilingFor(210), 0f)
    }

    @Test
    fun `under the reserve a shorter font sits right above the expanded sheet, the spare room on top`() {
        // clock-round-15 D-02 A: the sheet at the ceiling of a 150 reserve, a 120 font.
        val ceiling = pinnedExpandedCeiling(
            expandedPx = 0.9f * (914 - 24),
            layoutHeightPx = 914,
            pin = PreviewPinSpace(topLimitPx = 24, previewHeightPx = 150, gapPx = GAP, bottomInsetPx = 48)
        )
        val sheetTop = 914 - 48 - ceiling.toInt()
        val top = pinnedPreviewTop(sheetTop, GAP, previewHeightPx = 120, topLimitPx = 24)

        assertEquals(sheetTop - GAP - 120, top)
        assertEquals(24 + 150 - 120, top)
    }

    private companion object {
        const val GAP = 16
        const val TOP = 40
    }
}
