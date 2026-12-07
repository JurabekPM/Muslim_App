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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
    Tap(10, 220),
    Micro(3, 225),
    Spark(6, 320),
    Ring(22, 460),
    Gather(24, 420),
    RimGather(24, 420),
    Transfer(18, 440),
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
        val originRadius: Dp?,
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
        originRadius: Dp? = null,
    ): Boolean {
        if ((scope.coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f) <= 0f ||
            point?.let { !it.isSpecified || !it.x.isFinite() || !it.y.isFinite() } == true
        ) return false
        val active = burst.value
        if (motion == DustMotion.Tap && active != null) return false
        animation?.cancel()
        progress.floatValue = 0f
        burst.value = Burst(motion, angle, point, from, to, originRadius)
        animation = scope.launch {
            animate(0f, 1f, animationSpec = tween(motion.millis, easing = LinearEasing)) { value, _ ->
                progress.floatValue = value
            }
            burst.value = null
        }
        return true
    }

    fun paint(
        scope: DrawScope,
        gold: Color,
        highlight: Color,
        edge: Color,
        windowCenter: Offset?,
        alignWithEnd: Boolean,
    ) = with(scope) {
        val event = burst.value ?: return@with
        val time = progress.floatValue
        val motion = event.motion
        val count = motion.particles
        val pivot = if (alignWithEnd) {
            val inset = min(center.x, center.y)
            Offset(if (layoutDirection == LayoutDirection.Ltr) size.width - inset else inset, center.y)
        } else center
        val windowOrigin = windowCenter?.minus(center)
        val start = if (event.from != null && windowOrigin != null) event.from - windowOrigin else event.point ?: pivot
        val end = if (event.to != null && windowOrigin != null) event.to - windowOrigin else pivot
        val transfer = motion == DustMotion.Transfer && windowOrigin != null && event.from != null && event.to != null
        val outward = 1f - (1f - time) * (1f - time)
        val flight = smoothStep(time)
        val arch = sin(PI.toFloat() * flight)
        val middle = if (transfer) start + (end - start) * flight - Offset(0f, 14.dp.toPx() * arch) else start
        val rimRadius = min(size.width, size.height) * 0.49f
        val focusRadius = (event.originRadius ?: 12.dp).toPx()
        val angleDegrees = event.angle * 180f / PI.toFloat()

        when (motion) {
            DustMotion.Tap -> drawGlint(start, rimRadius + 3.dp.toPx() * outward, angleDegrees, 25f, gold, highlight, time)
            DustMotion.Ring -> drawGlint(start, focusRadius + 7.dp.toPx() * outward, -130f, 220f, gold, highlight, time)
            DustMotion.Gather -> if (time >= 0.45f) {
                drawGlint(start, 11.dp.toPx(), -120f, 125f, gold, highlight, (time - 0.45f) / 0.55f)
            }
            DustMotion.RimGather -> drawGlint(start, rimRadius, -117f, 54f, gold, highlight, time)
            DustMotion.Transfer -> if (transfer) {
                if (time < 0.45f) drawGlint(start, 10.dp.toPx(), -135f, 100f, gold, highlight, time / 0.6f)
                if (time >= 0.58f) {
                    drawGlint(end, 12.dp.toPx(), -120f, 140f, gold, highlight, (time - 0.58f) / 0.42f)
                }
            }
            else -> Unit
        }

        val rise = (time * 18f).coerceAtMost(1f)
        for (index in 0 until count) {
            val position = (index + 0.5f) / count
            val spread = (index * 13 % 11) / 10f
            val jitter = (spread - 0.5f) * 0.23f
            val direction = when (motion) {
                DustMotion.Tap -> event.angle + (position - 0.5f) * 0.62f + jitter
                DustMotion.Spark, DustMotion.Micro -> event.angle + (position - 0.5f) * 1.20f + jitter
                else -> position * (2f * PI.toFloat())
            }
            val radial = Offset(cos(direction), sin(direction))
            val travel = when (motion) {
                DustMotion.Tap -> rimRadius + (outward * (8f + spread * 14f) - 2f).dp.toPx()
                DustMotion.RimGather -> (rimRadius - (4f + spread * 19f).dp.toPx() * (1f - flight)).coerceAtLeast(0f)
                DustMotion.Transfer -> (2f + (3f + spread * 12f) * arch).dp.toPx()
                DustMotion.Gather -> (6f + (12f + spread * 17f) * (1f - flight)).dp.toPx()
                DustMotion.Ring -> focusRadius + (outward * (6f + spread * 15f)).dp.toPx()
                DustMotion.Spark -> (3f + outward * (7f + spread * 16f)).dp.toPx()
                DustMotion.Micro -> (3f + outward * (6f + spread * 8f)).dp.toPx()
            }
            val lead = index % 4 == 0
            val falloffStart = 0.24f + spread * 0.17f
            val fade = rise * (1f - smoothStep((time - falloffStart) / (1f - falloffStart)))
            val radius = (1.10f + spread * 1.0f + if (lead) 0.55f else 0f).dp.toPx() * (1f - time * 0.37f)
            val location = middle + radial * travel
            if (lead) {
                drawCircle(edge, radius + 0.65.dp.toPx(), location, alpha = fade * 0.68f)
            }
            drawCircle(gold, radius, location, alpha = fade * 0.95f)
            if (lead) {
                drawCircle(highlight, radius * 0.54f, location, alpha = fade * 0.94f)
            }
        }
    }
}

private fun smoothStep(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun DrawScope.drawGlint(
    center: Offset,
    radius: Float,
    angle: Float,
    sweep: Float,
    gold: Color,
    highlight: Color,
    time: Float,
) {
    val strength = (time * 15f).coerceAtMost(1f) * (1f - smoothStep(time / 0.63f))
    if (strength <= 0f) return
    val topLeft = center - Offset(radius, radius)
    val size = Size(radius * 2f, radius * 2f)
    val startAngle = angle - sweep / 2f
    drawArc(
        gold, startAngle, sweep, useCenter = false, topLeft = topLeft, size = size,
        alpha = strength * 0.52f, style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round),
    )
    drawArc(
        highlight, startAngle + sweep * 0.20f, sweep * 0.60f, useCenter = false, topLeft = topLeft, size = size,
        alpha = strength * 0.85f, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
    )
}

@Composable
internal fun rememberDustFeedback(): DustFeedback? {
    if (LocalLightweightRendering.current) return null
    val scope = rememberCoroutineScope()
    return remember(scope) { DustFeedback(scope) }
}

@Composable
internal fun Modifier.drawDust(
    effect: DustFeedback?,
    tracksWindow: Boolean = false,
    alignWithEnd: Boolean = false,
): Modifier {
    if (effect == null) return this
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.3f
    val gold = if (dark) lerp(colors.tertiary, Color(0xFFFFBF59), 0.55f) else Color(0xFFA96D17)
    val highlight = if (dark) Color(0xFFFFE8B0) else Color(0xFFFFD47A)
    val edge = if (dark) Color(0xFF6C451B) else Color(0xFF694416)
    val anchor = if (tracksWindow) remember { DustAnchor() } else null
    return this.then(if (anchor == null) Modifier else Modifier.dustAnchor(anchor))
        .drawWithContent {
            drawContent()
            effect.paint(this, gold, highlight, edge, anchor?.centerInWindow(), alignWithEnd)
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
