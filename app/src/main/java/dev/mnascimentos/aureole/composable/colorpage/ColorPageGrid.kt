package dev.mnascimentos.aureole.composable.colorpage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageFills
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageGridParams
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageMetrics
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageTile
import dev.mnascimentos.aureole.composable.sheets.ComponentColorChip
import dev.mnascimentos.aureole.composable.sheets.ThemePickerGrid
import dev.mnascimentos.aureole.composable.sheets.ThemePickerGridLabel
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorEntry
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.composable.sheets.model.ThemePickerGridParams
import dev.mnascimentos.aureole.composable.sheets.model.componentColorEntries
import dev.mnascimentos.aureole.core.designsystem.components.AureoleDivider
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

private const val FILLS_KEY_LABEL = "color_page_fills_label"
private const val FILL_KEY = "color_page_fill_"
private const val NONE_KEY_DIVIDER = "color_page_none_divider"
private const val NONE_KEY_LABEL = "color_page_none_label"

/**
 * The grid of a color page (clock-round-10-2 RF-13, RF-14): every tile is the tile of the loose color picker
 * ([ComponentColorChip]), so a palette has the same background, name and place on every page. With "None"
 * ([ColorPageGridParams.hasNone]) the page reads: "None" alone on its line, a divider, the section label, then the
 * grid, all scrolling together so nothing takes fixed room in landscape (D-18 B); without it the label stays fixed
 * above the grid, as in every picker. With [fills] (what the card is made of, D-52) their label goes first and their
 * tiles sit on the line of "None".
 */
@Composable
fun ColorPageGrid(
    params: ColorPageGridParams,
    modifier: Modifier = Modifier,
    fills: ColorPageFills? = null
) {
    ThemePickerGrid(
        params = ThemePickerGridParams(
            label = params.label,
            columns = ColorPageMetrics.COLUMNS,
            showsLabel = !params.hasNone
        ),
        modifier = modifier
    ) {
        if (params.hasNone) {
            if (fills != null) {
                item(key = FILLS_KEY_LABEL, span = { GridItemSpan(maxLineSpan) }, contentType = "label") {
                    ThemePickerGridLabel(text = fills.label)
                }
            }
            item(key = ColorPageTile.None.key, contentType = "color_none") {
                NoneColorTile(
                    name = colorPageTileName(ColorPageTile.None),
                    isSelected = params.markedKey == ColorPageTile.None.key,
                    onSelect = { params.onSelect(ColorPageTile.None) }
                )
            }
            if (fills != null) {
                items(
                    items = fills.options,
                    key = { FILL_KEY + it.name },
                    contentType = { "color_fill" }
                ) { fill -> ColorPageFillTile(fill) }
            }
            item(key = NONE_KEY_DIVIDER, span = { GridItemSpan(maxLineSpan) }, contentType = "divider") {
                AureoleDivider()
            }
            item(key = NONE_KEY_LABEL, span = { GridItemSpan(maxLineSpan) }, contentType = "label") {
                ThemePickerGridLabel(text = params.label)
            }
        }
        items(items = params.tiles, key = { it.key }, contentType = { "color_chip" }) { tile ->
            ComponentColorChip(
                entry = tile.entry,
                role = params.role,
                themeColor = params.themeColor,
                isSelected = params.markedKey == tile.key,
                onSelect = { params.onSelect(tile) }
            )
        }
    }
}

@AureolePreview
@Composable
private fun ColorPageGridPreview() {
    AureoleLauncherTheme {
        Column {
            ColorPageGrid(
                params = ColorPageGridParams(
                    label = "Card color",
                    role = ComponentColorRole.CARD,
                    tiles = componentColorEntries(null, ComponentColorRole.CARD, isDarkTheme = true)
                        .map { ColorPageTile.Entry(it) },
                    hasNone = true,
                    markedKey = ComponentColorEntry.Theme.key,
                    themeColor = AureoleDS.colors.surfaceVariant,
                    onSelect = {}
                )
            )
        }
    }
}
