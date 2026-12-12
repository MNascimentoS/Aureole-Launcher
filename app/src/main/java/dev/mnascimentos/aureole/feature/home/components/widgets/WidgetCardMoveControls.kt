package dev.mnascimentos.aureole.feature.home.components.widgets

import android.appwidget.AppWidgetManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronLeft
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronRight
import dev.mnascimentos.aureole.core.designsystem.model.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WIDGET_CARD_ARROW_NEXT_TAG
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WIDGET_CARD_ARROW_PREVIOUS_TAG
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WIDGET_CARD_ARROW_WIDTH_DP
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetMoveParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.canReconfigureWidget
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetStepTarget

private const val DISABLED_ALPHA = 0.38f

/**
 * The ‹ › buttons over the edges of the selected card, each moving its widget one position, and the "1 of 3" tag at
 * its bottom (widgets-refactor RF-05, D-04 F). A null step disables its button, at the first and the last place.
 */
@Composable
internal fun WidgetCardMoveOverlay(params: WidgetMoveParams, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        CardArrow(
            isForward = false,
            description = stringResource(R.string.home_widget_move_previous, params.name),
            onClick = params.onPrevious,
            modifier = Modifier.align(Alignment.CenterStart).testTag(WIDGET_CARD_ARROW_PREVIOUS_TAG)
        )
        CardArrow(
            isForward = true,
            description = stringResource(R.string.home_widget_move_next, params.name),
            onClick = params.onNext,
            modifier = Modifier.align(Alignment.CenterEnd).testTag(WIDGET_CARD_ARROW_NEXT_TAG)
        )
        AureoleText(
            text = stringResource(R.string.home_widget_move_position, params.position, params.count),
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = AureoleDS.dimens.xSmall)
                .background(AureoleDS.colors.surfaceVariant, RoundedCornerShape(AureoleDS.dimens.radiusSmall))
                .padding(horizontal = AureoleDS.dimens.small, vertical = AureoleDS.dimens.xxSmall),
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        )
    }
}

/** One ‹ or › of 40 × 48 dp with the round chevron of the "Move" row; disabled (dimmed) when [onClick] is null. */
@Composable
private fun CardArrow(
    isForward: Boolean,
    description: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val tint = AureoleDS.colors.onSurfaceHigh.copy(alpha = if (onClick == null) DISABLED_ALPHA else 1f)
    Box(
        modifier = modifier
            .size(DpSize(WIDGET_CARD_ARROW_WIDTH_DP.dp, AureoleDS.dimens.minTouchTarget))
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .semantics {
                contentDescription = description
                role = Role.Button
                if (onClick == null) disabled()
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(AureoleDS.dimens.iconXLarge)
                .background(AureoleDS.colors.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val iconModifier = Modifier.size(AureoleDS.dimens.iconMedium)
            if (isForward) {
                AureoleDS.icons.ChevronRight(tint = tint, modifier = iconModifier)
            } else {
                AureoleDS.icons.ChevronLeft(tint = tint, modifier = iconModifier)
            }
        }
    }
}

/**
 * What the move controls show for widget [id] of [widgets]: its name, place and the two steps, each calling
 * [onStep] with the direction (towards the start or the end); null steps at the ends.
 */
@Composable
internal fun widgetMoveParams(widgets: List<Int>, id: Int, onStep: (towardsStart: Boolean) -> Unit): WidgetMoveParams {
    val name = rememberWidgetName(id)
    val canGoBack = widgetStepTarget(widgets, id, towardsStart = true) != null
    val canGoOn = widgetStepTarget(widgets, id, towardsStart = false) != null
    return WidgetMoveParams(
        name = name,
        position = widgets.indexOf(id) + 1,
        count = widgets.size,
        onPrevious = if (canGoBack) ({ onStep(true) }) else null,
        onNext = if (canGoOn) ({ onStep(false) }) else null
    )
}

/** Whether the provider of [widgetId] can be configured again ([canReconfigureWidget]). */
@Composable
internal fun rememberCanReconfigure(widgetId: Int): Boolean {
    val context = LocalContext.current
    return remember(widgetId) {
        runCatching { AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId) }.getOrNull()?.let {
            canReconfigureWidget(it.configure != null, it.widgetFeatures, Build.VERSION.SDK_INT)
        } ?: false
    }
}

/** The label of the widget's provider, or the generic "Widget" when the system has no info for it. */
@Composable
internal fun rememberWidgetName(widgetId: Int): String {
    val context = LocalContext.current
    val fallback = stringResource(R.string.home_widgets_default_title)
    return remember(widgetId, fallback) {
        runCatching {
            AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId)?.loadLabel(context.packageManager)
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallback
    }
}

@AureolePreview
@Composable
private fun WidgetCardMoveOverlayPreview() {
    AureoleLauncherTheme {
        Box(modifier = Modifier.size(DpSize(244.dp, 199.dp)).background(AureoleDS.colors.surface)) {
            WidgetCardMoveOverlay(
                params = WidgetMoveParams(name = "Clock", position = 1, count = 3, onPrevious = null, onNext = {})
            )
        }
    }
}
