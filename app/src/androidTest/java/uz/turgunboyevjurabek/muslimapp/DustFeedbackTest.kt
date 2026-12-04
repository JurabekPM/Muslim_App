package uz.turgunboyevjurabek.muslimapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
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

class DustFeedbackTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun particlesEndAndRapidTapsDoNotStartOverlappingBursts() {
        val enabled = mutableStateOf(true)
        var feedback: DustFeedback? = null
        compose.setContent {
            MuslimAppTheme(darkTheme = false) {
                CompositionLocalProvider(LocalLightweightRendering provides !enabled.value) {
                    val effect = rememberDustFeedback()
                    SideEffect { feedback = effect }
                    Box(Modifier.size(112.dp).testTag("dust-stage").drawDust(effect)) {
                        Box(Modifier.size(112.dp).background(Color.White))
                    }
                }
            }
        }
        val stage = compose.onNodeWithTag("dust-stage")
        fun coloredPixels(): Int {
            val pixels = stage.captureToImage().toPixelMap()
            val white = Color.White.toArgb()
            return (0 until pixels.height).sumOf { y ->
                (0 until pixels.width).count { x -> pixels[x, y].toArgb() != white }
            }
        }

        compose.mainClock.autoAdvance = false
        assertEquals(0, coloredPixels())
        compose.runOnIdle {
            val effect = checkNotNull(feedback)
            assertTrue(effect.play(DustMotion.Tap))
            assertFalse(effect.play(DustMotion.Tap))
        }
        compose.mainClock.advanceTimeBy(64)
        assertTrue("The active effect draws particles", coloredPixels() > 0)
        compose.mainClock.advanceTimeBy(400)
        assertEquals(0, coloredPixels())
        compose.runOnIdle { enabled.value = false }
        compose.mainClock.advanceTimeBy(32)
        compose.runOnIdle { assertNull(feedback) }
        assertEquals(0, coloredPixels())
    }
}
