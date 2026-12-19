package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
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
import dev.mnascimentos.aureole.feature.home.components.overlays.model.HubBlockSize
import dev.mnascimentos.aureole.feature.home.components.overlays.model.blockSize

/**
 * A card of the widget hub (hub-widgets RF-13 to RF-16; customize-hub-changes RF-01 to RF-03): the icon on the top
 * start and a "+" on the top end, the name and the sentence, a divider and the "See details" line. Tapping anywhere
 * above the divider, or the line, opens the preview sheet ([AddWidgetsGridCallbacks.onDetails]); only the "+" adds the
 * item, telling [AddWidgetsGridCallbacks.onAdd] where the icon is, in the window. [isSelected] marks the card whose
 * sheet is open. The card is plain, whatever the user's "Cards and glass": the fill of the Customize rows and a flat
 * outline, with no gradient, shine or shadow (D-01 B). The opaque `background` under the fill keeps the backdrop of
 * the hub from showing through the card (RF-09).
 */
@Composable
internal fun CustomizeAddCard(
    item: CustomizeAddItem,
    isSelected: Boolean,
    callbacks: AddWidgetsGridCallbacks,
    modifier: Modifier = Modifier
) {
    var icon by remember { mutableStateOf<Rect?>(null) }
    val name = stringResource(item.labelRes)
    val shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium)
    val onDetails = { callbacks.onDetails(item) }
    Column(
        modifier = modifier
            .clip(shape)
            .background(AureoleDS.colors.background)
            .background(AureoleDS.colors.surfaceVariant.copy(alpha = CustomizeMetrics.CARD_ALPHA))
            .cardBorder(isSelected, shape)
    ) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            CardBody(
                item = item,
                onDetails = onDetails,
                onIconPlaced = { icon = it },
                modifier = Modifier.fillMaxWidth().align(Alignment.TopStart)
            )
            CardPlusButton(
                description = stringResource(R.string.home_customize_add_button_description, name),
                onClick = { callbacks.onAdd(item, icon) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = AureoleDS.dimens.small, end = AureoleDS.dimens.small)
            )
        }
        CardDivider()
        CardDetailsLink(name = name, onClick = onDetails)
    }
}

/**
 * Everything above the divider but the "+": the icon, the name and the sentence. One button for TalkBack, which reads
 * "name. sentence. takes 4 by 2" with the action "See details" (RF-02, RF-04).
 */
@Composable
private fun CardBody(
    item: CustomizeAddItem,
    onDetails: () -> Unit,
    onIconPlaced: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val name = stringResource(item.labelRes)
    val sentence = stringResource(item.descriptionRes)
    val detailsLabel = stringResource(R.string.home_customize_card_details)
    val size = item.blockSize()
    val sizeLabel = stringResource(R.string.home_customize_card_size_description, size.columns, size.rows)
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onDetails)
            .clearAndSetSemantics {
                contentDescription = "$name. $sentence. $sizeLabel"
                role = Role.Button
                onClick(label = detailsLabel) {
                    onDetails()
                    true
                }
            }
            .padding(start = AureoleDS.dimens.small, top = AureoleDS.dimens.small, end = AureoleDS.dimens.small)
    ) {
        CustomizeIconBox(
            isSelected = false,
            modifier = Modifier.onGloballyPositioned { onIconPlaced(it.boundsInWindow()) }
        ) { tint ->
            CustomizeItemIcon(item = item, modifier = Modifier.size(AureoleDS.dimens.iconLarge), tint = tint)
        }
        Spacer(modifier = Modifier.height(AureoleDS.dimens.small))
        CardTexts(name = name, sentence = sentence, size = size)
        Spacer(modifier = Modifier.height(AureoleDS.dimens.small))
    }
}

/**
 * Name and sentence: written to fit one line at 384 dp, they may take a second one before cutting (RF-16). The size
 * badge sits on the line of the name, against the end, `xSmall` after the name, which gives way (D-03 A).
 */
@Composable
private fun CardTexts(name: String, sentence: String, size: HubBlockSize) = Column {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        AureoleText(
            text = name,
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier.weight(1f),
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.titleMedium,
                maxLines = CustomizeMetrics.CARD_TEXT_MAX_LINES,
                overflow = TextOverflow.Ellipsis
            )
        )
        Spacer(modifier = Modifier.width(AureoleDS.dimens.xSmall))
        CardSizeBadge(size = size)
    }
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

/**
 * The size the item arrives on the home with, in blocks ("4×2"), in the style of the badge of the release notes
 * (RF-04). Always read left to right, in the mirrored card too. TalkBack reads it with the body of the card.
 */
@Composable
private fun CardSizeBadge(size: HubBlockSize, modifier: Modifier = Modifier) {
    val tone = AureoleDS.colors.onSurfaceMedium
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusXSmall))
            .background(tone.copy(alpha = CustomizeMetrics.SIZE_BADGE_ALPHA))
            .padding(horizontal = AureoleDS.dimens.xSmall, vertical = AureoleDS.dimens.minimal)
    ) {
        AureoleText(
            text = stringResource(R.string.home_customize_card_size, size.columns, size.rows),
            color = tone,
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        )
    }
}

/**
 * The "+" in a 36 dp circle, on a 48 dp touch target that reaches into the card's padding (RF-13): the only part of
 * the card that adds the item. TalkBack reads "Add [name] to home".
 */
@Composable
private fun CardPlusButton(description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(AureoleDS.dimens.iconXLarge), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .requiredSize(AureoleDS.dimens.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClick)
                .clearAndSetSemantics {
                    contentDescription = description
                    role = Role.Button
                    onClick {
                        onClick()
                        true
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(AureoleDS.dimens.iconXLarge)
                    .clip(CircleShape)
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

/**
 * "See details" at the start and the chevron on the far end, `small` from the edge, as in the rows of the menu (RF-03);
 * 48 dp tall with its padding. It opens the preview sheet, as the body of the card does.
 */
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
            modifier = Modifier.weight(1f),
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.smallText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        )
        Spacer(modifier = Modifier.width(AureoleDS.dimens.xxSmall))
        val chevron = Modifier.size(AureoleDS.dimens.iconSmall)
        // The card is mirrored as a whole: the chevron points to where it sits, the outer edge.
        if (LocalLeftHanded.current) {
            AureoleDS.icons.ChevronLeft(modifier = chevron, tint = AureoleDS.colors.onSurfaceMedium)
        } else {
            AureoleDS.icons.ChevronRight(modifier = chevron, tint = AureoleDS.colors.onSurfaceMedium)
        }
    }
}

/** The flat outline of the card (D-01 B); the one whose sheet is open takes the thicker, lighter border instead. */
@Composable
@ReadOnlyComposable
private fun Modifier.cardBorder(isSelected: Boolean, shape: Shape): Modifier = if (isSelected) {
    border(CustomizeMetrics.SELECTED_BORDER, AureoleDS.colors.onSurfaceHigh, shape)
} else {
    val outline = AureoleDS.colors.onSurfaceMedium.copy(alpha = CustomizeMetrics.CARD_BORDER_ALPHA)
    border(AureoleDS.dimens.borderMinimal, outline, shape)
}

@AureolePreview
@Composable
private fun CustomizeAddCardPreview() {
    AureoleLauncherTheme {
        Row(
            modifier = Modifier.background(AureoleDS.colors.background).padding(AureoleDS.dimens.medium),
            horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
        ) {
            val callbacks = AddWidgetsGridCallbacks(onAdd = { _, _ -> }, onDetails = {})
            CustomizeAddCard(CustomizeAddItem.CLOCK, isSelected = false, callbacks, Modifier.weight(1f))
            CustomizeAddCard(CustomizeAddItem.QUICK_BUTTON, isSelected = true, callbacks, Modifier.weight(1f))
        }
    }
}
