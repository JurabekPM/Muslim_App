package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

internal object AlarmDragMotion {
    // Sample a damped spring at absolute elapsed time, preserving the direction of the throw.
    // A cancelled full-screen stretch should not rebound by hundreds of design units.
    fun returnDrag(position: Float, velocity: Float, since: Float): Float {
        if (since <= 0f) return position
        if (since >= 1.5f) return 0f
        val elastic = position.coerceAtMost(70f)
        val excess = position - elastic
        val speed = velocity.coerceIn(-880f, 280f) * (1f + minOf(0f, elastic) / 32f)
        val spring = exp(-5f * since) * (elastic * cos(17f * since) +
            (speed + 5f * elastic) / 17f * sin(17f * since))
        return spring + excess * (1f + 24f * since) * exp(-24f * since)
    }
}

/** Recent vertical motion in the alarm's 786-unit space. Positive means down. */
internal class AlarmDragVelocity {
    private val times = LongArray(20)
    private val positions = FloatArray(times.size)
    private var head = 0
    private var count = 0
    private var reversalY = 0f
    var velocity = 0f
        private set

    var flungDown = false
        private set

    fun reset(y: Float, timeMs: Long) {
        velocity = 0f
        flungDown = false
        head = 0
        count = 1
        times[0] = timeMs
        positions[0] = y
    }

    fun sample(y: Float, timeMs: Long) {
        if (count == 0 || timeMs < times[head] || !y.isFinite()) return
        if (timeMs != times[head]) {
            head = (head + 1) % times.size
            count = minOf(count + 1, times.size)
        }
        times[head] = timeMs
        positions[head] = y

        // Only the last stroke contributes momentum. An earlier upward pull must
        // not cancel out a sharp reversal, and a held finger has no velocity.
        var travel = 0f
        var elapsed = 0L
        for (i in 1 until count) {
            val index = (head - i + times.size) % times.size
            val age = timeMs - times[index]
            if (age > 80) break
            val delta = y - positions[index]
            if ((travel > 0f && delta < travel - 2f) || (travel < 0f && delta > travel + 2f)) break
            travel = delta
            elapsed = age
            if (age >= 56) break
        }
        velocity = if (elapsed == 0L) 0f else travel * 1000f / elapsed
        // Lifting a finger after a pause must not reactivate a cancelled swipe.
        if (flungDown) {
            reversalY = maxOf(reversalY, y)
            if (y < reversalY - 10f) flungDown = false
        } else if (travel >= 24f && velocity > 520f) {
            reversalY = y
            flungDown = true
        }
    }
}
