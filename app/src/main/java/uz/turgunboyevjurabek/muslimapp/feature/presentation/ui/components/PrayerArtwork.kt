package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import uz.turgunboyevjurabek.muslimapp.R
import java.util.Locale

internal enum class PrayerArtwork(@param:DrawableRes val image: Int, val alignment: BiasAlignment) {
    Dawn(R.drawable.img_1, BiasAlignment(0f, 0.68f)),
    Sunrise(R.drawable.img_2, BiasAlignment(0f, 0.32f)),
    Noon(R.drawable.img_4, BiasAlignment(0f, 0.75f)),
    Afternoon(R.drawable.prayer_asr, BiasAlignment(0f, 0f)),
    Sunset(R.drawable.img_3, BiasAlignment(0f, 0.55f)),
    Night(R.drawable.img_5, BiasAlignment(0f, -0.12f)),
}

internal fun prayerArtworkFor(prayer: String?): PrayerArtwork = when (prayer?.trim()?.lowercase(Locale.ROOT)) {
    "bomdod" -> PrayerArtwork.Dawn
    "quyosh" -> PrayerArtwork.Sunrise
    "peshin" -> PrayerArtwork.Noon
    "asr" -> PrayerArtwork.Afternoon
    "shom" -> PrayerArtwork.Sunset
    "xufton", "hufton" -> PrayerArtwork.Night
    else -> PrayerArtwork.Night
}

@Composable
internal fun PrayerArtworkImage(prayer: String?, modifier: Modifier = Modifier, mirrored: Boolean = false) {
    Crossfade(
        prayerArtworkFor(prayer),
        modifier.graphicsLayer { scaleX = if (mirrored) -1f else 1f },
        animationSpec = tween(420),
        label = "Prayer artwork",
    ) { artwork ->
        Image(
            painter = painterResource(artwork.image),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().testTag("prayer-artwork-${artwork.name}"),
            contentScale = ContentScale.Crop,
            alignment = artwork.alignment,
        )
    }
}
