package dev.mnascimentos.aureole.feature.home.components.containers.folder

import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.appitem.AureoleAppIcon
import dev.mnascimentos.aureole.composable.appitem.model.AureoleAppIconParams
import dev.mnascimentos.aureole.composable.reorder.ReorderableRow
import dev.mnascimentos.aureole.composable.reorder.model.ReorderableActions
import dev.mnascimentos.aureole.composable.reorder.model.ReorderableParams
import dev.mnascimentos.aureole.composable.search.AureoleSearchPill
import dev.mnascimentos.aureole.composable.sheets.sheetPageTween
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.ArrowUp
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderAppPickerFooterActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderAppPickerFooterParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPickerMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.TRAY_FADE_IN_DELAY_MS
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.TRAY_FADE_IN_MS
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.TRAY_FADE_OUT_MS

/**
 * Footer of the folder picker, glued by the overlay to the keyboard. From top to bottom: the pill of the chosen apps
 * (it opens the tray) and the search, a filled pill ([FolderAppPickerFooterParams.showsSearch] false hides it).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FolderAppPickerFooter(
    params: FolderAppPickerFooterParams,
    actions: FolderAppPickerFooterActions,
    modifier: Modifier = Modifier
) {
    // Empty, the tray only shows its hint while browsing: with the keyboard up the room goes to the results.
    val showTray = params.trayApps.isNotEmpty() || (params.searchQuery.isBlank() && !WindowInsets.isImeVisible)
    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = AureoleDS.dimens.small),
        verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        if (showTray) {
            FolderAppPickerTray(
                apps = params.trayApps,
                isInitiallyOpen = params.isTrayInitiallyOpen,
                actions = actions
            )
        }
        if (params.showsSearch) {
            AureoleSearchPill(
                query = params.searchQuery,
                onQueryChange = actions.onQueryChange,
                placeholder = stringResource(R.string.home_folder_picker_search_placeholder),
                onSearch = actions.onSearch
            )
        }
    }
}

/**
 * The apps of the folder as a pill ("3 in the folder · Reorder"); a tap opens the tray, a card where holding one and
 * dragging it sideways reorders, ✕ takes it out and "Done" closes it. The card grows from the pill: the base stays
 * put, the background goes from 40 to 120 dp (so the A-Z strip above rises with it), the pill fades out and the card
 * fades in; "Done" does the reverse. The order reads left to right in both hand modes, since it is the order the
 * folder shows them in. Empty, the tray is just the hint about marking several apps.
 */
@Composable
private fun FolderAppPickerTray(
    apps: List<AppInfo>,
    isInitiallyOpen: Boolean,
    actions: FolderAppPickerFooterActions,
    modifier: Modifier = Modifier
) {
    var isOpen by rememberSaveable { mutableStateOf(isInitiallyOpen) }
    if (apps.isEmpty()) {
        AureoleText(
            text = stringResource(R.string.home_folder_picker_drag_hint),
            color = AureoleDS.colors.onSurfaceLow,
            modifier = modifier.padding(vertical = AureoleDS.dimens.small),
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall)
        )
        return
    }
    val height by animateDpAsState(
        targetValue = if (isOpen) FolderPickerMetrics.TrayCardHeight else FolderPickerMetrics.PillHeight,
        animationSpec = sheetPageTween(),
        label = "trayHeight"
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (isOpen) 0f else 1f,
        animationSpec = trayFade(isArriving = !isOpen),
        label = "pillAlpha"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = trayFade(isArriving = isOpen),
        label = "cardAlpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMediumLarge))
            .background(AureoleDS.colors.surfaceVariant)
    ) {
        if (cardAlpha > 0f) {
            FolderAppPickerTrayCard(
                apps = apps,
                actions = actions,
                onDone = { isOpen = false },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                    .height(FolderPickerMetrics.TrayCardHeight)
                    .graphicsLayer { alpha = cardAlpha }
            )
        }
        if (pillAlpha > 0f) {
            FolderAppPickerPill(
                apps = apps,
                onClick = { isOpen = true },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .graphicsLayer { alpha = pillAlpha }
            )
        }
    }
}

/** The fade of a layer of the tray: arriving, after a short wait; leaving, at once and quicker. */
private fun trayFade(isArriving: Boolean): TweenSpec<Float> =
    if (isArriving) tween(TRAY_FADE_IN_MS, delayMillis = TRAY_FADE_IN_DELAY_MS) else tween(TRAY_FADE_OUT_MS)

/** The open tray: "In the folder" with the count, how to reorder, "Done", and the reorderable apps. */
@Composable
private fun FolderAppPickerTrayCard(
    apps: List<AppInfo>,
    actions: FolderAppPickerFooterActions,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = AureoleDS.dimens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.small, vertical = dimens.xSmall),
        verticalArrangement = Arrangement.spacedBy(dimens.xxSmall)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.xSmall)
                ) {
                    AureoleText(
                        text = stringResource(R.string.home_folder_picker_tray_title),
                        color = AureoleDS.colors.onSurfaceHigh,
                        format = AureoleTextFormatParams(
                            style = AureoleDS.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    AureoleText(
                        text = apps.size.toString(),
                        color = AureoleDS.colors.surface,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AureoleDS.colors.onSurfaceHigh)
                            .padding(horizontal = dimens.xSmall),
                        format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall)
                    )
                }
                AureoleText(
                    text = stringResource(R.string.home_folder_picker_tray_hint),
                    color = AureoleDS.colors.onSurfaceMedium,
                    format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall)
                )
            }
            FolderAppPickerTrayDone(onClick = onDone)
        }
        ReorderableRow(
            params = ReorderableParams(
                items = apps,
                key = { it.packageName },
                actions = ReorderableActions(
                    onMove = actions.onMove,
                    onRemove = { index -> apps.getOrNull(index)?.let { actions.onRemove(it.packageName) } }
                ),
                spacing = dimens.xxSmall
            ),
            modifier = Modifier.fillMaxWidth()
        ) { app -> FolderAppPickerTrayTile(app = app) }
    }
}

@Composable
private fun FolderAppPickerTrayDone(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = FolderPickerMetrics.TrayDoneWidth, height = FolderPickerMetrics.TrayDoneHeight)
            .clip(CircleShape)
            .background(AureoleDS.colors.onSurfaceHigh)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AureoleText(
            text = stringResource(R.string.home_folder_picker_tray_done),
            color = AureoleDS.colors.surface,
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
private fun FolderAppPickerPill(
    apps: List<AppInfo>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = AureoleDS.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(FolderPickerMetrics.PillHeight)
            .clip(RoundedCornerShape(FolderPickerMetrics.PillHeight / 2))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = dimens.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.xSmall)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(-FolderPickerMetrics.PillIconOverlap)) {
            apps.take(FolderPickerMetrics.PillIconCount).forEach { app ->
                AureoleAppIcon(
                    app = app,
                    size = dimens.iconLarge,
                    params = AureoleAppIconParams(legacyShape = RoundedCornerShape(dimens.radiusXSmall))
                )
            }
        }
        AureoleText(
            text = pluralStringResource(R.plurals.home_folder_picker_in_folder, apps.size, apps.size),
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier.weight(1f),
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        )
        AureoleText(
            text = stringResource(R.string.home_folder_picker_reorder),
            color = AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall)
        )
        AureoleDS.icons.ArrowUp(modifier = Modifier.size(dimens.iconSmall), tint = AureoleDS.colors.onSurfaceMedium)
    }
}

@Composable
private fun FolderAppPickerTrayTile(app: AppInfo, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.width(AureoleDS.dimens.itemHeightExtraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xxSmall)
    ) {
        AureoleAppIcon(
            app = app,
            size = AureoleDS.dimens.xxLarge,
            params = AureoleAppIconParams(legacyShape = RoundedCornerShape(AureoleDS.dimens.radiusSmall))
        )
        AureoleText(
            text = app.label,
            color = AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        )
    }
}

@AureolePreview
@Composable
private fun FolderAppPickerFooterPreview() {
    AureoleLauncherTheme {
        FolderAppPickerFooter(
            params = FolderAppPickerFooterParams(trayApps = emptyList(), searchQuery = "cam"),
            actions = FolderAppPickerFooterActions(
                onQueryChange = {},
                onSearch = {},
                onRemove = {},
                onMove = { _, _ -> }
            )
        )
    }
}
