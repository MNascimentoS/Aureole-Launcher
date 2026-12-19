package dev.mnascimentos.aureole.feature.home.components.overlays.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomizeBlockSizeTest {

    @Test
    fun `each item shows the size it arrives with, in blocks of five cells rounded up (D-02 B)`() {
        assertEquals(HubBlockSize(columns = 4, rows = 2), CustomizeAddItem.CLOCK.blockSize())
        assertEquals(HubBlockSize(columns = 1, rows = 1), CustomizeAddItem.QUICK_BUTTON.blockSize())
        assertEquals(HubBlockSize(columns = 2, rows = 3), CustomizeAddItem.CONTAINER.blockSize())
        assertEquals(HubBlockSize(columns = 3, rows = 4), CustomizeAddItem.APPS_LIST.blockSize())
        assertEquals(HubBlockSize(columns = 3, rows = 2), CustomizeAddItem.SCROLL_GROUP.blockSize())
        assertEquals(HubBlockSize(columns = 3, rows = 2), CustomizeAddItem.WIDGETS.blockSize())
    }

    @Test
    fun `cells round up to whole blocks`() {
        assertEquals(1, blocksOf(1))
        assertEquals(1, blocksOf(5))
        assertEquals(2, blocksOf(6))
        assertEquals(4, blocksOf(20))
    }

    @Test
    fun `no item is smaller than one block`() {
        assertEquals(1, blocksOf(0))
    }
}
