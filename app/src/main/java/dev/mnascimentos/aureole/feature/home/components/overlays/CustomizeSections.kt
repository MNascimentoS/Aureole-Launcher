package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.menu.AureoleMenuSectionLabel
import dev.mnascimentos.aureole.composable.mirror.LeftHandMirror
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronLeft
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronRight
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.cascadeIn
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CUSTOMIZE_ADD_COLUMNS
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddGroup
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAdjustItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMotionSpec

/**
 * "Adjust" and the four rows of the Customize sheet, one per line (RF-01, RF-07, print 32). Mirrored in the
 * left-handed mode: the icon goes to the right and the chevron to the left (RF-08). They come in as a cascade, unless
 * the sheet opens from the waves of the hold (D-36).
 */
@Composable
internal fun CustomizeRowsSection(
    onRow: (CustomizeAdjustItem) -> Unit,
    isLeftHanded: Boolean,
    modifier: Modifier = Modifier,
    cascades: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AureoleMenuSectionLabel(text = stringResource(R.string.home_customize_section_adjust))
        LeftHandMirror(isLeftHanded) {
            Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
                CustomizeAdjustItem.entries.forEachIndexed { index, item ->
                    CustomizeRow(
                        item = item,
                        isLeftHanded = isLeftHanded,
                        onClick = { onRow(item) },
                        modifier = if (cascades) {
                            Modifier.cascadeIn(index, CustomizeMotionSpec.ROWS_CASCADE_DELAY_MS)
                        } else {
                            Modifier
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
    }
}

@Composable
private fun CustomizeRow(
    item: CustomizeAdjustItem,
    isLeftHanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CustomizeMetrics.ROW_MIN_HEIGHT)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
            .background(AureoleDS.colors.surfaceVariant.copy(alpha = CustomizeMetrics.CARD_ALPHA))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(AureoleDS.dimens.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CustomizeIconBox(isSelected = false) { tint ->
            CustomizeItemIcon(item = item, modifier = Modifier.size(AureoleDS.dimens.iconLarge), tint = tint)
        }
        Spacer(modifier = Modifier.width(AureoleDS.dimens.small))
        Column(modifier = Modifier.weight(1f)) {
            AureoleText(
                text = stringResource(item.labelRes),
                color = AureoleDS.colors.onSurfaceHigh,
                format = AureoleTextFormatParams(style = AureoleDS.typography.titleMedium, maxLines = 1)
            )
            AureoleText(
                text = stringResource(item.descriptionRes),
                color = AureoleDS.colors.onSurfaceMedium,
                format = AureoleTextFormatParams(
                    style = AureoleDS.typography.smallText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            )
        }
        val chevron = Modifier.size(AureoleDS.dimens.iconMedium)
        // The row is mirrored as a whole: the chevron points to where it sits, the outer edge.
        if (isLeftHanded) {
            AureoleDS.icons.ChevronLeft(modifier = chevron, tint = AureoleDS.colors.onSurfaceMedium)
        } else {
            AureoleDS.icons.ChevronRight(modifier = chevron, tint = AureoleDS.colors.onSurfaceMedium)
        }
    }
}

/** The 40 dp square of a row or card icon; [isSelected] fills it with the primary color (print 21, D-24). */
@Composable
internal fun CustomizeIconBox(isSelected: Boolean, icon: @Composable (tint: Color) -> Unit) {
    Box(
        modifier = Modifier
            .size(AureoleDS.dimens.iconHuge)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusSmall))
            .background(if (isSelected) AureoleDS.colors.onSurfaceHigh else AureoleDS.colors.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        icon(if (isSelected) AureoleDS.colors.background else AureoleDS.colors.onSurfaceHigh)
    }
}

/**
 * The grid of the "Add widgets" screen: each group under its sublabel, two columns, `medium` more before the second
 * group (RF-03, print 31). [selected] is the card whose action sheet is open. Mirrored in the left-handed mode.
 * The cards come in as a cascade, and a tapped card tells [onItemBounds] where it is, in the root, before [onItem].
 */
@Composable
internal fun CustomizeAddGrid(
    onItem: (CustomizeAddItem) -> Unit,
    isLeftHanded: Boolean,
    modifier: Modifier = Modifier,
    selected: CustomizeAddItem? = null,
    onItemBounds: (Rect) -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        CustomizeAddGroup.entries.forEachIndexed { index, group ->
            if (index > 0) Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
            AureoleMenuSectionLabel(text = stringResource(group.labelRes))
            LeftHandMirror(isLeftHanded) {
                Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
                    CustomizeAddItem.rowsOf(group).forEach { row ->
                        AddCardRow(row = row, selected = selected, onItem = onItem, onItemBounds = onItemBounds)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCardRow(
    row: List<CustomizeAddItem>,
    selected: CustomizeAddItem?,
    onItem: (CustomizeAddItem) -> Unit,
    onItemBounds: (Rect) -> Unit
) {
    Row(
        modifier = Modifier.height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        row.forEach { item ->
            AddCard(
                item = item,
                isSelected = item == selected,
                onClick = { onItem(item) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .cascadeIn(item.ordinal, CustomizeMotionSpec.GRID_CASCADE_DELAY_MS),
                onBounds = onItemBounds
            )
        }
        repeat(CUSTOMIZE_ADD_COLUMNS - row.size) { Spacer(modifier = Modifier.weight(1f)) }
    }
}

@Composable
private fun AddCard(
    item: CustomizeAddItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBounds: (Rect) -> Unit = {}
) {
    var bounds by remember { mutableStateOf<Rect?>(null) }
    val shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium)
    val border = if (isSelected) {
        Modifier.border(CustomizeMetrics.SELECTED_BORDER, AureoleDS.colors.onSurfaceHigh, shape)
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .heightIn(min = CustomizeMetrics.CARD_MIN_HEIGHT)
            .onGloballyPositioned { bounds = it.boundsInRoot() }
            .clip(shape)
            .background(AureoleDS.colors.surfaceVariant.copy(alpha = CustomizeMetrics.CARD_ALPHA))
            .then(border)
            .clickable(role = Role.Button) {
                bounds?.let(onBounds)
                onClick()
            }
            .padding(AureoleDS.dimens.small)
    ) {
        CustomizeIconBox(isSelected = isSelected) { tint ->
            CustomizeItemIcon(item = item, modifier = Modifier.size(AureoleDS.dimens.iconLarge), tint = tint)
        }
        Spacer(modifier = Modifier.height(AureoleDS.dimens.small))
        AureoleText(
            text = stringResource(item.labelRes),
            color = AureoleDS.colors.onSurfaceHigh,
            format = AureoleTextFormatParams(style = AureoleDS.typography.titleMedium)
        )
        AureoleText(
            text = stringResource(item.descriptionRes),
            color = AureoleDS.colors.onSurfaceMedium,
            modifier = Modifier.padding(top = AureoleDS.dimens.minimal),
            format = AureoleTextFormatParams(style = AureoleDS.typography.smallText, maxLines = 2)
        )
    }
}

@AureolePreview
@Composable
private fun CustomizeSectionsPreview() {
    AureoleLauncherTheme {
        Column(modifier = Modifier.background(AureoleDS.colors.surface).padding(AureoleDS.dimens.medium)) {
            CustomizeRowsSection(onRow = {}, isLeftHanded = false)
            CustomizeAddGrid(onItem = {}, isLeftHanded = false, selected = CustomizeAddItem.CLOCK)
        }
    }
}
