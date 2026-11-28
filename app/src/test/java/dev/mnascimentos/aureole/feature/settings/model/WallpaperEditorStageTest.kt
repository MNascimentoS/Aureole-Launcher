package dev.mnascimentos.aureole.feature.settings.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperEditorStageTest {

    @Test
    fun `on a device without a photo the stage paints the background`() {
        assertTrue(stageIsOpaque(isInspection = false, hasPhoto = false))
    }

    @Test
    fun `on a device with a photo the stage paints the background`() {
        assertTrue(stageIsOpaque(isInspection = false, hasPhoto = true))
    }

    @Test
    fun `in a preview without a photo the stage is clear`() {
        assertFalse(stageIsOpaque(isInspection = true, hasPhoto = false))
    }

    @Test
    fun `in a preview with a photo the stage paints the background`() {
        assertTrue(stageIsOpaque(isInspection = true, hasPhoto = true))
    }
}
