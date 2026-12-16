package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color
import android.graphics.LinearGradient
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.graphics.withTranslation
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

internal enum class PrayerPrism(val durationMillis: Int, val originY: Float, val rise: Float) {
    Tasbex(1_600, .66f, .04f),
    Dismiss(1_250, .86f, .34f),
    Arrival(1_550, .08f, 0f),
    Accent(620, .50f, 0f),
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

/** Shape the pixels of the render layer owned by this app. */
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
            setFloatUniform("wideArrival", if (effect == PrayerPrism.Arrival && !cardRim) 1f else 0f)
            setFloatUniform("cardRim", if (cardRim) 1f else 0f)
        }
    } ?: return this
    return graphicsLayer {
        val phase = progress.value
        renderEffect = if (phase > 0f && phase < 1f && size.width > 0f && size.height > 0f) {
            refraction.setFrame(effect, size.width, size.height, phase, source)
            val readable = source.readable ?: Rect.Zero
            refraction.setFloatUniform("readable", readable.left, readable.top, readable.right, readable.bottom)
            RenderEffect.createRuntimeShaderEffect(refraction, "image").asComposeRenderEffect()
        } else null
    }
}

internal class PrayerPrismPainter(
    private val effect: PrayerPrism,
    tint: Int,
    lightweight: Boolean,
    private val featherEdges: Boolean = false,
) {
    private val spectral = if (!lightweight && Build.VERSION.SDK_INT >= 33) runtimeShader(SpectralShader)?.apply {
        setColorUniform("tint", tint)
        setFloatUniform("rise", effect.rise)
        setFloatUniform("wideArrival", if (effect == PrayerPrism.Arrival) 1f else 0f)
        setFloatUniform("featherEdges", if (featherEdges) 1f else 0f)
    } else null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = spectral }
    private val fallback = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, 1f, intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, 0x1A7CA9EC,
                (tint and 0x00FFFFFF) or 0x66000000, 0x76FFF0D1, 0x2A9BC9ED, Color.TRANSPARENT),
            floatArrayOf(0f, .22f, .43f, .64f, .76f, .90f, 1f), Shader.TileMode.CLAMP,
        )
    }
    private val wideFallback = if (effect == PrayerPrism.Arrival) Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, -1f, 0f, 1f,
            intArrayOf(Color.TRANSPARENT, 0x297FCAFF, (tint and 0x00FFFFFF) or 0x79000000,
                0x7BEAF9FF, 0x2BFFCF90, Color.TRANSPARENT),
            floatArrayOf(0f, .26f, .48f, .59f, .76f, 1f), Shader.TileMode.CLAMP,
        )
    } else null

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
        val spread = prismEase((progress - .13f) / .77f)
        if (featherEdges) {
            // Fit the software gradient inside its surface so its transparent edge is never cut off.
            val center = width * (.43f + .13f * spread)
            val rx = minOf(center, width - center) * (.55f + .45f * spread)
            val ry = height * (.32f + .18f * spread)
            val fade = prismEase(progress / .17f) * (1f - prismEase((progress - .45f) / .50f))
            fallback.alpha = (220f * fade).toInt()
            canvas.withTranslation(center, height * .50f) {
                scale(rx, ry)
                drawCircle(0f, 0f, 1f, fallback)
            }
            return
        }
        wideFallback?.let { wave ->
            val center = y + height * .63f * prismEase((progress - .04f) / .80f)
            val breadth = minOf(width, height) * (.13f + .20f * spread)
            val fade = prismEase(progress / .19f) * (1f - prismEase((progress - .58f) / .42f))
            wave.alpha = (245f * fade).toInt()
            canvas.withTranslation(0f, center) {
                scale(1f, breadth)
                drawRect(0f, -1f, width, 1f, wave)
            }
            return
        }
        val end = hypot(max(x, width - x), max(y, height - y))
        val rx = (bounds?.width ?: width * .38f) * .71f
        val ry = (bounds?.height ?: width * .38f) * .71f
        fallback.alpha = (220f * prismEase(progress / .17f) * (1f - prismEase((progress - .57f) / .43f))).toInt()
        canvas.withTranslation(x, y - height * effect.rise * prismEase(progress)) {
            scale(rx + (end * 1.55f - rx) * spread, ry + (end * 1.55f - ry) * spread)
            drawCircle(0f, 0f, 1f, fallback)
        }
    }
}

@Composable
internal fun rememberPrismAccent(event: Int): State<Float>? = key(event) {
    val finished = remember { mutableStateOf(false) }
    if (event == 0 || finished.value) null
    else rememberPrayerPrismProgress(PrayerPrism.Accent) { finished.value = true }
}

@Composable
internal fun Modifier.prayerPrismAccent(
    progress: State<Float>?, tint: ComposeColor, label: String,
    featherEdges: Boolean = false,
): Modifier {
    if (progress == null) return this
    val lightweight = LocalLightweightRendering.current
    val painter = remember(tint, lightweight, featherEdges) {
        PrayerPrismPainter(PrayerPrism.Accent, tint.toArgb(), lightweight, featherEdges)
    }
    return testTag(label).drawWithCache {
        onDrawWithContent {
            drawContent()
            clipRect {
                drawIntoCanvas { painter.draw(it.nativeCanvas, size.width, size.height, progress.value) }
            }
        }
    }
}

internal fun prismEase(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

internal fun Modifier.prayerGlassRebound(
    progress: State<Float>?, start: Float, amount: Float,
): Modifier {
    if (progress == null) return this
    return graphicsLayer {
        val t = ((progress.value - start) / .73f).coerceIn(0f, 1f)
        val remaining = 1f - t
        val spring = sin(t * 10.5f) * remaining * remaining * prismEase(t / .13f) * amount
        translationY = -8.dp.toPx() * spring
        scaleX = 1f + .035f * spring
        scaleY = 1f - .052f * spring
    }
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
    setFloatUniform("viewport", width, height)
    setFloatUniform("origin", bounds?.center?.x ?: width * .5f, bounds?.center?.y ?: height * effect.originY)
    setFloatUniform("halfSize", (bounds?.width ?: width * .38f) * .5f, (bounds?.height ?: width * .28f) * .5f)
    setFloatUniform("phase", phase)
}

// Work in view pixels so the light starts at the control's measured rim on tablets too.
private const val WaveGeometry = """
    uniform float2 viewport;
    uniform float2 origin;
    uniform float2 halfSize;
    uniform float phase;
    uniform float rise;
    uniform float wideArrival;

    float beam(float distance, float width) {
        float t = distance / width;
        return exp(-t * t);
    }

    float pulse() {
        return smoothstep(0.0,0.17,phase) * (1.0 - smoothstep(0.63,1.0,phase));
    }

    float4 waveAt(float2 point) {
        if (wideArrival > 0.5) {
            float across = (point.x - origin.x) / viewport.x;
            float curve = across * across * viewport.x * 0.42;
            float ripple = sin(across * 5.4 - phase * 5.0) * viewport.x * 0.027;
            float reach = mix(halfSize.y * 0.45,viewport.y * 0.64,smoothstep(0.04,0.85,phase));
            float crest = point.y - origin.y + curve + ripple - reach;
            return float4(crest,normalize(float2(across * 0.62,1.0)),across * 3.2);
        }
        float spread = smoothstep(0.13,0.90,phase);
        float2 center = origin - float2(0.0, viewport.y * rise * smoothstep(0.0,0.80,phase));
        float2 ray = point - center;
        float distance = length(ray);
        float2 direction = (ray + float2(0.001)) / max(distance,1.0);
        float angle = atan(ray.y + 0.001,ray.x + 0.001);
        float rim = 1.0 / max(length(direction / max(halfSize,float2(1.0))),0.001);
        float extent = length(max(center,viewport - center));
        float curvature = sin(angle * 2.0 - phase * 6.4) * 0.072
            + sin(angle * 3.0 + phase * 7.6) * 0.041;
        float radius = mix(rim,extent * 1.04,spread) + extent * curvature * spread;
        return float4(distance - radius,direction,angle);
    }
"""

private const val SpectralShader = WaveGeometry + """
    layout(color) uniform half4 tint;
    uniform float featherEdges;

    half4 main(float2 point) {
        float4 wave = waveAt(point);
        float unit = min(viewport.x,viewport.y);
        float width = unit * mix(0.075,0.27,smoothstep(0.1,0.65,phase));
        if (wideArrival > 0.5) {
            float distance = wave.x / max(1.0,unit * mix(0.105,0.235,smoothstep(0.08,0.72,phase)));
            float current = beam(distance,0.64);
            float lead = beam(distance - 0.52,0.84);
            float wake = beam(distance + 0.69,1.25);
            float shimmer = 0.75 + 0.25 * cos(wave.w * 1.7 + phase * 6.0);
            float3 pearl = mix(float3(tint.rgb),float3(0.87,0.95,1.0),0.24 + current * 0.26);
            float3 colors = mix(pearl,float3(1.0,0.84,0.68),lead * (1.0 - current) * 0.28);
            float alpha = (current * 0.31 + lead * 0.14 + wake * 0.17) * pulse() * shimmer;
            return half4(half3(colors * alpha),half(alpha));
        }
        float into = wave.x / width;
        float drift = sin(wave.w * 2.0 + phase * 8.0);
        float light = beam(into + 0.28 + drift * 0.42,0.92);
        float veil = beam(into + 1.1 - drift * 0.27,1.65);
        float wake = beam(into + 2.5 + drift * 0.36,1.34);
        float focus = 0.53 + 0.47 * (0.5 + 0.5 * sin(wave.w * 2.0 - phase * 5.5));
        float3 pearl = mix(float3(0.62,0.80,1.0),float3(1.0,0.85,0.70),0.5 + 0.5 * drift);
        float3 colors = mix(float3(tint.rgb),pearl,0.44 + light * 0.20);
        float envelope = pulse();
        if (featherEdges > 0.5) {
            float2 distanceToEdge = min(point,viewport - point);
            float2 feather = max(float2(1.0),viewport * float2(0.13,0.24));
            float2 edge = smoothstep(float2(0.0),feather,distanceToEdge);
            envelope = smoothstep(0.0,0.17,phase) * (1.0 - smoothstep(0.45,0.95,phase)) * edge.x * edge.y;
        }
        float alpha = (light * 0.24 + veil * 0.21 + wake * 0.13) * envelope * focus;
        return half4(half3(colors * alpha),half(alpha));
    }
"""

private const val RefractionShader = WaveGeometry + """
    uniform shader image;
    uniform float cardRim;
    uniform float4 readable;

    float refractionAmount(float2 point) {
        float2 halfBounds = (readable.zw - readable.xy) * 0.5;
        float2 center = (readable.xy + readable.zw) * 0.5;
        float distance = length((point - center) / max(halfBounds,float2(1.0)));
        // An ellipse encloses the glyphs and feathers into the surrounding refraction.
        return mix(1.0,smoothstep(1.42,2.55,distance),step(0.5,halfBounds.x));
    }

    half4 sampleAt(float2 point) {
        return image.eval(clamp(point,float2(0.5),viewport - float2(0.5)));
    }

    half4 main(float2 point) {
        float2 offset;
        float soft;
        float unit = min(viewport.x,viewport.y);
        if (cardRim > 0.5) {
            float2 normalized = point / viewport;
            float rim = 1.0 - smoothstep(0.0,0.30,min(normalized.y,1.0 - normalized.y));
            float slide = normalized.x - mix(-0.22,1.24,smoothstep(0.12,0.73,phase));
            float strength = beam(slide,0.15) * rim * pulse();
            offset = float2(-slide * 0.31,0.052 * sin(normalized.x * 8.0)) * unit * strength;
            soft = strength * unit * 0.012;
        } else {
            float4 wave = waveAt(point);
            float spread = unit * mix(0.082,0.21,smoothstep(0.12,0.68,phase));
            float lag = wave.x / spread;
            float lens = beam(lag + 0.35,1.14);
            float recoil = beam(lag + 1.54,1.25);
            float bend = sin((lag + 0.55) * 2.8) * lens - 0.40 * sin((lag + 1.64) * 3.5) * recoil;
            float strength = pulse() * refractionAmount(point);
            float2 tangent = float2(-wave.z,wave.y);
            float sway = sin(wave.w * 3.0 - phase * 12.0) * 0.28 * lens;
            float wideScale = mix(1.0,1.14,wideArrival);
            offset = (wave.yz * bend + tangent * sway) * unit * 0.041 * strength * wideScale;
            soft = unit * (lens * 0.0038 + recoil * 0.002) * strength * wideScale;
        }
        float2 surface = point + offset;
        half4 center = sampleAt(surface);
        if (soft < 0.65) return center;
        float2 diagonal = float2(soft,soft * 0.68);
        return center * 0.60 + (sampleAt(surface + diagonal) + sampleAt(surface - diagonal)) * 0.20;
    }
"""
