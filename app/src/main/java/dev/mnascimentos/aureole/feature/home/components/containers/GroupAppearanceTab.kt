package dev.mnascimentos.aureole.feature.home.components.containers

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.colorpage.AureoleColorRow
import dev.mnascimentos.aureole.composable.colorpage.ColorPageGrid
import dev.mnascimentos.aureole.composable.colorpage.colorPageTileName
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageGridParams
import dev.mnascimentos.aureole.composable.colorpage.model.cardColorTiles
import dev.mnascimentos.aureole.composable.colorpage.model.selectedCardColorTile
import dev.mnascimentos.aureole.composable.colorpage.model.toCardColorRef
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.controls.model.SegmentStyle
import dev.mnascimentos.aureole.composable.menu.AureoleSwitchRow
import dev.mnascimentos.aureole.composable.menu.model.SwitchRowParams
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupColorTarget

/**
 * The Appearance tab (RF-E1, RF-E4, RF-E5): the two color rows, no section label, each opening its color page
 * ([onOpenColor]); FOLDERS IN THE GROUP (app preview or folder icon, D-06); and "Show names" (D-15).
 */
@Composable
internal fun ColumnScope.GroupAppearanceTab(state: EditContainerState, onOpenColor: (GroupColorTarget) -> Unit) {
    GroupColorTarget.entries.forEach { target ->
        val saved = state.colorOf(target)
        AureoleColorRow(
            title = stringResource(target.titleRes),
            value = colorPageTileName(selectedCardColorTile(saved, target.themeRef, isSystemInDarkTheme())),
            color = saved?.resolve(AureoleDS.colors),
            onClick = { onOpenColor(target) }
        )
    }
    GroupSectionLabel(
        text = stringResource(R.string.home_container_group_folders_label),
        modifier = Modifier.padding(top = AureoleDS.dimens.large)
    )
    GroupHelpText(text = stringResource(R.string.home_container_group_folders_help))
    AureoleSegmentedControl(
        options = listOf(
            stringResource(R.string.home_container_group_folders_preview),
            stringResource(R.string.home_container_group_folders_icon)
        ),
        selectedIndex = if (state.isGridFolderEnabled) 0 else 1,
        onSelect = { state.isGridFolderEnabled = it == 0 },
        style = SegmentStyle(role = Role.RadioButton)
    )
    AureoleSwitchRow(
        SwitchRowParams(
            title = stringResource(R.string.home_container_group_show_names),
            checked = state.showFolderLabels,
            onCheckedChange = { state.showFolderLabels = it }
        ),
        modifier = Modifier.padding(top = AureoleDS.dimens.xSmall)
    )
}

/**
 * The color page of [target], in the sheet in place of the tabs (RF-E2, D-04), with the tiles of the clock's pages
 * (clock-round-10-2 RF-13, RF-14): "None" on its own line above the grid, then "Theme", "Current" when the saved
 * color is in no palette, and the palettes. A tap reports the color through [onPick] (null: "None").
 */
@Composable
internal fun GroupColorPage(state: EditContainerState, target: GroupColorTarget, onPick: (ThemeColorRef?) -> Unit) {
    val isDarkTheme = isSystemInDarkTheme()
    val saved = state.colorOf(target)
    val tiles = remember(saved, target, isDarkTheme) { cardColorTiles(saved, target.themeRef, isDarkTheme) }
    ColorPageGrid(
        params = ColorPageGridParams(
            label = stringResource(target.titleRes),
            role = ComponentColorRole.CARD,
            tiles = tiles,
            hasNone = true,
            markedKey = selectedCardColorTile(saved, target.themeRef, isDarkTheme).key,
            themeColor = target.themeRef.resolve(AureoleDS.colors),
            onSelect = { tile -> onPick(tile.toCardColorRef(target.themeRef)) }
        )
    )
}

/** The saved color of [target]; null is "None". */
internal fun EditContainerState.colorOf(target: GroupColorTarget): ThemeColorRef? = when (target) {
    GroupColorTarget.BACKGROUND -> backgroundColorRef
    GroupColorTarget.ITEM -> itemColorRef
}

/** Saves [ref] as the color of [target]. */
internal fun EditContainerState.setColor(target: GroupColorTarget, ref: ThemeColorRef?) {
    when (target) {
        GroupColorTarget.BACKGROUND -> backgroundColorRef = ref
        GroupColorTarget.ITEM -> itemColorRef = ref
    }
}
