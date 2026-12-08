package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.currentHourGreeting
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockMetrics

/**
 * The "Greeting text" field. Empty, its hint is the greeting the clock shows now, and nothing is saved until the user
 * types (clock-round-11 D-08 C); the label stays on the border, so the hint shows before the field is focused (D-09).
 * The hint follows the hour of [nowMillis]. Every edit goes to [onTextChange], as before. Not [enabled] (a layout
 * without message, clock-round-13 D-17 B) it takes no focus and no text, and keeps its colors: the caller dims it
 * through [modifier], as the rest of the section.
 */
@Composable
internal fun EditClockGreetingField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    nowMillis: Long = System.currentTimeMillis()
) {
    val state = rememberTextFieldState(text)
    val latestOnChange by rememberUpdatedState(onTextChange)
    // Reports every edit as it is made, as the old onValueChange did.
    val reportsEdits = remember { InputTransformation { latestOnChange(asCharSequence().toString()) } }
    val colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = AureoleDS.colors.onSurfaceHigh,
        unfocusedTextColor = AureoleDS.colors.onSurfaceHigh
    )
    OutlinedTextField(
        state = state,
        enabled = enabled,
        inputTransformation = reportsEdits,
        labelPosition = TextFieldLabelPosition.Attached(alwaysMinimize = true),
        label = { AureoleText(stringResource(R.string.home_clock_greeting_text)) },
        placeholder = { AureoleText(currentHourGreeting(nowMillis)) },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium),
        colors = colors.copy(
            disabledTextColor = colors.unfocusedTextColor,
            disabledIndicatorColor = colors.unfocusedIndicatorColor,
            disabledLabelColor = colors.unfocusedLabelColor,
            disabledPlaceholderColor = colors.unfocusedPlaceholderColor
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@AureolePreview
@Composable
private fun EditClockGreetingFieldPreview() {
    AureoleLauncherTheme {
        Column {
            EditClockGreetingField(text = "", onTextChange = {})
            EditClockGreetingField(
                text = "",
                onTextChange = {},
                modifier = Modifier.alpha(EditClockMetrics.DISABLED_ALPHA),
                enabled = false
            )
        }
    }
}
