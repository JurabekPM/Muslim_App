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
    // MT6768/MT6769 devices can ship with 6 GB and still struggle with layered effects.
    return useLightweightGraphics(memory.totalMem, Build.SOC_MODEL, Build.HARDWARE)
}

internal fun useLightweightGraphics(totalMemory: Long, socModel: String, hardware: String): Boolean =
    totalMemory < fourGiB || (totalMemory < sixGiB &&
        (socModel.startsWith("MT6768", ignoreCase = true) ||
            socModel.startsWith("MT6769", ignoreCase = true) ||
            hardware.equals("mt6768", ignoreCase = true)))
