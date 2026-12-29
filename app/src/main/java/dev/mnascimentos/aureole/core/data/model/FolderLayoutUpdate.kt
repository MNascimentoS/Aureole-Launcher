package dev.mnascimentos.aureole.core.data.model

/**
 * How a folder shows apart from its details, for `FolderDao.updateFolderLayout`: whether it previews its apps closed
 * ([displayAsGrid]), whether it opens as the big popup ([opensExpanded]) and its widgets, as `encodeWidgetIds` writes
 * them ([widgetIds]). A null column is left as it is.
 */
data class FolderLayoutUpdate(
    val displayAsGrid: Boolean? = null,
    val opensExpanded: Boolean? = null,
    val widgetIds: String? = null
)
