package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The helpers that read more than one area of the home give the same answer for every mix of the drawer, the
 * search, the release notes, the settings dialog, the wallpaper and the onboarding.
 */
class DrawerSystemHelpersParityTest {

    /** A flag of the home; [isOverlay] is whether it covers the home besides the drawer. */
    private class Flag(val name: String, val isOverlay: Boolean, val apply: (HomeAreas) -> HomeAreas)

    private val flags = listOf(
        Flag("nothing", isOverlay = false) { it },
        Flag("search", isOverlay = true, drawerChange { it.copy(searchQuery = "a") }),
        Flag("release notes", isOverlay = true, systemChange { it.copy(showReleaseNotesBottomSheet = true) }),
        Flag("update dialog", isOverlay = false, systemChange { it.copy(showUpdateAvailableDialog = true) }),
        Flag("left handed", isOverlay = false, systemChange { it.copy(isLeftHandedMode = true) }),
        Flag("wallpaper", isOverlay = false) { it.copy(wallpaper = WallpaperUiState(isCustomWallpaperSet = true)) },
        Flag("scrubber off", isOverlay = false, drawerChange { it.copy(isAlphabetScrubberDisabled = true) }),
    )

    private val blocking = OnboardingUiState(stage = OnboardingStage.WELCOME)

    @Test
    fun `every mix of drawer, system flags, settings dialog and onboarding gives the same answers`() {
        for (flag in flags) {
            for (isDrawerOpen in listOf(false, true)) {
                for (isSettingsDialog in listOf(false, true)) {
                    for (isBlocked in listOf(false, true)) {
                        val state = flag.apply(
                            HomeAreas(
                                MainUiState(
                                    showSettingsDialog = isSettingsDialog,
                                    onboarding = if (isBlocked) blocking else OnboardingUiState()
                                ),
                                drawer = DrawerUiState(isAllAppsDrawerOpen = isDrawerOpen)
                            )
                        )
                        val case = "${flag.name}, drawer=$isDrawerOpen, settings=$isSettingsDialog, blocked=$isBlocked"
                        val isHomeOverlay = flag.isOverlay || isDrawerOpen
                        assertEquals(case, isHomeOverlay, state.isHomeOverlayActive)
                        assertEquals(case, isHomeOverlay || isBlocked, state.isOverlayActive)
                        assertEquals(
                            case,
                            !isHomeOverlay && !isSettingsDialog && !isBlocked,
                            state.canShowUpdatePrompt
                        )
                        assertEquals(case, isDrawerOpen && !flag.isOverlay && !isBlocked, state.isScrubberEdgeActive)
                    }
                }
            }
        }
    }
}
