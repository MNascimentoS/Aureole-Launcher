package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import androidx.compose.ui.graphics.Color
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.CONTAINER_ITEM_THEME_REF
import dev.mnascimentos.aureole.core.data.model.ClockCardFill
import dev.mnascimentos.aureole.core.data.model.ContainerItemSpacing
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef

data class ContainerFolderConfig(
    val showFolderLabels: Boolean,
    val isGridFolderEnabled: Boolean,
    val isBackgroundEnabled: Boolean = false,
    /** Background of the folder button when it has no color of its own; null: none. */
    val itemColorRef: ThemeColorRef? = CONTAINER_ITEM_THEME_REF,
    val itemSpacing: ContainerItemSpacing = ContainerItemSpacing.NORMAL,
    /** The glass of the background of the item; null: solid. */
    val itemGlass: ContainerItemGlass? = null,
)

/** The glass behind an item of a group: where it blurs from, and how much of its color tints it. */
data class ContainerItemGlass(val hazeState: HazeState, val tintAlpha: Float)

/**
 * The glass of the items of a group, or null for solid: glass is the group's pick ([fill]) over the glass of the
 * launcher ([isLauncherGlass]), and never where the device cannot blur ([isHazeSupported]) or there is nothing to
 * blur from ([hazeState]).
 */
fun containerItemGlassOf(
    fill: ClockCardFill,
    hazeState: HazeState?,
    isHazeSupported: Boolean,
    isLauncherGlass: Boolean,
    tintAlpha: Float
): ContainerItemGlass? =
    hazeState?.takeIf { isHazeSupported && fill.isGlass(isLauncherGlass) }?.let { ContainerItemGlass(it, tintAlpha) }

data class ContainerFolderButtonParams(
    val folder: AppFolder,
    val isGridFolderEnabled: Boolean,
    val containerColor: Color,
    val textColor: Color,
    val isBackgroundEnabled: Boolean = false,
    val glass: ContainerItemGlass? = null,
    val onPositionedY: (Float) -> Unit = {},
    val onClick: () -> Unit = {},
    val onLongClick: (() -> Unit)? = null,
)

data class ContainerFolderItemParams(
    val folder: AppFolder,
    val isOpened: Boolean,
    val config: ContainerFolderConfig,
    val onFolderClick: (AppFolder, Float) -> Unit,
    val onLongClick: (() -> Unit)? = null,
)

data class ContainerAppItemParams(
    val app: AppInfo,
    val showLabels: Boolean,
    val onAppClick: (AppInfo) -> Unit,
    val isBackgroundEnabled: Boolean = false,
    val onLongClick: () -> Unit = {},
    val itemSpacing: ContainerItemSpacing = ContainerItemSpacing.NORMAL,
    /** Background behind a themed icon; null: none. An original icon fills its square and has none. */
    val itemColorRef: ThemeColorRef? = CONTAINER_ITEM_THEME_REF,
    val itemGlass: ContainerItemGlass? = null,
)

data class ContainerFolderBottomSheetParams(
    val onEditShortcuts: () -> Unit,
    val onRename: () -> Unit,
    val onIcon: () -> Unit,
    val onRemoveFolder: () -> Unit,
    val onOpenContainerSettings: () -> Unit,
    val onOpenSettings: (() -> Unit)? = null,
    /** The folder the sheet is about: its name is the title and its icon sits before it (D-01). */
    val folder: AppFolder? = null,
)
