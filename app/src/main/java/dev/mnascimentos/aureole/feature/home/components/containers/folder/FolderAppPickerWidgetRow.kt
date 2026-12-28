package dev.mnascimentos.aureole.feature.home.components.containers.folder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.Close
import dev.mnascimentos.aureole.core.designsystem.icons.MultipleView
import dev.mnascimentos.aureole.core.designsystem.icons.Plus
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetRowMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetRowParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetThumb

/**
 * "Add widget · Shows on top of the apps" above the picker's grid, with "+ Add", which opens the widget picker.
 * With widgets, the row shows their thumbnails (a tap on one, or on its ✕, takes it out) and how many there are.
 */
@Composable
internal fun FolderAppPickerWidgetRow(
    params: FolderWidgetRowParams,
    modifier: Modifier = Modifier
) {
    val dimens = AureoleDS.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.menuRowHeight)
            .clip(RoundedCornerShape(dimens.radiusMedium))
            .background(AureoleDS.colors.surfaceVariant)
            .padding(horizontal = dimens.xSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.small)
    ) {
        if (params.widgets.isEmpty()) {
            WidgetGlyphTile()
        } else {
            Row(
                modifier = Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(dimens.xSmall)
            ) {
                params.widgets.forEach { widget ->
                    FolderWidgetThumbTile(widget = widget, onRemove = { params.onRemove(widget.widgetId) })
                }
            }
        }
        WidgetRowTexts(count = params.widgets.size, modifier = Modifier.weight(1f))
        AddWidgetChip(onClick = params.onAdd)
    }
}

@Composable
private fun WidgetRowTexts(count: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        AureoleText(
            text = stringResource(R.string.home_widget_add),
            color = AureoleDS.colors.onSurfaceHigh,
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        )
        val subtitle = if (count == 0) {
            stringResource(R.string.home_folder_picker_widget_hint)
        } else {
            pluralStringResource(R.plurals.home_folder_picker_widget_count, count, count)
        }
        AureoleText(
            text = subtitle,
            color = AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        )
    }
}

@Composable
private fun WidgetGlyphTile(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(AureoleDS.dimens.xxLarge)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusSmall))
            .background(AureoleDS.colors.surface),
        contentAlignment = Alignment.Center
    ) {
        AureoleDS.icons.MultipleView(
            modifier = Modifier.size(AureoleDS.dimens.iconLarge),
            tint = AureoleDS.colors.onSurfaceMedium
        )
    }
}

@Composable
private fun FolderWidgetThumbTile(
    widget: FolderWidgetThumb,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val name = widget.label.ifBlank { stringResource(R.string.home_widgets_default_title) }
    val removeLabel = stringResource(R.string.home_folder_picker_widget_remove, name)
    Box(
        modifier = modifier
            .size(AureoleDS.dimens.xxLarge)
            .clickable(role = Role.Button, onClickLabel = removeLabel, onClick = onRemove)
    ) {
        if (widget.preview != null) {
            AsyncImage(
                model = widget.preview,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(AureoleDS.dimens.radiusSmall))
                    .background(AureoleDS.colors.surface)
            )
        } else {
            WidgetGlyphTile()
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = FolderWidgetRowMetrics.RemoveBadgeOffset, y = -FolderWidgetRowMetrics.RemoveBadgeOffset)
                .size(FolderWidgetRowMetrics.RemoveBadge)
                .clip(CircleShape)
                .background(AureoleDS.colors.onSurfaceHigh),
            contentAlignment = Alignment.Center
        ) {
            AureoleDS.icons.Close(
                modifier = Modifier.size(AureoleDS.dimens.iconXSmall),
                tint = AureoleDS.colors.surface
            )
        }
    }
}

@Composable
private fun AddWidgetChip(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dimens = AureoleDS.dimens
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(dimens.radiusFull))
            .background(AureoleDS.colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = dimens.small, vertical = dimens.xSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.xxSmall)
    ) {
        AureoleDS.icons.Plus(modifier = Modifier.size(dimens.iconSmall), tint = AureoleDS.colors.onSurfaceHigh)
        AureoleText(
            text = stringResource(R.string.home_folder_picker_widget_add),
            color = AureoleDS.colors.onSurfaceHigh,
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        )
    }
}

@AureolePreview
@Composable
private fun FolderAppPickerWidgetRowPreview() {
    AureoleLauncherTheme {
        Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.small)) {
            FolderAppPickerWidgetRow(params = FolderWidgetRowParams(widgets = emptyList(), onAdd = {}, onRemove = {}))
            FolderAppPickerWidgetRow(
                params = FolderWidgetRowParams(
                    widgets = listOf(FolderWidgetThumb(1, "Weather"), FolderWidgetThumb(2, "Calendar")),
                    onAdd = {},
                    onRemove = {}
                )
            )
        }
    }
}
