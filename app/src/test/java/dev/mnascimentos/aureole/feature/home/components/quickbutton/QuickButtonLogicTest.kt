package dev.mnascimentos.aureole.feature.home.components.quickbutton

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.QuickButtonAppearance
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.ShortcutAction
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.GridAreaFixture
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The quick buttons on the plain JVM: their sheets, and the look and shortcuts saved on both layouts and in the
 * groups that hold them, each with an "Undo".
 */
@OptIn(ExperimentalCoroutinesApi::class)
class QuickButtonLogicTest {

    private fun TestScope.fixture() = GridAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    private val button = LauncherItemState(
        id = BUTTON,
        type = LauncherItemType.QUICK_BUTTON,
        quickButtonModel = QuickButtonModel(id = BUTTON)
    )

    private val logic get() = fixtureRef.area.quickButton
    private lateinit var fixtureRef: GridAreaFixture

    private fun TestScope.withButton(): GridAreaFixture = fixture().also {
        fixtureRef = it
        it.withLayout(button)
        it.area.quickButton.onOpenQuickButtonSettings(BUTTON)
    }

    @Test
    fun `opening the settings of a button on the grid shows its model`() = runTest {
        val f = withButton()

        assertTrue(f.main.showQuickButtonSettingsBottomSheet)
        assertEquals(BUTTON, f.main.activeQuickButtonId)
        assertEquals(QuickButtonModel(id = BUTTON), f.main.activeQuickButtonModel)
    }

    @Test
    fun `an unknown button opens nothing`() = runTest {
        val f = fixture()

        f.area.quickButton.onOpenQuickButtonSettings("missing")

        assertFalse(f.main.showQuickButtonSettingsBottomSheet)
    }

    @Test
    fun `the appearance sheet swaps with the settings and closing forgets the button`() = runTest {
        val f = withButton()

        logic.onOpenQuickButtonAppearance()
        assertTrue(f.main.showQuickButtonAppearanceBottomSheet)
        assertFalse(f.main.showQuickButtonSettingsBottomSheet)

        logic.onCloseQuickButtonAppearance()
        assertTrue(f.main.showQuickButtonSettingsBottomSheet)

        logic.onCloseQuickButtonSettings()
        assertFalse(f.main.showQuickButtonSettingsBottomSheet)
        assertNull(f.main.activeQuickButtonId)
    }

    @Test
    fun `a new look is saved on both layouts and undo brings the previous one back`() = runTest {
        val f = withButton()
        val look = QuickButtonAppearance(strokeEnabled = true)

        logic.onUpdateQuickButtonAppearance(look)

        assertEquals(look, f.main.gridItems.single().quickButtonModel?.appearance)
        assertEquals(listOf(false, true), f.grid.saves.map { it.second })
        assertEquals(look, f.grid.lastSaved(isLandscape = false)?.single()?.quickButtonModel?.appearance)
        assertEquals(TextResource.fromResId(R.string.undo_quick_button_changed), f.snackbar?.message)

        f.feedback.onUndo()

        assertEquals(QuickButtonAppearance(), f.main.gridItems.single().quickButtonModel?.appearance)
        assertEquals(QuickButtonAppearance(), f.main.activeQuickButtonModel?.appearance)
    }

    @Test
    fun `the same look again saves and offers no undo`() = runTest {
        val f = withButton()

        logic.onUpdateQuickButtonAppearance(QuickButtonAppearance())

        assertEquals(2, f.grid.saves.size)
        assertNull(f.snackbar)
    }

    @Test
    fun `a changed shortcut is saved and undo puts the previous shortcuts back`() = runTest {
        val f = withButton()
        val previous = checkNotNull(f.main.activeQuickButtonModel).shortcuts

        logic.onUpdateQuickButtonShortcuts(previous.copy(click = ShortcutAction.Notifications))

        assertEquals(ShortcutAction.Notifications, f.main.gridItems.single().quickButtonModel?.shortcuts?.click)
        f.feedback.onUndo()
        assertEquals(previous, f.main.gridItems.single().quickButtonModel?.shortcuts)
    }

    @Test
    fun `shortcuts of a model with no button are only kept on screen`() = runTest {
        val f = fixture()
        f.holder.updateRaw { it.copy(main = it.main.copy(activeQuickButtonModel = QuickButtonModel())) }

        f.area.quickButton.onUpdateQuickButtonShortcuts(
            QuickButtonModel().shortcuts.copy(click = ShortcutAction.Notifications)
        )

        assertEquals(ShortcutAction.Notifications, f.main.activeQuickButtonModel?.shortcuts?.click)
        assertTrue(f.grid.saves.isEmpty())
        assertNull(f.snackbar)
    }

    @Test
    fun `a button inside a group is saved in that group`() = runTest {
        val f = fixture()
        fixtureRef = f
        val group = ContainerModel(id = "group", quickButtons = listOf(QuickButtonModel(id = BUTTON)))
        f.holder.updateGroupsState { it.copy(containers = mapOf(group.id to group)) }
        logic.onOpenQuickButtonSettings(BUTTON)
        val look = QuickButtonAppearance(strokeEnabled = true)

        logic.onUpdateQuickButtonAppearance(look)
        runCurrent()

        assertEquals(look, f.containers.containers.getValue("group").quickButtons.single().appearance)
        assertEquals(look, f.holder.groupsState.value.containers.getValue("group").quickButtons.single().appearance)
    }

    private companion object {
        const val BUTTON = "button"
    }
}
