package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.graphics.withTranslation
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import kotlin.math.PI
import kotlin.math.sin

internal enum class PrayerPrism(
    val durationMillis: Int, val originX: Float, val originY: Float, val rise: Float,
) {
    Tasbex(990, .47f, .66f, .04f),
    Dismiss(800, .5f, .86f, .34f),
    Arrival(780, .30f, .68f, .12f),
}

internal fun Context.prayerMotionEnabled(): Boolean =
    if (Build.VERSION.SDK_INT >= 26) ValueAnimator.areAnimatorsEnabled()
    else Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

@Composable
internal fun PrayerPrismPulse(
    effect: PrayerPrism,
    tint: Int,
    modifier: Modifier = Modifier,
    origin: Offset = Offset.Unspecified,
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    val enabled = remember(context) { context.prayerMotionEnabled() }
    val lightweight = LocalLightweightRendering.current
    val progress = remember { mutableFloatStateOf(0f) }
    val finish = rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        if (enabled) {
            animate(0f, 1f, animationSpec = tween(effect.durationMillis, easing = LinearEasing)) { value, _ ->
                progress.floatValue = value
            }
        }
        finish.value()
    }
    if (enabled) {
        val painter = remember(effect, tint, lightweight) { PrayerPrismPainter(effect, tint, lightweight) }
        Canvas(modifier.testTag("prayer_prism_${effect.name.lowercase(java.util.Locale.ROOT)}")) {
            drawIntoCanvas { canvas ->
                painter.draw(canvas.nativeCanvas, size.width, size.height, progress.floatValue, origin)
            }
        }
    }
}

internal class PrayerPrismPainter(private val effect: PrayerPrism, tint: Int, lightweight: Boolean) {
    private val spectral = if (!lightweight && Build.VERSION.SDK_INT >= 33) spectralPainter(effect, tint) else null
    private val fallback = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, 0x4463AFEF, 0xA49789ED.toInt(),
                0xD4FFE4BA.toInt(), 0x56EAA4A9, Color.TRANSPARENT),
            floatArrayOf(0f, .54f, .65f, .73f, .81f, .90f, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    fun draw(canvas: AndroidCanvas, width: Float, height: Float, progress: Float, origin: Offset = Offset.Unspecified) {
        if (width <= 0f || height <= 0f || progress <= 0f || progress >= 1f) return
        val x = if (origin == Offset.Unspecified) effect.originX else (origin.x / width).coerceIn(0f, 1f)
        val y = if (origin == Offset.Unspecified) effect.originY else (origin.y / height).coerceIn(0f, 1f)
        if (Build.VERSION.SDK_INT >= 33 && spectral != null && canvas.isHardwareAccelerated) {
            spectral.draw(canvas, width, height, progress, x, y)
        } else {
            val spread = .12f + 1.42f * progress
            fallback.alpha = (sin(PI * progress) * 154).toInt()
            canvas.withTranslation(width * x, height * (y - effect.rise * progress)) {
                scale(width * spread * .85f, height * spread)
                drawCircle(0f, 0f, 1f, fallback)
            }
        }
    }
}

@RequiresApi(33)
private fun spectralPainter(effect: PrayerPrism, tint: Int): SpectralPainter? =
    try {
        SpectralPainter(effect, tint)
    } catch (_: IllegalArgumentException) {
        // Use the gradient on drivers that reject the runtime shader.
        null
    }

@RequiresApi(33)
private class SpectralPainter(effect: PrayerPrism, tint: Int) {
    private val shader = RuntimeShader(PrismShader).apply {
        setColorUniform("tint", tint)
        setFloatUniform("rise", effect.rise)
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = this@SpectralPainter.shader }

    fun draw(canvas: AndroidCanvas, width: Float, height: Float, progress: Float, x: Float, y: Float) {
        shader.setFloatUniform("viewport", width, height)
        shader.setFloatUniform("origin", x, y)
        shader.setFloatUniform("phase", progress)
        canvas.drawRect(0f, 0f, width, height, paint)
    }
}

private const val PrismShader = """
    uniform float2 viewport;
    uniform float2 origin;
    uniform float phase;
    uniform float rise;
    layout(color) uniform half4 tint;

    float glow(float offset, float width) {
        float value = offset / width;
        return exp(-value * value);
    }

    half4 main(float2 point) {
        float2 uv = point / viewport;
        float aspect = clamp(viewport.x / viewport.y, 0.52, 1.25);
        float2 delta = (uv - origin + float2(0.0, rise * phase)) * float2(aspect, 1.0);
        float distance = length(delta);
        float angle = atan(delta.y + 0.00001, delta.x + 0.00001);
        float softCenter = smoothstep(0.0, 0.20, distance);
        float bend = (0.063 * sin(2.0 * angle + phase * 2.2) +
                      0.024 * sin(4.0 * angle - phase * 3.8)) * softCenter;
        float front = mix(-0.04, 1.38, 1.0 - pow(1.0 - phase, 1.38));
        float curve = distance + bend - front;
        float dispersion = 0.068 + 0.041 * sin(3.14159 * phase);
        float shift = sin(3.0 * angle + uv.y * 4.4 - uv.x * 2.8 + phase * 6.0) * 0.031 * softCenter;
        float blue = glow(curve - shift + dispersion * 0.45, dispersion * 0.87);
        float violet = glow(curve - shift - dispersion * 0.13, dispersion * 0.58);
        float warm = glow(curve - shift - dispersion * 0.49, dispersion * 0.74);
        float volume = glow(curve + 0.17 + shift, 0.23);
        float crest = glow(curve - 0.5 * shift, 0.038 + 0.027 * sin(3.14159 * phase));
        float movement = 0.65 + 0.23 * sin(angle * 2.0 + phase * 6.4) + 0.12 * sin(angle * 5.0 - phase * 4.7);
        float3 spectrum = float3(0.25,0.65,1.0) * blue + float3(0.77,0.47,1.0) * violet * 0.74
            + float3(1.0,0.66,0.40) * warm * 0.87;
        spectrum /= max(0.10, blue + violet * 0.74 + warm * 0.87);
        spectrum = mix(spectrum, float3(tint.rgb), 0.14 + 0.18 * volume);
        spectrum = mix(spectrum, float3(1.0,0.96,0.90), crest * movement * 0.63);
        float envelope = smoothstep(0.0, 0.17, phase) * (1.0 - smoothstep(0.54, 1.0, phase));
        float alpha = (max(blue, max(violet, warm)) * (0.45 + 0.32 * movement) +
            crest * 0.13 + volume * 0.13) * envelope * mix(0.45, 1.0, softCenter);
        alpha = min(0.79, alpha);
        return half4(half3(spectrum * alpha), half(alpha));
    }
"""
