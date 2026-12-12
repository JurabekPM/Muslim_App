package uz.turgunboyevjurabek.muslimapp

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.content.edit
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import java.util.concurrent.FutureTask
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
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.WaveColor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerAlarmActivity

/**
 * Run on a locked phone with -e lockedAlarm true, then dismiss by hand or via ADB.
 * With -e lockedAlarm relock, swipe Home, turn the display off and back on, then dismiss.
 * With -e lockedAlarm sleep, leave through Home and turn the screen off without manually waking it.
 * With -e lockedAlarm swipe, use the bottom edge gesture on a gesture-navigation device instead.
 * With -e lockedAlarm shom, exercise a continuous reversal and release on the real keyguard.
 * With -e lockedAlarm classic, hold the raised stop button for a second, then release.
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
        val autoRelock = mode == "sleep" || mode == "swipe"
        assumeTrue(autoRelock || mode in setOf("true", "relock", "shom", "classic"))
        val app = instrumentation.targetContext.applicationContext as MyApplication
        val power = app.getSystemService(PowerManager::class.java)
        val guard = app.getSystemService(KeyguardManager::class.java)
        val manager = app.getSystemService(NotificationManager::class.java)
        val local = AppLanguage.load(app).localize(app)
        fun ring() = manager.activeNotifications.firstOrNull { it.id == ReminderNotifications.RING_ID }
        check(guard.isKeyguardLocked && !power.isInteractive) { "Lock the phone and switch the display off" }
        check(manager.areNotificationsEnabled() && ring() == null && PrayerAlarmService.deadline.value == null)
        var previewToken: String? = null
        val original = app.reminders.settings.value
        val preferred = if (mode == "classic") WaveColor.Lilac else WaveColor.Jade
        val color = if (original.waveColor == preferred) WaveColor.Amber else preferred
        val preferences = app.getSharedPreferences("prayer_reminders", android.content.Context.MODE_PRIVATE)
        val hadStyle = preferences.contains("use_shom")
        val previousColor = preferences.getString("wave_color", null)
        try {
            instrumentation.runOnMainSync {
                if (mode == "shom") app.reminders.setLockStyle(true, color)
                if (mode == "classic") app.reminders.setLockStyle(false, color)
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
            if (mode == "classic") {
                assertTrue(!initial.getBooleanExtra(ReminderNotifications.EXTRA_USE_SHOM, true))
                assertEquals(color.key, initial.getStringExtra(ReminderNotifications.EXTRA_WAVE_COLOR))
                dismissClassic(current, local.getString(R.string.alarm_stop))
                assertTrue(guard.isKeyguardLocked)
            }
            if (mode == "shom") {
                assertTrue(initial.getBooleanExtra(ReminderNotifications.EXTRA_USE_SHOM, false))
                assertEquals(color.key, initial.getStringExtra(ReminderNotifications.EXTRA_WAVE_COLOR))
                delay(800)
                instrumentation.sendStatus(0, Bundle().apply { putString("alarm.shom", "Ready") })
                delay(1_500)
                dragAndReverse(current)
                assertTrue(guard.isKeyguardLocked)
                awaitWindow(false)
            }
            if (mode == "relock" || autoRelock) {
                instrumentation.sendStatus(0, Bundle().apply { putString("alarm.lock", "Waiting for Home and relock") })
                if (autoRelock) {
                    delay(800)
                    val home = if (mode == "swipe") onMain {
                        val root = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                            .filterIsInstance<PrayerAlarmActivity>().single().window.decorView
                        check(root.hasWindowFocus() && PrayerAlarmService.isRinging(current))
                        val x = root.width / 2
                        "input swipe $x ${root.height - 1} $x ${root.height * 3 / 5} 220"
                    } else "input keyevent KEYCODE_HOME"
                    instrumentation.uiAutomation.executeShellCommand(home).close()
                }
                awaitWindow(false)
                if (autoRelock) {
                    delay(700)
                    check(onMain { PrayerAlarmService.isRinging(current) })
                    assertTrue("Home should leave the alarm hidden until relock",
                        onMain { ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                            .none { it is PrayerAlarmActivity && it.hasWindowFocus() } })
                    instrumentation.uiAutomation.executeShellCommand("input keyevent KEYCODE_SLEEP").close()
                }
                withTimeout(10_000) { while (power.isInteractive) delay(40) }
                val offAt = SystemClock.elapsedRealtime()
                val restored = checkNotNull(awaitWindow(true))
                assertEquals(current, restored.data?.lastPathSegment)
                assertEquals(deadline, restored.getLongExtra(ReminderNotifications.EXTRA_DEADLINE, 0))
                assertTrue(guard.isKeyguardLocked && power.isInteractive)
                if (autoRelock) {
                    val active = checkNotNull(ring()).notification
                    assertEquals(current, active.extras.getString(ReminderNotifications.EXTRA_TOKEN))
                    instrumentation.sendStatus(0, Bundle().apply {
                        putString("alarm.lock", "Restored in ${SystemClock.elapsedRealtime() - offAt}ms with same deadline")
                    })
                    active.actions.single().actionIntent.send()
                    awaitWindow(false)
                }
            }
            if (mode == "true" || mode == "relock") {
                instrumentation.sendStatus(0, Bundle().apply { putString("alarm.lock", "Visible, awaiting dismissal") })
            }
            withTimeout(50_000) {
                while (PrayerAlarmService.isRinging(current) ||
                    ring()?.notification?.extras?.getString(ReminderNotifications.EXTRA_TOKEN) == current
                ) delay(150)
            }
            assertTrue("Alarm timed out instead of being dismissed", SystemClock.elapsedRealtime() - due < 59_000)
        } finally {
            onMain<Unit> {
                PrayerAlarmService.cancelPreview()
                previewToken?.let { PrayerAlarmService.stopIfCurrent(it) }
                if (mode == "shom" || mode == "classic") {
                    val current = app.reminders.settings.value
                    app.reminders.update(current.copy(useShom = original.useShom, waveColor = original.waveColor))
                    preferences.edit {
                        if (!hadStyle) remove("use_shom")
                        putString("wave_color", previousColor)
                    }
                    assertEquals(original, app.reminders.settings.value)
                    assertEquals(hadStyle, preferences.contains("use_shom"))
                    assertEquals(original.useShom, preferences.getBoolean("use_shom", false))
                    assertEquals(previousColor, preferences.getString("wave_color", null))
                }
            }
        }
    }

    // Surface failures on the test thread so the finally block can restore the saved style.
    private fun <T> onMain(block: () -> T): T {
        val task = FutureTask<T> { block() }
        instrumentation.runOnMainSync(task)
        return task.get()
    }

    private suspend fun dismissClassic(token: String, label: String) {
        // Locate the localized Compose button even on a landscape or large-font lock screen.
        fun findStop(node: AccessibilityNodeInfo?): Rect? {
            if (node == null) return null
            if (node.isVisibleToUser && (node.text?.toString() == label || node.contentDescription?.toString() == label)) {
                return Rect().also { node.getBoundsInScreen(it) }
            }
            for (index in 0 until node.childCount) findStop(node.getChild(index))?.let { return it }
            return null
        }
        val button = withTimeout(5_000) {
            var bounds: Rect?
            do {
                delay(100)
                bounds = findStop(instrumentation.uiAutomation.rootInActiveWindow)
            } while (bounds == null || bounds.isEmpty)
            checkNotNull(bounds)
        }
        val activity = onMain {
            ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                .filterIsInstance<PrayerAlarmActivity>().single()
        }
        val distance = onMain {
            val view = activity.window.decorView
            val origin = IntArray(2)
            view.getLocationOnScreen(origin)
            button.offset(-origin[0], -origin[1])
            minOf(view.width, view.height) * .34f
        }
        val animated = Settings.Global.getFloat(activity.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        var start = SystemClock.uptimeMillis()
        fun send(action: Int, progress: Float, drift: Float = 0f) = onMain<Unit> {
            val view = activity.window.decorView
            check(view.hasWindowFocus() && PrayerAlarmService.isRinging(token))
            if (action == MotionEvent.ACTION_DOWN) start = SystemClock.uptimeMillis()
            val event = MotionEvent.obtain(start, SystemClock.uptimeMillis(), action,
                button.exactCenterX() + distance * drift, button.exactCenterY() - distance * progress, 0)
            try { view.dispatchTouchEvent(event) } finally { event.recycle() }
            if (action == MotionEvent.ACTION_UP && progress == 0f) {
                assertTrue("Reversing must preserve playback", PrayerAlarmService.isRinging(token))
            } else if (action == MotionEvent.ACTION_UP) {
                assertTrue("Playback must stop on release", !PrayerAlarmService.isRinging(token))
                if (animated) assertTrue("Window must stay open for the exit animation", !activity.isFinishing)
            }
        }
        delay(850)
        // Ease back slowly with a lateral drift, through the release threshold and the diagonal.
        send(MotionEvent.ACTION_DOWN, 0f)
        for (frame in 1..20) {
            delay(16)
            send(MotionEvent.ACTION_MOVE, frame / 20f)
        }
        for (frame in 1..90) {
            delay(20)
            val fraction = frame / 90f
            send(MotionEvent.ACTION_MOVE, 1f - fraction, drift = .42f * fraction)
        }
        send(MotionEvent.ACTION_UP, 0f, drift = .42f)
        delay(300)
        // Reverse an armed drag sharply back to the exact starting point, then try again.
        send(MotionEvent.ACTION_DOWN, 0f)
        for (frame in 1..26) {
            delay(16)
            send(MotionEvent.ACTION_MOVE, frame / 18f)
        }
        delay(240)
        for (frame in 1..9) {
            delay(16)
            send(MotionEvent.ACTION_MOVE, (26f / 18f) * (1f - frame / 9f))
        }
        send(MotionEvent.ACTION_UP, 0f)
        delay(1_600)
        send(MotionEvent.ACTION_DOWN, 0f)
        for (frame in 1..30) {
            delay(16)
            send(MotionEvent.ACTION_MOVE, frame / 30f)
        }
        instrumentation.sendStatus(0, Bundle().apply { putString("alarm.classic", "Holding") })
        delay(1_000)
        send(MotionEvent.ACTION_UP, 1f)
        awaitWindow(false)
        assertTrue(onMain { activity.isFinishing || activity.isDestroyed })
    }

    private suspend fun dragAndReverse(token: String) {
        lateinit var view: View
        instrumentation.runOnMainSync {
            view = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                .filterIsInstance<PrayerAlarmActivity>().single().window.decorView
        }
        var start = SystemClock.uptimeMillis()
        fun send(action: Int, y: Float) = instrumentation.runOnMainSync {
            check(view.hasWindowFocus() && PrayerAlarmService.isRinging(token))
            if (action == MotionEvent.ACTION_DOWN) start = SystemClock.uptimeMillis()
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
        move(20f, 710f, 245)
        send(MotionEvent.ACTION_UP, 710f)
        delay(1_600)
        instrumentation.runOnMainSync { check(PrayerAlarmService.isRinging(token)) }
        send(MotionEvent.ACTION_DOWN, 705f)
        move(705f, 315f, 920)
        send(MotionEvent.ACTION_UP, 315f)
        instrumentation.runOnMainSync { check(!PrayerAlarmService.isRinging(token)) }
    }
}
