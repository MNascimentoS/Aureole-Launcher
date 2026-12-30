/**
 * Todos os apps.
 *
 * @en All apps
 * @area home
 * @paisagem
 * @excecao gestos-swipe D-09
 */
package dev.mnascimentos.aureole.telas.todosapps

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.android.tools.screenshot.PreviewTest
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDimens
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.AppsListDrawer
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.overlays.HomeOverlaysContent
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.letterCenterY
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.scrubberBoundsFor
import dev.mnascimentos.aureole.feature.home.model.DrawerDragState
import dev.mnascimentos.aureole.feature.home.model.HomeOverlaysConfig
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.fixtures.HomeCase
import dev.mnascimentos.aureole.fixtures.HomeFixtureAreas
import dev.mnascimentos.aureole.fixtures.HomeScreenCase
import dev.mnascimentos.aureole.fixtures.SampleAppearance
import dev.mnascimentos.aureole.fixtures.sampleApp

private val APP_LABELS = listOf(
    "Alarm", "Books", "Camera", "Drive", "Email", "Files", "Gallery", "Health", "Inbox", "Journal", "Keep",
    "Lens", "Maps", "News", "Office", "Phone", "Quiz", "Radio", "Settings", "Translate", "Updates", "Video",
    "Wallet", "Xylophone", "Yoga", "Zen"
)
private val ICON_COLORS = listOf(0xFF1B65C0, 0xFF43A047, 0xFFE53935, 0xFFFB8C00, 0xFF8E24AA)

private val DRAWER_APPS = listOf(
    sampleApp("Camera", "com.example.camera", 0xFF1B65C0),
    sampleApp("Gallery", "com.example.gallery", 0xFF43A047),
    sampleApp("Settings", "com.example.settings", 0xFFE53935)
)

/** A gaveta sem vidro, como nos dados de exemplo. */
private val NoGlass = HomeFixtureAreas(appearance = SampleAppearance)

@Composable
private fun DrawerCase(uiState: MainUiState, drawer: DrawerUiState, dimens: AureoleDimens? = null) =
    HomeCase(uiState, dimens, areas = NoGlass.copy(drawer = drawer)) {
        AppsListDrawer(listState = rememberLazyListState())
    }

/** A gaveta como o scrub da borda da home a deixa, com o dedo parado em [letter]. */
@Composable
private fun DrawerHeldOnLetter(letter: Char) {
    val apps = APP_LABELS.mapIndexed { index, label ->
        sampleApp(label, "com.example.${label.lowercase()}", ICON_COLORS[index % ICON_COLORS.size])
    }
    val alphabet = APP_LABELS.map { it.first() }
    val letterIndex = alphabet.indexOf(letter)
    val uiState = MainUiState(apps = apps, isLoading = false)
    val drawer = DrawerUiState(
        filteredApps = apps,
        alphabet = alphabet,
        letterIndexMap = alphabet.withIndex().associate { (index, char) -> char to index },
        isAllAppsDrawerOpen = true
    )
    HomeCase(uiState, areas = NoGlass.copy(drawer = drawer)) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val heightPx = constraints.maxHeight.toFloat()
            val bounds = scrubberBoundsFor(heightPx, LocalDensity.current)
            HomeOverlaysContent(
                config = HomeOverlaysConfig(
                    uiState = uiState,
                    actions = createDefaultHomeScreenActions(),
                    listState = rememberLazyListState(initialFirstVisibleItemIndex = letterIndex),
                    hazeState = remember { HazeState() },
                    externalTouchY = { letterCenterY(letterIndex, bounds.heightPx, alphabet.size) },
                    coroutineScope = rememberCoroutineScope(),
                    screenHeightPx = heightPx,
                    onExternalTouchYReset = {}
                )
            )
        }
    }
}

/**
 * Padrão.
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = DrawerCase(
    MainUiState(apps = DRAWER_APPS, isLoading = false),
    DrawerUiState(filteredApps = DRAWER_APPS, alphabet = listOf('C', 'G', 'S'))
)

/**
 * Cantos retos.
 *
 * Com o raio 0 do "Cartões e vidro", o "Aureole settings" no fim fica quadrado como os ícones de app.
 *
 * @en Straight corners
 */
@PreviewTest
@AureolePreview
@Composable
private fun CantosRetosScreenshotTest() = DrawerCase(
    MainUiState(apps = DRAWER_APPS, isLoading = false),
    DrawerUiState(filteredApps = DRAWER_APPS, alphabet = listOf('C', 'G', 'S')),
    AureoleDimens.forCornerRadius(STRAIGHT_RADIUS_DP)
)

/**
 * Busca.
 *
 * @en Search
 */
@PreviewTest
@AureolePreview
@Composable
private fun BuscaScreenshotTest() = DrawerCase(
    MainUiState(apps = DRAWER_APPS.take(1), isLoading = false),
    DrawerUiState(
        filteredApps = DRAWER_APPS.take(1),
        searchQuery = "Cam",
        appliedSearchQuery = "Cam",
        alphabet = listOf('C')
    )
)

/**
 * Alfabeto.
 *
 * @en Alphabet scrub
 */
@PreviewTest
@AureolePreview
@Composable
private fun AlfabetoScreenshotTest() = DrawerHeldOnLetter(letter = 'P')

/**
 * Gaveta puxada.
 *
 * A home com a gaveta a meio caminho de um swipe up: a gaveta sobe, a home escurece e encolhe.
 *
 * @en Pulled drawer
 */
@PreviewTest
@AureolePreview
@Composable
private fun GavetaPuxadaScreenshotTest() = HomeScreenCase(
    uiState = MainUiState(apps = DRAWER_APPS, isLoading = false),
    drawerDrag = DrawerDragState(isAnimated = false, initialProgress = PULLED_PROGRESS),
    areas = NoGlass.copy(
        drawer = DrawerUiState(
            filteredApps = DRAWER_APPS,
            alphabet = listOf('C', 'G', 'S'),
            isSwipeUpAllAppsEnabled = true
        )
    )
)

private const val PULLED_PROGRESS = 0.5f
private const val STRAIGHT_RADIUS_DP = 0
