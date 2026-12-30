package uz.turgunboyevjurabek.muslimapp.feature.presentation.theme

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalLightweightRendering = staticCompositionLocalOf { false }

private const val fourGiB = 4L * 1024 * 1024 * 1024
private const val sixGiB = 6L * 1024 * 1024 * 1024

internal fun Context.prefersLightweightRendering(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    val activityManager = getSystemService(ActivityManager::class.java) ?: return true
    if (activityManager.isLowRamDevice) return true
    val memory = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
    // Physical memory reported by Android excludes hardware reservations.
    return memory.totalMem < fourGiB
}

internal fun Context.prefersLightweightTasbex(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    val activityManager = getSystemService(ActivityManager::class.java) ?: return true
    val memory = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
    return useLightweightTasbex(memory.totalMem, Build.SOC_MODEL, Build.HARDWARE)
}

// Limit the extra profile to Tasbex, where the repeated layered effects caused the measured stalls.
internal fun useLightweightTasbex(totalMemory: Long, socModel: String, hardware: String): Boolean =
    totalMemory < sixGiB &&
        (socModel.startsWith("MT6768", ignoreCase = true) ||
            socModel.startsWith("MT6769", ignoreCase = true) ||
            hardware.equals("mt6768", ignoreCase = true))
