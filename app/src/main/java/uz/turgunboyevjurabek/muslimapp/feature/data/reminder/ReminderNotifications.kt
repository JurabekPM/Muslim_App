package uz.turgunboyevjurabek.muslimapp.feature.data.reminder

import android.Manifest
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.ActivityOptions
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.*
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerAlarmActivity
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.palette

internal val Intent.alarmColor get() = WaveColor.fromKey(getStringExtra(ReminderNotifications.EXTRA_WAVE_COLOR))
internal val Intent.alarmDeadline get() = getLongExtra(ReminderNotifications.EXTRA_DEADLINE, 0L)

internal fun Context.alarmCardTitle(signal: Intent): String =
    if (signal.getBooleanExtra(ReminderNotifications.EXTRA_TEST, false)) getString(R.string.alarm_test)
    else getString(R.string.alarm_card_title, signal.getStringExtra(ReminderNotifications.EXTRA_SHORT_TITLE))

internal val ReminderPrayer.label: Int get() = when (this) {
    ReminderPrayer.Fajr -> R.string.fajr
    ReminderPrayer.Dhuhr -> R.string.dhuhr
    ReminderPrayer.Asr -> R.string.asr
    ReminderPrayer.Maghrib -> R.string.maghrib
    ReminderPrayer.Isha -> R.string.isha
}

internal enum class AlarmPresentation { Glass, Banner, Lock }

internal class ReminderNotifications(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)
    val tone = ("android.resource://${context.packageName}/raw/" +
        context.resources.getResourceEntryName(R.raw.prayer_reminder)).toUri()
    fun channelId(s: ReminderSettings) = "prayer_alarm_${s.sound}_${s.vibration}"

    fun available(settings: ReminderSettings): Boolean {
        if (!manager.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < 26) return true
        val current = manager.getNotificationChannel(channelId(settings))
        val previous = manager.getNotificationChannel("prayer_reminders_${settings.sound}_${settings.vibration}")
        return (current ?: previous)?.importance != NotificationManager.IMPORTANCE_NONE &&
            manager.getNotificationChannel(SCREEN_CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun post(settings: ReminderSettings, region: Regions, event: ReminderEvent?): Boolean {
        val signal = prepare(settings, region, event) ?: return false
        try {
            ContextCompat.startForegroundService(context, signal)
        } catch (_: IllegalStateException) {
            // Approximate alarms may lack permission to start a foreground service.
            val unlocked = context.getSystemService(PowerManager::class.java).isInteractive &&
                !context.getSystemService(KeyguardManager::class.java).isKeyguardLocked
            val presentation = if (unlocked) AlarmPresentation.Banner else AlarmPresentation.Lock
            manager.notify(signal.data?.lastPathSegment, RING_ID, build(signal, presentation, systemPlayback = true))
        }
        return true
    }

    fun prepare(settings: ReminderSettings, region: Regions, event: ReminderEvent?): Intent? {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return null
        if (!available(settings)) return null
        val local = AppLanguage.load(context).localize(context)
        val id = channelId(settings)
        if (Build.VERSION.SDK_INT >= 26) {
            val mode = when {
                settings.sound && settings.vibration -> R.string.tasbih_feedback_settings
                settings.sound -> R.string.reminder_sound
                settings.vibration -> R.string.reminder_vibration
                else -> R.string.reminder_silent
            }
            val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            val channel = NotificationChannel(id, local.getString(R.string.reminder_title) + " · " +
                local.getString(mode), NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(if (settings.sound) tone else null, attributes)
                if (settings.vibration) vibrationPattern = pulse
                enableVibration(settings.vibration)
            }
            manager.createNotificationChannel(channel)
            // The service plays the selected sound and vibration. This channel controls alarm presentation.
            manager.createNotificationChannel(NotificationChannel(SCREEN_CHANNEL, local.getString(R.string.reminder_title),
                NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            })
        }
        val token = UUID.randomUUID().toString()
        val deadline = SystemClock.elapsedRealtime() + DURATION_MS
        val prayerName = event?.let { local.getString(it.prayer.label) }
        val title = prayerName?.let { local.getString(R.string.reminder_arrived, it) }
            ?: local.getString(R.string.alarm_test)
        val regionName = region.localizedBaseName(local.resources.configuration.locales[0])
        val occurredAt = event?.at ?: Instant.now()
        val time = TIME.format(occurredAt.atZone(scheduleZone))
        return Intent(context, PrayerAlarmService::class.java)
            .setData("prayer://ring/$token".toUri())
            .putExtra(EXTRA_DEADLINE, deadline).putExtra(EXTRA_TITLE, title)
            .putExtra(EXTRA_SHORT_TITLE, prayerName ?: local.getString(R.string.alarm_test_short))
            .putExtra(EXTRA_USE_SHOM, settings.useShom)
            .putExtra(EXTRA_WAVE_COLOR, settings.waveColor.key)
            .putExtra(EXTRA_TIME, time).putExtra(EXTRA_REGION, regionName)
            .putExtra(EXTRA_TEST, event == null).putExtra(EXTRA_SOUND, settings.sound)
            .putExtra(EXTRA_VIBRATION, settings.vibration)
    }

    private fun windowIntent(signal: Intent) = Intent(signal).setClass(context, PrayerAlarmActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

    // Updating a running foreground notification need not re-launch its full-screen intent.
    // Only restore the existing alarm when both special accesses and the channel still allow it.
    fun restoreLockWindow(signal: Intent) {
        if (!Settings.canDrawOverlays(context) || !manager.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 34 && !manager.canUseFullScreenIntent()) return
        if (Build.VERSION.SDK_INT >= 26 && (manager.getNotificationChannel(SCREEN_CHANNEL)?.importance
                ?: NotificationManager.IMPORTANCE_NONE) < NotificationManager.IMPORTANCE_HIGH) return
        if (manager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL) return
        try {
            context.startActivity(windowIntent(signal))
        } catch (_: SecurityException) {
            // The ongoing system notification remains usable even if the grant changed.
        }
    }

    fun build(signal: Intent, presentation: AlarmPresentation, systemPlayback: Boolean): Notification {
        val token = requireNotNull(signal.data?.lastPathSegment)
        val settings = ReminderSettings(sound = signal.getBooleanExtra(EXTRA_SOUND, true),
            vibration = signal.getBooleanExtra(EXTRA_VIBRATION, true))
        val local = AppLanguage.load(context).localize(context)
        val channel = when {
            systemPlayback -> channelId(settings)
            presentation == AlarmPresentation.Glass && Build.VERSION.SDK_INT >= 26 -> {
                manager.createNotificationChannel(NotificationChannel(
                    GLASS_CHANNEL, local.getString(R.string.alarm_ringing), NotificationManager.IMPORTANCE_LOW
                ).apply {
                    setSound(null, null)
                    enableVibration(false)
                })
                GLASS_CHANNEL
            }
            else -> SCREEN_CHANNEL
        }
        val stop = stopOperation(context, token)
        val timeAndRegion = listOfNotNull(signal.getStringExtra(EXTRA_TIME), signal.getStringExtra(EXTRA_REGION))
            .joinToString(" · ")
        val deadline = signal.alarmDeadline
        val openIntent = windowIntent(signal).putExtra(EXTRA_SYSTEM_PLAYBACK, systemPlayback)
        // A user tap and an automatic full-screen request have different behavior when unlocked.
        val tap = PendingIntent.getActivity(context, 0, Intent(openIntent).setAction(Intent.ACTION_VIEW),
            PendingIntent.FLAG_IMMUTABLE)
        val timerCaption = timeAndRegion.ifBlank { local.getString(R.string.alarm_time_left) }
        val palette = signal.alarmColor.palette
        val badge = ContextCompat.getDrawable(local, R.drawable.reminder_notification_badge)?.mutate() as? LayerDrawable
        (badge?.getDrawable(0) as? GradientDrawable)?.colors = intArrayOf(palette.edge[1], palette.depth[1])
        badge?.getDrawable(1)?.setTint(palette.ink)
        val builder = NotificationCompat.Builder(local, channel)
            .setSmallIcon(R.drawable.ic_reminder_dome)
            .setColor(palette.depth[2])
            .setLargeIcon(badge?.toBitmap())
            .setContentTitle(signal.getStringExtra(EXTRA_TITLE))
            .setContentText(timeAndRegion)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .countDownTo(deadline, timerCaption)
            .setContentIntent(tap)
            .setTimeoutAfter((deadline - SystemClock.elapsedRealtime()).coerceIn(1L, DURATION_MS))
            .addAction(0, local.getString(R.string.alarm_stop), stop)
            .addExtras(Bundle().apply { putString(EXTRA_TOKEN, token) })
        when (presentation) {
            AlarmPresentation.Glass -> {
                // Keep Stop available in the shade without a second heads-up banner.
                builder.setPriority(NotificationCompat.PRIORITY_LOW).setSilent(true)
                    .setRequestPromotedOngoing(false)
            }
            AlarmPresentation.Banner -> builder.setPriority(NotificationCompat.PRIORITY_HIGH)
            AlarmPresentation.Lock -> {
                val options = if (Build.VERSION.SDK_INT >= 35) ActivityOptions.makeBasic().apply {
                    pendingIntentCreatorBackgroundActivityStartMode = ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                }.toBundle() else null
                val open = PendingIntent.getActivity(context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE, options)
                builder.setPriority(NotificationCompat.PRIORITY_MAX).setFullScreenIntent(open, true)
            }
        }
        if (systemPlayback && Build.VERSION.SDK_INT < 26) {
            if (settings.sound) builder.setSound(tone, AudioManager.STREAM_ALARM)
            if (settings.vibration) builder.setVibrate(pulse)
        }
        return builder.build().apply {
            if (systemPlayback) flags = flags or Notification.FLAG_INSISTENT
        }
    }

    companion object {
        const val GLASS_CHANNEL = "prayer_alarm_glass"
        private const val SCREEN_CHANNEL = "prayer_alarm_screen"
        val pulse get() = longArrayOf(0, 70, 100, 90, 2_740)
        const val RING_ID = 181
        const val DURATION_MS = 60_000L
        const val EXTRA_DEADLINE = "ring_deadline"
        const val EXTRA_SHORT_TITLE = "ring_short_title"
        const val EXTRA_USE_SHOM = "ring_use_shom"
        const val EXTRA_WAVE_COLOR = "ring_wave_color"
        const val EXTRA_TITLE = "ring_title"
        const val EXTRA_TIME = "ring_time"
        const val EXTRA_REGION = "ring_region"
        const val EXTRA_TEST = "ring_test"
        const val EXTRA_SOUND = "ring_sound"
        const val EXTRA_VIBRATION = "ring_vibration"
        const val EXTRA_TOKEN = "ring_token"
        const val EXTRA_SYSTEM_PLAYBACK = "ring_system_playback"
        private val TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

        private fun stopOperation(context: Context, token: String): PendingIntent {
            val intent = Intent(context, AlarmStopReceiver::class.java).setData("prayer://ring/$token".toUri())
            return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        }

        fun stop(context: Context, token: String) {
            PrayerAlarmService.stopIfCurrent(token)
            context.getSystemService(NotificationManager::class.java).cancel(token, RING_ID)
        }
    }
}

internal class AlarmStopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val uri = intent.data ?: return
        val key = uri.lastPathSegment ?: return
        when (uri.host) {
            "ring" -> ReminderNotifications.stop(context, key)
            "preview" -> if (key.toLongOrNull() == PrayerAlarmService.deadline.value) PrayerAlarmService.cancelPreview()
        }
    }
}

// SystemUI updates the chip and card clock without waking the app every second.
internal fun NotificationCompat.Builder.countDownTo(elapsedDeadline: Long, caption: String): NotificationCompat.Builder {
    if (Build.VERSION.SDK_INT >= 37) {
        val timer = NotificationCompat.Metric.TimeDifference.forTimer(
            elapsedDeadline, NotificationCompat.Metric.TimeDifference.FORMAT_CHRONOMETER
        )
        setStyle(NotificationCompat.MetricStyle().addMetric(NotificationCompat.Metric(timer, caption)))
    }
    return setWhen(System.currentTimeMillis() + (elapsedDeadline - SystemClock.elapsedRealtime()).coerceAtLeast(0))
        .setShowWhen(Build.VERSION.SDK_INT < 37).setUsesChronometer(Build.VERSION.SDK_INT < 37)
        .setChronometerCountDown(true)
        .setOngoing(true).setRequestPromotedOngoing(true)
}
