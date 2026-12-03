package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.lineGap
import dev.mnascimentos.aureole.composable.menu.AureoleSwitchRow
import dev.mnascimentos.aureole.composable.menu.model.SwitchRowParams
import dev.mnascimentos.aureole.composable.menu.model.SwitchTitleStyle
import dev.mnascimentos.aureole.composable.sheets.model.ComponentFontOptions
import dev.mnascimentos.aureole.core.designsystem.components.AureoleDivider
import dev.mnascimentos.aureole.core.designsystem.components.AureoleEditOverlay
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.model.rememberAureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.model.FONT_KEY_LAUNCHER
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/**
 * The font picker of a component that has its own font (the clock), opened over the component's own sheet: the
 * bold switch under the header ([ComponentFontOptions.boldLabel], written as a section label, on the edges of the
 * divider), the optional [ComponentFontOptions.extraSection] (the clock's "Text size"), a divider, then
 * "Launcher font" and the catalog, each tile writing the component's sample. Every choice applies at once, with no
 * draft, and keeps the sheet open (clock-round-10 RF-03): flipping the switch calls
 * [ComponentFontOptions.onBoldChange], tapping a font calls [onFontSelected] and marks it. Dragging, tapping outside
 * or Back close it, and [onDismissRequest] runs once the sheet is gone.
 */
@Composable
internal fun ComponentFontSheet(
    selectedFontName: String,
    onFontSelected: (String) -> Unit,
    onDismissRequest: () -> Unit,
    options: ComponentFontOptions,
    modifier: Modifier = Modifier
) {
    val overlayState = rememberAureoleEditOverlayState(initialExpanded = options.startsExpanded)
    AureoleEditOverlay(
        modifier = modifier,
        state = overlayState,
        onDismissRequest = onDismissRequest,
        params = AureoleEditOverlayParams(
            config = AureoleEditOverlayConfig(
                title = options.title,
                subtitle = options.subtitle,
                isLeftHanded = LocalLeftHanded.current,
                onSettingsClick = { options.onSettingsClick?.invoke() },
                showHeaderAction = options.onSettingsClick != null
            ),
            previewContent = options.preview,
            sheetContent = {
                val boldLabel = stringResource(R.string.settings_appearance_font_bold)
                AureoleSwitchRow(
                    SwitchRowParams(
                        title = options.boldLabel ?: boldLabel,
                        checked = options.isBold,
                        onCheckedChange = options.onBoldChange,
                        titleStyle = SwitchTitleStyle.SECTION_LABEL,
                        // "Clock weight" and the switch on the edges of the divider (clock-round-10-2 RF-12, D-15 A).
                        hasSideInset = false
                    ),
                    // Up by the empty room above the switch, so the space after the title matches the color page's
                    // (RF-15, D-14 A); the row keeps 48 dp of touch target below the header.
                    modifier = Modifier.lineGap(-AureoleDS.dimens.xSmall)
                )
                options.extraSection?.invoke()
                AureoleDivider()
                // 16 dp from the divider to "CLOCK FONT", as in the print (RF-12).
                Spacer(modifier = Modifier.height(AureoleDS.dimens.xxSmall))
                FontPickerGrid(shownFont = selectedFontName, onSelect = onFontSelected, component = options)
            }
        )
    )
}

@AureolePreview
@Composable
private fun ComponentFontSheetPreview() {
    var isBold by remember { mutableStateOf(true) }
    AureoleLauncherTheme {
        ComponentFontSheet(
            selectedFontName = FONT_KEY_LAUNCHER,
            onFontSelected = {},
            onDismissRequest = {},
            options = ComponentFontOptions(
                title = "Clock font",
                subtitle = null,
                sectionLabel = "Clock font",
                sample = "16:16",
                isBold = isBold,
                onBoldChange = { isBold = it }
            )
        )
    }
}
