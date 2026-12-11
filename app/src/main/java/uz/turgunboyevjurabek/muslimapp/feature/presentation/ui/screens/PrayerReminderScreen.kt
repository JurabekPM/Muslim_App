package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.Manifest
import android.app.NotificationManager
import android.os.SystemClock
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.net.toUri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.*
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.*
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.ScheduleCardColor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.ScheduleCardContent
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.*

@Composable
internal fun reminderSubtitle(s: ReminderSettings, status: ReminderStatus?): String {
    val next = status?.next
    return when {
        !s.enabled -> stringResource(R.string.reminder_off)
        status?.allowed == false -> stringResource(R.string.reminder_blocked)
        s.prayers.isEmpty() -> stringResource(R.string.reminder_select)
        next == null -> stringResource(R.string.reminder_no_times)
        else -> stringResource(R.string.reminder_next) + " · " + stringResource(next.prayer.label) + " " + next.time
    }
}

@Composable
internal fun PrayerReminderScreen(reminders: PrayerReminders, onBack: () -> Unit) {
    val s by reminders.settings.collectAsStateWithLifecycle()
    val status by reminders.status.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val previewDeadline by PrayerAlarmService.deadline.collectAsStateWithLifecycle()
    val secondsLeft by produceState(0, previewDeadline) {
        val deadline = previewDeadline ?: return@produceState
        do {
            value = ((deadline - SystemClock.elapsedRealtime() + 999) / 1000).coerceAtLeast(0).toInt()
            if (value > 0) kotlinx.coroutines.delay(200)
        } while (value > 0)
    }
    var fullScreenAllowed by remember { mutableStateOf(true) }
    var liveUpdatesAllowed by remember { mutableStateOf(true) }
    var previewRequest by rememberSaveable { mutableStateOf(false) }
    var previewAttempted by rememberSaveable { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        reminders.sync()
        if (granted && previewRequest) reminders.preview()
        previewRequest = false
    }
    fun requestOrPreview(preview: Boolean) {
        if (preview) previewAttempted = true
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            previewRequest = preview
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (preview) reminders.preview()
    }
    LifecycleResumeEffect(Unit) {
        reminders.sync()
        fullScreenAllowed = Build.VERSION.SDK_INT < 34 ||
            context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()
        liveUpdatesAllowed = Build.VERSION.SDK_INT < 36 ||
            context.getSystemService(NotificationManager::class.java).canPostPromotedNotifications()
        onPauseOrDispose { }
    }
    fun openSettings(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
        }
    }
    val shape = RoundedCornerShape(20.dp)
    val surface = MaterialTheme.colorScheme.surfaceContainerLow
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
            Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.headlineSmall)
        }
        Surface(shape = shape, color = ScheduleCardColor, contentColor = ScheduleCardContent) {
            Box(Modifier.fillMaxWidth()) {
                Canvas(Modifier.size(92.dp, 54.dp).align(Alignment.BottomEnd)) {
                    val w = size.width
                    val h = size.height
                    val arch = Path().apply {
                        moveTo(0f, h * .9f)
                        quadraticTo(w * .3f, h * .7f, w, h * .84f)
                        moveTo(w * .42f, h * .79f)
                        lineTo(w * .42f, h * .54f)
                        cubicTo(w * .43f, h * .37f, w * .6f, h * .32f, w * .66f, h * .15f)
                        cubicTo(w * .72f, h * .32f, w * .9f, h * .37f, w * .9f, h * .54f)
                        lineTo(w * .9f, h * .81f)
                    }
                    drawPath(arch, ScheduleCardContent.copy(alpha = .25f), style = Stroke(1.dp.toPx()))
                }
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.reminder_next), style = MaterialTheme.typography.labelLarge)
                    val next = status?.next
                    Text(if (s.enabled && next != null) stringResource(next.prayer.label) + "   " + next.time
                        else reminderSubtitle(s, status), style = MaterialTheme.typography.titleLarge)
                    status?.let { Text(it.region.localizedBaseName(appLocale()), style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        Surface(shape = shape, color = surface) {
            ReminderSwitch(stringResource(R.string.reminder_master), s.enabled, icon = {
                Icon(painterResource(R.drawable.ic_reminder_bell), null, Modifier.size(21.dp))
            }) { enabled ->
                reminders.update(s.copy(enabled = enabled))
                if (enabled) requestOrPreview(false)
            }
        }
        val current = status
        if ((s.enabled || previewAttempted) && current != null) {
            if (!current.allowed) TextButton(onClick = {
                openSettings(if (Build.VERSION.SDK_INT >= 26)
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
            }) { Text(stringResource(R.string.reminder_settings)) }
            else if (s.enabled && !current.exact && Build.VERSION.SDK_INT >= 31) TextButton(onClick = {
                openSettings(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri()))
            }) { Text(stringResource(R.string.reminder_exact)) }
            if (s.enabled && current.next == null && s.prayers.isNotEmpty() && current.allowed) {
                TextButton(onClick = reminders::scheduleRefresh) { Text(stringResource(R.string.retry)) }
            }
        }
        AdaptivePanes(isWideTabletWindow(), 12.dp, first = {
            Surface(shape = shape, color = surface) {
                Column {
                    ReminderPrayer.entries.forEachIndexed { index, prayer ->
                        if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
                        ReminderSwitch(stringResource(prayer.label), prayer.key in s.prayers,
                            time = status?.times?.let(prayer.time) ?: "—") { checked ->
                            reminders.update(s.copy(prayers = if (checked) s.prayers + prayer.key else s.prayers - prayer.key))
                        }
                    }
                }
            }
        }, second = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = shape, color = surface) {
                    Column {
                        ReminderSwitch(stringResource(R.string.reminder_sound), s.sound, icon = {
                            Icon(painterResource(R.drawable.ic_reminder_sound), null, Modifier.size(21.dp))
                        }) { reminders.update(s.copy(sound = it)) }
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
                        ReminderSwitch(stringResource(R.string.reminder_vibration), s.vibration, icon = {
                            Icon(painterResource(R.drawable.ic_reminder_vibration), null, Modifier.size(21.dp))
                        }) { reminders.update(s.copy(vibration = it)) }
                    }
                }
                Surface(shape = shape, color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = .32f)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.alarm_test), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(if (fullScreenAllowed) R.string.alarm_test_hint else R.string.alarm_permission_hint),
                            style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { if (previewDeadline != null) reminders.cancelPreview() else requestOrPreview(true) },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer)) {
                            if (previewDeadline == null) {
                                Icon(Icons.Default.PlayArrow, null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.alarm_delay))
                            } else Text(stringResource(R.string.alarm_cancel_countdown, secondsLeft))
                        }
                        if (!fullScreenAllowed && Build.VERSION.SDK_INT >= 34) TextButton(onClick = {
                            openSettings(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, "package:${context.packageName}".toUri()))
                        }) { Text(stringResource(R.string.alarm_full_screen)) }
                        if (!liveUpdatesAllowed && Build.VERSION.SDK_INT >= 36) TextButton(onClick = {
                            openSettings(Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                        }) { Text(stringResource(R.string.alarm_live_settings)) }
                        if (Build.VERSION.SDK_INT >= 36 && Build.MANUFACTURER.equals("samsung", ignoreCase = true)) {
                            HorizontalDivider()
                            Text(stringResource(R.string.alarm_popup_hint), style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = {
                                openSettings(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                            }) { Text(stringResource(R.string.alarm_popup_settings)) }
                        }
                    }
                }
            }
        })
    }
}

@Composable
private fun ReminderSwitch(label: String, checked: Boolean, time: String? = null,
    icon: (@Composable () -> Unit)? = null, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = change)
        .heightIn(min = 52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        icon?.invoke()
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        time?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        Switch(checked, onCheckedChange = null)
    }
}
