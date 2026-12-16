package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.core.graphics.withClip
import androidx.core.graphics.withSave
import androidx.core.graphics.withTranslation
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// The reference encodes alpha last. Convert once, before constructing the shaders.
private fun rgba(vararg values: Long) = IntArray(values.size) { Integer.rotateRight(values[it].toInt(), 8) }
private fun rgb(vararg values: Int) = values.apply { for (i in indices) this[i] = this[i] or -0x1000000 }
private fun Int.alpha(a: Int) = (this and 0xFFFFFF) or (a shl 24)

internal enum class ShomPalette(
    val edge: IntArray, val rear: IntArray, val depth: IntArray, val wash: IntArray, val foam: IntArray,
    val shade: Int, val halo: Int, val reflected: Int, val lower: Int, val lowerB: Int, val ink: Int,
) {
    Sunset(
        rgb(0xff9e99, 0xffe0af, 0xfffbea, 0xffdfb7, 0xffb4c5),
        rgba(0xed799bc2, 0xffbd89bc, 0xff95a6bb, 0xb768a5c6),
        rgb(0xffd299, 0xf69677, 0xc85b64, 0x8f3a5d, 0x59264f, 0x311839),
        rgba(0xff836cbd, 0xffae6eae, 0xf267a295),
        rgba(0xffe4b8ac, 0xfff0bd5e, 0xffdca6a3, 0xffadde8c),
        0xff500e3d.toInt(), 0xffffb377.toInt(), 0xffffd09e.toInt(),
        0xffef6685.toInt(), 0xffac619e.toInt(), 0xff310e2e.toInt(),
    ),
    Jade(
        rgb(0x5fe3c3, 0xa6ffe6, 0xfffae6, 0xccf4f6, 0x64deef),
        rgba(0x37ab9cc6, 0x8dd8b6bc, 0x64c9bcad, 0x467fbac6),
        rgb(0x9dedcf, 0x41b09f, 0x1c817d, 0x175564, 0x123449, 0x101e32),
        rgba(0x33ccb5af, 0xbffac491, 0x53bcf288),
        rgba(0x7de3d59c, 0xc0ffe94a, 0xc6ffd99c, 0x82d0f091),
        0xff042e36.toInt(), 0xff90ffe0.toInt(), 0xffc9ffeb.toInt(),
        0xff25c6a9.toInt(), 0xff4697c5.toInt(), 0xff051928.toInt(),
    ),
    Amber(
        rgb(0xffb250, 0xffde91, 0xfffce4, 0xffe6a2, 0xff9c63),
        rgba(0xffb159be, 0xffc87eb8, 0xffab5dbe, 0xe27861bc),
        rgb(0xffdb91, 0xdf8e40, 0xb05b2b, 0x7d3b26, 0x47202a, 0x211728),
        rgba(0xffac44be, 0xffd88891, 0xed6f5297),
        rgba(0xffd77faf, 0xfff1ae67, 0xffe9a688, 0xffb77d98),
        0xff47191f.toInt(), 0xffffc774.toInt(), 0xffffedc3.toInt(),
        0xffff9952.toInt(), 0xffcc6755.toInt(), 0xff301522.toInt(),
    ),
    Lilac(
        rgb(0xac9dff, 0xe1d2ff, 0xfff3fb, 0xffd0fa, 0xef88da),
        rgba(0x8064dbae, 0xae8be6ce, 0xd691e2ba, 0xc966aabc),
        rgb(0xddbcff, 0xa27ce6, 0x774eba, 0x522c84, 0x301f5a, 0x1b143a),
        rgba(0x7c7ff5ad, 0xedb5e797, 0xf47fc0ab),
        rgba(0xbbb6ff9c, 0xe4ddff58, 0xffdaffa3, 0xffb1e698),
        0xff250f4a.toInt(), 0xffe4b4ff.toInt(), 0xfffae5ff.toInt(),
        0xff8a80fa.toInt(), 0xffce71c9.toInt(), 0xff160a34.toInt(),
    ),
}

/** One reusable native renderer per alarm. Coordinates are in the 387 × 786 design space. */
internal class ShomWave(private val palette: ShomPalette) {
    private companion object {
        const val WIDTH = 387f
        const val CENTER = WIDTH / 2f
        const val COUNT = 64
        const val STEP = (WIDTH + 12f) / COUNT
    }

    // Both controls and their shadow need to track the *current* crest, including the rebound.
    var textY = 694f
        private set
    var arrowY = 660f
        private set

    private val path = Path()
    private val x = FloatArray(COUNT + 1) { it * STEP - 6f }
    private val k = FloatArray(COUNT + 1) { x[it] / WIDTH }
    private val centerLift = FloatArray(COUNT + 1) { 28f * bell((x[it] - CENTER) / 97f) }
    private val surface = FloatArray(COUNT + 1)
    private val flow = FloatArray(COUNT + 1)
    private val line = FloatArray(COUNT + 1)
    private val secondLine = FloatArray(COUNT + 1)

    private val edge = across(palette.edge).stroke(2.1f).apply { setShadowLayer(14f, 0f, 0f, palette.halo) }
    private val exitReflectionMatrix = Matrix()
    private val exitReflectionGradient = LinearGradient(-1f, 0f, 1f, 0f,
        intArrayOf(palette.reflected.alpha(0), palette.halo, 0xfffff8ea.toInt(), palette.reflected.alpha(0)),
        floatArrayOf(0f, .39f, .57f, 1f), Shader.TileMode.CLAMP)
    private val exitReflection = paint(exitReflectionGradient).stroke(2.6f).apply {
        setShadowLayer(8f, 0f, 0f, palette.halo)
    }
    private val rear = across(palette.rear).shadow(18f, -3f)
    private val rearLine = solid(palette.reflected.alpha(0xb5)).stroke(1f)
    private val depthMatrix = Matrix()
    private val depthShader = LinearGradient(0f, 0f, 0f, 1f, palette.depth,
        floatArrayOf(0f, .15f, .34f, .56f, .79f, 1f), Shader.TileMode.CLAMP)
    private val water = paint(depthShader).shadow(12f, -3f)
    private val washLeft = glow(palette.wash[0])
    private val washTip = glow(palette.wash[1])
    private val washRight = glow(palette.wash[2])
    private val reflection = glow(palette.reflected.alpha(0xd0))
    private val deepRight = glow(palette.lowerB.alpha(0x6b))
    private val deepLeft = glow(palette.lower.alpha(0x4d))
    private val band = across(intArrayOf(palette.reflected.alpha(0x30), palette.ink.alpha(0x0e),
        palette.lowerB.alpha(0x48)), floatArrayOf(0f, .55f, 1f)).shadow(19f, 4f)
    private val bandLine = across(intArrayOf(palette.reflected.alpha(0x78), palette.reflected.alpha(0x03),
        palette.reflected.alpha(0x33)), floatArrayOf(0f, .61f, 1f)).stroke(.85f)
    private val bend = across(intArrayOf(palette.lower.alpha(0x56), palette.ink.alpha(0x3a),
        palette.lowerB.alpha(0x24)), floatArrayOf(0f, .55f, 1f)).shadow(19f, 2f)
    private val bendLine = across(intArrayOf(palette.reflected.alpha(0x39), palette.reflected.alpha(0x12))).stroke(.88f)
    private val middle = across(intArrayOf(palette.lower.alpha(0xaa), palette.lower.alpha(0x3a),
        palette.lowerB.alpha(0x14), palette.lowerB.alpha(0xaa)), floatArrayOf(0f, .26f, .56f, 1f)).shadow(14f, -4f)
    private val middleLine = across(intArrayOf(palette.reflected.alpha(0x66), 0xffffff, 0xffffff,
        palette.reflected.alpha(0x55)), floatArrayOf(0f, .32f, .69f, 1f)).stroke(.7f)
    private val floor = across(intArrayOf(palette.lower.alpha(0x80), palette.ink.alpha(0x56),
        palette.lowerB.alpha(0x91)), floatArrayOf(0f, .65f, 1f)).shadow(10f, -1f)
    private val floorFront = solid(palette.ink.alpha(0x5e)).shadow(9f, -2f)
    private val floorLine = across(intArrayOf(palette.reflected.alpha(0x66), 0x09fff0fc,
        palette.reflected.alpha(0x49)), floatArrayOf(0f, .46f, 1f)).stroke(.75f)
    private val foam = across(palette.foam).shadow(12f, 6f)
    private val ribbonLine = across(rgba(0xfffbf9cc, 0xfffcf22d, 0xfff9f329, 0xfff1f8c0),
        floatArrayOf(0f, .32f, .63f, 1f)).stroke(.9f)
    private val rippleLine = solid(0x47fff9ee).stroke(.9f)
    private val innerLine = solid(0x86fffbed.toInt()).stroke(1.1f)
    private val wideLine = solid(0x41fffbea).stroke(9f)
    private val tailLine = solid(palette.reflected.alpha(0x6c)).stroke(1.35f)
    private val labelShadow = paint(RadialGradient(0f, 0f, 1f,
        intArrayOf(palette.shade.alpha(0xd8), palette.shade.alpha(0x95), palette.shade.alpha(0)),
        floatArrayOf(0f, .56f, 1f), Shader.TileMode.CLAMP))
    private val bubble = solid(palette.reflected)
    private val bubbleRim = solid(0xffffffed.toInt()).stroke(.52f)
    private val drop = paint(LinearGradient(0f, -1f, 0f, 1f,
        intArrayOf(0xfff6ffff.toInt(), palette.depth[1], palette.depth[3]),
        floatArrayOf(0f, .4f, 1f), Shader.TileMode.CLAMP))
    private val dropRim = solid(0xfffff9ed.toInt()).stroke(.5f)

    fun draw(
        canvas: Canvas, seconds: Float, drag: Float, pressed: Float, exit: Float,
        focus: Float, swell: Float, reduced: Boolean,
    ) {
        val t = if (reduced) 0f else seconds
        val progress = if (reduced) 0f else exit
        val rebound = if (reduced) 0f else swell
        val pull = unit(drag / 115f)
        val squeeze = unit(-drag / 32f)
        val launch = smooth(progress / .32f)
        val travel = smooth(progress)
        val energy = unit(.24f * pressed + .87f * pull + .36f * squeeze + abs(rebound) * .012f + launch)
        val point = mix(CENTER, focus, unit(pressed + pull * 2f + squeeze + abs(rebound) * .045f))
        val peak = mix(point, CENTER, launch * .45f)
        val phase = t * 2.25f + progress * 3.3f
        // Only the finger-shaped bulge saturates. The base translates by the entire drag.
        val stretch = 108f * (1f - exp(-max(0f, drag) / 101f))
        val base = 654f - drag + .31f * stretch - 86f * launch - 53f * smooth((drag - 425f) / 200f)
        val origin = base - 22f
        val tail = 796f + 102f * travel
        val highestLabelPoint = sample(phase, peak, stretch, base, tail, energy, launch, travel,
            pressed, rebound - 14f * squeeze)
        val naturalY = 694f - drag + .54f * stretch - launch * 90f - rebound * .32f
        textY = max(max(65f, naturalY), max(highestLabelPoint + 43f, surface[COUNT / 2] + 59f))
        val tip = min(textY - 33f, surface[COUNT / 2] + 29f)
        arrowY = max(29f, mix(tip, textY - 34f, smooth(drag / 72f))) - 2.2f * sin(t * 4.8f)

        for (i in x.indices) {
            line[i] = surface[i] - 5f + (10f + 15f * energy) * sin(k[i] * 9.1f - phase - .75f)
            secondLine[i] = flow[i] - 6f
        }
        canvas.sheet(line, secondLine, rear)
        canvas.strand(line, rearLine)

        val start = origin - 76f * energy
        depthMatrix.setScale(1f, tail - start)
        depthMatrix.postTranslate(0f, start)
        depthShader.setLocalMatrix(depthMatrix)
        canvas.sheet(surface, flow, water)
        canvas.withClip(path) {
            light(2f, origin + 33f, 165f, washLeft)
            light(peak, origin - stretch * .58f - 4f, 125f, washTip)
            light(383f, origin + 40f, 172f, washRight)
            light(peak, origin - stretch * .45f - 28f, 84f, reflection)
            val depth = smooth((drag - 70f) / 320f)
            if (depth > .01f) deepBands(this, depth, origin, tail, phase)
            shallowBands(this, phase, energy, depth)
            light(CENTER, textY + 8f, 194f * (1f + pull * .44f), labelShadow, 194f * (.42f + pull * .22f))
            if (progress > .05f) {
                for (i in x.indices) line[i] = flow[i] - 9f - 7f * sin(k[i] * 11f + phase)
                strand(line, tailLine)
            }
            if (!reduced) bubbles(this, phase, t, tail)
        }
        canvas.strand(surface, edge)
        if (progress > 0f && progress < .86f) {
            val travel = smooth(progress / .75f)
            exitReflectionMatrix.setScale(116f,1f)
            exitReflectionMatrix.postTranslate(mix(-22f, WIDTH + 14f, travel),0f)
            exitReflectionGradient.setLocalMatrix(exitReflectionMatrix)
            exitReflection.alpha = (235f * smooth(progress / .14f) *
                (1f - smooth((progress - .42f) / .44f))).roundToInt()
            canvas.strand(surface, exitReflection)
        }
        val spread = unit(pull * 1.25f + launch)
        if (!reduced && spread > .02f) droplets(canvas, peak, spread, t, progress)
    }

    private fun sample(
        phase: Float, peak: Float, stretch: Float, base: Float, tail: Float, energy: Float,
        launch: Float, travel: Float, pressed: Float, rebound: Float,
    ): Float {
        var labelBoundary = Float.NEGATIVE_INFINITY
        val strength = stretch * .49f + pressed * 8f + launch * 73f
        for (i in x.indices) {
            val distance = x[i] - peak
            val radius = abs(distance)
            val current = sin(k[i] * 7.2f + phase) * 5.6f + sin(k[i] * 12.7f - phase * .82f) * 3.4f
            val finger = strength * bell(distance / (71f + 34f * launch))
            val crest = energy * (19f * sin(radius / 39f - phase * .87f) + 11f * sin(x[i] / 57f + phase))
            val bounce = rebound * cos(radius / 35f) * bell(distance / 167f)
            val y = base - centerLift[i] - 1.5f * current - finger - crest - bounce
            // A hard downward throw should leave water behind the arrow and label.
            val dip = max(0f, y - 660f)
            surface[i] = y - dip * dip / (26f + dip)
            flow[i] = if (travel == 0f) tail else tail + travel * (
                46f * sin(k[i] * 7.2f + phase) + 24f * sin(k[i] * 13.8f - 2f * phase) +
                    78f * bell((distance + 40f) / 36f))
            if (abs(x[i] - CENTER) < 101f) labelBoundary = max(labelBoundary, surface[i])
        }
        return labelBoundary
    }

    private fun deepBands(canvas: Canvas, depth: Float, origin: Float, tail: Float, phase: Float) {
        val opacity = (depth * 255).roundToInt()
        deepRight.alpha = opacity
        deepLeft.alpha = opacity
        band.alpha = opacity
        bandLine.alpha = opacity
        bend.alpha = opacity
        bendLine.alpha = opacity
        canvas.light(366f, origin + 193f, 236f, deepRight)
        canvas.light(40f, tail - 230f, 269f, deepLeft)
        for (i in x.indices) {
            line[i] = mix(surface[i], flow[i], .42f) + 42f * sin(k[i] * 5f + phase * .39f)
            secondLine[i] = mix(surface[i], flow[i], .79f) + 38f * sin(k[i] * 5.45f + phase * .52f)
        }
        canvas.sheet(line, flow, band)
        canvas.strand(line, bandLine)
        canvas.sheet(secondLine, flow, bend)
        canvas.strand(secondLine, bendLine)
    }

    private fun shallowBands(canvas: Canvas, phase: Float, energy: Float, depth: Float) {
        for (i in x.indices) {
            line[i] = mix(surface[i], flow[i], .66f) + (20f + depth * 32f) * sin(k[i] * 6f - phase * .42f)
        }
        canvas.sheet(line, flow, middle)
        canvas.strand(line, middleLine)
        for (i in x.indices) {
            line[i] = flow[i] - 27f - 19f * sin(k[i] * 6.3f + phase * .51f) - 13f * energy
            secondLine[i] = flow[i] - 10f - 19f * cos(k[i] * 7.45f - phase * .4f)
        }
        canvas.sheet(line, flow, floor)
        canvas.sheet(secondLine, flow, floorFront)
        canvas.strand(line, floorLine)
        for (i in x.indices) {
            line[i] = surface[i] + 8f + (11f + energy * 16f) * (1f + sin(k[i] * 8.6f + phase))
        }
        canvas.sheet(surface, line, foam)
        canvas.strand(line, ribbonLine)
        for (i in x.indices) {
            line[i] = surface[i] + 13f + 12f * sin(k[i] * 10f - phase * .8f)
            secondLine[i] = surface[i] + 4.6f + 3.8f * cos(k[i] * 8f + phase * .69f)
        }
        canvas.strand(line, rippleLine)
        canvas.strand(secondLine, innerLine)
        canvas.strand(surface, wideLine)
    }

    private fun bubbles(canvas: Canvas, phase: Float, t: Float, tail: Float) {
        for (i in 0 until 22) {
            val start = 5 + (i * 97) % 375
            val fraction = (t * (.15f + .016f * (i % 5)) + i * .297f) % 1f
            val cx = start + 6f * sin(phase * i * .09f + i)
            val top = surface[((start + 6) / STEP).roundToInt()]
            val cy = top + (1f - fraction) * (tail - top)
            if (abs(cx - CENTER) < 124f && abs(cy - textY) < 56f) continue
            val radius = .6f + (i % 5) * .33f
            val fade = sin(fraction * PI.toFloat()) * .53f
            bubble.alpha = (fade * 0x52).roundToInt()
            bubbleRim.alpha = (fade * 0xcc).roundToInt()
            canvas.drawCircle(cx, cy, radius, bubble)
            canvas.drawCircle(cx, cy, radius, bubbleRim)
        }
    }

    private fun droplets(canvas: Canvas, peak: Float, spread: Float, t: Float, progress: Float) {
        for (i in 0 until 8) {
            val side = if (i % 2 == 0) 1f else -1f
            val u = (.29f + i * .103f + t * .5f + progress * .92f) % 1f
            val cx = peak + side * (27f + i * 6f + spread * 52f * u)
            if (cx < 2f || cx > WIDTH - 2f) continue
            val fade = spread * sin(PI.toFloat() * u)
            val cy = surface[((cx + 6f) / STEP).roundToInt()] - 5f - fade * (15f + i * 4f)
            val radius = (1.5f + (i % 3) * 1.13f) * spread
            drop.alpha = (fade * 255).roundToInt()
            dropRim.alpha = (fade * 0xb5).roundToInt()
            dropRim.strokeWidth = .5f / radius
            canvas.withTranslation(cx, cy) {
                rotate(side * 22.9183f)
                scale(radius, radius * 1.32f)
                drawCircle(0f, 0f, 1f, drop)
                drawCircle(0f, 0f, 1f, dropRim)
            }
        }
    }

    // Each layer uses the same quadratic midpoints as the interactive reference.
    private fun trace(y: FloatArray, backwards: Boolean) {
        val start = if (backwards) COUNT else 0
        val step = if (backwards) -1 else 1
        if (backwards) path.lineTo(x[start], y[start]) else path.moveTo(x[start], y[start])
        for (n in 1 until COUNT) {
            val i = start + n * step
            val next = i + step
            path.quadTo(x[i], y[i], (x[i] + x[next]) * .5f, (y[i] + y[next]) * .5f)
        }
        val end = if (backwards) 0 else COUNT
        path.lineTo(x[end], y[end])
    }

    private fun Canvas.sheet(top: FloatArray, bottom: FloatArray, paint: Paint) {
        path.rewind()
        trace(top, false)
        trace(bottom, true)
        path.close()
        drawPath(path, paint)
    }

    private fun Canvas.strand(y: FloatArray, paint: Paint) {
        path.rewind()
        trace(y, false)
        drawPath(path, paint)
    }

    private fun Canvas.light(cx: Float, cy: Float, radius: Float, paint: Paint, radiusY: Float = radius) {
        withSave {
            translate(cx, cy)
            scale(radius, radiusY)
            drawRect(-1f, -1f, 1f, 1f, paint)
        }
    }

    private fun glow(color: Int) = paint(RadialGradient(0f, 0f, 1f, color, color.alpha(0), Shader.TileMode.CLAMP))
    private fun across(colors: IntArray, stops: FloatArray? = null) =
        paint(LinearGradient(0f, 0f, WIDTH, 0f, colors, stops, Shader.TileMode.CLAMP))

    private fun solid(argb: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = argb }
    private fun paint(gradient: Shader) = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply { shader = gradient }
    private fun Paint.stroke(width: Float) = apply {
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeJoin = Paint.Join.ROUND
    }

    private fun Paint.shadow(radius: Float, dy: Float) = apply {
        setShadowLayer(radius, 0f, dy, palette.shade.alpha(0xac))
    }

    private fun mix(a: Float, b: Float, fraction: Float) = a + (b - a) * fraction
    private fun bell(value: Float) = exp(-value * value)
    private fun unit(value: Float) = value.coerceIn(0f, 1f)
    private fun smooth(value: Float): Float {
        val p = unit(value)
        return p * p * (3f - 2f * p)
    }
}
