package uz.turgunboyevjurabek.muslimapp.feature.presentation.theme

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.annotation.StringRes
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import uz.turgunboyevjurabek.muslimapp.R
import androidx.core.content.edit

internal interface AppearanceChoice {
    @get:StringRes val label: Int
}

internal enum class AppPalette(@StringRes override val label: Int) : AppearanceChoice {
    Classic(R.string.appearance_classic), Pearl(R.string.appearance_pearl),
    Slate(R.string.appearance_slate), Sunset(R.string.appearance_sunset),
    Emerald(R.string.appearance_emerald), Honey(R.string.appearance_honey),
}

internal enum class HomeStyle(@StringRes override val label: Int) : AppearanceChoice {
    Card(R.string.appearance_card), Panorama(R.string.appearance_panorama),
}

internal enum class HomePanorama(
    @StringRes override val label: Int,
    @DrawableRes val image: Int,
    @DrawableRes val thumbnail: Int,
) : AppearanceChoice {
    Dawn(R.string.appearance_dawn, R.drawable.appearance_panorama_dawn, R.drawable.appearance_panorama_dawn_thumb),
    Courtyard(R.string.appearance_courtyard, R.drawable.appearance_panorama_courtyard, R.drawable.appearance_panorama_courtyard_thumb),
    Night(R.string.appearance_night, R.drawable.appearance_panorama_night, R.drawable.appearance_panorama_night_thumb),
}

internal enum class PrayerAlignment(@StringRes override val label: Int, val horizontal: Alignment.Horizontal) : AppearanceChoice {
    Start(R.string.appearance_left, Alignment.Start), Center(R.string.appearance_center, Alignment.CenterHorizontally),
    End(R.string.appearance_right, Alignment.End),
}

internal enum class HomeScheduleStyle(@StringRes override val label: Int) : AppearanceChoice {
    Open(R.string.appearance_open), SoftCard(R.string.appearance_soft_card),
}

internal enum class AppFont(@StringRes override val label: Int, @FontRes val resource: Int = 0) : AppearanceChoice {
    Original(R.string.appearance_original_font),
    Signal(R.string.appearance_alarm_font, R.font.appearance_nunito),
    Nunito(R.string.appearance_font_nunito, R.font.appearance_nunito),
    DmSans(R.string.appearance_font_dm_sans, R.font.appearance_dm_sans),
    Outfit(R.string.appearance_font_outfit, R.font.appearance_outfit),
    Rubik(R.string.appearance_font_rubik, R.font.appearance_rubik),
    Inter(R.string.appearance_font_inter, R.font.appearance_inter),
    NotoSerif(R.string.appearance_font_noto_serif, R.font.appearance_noto_serif),
}

internal enum class AppFontWeight(@StringRes override val label: Int, private val value: Int?) : AppearanceChoice {
    Automatic(R.string.appearance_auto_weight, null),
    Light(R.string.appearance_light_weight, 300),
    Regular(R.string.appearance_regular_weight, 400),
    Medium(R.string.appearance_medium_weight, 500),
    Semibold(R.string.appearance_semibold_weight, 600),
    Bold(R.string.appearance_bold_weight, 700),
    ExtraBold(R.string.appearance_extra_bold_weight, 800),
    Black(R.string.appearance_black_weight, 900);

    fun textWeight(original: FontWeight, emphasis: Int = 0): FontWeight =
        value?.let { FontWeight((it + emphasis).coerceAtMost(900)) } ?: original
}

internal data class AppAppearance(
    val mode: AppThemeMode = AppThemeMode.System,
    val palette: AppPalette = AppPalette.Classic,
    val home: HomeStyle = HomeStyle.Card,
    val panorama: HomePanorama = HomePanorama.Dawn,
    val alignment: PrayerAlignment = PrayerAlignment.Start,
    // Null preserves the original rule: tablets have a timetable card and phones have an open list.
    val schedule: HomeScheduleStyle? = null,
    val font: AppFont = AppFont.Original,
    val weight: AppFontWeight = AppFontWeight.Automatic,
) {
    fun scheduleStyle(tablet: Boolean): HomeScheduleStyle =
        schedule ?: if (tablet) HomeScheduleStyle.SoftCard else HomeScheduleStyle.Open

    fun save(context: Context) {
        context.getSharedPreferences(appearancePreferences, Context.MODE_PRIVATE).edit {
            putString(appearanceModeKey, mode.key)
            putString("palette", palette.name)
            putString("home", home.name)
            putString("panorama", panorama.name)
            putString("prayer_alignment", alignment.name)
            putString("home_schedule", schedule?.name)
            putString("font", font.name)
            putString("font_weight", weight.name)
        }
    }

    companion object {
        fun load(context: Context): AppAppearance {
            val prefs = context.getSharedPreferences(appearancePreferences, Context.MODE_PRIVATE)
            return AppAppearance(
                mode = AppThemeMode.load(context),
                palette = appearanceChoice(prefs.getString("palette", null), AppPalette.Classic),
                home = appearanceChoice(prefs.getString("home", null), HomeStyle.Card),
                panorama = appearanceChoice(prefs.getString("panorama", null), HomePanorama.Dawn),
                alignment = appearanceChoice(prefs.getString("prayer_alignment", null), PrayerAlignment.Start),
                schedule = HomeScheduleStyle.entries.firstOrNull { it.name == prefs.getString("home_schedule", null) },
                font = appearanceChoice(prefs.getString("font", null), AppFont.Original),
                weight = appearanceChoice(prefs.getString("font_weight", null), AppFontWeight.Automatic),
            )
        }
    }
}

private inline fun <reified T : Enum<T>> appearanceChoice(stored: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == stored } ?: default

internal val LocalAppAppearance = staticCompositionLocalOf { AppAppearance() }
