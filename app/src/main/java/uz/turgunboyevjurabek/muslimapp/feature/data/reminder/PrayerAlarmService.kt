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
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerAlarmOverlay
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.palette

/** Owns the countdown, playback and its deadline independently of activities and the notification shade. */
internal class PrayerAlarmService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timer: Job? = null
    private var vibrationLoop: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var ringing: Intent? = null
    private val token get() = ringing?.data?.lastPathSegment
    private var testAlarm = false
    private var screenReceiver: BroadcastReceiver? = null
    private var resumeCheck: Job? = null
    private var visibleLockToken: String? = null
    private var overlay: PrayerAlarmOverlay? = null
    private var postedPresentation: AlarmPresentation? = null
    private val guard by lazy { getSystemService(KeyguardManager::class.java) }
    private val power by lazy { getSystemService(PowerManager::class.java) }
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
            .setColor((application as MyApplication).reminders.settings.value.waveColor.palette.depth[2])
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
        ringing = intent
        val settings = ReminderSettings(sound = intent.getBooleanExtra(ReminderNotifications.EXTRA_SOUND, true),
            vibration = intent.getBooleanExtra(ReminderNotifications.EXTRA_VIBRATION, true))
        val deadline = intent.alarmDeadline
        val remaining = deadline - SystemClock.elapsedRealtime()
        if (remaining <= 0 || !notifications.available(settings)) {
            finishAlarm()
            return
        }
        present(intent, incoming)
        stayAwake(remaining + 2_000)
        watchScreen(incoming)
        timer = scope.launch {
            delay((deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0))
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

    private fun surface(current: String, signal: Intent) = alarmSurface(
        token, current, signal.alarmDeadline - SystemClock.elapsedRealtime(),
        power.isInteractive, guard.isKeyguardLocked,
    )

    private fun present(signal: Intent, current: String, target: AlarmSurface = surface(current, signal)) {
        val presentation = when (target) {
            AlarmSurface.None -> return
            AlarmSurface.Lock -> {
                hideOverlay()
                AlarmPresentation.Lock
            }
            AlarmSurface.Card -> {
                if (overlay?.isShowing != true) {
                    hideOverlay()
                    val local = AppLanguage.load(this).localize(this)
                    overlay = PrayerAlarmOverlay.show(
                        this, local.alarmCardTitle(signal),
                        signal.getStringExtra(ReminderNotifications.EXTRA_TIME).orEmpty(),
                        signal.getStringExtra(ReminderNotifications.EXTRA_REGION).orEmpty(),
                        signal.alarmDeadline, signal.alarmColor, animateArrival = postedPresentation == null,
                    ) { stopIfCurrent(current) }
                }
                if (overlay == null) AlarmPresentation.Banner else AlarmPresentation.Glass
            }
        }
        if (presentation != AlarmPresentation.Lock && postedPresentation == presentation) return
        startForeground(ReminderNotifications.RING_ID,
            notifications.build(signal, presentation, systemPlayback = false))
        postedPresentation = presentation
    }

    // Coalesce the screen broadcast and activity callbacks, never the playback or its deadline.
    private fun reconcile(current: String, screenTransition: Boolean) {
        val signal = ringing ?: return
        if (current != token) return
        if (!screenTransition && resumeCheck?.isActive == true) return
        resumeCheck?.cancel()
        resumeCheck = scope.launch {
            delay(300)
            fun needed() = surface(current, signal).onTransition(screenTransition, visibleLockToken == current)
            when (needed()) {
                AlarmSurface.None -> return@launch
                AlarmSurface.Card -> present(signal, current, AlarmSurface.Card)
                AlarmSurface.Lock -> {
                    // Re-arm on screen off as well as wake. Give SystemUI the first opportunity.
                    present(signal, current, AlarmSurface.Lock)
                    delay(700)
                    when (needed()) {
                        AlarmSurface.Lock -> notifications.restoreLockWindow(signal)
                        AlarmSurface.Card -> present(signal, current, AlarmSurface.Card)
                        AlarmSurface.None -> Unit
                    }
                }
            }
        }
    }

    private fun watchScreen(current: String) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (token != current) return
                if (intent.action == Intent.ACTION_SCREEN_OFF) hideOverlay()
                reconcile(current, screenTransition = true)
            }
        }
        val filter = IntentFilter(Intent.ACTION_SCREEN_ON).apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        screenReceiver = receiver
    }

    private fun hideOverlay() {
        overlay?.close()
        overlay = null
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
        hideOverlay()
        screenReceiver?.let { unregisterReceiver(it) }
        screenReceiver = null
        resumeCheck?.cancel()
        resumeCheck = null
        visibleLockToken = null
        postedPresentation = null
        timer?.cancel()
        timer = null
        mutableDeadline.value = null
        ringing = null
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

        fun restoreCard(token: String): Boolean {
            val service = instance ?: return false
            val signal = service.ringing ?: return false
            if (service.surface(token, signal) != AlarmSurface.Card) return false
            service.present(signal, token, AlarmSurface.Card)
            return service.overlay != null
        }

        fun lockVisible(token: String?, visible: Boolean) {
            val service = instance ?: return
            if (token != null && token == service.token) {
                service.visibleLockToken = if (visible) token else null
                if (!visible) service.reconcile(token, screenTransition = false)
            }
        }
    }
}
