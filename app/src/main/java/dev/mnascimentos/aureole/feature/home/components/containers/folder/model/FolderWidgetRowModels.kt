package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import android.graphics.drawable.Drawable
import androidx.compose.ui.unit.dp

/** One widget of a folder as the picker's widget row shows it: a small preview and the name for TalkBack. */
data class FolderWidgetThumb(
    val widgetId: Int,
    val label: String,
    /** Preview image (or icon) of the provider; null draws the widget glyph. */
    val preview: Drawable? = null
)

/** The "Add widget" row above the picker's grid; only folders of a group have it. */
data class FolderWidgetRowParams(
    val widgets: List<FolderWidgetThumb>,
    val onAdd: () -> Unit,
    val onRemove: (Int) -> Unit
)

/** Layout restrictions of the widget row that no token covers. */
object FolderWidgetRowMetrics {
    /** Badge with the ✕ on the corner of a thumbnail, inside it. */
    val RemoveBadge = 16.dp

    /** Width of a thumbnail (its height is 40 dp); the widget's preview fits in whole, uncropped. */
    val ThumbWidth = 72.dp
}
