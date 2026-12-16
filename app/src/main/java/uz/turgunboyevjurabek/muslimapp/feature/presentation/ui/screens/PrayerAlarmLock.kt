package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.WaveColor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerGlassRebound
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberSunsetProgressPhase

private val PrayerNameFont = FontFamily(Font(R.font.nunito_bold, FontWeight.Bold))
private val ClockFont = FontFamily(Font(R.font.alarm_digits, FontWeight(610)))

@Composable
internal fun AlarmFace(
    title: String, time: String, region: String, deadline: Long, color: WaveColor = WaveColor.Sunset,
    finish: () -> Unit, onStopBounds: (Rect) -> Unit = {}, exitProgress: State<Float>? = null, stop: () -> Unit,
) {
    val phase = rememberSunsetProgressPhase(6400)
    Box(Modifier.fillMaxSize()) {
        SunsetLandscape(color, Modifier.matchParentSize())
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
            val screenHeight = maxHeight
            // Keep gestures away from system navigation and let the controls measure first.
            if (maxWidth > maxHeight && maxWidth >= 480.dp) {
                val compact = maxHeight < 400.dp
                Row(Modifier.widthIn(max = 1000.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AlarmIdentity(title, time, region, phase, color.colors,
                        Modifier.weight(1f).prayerGlassRebound(exitProgress, .26f, .88f))
                    AlarmDismissControls(deadline, phase, stop, finish, screenHeight, color.colors,
                        Modifier.weight(1f), compact, onStopBounds)
                }
            } else {
                val compact = maxHeight < 600.dp
                Column(Modifier.widthIn(max = 480.dp).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    AlarmIdentity(title, time, region, phase, color.colors,
                        Modifier.fillMaxWidth().weight(1f).prayerGlassRebound(exitProgress, .31f, .88f))
                    AlarmDismissControls(deadline, phase, stop, finish, screenHeight, color.colors,
                        compact = compact, onStopBounds = onStopBounds)
                }
            }
        }
    }
}

@Composable
private fun AlarmIdentity(
    title: String, time: String, region: String, phase: State<Float>, colors: AlarmColors, modifier: Modifier,
) {
    val clock = remember(time, colors) {
        buildAnnotatedString {
            append(time)
            val separator = time.indexOf(':')
            if (separator >= 0) addStyle(SpanStyle(color = colors.reflection), separator, separator + 1)
        }
    }
    BoxWithConstraints(modifier, contentAlignment = Alignment.TopCenter) {
        // Scale the 390 dp reference down for short windows, leaving the stop button visible.
        val unit = minOf(maxWidth / 390f, maxHeight / 437f, 1.12.dp)
        val scale = unit.value
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(unit * 5))
            AlarmLine(AnnotatedString(stringResource(R.string.app_name)), 15f * scale,
                TextStyle(color = Color(0xDEEAEDFF), fontWeight = FontWeight.Medium),
                Modifier.height(unit * 24))
            Spacer(Modifier.height(unit * 61))
            GlassAlarmBell(phase, unit * 90, colors)
            Spacer(Modifier.height(unit * 30))
            Row(Modifier.height(unit * 88).padding(horizontal = unit * 12),
                horizontalArrangement = Arrangement.spacedBy(unit * 12, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically) {
                NameRule(unit, colors.highlight, reverse = false)
                AlarmLine(AnnotatedString(title), 68f * scale, TextStyle(
                    color = colors.highlight, fontFamily = PrayerNameFont, fontWeight = FontWeight.Bold,
                    letterSpacing = (-.05f).em, shadow = Shadow(colors.ink.copy(.65f), Offset(0f, 2f), 16f)
                ), Modifier.weight(1f, fill = false))
                NameRule(unit, colors.highlight, reverse = true)
            }
            Spacer(Modifier.height(unit * 6))
            AlarmLine(clock, 52f * scale, TextStyle(
                fontFamily = ClockFont, fontWeight = FontWeight(610), fontFeatureSettings = "pnum",
                color = SunsetIvory, letterSpacing = (-.025f).em
            ), Modifier.height(unit * 66))
            if (region.isNotBlank()) {
                Spacer(Modifier.height(unit * 10))
                Row(Modifier.height(unit * 30).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(unit * 5)) {
                    Icon(painterResource(R.drawable.ic_qibla_location), null,
                        Modifier.size(unit * 20), tint = colors.highlight)
                    AlarmLine(AnnotatedString(region), 18f * scale, TextStyle(
                        color = SunsetIvory, fontFamily = PrayerNameFont, fontWeight = FontWeight.Bold,
                        letterSpacing = (-.016f).em
                    ), Modifier.weight(1f, fill = false))
                }
            }
        }
    }
}

@Composable
private fun AlarmLine(text: AnnotatedString, size: Float, style: TextStyle, modifier: Modifier) {
    val maxSize = size.coerceAtLeast(10f)
    Box(modifier, contentAlignment = Alignment.Center) {
        BasicText(text, style = style.copy(textAlign = TextAlign.Center), maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = minOf(12f, maxSize).sp, maxFontSize = maxSize.sp))
    }
}

@Composable
private fun NameRule(unit: Dp, tint: Color, reverse: Boolean) {
    Spacer(Modifier.size(unit * 37, 1.dp).drawWithCache {
        val colors = listOf(Color.Transparent, tint.copy(alpha = .76f))
        val line = Brush.horizontalGradient(if (reverse) colors.reversed() else colors)
        onDrawBehind { drawRect(line) }
    })
}
