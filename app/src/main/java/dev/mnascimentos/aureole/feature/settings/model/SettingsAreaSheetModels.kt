package dev.mnascimentos.aureole.feature.settings.model

import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHostSpec
import dev.mnascimentos.aureole.feature.backup.model.BackupSheetParams

/**
 * What the area sheet of the settings shows.
 *
 * @property area The open area.
 * @property inner Picker shown inside the sheet in place of the list (Appearance only), or null for the list.
 * @property isVisible False while a child sheet is swapped in, or once the area is closing.
 * @property overlayHost What the host decides for the sheet (width in landscape, one shared backdrop).
 * @property frame The sheet that shows the area as one of its pages; null for a sheet of its own.
 * @property draft Palette and font tapped and not saved yet.
 */
data class AreaSheetSpec(
    val area: SettingsArea,
    val inner: SettingsInnerKind?,
    val isVisible: Boolean,
    val overlayHost: OverlayHostSpec = OverlayHostSpec(),
    val frame: AreaSheetFrame? = null,
    val draft: AppearanceDraft = AppearanceDraft()
)

/**
 * How the area sheet leaves.
 *
 * @property onClosed The sheet slid out (tap outside, drag down, back on the list).
 * @property onBackFromInner Back while a picker is inside the sheet: the list comes back, the sheet stays.
 */
class AreaSheetEvents(
    val onClosed: () -> Unit,
    val onBackFromInner: () -> Unit
)

/**
 * An area of the settings opened from another screen.
 *
 * @property area The area in front; null once it closed, while its Undo may still show.
 * @property onClosed The area was left.
 * @property frame The sheet of that screen, which shows the area as one of its pages; null for a sheet over it.
 */
data class SettingsAreaRequest(
    val area: SettingsArea?,
    val onClosed: () -> Unit,
    val frame: AreaSheetFrame? = null
)

/**
 * What the settings host needs to draw its sheets.
 *
 * @property uiState The settings state.
 * @property actions What the rows of the sheets do.
 * @property onNavigateToLicenses Opens the licenses screen, which is not a sheet.
 * @property initialSheet Sheet open on the first frame (previews and screenshot tests).
 * @property initialScroll Scroll of that area on the first frame, clamped to its end.
 * @property initialThemedIconsPreview The preview of "Themed icons" already up and settled on the first frame.
 * @property hazeState Blur source of a host drawn over another screen (the Appearance opened by the home's Customize):
 * the backdrop blurs it and the host makes none of its own. Null in the settings.
 * @property onAllClosed Called when the last sheet closes, for a host with no root of its own to go back to.
 * @property frame The sheet of that other screen, which shows the area as one of its pages; null when the area
 * opens in a sheet of its own.
 */
data class SettingsSheetHostParams(
    val uiState: SettingsUiState,
    val actions: SettingsScreenActions,
    val onNavigateToLicenses: () -> Unit,
    val initialSheet: SettingsSheet? = null,
    val initialScroll: Int = 0,
    val initialThemedIconsPreview: Boolean = false,
    val hazeState: HazeState? = null,
    val onAllClosed: (() -> Unit)? = null,
    val frame: AreaSheetFrame? = null,
    /** The "Backup & restore" sheet, opened from Advanced. */
    val backup: BackupSheetParams = BackupSheetParams()
)
