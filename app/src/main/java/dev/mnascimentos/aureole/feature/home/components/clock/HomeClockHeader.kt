package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.clock.ClockHeader
import dev.mnascimentos.aureole.composable.clock.model.ClockHazeConfig
import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderConfig
import dev.mnascimentos.aureole.composable.clock.model.ResolvedClockConfig
import dev.mnascimentos.aureole.composable.clock.model.resolveClockColor
import dev.mnascimentos.aureole.core.data.model.ClockCardFill
import dev.mnascimentos.aureole.core.data.model.ClockTextSize
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleColors
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.isClockBackgroundEnabled
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.launchClockApp
import dev.mnascimentos.aureole.feature.home.components.common.homeHold
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHold
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * The clock on the home. With [onLongClick] it holds like every component and a tap opens the clock app of the
 * device, with no ripple (customize-screen-refactor D-31); without it, no gesture at all.
 */
@Composable
fun HomeClockHeader(
    modifier: Modifier = Modifier,
    hazeConfig: ClockHazeConfig = ClockHazeConfig(),
    config: ClockHeaderConfig = ClockHeaderConfig(),
    onLongClick: (() -> Unit)? = null,
    isCentered: Boolean = false
) {
    val uiState = LocalHomeUiState.current
    val context = LocalContext.current
    // On the home the clock holds like every component (RF-15): marked, its editor when let go, or the Customize.
    val holdModifier = if (onLongClick != null) {
        val hold = rememberHomeHold(onMenu = onLongClick, onClick = { launchClockApp(context) })
        Modifier
            .homeHold(
                hold,
                customizeLabel = stringResource(R.string.home_menu_customize_home),
                menuLabel = stringResource(R.string.home_clock_customize_title),
                showsPress = false
            )
            .semantics(mergeDescendants = true) {}
    } else {
        Modifier
    }
    ClockHeader(
        resolvedConfig = resolveClockConfig(config, uiState, AureoleDS.colors),
        modifier = modifier.then(holdModifier),
        hazeConfig = resolveClockHazeConfig(hazeConfig, uiState, config),
        isCentered = isCentered
    )
}

internal fun resolveClockConfig(
    config: ClockHeaderConfig,
    uiState: MainUiState,
    colors: AureoleColors? = null
): ResolvedClockConfig {
    return ResolvedClockConfig(
        style = config.style ?: uiState.clockStyle,
        customGreeting = config.customGreeting ?: uiState.clockCustomGreeting,
        message = config.message ?: uiState.clockMessage,
        alignment = config.alignment ?: uiState.clockAlignment,
        fontFamily = config.fontFamily ?: uiState.clockFontFamily,
        isFontBold = config.isFontBold ?: uiState.clockFontBold,
        textSize = ClockTextSize.fromKey(config.textSize ?: uiState.clockTextSize),
        timeFormat = config.timeFormat ?: uiState.clockTimeFormat,
        dateFormat = config.dateFormat ?: uiState.clockDateFormat,
        textColor = resolveClockColor(
            legacyArgb = config.textColor ?: uiState.clockTextColor,
            refJson = if (config.textColor != null) config.textColorRef else uiState.clockTextColorRef,
            colors = colors
        ),
        backgroundColor = resolveClockColor(
            legacyArgb = config.backgroundColor ?: uiState.clockBackgroundColor,
            refJson = if (config.backgroundColor != null) {
                config.backgroundColorRef
            } else {
                uiState.clockBackgroundColorRef
            },
            colors = colors
        )
    )
}

/**
 * The card and its fill in [config] win over the ones of the state, as the other fields of [resolveClockConfig]. Glass
 * or solid is the clock's pick, over the glass of the launcher (D-44); never glass where the device cannot blur.
 */
internal fun resolveClockHazeConfig(
    hazeConfig: ClockHazeConfig,
    uiState: MainUiState,
    config: ClockHeaderConfig = ClockHeaderConfig()
): ClockHazeConfig {
    val fill = ClockCardFill.fromKey(config.cardFill ?: uiState.clockCardFill)
    return ClockHazeConfig(
        hazeState = hazeConfig.hazeState,
        isHazeEnabled = uiState.isHazeSupported && fill.isGlass(hazeConfig.isHazeEnabled || uiState.isHazeEnabled),
        hazeOpacity = if (hazeConfig.isHazeEnabled) hazeConfig.hazeOpacity else uiState.hazeOpacity,
        isBackgroundEnabled = hazeConfig.isBackgroundEnabled &&
            (config.isBackgroundEnabled ?: uiState.isClockBackgroundEnabled),
        blursWallpaperOnly = hazeConfig.blursWallpaperOnly
    )
}

@AureolePreview
@Composable
private fun HomeClockHeaderPreview() {
    AureoleLauncherTheme {
        HomeClockHeader()
    }
}
