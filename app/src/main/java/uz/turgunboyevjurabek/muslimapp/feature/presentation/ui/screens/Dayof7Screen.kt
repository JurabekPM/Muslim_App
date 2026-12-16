package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustMotion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.OnDustChange
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.drawDust
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberDustFeedback

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.messageText
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.scheduleWeekday
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.displayName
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
import uz.turgunboyevjurabek.muslimapp.feature.domain.repository.ScheduleDay
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.shimmers.DayOf7ShimmerList
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.pressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPressScale
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.weekly.BirhaftalikItem
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.ScheduleCardColor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.appearanceArtworkColors
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AdaptivePanes
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AdaptiveSchedulePage
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.scheduleDayOfMonth
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.scheduleShortWeekday

@Composable
fun Dayof7Screen(
    selectRegionViewModel: SelectRegionViewModel,
    schedule: PrayerScheduleViewModel,
    bottomPadding: Dp,
    topPadding: Dp,
    pendingRegion: String? = null,
    onRegionScheduleReady: (String) -> Unit = {},
) {
    val selection by selectRegionViewModel.selection.collectAsStateWithLifecycle()
    val region = selection?.region
    val now by rememberPrayerClock()
    val connection by schedule.connection.collectAsStateWithLifecycle()
    val key = region?.let { ScheduleDay(it, now.toLocalDate()) }
    val load = rememberPrayerTimes(schedule.weekly, key, connection)
    ConfirmRegionSchedule(
        pendingRegion, region?.slug, load.snapshot?.period, now.toLocalDate().toString(), onRegionScheduleReady,
    )
    val savedLabel = load.savedLabel(connection, now.toLocalDate().toString())
    val refresh: () -> Unit = { key?.let { schedule.weekly.load(it, force = true) } }

    ScheduleRefresh(load, refresh, topPadding, bottomPadding) {
        AnimatedContent(
            targetState = load.result to region,
            contentKey = { it.first.status },
            transitionSpec = { textTransition() },
            label = "Weekly prayer schedule",
        ) { (current, displayedRegion) ->
            when (current.status) {
                Status.LOADING -> DayOf7ShimmerList(
                    Modifier.padding(top = topPadding + 12.dp, start = 16.dp, end = 16.dp),
                )
                Status.ERROR -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = topPadding)) {
                    PrayerTimesError(messageText(current.message), refresh)
                }
                Status.SUCCESS -> {
                    if (displayedRegion == null) return@AnimatedContent
                    val days = current.data.orEmpty()
                    var expandedDate by rememberSaveable(displayedRegion.slug, days.firstOrNull()?.date) {
                        mutableStateOf(days.firstOrNull()?.date)
                    }
                    val padding = PaddingValues(
                        start = 16.dp, end = 16.dp, top = topPadding + 12.dp, bottom = 12.dp + bottomPadding,
                    )
                    val range = listOfNotNull(days.firstOrNull()?.date, days.lastOrNull()?.date)
                        .map { scheduleDate(it) }.joinToString(" – ")
                    if (isTabletWindow()) {
                        TabletWeek(
                            days, expandedDate, displayedRegion.displayName(), range, savedLabel, padding,
                            onSelect = { expandedDate = it },
                        )
                        return@AnimatedContent
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = padding,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            ScheduleRegion(displayedRegion.displayName(), range)
                            SavedScheduleLabel(savedLabel)
                            Spacer(Modifier.height(4.dp))
                        }
                        items(days, key = { it.date.orEmpty() }) { day ->
                            WeekDayCard(day, expanded = day.date == expandedDate) {
                                expandedDate = if (day.date == expandedDate) null else day.date
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabletWeek(
    days: List<BirhaftalikItem>,
    selectedDate: String?,
    region: String,
    range: String,
    savedLabel: String?,
    padding: PaddingValues,
    onSelect: (String?) -> Unit,
) {
    val selected = days.firstOrNull { it.date == selectedDate } ?: days.firstOrNull()
    val dust = rememberDustFeedback()
    OnDustChange(selected?.date) { _, next -> if (next != null) dust?.play(DustMotion.Spark) }
    val compactLabels = LocalDensity.current.fontScale <= 1.5f && days.size <= 7
    val colors = MaterialTheme.colorScheme
    AdaptiveSchedulePage(padding, spacing = 14.dp) { sideBySide ->
        Column {
            ScheduleRegion(region, range, inline = compactLabels)
            SavedScheduleLabel(savedLabel)
        }
        if (selected == null) return@AdaptiveSchedulePage
        AdaptivePanes(
            sideBySide,
            stackedSpacing = 14.dp,
            firstWeight = 0.85f,
            secondWeight = 1.15f,
            first = {
                Surface(shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
                    if (!sideBySide && compactLabels) {
                        Row(
                            Modifier.fillMaxWidth().padding(10.dp).selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            days.forEach { day ->
                                WeekDateOption(day, day == selected, compact = true, Modifier.weight(1f)) {
                                    onSelect(day.date)
                                }
                            }
                        }
                    } else {
                        Column(
                            Modifier.fillMaxWidth().padding(10.dp).selectableGroup(),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            days.forEach { day ->
                                WeekDateOption(day, day == selected, compact = false, Modifier.fillMaxWidth()) {
                                    onSelect(day.date)
                                }
                            }
                        }
                    }
                }
            },
            second = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    AnimatedContent(
                        targetState = selected,
                        transitionSpec = { textTransition() },
                        label = "Selected week day",
                    ) { day ->
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(
                                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(scheduleDate(day.date), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                                Text(
                                    scheduleWeekday(day.date),
                                    modifier = Modifier.drawDust(if (day == selected) dust else null),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            val times = day.times
                            PrayerScheduleRows(
                                times?.bomdod, times?.quyosh, times?.peshin,
                                times?.asr, times?.shom, times?.xufton, rowHeight = 43.dp,
                            )
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun WeekDateOption(
    day: BirhaftalikItem,
    selected: Boolean,
    compact: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val date = scheduleDate(day.date)
    val weekday = scheduleWeekday(day.date)
    Surface(
        modifier = modifier.pressScale(rememberPressScale(interaction)),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.tertiaryContainer else colors.surfaceContainer,
        contentColor = if (selected) colors.onTertiaryContainer else colors.onSurface,
    ) {
        val cell = Modifier.selectable(
            selected, interactionSource = interaction, indication = null, role = Role.Tab, onClick = onClick,
        ).semantics {
            if (compact) contentDescription = "$date, $weekday"
        }.heightIn(min = 48.dp)
        if (compact) {
            Column(
                cell.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(scheduleDayOfMonth(day.date), style = MaterialTheme.typography.titleMedium)
                Text(scheduleShortWeekday(day.date), style = MaterialTheme.typography.bodySmall)
            }
        } else {
            Row(
                cell.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(date, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(weekday, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
internal fun WeekDayCard(day: BirhaftalikItem, expanded: Boolean, onClick: () -> Unit) {
    val expandedColor = appearanceArtworkColors()?.first ?: ScheduleCardColor
    val interactionSource = remember { MutableInteractionSource() }
    val arrow by animateFloatAsState(if (expanded) 180f else 0f, label = "Week day arrow")
    val colors = MaterialTheme.colorScheme
    val dust = rememberDustFeedback()
    OnDustChange(expanded) { _, open -> if (open) dust?.play(DustMotion.Spark) }
    Surface(shape = RoundedCornerShape(18.dp), color = colors.surfaceContainerLow) {
        Column {
            Surface(
                color = if (expanded) expandedColor else colors.surfaceContainerLow,
                contentColor = if (expanded) Color.White else colors.onSurface,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClickLabel = if (expanded) "Vaqtlarni yopish" else "Vaqtlarni ochish",
                        onClick = onClick,
                    ).pressScale(rememberPressScale(interactionSource)).padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(scheduleDate(day.date), style = MaterialTheme.typography.titleMedium)
                        Text(scheduleWeekday(day.date), style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_down),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp).drawDust(dust).rotate(arrow),
                    )
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                val times = day.times
                PrayerScheduleRows(
                    times?.bomdod, times?.quyosh, times?.peshin,
                    times?.asr, times?.shom, times?.xufton,
                    rowHeight = 36.dp,
                )
            }
        }
    }
}
