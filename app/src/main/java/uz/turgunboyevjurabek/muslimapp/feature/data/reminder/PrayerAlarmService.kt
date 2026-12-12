package uz.turgunboyevjurabek.muslimapp.feature.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.KeyguardManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.*
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.core.MyApplication
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderSettings

/** Owns the countdown, playback and its deadline independently of activities and the notification shade. */
internal class PrayerAlarmService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timer: Job? = null
    private var vibrationLoop: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var token: String? = null
    private var testAlarm = false
    private var screenReceiver: BroadcastReceiver? = null
    private var resumeCheck: Job? = null
    private var visibleLockToken: String? = null
    private val notifications by lazy { ReminderNotifications(this) }
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        instance = this
        when {
            intent?.action == PREVIEW -> if (token == null && mutableDeadline.value == null) countdown()
            intent?.data?.lastPathSegment != null -> ring(intent)
            else -> finishAlarm()
        }
        return START_NOT_STICKY
    }

    private fun countdown() {
        val local = AppLanguage.load(this).localize(this)
        val title = local.getString(R.string.alarm_test)
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, title, NotificationManager.IMPORTANCE_LOW))
        }
        val deadline = SystemClock.elapsedRealtime() + DELAY_MS
        val cancelIntent = Intent(this, AlarmStopReceiver::class.java).setData("prayer://preview/$deadline".toUri())
        val cancel = PendingIntent.getBroadcast(this, 0, cancelIntent, PendingIntent.FLAG_IMMUTABLE)
        val waiting = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_reminder_bell)
            .setContentTitle(title).setContentText(local.getString(R.string.alarm_delay))
            .countDownTo(deadline, local.getString(R.string.alarm_time_left))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(0, local.getString(R.string.cancel), cancel)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE).build()
        startForeground(WAITING_ID, waiting)
        mutableDeadline.value = deadline
        stayAwake(DELAY_MS + 10_000L)
        timer = scope.launch {
            delay((deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0))
            val signal = withContext(Dispatchers.IO) { (application as MyApplication).reminders.preparePreview() }
            if (signal == null) finishAlarm() else ring(signal)
        }
    }

    private fun ring(intent: Intent) {
        val isTest = intent.getBooleanExtra(ReminderNotifications.EXTRA_TEST, false)
        if (isTest && token != null && !testAlarm) return
        val incoming = requireNotNull(intent.data?.lastPathSegment)
        if (token == incoming) return
        releasePlayback()
        testAlarm = isTest
        token = incoming
        startForeground(ReminderNotifications.RING_ID, notifications.build(intent, systemPlayback = false))
        val settings = ReminderSettings(sound = intent.getBooleanExtra(ReminderNotifications.EXTRA_SOUND, true),
            vibration = intent.getBooleanExtra(ReminderNotifications.EXTRA_VIBRATION, true))
        val deadline = intent.getLongExtra(ReminderNotifications.EXTRA_DEADLINE, 0)
        val remaining = deadline - SystemClock.elapsedRealtime()
        if (remaining <= 0 || !notifications.available(settings)) {
            finishAlarm()
            return
        }
        stayAwake(remaining + 2_000)
        watchLockScreen(intent, incoming, deadline)
        timer = scope.launch {
            delay(remaining)
            finishAlarm()
        }
        val channel = if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)
            .getNotificationChannel(notifications.channelId(settings)) else null
        val sound = if (Build.VERSION.SDK_INT >= 26) channel?.sound else notifications.tone
        if (settings.sound && sound != null) {
            player = MediaPlayer.create(this, sound, null, attributes, 0)?.apply {
                isLooping = true
                start()
            }
        }
        if (settings.vibration && (Build.VERSION.SDK_INT < 26 || channel?.shouldVibrate() == true)) {
            vibrate()
        }
    }

    // On Samsung a Home gesture can put the alarm task behind the keyguard.
    // Restore it only when the user wakes the locked device during this same ring.
    private fun watchLockScreen(signal: Intent, current: String, deadline: Long) {
        val guard = getSystemService(KeyguardManager::class.java)
        val power = getSystemService(PowerManager::class.java)
        val manager = getSystemService(NotificationManager::class.java)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action != Intent.ACTION_SCREEN_ON) return
                resumeCheck?.cancel()
                resumeCheck = scope.launch {
                    // Give an existing lock window time to resume before requesting another.
                    delay(450)
                    if (token != current || visibleLockToken == current || !power.isInteractive ||
                        !guard.isKeyguardLocked || SystemClock.elapsedRealtime() >= deadline ||
                        (Build.VERSION.SDK_INT >= 34 && !manager.canUseFullScreenIntent())
                    ) return@launch
                    startForeground(ReminderNotifications.RING_ID, notifications.build(signal, systemPlayback = false))
                }
            }
        }
        ContextCompat.registerReceiver(this, receiver, IntentFilter(Intent.ACTION_SCREEN_ON),
            ContextCompat.RECEIVER_NOT_EXPORTED)
        screenReceiver = receiver
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        val device = if (Build.VERSION.SDK_INT >= 31) getSystemService(VibratorManager::class.java).defaultVibrator
            else getSystemService(VIBRATOR_SERVICE) as Vibrator
        vibrator = device
        val rhythm = ReminderNotifications.pulse
        val taps = rhythm.copyOf(rhythm.size - 1)
        val effect = if (Build.VERSION.SDK_INT >= 26) VibrationEffect.createWaveform(taps, -1) else null
        // Samsung can cancel a repeating waveform when the screen switches off.
        vibrationLoop = scope.launch {
            while (isActive) {
                if (Build.VERSION.SDK_INT >= 26) device.vibrate(requireNotNull(effect), attributes)
                else device.vibrate(taps, -1, attributes)
                delay(rhythm.sum())
            }
        }
    }

    private fun stayAwake(timeout: Long) {
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MuslimApp:PrayerAlarm").apply { acquire(timeout) }
    }

    private fun releasePlayback() {
        screenReceiver?.let { unregisterReceiver(it) }
        screenReceiver = null
        resumeCheck?.cancel()
        resumeCheck = null
        visibleLockToken = null
        timer?.cancel()
        timer = null
        mutableDeadline.value = null
        token = null
        player?.release()
        player = null
        vibrationLoop?.cancel()
        vibrationLoop = null
        vibrator?.cancel()
        vibrator = null
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    private fun finishAlarm() {
        releasePlayback()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayback()
        scope.cancel()
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        private const val DELAY_MS = 10_000L
        private const val CHANNEL = "prayer_alarm_countdown"
        private const val WAITING_ID = 183
        private const val PREVIEW = "prayer_alarm_preview"
        private val mutableDeadline = MutableStateFlow<Long?>(null)
        val deadline = mutableDeadline.asStateFlow()
        // Activity and explicit stop receiver run on the main thread, as do all service transitions.
        private var instance: PrayerAlarmService? = null

        fun startPreview(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, PrayerAlarmService::class.java).setAction(PREVIEW))
        }

        fun cancelPreview() {
            instance?.takeIf { mutableDeadline.value != null }?.finishAlarm()
        }

        fun stopIfCurrent(token: String) {
            instance?.takeIf { it.token == token }?.finishAlarm()
        }

        fun isRinging(token: String?) = token != null && instance?.token == token

        fun lockVisible(token: String?, visible: Boolean) {
            val service = instance ?: return
            if (token != null && token == service.token) {
                service.visibleLockToken = if (visible) token else null
            }
        }
    }
}
