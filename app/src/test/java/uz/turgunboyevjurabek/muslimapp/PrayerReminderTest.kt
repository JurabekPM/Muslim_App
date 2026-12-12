package uz.turgunboyevjurabek.muslimapp

import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.*
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.*

class PrayerReminderTest {
    private val date = LocalDate.of(2026, 12, 31)
    private val times = PrayerTimes("05:59", "07:22", "12:06", "15:09", "16:54", "18:13")
    private val prayers = ReminderSettings().prayers
    private fun at(time: String) = date.atTime(LocalTime.parse(time)).atZone(scheduleZone).toInstant()

    @Test fun waveColorsUseStableKeysAndDefaultToTheOriginalSunset() {
        assertEquals(listOf("sunset", "jade", "amber", "lilac"), WaveColor.entries.map { it.key })
        for (color in WaveColor.entries) assertEquals(color, WaveColor.fromKey(color.key))
        assertEquals(WaveColor.Sunset, ReminderSettings().waveColor)
        assertEquals(WaveColor.Sunset, WaveColor.fromKey(null))
        assertEquals(WaveColor.Sunset, WaveColor.fromKey("unknown"))
    }

    @Test fun sunriseAndElapsedPrayersAreSkipped() {
        val result = nextReminder(mapOf(date to times), prayers, at("05:59"))
        assertEquals(ReminderPrayer.Dhuhr, result?.prayer)
        assertEquals(at("12:06"), result?.at)
    }

    @Test fun selectedPrayerRollsOverMonthAndYearUsingTomorrowsActualTime() {
        val tomorrow = date.plusDays(1)
        val days = mapOf(tomorrow to times.copy(bomdod = "06:01"), date to times)
        val result = nextReminder(days, setOf("bomdod"), at("18:14"))
        assertEquals(tomorrow.atTime(6, 1).atZone(scheduleZone).toInstant(), result?.at)
    }

    @Test fun missingFutureScheduleOrEmptySelectionHasNoAlarm() {
        assertNull(nextReminder(mapOf(date to times), prayers, at("18:14")))
        assertNull(nextReminder(mapOf(date to times), emptySet(), at("00:00")))
        assertNull(nextReminder(mapOf(date.minusDays(1) to times), prayers, at("00:00")))
    }

    @Test fun invalidTimeDoesNotPreventOtherSelectedPrayers() {
        val result = nextReminder(mapOf(date to times.copy(bomdod = "28:77", peshin = null)), prayers, at("00:00"))
        assertEquals(ReminderPrayer.Asr, result?.prayer)
    }
}
