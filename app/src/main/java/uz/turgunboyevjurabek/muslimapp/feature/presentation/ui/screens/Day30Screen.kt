package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustAnchor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustMotion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.drawDust
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.dustAnchor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberDustFeedback

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.messageText
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.displayName
import uz.turgunboyevjurabek.muslimapp.R
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.preferences.SelectRegionViewModel
import androidx.compose.animation.AnimatedContent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.textTransition
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.core.utils.Status
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AdaptivePanes
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AdaptiveSchedulePage
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerTimesError
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerScheduleRows
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.ScheduleRegion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.scheduleDate
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPrayerTimes
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.ConfirmRegionSchedule
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPrayerClock
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.ScheduleRefresh
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.SavedScheduleLabel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.savedLabel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerScheduleViewModel
import uz.turgunboyevjurabek.muslimapp.feature.domain.repository.ScheduleMonth
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.shimmers.ShimmerPlaceholder

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.AnimatedValueText
import androidx.compose.runtime.saveable.rememberSaveable
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.calendar.CalendarWidget
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.calendar.CalendarViewModel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.calendar.calendarDatesFor
import java.time.YearMonth

@Composable
fun DayOf30Screen(
    selectRegionViewModel: SelectRegionViewModel,
    schedule: PrayerScheduleViewModel,
    bottomPadding: Dp,
    topPadding: Dp,
    pendingRegion: String? = null,
    onRegionScheduleReady: (String) -> Unit = {},
) {
    val calendarViewModel: CalendarViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val calendar by calendarViewModel.uiState.collectAsStateWithLifecycle()
    val selection by selectRegionViewModel.selection.collectAsStateWithLifecycle()
    val region = selection?.region
    val requestedMonth = calendar.yearMonth
    val connection by schedule.connection.collectAsStateWithLifecycle()
    val key = region?.let { ScheduleMonth(it, requestedMonth) }
    val load = rememberPrayerTimes(schedule.monthly, key, connection)
    ConfirmRegionSchedule(
        pendingRegion, region?.slug, load.snapshot?.period, requestedMonth.toString(), onRegionScheduleReady,
    )
    val savedLabel = load.savedLabel(connection, requestedMonth.toString())
    val month = load.snapshot?.period?.let { runCatching { YearMonth.parse(it) }.getOrNull() } ?: requestedMonth
    val calendarDates = if (month == requestedMonth) calendar.dates else remember(month) { calendarDatesFor(month) }
    val refresh: () -> Unit = { key?.let { schedule.monthly.load(it, force = true) } }
    val now by rememberPrayerClock()
    val today = now.toLocalDate()
    var selectedDay by rememberSaveable(month.toString()) {
        mutableIntStateOf(if (YearMonth.from(today) == month) today.dayOfMonth else 1)
    }
    val datedSelection = remember(calendarDates, selectedDay) {
        calendarDates.map { date ->
            val selected = date.dayOfMonth.toIntOrNull() == selectedDay
            if (date.isSelected == selected) date else date.copy(isSelected = selected)
        }
    }

    val tablet = isTabletWindow()
    val calendarDust = rememberDustFeedback()
    val dayHeading = remember { DustAnchor() }
    val ovalShape = RoundedCornerShape(if (tablet) 22.dp else 36.dp)
    ScheduleRefresh(load, refresh, topPadding, bottomPadding) {
        AdaptiveSchedulePage(
            padding = PaddingValues(start = 18.dp, end = 18.dp, top = topPadding + 14.dp, bottom = 14.dp + bottomPadding),
            spacing = 12.dp,
        ) { sideBySide ->
            if (region != null) {
                Column {
                    ScheduleRegion(region.displayName())
                    SavedScheduleLabel(savedLabel)
                }
            } else {
                ShimmerPlaceholder(Modifier.fillMaxWidth().height(44.dp), cornerRadius = 16.dp)
            }
            AdaptivePanes(
                sideBySide,
                stackedSpacing = 12.dp,
                modifier = Modifier.drawDust(calendarDust, tracksWindow = true),
                first = {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ovalShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        CalendarWidget(
                            days = stringArrayResource(R.array.weekday_short_names),
                            yearMonth = month,
                            dates = datedSelection,
                            dayHeight = if (tablet) 48.dp else 29.dp,
                            onPreviousMonthButtonClicked = calendarViewModel::selectMonth,
                            onNextMonthButtonClicked = calendarViewModel::selectMonth,
                            onDateClickListener = { date, origin ->
                                val next = date.dayOfMonth.toIntOrNull()
                                if (next != null && next != selectedDay) {
                                    selectedDay = next
                                    val target = dayHeading.centerInWindow()
                                    if (origin != null && target != null &&
                                        load.result.data?.any { it.day == next } == true
                                    ) {
                                        calendarDust?.play(DustMotion.Transfer, from = origin, to = target)
                                    }
                                }
                            },
                        )
                    }
                },
                second = {
                    AnimatedContent(
                        targetState = load.result to selectedDay,
                        contentKey = { it.first.status },
                        transitionSpec = { textTransition() },
                        label = "Monthly prayer schedule",
                    ) { (current, day) ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            when (current.status) {
                                Status.LOADING -> {
                                    ShimmerPlaceholder(Modifier.width(116.dp).height(25.dp), cornerRadius = 8.dp)
                                    ShimmerPlaceholder(
                                        Modifier.fillMaxWidth().height(230.dp),
                                        cornerRadius = 36.dp,
                                        description = stringResource(R.string.loading_prayers),
                                    )
                                }
                                Status.ERROR -> PrayerTimesError(messageText(current.message), refresh)
                                Status.SUCCESS -> {
                                    val entry = current.data?.firstOrNull { it.day == day }
                                    if (entry == null) {
                                        PrayerTimesError(stringResource(R.string.no_day), refresh)
                                    } else {
                                        val date = scheduleDate(entry.date)
                                        if (!tablet) {
                                            AnimatedValueText(
                                                date,
                                                modifier = Modifier.padding(start = 8.dp).dustAnchor(dayHeading),
                                                style = MaterialTheme.typography.titleLarge,
                                            )
                                        }
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = ovalShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        ) {
                                            Column(
                                                Modifier.padding(
                                                    horizontal = if (tablet) 18.dp else 10.dp,
                                                    vertical = if (tablet) 16.dp else 10.dp,
                                                ),
                                            ) {
                                                if (tablet) {
                                                    AnimatedValueText(
                                                        date,
                                                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp).dustAnchor(dayHeading),
                                                        style = MaterialTheme.typography.titleLarge,
                                                    )
                                                }
                                                val times = entry.times
                                                PrayerScheduleRows(
                                                    times?.bomdod, times?.quyosh, times?.peshin,
                                                    times?.asr, times?.shom, times?.xufton,
                                                    rowHeight = if (tablet) 42.dp else 35.dp,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
            )
        }
    }
}
