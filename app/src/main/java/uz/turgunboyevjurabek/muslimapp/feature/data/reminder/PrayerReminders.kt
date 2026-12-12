package uz.turgunboyevjurabek.muslimapp.feature.data.reminder

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import uz.turgunboyevjurabek.muslimapp.feature.data.local.PrayerScheduleStore
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.*
import uz.turgunboyevjurabek.muslimapp.feature.domain.repository.RegionSelectionRepository

internal data class ReminderStatus(
    val region: Regions, val times: PrayerTimes?, val next: ReminderEvent?,
    val allowed: Boolean, val exact: Boolean,
)

@Singleton
internal class PrayerReminders @Inject constructor(
    @ApplicationContext private val context: Context,
    private val regions: RegionSelectionRepository,
    private val calendar: ReminderCalendar,
    private val store: PrayerScheduleStore,
) {
    private val prefs = context.getSharedPreferences("prayer_reminders", Context.MODE_PRIVATE)
    private val initial = ReminderSettings()
    private val mutableSettings = MutableStateFlow(ReminderSettings(
        prefs.getBoolean("enabled", false), prefs.getStringSet("prayers", initial.prayers)!!.toSet(),
        prefs.getBoolean("sound", true), prefs.getBoolean("vibration", true),
        useShom = prefs.getBoolean("use_shom", initial.useShom),
        waveColor = WaveColor.fromKey(prefs.getString("wave_color", null)),
    ))
    val settings = mutableSettings.asStateFlow()
    private val mutableStatus = MutableStateFlow<ReminderStatus?>(null)
    val status = mutableStatus.asStateFlow()
    private val notifications = ReminderNotifications(context)
    private val alarm = ReminderAlarm(context, prefs)
    private val jobs = context.getSystemService(JobScheduler::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Mutex()

    fun start() {
        scope.launch {
            combine(regions.selection.map { it.region }.distinctUntilChanged(), settings.map { it.enabled }
                .distinctUntilChanged()) { region, enabled -> region to enabled }
                .collect { (region, enabled) ->
                    if (enabled) {
                        if (jobs.getPendingJob(REFRESH_DAILY) == null || prefs.getString("refresh_region", null) != region.slug) {
                            scheduleRefresh()
                            prefs.edit { putString("refresh_region", region.slug) }
                        }
                    } else {
                        jobs.cancel(REFRESH_NOW)
                        jobs.cancel(REFRESH_DAILY)
                    }
                    if (enabled || status.value != null || prefs.contains("alarm_uri")) reconcile()
                }
        }
        scope.launch { store.changes.collect { if (settings.value.enabled) reconcile() } }
    }

    fun setLockStyle(useShom: Boolean, waveColor: WaveColor) {
        val current = settings.value
        update(current.copy(useShom = useShom, waveColor = if (useShom) waveColor else current.waveColor))
    }

    fun update(value: ReminderSettings) {
        val previous = settings.value
        if (value == previous) return
        // The lock screen is chosen at delivery. A style change must not replace scheduled alarms.
        val needsSync = value != previous.copy(useShom = value.useShom, waveColor = value.waveColor)
        prefs.edit {
            if (value.useShom != previous.useShom) putBoolean("use_shom", value.useShom)
            if (value.waveColor != previous.waveColor) putString("wave_color", value.waveColor.key)
            if (needsSync) {
                putBoolean("enabled", value.enabled)
                putStringSet("prayers", value.prayers)
                putBoolean("sound", value.sound)
                putBoolean("vibration", value.vibration)
            }
        }
        mutableSettings.value = value
        if (needsSync) sync()
    }

    fun sync() { scope.launch { reconcile() } }

    fun preview() {
        if (notifications.available(settings.value)) PrayerAlarmService.startPreview(context)
    }

    fun cancelPreview() = PrayerAlarmService.cancelPreview()

    internal suspend fun preparePreview() = lock.withLock {
        notifications.prepare(settings.value, regions.selection.first().region, null)
    }

    fun scheduleRefresh() {
        val service = ComponentName(context, ReminderRefreshJob::class.java)
        if (jobs.getPendingJob(REFRESH_DAILY) == null) {
            jobs.schedule(JobInfo.Builder(REFRESH_DAILY, service)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(86_400_000L).setPersisted(true).build())
        }
        jobs.schedule(JobInfo.Builder(REFRESH_NOW, service).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build())
    }

    suspend fun fetch() {
        if (settings.value.enabled) calendar.refresh(regions.selection.first().region)
        reconcile()
    }

    // Refresh and delivery share one lock so a stale broadcast cannot replace a newer plan.
    suspend fun reconcile(delivery: Intent? = null) = lock.withLock {
        val region = regions.selection.first().region
        val now = Instant.now()
        val today = now.atZone(scheduleZone).toLocalDate()
        val days = calendar.read(region, today)
        val s = settings.value
        val allowed = notifications.available(s)
        val exact = alarm.exact
        val active = s.enabled && allowed
        val parts = delivery?.data?.pathSegments.orEmpty()
        if (active && delivery?.action == ReminderAlarm.ACTION_DUE && parts.size == 3 && parts[0] == region.slug) {
            val at = Instant.ofEpochMilli(parts[2].toLongOrNull() ?: 0L)
            val due = nextReminder(days, s.prayers, at.minusMillis(1))
            val key = "${region.slug}/${parts[1]}"
            val delivered = if (prefs.getString("delivered_date", null) == today.toString())
                prefs.getStringSet("delivered_prayers", emptySet()).orEmpty() else emptySet()
            if (due != null && due.at == at && due.prayer.key == parts[1] &&
                now >= at && now < at.plusSeconds(3600) && key !in delivered) {
                notifications.post(s, region, due)
                prefs.edit(commit = true) {
                    putString("delivered_date", today.toString())
                    putStringSet("delivered_prayers", delivered + key)
                }
            }
        }
        val next = if (active) nextReminder(days, s.prayers, now) else null
        mutableStatus.value = ReminderStatus(region, days[today], next, allowed, exact)
        alarm.replace(region.slug, next, now, active)
    }

    companion object {
        private const val REFRESH_NOW = 7051
        private const val REFRESH_DAILY = 7052
    }
}
