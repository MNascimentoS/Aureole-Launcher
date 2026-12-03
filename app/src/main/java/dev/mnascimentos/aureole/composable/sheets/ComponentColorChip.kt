package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorEntry
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.composable.sheets.model.PaletteChipLabel
import dev.mnascimentos.aureole.composable.sheets.model.colorIn
import dev.mnascimentos.aureole.core.designsystem.palette.ThemePalette
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/**
 * The one tile for picking a component color, in the loose color picker and the color pages of the clock and the
 * group (clock-round-10-2 RF-13, D-17 A): a [PaletteChip] with the background and the name of its palette and the
 * strip in the color it saves for [role]. "Theme" ([themeColor]) and "Current" take the background and the text of
 * the current theme, with the strip in their own color.
 */
@Composable
internal fun ComponentColorChip(
    entry: ComponentColorEntry,
    role: ComponentColorRole,
    themeColor: Color,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = ThemePalette(name = stringResource(R.string.theme_color_swatch_default), colors = AureoleDS.colors)
    val (palette, label) = when (entry) {
        ComponentColorEntry.Theme -> theme to PaletteChipLabel(theme.name, themeColor, isPalette = false)
        is ComponentColorEntry.Current -> theme to PaletteChipLabel(
            name = stringResource(R.string.theme_color_option_current),
            strip = entry.ref.resolve(AureoleDS.colors),
            isPalette = false
        )
        is ComponentColorEntry.Palette -> entry.palette to PaletteChipLabel(entry.name, role.colorIn(entry.palette))
    }
    PaletteChip(palette = palette, label = label, isSelected = isSelected, onSelect = onSelect, modifier = modifier)
}

@AureolePreview
@Composable
private fun ComponentColorChipPreview() {
    AureoleLauncherTheme {
        ComponentColorChip(
            entry = ComponentColorEntry.Theme,
            role = ComponentColorRole.TEXT,
            themeColor = AureoleDS.colors.onSurfaceHigh,
            isSelected = true,
            onSelect = {}
        )
    }
}
