package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.currentHourGreeting
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.controls.model.SegmentStyle
import dev.mnascimentos.aureole.composable.menu.AureoleMenuRow
import dev.mnascimentos.aureole.composable.menu.AureoleSwitchRow
import dev.mnascimentos.aureole.composable.menu.model.MenuRowParams
import dev.mnascimentos.aureole.composable.menu.model.SwitchRowParams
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
    onGreetingChange: (String) -> Unit
) {
    val choice = resolveClockLayout(uiState.clockStyle, uiState.clockMessage)
    Column(modifier = Modifier.fillMaxWidth()) {
        EditClockSectionHeader(title = stringResource(R.string.home_clock_layout))
        EditClockStyleCards(
            selectedKey = choice.layout.key,
            onSelect = { actions.onUpdateClockStyle(it.key) },
            alignment = uiState.clockAlignment
        )
        if (choice.layout.showsMessage) {
            Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
            EditClockSectionHeader(title = stringResource(R.string.home_clock_message))
            EditClockMessageControls(
                isCustom = choice.message == ClockMessage.CUSTOM,
                onCustomChange = { custom ->
                    val message = if (custom) ClockMessage.CUSTOM else ClockMessage.GREETING
                    actions.onUpdateClockMessage(message.key)
                },
                text = tempCustomGreeting,
                onTextChange = onGreetingChange
            )
        }
    }
}

/**
 * Style › Message: the "Custom text" switch (off = the greeting of the day) and, only with it on, the text field
 * (clock-round-10-2 RF-05): off, the field and the 8 dp above it leave the tab; turning it off keeps the saved text,
 * which comes back when it is on again. The field keeps its 56 dp and the "Greeting text" label on its border
 * (clock-round-10 D-02 A). Empty, its grey hint is the greeting of the hour the clock is showing (clock-round-11 RF-03).
 * No height animation, as the rest of the message section (see `EditClockPager`).
 */
@Composable
private fun EditClockMessageControls(
    isCustom: Boolean,
    onCustomChange: (Boolean) -> Unit,
    text: String,
    onTextChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AureoleSwitchRow(
            SwitchRowParams(
                title = stringResource(R.string.home_clock_custom_text),
                checked = isCustom,
                onCheckedChange = onCustomChange
            )
        )
        if (!isCustom) return@Column
        Spacer(modifier = Modifier.height(AureoleDS.dimens.xSmall))
        EditClockGreetingField(text = text, onTextChange = onTextChange)
    }
}

/**
 * The "Greeting text" field. Empty, its hint is the greeting the clock shows now, and nothing is saved until the user
 * types (clock-round-11 D-08 C); the label stays on the border, so the hint shows before the field is focused (D-09).
 * Every edit goes to [onTextChange], as before.
 */
@Composable
private fun EditClockGreetingField(text: String, onTextChange: (String) -> Unit) {
    val state = rememberTextFieldState(text)
    val latestOnChange by rememberUpdatedState(onTextChange)
    // Reports every edit as it is made, as the old onValueChange did.
    val reportsEdits = remember { InputTransformation { latestOnChange(asCharSequence().toString()) } }
    OutlinedTextField(
        state = state,
        inputTransformation = reportsEdits,
        labelPosition = TextFieldLabelPosition.Attached(alwaysMinimize = true),
        label = { AureoleText(stringResource(R.string.home_clock_greeting_text)) },
        placeholder = { AureoleText(currentHourGreeting()) },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AureoleDS.colors.onSurfaceHigh,
            unfocusedTextColor = AureoleDS.colors.onSurfaceHigh
        ),
        modifier = Modifier.fillMaxWidth()
    )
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
 * A notice of the clock editor: the info icon (16 dp) and [text], centered on each other ("This layout doesn't show
 * the date.", and "No room to grow…" under "Text size", clock-round-10-2 RF-10).
 */
@Composable
internal fun EditClockNotice(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        AureoleDS.icons.Info(
            tint = AureoleDS.colors.onSurfaceMedium,
            modifier = Modifier.size(AureoleDS.dimens.iconSmall)
        )
        AureoleText(
            text = text,
            color = AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodySmall)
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
