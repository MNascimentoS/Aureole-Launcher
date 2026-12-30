package dev.mnascimentos.aureole.feature.home.components.minihome.model

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeMiniatureFrameTest {

    @Test
    fun `a phone standing up shows the landscape home, as wide as the sample mini-home`() {
        val frame = homeMiniatureFrame(window = DpSize(400.dp, 900.dp), maxWidth = 400.dp)

        assertTrue(frame.isLandscape)
        assertEquals(DpSize(900.dp, 400.dp), frame.screen)
        assertEquals(340f, frame.size.width.value, TOLERANCE)
        assertEquals(151.1f, frame.size.height.value, TOLERANCE)
    }

    @Test
    fun `a phone lying down shows the portrait home, limited by the height of the window`() {
        val frame = homeMiniatureFrame(window = DpSize(900.dp, 400.dp), maxWidth = 450.dp)

        assertFalse(frame.isLandscape)
        assertEquals(320f, frame.size.height.value, TOLERANCE)
        assertEquals(142.2f, frame.size.width.value, TOLERANCE)
    }

    @Test
    fun `the home sits inside the frame with the same margin on both sides`() {
        val frame = homeMiniatureFrame(window = DpSize(400.dp, 900.dp), maxWidth = 400.dp)

        val homeWidth = frame.screen.width.value * frame.homeScale

        assertEquals(frame.size.width.value, homeWidth + frame.homeOffset.width.value * 2, TOLERANCE)
        assertTrue(frame.homeOffset.width.value > 0f)
    }

    @Test
    fun `the miniature never takes more than the width of the window`() {
        val frame = homeMiniatureFrame(window = DpSize(400.dp, 900.dp), maxWidth = 2000.dp)

        assertEquals(340f, frame.size.width.value, TOLERANCE)
    }

    @Test
    fun `the miniature draws the grid saved for its orientation, out of the edit mode and with no folder open`() {
        val landscape = listOf(LauncherItemState(id = "land"))
        val state = MainUiState(
            gridItems = listOf(LauncherItemState(id = "now")),
            landscapeGridItems = landscape,
            isGridEditMode = true
        )

        val miniature = state.miniatureState(isLandscape = true)

        assertEquals(landscape, miniature.gridItems)
        assertTrue(miniature.isLandscape)
        assertFalse(miniature.isGridEditMode)
        assertNull(GroupsUiState(openedFolderId = "folder").miniatureGroups().openedFolderId)
    }

    @Test
    fun `with no grid saved for its orientation, the miniature keeps the grid of the home`() {
        val current = listOf(LauncherItemState(id = "now"))

        assertEquals(current, MainUiState(gridItems = current).miniatureState(isLandscape = false).gridItems)
    }

    private companion object {
        const val TOLERANCE = 0.1f
    }
}
