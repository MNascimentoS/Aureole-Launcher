package dev.mnascimentos.aureole.feature.home.components.clock

import android.text.format.DateFormat
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.ClockHeaderUtils
import dev.mnascimentos.aureole.composable.clock.model.CLOCK_TIME_PATTERN_12H
import dev.mnascimentos.aureole.composable.clock.model.formatClockSample
import dev.mnascimentos.aureole.composable.sheets.PickFontBottomSheet
import dev.mnascimentos.aureole.composable.sheets.model.ComponentFontOptions
import dev.mnascimentos.aureole.composable.sheets.model.ThemePickerSheetOptions
import dev.mnascimentos.aureole.composable.showsHomeSheetLogo
import dev.mnascimentos.aureole.core.data.model.resolveClockFont
import dev.mnascimentos.aureole.core.data.model.resolveClockLayout
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.editingClockSize
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockRoom
import dev.mnascimentos.aureole.feature.home.components.clock.model.showsNoRoomToGrow
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions

/**
 * The launcher font picker opened by the clock editor (RF-B2 to B5): "Clock font", "Launcher font" first, the
 * time in [uiState]'s format written in each font, the "Clock weight" switch (RF-05, D-04 A) and the "Text size"
 * (clock-round-10-2 RF-06), with its "No room to grow" notice (RF-10). Every choice goes straight to [actions]
 * (auto-save, like the rest of the editor), so [preview] (the edited clock) shows it at once.
 */
@Composable
internal fun EditClockFontPicker(
    uiState: MainUiState,
    actions: HomeScreenActions,
    onDismissRequest: () -> Unit,
    preview: (@Composable BoxScope.() -> Unit)? = null,
    nowMillis: Long = System.currentTimeMillis()
) {
    val font = resolveClockFont(uiState.clockFontFamily, uiState.clockFontBold)
    val pattern = ClockHeaderUtils.resolveClockTimePattern(
        uiState.clockTimeFormat,
        DateFormat.is24HourFormat(LocalContext.current)
    )
    val title = stringResource(R.string.home_clock_font_title)
    val openSettings: (() -> Unit)? = if (showsHomeSheetLogo()) actions.onSettingsClick else null
    val showsNoRoom = showsNoRoomToGrow(
        textSizeKey = uiState.clockTextSize,
        room = ClockRoom(
            size = uiState.editingClockSize,
            hasFreeHeight = uiState.editingClockId == null,
            sidePaddingDp = AureoleDS.dimens.large.value
        ),
        lines = resolveClockLayout(uiState.clockStyle, uiState.clockMessage).layout.lines,
        fontScale = LocalDensity.current.fontScale,
        isTwelveHour = pattern == CLOCK_TIME_PATTERN_12H
    )
    PickFontBottomSheet(
        selectedFontName = font.fontKey,
        onFontSelected = actions.onUpdateClockFontFamily,
        onDismissRequest = onDismissRequest,
        options = ThemePickerSheetOptions(
            componentFont = ComponentFontOptions(
                title = title,
                subtitle = null,
                sectionLabel = title,
                sample = formatClockSample(pattern, LocalConfiguration.current.locales[0], nowMillis),
                isBold = font.isBold,
                onBoldChange = actions.onUpdateClockFontBold,
                preview = preview,
                onSettingsClick = openSettings,
                boldLabel = stringResource(R.string.home_clock_font_weight),
                extraSection = {
                    EditClockTextSizeSection(
                        selectedKey = uiState.clockTextSize,
                        onSelect = actions.onUpdateClockTextSize,
                        showsNoRoom = showsNoRoom
                    )
                }
            )
        )
    )
}

@AureolePreview
@Composable
private fun EditClockFontPickerPreview() {
    AureoleLauncherTheme {
        EditClockFontPicker(
            uiState = MainUiState(clockFontFamily = "Montserrat"),
            actions = createDefaultHomeScreenActions(),
            onDismissRequest = {},
            nowMillis = PREVIEW_NOW_MILLIS
        )
    }
}
