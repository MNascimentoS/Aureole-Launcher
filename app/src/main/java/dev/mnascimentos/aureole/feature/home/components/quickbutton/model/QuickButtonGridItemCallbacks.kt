package dev.mnascimentos.aureole.feature.home.components.quickbutton.model

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.ShortcutAction

data class QuickButtonGridItemCallbacks(
    val onAction: (ShortcutAction) -> Unit,
    val onLongPress: () -> Unit
)

/**
 * How a quick button cell is drawn besides its model: a null [shape] is the medium radius; [appInfo] is the app a
 * click opens (its icon replaces the button icon); [outlineIcon] draws the readable copy behind a low contrast icon;
 * a null [iconSize] is the home size (`iconXLarge`), the sheet preview gives a smaller one, as the folder tile;
 * a null [glass] is the flat background of the chosen color.
 */
data class QuickButtonGridItemStyle(
    val shape: RoundedCornerShape? = null,
    val appInfo: AppInfo? = null,
    val outlineIcon: Boolean = false,
    val iconSize: Dp? = null,
    val glass: QuickButtonGlass? = null
)

/** The glass behind a quick button on the home: what it blurs and how strong its tint is. */
data class QuickButtonGlass(val hazeState: HazeState, val opacity: Float)

/**
 * The glass of the quick button for the user's settings: only with the glass on and something to blur; otherwise
 * null, the flat background (general-changes-home RF-04).
 */
fun quickButtonGlassOf(hazeState: HazeState?, isHazeEnabled: Boolean, hazeOpacity: Float): QuickButtonGlass? =
    if (isHazeEnabled && hazeState != null) QuickButtonGlass(hazeState, hazeOpacity) else null

/** Tint of the glass: the background color the user chose, at the opacity of the glass (D-02 A). */
fun quickButtonGlassTint(background: Color, opacity: Float): Color = background.copy(alpha = opacity)

/** Callbacks of a cell that does nothing, for previews of the button. */
val NoQuickButtonCallbacks = QuickButtonGridItemCallbacks(onAction = {}, onLongPress = {})
