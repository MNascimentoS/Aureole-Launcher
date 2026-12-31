package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.LayoutPreset
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.fakes.OnboardingAreaFixture
import dev.mnascimentos.aureole.fakes.RefusedWrite
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.LayoutPresetPlan
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.PresetFolder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The ready-made layouts of the welcome, applied and taken back in one step each, on the plain JVM. */
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingPresetLogicTest {

    private fun TestScope.fixture() = OnboardingAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    private val plan = LayoutPresetPlan(
        preset = LayoutPreset.PRODUCTIVE,
        favorites = listOf("a.mail", "a.chat"),
        folders = listOf(PresetFolder(category = 1, name = "Work", packageNames = listOf("a.docs")))
    )

    private fun OnboardingAreaFixture.atWelcomeWithPlans() =
        at(OnboardingUiState(stage = OnboardingStage.WELCOME, presetPlans = listOf(plan)))

    @Test
    fun `the presets open on an empty home and are worked out in the background`() = runTest {
        val f = fixture()
        f.links.plans = { listOf(plan) }
        f.at(OnboardingUiState(stage = OnboardingStage.WELCOME))

        f.area.presets.openPresets()
        assertTrue(f.state.isChoosingPreset)
        assertTrue(f.state.presetPlans.isEmpty())

        advanceTimeBy(SETTLE_MILLIS)

        runCurrent()
        assertEquals(listOf(plan), f.state.presetPlans)

        f.area.presets.selectPreset(LayoutPreset.PRODUCTIVE)
        assertEquals(LayoutPreset.PRODUCTIVE, f.state.selectedPreset)
        f.area.presets.closePresets()
        assertFalse(f.state.isChoosingPreset)
    }

    @Test
    fun `a catalog that cannot be read leaves no preset`() = runTest {
        val f = fixture()
        f.links.plans = { throw RefusedWrite() }
        f.at(OnboardingUiState(stage = OnboardingStage.WELCOME))

        f.area.presets.openPresets()
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()

        assertTrue(f.state.isChoosingPreset)
        assertTrue(f.state.presetPlans.isEmpty())
    }

    @Test
    fun `a home with items takes no preset`() = runTest {
        val f = fixture()
        f.withLayout(LauncherItemState(id = "c", type = LauncherItemType.CLOCK))
        f.atWelcomeWithPlans()

        f.area.presets.openPresets()
        f.area.presets.applyPreset(LayoutPreset.PRODUCTIVE)

        assertFalse(f.state.isChoosingPreset)
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `a preset not worked out yet does nothing`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.WELCOME))

        f.area.presets.applyPreset(LayoutPreset.PRODUCTIVE)

        assertEquals(OnboardingStage.WELCOME, f.state.stage)
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `using a preset fills the home, its clock, favorites and group, and moves the tour on`() = runTest {
        val f = fixture()
        f.atWelcomeWithPlans()

        f.area.presets.applyPreset(LayoutPreset.PRODUCTIVE)
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()

        val portrait = checkNotNull(f.grid.lastSaved(isLandscape = false))
        assertTrue(f.grid.lastSaved(isLandscape = true)!!.isNotEmpty())
        assertEquals(portrait, f.main.gridItems)
        val clockId = portrait.single { it.safeType == LauncherItemType.CLOCK }.id
        val appsId = portrait.single { it.safeType == LauncherItemType.APPS_LIST }.id
        val groupId = portrait.single { it.safeType == LauncherItemType.SHORTCUTS_CONTAINER }.id
        assertEquals(plan.spec.clockLayout.key, f.areas.clock.clockConfigs.getValue(clockId).style)
        assertEquals(listOf(clockId), f.clockConfigs.saves.map { it.first })
        assertEquals(listOf(appsId to plan.favorites), f.links.favoritesShown)
        assertEquals(plan.favorites, f.favorites.lists[appsId])
        // The layouts, the favorites and the group went in one save.
        assertEquals(1, f.home.changes.size)
        assertNotNull(f.containers.containers[groupId])
        assertEquals(OnboardingStage.DEFAULT_HOME, f.state.stage)
        assertEquals(LayoutPreset.PRODUCTIVE, f.state.appliedPreset)
        assertTrue(OnboardingTask.ADD_CLOCK in f.state.completedTasks)
        // Its "Undo" shows during the tour, unlike the other offers.
        assertNotNull(f.main.undoSnackbar)
    }

    @Test
    fun `undo takes the whole preset back in one step`() = runTest {
        val f = fixture()
        f.atWelcomeWithPlans()
        f.area.presets.applyPreset(LayoutPreset.PRODUCTIVE)
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()
        val portrait = checkNotNull(f.grid.lastSaved(isLandscape = false))
        val clockId = portrait.single { it.safeType == LauncherItemType.CLOCK }.id
        val appsId = portrait.single { it.safeType == LauncherItemType.APPS_LIST }.id
        val groupId = portrait.single { it.safeType == LauncherItemType.SHORTCUTS_CONTAINER }.id
        f.seen.clear()

        f.feedback.onUndo()
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()

        assertEquals(emptyList<LauncherItemState>(), f.grid.lastSaved(isLandscape = false))
        assertEquals(emptyList<LauncherItemState>(), f.grid.lastSaved(isLandscape = true))
        assertTrue(f.main.gridItems.isEmpty())
        assertEquals(OnboardingStage.WELCOME, f.state.stage)
        assertNull(f.state.appliedPreset)
        assertFalse(clockId in f.areas.clock.clockConfigs)
        assertEquals(listOf(clockId), f.clockConfigs.removes)
        assertEquals(listOf(appsId), f.favorites.deleted)
        assertNull(f.containers.containers[groupId])
        // No view saw the welcome back with the preset's clock look still there.
        val halfway = f.seen.filter { it.main.onboarding.stage == OnboardingStage.WELCOME }
            .filter { clockId in it.clock.clockConfigs }
        assertTrue(halfway.isEmpty())
    }

    @Test
    fun `a refused group save offers to try again and reads the groups back`() = runTest {
        val f = fixture()
        f.containers.failWrites = true
        f.atWelcomeWithPlans()

        f.area.presets.applyPreset(LayoutPreset.PRODUCTIVE)
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()

        assertTrue(f.containers.containers.isEmpty())
        assertEquals(1, f.links.containerLoads)
        assertNotNull(f.main.undoSnackbar?.actionLabel)
    }
}

/** Longer than any wait of the onboarding (the home peek, the return to the home). */
private const val SETTLE_MILLIS = 60_000L
