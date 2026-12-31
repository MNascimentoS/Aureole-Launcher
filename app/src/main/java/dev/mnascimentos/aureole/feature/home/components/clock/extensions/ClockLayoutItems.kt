package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** True when the portrait or the landscape layout has an item [id], at the top level or inside a scroll view. */
internal fun MainUiState.hasItemOnAnyLayout(id: String): Boolean =
    (portraitGridItems + landscapeGridItems).any { it.hasItem(id) }

private fun LauncherItemState.hasItem(id: String): Boolean = this.id == id || safeChildren.any { it.hasItem(id) }
