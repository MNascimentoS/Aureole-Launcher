package dev.mnascimentos.aureole.feature.settings.model

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState

/**
 * An area of the settings as a page of a sheet that is not its own (D-50).
 *
 * @property area The open area.
 * @property inner Picker shown in place of its list; null for the list.
 * @property config How the sheet is while this page is in front: title, back, what closing it does, visibility.
 * @property draft Palette and font tapped and not saved yet, which the whole sheet is drawn in.
 * @property preview What is drawn above the sheet (the pickers); null for a list.
 * @property content The list or the picker.
 */
data class AreaSheetPage(
    val area: SettingsArea,
    val inner: SettingsInnerKind?,
    val config: AureoleEditOverlayConfig,
    val draft: AppearanceDraft,
    val preview: (@Composable BoxScope.() -> Unit)?,
    val content: @Composable (SettingsInnerKind?) -> Unit
) {
    /**
     * The sheet goes down but something else of the settings takes its place: a child sheet, or the list coming back
     * from the background picker. The backdrop behind stays.
     */
    val keepsBackdrop: Boolean
        get() = !config.isVisible || areaDismissReturnsToList(inner)
}

/**
 * The sheet that takes an area of the settings as one of its pages, sliding in from the side (the home's Customize,
 * D-50), instead of the area opening a sheet over it. The settings host puts the [page] here; who owns the sheet
 * draws it.
 *
 * @property state State of that sheet.
 * @property onDismissed The sheet slid out from the page (drag down, tap outside): its owner closes too.
 */
@Stable
class AreaSheetFrame(val state: AureoleEditOverlayState, val onDismissed: () -> Unit) {
    /** The page in front; null while there is none. */
    var page by mutableStateOf<AreaSheetPage?>(null)
        private set

    /** The page in front, or the one sliding away. */
    var lastPage: AreaSheetPage? = null
        private set

    fun show(shown: AreaSheetPage) {
        lastPage = shown
        page = shown
    }

    fun clear() {
        page = null
    }
}

/**
 * This area config for the sheet of another screen: back on the list ([inner] null) leaves the page with [onClosed],
 * and the sheet sliding out closes the area and then its owner ([onDismissed]), except from the background picker,
 * which still comes back up on the list.
 */
fun AureoleEditOverlayConfig.inFrame(
    inner: SettingsInnerKind?,
    onClosed: () -> Unit,
    onDismissed: () -> Unit
): AureoleEditOverlayConfig = copy(
    onBackPress = onBackPress ?: onClosed,
    onDismiss = if (areaDismissReturnsToList(inner)) {
        onDismiss
    } else {
        {
            onClosed()
            onDismissed()
        }
    }
)
