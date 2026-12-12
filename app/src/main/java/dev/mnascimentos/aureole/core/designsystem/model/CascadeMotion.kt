package dev.mnascimentos.aureole.core.designsystem.model

/** Items that come in one after the other: each fades in and rises [CASCADE_MS], [CASCADE_STEP_MS] after the last. */
const val CASCADE_MS = 300
const val CASCADE_STEP_MS = 40

/** When item [index] of a cascade starts, [startDelayMs] after the first could. */
fun cascadeDelayMs(index: Int, startDelayMs: Int = 0): Int = startDelayMs + index.coerceAtLeast(0) * CASCADE_STEP_MS
