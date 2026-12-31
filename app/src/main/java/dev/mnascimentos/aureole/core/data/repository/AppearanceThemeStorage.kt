package dev.mnascimentos.aureole.core.data.repository

/** The palette, seed color and font the home saves when they are picked ([AppearanceSettings]). */
interface AppearanceThemeStorage {
    /** The name of the palette picked. */
    var selectedThemeName: String

    /** The seed color of the palette picked. */
    var manualSeedColor: Int

    /** The name of the font picked. */
    var selectedFontName: String
}
