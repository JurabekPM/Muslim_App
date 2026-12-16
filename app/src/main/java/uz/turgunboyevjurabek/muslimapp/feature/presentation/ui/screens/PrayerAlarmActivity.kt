package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.view.Gravity
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderNotifications
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerAlarmService
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.alarmColor
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.alarmCardTitle
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.alarmDeadline
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrayerPrism
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrayerPrismPulse
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrismSource
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerMotionEnabled
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerPrismRefraction
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberPrayerPrismProgress

internal class PrayerAlarmActivity : ComponentActivity() {
    private var alarmIntent by mutableStateOf<Intent?>(null)
    private var compact = false

    private fun unlocked() = getSystemService(PowerManager::class.java).isInteractive &&
        !getSystemService(KeyguardManager::class.java).isKeyguardLocked

    private fun isActive(signal: Intent): Boolean {
        val token = signal.data?.lastPathSegment ?: return false
        if (signal.alarmDeadline <= SystemClock.elapsedRealtime()) return false
        if (PrayerAlarmService.isRinging(token)) return true
        // Only the notification-only fallback has no in-process service. A delayed system UI
        // removal after Stop must never bring a service-owned alarm back.
        return signal.getBooleanExtra(ReminderNotifications.EXTRA_SYSTEM_PLAYBACK, false) &&
            getSystemService(NotificationManager::class.java).activeNotifications.any {
                it.id == ReminderNotifications.RING_ID && it.tag == token
            }
    }

    private fun handledByOverlay(signal: Intent): Boolean {
        val token = signal.data?.lastPathSegment ?: return false
        return PrayerAlarmService.restoreCard(token) || signal.action != Intent.ACTION_VIEW
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.load(newBase).localize(newBase))
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        compact = unlocked()
        if (compact) setTheme(R.style.Theme_MuslimApp_PrayerAlarm_Card)
        super.onCreate(savedInstanceState)
        if (!isActive(intent) || (compact && handledByOverlay(intent))) {
            finishAndRemoveTask()
            return
        }
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(!compact)
            setTurnScreenOn(!compact)
        } else if (!compact) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        if (compact) {
            // The explicit tap still gets a usable card on devices without overlay permission.
            window.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL)
            val metrics = resources.displayMetrics
            window.setLayout(minOf((520 * metrics.density).toInt(), metrics.widthPixels),
                WindowManager.LayoutParams.WRAP_CONTENT)
            setFinishOnTouchOutside(true)
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        }
        alarmIntent = intent
        setContent {
            val current = alarmIntent ?: return@setContent
            val token = current.data?.lastPathSegment
            val deadline = current.alarmDeadline
            val shom = current.getBooleanExtra(ReminderNotifications.EXTRA_USE_SHOM, false)
            key(token) {
                var active by remember { mutableStateOf(true) }
                var dismissing by remember { mutableStateOf(false) }
                var stopBounds by remember { mutableStateOf<Rect?>(null) }
                fun finishCurrent() {
                    if (alarmIntent === current && !isFinishing) finishAndRemoveTask()
                }
                fun stopCurrent() {
                    if (active && token != null && alarmIntent === current) {
                        active = false
                        ReminderNotifications.stop(this@PrayerAlarmActivity, token)
                    }
                }
                fun stopFromLock() {
                    if (!active) return
                    dismissing = prayerMotionEnabled()
                    stopCurrent()
                }
                fun finishFace() {
                    if (!dismissing) finishCurrent()
                }
                LaunchedEffect(Unit) {
                    while (active) {
                        if (unlocked() != compact) {
                            if (!compact && token != null) PrayerAlarmService.restoreCard(token)
                            finishCurrent()
                            break
                        }
                        if (!isActive(current)) {
                            active = false
                            if (compact || !shom) finishCurrent()
                            break
                        }
                        delay((deadline - SystemClock.elapsedRealtime()).coerceIn(1L, 250L))
                    }
                }
                MuslimAppTheme(darkTheme = true) {
                    val title = current.getStringExtra(ReminderNotifications.EXTRA_SHORT_TITLE)
                        ?: current.getStringExtra(ReminderNotifications.EXTRA_TITLE).orEmpty()
                    val time = current.getStringExtra(ReminderNotifications.EXTRA_TIME).orEmpty()
                    val region = current.getStringExtra(ReminderNotifications.EXTRA_REGION).orEmpty()
                    val color = current.alarmColor
                    if (compact) {
                        Box(Modifier.padding(start = 7.dp, end = 7.dp, top = 8.dp, bottom = 32.dp)) {
                            AlarmCard(alarmCardTitle(current), time, region, deadline, color) {
                                stopCurrent()
                                finishCurrent()
                            }
                        }
                    } else {
                        val progress = if (dismissing) {
                            rememberPrayerPrismProgress(PrayerPrism.Dismiss, ::finishCurrent)
                        } else null
                        val source = PrismSource(surface = stopBounds)
                        Box(Modifier.fillMaxSize()) {
                            Box(Modifier.matchParentSize().prayerPrismRefraction(PrayerPrism.Dismiss, progress, source)) {
                                if (shom) {
                                    ShomAlarmFace(title, time, region, deadline, active, ::stopFromLock, ::finishFace,
                                        palette = color.palette)
                                } else {
                                    BackHandler { stopCurrent(); finishFace() }
                                    AlarmFace(title, time, region, deadline, color, finish = ::finishFace,
                                        stop = ::stopFromLock, onStopBounds = { stopBounds = it }, exitProgress = progress)
                                }
                            }
                            if (progress != null) {
                                PrayerPrismPulse(PrayerPrism.Dismiss, color.colors.highlight.toArgb(), progress,
                                    Modifier.matchParentSize(), source)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!compact && !isFinishing) PrayerAlarmService.lockVisible(intent.data?.lastPathSegment, true)
    }

    override fun onPause() {
        if (!compact) PrayerAlarmService.lockVisible(intent.data?.lastPathSegment, false)
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (!isActive(intent)) return
        val nowCompact = unlocked()
        if (nowCompact && handledByOverlay(intent)) {
            finishAndRemoveTask()
            return
        }
        setIntent(intent)
        if (nowCompact != compact) recreate()
        else if (alarmIntent?.data != intent.data) alarmIntent = intent
    }
}
