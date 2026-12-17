package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.data.model.ClockCardFill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The glass behind the items of a group: the group's pick over the launcher's, only where it can blur. */
class ContainerItemGlassTest {

    private val haze = HazeState()

    private fun glass(
        fill: ClockCardFill,
        hazeState: HazeState? = haze,
        isHazeSupported: Boolean = true,
        isLauncherGlass: Boolean = true
    ) = containerItemGlassOf(fill, hazeState, isHazeSupported, isLauncherGlass, tintAlpha = 0.4f)

    @Test
    fun `when the group follows the launcher, the items are glass only with the launcher's glass on`() {
        assertEquals(ContainerItemGlass(haze, 0.4f), glass(ClockCardFill.LAUNCHER))
        assertNull(glass(ClockCardFill.LAUNCHER, isLauncherGlass = false))
    }

    @Test
    fun `when the group picks glass or solid, the launcher's glass does not change it`() {
        assertEquals(ContainerItemGlass(haze, 0.4f), glass(ClockCardFill.GLASS, isLauncherGlass = false))
        assertNull(glass(ClockCardFill.SOLID))
    }

    @Test
    fun `when the device cannot blur or there is nothing to blur from, the items are solid`() {
        assertNull(glass(ClockCardFill.GLASS, isHazeSupported = false))
        assertNull(glass(ClockCardFill.GLASS, hazeState = null))
    }
}
