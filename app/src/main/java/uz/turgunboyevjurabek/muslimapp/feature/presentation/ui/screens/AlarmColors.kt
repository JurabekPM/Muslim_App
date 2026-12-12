package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.WaveColor

internal val WaveColor.palette: ShomPalette get() = when (this) {
    WaveColor.Sunset -> ShomPalette.Sunset
    WaveColor.Jade -> ShomPalette.Jade
    WaveColor.Amber -> ShomPalette.Amber
    WaveColor.Lilac -> ShomPalette.Lilac
}

/** Derive both glass surfaces from the same stops as the wave and the picker. */
@Immutable
internal class AlarmColors(palette: ShomPalette) {
    val highlight = Color(palette.edge[1])
    val reflection = Color(palette.reflected)
    val halo = Color(palette.halo)
    val glow = Color(palette.lower)
    val shade = Color(palette.lowerB)
    val light = Color(palette.depth[0])
    val mid = Color(palette.depth[1])
    val primary = Color(palette.depth[2])
    val deep = Color(palette.depth[3])
    val base = Color(palette.depth[4])
    val ink = Color(palette.depth.last())

    // Keep the luminous top edge away from the white label and stop icon.
    val glass = Brush.verticalGradient(
        0f to light, .34f to lerp(primary, deep, .35f),
        .78f to lerp(primary, deep, .68f), 1f to mid,
    )
    val rim = Brush.linearGradient(listOf(Color.White, reflection.copy(.54f), highlight.copy(.78f)))
    val action = Brush.linearGradient(listOf(highlight, light, Color(palette.edge.last())))
}

private val glassColors = WaveColor.entries.associateWith { AlarmColors(it.palette) }
internal val WaveColor.colors get() = glassColors.getValue(this)
