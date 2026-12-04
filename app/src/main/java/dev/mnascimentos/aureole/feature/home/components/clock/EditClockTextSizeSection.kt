package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.lineGap
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.controls.model.SegmentStyle
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTextSizeOption

/**
 * "Text size" of the clock font sheet (clock-round-10-2 RF-06, D-11 C, D-16 B), between "Clock weight" and the
 * divider: Small, Medium and Large in the segmented control of "Alignment". A pick applies at once and keeps the
 * sheet open. With [showsNoRoom] (Large without room to grow, RF-10) the notice shows under the control. Spaces as in
 * the print (RF-12): about 20 dp from the switch to the label and from the control, or the notice, to the divider.
 */
@Composable
internal fun EditClockTextSizeSection(
    selectedKey: String,
    onSelect: (String) -> Unit,
    showsNoRoom: Boolean
) {
    // Up by the section label's top room, so the label sits 20 dp under the switch.
    Column(modifier = Modifier.fillMaxWidth().lineGap(-AureoleDS.dimens.xSmall)) {
        EditClockSectionHeader(title = stringResource(R.string.home_clock_text_size))
        AureoleSegmentedControl(
            options = ClockTextSizeOption.entries.map { stringResource(it.labelRes) },
            selectedIndex = ClockTextSizeOption.indexOfKey(selectedKey),
            onSelect = { onSelect(ClockTextSizeOption.entries[it].size.key) },
            // A choice of one value, read as "selected, 2 of 3", as "Alignment".
            style = SegmentStyle(role = Role.RadioButton)
        )
        if (showsNoRoom) {
            EditClockNotice(
                text = stringResource(R.string.home_clock_text_size_no_room),
                modifier = Modifier.padding(top = AureoleDS.dimens.xSmall)
            )
            Spacer(modifier = Modifier.height(AureoleDS.dimens.xSmall))
        } else {
            Spacer(modifier = Modifier.height(AureoleDS.dimens.small))
        }
    }
}

@AureolePreview
@Composable
private fun EditClockTextSizeSectionPreview() {
    AureoleLauncherTheme {
        EditClockTextSizeSection(selectedKey = "LARGE", onSelect = {}, showsNoRoom = true)
    }
}
