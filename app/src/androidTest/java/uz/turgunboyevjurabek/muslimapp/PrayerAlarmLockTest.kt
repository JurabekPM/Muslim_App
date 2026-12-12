package uz.turgunboyevjurabek.muslimapp

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.core.MyApplication
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerAlarmService
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderNotifications
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerAlarmActivity

/**
 * Run on a locked phone with -e lockedAlarm true, then dismiss by hand or via ADB.
 * With -e lockedAlarm relock, swipe Home, turn the display off and back on, then dismiss.
 */
class PrayerAlarmLockTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    private suspend fun awaitWindow(visible: Boolean): Intent? = withTimeout(12_000) {
        var window: Intent? = null
        do {
            delay(100)
            instrumentation.runOnMainSync {
                window = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                    .firstOrNull { it is PrayerAlarmActivity && it.hasWindowFocus() }?.intent
            }
        } while ((window != null) != visible)
        window
    }

    @Test fun previewWakesLockedPhoneAndStopsBeforeTimeout() = runBlocking {
        val mode = InstrumentationRegistry.getArguments().getString("lockedAlarm")
        assumeTrue(mode == "true" || mode == "relock")
        val app = instrumentation.targetContext.applicationContext as MyApplication
        val power = app.getSystemService(PowerManager::class.java)
        val guard = app.getSystemService(KeyguardManager::class.java)
        val manager = app.getSystemService(NotificationManager::class.java)
        val local = AppLanguage.load(app).localize(app)
        fun ring() = manager.activeNotifications.firstOrNull { it.id == ReminderNotifications.RING_ID }
        check(guard.isKeyguardLocked && !power.isInteractive) { "Lock the phone and switch the display off" }
        check(manager.areNotificationsEnabled() && ring() == null && PrayerAlarmService.deadline.value == null)
        var previewToken: String? = null
        try {
            instrumentation.runOnMainSync { app.reminders.preview() }
            withTimeout(5_000) { while (PrayerAlarmService.deadline.value == null) delay(50) }
            val due = checkNotNull(PrayerAlarmService.deadline.value)
            delay((due - SystemClock.elapsedRealtime() - 600).coerceAtLeast(0))
            assertTrue("Display must still be off before the alarm", !power.isInteractive && guard.isKeyguardLocked)
            withTimeout(5_000) { while (ring() == null) delay(100) }
            val notification = checkNotNull(ring()).notification
            assertEquals(local.getString(R.string.alarm_test), notification.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
            val current = checkNotNull(notification.extras.getString(ReminderNotifications.EXTRA_TOKEN))
            previewToken = current
            val initial = checkNotNull(awaitWindow(true))
            assertEquals(current, initial.data?.lastPathSegment)
            val deadline = initial.getLongExtra(ReminderNotifications.EXTRA_DEADLINE, 0)
            assertTrue(deadline > due)
            assertTrue(guard.isKeyguardLocked && power.isInteractive)
            if (mode == "relock") {
                instrumentation.sendStatus(0, Bundle().apply { putString("alarm.lock", "Waiting for Home and relock") })
                awaitWindow(false)
                withTimeout(10_000) { while (power.isInteractive) delay(100) }
                val restored = checkNotNull(awaitWindow(true))
                assertEquals(current, restored.data?.lastPathSegment)
                assertEquals(deadline, restored.getLongExtra(ReminderNotifications.EXTRA_DEADLINE, 0))
                assertTrue(guard.isKeyguardLocked && power.isInteractive)
            }
            instrumentation.sendStatus(0, Bundle().apply { putString("alarm.lock", "Visible, awaiting dismissal") })
            withTimeout(50_000) {
                while (PrayerAlarmService.isRinging(current) ||
                    ring()?.notification?.extras?.getString(ReminderNotifications.EXTRA_TOKEN) == current
                ) delay(150)
            }
            assertTrue("Alarm timed out instead of being dismissed", SystemClock.elapsedRealtime() - due < 59_000)
        } finally {
            instrumentation.runOnMainSync {
                PrayerAlarmService.cancelPreview()
                previewToken?.let { PrayerAlarmService.stopIfCurrent(it) }
            }
        }
    }
}
