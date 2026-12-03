package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.messageText
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.displayName
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.preferences.SelectRegionViewModel
import androidx.compose.animation.AnimatedContent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.textTransition
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.core.utils.Status
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.daily.Bugungi
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AdaptiveSchedulePage
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerTimesError
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.FeaturedPrayerCard
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.HomeShortcutCards
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerTimeline
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerLocationDate
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPrayerTimes
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPrayerClock
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.ScheduleRefresh
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.SavedScheduleLabel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.savedLabel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerScheduleViewModel
import uz.turgunboyevjurabek.muslimapp.feature.domain.repository.ScheduleDay
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.prayerInterval
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.shimmers.MainCardShimmer
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.shimmers.TimeListCardShimmer

@Composable
fun MainScreen(
    selectRegionViewModel: SelectRegionViewModel,
    schedule: PrayerScheduleViewModel,
    bottomPadding: Dp,
    topPadding: Dp,
    onNearbyMosques: () -> Unit,
    onQibla: () -> Unit,
) {
    val selection by selectRegionViewModel.selection.collectAsStateWithLifecycle()
    val region = selection?.region
    val now by rememberPrayerClock()
    val connection by schedule.connection.collectAsStateWithLifecycle()
    val key = region?.let { ScheduleDay(it, now.toLocalDate()) }
    val load = rememberPrayerTimes(schedule.daily, key, connection)
    val requestedPeriod = now.toLocalDate().toString()
    val savedLabel = load.savedLabel(connection, requestedPeriod)
    val refresh: () -> Unit = { key?.let { schedule.daily.load(it, force = true) } }

    ScheduleRefresh(load, refresh, topPadding, bottomPadding) {
        AdaptiveSchedulePage(
            padding = PaddingValues(start = 16.dp, end = 16.dp, top = topPadding + 12.dp, bottom = 12.dp + bottomPadding),
            spacing = 16.dp,
        ) { sideBySide ->
            val shortcuts: @Composable () -> Unit = { HomeShortcutCards(onNearbyMosques, onQibla) }
            AnimatedContent(
                targetState = load.result to load.snapshot?.period,
                contentKey = { it.first.status },
                transitionSpec = { textTransition() },
                label = "Daily prayer schedule",
            ) { (current, period) ->
                when (current.status) {
                    Status.LOADING -> HomeSchedulePanes(
                        sideBySide,
                        shortcuts,
                        first = { MainCardShimmer() },
                        second = { TimeListCardShimmer() },
                    )
                    Status.ERROR -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        PrayerTimesError(messageText(current.message), refresh)
                        if (sideBySide) shortcuts()
                    }
                    Status.SUCCESS -> current.data?.let { today ->
                        val currentDay = period == requestedPeriod
                        val slots = remember(today.times) { today.prayerSlots() }
                        val clock = now.toLocalTime().toString().take(5)
                        val currentIndex = if (currentDay) {
                            slots.indexOfLast { (_, time) -> time != null && time <= clock }
                        } else -1
                        val nextIndex = if (currentDay) {
                            slots.indexOfFirst { (_, time) -> time != null && time > clock }
                        } else -1
                        val featured = slots.getOrNull(if (currentIndex >= 0) currentIndex else nextIndex)
                            ?.let { (name, time) -> today.copy(featuredPrayer = name, featuredTime = time) }
                            ?: today
                        val interval = prayerInterval(
                            slots.getOrNull(currentIndex)?.second,
                            slots.getOrNull(nextIndex)?.second,
                            now.toLocalTime(),
                        )
                        HomeSchedulePanes(
                            sideBySide,
                            shortcuts,
                            first = {
                                Column {
                                    FeaturedPrayerCard(
                                        featured, interval, slots.getOrNull(nextIndex)?.first,
                                        modifier = if (sideBySide) Modifier.heightIn(min = 192.dp) else Modifier,
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    PrayerLocationDate(region?.displayName() ?: today.region, today.date)
                                    SavedScheduleLabel(savedLabel)
                                }
                            },
                            second = {
                                PrayerTimeline(
                                    slots, currentIndex,
                                    verticalArrangement = if (sideBySide) Arrangement.SpaceBetween else Arrangement.Top,
                                )
                            },
                        )
                    } ?: if (sideBySide) shortcuts() else Unit
                }
            }
            if (!sideBySide) shortcuts()
        }
    }
}

@Composable
private fun HomeSchedulePanes(
    sideBySide: Boolean,
    shortcuts: @Composable () -> Unit,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
) {
    if (sideBySide) {
        Layout(
            modifier = Modifier.fillMaxWidth(),
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    first()
                    shortcuts()
                }
                Box(propagateMinConstraints = true) { second() }
            },
        ) { measurables, constraints ->
            val gap = 24.dp.roundToPx()
            val paneWidth = constraints.maxWidth - gap
            val startWidth = (paneWidth * 56) / 100
            val start = measurables[0].measure(Constraints.fixedWidth(startWidth))
            val end = measurables[1].measure(
                Constraints.fixedWidth(paneWidth - startWidth).copy(minHeight = start.height),
            )
            layout(constraints.maxWidth, constraints.constrainHeight(maxOf(start.height, end.height))) {
                start.placeRelative(0, 0)
                end.placeRelative(start.width + gap, 0)
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            first()
            second()
        }
    }
}

private fun Bugungi.prayerSlots(): List<Pair<String, String?>> = listOf(
    "Bomdod" to times?.bomdod,
    "Quyosh" to times?.quyosh,
    "Peshin" to times?.peshin,
    "Asr" to times?.asr,
    "Shom" to times?.shom,
    "Xufton" to times?.xufton,
)
