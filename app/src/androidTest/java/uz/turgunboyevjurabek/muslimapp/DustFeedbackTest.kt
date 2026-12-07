package uz.turgunboyevjurabek.muslimapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustFeedback
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustMotion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.drawDust
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberDustFeedback
import kotlin.math.abs

class DustFeedbackTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun particlesEndAndRapidTapsDoNotStartOverlappingBursts() {
        val enabled = mutableStateOf(true)
        val darkTheme = mutableStateOf(false)
        var feedback: DustFeedback? = null
        compose.setContent {
            MuslimAppTheme(darkTheme = darkTheme.value) {
                CompositionLocalProvider(LocalLightweightRendering provides !enabled.value) {
                    val effect = rememberDustFeedback()
                    SideEffect { feedback = effect }
                    Box(
                        Modifier.size(164.dp).testTag("dust-stage").background(background(darkTheme.value)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(112.dp).drawDust(effect))
                    }
                }
            }
        }
        val stage = compose.onNodeWithTag("dust-stage")
        fun contrastingPixels(dark: Boolean): Float {
            val pixels = stage.captureToImage().toPixelMap()
            val background = background(dark)
            val count = (0 until pixels.height).sumOf { y ->
                (0 until pixels.width).count { x ->
                    val pixel = pixels[x, y]
                    abs(pixel.red - background.red) + abs(pixel.green - background.green) +
                        abs(pixel.blue - background.blue) > 0.25f
                }
            }
            return count.toFloat() / (pixels.width * pixels.height)
        }

        compose.mainClock.autoAdvance = false
        assertEquals(0f, contrastingPixels(dark = false), 0f)
        compose.runOnIdle {
            val effect = checkNotNull(feedback)
            assertTrue(effect.play(DustMotion.Tap))
            assertFalse(effect.play(DustMotion.Tap))
        }
        compose.mainClock.advanceTimeBy(64)
        assertTrue("A tap should have a clearly visible highlight", contrastingPixels(dark = false) > 0.002f)
        compose.mainClock.advanceTimeBy(112)
        assertTrue("Particles should still be visible after 150 ms", contrastingPixels(dark = false) > 0f)
        compose.mainClock.advanceTimeBy(400)
        assertEquals(0f, contrastingPixels(dark = false), 0f)

        for (dark in listOf(false, true)) {
            compose.runOnIdle { darkTheme.value = dark }
            compose.mainClock.advanceTimeBy(32)
            compose.runOnIdle { assertTrue(checkNotNull(feedback).play(DustMotion.Ring)) }
            compose.mainClock.advanceTimeBy(112)
            assertTrue("The confirmation ring should have contrast, dark=$dark", contrastingPixels(dark) > 0.004f)
            compose.mainClock.advanceTimeBy(440)
            assertEquals(0f, contrastingPixels(dark), 0f)
        }

        compose.runOnIdle { enabled.value = false }
        compose.mainClock.advanceTimeBy(32)
        compose.runOnIdle { assertNull(feedback) }
        assertEquals(0f, contrastingPixels(dark = true), 0f)
    }

    private fun background(dark: Boolean): Color = if (dark) Color(0xFF172536) else Color(0xFFFFFBF3)
}
