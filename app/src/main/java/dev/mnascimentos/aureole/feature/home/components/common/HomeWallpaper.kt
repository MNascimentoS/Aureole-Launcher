package dev.mnascimentos.aureole.feature.home.components.common

import androidx.compose.runtime.Composable
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.homeWallpaperState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState

/** The wallpaper of the home, from its wallpaper area; only this redraws when that area changes. */
@Composable
fun HomeWallpaper(hazeState: HazeState, wallpaper: WallpaperUiState = homeWallpaperState()) {
    WallpaperBackground(
        customWallpaperPath = wallpaper.customWallpaperPath.takeIf { wallpaper.isCustomWallpaperSet },
        wallpaperScaleType = wallpaper.wallpaperScaleType,
        adjustments = wallpaper.wallpaperAdjustments,
        hazeState = hazeState
    )
}
