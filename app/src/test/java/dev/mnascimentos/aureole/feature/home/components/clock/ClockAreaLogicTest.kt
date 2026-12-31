package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.FakeClockConfigStorage
import dev.mnascimentos.aureole.fakes.FakeClockLookStorage
import dev.mnascimentos.aureole.fakes.RecordingUndoOffers
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.clockSizeOf
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateClockState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The clock area on the plain JVM: what each clock action leaves in the state and what it writes to the clock
 * looks (own configs and the settings look), with fakes in place of the repositories.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ClockAreaLogicTest {

    private val holder = HomeAreasHolder()
    private val configs = FakeClockConfigStorage()
    private val look = FakeClockLookStorage()
    private val undo = RecordingUndoOffers()

    private fun TestScope.clockArea() = ClockAreaLogic(
        holder = holder,
        configs = configs,
        look = look,
        undo = undo,
        scope = backgroundScope,
        ioDispatcher = StandardTestDispatcher(testScheduler)
    )

    private val clock get() = holder.clockState.value

    @Test
    fun `start migrates once and mirrors the saved configs in the state`() = runTest {
        clockArea().start()
        runCurrent()
        assertEquals(1, configs.migrations)

        configs.emit(mapOf(CLOCK_ID to ClockConfig(style = STYLE)))
        runCurrent()

        assertEquals(STYLE, clock.clockConfigs.getValue(CLOCK_ID).style)
    }

    @Test
    fun `editing the settings clock writes the settings look and the state, not an own config`() = runTest {
        val area = clockArea()
        area.openEditor(null)

        area.editClock { it.copy(fontFamily = FONT) }
        runCurrent()

        assertEquals(FONT, clock.clockFontFamily)
        assertEquals(FONT, look.look.fontFamily)
        assertTrue(configs.saves.isEmpty())
    }

    @Test
    fun `editing a clock of the grid changes only its own config`() = runTest {
        val area = clockArea()
        holder.updateClockState { it.copy(clockConfigs = mapOf(CLOCK_ID to ClockConfig())) }
        area.openEditor(CLOCK_ID)

        area.editClock { it.copy(style = STYLE) }

        assertEquals(STYLE, clock.clockConfigs.getValue(CLOCK_ID).style)
        assertEquals(ClockConfig.DEFAULT_STYLE, clock.clockStyle)
        assertTrue(look.savedLooks.isEmpty())
        runCurrent()
        assertEquals(listOf(CLOCK_ID to ClockConfig(style = STYLE)), configs.saves)
    }

    @Test
    fun `closing with a new look offers an undo that saves the look it opened with`() = runTest {
        val area = clockArea()
        holder.updateClockState { it.copy(clockConfigs = mapOf(CLOCK_ID to ClockConfig())) }
        area.openEditor(CLOCK_ID)
        assertEquals(ClockConfig(), clock.editingClockSnapshot)
        area.editClock { it.copy(style = STYLE) }

        area.closeEditor()

        assertFalse(clock.showEditClockBottomSheet)
        assertNull(clock.editingClockId)
        assertNull(clock.editingClockSnapshot)
        assertEquals(TextResource.fromResId(R.string.home_clock_undo_updated), undo.offers.single().first)
        undo.undoLast()
        runCurrent()
        assertEquals(ClockConfig.DEFAULT_STYLE, clock.clockConfigs.getValue(CLOCK_ID).style)
        assertEquals(CLOCK_ID to ClockConfig(), configs.saves.last())
    }

    @Test
    fun `closing the settings clock editor with a new font undoes into the settings look`() = runTest {
        val area = clockArea()
        area.openEditor(null)
        area.editClock { it.copy(fontFamily = FONT) }

        area.closeEditor()
        undo.undoLast()

        assertEquals(ClockConfig.DEFAULT_FONT_FAMILY, clock.clockFontFamily)
        assertEquals(ClockConfig.DEFAULT_FONT_FAMILY, look.look.fontFamily)
    }

    @Test
    fun `closing without a change offers no undo`() = runTest {
        val area = clockArea()
        area.openEditor(null)

        area.closeEditor()

        assertTrue(undo.offers.isEmpty())
    }

    @Test
    fun `the reset of the settings clock brings the factory look and keeps the editor open`() = runTest {
        val area = clockArea()
        area.openEditor(null)
        area.editClock { it.copy(fontFamily = FONT, style = STYLE) }

        area.resetClockSettings()

        assertEquals(1, look.resets)
        assertEquals(ClockConfig.DEFAULT_FONT_FAMILY, clock.clockFontFamily)
        assertEquals(ClockConfig.DEFAULT_STYLE, clock.clockStyle)
        assertTrue(clock.showEditClockBottomSheet)
    }

    @Test
    fun `the reset of a clock of the grid gives only that clock the factory look`() = runTest {
        val area = clockArea()
        holder.updateClockState { it.copy(clockConfigs = mapOf(CLOCK_ID to ClockConfig(style = STYLE))) }
        area.openEditor(CLOCK_ID)

        area.resetClockSettings()
        runCurrent()

        assertEquals(ClockConfig(), clock.clockConfigs.getValue(CLOCK_ID))
        assertEquals(0, look.resets)
        assertEquals(CLOCK_ID to ClockConfig(), configs.saves.single())
    }

    @Test
    fun `dismissing the save hint saves it and shows it in the state`() = runTest {
        clockArea().dismissSaveHint()

        assertTrue(look.isSaveHintDismissed)
        assertTrue(clock.isClockSaveHintDismissed)
    }

    @Test
    fun `recording a clock size keeps it and the same size again changes nothing`() = runTest {
        val area = clockArea()
        area.recordClockSize(CLOCK_ID, SIZE)
        val recorded = holder.clockState.value

        area.recordClockSize(CLOCK_ID, SIZE)

        assertEquals(SIZE, clock.clockSizeOf(CLOCK_ID))
        assertSame(recorded, holder.clockState.value)
    }

    @Test
    fun `a new clock gets the default look once`() = runTest {
        val area = clockArea()
        configs.default = ClockConfig(style = STYLE)

        area.giveNewClockItsConfig(CLOCK_ID)
        area.giveNewClockItsConfig(CLOCK_ID)
        runCurrent()

        assertEquals(STYLE, clock.clockConfigs.getValue(CLOCK_ID).style)
        assertEquals(listOf(CLOCK_ID to ClockConfig(style = STYLE)), configs.saves)
    }

    @Test
    fun `a removed clock drops its config and the undo saves it back`() = runTest {
        val area = clockArea()
        holder.updateClockState { it.copy(clockConfigs = mapOf(CLOCK_ID to ClockConfig(style = STYLE))) }

        val restore = area.dropClockConfig(CLOCK_ID)
        runCurrent()
        assertEquals(listOf(CLOCK_ID), configs.removes)

        restore!!.invoke()
        runCurrent()
        assertEquals(CLOCK_ID to ClockConfig(style = STYLE), configs.saves.last())
    }

    @Test
    fun `the config stays while the grid is edited or another layout still has the clock`() = runTest {
        val area = clockArea()
        holder.updateAreas { it.copy(main = it.main.copy(isGridEditMode = true)) }
        assertNull(area.dropClockConfig(CLOCK_ID))

        val inScroll = LauncherItemState(
            id = "scroll",
            type = LauncherItemType.SCROLL_VIEW,
            children = listOf(LauncherItemState(id = CLOCK_ID, type = LauncherItemType.CLOCK))
        )
        holder.updateAreas {
            it.copy(main = it.main.copy(isGridEditMode = false, landscapeGridItems = listOf(inScroll)))
        }
        assertNull(area.dropClockConfig(CLOCK_ID))
        runCurrent()
        assertTrue(configs.removes.isEmpty())
    }

    private companion object {
        const val FONT = "Montserrat"
        const val STYLE = "Greeting"
        const val CLOCK_ID = "clock_a"
        val SIZE = DpSize(120.dp, 80.dp)
    }
}
