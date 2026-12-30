package dev.mnascimentos.aureole.feature.settings.sections

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.settings.components.SheetSectionLabel
import dev.mnascimentos.aureole.feature.settings.model.isDeliberateTap

private const val GROUP_FILL_ALPHA = 0.45f

/**
 * A labeled group of rows on a card, the building block of the Appearance, Behavior and Advanced sections. Every
 * label has `large` space above it, so the groups read apart; the first ([isFirst]) has `small`, as the rows of the
 * Customize sheet do under its title. Without a [label], the card keeps `medium` space above it.
 */
@Composable
internal fun SettingsSectionGroup(
    label: String?,
    modifier: Modifier = Modifier,
    isFirst: Boolean = false,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            SheetSectionLabel(
                text = label,
                modifier = Modifier
                    .padding(
                        start = AureoleDS.dimens.xxSmall,
                        top = if (isFirst) AureoleDS.dimens.small else AureoleDS.dimens.large,
                        bottom = AureoleDS.dimens.xSmall
                    )
            )
        }
        Column(
            modifier = Modifier
                .padding(top = if (label == null) AureoleDS.dimens.medium else AureoleDS.dimens.zero)
                .fillMaxWidth()
                .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
                .background(AureoleDS.colors.surfaceVariant.copy(alpha = GROUP_FILL_ALPHA))
                .padding(AureoleDS.dimens.xxSmall)
        ) {
            content()
        }
    }
}

/** Taps that land right after the section opened are ignored (the finger that opened it); see [isDeliberateTap]. */
@Composable
internal fun rememberDeliberateTap(): () -> Boolean {
    val openedAtMs = remember { SystemClock.uptimeMillis() }
    return { isDeliberateTap(openedAtMs, SystemClock.uptimeMillis()) }
}
