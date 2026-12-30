package dev.mnascimentos.aureole.core.data.repository

import androidx.core.content.edit
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey

/** True for the keys of [WidgetRepository.PREFS_NAME] that hold a comma separated list of widget ids. */
fun isWidgetIdsKey(key: String): Boolean =
    key == WidgetRepository.KEY_TOP_WIDGET_IDS || key.startsWith("${WidgetRepository.KEY_WIDGET_IDS_PREFIX}_")

/**
 * Erases the widget list and the dots, in portrait and landscape, of every group in [groupIds]: the groups left the
 * home. Putting them back is saving the list and the dots again.
 */
fun WidgetRepository.deleteWidgetGroups(groupIds: Collection<String>) {
    if (groupIds.isEmpty()) return
    prefs.edit {
        groupIds.forEach { id ->
            remove("${WidgetRepository.KEY_WIDGET_IDS_PREFIX}_$id")
            listOf(false, true).forEach { isLandscape ->
                remove("${WidgetRepository.KEY_WIDGET_DOTS_PREFIX}_${widgetDotsKey(id, isLandscape)}")
            }
        }
    }
}
