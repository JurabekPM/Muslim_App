package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderNotifications
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerAlarmService
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme

internal class PrayerAlarmActivity : ComponentActivity() {
    private var alarmIntent by mutableStateOf<Intent?>(null)

    private fun unlocked() = getSystemService(PowerManager::class.java).isInteractive &&
        !getSystemService(KeyguardManager::class.java).isKeyguardLocked

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.load(newBase).localize(newBase))
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (unlocked()) {
            finishAndRemoveTask()
            return
        }
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        alarmIntent = intent
        setContent {
            val current = alarmIntent ?: return@setContent
            val token = current.data?.lastPathSegment
            val deadline = current.getLongExtra(ReminderNotifications.EXTRA_DEADLINE, 0)
            val stop = {
                if (token != null) ReminderNotifications.stop(this, token)
                finishAndRemoveTask()
            }
            BackHandler(onBack = stop)
            LaunchedEffect(token) {
                val manager = getSystemService(NotificationManager::class.java)
                while (SystemClock.elapsedRealtime() < deadline) {
                    val active = PrayerAlarmService.isRinging(token) || manager.activeNotifications.any {
                        it.id == ReminderNotifications.RING_ID && it.notification.extras.getString(ReminderNotifications.EXTRA_TOKEN) == token
                    }
                    if (!active || unlocked()) break
                    delay(350)
                }
                finishAndRemoveTask()
            }
            MuslimAppTheme(darkTheme = true) {
                val title = current.getStringExtra(ReminderNotifications.EXTRA_TITLE).orEmpty()
                val time = current.getStringExtra(ReminderNotifications.EXTRA_TIME).orEmpty()
                val region = current.getStringExtra(ReminderNotifications.EXTRA_REGION).orEmpty()
                key(token) {
                    val shortTitle = current.getStringExtra(ReminderNotifications.EXTRA_SHORT_TITLE) ?: title
                    AlarmFace(shortTitle, time, region, deadline, stop)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        PrayerAlarmService.lockVisible(intent.data?.lastPathSegment, true)
    }

    override fun onPause() {
        PrayerAlarmService.lockVisible(intent.data?.lastPathSegment, false)
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        alarmIntent = intent
        if (unlocked()) finishAndRemoveTask()
    }
}
