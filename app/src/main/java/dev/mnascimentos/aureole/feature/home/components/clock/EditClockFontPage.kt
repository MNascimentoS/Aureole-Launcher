package dev.mnascimentos.aureole.feature.home.components.clock

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.ClockHeaderUtils
import dev.mnascimentos.aureole.composable.clock.model.CLOCK_TIME_PATTERN_12H
import dev.mnascimentos.aureole.composable.clock.model.formatClockSample
import dev.mnascimentos.aureole.composable.clock.rememberWidestTimeDp
import dev.mnascimentos.aureole.composable.clock.timeTypeface
import dev.mnascimentos.aureole.composable.sheets.ComponentFontPage
import dev.mnascimentos.aureole.composable.sheets.model.ComponentFontOptions
import dev.mnascimentos.aureole.core.data.model.resolveClockFont
import dev.mnascimentos.aureole.core.data.model.resolveClockLayout
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.editingClockSize
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockRoom
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTimeText
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.showsNoRoomToGrow
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions

/**
 * The "Clock font" page of the clock editor, shown in the sheet itself in place of the tabs:
 * "Launcher font" first, the time in [clockState]'s format written in each font ([nowMillis]), the "Clock weight"
 * switch and the "Text size", with its "No room to grow" notice. Every
 * choice goes straight to [actions] (auto-save, like the rest of the editor), so the preview shows it at once, and
 * the page stays open.
 */
@Composable
internal fun EditClockFontPage(
    clockState: ClockUiState,
    actions: HomeScreenActions,
    nowMillis: Long = System.currentTimeMillis()
) {
    val font = resolveClockFont(clockState.clockFontFamily, clockState.clockFontBold)
    val pattern = ClockHeaderUtils.resolveClockTimePattern(
        clockState.clockTimeFormat,
        DateFormat.is24HourFormat(LocalContext.current)
    )
    val showsNoRoom = showsNoRoomToGrow(
        textSizeKey = clockState.clockTextSize,
        room = ClockRoom(
            size = clockState.editingClockSize,
            hasFreeHeight = clockState.editingClockId == null,
            sidePaddingDp = AureoleDS.dimens.large.value
        ),
        lines = resolveClockLayout(clockState.clockStyle, clockState.clockMessage).layout.lines,
        text = ClockTimeText(
            fontScale = LocalDensity.current.fontScale,
            isTwelveHour = pattern == CLOCK_TIME_PATTERN_12H,
            // The time in the picked font and weight: a wide one shrunk to fit shows the notice too.
            widestDpAt = rememberWidestTimeDp(font.timeTypeface(), pattern)
        )
    )
    ComponentFontPage(
        selectedFontName = font.fontKey,
        onFontSelected = actions.onUpdateClockFontFamily,
        options = ComponentFontOptions(
            sectionLabel = stringResource(R.string.home_clock_font_title),
            sample = formatClockSample(pattern, LocalConfiguration.current.locales[0], nowMillis),
            isBold = font.isBold,
            onBoldChange = actions.onUpdateClockFontBold,
            boldLabel = stringResource(R.string.home_clock_font_weight),
            extraSection = {
                EditClockTextSizeSection(
                    selectedKey = clockState.clockTextSize,
                    onSelect = actions.onUpdateClockTextSize,
                    showsNoRoom = showsNoRoom
                )
            }
        ),
        // The editor draws its content edge to edge; the page keeps the inset of the color page.
        modifier = Modifier.padding(horizontal = AureoleDS.dimens.small)
    )
}

@AureolePreview
@Composable
private fun EditClockFontPagePreview() {
    AureoleLauncherTheme {
        Box(modifier = Modifier.background(AureoleDS.colors.surface)) {
            EditClockFontPage(
                clockState = ClockUiState(clockFontFamily = "Montserrat"),
                actions = createDefaultHomeScreenActions(),
                nowMillis = PREVIEW_NOW_MILLIS
            )
        }
    }
}
