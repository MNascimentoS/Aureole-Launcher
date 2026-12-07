package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.lineGap
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.controls.model.SegmentStyle
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.model.CLOCK_NO_ROOM_NOTICE_TAG
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTextSizeOption
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockMetrics

/**
 * "Text size" of the clock font sheet (clock-round-10-2 RF-06, D-11 C, D-16 B), between "Clock weight" and the
 * divider: Small, Medium and Large in the segmented control of "Alignment". A pick applies at once and keeps the
 * sheet open. With [showsNoRoom] (Large without room to grow, RF-10; or the time shrunk to fit, clock-round-13
 * D-05 B) the notice comes in under the control, animated. Spaces as in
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
        NoRoomNotice(isVisible = showsNoRoom)
    }
}

/**
 * "No room to grow" under the control (clock-round-13 RF-09, D-07 C): it comes in sliding 8 dp down, opening its
 * height and fading in, and goes out the reverse way, all in [EditClockMetrics.NOTICE_ANIMATION_MS], so the grid
 * below follows without a jump and a quick change midway turns it back from where it is. The 12 dp under the
 * control without the notice shrinks to nothing along with it, so the section goes from 12 dp to the notice with its
 * 8 dp above and below in one curve. With animations off in the system, it appears and goes at once.
 */
@Composable
private fun NoRoomNotice(isVisible: Boolean) {
    val slidePx = with(LocalDensity.current) { EditClockMetrics.NOTICE_SLIDE_DP.dp.roundToPx() }
    val duration = EditClockMetrics.NOTICE_ANIMATION_MS
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(tween(duration)) { -slidePx } +
            expandVertically(tween(duration)) +
            fadeIn(tween(duration)),
        exit = slideOutVertically(tween(duration)) { -slidePx } +
            shrinkVertically(tween(duration)) +
            fadeOut(tween(duration)),
        modifier = Modifier.testTag(CLOCK_NO_ROOM_NOTICE_TAG)
    ) {
        Column {
            EditClockNotice(
                text = stringResource(R.string.home_clock_text_size_no_room),
                modifier = Modifier.padding(top = AureoleDS.dimens.xSmall)
            )
            Spacer(modifier = Modifier.height(AureoleDS.dimens.xSmall))
        }
    }
    val bottomGap by animateDpAsState(
        targetValue = if (isVisible) AureoleDS.dimens.zero else AureoleDS.dimens.small,
        animationSpec = tween(duration),
        label = "noRoomGap"
    )
    Spacer(modifier = Modifier.height(bottomGap))
}

@AureolePreview
@Composable
private fun EditClockTextSizeSectionPreview() {
    AureoleLauncherTheme {
        EditClockTextSizeSection(selectedKey = "LARGE", onSelect = {}, showsNoRoom = true)
    }
}
