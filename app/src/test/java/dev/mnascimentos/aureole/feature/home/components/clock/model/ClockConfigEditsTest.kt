package dev.mnascimentos.aureole.feature.home.components.clock.model

import dev.mnascimentos.aureole.core.data.model.CLOCK_CARD_THEME_REF
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The clock editor picks: colors clear the old ARGB, a card fill on "None" brings the theme card. */
class ClockConfigEditsTest {

    @Test
    fun `picking a text or card color clears the old ARGB and keeps the ref`() {
        val old = ClockConfig(textColor = ARGB, backgroundColor = ARGB)

        val text = old.withTextColorPicked(RED)
        val card = old.withCardColorPicked(null)

        assertEquals(0, text.textColor)
        assertEquals(RED.toJson(), text.textColorRef)
        assertEquals(0, card.backgroundColor)
        assertNull(card.backgroundColorRef)
    }

    @Test
    fun `a card fill on a clock without a card gives it the theme card`() {
        val noCard = ClockConfig(backgroundColorRef = null).withCardFillPicked(FILL)
        val withCard = ClockConfig(backgroundColorRef = RED.toJson()).withCardFillPicked(FILL)

        assertEquals(FILL, noCard.cardFill)
        assertEquals(CLOCK_CARD_THEME_REF.toJson(), noCard.backgroundColorRef)
        assertEquals(RED.toJson(), withCard.backgroundColorRef)
    }

    @Test
    fun `font picks set the font and the bold`() {
        assertEquals(FONT, ClockConfig().withFontFamilyPicked(FONT).fontFamily)
        assertEquals(true, ClockConfig().withFontBoldPicked(true).isFontBold)
    }

    private companion object {
        const val ARGB = 0x11223344
        const val FILL = "glass"
        const val FONT = "Montserrat"
        val RED = ThemeColorRef.Fixed(0xFFFF0000.toInt())
    }
}
