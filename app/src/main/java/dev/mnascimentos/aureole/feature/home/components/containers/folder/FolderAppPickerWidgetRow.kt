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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
 * "Add widget · Shows on top of the apps" above the picker's grid, with a round "+" at the end that opens the widget
 * picker. With widgets, their thumbnails sit between the texts and the "+" (a tap on one, or on its ✕, takes it
 * out) and the subtitle says how many there are.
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
        if (params.widgets.isEmpty()) WidgetGlyphTile()
        WidgetRowTexts(count = params.widgets.size, modifier = Modifier.weight(1f))
        if (params.widgets.isNotEmpty()) {
            Row(
                modifier = Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(dimens.xSmall)
            ) {
                params.widgets.forEach { widget ->
                    FolderWidgetThumbTile(widget = widget, onRemove = { params.onRemove(widget.widgetId) })
                }
            }
        }
        AddWidgetButton(onClick = params.onAdd)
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

/** One widget of the folder, 72 x 40 dp: its preview whole (fitted, never cropped) and the ✕ inside its corner. */
@Composable
private fun FolderWidgetThumbTile(
    widget: FolderWidgetThumb,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val name = widget.label.ifBlank { stringResource(R.string.home_widgets_default_title) }
    val removeLabel = stringResource(R.string.home_folder_picker_widget_remove, name)
    val shape = RoundedCornerShape(AureoleDS.dimens.radiusSmallCompact)
    Box(
        modifier = modifier
            .size(width = FolderWidgetRowMetrics.ThumbWidth, height = AureoleDS.dimens.xxLarge)
            .clip(shape)
            .background(AureoleDS.colors.surface)
            .clickable(role = Role.Button, onClickLabel = removeLabel, onClick = onRemove),
        contentAlignment = Alignment.Center
    ) {
        if (widget.preview != null) {
            AsyncImage(
                model = widget.preview,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(AureoleDS.dimens.minimal)
            )
        } else {
            AureoleDS.icons.MultipleView(
                modifier = Modifier.size(AureoleDS.dimens.iconLarge),
                tint = AureoleDS.colors.onSurfaceMedium
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(AureoleDS.dimens.minimal)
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

/** The round "+" (36 dp, only the icon) at the end of the row; TalkBack reads "Add widget". */
@Composable
private fun AddWidgetButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.home_widget_add)
    Box(
        modifier = modifier
            .size(AureoleDS.dimens.iconXLarge)
            .clip(CircleShape)
            .background(AureoleDS.colors.surface)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        AureoleDS.icons.Plus(
            modifier = Modifier.size(AureoleDS.dimens.iconMedium),
            tint = AureoleDS.colors.onSurfaceHigh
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
