package uz.turgunboyevjurabek.muslimapp.feature.presentation.theme

import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)

private val weights = listOf(100, 200, 300, 400, 500, 600, 700, 800, 900)
private val signalDigits = FontFamily(Font(uz.turgunboyevjurabek.muslimapp.R.font.alarm_digits, FontWeight(610)))

private fun AppFont.family(): FontFamily? = when {
    resource == 0 -> null
    Build.VERSION.SDK_INT < 26 -> FontFamily(Font(resource))
    else -> FontFamily(weights.map { value ->
        Font(
            resource,
            weight = FontWeight(value),
            variationSettings = FontVariation.Settings(FontVariation.weight(value)),
        )
    })
}

internal fun appearanceTypography(font: AppFont, weight: AppFontWeight): Typography {
    if (font == AppFont.Original && weight == AppFontWeight.Automatic) return Typography
    val family = font.family()
    fun TextStyle.styled(emphasis: Int = 0) = copy(
        fontFamily = family ?: fontFamily,
        fontWeight = weight.textWeight(fontWeight ?: FontWeight.Normal, emphasis),
    )
    with(Typography) {
        return copy(
            displayLarge = displayLarge.styled(140), displayMedium = displayMedium.styled(140),
            displaySmall = displaySmall.styled(140), headlineLarge = headlineLarge.styled(120),
            headlineMedium = headlineMedium.styled(120), headlineSmall = headlineSmall.styled(120),
            titleLarge = titleLarge.styled(100), titleMedium = titleMedium.styled(100), titleSmall = titleSmall.styled(100),
            bodyLarge = bodyLarge.styled(), bodyMedium = bodyMedium.styled(), bodySmall = bodySmall.styled(),
            labelLarge = labelLarge.styled(30), labelMedium = labelMedium.styled(30), labelSmall = labelSmall.styled(30),
        )
    }
}

internal fun AppAppearance.prayerClockStyle(base: TextStyle): TextStyle =
    if (font == AppFont.Signal && weight == AppFontWeight.Automatic) {
        base.copy(fontFamily = signalDigits, fontWeight = FontWeight(610), fontFeatureSettings = "pnum")
    } else {
        base.copy(fontWeight = weight.textWeight(FontWeight.Bold, 140))
    }

@Composable
internal fun appearanceFontWeight(original: FontWeight, emphasis: Int = 0): FontWeight =
    LocalAppAppearance.current.weight.textWeight(original, emphasis)
