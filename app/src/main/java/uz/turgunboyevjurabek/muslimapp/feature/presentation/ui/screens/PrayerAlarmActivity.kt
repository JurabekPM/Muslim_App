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
import android.view.Gravity
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderNotifications
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerAlarmService
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme

internal class PrayerAlarmActivity : ComponentActivity() {
    private var alarmIntent by mutableStateOf<Intent?>(null)
    private var compact = false

    private fun useCompactCard() = getSystemService(PowerManager::class.java).isInteractive &&
        !getSystemService(KeyguardManager::class.java).isKeyguardLocked

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.load(newBase).localize(newBase))
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        compact = useCompactCard()
        if (compact) setTheme(R.style.Theme_MuslimApp_PrayerAlarm_Card)
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(!compact)
            setTurnScreenOn(!compact)
        } else if (!compact) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        if (compact) {
            window.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL)
            val display = resources.displayMetrics
            val width = minOf((460 * display.density).toInt(), display.widthPixels - (24 * display.density).toInt())
            window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT)
            window.attributes = window.attributes.apply { y = (8 * display.density).toInt() }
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
            val deadline = current.getLongExtra(ReminderNotifications.EXTRA_DEADLINE, 0)
            val stop = {
                if (token != null) ReminderNotifications.stop(this, token)
                finishAndRemoveTask()
            }
            BackHandler(enabled = !compact, onBack = stop)
            LaunchedEffect(token) {
                val manager = getSystemService(NotificationManager::class.java)
                while (SystemClock.elapsedRealtime() < deadline) {
                    val active = PrayerAlarmService.isRinging(token) || manager.activeNotifications.any {
                        it.id == ReminderNotifications.RING_ID && it.notification.extras.getString(ReminderNotifications.EXTRA_TOKEN) == token
                    }
                    if (!active) break
                    delay(350)
                }
                finishAndRemoveTask()
            }
            MuslimAppTheme(darkTheme = true) {
                val title = current.getStringExtra(ReminderNotifications.EXTRA_TITLE).orEmpty()
                val time = current.getStringExtra(ReminderNotifications.EXTRA_TIME).orEmpty()
                val region = current.getStringExtra(ReminderNotifications.EXTRA_REGION).orEmpty()
                if (compact) AlarmCard(title, time, region, deadline, stop)
                else key(token) {
                    val shortTitle = current.getStringExtra(ReminderNotifications.EXTRA_SHORT_TITLE) ?: title
                    AlarmFace(shortTitle, time, region, deadline, stop)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!compact) PrayerAlarmService.lockVisible(intent.data?.lastPathSegment, true)
    }

    override fun onPause() {
        if (!compact) PrayerAlarmService.lockVisible(intent.data?.lastPathSegment, false)
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        alarmIntent = intent
        if (compact != useCompactCard()) recreate()
    }
}
