package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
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
    GlassCard(modifier = Modifier.padding(AureoleDS.dimens.small)) {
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

/** The glass card the apps list and widgets sit on. */
@Composable
internal fun GlassCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AureoleDS.dimens.medium, vertical = AureoleDS.dimens.small)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusLarge))
            .background(AureoleDS.colors.surfaceVariant.copy(alpha = CustomizeMetrics.GLASS_ALPHA))
            .padding(AureoleDS.dimens.small)
    ) {
        content()
    }
}

@AureolePreview
@Composable
private fun CalendarWidgetPreviewPreview() {
    AureoleLauncherTheme {
        CalendarWidgetPreview()
    }
}
