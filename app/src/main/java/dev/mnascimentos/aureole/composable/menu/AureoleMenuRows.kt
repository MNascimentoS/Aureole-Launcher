package dev.mnascimentos.aureole.composable.menu

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import dev.mnascimentos.aureole.composable.actions.holdToConfirm
import dev.mnascimentos.aureole.composable.menu.model.MENU_HOLD_MS
import dev.mnascimentos.aureole.composable.menu.model.MenuRowParams
import dev.mnascimentos.aureole.composable.mirror.LeftHandMirror
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronRight
import dev.mnascimentos.aureole.core.designsystem.icons.Delete
import dev.mnascimentos.aureole.core.designsystem.icons.Settings
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

private const val NOTE_ALPHA = 0.35f
private const val HOLD_FILL_ALPHA = 0.28f

/**
 * A 56 dp menu row: optional icon column, title and an optional chevron. Mirrored for left-handed users so the
 * icon sits at the thumb side. Destructive rows use the error color.
 */
@Composable
fun AureoleMenuRow(
    params: MenuRowParams,
    modifier: Modifier = Modifier
) {
    val titleColor = menuRowTitleColor(params.isDestructive)
    val holdProgress = remember { Animatable(0f) }
    val holdFill = AureoleDS.colors.error.copy(alpha = HOLD_FILL_ALPHA)
    LeftHandMirror {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = AureoleDS.dimens.menuRowHeight)
                .clip(RoundedCornerShape(AureoleDS.dimens.radiusSmall))
                .drawBehind { drawRect(color = holdFill, size = Size(size.width * holdProgress.value, size.height)) }
                .rowInput(params = params, progress = holdProgress)
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = AureoleDS.dimens.xxSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.small)
        ) {
            // The icon and the texts share a row of their own, aligned as the params ask; the chevron stays centered.
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = params.iconAlignment,
                horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.small)
            ) {
                params.icon?.let { icon -> MenuIconColumn(icon = icon, isDestructive = params.isDestructive) }
                MenuRowTexts(params = params, titleColor = titleColor, modifier = Modifier.weight(1f))
            }
            if (params.showChevron) MenuRowChevron()
        }
    }
}

/** A tap, or a hold of [MENU_HOLD_MS] with a draining fill for rows that [MenuRowParams.requiresHold]. */
@Composable
private fun Modifier.rowInput(params: MenuRowParams, progress: Animatable<Float, *>): Modifier =
    if (params.requiresHold) {
        holdToConfirm(label = params.title, holdMs = MENU_HOLD_MS, progress = progress, onTrigger = params.onClick)
    } else {
        clickable(role = Role.Button, onClick = params.onClick)
    }

@Composable
private fun MenuRowTexts(params: MenuRowParams, titleColor: Color, modifier: Modifier = Modifier) {
    val subtitle = params.subtitle
    Column(modifier = modifier) {
        AureoleText(
            text = params.title,
            color = titleColor,
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.bodyLarge.copy(textDirection = TextDirection.Content),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        )
        if (subtitle != null) {
            AureoleText(
                text = subtitle,
                color = AureoleDS.colors.onSurfaceLow,
                format = AureoleTextFormatParams(
                    style = AureoleDS.typography.bodySmall.copy(textDirection = TextDirection.Content),
                    maxLines = params.subtitleMaxLines,
                    overflow = TextOverflow.Ellipsis
                )
            )
        }
    }
}

/**
 * Fixed 36 dp column that centers a 22 dp icon, so every title in a list starts at the same x no matter the icon.
 * A destructive row only tints the icon (no tile behind it).
 */
@Composable
internal fun MenuIconColumn(
    icon: @Composable (Modifier, Color) -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false
) {
    val iconTint = if (isDestructive) AureoleDS.colors.error else AureoleDS.colors.onSurfaceMedium
    Box(
        modifier = modifier
            .size(AureoleDS.dimens.iconXLarge),
        contentAlignment = Alignment.Center
    ) {
        icon(Modifier.size(AureoleDS.dimens.iconLargePlus), iconTint)
    }
}

@Composable
private fun MenuRowChevron() {
    // Auto-mirrored: points to the end of the row, so it stays on the far side of the text in both hands.
    AureoleDS.icons.ChevronRight(
        tint = AureoleDS.colors.onSurfaceLow,
        modifier = Modifier.size(AureoleDS.dimens.iconSmall)
    )
}

/** Small caps section label above a group of rows ("ACTIONS", "FOLDER"); on their side in the left-handed mode. */
@Composable
fun AureoleMenuSectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    // The paragraph follows its own text, so its side is set explicitly.
    val align = if (LocalLeftHanded.current) TextAlign.End else TextAlign.Start
    LeftHandMirror {
        AureoleText(
            text = text.uppercase(),
            color = AureoleDS.colors.onSurfaceLow,
            modifier = modifier
                .fillMaxWidth()
                .padding(
                    end = AureoleDS.dimens.xxSmall,
                    top = AureoleDS.dimens.small,
                    bottom = AureoleDS.dimens.xSmall
                ),
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.labelSmall.copy(textDirection = TextDirection.Content),
                fontWeight = FontWeight.Bold,
                textAlign = align
            )
        )
    }
}

/** Read-only centered note, such as the current size of a grid item. */
@Composable
fun AureoleMenuNote(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusSmall))
            .background(AureoleDS.colors.surfaceVariant.copy(alpha = NOTE_ALPHA))
            .padding(horizontal = AureoleDS.dimens.medium, vertical = AureoleDS.dimens.small),
        contentAlignment = Alignment.Center
    ) {
        AureoleText(
            text = text,
            color = AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.bodyMedium.copy(textDirection = TextDirection.Content),
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@AureolePreview
@Composable
private fun AureoleMenuRowsPreview() {
    AureoleLauncherTheme {
        Column(modifier = Modifier.padding(AureoleDS.dimens.medium)) {
            AureoleMenuRow(
                MenuRowParams(
                    title = "Remove",
                    onClick = {},
                    icon = { m, c -> AureoleDS.icons.Delete(modifier = m, tint = c) },
                    isDestructive = true
                )
            )
            AureoleMenuNote(text = "Current size: 2 x 2 cells")
            AureoleMenuSectionLabel(text = "Actions")
            AureoleMenuRow(
                MenuRowParams(
                    title = "Settings",
                    onClick = {},
                    icon = { m, c -> AureoleDS.icons.Settings(modifier = m, tint = c) },
                    showChevron = true
                )
            )
        }
    }
}
