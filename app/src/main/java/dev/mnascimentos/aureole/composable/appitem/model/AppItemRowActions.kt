package dev.mnascimentos.aureole.composable.appitem.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.util.AureoleShortcutItem

data class AppItemRowActions(
    val onToggleFavorite: ((String) -> Unit)? = null,
    val onEditFavoritesClick: (() -> Unit)? = null,
    val onAppInfoClick: ((AppInfo) -> Unit)? = null,
    val onUninstallClick: ((AppInfo) -> Unit)? = null,
    /** Opens one of the app's shortcuts with the home's notice; null opens it with no notice. */
    val onShortcutClick: ((AureoleShortcutItem) -> Unit)? = null,
    /** Opens Customize home; null leaves the "Customize home" row out of the app menu. */
    val onCustomizeHome: (() -> Unit)? = null,
    /**
     * The row's own tap and hold, given its tap and the opening of its menu (the home's hold); null keeps the tap and
     * long press of every list.
     */
    val press: (@Composable (onClick: () -> Unit, onLongClick: () -> Unit) -> Modifier)? = null
)
