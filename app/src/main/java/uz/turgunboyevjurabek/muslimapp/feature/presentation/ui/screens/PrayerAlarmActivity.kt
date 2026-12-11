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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            enableEdgeToEdge()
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
                if (compact) AlarmCard(title, time, region, stop) else AlarmFace(title, time, region, stop)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        alarmIntent = intent
        if (compact != useCompactCard()) recreate()
    }
}

@Composable
private fun AlarmCard(title: String, time: String, region: String, stop: () -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(painterResource(R.drawable.ic_reminder_bell), null,
                    Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(listOf(time, region).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = stop, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.alarm_stop))
            }
        }
    }
}

@Composable
private fun AlarmFace(title: String, time: String, region: String, stop: () -> Unit) {
    val ink = Color(0xFF162539)
    val gold = MaterialTheme.colorScheme.primary
    BoxWithConstraints(Modifier.fillMaxSize().background(ink)) {
        val minHeight = maxHeight
        Image(painterResource(R.drawable.prayer_asr), null,
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(.66f),
            contentScale = ContentScale.Crop, alignment = Alignment.CenterEnd)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            0f to ink, .38f to ink, .75f to ink.copy(alpha = .64f), 1f to ink.copy(alpha = .94f))))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .heightIn(min = minHeight).safeDrawingPadding().padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Spacer(Modifier.height(8.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(66.dp).border(1.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_reminder_bell), null, Modifier.size(30.dp), tint = gold)
                }
                Spacer(Modifier.height(24.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                Text(time, color = Color.White, style = MaterialTheme.typography.displayLarge,
                    fontSize = 72.sp, lineHeight = 82.sp, maxLines = 1)
                Text(region, color = Color(0xFFD4DCE6), style = MaterialTheme.typography.titleMedium)
            }
            Button(onClick = stop, modifier = Modifier.padding(top = 24.dp).widthIn(max = 420.dp)
                .fillMaxWidth().heightIn(min = 56.dp), colors = ButtonDefaults.buttonColors(containerColor = gold)) {
                Box(Modifier.size(12.dp).background(MaterialTheme.colorScheme.onPrimary, androidx.compose.foundation.shape.RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.alarm_stop), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
