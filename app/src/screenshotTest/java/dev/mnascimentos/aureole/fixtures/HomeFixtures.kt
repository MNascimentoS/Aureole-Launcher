package dev.mnascimentos.aureole.fixtures

import android.appwidget.AppWidgetHost
import android.content.ComponentName
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.ProvideHomeAreaStates
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.components.AureoleOverlayBackdrop
import dev.mnascimentos.aureole.core.designsystem.palette.allPalettes
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDimens
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleThemeConfig
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.core.designsystem.utils.previewBlurSource
import dev.mnascimentos.aureole.feature.home.HomeScreen
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.DrawerDragState
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions

/** Dados de exemplo da home, compartilhados pelas telas (sem `@PreviewTest`). */
internal data class SampleHomeData(
    val apps: List<AppInfo>,
    val folders: List<AppFolder>,
    val uiState: MainUiState,
    val actions: HomeScreenActions,
    val groups: GroupsUiState = GroupsUiState(),
    val appearance: AppearanceUiState = AppearanceUiState(),
    val drawer: DrawerUiState = DrawerUiState()
) {
    /** As áreas destes dados, para os casos da home. */
    val areas: HomeFixtureAreas
        get() = HomeFixtureAreas(groups = groups, appearance = appearance, drawer = drawer)
}

/** Tema de um screenshot: paleta de `allPalettes` e fonte de `AvailableFonts`, pelo nome. */
internal data class PreviewTheme(val palette: String, val font: String)

/** O tema padrão do app. */
internal val DefaultPreviewTheme = PreviewTheme("Frostbite", "Istok Web")

/** Os temas da tela "Home com temas". */
internal val TidepoolOutfitTheme = PreviewTheme("Tidepool", "Outfit")
internal val NavyMonoTheme = PreviewTheme("Navy", "JetBrains Mono")
internal val NeonCityOrbitronTheme = PreviewTheme("Neon City", "Orbitron")

/** Os 17 temas novos da tela "Home com temas", cada um com paleta e fonte próprias. */
internal val EmberTailBebasNeueTheme = PreviewTheme("Ember Tail", "Bebas Neue")
internal val ForestLoraTheme = PreviewTheme("Forest", "Lora")
internal val CherryBlossomQuicksandTheme = PreviewTheme("Cherry Blossom", "Quicksand")
internal val GoldPlayfairDisplayTheme = PreviewTheme("Gold", "Playfair Display")
internal val VioletRighteousTheme = PreviewTheme("Violet", "Righteous")
internal val FjordManropeTheme = PreviewTheme("Fjord", "Manrope")
internal val MidnightFogSpaceGroteskTheme = PreviewTheme("Midnight Fog", "Space Grotesk")
internal val CrimsonAbrilFatfaceTheme = PreviewTheme("Crimson", "Abril Fatface")
internal val MossNunitoTheme = PreviewTheme("Moss", "Nunito")
internal val MonochromeVT323Theme = PreviewTheme("Monochrome", "VT323")
internal val CopperJosefinSansTheme = PreviewTheme("Copper", "Josefin Sans")
internal val SkyMichromaTheme = PreviewTheme("Sky", "Michroma")
internal val SunsetPoppinsTheme = PreviewTheme("Sunset", "Poppins")
internal val LavenderLexendTheme = PreviewTheme("Lavender", "Lexend")
internal val AbyssAudiowideTheme = PreviewTheme("Abyss", "Audiowide")
internal val VoltAmberSpecialEliteTheme = PreviewTheme("Volt Amber", "Special Elite")
internal val MochaDMSerifDisplayTheme = PreviewTheme("Mocha", "DM Serif Display")

/** O [AureoleThemeConfig] de [theme], com paleta e fonte do catálogo do app e [dimens]. */
@Composable
@ReadOnlyComposable
internal fun previewThemeConfig(theme: PreviewTheme, dimens: AureoleDimens? = null) = AureoleThemeConfig(
    darkTheme = isSystemInDarkTheme(),
    aureoleColors = allPalettes.first { it.name == theme.palette }.colors,
    aureoleFontName = theme.font,
    aureoleDimens = dimens ?: AureoleDimens()
)

internal fun sampleApp(label: String, packageName: String, color: Long) = AppInfo(
    label = label,
    packageName = packageName,
    componentName = ComponentName(packageName, "MainActivity"),
    icon = sampleIcon(label, color.toInt())
)

internal fun createSampleHomeData(): SampleHomeData {
    val camera = sampleApp("Camera", "com.example.camera", 0xFF1B65C0)
    val phone = sampleApp("Phone", "com.example.phone", 0xFF2E7D32)
    val messages = sampleApp("Messages", "com.example.messages", 0xFFF57C00)
    val browser = sampleApp("Browser", "com.example.browser", 0xFF0288D1)
    val settings = sampleApp("Settings", "com.example.settings", 0xFF5D4037)
    val apps = listOf(browser, camera, messages, phone, settings)
    val favorites = listOf(phone, messages, camera, browser)
    val folders = listOf(
        AppFolder(
            id = SAMPLE_WORK_FOLDER_ID,
            name = "Work",
            icon = "briefcase",
            appPackageNames = listOf(phone, messages, camera, browser).map { it.packageName }
        ),
        AppFolder(
            id = "folder_social",
            name = "Social",
            icon = "message",
            appPackageNames = listOf(browser.packageName, camera.packageName)
        )
    )
    val uiState = MainUiState(
        apps = apps,
        gridItems = GridDefaults.getDefaultGridItems(),
        isLoading = false
    )
    val groups = GroupsUiState(
        favoriteApps = favorites,
        favoriteAppPackages = favorites.map { it.packageName },
        folders = folders,
        isContainerEnabled = true,
        showFolderLabels = true
    )
    return SampleHomeData(
        apps = apps,
        folders = folders,
        uiState = uiState,
        actions = createDefaultHomeScreenActions(),
        groups = groups,
        appearance = SampleAppearance,
        drawer = DrawerUiState(alphabet = listOf('B', 'C', 'M', 'P', 'S'))
    )
}

/**
 * Tema do launcher com os locals da home (estado, mão e ações) que as sheets leem. Na prévia de paisagem, a
 * configuração e o estado ficam de paisagem (`OrientedCase`, `inLandscape`).
 */
@Composable
internal fun HomeCase(
    uiState: MainUiState,
    dimens: AureoleDimens? = null,
    theme: PreviewTheme = DefaultPreviewTheme,
    areas: HomeFixtureAreas = HomeFixtureAreas(),
    content: @Composable () -> Unit
) = OrientedCase {
    AureoleLauncherTheme(previewThemeConfig(theme, dimens)) {
        HomeLocals(uiState, areas, content)
    }
}

/**
 * Os locals da home (estado, áreas de grupos, aparência, papel de parede, gaveta e sistema, mão e ações), com o
 * estado de paisagem na prévia deitada. Relógio e widgets ficam os de fora.
 */
@Composable
internal fun HomeLocals(
    uiState: MainUiState,
    areas: HomeFixtureAreas = HomeFixtureAreas(),
    content: @Composable () -> Unit
) {
    val isLeftHanded = areas.system.isLeftHandedMode
    val state = if (isPreviewLandscape()) uiState.inLandscape(isLeftHanded) else uiState
    val outer = LocalHomeAreaStates.current
    val groups = rememberUpdatedState(areas.groups)
    val appearance = rememberUpdatedState(areas.appearance)
    val wallpaper = rememberUpdatedState(areas.wallpaper)
    val drawer = rememberUpdatedState(areas.drawer)
    val system = rememberUpdatedState(areas.system)
    val states = remember(outer, groups, appearance, wallpaper, drawer, system) {
        outer.copy(groups = groups, appearance = appearance, wallpaper = wallpaper, drawer = drawer, system = system)
    }
    ProvideHomeAreaStates(states) {
        CompositionLocalProvider(
            LocalHomeUiState provides state,
            LocalHomeActions provides createDefaultHomeScreenActions(),
            content = content
        )
    }
}

/** A home inteira com [uiState]. */
@Composable
internal fun HomeScreenCase(
    uiState: MainUiState,
    dimens: AureoleDimens? = null,
    drawerDrag: DrawerDragState? = null,
    theme: PreviewTheme = DefaultPreviewTheme,
    areas: HomeFixtureAreas = HomeFixtureAreas()
) = HomeCase(uiState, dimens, theme, areas) { HomeScreenContent(drawerDrag) }

/** Só a home, para quem já está dentro do tema e dos locals dela. */
@Composable
internal fun HomeScreenContent(drawerDrag: DrawerDragState? = null) {
    val context = LocalContext.current
    val drag = drawerDrag ?: remember { DrawerDragState() }
    HomeScreen(appWidgetHost = AppWidgetHost(context, HOST_ID), drawerDrag = drag)
}

/** A home de exemplo inteira, no [theme]; deitada na prévia de paisagem. */
@Composable
internal fun ExampleHomeCase(isLeftHanded: Boolean = false, theme: PreviewTheme = DefaultPreviewTheme) =
    HomeScreenCase(
        exampleHomeState(isPreviewLandscape(), isLeftHanded),
        theme = theme,
        areas = exampleHomeAreas().withLeftHanded(isLeftHanded)
    )

/**
 * [content] (sheet ou dialog da home) aberto sobre a home de exemplo borrada, com um só scrim entre as duas,
 * como os ajustes fazem (`BlurredBehindCase`). A home de trás segue a mão de [areas] e a
 * orientação da prévia; [content] lê os locals de [uiState]. O `HazeState` dado às sheets faz o fundo delas virar
 * Haze, que nada desenha no screenshot: o scrim daqui é o único.
 */
@Composable
internal fun HomeBehindCase(
    uiState: MainUiState,
    dimens: AureoleDimens? = null,
    theme: PreviewTheme = DefaultPreviewTheme,
    areas: HomeFixtureAreas = HomeFixtureAreas(),
    content: @Composable () -> Unit
) = OrientedCase {
    AureoleLauncherTheme(previewThemeConfig(theme, dimens)) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().previewBlurSource()) {
                val isLeftHanded = areas.system.isLeftHandedMode
                HomeLocals(
                    exampleHomeState(isPreviewLandscape(), isLeftHanded),
                    exampleHomeAreas().withLeftHanded(isLeftHanded)
                ) {
                    HomeScreenContent()
                }
            }
            AureoleOverlayBackdrop(hazeState = null, modifier = Modifier.fillMaxSize(), scrimsPreview = true)
            CompositionLocalProvider(LocalHazeState provides remember { HazeState() }) {
                HomeLocals(uiState, areas, content)
            }
        }
    }
}

private const val HOST_ID = 1024
