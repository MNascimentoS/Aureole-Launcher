package dev.mnascimentos.aureole.feature.home.components.containers.folder

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.appitem.AureoleAppIcon
import dev.mnascimentos.aureole.composable.appitem.model.AureoleAppIconParams
import dev.mnascimentos.aureole.composable.dialogs.folderOwnColor
import dev.mnascimentos.aureole.composable.dialogs.model.FolderButtonMetrics
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.core.designsystem.utils.glassBlurRadius
import dev.mnascimentos.aureole.core.designsystem.utils.glassSurface
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.GridFolderPopupParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.showsEmptyFolderHint
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.showsOpenedFolderTitle
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions

private const val GRID_COLUMNS = 4
private const val WIDGETS_ITEM_KEY = "opened_folder_widgets"

/** App names go over the glass: the tint keeps them legible on any wallpaper. */
private const val POPUP_GLASS_ALPHA = 0.72f

@NonRestartableComposable
@Composable
fun GridFolderPopup(
    params: GridFolderPopupParams,
    modifier: Modifier = Modifier
) {
    GridFolderContainer(params = params, modifier = modifier.fillMaxWidth())
}

@Composable
private fun GridFolderContainer(
    params: GridFolderPopupParams,
    modifier: Modifier = Modifier
) {
    val effectiveHazeState = params.hazeState ?: LocalHazeState.current
    val containerShape = RoundedCornerShape(AureoleDS.dimens.radiusLarge)

    val ownColor = folderOwnColor(params.folder)
    val surface = if (ownColor != null) {
        // The folder's own color fills the popup, opaque and without the glass.
        Modifier.clip(containerShape).background(ownColor)
    } else if (params.isHazeEnabled && effectiveHazeState != null) {
        Modifier
            .glassSurface(
                hazeState = effectiveHazeState,
                blurRadius = glassBlurRadius(FolderPopupMetrics.HazeBlurRadius),
                tint = AureoleDS.colors.surface.copy(alpha = POPUP_GLASS_ALPHA),
                shape = containerShape
            )
            .clip(containerShape)
    } else {
        Modifier.clip(containerShape).background(AureoleDS.colors.surface)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(surface)
            .padding(AureoleDS.dimens.medium),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // With widgets the folder has no title: the carousel starts right at the popup's padding.
        if (showsOpenedFolderTitle(params.folder.name, params.widgets?.widgetIds?.size ?: 0)) {
            Text(
                text = params.folder.name,
                style = AureoleDS.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = AureoleDS.colors.onSurfaceHigh,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = AureoleDS.dimens.medium)
            )
        }
        if (showsEmptyFolderHint(params.appsInFolder.size, params.widgets?.widgetIds?.size ?: 0)) {
            EmptyFolderGridContent(onAddApps = params.actions.onAddApps)
        } else {
            // With widgets the carousel and the apps scroll together within the same height limit.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = FolderPopupMetrics.HeightMax)
            ) {
                PopulatedFolderGrid(
                    params = params,
                    appsInFolder = params.appsInFolder,
                    actions = params.actions
                )
            }
        }
    }
}

@Composable
private fun EmptyFolderGridContent(onAddApps: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AureoleDS.dimens.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.medium)
    ) {
        Text(
            text = stringResource(R.string.home_folder_picker_empty),
            style = AureoleDS.typography.bodyMedium,
            color = AureoleDS.colors.onSurfaceMedium
        )
        Button(
            onClick = onAddApps,
            shape = RoundedCornerShape(AureoleDS.dimens.radiusFull)
        ) {
            Text(stringResource(R.string.home_folder_add_apps))
        }
    }
}

@Composable
private fun PopulatedFolderGrid(
    params: GridFolderPopupParams,
    appsInFolder: List<AppInfo>,
    actions: FolderPopupActions
) {
    val homeActions = LocalHomeActions.current
    val widgets = params.widgets
    val gridPadding = AureoleDS.dimens.xSmall
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        // The carousel starts right under the title, as wide as the popup's content.
        contentPadding = PaddingValues(
            start = gridPadding,
            end = gridPadding,
            bottom = gridPadding,
            top = if (widgets != null) AureoleDS.dimens.zero else gridPadding
        ),
        horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.medium),
        verticalArrangement = Arrangement.spacedBy(FolderButtonMetrics.GridGap),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (widgets != null) {
            item(key = WIDGETS_ITEM_KEY, span = { GridItemSpan(maxLineSpan) }, contentType = WIDGETS_ITEM_KEY) {
                OpenedFolderWidgetCarousel(params = widgets, modifier = Modifier.outsetHorizontally(gridPadding))
            }
        }
        items(
            items = appsInFolder,
            key = { it.packageName },
            contentType = { "opened_folder_app_grid" }
        ) { app ->
            OpenedFolderSamsungGridAppItem(
                app = app,
                onClick = { actions.onAppClick(app) },
                onLongClick = { homeActions.onOpenFolderAppBottomSheet(app, params.folder) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OpenedFolderSamsungGridAppItem(
    app: AppInfo,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val appearance = homeAppearanceState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = AureoleDS.dimens.minTouchTarget, minHeight = AureoleDS.dimens.minTouchTarget)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = AureoleDS.dimens.xxSmall)
    ) {
        AureoleAppIcon(
            app = app,
            size = FolderButtonMetrics.SmallSize,
            params = AureoleAppIconParams(
                isThemed = appearance.isThemedAppIconsEnabled,
                showThemedBox = false,
                legacyShape = RoundedCornerShape(AureoleDS.dimens.radiusMedium),
                contentDescription = app.label
            )
        )
        Spacer(modifier = Modifier.height(AureoleDS.dimens.xxSmall))
        Text(
            text = app.label,
            style = AureoleDS.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Grows the content by [outset] on each side, over the padding of the grid around it. */
private fun Modifier.outsetHorizontally(outset: Dp): Modifier = layout { measurable, constraints ->
    val extra = outset.roundToPx() * 2
    val width = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

@AureolePreview
@Composable
private fun GridFolderPopupPreview() {
    AureoleLauncherTheme {
        GridFolderPopup(
            params = GridFolderPopupParams(
                folder = AppFolder(id = "1", panelId = "1", name = "Preview Folder"),
                appsInFolder = emptyList(),
                actions = FolderPopupActions(onDismiss = {}, onAppClick = {}),
                hazeState = null,
                isHazeEnabled = false
            )
        )
    }
}
