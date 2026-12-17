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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.appearanceFontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.*
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.*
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
internal fun PrayerReminderScreen(reminders: PrayerReminders, onOpenStyle: () -> Unit, onBack: () -> Unit) {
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
    var overlayAllowed by remember { mutableStateOf(false) }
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
        overlayAllowed = Build.VERSION.SDK_INT >= 26 && Settings.canDrawOverlays(context)
        onPauseOrDispose { }
    }
    fun trySettings(intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (_: android.content.ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
    fun openSettings(intent: Intent) {
        if (trySettings(intent)) return
        if (intent.action == Settings.ACTION_MANAGE_OVERLAY_PERMISSION &&
            trySettings(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))) return
        trySettings(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
    }
    val colors = reminderSettingsColors()
    val shape = RoundedCornerShape(20.dp)
    val wide = isWideTabletWindow()
    Surface(color = colors.backdrop, contentColor = colors.text, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.widthIn(max = schedulePageWidth()).fillMaxWidth()) {
                ReminderScenery(s, status, colors, onBack)
            }
            val sheet = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
            Column(Modifier.widthIn(max = schedulePageWidth()).fillMaxWidth().clip(sheet)
                .background(Brush.verticalGradient(0f to colors.sheetTop, .90f to colors.backdrop))
                .border(1.dp, Brush.verticalGradient(listOf(colors.rim.copy(alpha = .54f), Color.Transparent)), sheet)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(start = 14.dp, end = 14.dp, top = 13.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                ReminderSwitch(stringResource(R.string.reminder_master), s.enabled, colors,
                    R.drawable.ic_reminder_bell, Modifier.reminderPanel(colors, shape), rowHeight = 49.dp) { enabled ->
                    reminders.update(s.copy(enabled = enabled))
                    if (enabled) requestOrPreview(false)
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
                AdaptivePanes(wide, 10.dp, first = {
                        Column(Modifier.fillMaxWidth().reminderPanel(colors, shape)) {
                            ReminderPrayer.entries.forEachIndexed { index, prayer ->
                                if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 14.dp),
                                    color = colors.secondary.copy(alpha = .18f))
                                val highlight = animateFloatAsState(
                                    if (s.enabled && status?.allowed == true && status?.next?.prayer == prayer)
                                        1f else 0f,
                                    label = "Next prayer row")
                                val rowShape = RoundedCornerShape(15.dp)
                                val selected = highlight.value
                                ReminderSwitch(stringResource(prayer.label), prayer.key in s.prayers, colors,
                                    prayer.reminderIcon,
                                    Modifier.clip(rowShape).reminderHighlight(colors, selected)
                                        .border(1.dp, colors.highlight.copy(alpha = selected * .94f), rowShape),
                                    time = status?.times?.let(prayer.time) ?: "—") { checked ->
                                    reminders.update(s.copy(prayers = if (checked) s.prayers + prayer.key else s.prayers - prayer.key))
                                }
                            }
                        }
                }, second = {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(stringResource(R.string.reminder_signal), Modifier.padding(horizontal = 6.dp),
                            style = MaterialTheme.typography.titleMedium, fontWeight = appearanceFontWeight(FontWeight.Bold, 100))
                        SignalOptions(s, colors, { reminders.update(s.copy(sound = it)) },
                            { reminders.update(s.copy(vibration = it)) })
                        AlarmStyleRow(s.useShom, s.waveColor, colors, onOpenStyle)
                        ReminderTestButton(previewDeadline != null, secondsLeft, colors) {
                            if (previewDeadline != null) reminders.cancelPreview() else requestOrPreview(true)
                        }
                        Column(Modifier.fillMaxWidth().reminderPanel(colors, shape).padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(stringResource(if (fullScreenAllowed) R.string.alarm_test_hint else R.string.alarm_permission_hint),
                                style = MaterialTheme.typography.bodyMedium, color = colors.secondary)
                            if (!fullScreenAllowed && Build.VERSION.SDK_INT >= 34) TextButton(onClick = {
                                openSettings(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, "package:${context.packageName}".toUri()))
                            }) { Text(stringResource(R.string.alarm_full_screen)) }
                            if (!liveUpdatesAllowed && Build.VERSION.SDK_INT >= 36) TextButton(onClick = {
                                openSettings(Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                            }) { Text(stringResource(R.string.alarm_live_settings)) }
                            if (Build.VERSION.SDK_INT >= 26) {
                                HorizontalDivider()
                                Text(stringResource(if (overlayAllowed) R.string.alarm_overlay_allowed else R.string.alarm_overlay_hint),
                                    style = MaterialTheme.typography.bodyMedium)
                                TextButton(onClick = {
                                    openSettings(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}".toUri()))
                                }) { Text(stringResource(R.string.alarm_overlay_settings)) }
                            }
                            if (!overlayAllowed && Build.VERSION.SDK_INT >= 36 && Build.MANUFACTURER.equals("samsung", ignoreCase = true)) {
                                HorizontalDivider()
                                Text(stringResource(R.string.alarm_popup_hint), style = MaterialTheme.typography.bodyMedium)
                                TextButton(onClick = {
                                    openSettings(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                                }) { Text(stringResource(R.string.alarm_popup_settings)) }
                            }
                        }
                    }
                })
            }
        }
    }
}

@Composable
private fun ReminderSwitch(
    label: String, checked: Boolean, colors: ReminderSettingsColors, icon: Int,
    modifier: Modifier = Modifier, time: String? = null, rowHeight: Dp = 48.dp,
    change: (Boolean) -> Unit,
) {
    Row(modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = change)
        .heightIn(min = rowHeight).padding(horizontal = 13.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(painterResource(icon), null, Modifier.size(21.dp), tint = colors.text)
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = appearanceFontWeight(FontWeight.Bold, 100))
        time?.let {
            Text(it, color = colors.time, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = appearanceFontWeight(FontWeight.Bold, 100), maxLines = 1)
        }
        ReminderThumb(checked, colors)
    }
}

private val ReminderPrayer.reminderIcon: Int get() = when (this) {
    ReminderPrayer.Fajr -> R.drawable.ic_reminder_dawn
    ReminderPrayer.Dhuhr -> R.drawable.ic_reminder_sun
    ReminderPrayer.Asr -> R.drawable.ic_reminder_afternoon
    ReminderPrayer.Maghrib -> R.drawable.ic_reminder_sunset
    ReminderPrayer.Isha -> R.drawable.ic_reminder_moon
}

@Composable
private fun SignalOptions(
    settings: ReminderSettings, colors: ReminderSettingsColors, onSound: (Boolean) -> Unit, onVibration: (Boolean) -> Unit,
) {
    BoxWithConstraints {
        val sound: @Composable (Modifier) -> Unit = {
            SignalOption(stringResource(R.string.reminder_sound), R.drawable.ic_reminder_sound,
                settings.sound, colors, it, onSound)
        }
        val vibration: @Composable (Modifier) -> Unit = {
            SignalOption(stringResource(R.string.reminder_vibration), R.drawable.ic_reminder_vibration,
                settings.vibration, colors, it, onVibration)
        }
        if (maxWidth < 310.dp || LocalDensity.current.fontScale >= 1.25f) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                sound(Modifier.fillMaxWidth())
                vibration(Modifier.fillMaxWidth())
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sound(Modifier.weight(1f))
                vibration(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SignalOption(
    label: String, icon: Int, checked: Boolean, colors: ReminderSettingsColors, modifier: Modifier,
    change: (Boolean) -> Unit,
) {
    Row(modifier.reminderPanel(colors, RoundedCornerShape(16.dp))
        .toggleable(checked, role = Role.Switch, onValueChange = change)
        .heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, Modifier.size(19.dp), tint = colors.text)
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
        Box(Modifier.size(22.dp).background(if (checked) colors.actionBottom else Color.Transparent, CircleShape)
            .border(1.dp, if (checked) colors.rim.copy(alpha = .58f) else colors.secondary, CircleShape),
            contentAlignment = Alignment.Center) {
            if (checked) {
                Icon(painterResource(R.drawable.ic_menu_check), null, Modifier.size(14.dp), tint = colors.onAction)
            }
        }
    }
}

@Composable
private fun ReminderThumb(checked: Boolean, colors: ReminderSettingsColors) {
    val position by animateFloatAsState(if (checked) 1f else 0f, label = "Reminder switch")
    val shape = RoundedCornerShape(50)
    val background = if (checked) colors.track else colors.secondary.copy(alpha = .15f)
    Box(Modifier.size(40.dp, 23.dp)
        .background(Brush.verticalGradient(listOf(background, background.copy(alpha = background.alpha * .80f))), shape)
        .border(1.dp, if (checked) colors.rim.copy(alpha = .42f) else colors.secondary.copy(alpha = .62f), shape)
        .padding(2.dp)) {
        Spacer(Modifier.offset(x = 17.dp * position).size(19.dp)
            .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFEBE7E2))), shape))
    }
}

@Composable
private fun ReminderTestButton(active: Boolean, seconds: Int, colors: ReminderSettingsColors, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    val interaction = remember { MutableInteractionSource() }
    Button(onClick = onClick, shape = shape, interactionSource = interaction,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).pressScale(rememberPressScale(interaction))
            .clip(shape).background(Brush.verticalGradient(listOf(colors.actionTop, colors.actionBottom)))
            .reminderReflection(colors.highlight, .28f)
            .border(1.dp, colors.rim.copy(alpha = .66f), shape),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = colors.onAction)) {
        if (!active) {
            Icon(Icons.Default.PlayArrow, null, Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.alarm_test), style = MaterialTheme.typography.titleMedium,
                    fontWeight = appearanceFontWeight(FontWeight.Bold, 100))
                Text(stringResource(R.string.alarm_delay), style = MaterialTheme.typography.bodySmall)
            }
        } else {
            Text(stringResource(R.string.alarm_cancel_countdown, seconds),
                style = MaterialTheme.typography.titleMedium, fontWeight = appearanceFontWeight(FontWeight.Bold, 100))
        }
    }
}
