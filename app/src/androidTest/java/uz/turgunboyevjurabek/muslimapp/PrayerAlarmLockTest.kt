package uz.turgunboyevjurabek.muslimapp

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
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
 * With -e lockedAlarm shom, exercise a continuous reversal and release on the real keyguard.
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
        assumeTrue(mode == "true" || mode == "relock" || mode == "shom")
        val app = instrumentation.targetContext.applicationContext as MyApplication
        val power = app.getSystemService(PowerManager::class.java)
        val guard = app.getSystemService(KeyguardManager::class.java)
        val manager = app.getSystemService(NotificationManager::class.java)
        val local = AppLanguage.load(app).localize(app)
        fun ring() = manager.activeNotifications.firstOrNull { it.id == ReminderNotifications.RING_ID }
        check(guard.isKeyguardLocked && !power.isInteractive) { "Lock the phone and switch the display off" }
        check(manager.areNotificationsEnabled() && ring() == null && PrayerAlarmService.deadline.value == null)
        var previewToken: String? = null
        val originalStyle = app.reminders.settings.value.useShom
        val preferences = app.getSharedPreferences("prayer_reminders", android.content.Context.MODE_PRIVATE)
        val hadStyle = preferences.contains("use_shom")
        try {
            instrumentation.runOnMainSync {
                if (mode == "shom") app.reminders.setShomLockScreen(true)
                app.reminders.preview()
            }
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
            if (mode == "shom") {
                assertTrue(initial.getBooleanExtra(ReminderNotifications.EXTRA_USE_SHOM, false))
                delay(800)
                instrumentation.sendStatus(0, Bundle().apply { putString("alarm.shom", "Ready") })
                delay(1_500)
                dragAndReverse(current)
                assertTrue(guard.isKeyguardLocked)
                awaitWindow(false)
            }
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
                if (mode == "shom") {
                    app.reminders.setShomLockScreen(originalStyle)
                    if (!hadStyle) preferences.edit().remove("use_shom").apply()
                }
            }
        }
    }

    private suspend fun dragAndReverse(token: String) {
        lateinit var view: View
        instrumentation.runOnMainSync {
            view = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                .filterIsInstance<PrayerAlarmActivity>().single().window.decorView
        }
        val start = SystemClock.uptimeMillis()
        fun send(action: Int, y: Float) = instrumentation.runOnMainSync {
            check(view.hasWindowFocus() && PrayerAlarmService.isRinging(token))
            val event = MotionEvent.obtain(start, SystemClock.uptimeMillis(), action,
                view.width * .77f, view.height * y / 786f, 0)
            try { view.dispatchTouchEvent(event) } finally { event.recycle() }
        }
        suspend fun move(from: Float, to: Float, duration: Long) {
            val since = SystemClock.uptimeMillis()
            do {
                delay(12)
                val p = ((SystemClock.uptimeMillis() - since).toFloat() / duration).coerceAtMost(1f)
                send(MotionEvent.ACTION_MOVE, from + (to - from) * p * p * (3 - 2 * p))
            } while (p < 1f)
        }
        send(MotionEvent.ACTION_DOWN, 705f)
        move(705f, 640f, 420)
        send(MotionEvent.ACTION_UP, 640f)
        delay(600)
        send(MotionEvent.ACTION_DOWN, 705f)
        move(705f, 20f, 1_500)
        delay(2_000)
        move(20f, 680f, 1_000)
        send(MotionEvent.ACTION_UP, 680f)
        delay(500)
        send(MotionEvent.ACTION_DOWN, 705f)
        move(705f, 315f, 920)
        send(MotionEvent.ACTION_UP, 315f)
        instrumentation.runOnMainSync { check(!PrayerAlarmService.isRinging(token)) }
    }
}
