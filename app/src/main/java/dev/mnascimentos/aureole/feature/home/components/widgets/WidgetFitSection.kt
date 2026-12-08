package dev.mnascimentos.aureole.feature.home.components.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.controls.AureoleSegmentedControl
import dev.mnascimentos.aureole.composable.controls.model.SegmentStyle
import dev.mnascimentos.aureole.composable.menu.AureoleMenuSectionLabel
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetFit

/**
 * "Fit · Stretch · Original" of the selected widget (widgets-refactor RF-07, RF-08): how it sits in its card. A tap
 * applies at once, to that widget only (D-06 A).
 */
@Composable
internal fun WidgetFitSection(selected: WidgetFit, onSelect: (WidgetFit) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = AureoleDS.dimens.xxSmall)) {
        AureoleMenuSectionLabel(text = stringResource(R.string.home_widget_fit_title))
        AureoleSegmentedControl(
            options = WidgetFit.entries.map { stringResource(it.labelRes) },
            selectedIndex = WidgetFit.entries.indexOf(selected),
            onSelect = { onSelect(WidgetFit.entries[it]) },
            style = SegmentStyle(role = Role.RadioButton)
        )
    }
}

@AureolePreview
@Composable
private fun WidgetFitSectionPreview() {
    AureoleLauncherTheme { WidgetFitSection(selected = WidgetFit.STRETCH, onSelect = {}) }
}
