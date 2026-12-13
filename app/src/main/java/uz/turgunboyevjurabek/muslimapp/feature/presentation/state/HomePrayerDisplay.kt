package uz.turgunboyevjurabek.muslimapp.feature.presentation.state

import uz.turgunboyevjurabek.muslimapp.feature.domain.model.daily.Bugungi
import java.time.LocalTime

internal data class HomePrayerDisplay(
    val featured: Bugungi,
    val slots: List<Pair<String, String?>>,
    val currentIndex: Int,
    val nextName: String?,
    val interval: PrayerInterval?,
)

internal fun Bugungi.homePrayerDisplay(now: LocalTime, currentDay: Boolean): HomePrayerDisplay {
    val slots = listOf(
        "Bomdod" to times?.bomdod,
        "Quyosh" to times?.quyosh,
        "Peshin" to times?.peshin,
        "Asr" to times?.asr,
        "Shom" to times?.shom,
        "Xufton" to times?.xufton,
    )
    val clock = now.toString().take(5)
    val current = if (currentDay) slots.indexOfLast { (_, time) -> time != null && time <= clock } else -1
    val next = if (currentDay) slots.indexOfFirst { (_, time) -> time != null && time > clock } else -1
    val featured = slots.getOrNull(if (current >= 0) current else next)
        ?.let { (name, time) -> copy(featuredPrayer = name, featuredTime = time) } ?: this
    val upcoming = slots.getOrNull(next)
    return HomePrayerDisplay(
        featured = featured,
        slots = slots,
        currentIndex = current,
        nextName = upcoming?.first,
        interval = prayerInterval(slots.getOrNull(current)?.second, upcoming?.second, now),
    )
}
