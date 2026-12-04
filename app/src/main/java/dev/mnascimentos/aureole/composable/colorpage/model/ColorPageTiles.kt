package dev.mnascimentos.aureole.composable.colorpage.model

import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorEntry
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.composable.sheets.model.componentColorEntries
import dev.mnascimentos.aureole.composable.sheets.model.selectedColorEntry
import dev.mnascimentos.aureole.composable.sheets.model.toColorRef
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.palette.ThemePalette
import dev.mnascimentos.aureole.core.designsystem.palette.allPalettes

/**
 * One tile of a color page shown inside a component's sheet (the clock, the app & folder group): "None" (a card
 * that can be switched off) or a tile of the palette picker in color mode.
 */
sealed interface ColorPageTile {
    /** Stable key of the tile in the grid. */
    val key: String

    /** No card at all; saved as a null color. */
    data object None : ColorPageTile {
        override val key: String = "color_none"
    }

    /** "Theme", "Current" or a palette, as the palette picker in color mode has them. */
    data class Entry(val entry: ComponentColorEntry) : ColorPageTile {
        override val key: String get() = entry.key
    }
}

/**
 * The tile that stands for the [saved] color of a card whose theme color is saved as [themeRef]: null is "None",
 * [themeRef] is "Theme", else the palette that has it, or "Current".
 */
fun selectedCardColorTile(
    saved: ThemeColorRef?,
    themeRef: ThemeColorRef,
    isDarkTheme: Boolean,
    palettes: List<ThemePalette> = allPalettes
): ColorPageTile = when (saved) {
    null -> ColorPageTile.None
    themeRef -> ColorPageTile.Entry(ComponentColorEntry.Theme)
    else -> ColorPageTile.Entry(selectedColorEntry(saved, ComponentColorRole.CARD, isDarkTheme, palettes))
}

/**
 * Tiles of the grid of a card's color page, in order: "Theme" ([themeRef]), "Current" when the saved color is in no
 * palette, and every palette, as on the text page, so a palette keeps its place (clock-round-10-2 RF-14). "None" is
 * not in the grid: the page draws it on its own line above it (D-18 B).
 */
fun cardColorTiles(
    saved: ThemeColorRef?,
    themeRef: ThemeColorRef,
    isDarkTheme: Boolean,
    palettes: List<ThemePalette> = allPalettes
): List<ColorPageTile.Entry> {
    // The theme card is "Theme", not a "Current" color.
    val shownAsSaved = saved.takeUnless { it == themeRef }
    return componentColorEntries(shownAsSaved, ComponentColorRole.CARD, isDarkTheme, palettes)
        .map { ColorPageTile.Entry(it) }
}

/** What picking this tile saves for a card whose theme color is [themeRef]: null for "None", [themeRef] for "Theme". */
fun ColorPageTile.toCardColorRef(themeRef: ThemeColorRef): ThemeColorRef? = when (this) {
    ColorPageTile.None -> null
    is ColorPageTile.Entry -> when (entry) {
        ComponentColorEntry.Theme -> themeRef
        else -> entry.toColorRef(ComponentColorRole.CARD)
    }
}

/** Test tag of the dot of an `AureoleColorRow` (its size is checked in tests). */
const val COLOR_ROW_DOT_TAG = "color_row_dot"

/** Fixed values of the color pages that are not design system tokens. */
object ColorPageMetrics {
    /** Length of each dash (and gap) of the "None" dot, as a share of the dot size. */
    const val NONE_DOT_DASH_FRACTION = 0.12f

    /** Columns of a color page, as in the palette picker in color mode. */
    const val COLUMNS = 3
}
