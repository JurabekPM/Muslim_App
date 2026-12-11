package uz.turgunboyevjurabek.muslimapp.feature.data.reminder

import android.app.job.JobParameters
import android.app.job.JobService
import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.*

@AndroidEntryPoint
internal class ReminderReceiver : BroadcastReceiver() {
    @Inject lateinit var reminders: PrayerReminders
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ReminderAlarm.ACTION_DUE, Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> Unit
            else -> return
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { reminders.reconcile(intent) } finally { pending.finish() }
        }
    }
}

@AndroidEntryPoint
internal class ReminderRefreshJob : JobService() {
    @Inject lateinit var reminders: PrayerReminders
    private val tasks = mutableMapOf<Int, Job>()
    override fun onStartJob(params: JobParameters): Boolean {
        tasks[params.jobId] = CoroutineScope(Dispatchers.Main).launch {
            val retry = try {
                withContext(Dispatchers.IO) { reminders.fetch() }
                false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("PrayerReminders", "Schedule refresh failed", e)
                true
            }
            tasks.remove(params.jobId)
            jobFinished(params, retry)
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean {
        tasks.remove(params.jobId)?.cancel()
        return reminders.settings.value.enabled
    }
}
