package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.repository.AppearanceThemeStorage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.palette.resolveThemeSeedColor

/**
 * The palette and the font picked on the home (the onboarding pickers and the customize sheet). It changes the
 * appearance area of [holder], saves through [theme] and offers its undos through [undo].
 */
class AppearanceAreaLogic(
    private val holder: HomeAreasHolder,
    private val theme: AppearanceThemeStorage,
    private val undo: HomeUndoOffers,
) {
    /** Applies the palette right away so the whole home re-themes behind the picker. */
    fun selectPalette(themeName: String) {
        val seedColor = resolveThemeSeedColor(themeName)
        theme.selectedThemeName = themeName
        theme.manualSeedColor = seedColor
        holder.updateAppearanceState { it.copy(selectedThemeName = themeName, manualSeedColor = seedColor) }
    }

    /** Applies and saves the font [fontName]. */
    fun selectFont(fontName: String) {
        theme.selectedFontName = fontName
        holder.updateAppearanceState { it.copy(selectedFontName = fontName) }
    }

    /** Saves a palette and offers an "Undo" that brings back the previous palette and seed color. */
    fun changePalette(themeName: String) {
        val state = holder.appearanceState.value
        val previousName = state.selectedThemeName
        val previousSeed = state.manualSeedColor
        selectPalette(themeName)
        undo.offerUndo(TextResource.fromResId(R.string.undo_palette_changed)) {
            theme.selectedThemeName = previousName
            theme.manualSeedColor = previousSeed
            holder.updateAppearanceState { it.copy(selectedThemeName = previousName, manualSeedColor = previousSeed) }
        }
    }

    /** Saves a font and offers an "Undo" that brings back the previous one. */
    fun changeFont(fontName: String) {
        val previous = holder.appearanceState.value.selectedFontName
        selectFont(fontName)
        undo.offerUndo(TextResource.fromResId(R.string.undo_font_changed)) { selectFont(previous) }
    }
}
