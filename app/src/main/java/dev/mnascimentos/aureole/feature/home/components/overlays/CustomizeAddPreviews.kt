package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.appitem.AureoleAppIcon
import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderConfig
import dev.mnascimentos.aureole.composable.preview.aureoleDashedBorder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.Folder
import dev.mnascimentos.aureole.core.designsystem.icons.Plus
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.HomeClockHeader
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.quickbutton.ShortcutSelectionPreview

/** How many apps the group and list previews show. */
private const val PREVIEW_APPS = 3

/**
 * The preview of [item] in its action sheet (RF-18, D-18 A): the component itself, with the current theme, font and
 * glass, at its real size and with no touch, over the home's dark background, cut at [CustomizeMetrics.PREVIEW_HEIGHT].
 */
@Composable
internal fun CustomizeAddPreview(item: CustomizeAddItem, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(CustomizeMetrics.PREVIEW_HEIGHT)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
            .background(AureoleDS.colors.background),
        contentAlignment = Alignment.Center
    ) {
        val apps = LocalHomeUiState.current.apps.take(PREVIEW_APPS)
        when (item) {
            CustomizeAddItem.CLOCK -> HomeClockHeader(
                config = ClockHeaderConfig(style = SettingsRepository.DEFAULT_CLOCK_STYLE),
                isCentered = true
            )
            CustomizeAddItem.QUICK_BUTTON -> ShortcutSelectionPreview(
                model = QuickButtonModel(),
                pillText = stringResource(
                    R.string.home_quickbutton_gesture_click,
                    stringResource(R.string.home_shortcut_name_all_apps)
                )
            )
            CustomizeAddItem.CONTAINER -> GroupPreview(apps)
            CustomizeAddItem.APPS_LIST -> CutPreview { AppsListPreview(apps) }
            CustomizeAddItem.SCROLL_GROUP -> CutPreview(hasScrollbar = true) { ScrollGroupPreview(apps) }
            CustomizeAddItem.WIDGETS -> CalendarWidgetPreview()
        }
    }
}

/** The group editor's tiles in a row: the apps, a folder and the dashed "+", inside the dashed outline. */
@Composable
private fun GroupPreview(apps: List<AppInfo>) {
    Row(
        modifier = Modifier
            .aureoleDashedBorder()
            .padding(AureoleDS.dimens.xSmall),
        horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        apps.forEach { app -> GroupTile { AureoleAppIcon(app = app, size = AureoleDS.dimens.iconHuge) } }
        GroupTile {
            AureoleDS.icons.Folder(
                modifier = Modifier.size(AureoleDS.dimens.iconLarge),
                tint = AureoleDS.colors.onSurfaceHigh
            )
        }
        Box(
            modifier = Modifier
                .size(CustomizeMetrics.GROUP_TILE)
                .aureoleDashedBorder(),
            contentAlignment = Alignment.Center
        ) {
            AureoleDS.icons.Plus(
                modifier = Modifier.size(AureoleDS.dimens.iconMedium),
                tint = AureoleDS.colors.onSurfaceMedium
            )
        }
    }
}

@Composable
private fun GroupTile(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .size(CustomizeMetrics.GROUP_TILE)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
            .background(AureoleDS.colors.surfaceVariant),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** The glass card of the apps list: "FAVORITES" and the first apps. */
@Composable
private fun AppsListPreview(apps: List<AppInfo>) {
    GlassCard {
        PreviewSectionLabel()
        apps.forEach { app -> AppLine(app) }
    }
}

/**
 * The scrolling group: several components stacked, each in its dashed block (a small clock, a row of apps and a
 * folder, "FAVORITES" with two apps), so it shows it takes more than one.
 */
@Composable
private fun ScrollGroupPreview(apps: List<AppInfo>) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
            ScrollBlock {
                HomeClockHeader(
                    config = ClockHeaderConfig(style = SettingsRepository.DEFAULT_CLOCK_STYLE),
                    isCentered = true,
                    modifier = Modifier.height(CustomizeMetrics.GROUP_TILE * 2)
                )
            }
            ScrollBlock {
                Row(horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
                    apps.forEach { app -> AureoleAppIcon(app = app, size = AureoleDS.dimens.iconHuge) }
                    GroupTile {
                        AureoleDS.icons.Folder(
                            modifier = Modifier.size(AureoleDS.dimens.iconMedium),
                            tint = AureoleDS.colors.onSurfaceHigh
                        )
                    }
                }
            }
            ScrollBlock {
                Column {
                    PreviewSectionLabel()
                    apps.take(2).forEach { app -> AppLine(app) }
                }
            }
        }
    }
}

@Composable
private fun ScrollBlock(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aureoleDashedBorder()
            .padding(AureoleDS.dimens.xSmall),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun PreviewSectionLabel() {
    AureoleText(
        text = stringResource(R.string.home_apps_list_section_favorites).uppercase(),
        color = AureoleDS.colors.onSurfaceLow,
        modifier = Modifier.padding(bottom = AureoleDS.dimens.xxSmall),
        format = AureoleTextFormatParams(style = AureoleDS.typography.labelSmall)
    )
}

@Composable
private fun AppLine(app: AppInfo) {
    Row(
        modifier = Modifier.padding(vertical = AureoleDS.dimens.xxSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AureoleAppIcon(app = app, size = AureoleDS.dimens.iconXLarge)
        AureoleText(
            text = app.label,
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier.padding(start = AureoleDS.dimens.small),
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodyMedium, maxLines = 1)
        )
    }
}

/** Taller content cut at the bottom with a fade into the background, and the scrollbar for a scrolling one. */
@Composable
private fun CutPreview(hasScrollbar: Boolean = false, content: @Composable () -> Unit) {
    val background = AureoleDS.colors.background
    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().wrapContentSize(Alignment.TopCenter, unbounded = true)) { content() }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(AureoleDS.dimens.xxLarge)
                .background(Brush.verticalGradient(listOf(Color.Transparent, background)))
        )
        if (hasScrollbar) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(AureoleDS.dimens.xSmall)
                    .width(CustomizeMetrics.SCROLLBAR_WIDTH)
                    .fillMaxHeight(CustomizeMetrics.SCROLLBAR_FRACTION)
                    .clip(CircleShape)
                    .background(AureoleDS.colors.onSurfaceLow)
            )
        }
    }
}

@AureolePreview
@Composable
private fun CustomizeAddPreviewPreview() {
    AureoleLauncherTheme {
        Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
            CustomizeAddItem.entries.forEach { CustomizeAddPreview(it) }
        }
    }
}
