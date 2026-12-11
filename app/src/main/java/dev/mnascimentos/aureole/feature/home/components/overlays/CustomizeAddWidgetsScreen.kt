package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleOverlayBackdrop
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronLeft
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics

/**
 * The "Add widgets" screen (RF-03, print 32): full screen over the home on the theme `background`, a fixed top bar
 * with the round back button and the centered title, and the grid of [CustomizeAddGrid] scrolling below it. It
 * slides in from the right and out to the right while [isVisible] changes; back (button or system) calls [onBack].
 * Tapping a card opens its action sheet over the blurred screen, with the card marked (RF-18); its button calls
 * [onAdd], and closing it adds nothing. [initialSelected] opens on a sheet (screenshot tests).
 */
@Composable
fun CustomizeAddWidgetsScreen(
    isVisible: Boolean,
    onBack: () -> Unit,
    onAdd: (CustomizeAddItem) -> Unit,
    modifier: Modifier = Modifier,
    initialSelected: CustomizeAddItem? = null
) {
    val isLeftHanded = LocalLeftHanded.current
    var selected by remember { mutableStateOf(initialSelected) }
    val haze = remember { HazeState() }
    BackHandler(enabled = isVisible && selected == null, onBack = onBack)
    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier,
        enter = slideInHorizontally(tween(CustomizeMetrics.SCREEN_SLIDE_MS)) { it } +
            fadeIn(tween(CustomizeMetrics.SCREEN_SLIDE_MS)),
        exit = slideOutHorizontally(tween(CustomizeMetrics.SCREEN_SLIDE_MS)) { it } +
            fadeOut(tween(CustomizeMetrics.SCREEN_SLIDE_MS))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AddWidgetsContent(
                haze = haze,
                isLeftHanded = isLeftHanded,
                selected = selected,
                onBack = onBack,
                onItem = { selected = it }
            )
            AnimatedVisibility(visible = selected != null, enter = fadeIn(), exit = fadeOut()) {
                AureoleOverlayBackdrop(hazeState = haze, modifier = Modifier.fillMaxSize())
            }
            CustomizeAddSheet(
                item = selected,
                onAdd = onAdd,
                onDismiss = { selected = null }
            )
        }
    }
}

@Composable
private fun AddWidgetsContent(
    haze: HazeState,
    isLeftHanded: Boolean,
    selected: CustomizeAddItem?,
    onBack: () -> Unit,
    onItem: (CustomizeAddItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AureoleDS.colors.background)
            .hazeSource(haze)
            // Nothing reaches the home under the screen.
            .pointerInput(Unit) { detectTapGestures { } }
            .statusBarsPadding()
    ) {
        AddWidgetsTopBar(onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AureoleDS.dimens.medium)
                .navigationBarsPadding()
        ) {
            CustomizeAddGrid(onItem = onItem, isLeftHanded = isLeftHanded, selected = selected)
            Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        }
    }
}

@Composable
private fun AddWidgetsTopBar(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AureoleDS.dimens.xSmall),
        contentAlignment = Alignment.Center
    ) {
        // The back button stays where the system puts an app's back, in both hands (RF-08): the bar is not mirrored.
        val backDescription = stringResource(R.string.overlay_sheet_page_back)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = AureoleDS.dimens.medium)
                .size(AureoleDS.dimens.controlHeight)
                .clip(CircleShape)
                .background(AureoleDS.colors.surfaceVariant)
                .clickable(role = Role.Button, onClick = onBack)
                .semantics { contentDescription = backDescription },
            contentAlignment = Alignment.Center
        ) {
            AureoleDS.icons.ChevronLeft(
                modifier = Modifier.size(AureoleDS.dimens.iconLarge),
                tint = AureoleDS.colors.onSurfaceHigh
            )
        }
        AureoleText(
            text = stringResource(R.string.home_customize_add_widgets_title),
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier
                .padding(horizontal = AureoleDS.dimens.minTouchTarget + AureoleDS.dimens.medium)
                .semantics { heading() },
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        )
    }
}

@AureolePreview
@Composable
private fun CustomizeAddWidgetsScreenPreview() {
    AureoleLauncherTheme {
        CustomizeAddWidgetsScreen(isVisible = true, onBack = {}, onAdd = {})
    }
}
