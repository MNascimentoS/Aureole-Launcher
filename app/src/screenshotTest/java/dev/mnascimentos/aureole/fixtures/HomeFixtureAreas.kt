package dev.mnascimentos.aureole.fixtures

import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState

/**
 * As áreas (grupos, aparência, papel de parede, gaveta e sistema) que um caso da home entrega ao lado do estado
 * principal. A mão do caso é a de [system].
 */
internal data class HomeFixtureAreas(
    val groups: GroupsUiState = GroupsUiState(),
    val appearance: AppearanceUiState = AppearanceUiState(),
    val wallpaper: WallpaperUiState = WallpaperUiState(),
    val drawer: DrawerUiState = DrawerUiState(),
    val system: SystemUiState = SystemUiState()
)

/** [this] com a mão [isLeftHanded]. */
internal fun HomeFixtureAreas.withLeftHanded(isLeftHanded: Boolean): HomeFixtureAreas =
    copy(system = system.copy(isLeftHandedMode = isLeftHanded))

/** A aparência dos dados de exemplo: sem vidro, o resto como o padrão do app. */
internal val SampleAppearance = AppearanceUiState(isHazeEnabled = false)
