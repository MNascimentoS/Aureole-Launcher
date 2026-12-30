package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.ClockHeader
import dev.mnascimentos.aureole.composable.clock.model.ClockHazeConfig
import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderConfig
import dev.mnascimentos.aureole.composable.clock.model.ResolvedClockConfig
import dev.mnascimentos.aureole.composable.clock.model.resolveClockColor
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.composable.homeClockState
import dev.mnascimentos.aureole.core.data.model.ClockCardFill
import dev.mnascimentos.aureole.core.data.model.ClockTextSize
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleColors
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.clockLaunchRequest
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.isClockBackgroundEnabled
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.common.homeHold
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHold
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions

/**
 * The clock on the home. With [onLongClick] it holds like every component and a tap opens the clock app of the
 * device, with no ripple; without it, no gesture at all.
 */
@Composable
fun HomeClockHeader(
    modifier: Modifier = Modifier,
    hazeConfig: ClockHazeConfig = ClockHazeConfig(),
    config: ClockHeaderConfig = ClockHeaderConfig(),
    onLongClick: (() -> Unit)? = null,
    isCentered: Boolean = false
) {
    val appearance = homeAppearanceState()
    val clockState = homeClockState()
    val context = LocalContext.current
    val actions = LocalHomeActions.current
    // On the home the clock holds like every component: marked, its editor when let go, or the Customize.
    val holdModifier = if (onLongClick != null) {
        val hold = rememberHomeHold(onMenu = onLongClick, onClick = { actions.onLaunch(clockLaunchRequest(context)) })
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
        resolvedConfig = resolveClockConfig(config, clockState, AureoleDS.colors),
        modifier = modifier.then(holdModifier),
        hazeConfig = resolveClockHazeConfig(hazeConfig, appearance, clockState, config),
        isCentered = isCentered
    )
}

internal fun resolveClockConfig(
    config: ClockHeaderConfig,
    clockState: ClockUiState,
    colors: AureoleColors? = null
): ResolvedClockConfig {
    return ResolvedClockConfig(
        style = config.style ?: clockState.clockStyle,
        customGreeting = config.customGreeting ?: clockState.clockCustomGreeting,
        message = config.message ?: clockState.clockMessage,
        alignment = config.alignment ?: clockState.clockAlignment,
        fontFamily = config.fontFamily ?: clockState.clockFontFamily,
        isFontBold = config.isFontBold ?: clockState.clockFontBold,
        textSize = ClockTextSize.fromKey(config.textSize ?: clockState.clockTextSize),
        timeFormat = config.timeFormat ?: clockState.clockTimeFormat,
        dateFormat = config.dateFormat ?: clockState.clockDateFormat,
        textColor = resolveClockColor(
            legacyArgb = config.textColor ?: clockState.clockTextColor,
            refJson = if (config.textColor != null) config.textColorRef else clockState.clockTextColorRef,
            colors = colors
        ),
        backgroundColor = resolveClockColor(
            legacyArgb = config.backgroundColor ?: clockState.clockBackgroundColor,
            refJson = if (config.backgroundColor != null) {
                config.backgroundColorRef
            } else {
                clockState.clockBackgroundColorRef
            },
            colors = colors
        )
    )
}

/**
 * The card and its fill in [config] win over the ones of the state, as the other fields of [resolveClockConfig]. Glass
 * or solid is the clock's pick, over the glass of the launcher; never glass where the device cannot blur.
 */
internal fun resolveClockHazeConfig(
    hazeConfig: ClockHazeConfig,
    appearance: AppearanceUiState,
    clockState: ClockUiState,
    config: ClockHeaderConfig = ClockHeaderConfig()
): ClockHazeConfig {
    val fill = ClockCardFill.fromKey(config.cardFill ?: clockState.clockCardFill)
    return ClockHazeConfig(
        hazeState = hazeConfig.hazeState,
        isHazeEnabled = appearance.isHazeSupported &&
            fill.isGlass(hazeConfig.isHazeEnabled || appearance.isHazeEnabled),
        hazeOpacity = if (hazeConfig.isHazeEnabled) hazeConfig.hazeOpacity else appearance.hazeOpacity,
        isBackgroundEnabled = hazeConfig.isBackgroundEnabled &&
            (config.isBackgroundEnabled ?: clockState.isClockBackgroundEnabled),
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
