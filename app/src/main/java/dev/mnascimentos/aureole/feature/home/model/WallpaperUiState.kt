package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments

/** The wallpaper area of the home: the photo set as background and how it is fitted and adjusted. */
data class WallpaperUiState(
    val isCustomWallpaperSet: Boolean = false,
    val customWallpaperPath: String? = null,
    val wallpaperScaleType: String = "Crop",
    val wallpaperAdjustments: WallpaperAdjustments = WallpaperAdjustments.DEFAULT
)
