package dev.mnascimentos.aureole.composable.appitem.model

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemedIconInsetTest {

    @Test
    fun `when the icon is themed, should keep the margin the glyph has on a tile`() {
        assertEquals(50.dp * THEMED_BOX_PADDING_RATIO, themedIconInset(isThemed = true, size = 50.dp))
    }

    @Test
    fun `when the icon is not themed, should fill the square`() {
        assertEquals(0.dp, themedIconInset(isThemed = false, size = 50.dp))
    }
}
