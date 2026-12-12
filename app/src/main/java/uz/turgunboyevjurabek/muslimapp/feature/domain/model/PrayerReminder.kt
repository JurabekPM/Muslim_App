package uz.turgunboyevjurabek.muslimapp.feature.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

internal val scheduleZone: ZoneId = ZoneId.of("Asia/Tashkent")
internal val scheduleDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.uuuu", Locale.ROOT)

internal enum class ReminderPrayer(val key: String, val time: (PrayerTimes) -> String?) {
    Fajr("bomdod", PrayerTimes::bomdod),
    Dhuhr("peshin", PrayerTimes::peshin),
    Asr("asr", PrayerTimes::asr),
    Maghrib("shom", PrayerTimes::shom),
    Isha("xufton", PrayerTimes::xufton),
}

internal enum class WaveColor(val key: String) {
    Sunset("sunset"),
    Jade("jade"),
    Amber("amber"),
    Lilac("lilac");

    companion object {
        fun fromKey(key: String?): WaveColor = entries.firstOrNull { it.key == key } ?: Sunset
    }
}

internal data class ReminderSettings(
    val enabled: Boolean = false,
    val prayers: Set<String> = ReminderPrayer.entries.map { it.key }.toSet(),
    val sound: Boolean = true,
    val vibration: Boolean = true,
    val useShom: Boolean = false,
    val waveColor: WaveColor = WaveColor.Sunset,
)

internal data class ReminderEvent(val prayer: ReminderPrayer, val at: Instant) {
    val time: String get() = at.atZone(scheduleZone).toLocalTime().toString()
}

internal fun nextReminder(
    days: Map<LocalDate, PrayerTimes>, prayers: Set<String>, after: Instant,
): ReminderEvent? {
    for ((date, times) in days.toSortedMap()) {
        if (date < after.atZone(scheduleZone).toLocalDate()) continue
        for (prayer in ReminderPrayer.entries) {
            if (prayer.key !in prayers) continue
            val text = prayer.time(times) ?: continue
            val time = try { LocalTime.parse(text) } catch (_: DateTimeParseException) { continue }
            val instant = date.atTime(time).atZone(scheduleZone).toInstant()
            if (instant > after) return ReminderEvent(prayer, instant)
        }
    }
    return null
}
