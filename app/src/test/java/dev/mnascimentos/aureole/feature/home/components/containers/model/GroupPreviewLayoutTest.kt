package dev.mnascimentos.aureole.feature.home.components.containers.model

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.model.OverlayLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** How the editor preview turns the group: lying down above the sheet, standing up next to it. */
class GroupPreviewLayoutTest {

    @Test
    fun `above the sheet (portrait) the preview draws the group lying down, in a row`() {
        assertTrue(isLyingDown(groupPreviewOrientation(OverlayLayout.STACKED)))
    }

    @Test
    fun `next to the sheet (landscape) the preview draws the group standing up, in a column`() {
        assertFalse(isLyingDown(groupPreviewOrientation(OverlayLayout.SIDE_BY_SIDE)))
    }

    @Test
    fun `a tall cell that fills the cell lies down in the row of the preview`() {
        val cell = DpSize(width = 80.dp, height = 340.dp)

        assertEquals(DpSize(width = 340.dp, height = 80.dp), groupPreviewCellSize(cell, isLyingDown = true))
    }

    @Test
    fun `a wide cell stays as it is in the row and stands up in the column`() {
        val cell = DpSize(width = 340.dp, height = 80.dp)

        assertEquals(cell, groupPreviewCellSize(cell, isLyingDown = true))
        assertEquals(DpSize(width = 80.dp, height = 340.dp), groupPreviewCellSize(cell, isLyingDown = false))
    }

    @Test
    fun `a tall cell stays as it is in the column`() {
        val cell = DpSize(width = 80.dp, height = 340.dp)

        assertEquals(cell, groupPreviewCellSize(cell, isLyingDown = false))
    }

    @Test
    fun `the figure of the position sits in a square box of three squares and two half-square gaps`() {
        assertEquals(18.dp, groupGlyphBoxSide(GroupPreviewMetrics.SegmentSquare))
        assertEquals(14.dp, groupGlyphBoxSide(GroupPreviewMetrics.BadgeSquare))
    }
}
