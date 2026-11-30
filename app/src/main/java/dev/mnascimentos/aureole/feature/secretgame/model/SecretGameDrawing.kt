package dev.mnascimentos.aureole.feature.secretgame.model

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp

/** Cores do jogo, todas vindas do tema: [ship] é a cor do logo de Settings e [face] ela clareada. */
data class SecretGameColors(val ship: Color, val face: Color)

/** Modificadores que a tela raiz aplica ao "Muito obrigado!" (gatilho) e ao logo (medir e esconder). */
data class SecretGameModifiers(val thankYou: Modifier = Modifier, val logo: Modifier = Modifier)

/** Where the Settings logo is, in px relative to the overlay, so the game can start from it. */
data class SecretLogoPlacement(val center: Offset, val widthPx: Float)

/** What the overlay reports: each frame, the final score and the end of the exit animation. */
data class SecretGameCallbacks(
    val onFrame: (SecretGameFrame) -> Unit,
    val onGameOver: (Int) -> Unit,
    val onFinished: () -> Unit,
)

/** A line of text on the canvas: [y] is its top, or its middle when [middle]; [size] is a width fraction. */
data class SecretText(val text: String, val y: Float, val size: Float, val color: Color, val middle: Boolean = false)

/**
 * Os glifos do código ([SecretGameDrawing.CODE_GLYPHS]) medidos uma vez no corpo de [refPx] px, em peso normal e
 * em negrito (a ponta); cada letra é desenhada escalada para o tamanho da célula.
 */
class SecretCodeGlyphs(val regular: List<TextLayoutResult>, val bold: List<TextLayoutResult>, val refPx: Float)

/**
 * Uma mancha da máscara do rastro, em larguras do rosto a partir da base (meio do cabelo): centro em (0, [dy]),
 * cheia até [SecretGameDrawing.TRAIL_MASK_SOLID] do [radius] e zero na borda. As manchas se somam (até 1).
 */
data class SecretMaskBlob(val dy: Float, val radius: Float, val alpha: Float)

/** Medidas de desenho em larguras de tela (tela = 1f); os tempos e o mundo ficam em [SecretGameTuning]. */
object SecretGameDrawing {
    const val FACE_LIGHTEN = 0.35f
    const val FACE_ASPECT_CREATOR = 480f / 501f
    const val FACE_ASPECT_DREAMER = 474f / 459f
    const val RAD_TO_DEG = 57.29578f

    const val STREAK_ALPHA = 0.18f
    const val STREAK_WIDTH = 0.004f
    const val HUD_ALPHA = 0.45f
    const val HUD_TEXT = 0.06f
    const val HUD_TOP = 0.09f
    const val LEVEL_TEXT = 0.035f
    const val LEVEL_GAP = 1.5f
    const val BACK_HINT_ALPHA = 0.55f
    const val BACK_HINT_GAP = 0.16f
    const val SOUND_BUTTON_GAP = 0.22f

    // Rastro dos rostos (secret-game-audio-and-effects): em larguras do rosto; base = meio do cabelo
    const val TRAIL_BASE_RISE = 0.30f
    const val TRAIL_MASK_CLOUD = 0.78f
    const val TRAIL_MASK_CODE = 0.72f
    const val TRAIL_MASK_STEPS = 16
    const val TRAIL_MASK_NARROW = 0.4f
    const val TRAIL_MASK_ALPHA = 0.6f
    const val TRAIL_MASK_CURVE = 1.1f
    const val TRAIL_MASK_SOLID = 0.5f
    const val CROWN_DROP = 0.22f

    // Nuvem do Aislan (RF-04, D-11 = B): nuvens de desenho em contorno, em larguras do rosto
    const val CLOUD_WAVES = 5
    const val CLOUD_MAX_PER_WAVE = 3
    const val CLOUD_TWO_BELOW = 0.6f
    const val CLOUD_DIM_BELOW = 0.4f
    const val CLOUD_DIM_MIN = 0.4f
    const val CLOUD_DIM_MAX = 0.65f
    const val CLOUD_MAX_LAG = 0.08f
    const val CLOUD_SPEED = 0.12f
    const val CLOUD_SEED_SHIFT = 0.1f
    const val CLOUD_TRAVEL_EXTRA = 0.1f
    const val CLOUD_SIZE_MIN = 0.45f
    const val CLOUD_X_JITTER = 0.1f
    const val CLOUD_NARROW = 0.3f
    const val CLOUD_SWING = 0.06f
    const val CLOUD_SWING_BASE = 0.3f
    const val CLOUD_SWING_FREQ = 0.5f
    const val CLOUD_WAVE_PHASE = 1.9f
    const val CLOUD_SLOT_PHASE = 2.3f
    const val CLOUD_FADE_IN = 10f
    const val CLOUD_FADE_OUT_FROM = 0.72f
    const val CLOUD_ALPHA = 0.95f
    const val CLOUD_HALF_START = 0.25f
    const val CLOUD_HALF_SHRINK = 0.17f
    const val CLOUD_SHRINK_CURVE = 0.85f
    const val CLOUD_CENTRE_RISE = 0.3f
    const val CLOUD_BREATH = 0.05f
    const val CLOUD_BREATH_FREQ = 1.4f
    const val CLOUD_BREATH_PHASE = 1.7f
    const val CLOUD_STROKE = 0.016f
    const val CLOUD_STROKE_THIN = 0.65f
    const val CLOUD_SHINE_CIRCLE = 1
    const val CLOUD_SHINE_RADIUS = 0.62f
    const val CLOUD_SHINE_START_DEG = 201.6f
    const val CLOUD_SHINE_SWEEP_DEG = 59.4f
    const val CLOUD_SHINE_STROKE = 0.9f
    const val CLOUD_SHINE_ALPHA = 0.7f

    // Código do Mateus (RF-05); glifos são símbolos, não texto traduzível
    const val CODE_GLYPHS = "01{}<>/;=λ"
    const val CODE_GLYPH_REF_SP = 32f
    const val CODE_CROWN_RX = 0.40f
    const val CODE_CROWN_RY = 0.34f
    const val CODE_START_MIN = 0.2f
    const val CODE_START_RANGE = 0.6f
    const val CODE_CELL_MIN = 0.95f
    const val CODE_CELL_RANGE = 0.25f
    const val CODE_MIN_ROWS = 3
    const val CODE_DROPS = 2
    const val CODE_TAIL_MIN = 0.45f
    const val CODE_TAIL_RANGE = 0.4f
    const val CODE_DROP_FASTER = 0.35f
    const val CODE_DROP_GAP = 0.6f
    const val CODE_SWAY = 0.012f
    const val CODE_SWAY_FREQ = 0.5f
    const val CODE_SWAY_PHASE = 1.9f
    const val CODE_JITTER = 0.18f
    const val CODE_IDLE_ALPHA = 0.08f
    const val CODE_IDLE_RANGE = 0.06f
    const val CODE_TAIL_ALPHA = 0.85f
    const val CODE_FLICK_HEAD = 14f
    const val CODE_FLICK = 4f
    const val CODE_FLICK_MIN = 0.5f
    const val CODE_SIZE_MIN = 0.75f
    const val CODE_SIZE_RANGE = 0.5f
    const val CODE_FADE_SHIFT = 0.4f
    const val CODE_FADE_SPAN = 1.6f
    const val CODE_HEAD_GLOW_ALPHA = 0.9f
    const val CODE_HEAD_BLUR = 0.8f
    const val FLAME_WIDTH = 0.07f
    const val FLAME_HEIGHT = 0.2f
    const val FLAME_ALPHA = 0.55f
    const val FLAME_OFFSET = 0.55f

    const val MIN_DRAW = 0.001f
    const val BUTTON_STROKE = 0.006f
    const val BUTTON_RADIUS = 0.025f
    const val BUTTON_ALPHA = 0.8f
    const val BUTTON_SHAFT = 0.18f
    const val BUTTON_HEAD = 0.15f
    const val PRESS_RING_STROKE_DP = 1.2f
    const val ARENA_EDGE_ALPHA = 0.18f
    const val ARENA_EDGE_STROKE_DP = 1f
    const val PRESS_START_RING = 0.5f
    const val BUTTON_TARGET_SCALE = 1.5f
    const val COLLAPSE_SCALE_MIN = 0.1f

    const val COUNT_TEXT = 0.3f
    const val GO_TEXT = 0.22f
    const val PAUSE_VEIL_ALPHA = 0.6f
    const val TITLE_TEXT = 0.1f
    const val SUB_TEXT = 0.05f
    const val BEST_TEXT = 0.055f
    const val RESULT_SUB_TEXT = 0.045f
    const val RESULT_LINE_GAP = 0.09f
    const val RESULT_BEST_ABOVE = 0.113f
    const val RESULT_SUB_BELOW = 0.121f
    const val RECORD_TITLE_ABOVE = 0.14f
    const val RESULT_BELOW_CENTER = 0.0f
    const val HALF = 0.5f
}

/** The arena in dp, for the touch targets laid over it: its [left] edge in the window and its [width]. */
data class ArenaDp(val left: Dp, val width: Dp)
