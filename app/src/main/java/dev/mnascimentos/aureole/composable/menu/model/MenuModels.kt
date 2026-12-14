package dev.mnascimentos.aureole.composable.menu.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHostSpec

/** How long the user has to hold a row that [MenuRowParams.requiresHold] before it fires. */
const val MENU_HOLD_MS = 1000L

/**
 * One row of an [dev.mnascimentos.aureole.composable.menu.AureoleMenuRow] list.
 *
 * @property title Row label.
 * @property subtitle Optional second line under the title ("4 components").
 * @property onClick Called when the row is tapped.
 * @property icon Optional leading icon drawn centered in a fixed 36 dp column; receives the modifier and the tint.
 * @property isDestructive Draws the row with the error color (Remove).
 * @property showChevron Draws a chevron at the far end, pointing away from the thumb side start.
 * @property requiresHold Needs a hold of [MENU_HOLD_MS] instead of a tap, with a fill that grows while holding.
 *   For actions the system does not confirm again.
 * @property subtitleMaxLines Lines the subtitle may take before it is cut with an ellipsis. One line fits a count
 *   ("4 components"); a warning the user must read in full (Reset) needs more.
 * @property iconAlignment Where the icon column sits against the texts: centered on them (every menu row), or with
 *   its top on the title's top ([Alignment.Top], the color rows, clock-round-13 RF-10). The chevron stays centered.
 */
data class MenuRowParams(
    val title: String,
    val onClick: () -> Unit,
    val icon: (@Composable (Modifier, Color) -> Unit)? = null,
    val isDestructive: Boolean = false,
    val showChevron: Boolean = false,
    val subtitle: String? = null,
    val requiresHold: Boolean = false,
    val subtitleMaxLines: Int = 1,
    val iconAlignment: Alignment.Vertical = Alignment.CenterVertically
)

/** Slots of the menu sheet that depend on the caller. */
data class MenuSheetParams(
    val titleIcon: (@Composable (Modifier) -> Unit)? = null,
    /** Secondary line under the title, in the sheet header. */
    val subtitle: String? = null,
    val onSettingsClick: (() -> Unit)? = null,
    val bottomBar: (@Composable () -> Unit)? = null,
    val host: OverlayHostSpec = OverlayHostSpec(),
    val showHeaderAction: Boolean = true,
    /** What the sheet shows; when it changes the content scrolls back to the top and the sheet measures again. */
    val contentKey: Any? = null
)

/** Fraction (0 to 1) of a hold that has elapsed. */
fun holdProgress(elapsedMs: Long, holdMs: Long = MENU_HOLD_MS): Float =
    if (holdMs <= 0L) 1f else (elapsedMs.toFloat() / holdMs).coerceIn(0f, 1f)

/**
 * One [dev.mnascimentos.aureole.composable.menu.AureoleSwitchRow].
 *
 * @property title Row label.
 * @property checked Current state of the switch.
 * @property onCheckedChange Called with the new state when the row is tapped.
 * @property description Optional second line under the title.
 * @property icon Optional leading icon drawn centered in a fixed column; receives the modifier and the tint.
 * @property enabled False dims the row and ignores taps (the description then says why).
 * @property titleStyle How the title is written; the row style everywhere but the clock font sheet.
 * @property hasSideInset Whether the row keeps its 4 dp inset on the sides; off only in the clock font sheet, where
 * "Clock weight" and the switch line up with the divider (clock-round-10-2 RF-12, D-15 A).
 */
data class SwitchRowParams(
    val title: String,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit,
    val description: String? = null,
    val icon: (@Composable (Modifier, Color) -> Unit)? = null,
    val enabled: Boolean = true,
    val titleStyle: SwitchTitleStyle = SwitchTitleStyle.ROW,
    val hasSideInset: Boolean = true
)

/** How an [dev.mnascimentos.aureole.composable.menu.AureoleSwitchRow] writes its title. */
enum class SwitchTitleStyle {
    /** `bodyLarge`, like the other rows of a menu. */
    ROW,

    /**
     * The look of a section label ("ALIGNMENT": `labelSmall`, bold, `onSurfaceLow`) without forcing capitals: the
     * "Clock weight" switch on top of the clock font sheet (clock-round-10 RF-05, D-05 C).
     */
    SECTION_LABEL
}
