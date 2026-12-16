package dev.mnascimentos.aureole.feature.home.components.appsdrawer.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppsListScrubTest {

    private val sections = mapOf('G' to 0, 'H' to 3, 'I' to 10)

    @Test
    fun `with no finger on the alphabet every entry shows`() {
        assertTrue(isShownWhileScrubbing(firstLetter = 'G', scrubLetter = null))
        assertTrue(isShownWhileScrubbing(firstLetter = 'H', scrubLetter = null))
        assertTrue(isShownWhileScrubbing(firstLetter = null, scrubLetter = null))
    }

    @Test
    fun `while a letter is selected only its apps show`() {
        assertTrue(isShownWhileScrubbing(firstLetter = 'H', scrubLetter = 'H'))
        assertFalse(isShownWhileScrubbing(firstLetter = 'G', scrubLetter = 'H'))
        assertFalse(isShownWhileScrubbing(firstLetter = 'I', scrubLetter = 'H'))
    }

    @Test
    fun `while a letter is selected the entry of no letter is hidden`() {
        assertFalse(isShownWhileScrubbing(firstLetter = null, scrubLetter = 'H'))
    }

    @Test
    fun `a selected letter with apps becomes the letter of the list`() {
        assertEquals('H', scrubLetterFor(selected = 'H', current = null, letterIndexMap = sections))
        assertEquals('I', scrubLetterFor(selected = 'I', current = 'H', letterIndexMap = sections))
    }

    @Test
    fun `a selected letter without apps keeps the letter the list already shows`() {
        assertEquals('H', scrubLetterFor(selected = 'Q', current = 'H', letterIndexMap = sections))
    }

    @Test
    fun `a first letter without apps leaves the list with every app`() {
        assertNull(scrubLetterFor(selected = 'Q', current = null, letterIndexMap = sections))
        assertNull(scrubLetterFor(selected = 'H', current = null, letterIndexMap = emptyMap()))
    }
}
