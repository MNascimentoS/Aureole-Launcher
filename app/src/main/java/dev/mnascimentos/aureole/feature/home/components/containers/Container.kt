package dev.mnascimentos.aureole.feature.home.components.containers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.CONTAINER_BACKGROUND_THEME_REF
import dev.mnascimentos.aureole.core.data.model.ContainerItemSpacing
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.glassBlurRadius
import dev.mnascimentos.aureole.core.designsystem.utils.glassSurface
import dev.mnascimentos.aureole.feature.home.components.containers.model.ContainerColumnConfig
import dev.mnascimentos.aureole.feature.home.components.containers.model.ContainerConfig
import dev.mnascimentos.aureole.feature.home.components.containers.model.ContainerRowConfig

/** Glass for the container, under [tint]; none without a [hazeState]. */
private fun Modifier.containerGlass(
    hazeState: HazeState?,
    blurRadius: Dp,
    tint: Color,
    shape: RoundedCornerShape
): Modifier = if (hazeState != null) glassSurface(hazeState, blurRadius, tint, shape) else this

/** The group's own color, solid; the glass, when on, already has it as its tint. */
private fun getBackgroundColor(isBgEnabled: Boolean, hasHaze: Boolean, surfaceColor: Color): Color =
    if (isBgEnabled && !hasHaze) surfaceColor else Color.Transparent

private fun getVerticalArrangement(position: String): Arrangement.Vertical {
    return when (position) {
        "Top" -> Arrangement.Top
        "Center" -> Arrangement.Center
        "Bottom" -> Arrangement.Bottom
        "Space Evenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.SpaceBetween
    }
}

private fun getHorizontalArrangement(position: String): Arrangement.Horizontal {
    return when (position) {
        "Top", "Left" -> Arrangement.Start
        "Center" -> Arrangement.Center
        "Bottom", "Right" -> Arrangement.End
        "Space Evenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.SpaceBetween
    }
}

@Composable
fun Container(
    config: ContainerConfig,
    onFolderClick: (AppFolder, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState = LocalHomeUiState.current
    // The group background (RF-E3): "Theme" is the theme surface of before; null draws no background and no glass.
    val hasBackground = config.backgroundColorRef != null
    val surfaceColor = config.backgroundColorRef?.resolve(AureoleDS.colors) ?: AureoleDS.colors.surface
    // Glass or solid is the group's pick, over the glass of the launcher; never glass where the device cannot blur.
    val isGlass = uiState.isHazeSupported && config.backgroundFill.isGlass(uiState.isHazeEnabled)
    val hasHaze = hasBackground && isGlass && (config.hazeState != null)

    // The same blur as the card of the clock, so two glasses side by side on the home look alike.
    val blurRadius = glassBlurRadius(AureoleDS.dimens.large)

    val hazeModifier = Modifier.containerGlass(
        hazeState = config.hazeState.takeIf { hasHaze },
        blurRadius = blurRadius,
        tint = surfaceColor.copy(alpha = uiState.hazeOpacity),
        shape = RoundedCornerShape(AureoleDS.dimens.radiusLarge)
    )
    val backgroundColor = getBackgroundColor(hasBackground, hasHaze, surfaceColor)
    val shouldExpand = config.isExpandCell

    val boxModifier = modifier.then(if (shouldExpand) Modifier.fillMaxSize() else Modifier)

    Box(
        modifier = boxModifier
    ) {
        if (config.orientation.equals("Horizontal", ignoreCase = true)) {
            val horizontalArrangement = getHorizontalArrangement(config.position)
            ContainerRow(
                config = config,
                rowConfig = ContainerRowConfig(
                    backgroundColor = backgroundColor,
                    horizontalArrangement = horizontalArrangement,
                    onFolderClick = onFolderClick,
                    shouldExpand = shouldExpand
                ),
                modifier = if (hasBackground) hazeModifier else Modifier
            )
        } else {
            val verticalArrangement = getVerticalArrangement(config.position)
            ContainerColumn(
                config = config,
                columnConfig = ContainerColumnConfig(
                    backgroundColor = backgroundColor,
                    verticalArrangement = verticalArrangement,
                    onFolderClick = onFolderClick,
                    shouldExpand = shouldExpand
                ),
                modifier = if (hasBackground) hazeModifier else Modifier
            )
        }
    }
}

/** Room around each item for the group's [ContainerItemSpacing] (RF-D3): NORMAL is the old one. */
@Composable
@ReadOnlyComposable
internal fun ContainerItemSpacing.itemPadding(): Dp = when (this) {
    ContainerItemSpacing.TIGHT -> AureoleDS.dimens.zero
    ContainerItemSpacing.NORMAL -> AureoleDS.dimens.xxSmall
    ContainerItemSpacing.WIDE -> AureoleDS.dimens.xSmall
}

/** The background of each item of the group: its color, solid; transparent for "None". */
@Composable
@ReadOnlyComposable
internal fun containerItemColor(ref: ThemeColorRef?): Color =
    ref?.resolve(AureoleDS.colors) ?: Color.Transparent

@AureolePreview
@Composable
private fun ContainerPreview() {
    AureoleLauncherTheme {
        Box(
            modifier = Modifier
                .padding(AureoleDS.dimens.medium)
        ) {
            Container(
                config = ContainerConfig(
                    panelId = "preview_container",
                    position = "Center",
                    orientation = "Horizontal",
                    isBackgroundEnabled = true,
                    backgroundColorRef = CONTAINER_BACKGROUND_THEME_REF
                ),
                onFolderClick = { _, _ -> }
            )
        }
    }
}
