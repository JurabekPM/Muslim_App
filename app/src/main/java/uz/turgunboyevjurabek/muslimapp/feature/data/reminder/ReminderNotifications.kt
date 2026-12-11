package uz.turgunboyevjurabek.muslimapp.feature.data.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import uz.turgunboyevjurabek.muslimapp.MainActivity
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.*

internal val ReminderPrayer.label: Int get() = when (this) {
    ReminderPrayer.Fajr -> R.string.fajr
    ReminderPrayer.Dhuhr -> R.string.dhuhr
    ReminderPrayer.Asr -> R.string.asr
    ReminderPrayer.Maghrib -> R.string.maghrib
    ReminderPrayer.Isha -> R.string.isha
}

internal class ReminderNotifications(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val tone = ("android.resource://${context.packageName}/raw/" +
        context.resources.getResourceEntryName(R.raw.prayer_reminder)).toUri()
    private val pulse = longArrayOf(0, 70, 100, 90)
    private fun channelId(s: ReminderSettings) = "prayer_reminders_${s.sound}_${s.vibration}"

    fun available(settings: ReminderSettings): Boolean {
        if (!manager.areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < 26 ||
            manager.getNotificationChannel(channelId(settings))?.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun post(settings: ReminderSettings, region: Regions, event: ReminderEvent?) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return
        if (!available(settings)) return
        val language = AppLanguage.load(context)
        val local = language.localize(context)
        val id = channelId(settings)
        if (Build.VERSION.SDK_INT >= 26) {
            val mode = when {
                settings.sound && settings.vibration -> R.string.tasbih_feedback_settings
                settings.sound -> R.string.reminder_sound
                settings.vibration -> R.string.reminder_vibration
                else -> R.string.reminder_silent
            }
            val channel = NotificationChannel(id, local.getString(R.string.reminder_title) + " · " +
                local.getString(mode), NotificationManager.IMPORTANCE_DEFAULT).apply {
                setSound(if (settings.sound) tone else null, AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION).build())
                if (settings.vibration) vibrationPattern = pulse
                enableVibration(settings.vibration)
            }
            manager.createNotificationChannel(channel)
        }
        val open = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        val title = event?.let { local.getString(R.string.reminder_arrived, local.getString(it.prayer.label)) }
            ?: local.getString(R.string.reminder_preview)
        val body = listOfNotNull(region.localizedBaseName(language.locale), event?.time).joinToString(" · ")
        val builder = NotificationCompat.Builder(local, id)
            .setSmallIcon(R.drawable.ic_reminder_bell).setContentTitle(title).setContentText(body)
            .setWhen(event?.at?.toEpochMilli() ?: System.currentTimeMillis())
            .setAutoCancel(true).setContentIntent(PendingIntent.getActivity(context, 181, open,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        if (Build.VERSION.SDK_INT < 26) {
            if (settings.sound) builder.setSound(tone)
            if (settings.vibration) builder.setVibrate(pulse)
        }
        manager.notify(if (event == null) 182 else 181, builder.build())
    }
}
