package uz.turgunboyevjurabek.muslimapp.feature.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import androidx.core.content.edit
import java.time.Instant
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderEvent

internal class ReminderAlarm(private val context: Context, private val prefs: SharedPreferences) {
    private val manager = context.getSystemService(AlarmManager::class.java)
    val exact: Boolean get() = Build.VERSION.SDK_INT < 31 || manager.canScheduleExactAlarms()

    fun replace(region: String, next: ReminderEvent?, now: Instant, enabled: Boolean) {
        val identity = next?.let { Uri.Builder().scheme("prayer").authority("reminder")
            .appendPath(region).appendPath(it.prayer.key).appendPath(it.at.toEpochMilli().toString()).build() }
        val previous = prefs.getString("alarm_uri", null)?.let(Uri::parse)
        if (previous != null && previous != identity) {
            // Android may still be delivering a delayed alarm. A new event has its own identity
            // so it cannot overwrite the old broadcast while our receiver validates it.
            val oldTime = previous.lastPathSegment?.toLongOrNull() ?: 0L
            if (!enabled || oldTime > now.toEpochMilli() || previous.pathSegments.firstOrNull() != region) {
                val pending = operation(previous, PendingIntent.FLAG_NO_CREATE)
                if (pending != null) manager.cancel(pending)
            }
        }
        if (identity != previous) prefs.edit { putString("alarm_uri", identity?.toString()) }
        if (identity == null) return
        val pending = checkNotNull(operation(identity, PendingIntent.FLAG_UPDATE_CURRENT))
        val at = next.at.toEpochMilli()
        if (exact) {
            try {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                return
            } catch (_: SecurityException) {
                // Exact-alarm access can change between checking and scheduling.
            }
        }
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
    }

    private fun operation(uri: Uri, flags: Int): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION_DUE).setData(uri)
        return PendingIntent.getBroadcast(context, 180, intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    companion object {
        const val ACTION_DUE = "uz.turgunboyevjurabek.muslimapp.PRAYER_DUE"
    }
}
