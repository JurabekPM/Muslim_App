package uz.turgunboyevjurabek.muslimapp

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppPalette
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.appearanceColorScheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.countdownFill

class AppearanceContrastTest {
    @Test fun paletteTextAndActionsKeepReadableContrastInBothModes() {
        for (palette in AppPalette.entries) {
            for (dark in listOf(false, true)) {
                val colors = appearanceColorScheme(palette, dark)
                val (fill, end) = colors.countdownFill()
                val pairs = mapOf(
                    "text" to (colors.onBackground to colors.background),
                    "secondary text" to (colors.onSurfaceVariant to colors.surfaceContainerLow),
                    "action" to (colors.onPrimary to colors.primary),
                    "selected option" to (colors.onSecondaryContainer to colors.secondaryContainer),
                    "countdown fill" to (colors.onSurface to fill),
                    "countdown edge" to (colors.onSurface to end),
                )
                for ((label, pair) in pairs) {
                    val ratio = contrast(pair.first, pair.second)
                    assertTrue("$palette dark=$dark $label contrast is $ratio", ratio >= 4.5f)
                }
            }
        }
    }

    private fun contrast(first: Color, second: Color): Float {
        val a = first.luminance()
        val b = second.luminance()
        return (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
    }
}
