package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.colorpage.ColorPageGrid
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageFill
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageFills
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageGridParams
import dev.mnascimentos.aureole.composable.colorpage.model.glassStripOf
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockCardFillOption
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockColorLabelRes
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockColorRefFor
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockColorTiles
import dev.mnascimentos.aureole.feature.home.components.clock.model.selectedClockColorTile
import dev.mnascimentos.aureole.feature.home.components.clock.model.toClockColorRef
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState

/**
 * The color page of the clock editor, shown in the sheet itself in place of the tabs. Every tile is the
 * tile of the loose color picker: the background and the name of its palette, the
 * strip in the color it saves. The card page has "None" on a line above the grid; the grid starts
 * with "Theme", "Current" when the saved color is in no palette, then the palettes, as on the text page. A tap keeps
 * the page open and reports the color through [onPick] (null: "None" or the text "Theme"). On the card page the line
 * of "None" is "Card background": None, Glass and Solid ([onFillChange]); "None" is alone there where the device
 * cannot blur.
 */
@Composable
internal fun EditClockColorPage(
    appearance: AppearanceUiState,
    clockState: ClockUiState,
    role: ComponentColorRole,
    onFillChange: (String) -> Unit = {},
    onPick: (ThemeColorRef?) -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val saved = clockColorRefFor(clockState, role)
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
        fills = if (role == ComponentColorRole.CARD && appearance.isHazeSupported) {
            clockCardFills(appearance = appearance, clockState = clockState, onFillChange = onFillChange)
        } else {
            null
        }
    )
}

/** Glass and solid, in the color the card has or, with no card, in the one a tap gives it: the theme's. */
@Composable
@ReadOnlyComposable
private fun clockCardFills(
    appearance: AppearanceUiState,
    clockState: ClockUiState,
    onFillChange: (String) -> Unit
): ColorPageFills {
    val role = ComponentColorRole.CARD
    val color = clockColorRefFor(clockState, role)?.resolve(AureoleDS.colors) ?: clockDefaultColor(role)
    val marked = ClockCardFillOption.markedFor(clockState, appearance.isHazeEnabled)
    return ColorPageFills(
        label = stringResource(R.string.home_clock_card_fill),
        options = ClockCardFillOption.entries.map { option ->
            ColorPageFill(
                name = stringResource(option.labelRes),
                strip = if (option == ClockCardFillOption.GLASS) glassStripOf(color) else listOf(color),
                isSelected = option == marked,
                onSelect = { onFillChange(option.fill.key) }
            )
        }
    )
}

@AureolePreview
@Composable
private fun EditClockColorPagePreview() {
    AureoleLauncherTheme {
        Box(modifier = Modifier.background(AureoleDS.colors.surface)) {
            EditClockColorPage(
                appearance = AppearanceUiState(),
                clockState = ClockUiState(),
                role = ComponentColorRole.CARD,
                onPick = {}
            )
        }
    }
}
