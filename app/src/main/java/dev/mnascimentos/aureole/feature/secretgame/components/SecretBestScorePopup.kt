package dev.mnascimentos.aureole.feature.secretgame.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameTuning

/** Centered popup (never a bottom sheet) with the hidden game's best score and how to play it. */
@Composable
fun SecretBestScorePopup(
    bestScore: Int,
    triggerText: String,
    onPlay: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = onDismissRequest) {
        SecretBestScoreCard(bestScore = bestScore, triggerText = triggerText, onPlay = onPlay, modifier = modifier)
    }
}

@Composable
fun SecretBestScoreCard(
    bestScore: Int,
    triggerText: String,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .padding(horizontal = AureoleDS.dimens.xLarge)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusLarge))
            .background(AureoleDS.colors.surfaceVariant)
            .padding(AureoleDS.dimens.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
    ) {
        Icon(
            painter = painterResource(R.drawable.secret_game_ship),
            contentDescription = null,
            tint = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier.size(AureoleDS.dimens.sizeLarge)
        )
        // The label and the score, centered one above the other: a long label never pushes the score to the side.
        BestScoreLine(text = stringResource(R.string.secret_game_best_score_label))
        BestScoreLine(text = bestScore.toString())
        AureoleText(
            text = stringResource(R.string.secret_game_play_prompt),
            color = AureoleDS.colors.onSurfaceMedium,
            modifier = Modifier.padding(top = AureoleDS.dimens.small),
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodyLarge, textAlign = TextAlign.Center)
        )
        SecretPlayButton(onClick = onPlay)
        AureoleText(
            text = stringResource(
                R.string.secret_game_best_hint,
                triggerText,
                SecretGameTuning.TAPS_TO_OPEN.toString()
            ),
            color = AureoleDS.colors.onSurfaceLow,
            modifier = Modifier.padding(top = AureoleDS.dimens.xSmall),
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
private fun BestScoreLine(text: String) {
    AureoleText(
        text = text,
        color = AureoleDS.colors.onSurfaceHigh,
        modifier = Modifier.fillMaxWidth(),
        format = AureoleTextFormatParams(
            style = AureoleDS.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    )
}

@Composable
private fun SecretPlayButton(onClick: () -> Unit) {
    val buttonShape = RoundedCornerShape(AureoleDS.dimens.radiusMedium)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AureoleDS.dimens.minTouchTarget)
            .clip(buttonShape)
            .border(AureoleDS.dimens.borderMinimal, AureoleDS.colors.onSurfaceHigh, buttonShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AureoleText(
            text = stringResource(R.string.secret_game_play),
            color = AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(style = AureoleDS.typography.titleMedium, fontWeight = FontWeight.Bold)
        )
    }
}

@AureolePreview
@Composable
private fun SecretBestScorePopupZeroPreview() {
    AureoleLauncherTheme {
        SecretBestScoreCard(bestScore = 0, triggerText = stringResource(R.string.settings_root_thank_you))
    }
}

@AureolePreview
@Composable
private fun SecretBestScorePopupRecordPreview() {
    AureoleLauncherTheme {
        SecretBestScoreCard(bestScore = 290, triggerText = stringResource(R.string.settings_root_thank_you))
    }
}
