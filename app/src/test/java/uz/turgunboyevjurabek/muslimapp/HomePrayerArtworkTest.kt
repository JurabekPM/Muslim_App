package uz.turgunboyevjurabek.muslimapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.PrayerTimes
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.daily.Bugungi
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.homePrayerDisplay
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.prayerArtworkFor
import java.time.LocalTime

class HomePrayerArtworkTest {
    private val day = Bugungi(
        featuredPrayer = "Hufton",
        featuredTime = "18:14",
        times = PrayerTimes("06:00", "07:15", "12:10", "15:09", "16:54", "18:14"),
    )

    @Test fun artworkFollowsEveryPrayerTimeIncludingSunrise() {
        val expected = mapOf(
            "05:59" to R.drawable.img_1,
            "06:00" to R.drawable.img_1,
            "07:15" to R.drawable.img_2,
            "12:10" to R.drawable.img_4,
            "15:09" to R.drawable.prayer_asr,
            "16:54" to R.drawable.img_3,
            "18:14" to R.drawable.img_5,
        )
        for ((clock, resource) in expected) {
            val displayed = day.homePrayerDisplay(LocalTime.parse(clock), currentDay = true)
            assertEquals(clock, resource, prayerArtworkFor(displayed.featured.featuredPrayer).image)
        }
    }

    @Test fun cachedDayKeepsItsFeaturedPrayerAndDoesNotStartACountdown() {
        val displayed = day.homePrayerDisplay(LocalTime.of(14, 30), currentDay = false)
        assertEquals(R.drawable.img_5, prayerArtworkFor(displayed.featured.featuredPrayer).image)
        assertEquals(-1, displayed.currentIndex)
        assertNull(displayed.interval)
    }
}
