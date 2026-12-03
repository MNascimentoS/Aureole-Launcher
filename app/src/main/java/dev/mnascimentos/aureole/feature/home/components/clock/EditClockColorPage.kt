package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.composable.colorpage.ColorPageGrid
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageGridParams
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockColorLabelRes
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockColorRefFor
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockColorTiles
import dev.mnascimentos.aureole.feature.home.components.clock.model.selectedClockColorTile
import dev.mnascimentos.aureole.feature.home.components.clock.model.toClockColorRef
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * The color page of the clock editor, shown in the sheet itself in place of the tabs (RF-E4, D-02). Every tile is the
 * tile of the loose color picker (clock-round-10-2 RF-13, D-17 A): the background and the name of its palette, the
 * strip in the color it saves. The card page has "None" on its own line above the grid (RF-14, D-18 B); the grid starts
 * with "Theme", "Current" when the saved color is in no palette, then the palettes, as on the text page. A tap keeps
 * the page open and reports the color through [onPick] (null: "None" or the text "Theme").
 */
@Composable
internal fun EditClockColorPage(
    uiState: MainUiState,
    role: ComponentColorRole,
    onPick: (ThemeColorRef?) -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val saved = clockColorRefFor(uiState, role)
    val tiles = remember(saved, role, isDarkTheme) { clockColorTiles(saved, role, isDarkTheme) }
    ColorPageGrid(
        params = ColorPageGridParams(
            label = stringResource(clockColorLabelRes(role)),
            role = role,
            tiles = tiles,
            hasNone = role == ComponentColorRole.CARD,
            markedKey = selectedClockColorTile(saved, role, isDarkTheme).key,
            themeColor = clockDefaultColor(role),
            onSelect = { tile -> onPick(tile.toClockColorRef(role)) }
        ),
        modifier = Modifier.padding(horizontal = AureoleDS.dimens.small)
    )
}

@AureolePreview
@Composable
private fun EditClockColorPagePreview() {
    AureoleLauncherTheme {
        Box(modifier = Modifier.background(AureoleDS.colors.surface)) {
            EditClockColorPage(uiState = MainUiState(), role = ComponentColorRole.CARD, onPick = {})
        }
    }
}
