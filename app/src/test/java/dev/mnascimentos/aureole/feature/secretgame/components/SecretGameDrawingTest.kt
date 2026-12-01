package dev.mnascimentos.aureole.feature.secretgame.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import dev.mnascimentos.aureole.feature.secretgame.model.SecretButtonsFrame
import dev.mnascimentos.aureole.feature.secretgame.model.SecretFaceKind
import dev.mnascimentos.aureole.feature.secretgame.model.SecretFaceSprite
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameLayout
import dev.mnascimentos.aureole.feature.secretgame.model.SecretSprite
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Draws the parts of the game that need no bitmap (the sprites are not decodable on the Robolectric canvas). */
@RunWith(RobolectricTestRunner::class)
class SecretGameDrawingTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `when drawing the cloud and the code behind falling faces, should render without failing`() {
        rule.setContent {
            val measurer = rememberTextMeasurer()
            val glyphs = measureSecretGlyphs(measurer, GLYPH_SP.sp, GLYPH_SP)
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sprite = SecretSprite(0.5f, 0.6f, 0.2f, 0f, 1f)
                    drawDreamerTrail(SecretFaceSprite(SecretFaceKind.DREAMER, sprite, 0.3f, 1, 2400L), 1f, Color.White)
                    val creator = SecretFaceSprite(SecretFaceKind.CREATOR, sprite, 0.3f, 2, 2400L)
                    drawCreatorTrail(creator, 1f, Color.White, glyphs)
                }
            }
        }

        rule.onRoot().captureToImage()
    }

    @Test
    fun `when the frames of the buttons are drawn, should render hidden, half and complete`() {
        var draw by mutableFloatStateOf(0f)
        rule.setContent {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val frame = SecretButtonsFrame(draw, 0f, leftPress = 0.5f, leftSqueeze = 0.04f)
                drawButtons(frame, PhoneLayout, Color.White)
                drawButtons(frame, PhoneLayout.copy(sideSpan = 0.8f, buttonsOnSides = true), Color.White)
            }
        }

        listOf(0f, 0.0005f, 0.5f, 1f).forEach {
            draw = it
            rule.waitForIdle()
            rule.onRoot().captureToImage()
        }
    }

    private companion object {
        const val GLYPH_SP = 32f
        val PhoneLayout = SecretGameLayout(aspect = 2.1f, logoX = 0.5f, logoY = 0.25f, logoWidth = 0.33f)
    }
}
