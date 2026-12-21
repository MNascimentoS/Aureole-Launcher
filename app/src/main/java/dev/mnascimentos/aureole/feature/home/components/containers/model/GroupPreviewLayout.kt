package dev.mnascimentos.aureole.feature.home.components.containers.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.model.OverlayLayout

/**
 * Orientation the editor preview draws the group with, whatever the group saves: lying down (a row) above the
 * sheet, where the width is free and the height is short, and standing up (a column) next to it in landscape, where
 * the height is free. The home and the saved orientation do not change.
 */
fun groupPreviewOrientation(layout: OverlayLayout): String =
    orientationOf(isLyingDown = layout == OverlayLayout.STACKED)

/**
 * The home cell of a group that fills it ([cell]), turned to lie the way the preview draws the group
 * ([isLyingDown]): wider than tall for a row, taller than wide for a column. A cell already turned that way stays.
 */
fun groupPreviewCellSize(cell: DpSize, isLyingDown: Boolean): DpSize {
    val isWide = cell.width >= cell.height
    return if (isWide == isLyingDown) cell else DpSize(width = cell.height, height = cell.width)
}

/** Test tag of the badge with the saved position on the group preview. */
const val GROUP_POSITION_BADGE_TAG = "group_position_badge"

/** Test tag of the group drawn in the preview, inside its dashed outline. */
const val GROUP_PREVIEW_TAG = "group_preview"

/** Fixed sizes of the preview of the group that are not design system tokens. */
object GroupPreviewMetrics {
    /** Square of the position figure in the badge on the preview. */
    val BadgeSquare = 3.5.dp

    /** Square of the position figure in the Position segment of the Layout tab. */
    val SegmentSquare = 4.5.dp

    /** Gap between the squares of the position figure, as a share of the square. */
    const val GLYPH_GAP_SHARE = 0.5f

    /** Squares of the position figure. */
    const val GLYPH_SQUARES = 3

    /** Corner of each square of the position figure, in percent of its side. */
    const val GLYPH_CORNER_PERCENT = 25
}

/** Side of the square box that holds the position figure of squares [square] wide: the squares and their gaps. */
fun groupGlyphBoxSide(square: Dp): Dp =
    square * GroupPreviewMetrics.GLYPH_SQUARES +
        square * GroupPreviewMetrics.GLYPH_GAP_SHARE * (GroupPreviewMetrics.GLYPH_SQUARES - 1)
