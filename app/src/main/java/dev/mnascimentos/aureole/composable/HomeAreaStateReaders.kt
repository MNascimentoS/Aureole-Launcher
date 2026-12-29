package dev.mnascimentos.aureole.composable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState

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

/** The wallpaper area of the home; reading it redraws the caller when the wallpaper changes. */
@Composable
@ReadOnlyComposable
fun homeWallpaperState(): WallpaperUiState = LocalHomeAreaStates.current.wallpaper.value

/** The apps drawer area of the home; reading it redraws the caller when the drawer, its search or gestures change. */
@Composable
@ReadOnlyComposable
fun homeDrawerState(): DrawerUiState = LocalHomeAreaStates.current.drawer.value

/** The system area of the home; reading it redraws the caller when the update, notes or hand mode change. */
@Composable
@ReadOnlyComposable
fun homeSystemState(): SystemUiState = LocalHomeAreaStates.current.system.value
