package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.controls.model.SegmentStyle
import dev.mnascimentos.aureole.composable.menu.AureoleMenuRow
import dev.mnascimentos.aureole.composable.menu.model.MenuRowParams
import dev.mnascimentos.aureole.core.data.model.ClockFontChoice
import dev.mnascimentos.aureole.core.data.model.ClockMessage
import dev.mnascimentos.aureole.core.data.model.ClockTextSize
import dev.mnascimentos.aureole.core.data.model.resolveClockFont
import dev.mnascimentos.aureole.core.data.model.resolveClockLayout
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.Info
import dev.mnascimentos.aureole.core.designsystem.icons.Text
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.model.fontNameRes
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockAlignmentOption
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTextSizeOption
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions

@Composable
internal fun EditClockStyleSection(
    uiState: MainUiState,
    actions: HomeScreenActions,
    tempCustomGreeting: String,
    onGreetingChange: (String) -> Unit,
    nowMillis: Long = System.currentTimeMillis()
) {
    val choice = resolveClockLayout(uiState.clockStyle, uiState.clockMessage)
    Column(modifier = Modifier.fillMaxWidth()) {
        EditClockSectionHeader(title = stringResource(R.string.home_clock_layout))
        EditClockStyleCards(
            selectedKey = choice.layout.key,
            onSelect = { actions.onUpdateClockStyle(it.key) },
            alignment = uiState.clockAlignment
        )
        Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        EditClockMessageSubsection(
            showsMessage = choice.layout.showsMessage,
            nowMillis = nowMillis,
            // No "Custom text" switch: the field is always there; typing makes the message the text, clearing it
            // brings the greeting back (clock-round-11 D-10).
            text = if (choice.message == ClockMessage.CUSTOM) tempCustomGreeting else "",
            onTextChange = { text ->
                onGreetingChange(text)
                val message = if (text.isBlank()) ClockMessage.GREETING else ClockMessage.CUSTOM
                if (message != choice.message) actions.onUpdateClockMessage(message.key)
            }
        )
    }
}

/**
 * Style › Message. With a layout that has no message the section stays on screen but disabled, as Format › Date: the
 * title and the field dimmed, the field not editable, and the notice "This layout doesn't show the message." above
 * it; the saved message is kept and shows in the field (clock-round-13 D-14, D-17 B).
 */
@Composable
private fun EditClockMessageSubsection(
    showsMessage: Boolean,
    nowMillis: Long,
    text: String,
    onTextChange: (String) -> Unit
) {
    val dimmed = Modifier.alpha(if (showsMessage) 1f else EditClockMetrics.DISABLED_ALPHA)
    Column {
        Box(modifier = dimmed) { EditClockSectionHeader(title = stringResource(R.string.home_clock_message)) }
        // The notice comes in and goes out with the motion of "No room to grow" (clock-round-13 D-07 C).
        AnimatedVisibility(visible = !showsMessage, enter = editClockPartEnter(), exit = editClockPartExit()) {
            EditClockNotice(
                text = stringResource(R.string.home_clock_style_no_message),
                modifier = Modifier.padding(bottom = AureoleDS.dimens.small)
            )
        }
        EditClockGreetingField(
            text = text,
            onTextChange = onTextChange,
            enabled = showsMessage,
            modifier = dimmed,
            nowMillis = nowMillis
        )
    }
}

@Composable
internal fun EditClockAlignmentSection(
    uiState: MainUiState,
    actions: HomeScreenActions
) {
    EditClockSectionHeader(title = stringResource(R.string.home_clock_alignment))
    AureoleSegmentedControl(
        options = ClockAlignmentOption.entries.map { stringResource(it.labelRes) },
        selectedIndex = ClockAlignmentOption.indexOfKey(uiState.clockAlignment),
        onSelect = { actions.onUpdateClockAlignment(ClockAlignmentOption.entries[it].key) },
        // A choice of one value, read as "selected, 2 of 3" (RF-D6).
        style = SegmentStyle(role = Role.RadioButton)
    )
}

/**
 * Style › "Change font": the same row as the settings, with the clock's font (and its bold) below the title.
 * [onOpenFontPicker] opens the "Clock font" page in the sheet (clock-round-11 RF-05).
 */
@Composable
internal fun EditClockFontSection(uiState: MainUiState, onOpenFontPicker: () -> Unit) {
    AureoleMenuRow(
        MenuRowParams(
            title = stringResource(R.string.settings_appearance_change_font),
            subtitle = clockFontSummary(
                font = resolveClockFont(uiState.clockFontFamily, uiState.clockFontBold),
                textSize = ClockTextSize.fromKey(uiState.clockTextSize)
            ),
            icon = { m, c -> AureoleDS.icons.Text(modifier = m, tint = c) },
            showChevron = true,
            onClick = onOpenFontPicker
        )
    )
}

/**
 * Name of the clock's font ("Launcher font", "Montserrat"), with "· Bold" when the bold switch is on and the text
 * size when it is not Medium ("Launcher font · Bold · Large", clock-round-10-2 RF-06).
 */
@Composable
@ReadOnlyComposable
private fun clockFontSummary(font: ClockFontChoice, textSize: ClockTextSize): String {
    val name = fontNameRes(font.fontKey)?.let { stringResource(it) } ?: font.fontKey
    val withWeight = if (font.isBold) stringResource(R.string.home_clock_font_summary_bold, name) else name
    if (textSize == ClockTextSize.MEDIUM) return withWeight
    val sizeLabel = stringResource(ClockTextSizeOption.entries.first { it.size == textSize }.labelRes)
    return stringResource(R.string.home_clock_font_summary_size, withWeight, sizeLabel)
}

@Composable
internal fun EditClockFormatSection(
    uiState: MainUiState,
    actions: HomeScreenActions,
    nowMillis: Long = System.currentTimeMillis()
) {
    Column {
        EditClockSectionHeader(title = stringResource(R.string.home_clock_time_date_format))
        FormatSubtitle(text = stringResource(R.string.home_clock_time_format))
        EditClockTimeTiles(
            selectedKey = uiState.clockTimeFormat,
            nowMillis = nowMillis,
            onSelect = { actions.onUpdateClockTimeFormat(it) }
        )
        Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        EditClockDateSubsection(
            showsDate = resolveClockLayout(uiState.clockStyle, uiState.clockMessage).layout.showsDate,
            selectedKey = uiState.clockDateFormat,
            nowMillis = nowMillis,
            onSelect = { actions.onUpdateClockDateFormat(it) }
        )
    }
}

/**
 * Format › Date. With a layout that has no date (D-14) it stays on screen but disabled: dimmed, not tappable and
 * exposed as disabled, with a notice; the saved date format is kept.
 */
@Composable
private fun EditClockDateSubsection(
    showsDate: Boolean,
    selectedKey: String,
    nowMillis: Long,
    onSelect: (String) -> Unit
) {
    val dimmed = Modifier.alpha(if (showsDate) 1f else EditClockMetrics.DISABLED_ALPHA)
    Column {
        FormatSubtitle(text = stringResource(R.string.home_clock_date_format_label), modifier = dimmed)
        if (!showsDate) {
            EditClockNotice(
                text = stringResource(R.string.home_clock_format_no_date),
                modifier = Modifier.padding(bottom = AureoleDS.dimens.small)
            )
        }
        EditClockDateTiles(
            selectedKey = selectedKey,
            nowMillis = nowMillis,
            onSelect = onSelect,
            enabled = showsDate,
            modifier = dimmed
        )
    }
}

/**
 * A notice of the clock editor: the info icon (16 dp) and [text] ("This layout doesn't show the date.", and "No room
 * to grow…" under "Text size", clock-round-10-2 RF-10). The icon sits on the first line, centered on its height, so a
 * notice of two lines does not leave it floating between them (clock-round-13 RF-08, D-06 A).
 */
@Composable
internal fun EditClockNotice(text: String, modifier: Modifier = Modifier) {
    val textStyle = AureoleDS.typography.bodySmall
    val iconSize = AureoleDS.dimens.iconSmall
    val firstLine = with(LocalDensity.current) { textStyle.lineHeight.toDp() }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        AureoleDS.icons.Info(
            tint = AureoleDS.colors.onSurfaceMedium,
            modifier = Modifier
                .padding(top = maxOf((firstLine - iconSize) / 2, AureoleDS.dimens.zero))
                .size(iconSize)
        )
        AureoleText(
            text = text,
            color = AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(style = textStyle)
        )
    }
}

/**
 * Sub-label of the format options ("Time", "Date"): shares the section title's start inset,
 * so both sit on one line.
 */
@Composable
private fun FormatSubtitle(text: String, modifier: Modifier = Modifier) {
    AureoleText(
        text = text,
        color = AureoleDS.colors.onSurfaceMedium,
        modifier = modifier.padding(
            bottom = AureoleDS.dimens.small
        ),
        format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall)
    )
}

@AureolePreview
@Composable
private fun EditClockSectionsPreview() {
    AureoleLauncherTheme {
        Column(
            modifier = Modifier
                .background(AureoleDS.colors.surface)
                .padding(AureoleDS.dimens.medium)
        ) {
            EditClockStyleSection(
                uiState = MainUiState(),
                actions = createDefaultHomeScreenActions(),
                tempCustomGreeting = "Bem-vindo",
                onGreetingChange = {}
            )
        }
    }
}
