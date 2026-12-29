package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.OnboardingReducer
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.isAreaTaskEditorOpen
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.isTaskEditorOpen
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.isTaskInProgress
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.meetsRequirement
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The helpers that read more than one area of the home (overlays, update prompt, scrubber edge, onboarding task
 * evidence) give the same answer for every mix of the clock and widget flags with the drawer and the onboarding.
 */
class CrossAreaHelpersParityTest {

    /** A flag of the clock or widget area; [isOverlay] is whether it covers the home. */
    private class AreaFlag(val name: String, val isOverlay: Boolean, val apply: (HomeAreas) -> HomeAreas)

    private fun clock(change: (ClockUiState) -> ClockUiState): (HomeAreas) -> HomeAreas =
        { it.copy(clock = change(it.clock)) }

    private fun widgets(change: (WidgetsUiState) -> WidgetsUiState): (HomeAreas) -> HomeAreas =
        { it.copy(widgets = change(it.widgets)) }

    private val flags = listOf(
        AreaFlag("nothing", isOverlay = false) { it },
        AreaFlag("edit clock", isOverlay = true, clock { it.copy(showEditClockBottomSheet = true) }),
        AreaFlag("widget picker", isOverlay = true, widgets { it.copy(showWidgetPicker = true) }),
        AreaFlag("widget popup", isOverlay = true, widgets { it.copy(showWidgetPopup = true) }),
        AreaFlag("widget resize", isOverlay = true, widgets { it.copy(showWidgetResizeDialog = true) }),
        AreaFlag(
            "widget stack sheet",
            isOverlay = true,
            widgets { it.copy(activeWidgetStackBottomSheet = WidgetStackBottomSheetState(1, "s")) }
        ),
        AreaFlag("pending widget", isOverlay = false, widgets { it.copy(pendingWidgetId = 7) }),
        AreaFlag("clock font", isOverlay = false, clock { it.copy(clockFontFamily = "Montserrat") }),
        AreaFlag("widget row off", isOverlay = false, widgets { it.copy(isWidgetRowEnabled = false) }),
    )

    private val blocking = OnboardingUiState(stage = OnboardingStage.WELCOME)

    private fun home(flag: AreaFlag, isDrawerOpen: Boolean, isBlocked: Boolean): HomeAreas = flag.apply(
        HomeAreas(
            MainUiState(onboarding = if (isBlocked) blocking else OnboardingUiState()),
            drawer = DrawerUiState(isAllAppsDrawerOpen = isDrawerOpen)
        )
    )

    @Test
    fun `every mix of area flags, drawer and onboarding gives the same overlay answers`() {
        for (flag in flags) {
            for (isDrawerOpen in listOf(false, true)) {
                for (isBlocked in listOf(false, true)) {
                    val state = home(flag, isDrawerOpen, isBlocked)
                    val case = "${flag.name}, drawer=$isDrawerOpen, blocked=$isBlocked"
                    val isHomeOverlay = flag.isOverlay || isDrawerOpen
                    assertEquals(case, isHomeOverlay, state.isHomeOverlayActive)
                    assertEquals(case, isHomeOverlay || isBlocked, state.isOverlayActive)
                    assertEquals(case, !isHomeOverlay && !isBlocked, state.canShowUpdatePrompt)
                    assertEquals(case, isDrawerOpen && !flag.isOverlay && !isBlocked, state.isScrubberEdgeActive)
                }
            }
        }
    }

    @Test
    fun `the clock editor, the widget picker and a widget being bound count as a task editor`() {
        assertTrue(HomeAreas(clock = ClockUiState(showEditClockBottomSheet = true)).isTaskEditorOpen)
        assertTrue(HomeAreas(widgets = WidgetsUiState(showWidgetPicker = true)).isTaskEditorOpen)
        assertTrue(HomeAreas(widgets = WidgetsUiState(pendingWidgetId = 3)).isTaskInProgress)
        assertFalse(HomeAreas(widgets = WidgetsUiState(showWidgetPopup = true)).isTaskEditorOpen)
        assertFalse(HomeAreas(clock = ClockUiState(clockFontFamily = "Montserrat")).isTaskInProgress)
    }

    @Test
    fun `the widget task is met by a widget group with widgets in its stack`() {
        val group = LauncherItemState(id = "g", type = LauncherItemType.WIDGET_LIST)
        val withWidget = HomeAreas(
            main = MainUiState(gridItems = listOf(group)),
            widgets = WidgetsUiState(widgetStacks = mapOf("g" to listOf(1)))
        )

        assertTrue(withWidget.meetsRequirement(OnboardingTask.ADD_WIDGET))
        assertFalse(withWidget.copy(widgets = WidgetsUiState()).meetsRequirement(OnboardingTask.ADD_WIDGET))
    }

    @Test
    fun `opening the clock editor ends the hold demo of the clock step`() {
        val demo = OnboardingUiState(
            stage = OnboardingStage.CHECKLIST,
            pendingTask = OnboardingTask.ADD_CLOCK,
            isChecklistExpanded = false,
            holdDemoItemId = "clock"
        )
        val previous = MainUiState(onboarding = demo)

        assertEquals("clock", OnboardingReducer.reduce(previous, previous).onboarding.holdDemoItemId)
        val editorOpen = HomeAreas(previous, clock = ClockUiState(showEditClockBottomSheet = true))
        val opened = OnboardingReducer.reduce(previous, previous, isAreaEditorOpen = editorOpen.isAreaTaskEditorOpen)
        assertNull(opened.onboarding.holdDemoItemId)
    }
}
