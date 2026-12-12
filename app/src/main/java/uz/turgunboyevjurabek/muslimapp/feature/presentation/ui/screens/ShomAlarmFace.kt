package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.MotionEvent
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.viewinterop.AndroidView
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.appLocale

private fun ShomPalette.skyTint() = Brush.verticalGradient(
    0f to Color(ink).copy(alpha = .14f), .4f to Color(depth[3]).copy(alpha = .23f),
    .65f to Color(lower).copy(alpha = .15f), .82f to Color(ink).copy(alpha = .48f),
    .95f to Color(depth.last()).copy(alpha = .93f), 1f to Color(ink),
)

@Composable
private fun motionDisabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

@Composable
internal fun ShomAlarmFace(
    title: String, time: String, region: String, deadline: Long, active: Boolean,
    stop: () -> Unit, finish: () -> Unit,
    palette: ShomPalette = ShomPalette.Sunset, reduced: Boolean = motionDisabled(),
    preview: Boolean = false,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val locale = appLocale()
    val top = if (preview) 0 else WindowInsets.safeDrawing.getTop(density)
    val bottom = if (preview) 0 else WindowInsets.safeDrawing.getBottom(density)
    val action = stringResource(R.string.shom_stop)
    val hint = stringResource(R.string.alarm_swipe_hint)
    val release = stringResource(R.string.alarm_release)
    val onStop by rememberUpdatedState(stop)
    val onFinish by rememberUpdatedState(finish)
    val session = remember(deadline) { ShomSession(deadline) { onStop() } }
    val painter = remember(context, title, time, region, palette, locale, density.fontScale) {
        ShomPainter(context, title, time, region, action, hint, release, palette, locale, density.fontScale)
    }
    val instruction = if (session.armed) release else hint
    SideEffect { if (!active) session.expire() }
    BackHandler(enabled = !preview) { session.confirm() }
    Box(Modifier.fillMaxSize().clipToBounds()) {
        Image(painterResource(R.drawable.shom_sky), null, Modifier.matchParentSize(),
            contentScale = ContentScale.Crop, alignment = BiasAlignment(0f, .35f))
        Spacer(Modifier.matchParentSize().background(remember(palette) { palette.skyTint() }))
        key(session, painter, reduced) {
            AndroidView(modifier = Modifier.matchParentSize(),
                factory = { ShomCanvas(it, session, painter, reduced) { onFinish() } },
                update = {
                    it.safeTop = top
                    it.safeBottom = bottom
                    it.touchDensity = density.density
                    // Back, accessibility and expiry can begin a fade between idle frames.
                    if (session.closing) it.postInvalidateOnAnimation() else it.invalidate()
                })
        }
        Spacer(Modifier.fillMaxWidth().fillMaxHeight(.5f).semantics {
            contentDescription = listOf(title, time, region).filter { it.isNotBlank() }.joinToString(", ")
        })
        Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(.215f).semantics {
            contentDescription = action
            stateDescription = instruction
            role = Role.Button
            if (session.closing) disabled()
            onClick { session.confirm() }
        })
    }
}

// Invalidate only the moving layer. Input, drawing and dismissal share Android uptime.
@SuppressLint("ViewConstructor") // Created by AndroidView with a live alarm session, never inflated from XML.
private class ShomCanvas(
    context: Context, private val session: ShomSession, private val painter: ShomPainter,
    private val reduced: Boolean, private val finish: () -> Unit,
) : View(context) {
    var safeTop = 0
    var safeBottom = 0
    var touchDensity = resources.displayMetrics.density
    private var completed = false

    init {
        isSoundEffectsEnabled = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        session.size = IntSize(w, h)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val handled = session.touch(event, touchDensity, safeBottom) { performClick() }
        if (handled) invalidate()
        return handled
    }

    override fun performClick(): Boolean {
        super.performClick()
        return session.confirm()
    }

    override fun onDraw(canvas: Canvas) {
        if (completed) return
        session.tick(SystemClock.uptimeMillis(), reduced)
        if (session.exit >= 1f) {
            completed = true
            post { if (isAttachedToWindow) finish() }
            return
        }
        painter.draw(canvas, width.toFloat(), height.toFloat(), safeTop, safeBottom, session, reduced)
        if (reduced && !session.closing) postInvalidateDelayed(200) else postInvalidateOnAnimation()
    }
}

/** A single alarm owns the pointer, playback decision and exit, even if its service expires mid-drag. */
internal class ShomSession(val deadline: Long, private val stop: () -> Unit) {
    private val gesture = ShomGesture()
    private var pointerId = MotionEvent.INVALID_POINTER_ID
    private var expired = false
    private val start = SystemClock.uptimeMillis()
    private var exitStart = 0L
    private var reboundStart = 0L
    private var releasePosition = 0f
    private var releaseSpeed = 0f
    private var initialSwell = 0f
    private var reboundHeight = 0f
    private var previous = start
    var size = IntSize.Zero
    var closing by mutableStateOf(false)
        private set
    var armed by mutableStateOf(false)
        private set
    var drag = 0f
        private set
    var focus = 193.5f
        private set
    var seconds = 0f
        private set
    var exit = 0f
        private set
    var remaining = -1L
        private set
    var pressure = 0f
        private set
    var swell = 0f
        private set

    fun expire() {
        expired = true
        if (!gesture.active) confirm()
    }

    fun confirm(): Boolean {
        if (closing) return false
        closing = true
        exitStart = SystemClock.uptimeMillis()
        ripple(26f + 16f * ShomMotion.smooth(drag / 130f))
        gesture.cancel()
        if (!expired && (deadline <= 0 || SystemClock.elapsedRealtime() < deadline)) stop()
        return true
    }

    fun touch(event: MotionEvent, density: Float, bottom: Int, onClick: () -> Unit): Boolean {
        if (closing) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (expired || event.y >= size.height - bottom ||
                    !gesture.begin(event.x, event.y, size.width.toFloat(), size.height.toFloat(), density,
                        event.eventTime, currentDrag = drag)) return false
                pointerId = event.getPointerId(0)
                ripple(14f)
                syncDrag()
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_DOWN -> if (gesture.active) cancelDrag()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_MOVE -> {
                if (!gesture.active) return true
                val index = event.findPointerIndex(pointerId)
                if (index < 0) {
                    cancelDrag()
                    return true
                }
                for (i in 0 until event.historySize) {
                    gesture.move(event.getHistoricalX(index, i), event.getHistoricalY(index, i),
                        event.getHistoricalEventTime(i))
                }
                val x = event.getX(index)
                val y = event.getY(index)
                if (event.actionMasked != MotionEvent.ACTION_MOVE && event.actionIndex == index) {
                    if (Build.VERSION.SDK_INT >= 33 && event.flags and MotionEvent.FLAG_CANCELED != 0) {
                        cancelDrag()
                    } else {
                        val accepted = gesture.release(x, y, event.eventTime)
                        syncDrag()
                        if (accepted) onClick() else cancelDrag()
                    }
                } else {
                    gesture.move(x, y, event.eventTime)
                    syncDrag()
                }
            }
        }
        return true
    }

    private fun syncDrag() {
        drag = gesture.displacement
        focus = gesture.focus
        armed = gesture.armed
    }

    private fun ripple(amplitude: Float) {
        initialSwell = swell
        reboundHeight = amplitude
        reboundStart = SystemClock.uptimeMillis()
    }

    private fun cancelDrag() {
        gesture.cancel()
        armed = false
        releasePosition = drag
        releaseSpeed = gesture.velocity
        // The localized ripple travels with a different period than the entire sheet.
        ripple((releaseSpeed * .023f - drag * .54f).coerceIn(-38f, 38f))
        if (expired) confirm()
    }

    fun tick(frame: Long, reduced: Boolean) {
        val dt = ((frame - previous) / 1000f).coerceIn(0f, .08f)
        previous = frame
        if (deadline > 0) {
            remaining = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            if (remaining == 0L) expire()
        }
        seconds = if (reduced) 0f else (frame - start).coerceAtLeast(0) / 1000f
        pressure = ShomMotion.pressure(pressure, gesture.active, dt)
        val age = (frame - reboundStart) / 1000f
        if (closing) exit = ShomMotion.exitProgress(frame - exitStart, reduced)
        else if (!gesture.active) {
            drag = if (reduced) 0f else AlarmDragMotion.returnDrag(releasePosition, releaseSpeed, age)
        }
        swell = if (reduced) 0f else ShomMotion.swell(reboundHeight, age, initialSwell)
    }
}
