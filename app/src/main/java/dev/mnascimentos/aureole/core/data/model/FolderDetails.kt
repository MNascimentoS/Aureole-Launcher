package dev.mnascimentos.aureole.core.data.model

import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef

/**
 * What the folder form edits: the name and how the folder looks on the home. The
 * apps of the folder are not part of it.
 */
data class FolderDetails(
    val name: String,
    val icon: String? = null,
    val iconType: FolderIconType = FolderIconType.ICON,
    val emoji: String? = null,
    val color: ThemeColorRef? = null,
    /** Closed, the folder shows a preview of its apps; false: its icon, letter or emoji. Null: kept. */
    val displayAsGrid: Boolean? = null,
    /** The folder opens as the big popup in the middle; false: as the small list next to it. Null: kept. */
    val opensExpanded: Boolean? = null,
)

/** The name and look of this folder. */
fun AppFolder.details(): FolderDetails = FolderDetails(
    name = name,
    icon = icon,
    iconType = iconType,
    emoji = emoji,
    color = color,
    displayAsGrid = displayAsGrid,
    opensExpanded = opensExpanded
)

/** This folder with the name and look of [details]; id, container and apps are kept. */
fun AppFolder.withDetails(details: FolderDetails): AppFolder = copy(
    name = details.name,
    icon = details.icon,
    iconType = details.iconType,
    emoji = details.emoji,
    color = details.color,
    displayAsGrid = details.displayAsGrid ?: displayAsGrid,
    opensExpanded = details.opensExpanded ?: opensExpanded
)
