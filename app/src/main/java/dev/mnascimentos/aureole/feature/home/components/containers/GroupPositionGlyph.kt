package dev.mnascimentos.aureole.feature.home.components.containers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupPreviewMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.model.groupGlyphBoxSide

/**
 * The position of a group in three small squares: in a column ([isUpright]) or in a row, centered in a square box
 * of the same size either way, so the text next to it does not move when the position changes.
 */
@Composable
internal fun GroupPositionGlyph(
    isUpright: Boolean,
    square: Dp,
    modifier: Modifier = Modifier,
    color: Color = AureoleDS.colors.onSurfaceMedium
) {
    val gap = square * GroupPreviewMetrics.GLYPH_GAP_SHARE
    val shape = RoundedCornerShape(GroupPreviewMetrics.GLYPH_CORNER_PERCENT)
    val squares: @Composable () -> Unit = {
        repeat(GroupPreviewMetrics.GLYPH_SQUARES) {
            Box(modifier = Modifier.size(square).background(color, shape))
        }
    }
    Box(modifier = modifier.size(groupGlyphBoxSide(square)), contentAlignment = Alignment.Center) {
        if (isUpright) {
            Column(verticalArrangement = Arrangement.spacedBy(gap)) { squares() }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) { squares() }
        }
    }
}

/**
 * The badge on the corner of the group preview: the saved position (Upright / Lying down) with its figure, since the
 * preview always draws the group lying down above the sheet (and standing up beside it).
 */
@Composable
internal fun GroupPositionBadge(isUpright: Boolean, modifier: Modifier = Modifier) {
    val label = stringResource(
        if (isUpright) R.string.home_container_group_upright else R.string.home_container_group_lying
    )
    Row(
        modifier = modifier
            .height(AureoleDS.dimens.large)
            .background(AureoleDS.colors.surfaceVariant, RoundedCornerShape(AureoleDS.dimens.radiusFull))
            .padding(start = AureoleDS.dimens.xSmall, end = AureoleDS.dimens.smallCompact)
            .clearAndSetSemantics { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        GroupPositionGlyph(isUpright = isUpright, square = GroupPreviewMetrics.BadgeSquare)
        AureoleText(
            text = label,
            color = AureoleDS.colors.onSurfaceHigh,
            format = AureoleTextFormatParams(style = AureoleDS.typography.smallText)
        )
    }
}

@AureolePreview
@Composable
private fun GroupPositionBadgePreview() {
    AureoleLauncherTheme {
        Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
            GroupPositionBadge(isUpright = true)
            GroupPositionBadge(isUpright = false)
            GroupPositionGlyph(isUpright = true, square = GroupPreviewMetrics.SegmentSquare)
        }
    }
}
