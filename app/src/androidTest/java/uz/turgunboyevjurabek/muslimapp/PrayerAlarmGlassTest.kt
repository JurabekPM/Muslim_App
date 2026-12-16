package uz.turgunboyevjurabek.muslimapp

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.WindowManager
import android.view.View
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
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.prefersLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerMotionEnabled
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerAlarmOverlay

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

    private fun arrivalWindow(): View? = WindowInspector.getGlobalWindowViews().singleOrNull { view ->
        val params = view.layoutParams as? WindowManager.LayoutParams
        params?.title?.toString() == "Muslim App • Prayer arrival"
    }

    @Test fun arrivalKeepsOneCardAndReleasesTheFullScreenLayer() = runBlocking {
        val app = instrumentation.targetContext.applicationContext as MyApplication
        val manager = app.getSystemService(NotificationManager::class.java)
        val notifications = ReminderNotifications(app)
        val settings = ReminderSettings(sound = false, vibration = false)
        fun ring() = manager.activeNotifications.singleOrNull { it.id == ReminderNotifications.RING_ID }
        fun ringToken() = ring()?.notification?.extras?.getString(ReminderNotifications.EXTRA_TOKEN)
        assumeTrue(app.getSystemService(PowerManager::class.java).isInteractive &&
            !app.getSystemService(KeyguardManager::class.java).isKeyguardLocked)
        assumeTrue(Settings.canDrawOverlays(app) && notifications.available(settings) && app.prayerMotionEnabled())
        assumeTrue(ring() == null && PrayerAlarmService.deadline.value == null)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val surface = InstrumentationRegistry.getArguments().getString("prismSurface")
            var token: String? = null
            try {
                if (surface == "home" || surface == "settings") {
                    scenario.onActivity { app.reminders.preview() }
                    withTimeout(5_000) { while (PrayerAlarmService.deadline.value == null) delay(30) }
                    val command = if (surface == "home") "input keyevent KEYCODE_HOME"
                        else "am start -a android.settings.SETTINGS"
                    instrumentation.uiAutomation.executeShellCommand(command).close()
                } else {
                    val signal = checkNotNull(notifications.prepare(settings, Regions.resolve(null), null))
                    token = checkNotNull(signal.data?.lastPathSegment)
                    scenario.onActivity { it.startService(signal) }
                }
                var cardArrived = false
                var pulseAlone = false
                var pulseReachedScreen = false
                var appWaveRunning = false
                var pulseSeenAt = 0L
                withTimeout(15_000) {
                    while (!cardArrived) {
                        instrumentation.runOnMainSync {
                            val layer = arrivalWindow()
                            if (layer != null) {
                                val foregroundPhase = PrayerAlarmOverlay.foregroundWave.value?.value
                                appWaveRunning = appWaveRunning || (foregroundPhase != null && foregroundPhase in 0f..<1f)
                                if (pulseSeenAt == 0L) pulseSeenAt = SystemClock.uptimeMillis()
                                val params = layer.layoutParams as WindowManager.LayoutParams
                                val activeToken = ringToken()
                                if (token == null) token = activeToken
                                pulseAlone = pulseAlone || glassViews().isEmpty()
                                pulseReachedScreen = pulseReachedScreen || layer.height > layer.resources.displayMetrics.heightPixels * .85f
                                cardArrived = glassViews().size == 1 && token != null && activeToken == token
                                assertEquals(WindowManager.LayoutParams.MATCH_PARENT, params.height)
                                assertTrue(params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE != 0)
                            }
                        }
                        if (!cardArrived) delay(16)
                    }
                }
                assertTrue("The full-screen pulse leads into the compact card", pulseAlone)
                assertTrue("The pulse must cover the display, beyond the card's touch bounds", pulseReachedScreen)
                assertTrue("Muslim App shares the active overlay animation phase", appWaveRunning)
                val blurAvailable = Build.VERSION.SDK_INT >= 31 &&
                    app.getSystemService(WindowManager::class.java).isCrossWindowBlurEnabled &&
                    !app.prefersLightweightRendering()
                var durationObserved = 0L
                var maxBlur = 0
                withTimeout(3_000) {
                    var gone = false
                    while (!gone) {
                        instrumentation.runOnMainSync {
                            val params = arrivalWindow()?.layoutParams as? WindowManager.LayoutParams
                            gone = params == null
                            if (params != null) {
                                durationObserved = SystemClock.uptimeMillis() - pulseSeenAt
                                if (Build.VERSION.SDK_INT >= 31) maxBlur = maxOf(maxBlur, params.blurBehindRadius)
                            }
                        }
                        if (!gone) delay(30)
                    }
                }
                assertTrue("The wave should still be visible after its former 810ms duration", durationObserved >= 1_050L)
                if (blurAvailable) assertTrue("The underlying windows should briefly soften", maxBlur > 0)
                instrumentation.sendStatus(0, Bundle().apply {
                    putString("alarm.arrival", "Visible for ${durationObserved}ms, backdrop radius ${maxBlur}px")
                })
                assertEquals(1, glassWindows())
                instrumentation.runOnMainSync { assertNull(PrayerAlarmOverlay.foregroundWave.value) }
                assertEquals(token, ringToken())
                ring()?.notification?.actions?.single()?.actionIntent?.send()
                withTimeout(3_000) { while (ring() != null || glassWindows() != 0) delay(30) }
            } finally {
                instrumentation.runOnMainSync {
                    PrayerAlarmService.cancelPreview()
                    (token ?: ringToken())?.let { PrayerAlarmService.stopIfCurrent(it) }
                }
            }
        }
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
