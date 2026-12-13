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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.core.utils.Status
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AdaptiveSchedulePage
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isCompactLandscapeWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isWideTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerTimesError
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.FeaturedPrayerCard
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.HomeShortcutCards
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerTimeline
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerLocationDate
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaArtwork
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaPrayer
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.prayerName
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.scheduleDate
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPrayerTimes
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPrayerClock
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.ScheduleRefresh
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.SavedScheduleLabel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.savedLabel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerScheduleViewModel
import uz.turgunboyevjurabek.muslimapp.feature.domain.repository.ScheduleDay
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.homePrayerDisplay
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.HomeScheduleStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.HomeStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalAppAppearance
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
    val today = load.result.takeIf { it.status == Status.SUCCESS }?.data
    val currentDay = load.snapshot?.period == requestedPeriod
    val display = remember(today, now, currentDay) {
        today?.homePrayerDisplay(now.toLocalTime(), currentDay)
    }
    val refresh: () -> Unit = { key?.let { schedule.daily.load(it, force = true) } }
    val tablet = isTabletWindow()
    val appearance = LocalAppAppearance.current
    val panorama = appearance.home == HomeStyle.Panorama
    val compactLandscape = panorama && isCompactLandscapeWindow()
    val widePanorama = panorama && (compactLandscape || isWideTabletWindow())
    val cardSchedule = appearance.scheduleStyle(tablet) == HomeScheduleStyle.SoftCard
    val rowHeight = if (compactLandscape) 31.dp else 43.dp

    ScheduleRefresh(load, refresh, topPadding, bottomPadding) {
        AdaptiveSchedulePage(
            padding = PaddingValues(start = 16.dp, end = 16.dp, top = topPadding + 12.dp, bottom = 12.dp + bottomPadding),
            spacing = 16.dp,
            underlay = { scroll ->
                if (panorama && display != null) {
                    PanoramaArtwork(
                        display.featured.featuredPrayer,
                        Modifier.fillMaxWidth().height(topPadding + if (tablet) 270.dp else 205.dp)
                            .offset { IntOffset(0, -scroll.value) },
                        shadeEnd = widePanorama,
                    )
                }
            },
        ) { sideBySide ->
            val split = sideBySide || compactLandscape
            val shortcuts: @Composable () -> Unit = {
                HomeShortcutCards(onNearbyMosques, onQibla, horizontal = tablet || compactLandscape)
            }
            AnimatedContent(
                targetState = load.result to display,
                contentKey = { it.first.status },
                transitionSpec = { textTransition() },
                label = "Daily prayer schedule",
            ) { (current, visibleDisplay) ->
                when (current.status) {
                    Status.LOADING -> HomeSchedulePanes(
                        split,
                        shortcuts,
                        first = { MainCardShimmer() },
                        second = { TimeListCardShimmer() },
                    )
                    Status.ERROR -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        PrayerTimesError(messageText(current.message), refresh)
                        if (split) shortcuts()
                    }
                    Status.SUCCESS -> visibleDisplay?.let { (featured, slots, currentIndex, next, interval) ->
                        HomeSchedulePanes(
                            split,
                            shortcuts,
                            first = {
                                Column {
                                    val place = region?.displayName() ?: featured.region
                                    if (panorama) {
                                        PanoramaPrayer(
                                            featured.featuredPrayer?.takeIf { it.isNotBlank() }?.let { prayerName(it) }
                                                ?: androidx.compose.ui.res.stringResource(uz.turgunboyevjurabek.muslimapp.R.string.prayer_time),
                                            featured.featuredTime, place, interval, next,
                                            modifier = Modifier.heightIn(
                                                min = when {
                                                    tablet -> 213.dp
                                                    compactLandscape -> 148.dp
                                                    else -> 174.dp
                                                },
                                            ),
                                            compact = compactLandscape,
                                        )
                                        featured.date?.let {
                                            Text(scheduleDate(it), Modifier.padding(start = 6.dp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                style = MaterialTheme.typography.bodyMedium)
                                        }
                                    } else {
                                        FeaturedPrayerCard(
                                            featured, interval, next,
                                            modifier = if (tablet) Modifier.heightIn(min = 210.dp) else Modifier,
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        PrayerLocationDate(place, featured.date)
                                    }
                                    SavedScheduleLabel(savedLabel)
                                }
                            },
                            second = {
                                if (cardSchedule) {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    ) {
                                        Box(Modifier.padding(if (compactLandscape) 8.dp else 12.dp)) {
                                            PrayerTimeline(slots, currentIndex, rowHeight = rowHeight)
                                        }
                                    }
                                } else {
                                    PrayerTimeline(slots, currentIndex, rowHeight = rowHeight)
                                }
                            },
                        )
                    } ?: if (split) shortcuts() else Unit
                }
            }
            if (!split) shortcuts()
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1.32f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                first()
                shortcuts()
            }
            Box(Modifier.weight(1f)) { second() }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            first()
            second()
        }
    }
}
