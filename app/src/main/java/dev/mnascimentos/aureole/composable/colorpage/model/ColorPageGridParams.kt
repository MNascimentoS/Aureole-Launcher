package dev.mnascimentos.aureole.composable.colorpage.model

import androidx.compose.ui.graphics.Color
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole

/**
 * One color page of a component's sheet (the clock's text and card, the group's two colors).
 *
 * @property label Section label of the grid ("CLOCK CARD COLOR").
 * @property role Which tone of each palette the page saves (text: `onSurfaceMedium`; card and backgrounds:
 * `surfaceVariant`); the strip of each tile shows it.
 * @property tiles "Theme", "Current" when there is one, then the palettes, in the order of `allPalettes`.
 * @property hasNone Whether the page offers "None" (a card that can be off), on its own line above the grid.
 * @property markedKey Key of the marked tile ("None" or one of [tiles]): one mark at a time.
 * @property themeColor The component's theme color, the strip of "Theme".
 * @property onSelect Called with the picked tile; the page stays open.
 */
data class ColorPageGridParams(
    val label: String,
    val role: ComponentColorRole,
    val tiles: List<ColorPageTile.Entry>,
    val hasNone: Boolean,
    val markedKey: String,
    val themeColor: Color,
    val onSelect: (ColorPageTile) -> Unit
)
