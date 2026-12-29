package dev.mnascimentos.aureole.fixtures

import dev.mnascimentos.aureole.core.data.model.ContainerItemEntity
import dev.mnascimentos.aureole.core.data.model.ContainerItemType
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** Id da pasta "Work" dos dados de exemplo. */
internal const val SAMPLE_WORK_FOLDER_ID = "folder_work"

private const val ADD_BUTTON_ID = "example_add"
private val EXAMPLE_FAVORITES = listOf("com.example.phone", "com.example.messages", "com.example.camera")

/**
 * A home de exemplo dos screenshots, perto da do aparelho: relógio, "Add widget", 3
 * favoritos, Browser e Settings em "All apps" e, à direita, o grupo de atalhos com Browser, Camera, o botão de
 * adicionar e a pasta "Work". A grade é a padrão (`GridDefaults`) da orientação e da mão pedidas; favoritos,
 * pastas, o grupo e a mão vêm de [exampleHomeAreas] (`withLeftHanded`).
 */
internal fun exampleHomeState(isLandscape: Boolean = false, isLeftHanded: Boolean = false): MainUiState {
    val base = createSampleHomeData().uiState
    val items = GridDefaults.getDefaultGridItems(isLandscape = isLandscape, isLeftHanded = isLeftHanded)
    return base.copy(
        isLandscape = isLandscape,
        gridItems = items,
        landscapeGridItems = if (isLandscape) items else base.landscapeGridItems
    )
}

/** As áreas da home de exemplo: os 3 favoritos, as pastas e o grupo de atalhos, com a aparência dos exemplos. */
internal fun exampleHomeAreas(): HomeFixtureAreas {
    val sample = createSampleHomeData()
    val favorites = EXAMPLE_FAVORITES.mapNotNull { pkg -> sample.apps.find { it.packageName == pkg } }
    val groups = sample.groups.copy(
        favoriteApps = favorites,
        favoriteAppPackages = favorites.map { it.packageName },
        containers = mapOf(GridDefaults.CONTAINER_ITEM_ID to exampleShortcuts(sample.groups))
    )
    return HomeFixtureAreas(groups = groups, appearance = sample.appearance, drawer = sample.drawer)
}

/** O grupo de atalhos à direita: 2 apps, o botão de adicionar e uma pasta, sem fundo (como no aparelho). */
private fun exampleShortcuts(base: GroupsUiState): ContainerModel {
    val id = GridDefaults.CONTAINER_ITEM_ID
    val folder = base.folders.first { it.id == SAMPLE_WORK_FOLDER_ID }.copy(panelId = id)
    val addButton = QuickButtonModel(id = ADD_BUTTON_ID)
    val entries = listOf(
        entry(id, "browser", ContainerItemType.APP).copy(packageName = "com.example.browser"),
        entry(id, "camera", ContainerItemType.APP).copy(packageName = "com.example.camera"),
        entry(id, "add", ContainerItemType.QUICK_BUTTON).copy(quickButtonId = ADD_BUTTON_ID),
        entry(id, "folder", ContainerItemType.FOLDER).copy(folderId = folder.id)
    )
    return ContainerModel(
        id = id,
        items = entries.mapIndexed { index, entry -> entry.copy(orderIndex = index) },
        folders = listOf(folder),
        appPackageNames = listOf("com.example.browser", "com.example.camera"),
        quickButtons = listOf(addButton)
    )
}

private fun entry(panelId: String, key: String, type: ContainerItemType) =
    ContainerItemEntity(id = "$panelId-$key", panelId = panelId, itemType = type)
