package uz.turgunboyevjurabek.muslimapp

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.WindowManager
import android.view.inspector.WindowInspector
import androidx.test.core.app.ActivityScenario
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.core.MyApplication
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerAlarmService
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderNotifications
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.Regions
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderSettings

/** Opt in with -e glassAlarm true. Tap Stop over Home or another app within 50 seconds. */
@SdkSuppress(minSdkVersion = 29)
class PrayerAlarmGlassTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    // Inspect only this process's windows. The underlying app must keep input focus.
    private fun glassViews() = WindowInspector.getGlobalWindowViews().filter { view ->
        val params = view.layoutParams as? WindowManager.LayoutParams
        params != null && params.type == WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY &&
            params.title.toString() == "Muslim App • Prayer alarm" && view.isShown && view.isLaidOut &&
            params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE != 0
    }

    private fun glassWindows(): Int {
        var count = 0
        instrumentation.runOnMainSync { count = glassViews().size }
        return count
    }

    @Test fun notificationTapRestoresMissingGlassWithoutRestartingTheAlarm() = runBlocking {
        val app = instrumentation.targetContext.applicationContext
        val manager = app.getSystemService(NotificationManager::class.java)
        val notifications = ReminderNotifications(app)
        val settings = ReminderSettings(sound = false, vibration = false)
        fun ring() = manager.activeNotifications.singleOrNull { it.id == ReminderNotifications.RING_ID }
        assumeTrue(app.getSystemService(PowerManager::class.java).isInteractive &&
            !app.getSystemService(KeyguardManager::class.java).isKeyguardLocked)
        assumeTrue(Settings.canDrawOverlays(app) && notifications.available(settings))
        assumeTrue(ring() == null && PrayerAlarmService.deadline.value == null)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val signal = checkNotNull(notifications.prepare(settings, Regions.resolve(null), null))
            val token = checkNotNull(signal.data?.lastPathSegment)
            try {
                scenario.onActivity { it.startService(signal) }
                withTimeout(5_000) { while (ring() == null || glassWindows() == 0) delay(50) }
                val original = checkNotNull(ring()).notification
                val tap = checkNotNull(original.contentIntent)
                // Simulate the OS detaching only this app's overlay while playback stays active.
                scenario.onActivity {
                    val view = glassViews().single()
                    (view.context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeViewImmediate(view)
                }
                assertEquals(0, glassWindows())
                tap.send()
                withTimeout(4_000) { while (glassWindows() == 0) delay(50) }
                tap.send()
                delay(500)
                assertEquals(1, glassWindows())
                val restored = checkNotNull(ring()).notification
                assertEquals(token, restored.extras.getString(ReminderNotifications.EXTRA_TOKEN))
                assertTrue(kotlin.math.abs(original.`when` - restored.`when`) < 200)
                assertNull(restored.fullScreenIntent)
                restored.actions.single().actionIntent.send()
                withTimeout(3_000) { while (glassWindows() != 0 || ring() != null) delay(50) }
                tap.send()
                delay(500)
                assertNull(ring())
                assertEquals(0, glassWindows())
            } finally {
                instrumentation.runOnMainSync { PrayerAlarmService.stopIfCurrent(token) }
            }
        }
    }

    @Test fun unlockedPreviewStopsFromGlassCard() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("glassAlarm") == "true")
        val app = instrumentation.targetContext.applicationContext as MyApplication
        val manager = app.getSystemService(NotificationManager::class.java)
        val power = app.getSystemService(PowerManager::class.java)
        val guard = app.getSystemService(KeyguardManager::class.java)
        val local = AppLanguage.load(app).localize(app)
        fun ring() = manager.activeNotifications.singleOrNull { it.id == ReminderNotifications.RING_ID }
        check(power.isInteractive && !guard.isKeyguardLocked) { "Unlock the phone before running this test" }
        check(Settings.canDrawOverlays(app) && manager.areNotificationsEnabled())
        check(ring() == null && PrayerAlarmService.deadline.value == null && glassWindows() == 0)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var due: Long? = null
            var token: String? = null
            try {
                scenario.onActivity { app.reminders.preview() }
                withTimeout(5_000) { while (PrayerAlarmService.deadline.value == null) delay(50) }
                val deadline = checkNotNull(PrayerAlarmService.deadline.value)
                due = deadline
                instrumentation.uiAutomation.executeShellCommand("input keyevent KEYCODE_HOME").close()
                withTimeout(15_000) { while (ring() == null) delay(100) }
                val alarm = checkNotNull(ring()).notification
                assertEquals(local.getString(R.string.alarm_test),
                    alarm.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
                val current = checkNotNull(alarm.extras.getString(ReminderNotifications.EXTRA_TOKEN))
                token = current
                assertTrue(SystemClock.elapsedRealtime() >= deadline - 150)
                assertEquals(ReminderNotifications.GLASS_CHANNEL, alarm.channelId)
                assertTrue(alarm.flags and Notification.FLAG_FOREGROUND_SERVICE != 0)
                checkNotNull(alarm.contentIntent)
                assertNull(alarm.fullScreenIntent)
                assertEquals(local.getString(R.string.alarm_stop), alarm.actions.single().title)
                withTimeout(3_000) { while (glassWindows() == 0) delay(100) }
                assertEquals(1, glassWindows())
                assertTrue(power.isInteractive && !guard.isKeyguardLocked)
                var width = 0
                var expectedWidth = 0
                instrumentation.runOnMainSync {
                    val root = WindowInspector.getGlobalWindowViews().single {
                        (it.layoutParams as? WindowManager.LayoutParams)?.title.toString() == "Muslim App • Prayer alarm"
                    }
                    val metrics = root.resources.displayMetrics
                    expectedWidth = minOf(metrics.widthPixels, (520 * metrics.density).toInt())
                    width = root.width
                }
                instrumentation.sendStatus(0, Bundle().apply {
                    putString("alarm.glass", "Visible, awaiting Stop ($width of $expectedWidth px)")
                })
                assertTrue("Glass window too narrow: $width of $expectedWidth", width >= expectedWidth * .95f)
                withTimeout(50_000) {
                    while (ring()?.notification?.extras?.getString(ReminderNotifications.EXTRA_TOKEN) == current) {
                        delay(150)
                    }
                }
                assertTrue("Preview expired before dismissal", SystemClock.elapsedRealtime() - deadline < 59_000)
                assertNull(ring())
                withTimeout(2_000) { while (glassWindows() != 0) delay(100) }
                instrumentation.runOnMainSync { assertTrue(!PrayerAlarmService.isRinging(current)) }
            } finally {
                instrumentation.runOnMainSync {
                    if (due != null && PrayerAlarmService.deadline.value == due) PrayerAlarmService.cancelPreview()
                    token?.let { PrayerAlarmService.stopIfCurrent(it) }
                }
            }
        }
    }
}
