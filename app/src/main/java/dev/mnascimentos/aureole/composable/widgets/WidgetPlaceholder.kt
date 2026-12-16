package dev.mnascimentos.aureole.composable.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/** Test tag of the box that stands for a widget. */
const val WIDGET_PLACEHOLDER_TAG = "widget_placeholder"

private const val PREVIEW_SIZE_IN_ICONS = 4

/**
 * A box where a widget is, with the corners of a widget and the "Widgets" label: the miniature of the home shows it
 * in place of the widget itself, whose view can only be in one place (preview-home-real D-03).
 */
@Composable
fun WidgetPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusLarge))
            .background(AureoleDS.colors.surfaceVariant)
            .testTag(WIDGET_PLACEHOLDER_TAG),
        contentAlignment = Alignment.Center
    ) {
        AureoleText(
            text = stringResource(R.string.home_widget_group),
            color = AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodyLarge, textAlign = TextAlign.Center)
        )
    }
}

@AureolePreview
@Composable
private fun WidgetPlaceholderPreview() {
    AureoleLauncherTheme {
        WidgetPlaceholder(modifier = Modifier.size(AureoleDS.dimens.iconXLarge * PREVIEW_SIZE_IN_ICONS))
    }
}
