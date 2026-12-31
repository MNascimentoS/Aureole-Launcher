package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.repository.AppearanceThemeStorage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.palette.resolveThemeSeedColor
import dev.mnascimentos.aureole.fakes.RecordingUndoOffers
import org.junit.Assert.assertEquals
import org.junit.Test

/** The palette and font picked on the home, on the plain JVM: what they save and what their undo puts back. */
class AppearanceAreaLogicTest {

    private class FakeTheme(
        override var selectedThemeName: String = "Before",
        override var manualSeedColor: Int = 7,
        override var selectedFontName: String = "Old font",
    ) : AppearanceThemeStorage

    private val holder = HomeAreasHolder()
    private val theme = FakeTheme()
    private val undo = RecordingUndoOffers()
    private val logic = AppearanceAreaLogic(holder, theme, undo)

    private val appearance get() = holder.appearanceState.value

    @Test
    fun `a palette picked is saved with its seed color and shown at once`() {
        logic.selectPalette(PALETTE)

        assertEquals(PALETTE, theme.selectedThemeName)
        assertEquals(resolveThemeSeedColor(PALETTE), theme.manualSeedColor)
        assertEquals(PALETTE, appearance.selectedThemeName)
        assertEquals(resolveThemeSeedColor(PALETTE), appearance.manualSeedColor)
    }

    @Test
    fun `undoing a palette change brings back the previous palette and seed color`() {
        holder.updateAppearanceState { it.copy(selectedThemeName = "Before", manualSeedColor = 7) }

        logic.changePalette(PALETTE)
        assertEquals(TextResource.fromResId(R.string.undo_palette_changed), undo.offers.single().first)

        undo.undoLast()
        assertEquals("Before", theme.selectedThemeName)
        assertEquals(7, theme.manualSeedColor)
        assertEquals("Before", appearance.selectedThemeName)
        assertEquals(7, appearance.manualSeedColor)
    }

    @Test
    fun `undoing a font change brings back the previous font`() {
        holder.updateAppearanceState { it.copy(selectedFontName = "Old font") }

        logic.changeFont("New font")
        assertEquals("New font", theme.selectedFontName)
        assertEquals("New font", appearance.selectedFontName)
        assertEquals(TextResource.fromResId(R.string.undo_font_changed), undo.offers.single().first)

        undo.undoLast()
        assertEquals("Old font", theme.selectedFontName)
        assertEquals("Old font", appearance.selectedFontName)
    }

    private companion object {
        const val PALETTE = "Abyss"
    }
}
