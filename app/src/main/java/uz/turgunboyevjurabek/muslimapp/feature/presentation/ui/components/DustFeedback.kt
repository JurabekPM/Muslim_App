package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal enum class DustMotion(val particles: Int, val millis: Int) {
    Tap(10, 150),
    Micro(3, 150),
    Spark(6, 200),
    Ring(22, 300),
    Gather(24, 350),
    RimGather(24, 350),
    Transfer(18, 360),
}

internal class DustAnchor {
    private var coordinates: LayoutCoordinates? = null

    fun update(value: LayoutCoordinates) {
        coordinates = value
    }

    fun centerInWindow(): Offset? {
        val source = coordinates?.takeIf { it.isAttached } ?: return null
        return source.localToWindow(Offset(source.size.width / 2f, source.size.height / 2f))
            .takeIf { it.isSpecified && it.x.isFinite() && it.y.isFinite() }
    }
}

internal fun Modifier.dustAnchor(anchor: DustAnchor): Modifier = onGloballyPositioned(anchor::update)

internal class DustFeedback(private val scope: CoroutineScope) {
    private data class Burst(
        val motion: DustMotion,
        val angle: Float,
        val point: Offset?,
        val from: Offset?,
        val to: Offset?,
    )

    private val progress = mutableFloatStateOf(0f)
    private val burst = mutableStateOf<Burst?>(null)
    private var animation: Job? = null

    fun play(
        motion: DustMotion = DustMotion.Ring,
        angle: Float = -PI.toFloat() / 3f,
        point: Offset? = null,
        from: Offset? = null,
        to: Offset? = null,
    ): Boolean {
        if ((scope.coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f) <= 0f ||
            point?.let { !it.isSpecified || !it.x.isFinite() || !it.y.isFinite() } == true
        ) return false
        val active = burst.value
        if (motion == DustMotion.Tap && active != null) return false
        animation?.cancel()
        progress.floatValue = 0f
        burst.value = Burst(motion, angle, point, from, to)
        animation = scope.launch {
            animate(0f, 1f, animationSpec = tween(motion.millis, easing = LinearEasing)) { value, _ ->
                progress.floatValue = value
            }
            burst.value = null
        }
        return true
    }

    fun paint(scope: DrawScope, gold: Color, highlight: Color, windowCenter: Offset?) = with(scope) {
        val event = burst.value ?: return@with
        val time = progress.floatValue
        val remaining = 1f - time
        val count = event.motion.particles
        val windowOrigin = windowCenter?.minus(center)
        val start = if (event.from != null && windowOrigin != null) event.from - windowOrigin else event.point ?: center
        val end = if (event.to != null && windowOrigin != null) event.to - windowOrigin else center
        val tap = event.motion == DustMotion.Tap
        val rimGather = event.motion == DustMotion.RimGather
        val transfer = event.motion == DustMotion.Transfer && event.from != null && event.to != null
        val gather = event.motion == DustMotion.Gather || event.motion == DustMotion.Transfer || rimGather
        val ring = event.motion == DustMotion.Ring
        val fade = remaining * (if (gather) 0.84f else 0.94f)
        val rimRadius = min(size.width, size.height) * 0.49f
        val middle = if (transfer) start + (end - start) * time else start
        for (index in 0 until count) {
            val position = (index + 0.5f) / count
            val direction = when (event.motion) {
                DustMotion.Tap -> event.angle + (position - 0.5f) * 0.92f
                DustMotion.Spark, DustMotion.Micro -> event.angle + (position - 0.5f) * 1.3f
                else -> position * (2f * PI.toFloat())
            }
            val radial = Offset(cos(direction), sin(direction))
            val spread = (index * 13 % 11) / 10f
            val distance = when {
                tap -> rimRadius + (4f + spread * 8f).dp.toPx() * time
                rimGather -> rimRadius - (5f + spread * 16f).dp.toPx() * remaining
                transfer -> (3f + spread * 13f).dp.toPx() * sin(PI.toFloat() * time)
                gather -> (9f + spread * 17f).dp.toPx() * remaining
                ring -> (8f + time * (6f + spread * 9f)).dp.toPx()
                else -> (2f + time * (6f + spread * 7f)).dp.toPx()
            }
            val particleRadius = (0.75f + spread * 0.9f).dp.toPx() * (1f - time * 0.5f)
            drawCircle(
                color = if (index % 3 == 0) highlight else gold,
                radius = particleRadius,
                center = middle + radial * distance,
                alpha = fade,
            )
        }
    }
}

@Composable
internal fun rememberDustFeedback(): DustFeedback? {
    if (LocalLightweightRendering.current) return null
    val scope = rememberCoroutineScope()
    return remember(scope) { DustFeedback(scope) }
}

@Composable
internal fun Modifier.drawDust(effect: DustFeedback?, tracksWindow: Boolean = false): Modifier {
    if (effect == null) return this
    val colors = MaterialTheme.colorScheme
    val gold = if (colors.background.luminance() < 0.3f) colors.tertiary else Color(0xFF94691E)
    val highlight = lerp(gold, Color(0xFFF6D47C), 0.43f)
    val anchor = if (tracksWindow) remember { DustAnchor() } else null
    return this.then(if (anchor == null) Modifier else Modifier.dustAnchor(anchor))
        .drawWithContent {
            drawContent()
            effect.paint(this, gold, highlight, anchor?.centerInWindow())
        }
}

/** The first displayed value is a baseline, including when a screen is restored. */
@Composable
internal fun <T> OnDustChange(value: T, onChange: (previous: T, current: T) -> Unit) {
    val previous = remember { DustValue(value) }
    androidx.compose.runtime.SideEffect {
        val old = previous.value
        previous.value = value
        if (old != value) onChange(old, value)
    }
}

private class DustValue<T>(var value: T)
