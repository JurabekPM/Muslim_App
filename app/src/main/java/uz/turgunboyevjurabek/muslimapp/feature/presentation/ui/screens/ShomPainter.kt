package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withSave
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import uz.turgunboyevjurabek.muslimapp.R

/** Text and symbols keep their aspect ratio while the wave spans the full screen. */
internal class ShomPainter(
    context: Context, private val title: String, private val time: String, private val region: String,
    private val action: String, private val hint: String, private val release: String,
    private val palette: ShomPalette, private val locale: Locale, private val fontScale: Float,
) {
    private val wave = ShomWave(palette)
    private val bold = ResourcesCompat.getFont(context, R.font.nunito_bold)
    private val extra = ResourcesCompat.getFont(context, R.font.nunito_extrabold)
    private val text = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val pin = Path().apply {
        moveTo(0f, 8f)
        cubicTo(-2f, 6f, -6f, 2f, -6f, -1f)
        arcTo(-6f, -7f, 6f, 5f, 180f, 180f, false)
        cubicTo(6f, 2f, 2f, 6f, 0f, 8f)
    }
    private val symbol = Path()
    private val accent = palette.edge[1]
    private val lineLight = LinearGradient(0f, 0f, 36f, 0f, palette.reflected,
        palette.reflected and 0x00FFFFFF, Shader.TileMode.CLAMP)
    private var lastSecond = -1L
    private var countdown = ""
    private var layoutWidth = 0f
    private var city = region
    private var cityWidth = 0f
    private var titleWidth = 0f
    private var titleSize = 0f
    private var citySize = 0f
    private var actionSize = 0f
    private var hintSize = 0f

    private fun font(type: Typeface?, size: Float, spacing: Float = 0f) {
        text.typeface = type
        text.textSize = size
        text.letterSpacing = spacing / size
    }

    private fun fit(label: String, type: Typeface?, size: Float, spacing: Float, maxWidth: Float): Float {
        font(type, size, spacing)
        return size * min(1f, maxWidth / text.measureText(label).coerceAtLeast(1f))
    }

    private fun measure(width: Float) {
        if (layoutWidth == width) return
        layoutWidth = width
        val scale = fontScale.coerceIn(.95f, 1.14f)
        titleSize = fit(title, extra, 68f * scale, -2.4f, width - 68f)
        font(extra, titleSize, -2.4f)
        titleWidth = text.measureText(title)
        citySize = fit(region, bold, 18f * scale, -.2f, width - 62f).coerceAtLeast(13f)
        font(bold, citySize, -.2f)
        city = TextUtils.ellipsize(region, text, width - 62f, TextUtils.TruncateAt.END).toString()
        cityWidth = text.measureText(city)
        actionSize = fit(action, extra, 24f * scale, -.58f, width - 32f)
        hintSize = min(fit(hint, bold, 15f * scale, -.12f, width - 32f),
            fit(release, bold, 15f * scale, -.12f, width - 32f))
    }

    fun draw(canvas: Canvas, width: Float, height: Float, top: Int, bottom: Int, state: ShomSession, reduced: Boolean) {
        if (height <= 0f || width <= 0f) return
        val sx = width / 387f
        val sy = height / 786f
        val unit = min(sx, sy * 1.28f)
        measure(width / unit)
        val drag = state.drag
        val exit = state.exit
        val slide = ShomMotion.exitShift(exit, reduced) * sy
        val opacity = ShomMotion.panelAlpha(exit, reduced)
        val header = ShomMotion.headerAlpha(drag, if (reduced) 0f else exit) * if (reduced) opacity else 1f
        val timer = ShomMotion.timerAlpha(drag, if (reduced) 0f else exit) * if (reduced) opacity else 1f
        if (header > 0f) canvas.withSave {
            val baseline = maxOf(182f * sy, top + (titleSize + 12f) * unit)
            translate(width / 2f, baseline - slide - drag * .26f * sy)
            scale(unit, unit)
            drawHeading(header, sy / unit)
        }
        if (timer > 0f && state.remaining >= 0) canvas.withSave {
            translate(width / 2f, (573f - maxOf(drag * 1.3f, drag * .4f)) * sy - slide)
            scale(unit, unit)
            drawTimer(state.seconds, (state.remaining + 999) / 1000, timer)
        }
        if (opacity <= 0f) return
        val checkpoint = if (opacity < 1f) canvas.saveLayerAlpha(
            0f, 0f, width, height, (255 * opacity).roundToInt()
        ) else canvas.save()
        canvas.translate(0f, -slide)
        canvas.withSave {
            scale(sx, sy)
            wave.draw(this, state.seconds, drag, state.pressure, exit, state.focus, state.swell, reduced)
        }
        canvas.translate(width / 2f, 0f)
        val arrowY = maxOf(wave.arrowY * sy, top + 12f * unit)
        val bottomLimit = height - bottom - 40f * unit
        val textY = min(bottomLimit, maxOf(arrowY + 30f * unit, wave.textY * sy))
        drawControls(canvas, unit, textY, min(arrowY, textY - 30f * unit), state, reduced)
        canvas.restoreToCount(checkpoint)
    }

    private fun Canvas.drawHeading(alpha: Float, ratio: Float) {
        val edge = titleWidth / 2f + 9f
        val length = min(36f, layoutWidth / 2f - edge - 6f)
        if (length > 0f) {
            fill.shader = lineLight
            fill.alpha = (194 * alpha).roundToInt()
            repeat(2) { side ->
                withSave {
                    if (side == 1) scale(-1f, 1f)
                    translate(edge, -titleSize * .34f)
                    scale(length / 36f, 1f)
                    drawRect(0f, 0f, 36f, 1f, fill)
                }
            }
            fill.shader = null
        }
        font(extra, titleSize, -2.4f)
        text.color = accent
        text.alpha = (255 * alpha).roundToInt()
        drawText(title, 0f, 0f, text)
        val clockY = maxOf(76f * ratio, 63f)
        font(extra, 54f, -1.45f)
        text.color = Ivory
        text.alpha = (255 * alpha).roundToInt()
        drawText(time, 0f, clockY, text)
        if (city.isNotBlank()) {
            val cityY = clockY + maxOf(43f * ratio, citySize + 14f)
            stroke.color = accent
            stroke.alpha = text.alpha
            stroke.strokeWidth = 1.6f
            withSave {
                translate(-cityWidth / 2f - 6f, cityY - 7f)
                drawPath(pin, stroke)
                drawCircle(0f, -1f, 2f, stroke)
            }
            font(bold, citySize, -.2f)
            drawText(city, 10f, cityY, text)
        }
    }

    private fun Canvas.drawTimer(t: Float, left: Long, alpha: Float) {
        if (left != lastSecond) {
            countdown = String.format(locale, "%02d:%02d", left / 60, left % 60)
            lastSecond = left
        }
        fill.color = palette.ink
        fill.alpha = (205 * alpha).roundToInt()
        drawRoundRect(-55f, -17f, 55f, 17f, 17f, 17f, fill)
        stroke.color = palette.reflected
        stroke.alpha = (82 * alpha).roundToInt()
        stroke.strokeWidth = 1f
        drawRoundRect(-55f, -17f, 55f, 17f, 17f, 17f, stroke)
        fill.color = accent
        fill.alpha = (255 * alpha).roundToInt()
        for (i in 0..8) {
            val half = 1f + (.25f + .25f * sin(i * 1.8f + t * 11f)) * (13f - kotlin.math.abs(4 - i) * 2.3f)
            val x = -43f + i * 4.35f
            drawRoundRect(x, -half, x + 2f, half, 1f, 1f, fill)
        }
        font(bold, 15f)
        text.color = Ivory
        text.alpha = fill.alpha
        drawText(countdown, 22f, 5.5f, text)
    }

    private fun drawControls(
        canvas: Canvas, unit: Float, textY: Float, arrowY: Float, state: ShomSession, reduced: Boolean,
    ) {
        val exit = if (reduced) 0f else state.exit
        if (exit > .4f) return
        canvas.withSave {
            translate(0f, arrowY)
            scale(unit, unit)
            val ready = state.armed || exit > 0f
            stroke.color = Ivory
            stroke.alpha = ((1f - ShomMotion.smooth(exit * 2.5f)) * 255).roundToInt()
            stroke.strokeWidth = if (ready) 3.14f else 2.9f
            stroke.setShadowLayer(7f, 0f, 1.5f, palette.ink)
            symbol.rewind()
            if (ready) {
                symbol.moveTo(-9.5f, 0f)
                symbol.lineTo(-2.85f, 6.65f)
                symbol.lineTo(10.45f, -7.6f)
            } else {
                symbol.moveTo(-8f, 1f)
                symbol.lineTo(0f, -6f)
                symbol.lineTo(8f, 1f)
                symbol.moveTo(-8f, 9f)
                symbol.lineTo(0f, 2f)
                symbol.lineTo(8f, 9f)
            }
            drawPath(symbol, stroke)
            stroke.clearShadowLayer()
        }
        canvas.withSave {
            translate(0f, textY)
            val size = unit * (1f - state.pressure * .024f)
            scale(size, size)
            font(extra, actionSize, -.58f)
            text.setShadowLayer(5.5f, 0f, 2f, palette.ink)
            text.color = Color.WHITE
            text.alpha = ((1f - ShomMotion.smooth(exit * 3.1f)) * 255).roundToInt()
            drawText(action, 0f, 4f, text)
            if (exit == 0f) {
                font(bold, hintSize, -.12f)
                text.color = 0xFFFFFAF8.toInt()
                drawText(if (state.armed) release else hint, 0f, 31f, text)
            }
            text.clearShadowLayer()
        }
    }

    private companion object {
        val Ivory = 0xFFFFF8EF.toInt()
    }
}
