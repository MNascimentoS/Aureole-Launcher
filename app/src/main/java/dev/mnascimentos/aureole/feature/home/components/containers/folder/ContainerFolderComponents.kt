package dev.mnascimentos.aureole.feature.home.components.containers.folder

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.appitem.AureoleAppIcon
import dev.mnascimentos.aureole.composable.appitem.model.AureoleAppIconParams
import dev.mnascimentos.aureole.composable.dialogs.FolderGlyph
import dev.mnascimentos.aureole.composable.dialogs.folderOwnColor
import dev.mnascimentos.aureole.composable.dialogs.model.FolderButtonMetrics
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.ShortcutType
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.AddNew
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.common.homeHold
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHold
import dev.mnascimentos.aureole.feature.home.components.containers.containerItemColor
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerAppItemParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderButtonParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderConfig
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderItemParams
import dev.mnascimentos.aureole.feature.home.components.containers.itemPadding
import dev.mnascimentos.aureole.feature.home.components.containers.model.ContainerConfig
import dev.mnascimentos.aureole.feature.home.components.quickbutton.QuickButtonGridItem
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.QuickButtonGridItemCallbacks
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.QuickButtonGridItemStyle
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.displayTitle
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.quickButtonGlassOf
import dev.mnascimentos.aureole.feature.home.components.quickbutton.runQuickButtonAction
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions

private const val FOLDER_BG_INACTIVE_ALPHA = 0.85f

@Composable
fun ContainerAddFolderButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBackgroundEnabled: Boolean = false
) {
    val buttonSize = if (isBackgroundEnabled) {
        FolderButtonMetrics.SmallSize
    } else {
        FolderButtonMetrics.MediumSize
    }
    val iconSize = if (isBackgroundEnabled) AureoleDS.dimens.large else AureoleDS.dimens.iconXLarge
    val cornerRadius = AureoleDS.dimens.radiusMedium

    Box(
        modifier = modifier
            .padding(vertical = AureoleDS.dimens.xxSmall)
            .size(buttonSize)
            .clip(RoundedCornerShape(cornerRadius))
            .background(AureoleDS.colors.surfaceVariant.copy(alpha = FOLDER_BG_INACTIVE_ALPHA))
            .clickable(
                onClick = onClick,
                role = Role.Button
            )
            .semantics(mergeDescendants = true) {},
        contentAlignment = Alignment.Center
    ) {
        AureoleDS.icons.AddNew(
            tint = AureoleDS.colors.onSurfaceMedium,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun ContainerFolderItem(
    params: ContainerFolderItemParams,
    modifier: Modifier = Modifier,
) {
    val folder = params.folder
    val isOpened = params.isOpened
    val config = params.config
    val onFolderClick = params.onFolderClick
    val onLongClick = params.onLongClick

    val showFolderLabels = config.showFolderLabels
    val isGridFolderEnabled = config.isGridFolderEnabled
    val isBackgroundEnabled = config.isBackgroundEnabled
    var itemYInWindow by remember { mutableFloatStateOf(0f) }

    val containerColor by animateColorAsState(
        targetValue = if (isOpened) AureoleDS.colors.onSurfaceHigh else containerItemColor(config.itemColorRef),
        label = "folder_bg"
    )
    val textColor = if (isOpened) {
        AureoleDS.colors.surface
    } else {
        AureoleDS.colors.onSurfaceMedium
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(vertical = config.itemSpacing.itemPadding())
            .widthIn(max = FolderButtonMetrics.ContainerMaxWidth),
    ) {
        ContainerFolderButton(
            params = ContainerFolderButtonParams(
                folder = folder,
                isGridFolderEnabled = isGridFolderEnabled,
                containerColor = containerColor,
                textColor = textColor,
                isBackgroundEnabled = isBackgroundEnabled,
                // Opened, the button is the plain highlight.
                glass = config.itemGlass.takeIf { !isOpened },
                onPositionedY = { y -> itemYInWindow = y },
                onClick = { onFolderClick(folder, itemYInWindow) },
                onLongClick = onLongClick
            )
        )

        if (showFolderLabels) {
            ContainerFolderLabel(name = folder.name)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContainerFolderButton(
    params: ContainerFolderButtonParams,
    modifier: Modifier = Modifier,
) {
    val appearance = homeAppearanceState()
    val uiState = LocalHomeUiState.current
    val showGridPreview = params.folder.displayAsGrid
    val isBackgroundEnabled = params.isBackgroundEnabled
    val onPositionedY = params.onPositionedY
    val onClick = params.onClick
    val onLongClick = params.onLongClick

    val buttonSize = if (isBackgroundEnabled) {
        FolderButtonMetrics.SmallSize
    } else {
        FolderButtonMetrics.MediumSize
    }
    val iconSize = if (isBackgroundEnabled) AureoleDS.dimens.large else AureoleDS.dimens.iconXLarge
    val cornerRadius = AureoleDS.dimens.radiusMedium

    // Tap opens, hold marks and lets go into the menu, a longer hold opens the Customize.
    val hold = rememberHomeHold(onMenu = { onLongClick?.invoke() }, onClick = onClick)
    val customizeHomeLabel = stringResource(R.string.home_menu_customize_home)
    val clickModifier = if (onLongClick != null) {
        Modifier.homeHold(hold, customizeLabel = customizeHomeLabel).semantics(mergeDescendants = true) {}
    } else {
        Modifier.clip(RoundedCornerShape(cornerRadius)).clickable(
            onClick = onClick,
            role = Role.Button
        ).semantics(mergeDescendants = true) {}
    }

    Box(
        modifier = modifier
            // The same square as the apps of the group, also where the group is narrower than the button.
            .sizeIn(maxWidth = buttonSize, maxHeight = buttonSize)
            .aspectRatio(1f)
            .onGloballyPositioned { coordinates ->
                onPositionedY(coordinates.positionInWindow().y)
            }
            .then(clickModifier)
            .containerItemTile(
                color = folderOwnColor(params.folder) ?: params.containerColor,
                // A folder with a color of its own keeps it as it is.
                glass = params.glass.takeIf { folderOwnColor(params.folder) == null },
                shape = RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (showGridPreview) {
            FolderMiniGridPreview(
                folder = params.folder,
                allApps = uiState.apps,
                modifier = Modifier.size(buttonSize),
                isThemed = appearance.isThemedAppIconsEnabled
            )
        } else {
            FolderIconOrTextContent(
                folder = params.folder,
                iconSize = iconSize,
                textColor = params.textColor
            )
        }
    }
}

@Composable
private fun FolderIconOrTextContent(
    folder: AppFolder,
    iconSize: Dp,
    textColor: Color
) {
    FolderGlyph(
        folder = folder,
        size = iconSize,
        tint = textColor,
        letterStyle = AureoleDS.typography.titleLarge
    )
}

@Composable
fun ContainerFolderLabel(
    name: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(top = AureoleDS.dimens.minimal)
    ) {
        AureoleText(
            text = name,
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier.widthIn(max = FolderButtonMetrics.LabelMaxWidth),
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContainerAppItem(
    params: ContainerAppItemParams,
    modifier: Modifier = Modifier,
) {
    val appearance = homeAppearanceState()
    val app = params.app
    val showLabels = params.showLabels
    val onAppClick = params.onAppClick
    val isBackgroundEnabled = params.isBackgroundEnabled
    val onLongClick = params.onLongClick
    val appHold = rememberHomeHold(onMenu = onLongClick, onClick = { onAppClick(app) })

    val uiState = LocalHomeUiState.current
    val buttonSize = if (isBackgroundEnabled) {
        FolderButtonMetrics.SmallSize
    } else {
        FolderButtonMetrics.MediumSize
    }
    val cornerRadius = AureoleDS.dimens.radiusMedium
    val isThemed = appearance.isThemedAppIconsEnabled
    val tileColor = if (isThemed && params.itemColorRef != null) containerItemColor(params.itemColorRef) else null

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(vertical = params.itemSpacing.itemPadding())
            .widthIn(max = FolderButtonMetrics.ContainerMaxWidth),
    ) {
        Box(
            modifier = Modifier
                // A square even where the group is narrower than the button: the icon is never cut by the corners
                // of a box taller than it.
                .sizeIn(maxWidth = buttonSize, maxHeight = buttonSize)
                .aspectRatio(1f)
                .homeHold(appHold, customizeLabel = stringResource(R.string.home_menu_customize_home))
                .semantics(mergeDescendants = true) {}
                // An original icon has no tile behind it and no gap around it: it fills the square. A themed
                // one sits on the background of the items of the group, glass or solid.
                .then(
                    if (tileColor != null) {
                        Modifier
                            .containerItemTile(tileColor, params.itemGlass, RoundedCornerShape(cornerRadius))
                            .padding(AureoleDS.dimens.xSmall)
                    } else {
                        Modifier.clip(RoundedCornerShape(cornerRadius))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            AureoleAppIcon(
                app = app,
                modifier = Modifier.fillMaxSize(),
                params = AureoleAppIconParams(
                    isThemed = isThemed,
                    showThemedBox = false,
                    contentDescription = app.label
                )
            )
        }

        if (showLabels) {
            ContainerFolderLabel(name = app.label)
        }
    }
}

@Composable
fun ContainerQuickButtonItem(
    quickButtonModel: QuickButtonModel,
    config: ContainerConfig,
    modifier: Modifier = Modifier
) {
    val appearance = homeAppearanceState()
    val actions = LocalHomeActions.current
    val uiState = LocalHomeUiState.current
    val context = LocalContext.current

    val isBackgroundEnabled = config.isBackgroundEnabled
    val buttonSize = if (isBackgroundEnabled) {
        FolderButtonMetrics.SmallSize
    } else {
        FolderButtonMetrics.MediumSize
    }
    val cornerRadius = AureoleDS.dimens.radiusMedium

    val appInfo = remember(quickButtonModel.shortcuts.click, uiState.apps) {
        if (quickButtonModel.shortcuts.click.type == ShortcutType.OPEN_APP) {
            uiState.apps.find { it.packageName == quickButtonModel.shortcuts.click.target }
        } else {
            null
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(vertical = config.itemSpacing.itemPadding())
            .widthIn(max = FolderButtonMetrics.ContainerMaxWidth),
    ) {
        Box(
            modifier = Modifier
                .size(buttonSize)
                .semantics(mergeDescendants = true) {}
        ) {
            QuickButtonGridItem(
                model = quickButtonModel,
                callbacks = QuickButtonGridItemCallbacks(
                    onAction = { runQuickButtonAction(context, actions, it) },
                    onLongPress = { actions.onOpenQuickButtonSettings(quickButtonModel.id) }
                ),
                style = QuickButtonGridItemStyle(
                    shape = RoundedCornerShape(cornerRadius),
                    appInfo = appInfo,
                    glass = quickButtonGlassOf(config.hazeState, appearance.isHazeEnabled, appearance.hazeOpacity)
                )
            )
        }

        if (quickButtonModel.appearance.showLabel) {
            ContainerFolderLabel(name = quickButtonModel.displayTitle(appInfo?.label))
        } else if (config.showFolderLabels) {
            ContainerFolderLabel(name = quickButtonModel.displayTitle(appInfo?.label))
        }
    }
}

@AureolePreview
@Composable
private fun ContainerFolderItemPreview() {
    val sampleFolder = AppFolder(id = "f1", name = "Social")
    AureoleLauncherTheme {
        ContainerFolderItem(
            params = ContainerFolderItemParams(
                folder = sampleFolder,
                isOpened = false,
                config = ContainerFolderConfig(showFolderLabels = true, isGridFolderEnabled = false),
                onFolderClick = { _, _ -> }
            )
        )
    }
}
