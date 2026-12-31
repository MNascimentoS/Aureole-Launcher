package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.GestureCoachStep
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.fakes.OnboardingAreaFixture
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.AppearancePicker
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.VisualChoice
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The welcome, the gesture coach and the checklist of the onboarding, on the plain JVM. */
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingFlowLogicTest {

    private fun TestScope.fixture() = OnboardingAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    @Test
    fun `start goes to the home app step, or straight to the coach when the launcher is already the home app`() =
        runTest {
            val f = fixture()
            f.at(OnboardingUiState(stage = OnboardingStage.WELCOME))
            f.area.flow.startOnboarding()
            assertEquals(OnboardingStage.DEFAULT_HOME, f.state.stage)
            assertFalse(f.storage.isSwipeUpAllAppsEnabled)

            f.at(OnboardingUiState(stage = OnboardingStage.WELCOME, isDefaultLauncher = true))
            f.area.flow.startOnboarding()
            assertEquals(OnboardingStage.GESTURES, f.state.stage)
            assertTrue(f.storage.isSwipeUpAllAppsEnabled)
        }

    @Test
    fun `a step changes only at its own stage`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.GESTURES))

        f.area.flow.skipIntro()
        f.area.flow.postponeDefaultHome()

        assertEquals(OnboardingStage.GESTURES, f.state.stage)
    }

    @Test
    fun `skipping the intro opens the checklist and reads the widget providers ahead`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.WELCOME))

        f.area.flow.skipIntro()
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()

        assertEquals(OnboardingStage.CHECKLIST, f.state.stage)
        assertTrue(f.state.isChecklistExpanded)
        assertEquals(1, f.links.widgetPreloads)
    }

    @Test
    fun `skipping the gestures marks every gesture done and opens the checklist`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.GESTURES))

        f.area.flow.skipGestures()

        assertEquals(OnboardingStage.CHECKLIST, f.state.stage)
        assertEquals(GestureCoachStep.entries.toSet(), f.state.completedSteps)
        assertNull(f.state.succeededStep)
    }

    @Test
    fun `show me opens the apps list for the first gesture and does nothing outside the coach`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.CHECKLIST))
        f.area.flow.showMeGesture()
        assertEquals(0, f.links.drawerOpens)

        f.at(OnboardingUiState(stage = OnboardingStage.GESTURES))
        f.area.flow.showMeGesture()
        assertEquals(1, f.links.drawerOpens)
        assertEquals(0, f.links.customizeOpens)
    }

    @Test
    fun `show me opens Customize for its gesture`() = runTest {
        val f = fixture()
        val beforeCustomize = GestureCoachStep.entries.toSet() - GestureCoachStep.CUSTOMIZE
        f.at(OnboardingUiState(stage = OnboardingStage.GESTURES, completedSteps = beforeCustomize))

        f.area.flow.showMeGesture()

        assertEquals(1, f.links.customizeOpens)
    }

    @Test
    fun `the Visual row opens its sheet and any other row collapses the list`() = runTest {
        val f = fixture()
        f.atChecklist()

        f.area.checklist.onTaskClick(OnboardingTask.CHOOSE_VISUAL)
        assertEquals(AppearancePicker.PALETTE, f.state.activePicker)

        f.area.checklist.onTaskClick(OnboardingTask.ADD_CLOCK)
        assertFalse(f.state.isChecklistExpanded)
    }

    @Test
    fun `closing the Visual sheet the first time applies the defaults of the untouched tabs and completes it`() =
        runTest {
            val f = fixture()
            f.atChecklist(OnboardingUiState(activePicker = AppearancePicker.PALETTE))

            f.area.checklist.closeVisualSheet(VisualChoice(paletteName = "Ember", themedIcons = true))

            assertEquals(listOf("Ember"), f.links.palettes)
            assertEquals(listOf("Istok Web"), f.links.fonts)
            assertTrue(f.storage.isThemedAppIconsEnabled)
            assertTrue(f.areas.appearance.isThemedAppIconsEnabled)
            assertTrue(OnboardingTask.CHOOSE_VISUAL in f.state.completedTasks)
            assertNull(f.state.activePicker)
        }

    @Test
    fun `leaving the checklist on an empty home builds the default home with a way to the apps, in one go`() =
        runTest {
            val f = fixture()
            f.atChecklist()

            f.area.checklist.dismissChecklist()

            assertEquals(OnboardingStage.COMPLETED, f.state.stage)
            val portrait = f.main.portraitGridItems
            assertTrue(portrait.isNotEmpty())
            assertTrue(f.main.landscapeGridItems.isNotEmpty())
            assertTrue(portrait.any { it.safeType == LauncherItemType.APPS_LIST && it.isShowingAllApps })
            assertEquals(portrait, f.grid.lastSaved(isLandscape = false))
            // No view saw the tour over with the home still empty.
            val emptyAndOver = f.seen.filter { it.main.onboarding.stage == OnboardingStage.COMPLETED }
                .filter { it.main.gridItems.isEmpty() }
            assertTrue(emptyAndOver.isEmpty())
        }

    @Test
    fun `the celebration ends only once the tour is over`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.CHECKLIST, isCelebrating = true))
        f.area.checklist.finishCelebration()
        assertTrue(f.state.isCelebrating)

        f.at(OnboardingUiState(stage = OnboardingStage.COMPLETED, isCelebrating = true))
        f.area.checklist.finishCelebration()
        assertFalse(f.state.isCelebrating)
    }
}

/** Longer than any wait of the onboarding (the home peek, the return to the home). */
private const val SETTLE_MILLIS = 60_000L
