package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin

/** Input stays in screen pixels. Only the drawing coordinates use the 387 × 786 reference. */
internal class ShomGesture {
    private val motion = AlarmDragVelocity()
    var active = false
        private set
    private var origin = 0f
    private var travel = 0f
    val displacement get() = AlarmDragMotion.follow(origin, travel)
    val drag get() = travel.coerceAtLeast(0f)
    val velocity get() = -motion.velocity
    var focus = 193.5f
        private set
    val armed get() = active && drag >= AlarmConfirmationDistance && !motion.flungDown

    private var startX = 0f
    private var startY = 0f
    private var screenWidth = 0f
    private var screenHeight = 0f
    private var tapSlopPx = 0f
    private var moved = false

    fun begin(
        x: Float, y: Float, width: Float, height: Float, density: Float, timeMs: Long = 0L,
        currentDrag: Float = 0f,
    ): Boolean {
        if (active || width <= 0f || height <= 0f || density <= 0f) return false
        if (x !in 0f..width || y !in (height * .785f)..height) return false
        startX = x
        startY = y
        origin = currentDrag
        screenWidth = width
        screenHeight = height
        tapSlopPx = 8f * density
        active = true
        moved = false
        motion.reset(y * 786f / screenHeight, timeMs)
        move(x, y, timeMs)
        return true
    }

    fun move(x: Float, y: Float, timeMs: Long = 0L) {
        if (!active) return
        if (!x.isFinite() || !y.isFinite()) return cancel()
        val up = startY - y
        // Returning to the original position disarms a swipe but cannot turn it into a tap.
        moved = moved || hypot(x - startX, up) > tapSlopPx
        motion.sample(y * 786f / screenHeight, timeMs)
        travel = up * 786f / screenHeight
        focus = (x / screenWidth).coerceIn(0f, 1f) * 387f
    }

    fun release(x: Float, y: Float, timeMs: Long = 0L): Boolean {
        move(x, y, timeMs)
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

    fun pressure(current: Float, active: Boolean, dt: Float): Float {
        val target = if (active) 1f else 0f
        return target + (current - target) * exp(-20f * dt.coerceAtLeast(0f))
    }

    fun swell(height: Float, since: Float, initial: Float = 0f): Float {
        if (since < 0f || since >= 1.5f) return 0f
        return exp(-4.5f * since) * (height * sin(20f * since) + initial * cos(20f * since))
    }
}
