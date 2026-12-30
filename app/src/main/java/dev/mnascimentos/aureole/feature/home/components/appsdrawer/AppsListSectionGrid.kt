package dev.mnascimentos.aureole.feature.home.components.appsdrawer

import android.content.ComponentName
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.core.graphics.drawable.toDrawable
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.composable.appitem.model.AppItemRowActions
import dev.mnascimentos.aureole.composable.appitem.model.AppItemRowConfig
import dev.mnascimentos.aureole.composable.homeGroupsState
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.components.AureoleDivider
import dev.mnascimentos.aureole.core.designsystem.components.AureoleSectionHeader
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.Logo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.appitem.HomeAppItemRow
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.AppsListMetrics
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.isShownWhileScrubbing
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.launchAppShortcut

fun LazyListScope.appsListItems(
    drawer: DrawerUiState,
    actions: HomeScreenActions,
    scrubLetter: () -> Char? = { null },
) {
    val filteredApps = drawer.filteredApps
    val isSearchQueryBlank = drawer.appliedSearchQuery.isBlank()

    itemsIndexed(
        items = filteredApps,
        key = { _, app -> app.packageName },
        contentType = { _, _ -> "app_item" }
    ) { index, app ->
        val currentLetter = app.firstLetter
        val isFirstOfLetter = (index == 0) || (filteredApps[index - 1].firstLetter != currentLetter)

        ScrubEntry(firstLetter = currentLetter, scrubLetter = scrubLetter) {
            if (isFirstOfLetter && isSearchQueryBlank) {
                AureoleSectionHeader(
                    title = currentLetter.toString(),
                    color = AureoleDS.colors.onSurfaceHigh,
                    modifier = Modifier.padding(
                        top = AureoleDS.dimens.medium,
                        bottom = AureoleDS.dimens.xSmall
                    )
                )
            }

            val isFav = homeGroupsState().favoriteAppPackages.contains(app.packageName)
            HomeAppItemRow(
                app = app,
                onClick = { actions.onAppClick(app) },
                config = AppItemRowConfig(isFavorite = isFav),
                actions = AppItemRowActions(
                    onToggleFavorite = { actions.onToggleFavorite(it) },
                    onEditFavoritesClick = { actions.onOpenFavoritePicker(null) },
                    onAppInfoClick = { actions.onAppInfoClick(it) },
                    onUninstallClick = { actions.onUninstallAppClick(it) },
                    onShortcutClick = { actions.launchAppShortcut(it) }
                )
            )
        }
    }

    settingsListItem(actions, scrubLetter)
}

/**
 * An entry of the apps list that is not drawn while the finger is on another letter of the alphabet. It keeps its
 * room, so the section of the selected letter stays where the list put it. The letter is read in the draw phase:
 * a new one only redraws the entries on screen, with no composition or layout, so the scrub stays smooth.
 */
@Composable
private fun ScrubEntry(firstLetter: Char?, scrubLetter: () -> Char?, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (isShownWhileScrubbing(firstLetter, scrubLetter())) 1f else 0f },
        content = content
    )
}

private fun LazyListScope.settingsListItem(actions: HomeScreenActions, scrubLetter: () -> Char?) {
    item(key = "aureole_settings_item", contentType = "settings_item") {
        ScrubEntry(firstLetter = null, scrubLetter = scrubLetter) { SettingsEntry(actions) }
    }
}

@Composable
private fun SettingsEntry(actions: HomeScreenActions) {
    Column {
        AureoleDivider(
            modifier = Modifier.padding(
                start = AureoleDS.dimens.medium,
                top = AppsListMetrics.DividerExtraTop,
                end = AureoleDS.dimens.medium,
                bottom = AppsListMetrics.DividerExtraBottom
            )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(AureoleDS.dimens.radiusSmall))
                .clickable { actions.onSettingsClick() }
                .padding(
                    start = AureoleDS.dimens.medium - AppsListMetrics.SettingsIconOverflow,
                    end = AureoleDS.dimens.medium,
                    top = AureoleDS.dimens.small,
                    bottom = AureoleDS.dimens.small
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(AppsListMetrics.SettingsIconSize)
                    .clip(RoundedCornerShape(AureoleDS.dimens.radiusAppIcon))
                    .background(AureoleDS.colors.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                // The Aureole logo instead of the gear, on a tile shaped like the app icons.
                AureoleDS.icons.Logo(
                    tint = AureoleDS.colors.onSurfaceHigh,
                    modifier = Modifier.size(AppsListMetrics.SettingsGlyphSize)
                )
            }

            Spacer(modifier = Modifier.width(AureoleDS.dimens.medium - AppsListMetrics.SettingsIconOverflow))

            AureoleText(
                text = stringResource(R.string.home_customize_aureole_settings),
                color = AureoleDS.colors.onSurfaceMedium,
                format = AureoleTextFormatParams(style = AureoleDS.typography.bodyLarge)
            )
        }
        Spacer(modifier = Modifier.height(AppsListMetrics.SettingsBottomSpacerHeight))
    }
}

@AureolePreview
@Composable
private fun AppsListDrawerPreview() {
    val mockApp = AppInfo(
        label = "Gallery",
        packageName = "com.example.gallery",
        componentName = ComponentName("com.example.gallery", "MainActivity"),
        icon = 0xFF1B65C0.toInt().toDrawable()
    )
    val mockUiState = MainUiState(apps = listOf(mockApp))
    val mockActions = HomeScreenActions(
        onWidgetRowHeightChanged = {},
        onAddWidgetClick = {},
        onRemoveWidgetClick = { _, _ -> },
        onAppClick = {},
        onExpandNotificationShade = {},
        onFolderIntent = {},
        onSetAddAppToFolderDialogVisible = {},
        onSetRenameFolderDialogVisible = {},
        onSearchQueryChanged = {},
        onSettingsClick = {},
        onAllAppsDrawerClose = {},
        onAllAppsDrawerOpen = {}
    )

    AureoleLauncherTheme {
        ProvideHomeUiState(
            HomeAreas(
                mockUiState,
                appearance = AppearanceUiState(isHazeEnabled = false),
                drawer = DrawerUiState(filteredApps = listOf(mockApp))
            )
        ) {
            CompositionLocalProvider(LocalHomeActions provides mockActions) {
                AppsListDrawer(
                    listState = rememberLazyListState()
                )
            }
        }
    }
}
