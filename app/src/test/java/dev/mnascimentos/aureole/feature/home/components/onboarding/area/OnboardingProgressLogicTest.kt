package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingProgress
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.fakes.OnboardingAreaFixture
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.AppearancePicker
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.toProgress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The saved progress of the onboarding, the home app status and the back press, on the plain JVM. */
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingProgressLogicTest {

    private fun TestScope.fixture() = OnboardingAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    @Test
    fun `a fresh install starts the welcome on an empty home, saved in both orientations`() = runTest {
        val f = fixture()

        f.area.progress.syncOnboarding()

        assertEquals(OnboardingStage.WELCOME, f.state.stage)
        assertEquals(OnboardingProgress(stage = OnboardingStage.WELCOME), f.storage.written.first())
        assertEquals(emptyList<LauncherItemState>(), f.grid.lastSaved(isLandscape = false))
        assertEquals(emptyList<LauncherItemState>(), f.grid.lastSaved(isLandscape = true))
    }

    @Test
    fun `a fresh install that already has a layout keeps it`() = runTest {
        val f = fixture()
        f.grid.hasLayout = true

        f.area.progress.syncOnboarding()

        assertEquals(OnboardingStage.WELCOME, f.state.stage)
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `an update from an old version skips the tour and touches no layout`() = runTest {
        val f = fixture()
        f.storage.lastSeenVersionCode = 90

        f.area.progress.syncOnboarding()

        assertEquals(OnboardingStage.COMPLETED, f.state.stage)
        assertEquals(OnboardingProgress(stage = OnboardingStage.COMPLETED), f.storage.written.first())
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `a resume keeps what is only in memory while the saved progress did not change`() = runTest {
        val f = fixture()
        val open = OnboardingUiState(stage = OnboardingStage.CHECKLIST, activePicker = AppearancePicker.FONT)
        f.at(open)
        f.storage.saved = open.toProgress()

        f.area.progress.syncOnboarding()

        assertEquals(AppearancePicker.FONT, f.state.activePicker)
    }

    @Test
    fun `a resume takes the saved progress when Settings restarted the tour`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.COMPLETED))
        f.storage.saved = OnboardingProgress(stage = OnboardingStage.WELCOME)

        f.area.progress.syncOnboarding()

        assertEquals(OnboardingStage.WELCOME, f.state.stage)
        // The welcome replayed: the layout stays.
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `the home app step is skipped silently once the launcher is the home app`() = runTest {
        val f = fixture()
        f.storage.saved = OnboardingProgress(stage = OnboardingStage.DEFAULT_HOME)
        f.storage.isDefault = true

        f.area.progress.syncOnboarding()

        assertEquals(OnboardingStage.GESTURES, f.state.stage)
        assertTrue(f.state.isDefaultLauncher)
        // Reaching the coach turns on the swipe up it teaches, saved and on screen.
        assertTrue(f.storage.isSwipeUpAllAppsEnabled)
        assertTrue(f.areas.drawer.isSwipeUpAllAppsEnabled)
    }

    @Test
    fun `after an attempt the home app step stays to show its success`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.DEFAULT_HOME))
        f.storage.isDefault = true

        f.area.progress.refreshDefaultLauncherStatus()

        assertEquals(OnboardingStage.DEFAULT_HOME, f.state.stage)
        assertTrue(f.state.defaultHomeAttempted)
        assertTrue(f.state.isDefaultLauncher)
    }

    @Test
    fun `back closes the open picker, then the presets, and leaves the completed tour alone`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.CHECKLIST, activePicker = AppearancePicker.PALETTE))

        assertTrue(f.area.progress.onOnboardingBack())
        assertNull(f.state.activePicker)

        f.at(OnboardingUiState(stage = OnboardingStage.WELCOME, isChoosingPreset = true))
        assertTrue(f.area.progress.onOnboardingBack())
        assertFalse(f.state.isChoosingPreset)
        // The welcome swallows back without leaving.
        assertTrue(f.area.progress.onOnboardingBack())
        assertEquals(OnboardingStage.WELCOME, f.state.stage)

        f.at(OnboardingUiState(stage = OnboardingStage.COMPLETED))
        assertFalse(f.area.progress.onOnboardingBack())
    }

    @Test
    fun `back from the home app step goes to the welcome`() = runTest {
        val f = fixture()
        f.withLayout(LauncherItemState(id = "c", type = LauncherItemType.CLOCK))
        f.at(OnboardingUiState(stage = OnboardingStage.DEFAULT_HOME))

        assertTrue(f.area.progress.onOnboardingBack())

        assertEquals(OnboardingStage.WELCOME, f.state.stage)
        assertEquals(OnboardingStage.WELCOME, f.storage.written.last().stage)
    }
}
