package uz.turgunboyevjurabek.muslimapp.feature.presentation.theme

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalLightweightRendering = staticCompositionLocalOf { false }

private const val fourGiB = 4L * 1024 * 1024 * 1024

internal fun Context.prefersLightweightRendering(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    val activityManager = getSystemService(ActivityManager::class.java) ?: return true
    if (activityManager.isLowRamDevice) return true
    val memory = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
    // Physical memory reported by Android excludes hardware reservations.
    return memory.totalMem < fourGiB
}
