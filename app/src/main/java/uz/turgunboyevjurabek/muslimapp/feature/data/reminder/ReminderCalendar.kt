package uz.turgunboyevjurabek.muslimapp.feature.data.reminder

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeParseException
import javax.inject.Inject
import uz.turgunboyevjurabek.muslimapp.feature.data.local.PrayerScheduleStore
import uz.turgunboyevjurabek.muslimapp.feature.data.local.ScheduleCacheFormat
import uz.turgunboyevjurabek.muslimapp.feature.data.repository.RemotePrayerScheduleRepository
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.*
import uz.turgunboyevjurabek.muslimapp.feature.domain.repository.SavedSchedule

internal class ReminderCalendar @Inject constructor(
    private val store: PrayerScheduleStore,
    private val remote: RemotePrayerScheduleRepository,
) {
    suspend fun read(region: Regions, today: LocalDate): Map<LocalDate, PrayerTimes> {
        val days = mutableMapOf<LocalDate, Pair<Long, PrayerTimes>>()
        fun insert(dateText: String?, times: PrayerTimes?, savedAt: Long) {
            if (times == null || dateText == null) return
            val date = try { LocalDate.parse(dateText, scheduleDateFormat) } catch (_: DateTimeParseException) { return }
            if (date >= today && savedAt >= (days[date]?.first ?: 0L)) days[date] = savedAt to times
        }
        val month = YearMonth.from(today)
        for (period in listOf(month, month.plusMonths(1))) {
            store.read("monthly:${region.slug}", period.toString(), ScheduleCacheFormat.Monthly)?.let { entry ->
                entry.data.forEach { insert(it.date, it.times, entry.savedAt) }
            }
        }
        store.read("weekly:${region.slug}", today.toString(), ScheduleCacheFormat.Weekly)?.let { entry ->
            entry.data.forEach { insert(it.date, it.times, entry.savedAt) }
        }
        store.read("daily:${region.slug}", today.toString(), ScheduleCacheFormat.Daily)?.let { entry ->
            insert(entry.data.date, entry.data.times, entry.savedAt)
        }
        return days.mapValues { it.value.second }
    }

    suspend fun refresh(region: Regions) {
        val today = LocalDate.now(scheduleZone)
        val month = YearMonth.from(today)
        val periods = if (today.plusDays(7).month != today.month) listOf(month, month.plusMonths(1)) else listOf(month)
        for (period in periods) {
            val bucket = "monthly:${region.slug}"
            val cached = store.read(bucket, period.toString(), ScheduleCacheFormat.Monthly)
            if (cached?.period == period.toString() && System.currentTimeMillis() - cached.savedAt in 0L..86_399_999L) continue
            val days = remote.getMonthlySchedule(region, period)
            store.write(bucket, SavedSchedule(days, period.toString(), System.currentTimeMillis()), ScheduleCacheFormat.Monthly)
        }
    }
}
