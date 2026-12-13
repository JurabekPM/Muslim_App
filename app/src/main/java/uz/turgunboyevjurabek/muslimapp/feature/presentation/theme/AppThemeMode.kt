package uz.turgunboyevjurabek.muslimapp.feature.presentation.theme

import android.content.Context
import androidx.annotation.StringRes
import uz.turgunboyevjurabek.muslimapp.R

internal const val appearancePreferences = "appearance"
internal const val appearanceModeKey = "theme"

internal enum class AppThemeMode(val key: String, @StringRes override val label: Int) : AppearanceChoice {
    System("system", R.string.theme_system),
    Light("light", R.string.theme_light),
    Dark("dark", R.string.theme_dark);

    companion object {
        fun load(context: Context): AppThemeMode {
            val key = context.getSharedPreferences(appearancePreferences, Context.MODE_PRIVATE)
                .getString(appearanceModeKey, null)
            return entries.firstOrNull { it.key == key } ?: System
        }
    }
}
