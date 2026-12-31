package dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions

import dev.mnascimentos.aureole.core.data.model.ContainerItemEntity
import dev.mnascimentos.aureole.core.data.model.ContainerItemType
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel

internal object QuickButtonUtils {
    fun findItemById(items: List<LauncherItemState>, id: String): LauncherItemState? {
        return items.firstNotNullOfOrNull { item ->
            if (item.id == id) item else findItemById(item.safeChildren, id)
        }
    }

    private fun isMatchingQuickButton(item: ContainerItemEntity, id: String): Boolean {
        if (item.itemType != ContainerItemType.QUICK_BUTTON) return false
        return item.quickButtonId == id || item.id == id || item.quickButtonModel?.id == id
    }

    fun findQuickButtonInContainers(containers: Collection<ContainerModel>, id: String): QuickButtonModel? {
        return containers.firstNotNullOfOrNull { container ->
            container.quickButtons.find { it.id == id } ?: container.items.firstNotNullOfOrNull { item ->
                if (isMatchingQuickButton(item, id)) {
                    item.quickButtonModel ?: item.quickButtonId?.let { qbId -> QuickButtonModel(id = qbId) }
                } else {
                    null
                }
            }
        }
    }

    fun updateQuickButtonInList(
        items: List<LauncherItemState>,
        activeId: String,
        activeModel: QuickButtonModel
    ): List<LauncherItemState> {
        return items.map { item ->
            if (item.id == activeId) {
                item.copy(quickButtonModel = activeModel)
            } else if (item.children != null) {
                item.copy(children = updateQuickButtonInList(item.safeChildren, activeId, activeModel))
            } else {
                item
            }
        }
    }

    fun updateQuickButtonInContainers(
        containers: Map<String, ContainerModel>,
        activeId: String,
        activeModel: QuickButtonModel
    ): Map<String, ContainerModel> {
        val result = containers.toMutableMap()
        for ((panelId, container) in containers) {
            val hasInQuickButtons = container.quickButtons.any { it.id == activeId }
            val hasInItems = container.items.any { item -> isMatchingQuickButton(item, activeId) }

            if (hasInQuickButtons || hasInItems) {
                val updatedQuickButtons = container.quickButtons.map { qb ->
                    if (qb.id == activeId) activeModel else qb
                }.let { list ->
                    if (list.none { it.id == activeId }) list + activeModel else list
                }

                val updatedItems = container.items.map { item ->
                    if (isMatchingQuickButton(item, activeId)) {
                        item.copy(
                            quickButtonId = activeModel.id
                        ).also { it.quickButtonModel = activeModel }
                    } else {
                        item
                    }
                }

                result[panelId] = container.copy(
                    quickButtons = updatedQuickButtons,
                    items = updatedItems
                )
            }
        }
        return result
    }
}
