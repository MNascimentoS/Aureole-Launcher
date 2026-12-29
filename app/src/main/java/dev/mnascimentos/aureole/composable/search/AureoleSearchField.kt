package dev.mnascimentos.aureole.composable.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.Search
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/**
 * Single-line search field meant to sit above the keyboard. The keyboard action is Search and it calls
 * [onSearch], which the screens use to pick the best result. [AureoleSearchPill] is the filled variant.
 */
@Composable
fun AureoleSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { AureoleText(placeholder, color = AureoleDS.colors.onSurfaceLow) },
        leadingIcon = { AureoleDS.icons.Search(tint = AureoleDS.colors.onSurfaceMedium) },
        singleLine = true,
        shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AureoleDS.colors.onSurfaceHigh,
            unfocusedBorderColor = AureoleDS.colors.outline,
            focusedTextColor = AureoleDS.colors.onSurfaceHigh,
            unfocusedTextColor = AureoleDS.colors.onSurfaceHigh
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * The search as a filled pill of the touch-target height (48 dp, no outline), the placeholder in place of the empty
 * text; same keyboard action as [AureoleSearchField]. Used by the folder sheet.
 */
@Composable
fun AureoleSearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textStyle = AureoleDS.typography.bodyMedium.copy(color = AureoleDS.colors.onSurfaceHigh)
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(AureoleDS.colors.onSurfaceHigh),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        modifier = modifier
            .fillMaxWidth()
            .height(AureoleDS.dimens.minTouchTarget),
        decorationBox = { field ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(AureoleDS.colors.surfaceVariant)
                    .padding(horizontal = AureoleDS.dimens.medium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.small)
            ) {
                AureoleDS.icons.Search(tint = AureoleDS.colors.onSurfaceMedium)
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        AureoleText(
                            text = placeholder,
                            color = AureoleDS.colors.onSurfaceLow,
                            format = AureoleTextFormatParams(style = AureoleDS.typography.bodyMedium)
                        )
                    }
                    field()
                }
            }
        }
    )
}

@AureolePreview
@Composable
private fun AureoleSearchFieldPillPreview() {
    AureoleLauncherTheme {
        AureoleSearchPill(query = "", onQueryChange = {}, placeholder = "Search apps", onSearch = {})
    }
}

@AureolePreview
@Composable
private fun AureoleSearchFieldEmptyPreview() {
    AureoleLauncherTheme {
        AureoleSearchField(query = "", onQueryChange = {}, placeholder = "Search app", onSearch = {})
    }
}

@AureolePreview
@Composable
private fun AureoleSearchFieldFilledPreview() {
    AureoleLauncherTheme {
        AureoleSearchField(query = "cam", onQueryChange = {}, placeholder = "Search app", onSearch = {})
    }
}
