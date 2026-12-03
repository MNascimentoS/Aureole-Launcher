package dev.mnascimentos.aureole.composable.sheets.model

import androidx.compose.ui.graphics.Color

/**
 * What a palette chip writes: its [name], and, in the picker's color mode, the one [strip] color it shows. TalkBack
 * reads a palette as "Palette <name>"; a tile that is no palette ("Theme", "Current", [isPalette] off) as its name.
 */
data class PaletteChipLabel(val name: String, val strip: Color? = null, val isPalette: Boolean = true)
