package dev.mnascimentos.aureole.feature.home.components.clock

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
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.currentHourGreeting
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/**
 * The "Greeting text" field. Empty, its hint is the greeting the clock shows now, and nothing is saved until the user
 * types (clock-round-11 D-08 C); the label stays on the border, so the hint shows before the field is focused (D-09).
 * Every edit goes to [onTextChange], as before. Not [enabled] (a layout without a message), it shows but takes no
 * input.
 */
@Composable
internal fun EditClockGreetingField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val state = rememberTextFieldState(text)
    val latestOnChange by rememberUpdatedState(onTextChange)
    // Reports every edit as it is made, as the old onValueChange did.
    val reportsEdits = remember { InputTransformation { latestOnChange(asCharSequence().toString()) } }
    OutlinedTextField(
        state = state,
        inputTransformation = reportsEdits,
        labelPosition = TextFieldLabelPosition.Attached(alwaysMinimize = true),
        label = { AureoleText(stringResource(R.string.home_clock_greeting_text)) },
        placeholder = { AureoleText(currentHourGreeting()) },
        enabled = enabled,
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AureoleDS.colors.onSurfaceHigh,
            unfocusedTextColor = AureoleDS.colors.onSurfaceHigh
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@AureolePreview
@Composable
private fun EditClockGreetingFieldPreview() {
    AureoleLauncherTheme {
        EditClockGreetingField(text = "", onTextChange = {})
    }
}
