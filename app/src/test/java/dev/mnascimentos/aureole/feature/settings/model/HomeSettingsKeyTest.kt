package dev.mnascimentos.aureole.feature.settings.model

import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.designsystem.model.GlassLevel
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HomeSettingsKeyTest {

    private val base = SettingsUiState()

    @Test
    fun `when the look changes, the key changes`() {
        listOf(
            base.copy(selectedThemeName = "Abyss"),
            base.copy(selectedFontName = "Inter"),
            base.copy(isThemedAppIconsEnabled = !base.isThemedAppIconsEnabled),
            base.copy(isSheetHandleHidden = !base.isSheetHandleHidden),
            base.copy(isCustomWallpaperSet = !base.isCustomWallpaperSet),
            base.copy(customWallpaperPath = "/photo.jpg"),
            base.copy(wallpaperScaleType = "Fit"),
            base.copy(manualSeedColor = base.manualSeedColor + 1),
            base.copy(cornerRadiusDp = base.cornerRadiusDp + 1),
            base.copy(isHazeEnabled = !base.isHazeEnabled),
            base.copy(hazeOpacity = base.hazeOpacity / 2),
            base.copy(hazeBlurLevel = GlassLevel.NONE),
            base.copy(homeButtonOpensAllApps = !base.homeButtonOpensAllApps),
            base.copy(isLeftHandedMode = !base.isLeftHandedMode),
            base.copy(isAlphabetScrubberDisabled = !base.isAlphabetScrubberDisabled),
            base.copy(isAllAppsShownWhileScrubbing = !base.isAllAppsShownWhileScrubbing),
            base.copy(isSwipeUpAllAppsEnabled = !base.isSwipeUpAllAppsEnabled),
            base.copy(isSwipeDownNotificationsEnabled = !base.isSwipeDownNotificationsEnabled),
            base.copy(headerOffsetPercent = base.headerOffsetPercent + 1)
        ).forEach { assertNotEquals(base.homeSettingsKey(), it.homeSettingsKey()) }
    }

    @Test
    fun `when only an undo offer or the apps change, the key stays`() {
        val offered = base.copy(undoSnackbar = UndoSnackbarState(id = 1L, message = TextResource.Raw("x")))

        assertEquals(base.homeSettingsKey(), offered.homeSettingsKey())
        assertEquals(base.homeSettingsKey(), base.copy(allApps = emptyList()).homeSettingsKey())
    }
}
