package dev.mnascimentos.aureole.composable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.showsSheetLogo
import dev.mnascimentos.aureole.feature.home.model.HomeAreaStates
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.areasWith

val LocalHomeUiState = staticCompositionLocalOf { MainUiState() }

/** The area states of the home; the holder never changes, the views read the area they need from it. */
val LocalHomeAreaStates = staticCompositionLocalOf { HomeAreaStates() }

/** Provides [uiState] with the default areas, right-handed. */
@Composable
fun ProvideHomeUiState(uiState: MainUiState, content: @Composable () -> Unit) {
    ProvideHomeUiState(HomeAreas(main = uiState), content)
}

/**
 * Provides every area of [areas], each one as a state of its own, and the hand mode of its system area that the
 * design system and `composable/` read.
 */
@Composable
fun ProvideHomeUiState(areas: HomeAreas, content: @Composable () -> Unit) {
    ProvideHomeAreaStates(rememberHomeAreaStates(areas)) {
        ProvideHomeMainState(areas.main, content)
    }
}

/** Provides another main state, [uiState]; the areas and the hand mode stay the ones of the home. */
@Composable
fun ProvideHomeMainState(uiState: MainUiState, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHomeUiState provides uiState, content = content)
}

/**
 * Hands the area [states] down without reading them, so a change of one area redraws only the views that read it.
 * Only the hand mode is read here, from the system area, for the design system and `composable/`.
 */
@Composable
fun ProvideHomeAreaStates(states: HomeAreaStates, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHomeAreaStates provides states) {
        ProvideHomeHandMode(content)
    }
}

/** Provides the hand mode of the system area of [LocalHomeAreaStates] to the design system and `composable/`. */
@Composable
fun ProvideHomeHandMode(content: @Composable () -> Unit) {
    val system = LocalHomeAreaStates.current.system
    CompositionLocalProvider(LocalLeftHanded provides system.value.isLeftHandedMode, content = content)
}

/** Every area of [areas] (but the main state) as a state that follows it, in a holder that stays the same. */
@Composable
fun rememberHomeAreaStates(areas: HomeAreas): HomeAreaStates {
    val clock = rememberUpdatedState(areas.clock)
    val widgets = rememberUpdatedState(areas.widgets)
    val groups = rememberUpdatedState(areas.groups)
    val appearance = rememberUpdatedState(areas.appearance)
    val wallpaper = rememberUpdatedState(areas.wallpaper)
    val drawer = rememberUpdatedState(areas.drawer)
    val system = rememberUpdatedState(areas.system)
    return remember(clock, widgets, groups, appearance, wallpaper, drawer, system) {
        HomeAreaStates(clock, widgets, groups, appearance, wallpaper, drawer, system)
    }
}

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
        derivedStateOf { currentRead.value(states.areasWith(currentMain.value)) }
    }
    return derived.value
}

/** Whether the home's sheets show the Aureole logo in their title: not while the onboarding runs. */
@Composable
@ReadOnlyComposable
fun showsHomeSheetLogo(): Boolean = LocalHomeUiState.current.onboarding.showsSheetLogo
