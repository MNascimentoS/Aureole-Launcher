package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.designsystem.model.GlassLevel

/**
 * The appearance area of the home: theme, font, dynamic and seed colors, glass, themed icons, the sheet handle,
 * the corner radius and the header offset.
 */
data class AppearanceUiState(
    val isDynamicWallpaperEnabled: Boolean = false,
    val manualSeedColor: Int = SettingsRepository.DEFAULT_SEED_COLOR,
    val selectedThemeName: String = "Frostbite",
    val selectedFontName: String = "Istok Web",
    val isHazeEnabled: Boolean = true,
    val isHazeSupported: Boolean = true,
    val hazeOpacity: Float = 0.5f,
    val glassLevel: GlassLevel = GlassLevel.MEDIUM,
    val isThemedAppIconsEnabled: Boolean = false,
    val isSheetHandleHidden: Boolean = false,
    val headerOffsetPercent: Int = 10,
    val cornerRadiusDp: Int = SettingsRepository.DEFAULT_CORNER_RADIUS_DP
)
