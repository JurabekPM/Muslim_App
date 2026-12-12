package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerReminders
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderNotifications
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderStatus
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.label
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderSettings
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.WaveColor
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.localizedBaseName
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.scheduleZone
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.appLocale

@Composable
internal fun AlarmStyleScreen(reminders: PrayerReminders, onBack: () -> Unit) {
    val status by reminders.status.collectAsStateWithLifecycle()
    val settings by reminders.settings.collectAsStateWithLifecycle()
    AlarmStyleEditor(settings, status, onBack) { wave, color ->
        reminders.setLockStyle(wave, color)
        onBack()
    }
}

@Composable
internal fun AlarmStyleEditor(
    initial: ReminderSettings,
    status: ReminderStatus?,
    onBack: () -> Unit,
    onSave: (Boolean, WaveColor) -> Unit,
) {
    var wave by rememberSaveable { mutableStateOf(initial.useShom) }
    var color by rememberSaveable { mutableStateOf(initial.waveColor) }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("alarm-style-back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
            }
            Text(stringResource(R.string.alarm_lock_style), style = MaterialTheme.typography.headlineSmall)
        }
        val options: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier.verticalScroll(rememberScrollState()).padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StyleOptions(wave) { wave = it }
                AnimatedVisibility(wave) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        WaveOptions(color) { color = it }
                    }
                }
                Button(onClick = { onSave(wave, color) },
                    modifier = Modifier.testTag("alarm-style-save").fillMaxWidth().heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(18.dp)).background(sunsetButton), shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = SunsetInk)) {
                    Text(stringResource(R.string.alarm_style_save), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth > maxHeight && maxWidth >= 480.dp) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    StylePreview(wave, color, status, Modifier.weight(.85f))
                    options(Modifier.weight(1.15f))
                }
            } else {
                val limit = maxHeight * .55f
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    StylePreview(wave, color, status, Modifier.weight(1f).fillMaxWidth())
                    options(Modifier.heightIn(max = limit).widthIn(max = 480.dp))
                }
            }
        }
    }
}

@Composable
private fun StylePreview(wave: Boolean, color: WaveColor, status: ReminderStatus?, modifier: Modifier) {
    val glow by animateColorAsState(if (wave) Color(color.palette.lower) else Color(0xFF348FD8),
        label = "Preview glow")
    val description = stringResource(R.string.alarm_preview_label)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.weight(1f).fillMaxWidth().background(Brush.radialGradient(listOf(
            glow.copy(alpha = .26f), Color.Transparent))).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center) {
            val shape = RoundedCornerShape(12)
            BoxWithConstraints(Modifier.heightIn(max = 610.dp).aspectRatio(387f / 786f)
                .testTag("alarm-style-preview").semantics { contentDescription = description }
                .shadow(10.dp, shape).clip(shape).background(SunsetPlum)
                .border(1.dp, Color.White.copy(alpha = .32f), shape)
                .consumeWindowInsets(WindowInsets.safeDrawing)) {
                // Draw the real alarm faces at the reference phone scale, independent of the host insets.
                val scale = constraints.maxWidth / 387f
                if (scale > 0f) {
                    val density = Density(scale, LocalDensity.current.fontScale)
                    CompositionLocalProvider(LocalDensity provides density) {
                        key(wave, color) { AlarmSample(wave, color, status) }
                    }
                }
            }
        }
        Text(stringResource(R.string.alarm_preview_hint), Modifier.padding(bottom = 8.dp),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center)
    }
}

// The sample owns its countdown and gesture callbacks. It cannot reach the live alarm service.
@Composable
private fun AlarmSample(wave: Boolean, color: WaveColor, status: ReminderStatus?) {
    var ended by remember { mutableStateOf(false) }
    if (ended) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(painterResource(if (wave) R.drawable.shom_sky else R.drawable.reminder_shom),
                null, Modifier.matchParentSize(), contentScale = ContentScale.Crop, alpha = .55f)
            Button(onClick = { ended = false }, modifier = Modifier.testTag("alarm-style-replay"),
                colors = ButtonDefaults.buttonColors(containerColor = SunsetIvory, contentColor = SunsetInk)) {
                Icon(Icons.Default.PlayArrow, null)
                Text(stringResource(R.string.alarm_preview_replay), style = MaterialTheme.typography.titleLarge)
            }
        }
        return
    }
    val next = status?.next
    val title = stringResource(next?.prayer?.label ?: R.string.alarm_test_short)
    val time = next?.time ?: remember { LocalTime.now(scheduleZone).format(DateTimeFormatter.ofPattern("HH:mm")) }
    val region = status?.region?.localizedBaseName(appLocale()).orEmpty()
    val deadline = remember { SystemClock.elapsedRealtime() + ReminderNotifications.DURATION_MS }
    if (wave) {
        ShomAlarmFace(title, time, region, deadline, active = true, stop = {}, finish = { ended = true },
            palette = color.palette, preview = true)
    } else {
        LaunchedEffect(deadline) {
            delay((deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0))
            ended = true
        }
        AlarmFace(title, time, region, deadline, finish = { ended = true }, stop = {})
    }
}
