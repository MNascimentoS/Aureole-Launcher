package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.appitem.AureoleAppIcon
import dev.mnascimentos.aureole.composable.appitem.model.AureoleAppIconParams
import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderConfig
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.composable.preview.aureoleDashedBorder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.AureoleFolderIcons
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.HomeClockHeader
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.HubPreviewSample
import dev.mnascimentos.aureole.feature.home.components.overlays.model.hubPreviewSample
import dev.mnascimentos.aureole.feature.home.components.quickbutton.ShortcutSelectionPreview
import kotlin.random.Random

/**
 * The preview of [item] in its action sheet: the component itself, with the current theme, font and
 * glass, at its real size and with no touch, over the home's dark background, cut at [CustomizeMetrics.PREVIEW_HEIGHT].
 * The group and the calendar, shorter than that, take their own height, so no empty band is left around them.
 * The apps and the folder icon it shows are drawn again every time it opens, from the installed apps and the folder
 * icons; [seed] fixes the draw (screenshot tests). The app icons follow the user's
 * "Themed icons".
 */
@Composable
internal fun CustomizeAddPreview(item: CustomizeAddItem, modifier: Modifier = Modifier, seed: Int? = null) {
    val appearance = homeAppearanceState()
    val uiState = LocalHomeUiState.current
    val drawSeed = remember(item, seed) { seed ?: Random.nextInt() }
    val sample = remember(uiState.apps, drawSeed) {
        hubPreviewSample(uiState.apps, AureoleFolderIcons.all.map { it.key }, drawSeed)
    }
    val isThemed = appearance.isThemedAppIconsEnabled
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (item.hugsPreview) Modifier else Modifier.height(CustomizeMetrics.PREVIEW_HEIGHT))
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
            .background(AureoleDS.colors.background),
        contentAlignment = Alignment.Center
    ) {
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
            CustomizeAddItem.CONTAINER -> GroupPreview(sample, isThemed)
            CustomizeAddItem.APPS_LIST -> CutPreview { AppsListPreview(sample.apps, isThemed) }
            CustomizeAddItem.SCROLL_GROUP -> CutPreview(hasScrollbar = true) { ScrollGroupPreview(sample, isThemed) }
            CustomizeAddItem.WIDGETS -> CalendarWidgetPreview()
        }
    }
}

/** The items whose preview is as tall as what it shows. */
private val CustomizeAddItem.hugsPreview: Boolean
    get() = this == CustomizeAddItem.CONTAINER || this == CustomizeAddItem.WIDGETS

/** An app of a preview, monochrome on its tile with the user's "Themed icons" on. */
@Composable
private fun PreviewAppIcon(app: AppInfo, size: Dp, isThemed: Boolean) {
    AureoleAppIcon(app = app, size = size, params = AureoleAppIconParams(isThemed = isThemed))
}

/** The group's items in a row, all the same size: the apps and a folder, spread inside the dashed outline. */
@Composable
private fun GroupPreview(sample: HubPreviewSample<AppInfo>, isThemed: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AureoleDS.dimens.xSmall)
            .aureoleDashedBorder()
            .padding(AureoleDS.dimens.small),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val tile = Modifier.weight(1f, fill = false)
        sample.apps.forEach { app -> GroupTile(tile) { PreviewAppIcon(app, AureoleDS.dimens.iconHuge, isThemed) } }
        GroupTile(tile) { FolderGlyph(sample.folderIcon) }
    }
}

/** The glass card of the apps list: "FAVORITES" and the apps drawn. */
@Composable
private fun AppsListPreview(apps: List<AppInfo>, isThemed: Boolean) {
    GlassCard {
        PreviewSectionLabel()
        apps.forEach { app -> AppLine(app, isThemed) }
    }
}

/**
 * The scrolling group: several components stacked, each in its dashed block (a small clock, a row of apps and a
 * folder, "FAVORITES" with two apps), so it shows it takes more than one.
 */
@Composable
private fun ScrollGroupPreview(sample: HubPreviewSample<AppInfo>, isThemed: Boolean) {
    val apps = sample.apps
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
            ScrollBlock {
                HomeClockHeader(
                    config = ClockHeaderConfig(style = SettingsRepository.DEFAULT_CLOCK_STYLE),
                    isCentered = true,
                    modifier = Modifier.height(CustomizeMetrics.SCROLL_CLOCK_HEIGHT)
                )
            }
            ScrollBlock {
                Row(horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
                    apps.forEach { app -> PreviewAppIcon(app, AureoleDS.dimens.iconHuge, isThemed) }
                    // As big as the apps next to it.
                    GroupTile(Modifier.size(AureoleDS.dimens.iconHuge)) { FolderGlyph(sample.folderIcon) }
                }
            }
            ScrollBlock {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PreviewSectionLabel()
                    apps.take(2).forEach { app -> AppLine(app, isThemed) }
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
private fun AppLine(app: AppInfo, isThemed: Boolean) {
    Row(
        modifier = Modifier.padding(vertical = AureoleDS.dimens.xxSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PreviewAppIcon(app, AureoleDS.dimens.iconXLarge, isThemed)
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
        Box(modifier = Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true)) { content() }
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
                    // In the margin the card leaves, not over it.
                    .padding(horizontal = AureoleDS.dimens.xxSmall, vertical = AureoleDS.dimens.medium)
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
