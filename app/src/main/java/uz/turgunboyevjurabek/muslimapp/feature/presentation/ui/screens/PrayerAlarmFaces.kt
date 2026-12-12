package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.os.SystemClock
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberSunsetProgressPhase
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.appLocale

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
internal fun AlarmWave(phase: State<Float>, color: Color = SunsetGold) {
    Canvas(Modifier.size(32.dp, 18.dp)) {
        for (i in 0..10) {
            val x = 1.dp.toPx() + (size.width - 2.dp.toPx()) * i / 10
            val half = size.height * (.20f + .14f * drift(phase.value * 2 + i / 7f))
            drawLine(color, Offset(x, center.y - half), Offset(x, center.y + half), 1.6.dp.toPx(), StrokeCap.Round)
        }
    }
}
