package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronLeft
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronRight
import dev.mnascimentos.aureole.core.designsystem.icons.Plus
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsGridCallbacks
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.HubGlass
import dev.mnascimentos.aureole.feature.home.components.overlays.model.HubSurface
import dev.mnascimentos.aureole.feature.home.components.overlays.model.hubGlassAlpha

/**
 * A card of the widget hub (hub-widgets RF-13 to RF-17, print 08): the icon on the top start and a "+" on the top
 * end, the name and the sentence, a divider and the "See details" link. Tapping the "+" or anywhere above the divider
 * adds the item, telling [AddWidgetsGridCallbacks.onAdd] where the icon is, in the window; only the link opens the
 * preview sheet, telling [AddWidgetsGridCallbacks.onDetails] where the card is, in the root. [isSelected] marks the
 * card whose sheet is open. It is glass or solid as [glass] says (D-13 A, D-15 A).
 */
@Composable
internal fun CustomizeAddCard(
    item: CustomizeAddItem,
    isSelected: Boolean,
    callbacks: AddWidgetsGridCallbacks,
    modifier: Modifier = Modifier,
    glass: HubGlass = HubGlass()
) {
    var bounds by remember { mutableStateOf<Rect?>(null) }
    var icon by remember { mutableStateOf<Rect?>(null) }
    val name = stringResource(item.labelRes)
    val sentence = stringResource(item.descriptionRes)
    val addLabel = stringResource(R.string.home_customize_add_button_description, name)
    val onAdd = { callbacks.onAdd(item, icon) }
    val shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium)
    Column(
        modifier = modifier
            .onGloballyPositioned { bounds = it.boundsInRoot() }
            .hubCardSurface(glass, shape)
            .then(selectedBorder(isSelected, shape))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clickable(onClick = onAdd)
                .clearAndSetSemantics {
                    contentDescription = "$addLabel. $sentence"
                    role = Role.Button
                    onClick {
                        onAdd()
                        true
                    }
                }
                .padding(start = AureoleDS.dimens.small, top = AureoleDS.dimens.small, end = AureoleDS.dimens.small)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                CustomizeIconBox(
                    isSelected = false,
                    modifier = Modifier.onGloballyPositioned { icon = it.boundsInWindow() },
                    isElevated = true
                ) { tint ->
                    CustomizeItemIcon(item = item, modifier = Modifier.size(AureoleDS.dimens.iconLarge), tint = tint)
                }
                CardPlusButton(onClick = onAdd)
            }
            Spacer(modifier = Modifier.height(AureoleDS.dimens.small))
            CardTexts(name = name, sentence = sentence)
            Spacer(modifier = Modifier.height(AureoleDS.dimens.small))
        }
        CardDivider()
        CardDetailsLink(name = name, onClick = { callbacks.onDetails(item, bounds) })
    }
}

/** Name and sentence: written to fit one line at 384 dp, they may take a second one before cutting (RF-16). */
@Composable
private fun CardTexts(name: String, sentence: String) {
    AureoleText(
        text = name,
        color = AureoleDS.colors.onSurfaceHigh,
        format = AureoleTextFormatParams(
            style = AureoleDS.typography.titleMedium,
            maxLines = CustomizeMetrics.CARD_TEXT_MAX_LINES,
            overflow = TextOverflow.Ellipsis
        )
    )
    AureoleText(
        text = sentence,
        color = AureoleDS.colors.onSurfaceMedium,
        modifier = Modifier.padding(top = AureoleDS.dimens.minimal),
        format = AureoleTextFormatParams(
            style = AureoleDS.typography.smallText,
            maxLines = CustomizeMetrics.CARD_TEXT_MAX_LINES,
            overflow = TextOverflow.Ellipsis
        )
    )
}

/** The "+" in a 36 dp circle, on a 48 dp touch target that reaches into the card's padding (RF-13). */
@Composable
private fun CardPlusButton(onClick: () -> Unit) {
    Box(modifier = Modifier.size(AureoleDS.dimens.iconXLarge), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .requiredSize(AureoleDS.dimens.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(AureoleDS.dimens.iconXLarge)
                    .hubElevation(CircleShape, CustomizeMetrics.PLUS_SHINE_ALPHA)
                    .background(AureoleDS.colors.onSurfaceMedium),
                contentAlignment = Alignment.Center
            ) {
                AureoleDS.icons.Plus(
                    modifier = Modifier.size(AureoleDS.dimens.iconMedium),
                    tint = AureoleDS.colors.background
                )
            }
        }
    }
}

@Composable
private fun CardDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AureoleDS.dimens.small)
            .height(AureoleDS.dimens.borderMinimal)
            .background(AureoleDS.colors.onSurfaceMedium.copy(alpha = CustomizeMetrics.CARD_DIVIDER_ALPHA))
    )
}

/** "See details ›": the only part of the card that opens the preview sheet (RF-15), 48 dp tall with its padding. */
@Composable
private fun CardDetailsLink(name: String, onClick: () -> Unit) {
    val description = stringResource(R.string.home_customize_card_details_description, name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
            .padding(start = AureoleDS.dimens.small, end = AureoleDS.dimens.small, bottom = AureoleDS.dimens.xSmall)
            .height(CustomizeMetrics.CARD_LINK_HEIGHT),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AureoleText(
            text = stringResource(R.string.home_customize_card_details),
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier.weight(1f, fill = false),
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.smallText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        )
        Spacer(modifier = Modifier.width(AureoleDS.dimens.xxSmall))
        val chevron = Modifier.size(AureoleDS.dimens.iconSmall)
        // The card is mirrored as a whole: the chevron points to where the row ends.
        if (LocalLeftHanded.current) {
            AureoleDS.icons.ChevronLeft(modifier = chevron, tint = AureoleDS.colors.onSurfaceMedium)
        } else {
            AureoleDS.icons.ChevronRight(modifier = chevron, tint = AureoleDS.colors.onSurfaceMedium)
        }
    }
}

@Composable
@ReadOnlyComposable
private fun selectedBorder(isSelected: Boolean, shape: Shape): Modifier =
    if (isSelected) {
        Modifier.border(CustomizeMetrics.SELECTED_BORDER, AureoleDS.colors.onSurfaceHigh, shape)
    } else {
        Modifier
    }

/**
 * The surface of a hub card (RF-17). The hub is flat behind it, so there is nothing to blur: the glass is a light
 * gradient from the top corner, a light outline brighter on the top edge and a shadow. With the user's glass off it is
 * the solid `surfaceVariant` at half strength, with the same outline and shadow (D-15 A). The fill sits on an opaque
 * `background`, so the shadow never shows through the card.
 */
@Composable
@ReadOnlyComposable
private fun Modifier.hubCardSurface(glass: HubGlass, shape: Shape): Modifier {
    val colors = AureoleDS.colors
    val fill = when (glass.surface) {
        HubSurface.GLASS -> {
            val top = hubGlassAlpha(CustomizeMetrics.GLASS_TOP_ALPHA, glass.opacity)
            val mid = hubGlassAlpha(CustomizeMetrics.GLASS_MID_ALPHA, glass.opacity)
            val bottom = hubGlassAlpha(CustomizeMetrics.GLASS_BOTTOM_ALPHA, glass.opacity)
            val stops = arrayOf(
                0f to colors.onSurfaceMedium.copy(alpha = top),
                CustomizeMetrics.GLASS_MID_STOP to colors.surfaceVariant.copy(alpha = mid),
                1f to colors.surface.copy(alpha = bottom)
            )
            Modifier.drawBehind {
                val end = Offset(size.height * CustomizeMetrics.GLASS_SLANT, size.height)
                drawRect(Brush.linearGradient(colorStops = stops, start = Offset.Zero, end = end))
            }
        }
        HubSurface.SOLID -> Modifier.background(colors.surfaceVariant.copy(alpha = CustomizeMetrics.CARD_ALPHA))
    }
    val shine = CustomizeMetrics.GLASS_BORDER_ALPHA + CustomizeMetrics.CARD_SHINE_ALPHA
    val outline = Brush.verticalGradient(
        0f to colors.onSurfaceHigh.copy(alpha = shine),
        CustomizeMetrics.SHINE_END to colors.onSurfaceMedium.copy(alpha = CustomizeMetrics.GLASS_BORDER_ALPHA),
        1f to colors.onSurfaceMedium.copy(alpha = CustomizeMetrics.GLASS_BORDER_ALPHA)
    )
    return shadow(AureoleDS.dimens.floatingElevation, shape)
        .clip(shape)
        .background(colors.background)
        .then(fill)
        .border(AureoleDS.dimens.borderMinimal, outline, shape)
}

/** A raised piece of a hub card (the "+", the icon square): a 4 dp shadow and a shine on its top edge (RF-17). */
@Composable
@ReadOnlyComposable
internal fun Modifier.hubElevation(shape: Shape, shineAlpha: Float): Modifier {
    val shine = Brush.verticalGradient(
        0f to AureoleDS.colors.onSurfaceHigh.copy(alpha = shineAlpha),
        CustomizeMetrics.SHINE_END to Color.Transparent
    )
    return shadow(CustomizeMetrics.ELEVATED_SHADOW, shape)
        .clip(shape)
        .border(AureoleDS.dimens.borderMinimal, shine, shape)
}

@AureolePreview
@Composable
private fun CustomizeAddCardPreview() {
    AureoleLauncherTheme {
        Row(
            modifier = Modifier.background(AureoleDS.colors.background).padding(AureoleDS.dimens.medium),
            horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
        ) {
            val callbacks = AddWidgetsGridCallbacks(onAdd = { _, _ -> }, onDetails = { _, _ -> })
            CustomizeAddCard(CustomizeAddItem.CLOCK, isSelected = false, callbacks, Modifier.weight(1f))
            CustomizeAddCard(
                item = CustomizeAddItem.QUICK_BUTTON,
                isSelected = true,
                callbacks = callbacks,
                modifier = Modifier.weight(1f),
                glass = HubGlass(isEnabled = false)
            )
        }
    }
}
