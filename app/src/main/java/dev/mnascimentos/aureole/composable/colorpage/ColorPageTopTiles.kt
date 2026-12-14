package dev.mnascimentos.aureole.composable.colorpage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageFill
import dev.mnascimentos.aureole.composable.colorpage.model.glassStripOf
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/**
 * The "None" tile of a color page (clock-round-10-2 RF-13): the dashed dot over the background of the current theme,
 * as the "Theme" tile, with no outline; the selected one has the light border.
 */
@Composable
fun NoneColorTile(
    name: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    ThemeTile(name = name, isSelected = isSelected, onSelect = onSelect, modifier = modifier) {
        NoneColorDot(modifier = Modifier.size(AureoleDS.dimens.iconMediumSmall), hasInset = false)
    }
}

/** A fill of the card (D-52), the size of the color tiles: its strip and its name, next to "None". */
@Composable
internal fun ColorPageFillTile(fill: ColorPageFill, modifier: Modifier = Modifier) {
    ThemeTile(name = fill.name, isSelected = fill.isSelected, onSelect = fill.onSelect, modifier = modifier) {
        val shape = RoundedCornerShape(AureoleDS.dimens.radiusMinimal)
        val single = fill.strip.singleOrNull()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(AureoleDS.dimens.iconMediumSmall)
                .clip(shape)
                .then(
                    if (single != null) {
                        Modifier.background(single)
                    } else {
                        Modifier
                            .background(Brush.horizontalGradient(fill.strip))
                            .border(AureoleDS.dimens.borderMinimal, AureoleDS.colors.outline, shape)
                    }
                )
        )
    }
}

/** A tile in the colors of the current theme: a [mark] over its [name], with the light border when [isSelected]. */
@Composable
private fun ThemeTile(
    name: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    mark: @Composable () -> Unit
) {
    val colors = AureoleDS.colors
    val shape = RoundedCornerShape(AureoleDS.dimens.radiusSmall)
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = AureoleDS.dimens.sizeLarge)
            .clip(shape)
            .background(colors.background)
            .border(AureoleDS.dimens.borderMax, if (isSelected) colors.onSurfaceHigh else Color.Transparent, shape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onSelect)
            .padding(AureoleDS.dimens.xSmall),
        verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        mark()
        AureoleText(
            text = name,
            color = colors.onSurfaceHigh,
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.smallTitle,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        )
    }
}

@AureolePreview
@Composable
private fun ColorPageTopTilesPreview() {
    AureoleLauncherTheme {
        val color = AureoleDS.colors.surfaceVariant
        Row(
            modifier = Modifier.background(AureoleDS.colors.surface).padding(AureoleDS.dimens.medium),
            horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
        ) {
            NoneColorTile(name = "None", isSelected = false, onSelect = {}, modifier = Modifier.weight(1f))
            ColorPageFillTile(
                fill = ColorPageFill("Glass", glassStripOf(color), isSelected = true, onSelect = {}),
                modifier = Modifier.weight(1f)
            )
            ColorPageFillTile(
                fill = ColorPageFill("Solid", listOf(color), isSelected = false, onSelect = {}),
                modifier = Modifier.weight(1f)
            )
        }
    }
}
