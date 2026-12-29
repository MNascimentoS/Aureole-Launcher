package dev.mnascimentos.aureole.composable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.showsSheetLogo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreaStates
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState

val LocalHomeUiState = staticCompositionLocalOf { MainUiState() }

/** The area states of the home; the holder never changes, the views read the area they need from it. */
val LocalHomeAreaStates = staticCompositionLocalOf { HomeAreaStates() }

/** Provides [uiState] with the default areas and the hand mode that the design system and `composable/` read. */
@Composable
fun ProvideHomeUiState(uiState: MainUiState, content: @Composable () -> Unit) {
    ProvideHomeUiState(HomeAreas(main = uiState), content)
}

/**
 * Provides every area of [areas]: the main state with its hand mode, and the clock, widgets, groups and appearance
 * areas, each one as a state of its own.
 */
@Composable
fun ProvideHomeUiState(areas: HomeAreas, content: @Composable () -> Unit) {
    ProvideHomeAreaStates(
        clock = rememberUpdatedState(areas.clock),
        widgets = rememberUpdatedState(areas.widgets),
        groups = rememberUpdatedState(areas.groups),
        appearance = rememberUpdatedState(areas.appearance)
    ) {
        ProvideHomeMainState(areas.main, content)
    }
}

/** Provides another main state, [uiState], with its hand mode; the areas stay the ones of the home. */
@Composable
fun ProvideHomeMainState(uiState: MainUiState, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalHomeUiState provides uiState,
        LocalLeftHanded provides uiState.isLeftHandedMode,
        content = content
    )
}

/** Hands the area states down without reading them, so a change of one area redraws only the views that read it. */
@Composable
fun ProvideHomeAreaStates(
    clock: State<ClockUiState>,
    widgets: State<WidgetsUiState>,
    groups: State<GroupsUiState>,
    appearance: State<AppearanceUiState>,
    content: @Composable () -> Unit
) {
    val states = remember(clock, widgets, groups, appearance) {
        HomeAreaStates(clock = clock, widgets = widgets, groups = groups, appearance = appearance)
    }
    CompositionLocalProvider(LocalHomeAreaStates provides states, content = content)
}

/** The clock area of the home; reading it redraws the caller when the clock changes. */
@Composable
@ReadOnlyComposable
fun homeClockState(): ClockUiState = LocalHomeAreaStates.current.clock.value

/** The widget area of the home; reading it redraws the caller when the widgets change. */
@Composable
@ReadOnlyComposable
fun homeWidgetsState(): WidgetsUiState = LocalHomeAreaStates.current.widgets.value

/** The groups area of the home; reading it redraws the caller when the groups, favorites or folders change. */
@Composable
@ReadOnlyComposable
fun homeGroupsState(): GroupsUiState = LocalHomeAreaStates.current.groups.value

/** The appearance area of the home; reading it redraws the caller when the appearance changes. */
@Composable
@ReadOnlyComposable
fun homeAppearanceState(): AppearanceUiState = LocalHomeAreaStates.current.appearance.value

/**
 * [read] of every area of the home, with [main] as the main state: the caller redraws only when the result
 * changes, not on every change of the areas it reads.
 */
@Composable
fun <T> rememberFromHomeAreas(main: MainUiState, read: (HomeAreas) -> T): T {
    val states = LocalHomeAreaStates.current
    val currentMain = rememberUpdatedState(main)
    val currentRead = rememberUpdatedState(read)
    val derived = remember(states) {
        derivedStateOf {
            currentRead.value(
                HomeAreas(
                    main = currentMain.value,
                    clock = states.clock.value,
                    widgets = states.widgets.value,
                    groups = states.groups.value,
                    appearance = states.appearance.value
                )
            )
        }
    }
    return derived.value
}

/** Whether the home's sheets show the Aureole logo in their title: not while the onboarding runs. */
@Composable
@ReadOnlyComposable
fun showsHomeSheetLogo(): Boolean = LocalHomeUiState.current.onboarding.showsSheetLogo
