package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.content.Context
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.provider.Settings
import android.view.ContextThemeWrapper
import android.view.Display
import android.view.Gravity
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.WaveColor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme

/** One non-focusable window per ring. The foreground app keeps its input and navigation. */
internal class PrayerAlarmOverlay private constructor(context: Context) : SavedStateRegistryOwner {
    override val lifecycle = LifecycleRegistry(this)
    private val state = SavedStateRegistryController.create(this)
    override val savedStateRegistry get() = state.savedStateRegistry
    private val manager = context.getSystemService(WindowManager::class.java)
    private val view = ComposeView(context)

    val isShowing get() = view.isAttachedToWindow && view.isShown

    @RequiresApi(26)
    private fun attach(title: String, time: String, region: String, deadline: Long, color: WaveColor, stop: () -> Unit) {
        state.performAttach()
        state.performRestore(null)
        lifecycle.currentState = Lifecycle.State.RESUMED
        view.setViewTreeLifecycleOwner(this)
        view.setViewTreeSavedStateRegistryOwner(this)
        view.setContent {
            MuslimAppTheme(darkTheme = true) {
                Box(
                    Modifier.widthIn(max = 520.dp).fillMaxWidth()
                        .padding(start = 7.dp, end = 7.dp, top = 8.dp, bottom = 32.dp)
                ) {
                    AlarmCard(title, time, region, deadline, color, stop)
                }
            }
        }
        // Give Compose the display width even when the service's window has no activity decor.
        // A tablet uses a centered wrap-content window so touches beside the card pass through.
        val width = if (view.resources.configuration.screenWidthDp <= 520)
            WindowManager.LayoutParams.MATCH_PARENT else WindowManager.LayoutParams.WRAP_CONTENT
        val params = WindowManager.LayoutParams(
            width,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            setTitle("Muslim App • Prayer alarm")
        }
        manager.addView(view, params)
    }

    fun close() {
        if (view.parent != null) {
            try {
                manager.removeViewImmediate(view)
            } catch (_: IllegalArgumentException) {
                // Permission or the display was removed while the alarm was active.
            }
        }
        view.disposeComposition()
        lifecycle.currentState = Lifecycle.State.DESTROYED
    }

    companion object {
        fun show(
            context: Context, title: String, time: String, region: String, deadline: Long,
            color: WaveColor, stop: () -> Unit,
        ): PrayerAlarmOverlay? {
            if (Build.VERSION.SDK_INT < 26 || !Settings.canDrawOverlays(context)) return null
            val display = context.getSystemService(DisplayManager::class.java)
                .getDisplay(Display.DEFAULT_DISPLAY) ?: return null
            var window: PrayerAlarmOverlay? = null
            try {
                val displayContext = context.createDisplayContext(display)
                val host = if (Build.VERSION.SDK_INT >= 30) {
                    displayContext.createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
                } else displayContext
                val local = ContextThemeWrapper(host, R.style.Theme_MuslimApp).apply {
                    applyOverrideConfiguration(Configuration().apply { setLocale(AppLanguage.load(context).locale) })
                }
                window = PrayerAlarmOverlay(local)
                window.attach(title, time, region, deadline, color, stop)
                return window
            } catch (_: WindowManager.BadTokenException) {
                // An overlay grant can disappear between canDrawOverlays and addView.
            } catch (_: WindowManager.InvalidDisplayException) {
                // Keep the system notification as the fallback on display changes.
            } catch (_: SecurityException) {
                // Window policy denied the overlay.
            }
            window?.close()
            return null
        }
    }
}
