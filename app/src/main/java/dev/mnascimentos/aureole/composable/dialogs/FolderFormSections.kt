package dev.mnascimentos.aureole.composable.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.color.AureoleColorField
import dev.mnascimentos.aureole.composable.color.model.ColorFieldParams
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormBodyActions
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormBodyState
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormDraft
import dev.mnascimentos.aureole.composable.dialogs.model.effectiveEmoji
import dev.mnascimentos.aureole.composable.dialogs.model.effectiveIcon
import dev.mnascimentos.aureole.composable.dialogs.model.folderEmojiChoices
import dev.mnascimentos.aureole.composable.dialogs.model.folderIconDisplayName
import dev.mnascimentos.aureole.composable.dialogs.model.folderIconSuggestions
import dev.mnascimentos.aureole.composable.dialogs.model.folderLetter
import dev.mnascimentos.aureole.composable.dialogs.model.lookIndex
import dev.mnascimentos.aureole.composable.dialogs.model.resolveFolderName
import dev.mnascimentos.aureole.composable.dialogs.model.withLookAt
import dev.mnascimentos.aureole.composable.icons.AureoleIconCatalogGrid
import dev.mnascimentos.aureole.composable.icons.model.IconGridSuggestions
import dev.mnascimentos.aureole.composable.menu.AureoleMenuEntries
import dev.mnascimentos.aureole.composable.menu.AureoleMenuRow
import dev.mnascimentos.aureole.composable.menu.model.MenuEntry
import dev.mnascimentos.aureole.composable.menu.model.MenuRowParams
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.FolderIconType
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.Delete
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/**
 * Body of the folder form (the Look tab), in a single scroll: how the folder opens (Expanded | Popup) first; only
 * in Popup, the "Folder icon" line that opens the page of icons; the folder color and, when editing, "Delete
 * folder" at the end, after the only divider of the tab. Switching Expanded / Popup only shows or hides the "Folder
 * icon" line: the look chosen stays in the draft.
 */
@Composable
internal fun FolderFormBody(state: FolderFormBodyState, actions: FolderFormBodyActions) {
    val draft = state.draft
    val update = actions.onDraftChange
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(top = AureoleDS.dimens.medium, bottom = AureoleDS.dimens.xSmall),
        verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        FolderOpensControl(
            opensExpanded = draft.opensExpanded,
            onSelect = { update(draft.copy(opensExpanded = it)) }
        )
        if (!draft.opensExpanded) FolderIconRow(draft = draft, onClick = actions.onOpenAllIcons)
        AureoleColorField(
            params = ColorFieldParams(
                title = stringResource(R.string.home_folder_color),
                selected = draft.color,
                themeColor = AureoleDS.colors.surfaceVariant,
                role = ComponentColorRole.CARD,
                onSelect = { update(draft.copy(color = it)) }
            )
        )
        actions.onDelete?.takeIf { state.showDelete }?.let { onDelete ->
            AureoleMenuEntries(
                entries = listOf(
                    MenuEntry.Divider,
                    MenuEntry.Row(
                        MenuRowParams(
                            title = stringResource(R.string.home_folder_form_delete),
                            onClick = onDelete,
                            icon = { m, tint -> AureoleDS.icons.Delete(m, tint = tint) },
                            isDestructive = true
                        )
                    )
                )
            )
        }
    }
}

/** How the folder opens: the big popup in the middle (Expanded) or the small list next to it (Popup). */
@Composable
private fun FolderOpensControl(opensExpanded: Boolean, onSelect: (Boolean) -> Unit) {
    val description = stringResource(R.string.home_folder_opens_label)
    Column(verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)) {
        AureoleText(
            text = description,
            color = AureoleDS.colors.onSurfaceMedium,
            modifier = Modifier.padding(horizontal = AureoleDS.dimens.xxSmall),
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodyMedium)
        )
        AureoleSegmentedControl(
            options = listOf(
                stringResource(R.string.home_folder_opens_expanded),
                stringResource(R.string.home_folder_opens_popup)
            ),
            selectedIndex = if (opensExpanded) 0 else 1,
            onSelect = { onSelect(it == 0) },
            modifier = Modifier.semantics { contentDescription = description }
        )
    }
}

/**
 * "Folder icon ›": a 32 dp tile of what the folder shows closed, in its color, and what it is ("Icon · Folder");
 * a tap opens the page of icons.
 */
@Composable
private fun FolderIconRow(draft: FolderFormDraft, onClick: () -> Unit) {
    val label = resolveFolderName(draft.name, stringResource(R.string.home_folder_name_placeholder))
    val folder = AppFolder(
        name = label,
        icon = draft.effectiveIcon(),
        iconType = draft.iconType,
        emoji = draft.effectiveEmoji(),
        color = draft.color,
        displayAsGrid = draft.displayAsGrid == true
    )
    AureoleMenuRow(
        MenuRowParams(
            title = stringResource(R.string.home_folder_icon),
            subtitle = folderLookSubtitle(draft, label),
            onClick = onClick,
            icon = { _, _ -> FolderBadge(folder = folder, size = AureoleDS.dimens.xLarge) },
            showChevron = true
        )
    )
}

/** What the folder shows closed, in words: "Apps", or the kind and the choice ("Icon · Folder", "Letter · B"). */
@Composable
@ReadOnlyComposable
private fun folderLookSubtitle(draft: FolderFormDraft, label: String): String {
    if (draft.displayAsGrid == true) return stringResource(R.string.home_folder_type_apps)
    return when (draft.iconType) {
        FolderIconType.ICON -> stringResource(
            R.string.home_folder_icon_subtitle,
            stringResource(R.string.home_folder_type_icon),
            folderIconDisplayName(draft.effectiveIcon())
        )
        FolderIconType.LETTER -> stringResource(
            R.string.home_folder_icon_subtitle,
            stringResource(R.string.home_folder_type_letter),
            folderLetter(label)
        )
        FolderIconType.EMOJI -> stringResource(
            R.string.home_folder_icon_subtitle,
            stringResource(R.string.home_folder_type_emoji),
            draft.effectiveEmoji()
        )
    }
}

/**
 * The page of icons, in place of the Look tab ("Folder icon"): what the folder shows closed (Apps | Icon | Letter |
 * Emoji) on top and, below, the choices of that kind: the grid of every icon with the ones suggested for the name as
 * its first category, the note about the letter or the emoji grid. "Apps" shows the preview of the apps and has no
 * choices. Picking applies and stays on the page; the system back returns to the tab.
 */
@Composable
internal fun ColumnScope.FolderIconPage(draft: FolderFormDraft, onDraftChange: (FolderFormDraft) -> Unit) {
    FolderLookControl(index = draft.lookIndex(), onSelect = { onDraftChange(draft.withLookAt(it)) })
    Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
    if (draft.displayAsGrid == true) return
    when (draft.iconType) {
        FolderIconType.ICON -> {
            val label = resolveFolderName(draft.name, stringResource(R.string.home_folder_name_placeholder))
            AureoleIconCatalogGrid(
                selectedKey = draft.effectiveIcon(),
                onSelect = { onDraftChange(draft.copy(icon = it, iconType = FolderIconType.ICON)) },
                modifier = Modifier.weight(1f, fill = false),
                suggested = IconGridSuggestions(
                    label = stringResource(R.string.home_folder_icon_suggested, label),
                    keys = folderIconSuggestions(draft.name, draft.icon)
                )
            )
        }
        FolderIconType.LETTER -> FolderLetterNote()
        FolderIconType.EMOJI -> Column(
            modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
        ) {
            FolderEmojiGrid(
                choices = folderEmojiChoices(draft.emoji),
                marked = draft.effectiveEmoji(),
                onPick = { onDraftChange(draft.copy(emoji = it)) }
            )
        }
    }
}

/** What the folder shows closed, in one segmented control: its apps' preview, its icon, its letter or an emoji. */
@Composable
private fun FolderLookControl(index: Int, onSelect: (Int) -> Unit) {
    val description = stringResource(R.string.home_folder_type_label)
    AureoleSegmentedControl(
        options = listOf(
            stringResource(R.string.home_folder_type_apps),
            stringResource(R.string.home_folder_type_icon),
            stringResource(R.string.home_folder_type_letter),
            stringResource(R.string.home_folder_type_emoji)
        ),
        selectedIndex = index,
        onSelect = onSelect,
        modifier = Modifier.semantics { contentDescription = description }
    )
}

@Composable
private fun FolderLetterNote() {
    AureoleText(
        text = stringResource(R.string.home_folder_letter_note),
        color = AureoleDS.colors.onSurfaceMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AureoleDS.dimens.xxSmall, vertical = AureoleDS.dimens.xSmall),
        format = AureoleTextFormatParams(style = AureoleDS.typography.bodyMedium)
    )
}

/** Tile of one emoji: framed when marked (an emoji keeps its own colors, so it is not filled). */
@Composable
internal fun RowScope.FolderEmojiTile(emoji: String, isSelected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium)
    Box(
        modifier = Modifier
            .weight(1f)
            .height(AureoleDS.dimens.minTouchTarget)
            .clip(shape)
            .background(AureoleDS.colors.surfaceVariant)
            .border(
                width = if (isSelected) AureoleDS.dimens.borderMax else AureoleDS.dimens.borderMinimal,
                color = if (isSelected) AureoleDS.colors.onSurfaceHigh else Color.Transparent,
                shape = shape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = isSelected },
        contentAlignment = Alignment.Center
    ) {
        AureoleText(
            text = emoji,
            color = AureoleDS.colors.onSurfaceHigh,
            format = AureoleTextFormatParams(style = AureoleDS.typography.titleLarge)
        )
    }
}

@AureolePreview
@Composable
private fun FolderFormBodyPreview() {
    AureoleLauncherTheme {
        Column {
            FolderFormBody(
                state = FolderFormBodyState(
                    draft = FolderFormDraft(name = "Bank", opensExpanded = false),
                    showDelete = true
                ),
                actions = FolderFormBodyActions(onDraftChange = {}, onOpenAllIcons = {}, onDelete = {})
            )
        }
    }
}

@AureolePreview
@Composable
private fun FolderIconPagePreview() {
    AureoleLauncherTheme {
        Column {
            FolderIconPage(draft = FolderFormDraft(name = "Bank"), onDraftChange = {})
        }
    }
}
