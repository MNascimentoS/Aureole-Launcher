/**
 * Fundo.
 *
 * @en Background
 * @area ajustes
 * @paisagem
 * @excecao previews-same-folder D-01
 */
package dev.mnascimentos.aureole.telas.ajustesfundo

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments
import dev.mnascimentos.aureole.core.designsystem.model.GlassLevel
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.settings.components.wallpaper.WallpaperEditorOverlay
import dev.mnascimentos.aureole.feature.settings.model.BlurOpacity
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsChildKind
import dev.mnascimentos.aureole.feature.settings.model.SettingsInnerKind
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheet
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.feature.settings.model.WallpaperEditorParams
import dev.mnascimentos.aureole.feature.settings.model.WallpaperEditorTab
import dev.mnascimentos.aureole.fixtures.BlurredBehindCase
import dev.mnascimentos.aureole.fixtures.SettingsSheetCase
import dev.mnascimentos.aureole.fixtures.SettingsSheetContent

private const val CARD_RADIUS_DP = 16

/** O seletor de fundo dentro da sheet Aparência. */
private val BackgroundSheet = SettingsSheet.Area(SettingsArea.APPEARANCE, inner = SettingsInnerKind.BACKGROUND)

/** Valores ajustados, para a miniatura da foto não sair nos padrões. */
private val EDITED = WallpaperAdjustments(zoom = 2f, dim = 0.45f, blurDp = 8f)

/**
 * Padrão.
 *
 * Seletor de fundo: cartões de tipo, amostras de cor e a mini-home ancorada em cima.
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = SettingsSheetCase(sheet = BackgroundSheet)

/**
 * Vidro dos cartões.
 *
 * Sheet "Vidro dos cartões" com raio e vidro médios, aberta da Aparência sobre a raiz borrada.
 *
 * @en Cards glass
 */
@PreviewTest
@AureolePreview
@Composable
private fun VidroScreenshotTest() = SettingsSheetCase(
    sheet = SettingsSheet.Child(SettingsChildKind.CARDS_GLASS, returnTo = SettingsArea.APPEARANCE),
    uiState = SettingsUiState(
        cornerRadiusDp = CARD_RADIUS_DP,
        isHazeEnabled = true,
        hazeBlurLevel = GlassLevel.MEDIUM,
        hazeOpacity = BlurOpacity.MEDIUM.value
    )
)

/**
 * Imagem própria.
 *
 * Imagem própria: cartão com a miniatura e os botões Editar foto / Trocar foto, sem amostras.
 *
 * @en Custom image
 */
@PreviewTest
@AureolePreview
@Composable
private fun FotoScreenshotTest() = SettingsSheetCase(
    sheet = BackgroundSheet,
    uiState = SettingsUiState(
        isCustomWallpaperSet = true,
        customWallpaperPath = "",
        wallpaperAdjustments = EDITED
    )
)

/** O editor de foto sobre o seletor de fundo borrado, de onde ele é aberto (settings-preview D-02). */
@Composable
private fun EditorCase(tab: WallpaperEditorTab, isLeftHanded: Boolean) = BlurredBehindCase(
    behind = {
        SettingsSheetContent(sheet = BackgroundSheet, uiState = SettingsUiState(isLeftHandedMode = isLeftHanded))
    }
) {
    WallpaperEditorOverlay(
        params = WallpaperEditorParams(
            photoPath = null,
            initial = EDITED,
            onFinish = { _, _ -> },
            onDismissRequest = {},
            isLeftHanded = isLeftHanded,
            initialTab = tab
        )
    )
}

/**
 * Editor de foto, enquadrar.
 *
 * Editor de papel de parede: home fantasma, moldura da tela, etiqueta de zoom e a sheet na aba Enquadrar.
 *
 * @en Photo editor, frame
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun EnquadrarScreenshotTest() = EditorCase(WallpaperEditorTab.FRAME, isLeftHanded = false)

/**
 * Editor de foto, ajuste.
 *
 * Slider de escurecer com o valor (desfoque tem o mesmo layout).
 *
 * @en Photo editor, adjust
 */
@PreviewTest
@AureolePreview
@Composable
private fun AjusteScreenshotTest() = EditorCase(WallpaperEditorTab.DIM, isLeftHanded = false)

/**
 * Editor de foto, canhoto.
 *
 * @en Photo editor, left-handed
 */
@PreviewTest
@AureolePreview
@Composable
private fun CanhotoScreenshotTest() = EditorCase(WallpaperEditorTab.FRAME, isLeftHanded = true)
