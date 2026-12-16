package dev.mnascimentos.aureole.feature.home.components.quickbutton

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.appitem.AureoleAppIcon
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.ShortcutType
import dev.mnascimentos.aureole.core.designsystem.palette.readableOn
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.glassBlurRadius
import dev.mnascimentos.aureole.core.designsystem.utils.glassSurface
import dev.mnascimentos.aureole.feature.home.components.common.homeHold
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHold
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.NoQuickButtonCallbacks
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.QuickButtonGlass
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.QuickButtonGridItemCallbacks
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.QuickButtonGridItemStyle
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.displayTitle
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.quickButtonGlassTint

@Composable
fun QuickButtonGridItem(
    model: QuickButtonModel,
    callbacks: QuickButtonGridItemCallbacks,
    modifier: Modifier = Modifier,
    style: QuickButtonGridItemStyle = QuickButtonGridItemStyle()
) {
    val appInfo = style.appInfo
    val outlineIcon = style.outlineIcon
    val iconSize = style.iconSize ?: AureoleDS.dimens.iconXLarge
    val shape = style.shape ?: RoundedCornerShape(AureoleDS.dimens.radiusMedium)
    val currentModel by rememberUpdatedState(model)
    val currentOnAction by rememberUpdatedState(callbacks.onAction)
    // Tap runs the action, hold marks and lets go into its settings, a longer hold opens the Customize (RF-15).
    val hold = rememberHomeHold(
        onMenu = callbacks.onLongPress,
        onClick = { currentOnAction(currentModel.shortcuts.click) }
    )

    val backgroundColor = model.appearance.backgroundColor.resolve(AureoleDS.colors)

    // The name (or the click action) is what TalkBack reads for the button (botao-rapido RF-01).
    val name = model.displayTitle(appInfo?.label)

    val baseModifier = modifier
        .fillMaxSize()
        .semantics { contentDescription = name }
        .homeHold(hold, customizeLabel = stringResource(R.string.home_menu_customize_home), showsPress = false)
        .quickButtonSurface(style.glass, backgroundColor, shape, glassBlurRadius(AureoleDS.dimens.large))

    val strokeModifier = if (model.appearance.strokeEnabled) {
        baseModifier.border(AureoleDS.dimens.minimal, model.appearance.strokeColor.resolve(AureoleDS.colors), shape)
    } else {
        baseModifier
    }

    Box(
        modifier = strokeModifier,
        contentAlignment = Alignment.Center
    ) {
        val clickShortcut = model.shortcuts.click
        if (clickShortcut.type == ShortcutType.OPEN_APP && appInfo != null) {
            AureoleAppIcon(app = appInfo, size = iconSize)
        } else {
            if (outlineIcon) {
                // Low contrast (RF-06): a slightly larger copy in a readable color sits behind the icon as its outline.
                Icon(
                    painter = painterResource(id = model.appearance.iconRes),
                    contentDescription = null,
                    tint = readableOn(backgroundColor, AureoleDS.colors),
                    modifier = Modifier.size(iconSize + AureoleDS.dimens.xxSmall)
                )
            }
            Icon(
                painter = painterResource(id = model.appearance.iconRes),
                contentDescription = null,
                tint = model.appearance.iconColor.resolve(AureoleDS.colors),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Glass tinted with the chosen color when the glass is on (RF-04), the flat color otherwise. [blurRadius] is read by
 * the caller so no composition local is read conditionally.
 */
private fun Modifier.quickButtonSurface(
    glass: QuickButtonGlass?,
    backgroundColor: Color,
    shape: RoundedCornerShape,
    blurRadius: Dp
): Modifier =
    if (glass != null) {
        glassSurface(
            hazeState = glass.hazeState,
            blurRadius = blurRadius,
            tint = quickButtonGlassTint(backgroundColor, glass.opacity),
            shape = shape
        ).clip(shape)
    } else {
        clip(shape).background(backgroundColor)
    }

@AureolePreview
@Composable
private fun QuickButtonGridItemPreview() {
    AureoleLauncherTheme {
        Box(modifier = Modifier.size(AureoleDS.dimens.radiusFull)) {
            QuickButtonGridItem(model = QuickButtonModel(), callbacks = NoQuickButtonCallbacks)
        }
    }
}
