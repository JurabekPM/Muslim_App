package uz.turgunboyevjurabek.muslimapp

import android.app.Notification
import android.app.NotificationManager
import android.os.Build
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.AlarmPresentation
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderNotifications
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerAlarmService
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.label
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.*
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.palette

class PrayerAlarmTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val manager = context.getSystemService(NotificationManager::class.java)
    private operator fun NotificationManager.get(id: Int) = activeNotifications.firstOrNull { it.id == id }
    private val StatusBarNotification.token get() = notification.extras.getString(ReminderNotifications.EXTRA_TOKEN)

    @Test fun lockScreenReceivesJustThePrayerNameWithoutShorteningTheNotification() {
        val notifications = ReminderNotifications(context)
        val settings = ReminderSettings(sound = false, vibration = false)
        assumeTrue(notifications.available(settings))
        val local = AppLanguage.load(context).localize(context)
        val region = Regions.resolve(null)
        for (prayer in ReminderPrayer.entries) {
            val signal = checkNotNull(notifications.prepare(settings, region, ReminderEvent(prayer, Instant.now())))
            val name = local.getString(prayer.label)
            assertEquals(name, signal.getStringExtra(ReminderNotifications.EXTRA_SHORT_TITLE))
            assertEquals(local.getString(R.string.reminder_arrived, name),
                signal.getStringExtra(ReminderNotifications.EXTRA_TITLE))
        }
        val preview = checkNotNull(notifications.prepare(settings, region, null))
        assertEquals(local.getString(R.string.alarm_test_short),
            preview.getStringExtra(ReminderNotifications.EXTRA_SHORT_TITLE))
        assertEquals(local.getString(R.string.alarm_test), preview.getStringExtra(ReminderNotifications.EXTRA_TITLE))
    }

    @Test fun previewAndPrayerRetainTheSameColorForLockOverlayAndFallback() {
        val notifications = ReminderNotifications(context)
        val settings = ReminderSettings(sound = false, vibration = false)
        assumeTrue(notifications.available(settings))
        val region = Regions.resolve(null)
        val prayer = ReminderEvent(ReminderPrayer.Fajr, Instant.now())
        for (wave in listOf(false, true)) for (color in WaveColor.entries) {
            for (event in listOf(prayer, null)) {
                val style = settings.copy(useShom = wave, waveColor = color)
                val signal = checkNotNull(notifications.prepare(style, region, event))
                assertEquals(wave, signal.getBooleanExtra(ReminderNotifications.EXTRA_USE_SHOM, !wave))
                assertEquals(color.key, signal.getStringExtra(ReminderNotifications.EXTRA_WAVE_COLOR))
                val normal = notifications.build(signal, AlarmPresentation.Glass, systemPlayback = false)
                val fallback = notifications.build(signal, AlarmPresentation.Banner, systemPlayback = true)
                assertEquals(color.palette.depth[2], normal.color)
                assertEquals(normal.color, fallback.color)
            }
        }
    }

    @Test fun notificationTapIsDistinctFromStopAndRepostingUsesOnlyRemainingTime() {
        val notifications = ReminderNotifications(context)
        val settings = ReminderSettings(sound = false, vibration = false)
        assumeTrue(notifications.available(settings))
        val signal = checkNotNull(notifications.prepare(settings, Regions.resolve(null), null))
            .putExtra(ReminderNotifications.EXTRA_DEADLINE, SystemClock.elapsedRealtime() + 8_000)
        val cases = listOf(
            AlarmPresentation.Glass to false,
            AlarmPresentation.Banner to false,
            AlarmPresentation.Banner to true,
            AlarmPresentation.Lock to false,
            AlarmPresentation.Lock to true,
        )
        for ((presentation, system) in cases) {
            val notification = notifications.build(signal, presentation, systemPlayback = system)
            val tap = checkNotNull(notification.contentIntent)
            if (Build.VERSION.SDK_INT >= 31) assertTrue(tap.isActivity)
            assertNotEquals(tap, notification.actions.single().actionIntent)
            if (presentation == AlarmPresentation.Lock) {
                assertNotNull(notification.fullScreenIntent)
                assertNotEquals(tap, notification.fullScreenIntent)
            } else assertNull(notification.fullScreenIntent)
            assertEquals(system, notification.flags and Notification.FLAG_INSISTENT != 0)
            if (Build.VERSION.SDK_INT >= 26) assertTrue(notification.timeoutAfter in 1L..8_000L)
        }
    }

    @Test fun cancelDuringCountdownLeavesNoAlarm() = runBlocking {
        assumeTrue(manager.areNotificationsEnabled() && manager[ReminderNotifications.RING_ID] == null)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { PrayerAlarmService.startPreview(it) }
            withTimeout(5_000) { while (PrayerAlarmService.deadline.value == null) delay(50) }
            val due = checkNotNull(PrayerAlarmService.deadline.value)
            withTimeout(3_000) { while (manager.activeNotifications.none { it.notification.actions?.size == 1 }) delay(50) }
            manager.activeNotifications.single { it.notification.actions?.size == 1 && it.notification.extras
                .getBoolean(android.app.Notification.EXTRA_CHRONOMETER_COUNT_DOWN) }.notification.actions.single().actionIntent.send()
            withTimeout(3_000) { while (PrayerAlarmService.deadline.value != null) delay(50) }
            delay((due - SystemClock.elapsedRealtime()).coerceAtLeast(0) + 400)
            assertNull(manager[ReminderNotifications.RING_ID])
        }
    }

    @Test fun delayedPreviewRingsOutsideTheAppAndExpires() = runBlocking {
        assumeTrue(manager.areNotificationsEnabled())
        val id = ReminderNotifications.RING_ID
        assumeTrue(manager[id] == null && PrayerAlarmService.deadline.value == null)
        val start = SystemClock.elapsedRealtime()
        var previewToken: String? = null
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { PrayerAlarmService.startPreview(it) }
            withTimeout(5_000) { while (PrayerAlarmService.deadline.value == null) delay(50) }
            val due = checkNotNull(PrayerAlarmService.deadline.value)
            instrumentation.uiAutomation.executeShellCommand("input keyevent KEYCODE_HOME").close()
            try {
                withTimeout(15_000) { while (manager[id] == null) delay(100) }
                val arrived = SystemClock.elapsedRealtime()
                val alarm = checkNotNull(manager[id])
                assertTrue("Preview started too early", arrived >= due - 150)
                assertTrue("Countdown did not run", arrived - start >= 9_800)
                val local = AppLanguage.load(context).localize(context)
                assertEquals(local.getString(R.string.alarm_test),
                    alarm.notification.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
                previewToken = checkNotNull(alarm.token)
                val glass = Build.VERSION.SDK_INT >= 26 &&
                    alarm.notification.channelId == ReminderNotifications.GLASS_CHANNEL
                assertNotNull(alarm.notification.contentIntent)
                assertNull(alarm.notification.fullScreenIntent)
                assertTrue(alarm.notification.extras.getBoolean(android.app.Notification.EXTRA_CHRONOMETER_COUNT_DOWN))
                if (Build.VERSION.SDK_INT >= 37) {
                    val style = Notification.Builder.recoverBuilder(context, alarm.notification).style
                    assertTrue((style as? Notification.MetricStyle)?.criticalMetric?.value is Notification.Metric.TimeDifference)
                }
                if (!glass && Build.VERSION.SDK_INT >= 36) {
                    assertTrue(alarm.notification.hasPromotableCharacteristics())
                    instrumentation.sendStatus(0, android.os.Bundle().apply {
                        putString("alarm.live", "allowed=${manager.canPostPromotedNotifications()}, promoted=${alarm.notification.flags and android.app.Notification.FLAG_PROMOTED_ONGOING != 0}")
                    })
                }
                val stop = alarm.notification.actions.single()
                assertEquals(local.getString(R.string.alarm_stop), stop.title)
                assertTrue(alarm.notification.flags and android.app.Notification.FLAG_FOREGROUND_SERVICE != 0)
                if (Build.VERSION.SDK_INT >= 26) assertTrue(alarm.notification.timeoutAfter in 55_000L..60_000L)
                delay(55_000)
                assertEquals(alarm.token, manager[id]?.token)
                withTimeout(9_000) { while (manager[id]?.token == alarm.token) delay(100) }
                val duration = SystemClock.elapsedRealtime() - arrived
                instrumentation.sendStatus(0, android.os.Bundle().apply {
                    putString("alarm.timing", "previewOffsetMs=${arrived - due}, durationMs=$duration")
                })
                assertTrue("Unexpected ringing duration: $duration", duration in 59_000..63_000)
            } finally {
                instrumentation.runOnMainSync {
                    if (PrayerAlarmService.deadline.value == due) PrayerAlarmService.cancelPreview()
                    previewToken?.let { PrayerAlarmService.stopIfCurrent(it) }
                }
            }
        }
    }

    @Test fun realPrayerHasPriorityAndOldStopCannotDismissAnotherAlarm() = runBlocking {
        val notifications = ReminderNotifications(context)
        val settings = ReminderSettings(sound = false, vibration = false)
        val region = Regions.resolve(null)
        assumeTrue(notifications.available(settings))
        val id = ReminderNotifications.RING_ID
        assumeTrue(manager[id] == null)
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            notifications.post(settings, region, null)
            withTimeout(5_000) { while (manager[id] == null) delay(50) }
            val test = checkNotNull(manager[id])
            notifications.post(settings, region, ReminderEvent(ReminderPrayer.Asr, Instant.now()))
            withTimeout(5_000) { while (manager[id]?.token in setOf(null, test.token)) delay(50) }
            val prayer = checkNotNull(manager[id])
            test.notification.actions.first().actionIntent.send()
            notifications.post(settings, region, null)
            delay(500)
            assertEquals(prayer.token, manager[id]?.token)
            prayer.notification.actions.first().actionIntent.send()
            withTimeout(3_000) { while (manager[id] != null) delay(50) }
        } finally {
            scenario.close()
            manager[id]?.notification?.actions?.firstOrNull()?.actionIntent?.send()
        }
    }
}
