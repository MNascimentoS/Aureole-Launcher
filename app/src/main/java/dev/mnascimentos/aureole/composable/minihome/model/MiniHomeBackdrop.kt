package dev.mnascimentos.aureole.composable.minihome.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * What a miniature of the home is drawn on.
 *
 * @property backgroundColor Fill behind the home; null keeps the theme background.
 * @property content Drawn over the fill and under the home (the background photo); null for none.
 */
data class MiniHomeBackdrop(
    val backgroundColor: Color? = null,
    val content: (@Composable () -> Unit)? = null
)
