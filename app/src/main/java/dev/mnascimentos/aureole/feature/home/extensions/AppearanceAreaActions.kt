package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The palette and font actions of the home, passed on to the appearance area (`AppearanceAreaLogic`).

/** Saves a palette and offers an "Undo" that brings back the previous palette and seed color. */
fun HomeViewModel.changePalette(themeName: String) = appearance.changePalette(themeName)

/** Saves a font and offers an "Undo" that brings back the previous one. */
fun HomeViewModel.changeFont(fontName: String) = appearance.changeFont(fontName)
