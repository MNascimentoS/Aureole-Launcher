package dev.mnascimentos.aureole.feature.recovery.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.actions.AureoleActionRow
import dev.mnascimentos.aureole.composable.actions.model.ActionRowParams
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.model.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.recovery.model.RecoveryActions
import dev.mnascimentos.aureole.feature.recovery.model.RecoveryUiState

/**
 * Full screen shown when the home could not be migrated nor restored from its copy: "Try again" repeats the
 * restore and "Start fresh" opens an empty home. Neither deletes the copy.
 */
@Composable
fun RecoveryErrorScreen(
    state: RecoveryUiState,
    actions: RecoveryActions,
    modifier: Modifier = Modifier
) {
    val dimens = AureoleDS.dimens
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AureoleDS.colors.surface)
            .safeDrawingPadding()
            .padding(dimens.medium),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AureoleText(
                text = stringResource(R.string.recovery_error_title),
                color = AureoleDS.colors.onSurfaceHigh,
                format = AureoleTextFormatParams(
                    style = AureoleDS.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
            )
            Spacer(Modifier.height(dimens.xSmall))
            AureoleText(
                text = stringResource(R.string.recovery_error_message),
                color = AureoleDS.colors.onSurfaceMedium,
                format = AureoleTextFormatParams(textAlign = TextAlign.Center)
            )
        }
        AureoleActionRow(
            params = ActionRowParams(
                primaryLabel = stringResource(R.string.recovery_error_try_again),
                onPrimary = { if (!state.isBusy) actions.onTryAgain() },
                secondaryLabel = stringResource(R.string.recovery_error_start_fresh),
                onSecondary = { if (!state.isBusy) actions.onStartFresh() }
            ),
            isLeftHanded = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@AureolePreview
@Composable
private fun RecoveryErrorScreenPreview() {
    AureoleLauncherTheme {
        RecoveryErrorScreen(
            state = RecoveryUiState(),
            actions = RecoveryActions(onTryAgain = {}, onStartFresh = {})
        )
    }
}
