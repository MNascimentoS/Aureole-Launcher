package dev.mnascimentos.aureole.feature.home.components.containers

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.colorpage.AureoleColorRow
import dev.mnascimentos.aureole.composable.colorpage.ColorPageGrid
import dev.mnascimentos.aureole.composable.colorpage.colorPageTileName
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageFill
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageFills
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageGridParams
import dev.mnascimentos.aureole.composable.colorpage.model.cardColorTiles
import dev.mnascimentos.aureole.composable.colorpage.model.glassStripOf
import dev.mnascimentos.aureole.composable.colorpage.model.selectedCardColorTile
import dev.mnascimentos.aureole.composable.colorpage.model.toCardColorRef
import dev.mnascimentos.aureole.composable.menu.AureoleSwitchRow
import dev.mnascimentos.aureole.composable.menu.model.SwitchRowParams
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.data.model.ClockCardFill
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupColorTarget

/**
 * The Appearance tab (RF-E1, RF-E4, RF-E5): the color row of the group, no section label, opening its color page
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
    // How a closed folder looks is not asked here: the group keeps what it has.
    AureoleSwitchRow(
        SwitchRowParams(
            title = stringResource(R.string.home_container_group_show_names),
            checked = state.showFolderLabels,
            onCheckedChange = { state.showFolderLabels = it }
        ),
        modifier = Modifier.padding(top = AureoleDS.dimens.large)
    )
}

/**
 * The color page of [target], in the sheet in place of the tabs (RF-E2, D-04): the card page of the clock
 * (clock-round-10-2 RF-13, RF-14). Its first line, under the title of the page as a label, is "None", Glass and
 * Solid ([groupFills]; "None" alone where the device cannot blur); then the palettes: "Theme", "Current" when the
 * saved color is in no palette, and the others. A tap reports the color through [onPick] (null: "None").
 */
@Composable
internal fun GroupColorPage(state: EditContainerState, target: GroupColorTarget, onPick: (ThemeColorRef?) -> Unit) {
    val isDarkTheme = isSystemInDarkTheme()
    val uiState = LocalHomeUiState.current
    val saved = state.colorOf(target)
    val tiles = remember(saved, target, isDarkTheme) { cardColorTiles(saved, target.themeRef, isDarkTheme) }
    val fills = if (uiState.isHazeSupported) groupFills(state, target, uiState.isHazeEnabled) else null
    ColorPageGrid(
        params = ColorPageGridParams(
            label = stringResource(target.colorLabelRes),
            role = ComponentColorRole.CARD,
            tiles = tiles,
            hasNone = true,
            markedKey = selectedCardColorTile(saved, target.themeRef, isDarkTheme).key,
            themeColor = target.themeRef.resolve(AureoleDS.colors),
            onSelect = { tile -> onPick(tile.toCardColorRef(target.themeRef)) }
        ),
        modifier = if (fills == null) Modifier.padding(top = AureoleDS.dimens.small) else Modifier,
        fills = fills
    )
}

/** Glass and solid, in the color [target] has or, with none, in the one a tap gives it: the theme's. */
@Composable
@ReadOnlyComposable
private fun groupFills(state: EditContainerState, target: GroupColorTarget, isLauncherGlass: Boolean): ColorPageFills {
    val color = (state.colorOf(target) ?: target.themeRef).resolve(AureoleDS.colors)
    val marked = state.fillOf(target, isLauncherGlass)
    return ColorPageFills(
        label = stringResource(target.titleRes),
        options = listOf(ClockCardFill.GLASS, ClockCardFill.SOLID).map { fill ->
            val isGlass = fill == ClockCardFill.GLASS
            ColorPageFill(
                name = stringResource(
                    if (isGlass) R.string.home_clock_card_fill_glass else R.string.home_clock_card_fill_solid
                ),
                strip = if (isGlass) glassStripOf(color) else listOf(color),
                isSelected = fill == marked,
                onSelect = { state.pickFill(target, fill) }
            )
        }
    )
}

/**
 * What [target] is made of now, [ClockCardFill.GLASS] or [ClockCardFill.SOLID]; null with no background. A group
 * background that was never picked follows the glass of the launcher ([isLauncherGlass]).
 */
internal fun EditContainerState.fillOf(target: GroupColorTarget, isLauncherGlass: Boolean): ClockCardFill? {
    if (colorOf(target) == null) return null
    val saved = when (target) {
        GroupColorTarget.BACKGROUND -> backgroundFill
        GroupColorTarget.ITEM -> itemFill
    }
    return if (saved.isGlass(isLauncherGlass)) ClockCardFill.GLASS else ClockCardFill.SOLID
}

/** Saves [fill] for [target]; with no background it gets the theme's, as a card of the clock does. */
internal fun EditContainerState.pickFill(target: GroupColorTarget, fill: ClockCardFill) {
    when (target) {
        GroupColorTarget.BACKGROUND -> backgroundFill = fill
        GroupColorTarget.ITEM -> itemFill = fill
    }
    if (colorOf(target) == null) setColor(target, target.themeRef)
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
