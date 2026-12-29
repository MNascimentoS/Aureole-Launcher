package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.core.graphics.drawable.toDrawable
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.composable.dialogs.folderOwnColor
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.components.AureolePopupBox
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.GridFolderPopupParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderPopupConfig
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderWidgetMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderWidgetsParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.showsOpenedFolderTitle
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * The opened folder. Expanded ([dev.mnascimentos.aureole.core.data.model.AppFolder.opensExpanded]) is a
 * centered popup with the apps; list mode is anchored near the folder by the caller. The folder's widgets, if any,
 * sit on top of the apps in both modes. Adding apps and
 * editing the folder live in the folder menu (long press on the folder), not here.
 */
@Composable
fun OpenedFolderPopup(
    config: OpenedFolderPopupConfig,
    modifier: Modifier = Modifier
) {
    val folder = config.folder
    val isGridMode = folder.opensExpanded

    val appsInFolder = remember(folder, config.allApps) {
        folder.appPackageNames.mapNotNull { pkgName ->
            config.allApps.find { it.packageName == pkgName }
        }
    }

    val widgets = rememberOpenedFolderWidgets(folder, config.appWidgetHost)

    if (isGridMode) {
        GridFolderPopup(
            params = GridFolderPopupParams(
                folder = folder,
                appsInFolder = appsInFolder,
                actions = config.actions,
                hazeState = config.hazeState,
                isHazeEnabled = true,
                widgets = widgets
            ),
            modifier = modifier
        )
    } else {
        ListFolderPopupBox(config = config, appsInFolder = appsInFolder, widgets = widgets, modifier = modifier)
    }
}

@Composable
private fun ListFolderPopupBox(
    config: OpenedFolderPopupConfig,
    appsInFolder: List<AppInfo>,
    widgets: OpenedFolderWidgetsParams?,
    modifier: Modifier = Modifier
) {
    val homeActions = LocalHomeActions.current
    // With widgets the list keeps its place next to the folder at its widest, so the carousel gets 16 dp on each side.
    val width = if (widgets != null) {
        Modifier.width(FolderPopupMetrics.WidthMax)
    } else {
        Modifier.widthIn(min = FolderPopupMetrics.WidthMin, max = FolderPopupMetrics.WidthMax)
    }

    AureolePopupBox(
        hazeState = null,
        // The folder's own color, opaque, fills the list too; without one it stays the theme surface.
        containerColor = folderOwnColor(config.folder),
        modifier = modifier
            .then(width)
            .heightIn(max = FolderPopupMetrics.HeightMax)
    ) {
        // With widgets the list has no title: the carousel starts at the popup's 16 dp padding.
        if (showsOpenedFolderTitle(config.folder.name, widgets?.widgetIds?.size ?: 0)) {
            Text(
                text = config.folder.name,
                style = AureoleDS.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = AureoleDS.colors.onSurfaceHigh,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AureoleDS.dimens.small, bottom = AureoleDS.dimens.xSmall)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AureoleDS.dimens.small,
                    end = AureoleDS.dimens.small,
                    top = if (widgets != null) AureoleDS.dimens.medium else AureoleDS.dimens.xSmall,
                    bottom = AureoleDS.dimens.xSmall
                )
        ) {
            OpenedFolderAppList(
                appsInFolder = appsInFolder,
                onAppClick = config.actions.onAppClick,
                onAppLongClick = { app -> homeActions.onOpenFolderAppBottomSheet(app, config.folder) },
                header = widgets?.let { params ->
                    {
                        // In the list the carousel has a fixed height, 16 dp from each side of the popup.
                        OpenedFolderWidgetCarousel(
                            params = params.copy(heightDp = OpenedFolderWidgetMetrics.LIST_HEIGHT_DP),
                            dotsGap = AureoleDS.dimens.smallCompact,
                            modifier = Modifier.padding(
                                start = AureoleDS.dimens.medium - AureoleDS.dimens.small,
                                end = AureoleDS.dimens.medium - AureoleDS.dimens.small,
                                bottom = AureoleDS.dimens.xSmall
                            )
                        )
                    }
                }
            )
        }
    }
}

@AureolePreview
@Composable
private fun OpenedFolderPopupPreview() {
    val mockApp = AppInfo(
        label = "Chat",
        packageName = "com.example.chat",
        componentName = ComponentName("com.example.chat", "MainActivity"),
        icon = 0xFF1B65C0.toInt().toDrawable()
    )
    val mockFolder = AppFolder(
        id = "1",
        name = "Social",
        appPackageNames = listOf(mockApp.packageName)
    )
    val actions = FolderPopupActions(onDismiss = {}, onAppClick = {})

    AureoleLauncherTheme {
        ProvideHomeUiState(MainUiState()) {
            OpenedFolderPopup(
                config = OpenedFolderPopupConfig(
                    folder = mockFolder,
                    allApps = listOf(mockApp),
                    actions = actions
                )
            )
        }
    }
}
