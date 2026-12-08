package dev.mnascimentos.aureole.feature.home.components.widgets.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** The dots of a group follow its number of widgets at each turn, the user's choice in between (RF-04, D-02 B). */
class WidgetDotsRuleTest {

    @Test
    fun `going from one widget to two turns the dots on, even when the user turned them off`() {
        assertEquals(true, dotsAfterChange(before = 1, after = 2, current = false))
        assertEquals(true, dotsAfterChange(before = 0, after = 2, current = false))
    }

    @Test
    fun `going from two widgets to one turns the dots off, even when the user turned them on`() {
        assertEquals(false, dotsAfterChange(before = 2, after = 1, current = true))
        assertEquals(false, dotsAfterChange(before = 2, after = 0, current = true))
    }

    @Test
    fun `an empty group getting its first widget is born with the dots off, as in the onboarding`() {
        assertEquals(false, dotsAfterChange(before = 0, after = 1, current = true))
    }

    @Test
    fun `changes that cross no turn keep the user's choice`() {
        listOf(true, false).forEach { manual ->
            assertEquals(manual, dotsAfterChange(before = 2, after = 3, current = manual))
            assertEquals(manual, dotsAfterChange(before = 3, after = 2, current = manual))
            assertEquals(manual, dotsAfterChange(before = 2, after = 2, current = manual))
        }
    }
}
