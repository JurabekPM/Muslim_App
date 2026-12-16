package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RenderEffect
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
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.core.graphics.withTranslation
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import kotlin.math.hypot
import kotlin.math.max

internal enum class PrayerPrism(val durationMillis: Int, val originY: Float, val rise: Float) {
    Tasbex(880, .66f, .04f),
    Dismiss(800, .86f, .34f),
    Arrival(810, .08f, 0f),
}

internal data class PrismSource(val surface: Rect? = null, val readable: Rect? = null)

internal fun Context.prayerMotionEnabled(): Boolean =
    if (Build.VERSION.SDK_INT >= 26) ValueAnimator.areAnimatorsEnabled()
    else Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

@Composable
internal fun rememberPrayerPrismProgress(effect: PrayerPrism, onFinished: () -> Unit): State<Float>? {
    val enabled = LocalContext.current.prayerMotionEnabled()
    val progress = remember { mutableFloatStateOf(0f) }
    val finish = rememberUpdatedState(onFinished)
    LaunchedEffect(effect, enabled) {
        if (enabled) {
            animate(0f, 1f, animationSpec = tween(effect.durationMillis, easing = LinearEasing)) { value, _ ->
                progress.floatValue = value
            }
        }
        finish.value()
    }
    return if (enabled) progress else null
}

@Composable
internal fun PrayerPrismPulse(
    effect: PrayerPrism, tint: Int, progress: State<Float>, modifier: Modifier = Modifier,
    source: PrismSource = PrismSource(),
) {
    val lightweight = LocalLightweightRendering.current
    val painter = remember(effect, tint, lightweight) { PrayerPrismPainter(effect, tint, lightweight) }
    Canvas(modifier.testTag("prayer_prism_${effect.name.lowercase(java.util.Locale.ROOT)}")) {
        drawIntoCanvas {
            painter.draw(it.nativeCanvas, size.width, size.height, progress.value, source)
        }
    }
}

/** Sample only this app's own render layer. The external arrival window draws light independently. */
@Composable
internal fun Modifier.prayerPrismRefraction(
    effect: PrayerPrism, progress: State<Float>?, source: PrismSource = PrismSource(),
    cardRim: Boolean = false,
): Modifier {
    if (progress == null || Build.VERSION.SDK_INT < 33 ||
        LocalLightweightRendering.current || !LocalView.current.isHardwareAccelerated
    ) return this
    val refraction = remember(effect, cardRim) {
        runtimeShader(RefractionShader)?.apply {
            setFloatUniform("rise", effect.rise)
            setFloatUniform("cardRim", if (cardRim) 1f else 0f)
        }
    } ?: return this
    return graphicsLayer {
        val phase = progress.value
        renderEffect = if (phase > 0f && phase < 1f && size.width > 0f && size.height > 0f) {
            refraction.setFrame(effect, size.width, size.height, phase, source)
            RenderEffect.createRuntimeShaderEffect(refraction, "image").asComposeRenderEffect()
        } else null
    }
}

internal class PrayerPrismPainter(private val effect: PrayerPrism, tint: Int, lightweight: Boolean) {
    private val spectral = if (!lightweight && Build.VERSION.SDK_INT >= 33) runtimeShader(SpectralShader)?.apply {
        setColorUniform("tint", tint)
        setFloatUniform("rise", effect.rise)
    } else null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = spectral }
    private val fallback = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, 1f, intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, 0x667CA9EC,
                (tint and 0x00FFFFFF) or 0xBB000000.toInt(), 0xD8FFF0D1.toInt(), Color.TRANSPARENT),
            floatArrayOf(0f, .64f, .77f, .85f, .91f, 1f), Shader.TileMode.CLAMP,
        )
    }

    fun draw(canvas: AndroidCanvas, width: Float, height: Float, progress: Float, source: PrismSource = PrismSource()) {
        if (width <= 0f || height <= 0f || progress <= 0f || progress >= 1f) return
        if (Build.VERSION.SDK_INT >= 33 && spectral != null && canvas.isHardwareAccelerated) {
            spectral.setFrame(effect, width, height, progress, source)
            canvas.drawRect(0f, 0f, width, height, paint)
            return
        }
        val bounds = source.surface
        val x = bounds?.center?.x ?: width * .5f
        val y = bounds?.center?.y ?: height * effect.originY
        val spread = prismEase((progress - .12f) / .71f)
        val end = hypot(max(x, width - x), max(y, height - y))
        val rx = (bounds?.width ?: width * .38f) * .55f
        val ry = (bounds?.height ?: width * .38f) * .55f
        fallback.alpha = (208f * prismEase(progress / .13f) * (1f - prismEase((progress - .57f) / .43f))).toInt()
        canvas.withTranslation(x, y - height * effect.rise * prismEase(progress)) {
            scale(rx + (end - rx) * spread, ry + (end - ry) * spread)
            drawCircle(0f, 0f, 1f, fallback)
        }
    }
}

internal fun prismEase(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

internal fun Modifier.prayerGlassHighlight(
    progress: State<Float>, tint: ComposeColor, start: Float = 0f,
): Modifier = drawWithCache {
    val radius = (size.width * .52f).coerceAtLeast(1f)
    val reflection = Brush.radialGradient(
        colorStops = arrayOf(0f to tint, .22f to tint.copy(alpha = .7f),
            .52f to tint.copy(alpha = .24f), 1f to ComposeColor.Transparent),
        center = Offset.Zero, radius = radius,
    )
    onDrawBehind {
        val phase = (progress.value - start) / (1f - start)
        if (phase <= 0f || phase >= 1f) return@onDrawBehind
        val travel = prismEase(phase / .79f)
        val light = prismEase(phase / .16f) * (1f - prismEase((phase - .43f) / .57f))
        val edge = size.width * (-.07f + travel * 1.14f)
        translate(edge, 0f) {
            scale(1f, size.height * .63f / radius, Offset.Zero) {
                drawCircle(reflection, radius, Offset.Zero, .86f * light)
            }
        }
        translate(edge - size.width * .13f, size.height) {
            scale(.76f, size.height * .31f / radius, Offset.Zero) {
                drawCircle(reflection, radius, Offset.Zero, .55f * light)
            }
        }
    }
}

@RequiresApi(33)
private fun runtimeShader(source: String): RuntimeShader? =
    try {
        RuntimeShader(source)
    } catch (_: IllegalArgumentException) {
        null
    }

@RequiresApi(33)
private fun RuntimeShader.setFrame(effect: PrayerPrism, width: Float, height: Float, phase: Float, source: PrismSource) {
    val bounds = source.surface
    val readable = source.readable ?: Rect.Zero
    setFloatUniform("viewport", width, height)
    setFloatUniform("origin", bounds?.center?.x ?: width * .5f, bounds?.center?.y ?: height * effect.originY)
    setFloatUniform("halfSize", (bounds?.width ?: width * .38f) * .5f, (bounds?.height ?: width * .28f) * .5f)
    setFloatUniform("phase", phase)
    setFloatUniform("readable", readable.left, readable.top, readable.right, readable.bottom)
}

// Work in view pixels so the light starts at the control's measured rim on tablets too.
private const val WaveGeometry = """
    uniform float2 viewport;
    uniform float2 origin;
    uniform float2 halfSize;
    uniform float phase;
    uniform float rise;
    uniform float4 readable;

    float beam(float distance, float width) {
        float t = distance / width;
        return exp(-t * t);
    }

    float pulse() {
        return smoothstep(0.0,0.12,phase) * (1.0 - smoothstep(0.60,1.0,phase));
    }

    float allowLight(float2 point) {
        float2 outside = max(max(readable.xy - point, point - readable.zw), float2(0.0));
        float edge = smoothstep(2.0,28.0,length(outside));
        return mix(1.0,edge,step(1.0,readable.z - readable.x));
    }

    float4 waveAt(float2 point) {
        float spread = smoothstep(0.12,0.83,phase);
        float2 center = origin - float2(0.0, viewport.y * rise * smoothstep(0.0,0.80,phase));
        float2 ray = point - center;
        float distance = length(ray);
        float2 direction = (ray + float2(0.001)) / max(distance,1.0);
        float angle = atan(ray.y + 0.001,ray.x + 0.001);
        float rim = 1.0 / max(length(direction / max(halfSize,float2(1.0))),0.001);
        float extent = length(max(center,viewport - center));
        float curvature = sin(angle * 2.0 - phase * 5.4) * 0.041
            + sin(angle * 3.0 + phase * 7.0) * 0.025;
        float radius = mix(rim,extent * 1.04,spread) + extent * curvature * spread;
        return float4(distance - radius,direction,angle);
    }
"""

private const val SpectralShader = WaveGeometry + """
    layout(color) uniform half4 tint;

    half4 main(float2 point) {
        float4 wave = waveAt(point);
        float unit = min(viewport.x,viewport.y);
        float width = unit * mix(0.028,0.15,smoothstep(0.1,0.65,phase));
        float shift = sin(wave.w * 3.0 + phase * 9.0) * width * 0.16;
        float cool = beam(wave.x - shift + width * 0.40,width * 0.71);
        float violet = beam(wave.x - shift - width * 0.09,width * 0.43);
        float warm = beam(wave.x - shift - width * 0.63,width * 0.65);
        float edge = beam(wave.x - shift,max(1.0,width * 0.16));
        float pool = beam(wave.x + width * 1.05,width * 1.28);
        float direction = 0.55 + 0.45 * cos(wave.w + phase * 5.4);
        float focus = mix(0.45 + direction * 0.55,0.70 + direction * 0.30,smoothstep(0.15,0.44,phase));
        float3 colors = (float3(0.28,0.68,1.0) * cool + float3(0.75,0.49,0.98) * violet
            + float3(1.0,0.66,0.41) * warm) / max(0.06,cool + violet + warm);
        colors = mix(colors,float3(tint.rgb),0.23 + pool * 0.14);
        colors = mix(colors,float3(1.0,0.97,0.90),edge * focus * 0.58);
        float alpha = (max(cool,max(violet,warm)) * 0.66 + edge * 0.20 + pool * 0.12)
            * pulse() * focus * allowLight(point);
        return half4(half3(colors * alpha),half(alpha));
    }
"""

private const val RefractionShader = WaveGeometry + """
    uniform shader image;
    uniform float cardRim;

    half4 main(float2 point) {
        float2 offset;
        float unit = min(viewport.x,viewport.y);
        if (cardRim > 0.5) {
            float2 normalized = point / viewport;
            float rim = 1.0 - smoothstep(0.0,0.30,min(normalized.y,1.0 - normalized.y));
            float slide = normalized.x - mix(-0.22,1.24,smoothstep(0.12,0.73,phase));
            float strength = beam(slide,0.15) * rim * pulse();
            offset = float2(-slide * 0.22,0.035 * sin(normalized.x * 8.0)) * unit * strength;
        } else {
            float4 wave = waveAt(point);
            float band = beam(wave.x,unit * 0.10);
            float bend = sin(wave.x / max(1.0,unit * 0.070));
            float strength = band * pulse() * allowLight(point);
            offset = wave.yz * bend * unit * 0.021 * strength;
        }
        return image.eval(clamp(point + offset,float2(0.5),viewport - float2(0.5)));
    }
"""
