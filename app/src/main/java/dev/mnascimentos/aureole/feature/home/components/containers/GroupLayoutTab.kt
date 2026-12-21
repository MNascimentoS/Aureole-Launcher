package dev.mnascimentos.aureole.feature.home.components.containers

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.controls.AureoleIconSegmentedControl
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.controls.SegmentedOption
import dev.mnascimentos.aureole.composable.controls.model.SegmentStyle
import dev.mnascimentos.aureole.composable.menu.AureoleSwitchRow
import dev.mnascimentos.aureole.composable.menu.model.SwitchRowParams
import dev.mnascimentos.aureole.composable.tips.TipPulse
import dev.mnascimentos.aureole.core.data.model.ContainerItemSpacing
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupAlignment
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupPreviewMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.model.alignmentIndexOf
import dev.mnascimentos.aureole.feature.home.components.containers.model.alignmentLabelRes
import dev.mnascimentos.aureole.feature.home.components.containers.model.isLyingDown
import dev.mnascimentos.aureole.feature.home.components.containers.model.orientationOf

/**
 * The Layout tab: POSITION (standing on the side or lying down, as a dock), ALIGNMENT with labels
 * that follow the position, SPACE BETWEEN ITEMS, and "Fill the whole cell". [isPositionPulsing] rings the
 * position segments while tip 3 shows; [onPositionPicked] ends it.
 */
@Composable
internal fun ColumnScope.GroupLayoutTab(
    state: EditContainerState,
    isPositionPulsing: Boolean,
    onPositionPicked: () -> Unit
) {
    val lyingDown = isLyingDown(state.orientation)
    GroupSectionLabel(text = stringResource(R.string.home_container_group_position_label))
    TipPulse(isActive = isPositionPulsing) {
        AureoleIconSegmentedControl(
            options = listOf(true, false).map { groupPositionOption(isUpright = it) },
            selectedIndex = if (lyingDown) 1 else 0,
            onSelect = {
                state.orientation = orientationOf(isLyingDown = it == 1)
                onPositionPicked()
            },
            style = layoutSegmentStyle()
        )
    }
    GroupSectionLabel(text = stringResource(R.string.home_container_group_alignment_label))
    AureoleSegmentedControl(
        options = GroupAlignment.entries.map { stringResource(alignmentLabelRes(it, lyingDown)) },
        selectedIndex = alignmentIndexOf(state.position),
        onSelect = { state.position = GroupAlignment.entries[it].position },
        style = layoutSegmentStyle()
    )
    GroupSectionLabel(text = stringResource(R.string.home_container_group_spacing_label))
    AureoleSegmentedControl(
        options = listOf(
            stringResource(R.string.home_container_group_spacing_tight),
            stringResource(R.string.home_container_group_spacing_normal),
            stringResource(R.string.home_container_group_spacing_wide)
        ),
        selectedIndex = ContainerItemSpacing.entries.indexOf(state.itemSpacing),
        onSelect = { state.itemSpacing = ContainerItemSpacing.entries[it] },
        style = layoutSegmentStyle()
    )
    AureoleSwitchRow(
        SwitchRowParams(
            title = stringResource(R.string.home_container_group_expand_cell),
            checked = state.isExpandCell,
            onCheckedChange = { state.isExpandCell = it }
        ),
        modifier = Modifier.padding(top = AureoleDS.dimens.medium)
    )
}

/** The segments of the Layout tab: a choice of values in a bar as tall as a control. */
@Composable
@ReadOnlyComposable
private fun layoutSegmentStyle() = SegmentStyle(
    itemHeight = AureoleDS.dimens.controlHeight - AureoleDS.dimens.xxSmall * 2,
    role = Role.RadioButton
)

/** A segment of Position: the figure of the position before its name. */
@Composable
private fun groupPositionOption(isUpright: Boolean) = SegmentedOption(
    label = stringResource(
        if (isUpright) R.string.home_container_group_upright else R.string.home_container_group_lying
    ),
    icon = { color ->
        // With the gap of the segment, 8 dp between the figure and the name.
        GroupPositionGlyph(
            isUpright = isUpright,
            square = GroupPreviewMetrics.SegmentSquare,
            modifier = Modifier.padding(end = AureoleDS.dimens.xxSmall),
            color = color
        )
    }
)
