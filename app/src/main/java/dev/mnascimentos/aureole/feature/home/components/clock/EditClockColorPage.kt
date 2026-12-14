package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.colorpage.ColorPageGrid
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageGridParams
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.controls.model.SegmentStyle
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockCardFillOption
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
 * the page open and reports the color through [onPick] (null: "None" or the text "Theme"). The card page starts with
 * "Card background", glass or solid ([onFillChange], D-46); it is not there where the device cannot blur.
 */
@Composable
internal fun EditClockColorPage(
    uiState: MainUiState,
    role: ComponentColorRole,
    onFillChange: (String) -> Unit = {},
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
        modifier = Modifier.padding(horizontal = AureoleDS.dimens.small),
        header = if (role == ComponentColorRole.CARD && uiState.isHazeSupported) {
            { EditClockCardFill(uiState = uiState, onFillChange = onFillChange) }
        } else {
            null
        }
    )
}

/** "Card background": glass or solid, with none marked while the clock has no card; a pick then gives it one. */
@Composable
private fun EditClockCardFill(uiState: MainUiState, onFillChange: (String) -> Unit) {
    Column {
        EditClockSectionHeader(title = stringResource(R.string.home_clock_card_fill))
        AureoleSegmentedControl(
            options = ClockCardFillOption.entries.map { stringResource(it.labelRes) },
            selectedIndex = ClockCardFillOption.indexFor(uiState),
            onSelect = { onFillChange(ClockCardFillOption.entries[it].fill.key) },
            // A choice of one value, read as "selected, 1 of 2", as "Alignment".
            style = SegmentStyle(role = Role.RadioButton)
        )
    }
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
