package uz.turgunboyevjurabek.muslimapp.feature.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

internal data class AppearanceColors(
    val page: Color,
    val panel: Color,
    val soft: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val highlight: Color,
    val onHighlight: Color,
    val artworkShade: Color,
    val artworkTime: Color,
) {
    fun applyTo(base: ColorScheme): ColorScheme = base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = highlight,
        onPrimaryContainer = onHighlight,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = highlight,
        onSecondaryContainer = onHighlight,
        tertiary = accent,
        onTertiary = onAccent,
        tertiaryContainer = highlight,
        onTertiaryContainer = onHighlight,
        background = page,
        onBackground = ink,
        surface = page,
        onSurface = ink,
        onSurfaceVariant = muted,
        surfaceVariant = soft,
        surfaceTint = accent,
        surfaceBright = lerp(panel, Color.White, 0.06f),
        surfaceDim = lerp(page, soft, 0.38f),
        surfaceContainerLowest = page,
        surfaceContainerLow = panel,
        surfaceContainer = lerp(panel, soft, 0.35f),
        surfaceContainerHigh = lerp(panel, soft, 0.68f),
        surfaceContainerHighest = soft,
        inverseSurface = ink,
        inverseOnSurface = page,
        inversePrimary = highlight,
        outline = muted,
        outlineVariant = lerp(soft, muted, 0.30f),
    )
}

private fun colors(
    page: Long, panel: Long, soft: Long, ink: Long, muted: Long, accent: Long, onAccent: Long,
    highlight: Long, onHighlight: Long, artworkShade: Long, artworkTime: Long,
) = AppearanceColors(
    Color(page), Color(panel), Color(soft), Color(ink), Color(muted), Color(accent), Color(onAccent),
    Color(highlight), Color(onHighlight), Color(artworkShade), Color(artworkTime),
)

private val appearancePalettes = mapOf(
    AppPalette.Pearl to (
        colors(0xFFF5F3F8, 0xFFFCFAFF, 0xFFEDE8F3, 0xFF2F2939, 0xFF60576C, 0xFF655482, 0xFFFFFAFF,
            0xFFE9E0F3, 0xFF48365C, 0xFF3B344F, 0xFFEFE3FB) to
        colors(0xFF211D2B, 0xFF30293E, 0xFF3D354D, 0xFFF7EFFC, 0xFFCFC3DD, 0xFFDAC7ED, 0xFF30243B,
            0xFF4C3D61, 0xFFF4E8FF, 0xFF3B344F, 0xFFEFE3FB)),
    AppPalette.Slate to (
        colors(0xFFEAF1F8, 0xFFF5FAFF, 0xFFDCE9F5, 0xFF1D324B, 0xFF405A76, 0xFF2B5484, 0xFFF5FBFF,
            0xFFD4E5F6, 0xFF1C426A, 0xFF162C4A, 0xFFBCE6FF) to
        colors(0xFF142335, 0xFF1F364D, 0xFF2A435E, 0xFFF2F8FF, 0xFFB8CDE4, 0xFFB4D7FF, 0xFF162C44,
            0xFF304B6C, 0xFFE8F4FF, 0xFF162C4A, 0xFFBCE6FF)),
    AppPalette.Sunset to (
        colors(0xFFFCF0F2, 0xFFFFF8FA, 0xFFF7E3EA, 0xFF472634, 0xFF784B61, 0xFFA03153, 0xFFFFF5F9,
            0xFFF7D6E0, 0xFF702843, 0xFF4B2035, 0xFFFFD5DD) to
        colors(0xFF321D2A, 0xFF452636, 0xFF5A3044, 0xFFFFF1F6, 0xFFE2BDCE, 0xFFFFB6CC, 0xFF4D2035,
            0xFF61354A, 0xFFFFE4EE, 0xFF4B2035, 0xFFFFD5DD)),
    AppPalette.Emerald to (
        colors(0xFFEAF4ED, 0xFFF5FCF7, 0xFFDCEEE2, 0xFF173B30, 0xFF3E6455, 0xFF24664B, 0xFFF5FFF9,
            0xFFCEE8D8, 0xFF1D533D, 0xFF153E35, 0xFFC9F0D7) to
        colors(0xFF142B25, 0xFF203A31, 0xFF2B493B, 0xFFE9F8EE, 0xFFBFD7C8, 0xFFA9DDBF, 0xFF18352A,
            0xFF335344, 0xFFE0F8E7, 0xFF153E35, 0xFFC9F0D7)),
    AppPalette.Honey to (
        colors(0xFFFBF1E3, 0xFFFFF8ED, 0xFFF6E6D0, 0xFF462E1F, 0xFF76553B, 0xFF8B481F, 0xFFFFF8ED,
            0xFFF6DDBA, 0xFF633519, 0xFF4D2B21, 0xFFFFE0B4) to
        colors(0xFF2E211A, 0xFF3E2D23, 0xFF523A2A, 0xFFFFF0DF, 0xFFE1C6AA, 0xFFF4BC82, 0xFF3B2616,
            0xFF63452E, 0xFFFFE8CE, 0xFF4D2B21, 0xFFFFE0B4)),
)

internal fun AppPalette.colors(dark: Boolean): AppearanceColors? =
    appearancePalettes[this]?.let { if (dark) it.second else it.first }

@Composable
internal fun appearanceArtworkColors(): Pair<Color, Color>? =
    LocalAppAppearance.current.palette.colors(MaterialTheme.colorScheme.background.luminance() < 0.3f)
        ?.let { it.artworkShade to it.artworkTime }
