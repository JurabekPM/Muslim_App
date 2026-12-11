package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.os.SystemClock
import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.scheduleZone
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberSunsetProgressPhase
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.appLocale
import java.time.Instant
import java.time.format.DateTimeFormatter

@Composable
internal fun AlarmFace(title: String, time: String, region: String, occurredAt: Long, deadline: Long, stop: () -> Unit) {
    val phase = rememberSunsetProgressPhase(6400)
    val locale = appLocale()
    val date = remember(occurredAt, locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEddMMMM"), locale)
            .format(Instant.ofEpochMilli(occurredAt).atZone(scheduleZone)).uppercase(locale)
    }
    Box(Modifier.fillMaxSize()) {
        SunsetLandscape(phase, Modifier.matchParentSize())
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 18.dp),
            contentAlignment = Alignment.TopCenter) {
            val height = maxHeight
            Column(Modifier.widthIn(max = 480.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = height).padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_reminder_dome), null, Modifier.size(24.dp), tint = SunsetGold)
                    Text(stringResource(R.string.app_name), color = SunsetIvory, style = MaterialTheme.typography.titleSmall)
                }
                Spacer(Modifier.height((height * .035f).coerceIn(8.dp, 36.dp)))
                Box(Modifier.size(68.dp).drawBehind {
                    for (i in 0..1) {
                        val progress = (phase.value + i * .5f) % 1f
                        val opacity = .24f * drift(progress * .5f)
                        drawCircle(SunsetGold.copy(alpha = opacity),
                            radius = 26.dp.toPx() + progress * 8.dp.toPx(),
                            style = Stroke(width = .85.dp.toPx()))
                    }
                }, contentAlignment = Alignment.Center) { SunsetBell(phase, 54.dp) }
                Spacer(Modifier.height(14.dp))
                Text(date, color = SunsetIvory, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.3.sp)
                Text(time, color = SunsetIvory, fontWeight = FontWeight.Light,
                    fontSize = 78.sp, lineHeight = 88.sp, letterSpacing = (-2).sp)
                Text(title, color = SunsetIvory, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineMedium)
                Text(region, color = SunsetIvory, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.height(24.dp))
                ReminderGlass(phase, Modifier.fillMaxWidth(), radius = 26.dp, refractLandscape = true) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AlarmWave(phase)
                            Text(stringResource(R.string.alarm_ringing), Modifier.weight(1f),
                                color = SunsetIvory, style = MaterialTheme.typography.titleSmall)
                            AlarmCountdown(deadline)
                        }
                        StopAlarmButton(stop, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
internal fun AlarmCard(title: String, time: String, region: String, deadline: Long, stop: () -> Unit) {
    val phase = rememberSunsetProgressPhase(6400)
    ReminderGlass(phase, Modifier.fillMaxWidth(), radius = 26.dp) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SunsetBell(phase, 37.dp)
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = SunsetIvory)
                    Text(listOf(time, region).filter(String::isNotBlank).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = SunsetIvory)
                }
                AlarmCountdown(deadline)
            }
            HorizontalDivider(color = SunsetIvory.copy(alpha = .26f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                AlarmWave(phase)
                StopAlarmButton(stop)
            }
        }
    }
}

@Composable
private fun AlarmCountdown(deadline: Long) {
    val locale = appLocale()
    val seconds by produceState(remainingSeconds(deadline), deadline) {
        do {
            val left = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            value = (left + 999) / 1000
            if (left > 0) delay((left - 1) % 1000 + 1)
        } while (left > 0)
    }
    Text(String.format(locale, "%02d:%02d", seconds / 60, seconds % 60),
        color = SunsetGold, style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"))
}

private fun remainingSeconds(deadline: Long) = ((deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0) + 999) / 1000

@Composable
private fun StopAlarmButton(stop: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Button(onClick = stop, modifier = modifier.heightIn(min = 48.dp).clip(shape).background(sunsetButton),
        shape = shape, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = SunsetInk)) {
        Box(Modifier.size(10.dp).background(SunsetInk, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(9.dp))
        Text(stringResource(R.string.alarm_stop), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun AlarmWave(phase: State<Float>) {
    Canvas(Modifier.size(32.dp, 18.dp)) {
        for (i in 0..10) {
            val x = 1.dp.toPx() + (size.width - 2.dp.toPx()) * i / 10
            val half = size.height * (.20f + .14f * drift(phase.value * 2 + i / 7f))
            drawLine(SunsetGold, Offset(x, center.y - half), Offset(x, center.y + half), 1.6.dp.toPx(), StrokeCap.Round)
        }
    }
}
