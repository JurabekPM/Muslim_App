package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin

/** Input stays in screen pixels. Only the drawing coordinates use the 387 × 786 reference. */
internal class ShomGesture {
    var active = false
        private set
    var drag = 0f
        private set
    var focus = 193.5f
        private set
    val armed get() = active && drag >= 70f

    private var startX = 0f
    private var startY = 0f
    private var screenWidth = 0f
    private var screenHeight = 0f
    private var tapSlopPx = 0f
    private var moved = false

    fun begin(x: Float, y: Float, width: Float, height: Float, density: Float): Boolean {
        if (active || width <= 0f || height <= 0f || density <= 0f) return false
        if (x !in 0f..width || y !in (height * .785f)..height) return false
        startX = x
        startY = y
        screenWidth = width
        screenHeight = height
        tapSlopPx = 8f * density
        active = true
        moved = false
        move(x, y)
        return true
    }

    fun move(x: Float, y: Float) {
        if (!active) return
        if (!x.isFinite() || !y.isFinite()) return cancel()
        val up = startY - y
        // Returning to the original position disarms a swipe but cannot turn it into a tap.
        moved = moved || hypot(x - startX, up) > tapSlopPx
        drag = (up * 786f / screenHeight).coerceAtLeast(0f)
        focus = (x / screenWidth).coerceIn(0f, 1f) * 387f
    }

    fun release(x: Float, y: Float): Boolean {
        move(x, y)
        val confirmed = active && (!moved || armed)
        active = false
        return confirmed
    }

    fun cancel() {
        // Preserve the last position for the return animation.
        active = false
    }
}

/** The frame clock supplies seconds for decay and milliseconds for the dismissal timeline. */
internal object ShomMotion {
    fun smooth(x: Float): Float {
        val p = x.coerceIn(0f, 1f)
        return p * p * (3f - 2f * p)
    }

    fun headerAlpha(drag: Float, exit: Float) =
        (1f - smooth((drag - 272f) / 105f)) * (1f - smooth(exit * 1.86f))

    fun timerAlpha(drag: Float, exit: Float) =
        (1f - smooth(drag / 62f)) * (1f - smooth(exit * 3f))

    fun panelAlpha(exit: Float, reduced: Boolean) =
        1f - smooth(if (reduced) exit else (exit - .50f) / .43f)

    fun exitProgress(elapsedMs: Long, reduced: Boolean) =
        (elapsedMs / (if (reduced) 150f else 750f)).coerceIn(0f, 1f)

    fun exitShift(exit: Float, reduced: Boolean) =
        if (reduced) 0f else smooth(exit) * (786f + 245f)

    fun returnDrag(drag: Float, dt: Float) = drag * exp(-14f * dt.coerceAtLeast(0f))

    fun pressure(current: Float, active: Boolean, dt: Float): Float {
        val target = if (active) 1f else 0f
        return target + (current - target) * exp(-20f * dt.coerceAtLeast(0f))
    }

    fun swell(height: Float, since: Float) =
        if (since < 0f || since >= 1.5f) 0f else height * exp(-5f * since) * sin(19f * since)
}
