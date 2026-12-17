package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.sheets.SheetPageSwitch
import dev.mnascimentos.aureole.core.designsystem.components.AureoleEditOverlay
import dev.mnascimentos.aureole.core.designsystem.components.AureoleLogoRing
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.model.LOGO_RING_LOGO_FRACTION_LARGE
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHostSpec
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.utils.reportsSheetScroll
import dev.mnascimentos.aureole.feature.home.components.common.floodEntrance
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.blockingTouches
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.openCustomizeRow
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.rememberPageContentKey
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.rememberPageRestFraction
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeOverlayParams
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.settings.components.AppearanceDraftTheme
import dev.mnascimentos.aureole.feature.settings.model.AppearanceDraft

/** Most of the screen the sheet takes, at rest and expanded. */
private const val CUSTOMIZE_HEIGHT_FRACTION = 0.9f

/**
 * The Customize sheet: its rows or, with an area of the settings open, the page that area put in the frame, sliding in
 * from the side (D-50). The whole sheet follows the palette and the font tapped in the pickers of the Appearance.
 */
@Composable
internal fun CustomizeOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions,
    params: CustomizeOverlayParams,
    state: AureoleEditOverlayState
) {
    val page = params.frame.page
    // The rows come in as a cascade only as the sheet opens, not when a page gives them back.
    val cascades = remember { mutableStateOf(!params.isFlooding) }
    if (page != null) cascades.value = false
    val rowsScroll = rememberScrollState()
    val rowsHeight = remember { floatArrayOf(0f) }
    val config = page?.config?.let { pageConfig ->
        pageConfig.copy(
            isVisible = params.isVisible && pageConfig.isVisible,
            restHeightFraction = rememberPageRestFraction(
                rowsHeightPx = rowsHeight[0],
                hasPreview = page.preview != null,
                fallback = pageConfig.restHeightFraction
            )
        )
    } ?: customizeRowsConfig(uiState, params) { rowsHeight[0] = it }
    val contentKey = rememberPageContentKey(front = page?.let { it.area to it.inner })
    AppearanceDraftTheme(draft = page?.draft ?: AppearanceDraft()) {
        AureoleEditOverlay(
            onDismissRequest = params.onHide,
            state = state,
            params = AureoleEditOverlayParams(
                config = config.copy(contentKey = contentKey),
                previewContent = page?.preview,
                sheetContent = {
                    SheetPageSwitch(page = page?.area, isOnTabs = { it == null }) { shown ->
                        if (shown == null) {
                            CustomizeRowsPage(uiState, actions, params, rowsScroll, cascades.value)
                        } else {
                            (page ?: params.frame.lastPage)?.let { it.content(it.inner) }
                        }
                    }
                }
            )
        )
    }
}

@Composable
private fun customizeRowsConfig(
    uiState: MainUiState,
    params: CustomizeOverlayParams,
    onRestHeight: (Float) -> Unit
): AureoleEditOverlayConfig {
    val showcaseProgress = params.showcaseProgress
    val isShowcase = showcaseProgress != null
    return AureoleEditOverlayConfig(
        title = stringResource(R.string.home_customize_title),
        isVisible = params.isVisible,
        isLeftHanded = uiState.isLeftHandedMode,
        // No logo on the title line: Settings is the last row (RF-14). Only the showcase keeps its slot, for the
        // countdown ring.
        showHeaderAction = isShowcase,
        hasExternalBackdrop = true,
        // It opens showing every row, no taller than them: at rest up to the height of an expanded sheet, and in
        // landscape all the height there is (D-47).
        restHeightFraction = CUSTOMIZE_HEIGHT_FRACTION,
        expandedHeightFraction = CUSTOMIZE_HEIGHT_FRACTION,
        host = OverlayHostSpec(isTallInLandscape = true),
        isLocked = isShowcase,
        headerAccessory = showcaseProgress?.let { progress -> { CustomizeShowcaseRing(progress) } },
        entrance = params.ring?.takeIf { params.isFlooding }?.let { remember(it) { floodEntrance(it) } },
        onRestBounds = { bounds ->
            onRestHeight(bounds.height)
            params.ring?.measureSheet(bounds)
        }
    )
}

@Composable
private fun CustomizeRowsPage(
    uiState: MainUiState,
    actions: HomeScreenActions,
    params: CustomizeOverlayParams,
    scrollState: ScrollState,
    cascades: Boolean
) {
    val isShowcase = params.showcaseProgress != null
    Column(
        modifier = Modifier
            .blockingTouches(isShowcase)
            .reportsSheetScroll(scrollState)
            .verticalScroll(scrollState, enabled = !isShowcase)
    ) {
        CustomizeRowsSection(
            onRow = { item ->
                if (isShowcase || params.frame.page != null) return@CustomizeRowsSection
                actions.openCustomizeRow(
                    row = item,
                    onOpenPage = params.onOpenPage,
                    onHide = params.onHide,
                    onOpenSettings = params.onOpenSettings
                )
            },
            isLeftHanded = uiState.isLeftHandedMode,
            cascades = cascades
        )
    }
}

/** The header logo inside its ring, filling as the showcase runs out; it has no click. */
@Composable
private fun CustomizeShowcaseRing(progress: FloatState) {
    // The header slot already centers it in 48 dp, on the title line.
    AureoleLogoRing(
        progress = progress.floatValue,
        modifier = Modifier.size(AureoleDS.dimens.iconXLargeMedium),
        logoFraction = LOGO_RING_LOGO_FRACTION_LARGE,
        isProgressAnimated = false
    )
}
