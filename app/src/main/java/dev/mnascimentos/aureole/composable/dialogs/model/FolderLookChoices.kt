package dev.mnascimentos.aureole.composable.dialogs.model

import dev.mnascimentos.aureole.core.data.model.FolderIconType

/** Index of what the draft shows closed in the Apps | Icon | Letter | Emoji segmented control: 0 is the app preview. */
fun FolderFormDraft.lookIndex(): Int = if (displayAsGrid == true) 0 else folderIconTypeIndex(iconType) + 1

/** The draft showing, closed, the choice at [index] of Apps | Icon | Letter | Emoji. */
fun FolderFormDraft.withLookAt(index: Int): FolderFormDraft =
    if (index == 0) copy(displayAsGrid = true) else copy(displayAsGrid = false, iconType = folderIconTypeAt(index - 1))

/** Index of [type] in the Icon | Letter | Emoji choices, and back. */
fun folderIconTypeIndex(type: FolderIconType): Int = FolderIconType.entries.indexOf(type)

fun folderIconTypeAt(index: Int): FolderIconType = FolderIconType.entries.getOrElse(index) { FolderIconType.ICON }
