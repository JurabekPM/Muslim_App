package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.ContextThemeWrapper
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.prefersLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrayerPrism
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrayerPrismPainter
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrismSource
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerMotionEnabled
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prismEase
import kotlin.math.roundToInt

/** The compact card owns touch only within its window. The arrival layer is visual only. */
internal class PrayerAlarmOverlay private constructor(context: Context) : SavedStateRegistryOwner {
    override val lifecycle = LifecycleRegistry(this)
    private val state = SavedStateRegistryController.create(this)
    override val savedStateRegistry get() = state.savedStateRegistry
    private val manager = context.getSystemService(WindowManager::class.java)
    private val view = ComposeView(context)
    private val handler = Handler(Looper.getMainLooper())
    private val cardVisible = mutableStateOf(true)
    private val arrivalProgress = mutableFloatStateOf(1f)
    private var intro: View? = null
    private val reveal = Runnable {
        cardVisible.value = true
        view.visibility = View.VISIBLE
    }
    private val endIntro = Runnable { closeIntro() }

    val isShowing get() = view.isAttachedToWindow && (view.isShown || intro != null)

    @RequiresApi(26)
    private fun attach(
        title: String, time: String, region: String, deadline: Long, color: WaveColor,
        animateArrival: Boolean, stop: () -> Unit,
    ) {
        state.performAttach()
        state.performRestore(null)
        lifecycle.currentState = Lifecycle.State.RESUMED
        view.setViewTreeLifecycleOwner(this)
        view.setViewTreeSavedStateRegistryOwner(this)
        val playIntro = animateArrival && view.context.prayerMotionEnabled() &&
            deadline - SystemClock.elapsedRealtime() > PrayerPrism.Arrival.durationMillis && attachIntro(color)
        cardVisible.value = !playIntro
        if (playIntro) view.visibility = View.INVISIBLE
        view.setContent {
            MuslimAppTheme(darkTheme = true) {
                Box(Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                    AnimatedVisibility(
                        visible = cardVisible.value,
                        enter = fadeIn(tween(360), initialAlpha = .72f) +
                            slideInVertically(spring(dampingRatio = .82f, stiffness = 170f)) { -it / 6 } +
                            scaleIn(spring(dampingRatio = .71f, stiffness = 155f), initialScale = .90f,
                                transformOrigin = TransformOrigin(.5f, 0f)),
                    ) {
                        Box(Modifier.padding(start = 7.dp, end = 7.dp, top = 8.dp, bottom = 32.dp)) {
                            AlarmCard(title, time, region, deadline, color, if (playIntro) arrivalProgress else null, stop)
                        }
                    }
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
        if (playIntro) {
            // The compact card arrives during the wave, with its own touchable bounds.
            handler.postDelayed(reveal, 160L)
            handler.postDelayed(endIntro, PrayerPrism.Arrival.durationMillis.toLong())
        }
    }

    @RequiresApi(26)
    private fun attachIntro(color: WaveColor): Boolean {
        arrivalProgress.floatValue = 0f
        val layer = ArrivalPrismView(view.context, color) {
            arrivalProgress.floatValue = it
            updateBackdropBlur(it)
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT,
        ).apply {
            // Below Android's default touch-obscuring threshold for an untrusted overlay.
            alpha = .75f
            if (Build.VERSION.SDK_INT >= 31 && manager.isCrossWindowBlurEnabled &&
                !view.context.prefersLightweightRendering()) {
                flags = flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
            }
            setTitle("Muslim App • Prayer arrival")
        }
        return try {
            manager.addView(layer, params)
            intro = layer
            foregroundArrival.value = arrivalProgress
            true
        } catch (_: WindowManager.BadTokenException) {
            false
        } catch (_: WindowManager.InvalidDisplayException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun updateBackdropBlur(phase: Float) {
        if (Build.VERSION.SDK_INT < 31) return
        val layer = intro ?: return
        val params = layer.layoutParams as? WindowManager.LayoutParams ?: return
        if (params.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND == 0) return
        val envelope = prismEase((phase - .10f) / .27f) * (1f - prismEase((phase - .48f) / .45f))
        val radius = (7f * layer.resources.displayMetrics.density * envelope).roundToInt()
        if (params.blurBehindRadius == radius) return
        params.setBlurBehindRadius(radius)
        // Window layout changes run after this draw, and only when the whole-pixel radius changes.
        layer.post {
            if (intro === layer && layer.isAttachedToWindow) {
                try {
                    manager.updateViewLayout(layer, params)
                } catch (_: IllegalArgumentException) {
                    // The underlying overlay window may have just been detached by Android.
                }
            }
        }
    }

    fun close() {
        handler.removeCallbacks(reveal)
        handler.removeCallbacks(endIntro)
        closeIntro()
        remove(view)
        view.disposeComposition()
        lifecycle.currentState = Lifecycle.State.DESTROYED
    }

    private fun closeIntro() {
        intro?.let(::remove)
        intro = null
        arrivalProgress.floatValue = 1f
        if (foregroundArrival.value === arrivalProgress) foregroundArrival.value = null
    }

    private fun remove(layer: View) {
        if (layer.parent != null) {
            try {
                manager.removeViewImmediate(layer)
            } catch (_: IllegalArgumentException) {
                // Permission or the display was removed while the alarm was active.
            }
        }
    }

    companion object {
        private val foregroundArrival = mutableStateOf<State<Float>?>(null)
        val foregroundWave: State<State<Float>?> = foregroundArrival

        fun show(
            context: Context, title: String, time: String, region: String, deadline: Long,
            color: WaveColor, animateArrival: Boolean, stop: () -> Unit,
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
                window.attach(title, time, region, deadline, color, animateArrival, stop)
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

@SuppressLint("ViewConstructor") // Created for the selected signal color, never inflated from XML.
private class ArrivalPrismView(context: Context, color: WaveColor, private val onProgress: (Float) -> Unit) : View(context) {
    private val startedAt = SystemClock.uptimeMillis()
    private val painter = PrayerPrismPainter(
        PrayerPrism.Arrival, color.colors.highlight.toArgb(), context.prefersLightweightRendering(),
    )
    private var source = PrismSource()

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val density = resources.displayMetrics.density
        val cardWidth = (minOf(w.toFloat(), 520f * density) - 14f * density).coerceAtLeast(1f)
        val topInset = ViewCompat.getRootWindowInsets(this)?.getInsets(WindowInsetsCompat.Type.statusBars())?.top ?: 0
        val position = IntArray(2).also(::getLocationOnScreen)
        val top = (topInset - position[1]).coerceAtLeast(0) + 8f * density
        source = PrismSource(Rect((w - cardWidth) / 2f, top, (w + cardWidth) / 2f, top + 98f * density))
    }

    override fun onDraw(canvas: Canvas) {
        val progress = ((SystemClock.uptimeMillis() - startedAt).toFloat() /
            PrayerPrism.Arrival.durationMillis).coerceIn(0f, 1f)
        onProgress(progress)
        painter.draw(canvas, width.toFloat(), height.toFloat(), progress, source)
        if (progress < 1f) postInvalidateOnAnimation()
    }
}
