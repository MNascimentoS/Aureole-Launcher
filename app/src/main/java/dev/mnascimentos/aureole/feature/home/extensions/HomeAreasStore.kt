package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the areas of the home, one flow each, and changes them together. An area that a change leaves equal
 * does not emit, so a view that reads only the clock is the only one to redraw when only the clock changes.
 * [reduceMain] turns the main state of a change into the one published (the onboarding rules); the raw
 * updates skip it.
 */
class HomeAreasStore(
    private val reduceMain: (previous: HomeAreas, next: HomeAreas) -> MainUiState = { _, next -> next.main }
) {
    private val lock = Any()
    private val main = MutableStateFlow(MainUiState())
    private val clock = MutableStateFlow(ClockUiState())
    private val widgets = MutableStateFlow(WidgetsUiState())
    private val groups = MutableStateFlow(GroupsUiState())
    private val appearance = MutableStateFlow(AppearanceUiState())

    val mainState: StateFlow<MainUiState> = main.asStateFlow()
    val clockState: StateFlow<ClockUiState> = clock.asStateFlow()
    val widgetsState: StateFlow<WidgetsUiState> = widgets.asStateFlow()
    val groupsState: StateFlow<GroupsUiState> = groups.asStateFlow()
    val appearanceState: StateFlow<AppearanceUiState> = appearance.asStateFlow()

    /** Every area as it is now. */
    val value: HomeAreas
        get() = HomeAreas(main.value, clock.value, widgets.value, groups.value, appearance.value)

    /** Applies [transform] to all the areas at once, through [reduceMain]; returns the areas before it. */
    fun update(transform: (HomeAreas) -> HomeAreas): HomeAreas = synchronized(lock) {
        val previous = value
        val next = transform(previous)
        publishAreas(next)
        main.value = reduceMain(previous, next)
        previous
    }

    /** Applies [transform] to all the areas at once, without [reduceMain]. */
    fun updateRaw(transform: (HomeAreas) -> HomeAreas) {
        synchronized(lock) {
            val next = transform(value)
            publishAreas(next)
            main.value = next.main
        }
    }

    /** Every area but the main one, which each update publishes on its own terms. */
    private fun publishAreas(next: HomeAreas) {
        clock.value = next.clock
        widgets.value = next.widgets
        groups.value = next.groups
        appearance.value = next.appearance
    }
}
