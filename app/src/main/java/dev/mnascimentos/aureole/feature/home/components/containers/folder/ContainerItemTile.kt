package dev.mnascimentos.aureole.feature.home.components.containers.folder

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.utils.glassBlurRadius
import dev.mnascimentos.aureole.core.designsystem.utils.glassSurface
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerItemGlass

/**
 * The background of an item of a group, of [color] and clipped to [shape]: glass tinted by it with a [glass], the
 * same blur as the group's and the card of the clock's; else the color itself.
 */
@Composable
internal fun Modifier.containerItemTile(color: Color, glass: ContainerItemGlass?, shape: RoundedCornerShape): Modifier =
    if (glass != null && color != Color.Transparent) {
        glassSurface(
            hazeState = glass.hazeState,
            blurRadius = glassBlurRadius(AureoleDS.dimens.large),
            tint = color.copy(alpha = glass.tintAlpha),
            shape = shape
        ).clip(shape)
    } else {
        clip(shape).background(color)
    }
