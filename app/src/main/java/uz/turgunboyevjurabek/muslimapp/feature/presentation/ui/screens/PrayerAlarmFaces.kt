package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberSunsetProgressPhase
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.appLocale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.pressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPressScale

private val IceBlue = Color(0xFFA9DDFF)
private val CardRim = Brush.linearGradient(listOf(
    Color(0xBBD8FAFF), Color(0xFFBEF4FF), Color(0x47AFDEFF), Color(0x3082A7D7), Color(0x9635B3FF),
))
private val LensRim = Brush.linearGradient(listOf(Color.White, Color(0x6AA9DAFF), Color(0x39BBEAFF)))

@Composable
internal fun AlarmCard(title: String, time: String, region: String, deadline: Long, stop: () -> Unit) {
    val phase = rememberSunsetProgressPhase(4100)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cardWidth = maxWidth
        val narrow = cardWidth < 330.dp
        val largeText = LocalDensity.current.fontScale > 1.25f
        val shape = RoundedCornerShape(if (narrow) 26.dp else 31.dp)
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (narrow) 90.dp else 98.dp)
                .cardLight(phase).clip(shape).cardGlass(phase).border(1.dp, CardRim, shape)
                .padding(horizontal = if (narrow) 11.dp else 15.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (narrow) 8.dp else 12.dp),
        ) {
            if (cardWidth >= 282.dp) CardBell(phase, if (narrow) 43.dp else 52.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                BasicText(title, style = TextStyle(color = Color.White, fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-.5f).sp), maxLines = if (largeText) 2 else 1,
                    overflow = TextOverflow.Ellipsis, autoSize = TextAutoSize.StepBased(13.sp, 18.sp))
                BasicText(listOf(time, region).filter(String::isNotBlank).joinToString(" · "),
                    style = TextStyle(color = Color(0xFFEDF7FF)), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    autoSize = TextAutoSize.StepBased(12.sp, 14.sp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    if (!largeText) AlarmWave(phase, IceBlue)
                    AlarmCountdown(deadline, IceBlue, TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold))
                }
            }
            StopAlarmButton(phase, stop, (cardWidth * .33f).coerceIn(102.dp, 135.dp), largeText)
        }
    }
}

// The transparent edges of the window carry the glow, while the center stays dark
// enough for light text over both bright apps and the home wallpaper.
private fun Modifier.cardLight(phase: State<Float>) = drawWithCache {
    val cyan = Brush.radialGradient(0f to Color(0xF252EBFF), .4f to Color(0x8B2ACDFF),
        1f to Color(0x001DCDFF), center = Offset.Zero, radius = 1f)
    val blue = Brush.radialGradient(0f to Color(0xFF40BDFF), .42f to Color(0xA42188FF),
        1f to Color(0x000E57FF), center = Offset.Zero, radius = 1f)
    onDrawBehind {
        val y = size.height - 5.dp.toPx()
        val pulse = drift(phase.value)
        val travel = drift(phase.value + .25f)
        gleam(cyan, size.width * (.21f + .065f * travel), y, size.width * .235f,
            (29f + 8f * pulse).dp.toPx(), .82f + .18f * pulse)
        gleam(blue, size.width * (.76f - .075f * travel), y, size.width * .28f,
            (29f - 8f * pulse).dp.toPx(), .82f - .18f * pulse)
    }
}

private fun Modifier.cardGlass(phase: State<Float>) = drawWithCache {
    val base = Brush.verticalGradient(listOf(Color(0xF01B3046), Color(0xEF0D1D32), Color(0xE6203C5E)))
    val cyan = Brush.radialGradient(listOf(Color(0xB24FCFFF), Color.Transparent), Offset.Zero, 1f)
    val blue = Brush.radialGradient(listOf(Color(0xE32A99FF), Color.Transparent), Offset.Zero, 1f)
    val sheen = Brush.radialGradient(listOf(Color(0x75E3FEFF), Color.Transparent), Offset.Zero, 1f)
    onDrawBehind {
        drawRect(base)
        val pulse = drift(phase.value + .25f)
        val shift = .075f * drift(phase.value)
        gleam(cyan, size.width * (.15f + shift), size.height, size.width * .32f, size.height * (1.15f + .28f * pulse))
        gleam(blue, size.width * (.82f - shift), size.height, size.width * .36f, size.height * (1.1f - .28f * pulse))
        // A narrow reflection travels the rim while the two soft pools of light breathe below.
        val reflection = size.width * (.5f + .4f * drift(phase.value))
        gleam(sheen, reflection, 0f, size.width * .35f, size.height * .26f)
        gleam(sheen, reflection, 1.dp.toPx(), size.width * .16f, 3.dp.toPx())
        gleam(sheen, size.width - reflection, size.height, size.width * .21f, 4.dp.toPx())
    }
}

private fun DrawScope.gleam(brush: Brush, x: Float, y: Float, rx: Float, ry: Float, alpha: Float = 1f) {
    translate(x, y) {
        scale(rx, ry, Offset.Zero) { drawCircle(brush, 1f, Offset.Zero, alpha) }
    }
}

@Composable
private fun CardBell(phase: State<Float>, diameter: Dp) {
    Box(Modifier.size(diameter).drawWithCache {
        val glow = Brush.radialGradient(listOf(Color(0xDD55CFFF), Color.Transparent), Offset.Zero, 1f)
        val lens = Brush.verticalGradient(listOf(Color(0xFF9DDAF6), Color(0xFF138BE0), Color(0xFF235BC8)))
        val shine = Brush.radialGradient(listOf(Color(0x9FFFFFFF), Color.Transparent), Offset.Zero, 1f)
        onDrawBehind {
            val pulse = drift(phase.value * 2)
            gleam(glow, center.x, center.y, size.width, size.height, .83f + .16f * pulse)
            drawCircle(lens)
            gleam(shine, center.x * .78f, 2.dp.toPx(), center.x * .66f, center.y * .31f)
        }
    }.border(1.dp, LensRim, CircleShape), contentAlignment = Alignment.Center) {
        Icon(Icons.Filled.Notifications, stringResource(R.string.alarm_ringing),
            Modifier.size(diameter * .6f).graphicsLayer {
                val cycle = phase.value * 2f % 1f
                rotationZ = if (cycle < .4f) 9f * drift(cycle * 6f) * (1f - cycle / .4f) else 0f
                transformOrigin = TransformOrigin(.5f, .14f)
            }, tint = Color.White)
    }
}

@Composable
internal fun AlarmCountdown(
    deadline: Long,
    color: Color = SunsetGold,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
) {
    val locale = appLocale()
    val seconds by produceState(remainingSeconds(deadline), deadline) {
        do {
            val left = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            value = (left + 999) / 1000
            if (left > 0) delay((left - 1) % 1000 + 1)
        } while (left > 0)
    }
    Text(String.format(locale, "%02d:%02d", seconds / 60, seconds % 60),
        color = color, style = textStyle.copy(fontFeatureSettings = "tnum"))
}

private fun remainingSeconds(deadline: Long) = ((deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0) + 999) / 1000

@Composable
private fun StopAlarmButton(phase: State<Float>, stop: () -> Unit, width: Dp, largeText: Boolean) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier.width(width).heightIn(min = 49.dp)
            .pressScale(rememberPressScale(interaction, bounce = true))
            .drawWithCache {
                val glow = Brush.radialGradient(listOf(Color(0xFA2EAAFF), Color.Transparent), Offset.Zero, 1f)
                onDrawBehind {
                    gleam(glow, center.x, center.y, size.width * .77f, size.height * .96f, .87f + .13f * drift(phase.value))
                }
            }
            .clip(CircleShape).drawWithCache {
                val body = Brush.verticalGradient(0f to Color(0xFF71C8FF), .33f to Color(0xFF087BDE),
                    .8f to Color(0xFF0065D1), 1f to Color(0xFF298FE3))
                val shine = Brush.radialGradient(listOf(Color(0xD4D8FAFF), Color.Transparent), Offset.Zero, 1f)
                onDrawBehind {
                    drawRect(body)
                    val shift = .25f * drift(phase.value)
                    gleam(shine, size.width * (.28f + shift), 0f, size.width * .66f, size.height * .34f)
                    gleam(shine, size.width * (.76f - shift), size.height, size.width * .41f, size.height * .2f, .78f)
                }
            }.border(1.dp, LensRim, CircleShape)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = stop)
            .padding(horizontal = 7.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!largeText) Box(Modifier.size(10.dp).background(Color.White, RoundedCornerShape(2.dp)))
        val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        BasicText(stringResource(R.string.alarm_stop), maxLines = 1,
            style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = (-.3f).sp),
            autoSize = TextAutoSize.StepBased((11f / scale).sp, 15.sp))
    }
}

@Composable
internal fun AlarmWave(phase: State<Float>, color: Color = SunsetGold) {
    Canvas(Modifier.size(32.dp, 18.dp)) {
        for (i in 0..10) {
            val x = 1.dp.toPx() + (size.width - 2.dp.toPx()) * i / 10
            val half = size.height * (.20f + .14f * drift(phase.value * 2 + i / 7f))
            drawLine(color, Offset(x, center.y - half), Offset(x, center.y + half), 1.6.dp.toPx(), StrokeCap.Round)
        }
    }
}
