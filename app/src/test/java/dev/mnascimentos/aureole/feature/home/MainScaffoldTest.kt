package dev.mnascimentos.aureole.feature.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreaStates
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.homeAreaStatesOf
import dev.mnascimentos.aureole.feature.home.model.toAreaStates
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainScaffoldTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `when rendering MainScaffold with default state, should render home screen`() {
        val uiState = MainUiState()

        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeUiState provides uiState,
                    LocalLeftHanded provides SystemUiState().isLeftHandedMode,
                    LocalHomeActions provides createDefaultHomeScreenActions()
                ) {
                    MainScaffold(
                        appWidgetHost = null,
                        onWidgetSelected = {}
                    )
                }
            }
        }
    }

    @Test
    fun `when showWidgetPicker is true, should render widget picker overlay`() {
        val widgets = WidgetsUiState(showWidgetPicker = true)

        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeAreaStates provides HomeAreaStates(widgets = remember { mutableStateOf(widgets) }),
                    LocalHomeActions provides createDefaultHomeScreenActions()
                ) {
                    MainScaffold(
                        appWidgetHost = null,
                        onWidgetSelected = {}
                    )
                }
            }
        }
    }

    @Test
    fun `when showFavoritePickerDialog is true, should render favorite picker overlay`() {
        val uiState = MainUiState()
        val groups = GroupsUiState(showFavoritePickerDialog = true)

        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeUiState provides uiState,
                    LocalHomeAreaStates provides homeAreaStatesOf(groups = groups),
                    LocalLeftHanded provides SystemUiState().isLeftHandedMode,
                    LocalHomeActions provides createDefaultHomeScreenActions()
                ) {
                    MainScaffold(
                        appWidgetHost = null,
                        onWidgetSelected = {}
                    )
                }
            }
        }
    }

    @Test
    fun `when showUpdateAvailableDialog is true, should render update available overlay`() {
        val uiState = MainUiState()
        val uiStateAreas = HomeAreas(uiState, system = SystemUiState(showUpdateAvailableDialog = true))

        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeUiState provides uiState,
                    LocalHomeAreaStates provides uiStateAreas.toAreaStates(),
                    LocalLeftHanded provides uiStateAreas.system.isLeftHandedMode,
                    LocalHomeActions provides createDefaultHomeScreenActions()
                ) {
                    MainScaffold(
                        appWidgetHost = null,
                        onWidgetSelected = {}
                    )
                }
            }
        }
    }

    @Test
    fun `when showUpdateDownloadedDialog is true, should render update downloaded overlay`() {
        val uiState = MainUiState()
        val uiStateAreas = HomeAreas(uiState, system = SystemUiState(showUpdateDownloadedDialog = true))

        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeUiState provides uiState,
                    LocalHomeAreaStates provides uiStateAreas.toAreaStates(),
                    LocalLeftHanded provides uiStateAreas.system.isLeftHandedMode,
                    LocalHomeActions provides createDefaultHomeScreenActions()
                ) {
                    MainScaffold(
                        appWidgetHost = null,
                        onWidgetSelected = {}
                    )
                }
            }
        }
    }

    @Test
    fun `when showReleaseNotesBottomSheet is true, should render release notes overlay`() {
        val uiState = MainUiState()
        val uiStateAreas = HomeAreas(uiState, system = SystemUiState(showReleaseNotesBottomSheet = true))

        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeUiState provides uiState,
                    LocalHomeAreaStates provides uiStateAreas.toAreaStates(),
                    LocalLeftHanded provides uiStateAreas.system.isLeftHandedMode,
                    LocalHomeActions provides createDefaultHomeScreenActions()
                ) {
                    MainScaffold(
                        appWidgetHost = null,
                        onWidgetSelected = {}
                    )
                }
            }
        }
    }
}
