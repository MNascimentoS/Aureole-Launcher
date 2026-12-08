package dev.mnascimentos.aureole.composable.clock.model

/**
 * Where the text of a clock sits across its card on the home: from [startDp], [widthDp] wide. A clock without a card
 * shows only this part, so its editor preview grows this part to its column (clock-round-13 RF-12).
 */
data class ClockTextSpan(val startDp: Float, val widthDp: Float)

/**
 * The span of a text block [textWidthDp] wide in a card [cardWidthDp] wide with [sidePaddingDp] on each side,
 * placed as the clock's [alignment] places its lines ("CENTER", "END"/"RIGHT", anything else at the start);
 * [isRtl] swaps the start and the end. Never wider than the room inside the card.
 */
fun clockTextSpan(
    cardWidthDp: Float,
    sidePaddingDp: Float,
    textWidthDp: Float,
    alignment: String,
    isRtl: Boolean
): ClockTextSpan {
    val room = (cardWidthDp - sidePaddingDp * 2).coerceAtLeast(0f)
    val width = textWidthDp.coerceIn(0f, room)
    val free = room - width
    val atEnd = when (alignment.uppercase()) {
        "CENTER" -> null
        "END", "RIGHT" -> !isRtl
        else -> isRtl
    }
    val offset = when (atEnd) {
        null -> free / 2
        true -> free
        false -> 0f
    }
    return ClockTextSpan(startDp = sidePaddingDp + offset, widthDp = width)
}
