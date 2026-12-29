package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import dev.mnascimentos.aureole.core.data.model.GestureCoachStep
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.AppearancePicker
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingSignal
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingReducerTest {

    private fun stateAt(
        stage: OnboardingStage,
        onboarding: OnboardingUiState = OnboardingUiState(stage = stage)
    ) = MainUiState(onboarding = onboarding.copy(stage = stage))

    private fun MainUiState.withOnboarding(transform: OnboardingUiState.() -> OnboardingUiState) =
        copy(onboarding = onboarding.transform())

    /** [this] main state with the drawer open ([isOpen]) and the alphabet scrubber off or on. */
    private fun MainUiState.withDrawer(isOpen: Boolean = true, isScrubberDisabled: Boolean = false) = HomeAreas(
        this,
        drawer = DrawerUiState(isAllAppsDrawerOpen = isOpen, isAlphabetScrubberDisabled = isScrubberDisabled)
    )

    private val allTasksButVisual = OnboardingTask.entries.toSet() - OnboardingTask.CHOOSE_VISUAL
    private val homeTasksButFavorites = OnboardingTask.entries.filterNot { it.isExtra }.toSet() -
        OnboardingTask.ADD_FAVORITE_APPS

    // region reduce

    @Test
    fun `when the stage is not gestures or checklist, should return next untouched`() {
        listOf(OnboardingStage.COMPLETED, OnboardingStage.WELCOME, OnboardingStage.DEFAULT_HOME).forEach { stage ->
            val previous = stateAt(stage)

            assertSame(previous, OnboardingReducer.reduce(previous.withDrawer(isOpen = false), previous.withDrawer()))
        }
    }

    @Test
    fun `when nothing related to the onboarding changes, should return next untouched`() {
        val gestures = stateAt(OnboardingStage.GESTURES)
        val checklist = stateAt(OnboardingStage.CHECKLIST)

        val searching = HomeAreas(drawer = DrawerUiState(searchQuery = "a"))

        assertSame(gestures, OnboardingReducer.reduce(HomeAreas(gestures), searching.copy(main = gestures)))
        assertSame(checklist, OnboardingReducer.reduce(HomeAreas(checklist), searching.copy(main = checklist)))
    }

    @Test
    fun `when the editor opens or the step is gone, should end the hold demo`() {
        val base = stateAt(OnboardingStage.CHECKLIST)
        val demo = base.copy(
            onboarding = base.onboarding.copy(
                pendingTask = OnboardingTask.ADD_CLOCK,
                holdDemoItemId = "clock",
                isChecklistExpanded = false
            )
        )

        val searching = HomeAreas(demo, drawer = DrawerUiState(searchQuery = "a"))
        assertEquals("clock", OnboardingReducer.reduce(HomeAreas(demo), searching).onboarding.holdDemoItemId)
        assertNull(OnboardingReducer.reduce(demo, demo, isAreaEditorOpen = true).onboarding.holdDemoItemId)
        val gone = demo.copy(onboarding = demo.onboarding.copy(pendingTask = null))
        assertNull(OnboardingReducer.reduce(demo, gone).onboarding.holdDemoItemId)
    }

    // endregion

    // region gestures

    @Test
    fun `when the drawer opens, should complete open apps and show success`() {
        val previous = stateAt(OnboardingStage.GESTURES)

        val result = OnboardingReducer.reduce(previous.withDrawer(isOpen = false), previous.withDrawer()).onboarding

        assertEquals(setOf(GestureCoachStep.OPEN_APPS), result.completedSteps)
        assertEquals(GestureCoachStep.OPEN_APPS, result.succeededStep)
        assertEquals(OnboardingStage.GESTURES, result.stage)
    }

    @Test
    fun `when customize opens before other steps, should complete it out of order`() {
        val previous = stateAt(OnboardingStage.GESTURES)

        val result = OnboardingReducer.reduce(previous, previous.copy(showCustomizeBottomSheet = true)).onboarding

        assertEquals(setOf(GestureCoachStep.CUSTOMIZE), result.completedSteps)
        assertEquals(GestureCoachStep.CUSTOMIZE, result.succeededStep)
    }

    @Test
    fun `when a surface opens for an already completed step, should not show success again`() {
        val previous = stateAt(
            OnboardingStage.GESTURES,
            OnboardingUiState(completedSteps = setOf(GestureCoachStep.OPEN_APPS))
        )
        assertSame(previous, OnboardingReducer.reduce(previous.withDrawer(isOpen = false), previous.withDrawer()))
    }

    @Test
    fun `when the surface closes after a success, should advance to the next step`() {
        val previous = stateAt(
            OnboardingStage.GESTURES,
            OnboardingUiState(
                completedSteps = setOf(GestureCoachStep.OPEN_APPS),
                succeededStep = GestureCoachStep.OPEN_APPS
            )
        )

        val result = OnboardingReducer.reduce(previous.withDrawer(), previous.withDrawer(isOpen = false)).onboarding

        assertNull(result.succeededStep)
        assertEquals(OnboardingStage.GESTURES, result.stage)
    }

    @Test
    fun `when customize closes after its success, should clear the success`() {
        val previous = stateAt(
            OnboardingStage.GESTURES,
            OnboardingUiState(
                completedSteps = setOf(GestureCoachStep.CUSTOMIZE),
                succeededStep = GestureCoachStep.CUSTOMIZE
            )
        ).copy(showCustomizeBottomSheet = true)

        val result = OnboardingReducer.reduce(previous, previous.copy(showCustomizeBottomSheet = false)).onboarding

        assertNull(result.succeededStep)
    }

    @Test
    fun `when a surface closes without a success, should return next untouched`() {
        val previous = stateAt(OnboardingStage.GESTURES)

        assertSame(previous, OnboardingReducer.reduce(previous.withDrawer(), previous.withDrawer(isOpen = false)))
    }

    @Test
    fun `when the last step succeeds, should wait for the surface to close before the checklist`() {
        val previous = stateAt(
            OnboardingStage.GESTURES,
            OnboardingUiState(
                completedSteps = setOf(
                    GestureCoachStep.OPEN_APPS,
                    GestureCoachStep.ALPHABET_SCRUB
                )
            )
        )

        val opened = OnboardingReducer.reduce(previous, previous.copy(showCustomizeBottomSheet = true))
        val closed = OnboardingReducer.reduce(opened, opened.copy(showCustomizeBottomSheet = false))

        assertEquals(OnboardingStage.GESTURES, opened.onboarding.stage)
        assertEquals(OnboardingStage.CHECKLIST, closed.onboarding.stage)
        assertTrue(closed.onboarding.isChecklistExpanded)
    }

    @Test
    fun `when the alphabet scrubber is disabled, should finish without the scrub step`() {
        val previous = stateAt(
            OnboardingStage.GESTURES,
            OnboardingUiState(
                completedSteps = setOf(
                    GestureCoachStep.OPEN_APPS,
                    GestureCoachStep.CUSTOMIZE
                ),
                succeededStep = GestureCoachStep.CUSTOMIZE
            )
        ).copy(showCustomizeBottomSheet = true)

        val result = OnboardingReducer.reduce(
            previous.withDrawer(isOpen = false, isScrubberDisabled = true),
            previous.copy(showCustomizeBottomSheet = false).withDrawer(isOpen = false, isScrubberDisabled = true)
        )

        assertEquals(OnboardingStage.CHECKLIST, result.onboarding.stage)
    }

    @Test
    fun `when the scrub step is missing and the scrubber is enabled, should keep teaching`() {
        val previous = stateAt(
            OnboardingStage.GESTURES,
            OnboardingUiState(
                completedSteps = setOf(GestureCoachStep.OPEN_APPS, GestureCoachStep.CUSTOMIZE),
                succeededStep = GestureCoachStep.CUSTOMIZE
            )
        ).copy(showCustomizeBottomSheet = true)

        val result = OnboardingReducer.reduce(previous, previous.copy(showCustomizeBottomSheet = false))

        assertEquals(OnboardingStage.GESTURES, result.onboarding.stage)
    }

    @Test
    fun `when gestures finish, should show tasks already done as completed`() {
        val previous = stateAt(
            OnboardingStage.GESTURES,
            OnboardingUiState(
                completedSteps = GestureCoachStep.entries.toSet(),
                succeededStep = GestureCoachStep.CUSTOMIZE,
                isDefaultLauncher = true
            )
        ).copy(showCustomizeBottomSheet = true)

        val result = OnboardingReducer.reduce(previous, previous.copy(showCustomizeBottomSheet = false))

        assertEquals(OnboardingStage.CHECKLIST, result.onboarding.stage)
        assertEquals(setOf(OnboardingTask.SET_DEFAULT_HOME), result.onboarding.completedTasks)
    }

    // endregion

    // region derived tasks

    @Test
    fun `when nothing is set up, should derive no tasks`() {
        assertTrue(OnboardingReducer.deriveCompletedTasks(MainUiState()).isEmpty())
    }

    @Test
    fun `when aureole is the default launcher, should derive the default home task`() {
        val state = MainUiState().withOnboarding { copy(isDefaultLauncher = true) }

        assertEquals(setOf(OnboardingTask.SET_DEFAULT_HOME), OnboardingReducer.deriveCompletedTasks(state))
    }

    @Test
    fun `when widgets are on the grid, should not derive their tasks`() {
        val state = MainUiState(
            gridItems = listOf(LauncherItemState(id = "stack", type = LauncherItemType.WIDGET_LIST))
        )

        assertTrue(OnboardingReducer.deriveCompletedTasks(state).isEmpty())
    }

    @Test
    fun `when a favorite is marked with the picker open, should not complete or advance the list`() {
        val previous = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(isChecklistExpanded = false, pendingTask = OnboardingTask.ADD_FAVORITE_APPS)
        ).copy(isGridEditMode = true)

        // The favorite lives in the groups area: the main state the reducer sees is the same, with the picker open.
        val result = OnboardingReducer.reduce(previous, previous.copy(), isAreaEditorOpen = true)

        assertTrue(result.onboarding.completedTasks.isEmpty())
        assertFalse(result.onboarding.isChecklistExpanded)
    }

    // endregion

    // region checklist

    @Test
    fun `when a task becomes done, should mark it and reopen the list`() {
        val previous = stateAt(OnboardingStage.CHECKLIST, OnboardingUiState(isChecklistExpanded = false))

        val next = previous.withOnboarding { copy(isDefaultLauncher = true) }

        val result = OnboardingReducer.reduce(previous, next).onboarding

        assertEquals(setOf(OnboardingTask.SET_DEFAULT_HOME), result.completedTasks)
        assertTrue(result.isChecklistExpanded)
    }

    @Test
    fun `when tasks arrive with the checklist from another stage, should keep the list collapsed`() {
        val previous = MainUiState()
        val next = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(completedTasks = setOf(OnboardingTask.CHOOSE_VISUAL), isChecklistExpanded = false)
        )

        assertSame(next, OnboardingReducer.reduce(previous, next))
    }

    @Test
    fun `when a derived task is undone, should keep it completed`() {
        val previous = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(completedTasks = setOf(OnboardingTask.ADD_FAVORITE_APPS), isChecklistExpanded = false)
        )
        val next = previous.copy()

        val result = OnboardingReducer.reduce(previous, next)

        assertSame(next, result)
        assertFalse(result.onboarding.isChecklistExpanded)
    }

    @Test
    fun `when the last task is done, should complete and celebrate`() {
        val previous = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(completedTasks = allTasksButVisual, activePicker = AppearancePicker.FONT)
        )
        val next = OnboardingReducer.applySignal(previous, OnboardingSignal.PICKER_CONFIRMED)

        val result = OnboardingReducer.reduce(previous, next).onboarding

        assertEquals(OnboardingStage.COMPLETED, result.stage)
        assertEquals(OnboardingTask.entries.toSet(), result.completedTasks)
        assertTrue(result.isCelebrating)
        assertFalse(result.isCelebrationPending)
        assertNull(result.activePicker)
    }

    @Test
    fun `when the last task is done with the home hidden, should hold the celebration`() {
        val previous = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(completedTasks = allTasksButVisual, isHomeInForeground = false)
        )
        val next = previous.withOnboarding { copy(completedTasks = OnboardingTask.entries.toSet()) }

        val result = OnboardingReducer.reduce(previous, next).onboarding

        assertEquals(OnboardingStage.COMPLETED, result.stage)
        assertFalse(result.isCelebrating)
        assertTrue(result.isCelebrationPending)
    }

    @Test
    fun `when the last home step is skipped, should open the list on the unlocked extras`() {
        val previous = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(completedTasks = homeTasksButFavorites, isChecklistExpanded = false)
        )
        val next = previous.withOnboarding { copy(skippedTasks = setOf(OnboardingTask.ADD_FAVORITE_APPS)) }

        val result = OnboardingReducer.reduce(previous, next).onboarding

        assertEquals(OnboardingStage.CHECKLIST, result.stage)
        assertTrue(result.isChecklistExpanded)
    }

    @Test
    fun `when the extras unlock while the home peeks, should leave the reopening to the peek`() {
        val previous = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(completedTasks = homeTasksButFavorites, isChecklistExpanded = false, isHomePeeking = true)
        )
        val next = previous.withOnboarding { copy(skippedTasks = setOf(OnboardingTask.ADD_FAVORITE_APPS)) }

        assertFalse(OnboardingReducer.reduce(previous, next).onboarding.isChecklistExpanded)
    }

    @Test
    fun `when only the extras are left, should keep the tour going until both are resolved`() {
        val homeDone = OnboardingTask.entries.filterNot { it.isExtra }.toSet()
        val previous = stateAt(OnboardingStage.CHECKLIST, OnboardingUiState(completedTasks = homeDone))
        val oneExtra = previous.withOnboarding { copy(skippedTasks = setOf(OnboardingTask.ADJUST_LAYOUT)) }
        val both = oneExtra.withOnboarding { copy(completedTasks = homeDone + OnboardingTask.EXPLORE_SETTINGS) }

        assertEquals(OnboardingStage.CHECKLIST, OnboardingReducer.reduce(previous, oneExtra).onboarding.stage)
        assertEquals(OnboardingStage.COMPLETED, OnboardingReducer.reduce(oneExtra, both).onboarding.stage)
    }

    // endregion

    // region signals

    @Test
    fun `when scrubbed during gestures, should complete the scrub step`() {
        val result = OnboardingReducer.applySignal(
            stateAt(OnboardingStage.GESTURES),
            OnboardingSignal.ALPHABET_SCRUBBED
        ).onboarding

        assertEquals(setOf(GestureCoachStep.ALPHABET_SCRUB), result.completedSteps)
        assertEquals(GestureCoachStep.ALPHABET_SCRUB, result.succeededStep)
    }

    @Test
    fun `when scrubbed again, should keep the state`() {
        val state = stateAt(
            OnboardingStage.GESTURES,
            OnboardingUiState(completedSteps = setOf(GestureCoachStep.ALPHABET_SCRUB))
        )

        assertSame(state, OnboardingReducer.applySignal(state, OnboardingSignal.ALPHABET_SCRUBBED))
    }

    @Test
    fun `when the Visual sheet closes on the palette tab, should complete the visual step`() {
        val state = stateAt(OnboardingStage.CHECKLIST, OnboardingUiState(activePicker = AppearancePicker.PALETTE))

        val result = OnboardingReducer.applySignal(state, OnboardingSignal.PICKER_CONFIRMED).onboarding

        assertEquals(setOf(OnboardingTask.CHOOSE_VISUAL), result.completedTasks)
        assertNull(result.activePicker)
        assertTrue(result.isChecklistExpanded)
    }

    @Test
    fun `when the Visual sheet closes on the font tab, should complete the visual step and close the sheet`() {
        val state = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(activePicker = AppearancePicker.FONT, skippedTasks = setOf(OnboardingTask.CHOOSE_VISUAL))
        )

        val result = OnboardingReducer.applySignal(state, OnboardingSignal.PICKER_CONFIRMED).onboarding

        assertEquals(setOf(OnboardingTask.CHOOSE_VISUAL), result.completedTasks)
        assertTrue(result.skippedTasks.isEmpty())
        assertNull(result.activePicker)
    }

    @Test
    fun `when confirmed without an open picker, should keep the state`() {
        val state = stateAt(OnboardingStage.CHECKLIST)

        assertSame(state, OnboardingReducer.applySignal(state, OnboardingSignal.PICKER_CONFIRMED))
    }

    @Test
    fun `when settings open during the checklist, should only mark the settings task as pending`() {
        val result = OnboardingReducer.applySignal(
            stateAt(OnboardingStage.CHECKLIST),
            OnboardingSignal.SETTINGS_OPENED
        ).onboarding

        assertTrue(result.completedTasks.isEmpty())
        assertEquals(OnboardingTask.EXPLORE_SETTINGS, result.pendingTask)
    }

    @Test
    fun `when settings open after the settings task is done, should keep the state`() {
        val done = stateAt(
            OnboardingStage.CHECKLIST,
            OnboardingUiState(completedTasks = setOf(OnboardingTask.EXPLORE_SETTINGS))
        )

        assertSame(done, OnboardingReducer.applySignal(done, OnboardingSignal.SETTINGS_OPENED))
    }

    @Test
    fun `when the default home result arrives, should remember the attempt`() {
        listOf(OnboardingStage.DEFAULT_HOME, OnboardingStage.CHECKLIST).forEach { stage ->
            val result = OnboardingReducer.applySignal(stateAt(stage), OnboardingSignal.DEFAULT_HOME_RESULT)

            assertTrue(result.onboarding.defaultHomeAttempted)
        }
    }

    @Test
    fun `when a signal arrives in the wrong stage, should ignore it`() {
        val wrongStages = mapOf(
            OnboardingSignal.ALPHABET_SCRUBBED to OnboardingStage.CHECKLIST,
            OnboardingSignal.PICKER_CONFIRMED to OnboardingStage.GESTURES,
            OnboardingSignal.SETTINGS_OPENED to OnboardingStage.COMPLETED,
            OnboardingSignal.DEFAULT_HOME_RESULT to OnboardingStage.WELCOME
        )

        wrongStages.forEach { (signal, stage) ->
            val state = stateAt(stage, OnboardingUiState(activePicker = AppearancePicker.PALETTE))

            assertSame(state, OnboardingReducer.applySignal(state, signal))
        }
    }

    // endregion
}
