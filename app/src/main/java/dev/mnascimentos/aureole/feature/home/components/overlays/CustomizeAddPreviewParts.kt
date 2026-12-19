package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import dev.mnascimentos.aureole.composable.dialogs.FolderIconRegistry
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.calendarWeeks
import java.text.DateFormatSymbols

/** A month of the sample calendar (D-18 A): a fixed drawing, not a system widget; today in the primary color. */
@Composable
internal fun CalendarWidgetPreview() {
    val locale = LocalConfiguration.current.locales[0]
    val symbols = DateFormatSymbols.getInstance(locale)
    GlassCard {
        AureoleText(
            text = symbols.months.first(),
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier.padding(bottom = AureoleDS.dimens.xxSmall),
            format = AureoleTextFormatParams(style = AureoleDS.typography.titleMedium)
        )
        CalendarRow(symbols.shortWeekdays.drop(1).map { it.take(1) }, isHeader = true)
        calendarWeeks().forEach { week -> CalendarRow(week.map { day -> day?.toString().orEmpty() }) }
    }
}

@Composable
private fun CalendarRow(cells: List<String>, isHeader: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth()) {
        cells.forEach { text ->
            val isToday = !isHeader && text == CustomizeMetrics.SAMPLE_TODAY.toString()
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                AureoleText(
                    text = text,
                    color = when {
                        isToday -> AureoleDS.colors.background
                        isHeader -> AureoleDS.colors.onSurfaceMedium
                        else -> AureoleDS.colors.onSurfaceHigh
                    },
                    modifier = Modifier
                        .then(
                            if (isToday) {
                                Modifier.clip(CircleShape).background(AureoleDS.colors.onSurfaceHigh)
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = AureoleDS.dimens.xxSmall),
                    format = AureoleTextFormatParams(
                        style = AureoleDS.typography.smallText,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                )
            }
        }
    }
}

/** The glass card the apps list and widgets sit on: it fills the preview area, with the same thin margin all round. */
@Composable
internal fun GlassCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AureoleDS.dimens.xSmall)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusSmall))
            .background(AureoleDS.colors.surfaceVariant.copy(alpha = CustomizeMetrics.GLASS_ALPHA))
            .padding(AureoleDS.dimens.small)
    ) {
        content()
    }
}

/** The square an item of a group sits on. */
@Composable
internal fun GroupTile(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .size(CustomizeMetrics.GROUP_TILE)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
            .background(AureoleDS.colors.surfaceVariant),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** The folder of a group preview, with the folder icon saved under [iconKey] (customize-hub-changes RF-05). */
@Composable
internal fun FolderGlyph(iconKey: String) {
    FolderIconRegistry.RenderIcon(
        name = iconKey,
        modifier = Modifier.size(AureoleDS.dimens.iconLarge),
        tint = AureoleDS.colors.onSurfaceHigh
    )
}

@AureolePreview
@Composable
private fun CalendarWidgetPreviewPreview() {
    AureoleLauncherTheme {
        CalendarWidgetPreview()
    }
}
