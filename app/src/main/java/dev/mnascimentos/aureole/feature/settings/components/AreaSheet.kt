package dev.mnascimentos.aureole.feature.settings.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.core.designsystem.components.AureoleEditOverlay
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetEvents
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetFrame
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetPage
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetSpec
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsInnerKind
import dev.mnascimentos.aureole.feature.settings.model.area
import dev.mnascimentos.aureole.feature.settings.model.areaDismissReturnsToList
import dev.mnascimentos.aureole.feature.settings.model.inFrame
import dev.mnascimentos.aureole.feature.settings.model.settingsSheetTitle

/**
 * The area sheet in its overlay. With a picker inside, back brings the list back; tap outside and drag close the
 * sheet, except on the background picker, where they also bring the list back ([areaDismissReturnsToList]): the
 * sheet slides out and comes back up on the list. With a frame ([AreaSheetSpec.frame]) the area is a page of that
 * sheet: back leaves the page, and closing the sheet closes its owner too (D-50).
 */
@Composable
internal fun AreaSheet(
    spec: AreaSheetSpec,
    state: AureoleEditOverlayState,
    events: AreaSheetEvents,
    preview: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable (SettingsInnerKind?) -> Unit
) {
    val isLeftHanded = LocalLeftHanded.current
    val onDismiss = if (areaDismissReturnsToList(spec.inner)) {
        {
            state.internalVisible = true
            events.onBackFromInner()
        }
    } else {
        events.onClosed
    }
    val config = AureoleEditOverlayConfig(
        title = stringResource(settingsSheetTitle(spec.area, spec.inner)),
        isVisible = spec.isVisible,
        isLeftHanded = isLeftHanded,
        host = spec.overlayHost,
        onBackPress = if (spec.inner != null) events.onBackFromInner else null,
        onDismiss = onDismiss,
        showHeaderAction = false,
        hasExternalBackdrop = true
    )
    spec.frame?.let { frame ->
        AreaPageInFrame(
            frame = frame,
            page = AreaSheetPage(
                area = spec.area,
                inner = spec.inner,
                config = config.inFrame(spec.inner, events.onClosed, frame.onDismissed),
                draft = spec.draft,
                preview = preview,
                content = content
            )
        )
        return
    }
    AureoleEditOverlay(
        state = state,
        onDismissRequest = events.onClosed,
        params = AureoleEditOverlayParams(
            config = config,
            previewContent = preview,
            sheetContent = { content(spec.inner) }
        )
    )
}

/** Keeps [page] in front of the sheet of [frame] while the area is open. */
@Composable
private fun AreaPageInFrame(frame: AreaSheetFrame, page: AreaSheetPage) {
    // A still preview draws a single frame, before any effect is seen.
    if (LocalInspectionMode.current) frame.show(page)
    SideEffect { frame.show(page) }
    DisposableEffect(frame) {
        onDispose { frame.clear() }
    }
}

@AureolePreview
@Composable
private fun AreaSheetPreview() {
    AureoleLauncherTheme {
        AreaSheet(
            spec = AreaSheetSpec(area = SettingsArea.BEHAVIOR, inner = null, isVisible = true),
            state = remember { AureoleEditOverlayState() },
            events = AreaSheetEvents(onClosed = {}, onBackFromInner = {}),
            content = { AureoleText(text = "Behavior", color = AureoleDS.colors.onSurfaceHigh) }
        )
    }
}
